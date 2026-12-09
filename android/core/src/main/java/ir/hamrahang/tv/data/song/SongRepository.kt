package ir.hamrahang.tv.data.song

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import ir.hamrahang.tv.data.PageResult
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.DatabaseUpdater
import ir.hamrahang.tv.data.local.SongEntityMapper
import ir.hamrahang.tv.domain.song.Song

import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.CancellationException

data class SongPageResult(
    val items: List<Song>,
    val hasMore: Boolean
)

class SongRepository {

    companion object {
        private const val CACHE_TIME =
            3L * 24 * 60 * 60 * 1000
    }
    private val artistRepository = ArtistRepository()
    private val dao =
        DatabaseProvider
            .database()
            .songDao()

    //==================================================
    // Detail
    //==================================================

    suspend fun getSong(
        id: String
    ): Song {

        val local = dao.get(id)

        if (local != null && SongEntityMapper.jsonToMeta(local.meta)?.type == "podcast") {
            error("Item $id is a podcast; use PodcastRepository")
        }

        if (
            local != null &&
            System.currentTimeMillis() - local.updatedAt < CACHE_TIME
        ) {
            val artists =
                artistRepository.getByIds(
                    SongEntityMapper.jsonToIds(local.artistIds)
                )

            return SongEntityMapper.toDomain(
                local,
                artists
            )
        }

        val response = try {
            ApiClient.api.getSong(id)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (local != null) {
                val artists = artistRepository.getByIds(
                    SongEntityMapper.jsonToIds(local.artistIds)
                )
                return SongEntityMapper.toDomain(local, artists)
            }
            throw error
        }

        if (response.song.meta?.type == "podcast") {
            error("Item $id is a podcast; use PodcastRepository")
        }

        response.song.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
        DatabaseUpdater.syncParents(response.song.parents ?: emptyList())
        DatabaseUpdater.song.syncFull(response.song)

        val entity = dao.get(id)
            ?: error("Song sync failed for id=$id")

        val artists =
            artistRepository.getByIds(
                SongEntityMapper.jsonToIds(entity.artistIds)
            )

        return SongEntityMapper.toDomain(
            entity,
            artists
        )
    }

