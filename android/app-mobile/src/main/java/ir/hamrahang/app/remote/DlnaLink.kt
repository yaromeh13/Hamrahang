package ir.hamrahang.app.remote

import android.os.Handler
import android.os.Looper
import android.util.Log
import ir.hamrahang.app.cast.CastBridge
import ir.hamrahang.app.cast.RemotePlaybackRouter
import ir.hamrahang.app.cast.RemoteTarget
import ir.hamrahang.tv.player.PlaybackState
import ir.hamrahang.tv.player.PlayerManager
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * Plays on a DLNA/UPnP MediaRenderer found by [DlnaDiscovery]. Items are sent one at a time
 * (no queue on the renderer): the phone keeps the queue, tells the TV which URL to play with
 * SetAVTransportURI/Play, and polls its transport state to follow progress and detect the end
 * of an item. Phone-local files are served by [LocalMediaServer]. There is no pairing or
 * authentication in DLNA, so any device on the network could control the same renderer.
 */
object DlnaLink : RemoteTarget {
    private const val TAG = "DlnaLink"
    private const val MAX_POLL_FAILURES = 6

    private val main = Handler(Looper.getMainLooper())
    private var executor: ScheduledExecutorService? = null

    @Volatile private var ready = false
    private var device: DlnaDevice? = null
    /** Phone address as seen from the renderer, used in URLs for phone-local files. */
    @Volatile private var localHost: String? = null

    private var lastPositionMs = 0L
    private var lastPlaying = false
    private var seenPlaying = false
    private var finishedHandled = false
    private var pendingSeekMs = 0L
    private var pollFailures = 0
    private var loadGeneration = 0

    override val isConnected: Boolean get() = ready

    /** Connects to [target]; [onDone] runs on the main thread with an error or null. */
    fun connect(target: DlnaDevice, onDone: (error: String?) -> Unit) {
        if (ready) endSessionSilently()
        Thread({
            val host = runCatching { localAddressFor(target.host) }.getOrNull()
            val reachable = host != null && runCatching {
                soap(target, "GetTransportInfo", "<InstanceID>0</InstanceID>")
            }.isSuccess
            main.post {
                if (!reachable) {
                    onDone("connect")
                    return@post
                }
                device = target
                localHost = host
                lastPositionMs = 0L
                lastPlaying = false
                seenPlaying = false
                finishedHandled = false
                pollFailures = 0
                executor?.shutdownNow()
                val scheduler = Executors.newSingleThreadScheduledExecutor()
                executor = scheduler
                ready = true
                scheduler.scheduleWithFixedDelay({ poll() }, 1_000, 1_000, TimeUnit.MILLISECONDS)
                onDone(null)
                RemotePlaybackRouter.activate(this, target.name)
                PlayerManager.onRemoteSessionStarted()
            }
        }, "dlna-connect").apply { isDaemon = true }.start()
    }

    // ---- RemotePlayback ----

    override fun load(
        url: String, mime: String?, title: String, artist: String?, artworkUrl: String?,
        isVideo: Boolean, startMs: Long, autoPlay: Boolean
    ) {
        val target = device ?: return
        val generation = ++loadGeneration
        seenPlaying = false
        finishedHandled = false
        lastPlaying = autoPlay
        pendingSeekMs = if (autoPlay) startMs else 0L
        val contentType = CastBridge.contentTypeFor(url, mime, isVideo)
        val metadata = didl(url, contentType, title, artist, artworkUrl, isVideo)
        run {
            try {
                // Some renderers refuse a new URI while playing.
                runCatching { soap(target, "Stop", "<InstanceID>0</InstanceID>") }
                soap(
                    target, "SetAVTransportURI",
                    "<InstanceID>0</InstanceID><CurrentURI>${xml(url)}</CurrentURI>" +
                        "<CurrentURIMetaData>${xml(metadata)}</CurrentURIMetaData>"
                )
                if (generation != loadGeneration) return@run
                if (autoPlay) soap(target, "Play", "<InstanceID>0</InstanceID><Speed>1</Speed>")
            } catch (e: Exception) {
                Log.w(TAG, "load failed: ${e.message}")
                if (generation == loadGeneration) main.post { PlayerManager.onRemoteError() }
            }
        }
    }

