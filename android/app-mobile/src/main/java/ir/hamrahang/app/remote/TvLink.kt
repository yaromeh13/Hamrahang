package ir.hamrahang.app.remote

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import ir.hamrahang.app.cast.RemotePlaybackRouter
import ir.hamrahang.app.cast.RemoteTarget
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.player.PlaybackState
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerState
import ir.hamrahang.tv.player.QueueCommand
import ir.hamrahang.tv.remote.QueueCodec
import ir.hamrahang.tv.remote.RemoteCrypto
import ir.hamrahang.tv.remote.RemoteProtocol
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * Controller side of the Hamrahang TV protocol: connects to a TV app found by [TvDiscovery],
 * pairs once with an on-screen code, and then drives playback on the TV. Like Cast, the TV
 * streams the item URL itself; the phone only sends commands and receives state.
 */
object TvLink : RemoteTarget {
    private const val TAG = "TvLink"
    private const val PREFS = "tv_link"

    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(Dispatchers.Main)
    private lateinit var app: Context

    private var socket: Socket? = null
    private var writer: BufferedWriter? = null
    private var sender = Executors.newSingleThreadExecutor()
    private var lyricsJob: Job? = null

    @Volatile private var ready = false
    /** True while the TV owns the whole queue (it plays and manages it by itself). */
    @Volatile private var handedOff = false
    /** Phone address as seen from the TV; used in URLs for phone-local files. */
    @Volatile private var localHost: String? = null
    /** The TV's address; only it may fetch phone-local files from the media server. */
    @Volatile private var remoteHost: String? = null
    @Volatile private var userDisconnect = false
    private var tvName = ""
    private var lastPositionMs = 0L
    private var lastPlaying = false
    private var codeQueue: LinkedBlockingQueue<String>? = null

    /** Last known TV system media volume (0–100), or null before the first report. */
    @Volatile var volume: Int? = null
        private set
    /** Last known TV system media mute state, or null before the first report. */
    @Volatile var muted: Boolean? = null
        private set
    val supportsVolume: Boolean get() = ready
    val supportsMute: Boolean get() = ready

    override val isConnected: Boolean get() = ready

    fun init(context: Context) {
        app = context.applicationContext
    }

    // ---- Stored pairings ----

    private fun prefs() = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun phoneId(): String =
        prefs().getString("phone_id", null) ?: UUID.randomUUID().toString().also {
            prefs().edit().putString("phone_id", it).apply()
        }

    private fun phoneName(): String = Build.MODEL ?: "Phone"

    fun isPaired(tvId: String): Boolean = prefs().contains("secret_$tvId")

    private fun secretOf(tvId: String): ByteArray? =
        prefs().getString("secret_$tvId", null)?.let { runCatching { RemoteCrypto.fromHex(it) }.getOrNull() }

    fun forget(tvId: String) {
        prefs().edit().remove("secret_$tvId").apply()
    }

    // ---- Connecting ----

    /**
     * Connects (and pairs when needed). [onNeedCode] runs on the main thread when the user must
     * type the code shown on the TV; answer with [submitCode] or [cancelPairing].
     * [onDone] runs on the main thread with a failure reason when not connected.
     */
    fun connect(device: TvDevice, onNeedCode: (retry: Boolean) -> Unit, onDone: (error: String?) -> Unit) {
        if (ready) endSessionSilently()
        userDisconnect = false
        Thread({
            var failure: String? = null
            var reached = false
            try {
                failure = runSession(device, onNeedCode) {
                    reached = true
                    main.post { onDone(null) }
                }
            } catch (e: Exception) {
                Log.w(TAG, "connection failed", e)
                failure = failure ?: "connect"
            }
            if (!reached) {
                closeSocket()
                val error = failure ?: "connect"
                main.post { onDone(error) }
            }
        }, "tv-link").apply { isDaemon = true }.start()
    }

    fun submitCode(code: String) { codeQueue?.offer(code) }

    fun cancelPairing() { codeQueue?.offer("") }

