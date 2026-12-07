package ir.hamrahang.app.ui.home

import android.content.res.Configuration
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageButton
import androidx.appcompat.widget.Toolbar
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.google.android.material.tabs.TabLayout
import ir.hamrahang.app.R
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.databinding.FragmentSeeAllBinding
import ir.hamrahang.app.ui.live.LivePlayback
import ir.hamrahang.app.ui.AudioAutoPlayPreferences
import ir.hamrahang.app.ui.VideoAutoPlayPreferences
import ir.hamrahang.app.ui.player.PlaybackStarter
import ir.hamrahang.app.ui.search.SearchCategory
import ir.hamrahang.app.ui.search.SearchState
import ir.hamrahang.app.ui.search.SearchViewModel
import ir.hamrahang.app.ui.search.toCategories
import ir.hamrahang.app.ui.MoreSheetDialogFragment
import ir.hamrahang.app.ui.PaginationPreferences
import ir.hamrahang.tv.data.local.ContentType
import kotlinx.coroutines.launch

/** Shared full-list screen for Home sections, the TV/Radio live favorites tabs and search results. */
class SeeAllFragment : Fragment(R.layout.fragment_see_all) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var binding: FragmentSeeAllBinding? = null
    private var section: HomeSection? = null
    private var latestData: HomeData? = null
    private var isLiveFavorites = false
    private var selectedLiveVideo = true
    /** The user's choice lasts only while this screen stays open; it is never saved. */
    private val chosenLayouts = mutableMapOf<String, SeeAllLayout>()
    private var layoutButtonView: AppCompatImageButton? = null
    private val searchViewModel: SearchViewModel by viewModels()
    private var searchQuery: String? = null
    private var taxonomyType: String? = null
    private var taxonomyId: Int? = null
    private var categories: List<SearchCategory> = emptyList()
    /** Null is the All tab of search results. */
    private var selectedCategoryId: String? = null
    private var tabKeys: List<String?> = emptyList()
    private var updatingTabs = false
    private var homePage = 1
    private var homeHasMore = false
    private var homeLoading = false
    private var homeAdditionalCards: List<HomeCard> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val bound = FragmentSeeAllBinding.bind(view)
        binding = bound
        searchQuery = requireArguments().getString(ARG_QUERY)
        taxonomyType = requireArguments().getString(ARG_TAXONOMY_TYPE)
        taxonomyId = requireArguments().getInt(ARG_TAXONOMY_ID).takeIf { it > 0 }
        val sectionId = requireArguments().getString(ARG_SECTION_ID).orEmpty()
        tabKeys = emptyList()
        isLiveFavorites = sectionId == LibraryCategory.CHANNELS.sectionId ||
            sectionId == FAVORITE_LIVE_TV_SECTION_ID ||
            sectionId == FAVORITE_LIVE_RADIO_SECTION_ID
        selectedLiveVideo = sectionId != FAVORITE_LIVE_RADIO_SECTION_ID

        // The grid gets its new width only after the layout pass that follows a
        // rotation (or when this screen is shown again), so size cells from it.
        bound.grid.addOnLayoutChangeListener { grid, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (oldRight - oldLeft > 0 && right - left != oldRight - oldLeft) {
                grid.post { section?.let(::bindContent) }
            }
        }

        bound.toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }
        // Use a real ImageButton like DeviceLibrary so the View handles drawable direction.
        val buttonSize = (48 * resources.displayMetrics.density).toInt()
        val buttonView = AppCompatImageButton(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(buttonSize, buttonSize)
            scaleType = android.widget.ImageView.ScaleType.CENTER
            imageTintList = android.content.res.ColorStateList.valueOf(
                MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface)
            )
            val selectableBackground = TypedValue()
            if (context.theme.resolveAttribute(
                    android.R.attr.selectableItemBackgroundBorderless,
                    selectableBackground,
                    true
                )
            ) {
                setBackgroundResource(selectableBackground.resourceId)
            }
            setOnClickListener { toggleLayout() }
        }
        buttonView.isVisible = false
        layoutButtonView = buttonView
        bound.toolbar.addView(
            buttonView,
            Toolbar.LayoutParams(
                buttonSize,
                buttonSize,
                Gravity.END or Gravity.CENTER_VERTICAL
            )
        )
        bound.tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (!updatingTabs) onTabChosen(tab.position)
            }
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
        bound.retry.setOnClickListener { searchViewModel.retry() }
        bound.searchError.setOnClickListener {
            val current = searchViewModel.state.value
            val pageType = searchTypeForCategory(selectedCategoryId)
            if (current.failed) searchViewModel.retry()
            else if (pageType != null && pageType in current.pageFailed) {
                searchViewModel.loadMore(pageType)
            }
        }
        bound.grid.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || !PaginationPreferences.isAutoEnabled(requireContext())) return
                val manager = recyclerView.layoutManager as? LinearLayoutManager ?: return
                if ((searchQuery != null || taxonomyType != null) && selectedCategoryId != null) {
                    if (manager.findLastVisibleItemPosition() >= manager.itemCount - 4) {
                        searchTypeForCategory(selectedCategoryId)?.let(searchViewModel::loadMore)
                    }
                } else if (section?.id?.let(PAGED_HOME_SECTION_IDS::contains) == true &&
                    manager.findLastVisibleItemPosition() >= manager.itemCount - 4
                ) {
                    loadHomeMore()
                }
            }
        })

        if (searchQuery != null || taxonomyType != null) {
            bound.toolbar.title = searchQuery
                ?: requireArguments().getString(ARG_TAXONOMY_TITLE).orEmpty()
            if (taxonomyType != null && taxonomyId != null) {
                searchViewModel.startTaxonomy(taxonomyType!!, taxonomyId!!, requireContext().applicationContext)
            } else {
                searchViewModel.start(searchQuery.orEmpty(), requireContext().applicationContext)
            }
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    searchViewModel.state.collect { renderSearch(it) }
                }
            }
            return
        }
        if (isLiveFavorites) {
            showTabs(
                listOf(FAVORITE_LIVE_TV_SECTION_ID, FAVORITE_LIVE_RADIO_SECTION_ID),
                listOf(getString(R.string.live_tv), getString(R.string.live_radio)),
                if (selectedLiveVideo) 0 else 1,
                TabLayout.MODE_FIXED
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    latestData = data
                    if (isLiveFavorites) {
                        renderLiveTab()
                    } else {
                        val loaded = data.toUi(requireContext())
                            .firstOrNull { it.id == sectionId } ?: return@collect
                        val next = if (sectionId in PAGED_HOME_SECTION_IDS) {
                            if (homePage == 1) homeHasMore = viewModel.hasMore(sectionId)
                            loaded.copy(
                                cards = loaded.cards.take(PaginationPreferences.PAGE_SIZE) + homeAdditionalCards
                            )
                        } else loaded
                        section = next
                        bound.toolbar.title = next.title
                        bound.empty.isVisible = next.cards.isEmpty()
                        bound.grid.isVisible = next.cards.isNotEmpty()
                        updateLayoutButton()
                        if (next.cards.isEmpty()) bound.grid.adapter = null
                        else bound.grid.post { bindContent(next) }
                    }
                }
            }
        }
    }

    private fun onTabChosen(position: Int) {
        val bound = binding ?: return
        // A new tab starts at its top instead of inheriting the previous scroll position.
        bound.grid.adapter = null
        bound.grid.layoutManager = null
        if (searchQuery != null || taxonomyType != null) {
            selectedCategoryId = tabKeys.getOrNull(position)
            showSelectedCategory()
        } else {
            selectedLiveVideo = position == 0
            renderLiveTab()
        }
    }

    private fun showTabs(keys: List<String?>, titles: List<String>, selected: Int, mode: Int) {
        val tabs = binding?.tabs ?: return
        updatingTabs = true
        if (keys != tabKeys) {
            tabKeys = keys
            tabs.removeAllTabs()
            tabs.tabMode = mode
            titles.forEach { tabs.addTab(tabs.newTab().setText(it), false) }
        }
        tabs.getTabAt(selected)?.let { if (!it.isSelected) it.select() }
        updatingTabs = false
        tabs.isVisible = keys.isNotEmpty()
    }

    private fun renderSearch(state: SearchState) {
        val bound = binding ?: return
        categories = state.toCategories(requireContext())
        // Keep category models canonical; the selected tab adds its continuation item below.
        val empty = categories.isEmpty()
        bound.loading.isVisible = state.loading && empty
        bound.empty.isVisible = !state.loading && empty
        bound.empty.setText(if (state.failed) R.string.search_failed else R.string.search_no_results)
        val selectedType = searchTypeForCategory(selectedCategoryId)
        val selectedPageFailed = selectedType != null && selectedType in state.pageFailed
        val selectedPageLoading = selectedType != null && selectedType in state.loadingTypes
        bound.searchError.isVisible = !state.loading &&
            ((state.failed && !empty) || selectedPageFailed || selectedPageLoading)
        bound.searchError.setText(
            when {
                selectedPageLoading -> R.string.search_loading_more
                selectedPageFailed -> R.string.search_page_failed
                else -> R.string.search_partial_failed
            }
        )
        // Initial failures can be retried independently even when the other source has results.
        bound.retry.isVisible = !state.loading && state.failed && empty
        bound.searchError.isClickable = !selectedPageLoading && (state.failed || selectedPageFailed)
        // Keep the chosen tab while a later response may still bring its results.
        if (!state.loading && categories.none { it.section.id == selectedCategoryId }) {
            selectedCategoryId = null
        }
        val keys = if (empty) emptyList() else listOf<String?>(null) + categories.map { it.section.id }
        val titles = if (empty) emptyList() else
            listOf(getString(R.string.search_tab_all)) + categories.map { getString(it.tabTitle) }
        showTabs(keys, titles, keys.indexOf(selectedCategoryId).coerceAtLeast(0), TabLayout.MODE_SCROLLABLE)
        showSelectedCategory()
    }

    private fun searchTypeForCategory(id: String?): String? = when (id) {
        "mobile_search_song" -> "song"
        "mobile_search_podcast" -> "podcast"
        "mobile_search_video" -> "video"
        "mobile_search_musicvideo" -> "musicvideo"
        "mobile_search_artist" -> "artist"
        "mobile_search_album" -> "album"
        "mobile_search_live_tv", "mobile_search_live_radio" -> "live"
        else -> null
    }

    private fun showSelectedCategory() {
        val bound = binding ?: return
        val category = categories.firstOrNull { it.section.id == selectedCategoryId }
        val type = searchTypeForCategory(selectedCategoryId)
        val currentState = searchViewModel.state.value
        val next = category?.section?.let { full ->
            if (type != null &&
                currentState.hasMore[type] == true &&
                type !in currentState.loadingTypes &&
                (!PaginationPreferences.isAutoEnabled(requireContext()) || type in currentState.pageFailed)) {
                val moreCard = full.cards.last().copy(
                    id = "search_more_$type",
                    title = getString(
                        if (type in currentState.pageFailed) R.string.search_retry
                        else ir.hamrahang.core.R.string.More
                    ),
                    subtitle = "",
                    image = null,
                    isLoadMore = true
                )
                full.copy(cards = full.cards + moreCard)
            } else full
        }
        section = next
        bound.grid.isVisible = categories.isNotEmpty()
        if (next != null) {
            updateLayoutButton()
            bound.grid.post { bindContent(next) }
        } else {
            layoutButtonView?.isVisible = false
            if (selectedCategoryId == null) bindAllResults() else bound.grid.adapter = null
        }
    }

    /** The All tab: a short list preview of every category. */
    private fun bindAllResults() {
        val list = binding?.grid ?: return
        val state = list.layoutManager?.onSaveInstanceState()
        val adapters = categories.flatMap { category ->
            val full = category.section
            listOf<RecyclerView.Adapter<out RecyclerView.ViewHolder>>(
                CategoryHeaderAdapter(full.title) {
                    binding?.tabs?.getTabAt(tabKeys.indexOf(full.id))?.select()
                },
                MediaListAdapter(
                    section = full.copy(cards = full.cards.take(SEARCH_PREVIEW_LIMIT)),
                    // Preview rows keep their positions, so the queue is the complete category.
                    onClick = { _, index -> onItemClick(full, index) },
                    onMore = { _, index -> onItemMore(full, index) },
                    adaptive = true
                )
            )
        }
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = ConcatAdapter(adapters)
        state?.let { list.layoutManager?.onRestoreInstanceState(it) }
    }

    private fun onItemMore(clicked: HomeSection, index: Int) {
        // Live channels need their media attached, which this builds.
        clicked.cards.getOrNull(index)
            ?.let(PlaybackStarter::toPlaybackItem)
            ?.let { MoreSheetDialogFragment.show(parentFragmentManager, it, clicked, index) }
    }

    private fun renderLiveTab() {
        val bound = binding ?: return
        val data = latestData ?: return
        val next = data.liveFavoriteSection(selectedLiveVideo, requireContext())
        section = next
        bound.toolbar.title = next.title
        bound.empty.isVisible = next.cards.isEmpty()
        bound.grid.isVisible = next.cards.isNotEmpty()
        updateLayoutButton()
        if (next.cards.isEmpty()) {
            bound.grid.adapter = null
        } else {
            bound.grid.post { bindContent(next) }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        binding?.toolbar?.post { updateLayoutButton() }
        val current = section ?: return
        binding?.grid?.post { bindContent(current) }
    }

    private fun bindContent(section: HomeSection) {
        val bound = binding ?: return
        // A posted bind can arrive after the user has switched tabs.
        if (!isAdded || section !== this.section || section.cards.isEmpty()) return
        val list = bound.grid
        val displaySection = if (
            section.id in PAGED_HOME_SECTION_IDS &&
            homeHasMore &&
            !homeLoading &&
            !PaginationPreferences.isAutoEnabled(requireContext()) &&
            section.cards.isNotEmpty()
        ) {
            val moreCard = section.cards.last().copy(
                id = "home_more_${section.id}",
                title = getString(ir.hamrahang.core.R.string.More),
                subtitle = "",
                image = null,
                isLoadMore = true
            )
            section.copy(cards = section.cards + moreCard)
        } else section
        if (layoutFor(section.id) == SeeAllLayout.LIST) {
            val state = list.layoutManager?.onSaveInstanceState()
            list.layoutManager = LinearLayoutManager(requireContext())
            list.adapter = MediaListAdapter(
                section = displaySection,
                onClick = ::onItemClick,
                onMore = ::onItemMore,
                adaptive = true
            )
            state?.let { list.layoutManager?.onRestoreInstanceState(it) }
            return
        }

        val width = list.width - list.paddingLeft - list.paddingRight
        if (width <= 0) {
            list.post { bindContent(section) }
            return
        }
        val columns = CardMetrics.seeAllColumns(resources.configuration, section.style)
        val cellWidth = (width / columns).coerceAtLeast(1)
        val state = list.layoutManager?.onSaveInstanceState()
        list.layoutManager = GridLayoutManager(requireContext(), columns)
        list.adapter = CardAdapter(
            section = displaySection,
            cardWidth = cellWidth,
            onClick = ::onItemClick,
            fillCell = true
        )
        state?.let { list.layoutManager?.onRestoreInstanceState(it) }
        list.post { list.adapter?.notifyDataSetChanged() }
    }

    private fun layoutFor(sectionId: String): SeeAllLayout =
        chosenLayouts[sectionId] ?: defaultSeeAllLayout(sectionId)

    private fun toggleLayout() {
        val current = section ?: return
        val list = binding?.grid ?: return
        val first = (list.layoutManager as? LinearLayoutManager)
            ?.findFirstVisibleItemPosition() ?: RecyclerView.NO_POSITION
        chosenLayouts[current.id] = if (layoutFor(current.id) == SeeAllLayout.LIST) {
            SeeAllLayout.GRID
        } else {
            SeeAllLayout.LIST
        }
        updateLayoutButton()
        bindContent(current)
        if (first != RecyclerView.NO_POSITION) {
            (list.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(first, 0)
        }
    }

    /** The button shows the layout it switches to. */
    private fun updateLayoutButton() {
        val current = section ?: return
        val buttonView = layoutButtonView ?: return
        val isList = layoutFor(current.id) == SeeAllLayout.LIST
        val iconRes = if (isList) R.drawable.ic_view_grid else R.drawable.ic_view_list
        buttonView.apply {
            setImageResource(iconRes)
            contentDescription = getString(
                if (isList) R.string.see_all_show_grid else R.string.see_all_show_list
            )
            isVisible = current.cards.isNotEmpty()
        }
    }

    /** Load the next API page from the current Home section's own source. */
    private fun loadHomeMore() {
        val current = section ?: return
        if (homeLoading || !homeHasMore || current.id !in PAGED_HOME_SECTION_IDS) return
        homeLoading = true
        bindContent(current)
        val requestedPage = homePage + 1
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = viewModel.loadHomePage(current.id, requestedPage)
                val pageSection = HomeData(sections = listOf(result.first))
                    .toUi(requireContext())
                    .firstOrNull()
                val incoming = pageSection?.cards.orEmpty()
                val knownIds = current.cards.map { it.id }.toSet()
                val unique = incoming.filterNot { it.id in knownIds }
                homeAdditionalCards = homeAdditionalCards + unique
                homePage = requestedPage
                homeHasMore = result.second
                section = current.copy(cards = current.cards + unique)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.util.Log.w("SeeAllFragment", "Home page failed", error)
            } finally {
                homeLoading = false
                section?.let(::bindContent)
            }
        }
    }

    /** Click and auto-play behavior shared by the list and the grid. */
    private fun onItemClick(clicked: HomeSection, index: Int) {
        val selectedCard = clicked.cards.getOrNull(index)
        if (selectedCard?.isLoadMore == true) {
            if (searchQuery != null || taxonomyType != null) {
                searchTypeForCategory(clicked.id)?.let(searchViewModel::loadMore)
            } else {
                loadHomeMore()
            }
            return
        }
        val selectedLive = clicked.cards.getOrNull(index)?.liveItem
        if (selectedLive != null) {
            val favorites = clicked.id == FAVORITE_LIVE_TV_SECTION_ID ||
                clicked.id == FAVORITE_LIVE_RADIO_SECTION_ID
            val channels = if (favorites) {
                viewModel.data.value.liveChannels
            } else {
                clicked.cards.mapNotNull { it.liveItem }
            }
            selectedLive.let { live ->
                when {
                    live.isVideo && !VideoAutoPlayPreferences.isEnabled(requireContext()) ->
                        (activity as? MainActivity)?.openVideoDetail(
                            "live_${live.id}", live.title, live.owner?.name.orEmpty(), live.thumb, ContentType.LIVE
                        )
                    !live.isVideo && !AudioAutoPlayPreferences.isEnabled(requireContext()) ->
                        (activity as? MainActivity)?.openLiveDetail(live.id, live, channels)
                    else -> LivePlayback.play(requireContext(), live, channels)
                }
            }
        } else if (clicked.style == CardStyle.CIRCLE) {
            clicked.cards.getOrNull(index)?.let { card ->
                (activity as? MainActivity)?.openArtist(card.id)
            }
        } else {
            val card = clicked.cards.getOrNull(index)
            val type = card?.contentType
            if (card != null && type != null) {
                val openAudioDetail = !AudioAutoPlayPreferences.isEnabled(requireContext()) &&
                    (type == ContentType.SONG || type == ContentType.PODCAST)
                val openVideoInline = !VideoAutoPlayPreferences.isEnabled(requireContext()) &&
                    (type == ContentType.VIDEO || type == ContentType.MUSICVIDEO)
                when {
                    type == ContentType.PLAYLIST ->
                        (activity as? MainActivity)?.openPlaylist(card.id)
                    type == ContentType.ALBUM ->
                        (activity as? MainActivity)?.openAlbum(card.id)
                    openAudioDetail -> (activity as? MainActivity)?.openAudioDetail(card.id, type, clicked, index)
                    openVideoInline -> {
                        (activity as? MainActivity)?.openVideoDetail(card.id, card.title, card.subtitle, card.image, type)
                    }
                    else -> PlaybackStarter.open(requireContext(), clicked, index)
                }
            } else if (card != null) {
                when {
                    clicked.id.contains("album", ignoreCase = true) ->
                        (activity as? MainActivity)?.openAlbum(card.id)
                    clicked.id.contains("playlist", ignoreCase = true) ->
                        (activity as? MainActivity)?.openPlaylist(card.id)
                }
            }
        }
    }

    override fun onDestroyView() {
        binding = null
        layoutButtonView = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_SECTION_ID = "section_id"
        private const val ARG_QUERY = "search_query"
        private const val ARG_TAXONOMY_TYPE = "taxonomy_type"
        private const val ARG_TAXONOMY_ID = "taxonomy_id"
        private const val ARG_TAXONOMY_TITLE = "taxonomy_title"
        private const val SEARCH_PREVIEW_LIMIT = 5
        private val PAGED_HOME_SECTION_IDS = setOf(
            "home_song",
            "home_latest_songs",
            "home_musicvideo",
            "home_latest_musicvideos",
            "home_artist",
            "home_videos",
            "home_latest_albums"
        )

        fun newInstance(sectionId: String) = SeeAllFragment().apply {
            arguments = bundleOf(ARG_SECTION_ID to sectionId)
        }

        fun newSearch(query: String) = SeeAllFragment().apply {
            arguments = bundleOf(ARG_QUERY to query)
        }

        fun newTaxonomy(type: String, id: Int, title: String) = SeeAllFragment().apply {
            arguments = bundleOf(
                ARG_TAXONOMY_TYPE to type,
                ARG_TAXONOMY_ID to id,
                ARG_TAXONOMY_TITLE to title
            )
        }
    }
}
