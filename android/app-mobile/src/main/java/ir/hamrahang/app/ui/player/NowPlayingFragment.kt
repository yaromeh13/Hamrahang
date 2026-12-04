package ir.hamrahang.app.ui.player

import ir.hamrahang.app.ui.MoreSheetDialogFragment

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.Player
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView
import ir.hamrahang.app.R
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.ui.device.DeviceQueue
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.lyrics.LyricsEngine
import ir.hamrahang.tv.lyrics.LyricsScope
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlaybackState
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerState
import ir.hamrahang.tv.util.displayTitle
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Full-screen now-playing view; background follows the cover color wash. */
class NowPlayingFragment : Fragment(R.layout.fragment_now_playing) {

    private var seekUserDragging = false
    private var favoriteJob: Job? = null
    private var closeAnimationRunning = false
    private var dragTracking = false
    private var dragActive = false
    private var dragStartX = 0f
    private var dragStartY = 0f
    private var dragStartTranslation = 0f
    private var dragVelocity: VelocityTracker? = null

    private lateinit var portraitRoot: View
    private lateinit var landscapeRoot: View

    // Portrait
    private lateinit var art: ShapeableImageView
    private lateinit var title: TextView
    private lateinit var subtitle: TextView
    private lateinit var playPause: ImageButton
    private lateinit var bookmark: ImageButton
    private lateinit var seek: SeekBar
    private lateinit var positionTv: TextView
    private lateinit var durationTv: TextView
    private lateinit var lyricsBox: View
    private lateinit var lyricsPrev: TextView
    private lateinit var lyricsActive: TextView
    private lateinit var lyricsNext: TextView
    private lateinit var queueRv: RecyclerView
    private val lyricsEngine = LyricsEngine()
    private var hasLyrics = false

    // Landscape mirrors
    private lateinit var artLand: ShapeableImageView
    private lateinit var titleLand: TextView
    private lateinit var bookmarkLand: ImageButton
    private lateinit var seekLand: SeekBar
    private lateinit var positionLand: TextView
    private lateinit var durationLand: TextView
    private lateinit var queueRvLand: RecyclerView

    private val queueAdapter = QueueAdapter(
        onClick = { item ->
            PlaybackManager.session.value?.let { session ->
                val index = session.items.indexOfFirst { it.id == item.id }
                if (index >= 0) PlaybackManager.play(index)
            }
        },
        onMore = { item ->
            MoreSheetDialogFragment.show(parentFragmentManager, item)
        }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.translationY = 0f
        view.alpha = 1f
        closeAnimationRunning = false
        portraitRoot = view.findViewById(R.id.nowPlayingPortrait)
        landscapeRoot = view.findViewById(R.id.nowPlayingLandscape)

        art = view.findViewById(R.id.nowPlayingArt)
        title = view.findViewById(R.id.nowPlayingTitle)
        subtitle = view.findViewById(R.id.nowPlayingSubtitle)
        playPause = view.findViewById(R.id.nowPlayingPlayPause)
        bookmark = view.findViewById(R.id.nowPlayingBookmark)
        seek = view.findViewById(R.id.nowPlayingSeek)
        positionTv = view.findViewById(R.id.nowPlayingPosition)
        durationTv = view.findViewById(R.id.nowPlayingDuration)
        lyricsBox = view.findViewById(R.id.nowPlayingLyricsBox)
        lyricsPrev = view.findViewById(R.id.nowPlayingLyricsPrev)
        lyricsActive = view.findViewById(R.id.nowPlayingLyricsActive)
        lyricsNext = view.findViewById(R.id.nowPlayingLyricsNext)
        queueRv = view.findViewById(R.id.nowPlayingQueue)

        artLand = view.findViewById(R.id.nowPlayingArtLand)
        titleLand = view.findViewById(R.id.nowPlayingTitleLand)
        bookmarkLand = view.findViewById(R.id.nowPlayingBookmarkLand)
        seekLand = view.findViewById(R.id.nowPlayingSeekLand)
        positionLand = view.findViewById(R.id.nowPlayingPositionLand)
        durationLand = view.findViewById(R.id.nowPlayingDurationLand)
        queueRvLand = view.findViewById(R.id.nowPlayingQueueLand)

        queueRv.layoutManager = LinearLayoutManager(requireContext())
        queueRv.adapter = queueAdapter
        queueRvLand.layoutManager = LinearLayoutManager(requireContext())
        queueRvLand.adapter = queueAdapter

        bindClicks(view)
        applyOrientation(resources.configuration.orientation)
        collectState()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientation(newConfig.orientation)
    }

