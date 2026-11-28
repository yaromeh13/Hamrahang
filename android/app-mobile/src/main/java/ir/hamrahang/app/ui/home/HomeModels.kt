package ir.hamrahang.app.ui.home

import android.content.Context
import androidx.annotation.StringRes
import ir.hamrahang.app.R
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
    @StringRes val titleRes: Int,
    val iconRes: Int,
    val accentColor: Int
) {
    SONGS("songs", R.string.library_songs, R.drawable.ic_song, 0xFF315C75.toInt()),
    PODCASTS("podcasts", R.string.library_podcasts, R.drawable.ic_queue_music, 0xFF315B50.toInt()),
    MUSIC_VIDEOS("music_videos", R.string.library_music_videos, R.drawable.ic_video, 0xFF704044.toInt()),
    VIDEOS("videos", R.string.library_videos, R.drawable.ic_fullscreen, 0xFF40536D.toInt()),
    ARTISTS("artists", R.string.library_artists, R.drawable.ic_artist, 0xFF315C58.toInt()),
    PLAYLISTS("playlists", R.string.library_playlists, R.drawable.ic_playlist, 0xFF514264.toInt());

    companion object {
        fun fromKey(key: String?): LibraryCategory? = entries.firstOrNull { it.key == key }
    }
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
    sections.forEach { add(it.toUi(context)) }
    playlistSection(context, "home_playlists", R.string.your_playlists, playlists)?.let(::add)
    playlistSection(
        context, "home_favorite_playlists", R.string.bookmarked_playlists, favoritePlaylists
    )?.let(::add)
}

/** Collects the user's content into one dedicated Library destination. */
fun HomeData.toLibrarySection(category: LibraryCategory, context: Context): HomeSection {
    val allSections = toUi(context)
    val cards = when (category) {
        LibraryCategory.SONGS -> allSections.flatMap { it.cards }
            .filter { it.contentType == ContentType.SONG }
        LibraryCategory.PODCASTS -> allSections.flatMap { it.cards }
            .filter { it.contentType == ContentType.PODCAST }
        LibraryCategory.MUSIC_VIDEOS -> allSections.flatMap { it.cards }
            .filter { it.contentType == ContentType.MUSICVIDEO }
        LibraryCategory.VIDEOS -> allSections.flatMap { it.cards }
            .filter { it.contentType == ContentType.VIDEO }
        LibraryCategory.ARTISTS -> allSections.flatMap { it.cards }
            .filter { it.contentType == null && it.image != null }
                .filter { card -> allSections.any { section ->
                    section.style == CardStyle.CIRCLE && section.cards.any { it.id == card.id }
                } }
        LibraryCategory.PLAYLISTS -> allSections
            .filter { it.id == "home_playlists" || it.id == "home_favorite_playlists" }
            .flatMap { it.cards }
    }.distinctBy { it.id }

    val style = when (category) {
        LibraryCategory.MUSIC_VIDEOS, LibraryCategory.VIDEOS -> CardStyle.WIDE
        LibraryCategory.ARTISTS -> CardStyle.CIRCLE
        else -> CardStyle.SQUARE
    }
    return HomeSection(
        id = "library_${category.key}",
        title = context.getString(category.titleRes),
        source = PlaybackSource.HOME,
        style = style,
        cards = cards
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
