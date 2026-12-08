package ir.hamrahang.tv.remote

import ir.hamrahang.tv.data.MediaSource
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerMedia
import org.json.JSONArray
import org.json.JSONObject

/**
 * Converts a playback queue to and from the compact JSON sent to the TV.
 *
 * Online catalog and Live items are identity-only (`id` + `type` [+ `pid`]).
 * The TV resolves title, artwork, lyrics and stream URLs through the same core
 * repositories as local playback. Phone-local files (`device:…` or non-http
 * sources) still carry a mapped `live` block so the TV can fetch them from the phone.
 */
object QueueCodec {

    private const val DEVICE_ID_PREFIX = "device:"

    class Decoded(
        val session: PlaybackSession,
        val startMs: Long,
        val autoPlay: Boolean,
        val shuffle: Boolean,
        val repeatMode: Int
    )

    fun key(item: PlaybackItem): String = "${item.contentType.value}:${item.id}"

    fun encode(
        session: PlaybackSession,
        startMs: Long,
        autoPlay: Boolean,
        shuffle: Boolean,
        repeatMode: Int,
        urlMapper: ((String) -> String?)? = null
    ): JSONObject = JSONObject().apply {
        put("sid", session.sessionId)
        put("id", session.id)
        put("rev", session.queueRevision)
        put("title", session.title)
        put("source", session.source.name)
        put("media", session.mediaType.name)
        put("index", session.currentIndex)
        put("start", startMs)
        put("auto", autoPlay)
        put("shuffle", shuffle)
        put("repeat", repeatMode)
        put("items", JSONArray().also { array -> session.items.forEach { array.put(encodeItem(it, urlMapper)) } })
    }

    /**
     * [urlMapper] turns a URL the receiver cannot reach itself (a phone-local content:// uri or
     * cached file) into one it can fetch, or returns null to drop it. http(s) URLs are never
     * passed to it.
     */
    fun encodeItem(item: PlaybackItem, urlMapper: ((String) -> String?)? = null): JSONObject = JSONObject().apply {
        fun reach(url: String?): String {
            if (url.isNullOrBlank()) return ""
            if (urlMapper == null || url.startsWith("http://", true) || url.startsWith("https://", true)) return url
            return urlMapper(url).orEmpty()
        }

        put("id", item.id)
        put("type", item.contentType.value)

        if (isPhoneLocal(item)) {
            // Offline phone file: TV cannot resolve from the server; send stream URLs only.
            put("title", item.title)
            val art = reach(item.artwork as? String)
            if (art.isNotEmpty()) put("art", art)
            item.liveMedia?.let { live ->
                put("live", JSONObject().apply {
                    put("id", live.id.orEmpty())
                    put("title", live.title.orEmpty())
                    put("artist", live.artist.orEmpty())
                    put("art", reach(live.artwork))
                    put("media", live.type.name)
                    put("sources", JSONArray().also { array ->
                        live.sources.forEach { source ->
                            val url = reach(source.url)
                            if (url.isNotEmpty()) {
                                array.put(JSONObject().put("url", url).put("mime", source.mime.orEmpty()))
                            }
                        }
                    })
                })
            }
            return@apply
        }

        // Online catalog / Live: identity only. TV loads the rest from API/DB.
        val pid = item.publicId?.takeIf { it.isNotBlank() }
            ?: item.id.removePrefix("live_").takeIf { item.contentType == ContentType.LIVE && it != item.id }
        pid?.let { put("pid", it) }
    }

    fun decodeItem(json: JSONObject): PlaybackItem {
        val type = ContentType.values().firstOrNull { it.value == json.optInt("type") } ?: ContentType.SONG
        val artists = json.optJSONArray("artists")?.let { array ->
            (0 until array.length()).map {
                val artist = array.getJSONObject(it)
                Artist(id = artist.optString("id"), name = artist.optString("name").ifBlank { null })
            }
        }.orEmpty()
        val live = json.optJSONObject("live")?.let { liveJson ->
            val sources = liveJson.optJSONArray("sources")?.let { array ->
                (0 until array.length()).map {
                    val source = array.getJSONObject(it)
                    MediaSource(url = source.optString("url"), mime = source.optString("mime").ifBlank { null })
                }
            }.orEmpty()
            PlayerMedia(
                id = liveJson.optString("id").ifBlank { null },
                title = liveJson.optString("title"),
                artist = liveJson.optString("artist"),
                artwork = liveJson.optString("art").ifBlank { null },
                sources = sources,
                type = runCatching { MediaType.valueOf(liveJson.optString("media")) }.getOrDefault(MediaType.AUDIO),
                contentType = type
            )
        }
        return PlaybackItem(
            id = json.optString("id"),
            title = json.optString("title"),
            artwork = json.optString("art").ifBlank { null },
            artists = artists,
            contentType = type,
            playCount = if (json.has("plays")) json.optLong("plays") else null,
            liveMedia = live,
            publicId = json.optString("pid").ifBlank { null }
        )
    }

    fun decode(json: JSONObject): Decoded? {
        val array = json.optJSONArray("items") ?: return null
        val items = (0 until array.length()).map { decodeItem(array.getJSONObject(it)) }
        if (items.isEmpty()) return null
        val index = json.optInt("index").coerceIn(0, items.lastIndex)
        val session = PlaybackSession(
            id = json.optString("id").ifBlank { "remote" },
            title = json.optString("title"),
            source = runCatching { PlaybackSource.valueOf(json.optString("source")) }.getOrDefault(PlaybackSource.HOME),
            items = items,
            currentIndex = index,
            mediaType = runCatching { MediaType.valueOf(json.optString("media")) }.getOrDefault(MediaType.AUDIO),
            autoPlay = json.optBoolean("auto", true),
            sessionId = json.optString("sid").ifBlank { java.util.UUID.randomUUID().toString() },
            queueRevision = json.optLong("rev", 0L).coerceAtLeast(0L)
        )
        return Decoded(
            session = session,
            startMs = json.optLong("start"),
            autoPlay = json.optBoolean("auto", true),
            shuffle = json.optBoolean("shuffle"),
            repeatMode = json.optInt("repeat")
        )
    }

    /** Phone-local files need mapped stream URLs; everything else is resolved on the TV. */
    private fun isPhoneLocal(item: PlaybackItem): Boolean {
        if (item.id.startsWith(DEVICE_ID_PREFIX)) return true
        val sources = item.liveMedia?.sources.orEmpty()
        if (sources.isEmpty()) return false
        return sources.any { source ->
            val url = source.url
            url.startsWith("content:", ignoreCase = true) ||
                url.startsWith("file:", ignoreCase = true)
        }
    }
}
