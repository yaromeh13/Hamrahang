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
    private var latestActiveLyricsIndex = -1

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
                    return true
                }

                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val nextSize = (lyricsTextSizeSp * detector.scaleFactor)
                        .coerceIn(MIN_LYRICS_TEXT_SIZE_SP, MAX_LYRICS_TEXT_SIZE_SP)
                    if (kotlin.math.abs(nextSize - lyricsTextSizeSp) >= 0.25f) {
                        lyricsTextSizeSp = nextSize
                        adapter.setTextSizeSp(lyricsTextSizeSp)
                    }
                    return true
                }

                override fun onScaleEnd(detector: ScaleGestureDetector) {
                    isPinchingLyrics = false
                    val activeIndex = latestActiveLyricsIndex
                    if (activeIndex >= 0) {
                        recycler.post {
                            if (recycler.isAttachedToWindow) {
                                (recycler.layoutManager as? LinearLayoutManager)
                                    ?.scrollToPositionWithOffset(activeIndex, recycler.height / 3)
                            }
                        }
                    }
                }
            }
        )

        recycler.addOnItemTouchListener(object : RecyclerView.SimpleOnItemTouchListener() {
            private var lastEventTime = Long.MIN_VALUE
            private var lastAction = -1
            private var lastPointerCount = -1
            private var lastX0 = Float.NaN
            private var lastY0 = Float.NaN
            private var lastX1 = Float.NaN
            private var lastY1 = Float.NaN

            private fun feedDetector(event: android.view.MotionEvent): Boolean {
                // Avoid processing the same event twice while still accepting distinct
                // MOVE events that happen to share the same millisecond timestamp.
                val x0 = if (event.pointerCount > 0) event.getX(0) else Float.NaN
                val y0 = if (event.pointerCount > 0) event.getY(0) else Float.NaN
                val x1 = if (event.pointerCount > 1) event.getX(1) else Float.NaN
                val y1 = if (event.pointerCount > 1) event.getY(1) else Float.NaN
                val duplicate = event.eventTime == lastEventTime &&
                    event.actionMasked == lastAction &&
                    event.pointerCount == lastPointerCount &&
                    x0 == lastX0 && y0 == lastY0 && x1 == lastX1 && y1 == lastY1
                if (!duplicate) {
                    lastEventTime = event.eventTime
                    lastAction = event.actionMasked
                    lastPointerCount = event.pointerCount
                    lastX0 = x0
                    lastY0 = y0
                    lastX1 = x1
                    lastY1 = y1
                    scaleDetector.onTouchEvent(event)
                }
                return scaleDetector.isInProgress
            }

            override fun onInterceptTouchEvent(
                recyclerView: RecyclerView,
                event: android.view.MotionEvent
            ): Boolean = feedDetector(event)

            override fun onTouchEvent(
                recyclerView: RecyclerView,
                event: android.view.MotionEvent
            ) {
                feedDetector(event)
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
        latestActiveLyricsIndex = frame.activeIndex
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
