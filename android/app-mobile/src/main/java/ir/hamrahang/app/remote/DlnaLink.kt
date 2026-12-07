package ir.hamrahang.app.remote

import android.os.Handler
import android.os.Looper
import android.util.Log
import ir.hamrahang.app.cast.CastBridge
import ir.hamrahang.app.cast.RemotePlaybackRouter
import ir.hamrahang.app.cast.RemoteTarget
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.player.PlaybackState
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.remote.QueueCodec
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * Plays on a DLNA/UPnP MediaRenderer found by [DlnaDiscovery]. The phone keeps the queue and tells
 * the TV which URL to play with SetAVTransportURI/Play. It polls the renderer's transport state
 * every second to follow progress and detect the end of an item, and, when it can, preloads the
 * next queue item with SetNextAVTransportURI so the TV continues without a gap, its own Next
 * button works, and the phone's queue follows when the TV switches items. Volume uses
 * RenderingControl when the TV has it. Phone-local files are served by [LocalMediaServer].
 * DLNA has no pairing or authentication: any device on the network could control the same TV.
 *
 * Seek is verified after the first request: if the renderer ignores Seek (position does not move),
 * further seeks are disabled for the session ([supportsSeek] becomes false).
 */
object DlnaLink : RemoteTarget {
    private const val TAG = "DlnaLink"
    private const val MAX_POLL_FAILURES = 6
    /** How close to the reported duration counts as "near the end" for end-of-item detection. */
    private const val NEAR_END_MS = 8_000L
    /** After a Seek, how far the reported position may stay from the target before Seek is treated as unsupported. */
    private const val SEEK_TOLERANCE_MS = 4_000L
    /** Polls to wait for the position to move after a Seek before deciding the renderer ignores it. */
    private const val SEEK_VERIFY_POLLS = 2

    private class Preload(val key: String, val url: String)

    private val main = Handler(Looper.getMainLooper())
    private var executor: ScheduledExecutorService? = null

    @Volatile private var ready = false
    @Volatile private var device: DlnaDevice? = null
    /** Phone address as seen from the renderer, used in URLs for phone-local files. */
    @Volatile private var localHost: String? = null

    private var lastPositionMs = 0L
    private var lastDurationMs = 0L
    private var lastPlaying = false
    private var seenPlaying = false
    private var finishedHandled = false
    private var pendingSeekMs = 0L
    private var pollFailures = 0
    private var pollTick = 0
    private var loadGeneration = 0

    /** URL the renderer is playing now (as we sent it). */
    @Volatile private var playingUrl: String? = null
    /** Next item already given to the renderer, if any. */
    @Volatile private var preloaded: Preload? = null
    /** Set when the renderer itself moved to the preloaded item; the following load() is skipped. */
    @Volatile private var adoptedUrl: String? = null
    @Volatile private var nextSupported = true

    /**
     * Recent (key, url) pairs played in this session, oldest first. Used to detect when the
     * renderer moves backward (TV Previous / previous TrackURI) so the phone queue can follow.
     */
    private val urlHistory = ArrayDeque<Pair<String, String>>()

    /** True until a Seek is observed to have no effect on the renderer. */
    @Volatile var supportsSeek: Boolean = true
        private set

    /** Target position of the last Seek still being verified, or -1 when none. */
    private var seekVerifyTargetMs = -1L
    private var seekVerifyRemaining = 0
    private var seekVerifyBaselineMs = 0L

    /** Last known volume (0-100), or null when unknown or unsupported. */
    @Volatile var volume: Int? = null
        private set
    @Volatile private var pendingVolume = -1

    /** Last known mute state, or null when unknown / unsupported. */
    @Volatile var muted: Boolean? = null
        private set

    val supportsVolume: Boolean get() = device?.renderingUrl != null
    /** True when the renderer answered GetMute during connect. */
    @Volatile var supportsMute: Boolean = false
        private set

    override val isConnected: Boolean get() = ready

