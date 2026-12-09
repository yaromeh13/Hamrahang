package ir.hamrahang.tv.data.podcast

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.Flow
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.DatabaseUpdater
import ir.hamrahang.tv.data.local.PodcastEntityMapper
import ir.hamrahang.tv.data.local.entity.PodcastEntity
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.domain.podcast.Podcast
import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.CancellationException

class PodcastRepository {

    companion object {
        private const val CACHE_TIME =
            3L * 24 * 60 * 60 * 1000
    }

    private val dao =
        DatabaseProvider
            .database()
            .podcastDao()

    private val artistRepository = ArtistRepository()

    suspend fun sync(items: List<PodcastDto>) {
        items.forEach { dto ->
            dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            DatabaseUpdater.syncParents(dto.parents)
            DatabaseUpdater.podcast.syncMini(
                SongDto(
                    id = dto.id,
                    name = dto.name,
                    names = dto.names,
                    artists = dto.artists,
                    parents = dto.parents,
                    meta = dto.meta,
                    sources = dto.sources
                )
            )
        }
    }

    private suspend fun toDomain(entity: PodcastEntity): Podcast {
        val artists = artistRepository.getByIds(
            PodcastEntityMapper.jsonToIds(entity.artistIds)
        )
        return PodcastEntityMapper.toDomain(entity, artists)
    }

    suspend fun getPodcast(id: String): Podcast {

        val local = dao.get(id)

        if (
            local != null &&
            System.currentTimeMillis() - local.updatedAt < CACHE_TIME
        ) {
            return toDomain(local)
        }

        // Song and Podcast use the same API endpoint.
        val response = try {
            ApiClient.api.getSong(id)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            if (local != null) return toDomain(local)
            throw error
        }
        val dto = response.song

        if (dto.meta?.type != "podcast") {
            error("Requested item is not a podcast")
        }

        dto.artists?.forEach {
            DatabaseUpdater.artist.syncMini(it.toArtistDto())
        }

        DatabaseUpdater.syncParents(dto.parents)
        DatabaseUpdater.podcast.syncFull(dto)

        val entity = dao.get(id)
            ?: error("Podcast sync failed")

        return toDomain(entity)
    }

    /**
     * Emits cached detail immediately, then upgrades Mini to Full when possible.
     * A failed upgrade preserves an available Mini for offline detail rendering.
     */
    fun observeForDetail(id: String): Flow<Podcast> = flow {
        var local = dao.get(id)
        if (local != null) {
            emit(toDomain(local!!))
            if (local!!.isFull) return@flow
        }

        val cached = local

        try {
            val dto = ApiClient.api.getSong(id).song
            if (dto.meta?.type != "podcast") error("Item $id is not a podcast")
            dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
            DatabaseUpdater.syncParents(dto.parents)
            DatabaseUpdater.podcast.syncFull(dto)
            local = dao.get(id)
            val updated = local
            if (updated != null && updated != cached) emit(toDomain(updated))
            else if (updated == null && cached == null) error("Detail data unavailable for id=$id")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (local == null) throw error
            // Keep the Mini emitted above; Full is an optional detail enhancement.
        }
    }

    /**
     * Refresh the dedicated podcast feed into the Podcast Room table, then
     * return the complete local collection in API ordering. The UI remains
     * Room-backed and does not paginate this local list.
     */
    suspend fun getLatestPodcasts(): List<Podcast> {
        try {
            ApiClient.api.getLatestSongs(type = "podcast").forEach { dto ->
                if (dto.meta?.type != "podcast") return@forEach
                dto.artists?.forEach { DatabaseUpdater.artist.syncMini(it.toArtistDto()) }
                DatabaseUpdater.syncParents(dto.parents)
                DatabaseUpdater.podcast.syncMini(dto)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            // Keep the locally cached podcast collection available offline.
        }

        return dao.getAll()
            .asSequence()
            .filter { PodcastEntityMapper.jsonToMeta(it.meta)?.type == "podcast" }
            .sortedWith(
                compareByDescending<PodcastEntity> {
                    PodcastEntityMapper.jsonToMeta(it.meta)?.rls.orEmpty()
                }.thenByDescending {
                    PodcastEntityMapper.jsonToMeta(it.meta)?.act ?: 0
                }.thenByDescending {
                    it.id
                }
            )
            .toList()
            .map { toDomain(it) }
    }

    suspend fun getAll(): List<Podcast> {
        return dao.getAll().map { toDomain(it) }
    }

    suspend fun getByIds(
        ids: List<String>,
        requireFull: Boolean = false
    ): List<Podcast> {
        if (ids.isEmpty()) return emptyList()

        if (requireFull) {
            return ids.map { id ->
                var entity = dao.get(id)
                if (entity?.isFull != true) {
                    val dto = try {
                        ApiClient.api.getSong(id).song
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        if (entity?.isFull != true) {
                            throw IllegalStateException("Full podcast metadata unavailable for id=$id", error)
                        }
                        null
                    }
                    if (dto != null) {
                        if (dto.meta?.type != "podcast") {
                            error("Item $id is not a podcast")
                        }
                        dto.artists?.forEach {
                            DatabaseUpdater.artist.syncMini(it.toArtistDto())
                        }
                        DatabaseUpdater.syncParents(dto.parents)
                        DatabaseUpdater.podcast.syncFull(dto)
                        entity = dao.get(id)
                    }
                }
                toDomain(entity?.takeIf { it.isFull }
                    ?: error("Full podcast metadata unavailable for id=$id"))
            }
        }

        val map = dao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { id -> map[id]?.let { toDomain(it) } }
    }
}