    override fun resolveUrl(url: String): String? = LocalMediaServer.urlFor(url, localHost)

    override fun play() = run { soapQuiet("Play", "<InstanceID>0</InstanceID><Speed>1</Speed>") }
    override fun pause() = run { soapQuiet("Pause", "<InstanceID>0</InstanceID>") }
    override fun seekTo(positionMs: Long) = run {
        soapQuiet(
            "Seek",
            "<InstanceID>0</InstanceID><Unit>REL_TIME</Unit><Target>${formatTime(positionMs)}</Target>"
        )
    }
    override fun stop() = run { soapQuiet("Stop", "<InstanceID>0</InstanceID>") }

    override fun disconnect() {
        if (!ready) return
        run { soapQuiet("Stop", "<InstanceID>0</InstanceID>") }
        // Resume on the phone from the renderer's last position.
        main.postDelayed({ onLinkEnded() }, 300)
    }

    override fun endSessionSilently() {
        if (!ready) return
        // Another target takes over: stop the renderer, but do not resume locally.
        run { soapQuiet("Stop", "<InstanceID>0</InstanceID>") }
        ready = false
        loadGeneration++
        val scheduler = executor
        executor = null
        scheduler?.schedule({ scheduler.shutdown() }, 1, TimeUnit.SECONDS)
    }

    // ---- State polling ----

    private fun poll() {
        val target = device ?: return
        if (!ready) return
        try {
            val info = soap(target, "GetTransportInfo", "<InstanceID>0</InstanceID>")
            val state = tag(info, "CurrentTransportState")
            val position = soap(target, "GetPositionInfo", "<InstanceID>0</InstanceID>")
            val positionMs = parseTime(tag(position, "RelTime"))
            val durationMs = parseTime(tag(position, "TrackDuration"))
            pollFailures = 0
            main.post { applyState(state, positionMs, durationMs) }
        } catch (e: Exception) {
            if (++pollFailures >= MAX_POLL_FAILURES) {
                Log.w(TAG, "renderer unreachable: ${e.message}")
                main.post { onLinkEnded() }
            }
        }
    }

    private fun applyState(state: String?, positionMs: Long, durationMs: Long) {
        if (!ready) return
        when (state) {
            "PLAYING" -> {
                seenPlaying = true
                lastPlaying = true
                PlayerManager.onRemoteState(PlaybackState.PLAYING)
                if (pendingSeekMs > 0L) {
                    val target = pendingSeekMs
                    pendingSeekMs = 0L
                    seekTo(target)
                }
            }
            "PAUSED_PLAYBACK" -> {
                seenPlaying = true
                lastPlaying = false
                PlayerManager.onRemoteState(PlaybackState.PAUSED)
            }
            "TRANSITIONING" -> PlayerManager.onRemoteState(PlaybackState.LOADING)
            "STOPPED", "NO_MEDIA_PRESENT" -> if (seenPlaying && !finishedHandled) {
                finishedHandled = true
                PlayerManager.onRemoteFinished()
            }
        }
        if (state == "PLAYING" || state == "PAUSED_PLAYBACK") {
            lastPositionMs = positionMs
            PlayerManager.onRemoteProgress(positionMs, durationMs)
        }
    }

    private fun onLinkEnded() {
        if (!ready) return
        ready = false
        loadGeneration++
        executor?.shutdownNow()
        executor = null
        val wasActive = RemotePlaybackRouter.isActive(this)
        if (wasActive) PlayerManager.onRemoteSessionEnded(lastPositionMs, lastPlaying)
        RemotePlaybackRouter.deactivate(this)
    }

