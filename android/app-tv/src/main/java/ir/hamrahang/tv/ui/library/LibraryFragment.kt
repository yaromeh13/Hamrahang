package ir.hamrahang.tv.ui.library

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.leanback.widget.BaseGridView
import androidx.leanback.widget.HorizontalGridView
import androidx.leanback.widget.VerticalGridView
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.R
import ir.hamrahang.tv.contract.Focusable
import ir.hamrahang.tv.data.home.HomeRepository
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.playlist.PlaylistRepository
import ir.hamrahang.tv.domain.home.HomeFeedSection
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerMedia
import ir.hamrahang.tv.ui.UiNavigator
import ir.hamrahang.tv.util.displayTitle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class TvLibraryCard(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val artwork: String? = null,
    val contentType: ContentType,
    val playbackItem: PlaybackItem? = null,
    val isVideoLive: Boolean = false,
    val playlistLocalId: String? = null
)

private enum class LibraryGroup {
    PLAYLISTS, SONGS, PODCASTS, LIVE_RADIO, LIVE_TV, MUSIC_VIDEOS, VIDEOS, ARTISTS, ALBUMS
}

class LibraryFragment : Fragment(R.layout.fragment_library), Focusable {

    private lateinit var tabs: HorizontalGridView
    private lateinit var grid: VerticalGridView
    private lateinit var empty: TextView
    private lateinit var tabsAdapter: LibraryTabAdapter
    private lateinit var gridAdapter: TvLibraryGridAdapter
    private var selectedGroup = LibraryGroup.PLAYLISTS
    private var currentColumnCount = 5
    private val gridHorizontalSpacingPx by lazy { (18 * resources.displayMetrics.density).toInt() }
    private var cardsByGroup: Map<LibraryGroup, List<TvLibraryCard>> = emptyMap()

    private val tabItems = listOf(
        LibraryTab(ir.hamrahang.core.R.string.Playlists, ir.hamrahang.core.R.drawable.ic_playlist, ir.hamrahang.core.R.color.library_shortcut_playlist),
        LibraryTab(ir.hamrahang.core.R.string.Songs, ir.hamrahang.core.R.drawable.ic_song, ir.hamrahang.core.R.color.library_shortcut_song),
        LibraryTab(ir.hamrahang.core.R.string.Podcasts, ir.hamrahang.core.R.drawable.ic_podcast, ir.hamrahang.core.R.color.library_shortcut_podcast),
        LibraryTab(ir.hamrahang.core.R.string.Live_radio, ir.hamrahang.core.R.drawable.ic_radio, ir.hamrahang.core.R.color.library_shortcut_live),
        LibraryTab(ir.hamrahang.core.R.string.Live_tv, ir.hamrahang.core.R.drawable.ic_tv, ir.hamrahang.core.R.color.library_shortcut_live),
        LibraryTab(ir.hamrahang.core.R.string.Music_videos, ir.hamrahang.core.R.drawable.ic_music_video, ir.hamrahang.core.R.color.library_shortcut_music_video),
        LibraryTab(ir.hamrahang.core.R.string.Videos, ir.hamrahang.core.R.drawable.ic_video, ir.hamrahang.core.R.color.library_shortcut_video),
        LibraryTab(ir.hamrahang.core.R.string.Artists, ir.hamrahang.core.R.drawable.ic_artist, ir.hamrahang.core.R.color.library_shortcut_artist),
        LibraryTab(ir.hamrahang.core.R.string.Albums, ir.hamrahang.core.R.drawable.ic_album, ir.hamrahang.core.R.color.library_shortcut_album)
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tabs = view.findViewById(R.id.libraryTabs)
        grid = view.findViewById(R.id.libraryGrid)
        empty = view.findViewById(R.id.libraryEmpty)

        tabs.setNumRows(1)
        tabs.setHorizontalSpacing((10 * resources.displayMetrics.density).toInt())
        tabs.setWindowAlignment(BaseGridView.WINDOW_ALIGN_NO_EDGE)
        tabs.setItemAlignmentOffset(0)
        tabs.setItemAlignmentOffsetPercent(50f)

        grid.setNumColumns(currentColumnCount)
        grid.setHorizontalSpacing(gridHorizontalSpacingPx)
        grid.setVerticalSpacing((24 * resources.displayMetrics.density).toInt())
        grid.setWindowAlignment(BaseGridView.WINDOW_ALIGN_NO_EDGE)
        grid.setItemAlignmentOffset(0)
        grid.setItemAlignmentOffsetPercent(0f)
        grid.setWindowAlignmentOffset(0)
        grid.setWindowAlignmentOffsetPercent(0f)
        // Let Leanback's focused/zoomed card draw beyond its grid cell, as Home rows do.
        grid.clipChildren = false
        grid.clipToPadding = false

        gridAdapter = TvLibraryGridAdapter(
            onClick = ::openCard,
            onFocus = { card -> ir.hamrahang.tv.player.BackgroundManager.set(card.artwork) },
            onNavigateUp = ::focusSelectedTab,
            isFirstRowPosition = { position -> position in 0 until currentColumnCount }
        )
        grid.adapter = gridAdapter

        tabsAdapter = LibraryTabAdapter(
            items = tabItems,
            onSelected = { position ->
                selectedGroup = LibraryGroup.values()[position]
                renderSelectedGroup()
            },
            onMoveDown = ::focusFirstCard
        )
        tabs.adapter = tabsAdapter

        viewLifecycleOwner.lifecycleScope.launch { loadLibrary() }
    }

