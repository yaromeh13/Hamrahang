package ir.hamrahang.tv.util

import androidx.annotation.DrawableRes
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.MediaPlaceholderKey
import ir.hamrahang.tv.data.local.toMediaPlaceholderKey

/** TV resource renderer for the shared Core placeholder contract. */
object TvMediaPlaceholders {
    @DrawableRes
    fun forContent(type: ContentType, isVideoLive: Boolean = false): Int =
        when (type.toMediaPlaceholderKey(isVideoLive)) {
            MediaPlaceholderKey.SONG -> R.drawable.bg_placeholder_song
            MediaPlaceholderKey.PODCAST -> R.drawable.bg_placeholder_podcast
            MediaPlaceholderKey.MUSIC_VIDEO -> R.drawable.bg_placeholder_music_video
            MediaPlaceholderKey.VIDEO -> R.drawable.bg_placeholder_video
            MediaPlaceholderKey.ALBUM -> R.drawable.bg_placeholder_album
            MediaPlaceholderKey.ARTIST -> R.drawable.bg_placeholder_artist
            MediaPlaceholderKey.PLAYLIST -> R.drawable.bg_placeholder_playlist
            MediaPlaceholderKey.LIVE_AUDIO -> R.drawable.bg_placeholder_live_radio
            MediaPlaceholderKey.LIVE_VIDEO -> R.drawable.bg_placeholder_live_tv
        }
}
