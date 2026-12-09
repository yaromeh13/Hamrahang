package ir.hamrahang.tv.data.live

import com.google.gson.Gson
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.search.SearchApiContract
import ir.hamrahang.tv.data.local.entity.OwnerEntity
import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.CancellationException

data class LiveSearchPage(
    val items: List<LiveItem>,
    val hasMore: Boolean
)

class LiveRepository {
    private val liveDao = DatabaseProvider.database().liveDao()
    private val ownerDao = DatabaseProvider.database().ownerDao()
    private val gson = Gson()

    suspend fun getCached(): List<LiveItem> =
        liveDao.getAll().map(LiveEntityMapper::toDomain)

    /**
     * Emits a cached Mini/Full Live immediately, then attempts a Full upgrade.
     * Unlike resolveByIds (playback), failure to upgrade does not reject cached Mini detail.
     */
    fun observeForDetail(id: String): Flow<LiveItem> = flow {
        var local = liveDao.get(id)
        if (local != null) {
            emit(LiveEntityMapper.toDomain(local!!))
            if (local!!.isFull) return@flow
        }

        val cached = local

        try {
            val numericId = id.toLongOrNull()
                ?: throw IllegalArgumentException("Invalid Live ID: $id")
            val resolved = ApiClient.api.resolveLives(
                body = ResolveLivesRequest(listOf(numericId))
            )
            cacheResolved(resolved)
            local = liveDao.get(id)
            val updated = local
            if (updated != null && updated != cached) emit(LiveEntityMapper.toDomain(updated))
            else if (updated == null && cached == null) error("Detail data unavailable for id=$id")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (local == null) throw error
            // The Mini already emitted remains a valid offline Detail representation.
        }
    }

    /**
     * Search uses the same web search endpoint as the admin/web client.
     * Search results are upserted only; they must never evict unrelated cached lives.
     */
    suspend fun search(query: String, page: Int = SearchApiContract.FIRST_PAGE): List<LiveItem> =
        searchPage(query, page).items

    suspend fun searchPage(
        query: String,
        page: Int = SearchApiContract.FIRST_PAGE,
        taxonomyType: String? = null,
        taxonomyId: Int? = null,
        authorization: String? = null
    ): LiveSearchPage {
        val term = query.trim()
        if (term.isEmpty() && taxonomyId == null) return LiveSearchPage(emptyList(), false)

        val response = ApiClient.api.searchLives(
            query = term,
            pageNumber = page,
            taxonomyType = taxonomyType,
            taxonomyId = taxonomyId,
            taxonomyScope = if (taxonomyType == "genre") "tree" else null,
            authorization = authorization
        )
        val cards = response.search.lives.orEmpty()
        val now = System.currentTimeMillis()

        // Only ask the full-card resolver for search results that are not full
        // and do not already have a complete local copy.
        val cardIds = cards.mapNotNull { it.id }
        val localById = if (cardIds.isEmpty()) {
            emptyMap()
        } else {
            liveDao.getByIds(cardIds).associateBy { it.id }
        }
        val needsResolve = cards.filter { dto ->
            val id = dto.id
            !dto.isFullCard && (id == null || localById[id]?.isFull != true)
        }.mapNotNull { it.id?.toLongOrNull() }.distinct()

        val resolvedById = if (needsResolve.isNotEmpty()) {
            try {
                ApiClient.api.resolveLives(
                    body = ResolveLivesRequest(needsResolve)
                ).associateBy { it.id }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                emptyMap()
            }
        } else {
            emptyMap()
        }

        val entities = cards.mapIndexedNotNull { index, searchDto ->
            val id = searchDto.id ?: return@mapIndexedNotNull null
            val local = localById[id] ?: liveDao.get(id)
            val dto = if (searchDto.isFullCard) {
                searchDto
            } else {
                resolvedById[id] ?: searchDto
            }
            syncOwner(dto, now)
            // Search ranking must not rewrite the default Live-page ordering.
            val cachePosition = local?.position ?: (Int.MAX_VALUE - 100 + index)
            LiveEntityMapper.merge(
                old = local,
                dto = dto,
                position = cachePosition,
                updatedAt = now,
                isFull = dto.isFullCard
            )
        }

        if (entities.isNotEmpty()) liveDao.upsertAll(entities)
        return LiveSearchPage(
            items = getByIds(cards.mapNotNull { it.id }),
            hasMore = response.search.pagination?.get("live")?.has_more == true
        )
    }

