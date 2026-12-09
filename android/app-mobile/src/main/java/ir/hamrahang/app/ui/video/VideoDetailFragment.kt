package ir.hamrahang.app.ui.video

import android.content.ComponentName
import android.content.res.Configuration
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.graphics.Color
import android.util.TypedValue
import android.view.ViewGroup
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ImageSpan
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.ConfigurationCompat
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.common.util.concurrent.ListenableFuture
import ir.hamrahang.app.R
import ir.hamrahang.app.playback.MobilePlaybackService
import ir.hamrahang.app.ui.MoreSheetDialogFragment
import ir.hamrahang.app.ui.collection.CollectionArtistsBinder
import ir.hamrahang.app.ui.home.CardAdapter
import ir.hamrahang.app.ui.home.CardMetrics
import ir.hamrahang.app.ui.home.CardStyle
import ir.hamrahang.app.ui.home.HomeCard
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.app.ui.home.HomeViewModel
import ir.hamrahang.app.ui.home.toUi
import ir.hamrahang.app.ui.live.LivePlayback
import ir.hamrahang.app.ui.player.PlaybackStarter
import ir.hamrahang.app.ui.player.VideoActivity
import ir.hamrahang.tv.util.formatCompactCount
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.lyrics.LyricsEngine
import ir.hamrahang.tv.lyrics.LyricsParser
import ir.hamrahang.tv.lyrics.LyricsScope
import ir.hamrahang.app.ui.player.LyricsTypography
import ir.hamrahang.tv.util.displayTitle
import ir.hamrahang.tv.util.formatDisplayDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import java.util.Locale
import java.util.concurrent.Executor

/** Inline video detail page sharing the active mobile MediaSession player. */
class VideoDetailFragment : Fragment(R.layout.fragment_video_detail_mobile) {
    private val homeViewModel: HomeViewModel by activityViewModels()
    private var liveChannels: List<LiveItem> = emptyList()
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private val directExecutor = Executor { command -> command.run() }
    private val controlsHandler = Handler(Looper.getMainLooper())
    private var inlineControlsVisible = true
    private var seekGestureActive = false
    private var seekGestureMoved = false
    private var seekGestureStartX = 0f
    private var seekGestureStartPosition = 0L
    private var seekGestureTargetPosition = 0L
    private val seekTouchSlop by lazy { ViewConfiguration.get(requireContext()).scaledTouchSlop }
    private val hideInlineControlsRunnable = Runnable { setInlineControlsVisible(false) }
    private val playbackTimeRunnable = object : Runnable {
        override fun run() {
            updatePlaybackTime()
            if (hasUserRequestedPlayback && isSelectedMediaCurrent() && isInlinePlaybackStarted()) {
                controlsHandler.postDelayed(this, PLAYBACK_TIME_UPDATE_MS)
            }
        }
    }

