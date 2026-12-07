package ir.hamrahang.tv.data.local

/**
 * Numeric values are the canonical h_api.php / database item_type contract.
 * Keep these IDs aligned with the backend; Room stores the same IDs.
 */
enum class ContentType(
    val value: Int
) {
    SONG(0),
    PODCAST(1),
    MUSICVIDEO(2),
    VIDEO(3),
    ALBUM(4),
    ARTIST(5),
    PLAYLIST(6),
    LIVE(7);

    val apiKey: String
        get() = when (this) {
            SONG -> "song"
            MUSICVIDEO -> "musicvideo"
            PODCAST -> "podcast"
            VIDEO -> "video"
            ARTIST -> "artist"
            ALBUM -> "album"
            PLAYLIST -> "playlist"
            LIVE -> "live"
        }
}