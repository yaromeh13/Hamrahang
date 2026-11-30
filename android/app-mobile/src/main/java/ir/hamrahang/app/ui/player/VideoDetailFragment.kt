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
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.bumptech.glide.Glide
import com.google.common.util.concurrent.ListenableFuture
import ir.hamrahang.app.R
import ir.hamrahang.app.playback.MobilePlaybackService
import ir.hamrahang.tv.player.PlayerManager
import java.util.concurrent.Executor

/** Inline video UI attached to the existing mobile MediaSession player. */
class VideoDetailFragment : Fragment(R.layout.fragment_video_detail_mobile) {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private val directExecutor = Executor { command -> command.run() }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = updatePlayPauseIcon()
        override fun onPlaybackStateChanged(playbackState: Int) {
            val poster = view?.findViewById<ImageView>(R.id.videoDetailPoster)
            if (playbackState == Player.STATE_IDLE) poster?.isVisible = true
            else if (playbackState == Player.STATE_READY && (mediaController?.videoSize?.width ?: 0) > 0) {
                poster?.isVisible = false
            }
            updatePlayPauseIcon()
        }
        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.width > 0 && mediaController?.playbackState == Player.STATE_READY) {
                view?.findViewById<ImageView>(R.id.videoDetailPoster)?.isVisible = false
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.videoDetailTitle).text = requireArguments().getString(ARG_TITLE).orEmpty()
        view.findViewById<TextView>(R.id.videoDetailSubtitle).apply {
            text = requireArguments().getString(ARG_SUBTITLE).orEmpty()
            isVisible = text.isNotBlank()
        }
        view.findViewById<ImageView>(R.id.videoDetailPoster).let { poster ->
            Glide.with(poster).load(requireArguments().getString(ARG_ARTWORK)?.takeIf { it.isNotBlank() })
                .placeholder(R.drawable.bg_placeholder_video)
                .error(R.drawable.bg_placeholder_video)
                .fallback(R.drawable.bg_placeholder_video)
                .centerCrop().into(poster)
        }
        view.findViewById<ImageButton>(R.id.videoDetailBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<ImageButton>(R.id.videoDetailPlayPause).setOnClickListener {
            val controller = mediaController
            if (controller == null) PlayerManager.toggle()
            else if (controller.isPlaying) controller.pause() else controller.play()
        }
        view.findViewById<ImageButton>(R.id.videoDetailSettings).setOnClickListener { showSourceSettings() }
        view.findViewById<ImageButton>(R.id.videoDetailFullscreen).setOnClickListener {
            startActivity(Intent(requireContext(), VideoActivity::class.java)
                .putExtra(VideoActivity.EXTRA_RETURN_TO_INLINE, true))
        }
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
                    if (controller.videoSize.width > 0 && controller.playbackState == Player.STATE_READY) {
                        view?.findViewById<ImageView>(R.id.videoDetailPoster)?.isVisible = false
                    }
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
        view?.findViewById<ImageButton>(R.id.videoDetailPlayPause)?.setImageResource(
            if (mediaController?.isPlaying == true) R.drawable.ic_pause else R.drawable.ic_play
        )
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
        private const val ARG_TITLE = "title"
        private const val ARG_SUBTITLE = "subtitle"
        private const val ARG_ARTWORK = "artwork"
        fun newInstance(mediaId: String, title: String, subtitle: String, artwork: String?) =
            VideoDetailFragment().apply {
                arguments = Bundle().apply {
                    putString("media_id", mediaId)
                    putString(ARG_TITLE, title)
                    putString(ARG_SUBTITLE, subtitle)
                    putString(ARG_ARTWORK, artwork)
                }
            }
    }
}