    private var mediaId = ""
    private var mediaTitle = ""
    private var mediaSubtitle = ""
    private var mediaDurationSeconds: Long? = null
    private var mediaPlayCount: Long? = null
    private var artworkUrl: String? = null
    private var mediaType = ContentType.VIDEO
    private var favoriteId: Long? = null
    private var bookmarked = false
    private var hasUserRequestedPlayback = false
    // Keep the last rendered frame visible while the same video's source is re-prepared.
    private var hasDisplayedVideoFrame = false
    private var artists = emptyList<ir.hamrahang.tv.domain.artist.Artist>()
    private var detailLyricsBody: String? = null
    private val lyricsEngine = LyricsEngine()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = updatePlayerSurface()

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            inlineControlsVisible = !playWhenReady
            controlsHandler.removeCallbacks(hideInlineControlsRunnable)
            updatePlayerSurface()
        }

        override fun onPlaybackStateChanged(playbackState: Int) = updatePlayerSurface()

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            updatePlayerSurface()
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) = updatePlayerSurface()

        override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
            updatePlayerSurface()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        applyOrientationLayout(resources.configuration.orientation)
        super.onViewCreated(view, savedInstanceState)
        hasUserRequestedPlayback = savedInstanceState?.getBoolean(KEY_PLAYBACK_REQUESTED) ?: false
        mediaId = requireArguments().getString(ARG_ID).orEmpty()
        mediaTitle = requireArguments().getString(ARG_TITLE).orEmpty()
        mediaSubtitle = requireArguments().getString(ARG_SUBTITLE).orEmpty()
        artworkUrl = requireArguments().getString(ARG_ARTWORK)
        mediaType = requireArguments().getString(ARG_CONTENT_TYPE)?.let { value ->
            runCatching { ContentType.valueOf(value) }.getOrNull()
        } ?: PlayerManager.getCurrentMedia()?.contentType
            ?: if (mediaId.startsWith("live_")) ContentType.LIVE else ContentType.VIDEO
        if (mediaType !in setOf(ContentType.VIDEO, ContentType.MUSICVIDEO, ContentType.LIVE)) {
            mediaType = if (mediaId.startsWith("live_")) ContentType.LIVE else ContentType.VIDEO
        }

        view.findViewById<MaterialToolbar>(R.id.videoDetailToolbar).apply {
            title = ""
            setNavigationOnClickListener { parentFragmentManager.popBackStack() }
            setOnMenuItemClickListener { item ->
                if (item.itemId == R.id.action_more) {
                    showMore()
                    true
                } else false
            }
        }
        view.findViewById<TextView>(R.id.videoDetailTitle).text = mediaTitle
        view.findViewById<TextView>(R.id.videoDetailSubtitle).apply {
            text = mediaSubtitle
            isVisible = text.isNotBlank()
        }
        view.findViewById<ImageView>(R.id.videoDetailPoster).let { poster ->
            Glide.with(poster).load(artworkUrl?.takeIf { it.isNotBlank() })
                .placeholder(ir.hamrahang.core.R.drawable.bg_placeholder_video)
                .error(ir.hamrahang.core.R.drawable.bg_placeholder_video)
                .fallback(ir.hamrahang.core.R.drawable.bg_placeholder_video)
                .centerCrop().into(poster)
        }
        view.findViewById<MaterialButton>(R.id.videoDetailPlay).setOnClickListener {
            if (!hasUserRequestedPlayback || !isSelectedMediaCurrent()) {
                if (isSelectedMediaCurrent()) {
                    hasUserRequestedPlayback = true
                    inlineControlsVisible = false
                    controlsHandler.removeCallbacks(hideInlineControlsRunnable)
                    if (mediaController?.isPlaying != true) mediaController?.play()
                    updatePlayerSurface()
                } else {
                    startSelectedPlayback()
                }
            } else if (mediaController?.isPlaying == true || mediaController?.playWhenReady == true) {
                mediaController?.pause()
            } else {
                inlineControlsVisible = false
                controlsHandler.removeCallbacks(hideInlineControlsRunnable)
                mediaController?.play()
            }
        }
        view.findViewById<MaterialButton>(R.id.videoDetailBookmark).setOnClickListener {
            toggleBookmark()
        }
        view.findViewById<TextView>(R.id.videoDetailLyrics).setOnClickListener {
            val body = detailLyricsBody ?: return@setOnClickListener
            (activity as? ir.hamrahang.app.MainActivity)?.openStaticLyrics(mediaTitle, body)
        }
        view.findViewById<ImageButton>(R.id.videoDetailSettings).apply {
            setImageResource(androidx.media3.ui.R.drawable.exo_styled_controls_settings)
            isEnabled = false
            setOnClickListener {
                if (hasUserRequestedPlayback && isSelectedMediaCurrent()) {
                    MoreSheetDialogFragment.showPlaybackSources(
                        parentFragmentManager,
                        PlaybackItem(
                            id = mediaId,
                            publicId = mediaId.removePrefix("live_"),
                            title = mediaTitle,
                            artwork = artworkUrl,
                            artists = artists,
                            contentType = mediaType
                        )
                    )
                }
            }
        }
        view.findViewById<ImageButton>(R.id.videoDetailFullscreen).apply {
            isEnabled = false
            setOnClickListener {
                if (hasUserRequestedPlayback && isSelectedMediaCurrent()) {
                    startActivity(Intent(requireContext(), VideoActivity::class.java)
                        .putExtra(VideoActivity.EXTRA_RETURN_TO_INLINE, true))
                }
            }
        }
        view.findViewById<View>(R.id.videoDetailPlayerContainer).setOnClickListener {
            if (hasUserRequestedPlayback && isSelectedMediaCurrent()) showInlineControls()
        }
        view.findViewById<View>(R.id.videoDetailPlayer).setOnClickListener {
            if (hasUserRequestedPlayback && isSelectedMediaCurrent()) showInlineControls()
        }
        view.findViewById<ImageView>(R.id.videoDetailPoster).setOnClickListener {
            if (hasUserRequestedPlayback && isSelectedMediaCurrent()) showInlineControls()
        }
        // Handle horizontal seeking on the actual video surface and its poster overlay.
        // Returning true keeps the gesture away from the PlayerView's default touch handling.
        view.findViewById<View>(R.id.videoDetailPlayer).setOnTouchListener { _, event ->
            handleSeekTouch(event)
        }
        view.findViewById<ImageView>(R.id.videoDetailPoster).setOnTouchListener { _, event ->
            handleSeekTouch(event)
        }
        loadMediaDetails()
    }

    fun onHostConfigurationChanged(newConfig: Configuration) {
        applyOrientationLayout(newConfig.orientation)
    }

    private fun applyOrientationLayout(orientation: Int) {
        val root = view ?: return
        val landscape = orientation == Configuration.ORIENTATION_LANDSCAPE
        val toolbar = root.findViewById<MaterialToolbar>(R.id.videoDetailToolbar)
        val scroll = root.findViewById<NestedScrollView>(R.id.videoDetailScroll)

        // Keep the existing toolbar and its click handlers, but overlay it on the video in landscape.
        toolbar.isVisible = !landscape || !isInlineVideoPlaying() || inlineControlsVisible
        toolbar.title = ""
        toolbar.setBackgroundColor(
            if (landscape) Color.TRANSPARENT else TypedValue().let { value ->
                requireContext().theme.resolveAttribute(
                    com.google.android.material.R.attr.colorSurface, value, true
                )
                value.data
            }
        )
        toolbar.navigationIcon?.mutate()?.setTint(Color.WHITE)
        toolbar.menu.findItem(R.id.action_more)?.icon?.mutate()?.setTint(Color.WHITE)

        val params = scroll.layoutParams as ViewGroup.MarginLayoutParams
        val topMargin = if (landscape) 0 else TypedValue().let { value ->
            requireContext().theme.resolveAttribute(
                android.R.attr.actionBarSize, value, true
            )
            if (value.resourceId != 0) resources.getDimensionPixelSize(value.resourceId)
            else TypedValue.complexToDimensionPixelSize(value.data, resources.displayMetrics)
        }
        if (params.topMargin != topMargin) {
            params.topMargin = topMargin
            scroll.layoutParams = params
        }
    }

    private fun loadMediaDetails() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                when (mediaType) {
                    ContentType.LIVE -> {
                        val id = mediaId.removePrefix("live_")
                        LiveRepository().observeForDetail(id).collect { live ->
                            liveChannels = LiveRepository().getCached()
                            if (live != null) {
                            mediaTitle = live.displayTitle()
                            mediaDurationSeconds = null
                            mediaPlayCount = null
                            mediaSubtitle = live.owner?.takeIf { it.id != 0L }?.name.orEmpty()
                            artworkUrl = live.thumb
                            bindMediaText(mediaTitle, mediaSubtitle, artworkUrl)
                            detailLyricsBody = null
                            bindLyricsPreview()
                            bindAbout(
                                live.meta?.rls,
                                live.genres.mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
                                live.meta?.des
                            )
                            bindBookmark(id, ContentType.LIVE)
                            } else {
                                bindBookmark(id, ContentType.LIVE)
                                bindAbout(null, emptyList(), null)
                            }
                        }
                    }
                    ContentType.MUSICVIDEO -> {
                        MusicVideoRepository().observeForDetail(mediaId).collect { video ->
                        mediaDurationSeconds = video.meta?.dur
                        mediaPlayCount = video.meta?.ncp
                        artists = video.artists
                        mediaTitle = video.displayTitle()
                        mediaSubtitle = artists.joinToString(" · ") { it.displayTitle() }
                        artworkUrl = video.thumb
                        bindMediaText(mediaTitle, mediaSubtitle, artworkUrl)
                        detailLyricsBody = LyricsParser.selectEntry(video.lyrics, "fa")?.body
                        bindLyricsPreview()
                        bindAbout(
                            video.meta?.rls,
                            video.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
                            video.meta?.des
                        )
                        bindBookmark(video.id, ContentType.MUSICVIDEO)
                    }
                    else -> {
                        VideoRepository().observeForDetail(mediaId).collect { video ->
                        mediaDurationSeconds = video.meta?.dur
                        mediaPlayCount = video.meta?.ncp
                        artists = video.artists
                        mediaTitle = video.displayTitle()
                        mediaSubtitle = artists.joinToString(" · ") { it.displayTitle() }
                        artworkUrl = video.thumb
                        bindMediaText(mediaTitle, mediaSubtitle, artworkUrl)
                        detailLyricsBody = LyricsParser.selectEntry(video.lyrics, "fa")?.body
                        bindLyricsPreview()
                        bindAbout(
                            video.meta?.rls,
                            video.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
                            video.meta?.des
                        )
                        bindBookmark(video.id, ContentType.VIDEO)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                android.util.Log.w("VideoDetail", "Unable to load video details for $mediaId", error)
                detailLyricsBody = null
                bindLyricsPreview()
                bindBookmark(mediaId.removePrefix("live_"), mediaType)
                bindAbout(null, emptyList(), null)
            }
        }
    }

    private fun bindMediaText(title: String, subtitle: String, artwork: String?) {
        view?.findViewById<MaterialToolbar>(R.id.videoDetailToolbar)?.title = ""
        view?.findViewById<TextView>(R.id.videoDetailTitle)?.text = title
        view?.findViewById<TextView>(R.id.videoDetailSubtitle)?.apply {
            text = subtitle
            isVisible = subtitle.isNotBlank()
        }
        updatePlaybackTime()
        bindArtistsSection()
        view?.findViewById<ImageView>(R.id.videoDetailPoster)?.let { poster ->
            Glide.with(poster).load(artwork?.takeIf { it.isNotBlank() })
                .placeholder(ir.hamrahang.core.R.drawable.bg_placeholder_video)
                .error(ir.hamrahang.core.R.drawable.bg_placeholder_video)
                .centerCrop().into(poster)
        }
    }

    private fun bindArtistsSection() {
        val section = CollectionArtistsBinder.createSection(requireContext(), artists)
        val container = view?.findViewById<View>(R.id.videoDetailArtistsSection) ?: return
        val recycler = view?.findViewById<RecyclerView>(R.id.videoDetailArtistsCards) ?: return
        if (section == null) {
            container.isVisible = false
            recycler.adapter = null
            return
        }

        container.isVisible = true
        recycler.layoutManager = recycler.layoutManager ?: LinearLayoutManager(
            requireContext(), LinearLayoutManager.HORIZONTAL, false
        )
        recycler.adapter = null
        recycler.doOnLayout {
            if (!isAdded || view == null || recycler.width <= 0) return@doOnLayout
            val visibleCards = CardMetrics.visibleCards(resources.configuration, CardStyle.CIRCLE)
            val cardWidth = (recycler.width / visibleCards).toInt().coerceAtLeast(1)
            recycler.adapter = CardAdapter(
                section = section,
                cardWidth = cardWidth,
                onClick = { _, index ->
                    section.cards.getOrNull(index)?.let { card ->
                        (activity as? ir.hamrahang.app.MainActivity)?.openArtist(card.id)
                    }
                }
            )
        }
    }

    private suspend fun bindBookmark(id: String, type: ContentType) {
        favoriteId = id.toLongOrNull()
        if (favoriteId == null) {
            view?.findViewById<MaterialButton>(R.id.videoDetailBookmark)?.isVisible = false
            return
        }
        bookmarked = FavoriteManager.isFavorite(favoriteId!!, type)
        updateBookmarkButton()
    }

    private fun updateBookmarkButton() {
        view?.findViewById<MaterialButton>(R.id.videoDetailBookmark)?.apply {
            isVisible = favoriteId != null
            text = getString(if (bookmarked) R.string.collection_bookmarked else R.string.collection_bookmark)
            setIconResource(if (bookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline)
        }
    }

    private fun toggleBookmark() {
        val id = favoriteId ?: return
        val button = view?.findViewById<MaterialButton>(R.id.videoDetailBookmark) ?: return
        button.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                bookmarked = FavoriteManager.toggle(id, mediaType)
                updateBookmarkButton()
            } catch (error: Exception) {
                android.util.Log.e("VideoDetail", "Bookmark update failed", error)
            } finally {
                view?.findViewById<MaterialButton>(R.id.videoDetailBookmark)?.isEnabled = true
            }
        }
    }

    private fun bindLyricsPreview() {
        // Same engine as the player and the full lyrics page (CARD scope hides intro lines).
        lyricsEngine.load(detailLyricsBody)
        val lines = lyricsEngine.frame(
            positionMs = 0L,
            preferences = LyricsEngine.defaultPreferences(LyricsScope.CARD),
            scope = LyricsScope.CARD
        ).lines.take(10)
        val text = lines.joinToString("\n") { it.text }
        view?.findViewById<TextView>(R.id.videoDetailLyrics)?.apply {
            this.text = text
            typeface = LyricsTypography.forText(requireContext(), text)
            isVisible = text.isNotBlank()
        }
        view?.findViewById<View>(R.id.videoDetailLyricsSection)?.isVisible = text.isNotBlank()
    }

    private fun bindAbout(releaseDate: String?, genres: List<String>, description: String?) {
        val releaseRaw = releaseDate?.trim().orEmpty()
        val locale = ConfigurationCompat.getLocales(resources.configuration)[0] ?: Locale.getDefault()
        val release = formatDisplayDate(releaseRaw, locale)
        val genreText = genres.filter { it.isNotBlank() }.distinct().joinToString(" · ")
        val details = description?.replace("\r\n", "\n")?.replace("\r", "\n")?.trim().orEmpty()

        view?.findViewById<TextView>(R.id.videoAboutReleaseDate)?.text = release
        view?.findViewById<View>(R.id.videoAboutReleaseRow)?.isVisible = releaseRaw.isNotEmpty()
        view?.findViewById<TextView>(R.id.videoAboutGenres)?.text = genreText
        view?.findViewById<View>(R.id.videoAboutGenresRow)?.isVisible = genreText.isNotEmpty()
        view?.findViewById<TextView>(R.id.videoAboutDescription)?.text = details
        view?.findViewById<View>(R.id.videoAboutDescriptionRow)?.isVisible = details.isNotEmpty()
        view?.findViewById<View>(R.id.videoAboutSection)?.isVisible =
            releaseRaw.isNotEmpty() || genreText.isNotEmpty() || details.isNotEmpty()
    }

    private fun showMore() {
        val id = mediaId.removePrefix("live_")
        MoreSheetDialogFragment.show(
            parentFragmentManager,
            PlaybackItem(
                id = mediaId,
                publicId = id,
                title = mediaTitle,
                artwork = artworkUrl,
                artists = artists,
                contentType = mediaType
            )
        )
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(requireContext(), ComponentName(requireContext(), MobilePlaybackService::class.java))
        val future = MediaController.Builder(requireContext(), token).buildAsync()
        controllerFuture = future
        future.addListener({
            if (controllerFuture === future && isAdded) {
                runCatching { future.get() }.onSuccess { controller ->
                    mediaController = controller
                    controller.addListener(playerListener)
                    // Connecting to the existing session is passive: do not attach its
                    // video surface or change its playback until this detail's Play is pressed.
                    view?.findViewById<androidx.media3.ui.PlayerView>(R.id.videoDetailPlayer)?.apply {
                        useController = false
                        keepScreenOn = true
                        // Media3 otherwise clears the surface when PlayerManager resets the item.
                        setKeepContentOnPlayerReset(true)
                    }
                    updatePlayerSurface()
                }
            }
        }, directExecutor)
    }

    override fun onStop() {
        controlsHandler.removeCallbacks(hideInlineControlsRunnable)
        controlsHandler.removeCallbacks(playbackTimeRunnable)
        mediaController?.removeListener(playerListener)
        view?.findViewById<androidx.media3.ui.PlayerView>(R.id.videoDetailPlayer)?.player = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
        super.onStop()
    }

    private fun isSelectedMediaCurrent(): Boolean {
        val current = PlayerManager.getCurrentMedia() ?: return false
        return current.id == mediaId &&
            current.contentType == mediaType &&
            mediaController?.currentMediaItem?.mediaId == mediaId
    }

    private fun updatePlayerSurface() {
        val controller = mediaController
        val playerView = view?.findViewById<androidx.media3.ui.PlayerView>(R.id.videoDetailPlayer)
        val selectedIsCurrent = hasUserRequestedPlayback && isSelectedMediaCurrent()
        if (selectedIsCurrent && controller != null) {
            if (playerView?.player !== controller) playerView?.player = controller
        } else if (playerView?.player != null) {
            playerView.player = null
        }

        val hasVideoSize = controller != null &&
            (controller.videoSize.width > 0 || controller.videoSize.height > 0)
        if (selectedIsCurrent && controller?.playbackState == Player.STATE_READY && hasVideoSize) {
            hasDisplayedVideoFrame = true
        }
        // Do not put the artwork back over the player during a source switch (BUFFERING).
        val showPoster = !selectedIsCurrent || !hasDisplayedVideoFrame
        view?.findViewById<ImageView>(R.id.videoDetailPoster)?.isVisible = showPoster

        // Reuse the page's loading indicator, but place it over the video itself.
        view?.findViewById<View>(R.id.videoDetailLoading)?.isVisible =
            selectedIsCurrent && controller?.playbackState == Player.STATE_BUFFERING
        view?.findViewById<MaterialButton>(R.id.videoDetailPlay)?.setIconResource(
            if (selectedIsCurrent && controller?.isPlaying == true) R.drawable.ic_pause else R.drawable.ic_play
        )
        // These are player controls, not detail-page actions: keep the whole group hidden
        // until this detail's selected media is actually attached to the inline player.
        val playbackRequested = selectedIsCurrent && controller?.playWhenReady == true
        val shouldShowControls = selectedIsCurrent && (!playbackRequested || inlineControlsVisible)
        view?.findViewById<View>(R.id.videoDetailPlayerActions)?.isVisible = shouldShowControls
        updatePlaybackTime()
        if (selectedIsCurrent && isInlinePlaybackStarted()) {
            controlsHandler.removeCallbacks(playbackTimeRunnable)
            controlsHandler.postDelayed(playbackTimeRunnable, PLAYBACK_TIME_UPDATE_MS)
        } else {
            controlsHandler.removeCallbacks(playbackTimeRunnable)
        }
        view?.findViewById<MaterialToolbar>(R.id.videoDetailToolbar)?.isVisible =
            resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE ||
                !playbackRequested || inlineControlsVisible
        if (playbackRequested && !inlineControlsVisible) {
            controlsHandler.removeCallbacks(hideInlineControlsRunnable)
        } else if (!selectedIsCurrent || !playbackRequested) {
            controlsHandler.removeCallbacks(hideInlineControlsRunnable)
            inlineControlsVisible = true
        }
        view?.findViewById<ImageButton>(R.id.videoDetailSettings)?.isEnabled = selectedIsCurrent
        view?.findViewById<ImageButton>(R.id.videoDetailFullscreen)?.isEnabled = selectedIsCurrent
    }

    private fun isInlineVideoPlaying(): Boolean =
        hasUserRequestedPlayback && isSelectedMediaCurrent() && mediaController?.playWhenReady == true

    private fun showInlineControls() {
        setInlineControlsVisible(true)
        controlsHandler.removeCallbacks(playbackTimeRunnable)
        controlsHandler.post(playbackTimeRunnable)
        controlsHandler.removeCallbacks(hideInlineControlsRunnable)
        if (isInlineVideoPlaying()) {
            controlsHandler.postDelayed(hideInlineControlsRunnable, INLINE_CONTROLS_TIMEOUT_MS)
        }
    }

    private fun setInlineControlsVisible(visible: Boolean) {
        inlineControlsVisible = visible
        val playing = isInlineVideoPlaying()
        view?.findViewById<MaterialToolbar>(R.id.videoDetailToolbar)?.isVisible =
            resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE || !playing || visible
        view?.findViewById<View>(R.id.videoDetailPlayerActions)?.isVisible =
            hasUserRequestedPlayback && isSelectedMediaCurrent() && (!playing || visible)
        updatePlaybackTime()
        if (hasUserRequestedPlayback && isSelectedMediaCurrent() && isInlinePlaybackStarted()) {
            controlsHandler.removeCallbacks(playbackTimeRunnable)
            controlsHandler.postDelayed(playbackTimeRunnable, PLAYBACK_TIME_UPDATE_MS)
        } else {
            controlsHandler.removeCallbacks(playbackTimeRunnable)
        }
    }

    private fun handleSeekTouch(event: MotionEvent): Boolean {
        if (!hasUserRequestedPlayback || !isSelectedMediaCurrent()) return false
        val controller = mediaController ?: return false
        val duration = controller.duration
        if (duration <= 0L || duration == androidx.media3.common.C.TIME_UNSET) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                seekGestureActive = true
                seekGestureMoved = false
                seekGestureStartX = event.x
                seekGestureStartPosition = controller.currentPosition.coerceIn(0L, duration)
                seekGestureTargetPosition = seekGestureStartPosition
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (!seekGestureActive) return false
                val deltaX = event.x - seekGestureStartX
                if (!seekGestureMoved && kotlin.math.abs(deltaX) > seekTouchSlop) {
                    seekGestureMoved = true
                    controlsHandler.removeCallbacks(hideInlineControlsRunnable)
                    controlsHandler.removeCallbacks(playbackTimeRunnable)
                }
                if (seekGestureMoved) {
                    val surfaceWidth = (view?.findViewById<View>(R.id.videoDetailPlayerContainer)?.width ?: 0)
                        .coerceAtLeast(1)
                    val seekRangeMs = SEEK_RANGE_MS
                    val deltaMs = (deltaX / surfaceWidth.toFloat() * seekRangeMs).toLong()
                    seekGestureTargetPosition =
                        (seekGestureStartPosition + deltaMs).coerceIn(0L, duration)
                    view?.findViewById<TextView>(R.id.videoDetailSeekPreview)?.apply {
                        text = formatPlaybackTime(
                            seekGestureTargetPosition,
                            duration >= ONE_HOUR_MS
                        )
                        isVisible = true
                    }
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (!seekGestureActive) return false
                val didSeek = seekGestureMoved
                if (didSeek) {
                    controller.seekTo(seekGestureTargetPosition)
                }
                finishSeekGesture()
                showInlineControls()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                if (seekGestureActive) finishSeekGesture()
                return true
            }
        }
        return seekGestureActive
    }

    private fun finishSeekGesture() {
        seekGestureActive = false
        seekGestureMoved = false
        view?.findViewById<TextView>(R.id.videoDetailSeekPreview)?.isVisible = false
    }

    private fun isInlinePlaybackStarted(): Boolean {
        val controller = mediaController ?: return false
        return hasUserRequestedPlayback && isSelectedMediaCurrent() &&
            controller.playbackState != Player.STATE_IDLE
    }

    private fun updatePlaybackTime() {
        val label = view?.findViewById<TextView>(R.id.videoDetailDuration) ?: return
        if (mediaType == ContentType.LIVE) {
            label.text = "LIVE"
            label.isVisible = true
            return
        }
        val controller = mediaController
        val started = isInlinePlaybackStarted()
        val durationMs = if (started) {
            controller?.duration?.takeIf { it > 0L && it != androidx.media3.common.C.TIME_UNSET }
                ?: (mediaDurationSeconds?.takeIf { it > 0L }?.times(1000L) ?: 0L)
        } else {
            (mediaDurationSeconds?.takeIf { it > 0L }?.times(1000L) ?: 0L)
        }
        if (durationMs <= 0L) {
            label.text = ""
            label.isVisible = false
            return
        }
        val includeHours = durationMs >= 60L * 60L * 1000L
        val timeText = if (started) {
            val position = controller?.currentPosition?.coerceAtLeast(0L) ?: 0L
            "${formatPlaybackTime(position, includeHours)}/${formatPlaybackTime(durationMs, includeHours)}"
        } else {
            formatPlaybackTime(durationMs, includeHours)
        }
        val countText = if (started) null else formatCompactCount(mediaPlayCount)
        if (countText == null) {
            label.text = timeText
        } else {
            val text = SpannableStringBuilder(timeText)
            text.append("  ")
            val icon = requireNotNull(requireContext().getDrawable(R.drawable.ic_play)).mutate()
            val iconSize = (24 * resources.displayMetrics.density).toInt()
            icon.setBounds(0, 0, iconSize, iconSize)
            icon.setTint(0xCCFFFFFF.toInt())
            val iconStart = text.length
            text.append(" ")
            text.setSpan(
                VerticallyCenteredImageSpan(icon),
                iconStart,
                text.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            text.append(" ").append(countText)
            label.text = text
        }
        label.isVisible = true
    }

    private fun formatPlaybackTime(timeMs: Long, includeHours: Boolean): String {
        val totalSeconds = timeMs.coerceAtLeast(0L) / 1000L
        val seconds = totalSeconds % 60L
        return if (includeHours) {
            val hours = totalSeconds / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            val minutes = totalSeconds / 60L
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    private fun startSelectedPlayback() {
        val context = context ?: return
        if (mediaType == ContentType.LIVE) {
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    if (liveChannels.isEmpty()) {
                        liveChannels = LiveRepository().getCached()
                    }
                    val selected = liveChannels.firstOrNull {
                        it.id == mediaId.removePrefix("live_") && it.isVideo
                    }
                    if (selected == null) {
                        Toast.makeText(context, R.string.coming_soon, Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    hasUserRequestedPlayback = true
                    inlineControlsVisible = false
                    controlsHandler.removeCallbacks(hideInlineControlsRunnable)
                    LivePlayback.play(
                        context,
                        selected,
                        liveChannels,
                        launchFullscreen = false,
                        autoPlay = true
                    )
                    updatePlayerSurface()
                } catch (error: Exception) {
                    android.util.Log.e("VideoDetail", "Unable to start live video $mediaId", error)
                    Toast.makeText(context, R.string.coming_soon, Toast.LENGTH_SHORT).show()
                }
            }
            return
        }

        val data = homeViewModel.data.value
        val match = data.toUi(context).firstNotNullOfOrNull { section ->
            val index = section.cards.indexOfFirst {
                it.id == mediaId && it.contentType == mediaType
            }
            if (index >= 0) section to index else null
        }
        val (section, index) = match ?: run {
            val fallback = HomeSection(
                id = "video_detail_$mediaId",
                title = mediaTitle,
                source = PlaybackSource.HOME,
                style = CardStyle.WIDE,
                cards = listOf(
                    HomeCard(
                        id = mediaId,
                        title = mediaTitle,
                        subtitle = mediaSubtitle,
                        image = artworkUrl,
                        contentType = mediaType,
                        artists = artists
                    )
                )
            )
            fallback to 0
        }
        hasUserRequestedPlayback = true
        inlineControlsVisible = false
        controlsHandler.removeCallbacks(hideInlineControlsRunnable)
        PlaybackStarter.open(
            context,
            section,
            index,
            launchVideoActivity = false,
            autoPlay = true
        )
        updatePlayerSurface()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(KEY_PLAYBACK_REQUESTED, hasUserRequestedPlayback)
        super.onSaveInstanceState(outState)
    }


    companion object {
        private const val ARG_ID = "media_id"
        private const val ARG_TITLE = "title"
        private const val ARG_SUBTITLE = "subtitle"
        private const val ARG_ARTWORK = "artwork"
        private const val ARG_CONTENT_TYPE = "content_type"
        private const val KEY_PLAYBACK_REQUESTED = "video_playback_requested"
        private const val INLINE_CONTROLS_TIMEOUT_MS = 3_500L
        private const val PLAYBACK_TIME_UPDATE_MS = 500L
        private const val SEEK_RANGE_MS = 60_000L
        private const val ONE_HOUR_MS = 60L * 60L * 1000L

        fun newInstance(
            mediaId: String,
            title: String,
            subtitle: String,
            artwork: String?,
            contentType: ContentType = ContentType.VIDEO
        ) = VideoDetailFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_ID, mediaId)
                putString(ARG_TITLE, title)
                putString(ARG_SUBTITLE, subtitle)
                putString(ARG_ARTWORK, artwork)
                putString(ARG_CONTENT_TYPE, contentType.name)
            }
        }
    }
}

/** Draws metadata icons centered against the text's font metrics without changing line height. */
private class VerticallyCenteredImageSpan(drawable: Drawable) :
    ImageSpan(drawable, ImageSpan.ALIGN_BASELINE) {

    override fun getSize(
        paint: Paint,
        text: CharSequence,
        start: Int,
        end: Int,
        fm: Paint.FontMetricsInt?
    ): Int = drawable.bounds.width()

    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        val image = drawable
        val metrics = paint.fontMetricsInt
        val imageTop = y + (metrics.ascent + metrics.descent - image.bounds.height()) / 2
        canvas.save()
        canvas.translate(x, imageTop.toFloat())
        image.draw(canvas)
        canvas.restore()
    }
}