    private fun applyOrientation(orientation: Int) {
        val landscape = orientation == Configuration.ORIENTATION_LANDSCAPE
        portraitRoot.visibility = if (landscape) View.GONE else View.VISIBLE
        landscapeRoot.visibility = if (landscape) View.VISIBLE else View.GONE
    }

    private fun bindClicks(view: View) {
        val minimize = { closePlayerAnimated() }
        view.findViewById<ImageButton>(R.id.nowPlayingMinimize).setOnClickListener { minimize() }
        view.findViewById<ImageButton>(R.id.nowPlayingMinimizeLand).setOnClickListener { minimize() }

        playPause.setOnClickListener { PlayerManager.toggle() }

        view.findViewById<ImageButton>(R.id.nowPlayingPrev).setOnClickListener {
            PlaybackManager.previous()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingNext).setOnClickListener {
            PlaybackManager.next()
        }

        view.findViewById<ImageButton>(R.id.nowPlayingShuffle).setOnClickListener {
            PlaybackManager.toggleShuffle()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingRepeat).setOnClickListener {
            PlaybackManager.toggleRepeat()
        }

        bookmark.setOnClickListener { toggleFavorite() }
        bookmarkLand.setOnClickListener { toggleFavorite() }

        val openFullscreen = {
            if (PlayerState.playbackInfo.value.mediaType == MediaType.VIDEO) {
                startActivity(Intent(requireContext(), VideoActivity::class.java))
            } else {
                Toast.makeText(requireContext(), R.string.fullscreen_audio_only, Toast.LENGTH_SHORT)
                    .show()
            }
        }
        view.findViewById<ImageButton>(R.id.nowPlayingFullscreen).setOnClickListener { openFullscreen() }
        view.findViewById<ImageButton>(R.id.nowPlayingFullscreenLand).setOnClickListener { openFullscreen() }

        val shareTrack = {
            val info = PlayerState.playbackInfo.value
            val text = buildString {
                append(info.title)
                val artists = info.artists.joinToString(" · ") { it.displayTitle() }
                if (artists.isNotBlank()) append(" — ").append(artists)
                append("\nhttps://hamrahang.ir")
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.share)))
        }
        view.findViewById<ImageButton>(R.id.nowPlayingShare).setOnClickListener { shareTrack() }
        view.findViewById<ImageButton>(R.id.nowPlayingShareLand).setOnClickListener { shareTrack() }

        val openLyrics = {
            if (!hasLyrics) {
                Toast.makeText(requireContext(), R.string.no_lyrics, Toast.LENGTH_SHORT).show()
            } else {
                (activity as? MainActivity)?.openPlayerLyrics()
            }
        }
        lyricsBox.setOnClickListener { openLyrics() }
        view.findViewById<ImageButton>(R.id.nowPlayingLyricsBtn).setOnClickListener { openLyrics() }
        view.findViewById<ImageButton>(R.id.nowPlayingLyricsBtnLand).setOnClickListener { openLyrics() }

        // More always describes the currently selected playback item.
        view.findViewById<ImageButton>(R.id.nowPlayingMore).setOnClickListener {
            MoreSheetDialogFragment.showCurrent(parentFragmentManager)
        }
        view.findViewById<ImageButton>(R.id.nowPlayingMoreLand).setOnClickListener {
            MoreSheetDialogFragment.showCurrent(parentFragmentManager)
        }

        listOf(R.id.nowPlayingDownload, R.id.nowPlayingDownloadLand).forEach { id ->
            view.findViewById<ImageButton>(id).setOnClickListener {
                MoreSheetDialogFragment.showDownloadCurrent(parentFragmentManager)
            }
        }

        listOf(R.id.nowPlayingCast, R.id.nowPlayingCastLand).forEach { id ->
            view.findViewById<ImageButton>(id).setOnClickListener {
                ir.hamrahang.app.cast.RemotePicker.show(requireActivity())
            }
        }
        // Highlight the cast buttons while a Cast device or Hamrahang TV is connected.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ir.hamrahang.app.cast.RemotePlaybackRouter.connectedLabel.collect { label ->
                    val connected = label != null
                    val tint = android.content.res.ColorStateList.valueOf(
                        if (connected) android.graphics.Color.parseColor("#BB231A") else android.graphics.Color.WHITE
                    )
                    listOf(R.id.nowPlayingCast, R.id.nowPlayingCastLand).forEach { id ->
                        view.findViewById<ImageButton>(id).imageTintList = tint
                    }
                }
            }
        }

        // Add-to-playlist remains reserved for a later feature.
        listOf(R.id.nowPlayingAddPlaylist, R.id.nowPlayingAddPlaylistLand).forEach { id ->
            view.findViewById<ImageButton>(id).setOnClickListener {
                Toast.makeText(requireContext(), R.string.coming_soon, Toast.LENGTH_SHORT).show()
            }
        }

        bindSeek(seek, mirror = seekLand)
        bindSeek(seekLand, mirror = seek)
    }

    /** Activity-level observer so a downward drag can start over player content. */
    fun handlePlayerDrag(event: MotionEvent): Boolean {
        val root = view ?: return false
        if (closeAnimationRunning || !isAdded) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                // Dismiss only when the finger goes down on content that is already at its top;
                // otherwise this whole gesture belongs to scrolling.
                dragTracking = !canScrollUpAt(root, event.rawX, event.rawY)
                dragActive = false
                dragStartX = event.rawX
                dragStartY = event.rawY
                dragStartTranslation = root.translationY
                dragVelocity?.recycle()
                dragVelocity = VelocityTracker.obtain().also { it.addMovement(event) }
                return false
            }
            MotionEvent.ACTION_MOVE -> {
                if (!dragTracking) return false
                dragVelocity?.addMovement(event)
                val dx = event.rawX - dragStartX
                val dy = event.rawY - dragStartY
                if (!dragActive) {
                    val threshold = 12f * resources.displayMetrics.density
                    // A gesture that first scrolls up or moves sideways never turns into dismiss.
                    if (dy < -threshold ||
                        (kotlin.math.abs(dx) > threshold && kotlin.math.abs(dx) > kotlin.math.abs(dy))
                    ) {
                        dragTracking = false
                        return false
                    }
                    if (dy <= threshold || kotlin.math.abs(dy) < kotlin.math.abs(dx) * 1.15f) return false
                    dragActive = true
                    root.animate().cancel()
                }
                root.translationY = (dragStartTranslation + dy).coerceAtLeast(0f)
                root.alpha = (1f - root.translationY / (root.height.coerceAtLeast(1) * 2f)).coerceIn(0.78f, 1f)
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!dragTracking) return false
                dragVelocity?.addMovement(event)
                dragVelocity?.computeCurrentVelocity(1000)
                val velocityY = dragVelocity?.yVelocity ?: 0f
                val wasDragging = dragActive
                dragTracking = false
                dragActive = false
                dragVelocity?.recycle()
                dragVelocity = null
                if (!wasDragging) return false
                val dismissDistance = maxOf(96f * resources.displayMetrics.density, root.height * 0.22f)
                if (root.translationY >= dismissDistance || velocityY >= 950f) {
                    closePlayerAnimated()
                } else {
                    root.animate().translationY(0f).alpha(1f).setDuration(210L)
                        .setInterpolator(android.view.animation.DecelerateInterpolator()).start()
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                val wasDragging = dragActive
                dragTracking = false
                dragActive = false
                dragVelocity?.recycle()
                dragVelocity = null
                if (wasDragging) {
                    root.animate().translationY(0f).alpha(1f).setDuration(180L).start()
                    return true
                }
            }
        }
        return false
    }

    /** True when a view under the finger (at screen position x, y) is scrolled down. */
    private fun canScrollUpAt(view: View, x: Float, y: Float): Boolean {
        if (!view.isShown) return false
        val location = IntArray(2)
        view.getLocationOnScreen(location)
        if (x < location[0] || x >= location[0] + view.width ||
            y < location[1] || y >= location[1] + view.height
        ) return false
        if (view.canScrollVertically(-1)) return true
        val group = view as? android.view.ViewGroup ?: return false
        return (0 until group.childCount).any { canScrollUpAt(group.getChildAt(it), x, y) }
    }

    private fun closePlayerAnimated() {
        val root = view ?: return
        if (closeAnimationRunning) return
        closeAnimationRunning = true
        dragTracking = false
        dragActive = false
        dragVelocity?.recycle()
        dragVelocity = null
        val remaining = (root.height - root.translationY).coerceAtLeast(1f)
        val duration = (240f * remaining / root.height.coerceAtLeast(1)).toLong().coerceIn(90L, 240L)
        root.animate().cancel()
        root.animate().translationY(root.height.toFloat()).alpha(0.86f)
            .setDuration(duration)
            .setInterpolator(android.view.animation.AccelerateDecelerateInterpolator())
            .withEndAction { if (isAdded) parentFragmentManager.popBackStack() }
            .start()
    }

    override fun onDestroyView() {
        dragVelocity?.recycle()
        dragVelocity = null
        dragTracking = false
        dragActive = false
        super.onDestroyView()
    }
    private fun bindSeek(bar: SeekBar, mirror: SeekBar) {
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                mirror.progress = progress
                val duration = PlayerState.uiState.value.duration.coerceAtLeast(1L)
                val pos = duration * progress / 1000L
                positionTv.text = formatMs(pos)
                positionLand.text = formatMs(pos)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                seekUserDragging = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                seekUserDragging = false
                val duration = PlayerState.uiState.value.duration.coerceAtLeast(1L)
                val progress = seekBar?.progress ?: 0
                PlayerManager.seekTo(duration * progress / 1000L)
            }
        })
    }

    private fun collectState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    PlayerState.playbackInfo.collect { info ->
                        title.text = info.title
                        titleLand.text = info.title
                        val artistLine = info.artists.joinToString(" · ") { it.displayTitle() }
                            .ifBlank {
                                // Live channels and device files carry their own subtitle.
                                PlaybackManager.currentItem.value?.liveMedia?.artist
                                    ?: info.mediaId.orEmpty()
                            }
                        subtitle.text = artistLine

                        loadArt(art, info.artwork)
                        loadArt(artLand, info.artwork)
                        ArtworkAtmosphere.apply(requireView(), info.artwork)

                        loadLyricsSource(info.lyrics, info.lyricsEntries.mapNotNull { it.body })
                        renderLyricsFocus(PlayerState.uiState.value.position)

                        // Prefer queue item content type (song / MV / podcast) over coarse mediaType.
                        val type = PlaybackManager.currentItem.value?.contentType
                            ?: when (info.mediaType) {
                                MediaType.VIDEO -> ContentType.VIDEO
                                else -> ContentType.SONG
                            }
                        refreshFavoriteIcon(info.mediaId, type)
                    }
                }
                launch {
                    PlayerState.uiState.collect { state ->
                        val playing = state.playbackState == PlaybackState.PLAYING
                        val playIcon = if (playing) R.drawable.ic_pause else R.drawable.ic_play
                        playPause.setImageResource(playIcon)

                        if (!seekUserDragging) {
                            val duration = state.duration.coerceAtLeast(0L)
                            val position = state.position.coerceAtLeast(0L)
                            val progress = if (duration > 0) {
                                ((position * 1000L) / duration).toInt().coerceIn(0, 1000)
                            } else {
                                0
                            }
                            seek.progress = progress
                            seekLand.progress = progress
                            positionTv.text = formatMs(position)
                            positionLand.text = formatMs(position)
                            durationTv.text = formatMs(duration)
                            durationLand.text = formatMs(duration)
                        }

                        renderLyricsFocus(state.position)
                        tintShuffle(state.shuffle)
                        tintRepeat(state.repeatMode)
                    }
                }
                launch {
                    PlaybackManager.session.collect { session ->
                        val items = session?.items.orEmpty()
                        queueAdapter.submit(items, session?.currentIndex ?: -1)
                    }
                }
            }
        }
    }

    private fun loadArt(target: ImageView, artwork: Any?) {
        Glide.with(target)
            .load(artwork)
            .placeholder(ir.hamrahang.core.R.drawable.bg_placeholder_song)
            .error(ir.hamrahang.core.R.drawable.bg_placeholder_song)
            .centerCrop()
            .into(target)
    }

    private fun tintShuffle(enabled: Boolean) {
        val color = if (enabled) 0xFFE57373.toInt() else 0xFFFFFFFF.toInt()
        view?.findViewById<ImageButton>(R.id.nowPlayingShuffle)?.setColorFilter(color)
    }

    private fun tintRepeat(mode: Int) {
        val icon = when (mode) {
            Player.REPEAT_MODE_ONE -> R.drawable.ic_player_repeat_one
            else -> R.drawable.ic_player_repeat
        }
        val active = mode != Player.REPEAT_MODE_OFF
        val color = if (active) 0xFFE57373.toInt() else 0xFFFFFFFF.toInt()
        view?.findViewById<ImageButton>(R.id.nowPlayingRepeat)?.apply {
            setImageResource(icon)
            setColorFilter(color)
        }
    }

    private fun resolveMediaId(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        // A file on the phone has no server id; its digits must not match an online item.
        if (DeviceQueue.isDeviceId(raw)) return null
        return raw.toLongOrNull()
            ?: raw.substringAfterLast(':').toLongOrNull()
            ?: raw.filter { it.isDigit() }.toLongOrNull()
    }

    private fun currentContentType(): ContentType =
        PlaybackManager.currentItem.value?.contentType
            ?: when (PlayerState.playbackInfo.value.mediaType) {
                MediaType.VIDEO -> ContentType.VIDEO
                else -> ContentType.SONG
            }

    private fun refreshFavoriteIcon(mediaId: String?, type: ContentType) {
        favoriteJob?.cancel()
        val idLong = resolveMediaId(mediaId) ?: run {
            setBookmarkFilled(false)
            return
        }
        favoriteJob = viewLifecycleOwner.lifecycleScope.launch {
            val fav = FavoriteManager.isFavorite(idLong, type)
            setBookmarkFilled(fav)
        }
    }

    private fun toggleFavorite() {
        val info = PlayerState.playbackInfo.value
        if (DeviceQueue.isDeviceId(info.mediaId)) {
            Toast.makeText(requireContext(), R.string.device_no_bookmark, Toast.LENGTH_SHORT).show()
            return
        }
        val idLong = resolveMediaId(info.mediaId) ?: return
        val type = currentContentType()
        viewLifecycleOwner.lifecycleScope.launch {
            val added = FavoriteManager.toggle(idLong, type)
            setBookmarkFilled(added)
        }
    }

    private fun loadLyricsSource(raw: String?, entryBodies: List<String>) {
        val source = raw?.takeIf { it.isNotBlank() }
            ?: entryBodies.firstOrNull { it.isNotBlank() }
        if (source.isNullOrBlank()) {
            hasLyrics = false
            lyricsEngine.load(null)
            lyricsBox.visibility = View.GONE
            return
        }
        lyricsEngine.load(source)
        // MINI/mount scope filters intro lines; empty after filter still hides the box.
        // Mini surface always uses FOCUS (MINI scope); intro lines filtered here.
        val frame = lyricsEngine.frame(
            positionMs = 0L,
            preferences = LyricsEngine.defaultPreferences(LyricsScope.MINI),
            scope = LyricsScope.MINI,
            isVideo = false
        )
        hasLyrics = frame.lines.isNotEmpty()
        lyricsBox.visibility = if (hasLyrics) View.VISIBLE else View.GONE
    }

    /**
     * Focus mode for the mini lyrics surface: previous (dim) / active (bright) / next (dim).
     * Uses LyricsScope.MINI so [intro] lines are filtered on this mount-style box.
     */
    private fun renderLyricsFocus(positionMs: Long) {
        if (!hasLyrics) {
            lyricsBox.visibility = View.GONE
            return
        }
        val frame = lyricsEngine.frame(
            positionMs = positionMs,
            preferences = LyricsEngine.defaultPreferences(LyricsScope.MINI),
            scope = LyricsScope.MINI,
            isVideo = false
        )
        if (frame.lines.isEmpty()) {
            lyricsBox.visibility = View.GONE
            return
        }
        lyricsBox.visibility = View.VISIBLE
        val idx = frame.activeIndex
        // Untimed lyrics: show first lines as static focus block.
        if (idx < 0) {
            lyricsPrev.text = ""
            lyricsActive.text = frame.lines.getOrNull(0)?.text.orEmpty()
            lyricsNext.text = frame.lines.getOrNull(1)?.text.orEmpty()
        } else {
            lyricsPrev.text = frame.lines.getOrNull(idx - 1)?.text.orEmpty()
            lyricsActive.text = frame.lines.getOrNull(idx)?.text.orEmpty()
            lyricsNext.text = frame.lines.getOrNull(idx + 1)?.text.orEmpty()
        }
        lyricsPrev.typeface = LyricsTypography.forText(requireContext(), lyricsPrev.text)
        lyricsActive.typeface = LyricsTypography.forText(requireContext(), lyricsActive.text, bold = true)
        lyricsNext.typeface = LyricsTypography.forText(requireContext(), lyricsNext.text)
    }

    private fun setBookmarkFilled(filled: Boolean) {
        val icon = if (filled) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline
        bookmark.setImageResource(icon)
        bookmarkLand.setImageResource(icon)
    }

    private fun formatMs(ms: Long): String {
        if (ms <= 0L) return "0:00"
        val totalSec = ms / 1000
        val m = totalSec / 60
        val s = totalSec % 60
        return "%d:%02d".format(m, s)
    }

    private class QueueAdapter(
        private val onClick: (PlaybackItem) -> Unit,
        private val onMore: (PlaybackItem) -> Unit
    ) : RecyclerView.Adapter<QueueAdapter.VH>() {

        private var items: List<PlaybackItem> = emptyList()
        private var currentIndex: Int = -1

        fun submit(list: List<PlaybackItem>, current: Int) {
            items = list
            currentIndex = current
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_now_playing_queue, parent, false)
            return VH(v)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.title.text = item.title
            holder.artist.text = item.artists.joinToString(" · ") { it.displayTitle() }
            Glide.with(holder.thumb)
                .load(item.artwork)
                .placeholder(ir.hamrahang.core.R.drawable.bg_placeholder_song)
                .error(ir.hamrahang.core.R.drawable.bg_placeholder_song)
                .centerCrop()
                .into(holder.thumb)
            holder.itemView.alpha = if (position == currentIndex) 1f else 0.75f
            holder.itemView.setOnClickListener { onClick(item) }
            holder.more.setOnClickListener { onMore(item) }
        }

        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val thumb: ShapeableImageView = v.findViewById(R.id.queueThumb)
            val title: TextView = v.findViewById(R.id.queueTitle)
            val artist: TextView = v.findViewById(R.id.queueArtist)
            val more: ImageButton = v.findViewById(R.id.queueMore)
        }
    }
}
