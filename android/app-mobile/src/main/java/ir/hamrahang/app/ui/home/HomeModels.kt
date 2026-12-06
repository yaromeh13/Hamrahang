package ir.hamrahang.app.ui.home

import android.content.Context
import androidx.annotation.StringRes
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.MediaMeta
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.entity.PlaylistEntity
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.domain.home.HomeFeedSection
import ir.hamrahang.tv.data.home.HomeFeedContent
import ir.hamrahang.tv.domain.video.Video
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.util.ImageResolver
import ir.hamrahang.tv.util.displayTitle

enum class CardStyle(val heightRatio: Float) {
    SQUARE(1f),
    CIRCLE(1f),
    WIDE(9f / 16f)
}

enum class LibraryCategory(
    val sectionId: String,
    @StringRes val titleRes: Int,
    val iconRes: Int,
    @androidx.annotation.ColorRes val accentColorRes: Int
) {
    SONGS("home_favorite_songs", ir.hamrahang.core.R.string.Songs, ir.hamrahang.core.R.drawable.ic_song, ir.hamrahang.core.R.color.library_shortcut_song),
    PODCASTS("home_favorite_podcasts", ir.hamrahang.core.R.string.Podcasts, ir.hamrahang.core.R.drawable.ic_podcast, ir.hamrahang.core.R.color.library_shortcut_podcast),
    MUSIC_VIDEOS("home_favorite_musicvideos", ir.hamrahang.core.R.string.Music_videos, ir.hamrahang.core.R.drawable.ic_music_video, ir.hamrahang.core.R.color.library_shortcut_music_video),
    VIDEOS("home_favorite_videos", ir.hamrahang.core.R.string.Videos, ir.hamrahang.core.R.drawable.ic_video, ir.hamrahang.core.R.color.library_shortcut_video),
    ARTISTS("home_favorite_artists", ir.hamrahang.core.R.string.Artists, ir.hamrahang.core.R.drawable.ic_artist, ir.hamrahang.core.R.color.library_shortcut_artist),
    PLAYLISTS("home_favorite_playlists", ir.hamrahang.core.R.string.Playlists, ir.hamrahang.core.R.drawable.ic_playlist, ir.hamrahang.core.R.color.library_shortcut_playlist),
    // Keep these two last: portrait Home shows only the boxes before them.
    ALBUMS("home_favorite_albums", ir.hamrahang.core.R.string.Albums, ir.hamrahang.core.R.drawable.ic_album, ir.hamrahang.core.R.color.library_shortcut_album),
    CHANNELS("home_favorite_channels", ir.hamrahang.core.R.string.Live, ir.hamrahang.core.R.drawable.ic_live, ir.hamrahang.core.R.color.library_shortcut_live)
}

data class HomeCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val image: String?,
    /** Null for items that cannot be played yet (artist, album, playlist). */
    val contentType: ContentType?,
    val artists: List<Artist> = emptyList(),
    val playCount: Long? = null,
    val liveItem: LiveItem? = null,
    /** Original one-based position in a mixed server feed, when applicable. */
    val feedPosition: Int? = null,
    /** Synthetic search continuation item; never treated as real media. */
    val isLoadMore: Boolean = false
)

data class HomeSection(
    val id: String,
    val title: String,
    val source: PlaybackSource,
    val style: CardStyle,
    val cards: List<HomeCard>
)

sealed interface DetailPlaybackQueue {
    data class Section(val section: HomeSection, val index: Int) : DetailPlaybackQueue
    data class Live(val selected: LiveItem, val ownerItems: List<LiveItem>) : DetailPlaybackQueue
}

/** Keeps the originating row queue while its selected item is shown in a detail page. */
object DetailPlaybackQueueStore {
    private val queues = java.util.concurrent.ConcurrentHashMap<String, DetailPlaybackQueue>()

    fun putSection(section: HomeSection, index: Int): String {
        val token = java.util.UUID.randomUUID().toString()
        queues[token] = DetailPlaybackQueue.Section(
            section = section,
            index = index.coerceIn(0, (section.cards.size - 1).coerceAtLeast(0))
        )
        return token
    }

