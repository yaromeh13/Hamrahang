package ir.hamrahang.app.ui.player

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.ConfigurationCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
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
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.util.displayTitle
import ir.hamrahang.tv.util.formatDisplayDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.Executor

/** Inline video detail page sharing the active mobile MediaSession player. */
class VideoDetailFragment : Fragment(R.layout.fragment_video_detail_mobile) {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private val directExecutor = Executor { command -> command.run() }

    private var mediaId = ""
    private var mediaTitle = ""
    private var mediaSubtitle = ""
    private var artworkUrl: String? = null
    private var mediaType = ContentType.VIDEO
    private var favoriteId: Long? = null
    private var bookmarked = false
    private var hasUserRequestedPlayback = false
    private var artists = emptyList<ir.hamrahang.tv.domain.artist.Artist>()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = updatePlayPauseIcon()

        override fun onPlaybackStateChanged(playbackState: Int) {
            updatePosterVisibility()
            updatePlayPauseIcon()
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            updatePosterVisibility()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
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
            title = mediaTitle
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
                .placeholder(R.drawable.bg_placeholder_video)
                .error(R.drawable.bg_placeholder_video)
                .fallback(R.drawable.bg_placeholder_video)
                .centerCrop().into(poster)
        }
        view.findViewById<MaterialButton>(R.id.videoDetailPlay).setOnClickListener {
            val controller = mediaController
            if (controller?.isPlaying == true) {
                controller.pause()
            } else {
                // Preparing a paused session must not replace its poster. Only an explicit
                // Play action allows the attached video surface to become visible.
                hasUserRequestedPlayback = true
                updatePosterVisibility()
                if (controller == null) PlayerManager.toggle() else controller.play()
            }
        }
        view.findViewById<MaterialButton>(R.id.videoDetailBookmark).setOnClickListener {
            toggleBookmark()
        }
        view.findViewById<ImageButton>(R.id.videoDetailSettings).setOnClickListener { showSourceSettings() }
        view.findViewById<ImageButton>(R.id.videoDetailFullscreen).setOnClickListener {
            startActivity(Intent(requireContext(), VideoActivity::class.java)
                .putExtra(VideoActivity.EXTRA_RETURN_TO_INLINE, true))
        }
        loadMediaDetails()
    }

    private fun loadMediaDetails() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                when (mediaType) {
                    ContentType.LIVE -> {
                        val id = mediaId.removePrefix("live_")
                        val live = LiveRepository().getCached().firstOrNull { it.id == id }
                        if (live != null) {
                            mediaTitle = live.displayTitle()
                            mediaSubtitle = live.owner?.name.orEmpty()
                            artworkUrl = live.thumb
                            bindMediaText(mediaTitle, mediaSubtitle, artworkUrl)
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
                    ContentType.MUSICVIDEO -> {
                        val video = MusicVideoRepository().getMusicVideo(mediaId)
                        artists = video.artists
                        mediaTitle = video.displayTitle()
                        mediaSubtitle = artists.joinToString(" · ") { it.displayTitle() }
                        artworkUrl = video.thumb
                        bindMediaText(mediaTitle, mediaSubtitle, artworkUrl)
                        bindAbout(
                            video.meta?.rls,
                            video.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
                            video.meta?.des
                        )
                        bindBookmark(video.id, ContentType.MUSICVIDEO)
                    }
                    else -> {
                        val video = VideoRepository().getVideo(mediaId)
                        artists = video.artists
                        mediaTitle = video.displayTitle()
                        mediaSubtitle = artists.joinToString(" · ") { it.displayTitle() }
                        artworkUrl = video.thumb
                        bindMediaText(mediaTitle, mediaSubtitle, artworkUrl)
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
                bindBookmark(mediaId.removePrefix("live_"), mediaType)
                bindAbout(null, emptyList(), null)
            }
        }
    }

    private fun bindMediaText(title: String, subtitle: String, artwork: String?) {
        view?.findViewById<MaterialToolbar>(R.id.videoDetailToolbar)?.title = title
        view?.findViewById<TextView>(R.id.videoDetailTitle)?.text = title
        view?.findViewById<TextView>(R.id.videoDetailSubtitle)?.apply {
            text = subtitle
            isVisible = subtitle.isNotBlank()
        }
        view?.findViewById<ImageView>(R.id.videoDetailPoster)?.let { poster ->
            Glide.with(poster).load(artwork?.takeIf { it.isNotBlank() })
                .placeholder(R.drawable.bg_placeholder_video)
                .error(R.drawable.bg_placeholder_video)
                .centerCrop().into(poster)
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
                    view?.findViewById<androidx.media3.ui.PlayerView>(R.id.videoDetailPlayer)?.apply {
                        useController = false
                        keepScreenOn = true
                        player = controller
                    }
                    if (controller.isPlaying || controller.currentPosition > 0L) {
                        hasUserRequestedPlayback = true
                    }
                    updatePosterVisibility()
                    updatePlayPauseIcon()
                }
            }
        }, directExecutor)
    }

    override fun onStop() {
        mediaController?.removeListener(playerListener)
        view?.findViewById<androidx.media3.ui.PlayerView>(R.id.videoDetailPlayer)?.player = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
        super.onStop()
    }

    private fun updatePlayPauseIcon() {
        view?.findViewById<MaterialButton>(R.id.videoDetailPlay)?.setIconResource(
            if (mediaController?.isPlaying == true) R.drawable.ic_pause else R.drawable.ic_play
        )
    }

    private fun updatePosterVisibility() {
        val controller = mediaController
        val hasReadyVideoFrame = controller?.playbackState == Player.STATE_READY &&
            (controller.videoSize.width > 0 || controller.videoSize.height > 0)
        view?.findViewById<ImageView>(R.id.videoDetailPoster)?.isVisible =
            !(hasUserRequestedPlayback && hasReadyVideoFrame)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(KEY_PLAYBACK_REQUESTED, hasUserRequestedPlayback)
        super.onSaveInstanceState(outState)
    }

    private fun showSourceSettings() {
        val sources = PlayerManager.getCurrentMedia()?.sources.orEmpty()
        if (sources.isEmpty()) {
            Toast.makeText(requireContext(), R.string.video_detail_no_sources, Toast.LENGTH_SHORT).show()
            return
        }
        val labels = sources.mapIndexed { index, source ->
            source.bit?.takeIf { it.isNotBlank() } ?: source.type?.takeIf { it.isNotBlank() }
                ?: source.mime?.takeIf { it.isNotBlank() }
                ?: getString(R.string.settings_video_quality) + " " + (index + 1)
        }.toTypedArray()
        AlertDialog.Builder(requireContext()).setTitle(R.string.video_detail_settings)
            .setItems(labels) { _, which -> PlayerManager.switchToSource(sources[which]) }
            .setNegativeButton(android.R.string.cancel, null).show()
    }

    companion object {
        private const val ARG_ID = "media_id"
        private const val ARG_TITLE = "title"
        private const val ARG_SUBTITLE = "subtitle"
        private const val ARG_ARTWORK = "artwork"
        private const val ARG_CONTENT_TYPE = "content_type"
        private const val KEY_PLAYBACK_REQUESTED = "video_playback_requested"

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