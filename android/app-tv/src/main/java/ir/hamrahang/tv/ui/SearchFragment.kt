package ir.hamrahang.tv.ui

import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.leanback.widget.BaseGridView
import androidx.leanback.widget.HorizontalGridView
import androidx.leanback.widget.VerticalGridView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ir.hamrahang.tv.MainActivity
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.SearchHistoryStore
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.search.SearchSection
import ir.hamrahang.tv.data.taxonomy.TaxonomyOption
import ir.hamrahang.tv.data.taxonomy.TaxonomyRepository
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.BackgroundManager
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerMedia
import ir.hamrahang.tv.ui.library.TvLibraryCard
import ir.hamrahang.tv.ui.library.TvLibraryGridAdapter
import ir.hamrahang.tv.ui.rows.ContentRowsAdapter
import ir.hamrahang.tv.ui.search.SearchRows
import ir.hamrahang.tv.ui.search.TvTaxonomyDiscoveryView
import ir.hamrahang.tv.ui.search.SearchViewModel
import ir.hamrahang.tv.settings.SettingsManager
import ir.hamrahang.tv.util.displayTitle
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

private data class SearchGridCategory(
    val tabIndex: Int, val id: String, val title: String,
    val cards: List<TvLibraryCard>, val mediaType: MediaType
)

