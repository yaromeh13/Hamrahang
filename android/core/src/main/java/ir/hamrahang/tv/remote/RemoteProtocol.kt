package ir.hamrahang.tv.remote

import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Shared wire protocol between the phone (controller) and the TV app (receiver).
 * Transport: one TCP connection, one JSON object per line (UTF-8), on the local network.
 *
 * Session:   C: hello{id,name}            S: challenge{nonce,paired,tvId,tvName}
 *            C: auth{mac}                 S: ready{}  |  auth_failed{}
 * Pairing:   C: pair_request{}            S: pair_challenge{nonce}   (TV shows a code)
 *            C: pair_confirm{proof}       S: pair_ok{secret} | pair_failed{}
 * Commands:  load, lyrics, play, pause, seek, stop, bye     (controller -> TV)
 *            queue_load, qcmd                              (phone-owned queue executed by the TV)
 *            queue_ready{sid,rev,handoff}                  (TV -> controller: snapshot accepted)
 *            queue_conflict{sid,rev,tvSid,tvRev}           (TV -> controller: reassert phone snapshot)
 *            volume{v 0-100}, mute{on}                     (controller -> TV system media volume)
 * Events:    state, progress, finished, error, skip, bye   (TV -> controller)
 *            now, order, mode                              (queue state mirror; session/revision scoped)
 *            volume_state{v,muted}                         (TV -> controller)
 */
object RemoteProtocol {
    const val SERVICE_TYPE = "_hamrahang-tv._tcp."
    const val ATTR_TV_ID = "id"
    const val ATTR_TV_NAME = "name"
    const val PROTOCOL_VERSION = 2
    const val PAIRING_CODE_DIGITS = 6
    const val PAIRING_TIMEOUT_MS = 120_000L
    const val MAX_PAIRING_ATTEMPTS = 3

    // message types
    const val T_HELLO = "hello"
    const val T_CHALLENGE = "challenge"
    const val T_AUTH = "auth"
    const val T_READY = "ready"
    const val T_AUTH_FAILED = "auth_failed"
    const val T_PAIR_REQUEST = "pair_request"
    const val T_PAIR_CHALLENGE = "pair_challenge"
    const val T_PAIR_CONFIRM = "pair_confirm"
    const val T_PAIR_OK = "pair_ok"
    const val T_PAIR_FAILED = "pair_failed"
    const val T_LOAD = "load"
    const val T_PLAY = "play"
    const val T_PAUSE = "pause"
    const val T_SEEK = "seek"
    const val T_STOP = "stop"
    const val T_BYE = "bye"
    const val T_STATE = "state"
    const val T_PROGRESS = "progress"
    const val T_FINISHED = "finished"
    const val T_ERROR = "error"
    const val T_SKIP = "skip"
    const val T_LYRICS = "lyrics"
    const val T_QUEUE_LOAD = "queue_load"   // controller -> TV: hand the whole queue over
    const val T_QUEUE_READY = "queue_ready" // TV -> controller: the handed-off snapshot is active
    const val T_QUEUE_CONFLICT = "queue_conflict" // TV -> controller: stale command; phone must reassert its snapshot
    const val T_QCMD = "qcmd"               // controller -> TV: queue command (see QueueCommand)
    const val T_NOW = "now"                 // TV -> controller: current queue item changed
    const val T_ORDER = "order"             // TV -> controller: queue order/contents changed
    const val T_MODE = "mode"               // TV -> controller: shuffle/repeat changed
    const val T_VOLUME = "volume"           // controller -> TV: set system media volume 0-100
    const val T_MUTE = "mute"               // controller -> TV: set system media mute
    const val T_VOLUME_STATE = "volume_state" // TV -> controller: current volume + mute

    fun send(writer: BufferedWriter, message: JSONObject) {
        synchronized(writer) {
            writer.write(message.toString())
            writer.write("\n")
            writer.flush()
        }
    }

    fun msg(type: String, build: JSONObject.() -> Unit = {}): JSONObject =
        JSONObject().put("t", type).apply(build)

    /** Reads one line; null on end of stream. Lines are capped to avoid memory abuse. */
    fun read(reader: BufferedReader): JSONObject? {
        val line = reader.readLine() ?: return null
        if (line.length > 8 * 1024 * 1024) return null
        return try { JSONObject(line) } catch (_: Exception) { JSONObject() }
    }
}

object RemoteCrypto {
    private val random = SecureRandom()

    fun randomBytes(count: Int): ByteArray = ByteArray(count).also { random.nextBytes(it) }

    fun randomHex(count: Int): String = toHex(randomBytes(count))

    fun randomCode(digits: Int): String {
        val max = Math.pow(10.0, digits.toDouble()).toInt()
        return random.nextInt(max).toString().padStart(digits, '0')
    }

    fun hmac(key: ByteArray, vararg parts: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        parts.forEachIndexed { index, part ->
            if (index > 0) mac.update(0)
            mac.update(part.toByteArray(Charsets.UTF_8))
        }
        return mac.doFinal()
    }

    fun toHex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

    fun fromHex(hex: String): ByteArray {
        require(hex.length % 2 == 0)
        return ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }

    fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean = MessageDigest.isEqual(a, b)

    /** Proof that the controller knows the pairing code, without sending it. */
    fun pairingProof(code: String, nonce: String, deviceId: String): String =
        toHex(hmac(code.toByteArray(Charsets.UTF_8), "pair", nonce, deviceId))

    /** XOR mask derived from the code, used once to deliver the long-term secret. */
    fun pairingMask(code: String, nonce: String): ByteArray =
        hmac(code.toByteArray(Charsets.UTF_8), "mask", nonce)

    fun xor(data: ByteArray, mask: ByteArray): ByteArray =
        ByteArray(data.size) { (data[it].toInt() xor mask[it % mask.size].toInt()).toByte() }

    /** Session login: proves knowledge of the stored secret for this nonce. */
    fun sessionMac(secret: ByteArray, nonce: String, deviceId: String): String =
        toHex(hmac(secret, "auth", nonce, deviceId))
}
