package ir.hamrahang.tv.player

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
