package ir.hamrahang.app.ui.home

import androidx.annotation.DrawableRes
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.local.ContentType

/** Default cover art icons mirrored from the Android TV app. */
object CardPlaceholders {

    @DrawableRes
    fun forCard(section: HomeSection, card: HomeCard): Int {
        if (section.style == CardStyle.CIRCLE) return R.drawable.bg_placeholder_artist
        return when (card.contentType) {
            ContentType.SONG -> R.drawable.bg_placeholder_song
            ContentType.PODCAST -> R.drawable.bg_placeholder_podcast
            ContentType.MUSICVIDEO -> R.drawable.bg_placeholder_music_video
            ContentType.VIDEO -> R.drawable.bg_placeholder_video
            ContentType.LIVE -> if (card.liveItem?.isVideo == true) {
                R.drawable.bg_placeholder_live_tv
            } else {
                R.drawable.bg_placeholder_live_radio
            }
            ContentType.ALBUM -> R.drawable.bg_placeholder_album
            ContentType.PLAYLIST -> R.drawable.bg_placeholder_playlist
            ContentType.ARTIST -> R.drawable.bg_placeholder_artist
            null -> when (section.style) {
                CardStyle.WIDE -> R.drawable.bg_placeholder_video
                CardStyle.CIRCLE -> R.drawable.bg_placeholder_artist
                CardStyle.SQUARE -> R.drawable.bg_placeholder_song
            }
        }
    }
}
