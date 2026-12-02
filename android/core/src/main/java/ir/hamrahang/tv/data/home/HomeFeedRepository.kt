package ir.hamrahang.tv.data.home

import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.DatabaseUpdater
import ir.hamrahang.tv.data.local.HomeFeedCachePolicy
import ir.hamrahang.tv.data.local.dao.HomeFeedDao
import androidx.room.withTransaction
import ir.hamrahang.tv.data.local.entity.HomeFeedCacheEntity
import ir.hamrahang.tv.data.local.entity.HomeFeedItemEntity
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.domain.album.Album
import ir.hamrahang.tv.domain.musicvideo.MusicVideo
import ir.hamrahang.tv.domain.podcast.Podcast
import ir.hamrahang.tv.domain.song.Song
import ir.hamrahang.tv.domain.video.Video
import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.CancellationException

sealed interface HomeFeedContent {
    data class SongItem(val value: Song) : HomeFeedContent
    data class PodcastItem(val value: Podcast) : HomeFeedContent
    data class VideoItem(val value: Video) : HomeFeedContent
    data class MusicVideoItem(val value: MusicVideo) : HomeFeedContent
    data class AlbumItem(val value: Album) : HomeFeedContent
}

data class HomeFeedEntry(
    val position: Int,
    val type: String,
    val id: String,
    val content: HomeFeedContent?
)

/**
 * Shared ordered Home feed repository for Android Mobile and Android TV.
 * Feed references are stored separately from the canonical media tables.
 */
