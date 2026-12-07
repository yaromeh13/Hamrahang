package ir.hamrahang.app.remote

import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import ir.hamrahang.app.cast.CastBridge
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.remote.QueueCodec
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Minimal UPnP MediaServer (ContentDirectory) that exposes the phone's current playback queue
 * so a TV can list those items in its own DLNA browser. This is not a full library browser and
 * does not hand control of the queue to the TV; [DlnaLink] remains the controller for Play on.
 *
 * Runs only while a DLNA session is active. SSDP answers M-SEARCH for MediaServer / rootdevice;
 * Browse of the "queue" container returns one DIDL item per queue entry with a playable res URL.
 */
object DlnaMediaServer {
    private const val TAG = "DlnaMediaServer"
    private const val SSDP_PORT = 1900
    private const val SSDP_ADDR = "239.255.255.250"
    private const val SERVER_HEADER = "Android/Hamrahang UPnP/1.0 Hamrahang/1"

    /**
     * Master switch for the queue ContentDirectory MediaServer.
     *
     * Currently **false**: kept in tree for future work, but not started from [DlnaLink].
     * On tested TVs (TCL Android TV, Samsung), the advertised "Hamrahang Queue" server was not
     * visible in Source / Media Share while a DLNA Play-on session was active; leaving the TV
     * player UI to open that browser often drops the session, so the server stops with it.
     * A durable PC-style share needs a different lifecycle and more reliable SSDP/DMS behavior.
     * Set to true only when that discovery path is fixed. See docs/ANDROID_GLOBAL_POLICY.md §35.10
     * and docs/CAST_AND_REMOTE_PLAYBACK.md (DLNA ContentDirectory — needs help).
     */
    const val ENABLED: Boolean = false

    private lateinit var app: Context
    private var http: ServerSocket? = null
    private var ssdp: DatagramSocket? = null
    private var pool = Executors.newCachedThreadPool()
    private var multicastLock: WifiManager.MulticastLock? = null
    private var running = false
    private var localHost: String? = null
    private val udn = "uuid:" + UUID.nameUUIDFromBytes("hamrahang-dlna-ms".toByteArray())
    private val systemUpdateId = AtomicInteger(1)
    private var lastQueueFingerprint = ""

    fun init(context: Context) {
        app = context.applicationContext
    }

    @Synchronized
    fun start(hostHint: String?) {
        if (!ENABLED) {
            Log.i(TAG, "start skipped: ContentDirectory MediaServer disabled (ENABLED=false)")
            return
        }
        if (running) {
            localHost = hostHint ?: localHost
            bumpIfQueueChanged()
            return
        }
        localHost = hostHint
        val socket = try {
            ServerSocket(0)
        } catch (e: Exception) {
            Log.w(TAG, "http bind failed: ${e.message}")
            return
        }
        http = socket
        running = true
        if (pool.isShutdown) pool = Executors.newCachedThreadPool()
        Thread({
            while (running && !socket.isClosed) {
                try {
                    val client = socket.accept()
                    pool.execute { handleHttp(client) }
                } catch (e: Exception) {
                    if (running) Log.d(TAG, "accept: ${e.message}")
                }
            }
        }, "dlna-ms-http").apply { isDaemon = true }.start()

        val wifi = app.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        multicastLock = wifi?.createMulticastLock("hamrahang-dlna-ms")?.apply {
            setReferenceCounted(false)
            runCatching { acquire() }
        }
        try {
            val udp = DatagramSocket(null).apply {
                reuseAddress = true
                bind(InetSocketAddress(SSDP_PORT))
                soTimeout = 2_000
            }
            ssdp = udp
            Thread({ ssdpLoop(udp, socket.localPort) }, "dlna-ms-ssdp").apply { isDaemon = true }.start()
            notifyAlive(socket.localPort)
        } catch (e: Exception) {
            Log.w(TAG, "ssdp bind failed: ${e.message}")
        }
        bumpIfQueueChanged()
        Log.i(TAG, "MediaServer started on port ${socket.localPort}")
    }

