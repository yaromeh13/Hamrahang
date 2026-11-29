package ir.hamrahang.app.ui.home

import android.content.Context
import androidx.annotation.StringRes
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.entity.PlaylistEntity
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.domain.home.HomeFeedSection
import ir.hamrahang.tv.domain.video.Video
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.util.displayTitle

enum class CardStyle(val heightRatio: Float) {
    SQUARE(1f),
    CIRCLE(1f),
    WIDE(9f / 16f)
}

enum class LibraryCategory(
    val key: String,
    val sectionId: String,
    @StringRes val titleRes: Int,
    val iconRes: Int,
    val accentColor: Int
) {
    SONGS("songs", "home_favorite_songs", R.string.library_songs, R.drawable.ic_song, 0xFF315C75.toInt()),
    PODCASTS("podcasts", "home_favorite_podcasts", R.string.library_podcasts, R.drawable.ic_podcast, 0xFF315B50.toInt()),
    MUSIC_VIDEOS("music_videos", "home_favorite_musicvideos", R.string.library_music_videos, R.drawable.ic_video, 0xFF704044.toInt()),
    VIDEOS("videos", "home_favorite_videos", R.string.library_videos, R.drawable.ic_video, 0xFF40536D.toInt()),
    ARTISTS("artists", "home_favorite_artists", R.string.library_artists, R.drawable.ic_artist, 0xFF315C58.toInt()),
    PLAYLISTS("playlists", "home_favorite_playlists", R.string.library_playlists, R.drawable.ic_playlist, 0xFF514264.toInt()),
    // Keep these two last: portrait Home shows only the boxes before them.
    ALBUMS("albums", "home_favorite_albums", R.string.library_albums, R.drawable.ic_album, 0xFF6B5533.toInt()),
    CHANNELS("channels", "home_favorite_channels", R.string.library_channels, R.drawable.ic_nav_live, 0xFF6A3555.toInt())
}

data class HomeCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val image: String?,
    /** Null for items that cannot be played yet (artist, album, playlist). */
    val contentType: ContentType?,
    val artists: List<Artist> = emptyList(),
    val playCount: Long? = null
)

data class HomeSection(
    val id: String,
    val title: String,
    val source: PlaybackSource,
    val style: CardStyle,
    val cards: List<HomeCard>
)

fun HomeData.toUi(context: Context): List<HomeSection> = buildList {
    sections
        .filterNot { row -> LibraryCategory.entries.any { it.sectionId == row.sessionId } }
        .forEach { add(it.toUi(context)) }
    playlistSection(context, "home_playlists", R.string.your_playlists, playlists)?.let(::add)
    LibraryCategory.entries.forEach { category ->
        add(librarySection(category, context))
    }
}

/** Home shows at most 20 cards per saved collection; See All receives the full sections. */
fun HomeData.toHomePreview(context: Context): List<HomeSection> =
    toUi(context).mapNotNull { section ->
        if (LibraryCategory.entries.any { it.sectionId == section.id }) {
            section.copy(cards = section.cards.take(20))
                .takeIf { it.cards.isNotEmpty() }
        } else {
            section
        }
    }

private fun HomeData.librarySection(
    category: LibraryCategory,
    context: Context
): HomeSection {
    val feedSection = sections.firstOrNull { it.sessionId == category.sectionId }
    if (feedSection != null) return feedSection.toUi(context)

    val cards = when (category) {
        LibraryCategory.PLAYLISTS -> favoritePlaylists.map {
            HomeCard(it.localId, it.name, "", it.thumbnail, null)
        }
        LibraryCategory.CHANNELS -> liveChannels.map {
            HomeCard(
                it.id,
                it.title,
                it.owner?.name.orEmpty(),
                it.thumb.takeIf(String::isNotBlank),
                ContentType.LIVE
            )
        }
        else -> emptyList()
    }
    val titleRes = when (category) {
        LibraryCategory.SONGS -> R.string.section_favorite_songs
        LibraryCategory.PODCASTS -> R.string.section_favorite_podcasts
        LibraryCategory.MUSIC_VIDEOS -> R.string.section_favorite_musicvideos
        LibraryCategory.VIDEOS -> R.string.section_favorite_videos
        LibraryCategory.ARTISTS -> R.string.section_favorite_artists
        LibraryCategory.ALBUMS -> R.string.section_favorite_albums
        LibraryCategory.PLAYLISTS -> R.string.bookmarked_playlists
        LibraryCategory.CHANNELS -> R.string.section_followed_channels
    }
    val style = when (category) {
        LibraryCategory.MUSIC_VIDEOS, LibraryCategory.VIDEOS -> CardStyle.WIDE
        LibraryCategory.ARTISTS -> CardStyle.CIRCLE
        else -> CardStyle.SQUARE
    }
    return HomeSection(
        id = category.sectionId,
        title = context.getString(titleRes),
        source = PlaybackSource.HOME,
        style = style,
        cards = cards.distinctBy { it.id }
    )
}

