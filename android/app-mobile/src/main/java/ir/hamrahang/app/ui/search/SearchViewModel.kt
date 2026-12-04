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
    val failed: Boolean = false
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
                    mutableState.update { it.copy(data = found, contentLoading = false) }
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

    private companion object {
        const val TAG = "SearchViewModel"
    }
}
