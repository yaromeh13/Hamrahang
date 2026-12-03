package ir.hamrahang.app.ui.home

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.core.view.doOnNextLayout
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.FragmentHomeBinding
import ir.hamrahang.app.ui.live.LivePlayback
import ir.hamrahang.app.ui.AudioAutoPlayPreferences
import ir.hamrahang.app.ui.VideoAutoPlayPreferences
import ir.hamrahang.app.ui.player.PlaybackStarter
import ir.hamrahang.tv.data.local.ContentType
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var shortcutsAdapter: LibraryShortcutsAdapter? = null
    private var promotedSectionsAdapter: SectionAdapter? = null
    private var homeSectionsAdapter: SectionAdapter? = null
    private var sectionsView: RecyclerView? = null
    private var orientationGeneration = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentHomeBinding.bind(view)
        val onCardClick: (HomeSection, Int) -> Unit = { section, index ->
                if (section.id == FAVORITE_LIVE_TV_SECTION_ID ||
                    section.id == FAVORITE_LIVE_RADIO_SECTION_ID
                ) {
                    val channels = viewModel.data.value.liveChannels
                    channels.firstOrNull { it.id == section.cards.getOrNull(index)?.id }?.let { live ->
                        when {
                            live.isVideo && !VideoAutoPlayPreferences.isEnabled(requireContext()) ->
                                (activity as? MainActivity)?.openVideoDetail(
                                    "live_${live.id}",
                                    live.title,
                                    live.owner?.takeIf { it.id != 0L }?.name.orEmpty(),
                                    live.thumb,
                                    ContentType.LIVE
                                )
                            !live.isVideo && !AudioAutoPlayPreferences.isEnabled(requireContext()) ->
                                (activity as? MainActivity)?.openLiveDetail(live.id, live, channels)
                            else -> LivePlayback.play(requireContext(), live, channels)
                        }
                    }
                } else if (section.style == CardStyle.CIRCLE) {
                    section.cards.getOrNull(index)?.let { card ->
                        (activity as? MainActivity)?.openArtist(card.id)
                    }
                } else {
                    val card = section.cards.getOrNull(index)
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
                            openAudioDetail -> (activity as? MainActivity)?.openAudioDetail(card.id, type, section, index)
                            openVideoInline -> {
                                (activity as? MainActivity)?.openVideoDetail(card.id, card.title, card.subtitle, card.image, type)
                            }
                            else -> PlaybackStarter.open(requireContext(), section, index)
                        }
                    } else if (card != null) {
                        when {
                            section.id.contains("album", ignoreCase = true) ->
                                (activity as? MainActivity)?.openAlbum(card.id)
                            section.id.contains("playlist", ignoreCase = true) ->
                                (activity as? MainActivity)?.openPlaylist(card.id)
                        }
                    }
                }
            }
        val onSeeAll: (HomeSection) -> Unit = { section ->
            (activity as? MainActivity)?.openSection(section.id)
        }
        val promotedAdapter = SectionAdapter(onCardClick, onSeeAll)
        val sectionsAdapter = SectionAdapter(onCardClick, onSeeAll)
        promotedSectionsAdapter = promotedAdapter
        homeSectionsAdapter = sectionsAdapter
        val shortcutsAdapter = LibraryShortcutsAdapter { category ->
            (activity as? MainActivity)?.openSection(category.sectionId)
        }
        this.shortcutsAdapter = shortcutsAdapter
        sectionsView = binding.sections
        binding.sections.layoutManager = LinearLayoutManager(requireContext())
        binding.sections.adapter = ConcatAdapter(promotedAdapter, shortcutsAdapter, sectionsAdapter)
        binding.retry.setOnClickListener { viewModel.refresh() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    val homeSections = data.toHomePreview(requireContext())
                    promotedAdapter.submit(homeSections.filter { it.id == "home_promoted" })
                    sectionsAdapter.submit(homeSections.filterNot { it.id == "home_promoted" })
                    binding.loading.isVisible = data.loading && data.isEmpty
                    binding.empty.isVisible = false
                }
            }
        }
    }

    /**
     * Activity configChanges forwards orientation here once. Fragment
     * onConfigurationChanged is intentionally not also used: that path plus
     * this one rebuilt every row twice per rotation.
     * Wait until the next layout so each section reads its own final width,
     * and drop a refresh that a quicker second rotation has already replaced.
     */
    fun onHostConfigurationChanged(newConfig: Configuration) {
        scheduleOrientationRefresh(newConfig.orientation)
    }

    private fun scheduleOrientationRefresh(orientation: Int) {
        val sections = sectionsView ?: return
        val generation = ++orientationGeneration
        sections.doOnNextLayout {
            if (generation != orientationGeneration) return@doOnNextLayout
            sections.post {
                if (generation != orientationGeneration || !isAdded) return@post
                if (resources.configuration.orientation != orientation) return@post
                shortcutsAdapter?.updateOrientation()
                promotedSectionsAdapter?.refreshCardWidths()
                homeSectionsAdapter?.refreshCardWidths()
            }
        }
        sections.requestLayout()
    }

    override fun onDestroyView() {
        orientationGeneration++
        sectionsView = null
        shortcutsAdapter = null
        promotedSectionsAdapter = null
        homeSectionsAdapter = null
        super.onDestroyView()
    }
}
