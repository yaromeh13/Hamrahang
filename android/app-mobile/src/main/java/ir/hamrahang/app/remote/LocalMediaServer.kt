package ir.hamrahang.app.remote

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import ir.hamrahang.tv.remote.RemoteCrypto
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.Executors

/**
 * Tiny HTTP server that lets a TV (or Chromecast) on the same network stream a file stored on
 * the phone. Each file is exposed under an unguessable random token, Range requests are
 * supported so seeking works, and the server only runs while a remote target is active.
 */
object LocalMediaServer {
    private const val TAG = "LocalMediaServer"
    private const val MAX_TOKENS = 2000
    private val PATH = Regex("^/m/([0-9a-f]{32})(\\.[A-Za-z0-9]{1,5})?$")

    private class Entry(val uri: Uri?, val file: File?, val name: String, val client: String?)

    private lateinit var app: Context
    private var server: ServerSocket? = null
    private var pool = Executors.newCachedThreadPool()
    private val tokens = object : LinkedHashMap<String, Entry>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>?) = size > MAX_TOKENS
    }
    private val tokenByKey = HashMap<String, String>()

    fun init(context: Context) {
        app = context.applicationContext
    }

    /**
     * Returns a URL the remote device can fetch for [raw] (a content:// uri, a file in the app's
     * own storage, or a path there), or [raw] itself when it is already http(s). Null when the
     * item cannot be served. When [allowedClient] (the target's IP) is given, only requests from
     * that address are answered, so other devices on the network cannot fetch the file.
     */
    @Synchronized
    fun urlFor(raw: String, hostHint: String?, allowedClient: String? = null): String? {
        if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) return raw
        val client = allowedClient?.let(::normalizeAddress)
        val entry = entryFor(raw, client) ?: return null
        val socket = ensureStarted() ?: return null
        val host = (hostHint?.substringBefore('%') ?: lanAddress()) ?: return null
        // A different target gets a different token, so a previous target loses access.
        val key = raw + "|" + client
        val token = tokenByKey[key]?.takeIf { tokens.containsKey(it) } ?: RemoteCrypto.randomHex(16).also {
            tokens[it] = entry
            tokenByKey[key] = it
        }
        val extension = entry.name.substringAfterLast('.', "").takeIf { it.length in 1..5 }
            ?.let { ".$it" }.orEmpty()
        val hostPart = if (host.contains(':')) "[$host]" else host
        return "http://$hostPart:${socket.localPort}/m/$token$extension"
    }

    @Synchronized
    fun stop() {
        runCatching { server?.close() }
        server = null
        tokens.clear()
        tokenByKey.clear()
    }

    private fun entryFor(raw: String, client: String?): Entry? {
        if (raw.startsWith("content://")) {
            val uri = Uri.parse(raw)
            return Entry(uri, null, displayName(uri) ?: uri.lastPathSegment.orEmpty(), client)
        }
        val path = when {
            raw.startsWith("file://") -> Uri.parse(raw).path
            raw.startsWith("/") -> raw
            else -> null
        } ?: return null
        val file = runCatching { File(path).canonicalFile }.getOrNull() ?: return null
        // Only the app's own storage (e.g. cached artwork), never arbitrary paths.
        val allowed = listOfNotNull(app.cacheDir, app.filesDir, app.externalCacheDir)
            .mapNotNull { runCatching { it.canonicalFile }.getOrNull() }
        if (allowed.none { file.path.startsWith(it.path + File.separator) } || !file.isFile) return null
        return Entry(null, file, file.name, client)
    }

    private fun displayName(uri: Uri): String? = runCatching {
        app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }.getOrNull()

    private fun ensureStarted(): ServerSocket? {
        server?.takeIf { !it.isClosed }?.let { return it }
        return try {
            val socket = ServerSocket(0)
            server = socket
            if (pool.isShutdown) pool = Executors.newCachedThreadPool()
            Thread({
                while (!socket.isClosed) {
                    try {
                        val client = socket.accept()
                        pool.execute { handle(client) }
                    } catch (e: Exception) {
                        if (!socket.isClosed) Log.w(TAG, "accept failed", e)
                    }
                }
            }, "local-media-accept").apply { isDaemon = true }.start()
            socket
        } catch (e: Exception) {
            Log.w(TAG, "cannot start server", e)
            null
        }
    }

    /** Strips IPv6 scope ids and the IPv4-mapped prefix so addresses compare reliably. */
    private fun normalizeAddress(address: String): String =
        address.substringBefore('%').removePrefix("::ffff:").lowercase()

    private fun lanAddress(): String? = runCatching {
        NetworkInterface.getNetworkInterfaces().toList()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { it.inetAddresses.toList() }
            .filterIsInstance<Inet4Address>()
            .firstOrNull(InetAddress::isSiteLocalAddress)
            ?.hostAddress
    }.getOrNull()

    // ---- HTTP handling ----

    private fun handle(socket: Socket) {
        socket.use {
            try {
                socket.soTimeout = 30_000
                val input = socket.getInputStream().buffered()
                val request = readLine(input) ?: return
                val parts = request.split(' ')
                if (parts.size < 2) return
                var range: String? = null
                while (true) {
                    val line = readLine(input) ?: return
                    if (line.isEmpty()) break
                    if (line.startsWith("Range:", ignoreCase = true)) range = line.substringAfter(':').trim()
                }
                val out = socket.getOutputStream().buffered()
                val method = parts[0].uppercase()
                if (method != "GET" && method != "HEAD") {
                    respond(out, 405, "Method Not Allowed"); return
                }
                val token = PATH.matchEntire(parts[1].substringBefore('?'))?.groupValues?.get(1)
                val entry = synchronized(this) { token?.let { tokens[it] } }
                if (entry == null) { respond(out, 404, "Not Found"); return }
                val peer = normalizeAddress(socket.inetAddress?.hostAddress.orEmpty())
                if (entry.client != null && entry.client != peer) {
                    Log.w(TAG, "rejected request from $peer")
                    respond(out, 403, "Forbidden"); return
                }
                serve(out, entry, method == "HEAD", range)
            } catch (e: Exception) {
                Log.d(TAG, "request ended: ${e.message}")
            }
        }
    }

    private fun serve(out: OutputStream, entry: Entry, headOnly: Boolean, rangeHeader: String?) {
        val resolver = app.contentResolver
        val mime = entry.uri?.let { resolver.getType(it) } ?: guessMime(entry.name)
        var stream: FileInputStream? = null
        var offset = 0L
        var total = -1L
        try {
            if (entry.file != null) {
                stream = FileInputStream(entry.file)
                total = entry.file.length()
            } else if (entry.uri != null) {
                val afd = resolver.openAssetFileDescriptor(entry.uri, "r")
                if (afd == null) { respond(out, 404, "Not Found"); return }
                stream = afd.createInputStream()
                offset = afd.startOffset
                total = afd.length.takeIf { it >= 0 } ?: querySize(entry.uri)
            }
            if (stream == null) { respond(out, 404, "Not Found"); return }

            var start = 0L
            var end = if (total >= 0) total - 1 else -1L
            var partial = false
            if (rangeHeader != null && total >= 0) {
                val spec = rangeHeader.removePrefix("bytes=").substringBefore(',').trim()
                val from = spec.substringBefore('-')
                val to = spec.substringAfter('-', "")
                if (from.isEmpty()) {
                    val suffix = to.toLongOrNull() ?: -1L
                    if (suffix <= 0) { respond(out, 416, "Range Not Satisfiable", total); return }
                    start = (total - suffix).coerceAtLeast(0L)
                } else {
                    start = from.toLongOrNull() ?: -1L
                    if (to.isNotEmpty()) end = (to.toLongOrNull() ?: end).coerceAtMost(total - 1)
                }
                if (start < 0 || start >= total || end < start) {
                    respond(out, 416, "Range Not Satisfiable", total); return
                }
                partial = true
            }

            val length = if (end >= 0) end - start + 1 else -1L
            val header = StringBuilder()
                .append(if (partial) "HTTP/1.1 206 Partial Content\r\n" else "HTTP/1.1 200 OK\r\n")
                .append("Content-Type: ").append(mime).append("\r\n")
                .append("Accept-Ranges: bytes\r\n")
                .append("transferMode.dlna.org: Streaming\r\n")
                .append("contentFeatures.dlna.org: ").append(DlnaProfile.features(mime)).append("\r\n")
                .append("Access-Control-Allow-Origin: *\r\n")
                .append("Connection: close\r\n")
            if (length >= 0) header.append("Content-Length: ").append(length).append("\r\n")
            if (partial) header.append("Content-Range: bytes ").append(start).append('-').append(end)
                .append('/').append(total).append("\r\n")
            header.append("\r\n")
            out.write(header.toString().toByteArray(Charsets.US_ASCII))
            if (!headOnly) {
                stream.channel.position(offset + start)
                copy(stream, out, length)
            }
            out.flush()
        } finally {
            runCatching { stream?.close() }
        }
    }

    private fun copy(input: InputStream, out: OutputStream, length: Long) {
        val buffer = ByteArray(64 * 1024)
        var remaining = length
        while (remaining != 0L) {
            val toRead = if (remaining < 0) buffer.size else minOf(buffer.size.toLong(), remaining).toInt()
            val read = input.read(buffer, 0, toRead)
            if (read < 0) break
            out.write(buffer, 0, read)
            if (remaining > 0) remaining -= read
        }
    }

    private fun querySize(uri: Uri): Long = runCatching {
        app.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use {
            if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else -1L
        } ?: -1L
    }.getOrDefault(-1L)

    private fun respond(out: OutputStream, code: Int, text: String, total: Long = -1L) {
        val range = if (code == 416 && total >= 0) "Content-Range: bytes */$total\r\n" else ""
        out.write("HTTP/1.1 $code $text\r\n${range}Content-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
        out.flush()
    }

    private fun readLine(input: InputStream): String? {
        val sb = StringBuilder()
        while (sb.length < 8192) {
            val b = input.read()
            if (b < 0) return if (sb.isEmpty()) null else sb.toString()
            if (b == '\n'.code) return sb.toString().trimEnd('\r')
            sb.append(b.toChar())
        }
        return null
    }

    private fun guessMime(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "mp3" -> "audio/mpeg"
        "m4a", "aac" -> "audio/mp4"
        "flac" -> "audio/flac"
        "ogg", "oga", "opus" -> "audio/ogg"
        "wav" -> "audio/wav"
        "mp4", "m4v" -> "video/mp4"
        "mkv" -> "video/x-matroska"
        "webm" -> "video/webm"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        else -> "application/octet-stream"
    }
}