    // ---- SOAP / XML helpers ----

    /** Runs [block] on the single control thread so commands stay in order. */
    private fun run(block: () -> Unit) {
        try { executor?.execute { runCatching(block) } } catch (_: Exception) { }
    }

    private fun soapQuiet(action: String, arguments: String) {
        val target = device ?: return
        try { soap(target, action, arguments) } catch (e: Exception) { Log.d(TAG, "$action failed: ${e.message}") }
    }

    private fun soap(target: DlnaDevice, action: String, arguments: String): String {
        val body = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
            "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
            "s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>" +
            "<u:$action xmlns:u=\"${target.serviceType}\">$arguments</u:$action></s:Body></s:Envelope>"
        val response = LanHttp.post(
            target.controlUrl,
            mapOf(
                "Content-Type" to "text/xml; charset=\"utf-8\"",
                "SOAPACTION" to "\"${target.serviceType}#$action\""
            ),
            body.toByteArray(Charsets.UTF_8)
        )
        if (response.code !in 200..299) throw java.io.IOException("$action HTTP ${response.code}")
        return response.text
    }

    private fun tag(xml: String, name: String): String? =
        Regex("<$name>([^<]*)</$name>").find(xml)?.groupValues?.get(1)?.trim()

    private fun xml(text: String): String = text
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&apos;")

    private fun didl(
        url: String, contentType: String, title: String, artist: String?, art: String?, isVideo: Boolean
    ): String {
        val upnpClass = if (isVideo) "object.item.videoItem" else "object.item.audioItem.musicTrack"
        // DLNA flags: byte seek + time seek, streaming transfer; older TVs expect them.
        val protocol = "http-get:*:$contentType:DLNA.ORG_OP=01;DLNA.ORG_CI=0;" +
            "DLNA.ORG_FLAGS=01700000000000000000000000000000"
        return "<DIDL-Lite xmlns=\"urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/\" " +
            "xmlns:dc=\"http://purl.org/dc/elements/1.1/\" " +
            "xmlns:upnp=\"urn:schemas-upnp-org:metadata-1-0/upnp/\">" +
            "<item id=\"0\" parentID=\"-1\" restricted=\"1\">" +
            "<dc:title>${xml(title)}</dc:title>" +
            (if (!artist.isNullOrBlank()) "<upnp:artist>${xml(artist)}</upnp:artist>" else "") +
            (if (!art.isNullOrBlank()) "<upnp:albumArtURI>${xml(art)}</upnp:albumArtURI>" else "") +
            "<upnp:class>$upnpClass</upnp:class>" +
            "<res protocolInfo=\"${xml(protocol)}\">${xml(url)}</res>" +
            "</item></DIDL-Lite>"
    }

    private fun formatTime(ms: Long): String {
        val total = (ms.coerceAtLeast(0L)) / 1000
        return "%d:%02d:%02d".format(total / 3600, (total % 3600) / 60, total % 60)
    }

    /** Parses "H:MM:SS" or "H:MM:SS.mmm"; unknown values ("NOT_IMPLEMENTED") give 0. */
    private fun parseTime(text: String?): Long {
        if (text.isNullOrBlank()) return 0L
        val parts = text.substringBefore('.').split(':')
        if (parts.size != 3) return 0L
        val h = parts[0].toLongOrNull() ?: return 0L
        val m = parts[1].toLongOrNull() ?: return 0L
        val s = parts[2].toLongOrNull() ?: return 0L
        return (h * 3600 + m * 60 + s) * 1000
    }

    /** The phone's address on the network that reaches [host]. */
    private fun localAddressFor(host: String): String? =
        DatagramSocket().use { socket ->
            socket.connect(InetAddress.getByName(host), 9)
            socket.localAddress?.hostAddress?.takeIf { it != "0.0.0.0" }
        }
}
