package ir.hamrahang.app.cast

import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.player.QueueCommand
import ir.hamrahang.tv.player.RemotePlayback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A playback target the phone can hand the current item to (Cast device or Hamrahang TV). */
interface RemoteTarget : RemotePlayback {
    /** Ends the session without resuming local playback (used when switching targets). */
    fun endSessionSilently()

    /** User-initiated disconnect: stops the remote and resumes locally from where it was. */
    fun disconnect()
}

/**
 * Selects which remote transport receives PlayerManager commands.
 *
 * Google Cast and the Hamrahang TV LAN receiver are independent transports. Exactly one is
 * active at a time: a transport calls [activate] when its session is ready (which silently ends
 * the previous one) and [deactivate] when it ends. The router forwards player commands to the
 * active transport and publishes its name for the UI.
 */
object RemotePlaybackRouter : RemotePlayback {
    @Volatile private var active: RemoteTarget? = null
    private var appContext: android.content.Context? = null
    private var castTransport: RemotePlayback? = null

    private val _label = MutableStateFlow<String?>(null)
    /** Name of the device currently playing, or null when playing on the phone. */
    val connectedLabel: StateFlow<String?> = _label.asStateFlow()

    fun init(context: android.content.Context) {
        appContext = context.applicationContext
    }

    @Synchronized
    fun registerCast(transport: RemotePlayback) {
        castTransport = transport
    }

    /** Kept for the Cast bridge; activation itself happens in [activate]. */
    fun selectCast() = Unit

    @Synchronized
    fun selected(): RemotePlayback? = active

    override val isConnected: Boolean get() = active?.isConnected == true

    fun isActive(target: RemoteTarget): Boolean = active === target

    @Synchronized
    fun activate(target: RemoteTarget, label: String?) {
        val previous = active
        active = target
        _label.value = label ?: ""
        // Keeps the process alive (server, sockets) while another device is playing.
        appContext?.let { RemoteSessionService.start(it, label) }
        if (previous != null && previous !== target) previous.endSessionSilently()
    }

    @Synchronized
    fun deactivate(target: RemoteTarget) {
        if (active === target) {
            active = null
            _label.value = null
            appContext?.let { RemoteSessionService.stop(it) }
            // Nothing left to serve phone files to.
            ir.hamrahang.app.remote.LocalMediaServer.stop()
        }
    }

    /** Disconnects whichever target is active; local playback resumes. */
    fun disconnectActive() {
        active?.disconnect()
    }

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
        active?.takeIf { it.isConnected }?.load(
            url, mime, title, artist, artworkUrl, isVideo, startMs, autoPlay
        )
    }

    override fun handOffQueue(session: PlaybackSession, startMs: Long, autoPlay: Boolean): Boolean =
        active?.takeIf { it.isConnected }?.handOffQueue(session, startMs, autoPlay) ?: false

    override fun sendQueueCommand(command: QueueCommand) {
        active?.takeIf { it.isConnected }?.sendQueueCommand(command)
    }

    override fun resolveUrl(url: String): String? =
        active?.takeIf { it.isConnected }?.resolveUrl(url)

    override fun play() { active?.takeIf { it.isConnected }?.play() }
    override fun pause() { active?.takeIf { it.isConnected }?.pause() }
    override fun seekTo(positionMs: Long) { active?.takeIf { it.isConnected }?.seekTo(positionMs) }
    override fun stop() { active?.stop() }
}
