package ir.hamrahang.tv.remote

import androidx.appcompat.app.AlertDialog
import android.content.Context
import android.media.AudioManager
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import kotlin.math.roundToInt
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.MediaSource
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlaybackArtwork
import ir.hamrahang.tv.player.PlaybackState
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerMedia
import ir.hamrahang.tv.player.PlayerState
import ir.hamrahang.tv.player.ReceiverEvents
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.ui.UiNavigator
import ir.hamrahang.tv.ui.TvDialogStyle
import ir.hamrahang.tv.ui.message.MessageManager
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID
import java.util.concurrent.Executors

/**
 * Lets a phone running the Hamrahang mobile app use this TV app as a playback target.
 * Advertises itself on the local network (NSD), accepts one controller at a time, pairs once
 * with a code shown on screen, and plays what the phone sends with the normal TV player UI.
 *
 * The app must have been opened at least once on the TV so this receiver can start.
 * [TvRemoteKeepAliveService] then keeps the process (NSD + TCP) alive in the background with
 * a low-priority notification; it cannot launch the app from a fully stopped state by itself.
 */
object TvRemoteReceiver {
    private const val TAG = "TvRemoteReceiver"
    private const val PREFS = "tv_remote_receiver"
    private const val KEY_TV_ID = "tv_id"

    private val main = Handler(Looper.getMainLooper())
    private lateinit var app: Context
    private var server: ServerSocket? = null
    private var started = false
    private var tvId = ""
    private var tvName = ""

    @Volatile private var activeConnection: Connection? = null
    private var pairing: PendingPairing? = null
    private var pairingDialog: AlertDialog? = null

    private class PendingPairing(
        val code: String,
        val nonce: String,
        val deviceId: String,
        val deviceName: String,
        val expiresAt: Long,
        var attempts: Int = 0
    )

    fun start(context: Context) {
        if (started) return
        started = true
        app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        tvId = prefs.getString(KEY_TV_ID, null) ?: UUID.randomUUID().toString().also {
            prefs.edit().putString(KEY_TV_ID, it).apply()
        }
        tvName = Settings.Global.getString(app.contentResolver, "device_name")
            ?.takeIf { it.isNotBlank() } ?: Build.MODEL ?: "Android TV"
        Thread({ runServer() }, "tv-remote-accept").apply { isDaemon = true }.start()
    }

    /** Removes every paired phone; each must pair again. */
    fun forgetAllDevices() {
        trustPrefs().edit().clear().apply()
        activeConnection?.close()
    }

    // ---- Server / discovery ----

    private fun runServer() {
        val socket = try { ServerSocket(0) } catch (e: Exception) {
            Log.e(TAG, "Cannot open server socket", e); return
        }
        server = socket
        registerService(socket.localPort)
        while (!socket.isClosed) {
            try {
                val client = socket.accept()
                Thread({ Connection(client).run() }, "tv-remote-conn").apply { isDaemon = true }.start()
            } catch (e: Exception) {
                if (!socket.isClosed) Log.w(TAG, "accept failed", e)
            }
        }
    }

    private fun registerService(port: Int) {
        try {
            val info = NsdServiceInfo().apply {
                serviceName = "Hamrahang-$tvName"
                serviceType = RemoteProtocol.SERVICE_TYPE.removeSuffix(".")
                setPort(port)
                setAttribute(RemoteProtocol.ATTR_TV_ID, tvId)
                setAttribute(RemoteProtocol.ATTR_TV_NAME, tvName)
            }
            val nsd = app.getSystemService(Context.NSD_SERVICE) as NsdManager
            nsd.registerService(info, NsdManager.PROTOCOL_DNS_SD, object : NsdManager.RegistrationListener {
                override fun onServiceRegistered(info: NsdServiceInfo) = Unit
                override fun onRegistrationFailed(info: NsdServiceInfo, errorCode: Int) {
                    Log.w(TAG, "NSD registration failed: $errorCode")
                }
                override fun onServiceUnregistered(info: NsdServiceInfo) = Unit
                override fun onUnregistrationFailed(info: NsdServiceInfo, errorCode: Int) = Unit
            })
        } catch (e: Exception) {
            Log.w(TAG, "NSD unavailable", e)
        }
    }

