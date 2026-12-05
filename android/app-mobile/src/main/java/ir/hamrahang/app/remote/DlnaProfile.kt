package ir.hamrahang.app.remote

/**
 * DLNA format hints. Many TVs (older Samsung models especially) refuse a file whose MIME type
 * has no DLNA profile name or whose server does not send the DLNA headers, even when the same
 * file plays from a USB drive. Only profiles that are certain are named; for everything else the
 * hint carries just the generic flags, which most renderers accept.
 */
object DlnaProfile {
    private const val FLAGS = "DLNA.ORG_OP=01;DLNA.ORG_CI=0;DLNA.ORG_FLAGS=01700000000000000000000000000000"

    /** DLNA profile name (DLNA.ORG_PN) for [mime], or null when unknown. */
    fun profileName(mime: String): String? = when (mime.lowercase()) {
        "audio/mpeg", "audio/mp3" -> "MP3"
        else -> null
    }

    /** Value of the contentFeatures.dlna.org header and the 4th field of protocolInfo. */
    fun features(mime: String): String =
        profileName(mime)?.let { "DLNA.ORG_PN=$it;$FLAGS" } ?: FLAGS
}
