package ir.hamrahang.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.search.SearchDto
import ir.hamrahang.tv.data.search.SearchRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchState(
    val data: SearchDto? = null,
    val lives: List<LiveItem> = emptyList(),
    val contentLoading: Boolean = false,
    val livesLoading: Boolean = false,
    val failed: Boolean = false,
    val hasMore: Map<String, Boolean> = emptyMap(),
    val nextPage: Map<String, Int> = emptyMap(),
    val loadingTypes: Set<String> = emptySet()
) {
    val loading: Boolean get() = contentLoading || livesLoading
}

/** Holds the results of one submitted query, so tabs and rotation do not request again. */
class SearchViewModel : ViewModel() {

    private val mutableState = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = mutableState.asStateFlow()

    private var query: String? = null
    private var job: Job? = null

    fun start(value: String) {
        if (query == value) return
        query = value
        load(value)
    }

    fun retry() {
        query?.let(::load)
    }

    private fun load(value: String) {
        job?.cancel()
        mutableState.value = SearchState(contentLoading = true, livesLoading = true)
        job = viewModelScope.launch {
            // Both requests run together; a slow or failed one does not hold back the other.
            launch {
                try {
                    val found = SearchRepository().search(value).search
                    val pagination = found.pagination.orEmpty()
                    mutableState.update {
                        it.copy(
                            data = found,
                            contentLoading = false,
                            hasMore = pagination.mapValues { entry -> entry.value.has_more },
                            nextPage = pagination.mapValues { entry -> entry.value.page + 1 }
                        )
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    android.util.Log.w(TAG, "Search failed", error)
                    mutableState.update { it.copy(contentLoading = false, failed = true) }
                }
            }
            launch {
                try {
                    val found = LiveRepository().search(value)
                    mutableState.update { it.copy(lives = found, livesLoading = false) }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    android.util.Log.w(TAG, "Live search failed", error)
                    mutableState.update { it.copy(livesLoading = false, failed = true) }
                }
            }
        }
    }

    fun loadMore(type: String) {
        val currentQuery = query ?: return
        val current = mutableState.value
        if (current.hasMore[type] != true || type in current.loadingTypes) return
        val page = current.nextPage[type] ?: 2
        mutableState.update { it.copy(loadingTypes = it.loadingTypes + type) }
        viewModelScope.launch {
            try {
                if (type == "live") {
                    val nextPageResult = LiveRepository().searchPage(currentQuery, page)
                    if (query != currentQuery) return@launch
                    mutableState.update { state ->
                        state.copy(
                            lives = (state.lives + nextPageResult.items).distinctBy { it.id },
                            hasMore = state.hasMore + (type to nextPageResult.hasMore),
                            nextPage = state.nextPage + (type to (page + 1)),
                            loadingTypes = state.loadingTypes - type
                        )
                    }
                } else {
                    val response = SearchRepository().search(currentQuery, type, page).search
                    if (query != currentQuery) return@launch
                    mutableState.update { state ->
                        state.copy(
                            data = mergeSearchData(state.data, response, type),
                            hasMore = state.hasMore + (type to (response.pagination?.get(type)?.has_more == true)),
                            nextPage = state.nextPage + (type to ((response.pagination?.get(type)?.page ?: page) + 1)),
                            loadingTypes = state.loadingTypes - type
                        )
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.util.Log.w(TAG, "Search page failed: $type", error)
                mutableState.update { it.copy(loadingTypes = it.loadingTypes - type, failed = true) }
            }
        }
    }

    private fun mergeSearchData(old: SearchDto?, page: SearchDto, type: String): SearchDto {
        val current = old ?: SearchDto()
        fun <T> append(a: List<T>?, b: List<T>?, id: (T) -> String?): List<T> {
            val result = LinkedHashMap<String, T>()
            (a.orEmpty() + b.orEmpty()).forEachIndexed { index, item ->
                val key = id(item) ?: "#$index"
                result[key] = item
            }
            return result.values.toList()
        }
        return when (type) {
            "song" -> current.copy(songs = append(current.songs, page.songs) { it.id })
            "podcast" -> current.copy(podcasts = append(current.podcasts, page.podcasts) { it.id })
            "video" -> current.copy(videos = append(current.videos, page.videos) { it.id })
            "musicvideo" -> current.copy(musicvideos = append(current.musicvideos, page.musicvideos) { it.id })
            "artist" -> current.copy(artists = append(current.artists, page.artists) { it.id })
            "album" -> current.copy(albums = append(current.albums, page.albums) { it.id })
            else -> current
        }
    }

    private companion object {
        const val TAG = "SearchViewModel"
    }
}
