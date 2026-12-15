package ir.hamrahang.tv.navigation

import java.net.URI
import java.util.Locale

/**
 * A validated destination for links into the native Hamrahang applications.
 *
 * The website's adu field stores page routes (for example, song/123 or album/456),
 * not direct audio-file URLs. Both Android applications use this parser so URL
 * validation and route interpretation stay identical.
 */
sealed class HamrahangAppLink {
    data class Song(val id: String) : HamrahangAppLink()
    data class Album(val id: String) : HamrahangAppLink()
    data class Artist(val id: String) : HamrahangAppLink()
}

object HamrahangAppLinkParser {
    private const val HOST = "hamrahang.ir"
    private val idPattern = Regex("[0-9]+")

    /**
     * Parses only canonical HTTPS song, album, and author routes on hamrahang.ir.
     * Query parameters and fragments are ignored; credentials, alternate hosts,
     * non-HTTPS schemes, extra path segments and non-numeric IDs are rejected.
     */
    fun parse(url: String?): HamrahangAppLink? {
        val raw = url?.trim()?.takeIf(String::isNotEmpty) ?: return null
        val uri = runCatching { URI(raw) }.getOrNull() ?: return null

        if (!uri.isAbsolute ||
            !uri.scheme.equals("https", ignoreCase = true) ||
            uri.host?.equals(HOST, ignoreCase = true) != true ||
            uri.rawUserInfo != null ||
            (uri.port != -1 && uri.port != 443)
        ) {
            return null
        }

        val path = uri.rawPath ?: return null
        if (!path.startsWith("/") || path.startsWith("//")) return null

        val segments = path.removePrefix("/").removeSuffix("/").split("/")
        if (segments.size != 2 || segments.any(String::isEmpty)) return null

        val id = segments[1]
        if (!idPattern.matches(id)) return null

        return when (segments[0].lowercase(Locale.ROOT)) {
            "song" -> HamrahangAppLink.Song(id)
            "album" -> HamrahangAppLink.Album(id)
            "author" -> HamrahangAppLink.Artist(id)
            else -> null
        }
    }
}