    /** Connects to [target]; [onDone] runs on the main thread with an error or null. */
    fun connect(target: DlnaDevice, onDone: (error: String?) -> Unit) {
        if (ready) endSessionSilently()
        Thread({
            val host = runCatching { localAddressFor(target.host) }.getOrNull()
            val reachable = host != null && runCatching {
                soap(target, "GetTransportInfo", "<InstanceID>0</InstanceID>")
            }.isSuccess
            val initialVolume = if (reachable) readVolume(target) else null
            val initialMute = if (reachable) readMute(target) else null
            main.post {
                if (!reachable) {
                    onDone("connect")
                    return@post
                }
                device = target
                localHost = host
                lastPositionMs = 0L
                lastDurationMs = 0L
                lastPlaying = false
                seenPlaying = false
                finishedHandled = false
                pollFailures = 0
                pollTick = 0
                playingUrl = null
                preloaded = null
                adoptedUrl = null
                nextSupported = true
                supportsSeek = true
                seekVerifyTargetMs = -1L
                seekVerifyRemaining = 0
                volume = initialVolume
                pendingVolume = -1
                muted = initialMute
                supportsMute = initialMute != null
                urlHistory.clear()
                executor?.shutdownNow()
                val scheduler = Executors.newSingleThreadScheduledExecutor()
                executor = scheduler
                ready = true
                scheduler.scheduleWithFixedDelay({ poll() }, 1_000, 1_000, TimeUnit.MILLISECONDS)
                onDone(null)
                RemotePlaybackRouter.activate(this, target.name)
                PlayerManager.onRemoteSessionStarted()
                DlnaMediaServer.start(host)
            }
        }, "dlna-connect").apply { isDaemon = true }.start()
    }

    // ---- RemotePlayback ----