    fun putLive(selected: LiveItem, ownerItems: List<LiveItem>): String {
        val token = java.util.UUID.randomUUID().toString()
        queues[token] = DetailPlaybackQueue.Live(selected, ownerItems.toList())
        return token
    }

    fun get(token: String?): DetailPlaybackQueue? = token?.let(queues::get)

    fun duplicate(token: String?): String? {
        val queue = get(token) ?: return null
        val copy = java.util.UUID.randomUUID().toString()
        queues[copy] = queue
        return copy
    }

    fun remove(token: String?) {
        if (!token.isNullOrBlank()) queues.remove(token)
    }
}

fun HomeData.toUi(context: Context): List<HomeSection> = buildList {
    if (promotedFeed.isNotEmpty()) {
        val promotedCards = promotedFeed.mapNotNull { entry ->
            when (val item = entry.content) {
                is HomeFeedContent.SongItem -> HomeCard(
                    item.value.id, item.value.displayTitle(), names(item.value.artists),
                    cardArtwork(item.value.meta, CardStyle.WIDE), ContentType.SONG, item.value.artists, item.value.meta?.ncp,
                    feedPosition = entry.position
                )
                is HomeFeedContent.PodcastItem -> HomeCard(
                    item.value.id, item.value.displayTitle(), names(item.value.artists),
                    cardArtwork(item.value.meta, CardStyle.WIDE), ContentType.PODCAST, item.value.artists, item.value.meta?.ncp,
                    feedPosition = entry.position
                )
                is HomeFeedContent.VideoItem -> videoCard(item.value, ContentType.VIDEO, CardStyle.WIDE).copy(feedPosition = entry.position)
                is HomeFeedContent.MusicVideoItem -> videoCard(item.value, ContentType.MUSICVIDEO, CardStyle.WIDE).copy(feedPosition = entry.position)
                is HomeFeedContent.AlbumItem -> HomeCard(
                    item.value.id, item.value.displayTitle(), "", cardArtwork(item.value.meta, CardStyle.WIDE), ContentType.ALBUM,
                    feedPosition = entry.position
                )
                null -> null
            }
        }
        if (promotedCards.isNotEmpty()) {
            add(
                HomeSection(
                    id = "home_promoted",
                    title = context.getString(ir.hamrahang.core.R.string.Promoted),
                    source = PlaybackSource.HOME,
                    style = CardStyle.WIDE,
                    cards = promotedCards
                )
            )
        }
    }
    sections
        .filterNot { row -> LibraryCategory.entries.any { it.sectionId == row.sessionId } }
        .forEach { add(it.toUi(context)) }
    playlistSection(context, "home_playlists", ir.hamrahang.core.R.string.Your_playlists, playlists)?.let(::add)
    LibraryCategory.entries.filterNot { it == LibraryCategory.CHANNELS }.forEach { category ->
        add(librarySection(category, context))
    }
    add(liveFavoriteSection(isVideo = true, context = context))
    add(liveFavoriteSection(isVideo = false, context = context))
}

/** Ordered favorites shown by the mobile Library tab. IDs stay identical to Home so See All can reuse its normal data path. */
fun HomeData.toLibrarySections(context: Context): List<HomeSection> {
    val sectionsById = toUi(context).associateBy { it.id }
    val orderedIds = listOf(
        LibraryCategory.PLAYLISTS.sectionId,
        LibraryCategory.SONGS.sectionId,
        LibraryCategory.PODCASTS.sectionId,
        FAVORITE_LIVE_RADIO_SECTION_ID,
        FAVORITE_LIVE_TV_SECTION_ID,
        LibraryCategory.MUSIC_VIDEOS.sectionId,
        LibraryCategory.VIDEOS.sectionId,
        LibraryCategory.ARTISTS.sectionId,
        LibraryCategory.ALBUMS.sectionId
    )
    return orderedIds.mapNotNull { sectionsById[it] }
        .filter { it.cards.isNotEmpty() }
}

/** Home shows at most this many cards in every section. See All and Library keep the full list. */
const val HOME_PREVIEW_CARD_LIMIT = 10

