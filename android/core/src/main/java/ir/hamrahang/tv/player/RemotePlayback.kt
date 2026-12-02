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

    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun stop()
}
