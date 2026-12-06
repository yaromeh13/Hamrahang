package ir.hamrahang.tv.data.search

/**
 * Canonical contract shared by both Android apps for the PHP Search endpoint.
 * The server returns 20 visible cards and reads one additional row only to set has_more.
 */
object SearchApiContract {
    const val ENDPOINT_PATH = "/"
    const val QJS = "ep"
    const val PAGE = "search"
    const val PAGE_SIZE = 20
    const val LOOKAHEAD_ROWS = 1

    val TYPES = setOf(
        "all", "artist", "album", "song", "podcast",
        "video", "musicvideo", "live", "playlist"
    )
}