    @Synchronized
    fun stop() {
        if (!running) return
        running = false
        val port = http?.localPort ?: 0
        if (port > 0) notifyBye(port)
        runCatching { http?.close() }
        http = null
        runCatching { ssdp?.close() }
        ssdp = null
        runCatching { multicastLock?.release() }
        multicastLock = null
        Log.i(TAG, "MediaServer stopped")
    }

    /** Call when the phone queue may have changed so TVs that poll SystemUpdateID refresh. */
    fun bumpIfQueueChanged() {
        if (!ENABLED || !running) return
        val keys = PlaybackManager.queueSnapshot().joinToString("|") { QueueCodec.key(it) }
        if (keys != lastQueueFingerprint) {
            lastQueueFingerprint = keys
            systemUpdateId.incrementAndGet()
        }
    }

    // ---- SSDP ----

    private fun ssdpLoop(udp: DatagramSocket, httpPort: Int) {
        val buf = ByteArray(2048)
        while (running && !udp.isClosed) {
            try {
                val packet = DatagramPacket(buf, buf.size)
                udp.receive(packet)
                val text = String(packet.data, 0, packet.length, Charsets.US_ASCII)
                if (!text.startsWith("M-SEARCH", ignoreCase = true)) continue
                val st = headerValue(text, "ST") ?: continue
                if (!stEquals(st, "ssdp:all") &&
                    !stEquals(st, "upnp:rootdevice") &&
                    !st.contains("MediaServer", ignoreCase = true) &&
                    !st.contains("ContentDirectory", ignoreCase = true)
                ) continue
                val response = ssdpResponse(httpPort, st)
                val bytes = response.toByteArray(Charsets.US_ASCII)
                udp.send(DatagramPacket(bytes, bytes.size, packet.address, packet.port))
            } catch (_: Exception) {
            }
        }
    }

    private fun stEquals(a: String, b: String) = a.trim().equals(b, ignoreCase = true)

    private fun ssdpResponse(httpPort: Int, st: String): String {
        val host = localHost ?: lanAddress() ?: "127.0.0.1"
        val location = "http://$host:$httpPort/device.xml"
        val usn = if (stEquals(st, "upnp:rootdevice") || stEquals(st, "ssdp:all")) {
            "$udn::upnp:rootdevice"
        } else if (st.contains("ContentDirectory", ignoreCase = true)) {
            "$udn::urn:schemas-upnp-org:service:ContentDirectory:1"
        } else {
            "$udn::urn:schemas-upnp-org:device:MediaServer:1"
        }
        val responseSt = when {
            stEquals(st, "ssdp:all") -> "upnp:rootdevice"
            else -> st.trim()
        }
        return "HTTP/1.1 200 OK\r\n" +
            "CACHE-CONTROL: max-age=1800\r\n" +
            "EXT:\r\n" +
            "LOCATION: $location\r\n" +
            "SERVER: $SERVER_HEADER\r\n" +
            "ST: $responseSt\r\n" +
            "USN: $usn\r\n\r\n"
    }

    private fun notifyAlive(httpPort: Int) {
        val host = localHost ?: lanAddress() ?: return
        val location = "http://$host:$httpPort/device.xml"
        val targets = listOf(
            "upnp:rootdevice" to "$udn::upnp:rootdevice",
            "urn:schemas-upnp-org:device:MediaServer:1" to "$udn::urn:schemas-upnp-org:device:MediaServer:1",
            "urn:schemas-upnp-org:service:ContentDirectory:1" to
                "$udn::urn:schemas-upnp-org:service:ContentDirectory:1"
        )
        for ((nt, usn) in targets) {
            val msg = "NOTIFY * HTTP/1.1\r\n" +
                "HOST: $SSDP_ADDR:$SSDP_PORT\r\n" +
                "CACHE-CONTROL: max-age=1800\r\n" +
                "LOCATION: $location\r\n" +
                "NT: $nt\r\n" +
                "NTS: ssdp:alive\r\n" +
                "SERVER: $SERVER_HEADER\r\n" +
                "USN: $usn\r\n\r\n"
            sendMulticast(msg)
        }
    }