    /** Runs the whole session on the calling (background) thread; returns an error key or null. */
    private fun runSession(
        device: TvDevice,
        onNeedCode: (Boolean) -> Unit,
        onReady: () -> Unit
    ): String? {
        val sock = Socket()
        sock.connect(InetSocketAddress(device.host, device.port), 5_000)
        sock.tcpNoDelay = true
        sock.soTimeout = 15_000
        socket = sock
        localHost = sock.localAddress?.hostAddress
        remoteHost = sock.inetAddress?.hostAddress
        val reader = BufferedReader(InputStreamReader(sock.getInputStream(), Charsets.UTF_8))
        val out = BufferedWriter(OutputStreamWriter(sock.getOutputStream(), Charsets.UTF_8))
        writer = out
        sender = Executors.newSingleThreadExecutor()
        val myId = phoneId()

        RemoteProtocol.send(out, RemoteProtocol.msg(RemoteProtocol.T_HELLO) {
            put("id", myId); put("name", phoneName()); put("v", RemoteProtocol.PROTOCOL_VERSION)
        })
        val challenge = RemoteProtocol.read(reader) ?: return "connect"
        if (challenge.optString("t") != RemoteProtocol.T_CHALLENGE) return "connect"
        val tvId = challenge.optString("tvId").ifBlank { device.id }
        tvName = challenge.optString("tvName").ifBlank { device.name }
        val nonce = challenge.optString("nonce")

        var secret = secretOf(tvId)
        if (secret == null || !challenge.optBoolean("paired")) {
            secret = pair(reader, out, tvId, myId, onNeedCode) ?: return "pair"
        }
        RemoteProtocol.send(out, RemoteProtocol.msg(RemoteProtocol.T_AUTH) {
            put("mac", RemoteCrypto.sessionMac(secret, nonce, myId))
        })
        val answer = RemoteProtocol.read(reader) ?: return "connect"
        if (answer.optString("t") != RemoteProtocol.T_READY) {
            // Stored secret no longer valid (TV forgot us): pair again next time.
            forget(tvId)
            return "auth"
        }

        sock.soTimeout = 0
        ready = true
        lastPositionMs = 0L
        lastPlaying = false
        volume = null
        muted = null
        onReady()
        main.post {
            RemotePlaybackRouter.activate(this, tvName)
            startLyricsForwarding()
            PlayerManager.onRemoteSessionStarted()
        }
        readLoop(reader)
        return null
    }