    private suspend fun loadLibrary() {
        val home = HomeRepository()
        val playlistRepository = PlaylistRepository(requireContext())

        val songs = runCatching {
            (home.observeFavoriteSongsRow().first() as? HomeFeedSection.Songs)?.items.orEmpty()
        }.getOrDefault(emptyList()).map { item ->
            TvLibraryCard(item.id, item.displayTitle(), item.artists.joinToString(" • ") { it.displayTitle() },
                item.thumb, ContentType.SONG,
                PlaybackItem(item.id, item.displayTitle(), item.thumb, item.artists, ContentType.SONG, item.meta?.ncp))
        }

        val podcasts = runCatching {
            (home.observeFavoritePodcastsRow().first() as? HomeFeedSection.Podcasts)?.items.orEmpty()
        }.getOrDefault(emptyList()).map { item ->
            TvLibraryCard(item.id, item.displayTitle(), item.artists.joinToString(" • ") { it.displayTitle() },
                item.thumb, ContentType.PODCAST,
                PlaybackItem(item.id, item.displayTitle(), item.thumb, item.artists, ContentType.PODCAST, item.meta?.ncp))
        }

        val musicVideos = runCatching {
            (home.observeFavoriteMusicVideosRow().first() as? HomeFeedSection.MusicVideos)?.items.orEmpty()
        }.getOrDefault(emptyList()).map { item ->
            TvLibraryCard(item.id, item.displayTitle(), item.artists.joinToString(" • ") { it.displayTitle() },
                item.thumb, ContentType.MUSICVIDEO,
                PlaybackItem(item.id, item.displayTitle(), item.thumb, item.artists, ContentType.MUSICVIDEO, item.meta?.ncp))
        }

        val videos = runCatching {
            (home.observeFavoriteVideosRow().first() as? HomeFeedSection.Videos)?.items.orEmpty()
        }.getOrDefault(emptyList()).map { item ->
            TvLibraryCard(item.id, item.displayTitle(), item.artists.joinToString(" • ") { it.displayTitle() },
                item.thumb, ContentType.VIDEO,
                PlaybackItem(item.id, item.displayTitle(), item.thumb, item.artists, ContentType.VIDEO, item.meta?.ncp))
        }

        val artists = runCatching {
            (home.observeFavoriteArtistsRow().first() as? HomeFeedSection.Artists)?.items.orEmpty()
        }.getOrDefault(emptyList()).map { item ->
            TvLibraryCard(item.id, item.displayTitle(), artwork = item.thumb, contentType = ContentType.ARTIST)
        }

        val albums = runCatching {
            (home.observeFavoriteAlbumsRow().first() as? HomeFeedSection.Albums)?.items.orEmpty()
        }.getOrDefault(emptyList()).map { item ->
            TvLibraryCard(item.id, item.displayTitle(), artwork = item.thumb, contentType = ContentType.ALBUM)
        }

        val playlists = runCatching {
            playlistRepository.refreshFromServer()
            val favoriteIds = FavoriteManager.observeFavorites(ContentType.PLAYLIST).first()
                .map { it.mediaId.toString() }
            playlistRepository.getFavoritePlaylists(favoriteIds)
        }.getOrDefault(emptyList()).map { item ->
            TvLibraryCard(
                id = item.remoteId ?: item.localId,
                title = item.name,
                subtitle = "${item.itemCount} items",
                artwork = item.thumbnail,
                contentType = ContentType.PLAYLIST,
                playlistLocalId = item.localId
            )
        }

        val liveIds = runCatching {
            FavoriteManager.observeFavorites(ContentType.LIVE).first().map { it.mediaId.toString() }
        }.getOrDefault(emptyList())
        val liveItems = runCatching { LiveRepository().resolveByIds(liveIds) }.getOrDefault(emptyList())
        val liveRadio = liveItems.filterNot { it.isVideo }.map(::liveCard)
        val liveTv = liveItems.filter { it.isVideo }.map(::liveCard)

        if (!isAdded) return
        cardsByGroup = mapOf(
            LibraryGroup.SONGS to songs,
            LibraryGroup.PODCASTS to podcasts,
            LibraryGroup.PLAYLISTS to playlists,
            LibraryGroup.LIVE_RADIO to liveRadio,
            LibraryGroup.LIVE_TV to liveTv,
            LibraryGroup.MUSIC_VIDEOS to musicVideos,
            LibraryGroup.VIDEOS to videos,
            LibraryGroup.ARTISTS to artists,
            LibraryGroup.ALBUMS to albums
        )
        renderSelectedGroup()
        tabs.post {
            if (isAdded && tabsAdapter.itemCount > 0) tabs.setSelectedPosition(tabsAdapter.selectedPosition)
        }
    }

