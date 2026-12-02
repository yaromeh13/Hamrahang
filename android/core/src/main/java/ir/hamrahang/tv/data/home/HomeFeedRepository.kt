package ir.hamrahang.tv.data.home

import androidx.room.withTransaction
import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.DatabaseUpdater
import ir.hamrahang.tv.data.local.HomeFeedCachePolicy
import ir.hamrahang.tv.data.local.dao.HomeFeedDao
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

private data class PositionedPromotedItem(
    val item: HomeFeedItemDto,
    val type: String
)

/**
 * Shared ordered Home feed repository for Android Mobile and Android TV.
 * API groups are unpacked here; canonical Room tables and feed references stay unchanged.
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
        private val SUPPORTED_TYPES = setOf("song", "podcast", "video", "musicvideo", "album")
    }

    suspend fun getPromotedFeed(forceRefresh: Boolean = false): List<HomeFeedEntry> {
        val cachedItems = dao.getItems(PROMOTED_FEED)
        val cache = dao.getCache(PROMOTED_FEED)
        val shouldFetch = forceRefresh ||
            HomeFeedCachePolicy.shouldFetch(cache?.lastFetchedAt)

        if (shouldFetch) {
            try {
                return refreshPromoted()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // Keep the last successfully stored feed and its timestamp.
            }
        }

        return resolveLocalFeed(cachedItems)
    }

    suspend fun refreshPromoted(): List<HomeFeedEntry> {
        val response = ApiClient.api.getPromotedFeed()
        val items = buildList {
            response.song.forEach { add(PositionedPromotedItem(it, it.meta?.type.orEmpty())) }
            response.video.forEach { add(PositionedPromotedItem(it, it.meta?.type.orEmpty())) }
            response.album.forEach { add(PositionedPromotedItem(it, "album")) }
        }

        if (items.any { entry ->
                val item = entry.item
                entry.type !in SUPPORTED_TYPES ||
                    (entry.type != "album" && item.meta == null) ||
                    item.position <= 0 || item.id.isBlank() || item.name.isNullOrBlank()
            }) {
            error("Promoted feed contains an invalid or incomplete Mini Card")
        }
        if (items.map { it.item.position }.distinct().size != items.size) {
            error("Promoted feed contains duplicate positions")
        }

        val orderedItems = items.sortedBy { it.item.position }

        // Sync all artists once, then write each card directly to its canonical Room table.
        orderedItems.flatMap { it.item.artists.orEmpty() }
            .distinctBy { it.id }
            .forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }

        orderedItems.forEach { entry ->
            val item = entry.item
            when (entry.type) {
                "song" -> DatabaseUpdater.song.syncMini(item.toSongDto("song"))
                "podcast" -> DatabaseUpdater.podcast.syncMini(item.toSongDto("podcast"))
                "video" -> DatabaseUpdater.video.syncMini(item.toVideoDto("video"))
                "musicvideo" -> DatabaseUpdater.musicvideo.syncMini(item.toVideoDto("musicvideo"))
                "album" -> DatabaseUpdater.album.syncMini(item.toAlbumDto())
            }
        }

        val entities = orderedItems.map { entry ->
            HomeFeedItemEntity(
                feedKey = PROMOTED_FEED,
                position = entry.item.position,
                type = entry.type,
                contentId = entry.item.id
            )
        }

        // Verify every card using batched reads from the canonical local tables.
        val resolvedFeed = resolveLocalFeed(entities)
        if (resolvedFeed.any { it.content == null }) {
            error("Promoted feed could not store every Mini Card")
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

        return resolvedFeed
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
}
