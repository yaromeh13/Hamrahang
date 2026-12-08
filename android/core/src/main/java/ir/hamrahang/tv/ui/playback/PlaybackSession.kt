package ir.hamrahang.tv.playback

import ir.hamrahang.tv.player.MediaType
import java.util.UUID

data class PlaybackSession(
    val id: String,
    val title: String,
    val source: PlaybackSource,
    val items: List<PlaybackItem>,
    val currentIndex: Int,
    val mediaType: MediaType,
    /** Whether the selected item should begin playback as soon as it is prepared. */
    val autoPlay: Boolean = true,
    /** Stable identity for this logical queue across reconnects. */
    val sessionId: String = UUID.randomUUID().toString(),
    /** Monotonic queue-state revision within [sessionId]. */
    val queueRevision: Long = 0L
)