/** Home shows at most [HOME_PREVIEW_CARD_LIMIT] cards per section, including favorites. */
fun HomeData.toHomePreview(context: Context): List<HomeSection> =
    toUi(context).mapNotNull { section ->
        val preview = section.copy(cards = section.cards.take(HOME_PREVIEW_CARD_LIMIT))
        val savedCollection = LibraryCategory.entries.any { it.sectionId == section.id } ||
            section.id == FAVORITE_LIVE_TV_SECTION_ID ||
            section.id == FAVORITE_LIVE_RADIO_SECTION_ID
        if (savedCollection) preview.takeIf { it.cards.isNotEmpty() } else preview
    }

private fun HomeData.librarySection(
    category: LibraryCategory,
    context: Context
): HomeSection {
    val feedSection = sections.firstOrNull { it.sessionId == category.sectionId }
    if (feedSection != null) return feedSection.toUi(context)

    val cards = when (category) {
        LibraryCategory.PLAYLISTS -> favoritePlaylists.map {
            HomeCard(it.localId, it.name, "", it.thumbnail, ContentType.PLAYLIST)
        }
        LibraryCategory.CHANNELS -> liveChannels.map {
            HomeCard(
                it.id,
                it.title,
                it.owner?.takeIf { owner -> owner.id != 0L }?.name
                    ?: context.getString(if (it.isVideo) R.string.live_video else R.string.live_audio),
                cardArtwork(it.meta, if (it.isVideo) CardStyle.WIDE else CardStyle.SQUARE),
                ContentType.LIVE,
                liveItem = it
            )
        }
        else -> emptyList()
    }
    val titleRes = when (category) {
        LibraryCategory.SONGS -> ir.hamrahang.core.R.string.Favorite_songs
        LibraryCategory.PODCASTS -> ir.hamrahang.core.R.string.Favorite_podcasts
        LibraryCategory.MUSIC_VIDEOS -> ir.hamrahang.core.R.string.Favorite_musicvideos
        LibraryCategory.VIDEOS -> ir.hamrahang.core.R.string.Favorite_videos
        LibraryCategory.ARTISTS -> ir.hamrahang.core.R.string.Favorite_artists
        LibraryCategory.ALBUMS -> ir.hamrahang.core.R.string.Favorite_albums
        LibraryCategory.PLAYLISTS -> ir.hamrahang.core.R.string.Bookmarked_playlists
        LibraryCategory.CHANNELS -> ir.hamrahang.core.R.string.Followed_channels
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

const val FAVORITE_LIVE_TV_SECTION_ID = "home_favorite_live_tv"
const val FAVORITE_LIVE_RADIO_SECTION_ID = "home_favorite_live_radio"

/** Maps followed live channels to one media-type-specific mobile section. */
fun HomeData.liveFavoriteSection(isVideo: Boolean, context: Context): HomeSection =
    liveSection(
        context = context,
        id = if (isVideo) FAVORITE_LIVE_TV_SECTION_ID else FAVORITE_LIVE_RADIO_SECTION_ID,
        title = context.getString(
            if (isVideo) ir.hamrahang.core.R.string.Favorite_live_tv else ir.hamrahang.core.R.string.Favorite_live_radio
        ),
        source = PlaybackSource.LIVE,
        isVideo = isVideo,
        items = liveChannels.filter { it.isVideo == isVideo }
    )

/** Live channel cards: TV is wide, Radio is square. */
fun liveSection(
    context: Context,
    id: String,
    title: String,
    source: PlaybackSource,
    isVideo: Boolean,
    items: List<LiveItem>
): HomeSection = HomeSection(
    id = id,
    title = title,
    source = source,
    style = if (isVideo) CardStyle.WIDE else CardStyle.SQUARE,
    cards = items.map {
        HomeCard(
            id = it.id,
            title = it.title,
            subtitle = it.owner?.takeIf { owner -> owner.id != 0L }?.name
                ?: context.getString(if (it.isVideo) R.string.live_video else R.string.live_audio),
            image = cardArtwork(it.meta, if (it.isVideo) CardStyle.WIDE else CardStyle.SQUARE),
            contentType = ContentType.LIVE,
            liveItem = it
        )
    }
)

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
        cards = items.map { HomeCard(it.localId, it.name, "", it.thumbnail, ContentType.PLAYLIST) }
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
                    it.id, it.displayTitle(), names(it.artists), cardArtwork(it.meta, CardStyle.SQUARE),
                    ContentType.SONG, it.artists, it.meta?.ncp
                )
            }
        }
        is HomeFeedSection.Podcasts -> {
            style = CardStyle.SQUARE
            cards = items.map {
                HomeCard(
                    it.id, it.displayTitle(), names(it.artists), cardArtwork(it.meta, CardStyle.SQUARE),
                    ContentType.PODCAST, it.artists, it.meta?.ncp
                )
            }
        }
        is HomeFeedSection.Videos -> {
            style = CardStyle.WIDE
            cards = items.map { videoCard(it, ContentType.VIDEO, CardStyle.WIDE) }
        }
        is HomeFeedSection.MusicVideos -> {
            style = CardStyle.WIDE
            cards = items.map { videoCard(it, ContentType.MUSICVIDEO, CardStyle.WIDE) }
        }
        is HomeFeedSection.Artists -> {
            style = CardStyle.CIRCLE
            cards = items.map { HomeCard(it.id, it.displayTitle(), "", it.thumb, ContentType.ARTIST) }
        }
        is HomeFeedSection.Albums -> {
            style = CardStyle.SQUARE
            cards = items.map {
                HomeCard(it.id, it.displayTitle(), "", cardArtwork(it.meta, CardStyle.SQUARE), ContentType.ALBUM)
            }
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

private fun videoCard(video: Video, type: ContentType, style: CardStyle) = HomeCard(
    video.id, video.displayTitle(), names(video.artists), cardArtwork(video.meta, style),
    type, video.artists, video.meta?.ncp
)

/**
 * Select card artwork from the actual image ratio chosen by the section.
 * Keep this separate from Video.thumb/heroBackground so detail and player
 * artwork rules remain unchanged.
 */
private fun cardArtwork(meta: MediaMeta?, style: CardStyle): String? {
    val keys = when (style) {
        CardStyle.WIDE -> sequenceOf(meta?.tmv, meta?.tmb, meta?.cvr, meta?.art)
            .plus(meta?.gal.orEmpty().asSequence())
        CardStyle.SQUARE, CardStyle.CIRCLE -> sequenceOf(meta?.tmb)
    }
    val key = keys.firstOrNull { !it.isNullOrBlank() } ?: return null
    return ImageResolver.thumb(key).takeIf(String::isNotBlank)
}

private fun names(artists: List<Artist>): String =
    artists.joinToString(" - ") { it.displayTitle() }

/** Core section titles are English; translate the known ones. */
@StringRes
private fun sectionTitle(id: String): Int? = when (id) {
    "home_history_songs" -> ir.hamrahang.core.R.string.Recently_played
    "home_history_musicvideo" -> ir.hamrahang.core.R.string.Recently_played_musicvideos
    "home_history_videos" -> ir.hamrahang.core.R.string.Recently_played_videos
    "home_song" -> ir.hamrahang.core.R.string.Top_songs
    "home_latest_songs" -> ir.hamrahang.core.R.string.Latest_songs
    "home_latest_podcasts" -> ir.hamrahang.core.R.string.Latest_podcasts
    "home_musicvideo" -> ir.hamrahang.core.R.string.Music_videos
    "home_latest_musicvideos" -> ir.hamrahang.core.R.string.Latest_musicvideos
    "home_videos" -> ir.hamrahang.core.R.string.Videos
    "home_artist" -> ir.hamrahang.core.R.string.Artists
    "home_latest_albums" -> ir.hamrahang.core.R.string.Latest_albums
    "home_favorite_musicvideos" -> ir.hamrahang.core.R.string.Favorite_musicvideos
    "home_favorite_songs" -> ir.hamrahang.core.R.string.Favorite_songs
    "home_favorite_podcasts" -> ir.hamrahang.core.R.string.Favorite_podcasts
    "home_favorite_artists" -> ir.hamrahang.core.R.string.Favorite_artists
    "home_favorite_videos" -> ir.hamrahang.core.R.string.Favorite_videos
    "home_favorite_albums" -> ir.hamrahang.core.R.string.Favorite_albums
    else -> null
}