    // ---- Trusted devices ----

    private fun trustPrefs() = app.getSharedPreferences("tv_remote_trust", Context.MODE_PRIVATE)

    private fun secretFor(deviceId: String): ByteArray? =
        trustPrefs().getString("dev_$deviceId", null)?.substringBefore('|')
            ?.let { runCatching { RemoteCrypto.fromHex(it) }.getOrNull() }

    private fun trust(deviceId: String, name: String, secret: ByteArray) {
        trustPrefs().edit().putString("dev_$deviceId", RemoteCrypto.toHex(secret) + "|" + name).apply()
    }

    // ---- Pairing UI (main thread) ----

    private fun showPairingCode(code: String, deviceName: String) {
        main.post {
            dismissPairing()
            val act = UiNavigator.currentActivity()
            val message = app.getString(R.string.tv_remote_pair_message, deviceName, code)
            if (act == null || act.isFinishing) {
                MessageManager.info(message, 60_000)
                return@post
            }
            pairingDialog = AlertDialog.Builder(act)
                .setTitle(R.string.tv_remote_pair_title)
                .setMessage(message)
                .setCancelable(true)
                .setOnCancelListener { pairing = null }
                .create()
            pairingDialog?.let { dialog ->
                TvDialogStyle.apply(dialog, act)
                dialog.show()
            }
        }
    }

    private fun dismissPairing() {
        pairingDialog?.dismiss()
        pairingDialog = null
    }

    // ---- Playback on the TV (main thread) ----

    private val receiverEvents = object : ReceiverEvents {
        override fun onEnded() { activeConnection?.sendNow(RemoteProtocol.msg(RemoteProtocol.T_FINISHED)) }
        override fun onFailed() { activeConnection?.sendNow(RemoteProtocol.msg(RemoteProtocol.T_ERROR)) }
        override fun onSkip(direction: Int) {
            activeConnection?.sendNow(RemoteProtocol.msg(RemoteProtocol.T_SKIP) { put("dir", direction) })
        }
    }

    /** True while the TV is executing a local copy of the phone-owned queue. */
    @Volatile private var queueOwned = false

    private fun handleCommand(message: JSONObject) {
        when (message.optString("t")) {
            RemoteProtocol.T_LOAD -> {
                if (queueOwned) {
                    // Switching back to single items driven by the phone.
                    queueOwned = false
                    PlaybackManager.clearSession()
                }
                load(message)
            }
            RemoteProtocol.T_QUEUE_LOAD -> loadQueue(message)
            RemoteProtocol.T_QCMD -> queueCommand(message)
            RemoteProtocol.T_PLAY -> PlayerManager.resume()
            RemoteProtocol.T_PAUSE -> PlayerManager.pause()
            RemoteProtocol.T_SEEK -> PlayerManager.seekTo(message.optLong("pos"))
            RemoteProtocol.T_STOP -> PlayerManager.stop()
            RemoteProtocol.T_LYRICS -> {
                val body = message.optString("body").takeIf { it.isNotBlank() } ?: return
                PlayerState.updatePlaybackInfo { copy(lyrics = body) }
            }
            RemoteProtocol.T_VOLUME -> {
                setSystemMediaVolume(message.optInt("v", -1))
                activeConnection?.sendNow(volumeStateMessage())
            }
            RemoteProtocol.T_MUTE -> {
                setSystemMediaMuted(message.optBoolean("on"))
                activeConnection?.sendNow(volumeStateMessage())
            }
        }
    }

    private fun audioManager(): AudioManager? =
        app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    /** System media volume as 0–100 for the phone UI. */
    private fun readSystemMediaVolumePercent(): Int {
        val am = audioManager() ?: return 0
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        return ((cur * 100f) / max).roundToInt().coerceIn(0, 100)
    }

