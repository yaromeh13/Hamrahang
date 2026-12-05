package ir.hamrahang.app.remote

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL

/**
 * Minimal plain-HTTP client for talking to devices on the local network (DLNA description and
 * SOAP control). It uses a raw socket on purpose: Android blocks cleartext HttpURLConnection
 * traffic for modern target SDKs, and enabling cleartext for the whole app would be broader than
 * this feature needs. Only http:// URLs are accepted.
 */
object LanHttp {
    class Response(val code: Int, val body: ByteArray) {
        val text: String get() = body.toString(Charsets.UTF_8)
    }

    fun get(url: String, timeoutMs: Int = 3_000): Response =
        request("GET", url, emptyMap(), null, timeoutMs)

    fun post(url: String, headers: Map<String, String>, body: ByteArray, timeoutMs: Int = 6_000): Response =
        request("POST", url, headers, body, timeoutMs)

    private fun request(
        method: String, url: String, headers: Map<String, String>, body: ByteArray?, timeoutMs: Int
    ): Response {
        val parsed = URL(url)
        if (!parsed.protocol.equals("http", ignoreCase = true)) throw IOException("only http is supported")
        val port = if (parsed.port > 0) parsed.port else 80
        val path = (parsed.path.ifEmpty { "/" }) + (parsed.query?.let { "?$it" } ?: "")
        Socket().use { socket ->
            socket.connect(InetSocketAddress(parsed.host, port), timeoutMs)
            socket.soTimeout = timeoutMs
            val head = StringBuilder()
                .append("$method $path HTTP/1.1\r\n")
                .append("Host: ${parsed.host}:$port\r\n")
                .append("Connection: close\r\n")
                .append("User-Agent: Hamrahang\r\n")
            headers.forEach { (key, value) -> head.append("$key: $value\r\n") }
            if (body != null) head.append("Content-Length: ${body.size}\r\n")
            head.append("\r\n")
            val out = socket.getOutputStream()
            out.write(head.toString().toByteArray(Charsets.ISO_8859_1))
            if (body != null) out.write(body)
            out.flush()
            return readResponse(socket.getInputStream())
        }
    }

    private fun readLine(input: InputStream): String? {
        val buffer = ByteArrayOutputStream()
        while (true) {
            val b = input.read()
            if (b < 0) return if (buffer.size() == 0) null else buffer.toString("ISO-8859-1")
            if (b == '\n'.code) return buffer.toString("ISO-8859-1").trimEnd('\r')
            buffer.write(b)
            if (buffer.size() > 16_384) throw IOException("header too long")
        }
    }

    private fun readResponse(input: InputStream): Response {
        val status = readLine(input) ?: throw IOException("no response")
        val code = status.split(' ').getOrNull(1)?.toIntOrNull() ?: throw IOException("bad status: $status")
        var length = -1
        var chunked = false
        while (true) {
            val line = readLine(input) ?: break
            if (line.isEmpty()) break
            val name = line.substringBefore(':').trim().lowercase()
            val value = line.substringAfter(':', "").trim()
            if (name == "content-length") length = value.toIntOrNull() ?: -1
            if (name == "transfer-encoding" && value.contains("chunked", ignoreCase = true)) chunked = true
        }
        val max = 2 * 1024 * 1024
        val data = ByteArrayOutputStream()
        when {
            chunked -> while (true) {
                val size = readLine(input)?.substringBefore(';')?.trim()?.toIntOrNull(16) ?: break
                if (size == 0) break
                copy(input, data, size, max)
                readLine(input) // CRLF after the chunk
            }
            length >= 0 -> copy(input, data, length, max)
            else -> copy(input, data, Int.MAX_VALUE, max)
        }
        return Response(code, data.toByteArray())
    }

    private fun copy(input: InputStream, out: ByteArrayOutputStream, count: Int, max: Int) {
        val buffer = ByteArray(4096)
        var remaining = count
        while (remaining > 0) {
            val read = input.read(buffer, 0, minOf(buffer.size, remaining))
            if (read < 0) break
            out.write(buffer, 0, read)
            remaining -= read
            if (out.size() > max) throw IOException("response too large")
        }
    }
}
