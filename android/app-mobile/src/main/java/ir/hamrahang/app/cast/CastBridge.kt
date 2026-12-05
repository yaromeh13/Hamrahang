package ir.hamrahang.app.cast

import android.content.Context
import android.net.Uri
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.MediaSeekOptions
import com.google.android.gms.cast.MediaStatus
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import com.google.android.gms.common.images.WebImage
import ir.hamrahang.tv.player.PlaybackState
import ir.hamrahang.tv.player.PlayerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

/**
 * Google Cast implementation of [RemotePlayback]. The phone is only a remote control: the
 * receiver streams the item URL itself. Safe on devices without Google Play services
 * (initialisation just fails and Cast stays unavailable).
 */
object CastBridge : RemoteTarget {

    var castContext: CastContext? = null
        private set

    private var session: CastSession? = null
    private var finishedHandled = false
    private var lastPositionMs = 0L
    private var lastWasPlaying = false

    private val _connected = MutableStateFlow(false)
    /** True while a Cast session is connected (drives the cast button highlight). */
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private val _deviceName = MutableStateFlow<String?>(null)
    val deviceName: StateFlow<String?> = _deviceName.asStateFlow()

    private val client: RemoteMediaClient? get() = session?.remoteMediaClient

    override val isConnected: Boolean
        get() = session?.isConnected == true && client != null

    fun init(context: Context) {
        val app = context.applicationContext
        try {
            CastContext.getSharedInstance(app, Executors.newSingleThreadExecutor())
                .addOnSuccessListener { ctx ->
                    castContext = ctx
                    ctx.sessionManager.addSessionManagerListener(sessionListener, CastSession::class.java)
                    // Already connected session (e.g. process restarted while casting).
                    ctx.sessionManager.currentCastSession?.let { attach(it) }
                    RemotePlaybackRouter.registerCast(this)
                }
        } catch (_: Throwable) {
            // No Google Play services: Cast stays disabled.
        }
    }

    // ---- Session lifecycle ----

    private val sessionListener = object : SessionManagerListener<CastSession> {
        override fun onSessionStarted(s: CastSession, sessionId: String) {
            RemotePlaybackRouter.selectCast()
            attach(s)
            PlayerManager.onRemoteSessionStarted()
        }

        override fun onSessionResumed(s: CastSession, wasSuspended: Boolean) {
            RemotePlaybackRouter.selectCast()
            attach(s)
            if (!wasSuspended) PlayerManager.onRemoteSessionStarted()
        }

        override fun onSessionEnding(s: CastSession) {
            lastPositionMs = s.remoteMediaClient?.approximateStreamPosition ?: lastPositionMs
        }

        override fun onSessionEnded(s: CastSession, error: Int) {
            val position = lastPositionMs
            val playing = lastWasPlaying
            // Only resume locally when Cast was still the active target (not when another
            // target such as a Hamrahang TV took over).
            val wasActive = RemotePlaybackRouter.isActive(CastBridge)
            detach()
            if (wasActive) PlayerManager.onRemoteSessionEnded(position, playing)
            RemotePlaybackRouter.deactivate(CastBridge)
        }

        override fun onSessionSuspended(s: CastSession, reason: Int) = Unit
        override fun onSessionStarting(s: CastSession) = Unit
        override fun onSessionStartFailed(s: CastSession, error: Int) = Unit
        override fun onSessionResuming(s: CastSession, sessionId: String) = Unit
        override fun onSessionResumeFailed(s: CastSession, error: Int) = Unit
    }

    private val mediaCallback = object : RemoteMediaClient.Callback() {
        override fun onStatusUpdated() {
            val status = client?.mediaStatus ?: return
            when (status.playerState) {
                MediaStatus.PLAYER_STATE_PLAYING -> {
                    lastWasPlaying = true
                    PlayerManager.onRemoteState(PlaybackState.PLAYING)
                }
                MediaStatus.PLAYER_STATE_PAUSED -> {
                    lastWasPlaying = false
                    PlayerManager.onRemoteState(PlaybackState.PAUSED)
                }
                MediaStatus.PLAYER_STATE_BUFFERING,
                MediaStatus.PLAYER_STATE_LOADING -> PlayerManager.onRemoteState(PlaybackState.LOADING)
                MediaStatus.PLAYER_STATE_IDLE -> when (status.idleReason) {
                    MediaStatus.IDLE_REASON_FINISHED -> if (!finishedHandled) {
                        finishedHandled = true
                        PlayerManager.onRemoteFinished()
                    }
                    MediaStatus.IDLE_REASON_ERROR -> PlayerManager.onRemoteError()
                    else -> Unit // cancelled / interrupted by our own next load
                }
                else -> Unit
            }
        }
    }