private fun playlistSection(
    context: Context,
    id: String,
    @StringRes title: Int,
    items: List<PlaylistEntity>
): HomeSection? {
    if (items.isEmpty()) return null
    return HomeSection(
        id = id,
        title = context.getString(title),
        source = PlaybackSource.HOME,
        style = CardStyle.SQUARE,
        cards = items.map { HomeCard(it.localId, it.name, "", it.thumbnail, null) }
    )
}

private fun HomeFeedSection.toUi(context: Context): HomeSection {
    val style: CardStyle
    val cards: List<HomeCard>
    when (this) {
        is HomeFeedSection.Songs -> {
            style = CardStyle.SQUARE
            cards = items.map {
                HomeCard(
                    it.id, it.displayTitle(), names(it.artists), it.thumb,
                    ContentType.SONG, it.artists, it.meta?.ncp
                )
            }
        }
        is HomeFeedSection.Podcasts -> {
            style = CardStyle.SQUARE
            cards = items.map {
                HomeCard(
                    it.id, it.displayTitle(), names(it.artists), it.thumb,
                    ContentType.PODCAST, it.artists, it.meta?.ncp
                )
            }
        }
        is HomeFeedSection.Videos -> {
            style = CardStyle.WIDE
            cards = items.map { videoCard(it, ContentType.VIDEO) }
        }
        is HomeFeedSection.MusicVideos -> {
            style = CardStyle.WIDE
            cards = items.map { videoCard(it, ContentType.MUSICVIDEO) }
        }
        is HomeFeedSection.Artists -> {
            style = CardStyle.CIRCLE
            cards = items.map { HomeCard(it.id, it.displayTitle(), "", it.thumb, null) }
        }
        is HomeFeedSection.Albums -> {
            style = CardStyle.SQUARE
            cards = items.map { HomeCard(it.id, it.displayTitle(), "", it.thumb, null) }
        }
    }
    val titleRes = sectionTitle(sessionId)
    return HomeSection(
        id = sessionId,
        title = titleRes?.let { context.getString(it) } ?: title ?: sessionTitle,
        source = sessionSource,
        style = style,
        cards = cards
    )
}

private fun videoCard(video: Video, type: ContentType) = HomeCard(
    video.id, video.displayTitle(), names(video.artists), video.thumb,
    type, video.artists, video.meta?.ncp
)

private fun names(artists: List<Artist>): String =
    artists.joinToString(" - ") { it.displayTitle() }

/** Core section titles are English; translate the known ones. */
@StringRes
private fun sectionTitle(id: String): Int? = when (id) {
    "home_history_songs" -> R.string.section_history_songs
    "home_history_musicvideo" -> R.string.section_history_musicvideos
    "home_history_videos" -> R.string.section_history_videos
    "home_song" -> R.string.section_top_songs
    "home_musicvideo" -> R.string.section_musicvideos
    "home_videos" -> R.string.section_videos
    "home_artist" -> R.string.section_artists
    "home_favorite_musicvideos" -> R.string.section_favorite_musicvideos
    "home_favorite_songs" -> R.string.section_favorite_songs
    "home_favorite_podcasts" -> R.string.section_favorite_podcasts
    "home_favorite_artists" -> R.string.section_favorite_artists
    "home_favorite_videos" -> R.string.section_favorite_videos
    "home_favorite_albums" -> R.string.section_favorite_albums
    else -> null
}
