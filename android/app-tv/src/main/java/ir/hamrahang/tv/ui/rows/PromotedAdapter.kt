package ir.hamrahang.tv.ui.rows

import android.graphics.drawable.LayerDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.home.HomeFeedContent
import ir.hamrahang.tv.data.home.HomeFeedEntry
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.domain.hero.HeroContent
import ir.hamrahang.tv.ui.UiClickEvent
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.util.TvImageLoader
import ir.hamrahang.tv.util.TvMediaPlaceholders
import ir.hamrahang.tv.util.displayTitle

/** Mixed-media, untitled Promoted strip. Each card keeps its real content subtype. */
class PromotedAdapter(
    private var items: List<HomeFeedEntry>,
    private val onFocus: (HeroContent, String?) -> Unit,
    private val onClick: (UiClickEvent) -> Unit
) : RecyclerView.Adapter<PromotedAdapter.VH>() {

    companion object {
        val ITEM_LAYOUT_RES = R.layout.item_promoted_card
    }

    private data class CardData(
        val type: ContentType,
        val title: String,
        val subtitle: String,
        val artwork: String?,
        val background: String?,
        val hero: HeroContent,
        val entry: HomeFeedEntry
    )

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val cover: ImageView = view.findViewById(R.id.promotedCover)
        val coverFrame: View = view.findViewById(R.id.promotedCoverFrame)
        val title: TextView = view.findViewById(R.id.promotedTitle)
        val subtitle: TextView = view.findViewById(R.id.promotedSubtitle)
        val typeIcon: ImageView = view.findViewById(R.id.promotedTypeIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(ITEM_LAYOUT_RES, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val data = cardData(items[position]) ?: return
        val placeholder = TvMediaPlaceholders.forContent(data.type)
        holder.title.text = data.title
        holder.subtitle.text = data.subtitle
        holder.subtitle.visibility = if (data.subtitle.isBlank()) View.GONE else View.VISIBLE

        val layers = holder.itemView.context.getDrawable(placeholder) as? LayerDrawable
        val icon = layers?.takeIf { it.numberOfLayers > 1 }?.getDrawable(1)?.mutate()
        icon?.setTint(0xFF9697A1.toInt())
        holder.typeIcon.setImageDrawable(icon)
        holder.typeIcon.visibility = if (icon == null) View.GONE else View.VISIBLE

        TvImageLoader.request(holder.cover, data.artwork, placeholder)
            .transform(CenterCrop(), RoundedCorners(7))
            .into(holder.cover)

        holder.itemView.setOnFocusChangeListener { _, focused ->
            holder.coverFrame.isSelected = focused
            if (focused) onFocus(data.hero, data.background)
        }
        holder.itemView.setOnClickListener {
            if (holder.bindingAdapterPosition != RecyclerView.NO_POSITION) {
                onClick(eventFor(data.entry, holder.itemView.context.getString(ir.hamrahang.core.R.string.Promoted)))
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun submit(newItems: List<HomeFeedEntry>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun eventFor(entry: HomeFeedEntry, sessionTitle: String): UiClickEvent {
        val session = sessionFor(entry, sessionTitle)
        return when (val item = entry.content) {
            is HomeFeedContent.SongItem -> UiClickEvent.SongClick(item.value, session)
            is HomeFeedContent.PodcastItem -> UiClickEvent.PodcastClick(item.value, session)
            is HomeFeedContent.VideoItem -> UiClickEvent.VideoClick(item.value, session)
            is HomeFeedContent.MusicVideoItem -> UiClickEvent.MusicVideoClick(item.value, session)
            is HomeFeedContent.AlbumItem -> UiClickEvent.AlbumClick(item.value)
            null -> error("Promoted entry has no resolved content")
        }
    }

    /** Keep audio and video queues separate while retaining each card's actual subtype. */
    private fun sessionFor(entry: HomeFeedEntry, title: String): PlaybackSession? {
        val mediaType = when (entry.content) {
            is HomeFeedContent.SongItem, is HomeFeedContent.PodcastItem -> MediaType.AUDIO
            is HomeFeedContent.VideoItem, is HomeFeedContent.MusicVideoItem -> MediaType.VIDEO
            is HomeFeedContent.AlbumItem, null -> return null
        }
        val queueEntries = items.filter { candidate ->
            when (candidate.content) {
                is HomeFeedContent.SongItem, is HomeFeedContent.PodcastItem -> mediaType == MediaType.AUDIO
                is HomeFeedContent.VideoItem, is HomeFeedContent.MusicVideoItem -> mediaType == MediaType.VIDEO
                is HomeFeedContent.AlbumItem, null -> false
            }
        }
        val queue = queueEntries.mapNotNull { candidate ->
            when (val item = candidate.content) {
                is HomeFeedContent.SongItem -> PlaybackItem(
                    id = item.value.id, title = item.value.displayTitle(), artwork = item.value.thumb,
                    artists = item.value.artists, contentType = ContentType.SONG, playCount = item.value.meta?.ncp
                )
                is HomeFeedContent.PodcastItem -> PlaybackItem(
                    id = item.value.id, title = item.value.displayTitle(), artwork = item.value.thumb,
                    artists = item.value.artists, contentType = ContentType.PODCAST, playCount = item.value.meta?.ncp
                )
                is HomeFeedContent.VideoItem -> PlaybackItem(
                    id = item.value.id, title = item.value.displayTitle(), artwork = item.value.thumb,
                    artists = item.value.artists, contentType = ContentType.VIDEO, playCount = item.value.meta?.ncp
                )
                is HomeFeedContent.MusicVideoItem -> PlaybackItem(
                    id = item.value.id, title = item.value.displayTitle(), artwork = item.value.thumb,
                    artists = item.value.artists, contentType = ContentType.MUSICVIDEO, playCount = item.value.meta?.ncp
                )
                is HomeFeedContent.AlbumItem, null -> null
            }
        }
        val currentIndex = queueEntries.indexOfFirst {
            it.position == entry.position && it.type == entry.type && it.id == entry.id
        }
        if (queue.isEmpty() || currentIndex !in queue.indices) return null
        return PlaybackSession(
            id = if (mediaType == MediaType.AUDIO) "home_promoted_audio" else "home_promoted_video",
            title = title,
            source = PlaybackSource.HOME,
            items = queue,
            currentIndex = currentIndex,
            mediaType = mediaType
        )
    }

    private fun cardData(entry: HomeFeedEntry): CardData? = when (val item = entry.content) {
        is HomeFeedContent.SongItem -> CardData(
            ContentType.SONG, item.value.displayTitle(),
            item.value.artists.joinToString(" • ") { it.displayTitle() },
            item.value.thumb, item.value.heroBackground, HeroContent.SongHero(item.value), entry
        )
        is HomeFeedContent.PodcastItem -> CardData(
            ContentType.PODCAST, item.value.displayTitle(),
            item.value.artists.joinToString(" • ") { it.displayTitle() },
            item.value.thumb, item.value.heroBackground, HeroContent.PodcastHero(item.value), entry
        )
        is HomeFeedContent.VideoItem -> CardData(
            ContentType.VIDEO, item.value.displayTitle(),
            item.value.artists.joinToString(" • ") { it.displayTitle() },
            item.value.thumb, item.value.heroBackground, HeroContent.VideoHero(item.value), entry
        )
        is HomeFeedContent.MusicVideoItem -> CardData(
            ContentType.MUSICVIDEO, item.value.displayTitle(),
            item.value.artists.joinToString(" • ") { it.displayTitle() },
            item.value.thumb, item.value.heroBackground, HeroContent.MusicVideoHero(item.value), entry
        )
        is HomeFeedContent.AlbumItem -> CardData(
            ContentType.ALBUM, item.value.displayTitle(), "",
            item.value.thumb, item.value.heroBackground, HeroContent.AlbumHero(item.value), entry
        )
        null -> null
    }
}
