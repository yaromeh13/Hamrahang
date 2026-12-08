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
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

/**
 * Controller side of the Hamrahang TV protocol: connects to a TV app found by [TvDiscovery],
 * pairs once with an on-screen code, and then drives playback on the TV.
 *
 * Each connection is a [Session] with its own socket, writer and sender. Only the current
 * generation may close its own resources or touch [RemotePlaybackRouter], so a fast reconnect
 * cannot tear down the new link or leave a stale "connected" label.
 */
object TvLink : RemoteTarget {
    private const val TAG = "TvLink"
    private const val PREFS = "tv_link"

    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(Dispatchers.Main)
    private lateinit var app: Context

    private val lock = Any()
    private val generation = AtomicLong(0)

    /** Currently authenticated session, if any. */
    @Volatile private var session: Session? = null
    @Volatile private var lastHandedOffQueueSessionId: String? = null
    private var lyricsJob: Job? = null

    /** Last known TV system media volume (0–100), or null before the first report. */
    @Volatile var volume: Int? = null
        private set
    /** Last known TV system media mute state, or null before the first report. */
    @Volatile var muted: Boolean? = null
        private set
    val supportsVolume: Boolean get() = isConnected
    val supportsMute: Boolean get() = isConnected

    override val isConnected: Boolean
        get() = session?.let { it.ready && !it.closed } == true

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
     * [onDone] runs on the main thread with null on success or a failure reason.
     *
     * A new [connect] supersedes any in-flight attempt and ends the previous session so that
     * only one generation owns the socket and the router label.
     */
    fun connect(device: TvDevice, onNeedCode: (retry: Boolean) -> Unit, onDone: (error: String?) -> Unit) {
        val gen = synchronized(lock) {
            endCurrentSessionLocked(silent = true, resumeLocal = false)
            generation.incrementAndGet()
        }
        // Clear the previous TV label before the replacement attempt starts.
        main.post {
            if (generation.get() == gen) RemotePlaybackRouter.deactivate(this)
        }
        Thread({
            var failure: String? = null
            var reachedReady = false
            try {
                failure = runSession(device, gen, onNeedCode) {
                    reachedReady = true
                    main.post {
                        val current = session
                        if (generation.get() == gen &&
                            current?.generation == gen && current.ready && !current.closed
                        ) onDone(null)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "connection failed", e)
                failure = failure ?: "connect"
            }
            if (!reachedReady) {
                // Drop this generation's partial resources if still current.
                synchronized(lock) {
                    val s = session
                    if (s != null && s.generation == gen) {
                        session = null
                        s.closeResources()
                    }
                }
                clearRouterIfIdle()
                main.post {
                    if (generation.get() == gen && session?.generation != gen) {
                        onDone(failure ?: "connect")
                    }
                }
            }
        }, "tv-link-$gen").apply { isDaemon = true }.start()
    }

    fun submitCode(code: String) {
        session?.pairingQueue?.offer(code)
    }

    fun cancelPairing() {
        session?.pairingQueue?.offer("")
    }

    /**
     * Opens a socket, authenticates, then blocks in the read loop until the session ends.
     * Returns an error key if authentication never completed; null after a clean ready→readLoop cycle.
     */
    private fun runSession(
        device: TvDevice,
        gen: Long,
        onNeedCode: (Boolean) -> Unit,
        onReady: () -> Unit
    ): String? {
        if (!isGenerationCurrent(gen)) return "connect"

        val sock = Socket()
        try {
            sock.connect(InetSocketAddress(device.host, device.port), 5_000)
        } catch (e: Exception) {
            runCatching { sock.close() }
            throw e
        }
        sock.tcpNoDelay = true
        sock.soTimeout = 15_000

        val reader = BufferedReader(InputStreamReader(sock.getInputStream(), Charsets.UTF_8))
        val out = BufferedWriter(OutputStreamWriter(sock.getOutputStream(), Charsets.UTF_8))
        val sender = Executors.newSingleThreadExecutor()
        val local = sock.localAddress?.hostAddress
        val remote = sock.inetAddress?.hostAddress
        val sess = Session(
            generation = gen,
            socket = sock,
            reader = reader,
            writer = out,
            sender = sender,
            localHost = local,
            remoteHost = remote
        )

        synchronized(lock) {
            if (generation.get() != gen) {
                sess.closeResources()
                return "connect"
            }
            session = sess
        }

        try {
            RemoteProtocol.send(out, RemoteProtocol.msg(RemoteProtocol.T_HELLO) {
                put("id", phoneId()); put("name", phoneName()); put("v", RemoteProtocol.PROTOCOL_VERSION)
            })
            val challenge = RemoteProtocol.read(reader) ?: return failBeforeReady(sess, gen, "connect")
            if (challenge.optString("t") != RemoteProtocol.T_CHALLENGE) {
                return failBeforeReady(sess, gen, "connect")
            }
            if (challenge.optInt("v", -1) != RemoteProtocol.PROTOCOL_VERSION) {
                return failBeforeReady(sess, gen, "version")
            }
            val tvId = challenge.optString("tvId").ifBlank { device.id }
            sess.tvName = challenge.optString("tvName").ifBlank { device.name }
            val nonce = challenge.optString("nonce")

            var secret = secretOf(tvId)
            if (secret == null || !challenge.optBoolean("paired")) {
                secret = pair(sess, reader, out, tvId, phoneId(), onNeedCode)
                    ?: return failBeforeReady(sess, gen, "pair")
            }
            if (!isGenerationCurrent(gen) || session !== sess) {
                return failBeforeReady(sess, gen, "connect")
            }

            RemoteProtocol.send(out, RemoteProtocol.msg(RemoteProtocol.T_AUTH) {
                put("mac", RemoteCrypto.sessionMac(secret, nonce, phoneId()))
            })
            val answer = RemoteProtocol.read(reader) ?: return failBeforeReady(sess, gen, "connect")
            if (answer.optString("t") != RemoteProtocol.T_READY) {
                forget(tvId)
                return failBeforeReady(sess, gen, "auth")
            }
            if (!isGenerationCurrent(gen) || session !== sess) {
                return failBeforeReady(sess, gen, "connect")
            }

            sock.soTimeout = 0
            sess.ready = true
            volume = null
            muted = null
            onReady()
            main.post {
                if (session === sess && sess.ready && !sess.closed) {
                    RemotePlaybackRouter.activate(this, sess.tvName)
                    startLyricsForwarding()
                    PlayerManager.onRemoteSessionStarted()
                }
            }
            readLoop(sess)
            return null
        } catch (e: Exception) {
            if (!sess.ready) {
                failBeforeReady(sess, gen, "connect")
                throw e
            }
            throw e
        }
    }

    private fun failBeforeReady(sess: Session, gen: Long, error: String): String {
        synchronized(lock) {
            if (session === sess) session = null
        }
        sess.closeResources()
        return error
    }

    private fun isGenerationCurrent(gen: Long): Boolean = generation.get() == gen

    private fun pair(
        sess: Session,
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
        sess.pairingQueue = queue
        try {
            var retry = false
            repeat(RemoteProtocol.MAX_PAIRING_ATTEMPTS) {
                if (!isGenerationCurrent(sess.generation) || session !== sess) return null
                main.post {
                    if (isGenerationCurrent(sess.generation) && session === sess && !sess.closed) {
                        onNeedCode(retry)
                    }
                }
                var code: String? = null
                val deadline = System.nanoTime() +
                    TimeUnit.MILLISECONDS.toNanos(RemoteProtocol.PAIRING_TIMEOUT_MS.toLong())
                while (code == null && isGenerationCurrent(sess.generation) &&
                    session === sess && !sess.closed
                ) {
                    val remaining = deadline - System.nanoTime()
                    if (remaining <= 0L) break
                    code = queue.poll(
                        minOf(remaining, TimeUnit.MILLISECONDS.toNanos(250)),
                        TimeUnit.NANOSECONDS
                    )
                }
                if (!isGenerationCurrent(sess.generation) || session !== sess || code.isNullOrBlank()) {
                    return null
                }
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
            if (sess.pairingQueue === queue) sess.pairingQueue = null
        }
    }

    // ---- Events from the TV ----

    private fun readLoop(sess: Session) {
        try {
            while (!sess.closed) {
                val message = RemoteProtocol.read(sess.reader) ?: break
                val queueReadyAtRead = sess.handedOff
                val handoffGenerationAtRead = sess.handoffGeneration
                main.post {
                    if (session === sess && sess.ready && !sess.closed) {
                        handleEvent(sess, message, queueReadyAtRead, handoffGenerationAtRead)
                    }
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "read ended gen=${sess.generation}: ${e.message}")
        } finally {
            main.post { onSessionEnded(sess) }
        }
    }

    private fun handleEvent(
        sess: Session,
        message: JSONObject,
        queueReadyAtRead: Boolean,
        handoffGenerationAtRead: Long
    ) {
        when (message.optString("t")) {
            RemoteProtocol.T_QUEUE_READY -> {
                val sessionId = message.optString("sid")
                val revision = message.optLong("rev", -1L)
                val current = PlaybackManager.session.value
                val handoffId = message.optLong("handoff", -1L)
                if (sess.pendingQueueSessionId == sessionId &&
                    sess.pendingQueueRevision == revision &&
                    sess.pendingQueueHandoffId == handoffId &&
                    sess.handoffGeneration == handoffId &&
                    current?.sessionId == sessionId
                ) {
                    sess.handedOff = true
                    sess.pendingQueueSessionId = null
                    sess.pendingQueueRevision = -1L
                    sess.pendingQueueHandoffId = -1L
                }
            }
            RemoteProtocol.T_QUEUE_CONFLICT -> if (
                sess.handedOff && queueReadyAtRead &&
                handoffGenerationAtRead == sess.handoffGeneration
            ) {
                val current = PlaybackManager.session.value
                if (current != null && current.sessionId == message.optString("sid")) {
                    val ui = PlayerState.uiState.value
                    handOffQueue(
                        current,
                        ui.position,
                        ui.playbackState != PlaybackState.PAUSED
                    )
                }
            }
            RemoteProtocol.T_STATE -> when (message.optString("s")) {
                "PLAYING" -> {
                    sess.lastPlaying = true
                    PlayerManager.onRemoteState(PlaybackState.PLAYING)
                }
                "PAUSED" -> {
                    sess.lastPlaying = false
                    PlayerManager.onRemoteState(PlaybackState.PAUSED)
                }
                "LOADING" -> PlayerManager.onRemoteState(PlaybackState.LOADING)
            }
            RemoteProtocol.T_PROGRESS -> {
                sess.lastPositionMs = message.optLong("pos")
                PlayerManager.onRemoteProgress(sess.lastPositionMs, message.optLong("dur"))
            }
            RemoteProtocol.T_FINISHED -> PlayerManager.onRemoteFinished()
            RemoteProtocol.T_ERROR -> PlayerManager.onRemoteError()
            RemoteProtocol.T_SKIP ->
                if (message.optInt("dir", 1) >= 0) PlaybackManager.next() else PlaybackManager.previous()
            RemoteProtocol.T_NOW -> if (
                sess.handedOff && queueReadyAtRead &&
                handoffGenerationAtRead == sess.handoffGeneration
            ) {
                PlaybackManager.syncRemoteIndex(
                    message.optString("sid"),
                    message.optLong("rev", -1L),
                    message.optString("key")
                )
            }
            RemoteProtocol.T_ORDER -> if (
                sess.handedOff && queueReadyAtRead &&
                handoffGenerationAtRead == sess.handoffGeneration
            ) {
                val array = message.optJSONArray("keys")
                if (array != null) {
                    PlaybackManager.applyRemoteOrder(
                        message.optString("sid"),
                        message.optLong("rev", -1L),
                        (0 until array.length()).map { array.optString(it) }
                    )
                }
            }
            RemoteProtocol.T_MODE -> if (
                sess.handedOff && queueReadyAtRead &&
                handoffGenerationAtRead == sess.handoffGeneration
            ) {
                PlaybackManager.applyRemoteMode(
                    message.optString("sid"),
                    message.optLong("rev", -1L),
                    message.optBoolean("shuffle"),
                    message.optInt("repeat")
                )
            }
            RemoteProtocol.T_VOLUME_STATE -> {
                volume = message.optInt("v").coerceIn(0, 100)
                muted = message.optBoolean("muted")
            }
            RemoteProtocol.T_BYE -> onSessionEnded(sess)
        }
    }

    fun setVolume(level: Int) {
        val s = session ?: return
        if (!s.ready || s.closed) return
        val v = level.coerceIn(0, 100)
        volume = v
        if (v > 0) muted = false
        send(s, RemoteProtocol.msg(RemoteProtocol.T_VOLUME) { put("v", v) })
    }

    fun setMuted(mute: Boolean) {
        val s = session ?: return
        if (!s.ready || s.closed) return
        muted = mute
        send(s, RemoteProtocol.msg(RemoteProtocol.T_MUTE) { put("on", mute) })
    }

    /**
     * Ends [sess] if it is still the active session. Safe to call multiple times and safe when a
     * newer generation has already replaced [sess].
     */
    private fun onSessionEnded(sess: Session) {
        val wasCurrent: Boolean
        synchronized(lock) {
            wasCurrent = session === sess
            if (wasCurrent) session = null
        }
        sess.closeResources()
        if (!wasCurrent) return

        volume = null
        muted = null
        lyricsJob?.cancel()
        lyricsJob = null

        val resumeLocal = !sess.silentEnd
        val position = sess.lastPositionMs
        val playing = sess.lastPlaying
        main.post {
            if (RemotePlaybackRouter.isActive(this)) {
                if (resumeLocal) {
                    PlayerManager.onRemoteSessionEnded(position, playing)
                }
                RemotePlaybackRouter.deactivate(this)
            }
        }
    }

    private fun clearRouterIfIdle() {
        main.post {
            if (session == null && RemotePlaybackRouter.isActive(this)) {
                RemotePlaybackRouter.deactivate(this)
            }
        }
    }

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
                    val s = session
                    if (s != null && s.ready && !s.closed && !s.handedOff && !body.isNullOrBlank()) {
                        send(s, RemoteProtocol.msg(RemoteProtocol.T_LYRICS) { put("body", body) })
                    }
                }
        }
    }

