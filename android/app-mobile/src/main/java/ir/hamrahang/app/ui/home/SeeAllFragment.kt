package ir.hamrahang.app.ui.home

import android.content.res.Configuration
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import ir.hamrahang.app.R
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.databinding.FragmentSeeAllBinding
import ir.hamrahang.app.ui.live.LivePlayback
import ir.hamrahang.app.ui.AudioAutoPlayPreferences
import ir.hamrahang.app.ui.VideoAutoPlayPreferences
import ir.hamrahang.app.ui.player.PlaybackStarter
import ir.hamrahang.app.ui.MoreSheetDialogFragment
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.playback.PlaybackItem
import kotlinx.coroutines.launch

/** Shared full-list screen for Home sections and the TV/Radio live favorites tabs. */
class SeeAllFragment : Fragment(R.layout.fragment_see_all) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var binding: FragmentSeeAllBinding? = null
    private var section: HomeSection? = null
    private var latestData: HomeData? = null
    private var isLiveFavorites = false
    private var selectedLiveVideo = true
    /** The user's choice lasts only while this screen stays open; it is never saved. */
    private val chosenLayouts = mutableMapOf<String, SeeAllLayout>()
    private var layoutButton: MenuItem? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val bound = FragmentSeeAllBinding.bind(view)
        binding = bound
        val sectionId = requireArguments().getString(ARG_SECTION_ID) ?: return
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
        // The toolbar places the action opposite the back button in RTL and LTR.
        layoutButton = bound.toolbar.menu.add(R.string.see_all_show_grid).apply {
            setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
            isVisible = false
            setOnMenuItemClickListener {
                toggleLayout()
                true
            }
        }
        bound.liveTypeTabs.isVisible = isLiveFavorites
        bound.tvTab.setOnClickListener {
            selectedLiveVideo = true
            renderLiveTab()
        }
        bound.radioTab.setOnClickListener {
            selectedLiveVideo = false
            renderLiveTab()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    latestData = data
                    if (isLiveFavorites) {
                        renderLiveTab()
                    } else {
                        val next = data.toUi(requireContext())
                            .firstOrNull { it.id == sectionId } ?: return@collect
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

    private fun renderLiveTab() {
        val bound = binding ?: return
        val data = latestData ?: return
        bound.tvTab.isChecked = selectedLiveVideo
        bound.radioTab.isChecked = !selectedLiveVideo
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
        val current = section ?: return
        binding?.grid?.post { bindContent(current) }
    }

    private fun bindContent(section: HomeSection) {
        val bound = binding ?: return
        if (!isAdded || section.cards.isEmpty()) return
        val list = bound.grid
        if (layoutFor(section.id) == SeeAllLayout.LIST) {
            val state = list.layoutManager?.onSaveInstanceState()
            list.layoutManager = LinearLayoutManager(requireContext())
            list.adapter = MediaListAdapter(
                section = section,
                onClick = ::onItemClick,
                onMore = { clicked, index ->
                    val card = clicked.cards.getOrNull(index)
                    val type = card?.contentType
                    if (card != null && type != null) {
                        MoreSheetDialogFragment.show(
                            parentFragmentManager,
                            PlaybackItem(
                                id = card.id,
                                title = card.title,
                                artwork = card.image,
                                artists = card.artists,
                                contentType = type
                            ),
                            clicked,
                            index
                        )
                    }
                },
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
            section = section,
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
        val button = layoutButton ?: return
        val isList = layoutFor(current.id) == SeeAllLayout.LIST
        button.setIcon(if (isList) R.drawable.ic_view_grid else R.drawable.ic_see_all_list)
        button.setTitle(if (isList) R.string.see_all_show_grid else R.string.see_all_show_list)
        button.icon?.mutate()?.setTint(
            MaterialColors.getColor(requireView(), com.google.android.material.R.attr.colorOnSurface)
        )
        button.isVisible = current.cards.isNotEmpty()
    }

    /** Click and auto-play behavior shared by the list and the grid. */
    private fun onItemClick(clicked: HomeSection, index: Int) {
        if (clicked.id == FAVORITE_LIVE_TV_SECTION_ID ||
            clicked.id == FAVORITE_LIVE_RADIO_SECTION_ID
        ) {
            val channels = viewModel.data.value.liveChannels
            channels.firstOrNull { it.id == clicked.cards.getOrNull(index)?.id }?.let { live ->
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
        layoutButton = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_SECTION_ID = "section_id"

        fun newInstance(sectionId: String) = SeeAllFragment().apply {
            arguments = bundleOf(ARG_SECTION_ID to sectionId)
        }
    }
}