    private fun pair(
        reader: BufferedReader,
        out: BufferedWriter,
        tvId: String,
        myId: String,
        onNeedCode: (Boolean) -> Unit
    ): ByteArray? {
        RemoteProtocol.send(out, RemoteProtocol.msg(RemoteProtocol.T_PAIR_REQUEST))
        val challenge = RemoteProtocol.read(reader) ?: return null
        if (challenge.optString("t") != RemoteProtocol.T_PAIR_CHALLENGE) return null
        val nonce = challenge.optString("nonce")
        val queue = LinkedBlockingQueue<String>()
        codeQueue = queue
        try {
            var retry = false
            repeat(RemoteProtocol.MAX_PAIRING_ATTEMPTS) {
                main.post { onNeedCode(retry) }
                val code = queue.poll(RemoteProtocol.PAIRING_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                if (code.isNullOrBlank()) return null
                RemoteProtocol.send(out, RemoteProtocol.msg(RemoteProtocol.T_PAIR_CONFIRM) {
                    put("proof", RemoteCrypto.pairingProof(code, nonce, myId))
                })
                val reply = RemoteProtocol.read(reader) ?: return null
                when (reply.optString("t")) {
                    RemoteProtocol.T_PAIR_OK -> {
                        val masked = RemoteCrypto.fromHex(reply.optString("secret"))
                        val secret = RemoteCrypto.xor(masked, RemoteCrypto.pairingMask(code, nonce))
                        prefs().edit().putString("secret_$tvId", RemoteCrypto.toHex(secret)).apply()
                        return secret
                    }
                    else -> retry = true
                }
            }
            return null
        } finally {
            codeQueue = null
        }
    }

    // ---- Events from the TV ----

    private fun readLoop(reader: BufferedReader) {
        try {
            while (true) {
                val message = RemoteProtocol.read(reader) ?: break
                main.post { handleEvent(message) }
            }
        } catch (e: Exception) {
            Log.d(TAG, "read ended: ${e.message}")
        } finally {
            main.post { onLinkEnded() }
        }
    }

    private fun handleEvent(message: JSONObject) {
        if (!ready) return
        when (message.optString("t")) {
            RemoteProtocol.T_STATE -> when (message.optString("s")) {
                "PLAYING" -> { lastPlaying = true; PlayerManager.onRemoteState(PlaybackState.PLAYING) }
                "PAUSED" -> { lastPlaying = false; PlayerManager.onRemoteState(PlaybackState.PAUSED) }
                "LOADING" -> PlayerManager.onRemoteState(PlaybackState.LOADING)
            }
            RemoteProtocol.T_PROGRESS -> {
                lastPositionMs = message.optLong("pos")
                PlayerManager.onRemoteProgress(lastPositionMs, message.optLong("dur"))
            }
            RemoteProtocol.T_FINISHED -> PlayerManager.onRemoteFinished()
            RemoteProtocol.T_ERROR -> PlayerManager.onRemoteError()
            RemoteProtocol.T_SKIP ->
                if (message.optInt("dir", 1) >= 0) PlaybackManager.next() else PlaybackManager.previous()
            RemoteProtocol.T_NOW -> if (handedOff) PlaybackManager.syncRemoteIndex(message.optString("key"))
            RemoteProtocol.T_ORDER -> if (handedOff) {
                val array = message.optJSONArray("keys")
                if (array != null) PlaybackManager.applyRemoteOrder((0 until array.length()).map { array.optString(it) })
            }
            RemoteProtocol.T_MODE -> if (handedOff) {
                PlayerState.setShuffle(message.optBoolean("shuffle"))
                PlayerState.setRepeatMode(message.optInt("repeat"))
            }
            RemoteProtocol.T_VOLUME_STATE -> {
                volume = message.optInt("v").coerceIn(0, 100)
                muted = message.optBoolean("muted")
            }
            RemoteProtocol.T_BYE -> onLinkEnded()
        }
    }

    /** Sets the TV system media volume (0–100). */
    fun setVolume(level: Int) {
        if (!ready) return
        val v = level.coerceIn(0, 100)
        volume = v
        if (v > 0) muted = false
        send(RemoteProtocol.msg(RemoteProtocol.T_VOLUME) { put("v", v) })
    }

    /** Mutes or unmutes the TV system media stream. */
    fun setMuted(mute: Boolean) {
        if (!ready) return
        muted = mute
        send(RemoteProtocol.msg(RemoteProtocol.T_MUTE) { put("on", mute) })
    }

    /** The connection ended (TV closed it, network lost, or we disconnected). */
    private fun onLinkEnded() {
        if (!ready) return
        ready = false
        handedOff = false
        volume = null
        muted = null
        lyricsJob?.cancel()
        closeSocket()
        val wasActive = RemotePlaybackRouter.isActive(this)
        if (wasActive) PlayerManager.onRemoteSessionEnded(lastPositionMs, lastPlaying)
        RemotePlaybackRouter.deactivate(this)
    }

    /** Lyrics usually arrive after the item loads, so push them whenever they change. */
    private fun startLyricsForwarding() {
        lyricsJob?.cancel()
        lyricsJob = scope.launch {
            PlayerState.playbackInfo
                .map { info ->
                    info.lyrics?.takeIf { it.isNotBlank() }
                        ?: info.lyricsEntries.firstOrNull { !it.body.isNullOrBlank() }?.body
                }
                .distinctUntilChanged()
                .collect { body ->
                    if (!handedOff && !body.isNullOrBlank()) {
                        send(RemoteProtocol.msg(RemoteProtocol.T_LYRICS) { put("body", body) })
                    }
                }
        }
    }

    // ---- RemoteTarget / RemotePlayback ----

    override fun load(
        url: String, mime: String?, title: String, artist: String?, artworkUrl: String?,
        isVideo: Boolean, startMs: Long, autoPlay: Boolean
    ) {
        handedOff = false
        val info = PlayerState.playbackInfo.value
        val lyrics = info.lyrics?.takeIf { it.isNotBlank() }
            ?: info.lyricsEntries.firstOrNull { !it.body.isNullOrBlank() }?.body
        lastPlaying = autoPlay
        send(RemoteProtocol.msg(RemoteProtocol.T_LOAD) {
            put("url", url)
            put("mime", mime.orEmpty())
            put("title", title)
            put("artist", artist.orEmpty())
            put("art", artworkUrl.orEmpty())
            put("video", isVideo)
            put("start", startMs)
            put("auto", autoPlay)
            put("id", info.mediaId.orEmpty())
            put("lyrics", lyrics.orEmpty())
        })
    }

    override fun handOffQueue(session: PlaybackSession, startMs: Long, autoPlay: Boolean): Boolean {
        if (!ready) return false
        val ui = PlayerState.uiState.value
        handedOff = true
        // Phone-local files are sent as short-lived URLs served by LocalMediaServer to this TV only.
        send(
            QueueCodec.encode(session, startMs, autoPlay, ui.shuffle, ui.repeatMode, this::resolveUrl)
                .put("t", RemoteProtocol.T_QUEUE_LOAD)
        )
        return true
    }

    override fun sendQueueCommand(command: QueueCommand) {
        if (!handedOff) return
        val message = RemoteProtocol.msg(RemoteProtocol.T_QCMD) {
            when (command) {
                QueueCommand.Next -> put("c", "next")
                QueueCommand.Previous -> put("c", "prev")
                is QueueCommand.SetShuffle -> { put("c", "shuffle"); put("on", command.enabled) }
                is QueueCommand.SetRepeat -> { put("c", "repeat"); put("mode", command.mode) }
                is QueueCommand.Jump -> { put("c", "jump"); put("key", command.key) }
                is QueueCommand.Remove -> { put("c", "remove"); put("key", command.key) }
                is QueueCommand.Reorder -> { put("c", "reorder"); put("keys", org.json.JSONArray(command.keys)) }
                is QueueCommand.Add -> {
                    put("c", "add"); put("item", QueueCodec.encodeItem(command.item) { url -> this@TvLink.resolveUrl(url) })
                }
            }
        }
        if (message.has("c")) send(message)
    }

    override fun resolveUrl(url: String): String? = LocalMediaServer.urlFor(url, localHost, remoteHost)

    override fun play() = send(RemoteProtocol.msg(RemoteProtocol.T_PLAY))
    override fun pause() = send(RemoteProtocol.msg(RemoteProtocol.T_PAUSE))
    override fun seekTo(positionMs: Long) =
        send(RemoteProtocol.msg(RemoteProtocol.T_SEEK) { put("pos", positionMs) })
    override fun stop() = send(RemoteProtocol.msg(RemoteProtocol.T_STOP))

    override fun disconnect() {
        if (!ready) return
        userDisconnect = true
        send(RemoteProtocol.msg(RemoteProtocol.T_STOP))
        send(RemoteProtocol.msg(RemoteProtocol.T_BYE))
        // Let the queued messages flush, then end locally (resumes on the phone).
        sender.shutdown()
        Thread {
            runCatching { sender.awaitTermination(1, TimeUnit.SECONDS) }
            main.post { onLinkEnded() }
        }.start()
    }

    override fun endSessionSilently() {
        if (!ready) return
        // Used when another target takes over: stop the TV, but do not resume locally.
        send(RemoteProtocol.msg(RemoteProtocol.T_STOP))
        send(RemoteProtocol.msg(RemoteProtocol.T_BYE))
        ready = false
        lyricsJob?.cancel()
        sender.shutdown()
        Thread {
            runCatching { sender.awaitTermination(1, TimeUnit.SECONDS) }
            closeSocket()
        }.start()
    }

    private fun send(message: JSONObject) {
        val out = writer ?: return
        try {
            sender.execute {
                try { RemoteProtocol.send(out, message) } catch (_: Exception) { main.post { onLinkEnded() } }
            }
        } catch (_: Exception) { }
    }

    private fun closeSocket() {
        runCatching { socket?.close() }
        socket = null
        writer = null
    }
}
