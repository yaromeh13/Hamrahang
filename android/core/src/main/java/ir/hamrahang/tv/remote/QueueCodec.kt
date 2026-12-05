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

/** Converts a playback queue to and from the compact JSON sent to the TV. */
object QueueCodec {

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
        put("sid", session.id)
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
        put("title", item.title)
        put("art", reach(item.artwork as? String))
        put("type", item.contentType.value)
        item.publicId?.let { put("pid", it) }
        item.playCount?.let { put("plays", it) }
        put("artists", JSONArray().also { array ->
            item.artists.forEach { artist ->
                array.put(JSONObject().put("id", artist.id).put("name", artist.name.orEmpty()))
            }
        })
        item.liveMedia?.let { live ->
            put("live", JSONObject().apply {
                put("id", live.id.orEmpty())
                put("title", live.title.orEmpty())
                put("artist", live.artist)
                put("art", reach(live.artwork))
                put("media", live.type.name)
                put("sources", JSONArray().also { array ->
                    live.sources.forEach { source ->
                        val url = reach(source.url)
                        if (url.isNotEmpty()) array.put(JSONObject().put("url", url).put("mime", source.mime.orEmpty()))
                    }
                })
            })
        }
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
            id = json.optString("sid").ifBlank { "remote" },
            title = json.optString("title"),
            source = runCatching { PlaybackSource.valueOf(json.optString("source")) }.getOrDefault(PlaybackSource.HOME),
            items = items,
            currentIndex = index,
            mediaType = runCatching { MediaType.valueOf(json.optString("media")) }.getOrDefault(MediaType.AUDIO),
            autoPlay = json.optBoolean("auto", true)
        )
        return Decoded(
            session = session,
            startMs = json.optLong("start"),
            autoPlay = json.optBoolean("auto", true),
            shuffle = json.optBoolean("shuffle"),
            repeatMode = json.optInt("repeat")
        )
    }
}
