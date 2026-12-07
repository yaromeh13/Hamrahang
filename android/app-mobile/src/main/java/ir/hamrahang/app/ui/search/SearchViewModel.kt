package ir.hamrahang.app.ui.search

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.search.SearchCoordinator
import ir.hamrahang.tv.data.search.SearchDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ir.hamrahang.tv.data.taxonomy.TaxonomyRepository
import ir.hamrahang.tv.data.auth.AuthSessionStore

data class SearchState(
    val data: SearchDto? = null,
    val lives: List<LiveItem> = emptyList(),
    val contentLoading: Boolean = false,
    val livesLoading: Boolean = false,
    val contentFailed: Boolean = false,
    val livesFailed: Boolean = false,
    val hasMore: Map<String, Boolean> = emptyMap(),
    val nextPage: Map<String, Int> = emptyMap(),
    val loadingTypes: Set<String> = emptySet(),
    val pageFailed: Set<String> = emptySet()
) {
    val loading: Boolean get() = contentLoading || livesLoading
    val failed: Boolean get() = contentFailed || livesFailed
}

/** Mobile adapter around the UI-independent Core search coordinator. */
class SearchViewModel : ViewModel() {
    private val coordinator = SearchCoordinator(viewModelScope)

    private val mutableState = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = mutableState.asStateFlow()

    private var query: String? = null
    private var requestGeneration = 0

    init {
        viewModelScope.launch {
            coordinator.state.collect { shared ->
                mutableState.value = SearchState(
                    data = shared.content,
                    lives = shared.lives,
                    contentLoading = shared.contentLoading,
                    livesLoading = shared.liveLoading,
                    contentFailed = shared.contentFailed,
                    livesFailed = shared.liveFailed,
                    hasMore = shared.hasMore,
                    nextPage = shared.nextPage,
                    loadingTypes = shared.pageLoading,
                    pageFailed = shared.pageFailed
                )
            }
        }
    }

    /** Holds one submitted query across tab changes and view recreation. */
    fun start(value: String, context: Context) {
        val term = value.trim()
        if (term.isEmpty() || query == term) return
        query = term
        val request = ++requestGeneration
        val appContext = context.applicationContext
        viewModelScope.launch {
            val loggedIn = AuthSessionStore.isLoggedIn(appContext)
            val token = if (loggedIn) AuthSessionStore.accessToken(appContext) else null
            if (request != requestGeneration) return@launch
            if (loggedIn) {
                // A missing/unreadable account token must never switch to guest Room data.
                coordinator.search(term, authorization = token?.takeIf { it.isNotBlank() }?.let { "Bearer $it" })
            } else {
                val language = appContext.resources.configuration.locale?.language ?: "en"
                val profile = withContext(Dispatchers.IO) {
                    TaxonomyRepository.profileAffinity(appContext, language)
                }
                if (request != requestGeneration) return@launch
                coordinator.search(term, profile.genreOptions, profile.genres, modeAffinity = profile.modes)
            }
        }
    }

    /** Retries only the failed initial source(s), retaining successful results. */
    /** Opens the existing See All result flow for a selected Genre or Mode. */
    fun startTaxonomy(type: String, id: Int, context: Context) {
        query = null
        val request = ++requestGeneration
        val appContext = context.applicationContext
        viewModelScope.launch {
            val loggedIn = AuthSessionStore.isLoggedIn(appContext)
            val token = if (loggedIn) AuthSessionStore.accessToken(appContext) else null
            if (request != requestGeneration) return@launch
            if (loggedIn) {
                // Preserve account identity even when its access token is unavailable.
                coordinator.searchTaxonomy(
                    type, id,
                    authorization = token?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
                )
            } else {
                val language = appContext.resources.configuration.locale?.language ?: "en"
                val profile = withContext(Dispatchers.IO) {
                    TaxonomyRepository.profileAffinity(appContext, language)
                }
                if (request != requestGeneration) return@launch
                coordinator.searchTaxonomy(type, id, profile.genreOptions, profile.genres, modeAffinity = profile.modes)
            }
        }
    }

    fun retry() = coordinator.retryInitial()

    fun loadMore(type: String) = coordinator.loadMore(type)

    fun reset() {
        requestGeneration++
        query = null
        coordinator.reset()
    }
}