    private val progressListener = RemoteMediaClient.ProgressListener { progress, duration ->
        PlayerManager.onRemoteProgress(progress, duration)
    }

    private fun attach(s: CastSession) {
        detachClient()
        session = s
        s.remoteMediaClient?.apply {
            registerCallback(mediaCallback)
            addProgressListener(progressListener, 500L)
        }
        _deviceName.value = s.castDevice?.friendlyName
        _connected.value = true
        RemotePlaybackRouter.activate(this, s.castDevice?.friendlyName)
    }

    private fun detachClient() {
        session?.remoteMediaClient?.apply {
            unregisterCallback(mediaCallback)
            removeProgressListener(progressListener)
        }
    }

    private fun detach() {
        detachClient()
        session = null
        _deviceName.value = null
        _connected.value = false
    }

    // ---- RemotePlayback ----

    override fun load(
        url: String,
        mime: String?,
        title: String,
        artist: String?,
        artworkUrl: String?,
        isVideo: Boolean,
        startMs: Long,
        autoPlay: Boolean
    ) {
        val remoteClient = client ?: return
        finishedHandled = false
        lastWasPlaying = autoPlay
        val metadata = MediaMetadata(
            if (isVideo) MediaMetadata.MEDIA_TYPE_MOVIE else MediaMetadata.MEDIA_TYPE_MUSIC_TRACK
        ).apply {
            putString(MediaMetadata.KEY_TITLE, title)
            if (!artist.isNullOrBlank()) {
                putString(if (isVideo) MediaMetadata.KEY_SUBTITLE else MediaMetadata.KEY_ARTIST, artist)
            }
            artworkUrl?.let { addImage(WebImage(Uri.parse(it))) }
        }
        val info = MediaInfo.Builder(url)
            .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
            .setContentType(contentTypeFor(url, mime, isVideo))
            .setMetadata(metadata)
            .build()
        val request = MediaLoadRequestData.Builder()
            .setMediaInfo(info)
            .setAutoplay(autoPlay)
            .setCurrentTime(startMs)
            .build()
        remoteClient.load(request)
    }

    override fun resolveUrl(url: String): String? =
        ir.hamrahang.app.remote.LocalMediaServer.urlFor(url, null)

    override fun disconnect() {
        castContext?.sessionManager?.endCurrentSession(true)
    }

    override fun endSessionSilently() {
        client?.stop()
        castContext?.sessionManager?.endCurrentSession(true)
    }

    override fun play() {
        client?.play()
    }

    override fun pause() {
        client?.pause()
    }

    override fun seekTo(positionMs: Long) {
        client?.seek(MediaSeekOptions.Builder().setPosition(positionMs).build())
    }

    override fun stop() {
        client?.stop()
    }

    internal fun contentTypeFor(url: String, mime: String?, isVideo: Boolean): String {
        mime?.takeIf { it.contains('/') }?.let { return it }
        val path = url.substringBefore('?').substringBefore('#').lowercase()
        return when {
            path.endsWith(".m3u8") -> "application/x-mpegURL"
            path.endsWith(".mpd") -> "application/dash+xml"
            path.endsWith(".mp3") -> "audio/mpeg"
            path.endsWith(".m4a") || path.endsWith(".aac") -> "audio/mp4"
            path.endsWith(".flac") -> "audio/flac"
            path.endsWith(".ogg") || path.endsWith(".oga") -> "audio/ogg"
            path.endsWith(".wav") -> "audio/wav"
            path.endsWith(".webm") -> if (isVideo) "video/webm" else "audio/webm"
            path.endsWith(".mp4") || path.endsWith(".m4v") -> "video/mp4"
            else -> if (isVideo) "video/mp4" else "audio/mpeg"
        }
    }
}
