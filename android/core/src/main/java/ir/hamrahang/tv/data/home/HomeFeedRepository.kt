package ir.hamrahang.tv.data.home

import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.local.DatabaseUpdater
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

        // The promoted response already contains every Mini Card. Persist those
        // DTOs directly into their canonical tables; no per-type resolve requests.
        items.forEach { item ->
            when (item.type) {
                "song", "podcast" -> {
                    val dto = item.toSongDto()
                    dto.artists.orEmpty().forEach {
                        DatabaseUpdater.artist.syncMini(it.toArtistDto())
                    }
                    if (item.type == "podcast") {
                        DatabaseUpdater.podcast.syncMini(dto)
                    } else {
                        DatabaseUpdater.song.syncMini(dto)
                    }
                }
                "video", "musicvideo" -> {
                    val dto = item.toVideoDto()
                    dto.artists.orEmpty().forEach {
                        DatabaseUpdater.artist.syncMini(it.toArtistDto())
                    }
                    DatabaseUpdater.video.syncMini(dto)
                }
                "album" -> {
                    val dto = item.toAlbumDto()
                    dto.artists.orEmpty().forEach {
                        DatabaseUpdater.artist.syncMini(it.toArtistDto())
                    }
                    DatabaseUpdater.album.syncMini(dto)
                }
            }
        }

        // A feed is not published unless every Mini Card was stored locally.
        val storedKeys = buildSet {
            songRepository.getByIds(items.filter { it.type == "song" }.map { it.id })
                .forEach { add("song:${it.id}") }
            podcastRepository.getByIds(items.filter { it.type == "podcast" }.map { it.id })
                .forEach { add("podcast:${it.id}") }
            videoRepository.getByIds(items.filter { it.type == "video" }.map { it.id })
                .forEach { add("video:${it.id}") }
            musicVideoRepository.getByIds(items.filter { it.type == "musicvideo" }.map { it.id })
                .forEach { add("musicvideo:${it.id}") }
            albumRepository.getByIds(items.filter { it.type == "album" }.map { it.id })
                .forEach { add("album:${it.id}") }
        }
        if (items.any { "${it.type}:${it.id}" !in storedKeys }) {
            error("Promoted feed could not store every Mini Card")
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