    // ---- RemoteTarget / RemotePlayback ----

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
        val s = session ?: return
        if (!s.ready || s.closed) return
        s.handedOff = false
        s.handoffGeneration++
        s.pendingQueueSessionId = null
        s.pendingQueueRevision = -1L
        s.pendingQueueHandoffId = -1L
        val info = PlayerState.playbackInfo.value
        val lyrics = info.lyrics?.takeIf { it.isNotBlank() }
            ?: info.lyricsEntries.firstOrNull { !it.body.isNullOrBlank() }?.body
        s.lastPlaying = autoPlay
        send(s, RemoteProtocol.msg(RemoteProtocol.T_LOAD) {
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
        val s = this.session ?: return false
        if (!s.ready || s.closed) return false
        val ui = PlayerState.uiState.value
        val outgoingSession = if (lastHandedOffQueueSessionId == session.sessionId) {
            PlaybackManager.rotateSessionForRemoteHandoff(session.sessionId) ?: session
        } else {
            session
        }
        lastHandedOffQueueSessionId = outgoingSession.sessionId
        s.handedOff = false
        val handoffId = ++s.handoffGeneration
        s.pendingQueueSessionId = outgoingSession.sessionId
        s.pendingQueueRevision = outgoingSession.queueRevision
        s.pendingQueueHandoffId = handoffId
        send(
            s,
            QueueCodec.encode(outgoingSession, startMs, autoPlay, ui.shuffle, ui.repeatMode) { url ->
                LocalMediaServer.urlFor(url, s.localHost, s.remoteHost)
            }.put("t", RemoteProtocol.T_QUEUE_LOAD).put("handoff", handoffId)
        )
        return true
    }

    override fun sendQueueCommand(command: QueueCommand) {
        val s = session ?: return
        if (!s.ready || s.closed) return
        val current = PlaybackManager.session.value ?: return
        val queuePending = s.pendingQueueSessionId == current.sessionId
        if (!s.handedOff && !queuePending) return
        val message = RemoteProtocol.msg(RemoteProtocol.T_QCMD) {
            put("sid", current.sessionId)
            put("rev", current.queueRevision)
            when (command) {
                QueueCommand.Next -> put("c", "next")
                QueueCommand.Previous -> put("c", "prev")
                is QueueCommand.SetShuffle -> {
                    put("c", "shuffle"); put("on", command.enabled)
                }
                is QueueCommand.SetRepeat -> {
                    put("c", "repeat"); put("mode", command.mode)
                }
                is QueueCommand.Jump -> {
                    put("c", "jump"); put("key", command.key)
                }
                is QueueCommand.Remove -> {
                    put("c", "remove"); put("key", command.key)
                }
                is QueueCommand.Reorder -> {
                    put("c", "reorder"); put("keys", org.json.JSONArray(command.keys))
                }
                is QueueCommand.Add -> {
                    put("c", "add")
                    put(
                        "item",
                        QueueCodec.encodeItem(command.item) { url ->
                            LocalMediaServer.urlFor(url, s.localHost, s.remoteHost)
                        }
                    )
                }
            }
        }
        if (message.has("c")) send(s, message)
    }

    override fun resolveUrl(url: String): String? {
        val s = session ?: return null
        if (!s.ready || s.closed) return null
        return LocalMediaServer.urlFor(url, s.localHost, s.remoteHost)
    }

    override fun play() {
        val s = session ?: return
        send(s, RemoteProtocol.msg(RemoteProtocol.T_PLAY))
    }

    override fun pause() {
        val s = session ?: return
        send(s, RemoteProtocol.msg(RemoteProtocol.T_PAUSE))
    }

    override fun seekTo(positionMs: Long) {
        val s = session ?: return
        send(s, RemoteProtocol.msg(RemoteProtocol.T_SEEK) { put("pos", positionMs) })
    }

    override fun stop() {
        val s = session ?: return
        send(s, RemoteProtocol.msg(RemoteProtocol.T_STOP))
    }

    override fun disconnect() {
        val s = synchronized(lock) {
            val cur = session ?: return
            if (!cur.ready || cur.closed) return
            cur.userDisconnect = true
            cur.silentEnd = false
            session = null
            cur
        }
        send(s, RemoteProtocol.msg(RemoteProtocol.T_STOP))
        send(s, RemoteProtocol.msg(RemoteProtocol.T_BYE))
        finishSessionAsync(s, resumeLocal = true)
    }

    override fun endSessionSilently() {
        synchronized(lock) {
            endCurrentSessionLocked(silent = true, resumeLocal = false)
        }
    }

    /**
     * Clears the current session under [lock] and starts async STOP/BYE + resource close.
     * Does not resume local playback when [resumeLocal] is false.
     */
    private fun endCurrentSessionLocked(silent: Boolean, resumeLocal: Boolean) {
        val s = session ?: return
        session = null
        s.silentEnd = silent
        s.userDisconnect = !silent
        if (s.ready && !s.closed) {
            send(s, RemoteProtocol.msg(RemoteProtocol.T_STOP))
            send(s, RemoteProtocol.msg(RemoteProtocol.T_BYE))
        }
        finishSessionAsync(s, resumeLocal = resumeLocal)
    }

    private fun finishSessionAsync(sess: Session, resumeLocal: Boolean) {
        lyricsJob?.cancel()
        lyricsJob = null
        volume = null
        muted = null
        val position = sess.lastPositionMs
        val playing = sess.lastPlaying
        sess.cancelPairing()
        try {
            sess.sender.shutdown()
        } catch (_: Exception) {
        }
        Thread({
            runCatching { sess.sender.awaitTermination(1, TimeUnit.SECONDS) }
            sess.closeResources()
            main.post {
                if (RemotePlaybackRouter.isActive(this) && session == null) {
                    if (resumeLocal) {
                        PlayerManager.onRemoteSessionEnded(position, playing)
                    }
                    RemotePlaybackRouter.deactivate(this)
                }
            }
        }, "tv-link-close-${sess.generation}").apply { isDaemon = true }.start()
    }

    private fun send(sess: Session, message: JSONObject) {
        if (sess.closed) return
        try {
            sess.sender.execute {
                try {
                    RemoteProtocol.send(sess.writer, message)
                } catch (_: Exception) {
                    main.post { onSessionEnded(sess) }
                }
            }
        } catch (_: Exception) {
            // Executor already shut down.
        }
    }

    /**
     * One TCP session with the TV. Closing always targets [socket]/[writer]/[sender] of this
     * instance only — never the fields of a newer generation.
     */
    private class Session(
        val generation: Long,
        val socket: Socket,
        val reader: BufferedReader,
        val writer: BufferedWriter,
        val sender: ExecutorService,
        val localHost: String?,
        val remoteHost: String?
    ) {
        @Volatile var ready: Boolean = false
        @Volatile var closed: Boolean = false
        @Volatile var handedOff: Boolean = false
        @Volatile var handoffGeneration: Long = 0L
        @Volatile var pendingQueueSessionId: String? = null
        @Volatile var pendingQueueRevision: Long = -1L
        @Volatile var pendingQueueHandoffId: Long = -1L
        @Volatile var silentEnd: Boolean = false
        @Volatile var userDisconnect: Boolean = false
        var tvName: String = ""
        @Volatile var lastPositionMs: Long = 0L
        @Volatile var lastPlaying: Boolean = false
        @Volatile var pairingQueue: LinkedBlockingQueue<String>? = null

        fun cancelPairing() {
            pairingQueue?.offer("")
        }

        fun closeResources() {
            cancelPairing()
            if (closed) return
            closed = true
            ready = false
            handedOff = false
            handoffGeneration++
            pendingQueueSessionId = null
            pendingQueueRevision = -1L
            pendingQueueHandoffId = -1L
            runCatching { sender.shutdownNow() }
            runCatching { writer.close() }
            runCatching { reader.close() }
            runCatching { socket.close() }
        }
    }
}
