package ir.hamrahang.tv.data.video

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import ir.hamrahang.tv.data.PageResult
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.DatabaseUpdater
import ir.hamrahang.tv.data.local.VideoEntityMapper
import ir.hamrahang.tv.domain.video.Video
import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.CancellationException

class VideoRepository {

    companion object {
        private const val CACHE_TIME = 3L * 24 * 60 * 60 * 1000
    }

    private val dao = DatabaseProvider.database().videoDao()
    private val artistRepository = ArtistRepository()
    private var latestCache: List<Video>? = null
    private var latestCacheAt: Long = 0L

    suspend fun sync(items: List<VideoDto>) {
        items.filter { it.meta?.type != "musicvideo" }.forEach { dto ->
            dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
            DatabaseUpdater.video.syncMini(normalize(dto))
        }
    }

    suspend fun getVideo(id: String): Video {
        val local = dao.get(id)
        if (local != null &&
            System.currentTimeMillis() - local.updatedAt < CACHE_TIME
        ) return toDomain(local)

        val dto = try {
            normalize(ApiClient.api.getVideo(id).video)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (local != null) return toDomain(local)
            throw error
        }

        if (dto.meta?.type == "musicvideo") {
            error("Item $id is a music video; use MusicVideoRepository")
        }

        dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
        dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
        DatabaseUpdater.video.syncFull(dto)

        return toDomain(dao.get(id) ?: error("Video sync failed for id=$id"))
    }

    /**
     * Emits cached detail immediately and optionally emits an upgraded Full record.
     * Mini remains a valid detail fallback when the API cannot be reached.
     */
    fun observeForDetail(id: String): Flow<Video> = flow {
        var local = dao.get(id)?.takeIf {
            VideoEntityMapper.jsonToMeta(it.meta)?.type != "musicvideo"
        }
        if (local != null) {
            emit(toDomain(local!!))
            if (local!!.isFull) return@flow
        }

        val cached = local

        try {
            val dto = normalize(ApiClient.api.getVideo(id).video)
            if (dto.meta?.type == "musicvideo") {
                error("Item $id is a music video; use MusicVideoRepository")
            }
            dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
            DatabaseUpdater.video.syncFull(dto)
            local = dao.get(id)?.takeIf {
                VideoEntityMapper.jsonToMeta(it.meta)?.type != "musicvideo"
            }
            val updated = local
            if (updated != null && updated != cached) emit(toDomain(updated))
            else if (updated == null && cached == null) error("Detail data unavailable for id=$id")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (local == null) throw error
            // The already emitted Mini is sufficient to keep Detail usable offline.
        }
    }

    suspend fun getLatestVideos(): List<Video> {
        val now = System.currentTimeMillis()
        latestCache?.let { if (now - latestCacheAt < 30_000L) return it }

        val result = try {
            val dto = ApiClient.api.getLatestVideos(type = "video").map(::normalize)
            sync(dto)
            getByIds(dto.filter { it.meta?.type != "musicvideo" }.mapNotNull { it.id })
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            getAll()
        }
        latestCache = result
        latestCacheAt = now
        return result
    }

    /** Latest regular-video pages; the API filters before applying LIMIT/OFFSET. */
    suspend fun getLatestRegularVideosPage(
        page: Int,
        pageSize: Int = PageResult.PAGE_SIZE
    ): PageResult<Video> {
        require(page >= 1)
        val response = try {
            ApiClient.api.getLatestVideos(
                pageNumber = page,
                perPage = pageSize,
                type = "video"
            ).map(::normalize)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (page != 1) throw error
            val cached = getLatestRegularVideos()
            return PageResult(cached.take(pageSize), cached.size > pageSize)
        }
        val hasMore = response.size > pageSize
        val items = response.take(pageSize)
        sync(items)
        return PageResult(getByIds(items.mapNotNull { it.id }), hasMore)
    }

    /**
     * Refresh regular videos through /video/latest?t=video and synchronize them
     * into the Video Room table. Fall back to the ordered local cache offline.
     */
    suspend fun getLatestRegularVideos(): List<Video> {
        return try {
            val items = ApiClient.api.getLatestVideos(type = "video").map(::normalize)
            sync(items)
            getByIds(items.mapNotNull { it.id })
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            dao.getAll()
                .asSequence()
                .filter { VideoEntityMapper.jsonToMeta(it.meta)?.type != "musicvideo" }
                .sortedWith(
                    compareByDescending<ir.hamrahang.tv.data.local.entity.VideoEntity> {
                        VideoEntityMapper.jsonToMeta(it.meta)?.rls.orEmpty()
                    }.thenByDescending {
                        VideoEntityMapper.jsonToMeta(it.meta)?.act ?: 0
                    }.thenByDescending {
                        it.id
                    }
                )
                .toList()
                .map { toDomain(it) }
        }
    }

    suspend fun getAll(): List<Video> = dao.getAll().map { toDomain(it) }

    suspend fun getByIds(
        ids: List<String>,
        requireFull: Boolean = false
    ): List<Video> {
        if (ids.isEmpty()) return emptyList()
        if (requireFull) {
            return ids.map { id ->
                var entity = dao.get(id)
                if (entity?.isFull != true) {
                    val dto = try {
                        normalize(ApiClient.api.getVideo(id).video)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        if (entity?.isFull != true) {
                            throw IllegalStateException("Full video metadata unavailable for id=$id", error)
                        }
                        null
                    }
                    if (dto != null) {
                        if (dto.meta?.type == "musicvideo") {
                            error("Item $id is a music video; use MusicVideoRepository")
                        }
                        dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
                        dto.songs?.forEach { DatabaseUpdater.song.syncMini(it) }
                        DatabaseUpdater.video.syncFull(dto)
                        entity = dao.get(id)
                    }
                }
                toDomain(entity?.takeIf { it.isFull }
                    ?: error("Full video metadata unavailable for id=$id"))
            }
        }
        val entities = dao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { id -> entities[id]?.let { toDomain(it) } }
    }

    private suspend fun toDomain(entity: ir.hamrahang.tv.data.local.entity.VideoEntity): Video {
        val artists = artistRepository.getByIds(VideoEntityMapper.jsonToIds(entity.artistIds))
        return VideoEntityMapper.toDomain(entity, artists)
    }

    private fun normalize(dto: VideoDto): VideoDto {
        val meta = dto.meta ?: ir.hamrahang.tv.data.MediaMeta(type = "video")
        return dto.copy(meta = meta.copy(type = meta.type ?: "video"))
    }
}