class SearchFragment : Fragment(R.layout.fragment_search) {
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var tabs: List<TextView>
    private lateinit var rows: VerticalGridView
    private var selectedTab = 0
    private var renderedTab = -1
    private var fullData: List<SearchSection> = emptyList()
    private var liveData: List<LiveItem> = emptyList()
    private var categories: List<SearchGridCategory> = emptyList()
    private var allRowsAdapter: ContentRowsAdapter? = null
    private var pendingFocusTab: Int? = null
    private var pendingFocusPosition: Int? = null
    private var activeQuery: String? = null
    private var activeTaxonomyLabel: String? = null
    private var historyFirstFocusable: View? = null
    private val historyChips = linkedMapOf<String, View>()
    private val historyLabels = linkedMapOf<String, TextView>()
    private var historyOrder: List<String> = emptyList()
    private lateinit var discoveryPanel: View
    private lateinit var historyItems: LinearLayout
    private lateinit var historyEmpty: TextView
    private lateinit var tabsScroll: View
    private lateinit var searchFeedback: View
    private lateinit var searchStatus: TextView
    private lateinit var searchRetry: TextView
    private var taxonomyView: TvTaxonomyDiscoveryView? = null
    private var taxonomyGenres: List<TaxonomyOption> = emptyList()
    private var taxonomyModes: List<TaxonomyOption> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val searchInput = view.findViewById<EditText>(R.id.searchInput)
        val searchClear = view.findViewById<TextView>(R.id.searchClear)
        discoveryPanel = view.findViewById(R.id.searchDiscoveryPanel)
        historyItems = view.findViewById(R.id.searchHistoryItems)
        historyEmpty = view.findViewById(R.id.searchHistoryEmpty)
        val taxonomyContainer = view.findViewById<android.widget.FrameLayout>(R.id.searchTaxonomyContainer)
        taxonomyView = TvTaxonomyDiscoveryView(requireContext()) { type, option ->
            submitTaxonomy(type, option)
        }.also { taxonomyContainer.addView(it) }
        tabsScroll = view.findViewById(R.id.searchTabsScroll)
        searchFeedback = view.findViewById(R.id.searchFeedback)
        searchStatus = view.findViewById(R.id.searchStatus)
        searchRetry = view.findViewById(R.id.searchRetry)
        view.findViewById<View>(R.id.searchHistoryClear).setOnClickListener { confirmClearHistory() }
        searchClear.setOnClickListener { resetSearch(searchInput) }
        searchClear.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> { searchInput.requestFocus(); true }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    val target = if (activeQuery == null) {
                        historyFirstFocusable ?: taxonomyView?.firstFocusable
                    } else tabs.firstOrNull { it.visibility == View.VISIBLE }
                    target?.requestFocus() == true
                }
                KeyEvent.KEYCODE_DPAD_CENTER -> searchClear.performClick()
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    if (searchInput.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
                        (activity as? MainActivity)?.onReturnToMenu()
                        true
                    } else {
                        searchInput.requestFocus()
                        true
                    }
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (searchInput.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
                        searchInput.requestFocus()
                        true
                    } else false
                }
                else -> false
            }
        }
        searchRetry.setOnClickListener { viewModel.retryInitial() }
        searchRetry.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                focusFirstResult()
                true
            } else false
        }
        val tabResult = view.findViewById<TextView>(R.id.tabResult)
        tabs = listOf(
            tabResult,
            view.findViewById(R.id.tabTracks),
            view.findViewById(R.id.tabArtists),
            view.findViewById(R.id.tabMusicVideos),
            view.findViewById(R.id.tabPodcasts),
            view.findViewById(R.id.tabVideos),
            view.findViewById(R.id.tabAlbums),
            view.findViewById(R.id.tabTv),
            view.findViewById(R.id.tabRadio)
        )
        rows = view.findViewById(R.id.searchRecycler)
        rows.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || selectedTab == 0 || !SettingsManager.isSearchAutoPaginationEnabled()) return
                val last = (0 until rows.childCount)
                    .mapNotNull { rows.getChildAdapterPosition(rows.getChildAt(it)).takeIf { position -> position >= 0 } }
                    .maxOrNull() ?: return
                val total = rows.adapter?.itemCount ?: return
                if (last >= total - 5) {
                    searchTypeForTab(selectedTab)?.let(viewModel::loadMore)
                }
            }
        })
        rows.apply {
            setNumColumns(1)
            setItemAlignmentOffset(0)
            setItemAlignmentOffsetPercent(0f)
            setWindowAlignmentOffsetPercent(0f)
            setWindowAlignment(BaseGridView.WINDOW_ALIGN_NO_EDGE)
            setItemAlignmentOffsetWithPadding(true)
            clipChildren = false
            clipToPadding = false
        }

        view.findViewById<View>(R.id.searchHeroContainer).visibility = View.GONE
        BackgroundManager.reset()
        searchInput.isFocusable = true
        searchInput.isFocusableInTouchMode = true
        searchInput.setOnFocusChangeListener { _, focused ->
            if (focused) view.findViewById<View>(R.id.searchHeroContainer).visibility = View.GONE
        }
        view.post { searchInput.requestFocus() }
        searchInput.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    if (activeQuery == null) {
                        (historyFirstFocusable ?: taxonomyView?.firstFocusable)?.requestFocus() == true
                    } else { tabResult.requestFocus(); true }
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    if (searchClear.visibility == View.VISIBLE &&
                        searchInput.layoutDirection == View.LAYOUT_DIRECTION_RTL
                    ) {
                        searchClear.requestFocus()
                        true
                    } else {
                        (activity as? MainActivity)?.onReturnToMenu()
                        true
                    }
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (searchClear.visibility == View.VISIBLE &&
                        searchInput.layoutDirection != View.LAYOUT_DIRECTION_RTL
                    ) {
                        searchClear.requestFocus()
                        true
                    } else false
                }
                else -> false
            }
        }
        tabs.forEachIndexed { index, tab ->
            tab.setOnClickListener { selectTab(index) }
            tab.setOnFocusChangeListener { _, focused ->
                if (focused) view.findViewById<View>(R.id.searchHeroContainer).visibility = View.GONE
            }
            tab.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                    if (searchRetry.visibility == View.VISIBLE) {
                        searchRetry.requestFocus()
                    } else {
                        focusFirstResult()
                    }
                    true
                } else false
            }
        }
        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchClear.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                if (s.isNullOrEmpty() && activeQuery != null) {
                    resetSearch(searchInput)
                } else if (activeQuery == null) {
                    renderHistory()
                }
            }
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })
        searchClear.visibility = if (searchInput.text.isNullOrEmpty()) View.GONE else View.VISIBLE
        searchInput.setOnEditorActionListener { input, _, _ ->
            submitSearch(input.text?.toString().orEmpty())
            true
        }
        renderHistory()
        loadTaxonomy()
        updateSearchMode()

        viewLifecycleOwner.lifecycleScope.launch {
            combine(viewModel.result, viewModel.liveResult, viewModel.pagination) { content, lives, _ ->
                content to lives
            }.collect { (content, lives) ->
                fullData = content
                liveData = lives
                categories = buildCategories(content, lives)
                if (selectedTab != 0 && categories.none { it.tabIndex == selectedTab }) selectedTab = 0
                updateTabsVisibility()
                renderSelectedTab()
                refreshSearchFeedback()
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            combine(
                combine(viewModel.contentLoading, viewModel.liveLoading) { content, live -> content || live },
                combine(viewModel.contentFailed, viewModel.liveFailed) { content, live -> content || live },
                combine(viewModel.pageLoading, viewModel.pageFailed) { loading, failed -> loading to failed }
            ) { _, _, _ -> Unit }.collect {
                refreshSearchFeedback()
                renderSelectedTab()
            }
        }
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && isAdded && view != null) loadTaxonomy()
    }

    /** Returns Search results to the idle discovery screen before the Activity exits. */
    fun handleBackPressed(): Boolean {
        if (activeQuery == null) return false
        val input = view?.findViewById<EditText>(R.id.searchInput) ?: return false
        resetSearch(input)
        return true
    }

    private fun loadTaxonomy() {
        viewLifecycleOwner.lifecycleScope.launch {
            val language = resources.configuration.locale?.language ?: "en"
            val loaded = withContext(Dispatchers.IO) {
                val genres = TaxonomyRepository.options(TaxonomyRepository.GENRE, language)
                val modes = TaxonomyRepository.options(TaxonomyRepository.MODE, language)
                genres to modes
            }
            taxonomyGenres = loaded.first
            taxonomyModes = loaded.second
            taxonomyView?.render(taxonomyGenres, taxonomyModes)
        }
    }

    private fun submitTaxonomy(type: String, option: TaxonomyOption) {
        val section = getString(if (type == "genre") ir.hamrahang.core.R.string.Genres else ir.hamrahang.core.R.string.Modes)
        activeQuery = "$section: ${option.name}"
        activeTaxonomyLabel = activeQuery
        selectedTab = 0
        fullData = emptyList()
        liveData = emptyList()
        categories = emptyList()
        rows.adapter = null
        view?.findViewById<EditText>(R.id.searchInput)?.setText(activeQuery)
        updateSearchMode()
        updateTabsVisibility()
        viewModel.searchTaxonomy(type, option.id)
        refreshSearchFeedback()
    }
    private fun submitSearch(value: String) {
        val query = value.trim()
        if (query.isEmpty() || query == activeTaxonomyLabel) return
        activeTaxonomyLabel = null
        SearchHistoryStore.add(requireContext(), query)
        activeQuery = query
        selectedTab = 0
        fullData = emptyList()
        liveData = emptyList()
        categories = emptyList()
        rows.adapter = null
        updateSearchMode()
        updateTabsVisibility()
        viewModel.search(query)
        renderHistory()
        refreshSearchFeedback()
    }

    private fun resetSearch(searchInput: EditText) {
        viewModel.reset()
        activeQuery = null
        activeTaxonomyLabel = null
        selectedTab = 0
        renderedTab = -1
        fullData = emptyList()
        liveData = emptyList()
        categories = emptyList()
        allRowsAdapter = null
        pendingFocusTab = null
        pendingFocusPosition = null
        rows.adapter = null
        rows.scrollToPosition(0)
        searchInput.setText("")
        searchInput.setSelection(0)
        updateSearchMode()
        updateTabsVisibility()
        renderHistory()
        refreshSearchFeedback()
        BackgroundManager.reset()
        searchInput.requestFocus()
    }

    private fun updateSearchMode() {
        val searching = activeQuery != null
        discoveryPanel.visibility = if (searching) View.GONE else View.VISIBLE
        tabsScroll.visibility = if (searching) View.VISIBLE else View.GONE
        rows.visibility = if (searching) View.VISIBLE else View.GONE
    }

    private fun renderHistory() {
        if (!isAdded || activeQuery != null) return
        val query = view?.findViewById<EditText>(R.id.searchInput)?.text?.toString()?.trim().orEmpty()
        val storedItems = SearchHistoryStore.list(requireContext())
        taxonomyView?.visibility = if (query.isEmpty()) View.VISIBLE else View.GONE

        // Keep each history chip attached while the user types. Only synchronize the
        // cached views when the underlying stored history actually changes.
        val focusedHistoryView = historyItems.findFocus()
        val removedItems = historyChips.keys - storedItems.toSet()
        removedItems.forEach { term ->
            historyChips.remove(term)?.let(historyItems::removeView)
            historyLabels.remove(term)
        }
        storedItems.forEach { term ->
            if (term !in historyChips) {
                val chip = createHistoryChip(term)
                historyChips[term] = chip
                historyLabels[term] = chip.getChildAt(0) as TextView
            }
        }

        if (historyOrder != storedItems) {
            storedItems.forEachIndexed { index, term ->
                val chip = historyChips[term] ?: return@forEachIndexed
                if (historyItems.indexOfChild(chip) != index) {
                    (chip.parent as? LinearLayout)?.removeView(chip)
                    historyItems.addView(chip, index)
                }
            }
            historyOrder = storedItems
        }

        val visibleItems = storedItems.filter { it.contains(query, ignoreCase = true) }
        historyFirstFocusable = null
        storedItems.forEach { term ->
            val visible = term in visibleItems
            historyChips[term]?.visibility = if (visible) View.VISIBLE else View.GONE
            if (visible && historyFirstFocusable == null) {
                historyFirstFocusable = historyLabels[term]
            }
        }
        if (focusedHistoryView != null && !focusedHistoryView.isShown) {
            historyFirstFocusable?.requestFocus()
        }
        historyEmpty.visibility = if (visibleItems.isEmpty()) View.VISIBLE else View.GONE
        view?.findViewById<View>(R.id.searchHistoryClear)?.visibility =
            if (storedItems.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun createHistoryChip(term: String): LinearLayout {
        val density = resources.displayMetrics.density
        val chip = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundResource(R.drawable.search_history_chip_bg)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                (44 * density).toInt()
            ).apply { marginEnd = (8 * density).toInt() }
            isFocusable = false
        }
        val label = TextView(requireContext()).apply {
            text = term
            setBackgroundResource(R.drawable.search_history_action_bg)
            setTextColor(android.graphics.Color.WHITE)
            textSize = 15f
            minHeight = (44 * density).toInt()
            gravity = Gravity.CENTER
            setPadding(16, 8, 8, 8)
            isFocusable = true
            isFocusableInTouchMode = true
            setOnClickListener {
                view?.findViewById<EditText>(R.id.searchInput)?.setText(term)
                submitSearch(term)
            }
            setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_CENTER) {
                    performClick()
                } else false
            }
        }
        val remove = TextView(requireContext()).apply {
            text = "×"
            setBackgroundResource(R.drawable.search_history_action_bg)
            contentDescription = getString(R.string.search_history_remove, term)
            setTextColor(android.graphics.Color.LTGRAY)
            textSize = 20f
            minWidth = (44 * density).toInt()
            minHeight = (44 * density).toInt()
            gravity = Gravity.CENTER
            setPadding(8, 4, 8, 4)
            isFocusable = true
            isFocusableInTouchMode = true
            setOnClickListener {
                SearchHistoryStore.remove(requireContext(), term)
                renderHistory()
            }
        }
        chip.addView(label)
        chip.addView(remove)
        return chip
    }

    private fun confirmClearHistory() {
        val context = requireContext()
        val dialog = AlertDialog.Builder(context)
            .setMessage(ir.hamrahang.core.R.string.search_history_clear_confirm)
            .setNegativeButton(ir.hamrahang.core.R.string.dialog_cancel, null)
            .setPositiveButton(ir.hamrahang.core.R.string.search_history_clear_all) { _, _ ->
                SearchHistoryStore.clear(context)
                renderHistory()
            }
            .create()
        TvDialogStyle.apply(dialog, context)
        dialog.show()
    }

    private fun refreshSearchFeedback() {
        if (activeQuery == null) {
            searchFeedback.visibility = View.GONE
            return
        }
        val contentLoading = viewModel.contentLoading.value
        val liveLoading = viewModel.liveLoading.value
        val contentFailed = viewModel.contentFailed.value
        val liveFailed = viewModel.liveFailed.value
        val pageType = searchTypeForTab(selectedTab)
        val pageLoading = pageType != null && pageType in viewModel.pageLoading.value
        val pageFailed = pageType != null && pageType in viewModel.pageFailed.value
        val anyData = fullData.isNotEmpty() || liveData.isNotEmpty()
        val message = when {
            contentLoading || liveLoading -> R.string.search_loading
            pageLoading -> R.string.search_loading_more
            pageFailed -> R.string.search_page_failed
            contentFailed || liveFailed -> if (anyData) R.string.search_partial_failed else R.string.search_failed
            !anyData -> R.string.search_no_results
            else -> null
        }
        searchFeedback.visibility = if (message == null) View.GONE else View.VISIBLE
        if (message != null) searchStatus.setText(message)
        searchRetry.visibility = if ((contentFailed || liveFailed) && !contentLoading && !liveLoading) {
            View.VISIBLE
        } else View.GONE
    }

    private fun buildCategories(
        sections: List<SearchSection>, lives: List<LiveItem>
    ): List<SearchGridCategory> = buildList {
        fun add(index: Int, id: String, titleRes: Int, cards: List<TvLibraryCard>, type: MediaType) {
            if (cards.isNotEmpty()) this@buildList.add(SearchGridCategory(index, id, getString(titleRes), cards, type))
        }
        sections.forEach { section ->
            when (section) {
                is SearchSection.Songs -> add(1, "search_songs", ir.hamrahang.core.R.string.Songs,
                    section.items.map { item -> TvLibraryCard(
                        item.id, item.displayTitle(), artwork = item.thumb, contentType = ContentType.SONG,
                        playbackItem = PlaybackItem(item.id, item.displayTitle(), item.thumb, item.artists,
                            ContentType.SONG, item.meta?.ncp)
                    ) }, MediaType.AUDIO)
                is SearchSection.Artists -> add(2, "search_artists", ir.hamrahang.core.R.string.Artists,
                    section.items.map { item -> TvLibraryCard(
                        item.id, item.displayTitle(), artwork = item.thumb, contentType = ContentType.ARTIST
                    ) }, MediaType.AUDIO)
                is SearchSection.MusicVideos -> add(3, "search_musicvideos", ir.hamrahang.core.R.string.Music_videos,
                    section.items.map { item -> TvLibraryCard(
                        item.id, item.displayTitle(), artwork = item.thumb, contentType = ContentType.MUSICVIDEO,
                        playbackItem = PlaybackItem(item.id, item.displayTitle(), item.thumb, item.artists,
                            ContentType.MUSICVIDEO, item.meta?.ncp)
                    ) }, MediaType.VIDEO)
                is SearchSection.Podcasts -> add(4, "search_podcasts", ir.hamrahang.core.R.string.Podcasts,
                    section.items.map { item -> TvLibraryCard(
                        item.id, item.displayTitle(), artwork = item.thumb, contentType = ContentType.PODCAST,
                        playbackItem = PlaybackItem(item.id, item.displayTitle(), item.thumb, item.artists,
                            ContentType.PODCAST, item.meta?.ncp)
                    ) }, MediaType.AUDIO)
                is SearchSection.Videos -> add(5, "search_videos", ir.hamrahang.core.R.string.Videos,
                    section.items.map { item -> TvLibraryCard(
                        item.id, item.displayTitle(), artwork = item.thumb, contentType = ContentType.VIDEO,
                        playbackItem = PlaybackItem(item.id, item.displayTitle(), item.thumb, item.artists,
                            ContentType.VIDEO, item.meta?.ncp)
                    ) }, MediaType.VIDEO)
                is SearchSection.Albums -> add(6, "search_albums", ir.hamrahang.core.R.string.Albums,
                    section.items.map { item -> TvLibraryCard(
                        item.id, item.displayTitle(), artwork = item.thumb, contentType = ContentType.ALBUM
                    ) }, MediaType.AUDIO)
            }
        }
        val tv = lives.filter { it.isVideo }
        if (tv.isNotEmpty()) add(7, "search_live_tv", ir.hamrahang.core.R.string.Live_tv,
            tv.map(::toLiveCard), MediaType.VIDEO)
        val radio = lives.filterNot { it.isVideo }
        if (radio.isNotEmpty()) add(8, "search_live_radio", ir.hamrahang.core.R.string.Live_radio,
            radio.map(::toLiveCard), MediaType.AUDIO)
    }

    private fun toLiveCard(item: LiveItem): TvLibraryCard {
        val type = if (item.isVideo) MediaType.VIDEO else MediaType.AUDIO
        val media = PlayerMedia(
            id = "live_${item.id}", title = item.title, artist = item.owner?.name ?: "Live",
            artwork = item.thumb.takeIf { it.isNotBlank() },
            sources = item.sources.filter { it.url.isNotBlank() }, type = type, contentType = ContentType.LIVE
        )
        return TvLibraryCard(
            id = item.id, title = item.title, subtitle = item.owner?.name.orEmpty(),
            artwork = item.thumb, contentType = ContentType.LIVE,
            playbackItem = PlaybackItem(
                id = media.id ?: "live_${item.id}", title = item.title, artwork = item.thumb,
                artists = emptyList(), contentType = ContentType.LIVE, liveMedia = media, publicId = item.id
            ), isVideoLive = item.isVideo
        )
    }

    private fun updateTabsVisibility() {
        tabsScroll.visibility = if (activeQuery == null) View.GONE else View.VISIBLE
        tabs.forEachIndexed { index, tab ->
            tab.visibility = if (activeQuery != null && (index == 0 || categories.any { it.tabIndex == index })) View.VISIBLE else View.GONE
            tab.isSelected = selectedTab == index
        }
    }

    private fun selectTab(index: Int) {
        if (activeQuery == null) return
        selectedTab = index
        updateTabsVisibility()
        renderSelectedTab()
        refreshSearchFeedback()
    }

    private fun renderSelectedTab() {
        if (activeQuery == null) {
            rows.visibility = View.GONE
            return
        }
        rows.visibility = View.VISIBLE
        if (selectedTab == 0) { showAllRows(); return }
        val category = categories.firstOrNull { it.tabIndex == selectedTab }
        if (category == null) { showAllRows(); return }
        showCategoryGrid(category)
    }

    private fun showAllRows() {
        renderedTab = 0
        applyRowsBounds(gridMode = false)
        rows.setNumColumns(1)
        rows.setHorizontalSpacing(0)
        rows.setVerticalSpacing(0)
        rows.adapter = null
        if (fullData.isEmpty() && liveData.isEmpty()) { rows.adapter = null; return }
        allRowsAdapter = ContentRowsAdapter(
            rows = SearchRows.build(fullData, liveData, requireContext()),
            onBackgroundChange = { artwork -> BackgroundManager.set(artwork) },
            onItemClick = { event -> UiActionDispatcher.dispatch(UiNavigator, event) },
            onNavigateUp = { tabs.getOrNull(selectedTab)?.requestFocus() },
            onLiveItemClick = ::playLive,
            onLiveItemFocus = { item -> BackgroundManager.set(item.thumb.takeIf { it.isNotBlank() }) },
        )
        rows.adapter = allRowsAdapter
    }

    private fun showCategoryGrid(category: SearchGridCategory) {
        val pendingPosition = pendingFocusPosition
        val shouldFocusNewItem = pendingFocusTab == selectedTab &&
            pendingPosition != null && category.cards.size > pendingPosition
        val restorePosition = if (shouldFocusNewItem) pendingPosition!!
            else if (renderedTab == selectedTab) rows.getSelectedPosition() else 0
        renderedTab = selectedTab
        applyRowsBounds(gridMode = true)
        val columns = if (category.mediaType == MediaType.VIDEO) 4 else 5
        val spacing = (18 * resources.displayMetrics.density).toInt()
        rows.setNumColumns(columns)
        rows.setHorizontalSpacing(spacing)
        rows.setVerticalSpacing((24 * resources.displayMetrics.density).toInt())
        val pageType = searchTypeForTab(category.tabIndex)
        val pageFailed = pageType != null && pageType in viewModel.pageFailed.value
        val gridCards = if (pageType != null && (pageFailed ||
            (!SettingsManager.isSearchAutoPaginationEnabled() && viewModel.hasMore(pageType)))) {
            val template = category.cards.last()
            category.cards + TvLibraryCard(
                id = "search_more_$pageType",
                title = getString(if (pageFailed) R.string.search_retry else ir.hamrahang.core.R.string.More),
                contentType = template.contentType,
                isVideoLive = template.isVideoLive,
                isLoadMore = true
            )
        } else category.cards
        rows.adapter = TvLibraryGridAdapter(
            items = gridCards,
            onClick = { card, position -> openCategoryCard(category, card, position) },
            onFocus = { card -> BackgroundManager.set(card.artwork) },
            onNavigateUp = { tabs.getOrNull(selectedTab)?.requestFocus() },
            isFirstRowPosition = { position -> position in 0 until columns }
        )
        rows.post {
            val adapter = rows.adapter as? TvLibraryGridAdapter ?: return@post
            if (adapter.itemCount > 0) rows.setSelectedPosition(restorePosition.coerceIn(0, adapter.itemCount - 1))
            if (category.mediaType != MediaType.VIDEO) {
                adapter.setWideCardWidth(null)
            } else {
                val width = rows.width - rows.paddingLeft - rows.paddingRight - spacing * (columns - 1)
                adapter.setWideCardWidth((width / columns).coerceAtLeast(1))
            }
            if (shouldFocusNewItem) {
                val targetPosition = pendingPosition!!.coerceIn(0, adapter.itemCount - 1)
                rows.setSelectedPosition(targetPosition)
                rows.post {
                    val target = rows.findViewHolderForAdapterPosition(targetPosition)?.itemView
                    if (target?.requestFocus() == true) {
                        if (pendingFocusTab == selectedTab && pendingFocusPosition == pendingPosition) {
                            pendingFocusTab = null
                            pendingFocusPosition = null
                        }
                    } else {
                        rows.post {
                            rows.findViewHolderForAdapterPosition(targetPosition)?.itemView?.requestFocus()
                            if (pendingFocusTab == selectedTab && pendingFocusPosition == pendingPosition) {
                                pendingFocusTab = null
                                pendingFocusPosition = null
                            }
                        }
                    }
                }
            }
        }
    }

    /** Match Home's outer edge in All, and Library's grid bounds in category tabs. */
    private fun applyRowsBounds(gridMode: Boolean) {
        val params = rows.layoutParams as? androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
            ?: return
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        if (gridMode) {
            params.marginStart = dp(14)
            params.marginEnd = dp(12)
            params.topMargin = dp(18)
            params.bottomMargin = dp(28)
            rows.setPaddingRelative(dp(12), rows.paddingTop, dp(12), rows.paddingBottom)
        } else {
            params.marginStart = resources.getDimensionPixelSize(R.dimen.content_edge_spacing)
            params.marginEnd = 0
            params.topMargin = 0
            params.bottomMargin = 0
            rows.setPaddingRelative(0, rows.paddingTop, 0, rows.paddingBottom)
        }
        rows.layoutParams = params
    }

    private fun searchTypeForTab(tabIndex: Int): String? = when (tabIndex) {
        1 -> "song"
        2 -> "artist"
        3 -> "musicvideo"
        4 -> "podcast"
        5 -> "video"
        6 -> "album"
        7, 8 -> "live"
        else -> null
    }

    private fun openCategoryCard(category: SearchGridCategory, card: TvLibraryCard, position: Int) {
        if (card.isLoadMore) {
            pendingFocusTab = category.tabIndex
            pendingFocusPosition = category.cards.size
            searchTypeForTab(category.tabIndex)?.let(viewModel::loadMore)
            return
        }
        when (card.contentType) {
            ContentType.ARTIST -> UiNavigator.openArtistById(card.id)
            ContentType.ALBUM -> UiNavigator.openMediaDetail(ContentType.ALBUM, card.id)
            else -> {
                val queue = category.cards.mapNotNull { it.playbackItem }
                val index = category.cards.take(position).count { it.playbackItem != null }
                val session = queue.takeIf { it.isNotEmpty() }?.let {
                    PlaybackSession(category.id, category.title, PlaybackSource.SEARCH, it,
                        index.coerceIn(it.indices), category.mediaType)
                }
                UiNavigator.openMediaDetail(card.contentType, card.id, session)
            }
        }
    }

    private fun playLive(selected: LiveItem, items: List<LiveItem>) {
        val type = if (selected.isVideo) MediaType.VIDEO else MediaType.AUDIO
        val queue = items.filter { it.isVideo == selected.isVideo }.mapNotNull { live ->
            val sources = live.sources.filter { it.url.isNotBlank() }
            if (sources.isEmpty()) return@mapNotNull null
            val media = PlayerMedia(
                id = "live_${live.id}", title = live.title, artist = live.owner?.name ?: "Live",
                artwork = live.thumb.takeIf { it.isNotBlank() }, sources = sources,
                type = type, contentType = ContentType.LIVE
            )
            PlaybackItem(
                id = media.id ?: return@mapNotNull null, title = live.title, artwork = live.thumb,
                artists = emptyList(), contentType = ContentType.LIVE, liveMedia = media, publicId = live.id
            )
        }
        if (queue.isEmpty()) return
        val selectedId = "live_${selected.id}"
        val index = queue.indexOfFirst { it.id == selectedId }.takeIf { it >= 0 } ?: 0
        val title = getString(if (selected.isVideo) ir.hamrahang.core.R.string.Live_tv
            else ir.hamrahang.core.R.string.Live_radio)
        val session = PlaybackSession(
            id = "search_live_${type.name.lowercase()}", title = title,
            source = PlaybackSource.SEARCH, items = queue, currentIndex = index, mediaType = type
        )
        UiNavigator.openMediaDetail(ContentType.LIVE, selected.id, session)
    }

    private fun focusFirstResult() {
        if (activeQuery == null) return
        rows.post {
            if (rows.adapter?.itemCount == 0) return@post
            rows.setSelectedPosition(0)
            rows.post {
                if (selectedTab == 0) {
                    val horizontal = rows.findViewHolderForAdapterPosition(0)?.itemView
                        ?.findViewById<HorizontalGridView>(R.id.horizontalRecycler)
                    horizontal?.post {
                        horizontal.setSelectedPosition(0)
                        horizontal.getChildAt(0)?.requestFocus() ?: horizontal.requestFocus()
                    }
                } else rows.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus()
            }
        }
    }

    override fun onDestroyView() {
        rows.adapter = null
        allRowsAdapter = null
        historyFirstFocusable = null
        historyChips.clear()
        historyLabels.clear()
        historyOrder = emptyList()
        taxonomyView = null
        taxonomyGenres = emptyList()
        taxonomyModes = emptyList()
        tabs = emptyList()
        categories = emptyList()
        pendingFocusTab = null
        pendingFocusPosition = null
        fullData = emptyList()
        liveData = emptyList()
        super.onDestroyView()
    }
}
