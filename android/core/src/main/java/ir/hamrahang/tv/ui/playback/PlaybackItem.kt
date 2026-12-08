package ir.hamrahang.tv.playback

import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.player.PlayerMedia

data class PlaybackItem(
    val id: String,
    val title: String,
    val artwork: Any?,
    val artists: List<Artist>,
    val contentType: ContentType = ContentType.SONG,
    val playCount: Long? = null,
    /**
     * Ready-made stream payload when the item must not be resolved from the server:
     * phone-local files, or a Live row that already carries sources in-memory.
     * Online catalog and identity-only Live remote-queue rows leave this null so the
     * TV resolves title, artwork, lyrics and sources through the same repositories.
     */
    val liveMedia: PlayerMedia? = null,
    /** Public API ID used for account actions; queue IDs may remain namespaced. */
    val publicId: String? = null
) {
    /**
     * True only for a real Live station. liveMedia is also used for ready-made streams such as
     * phone-local files (contentType SONG/VIDEO), which are finite and must not be treated as Live.
     */
    val isLiveStation: Boolean
        get() = liveMedia != null && contentType == ContentType.LIVE
}
