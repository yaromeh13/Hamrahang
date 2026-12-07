package ir.hamrahang.tv.data.search

import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.taxonomy.TaxonomyOption
import ir.hamrahang.tv.data.taxonomy.TaxonomyRelations
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.currentCoroutineContext

/**
 * UI-independent state and orchestration for the shared Mobile and TV Search screens.
 *
 * The coordinator owns request lifecycle, independent Content/Live failures, paging cursors,
 * duplicate prevention and ID-based page merging. Apps remain responsible for presentation
 * models, adapters, rows, tabs and focus.
 */
data class SearchCoordinatorState(
    val content: SearchDto? = null,
    val lives: List<LiveItem> = emptyList(),
    val contentLoading: Boolean = false,
    val liveLoading: Boolean = false,
    val contentFailed: Boolean = false,
    val liveFailed: Boolean = false,
    val pageLoading: Set<String> = emptySet(),
    val pageFailed: Set<String> = emptySet(),
    val hasMore: Map<String, Boolean> = emptyMap(),
    val nextPage: Map<String, Int> = emptyMap(),
    val taxonomyType: String? = null,
    val taxonomyId: Int? = null
) {
    val loading: Boolean get() = contentLoading || liveLoading
}

class SearchCoordinator(
    private val scope: CoroutineScope,
    private val searchRepository: SearchRepository = SearchRepository(),
    private val liveRepository: LiveRepository = LiveRepository()
) {
    private val mutableState = MutableStateFlow(SearchCoordinatorState())
    val state: StateFlow<SearchCoordinatorState> = mutableState.asStateFlow()

    private var currentQuery: String? = null
    private var currentTaxonomyType: String? = null
    private var currentTaxonomyId: Int? = null
    private var currentGenreBranchIds: Set<Int> = emptySet()
    private var currentGenreAffinity: Map<Int, Double> = emptyMap()
    private var currentAuthorization: String? = null
    private var generation = 0
    private var contentJob: Job? = null
    private var liveJob: Job? = null
    private val pageJobs = mutableMapOf<String, Job>()

    fun search(
        query: String,
        genreOptions: List<TaxonomyOption> = emptyList(),
        genreAffinity: Map<Int, Double> = emptyMap(),
        authorization: String? = null
    ) {
        val term = query.trim()
        if (term.isEmpty()) {
            reset()
            return
        }
        if (currentQuery == term) return

        currentGenreBranchIds = genreOptions.mapTo(mutableSetOf(), TaxonomyOption::id)
        currentGenreAffinity = genreAffinity
        currentAuthorization = authorization
        startSearch(term, null, null)
    }

    /** Search all content assigned to one server-owned Genre or Mode ID. */
    fun searchTaxonomy(
        type: String,
        id: Int,
        genreOptions: List<TaxonomyOption> = emptyList(),
        genreAffinity: Map<Int, Double> = emptyMap(),
        authorization: String? = null
    ) {
        require(type == "genre" || type == "mode") { "Unsupported taxonomy type: $type" }
        require(id > 0) { "Taxonomy ID must be positive" }
        if (currentQuery == "" && currentTaxonomyType == type && currentTaxonomyId == id) return
        currentGenreBranchIds = if (type == "genre") {
            (TaxonomyRelations.descendantsOf(genreOptions, id).map(TaxonomyOption::id) + id).toSet()
        } else emptySet()
        currentGenreAffinity = if (type == "genre") genreAffinity else emptyMap()
        currentAuthorization = authorization
        startSearch("", type, id)
    }

    private fun startSearch(query: String, taxonomyType: String?, taxonomyId: Int?) {
        cancelRequests()
        generation++
        currentQuery = query
        currentTaxonomyType = taxonomyType
        currentTaxonomyId = taxonomyId
        mutableState.value = SearchCoordinatorState(
            contentLoading = true,
            liveLoading = true,
            taxonomyType = taxonomyType,
            taxonomyId = taxonomyId
        )
        requestContent(query, generation)
        requestLive(query, generation)
    }

    /** Retry only the initial source(s) that failed; successful data is retained. */
    fun retryInitial() {
        val term = currentQuery ?: return
        val snapshot = mutableState.value
        val retryContent = snapshot.contentFailed && !snapshot.contentLoading
        val retryLive = snapshot.liveFailed && !snapshot.liveLoading
        if (!retryContent && !retryLive) return

        val token = generation
        if (retryContent) requestContent(term, token)
        if (retryLive) requestLive(term, token)
    }

    /** Reset to idle and cancel every request without touching SearchHistoryStore. */
    fun reset() {
        generation++
        cancelRequests()
        currentQuery = null
        currentTaxonomyType = null
        currentTaxonomyId = null
        currentGenreBranchIds = emptySet()
        currentGenreAffinity = emptyMap()
        currentAuthorization = null
        mutableState.value = SearchCoordinatorState()
    }

    fun loadMore(type: String) {
        val term = currentQuery ?: return
        val snapshot = mutableState.value
        if (snapshot.hasMore[type] != true || type in snapshot.pageLoading) return
        if (type !in PAGED_TYPES) return

        val page = snapshot.nextPage[type] ?: (SearchApiContract.FIRST_PAGE + 1)
        val token = generation
        mutableState.update {
            it.copy(
                pageLoading = it.pageLoading + type,
                pageFailed = it.pageFailed - type
            )
        }

        val pageJob = scope.launch(start = CoroutineStart.LAZY) {
            try {
                if (type == LIVE_TYPE) {
                    val response = liveRepository.searchPage(
                        term, page, currentTaxonomyType, currentTaxonomyId, currentAuthorization
                    )
                    if (!isCurrent(term, token)) return@launch
                    mutableState.update { current ->
                        current.copy(
                            lives = rankLives(appendUnique(current.lives, response.items) { it.id }),
                            hasMore = current.hasMore + (type to response.hasMore),
                            nextPage = current.nextPage + (type to (page + 1))
                        )
                    }
                } else {
                    val response = searchRepository.search(
                        term, type, page, currentTaxonomyType, currentTaxonomyId, currentAuthorization
                    ).search
                    if (!isCurrent(term, token)) return@launch
                    val pagination = response.pagination?.get(type)
                    mutableState.update { current ->
                        current.copy(
                            content = mergeSearchData(current.content, response),
                            hasMore = current.hasMore + (type to (pagination?.has_more == true)),
                            nextPage = current.nextPage + (type to ((pagination?.page ?: page) + 1))
                        )
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (isCurrent(term, token)) {
                    mutableState.update { it.copy(pageFailed = it.pageFailed + type) }
                }
            } finally {
                if (isCurrent(term, token)) {
                    mutableState.update { it.copy(pageLoading = it.pageLoading - type) }
                }
                if (pageJobs[type] === currentCoroutineContext()[Job]) pageJobs.remove(type)
            }
        }
        pageJobs[type] = pageJob
        pageJob.start()
    }

    private fun requestContent(query: String, token: Int) {
        contentJob?.cancel()
        mutableState.update { it.copy(contentLoading = true, contentFailed = false) }
        contentJob = scope.launch {
            try {
                val response = searchRepository.search(
                    query = query,
                    taxonomyType = currentTaxonomyType,
                    taxonomyId = currentTaxonomyId,
                    authorization = currentAuthorization
                ).search
                if (!isCurrent(query, token)) return@launch
                mutableState.update { current ->
                    val pagination = response.pagination.orEmpty()
                    current.copy(
                        content = rankSearchData(response),
                        hasMore = current.hasMore + pagination.mapValues { it.value.has_more },
                        nextPage = current.nextPage + pagination.mapValues { it.value.page + 1 }
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (isCurrent(query, token)) {
                    mutableState.update { it.copy(contentFailed = true) }
                }
            } finally {
                if (isCurrent(query, token)) {
                    mutableState.update { it.copy(contentLoading = false) }
                }
            }
        }
    }

    private fun requestLive(query: String, token: Int) {
        liveJob?.cancel()
        mutableState.update { it.copy(liveLoading = true, liveFailed = false) }
        liveJob = scope.launch {
            try {
                val response = liveRepository.searchPage(
                    query, SearchApiContract.FIRST_PAGE, currentTaxonomyType, currentTaxonomyId, currentAuthorization
                )
                if (!isCurrent(query, token)) return@launch
                mutableState.update { current ->
                    current.copy(
                        lives = rankLives(response.items),
                        hasMore = current.hasMore + (LIVE_TYPE to response.hasMore),
                        nextPage = current.nextPage + (LIVE_TYPE to (SearchApiContract.FIRST_PAGE + 1))
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (isCurrent(query, token)) {
                    mutableState.update { it.copy(liveFailed = true) }
                }
            } finally {
                if (isCurrent(query, token)) {
                    mutableState.update { it.copy(liveLoading = false) }
                }
            }
        }
    }

    private fun isCurrent(query: String, token: Int): Boolean =
        currentQuery == query && generation == token

    private fun cancelRequests() {
        contentJob?.cancel()
        liveJob?.cancel()
        contentJob = null
        liveJob = null
        pageJobs.values.forEach { it.cancel() }
        pageJobs.clear()
    }

    /** Personalize Genre-tree browsing and text results without overriding text relevance. */
    private fun rankSearchData(data: SearchDto): SearchDto {
        val genreBrowse = currentTaxonomyType == "genre"
        val textSearch = !currentQuery.isNullOrBlank()
        if ((!genreBrowse && !textSearch) || currentGenreAffinity.isEmpty()) return data
        return data.copy(
            artists = rankByGenre(data.artists, { it.meta?.gnr }, { it.name }),
            albums = rankByGenre(data.albums, { it.meta?.gnr }, { it.name }),
            songs = rankByGenre(data.songs, { it.meta?.gnr }, { it.name }),
            musicvideos = rankByGenre(data.musicvideos, { it.meta?.gnr }, { it.name }),
            podcasts = rankByGenre(data.podcasts, { it.meta?.gnr }, { it.name }),
            videos = rankByGenre(data.videos, { it.meta?.gnr }, { it.name }),
            lives = rankByGenre(data.lives, { it.meta?.gnr }, { it.name })
        )
    }

    private fun rankLives(items: List<LiveItem>): List<LiveItem> {
        val genreBrowse = currentTaxonomyType == "genre"
        val textSearch = !currentQuery.isNullOrBlank()
        if ((!genreBrowse && !textSearch) || currentGenreAffinity.isEmpty()) return items
        return rankByGenre(items, { it.meta?.gnr }, { it.name }) ?: items
    }

    private fun <T> rankByGenre(
        items: List<T>?,
        tags: (T) -> List<Int>?,
        name: (T) -> String?
    ): List<T>? {
        if (items == null || items.size < 2) return items
        val query = currentQuery.orEmpty().trim()
        val textSearch = query.isNotEmpty()
        return items.withIndex()
            .sortedWith(
                compareBy<IndexedValue<T>> { entry ->
                    if (!textSearch) 0 else {
                        val title = name(entry.value).orEmpty().trim()
                        when {
                            title.equals(query, ignoreCase = true) -> 0
                            title.startsWith(query, ignoreCase = true) -> 1
                            else -> 2
                        }
                    }
                }.thenByDescending { entry ->
                    tags(entry.value).orEmpty()
                        .asSequence()
                        .filter { tagId ->
                            currentTaxonomyType != "genre" || tagId in currentGenreBranchIds
                        }
                        .mapNotNull(currentGenreAffinity::get)
                        .filter { it.isFinite() && it >= 0.0 }
                        .maxOrNull() ?: 0.0
                }.thenBy { it.index }
            )
            .map { it.value }
    }

    private fun mergeSearchData(old: SearchDto?, page: SearchDto): SearchDto {
        val current = old ?: SearchDto()
        return rankSearchData(current.copy(
            artists = appendUnique(current.artists, page.artists) { it.id },
            albums = appendUnique(current.albums, page.albums) { it.id },
            songs = appendUnique(current.songs, page.songs) { it.id },
            musicvideos = appendUnique(current.musicvideos, page.musicvideos) { it.id },
            podcasts = appendUnique(current.podcasts, page.podcasts) { it.id },
            videos = appendUnique(current.videos, page.videos) { it.id },
            lives = appendUnique(current.lives, page.lives) { it.id },
            playlists = appendUnique(current.playlists, page.playlists) {
                it.get("id")?.takeUnless { value -> value.isJsonNull }?.asString
            },
            pagination = current.pagination.orEmpty() + page.pagination.orEmpty()
        ))
    }

    private fun <T> appendUnique(
        old: List<T>?,
        incoming: List<T>?,
        id: (T) -> String?
    ): List<T> {
        val result = LinkedHashMap<String, T>()
        old.orEmpty().forEachIndexed { index, item ->
            result[id(item)?.let { "id:$it" } ?: "old:$index"] = item
        }
        incoming.orEmpty().forEachIndexed { index, item ->
            result[id(item)?.let { "id:$it" } ?: "new:$index"] = item
        }
        return result.values.toList()
    }

    private companion object {
        const val LIVE_TYPE = SearchApiContract.LIVE_TYPE
        val PAGED_TYPES = SearchApiContract.TYPES - SearchApiContract.DEFAULT_TYPE
    }
}