    /**
     * Emits cached detail immediately, then upgrades Mini to Full when the API is available.
     * Unlike playback resolution, an API failure never invalidates an available Mini record.
     */
    fun observeForDetail(id: String): Flow<Song> = flow {
        var local = dao.get(id)?.takeIf {
            SongEntityMapper.jsonToMeta(it.meta)?.type != "podcast"
        }
        if (local != null) {
            val artists = artistRepository.getByIds(SongEntityMapper.jsonToIds(local!!.artistIds))
            emit(SongEntityMapper.toDomain(local!!, artists))
            if (local!!.isFull) return@flow
        }

        val cached = local

        try {
            val response = ApiClient.api.getSong(id)
            if (response.song.meta?.type == "podcast") {
                error("Item $id is a podcast; use PodcastRepository")
            }
            response.song.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            DatabaseUpdater.syncParents(response.song.parents ?: emptyList())
            DatabaseUpdater.song.syncFull(response.song)
            local = dao.get(id)?.takeIf {
                SongEntityMapper.jsonToMeta(it.meta)?.type != "podcast"
            }
            val updated = local
            if (updated != null && updated != cached) {
                val artists = artistRepository.getByIds(SongEntityMapper.jsonToIds(updated.artistIds))
                emit(SongEntityMapper.toDomain(updated, artists))
            } else if (updated == null && cached == null) {
                error("Detail data unavailable for id=$id")
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (local == null) throw error
            // The cached Mini was already emitted and remains valid for offline detail.
        }
    }

    //==================================================
    // Home
    //==================================================

    suspend fun getTopSongs(): List<Song> {

        return try {

            // Request only Songs; Podcasts use the same endpoint with t=podcast.
            val dto = ApiClient.api.getTopSongs(type = "song")

            dto.forEach { song ->
                song.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
                DatabaseUpdater.syncParents(song.parents ?: emptyList())
            }

            dto.forEach {DatabaseUpdater.song.syncMini(it)}

            getByIds(
                dto.mapNotNull {
                    it.id
                }
            )

        }

        catch (_: Exception) {

            getAll()

        }

    }

    /** Fetches one 20-item Top Songs page; the API's extra row only signals hasMore. */
    suspend fun getTopSongsPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): SongPageResult {
        require(page >= 1)
        val response = try {
            ApiClient.api.getTopSongs(
                pageNumber = page,
                perPage = pageSize,
                type = "song"
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            // Keep the first Home page usable offline; later pages remain retryable.
            if (page != 1) throw error
            val cached = getTopSongs()
            return SongPageResult(
                items = cached.take(pageSize),
                hasMore = cached.size > pageSize
            )
        }
        val hasMore = response.size > pageSize
        val pageItems = response.take(pageSize)

        pageItems.forEach { song ->
            song.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            DatabaseUpdater.syncParents(song.parents ?: emptyList())
        }
        pageItems.forEach { DatabaseUpdater.song.syncMini(it) }

        return SongPageResult(
            items = getByIds(pageItems.mapNotNull { it.id }),
            hasMore = hasMore
        )
    }

    /** Fetches one ordered page from /song/latest; Podcast records are excluded by the API. */
    suspend fun getLatestSongsPage(page: Int, pageSize: Int = PageResult.PAGE_SIZE): SongPageResult {
        require(page >= 1)
        val response = try {
            ApiClient.api.getLatestSongs(pageNumber = page, perPage = pageSize, type = "song")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (page != 1) throw error
            val cached = getLatestSongs()
            return SongPageResult(cached.take(pageSize), cached.size > pageSize)
        }
        val hasMore = response.size > pageSize
        val items = response.take(pageSize)
        items.forEach { song ->
            song.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            DatabaseUpdater.syncParents(song.parents ?: emptyList())
        }
        items.forEach { DatabaseUpdater.song.syncMini(it) }
        return SongPageResult(getByIds(items.mapNotNull { it.id }), hasMore)
    }

    suspend fun getLatestSongs(): List<Song> {
        return try {
            // Request only Songs; Podcasts use the same endpoint with t=podcast.
            val dto = ApiClient.api.getLatestSongs(type = "song")

            dto.forEach { song ->
                song.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
                DatabaseUpdater.syncParents(song.parents ?: emptyList())
            }

            dto.forEach { DatabaseUpdater.song.syncMini(it) }

            getByIds(dto.mapNotNull { it.id })
        } catch (_: Exception) {
            getAll()
        }
    }

    //==================================================

    suspend fun getAll(): List<Song> {

        return dao.getAll()
            .filter { SongEntityMapper.jsonToMeta(it.meta)?.type != "podcast" }
            .map { entity ->

            val artists =
                artistRepository.getByIds(
                    SongEntityMapper.jsonToIds(entity.artistIds)
                )

            SongEntityMapper.toDomain(
                entity,
                artists
            )
        }

    }

    suspend fun getByIds(
        ids: List<String>,
        requireFull: Boolean = false
    ): List<Song> {
        if (ids.isEmpty()) return emptyList()

        if (requireFull) {
            return ids.map { id ->
                var entity = dao.get(id)?.takeIf {
                    SongEntityMapper.jsonToMeta(it.meta)?.type != "podcast"
                }
                if (entity?.isFull != true) {
                    val response = try {
                        ApiClient.api.getSong(id)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        if (entity?.isFull != true) {
                            throw IllegalStateException("Full song metadata unavailable for id=$id", error)
                        }
                        null
                    }
                    if (response != null) {
                        if (response.song.meta?.type == "podcast") {
                            error("Item $id is a podcast; use PodcastRepository")
                        }
                        response.song.artists?.forEach {
                            DatabaseUpdater.artist.syncMini(it.toArtistDto())
                        }
                        DatabaseUpdater.syncParents(response.song.parents ?: emptyList())
                        DatabaseUpdater.song.syncFull(response.song)
                        entity = dao.get(id)?.takeIf {
                            SongEntityMapper.jsonToMeta(it.meta)?.type != "podcast"
                        }
                    }
                }
                val full = entity?.takeIf { it.isFull }
                    ?: error("Full song metadata unavailable for id=$id")
                val artists = artistRepository.getByIds(
                    SongEntityMapper.jsonToIds(full.artistIds)
                )
                SongEntityMapper.toDomain(full, artists)
            }
        }

        val map = dao.getByIds(ids)
            .filter { SongEntityMapper.jsonToMeta(it.meta)?.type != "podcast" }
            .associateBy { it.id }
        return ids.mapNotNull { id ->
            val entity = map[id] ?: return@mapNotNull null
            val artists = artistRepository.getByIds(
                SongEntityMapper.jsonToIds(entity.artistIds)
            )
            SongEntityMapper.toDomain(entity, artists)
        }
    }

    // Sync

    suspend fun sync(
        list: List<SongDto>
    ) {
        list.forEach {
            DatabaseUpdater.song.syncMini(it)
        }
    }
}
