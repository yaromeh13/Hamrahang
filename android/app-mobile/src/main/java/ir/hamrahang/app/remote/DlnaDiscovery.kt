package ir.hamrahang.app.remote

import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.w3c.dom.Element
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.net.URL
import javax.xml.parsers.DocumentBuilderFactory

/** A DLNA/UPnP MediaRenderer (typically a non-Android smart TV) with an AVTransport service. */
data class DlnaDevice(
    val udn: String,
    val name: String,
    val host: String,
    /** Absolute AVTransport control URL. */
    val controlUrl: String,
    /** Exact AVTransport service type announced by the device (version 1 or 2). */
    val serviceType: String,
    /** RenderingControl (volume) control URL and service type, when the device has one. */
    val renderingUrl: String? = null,
    val renderingType: String? = null
)

/**
 * Finds DLNA renderers with SSDP (UDP multicast M-SEARCH) and reads their device description.
 * Reference-counted start/stop like [TvDiscovery]; nothing runs while the picker is closed.
 */
object DlnaDiscovery {
    private const val TAG = "DlnaDiscovery"
    private const val SSDP_ADDRESS = "239.255.255.250"
    private const val SSDP_PORT = 1900
    private const val SEARCH_TARGET = "urn:schemas-upnp-org:device:MediaRenderer:1"
    private const val AV_TRANSPORT = "urn:schemas-upnp-org:service:AVTransport"
    private const val RENDERING_CONTROL = "urn:schemas-upnp-org:service:RenderingControl"

    private val _devices = MutableStateFlow<List<DlnaDevice>>(emptyList())
    val devices: StateFlow<List<DlnaDevice>> = _devices.asStateFlow()

    private var users = 0
    private var thread: Thread? = null
    private var multicastLock: WifiManager.MulticastLock? = null
    private val known = linkedMapOf<String, DlnaDevice>()
    private val triedLocations = HashSet<String>()

    @Synchronized
    fun start(context: Context) {
        users++
        if (thread != null) return
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        multicastLock = wifi?.createMulticastLock("hamrahang-dlna")?.apply {
            setReferenceCounted(false)
            runCatching { acquire() }
        }
        val worker = Thread({ loop() }, "dlna-discovery").apply { isDaemon = true }
        thread = worker
        worker.start()
    }

    @Synchronized
    fun stop() {
        if (users > 0) users--
        if (users > 0) return
        thread?.interrupt()
        thread = null
        runCatching { multicastLock?.release() }
        multicastLock = null
        known.clear()
        triedLocations.clear()
        _devices.value = emptyList()
    }

    private fun loop() {
        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket().apply { soTimeout = 1_000 }
            val request = (
                "M-SEARCH * HTTP/1.1\r\n" +
                    "HOST: $SSDP_ADDRESS:$SSDP_PORT\r\n" +
                    "MAN: \"ssdp:discover\"\r\n" +
                    "MX: 2\r\n" +
                    "ST: $SEARCH_TARGET\r\n\r\n"
                ).toByteArray(Charsets.US_ASCII)
            val group = InetAddress.getByName(SSDP_ADDRESS)
            val buffer = ByteArray(2048)
            while (!Thread.currentThread().isInterrupted) {
                // Devices answer unreliably, so ask a few times while the list is open.
                runCatching { socket.send(DatagramPacket(request, request.size, group, SSDP_PORT)) }
                val until = System.currentTimeMillis() + 3_500
                while (System.currentTimeMillis() < until && !Thread.currentThread().isInterrupted) {
                    try {
                        val packet = DatagramPacket(buffer, buffer.size)
                        socket.receive(packet)
                        val location = headerValue(String(packet.data, 0, packet.length, Charsets.US_ASCII), "LOCATION")
                            ?: continue
                        describe(location)
                    } catch (_: SocketTimeoutException) {
                    }
                }
            }
        } catch (e: Exception) {
            if (e !is InterruptedException) Log.w(TAG, "discovery ended: ${e.message}")
        } finally {
            runCatching { socket?.close() }
        }
    }

    private fun headerValue(text: String, name: String): String? =
        text.lineSequence().firstOrNull { it.startsWith("$name:", ignoreCase = true) }
            ?.substringAfter(':')?.trim()?.takeIf { it.isNotEmpty() }

    private fun describe(location: String) {
        synchronized(this) { if (!triedLocations.add(location)) return }
        val device = runCatching { fetchDescription(location) }.getOrNull()
        if (device == null) {
            // Allow a retry on the next round (the TV may have been still booting).
            synchronized(this) { triedLocations.remove(location) }
            return
        }
        synchronized(this) {
            known[device.udn] = device
            _devices.value = known.values.toList()
        }
    }

    private fun fetchDescription(location: String): DlnaDevice? {
        val response = LanHttp.get(location)
        if (response.code != 200) return null
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            // The description comes from the network: never resolve external entities.
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
        }
        val doc = factory.newDocumentBuilder().parse(java.io.ByteArrayInputStream(response.body))
        val services = doc.getElementsByTagName("service")
        var control: String? = null
        var serviceType: String? = null
        var renderingControl: String? = null
        var renderingType: String? = null
        for (i in 0 until services.length) {
            val service = services.item(i) as? Element ?: continue
            val type = service.text("serviceType") ?: continue
            if (type.startsWith(AV_TRANSPORT) && control == null) {
                control = service.text("controlURL")
                serviceType = type
            } else if (type.startsWith(RENDERING_CONTROL) && renderingControl == null) {
                renderingControl = service.text("controlURL")
                renderingType = type
            }
        }
        if (control == null || serviceType == null) return null
        val base = doc.getElementsByTagName("URLBase").item(0)?.textContent?.trim()
            ?.takeIf { it.isNotEmpty() } ?: location
        val controlUrl = URL(URL(base), control).toString()
        val root = doc.documentElement
        val name = root.firstText("friendlyName") ?: URL(location).host
        val udn = root.firstText("UDN") ?: location
        val renderingUrl = renderingControl?.let { runCatching { URL(URL(base), it).toString() }.getOrNull() }
        return DlnaDevice(
            udn, name, URL(location).host, controlUrl, serviceType,
            renderingUrl, renderingType.takeIf { renderingUrl != null }
        )
    }

    private fun Element.text(tag: String): String? =
        getElementsByTagName(tag).item(0)?.textContent?.trim()?.takeIf { it.isNotEmpty() }

    private fun Element.firstText(tag: String): String? = text(tag)
}
