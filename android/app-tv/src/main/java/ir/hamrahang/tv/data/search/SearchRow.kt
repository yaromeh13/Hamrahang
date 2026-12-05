package ir.hamrahang.tv.ui.search

import android.content.Context
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.search.SearchSection
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.ui.rows.ContentRow
import ir.hamrahang.tv.ui.rows.ContentRows

object SearchRows {
    fun build(data: List<SearchSection>, lives: List<LiveItem>, context: Context): List<ContentRow> {
        val rows = ContentRows {
            data.forEach { section ->
                when (section) {
                    is SearchSection.Songs -> songs(
                        items = section.items.take(5), title = context.getString(ir.hamrahang.core.R.string.Songs),
                        sessionId = "search_songs", sessionTitle = context.getString(ir.hamrahang.core.R.string.Songs),
                        sessionSource = PlaybackSource.SEARCH
                    )
                    is SearchSection.Artists -> artists(
                        items = section.items.take(5), title = context.getString(ir.hamrahang.core.R.string.Artists),
                        sessionId = "search_artists", sessionTitle = context.getString(ir.hamrahang.core.R.string.Artists),
                        sessionSource = PlaybackSource.SEARCH
                    )
                    is SearchSection.MusicVideos -> musicvideos(
                        items = section.items.take(4), title = context.getString(ir.hamrahang.core.R.string.Music_videos),
                        sessionId = "search_musicvideos", sessionTitle = context.getString(ir.hamrahang.core.R.string.Music_videos),
                        sessionSource = PlaybackSource.SEARCH
                    )
                    is SearchSection.Podcasts -> podcasts(
                        items = section.items.take(5), title = context.getString(ir.hamrahang.core.R.string.Podcasts),
                        sessionId = "search_podcasts", sessionTitle = context.getString(ir.hamrahang.core.R.string.Podcasts),
                        sessionSource = PlaybackSource.SEARCH
                    )
                    is SearchSection.Videos -> videos(
                        items = section.items.take(4), title = context.getString(ir.hamrahang.core.R.string.Videos),
                        sessionId = "search_videos", sessionTitle = context.getString(ir.hamrahang.core.R.string.Videos),
                        sessionSource = PlaybackSource.SEARCH
                    )
                    is SearchSection.Albums -> albums(
                        items = section.items.take(5), title = context.getString(ir.hamrahang.core.R.string.Albums),
                        sessionId = "search_albums", sessionTitle = context.getString(ir.hamrahang.core.R.string.Albums),
                        sessionSource = PlaybackSource.SEARCH
                    )
                }
            }
        }
        val liveRows = buildList {
            val tv = lives.filter { it.isVideo }
            if (tv.isNotEmpty()) add(ContentRow.Live(
                title = context.getString(ir.hamrahang.core.R.string.Live_tv), owner = null,
                items = tv.take(4), mediaType = MediaType.VIDEO, systemOwner = true, showHeader = true,
                sessionId = "search_live_tv", sessionTitle = context.getString(ir.hamrahang.core.R.string.Live_tv),
                sessionSource = PlaybackSource.SEARCH
            ))
            val radio = lives.filterNot { it.isVideo }
            if (radio.isNotEmpty()) add(ContentRow.Live(
                title = context.getString(ir.hamrahang.core.R.string.Live_radio), owner = null,
                items = radio.take(5), mediaType = MediaType.AUDIO, systemOwner = true, showHeader = true,
                sessionId = "search_live_radio", sessionTitle = context.getString(ir.hamrahang.core.R.string.Live_radio),
                sessionSource = PlaybackSource.SEARCH
            ))
        }
        return rows + liveRows
    }
}
