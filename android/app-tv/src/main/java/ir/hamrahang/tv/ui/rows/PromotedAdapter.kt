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
        val click: UiClickEvent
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
                onClick(data.click)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun submit(newItems: List<HomeFeedEntry>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun cardData(entry: HomeFeedEntry): CardData? = when (val item = entry.content) {
        is HomeFeedContent.SongItem -> CardData(
            ContentType.SONG, item.value.displayTitle(),
            item.value.artists.joinToString(" • ") { it.displayTitle() },
            item.value.thumb, item.value.heroBackground, HeroContent.SongHero(item.value), UiClickEvent.SongClick(item.value)
        )
        is HomeFeedContent.PodcastItem -> CardData(
            ContentType.PODCAST, item.value.displayTitle(),
            item.value.artists.joinToString(" • ") { it.displayTitle() },
            item.value.thumb, item.value.heroBackground, HeroContent.PodcastHero(item.value), UiClickEvent.PodcastClick(item.value)
        )
        is HomeFeedContent.VideoItem -> CardData(
            ContentType.VIDEO, item.value.displayTitle(),
            item.value.artists.joinToString(" • ") { it.displayTitle() },
            item.value.thumb, item.value.heroBackground, HeroContent.VideoHero(item.value), UiClickEvent.VideoClick(item.value)
        )
        is HomeFeedContent.MusicVideoItem -> CardData(
            ContentType.MUSICVIDEO, item.value.displayTitle(),
            item.value.artists.joinToString(" • ") { it.displayTitle() },
            item.value.thumb, item.value.heroBackground, HeroContent.MusicVideoHero(item.value), UiClickEvent.MusicVideoClick(item.value)
        )
        is HomeFeedContent.AlbumItem -> CardData(
            ContentType.ALBUM, item.value.displayTitle(), "",
            item.value.thumb, item.value.heroBackground, HeroContent.AlbumHero(item.value), UiClickEvent.AlbumClick(item.value)
        )
        null -> null
    }
}