    private fun notifyBye(httpPort: Int) {
        val targets = listOf(
            "upnp:rootdevice" to "$udn::upnp:rootdevice",
            "urn:schemas-upnp-org:device:MediaServer:1" to "$udn::urn:schemas-upnp-org:device:MediaServer:1"
        )
        for ((nt, usn) in targets) {
            val msg = "NOTIFY * HTTP/1.1\r\n" +
                "HOST: $SSDP_ADDR:$SSDP_PORT\r\n" +
                "NT: $nt\r\n" +
                "NTS: ssdp:byebye\r\n" +
                "USN: $usn\r\n\r\n"
            sendMulticast(msg)
        }
    }

    private fun sendMulticast(msg: String) {
        runCatching {
            DatagramSocket().use { s ->
                val data = msg.toByteArray(Charsets.US_ASCII)
                s.send(DatagramPacket(data, data.size, InetAddress.getByName(SSDP_ADDR), SSDP_PORT))
            }
        }
    }

    // ---- HTTP / SOAP ----

    private fun handleHttp(socket: Socket) {
        socket.use {
            try {
                socket.soTimeout = 15_000
                val input = socket.getInputStream().buffered()
                val request = readLine(input) ?: return
                val parts = request.split(' ')
                if (parts.size < 2) return
                val method = parts[0].uppercase()
                val path = parts[1].substringBefore('?')
                val headers = LinkedHashMap<String, String>()
                var contentLength = 0
                while (true) {
                    val line = readLine(input) ?: break
                    if (line.isEmpty()) break
                    val colon = line.indexOf(':')
                    if (colon > 0) {
                        val name = line.substring(0, colon).trim().lowercase()
                        val value = line.substring(colon + 1).trim()
                        headers[name] = value
                        if (name == "content-length") contentLength = value.toIntOrNull() ?: 0
                    }
                }
                val body = if (contentLength > 0) {
                    val buf = ByteArray(contentLength)
                    var off = 0
                    while (off < contentLength) {
                        val n = input.read(buf, off, contentLength - off)
                        if (n < 0) break
                        off += n
                    }
                    String(buf, 0, off, Charsets.UTF_8)
                } else ""
                val out = socket.getOutputStream()
                when {
                    method == "GET" && path == "/device.xml" ->
                        respondXml(out, deviceDescription(socket.localPort))
                    method == "GET" && path == "/cds.xml" ->
                        respondXml(out, cdsScpd())
                    method == "GET" && path == "/cms.xml" ->
                        respondXml(out, cmsScpd())
                    method == "POST" && path == "/cds/control" ->
                        handleCds(out, body)
                    method == "POST" && path == "/cms/control" ->
                        handleCms(out, body)
                    else -> respond(out, 404, "Not Found")
                }
            } catch (e: Exception) {
                Log.d(TAG, "http: ${e.message}")
            }
        }
    }

