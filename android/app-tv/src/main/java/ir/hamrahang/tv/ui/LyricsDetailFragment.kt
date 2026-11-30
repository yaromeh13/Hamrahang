package ir.hamrahang.tv.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.R
import ir.hamrahang.tv.lyrics.LyricsEngine
import ir.hamrahang.tv.lyrics.LyricsParser
import ir.hamrahang.tv.lyrics.LyricsScope
import ir.hamrahang.tv.lyrics.LyricsSettings
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerState
import kotlinx.coroutines.launch

/** Static item lyrics or a live lyrics view synchronized to the active player. */
class LyricsDetailFragment : Fragment(R.layout.fragment_lyrics_detail) {

    private val engine = LyricsEngine()
    private lateinit var preferences: ir.hamrahang.tv.lyrics.LyricsPreferences
    private lateinit var titleView: TextView
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: LyricsDetailAdapter
    private var parsed = ir.hamrahang.tv.lyrics.ParsedLyrics(emptyList())
    private var lastBody: String? = null
    private var lastActive = Int.MIN_VALUE
    private var playerMode = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        playerMode = requireArguments().getBoolean(ARG_PLAYER)
        preferences = LyricsSettings(requireContext()).read()
        titleView = view.findViewById(R.id.lyricsPageTitle)
        recycler = view.findViewById(R.id.lyricsPageRecycler)
        adapter = LyricsDetailAdapter(preferences, playerMode) { line ->
            if (!playerMode) return@LyricsDetailAdapter
            val time = line.timeMs ?: return@LyricsDetailAdapter
            PlayerManager.seekTo((time + parsed.offsetMs).coerceAtLeast(0L))
        }
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        recycler.itemAnimator = null
        recycler.overScrollMode = View.OVER_SCROLL_NEVER
        recycler.isFocusable = true
        recycler.isFocusableInTouchMode = true

        view.findViewById<ImageButton>(R.id.lyricsPageBack).setOnClickListener { closePage() }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = closePage()
            }
        )

        if (playerMode) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    launch {
                        PlayerState.playbackInfo.collect { info ->
                            titleView.text = info.title
                            val language = if (preferences.language == "auto") "fa" else preferences.language
                            val body = LyricsParser.selectEntry(info.lyricsEntries, language)?.body
                                ?: info.lyrics
                            loadBody(body)
                            renderPlayer(
                                PlayerState.uiState.value.position,
                                info.mediaType == MediaType.VIDEO
                            )
                        }
                    }
                    launch {
                        PlayerState.uiState.collect { state ->
                            renderPlayer(
                                state.position,
                                PlayerState.playbackInfo.value.mediaType == MediaType.VIDEO
                            )
                        }
                    }
                }
            }
        } else {
            titleView.text = requireArguments().getString(ARG_TITLE).orEmpty()
            loadBody(requireArguments().getString(ARG_BODY))
            renderStatic()
        }
    }

    private fun closePage() {
        if (parentFragment != null) {
            parentFragment?.view?.findViewById<View>(R.id.playerLyricsPageOverlay)?.visibility = View.GONE
        }
        parentFragmentManager.popBackStack()
    }

    private fun loadBody(body: String?) {
        if (body == lastBody) return
        lastBody = body
        engine.load(body)
        parsed = engine.current()
        lastActive = Int.MIN_VALUE
    }

    private fun renderStatic() {
        val lines = parsed.lines.filterNot { it.isIntro }
        adapter.submit(lines, -1, synced = false)
        recycler.isVisible = lines.any { it.text.isNotBlank() }
    }

    private fun renderPlayer(positionMs: Long, isVideo: Boolean) {
        val frame = engine.frame(
            positionMs = positionMs,
            preferences = preferences,
            scope = LyricsScope.PLAYER,
            isVideo = isVideo
        )
        adapter.submit(frame.lines, frame.activeIndex, synced = true)
        recycler.isVisible = frame.lines.any { it.text.isNotBlank() }
        if (frame.activeIndex >= 0 && frame.activeIndex != lastActive) {
            lastActive = frame.activeIndex
            recycler.post {
                if (recycler.isAttachedToWindow) recycler.smoothScrollToPosition(frame.activeIndex)
            }
        }
    }

    companion object {
        private const val ARG_PLAYER = "lyrics_page_player"
        private const val ARG_TITLE = "lyrics_page_title"
        private const val ARG_BODY = "lyrics_page_body"

        fun newStatic(title: String, body: String) = LyricsDetailFragment().apply {
            arguments = Bundle().apply {
                putBoolean(ARG_PLAYER, false)
                putString(ARG_TITLE, title)
                putString(ARG_BODY, body)
            }
        }

        fun newPlayer() = LyricsDetailFragment().apply {
            arguments = Bundle().apply { putBoolean(ARG_PLAYER, true) }
        }
    }
}