class HomeFeedRepository(
    private val dao: HomeFeedDao = DatabaseProvider.database().homeFeedDao(),
    private val songRepository: SongRepository = SongRepository(),
    private val podcastRepository: PodcastRepository = PodcastRepository(),
    private val videoRepository: VideoRepository = VideoRepository(),
    private val musicVideoRepository: MusicVideoRepository = MusicVideoRepository(),
    private val albumRepository: AlbumRepository = AlbumRepository(),
) {

    companion object {
        const val PROMOTED_FEED = "promoted"
    }

    suspend fun getPromotedFeed(forceRefresh: Boolean = false): List<HomeFeedEntry> {
        val cachedItems = dao.getItems(PROMOTED_FEED)
        val cache = dao.getCache(PROMOTED_FEED)
        val shouldFetch = forceRefresh ||
            HomeFeedCachePolicy.shouldFetch(cache?.lastFetchedAt)

        if (shouldFetch) {
            try {
                refreshPromoted()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // Keep the last successfully stored feed and its timestamp.
            }
        }

        return resolveLocalFeed(
            if (shouldFetch) dao.getItems(PROMOTED_FEED) else cachedItems
        )
    }

    suspend fun refreshPromoted(): List<HomeFeedEntry> {
        val response = ApiClient.api.getPromotedFeed()
        if (response.items.any { it.position <= 0 || it.id.isBlank() || it.type !in SUPPORTED_TYPES }) {
            error("Promoted feed contains an invalid or unsupported item")
        }
        if (response.items.map { it.position }.distinct().size != response.items.size) {
            error("Promoted feed contains duplicate positions")
        }
        val items = response.items.sortedBy { it.position }

        val songItems = items.filter { it.type == "song" || it.type == "podcast" }
        val videoItems = items.filter { it.type == "video" || it.type == "musicvideo" }
        val albumItems = items.filter { it.type == "album" }

        // Resolve card metadata in batches, not one HTTP request per card.
        val songDtos = if (songItems.isEmpty()) emptyList() else
            ApiClient.api.resolveSongs(body = ResolveIdsRequest(songItems.map { it.id }))
        val videoDtos = if (videoItems.isEmpty()) emptyList() else
            ApiClient.api.resolveVideos(body = ResolveIdsRequest(videoItems.map { it.id }))
        val albumDtos = if (albumItems.isEmpty()) emptyList() else
            ApiClient.api.resolveAlbums(body = ResolveIdsRequest(albumItems.map { it.id }))

        songDtos.forEach { dto ->
            dto.artists.orEmpty().forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            DatabaseUpdater.syncParents(dto.parents)
            if (dto.meta?.type == "podcast") {
                DatabaseUpdater.podcast.syncMini(dto)
            } else {
                DatabaseUpdater.song.syncMini(dto)
            }
        }

        videoDtos.forEach { dto ->
            dto.artists.orEmpty().forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            dto.songs.orEmpty().forEach { DatabaseUpdater.song.syncMini(it) }
            if (dto.meta?.type == "musicvideo") {
                DatabaseUpdater.musicvideo.syncMini(dto)
            } else {
                DatabaseUpdater.video.syncMini(dto)
            }
        }

        albumDtos.forEach { dto ->
            dto.artists.orEmpty().forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            dto.songs.orEmpty().forEach { DatabaseUpdater.song.syncMini(it) }
            DatabaseUpdater.album.syncMini(dto)
        }

        val resolvedKeys = buildSet {
            songDtos.forEach { dto ->
                val type = if (dto.meta?.type == "podcast") "podcast" else "song"
                dto.id?.let { add("$type:$it") }
            }
            videoDtos.forEach { dto ->
                val type = if (dto.meta?.type == "musicvideo") "musicvideo" else "video"
                dto.id?.let { add("$type:$it") }
            }
            albumDtos.forEach { add("album:${it.id}") }
        }
        // Do not publish a new ordered feed if a card failed to resolve under its expected type.
        if (items.any { "${it.type}:${it.id}" !in resolvedKeys }) {
            error("Promoted feed could not resolve every item")
        }

        val entities = items.map {
            HomeFeedItemEntity(
                feedKey = PROMOTED_FEED,
                position = it.position,
                type = it.type,
                contentId = it.id
            )
        }
        DatabaseProvider.database().withTransaction {
            dao.deleteItems(PROMOTED_FEED)
            if (entities.isNotEmpty()) dao.insertItems(entities)
            dao.putCache(
                HomeFeedCacheEntity(
                    feedKey = PROMOTED_FEED,
                    lastFetchedAt = System.currentTimeMillis()
                )
            )
        }

        return resolveLocalFeed(entities)
    }

    private suspend fun resolveLocalFeed(items: List<HomeFeedItemEntity>): List<HomeFeedEntry> {
        if (items.isEmpty()) return emptyList()

        val songIds = items.filter { it.type == "song" }.map { it.contentId }
        val podcastIds = items.filter { it.type == "podcast" }.map { it.contentId }
        val videoIds = items.filter { it.type == "video" }.map { it.contentId }
        val musicVideoIds = items.filter { it.type == "musicvideo" }.map { it.contentId }
        val albumIds = items.filter { it.type == "album" }.map { it.contentId }

        val songs = songRepository.getByIds(songIds).associateBy { it.id }
        val podcasts = podcastRepository.getByIds(podcastIds).associateBy { it.id }
        val videos = videoRepository.getByIds(videoIds).associateBy { it.id }
        val musicVideos = musicVideoRepository.getByIds(musicVideoIds).associateBy { it.id }
        val albums = albumRepository.getByIds(albumIds).associateBy { it.id }

        return items.sortedBy { it.position }.map { item ->
            val content = when (item.type) {
                "song" -> songs[item.contentId]?.let { HomeFeedContent.SongItem(it) }
                "podcast" -> podcasts[item.contentId]?.let { HomeFeedContent.PodcastItem(it) }
                "video" -> videos[item.contentId]?.let { HomeFeedContent.VideoItem(it) }
                "musicvideo" -> musicVideos[item.contentId]?.let { HomeFeedContent.MusicVideoItem(it) }
                "album" -> albums[item.contentId]?.let { HomeFeedContent.AlbumItem(it) }
                else -> null
            }
            HomeFeedEntry(item.position, item.type, item.contentId, content)
        }
    }

    private val SUPPORTED_TYPES = setOf("song", "podcast", "video", "musicvideo", "album")
}
