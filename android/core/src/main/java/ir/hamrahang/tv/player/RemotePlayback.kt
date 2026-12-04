package ir.hamrahang.tv.player

import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSession

/**
 * Optional remote output (e.g. Google Cast) plugged into [PlayerManager.remote].
 * The TV app never sets it, so TV playback is unchanged. While [isConnected] is true and the
 * item is a network URL, playback of that item runs on the remote device and the local player
 * stays silent; state flows back through the PlayerManager.onRemote* callbacks.
 */
interface RemotePlayback {
    val isConnected: Boolean

    fun load(
        url: String,
        mime: String?,
        title: String,
        artist: String?,
        artworkUrl: String?,
        isVideo: Boolean,
        startMs: Long,
        autoPlay: Boolean
    )

    /**
     * URL the remote device can fetch for [url], or null when this item cannot be played there.
     * Network URLs pass through; implementations may expose phone-local files over the LAN.
     */
    fun resolveUrl(url: String): String? =
        if (url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)) url else null

    /**
     * Hands the whole queue to the remote device, which then plays and manages it by itself
     * (queue edits, shuffle, repeat, More). Returns false when this queue cannot be handed
     * over (e.g. it contains phone-local files); the caller then plays item by item.
     */
    fun handOffQueue(session: PlaybackSession, startMs: Long, autoPlay: Boolean): Boolean = false

    /** Sends a queue edit to the remote device while it owns the queue. */
    fun sendQueueCommand(command: QueueCommand) = Unit

    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun stop()
}

/**
 * Set on the TV app while it is acting as a Hamrahang receiver for a phone. When non-null,
 * queue decisions (end of item, skip, final source failure) belong to the phone instead of the
 * TV's own PlaybackManager queue.
 */
interface ReceiverEvents {
    fun onEnded()
    fun onFailed()
    fun onSkip(direction: Int)
}

/** Queue edits the phone forwards to the TV while the TV owns the queue. */
sealed class QueueCommand {
    object Next : QueueCommand()
    object Previous : QueueCommand()
    data class SetShuffle(val enabled: Boolean) : QueueCommand()
    data class SetRepeat(val mode: Int) : QueueCommand()
    data class Jump(val key: String) : QueueCommand()
    data class Remove(val key: String) : QueueCommand()
    data class Reorder(val keys: List<String>) : QueueCommand()
    data class Add(val item: PlaybackItem) : QueueCommand()
}
