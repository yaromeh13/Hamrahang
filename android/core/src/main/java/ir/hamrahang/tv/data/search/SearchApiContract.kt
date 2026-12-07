package ir.hamrahang.tv.data.search

/**
 * Canonical contract shared by both Android apps for the PHP Search endpoint.
 * The server returns 20 visible cards and reads one additional row only to set has_more.
 * Authenticated requests forward the stored Bearer token so Backend can apply account Genre affinity.
 * Guest affinity stays on-device and is applied by SearchCoordinator to loaded results only.
 */
object SearchApiContract {
    const val ENDPOINT_PATH = "/"
    const val QUERY_QJS = "_qjs"
    const val QUERY_PAGE = "p"
    const val QUERY_TEXT = "q1"
    const val QUERY_TYPE = "t"
    const val QUERY_NUMBER = "page"
    const val QUERY_TAXONOMY = "tax"
    const val QUERY_TAXONOMY_ID = "tax_id"
    const val QUERY_TAXONOMY_SCOPE = "tax_scope"
    const val QJS = "ep"
    const val PAGE = "search"
    const val DEFAULT_TYPE = "all"
    const val LIVE_TYPE = "live"
    const val FIRST_PAGE = 1
    const val PAGE_SIZE = 20
    const val LOOKAHEAD_ROWS = 1

    val TYPES = setOf(
        "all", "artist", "album", "song", "podcast",
        "video", "musicvideo", "live", "playlist"
    )
}
