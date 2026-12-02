package ir.hamrahang.app.ui.player

import android.os.Bundle
import android.view.ScaleGestureDetector
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import ir.hamrahang.app.R
import ir.hamrahang.tv.lyrics.LyricsEngine
import ir.hamrahang.tv.lyrics.LyricsParser
import ir.hamrahang.tv.lyrics.LyricsScope
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerState
import kotlinx.coroutines.launch

/** Full lyrics page with independent static-detail and synchronized-player modes. */
class LyricsDetailFragment : Fragment(R.layout.fragment_lyrics_detail_mobile) {

    private val engine = LyricsEngine()
    private lateinit var toolbar: MaterialToolbar
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: LyricsDetailAdapter
    private var parsed = ir.hamrahang.tv.lyrics.ParsedLyrics(emptyList())
    private var lastBody: String? = null
    private var lastActiveIndex = Int.MIN_VALUE
    private var playerMode = false
    private var lyricsTextSizeSp = DEFAULT_LYRICS_TEXT_SIZE_SP
    private var isPinchingLyrics = false
    private var consumePinchGesture = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        playerMode = requireArguments().getBoolean(ARG_PLAYER)
        lyricsTextSizeSp = savedInstanceState?.getFloat(STATE_TEXT_SIZE)
            ?.coerceIn(MIN_LYRICS_TEXT_SIZE_SP, MAX_LYRICS_TEXT_SIZE_SP)
            ?: DEFAULT_LYRICS_TEXT_SIZE_SP
        toolbar = view.findViewById(R.id.lyricsDetailToolbar)
        recycler = view.findViewById(R.id.lyricsDetailRecycler)
        adapter = LyricsDetailAdapter(playerMode) { line ->
            val time = line.timeMs ?: return@LyricsDetailAdapter
            PlayerManager.seekTo((time + parsed.offsetMs).coerceAtLeast(0L))
        }
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter
        adapter.setTextSizeSp(lyricsTextSizeSp)
        setupLyricsPinchZoom()
        recycler.itemAnimator = null
        recycler.overScrollMode = View.OVER_SCROLL_NEVER
        recycler.clipToPadding = false

        toolbar.setNavigationOnClickListener { closePage() }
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
                            toolbar.title = info.title
                            val source = info.lyrics?.takeIf { it.isNotBlank() }
                                ?: info.lyricsEntries.firstOrNull { !it.body.isNullOrBlank() }?.body
                            loadBody(source)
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
            toolbar.title = requireArguments().getString(ARG_TITLE).orEmpty()
            loadBody(requireArguments().getString(ARG_BODY))
            renderStatic()
        }
    }

    private fun setupLyricsPinchZoom() {
        val scaleDetector = ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                    isPinchingLyrics = true
                    consumePinchGesture = true
                    return true
                }

                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    lyricsTextSizeSp = (lyricsTextSizeSp * detector.scaleFactor)
                        .coerceIn(MIN_LYRICS_TEXT_SIZE_SP, MAX_LYRICS_TEXT_SIZE_SP)
                    adapter.setTextSizeSp(lyricsTextSizeSp)
                    return true
                }

                override fun onScaleEnd(detector: ScaleGestureDetector) {
                    isPinchingLyrics = false
                }
            }
        )

        recycler.addOnItemTouchListener(object : RecyclerView.SimpleOnItemTouchListener() {
            private fun handleScaleEvent(event: android.view.MotionEvent): Boolean {
                scaleDetector.onTouchEvent(event)
                val consume = consumePinchGesture || event.pointerCount > 1
                if (event.actionMasked == android.view.MotionEvent.ACTION_UP ||
                    event.actionMasked == android.view.MotionEvent.ACTION_CANCEL
                ) {
                    consumePinchGesture = false
                }
                return consume
            }

            override fun onInterceptTouchEvent(
                recyclerView: RecyclerView,
                event: android.view.MotionEvent
            ): Boolean = handleScaleEvent(event)

            override fun onTouchEvent(
                recyclerView: RecyclerView,
                event: android.view.MotionEvent
            ) {
                handleScaleEvent(event)
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putFloat(STATE_TEXT_SIZE, lyricsTextSizeSp)
        super.onSaveInstanceState(outState)
    }

    private fun closePage() {
        parentFragmentManager.popBackStack()
    }

    private fun loadBody(body: String?) {
        if (body == lastBody) return
        lastBody = body
        engine.load(body)
        parsed = engine.current()
        lastActiveIndex = Int.MIN_VALUE
    }

    private fun renderStatic() {
        val frame = engine.frame(
            positionMs = 0L,
            preferences = LyricsEngine.defaultPreferences(LyricsScope.CARD),
            scope = LyricsScope.CARD
        )
        adapter.submit(frame.lines, -1, synced = false)
        recycler.isVisible = frame.lines.any { it.text.isNotBlank() }
    }

    private fun renderPlayer(positionMs: Long, isVideo: Boolean) {
        val frame = engine.frame(
            positionMs = positionMs.coerceAtLeast(0L),
            preferences = LyricsEngine.defaultPreferences(LyricsScope.PLAYER),
            scope = LyricsScope.PLAYER,
            isVideo = isVideo
        )
        adapter.submit(frame.lines, frame.activeIndex, synced = true)
        recycler.isVisible = frame.lines.any { it.text.isNotBlank() }
        if (frame.activeIndex >= 0 && frame.activeIndex != lastActiveIndex) {
            lastActiveIndex = frame.activeIndex
            recycler.post {
                if (recycler.isAttachedToWindow && !isPinchingLyrics) {
                    recycler.smoothScrollToPosition(frame.activeIndex)
                }
            }
        }
    }

    companion object {
        private const val DEFAULT_LYRICS_TEXT_SIZE_SP = 18f
        private const val MIN_LYRICS_TEXT_SIZE_SP = 14f
        private const val MAX_LYRICS_TEXT_SIZE_SP = 38f
        private const val STATE_TEXT_SIZE = "lyrics_detail_text_size_sp"
        private const val ARG_PLAYER = "lyrics_player_mode"
        private const val ARG_TITLE = "lyrics_title"
        private const val ARG_BODY = "lyrics_body"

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