    private fun handleCds(out: java.io.OutputStream, body: String) {
        bumpIfQueueChanged()
        when {
            body.contains("Browse", ignoreCase = true) -> {
                val objectId = soapArg(body, "ObjectID") ?: "0"
                val flag = soapArg(body, "BrowseFlag") ?: "BrowseDirectChildren"
                val start = soapArg(body, "StartingIndex")?.toIntOrNull() ?: 0
                val count = soapArg(body, "RequestedCount")?.toIntOrNull() ?: 0
                val (didl, total, returned) = browse(objectId, flag, start, count)
                val result = xmlEscape(didl)
                val response =
                    """<?xml version="1.0" encoding="utf-8"?>""" +
                        """<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" s:encodingStyle="http://schemas.xmlsoap.org/soap/encoding/">""" +
                        """<s:Body><u:BrowseResponse xmlns:u="urn:schemas-upnp-org:service:ContentDirectory:1">""" +
                        """<Result>$result</Result>""" +
                        """<NumberReturned>$returned</NumberReturned>""" +
                        """<TotalMatches>$total</TotalMatches>""" +
                        """<UpdateID>${systemUpdateId.get()}</UpdateID>""" +
                        """</u:BrowseResponse></s:Body></s:Envelope>"""
                respondXml(out, response)
            }
            body.contains("GetSystemUpdateID", ignoreCase = true) -> {
                val response =
                    """<?xml version="1.0" encoding="utf-8"?>""" +
                        """<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" s:encodingStyle="http://schemas.xmlsoap.org/soap/encoding/">""" +
                        """<s:Body><u:GetSystemUpdateIDResponse xmlns:u="urn:schemas-upnp-org:service:ContentDirectory:1">""" +
                        """<Id>${systemUpdateId.get()}</Id>""" +
                        """</u:GetSystemUpdateIDResponse></s:Body></s:Envelope>"""
                respondXml(out, response)
            }
            body.contains("GetSearchCapabilities", ignoreCase = true) ->
                respondXml(
                    out,
                    soapOk(
                        "ContentDirectory", "GetSearchCapabilities",
                        "<SearchCaps></SearchCaps>"
                    )
                )
            body.contains("GetSortCapabilities", ignoreCase = true) ->
                respondXml(
                    out,
                    soapOk(
                        "ContentDirectory", "GetSortCapabilities",
                        "<SortCaps></SortCaps>"
                    )
                )
            else -> respond(out, 500, "Unsupported")
        }
    }

    private fun handleCms(out: java.io.OutputStream, body: String) {
        when {
            body.contains("GetProtocolInfo", ignoreCase = true) ->
                respondXml(
                    out,
                    soapOk(
                        "ConnectionManager", "GetProtocolInfo",
                        "<Source>http-get:*:*:*</Source><Sink></Sink>"
                    )
                )
            body.contains("GetCurrentConnectionIDs", ignoreCase = true) ->
                respondXml(
                    out,
                    soapOk(
                        "ConnectionManager", "GetCurrentConnectionIDs",
                        "<ConnectionIDs>0</ConnectionIDs>"
                    )
                )
            body.contains("GetCurrentConnectionInfo", ignoreCase = true) ->
                respondXml(
                    out,
                    soapOk(
                        "ConnectionManager", "GetCurrentConnectionInfo",
                        "<RcsID>-1</RcsID><AVTransportID>-1</AVTransportID>" +
                            "<ProtocolInfo></ProtocolInfo><PeerConnectionManager></PeerConnectionManager>" +
                            "<PeerConnectionID>-1</PeerConnectionID><Direction>Output</Direction>" +
                            "<Status>OK</Status>"
                    )
                )
            else -> respond(out, 500, "Unsupported")
        }
    }

    private fun soapOk(service: String, action: String, args: String): String =
        """<?xml version="1.0" encoding="utf-8"?>""" +
            """<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" s:encodingStyle="http://schemas.xmlsoap.org/soap/encoding/">""" +
            """<s:Body><u:${action}Response xmlns:u="urn:schemas-upnp-org:service:$service:1">$args</u:${action}Response></s:Body></s:Envelope>"""

    private fun browse(
        objectId: String, flag: String, start: Int, requested: Int
    ): Triple<String, Int, Int> {
        val meta = flag.equals("BrowseMetadata", ignoreCase = true)
        if (objectId == "0" || objectId.isEmpty()) {
            if (meta) {
                val didl = didlRootContainer(childCount = 1)
                return Triple(didl, 1, 1)
            }
            val didl = didlQueueContainer()
            return Triple(wrapDidl(didl), 1, 1)
        }
        if (objectId == "queue") {
            val items = PlaybackManager.queueSnapshot()
            if (meta) {
                val didl = didlQueueContainer(childCount = items.size)
                return Triple(didl, 1, 1)
            }
            val slice = if (requested <= 0) items.drop(start) else items.drop(start).take(requested)
            val rows = slice.mapIndexed { i, item ->
                didlQueueItem(item, start + i)
            }.joinToString("")
            return Triple(wrapDidl(rows), items.size, slice.size)
        }
        return Triple(wrapDidl(""), 0, 0)
    }

