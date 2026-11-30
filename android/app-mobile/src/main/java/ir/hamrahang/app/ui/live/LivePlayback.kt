package ir.hamrahang.app.ui.live

import android.content.Context
import android.content.Intent
import ir.hamrahang.app.R
import ir.hamrahang.app.ui.player.VideoActivity
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerMedia
import ir.hamrahang.tv.player.PlayerManager

/** Starts a live channel with its sibling channels of the same media type as the queue. */
object LivePlayback {

    fun play(
        context: Context,
        selected: LiveItem,
        ownerItems: List<LiveItem>,
        launchFullscreen: Boolean = true,
        autoPlay: Boolean = true
    ) {
        val mediaType = if (selected.isVideo) MediaType.VIDEO else MediaType.AUDIO
        val queueItems = ownerItems.filter { it.isVideo == selected.isVideo }.mapNotNull { live ->
            val sources = live.sources.filter { it.url.isNotBlank() }
            if (sources.isEmpty()) return@mapNotNull null
            val artwork = live.thumb.takeIf { it.isNotBlank() }
            val media = PlayerMedia(
                id = "live_${live.id}",
                title = live.title,
                artist = live.owner?.name ?: context.getString(R.string.live_title),
                artwork = artwork,
                sources = sources,
                type = mediaType,
                contentType = ContentType.LIVE
            )
            PlaybackItem(
                id = media.id ?: return@mapNotNull null,
                title = live.title,
                artwork = artwork,
                artists = emptyList(),
                contentType = ContentType.LIVE,
                liveMedia = media,
                publicId = live.id
            )
        }
        if (queueItems.isEmpty()) return

        val selectedId = "live_${selected.id}"
        val selectedIndex = queueItems.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
        val ownerName = selected.owner?.name?.takeIf { it.isNotBlank() }
            ?: context.getString(if (selected.isVideo) R.string.live_video else R.string.live_audio)

        PlaybackManager.start(
            PlaybackSession(
                id = "live_${selected.owner?.id ?: "system"}_${mediaType.name.lowercase()}",
                title = ownerName,
                source = PlaybackSource.LIVE,
                items = queueItems,
                currentIndex = selectedIndex,
                mediaType = mediaType,
                autoPlay = autoPlay
            )
        )
        if (autoPlay) PlayerManager.resume() else PlayerManager.pause()

        if (selected.isVideo && launchFullscreen) {
            context.startActivity(Intent(context, VideoActivity::class.java))
        }
    }
}
