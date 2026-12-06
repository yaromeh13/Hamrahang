package ir.hamrahang.tv.ui.library

import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.playback.PlaybackItem

data class TvLibraryCard(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val artwork: String? = null,
    val contentType: ContentType,
    val playbackItem: PlaybackItem? = null,
    val isVideoLive: Boolean = false,
    val playlistLocalId: String? = null,
    val isLoadMore: Boolean = false
)