    private fun didlRootContainer(childCount: Int = 1): String = wrapDidl(
        """<container id="0" parentID="-1" restricted="1" childCount="$childCount">""" +
            """<dc:title>Hamrahang</dc:title>""" +
            """<upnp:class>object.container</upnp:class>""" +
            """</container>"""
    )

    private fun didlQueueContainer(childCount: Int = PlaybackManager.queueSnapshot().size): String =
        """<container id="queue" parentID="0" restricted="1" childCount="$childCount">""" +
            """<dc:title>Queue</dc:title>""" +
            """<upnp:class>object.container.storageFolder</upnp:class>""" +
            """</container>"""

    private fun didlQueueItem(item: ir.hamrahang.tv.playback.PlaybackItem, index: Int): String {
        val media = item.liveMedia
        val title = media?.title?.takeIf { it.isNotBlank() } ?: item.title
        val artist = media?.artist
        val isVideo = media?.type == MediaType.VIDEO
        val source = media?.sources?.firstOrNull { it.url.isNotBlank() }
        val rawUrl = source?.url?.trim().orEmpty()
        val url = when {
            rawUrl.startsWith("http", ignoreCase = true) -> rawUrl
            rawUrl.isNotEmpty() -> LocalMediaServer.urlFor(rawUrl, localHost)
            else -> null
        }
        val mime = if (source != null) {
            CastBridge.contentTypeFor(url ?: rawUrl, source.mime, isVideo)
        } else if (isVideo) "video/mp4" else "audio/mpeg"
        val upnpClass = if (isVideo) "object.item.videoItem" else "object.item.audioItem.musicTrack"
        val id = "queue/${QueueCodec.key(item)}"
        val art = media?.artwork?.let { LocalMediaServer.urlFor(it, localHost) ?: it.takeIf { u -> u.startsWith("http") } }
        val res = if (!url.isNullOrBlank()) {
            val protocol = "http-get:*:$mime:${DlnaProfile.features(mime)}"
            """<res protocolInfo="${xmlEscape(protocol)}">${xmlEscape(url)}</res>"""
        } else ""
        return """<item id="${xmlEscape(id)}" parentID="queue" restricted="1">""" +
            """<dc:title>${xmlEscape(title)}</dc:title>""" +
            (if (!artist.isNullOrBlank()) """<upnp:artist>${xmlEscape(artist)}</upnp:artist>""" else "") +
            (if (!art.isNullOrBlank()) """<upnp:albumArtURI>${xmlEscape(art)}</upnp:albumArtURI>""" else "") +
            """<upnp:class>$upnpClass</upnp:class>""" +
            res +
            """</item>"""
    }

    private fun wrapDidl(inner: String): String =
        """<DIDL-Lite xmlns="urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/" """ +
            """xmlns:dc="http://purl.org/dc/elements/1.1/" """ +
            """xmlns:upnp="urn:schemas-upnp-org:metadata-1-0/upnp/">""" +
            inner +
            """</DIDL-Lite>"""

