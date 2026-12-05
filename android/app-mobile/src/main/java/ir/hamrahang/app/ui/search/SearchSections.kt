package ir.hamrahang.app.ui.search

import android.content.Context
import ir.hamrahang.app.R
import ir.hamrahang.app.ui.home.CardStyle
import ir.hamrahang.app.ui.home.HomeCard
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.app.ui.home.liveSection
import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.artist.ArtistDto
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.podcast.PodcastDto
import ir.hamrahang.tv.data.video.VideoDto
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.util.ImageResolver

const val SEARCH_SONGS_SECTION_ID = "mobile_search_song"
const val SEARCH_PODCASTS_SECTION_ID = "mobile_search_podcast"
const val SEARCH_LIVE_TV_SECTION_ID = "mobile_search_live_tv"
const val SEARCH_LIVE_RADIO_SECTION_ID = "mobile_search_live_radio"

/** One search result category: its tab label and its complete list. */
data class SearchCategory(val tabTitle: Int, val section: HomeSection)

/** Categories in tab order; empty ones are left out. */
fun SearchState.toCategories(context: Context): List<SearchCategory> = buildList {
    fun addCategory(tab: Int, id: String, title: Int, style: CardStyle, cards: List<HomeCard>) {
        if (cards.isEmpty()) return
        add(
            SearchCategory(
                tab,
                HomeSection(
                    id = id,
                    title = context.getString(title),
                    source = PlaybackSource.SEARCH,
                    style = style,
                    cards = cards
                )
            )
        )
    }
    data?.let { found ->
        addCategory(
            R.string.search_tab_tracks, SEARCH_SONGS_SECTION_ID, R.string.library_songs,
            CardStyle.SQUARE, found.songs.orEmpty().mapNotNull { it.toCard(ContentType.SONG) }
        )
        addCategory(
            R.string.search_tab_artists, "mobile_search_artist", ir.hamrahang.core.R.string.Artists,
            CardStyle.CIRCLE, found.artists.orEmpty().mapNotNull { it.toCard() }
        )
        addCategory(
            R.string.search_tab_music_videos, "mobile_search_musicvideo", ir.hamrahang.core.R.string.Music_videos,
            CardStyle.WIDE, found.musicvideos.orEmpty().mapNotNull { it.toCard(ContentType.MUSICVIDEO) }
        )
        addCategory(
            R.string.search_tab_podcasts, SEARCH_PODCASTS_SECTION_ID, R.string.library_podcasts,
            CardStyle.SQUARE, found.podcasts.orEmpty().mapNotNull { it.toCard() }
        )
        addCategory(
            R.string.search_tab_videos, "mobile_search_video", ir.hamrahang.core.R.string.Videos,
            CardStyle.WIDE, found.videos.orEmpty().mapNotNull { it.toCard(ContentType.VIDEO) }
        )
        addCategory(
            R.string.search_tab_albums, "mobile_search_album", R.string.library_albums,
            CardStyle.SQUARE, found.albums.orEmpty().mapNotNull { it.toCard() }
        )
    }
    listOf(true, false).forEach { isVideo ->
        val channels = lives.filter { it.isVideo == isVideo }
        if (channels.isEmpty()) return@forEach
        val tab = if (isVideo) R.string.search_tab_tv else R.string.search_tab_radio
        add(
            SearchCategory(
                tab,
                liveSection(
                    context = context,
                    id = if (isVideo) SEARCH_LIVE_TV_SECTION_ID else SEARCH_LIVE_RADIO_SECTION_ID,
                    title = context.getString(tab),
                    source = PlaybackSource.SEARCH,
                    isVideo = isVideo,
                    items = channels
                )
            )
        )
    }
}

private fun SongDto.toCard(type: ContentType): HomeCard? {
    val id = id?.takeIf(String::isNotBlank) ?: return null
    val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
    val artistsText = artists.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) ?: it.names?.values?.firstOrNull() }
        .joinToString(" · ")
    val image = if (type == ContentType.PODCAST) ImageResolver.podcast(meta) else ImageResolver.song(meta)
    return HomeCard(id, title.ifBlank { id }, artistsText, image, type, playCount = meta?.ncp)
}

private fun PodcastDto.toCard(): HomeCard? {
    val id = id?.takeIf(String::isNotBlank) ?: return null
    val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
    val artistsText = artists.orEmpty().mapNotNull {
        it.name?.takeIf(String::isNotBlank) ?: it.names?.values?.firstOrNull()
    }.joinToString(" · ")
    return HomeCard(
        id, title.ifBlank { id }, artistsText, ImageResolver.podcast(meta),
        ContentType.PODCAST, playCount = meta?.ncp
    )
}

private fun ArtistDto.toCard(): HomeCard? {
    val id = id.takeIf(String::isNotBlank) ?: return null
    val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
    return HomeCard(id, title.ifBlank { id }, "", ImageResolver.artist(meta), ContentType.ARTIST)
}

private fun AlbumDto.toCard(): HomeCard? {
    val id = id.takeIf(String::isNotBlank) ?: return null
    val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
    val artistsText = artists.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) ?: it.names?.values?.firstOrNull() }
        .joinToString(" · ")
    return HomeCard(id, title.ifBlank { id }, artistsText, ImageResolver.album(meta), ContentType.ALBUM)
}

private fun VideoDto.toCard(type: ContentType): HomeCard? {
    val id = id?.takeIf(String::isNotBlank) ?: return null
    val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
    val artistsText = artists.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) ?: it.names?.values?.firstOrNull() }
        .joinToString(" · ")
    val image = if (type == ContentType.MUSICVIDEO) ImageResolver.musicVideo(meta) else ImageResolver.video(meta)
    return HomeCard(id, title.ifBlank { id }, artistsText, image, type, playCount = meta?.ncp)
}