    private fun readSystemMediaMuted(): Boolean {
        val am = audioManager() ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.isStreamMute(AudioManager.STREAM_MUSIC)
        } else {
            am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        }
    }

    private fun setSystemMediaVolume(percent: Int) {
        if (percent < 0) return
        val am = audioManager() ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val level = ((percent.coerceIn(0, 100) / 100f) * max).roundToInt().coerceIn(0, max)
        am.setStreamVolume(AudioManager.STREAM_MUSIC, level, 0)
        // Unmute when the user raises volume from the phone.
        if (level > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && am.isStreamMute(AudioManager.STREAM_MUSIC)) {
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
        }
    }

    private fun setSystemMediaMuted(mute: Boolean) {
        val am = audioManager() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                if (mute) AudioManager.ADJUST_MUTE else AudioManager.ADJUST_UNMUTE,
                0
            )
        } else {
            @Suppress("DEPRECATION")
            am.setStreamMute(AudioManager.STREAM_MUSIC, mute)
        }
    }

    private fun volumeStateMessage(): JSONObject =
        RemoteProtocol.msg(RemoteProtocol.T_VOLUME_STATE) {
            put("v", readSystemMediaVolumePercent())
            put("muted", readSystemMediaMuted())
        }

    private fun load(message: JSONObject) {
        val url = message.optString("url")
        if (!url.startsWith("http://") && !url.startsWith("https://")) return
        val isVideo = message.optBoolean("video")
        val artwork = message.optString("art").takeIf { it.isNotBlank() }
        val lyrics = message.optString("lyrics").takeIf { it.isNotBlank() }
        val media = PlayerMedia(
            id = message.optString("id").takeIf { it.isNotBlank() },
            title = message.optString("title"),
            artist = message.optString("artist"),
            artwork = artwork,
            sources = listOf(MediaSource(url = url, mime = message.optString("mime").takeIf { it.isNotBlank() })),
            type = if (isVideo) MediaType.VIDEO else MediaType.AUDIO
        )
        PlayerManager.receiverEvents = receiverEvents
        PlayerManager.play(
            app,
            media,
            autoPlay = message.optBoolean("auto", true),
            startPositionMs = message.optLong("start")
        )
        PlayerState.updatePlaybackInfo { copy(lyrics = lyrics, lyricsEntries = emptyList()) }
        PlaybackArtwork.show(artwork)
        UiNavigator.openRemotePlayer(isVideo)
    }

    /** The phone handed over its full queue: play it with the TV's own queue and server access. */
    private fun loadQueue(message: JSONObject) {
        val decoded = QueueCodec.decode(message) ?: return
        PlayerManager.receiverEvents = null
        queueOwned = true
        PlayerState.setShuffle(decoded.shuffle)
        PlayerState.setRepeatMode(decoded.repeatMode)
        PlaybackManager.start(decoded.session)
        activeConnection?.sendNow(RemoteProtocol.msg(RemoteProtocol.T_QUEUE_READY) {
            put("sid", decoded.session.sessionId)
            put("rev", decoded.session.queueRevision)
            put("handoff", message.optLong("handoff", -1L))
        })
        UiNavigator.openRemotePlayer(decoded.session.mediaType == MediaType.VIDEO)
        if (decoded.startMs > 1_000L) seekWhenReady(decoded.startMs)
    }

    /** Applies the phone's start position once the first item is actually playing/paused. */
    private fun seekWhenReady(positionMs: Long) {
        var attempts = 0
        val task = object : Runnable {
            override fun run() {
                val state = PlayerState.uiState.value.playbackState
                if (state == PlaybackState.PLAYING || state == PlaybackState.PAUSED) {
                    PlayerManager.seekTo(positionMs)
                } else if (++attempts < 60) {
                    main.postDelayed(this, 500L)
                }
            }
        }
        main.postDelayed(task, 500L)
    }

    private fun queueCommand(message: JSONObject) {
        if (!queueOwned) return
        val current = PlaybackManager.session.value
        if (current == null) {
            activeConnection?.sendNow(RemoteProtocol.msg(RemoteProtocol.T_QUEUE_CONFLICT) {
                put("sid", message.optString("sid"))
                put("rev", message.optLong("rev", -1L))
                put("tvSid", "")
                put("tvRev", -1L)
            })
            return
        }
        if (message.optString("sid") != current.sessionId ||
            message.optLong("rev", -1L) != current.queueRevision
        ) {
            activeConnection?.sendNow(RemoteProtocol.msg(RemoteProtocol.T_QUEUE_CONFLICT) {
                put("sid", message.optString("sid"))
                put("rev", message.optLong("rev", -1L))
                put("tvSid", current.sessionId)
                put("tvRev", current.queueRevision)
            })
            return
        }
        when (message.optString("c")) {
            "next" -> PlaybackManager.next()
            "prev" -> PlaybackManager.previous()
            "shuffle" -> {
                val wanted = message.optBoolean("on")
                if (PlayerState.uiState.value.shuffle != wanted) PlaybackManager.toggleShuffle()
            }
            "repeat" -> PlaybackManager.setRepeatMode(message.optInt("mode"))
            "jump" -> {
                val index = indexOfKey(message.optString("key"))
                if (index >= 0) PlaybackManager.play(index)
            }
            "remove" -> {
                val before = PlaybackManager.session.value ?: return
                val index = indexOfKey(message.optString("key"))
                if (index >= 0) {
                    PlaybackManager.remove(index)
                    if (PlaybackManager.session.value == null) {
                        activeConnection?.reportEmptyQueue(before.sessionId, before.queueRevision + 1L)
                    }
                }
            }
            "reorder" -> {
                val keys = message.optJSONArray("keys") ?: return
                val session = PlaybackManager.session.value ?: return
                val byKey = session.items.associateBy(QueueCodec::key)
                val ordered = (0 until keys.length()).mapNotNull { byKey[keys.optString(it)] }
                PlaybackManager.reorder(ordered)
            }
            "add" -> {
                val item = message.optJSONObject("item") ?: return
                PlaybackManager.addToQueue(QueueCodec.decodeItem(item))
            }
        }
    }

    private fun indexOfKey(key: String): Int =
        PlaybackManager.session.value?.items?.indexOfFirst { QueueCodec.key(it) == key } ?: -1

    private fun onControllerGone(connection: Connection) {
        if (activeConnection === connection) {
            activeConnection = null
            main.post {
                if (PlayerManager.receiverEvents === receiverEvents) PlayerManager.receiverEvents = null
            }
        }
    }

    // ---- One controller connection ----

    private class Connection(private val socket: Socket) {
        private val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
        private val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
        private val sender = Executors.newSingleThreadExecutor()
        private var deviceId = ""
        private var deviceName = ""
        private var nonce = ""
        @Volatile private var authenticated = false
        @Volatile private var closed = false
        private var reporter: Runnable? = null
        private var lastState: PlaybackState? = null
        private var lastPosition = -1L
        private var lastItems: List<*>? = null
        private var lastKey: String? = null
        private var lastShuffle: Boolean? = null
        private var lastRepeat: Int? = null
        private var lastSessionId: String? = null
        private var lastRevision: Long = -1L

        fun run() {
            try {
                socket.soTimeout = 0
                while (!closed) {
                    val message = RemoteProtocol.read(reader) ?: break
                    handle(message)
                }
            } catch (e: Exception) {
                Log.d(TAG, "connection ended: ${e.message}")
            } finally {
                close()
            }
        }

        private fun handle(message: JSONObject) {
            when (message.optString("t")) {
                RemoteProtocol.T_HELLO -> {
                    if (message.optInt("v", -1) != RemoteProtocol.PROTOCOL_VERSION) {
                        sendNow(RemoteProtocol.msg(RemoteProtocol.T_AUTH_FAILED))
                        close()
                        return
                    }
                    deviceId = message.optString("id")
                    deviceName = message.optString("name").ifBlank { "Phone" }
                    nonce = RemoteCrypto.randomHex(16)
                    val paired = deviceId.isNotBlank() && secretFor(deviceId) != null
                    sendNow(RemoteProtocol.msg(RemoteProtocol.T_CHALLENGE) {
                        put("nonce", nonce); put("paired", paired)
                        put("tvId", tvId); put("tvName", tvName); put("v", RemoteProtocol.PROTOCOL_VERSION)
                    })
                }
                RemoteProtocol.T_AUTH -> authenticate(message.optString("mac"))
                RemoteProtocol.T_PAIR_REQUEST -> startPairing()
                RemoteProtocol.T_PAIR_CONFIRM -> confirmPairing(message.optString("proof"))
                RemoteProtocol.T_BYE -> close()
                else -> if (authenticated) main.post {
                    if (authenticated && !closed && activeConnection === this) handleCommand(message)
                }
            }
        }

        private fun authenticate(mac: String) {
            val secret = secretFor(deviceId)
            val ok = secret != null && nonce.isNotEmpty() && runCatching {
                RemoteCrypto.constantTimeEquals(
                    RemoteCrypto.fromHex(mac),
                    RemoteCrypto.fromHex(RemoteCrypto.sessionMac(secret, nonce, deviceId))
                )
            }.getOrDefault(false)
            if (!ok) {
                sendNow(RemoteProtocol.msg(RemoteProtocol.T_AUTH_FAILED))
                close()
                return
            }
            authenticated = true
            val previous = activeConnection
            activeConnection = this
            if (previous !== this) previous?.close()
            sendNow(RemoteProtocol.msg(RemoteProtocol.T_READY))
            sendNow(volumeStateMessage())
            startReporting()
        }

        private fun startPairing() {
            if (deviceId.isBlank()) { close(); return }
            main.post {
                val existing = pairing
                if (existing != null && existing.expiresAt > System.currentTimeMillis()) {
                    sendNow(RemoteProtocol.msg(RemoteProtocol.T_PAIR_FAILED) { put("reason", "busy") })
                    return@post
                }
                val code = RemoteCrypto.randomCode(RemoteProtocol.PAIRING_CODE_DIGITS)
                val pairingNonce = RemoteCrypto.randomHex(16)
                pairing = PendingPairing(
                    code, pairingNonce, deviceId, deviceName,
                    System.currentTimeMillis() + RemoteProtocol.PAIRING_TIMEOUT_MS
                )
                showPairingCode(code, deviceName)
                sendNow(RemoteProtocol.msg(RemoteProtocol.T_PAIR_CHALLENGE) { put("nonce", pairingNonce) })
            }
        }

        private fun confirmPairing(proof: String) {
            main.post {
                val pending = pairing
                if (pending == null || pending.deviceId != deviceId ||
                    pending.expiresAt < System.currentTimeMillis()
                ) {
                    sendNow(RemoteProtocol.msg(RemoteProtocol.T_PAIR_FAILED) { put("reason", "expired") })
                    return@post
                }
                val expected = RemoteCrypto.pairingProof(pending.code, pending.nonce, pending.deviceId)
                val ok = proof.length == expected.length &&
                    RemoteCrypto.constantTimeEquals(proof.toByteArray(), expected.toByteArray())
                if (!ok) {
                    pending.attempts++
                    if (pending.attempts >= RemoteProtocol.MAX_PAIRING_ATTEMPTS) {
                        pairing = null
                        dismissPairing()
                    }
                    sendNow(RemoteProtocol.msg(RemoteProtocol.T_PAIR_FAILED) { put("reason", "wrong_code") })
                    return@post
                }
                val secret = RemoteCrypto.randomBytes(32)
                trust(pending.deviceId, pending.deviceName, secret)
                pairing = null
                dismissPairing()
                val masked = RemoteCrypto.xor(secret, RemoteCrypto.pairingMask(pending.code, pending.nonce))
                sendNow(RemoteProtocol.msg(RemoteProtocol.T_PAIR_OK) { put("secret", RemoteCrypto.toHex(masked)) })
                MessageManager.info(app.getString(R.string.tv_remote_paired, pending.deviceName))
            }
        }

        /** Pushes player state and progress to the phone while it is connected. */
        private fun startReporting() {
            val task = object : Runnable {
                override fun run() {
                    if (closed || activeConnection !== this@Connection) return
                    val ui = PlayerState.uiState.value
                    if (ui.playbackState != lastState) {
                        lastState = ui.playbackState
                        sendNow(RemoteProtocol.msg(RemoteProtocol.T_STATE) { put("s", ui.playbackState.name) })
                    }
                    if (ui.position != lastPosition) {
                        lastPosition = ui.position
                        sendNow(RemoteProtocol.msg(RemoteProtocol.T_PROGRESS) {
                            put("pos", ui.position); put("dur", ui.duration)
                        })
                    }
                    if (queueOwned) reportQueue()
                    main.postDelayed(this, 500L)
                }
            }
            reporter = task
            main.post(task)
        }

        /** Reports the state of the handed-off queue so the phone can mirror remote UI actions. */
        private fun reportQueue() {
            val session = PlaybackManager.session.value
            val ui = PlayerState.uiState.value
            if (session != null) {
                val queueChanged = session.sessionId != lastSessionId ||
                    session.queueRevision != lastRevision || session.items !== lastItems
                if (queueChanged) {
                    if (session.sessionId != lastSessionId) lastKey = null
                    lastItems = session.items
                    lastSessionId = session.sessionId
                    lastRevision = session.queueRevision
                    sendNow(RemoteProtocol.msg(RemoteProtocol.T_ORDER) {
                        put("sid", session.sessionId)
                        put("rev", session.queueRevision)
                        put("keys", org.json.JSONArray(session.items.map(QueueCodec::key)))
                    })
                }
                val key = session.items.getOrNull(session.currentIndex)?.let(QueueCodec::key)
                if (key != null && key != lastKey) {
                    lastKey = key
                    sendNow(RemoteProtocol.msg(RemoteProtocol.T_NOW) {
                        put("sid", session.sessionId); put("rev", session.queueRevision); put("key", key)
                    })
                }
                if (ui.shuffle != lastShuffle || ui.repeatMode != lastRepeat) {
                    lastShuffle = ui.shuffle
                    lastRepeat = ui.repeatMode
                    sendNow(RemoteProtocol.msg(RemoteProtocol.T_MODE) {
                        put("sid", session.sessionId); put("rev", session.queueRevision)
                        put("shuffle", ui.shuffle); put("repeat", ui.repeatMode)
                    })
                }
            } else if (queueOwned && lastSessionId != null && lastItems?.isEmpty() != true) {
                reportEmptyQueue(lastSessionId!!, lastRevision + 1L)
            }
        }

        fun reportEmptyQueue(sessionId: String, revision: Long) {
            lastSessionId = sessionId
            lastRevision = revision
            lastItems = emptyList<Any>()
            lastKey = null
            sendNow(RemoteProtocol.msg(RemoteProtocol.T_ORDER) {
                put("sid", sessionId)
                put("rev", revision)
                put("keys", org.json.JSONArray())
            })
        }

        fun sendNow(message: JSONObject) {
            if (closed) return
            try {
                sender.execute {
                    try { RemoteProtocol.send(writer, message) } catch (_: Exception) { close() }
                }
            } catch (_: Exception) { }
        }

        fun close() {
            if (closed) return
            closed = true
            reporter?.let { main.removeCallbacks(it) }
            runCatching { socket.close() }
            sender.shutdown()
            onControllerGone(this)
        }
    }
}