    private fun deviceDescription(port: Int): String {
        val host = localHost ?: lanAddress() ?: "127.0.0.1"
        val base = "http://$host:$port"
        return """<?xml version="1.0" encoding="utf-8"?>""" +
            """<root xmlns="urn:schemas-upnp-org:device-1-0">""" +
            """<specVersion><major>1</major><minor>0</minor></specVersion>""" +
            """<device>""" +
            """<deviceType>urn:schemas-upnp-org:device:MediaServer:1</deviceType>""" +
            """<friendlyName>Hamrahang Queue</friendlyName>""" +
            """<manufacturer>Hamrahang</manufacturer>""" +
            """<modelName>Hamrahang</modelName>""" +
            """<UDN>$udn</UDN>""" +
            """<serviceList>""" +
            """<service>""" +
            """<serviceType>urn:schemas-upnp-org:service:ContentDirectory:1</serviceType>""" +
            """<serviceId>urn:upnp-org:serviceId:ContentDirectory</serviceId>""" +
            """<SCPDURL>/cds.xml</SCPDURL>""" +
            """<controlURL>/cds/control</controlURL>""" +
            """<eventSubURL>/cds/event</eventSubURL>""" +
            """</service>""" +
            """<service>""" +
            """<serviceType>urn:schemas-upnp-org:service:ConnectionManager:1</serviceType>""" +
            """<serviceId>urn:upnp-org:serviceId:ConnectionManager</serviceId>""" +
            """<SCPDURL>/cms.xml</SCPDURL>""" +
            """<controlURL>/cms/control</controlURL>""" +
            """<eventSubURL>/cms/event</eventSubURL>""" +
            """</service>""" +
            """</serviceList>""" +
            """</device></root>"""
    }

    private fun cdsScpd(): String = """<?xml version="1.0" encoding="utf-8"?>""" +
        """<scpd xmlns="urn:schemas-upnp-org:service-1-0"><specVersion><major>1</major><minor>0</minor></specVersion>""" +
        """<actionList>""" +
        """<action><name>Browse</name></action>""" +
        """<action><name>GetSystemUpdateID</name></action>""" +
        """<action><name>GetSearchCapabilities</name></action>""" +
        """<action><name>GetSortCapabilities</name></action>""" +
        """</actionList><serviceStateTable>""" +
        """<stateVariable sendEvents="yes"><name>SystemUpdateID</name><dataType>ui4</dataType></stateVariable>""" +
        """</serviceStateTable></scpd>"""

    private fun cmsScpd(): String = """<?xml version="1.0" encoding="utf-8"?>""" +
        """<scpd xmlns="urn:schemas-upnp-org:service-1-0"><specVersion><major>1</major><minor>0</minor></specVersion>""" +
        """<actionList>""" +
        """<action><name>GetProtocolInfo</name></action>""" +
        """<action><name>GetCurrentConnectionIDs</name></action>""" +
        """<action><name>GetCurrentConnectionInfo</name></action>""" +
        """</actionList><serviceStateTable></serviceStateTable></scpd>"""

    private fun respondXml(out: java.io.OutputStream, xml: String) {
        val bytes = xml.toByteArray(Charsets.UTF_8)
        out.write(
            ("HTTP/1.1 200 OK\r\nContent-Type: text/xml; charset=\"utf-8\"\r\n" +
                "Content-Length: ${bytes.size}\r\nConnection: close\r\n\r\n").toByteArray()
        )
        out.write(bytes)
        out.flush()
    }

    private fun respond(out: java.io.OutputStream, code: Int, text: String) {
        out.write("HTTP/1.1 $code $text\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
        out.flush()
    }

    private fun soapArg(body: String, name: String): String? =
        Regex("""<$name[^>]*>([^<]*)</$name>""", RegexOption.IGNORE_CASE)
            .find(body)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }

    private fun xmlEscape(text: String): String = text
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&apos;")

    private fun headerValue(text: String, name: String): String? =
        text.lineSequence().firstOrNull { it.startsWith("$name:", ignoreCase = true) }
            ?.substringAfter(':')?.trim()?.takeIf { it.isNotEmpty() }

    private fun readLine(input: java.io.InputStream): String? {
        val sb = StringBuilder()
        while (sb.length < 8192) {
            val b = input.read()
            if (b < 0) return if (sb.isEmpty()) null else sb.toString()
            if (b == '\n'.code) return sb.toString().trimEnd('\r')
            sb.append(b.toChar())
        }
        return null
    }

    private fun lanAddress(): String? = runCatching {
        NetworkInterface.getNetworkInterfaces().toList()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { it.inetAddresses.toList() }
            .filterIsInstance<java.net.Inet4Address>()
            .firstOrNull(InetAddress::isSiteLocalAddress)
            ?.hostAddress
    }.getOrNull()
}
