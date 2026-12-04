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
            MediaPlaceholderKey.SONG -> ir.hamrahang.core.R.drawable.bg_placeholder_song
            MediaPlaceholderKey.PODCAST -> ir.hamrahang.core.R.drawable.bg_placeholder_podcast
            MediaPlaceholderKey.MUSIC_VIDEO -> ir.hamrahang.core.R.drawable.bg_placeholder_music_video
            MediaPlaceholderKey.VIDEO -> ir.hamrahang.core.R.drawable.bg_placeholder_video
            MediaPlaceholderKey.ALBUM -> ir.hamrahang.core.R.drawable.bg_placeholder_album
            MediaPlaceholderKey.ARTIST -> ir.hamrahang.core.R.drawable.bg_placeholder_artist
            MediaPlaceholderKey.PLAYLIST -> ir.hamrahang.core.R.drawable.bg_placeholder_playlist
            MediaPlaceholderKey.LIVE_AUDIO -> ir.hamrahang.core.R.drawable.bg_placeholder_live_radio
            MediaPlaceholderKey.LIVE_VIDEO -> ir.hamrahang.core.R.drawable.bg_placeholder_live_tv
        }
}
