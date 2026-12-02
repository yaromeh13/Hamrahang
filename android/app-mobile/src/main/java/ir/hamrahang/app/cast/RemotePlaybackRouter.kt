package ir.hamrahang.app.cast

import ir.hamrahang.tv.player.RemotePlayback

/**
 * Selects which remote transport receives PlayerManager commands.
 *
 * Google Cast remains the default transport. The LAN receiver can be registered
 * and selected independently without replacing or disabling the Cast bridge.
 */
object RemotePlaybackRouter : RemotePlayback {

    private var castTransport: RemotePlayback? = null
    private var selectedTransport: RemotePlayback? = null

    @Synchronized
    fun registerCast(transport: RemotePlayback) {
        castTransport = transport
        if (selectedTransport == null) selectedTransport = transport
    }

    @Synchronized
    fun selectCast() {
        selectedTransport = castTransport
    }

    @Synchronized
    fun select(transport: RemotePlayback?) {
        selectedTransport = transport
    }

    @Synchronized
    fun selected(): RemotePlayback? = selectedTransport

    override val isConnected: Boolean
        get() = selectedTransport?.isConnected == true

    override fun load(
        url: String,
        mime: String?,
        title: String,
        artist: String?,
        artworkUrl: String?,
        isVideo: Boolean,
        startMs: Long,
        autoPlay: Boolean
    ) {
        selectedTransport?.takeIf { it.isConnected }?.load(
            url, mime, title, artist, artworkUrl, isVideo, startMs, autoPlay
        )
    }

    override fun play() {
        selectedTransport?.takeIf { it.isConnected }?.play()
    }

    override fun pause() {
        selectedTransport?.takeIf { it.isConnected }?.pause()
    }

    override fun seekTo(positionMs: Long) {
        selectedTransport?.takeIf { it.isConnected }?.seekTo(positionMs)
    }

    override fun stop() {
        selectedTransport?.stop()
    }
}
