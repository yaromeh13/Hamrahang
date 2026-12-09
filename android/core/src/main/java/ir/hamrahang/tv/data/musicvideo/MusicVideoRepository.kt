package ir.hamrahang.tv.data.musicvideo

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import ir.hamrahang.tv.data.PageResult
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.DatabaseUpdater
import ir.hamrahang.tv.data.local.MusicVideoEntityMapper
import ir.hamrahang.tv.data.video.VideoDto
import ir.hamrahang.tv.domain.musicvideo.MusicVideo
import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.CancellationException

class MusicVideoRepository {

    companion object {
        private const val CACHE_TIME = 3L * 24 * 60 * 60 * 1000
    }

    private val dao = DatabaseProvider.database().musicVideoDao()
    private val artistRepository = ArtistRepository()
    private var topCache: List<MusicVideo>? = null
    private var topCacheAt = 0L
    private var latestCache: List<MusicVideo>? = null
    private var latestCacheAt = 0L

    suspend fun sync(items: List<VideoDto>) {
        items.filter { it.meta?.type == "musicvideo" }.forEach { dto ->
            dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
            DatabaseUpdater.musicvideo.syncMini(dto)
        }
    }

    suspend fun getMusicVideo(id: String): MusicVideo {
        val local = dao.get(id)
        if (local != null &&
            System.currentTimeMillis() - local.updatedAt < CACHE_TIME
        ) return toDomain(local)

        val dto = try {
            ApiClient.api.getVideo(id).video
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (local != null) return toDomain(local)
            throw error
        }

        if (dto.meta?.type != "musicvideo") {
            error("Item $id is not a music video")
        }
        dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
        dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
        DatabaseUpdater.musicvideo.syncFull(dto)

        return toDomain(dao.get(id) ?: error("MusicVideo sync failed for id=$id"))
    }

    /**
     * Emits cached detail immediately and optionally emits an upgraded Full record.
     * Mini remains usable when the Full detail request fails.
     */
    fun observeForDetail(id: String): Flow<MusicVideo> = flow {
        var local = dao.get(id)
        if (local != null) {
            emit(toDomain(local!!))
            if (local!!.isFull) return@flow
        }

        val cached = local

        try {
            val dto = ApiClient.api.getVideo(id).video
            if (dto.meta?.type != "musicvideo") error("Item $id is not a music video")
            dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
            DatabaseUpdater.musicvideo.syncFull(dto)
            local = dao.get(id)
            val updated = local
            if (updated != null && updated != cached) emit(toDomain(updated))
            else if (updated == null && cached == null) error("Detail data unavailable for id=$id")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (local == null) throw error
            // Keep the cached Mini available to the Detail screen.
        }
    }

    suspend fun getTopMusicVideos(): List<MusicVideo> {
        val now = System.currentTimeMillis()
        topCache?.let { if (now - topCacheAt < 30_000L) return it }

        val result = try {
            val items = ApiClient.api.getTopVideos(type = "musicvideo")
            sync(items)
            getByIds(items.mapNotNull { it.id })
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            getAll()
        }
        topCache = result
        topCacheAt = now
        return result
    }

    suspend fun getTopMusicVideosPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): PageResult<MusicVideo> =
        getPagedMusicVideos(page, pageSize, top = true)

    suspend fun getLatestMusicVideosPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): PageResult<MusicVideo> =
        getPagedMusicVideos(page, pageSize, top = false)

    private suspend fun getPagedMusicVideos(
        page: Int,
        pageSize: Int,
        top: Boolean
    ): PageResult<MusicVideo> {
        require(page >= 1)
        val response = try {
            val request = if (top) ApiClient.api.getTopVideos(
                pageNumber = page, perPage = pageSize, type = "musicvideo"
            ) else ApiClient.api.getLatestVideos(
                pageNumber = page, perPage = pageSize, type = "musicvideo"
            )
            request
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (page != 1) throw error
            val cached = if (top) getTopMusicVideos() else getLatestMusicVideos()
            return PageResult(cached.take(pageSize), cached.size > pageSize)
        }
        val hasMore = response.size > pageSize
        val items = response.take(pageSize)
        sync(items)
        return PageResult(getByIds(items.mapNotNull { it.id }), hasMore)
    }

    suspend fun getLatestMusicVideos(): List<MusicVideo> {
        val now = System.currentTimeMillis()
        latestCache?.let { if (now - latestCacheAt < 30_000L) return it }

        val result = try {
            val items = ApiClient.api.getLatestVideos(type = "musicvideo")
            sync(items)
            getByIds(items.mapNotNull { it.id })
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            getAll()
        }
        latestCache = result
        latestCacheAt = now
        return result
    }

    suspend fun getAll(): List<MusicVideo> =
        dao.getAll().map { toDomain(it) }

    suspend fun getByIds(
        ids: List<String>,
        requireFull: Boolean = false
    ): List<MusicVideo> {
        if (ids.isEmpty()) return emptyList()
        if (requireFull) {
            return ids.map { id ->
                var entity = dao.get(id)
                if (entity?.isFull != true) {
                    val dto = try {
                        ApiClient.api.getVideo(id).video
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        if (entity?.isFull != true) {
                            throw IllegalStateException("Full music-video metadata unavailable for id=$id", error)
                        }
                        null
                    }
                    if (dto != null) {
                        if (dto.meta?.type != "musicvideo") {
                            error("Item $id is not a music video")
                        }
                        dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
                        dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
                        DatabaseUpdater.musicvideo.syncFull(dto)
                        entity = dao.get(id)
                    }
                }
                toDomain(entity?.takeIf { it.isFull }
                    ?: error("Full music-video metadata unavailable for id=$id"))
            }
        }
        val map = dao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { id -> map[id]?.let { toDomain(it) } }
    }

    private suspend fun toDomain(entity: ir.hamrahang.tv.data.local.entity.MusicVideoEntity): MusicVideo {
        val artists = artistRepository.getByIds(MusicVideoEntityMapper.jsonToIds(entity.artistIds))
        return MusicVideoEntityMapper.toDomain(entity, artists)
    }
}
