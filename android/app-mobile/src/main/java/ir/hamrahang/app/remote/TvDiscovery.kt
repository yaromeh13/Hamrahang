package ir.hamrahang.app.remote

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log
import ir.hamrahang.tv.remote.RemoteProtocol
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TvDevice(
    val id: String,
    val name: String,
    val host: String,
    val port: Int
)

/** Finds Hamrahang TV apps on the local network (NSD / mDNS). Reference-counted start/stop. */
object TvDiscovery {
    private const val TAG = "TvDiscovery"

    private val _devices = MutableStateFlow<List<TvDevice>>(emptyList())
    val devices: StateFlow<List<TvDevice>> = _devices.asStateFlow()

    private var nsd: NsdManager? = null
    private var listener: NsdManager.DiscoveryListener? = null
    private var users = 0
    private val byService = linkedMapOf<String, TvDevice>()
    private val resolveQueue = ArrayDeque<NsdServiceInfo>()
    private var resolving = false

    @Synchronized
    fun start(context: Context) {
        users++
        if (listener != null) return
        val manager = context.applicationContext.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return
        nsd = manager
        val discovery = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(serviceType: String) = Unit
            override fun onServiceFound(info: NsdServiceInfo) = enqueue(info)
            override fun onServiceLost(info: NsdServiceInfo) {
                synchronized(this@TvDiscovery) {
                    byService.remove(info.serviceName)
                    publish()
                }
            }
            override fun onDiscoveryStopped(serviceType: String) = Unit
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                Log.w(TAG, "start failed: $errorCode")
                synchronized(this@TvDiscovery) { listener = null }
            }
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
        }
        listener = discovery
        try {
            manager.discoverServices(
                RemoteProtocol.SERVICE_TYPE.removeSuffix("."),
                NsdManager.PROTOCOL_DNS_SD,
                discovery
            )
        } catch (e: Exception) {
            Log.w(TAG, "discover failed", e)
            listener = null
        }
    }

    @Synchronized
    fun stop() {
        if (users > 0) users--
        if (users > 0) return
        listener?.let { runCatching { nsd?.stopServiceDiscovery(it) } }
        listener = null
        byService.clear()
        resolveQueue.clear()
        resolving = false
        publish()
    }

    @Synchronized
    private fun enqueue(info: NsdServiceInfo) {
        resolveQueue.addLast(info)
        resolveNext()
    }

    @Synchronized
    @Suppress("DEPRECATION")
    private fun resolveNext() {
        if (resolving) return
        val info = resolveQueue.removeFirstOrNull() ?: return
        val manager = nsd ?: return
        resolving = true
        try {
            manager.resolveService(info, object : NsdManager.ResolveListener {
                override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) = done()
                override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                    val host = serviceInfo.host?.hostAddress
                    val attrs = serviceInfo.attributes
                    val id = attrs[RemoteProtocol.ATTR_TV_ID]?.toString(Charsets.UTF_8)
                    val name = attrs[RemoteProtocol.ATTR_TV_NAME]?.toString(Charsets.UTF_8)
                        ?: serviceInfo.serviceName
                    if (host != null && !id.isNullOrBlank()) {
                        synchronized(this@TvDiscovery) {
                            byService[info.serviceName] = TvDevice(id, name, host, serviceInfo.port)
                            publish()
                        }
                    }
                    done()
                }
            })
        } catch (_: Exception) {
            done()
        }
    }

    @Synchronized
    private fun done() {
        resolving = false
        resolveNext()
    }

    private fun publish() {
        // One entry per TV even if it was advertised twice.
        _devices.value = byService.values.distinctBy { it.id }
    }
}