    suspend fun resolveByIds(ids: List<String>): List<LiveItem> {
        val requested = ids.distinct()
        if (requested.isEmpty()) return emptyList()

        val cached = liveDao.getByIds(requested).associateBy { it.id }
        val missing = requested.filter { cached[it]?.isFull != true }
        if (missing.isNotEmpty()) {
            val numericIds = missing.mapNotNull { it.toLongOrNull() }.distinct()
            if (numericIds.size != missing.size) {
                throw IllegalStateException(
                    "Cannot resolve Live items with non-numeric IDs: " +
                        missing.filter { it.toLongOrNull() == null }.joinToString()
                )
            }
            try {
                val resolved = ApiClient.api.resolveLives(
                    body = ResolveLivesRequest(numericIds)
                )
                cacheResolved(resolved)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                // A cached Mini card is not sufficient for playback; only a Full copy is an offline fallback.
                val fullIds = liveDao.getByIds(missing)
                    .filter { it.isFull }
                    .map { it.id }
                    .toSet()
                val unresolved = missing.filterNot { it in fullIds }
                if (unresolved.isNotEmpty()) {
                    throw IllegalStateException(
                        "Unable to resolve Full Live items: " + unresolved.joinToString(),
                        error
                    )
                }
            }
        }

        val resolved = liveDao.getByIds(requested).associateBy { it.id }
        val unresolved = requested.filter { resolved[it]?.isFull != true }
        if (unresolved.isNotEmpty()) {
            throw IllegalStateException(
                "Live resolver did not return Full playable items: " + unresolved.joinToString()
            )
        }

        // Preserve the caller's requested order (including repeated IDs).
        return requested.map { id ->
            LiveEntityMapper.toDomain(checkNotNull(resolved[id]))
        }
    }

    suspend fun cacheResolved(items: List<LiveDto>) {
        if (items.isEmpty()) return
        val now = System.currentTimeMillis()
        val entities = items.mapNotNull { dto ->
            val id = dto.id ?: return@mapNotNull null
            syncOwner(dto, now)
            val old = liveDao.get(id)
            LiveEntityMapper.merge(
                old = old,
                dto = dto,
                position = old?.position ?: (Int.MAX_VALUE - 10),
                updatedAt = now,
                isFull = dto.isFullCard
            )
        }
        if (entities.isNotEmpty()) liveDao.upsertAll(entities)
    }

    suspend fun getByIds(ids: List<String>): List<LiveItem> {
        if (ids.isEmpty()) return emptyList()
        val cached = liveDao.getByIds(ids).associateBy { it.id }
        return ids.mapNotNull { id -> cached[id]?.let(LiveEntityMapper::toDomain) }
    }

    suspend fun refresh(): List<LiveItem> {
        val remote = ApiClient.api.getLatestLives()
        val now = System.currentTimeMillis()

        // Resolve incomplete latest cards in one request, but retain a complete
        // offline copy if the resolver is temporarily unavailable.
        val ids = remote.mapNotNull { it.id }
        val localById = if (ids.isEmpty()) {
            emptyMap()
        } else {
            liveDao.getByIds(ids).associateBy { it.id }
        }
        val needsResolve = remote.filter { dto ->
            val id = dto.id
            !dto.isFullCard && (id == null || localById[id]?.isFull != true)
        }.mapNotNull { it.id?.toLongOrNull() }.distinct()

        val resolvedById = if (needsResolve.isNotEmpty()) {
            try {
                ApiClient.api.resolveLives(
                    body = ResolveLivesRequest(needsResolve)
                ).associateBy { it.id }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                emptyMap()
            }
        } else {
            emptyMap()
        }

        val entities = remote.mapIndexedNotNull { index, remoteDto ->
            val id = remoteDto.id ?: return@mapIndexedNotNull null
            val local = localById[id]
            val dto = if (remoteDto.isFullCard) {
                remoteDto
            } else {
                resolvedById[id] ?: remoteDto
            }
            syncOwner(dto, now)
            LiveEntityMapper.merge(
                old = local,
                dto = dto,
                position = index,
                updatedAt = now,
                isFull = dto.isFullCard
            )
        }

        if (entities.isNotEmpty()) {
            liveDao.upsertAll(entities)
            liveDao.deleteExcept(entities.map { it.id })
        } else {
            // An empty server response is authoritative for the latest-list refresh only.
            liveDao.clear()
        }

        return getCached()
    }

    private suspend fun syncOwner(dto: LiveDto, now: Long) {
        val owners = buildList {
            dto.owner?.let(::add)
            dto.sources.orEmpty().mapNotNull { it.owner }.forEach(::add)
        }.distinctBy { it.id }

        owners.forEach { owner ->
            ownerDao.upsert(
                OwnerEntity(
                    id = owner.id,
                    name = owner.name?.takeIf { it.isNotBlank() }
                        ?: "User #${owner.id}",
                    meta = owner.meta?.let { gson.toJson(it) } ?: "{}",
                    updatedAt = now
                )
            )
        }
    }
}
