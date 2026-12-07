package ir.hamrahang.app.remote

/**
 * DLNA format hints. Many TVs (older Samsung models especially) refuse a file whose MIME type
 * has no DLNA profile name or whose server does not send the DLNA headers, even when the same
 * file plays from a USB drive. Named profiles are used only where they are commonly accepted;
 * everything else gets the generic flags, which most renderers accept.
 */
object DlnaProfile {
    private const val FLAGS = "DLNA.ORG_OP=01;DLNA.ORG_CI=0;DLNA.ORG_FLAGS=01700000000000000000000000000000"

    /** DLNA profile name (DLNA.ORG_PN) for [mime], or null when unknown / unsafe to name. */
    fun profileName(mime: String): String? = when (mime.lowercase()) {
        "audio/mpeg", "audio/mp3" -> "MP3"
        "audio/mp4", "audio/aac", "audio/x-m4a", "audio/m4a" -> "AAC_ISO"
        "audio/flac", "audio/x-flac" -> "FLAC"
        "audio/wav", "audio/x-wav", "audio/l16", "audio/pcm" -> "LPCM"
        // Conservative baseline many DLNA TVs accept for progressive MP4; if a device rejects
        // a specific stream it still falls back to generic flags when the name is omitted.
        "video/mp4", "video/x-m4v" -> "AVC_MP4_MP_SD_AAC_LC"
        else -> null
    }

    /** Value of the contentFeatures.dlna.org header and the 4th field of protocolInfo. */
    fun features(mime: String): String =
        profileName(mime)?.let { "DLNA.ORG_PN=$it;$FLAGS" } ?: FLAGS
}
