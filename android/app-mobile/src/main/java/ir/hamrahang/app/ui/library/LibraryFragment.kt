package ir.hamrahang.app.ui.library

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.R
import ir.hamrahang.app.ui.AccountSyncAction
import ir.hamrahang.app.ui.AudioAutoPlayPreferences
import ir.hamrahang.app.ui.VideoAutoPlayPreferences
import ir.hamrahang.app.ui.home.CardStyle
import ir.hamrahang.app.ui.home.HomeViewModel
import ir.hamrahang.app.ui.home.SectionAdapter
import ir.hamrahang.app.ui.home.toLibrarySections
import ir.hamrahang.app.ui.live.LivePlayback
import ir.hamrahang.app.ui.player.PlaybackStarter as PlayerPlaybackStarter
import ir.hamrahang.tv.data.local.ContentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LibraryFragment : Fragment(R.layout.fragment_library_mobile) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var sectionsAdapter: SectionAdapter? = null
    private var syncing = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val sections = view.findViewById<RecyclerView>(R.id.librarySections)
        val loading = view.findViewById<ProgressBar>(R.id.libraryLoading)
        val empty = view.findViewById<View>(R.id.libraryEmpty)
        val emptyText = view.findViewById<TextView>(R.id.libraryEmptyText)
        val refresh = view.findViewById<TextView>(R.id.libraryRefresh)
        val retry = view.findViewById<View>(R.id.libraryRetry)

        val adapter = SectionAdapter(
            onCardClick = ::onCardClick,
            onSeeAll = { section ->
                (activity as? MainActivity)?.openSection(section.id)
            }
        )
        sectionsAdapter = adapter
        sections.layoutManager = LinearLayoutManager(requireContext())
        sections.itemAnimator = null
        sections.adapter = adapter

        refresh.setOnClickListener { syncLibrary(refresh, loading) }
        retry.setOnClickListener { syncLibrary(refresh, loading) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    val librarySections = data.toLibrarySections(requireContext())
                    val atTop = !sections.canScrollVertically(-1)
                    adapter.submit(librarySections)
                    if (atTop) sections.scrollToPosition(0)
                    loading.isVisible = data.loading && data.isEmpty
                    empty.isVisible = !data.loading && librarySections.isEmpty()
                    sections.isVisible = librarySections.isNotEmpty()
                    if (librarySections.isEmpty() && data.loading) {
                        emptyText.setText(R.string.library_empty)
                    }
                }
            }
        }
    }

    private fun syncLibrary(refresh: View, loading: View) {
        if (syncing) return
        syncing = true
        refresh.isEnabled = false
        loading.isVisible = true
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val success = AccountSyncAction.sync(requireContext())
                if (!isAdded) return@launch
                when {
                    success -> {
                        Toast.makeText(requireContext(), R.string.settings_sync_success, Toast.LENGTH_SHORT).show()
                        viewModel.refresh()
                    }
                    else -> {
                        val message = if (ir.hamrahang.tv.data.auth.AuthSessionStore.isLoggedIn(requireContext())) {
                            R.string.settings_sync_failed
                        } else {
                            R.string.settings_sync_sign_in
                        }
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (isAdded) Toast.makeText(requireContext(), R.string.settings_sync_failed, Toast.LENGTH_SHORT).show()
            } finally {
                syncing = false
                if (isAdded) {
                    refresh.isEnabled = true
                    loading.isVisible = false
                }
            }
        }
    }

    private fun onCardClick(section: ir.hamrahang.app.ui.home.HomeSection, index: Int) {
        val card = section.cards.getOrNull(index) ?: return
        val activity = activity as? MainActivity ?: return

        if (section.id == ir.hamrahang.app.ui.home.FAVORITE_LIVE_RADIO_SECTION_ID ||
            section.id == ir.hamrahang.app.ui.home.FAVORITE_LIVE_TV_SECTION_ID
        ) {
            val channels = viewModel.data.value.liveChannels
            channels.firstOrNull { it.id == card.id }?.let { live ->
                when {
                    live.isVideo && !VideoAutoPlayPreferences.isEnabled(requireContext()) ->
                        activity.openVideoDetail(
                            "live_${live.id}", live.title,
                            live.owner?.takeIf { it.id != 0L }?.name.orEmpty(),
                            live.thumb, ContentType.LIVE
                        )
                    !live.isVideo && !AudioAutoPlayPreferences.isEnabled(requireContext()) ->
                        activity.openLiveDetail(live.id, live, channels)
                    else -> LivePlayback.play(requireContext(), live, channels)
                }
            }
            return
        }

        if (section.style == CardStyle.CIRCLE) {
            activity.openArtist(card.id)
            return
        }

        val type = card.contentType
        if (type == null) {
            when {
                section.id.contains("album", ignoreCase = true) -> activity.openAlbum(card.id)
                section.id.contains("playlist", ignoreCase = true) -> activity.openPlaylist(card.id)
            }
            return
        }

        val openAudioDetail = !AudioAutoPlayPreferences.isEnabled(requireContext()) &&
            (type == ContentType.SONG || type == ContentType.PODCAST)
        val openVideoDetail = !VideoAutoPlayPreferences.isEnabled(requireContext()) &&
            (type == ContentType.VIDEO || type == ContentType.MUSICVIDEO)

        when {
            type == ContentType.PLAYLIST -> activity.openPlaylist(card.id)
            type == ContentType.ALBUM -> activity.openAlbum(card.id)
            openAudioDetail -> activity.openAudioDetail(card.id, type, section, index)
            openVideoDetail -> activity.openVideoDetail(card.id, card.title, card.subtitle, card.image, type)
            else -> PlayerPlaybackStarter.open(requireContext(), section, index)
        }
    }

    /** Forwarded by MainActivity, which handles orientation changes itself. */
    fun onHostConfigurationChanged(newConfig: Configuration) {
        view?.post { sectionsAdapter?.refreshCardWidths() }
    }

    override fun onDestroyView() {
        sectionsAdapter = null
        super.onDestroyView()
    }
}