    private fun liveCard(item: LiveItem): TvLibraryCard {
        val mediaType = if (item.isVideo) MediaType.VIDEO else MediaType.AUDIO
        val sources = item.sources.filter { it.url.isNotBlank() }
        val media = PlayerMedia(
            id = "live_${item.id}",
            title = item.title,
            artist = item.owner?.name ?: "Live",
            artwork = item.thumb.takeIf { it.isNotBlank() },
            sources = sources,
            type = mediaType,
            contentType = ContentType.LIVE
        )
        val playbackItem = PlaybackItem(
            id = media.id ?: "live_${item.id}",
            title = item.title,
            artwork = item.thumb,
            artists = emptyList(),
            contentType = ContentType.LIVE,
            liveMedia = media,
            publicId = item.id
        )
        return TvLibraryCard(
            id = item.id, title = item.title, subtitle = item.owner?.name.orEmpty(),
            artwork = item.thumb, contentType = ContentType.LIVE,
            playbackItem = playbackItem, isVideoLive = item.isVideo
        )
    }

    private fun renderSelectedGroup() {
        val cards = cardsByGroup[selectedGroup].orEmpty()
        currentColumnCount = if (selectedGroup in setOf(
                LibraryGroup.LIVE_TV, LibraryGroup.MUSIC_VIDEOS, LibraryGroup.VIDEOS
            )
        ) 4 else 5
        grid.setNumColumns(currentColumnCount)
        gridAdapter.setWideCardWidth(null)
        grid.post {
            if (!isAdded || !::gridAdapter.isInitialized) return@post
            val availableWidth = grid.width - grid.paddingLeft - grid.paddingRight -
                gridHorizontalSpacingPx * (currentColumnCount - 1)
            val cardWidth = (availableWidth / currentColumnCount).coerceAtLeast(1)
            gridAdapter.setWideCardWidth(cardWidth)
        }
        gridAdapter.submit(cards)
        grid.scrollToPosition(0)
        empty.visibility = if (cards.isEmpty()) View.VISIBLE else View.GONE
        grid.visibility = if (cards.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun focusSelectedTab() {
        tabs.post {
            tabs.findViewHolderForAdapterPosition(tabsAdapter.selectedPosition)?.itemView?.requestFocus()
        }
    }

    private fun focusFirstCard() {
        if (gridAdapter.itemCount == 0) return
        grid.post {
            grid.setSelectedPosition(0)
            grid.post { grid.findViewHolderForAdapterPosition(0)?.itemView?.requestFocus() }
        }
    }

    private fun openCard(card: TvLibraryCard, position: Int) {
        when (card.contentType) {
            ContentType.PLAYLIST -> card.playlistLocalId?.let(UiNavigator::openPlaylist)
            ContentType.ARTIST -> UiNavigator.openArtistById(card.id)
            ContentType.ALBUM -> UiNavigator.openMediaDetail(ContentType.ALBUM, card.id)
            else -> {
                val cards = cardsByGroup[selectedGroup].orEmpty()
                val queue = cards.mapNotNull { it.playbackItem }
                val currentQueueIndex = cards.take(position).count { it.playbackItem != null }
                val mediaType = if (card.contentType == ContentType.VIDEO ||
                    card.contentType == ContentType.MUSICVIDEO || card.isVideoLive
                ) MediaType.VIDEO else MediaType.AUDIO
                val session = queue.takeIf { it.isNotEmpty() }?.let {
                    PlaybackSession(
                        id = "library_${selectedGroup.name.lowercase()}",
                        title = getString(tabItems[selectedGroup.ordinal].titleRes),
                        source = PlaybackSource.FAVORITES,
                        items = it,
                        currentIndex = currentQueueIndex.coerceIn(it.indices),
                        mediaType = mediaType
                    )
                }
                UiNavigator.openMediaDetail(card.contentType, card.id, session)
            }
        }
    }

    override fun requestInitialFocus() {
        if (!::tabsAdapter.isInitialized) return
        tabs.post {
            tabs.setSelectedPosition(tabsAdapter.selectedPosition)
            tabs.post {
                tabs.findViewHolderForAdapterPosition(tabsAdapter.selectedPosition)?.itemView?.requestFocus()
                    ?: tabs.requestFocus()
            }
        }
    }

    override fun onDestroyView() {
        if (::grid.isInitialized) grid.adapter = null
        if (::tabs.isInitialized) tabs.adapter = null
        super.onDestroyView()
    }
}

private class TvLibraryGridAdapter(
    private val onClick: (TvLibraryCard, Int) -> Unit,
    private val onFocus: (TvLibraryCard) -> Unit,
    private val onNavigateUp: () -> Unit,
    private val isFirstRowPosition: (Int) -> Boolean
) : RecyclerView.Adapter<TvLibraryGridAdapter.Holder>() {

    private var items: List<TvLibraryCard> = emptyList()
    private var wideCardWidthPx: Int? = null

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        init {
            itemView.setOnFocusChangeListener { _, focused ->
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    TvMediaCard.setFocused(itemView, focused)
                    if (focused) onFocus(items[position])
                }
            }
            itemView.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN &&
                    keyCode == KeyEvent.KEYCODE_DPAD_UP &&
                    isFirstRowPosition(bindingAdapterPosition)
                ) {
                    onNavigateUp()
                    true
                } else false
            }
            itemView.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onClick(items[position], position)
            }
        }
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): Holder =
        Holder(android.view.LayoutInflater.from(parent.context).inflate(R.layout.item_tv_media_card, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        TvMediaCard.bind(holder.itemView, items[position], holder.itemView.hasFocus(), wideCardWidthPx)
    }

    override fun getItemCount(): Int = items.size

    fun setWideCardWidth(widthPx: Int?) {
        if (wideCardWidthPx == widthPx) return
        wideCardWidthPx = widthPx
        notifyDataSetChanged()
    }

    fun submit(newItems: List<TvLibraryCard>) {
        items = newItems
        notifyDataSetChanged()
    }
}
