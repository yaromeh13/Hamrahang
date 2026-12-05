package ir.hamrahang.tv.ui.rows

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.leanback.widget.BaseGridView
import androidx.leanback.widget.HorizontalGridView
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.domain.hero.HeroContent
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.ui.*
import ir.hamrahang.tv.util.CardHeightCache
import ir.hamrahang.tv.util.displayTitle

class ContentRowsAdapter(
    private var rows: List<ContentRow>,
    private val onHeroFocus: (HeroContent) -> Unit = {},
    private val onBackgroundChange: (String?) -> Unit = {},
    private val onItemClick: (UiClickEvent) -> Unit = {},
    private val onNavigateUp: (() -> Unit)? = null,
    private val onNavigateLeft: (() -> Unit)? = null,
    private val onLiveItemClick: ((LiveItem, List<LiveItem>) -> Unit)? = null,
    private val onLiveItemFocus: ((LiveItem) -> Unit)? = null,
    private val maxItemsForRow: ((ContentRow) -> Int?)? = null
) : RecyclerView.Adapter<ContentRowsAdapter.RowVH>() {

    inner class RowVH(view: View) : RecyclerView.ViewHolder(view) {
        private val header = view.findViewById<View>(R.id.rowHeader)
        private val headerIcon = view.findViewById<ImageView>(R.id.rowIcon)
        private val title = view.findViewById<TextView>(R.id.rowTitle)
        private val recycler = view.findViewById<HorizontalGridView>(R.id.horizontalRecycler)

        fun bind(row: ContentRow) {
            val liveRow = row as? ContentRow.Live
            val showHeader = !row.title.isNullOrBlank() && (liveRow == null || liveRow.showHeader)
            header.visibility = if (showHeader) View.VISIBLE else View.GONE
            headerIcon.visibility = if (liveRow?.showHeader == true) View.VISIBLE else View.GONE
            title.visibility = if (row.title.isNullOrBlank() || (liveRow != null && !liveRow.showHeader)) View.GONE else View.VISIBLE
            if (liveRow != null && liveRow.showHeader) {
                title.text = liveRow.title
                val params = title.layoutParams as android.widget.LinearLayout.LayoutParams
                params.marginStart = (10 * itemView.resources.displayMetrics.density).toInt()
                title.layoutParams = params
                if (liveRow.systemOwner) {
                    com.bumptech.glide.Glide.with(headerIcon.context).clear(headerIcon)
                    headerIcon.scaleType = ImageView.ScaleType.CENTER_INSIDE
                    headerIcon.setImageResource(ir.hamrahang.core.R.drawable.ic_live)
                } else {
                    headerIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                    ir.hamrahang.tv.util.TvImageLoader.request(
                        headerIcon,
                        ir.hamrahang.tv.util.ImageResolver.owner(liveRow.owner),
                        ir.hamrahang.core.R.drawable.ic_live
                    ).centerCrop().into(headerIcon)
                }
            } else {
                com.bumptech.glide.Glide.with(headerIcon.context).clear(headerIcon)
                headerIcon.setImageDrawable(null)
                val params = title.layoutParams as android.widget.LinearLayout.LayoutParams
                params.marginStart = 0
                title.layoutParams = params
            }
            if (row.title.isNullOrBlank()) {
                title.visibility = View.GONE
                val compactPadding = 0
                itemView.setPadding(
                    itemView.paddingLeft,
                    compactPadding,
                    itemView.paddingRight,
                    compactPadding
                )
            } else {
                title.visibility = View.VISIBLE
                if (liveRow == null) title.text = localizedRowTitle(row, itemView.context)
                val rowPadding = itemView.resources.getDimensionPixelSize(R.dimen._18dp)
                itemView.setPadding(
                    itemView.paddingLeft,
                    rowPadding,
                    itemView.paddingRight,
                    rowPadding
                )
            }

            recycler.setNumRows(1)
            recycler.setHorizontalSpacing(0)

            // Keep equal 8dp spacing at both ends of the horizontal row.
            val edgePadding = itemView.resources.getDimensionPixelSize(R.dimen.content_edge_spacing)
            recycler.setPaddingRelative(
                recycler.paddingStart,
                recycler.paddingTop,
                edgePadding,
                recycler.paddingBottom
            )

            // Align the first and last cards to the padded viewport edges.
            recycler.setWindowAlignment(BaseGridView.WINDOW_ALIGN_BOTH_EDGE)
            recycler.setWindowAlignmentOffset(0)
            recycler.setWindowAlignmentOffsetPercent(50f)
            recycler.setItemAlignmentOffset(0)
            recycler.setItemAlignmentOffsetPercent(50f)

            var fixedCardHeight: Int? = null
            val cardLayoutRes = when (row) {
                is ContentRow.Promoted -> {
                    recycler.adapter = PromotedAdapter(
                        items = visibleItems(row, row.items),
                        onFocus = { heroContent, artwork ->
                            onBackgroundChange(artwork)
                            onHeroFocus(heroContent)
                        },
                        onClick = onItemClick
                    )
                    PromotedAdapter.ITEM_LAYOUT_RES
                }

                is ContentRow.Songs -> {
                    recycler.adapter = SongAdapter(
                        items = visibleItems(row, row.items),
                        onNavigateUp = onNavigateUp,
                        onNavigateLeft = onNavigateLeft,
                        onFocus = { item ->
                            onBackgroundChange(item.heroBackground)
                            onHeroFocus(HeroContent.SongHero(item))
                        },
                        onClick = { item, index ->
                            val session = PlaybackSession(
                                id = row.sessionId,
                                title = localizedSessionTitle(row, itemView.context),
                                source = row.sessionSource,
                                items = row.items.map { song ->
                                    PlaybackItem(
                                        id = song.id,
                                        title = song.displayTitle(),
                                        artwork = song.thumb,
                                        artists = song.artists,
                                        contentType = ContentType.SONG,
                                        playCount = song.meta?.ncp
                                    )
                                },
                                currentIndex = index,
                                mediaType = MediaType.AUDIO
                            )
                            onItemClick(UiClickEvent.SongClick(item, session))
                        }
                    )
                    SongAdapter.ITEM_LAYOUT_RES
                }

                is ContentRow.Podcasts -> {
                    recycler.adapter = PodcastAdapter(
                        items = visibleItems(row, row.items),
                        onFocus = { item ->
                            onBackgroundChange(item.heroBackground)
                            onHeroFocus(HeroContent.PodcastHero(item))
                        },
                        onClick = { item, index ->
                            val session = PlaybackSession(
                                id = row.sessionId,
                                title = localizedSessionTitle(row, itemView.context),
                                source = row.sessionSource,
                                items = row.items.map { podcast ->
                                    PlaybackItem(
                                        id = podcast.id,
                                        title = podcast.displayTitle(),
                                        artwork = podcast.thumb,
                                        artists = podcast.artists,
                                        contentType = ContentType.PODCAST,
                                        playCount = podcast.meta?.ncp
                                    )
                                },
                                currentIndex = index,
                                mediaType = MediaType.AUDIO
                            )
                            onItemClick(UiClickEvent.PodcastClick(item, session))
                        }
                    )
                    PodcastAdapter.ITEM_LAYOUT_RES
                }

                is ContentRow.Videos -> {
                    recycler.adapter = VideoAdapter(
                        items = visibleItems(row, row.items),
                        onFocus = { item ->
                            onBackgroundChange(item.heroBackground)
                            onHeroFocus(HeroContent.VideoHero(item))
                        },
                        onClick = { item, index ->
                            val session = PlaybackSession(
                                id = row.sessionId,
                                title = localizedSessionTitle(row, itemView.context),
                                source = row.sessionSource,
                                items = row.items.map { video ->
                                    PlaybackItem(
                                        id = video.id,
                                        title = video.displayTitle(),
                                        artwork = video.thumb,
                                        artists = video.artists,
                                        contentType = ContentType.VIDEO,
                                        playCount = video.meta?.ncp
                                    )
                                },
                                currentIndex = index,
                                mediaType = MediaType.VIDEO
                            )
                            onItemClick(UiClickEvent.VideoClick(item, session))
                        }
                    )
                    VideoAdapter.ITEM_LAYOUT_RES
                }

                is ContentRow.MusicVideos -> {
                    recycler.adapter = VideoAdapter(
                        items = visibleItems(row, row.items),
                        onFocus = { item ->
                            onBackgroundChange(item.heroBackground)
                            onHeroFocus(HeroContent.MusicVideoHero(item))
                        },
                        onClick = { item, index ->
                            val session = PlaybackSession(
                                id = row.sessionId,
                                title = localizedSessionTitle(row, itemView.context),
                                source = row.sessionSource,
                                items = row.items.map { video ->
                                    PlaybackItem(
                                        id = video.id,
                                        title = video.displayTitle(),
                                        artwork = video.thumb,
                                        artists = video.artists,
                                        contentType = ContentType.MUSICVIDEO,
                                        playCount = video.meta?.ncp
                                    )
                                },
                                currentIndex = index,
                                mediaType = MediaType.VIDEO
                            )
                            onItemClick(UiClickEvent.MusicVideoClick(item, session))
                        }
                    )
                    VideoAdapter.ITEM_LAYOUT_RES
                }

                is ContentRow.Artists -> {
                    recycler.adapter = ArtistAdapter(
                        items = visibleItems(row, row.items),
                        onFocus = { item ->
                            onBackgroundChange(item.heroBackground)
                            onHeroFocus(HeroContent.ArtistHero(item))
                        },
                        onClick = { item ->
                            onItemClick(UiClickEvent.ArtistClick(item))
                        }
                    )
                    ArtistAdapter.ITEM_LAYOUT_RES
                }

                is ContentRow.Playlists -> {
                    recycler.adapter = PlaylistAdapter(
                        items = visibleItems(row, row.items),
                        onFocus = { item ->
                            onBackgroundChange(item.thumbnail)
                            onHeroFocus(HeroContent.PlaylistHero(item))
                        },
                        onClick = { item ->
                            UiNavigator.openPlaylist(item.localId)
                        }
                    )
                    PlaylistAdapter.ITEM_LAYOUT_RES
                }

                is ContentRow.Live -> {
                    val liveClick = onLiveItemClick
                    val liveFocus = onLiveItemFocus
                    if (liveClick == null || liveFocus == null) {
                        recycler.adapter = null
                    } else {
                        recycler.adapter = ir.hamrahang.tv.ui.LiveAdapter(
                            visibleItems(row, row.items),
                            { item -> liveClick(item, row.items) },
                            liveFocus,
                            bindingAdapterPosition == 0
                        )
                    }
                    if (row.mediaType == MediaType.VIDEO) R.layout.item_musicvideo else R.layout.item_content
                }

                is ContentRow.Albums -> {
                    recycler.adapter = AlbumAdapter(
                        items = visibleItems(row, row.items),
                        onFocus = { item ->
                            onBackgroundChange(item.heroBackground)
                            onHeroFocus(HeroContent.AlbumHero(item))
                        },
                        onClick = { item ->
                            onItemClick(UiClickEvent.AlbumClick(item))
                        }
                    )
                    AlbumAdapter.ITEM_LAYOUT_RES
                }
            }

            val cardHeight = fixedCardHeight ?: CardHeightCache.getHeight(
                itemView.context, cardLayoutRes, recycler
            )
            recycler.layoutParams = recycler.layoutParams.apply {
                height = cardHeight
            }
            recycler.requestLayout()
        }
    }


    private fun <T> visibleItems(row: ContentRow, items: List<T>): List<T> {
        val limit = maxItemsForRow?.invoke(row) ?: return items
        return items.take(limit.coerceAtLeast(0))
    }

    private fun localizedRowTitle(row: ContentRow, context: android.content.Context): String? {
        val resource = when (row.sessionId) {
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
            "home_favorite_playlists" -> R.string.favorite_playlists
            else -> 0
        }
        return if (resource != 0) context.getString(resource) else row.title
    }

    private fun localizedSessionTitle(row: ContentRow, context: android.content.Context): String {
        return localizedRowTitle(row, context) ?: row.sessionTitle
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_row, parent, false)
        return RowVH(view)
    }

    override fun onBindViewHolder(holder: RowVH, position: Int) {
        holder.bind(rows[position])
    }

    override fun getItemCount() = rows.size

    fun submit(newRows: List<ContentRow>) {
        rows = newRows
        notifyDataSetChanged()
    }
}