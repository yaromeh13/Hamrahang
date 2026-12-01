package ir.hamrahang.app.ui.player

import android.content.Context
import android.content.Intent
import android.widget.Toast
import ir.hamrahang.app.R
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerMedia
import ir.hamrahang.tv.player.PlayerManager

object PlaybackStarter {

    /** Plays the clicked card with the rest of its section as the queue. */
    fun open(
        context: Context,
        section: HomeSection,
        index: Int,
        launchVideoActivity: Boolean = true,
        autoPlay: Boolean = true
    ) {
        if (section.cards.getOrNull(index)?.contentType == null) {
            Toast.makeText(context, R.string.coming_soon, Toast.LENGTH_SHORT).show()
            return
        }
        val selectedCard = section.cards[index]
        val video = selectedCard.contentType in setOf(ContentType.VIDEO, ContentType.MUSICVIDEO) ||
            selectedCard.liveItem?.isVideo == true
        val items = section.cards.mapNotNull { card -> toPlaybackItem(card) }
        // The manager does not restart the item that is already loaded; resume it instead.
        val alreadyLoaded = PlayerManager.getCurrentMedia()?.id == items[index].id
        PlaybackManager.start(
            PlaybackSession(
                id = section.id,
                title = section.title,
                source = section.source,
                items = items,
                currentIndex = index,
                mediaType = if (video) MediaType.VIDEO else MediaType.AUDIO,
                autoPlay = autoPlay
            )
        )
        if (alreadyLoaded) {
            if (autoPlay) PlayerManager.resume() else PlayerManager.pause()
        }
        if (video && launchVideoActivity) context.startActivity(Intent(context, VideoActivity::class.java))

    }

    fun toPlaybackItem(card: ir.hamrahang.app.ui.home.HomeCard): PlaybackItem? {
        val contentType = card.contentType ?: return null
        val live = card.liveItem
        val liveMedia = live?.let {
            PlayerMedia(
                id = "live_${it.id}",
                title = it.title,
                artist = it.owner?.name.orEmpty(),
                artwork = it.thumb.takeIf(String::isNotBlank),
                sources = it.sources,
                type = if (it.isVideo) MediaType.VIDEO else MediaType.AUDIO,
                contentType = ContentType.LIVE
            )
        }
        return PlaybackItem(
            id = liveMedia?.id ?: card.id,
            title = card.title,
            artwork = card.image,
            artists = card.artists,
            contentType = contentType,
            playCount = card.playCount,
            publicId = live?.id,
            liveMedia = liveMedia
        )
    }
}