    override fun load(
        url: String, mime: String?, title: String, artist: String?, artworkUrl: String?,
        isVideo: Boolean, startMs: Long, autoPlay: Boolean
    ) {
        val target = device ?: return
        if (adoptedUrl == url) {
            // The TV already moved to this item by itself (preloaded next): do not restart it.
            adoptedUrl = null
            playingUrl = url
            return
        }
        val generation = ++loadGeneration
        seenPlaying = false
        finishedHandled = false
        lastPlaying = autoPlay
        pendingSeekMs = if (autoPlay) startMs else 0L
        playingUrl = url
        preloaded = null
        seekVerifyTargetMs = -1L
        seekVerifyRemaining = 0
        recordHistoryUrl(url)
        DlnaMediaServer.bumpIfQueueChanged()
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
                main.post { if (generation == loadGeneration) preloadNext() }
            } catch (e: Exception) {
                Log.w(TAG, "load failed: ${e.message}")
                if (generation == loadGeneration) main.post { PlayerManager.onRemoteError() }
            }
        }
    }

    override fun resolveUrl(url: String): String? = LocalMediaServer.urlFor(url, localHost)

    override fun play() = run {
        finishedHandled = false
        soapQuiet("Play", "<InstanceID>0</InstanceID><Speed>1</Speed>")
    }
    override fun pause() = run { soapQuiet("Pause", "<InstanceID>0</InstanceID>") }

    override fun seekTo(positionMs: Long) {
        if (!supportsSeek) {
            Log.d(TAG, "Seek skipped: renderer does not support Seek")
            return
        }
        val targetMs = positionMs.coerceAtLeast(0L)
        run {
            try {
                soap(
                    device ?: return@run, "Seek",
                    "<InstanceID>0</InstanceID><Unit>REL_TIME</Unit><Target>${formatTime(targetMs)}</Target>"
                )
                // Verify on the next polls that the position actually moved toward the target.
                seekVerifyBaselineMs = lastPositionMs
                seekVerifyTargetMs = targetMs
                seekVerifyRemaining = SEEK_VERIFY_POLLS
            } catch (e: Exception) {
                Log.d(TAG, "Seek failed: ${e.message}")
                // A hard failure (HTTP error) is enough to stop trying for this session.
                supportsSeek = false
                seekVerifyTargetMs = -1L
                seekVerifyRemaining = 0
            }
        }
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
        urlHistory.clear()
        DlnaMediaServer.stop()
        val scheduler = executor
        executor = null
        scheduler?.schedule({ scheduler.shutdown() }, 1, TimeUnit.SECONDS)
    }

    // ---- Volume (RenderingControl) ----

    /** Sets the TV volume (0-100). Rapid calls are coalesced; only the newest value is sent. */
    fun setVolume(percent: Int) {
        val target = device ?: return
        val url = target.renderingUrl ?: return
        val type = target.renderingType ?: return
        val value = percent.coerceIn(0, 100)
        volume = value
        pendingVolume = value
        run {
            val latest = pendingVolume
            if (latest < 0) return@run
            pendingVolume = -1
            try {
                soapAt(
                    url, type, "SetVolume",
                    "<InstanceID>0</InstanceID><Channel>Master</Channel><DesiredVolume>$latest</DesiredVolume>"
                )
            } catch (e: Exception) {
                Log.d(TAG, "SetVolume failed: ${e.message}")
            }
        }
    }

    private fun readVolume(target: DlnaDevice): Int? {
        val url = target.renderingUrl ?: return null
        val type = target.renderingType ?: return null
        return runCatching {
            val response = soapAt(url, type, "GetVolume", "<InstanceID>0</InstanceID><Channel>Master</Channel>")
            tag(response, "CurrentVolume")?.toIntOrNull()?.coerceIn(0, 100)
        }.getOrNull()
    }

    /**
     * Mutes or unmutes the TV when RenderingControl supports GetMute/SetMute.
     * Rapid calls are ordered on the control thread; [muted] is updated optimistically.
     */
    fun setMuted(mute: Boolean) {
        val target = device ?: return
        val url = target.renderingUrl ?: return
        val type = target.renderingType ?: return
        if (!supportsMute) return
        muted = mute
        run {
            try {
                soapAt(
                    url, type, "SetMute",
                    "<InstanceID>0</InstanceID><Channel>Master</Channel><DesiredMute>${if (mute) 1 else 0}</DesiredMute>"
                )
            } catch (e: Exception) {
                Log.d(TAG, "SetMute failed: ${e.message}")
                // Leave supportsMute true; some devices reject only certain transitions.
            }
        }
    }

    private fun readMute(target: DlnaDevice): Boolean? {
        val url = target.renderingUrl ?: return null
        val type = target.renderingType ?: return null
        return runCatching {
            val response = soapAt(url, type, "GetMute", "<InstanceID>0</InstanceID><Channel>Master</Channel>")
            when (tag(response, "CurrentMute")?.trim()) {
                "1", "true", "True" -> true
                "0", "false", "False" -> false
                else -> null
            }
        }.getOrNull()
    }

    // ---- Next item preloading ----

    /** Gives the TV the next queue item so it can continue by itself. Runs on the main thread. */
    private fun preloadNext() {
        val target = device ?: return
        if (!ready || !nextSupported) return
        val candidate = nextCandidate()
        val current = preloaded
        if (candidate?.key == current?.key) return
        if (candidate == null && current == null) return
        preloaded = candidate?.let { Preload(it.key, it.url) }
        run {
            try {
                soap(
                    target, "SetNextAVTransportURI",
                    "<InstanceID>0</InstanceID><NextURI>${xml(candidate?.url.orEmpty())}</NextURI>" +
                        "<NextURIMetaData>${xml(candidate?.metadata.orEmpty())}</NextURIMetaData>"
                )
            } catch (e: Exception) {
                // The TV does not support gapless/next: fall back to sending each item at its end.
                Log.d(TAG, "SetNextAVTransportURI not accepted: ${e.message}")
                nextSupported = false
                preloaded = null
            }
        }
    }

    private class Candidate(val key: String, val url: String, val metadata: String)

    /**
     * The next item, only when its stream is known without asking the server (phone-local files
     * and other ready-made streams). Online items are sent normally when the current one ends.
     */
    private fun nextCandidate(): Candidate? {
        val item = PlaybackManager.peekNextItem() ?: return null
        val media = item.liveMedia ?: return null
        if (item.contentType == ContentType.LIVE) return null
        val source = media.sources.firstOrNull { it.url.isNotBlank() } ?: return null
        val url = resolveUrl(source.url.trim()) ?: return null
        val isVideo = media.type == MediaType.VIDEO
        val art = media.artwork?.let { resolveUrl(it) }
        val mime = CastBridge.contentTypeFor(url, source.mime, isVideo)
        return Candidate(
            QueueCodec.key(item), url,
            didl(url, mime, media.title.orEmpty().ifBlank { item.title }, media.artist, art, isVideo)
        )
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
            val trackUri = tag(position, "TrackURI")?.replace("&amp;", "&")
            pollFailures = 0
            main.post { applyState(state, positionMs, durationMs, trackUri) }
        } catch (e: Exception) {
            if (++pollFailures >= MAX_POLL_FAILURES) {
                Log.w(TAG, "renderer unreachable: ${e.message}")
                main.post { onLinkEnded() }
            }
        }
    }

    private fun applyState(state: String?, positionMs: Long, durationMs: Long, trackUri: String?) {
        if (!ready) return

        // The TV moved to the preloaded item on its own (end of item, or its Next button).
        val next = preloaded
        if (next != null && trackUri != null && trackUri == next.url && trackUri != playingUrl) {
            playingUrl = next.url
            preloaded = null
            adoptedUrl = next.url
            main.postDelayed({ if (adoptedUrl == next.url) adoptedUrl = null }, 3_000)
            finishedHandled = false
            lastPositionMs = 0L
            lastDurationMs = 0L
            seekVerifyTargetMs = -1L
            seekVerifyRemaining = 0
            recordHistoryUrl(next.url, next.key)
            PlaybackManager.syncRemoteIndex(next.key)
            DlnaMediaServer.bumpIfQueueChanged()
            preloadNext()
        } else if (!trackUri.isNullOrBlank() && trackUri != playingUrl) {
            // TV Previous (or any jump to an earlier queue URL): follow the phone queue backward.
            val previousKey = keyForHistoryUrl(trackUri)
            if (previousKey != null) {
                playingUrl = trackUri
                preloaded = null
                finishedHandled = false
                lastPositionMs = 0L
                lastDurationMs = 0L
                seekVerifyTargetMs = -1L
                seekVerifyRemaining = 0
                PlaybackManager.syncRemoteIndex(previousKey)
                DlnaMediaServer.bumpIfQueueChanged()
                preloadNext()
            }
        }

        // Verify that a recent Seek actually moved the playhead.
        if (seekVerifyRemaining > 0 && seekVerifyTargetMs >= 0L &&
            (state == "PLAYING" || state == "PAUSED_PLAYBACK")
        ) {
            val movedTowardTarget =
                kotlin.math.abs(positionMs - seekVerifyTargetMs) <= SEEK_TOLERANCE_MS ||
                    (seekVerifyTargetMs > seekVerifyBaselineMs && positionMs > seekVerifyBaselineMs + SEEK_TOLERANCE_MS / 2) ||
                    (seekVerifyTargetMs < seekVerifyBaselineMs && positionMs < seekVerifyBaselineMs - SEEK_TOLERANCE_MS / 2)
            if (movedTowardTarget) {
                seekVerifyTargetMs = -1L
                seekVerifyRemaining = 0
            } else {
                seekVerifyRemaining--
                if (seekVerifyRemaining <= 0) {
                    Log.d(TAG, "Seek had no effect on renderer; disabling Seek for this session")
                    supportsSeek = false
                    seekVerifyTargetMs = -1L
                }
            }
        }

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
                val nearEnd = isNearEnd(lastPositionMs, lastDurationMs)
                val emptyTrack = trackUri.isNullOrBlank()
                // Unknown duration but we had already been progressing: treat STOPPED as finished.
                val unknownDurationAfterProgress =
                    lastDurationMs <= 0L && lastPositionMs > 1_500L
                if (nearEnd || emptyTrack || unknownDurationAfterProgress) {
                    PlayerManager.onRemoteFinished()
                } else {
                    // Stopped from the TV in the middle of an item: show it as paused, do not skip.
                    lastPlaying = false
                    PlayerManager.onRemoteState(PlaybackState.PAUSED)
                }
            }
        }
        if (state == "PLAYING" || state == "PAUSED_PLAYBACK") {
            lastPositionMs = positionMs
            if (durationMs > 0L) lastDurationMs = durationMs
            PlayerManager.onRemoteProgress(positionMs, lastDurationMs)
        }
        // The queue can change (reorder, shuffle, edits): keep the preloaded item up to date.
        if (++pollTick % 5 == 0) {
            preloadNext()
            DlnaMediaServer.bumpIfQueueChanged()
        }
    }

    /** True when [positionMs] is close enough to [durationMs]. */
    private fun isNearEnd(positionMs: Long, durationMs: Long): Boolean {
        if (durationMs <= 0L) return false
        return positionMs >= durationMs - NEAR_END_MS
    }

    private fun onLinkEnded() {
        if (!ready) return
        ready = false
        loadGeneration++
        executor?.shutdownNow()
        executor = null
        urlHistory.clear()
        DlnaMediaServer.stop()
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

    private fun soap(target: DlnaDevice, action: String, arguments: String): String =
        soapAt(target.controlUrl, target.serviceType, action, arguments)

    private fun soapAt(controlUrl: String, serviceType: String, action: String, arguments: String): String {
        val body = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
            "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
            "s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body>" +
            "<u:$action xmlns:u=\"$serviceType\">$arguments</u:$action></s:Body></s:Envelope>"
        val response = LanHttp.post(
            controlUrl,
            mapOf(
                "Content-Type" to "text/xml; charset=\"utf-8\"",
                "SOAPACTION" to "\"$serviceType#$action\""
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
        val protocol = "http-get:*:$contentType:${DlnaProfile.features(contentType)}"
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

    private fun recordHistoryUrl(url: String, key: String? = null) {
        val itemKey = key
            ?: PlaybackManager.queueCurrentKey()
            ?: return
        // Drop trailing duplicates of the same URL.
        if (urlHistory.lastOrNull()?.second == url) return
        urlHistory.addLast(itemKey to url)
        while (urlHistory.size > 40) urlHistory.removeFirst()
    }

    /** Key for [url] if it was played earlier in this session and is not the current URL. */
    private fun keyForHistoryUrl(url: String): String? {
        if (url == playingUrl) return null
        // Prefer the most recent earlier match (TV stepped back one item).
        val match = urlHistory.toList().asReversed().firstOrNull { it.second == url } ?: return null
        return match.first
    }

    /** The phone's address on the network that reaches [host]. */
    private fun localAddressFor(host: String): String? =
        DatagramSocket().use { socket ->
            socket.connect(InetAddress.getByName(host), 9)
            socket.localAddress?.hostAddress?.takeIf { it != "0.0.0.0" }
        }
}
