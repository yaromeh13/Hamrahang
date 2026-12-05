package ir.hamrahang.app.ui.live

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ir.hamrahang.app.R
import ir.hamrahang.app.ui.home.CardAdapter
import ir.hamrahang.app.ui.home.CardMetrics
import ir.hamrahang.app.ui.home.CardStyle
import ir.hamrahang.app.ui.home.HomeCard
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.playback.PlaybackSource

class LiveRowsAdapter(
    private val onClick: (LiveItem, List<LiveItem>) -> Unit
) : RecyclerView.Adapter<LiveRowsAdapter.RowHolder>() {

    private var rows: List<LiveOwnerRow> = emptyList()

    class RowHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ownerArtwork: ImageView = view.findViewById(R.id.liveOwnerArtwork)
        val ownerName: TextView = view.findViewById(R.id.liveOwnerName)
        val mediaLabel: TextView = view.findViewById(R.id.liveMediaLabel)
        val cards: RecyclerView = view.findViewById(R.id.liveCards)
    }

    fun submit(items: List<LiveOwnerRow>) {
        rows = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder =
        RowHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_live_owner_mobile, parent, false))

    override fun getItemCount(): Int = rows.size

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        val row = rows[position]
        holder.ownerName.text = row.ownerName
        holder.mediaLabel.setText(
            if (row.mediaType == MediaType.VIDEO) R.string.live_video else R.string.live_audio
        )

        Glide.with(holder.ownerArtwork).clear(holder.ownerArtwork)
        if (row.isSystem) {
            holder.ownerArtwork.setImageResource(ir.hamrahang.core.R.drawable.ic_live)
            holder.ownerArtwork.imageTintList = android.content.res.ColorStateList.valueOf(
                holder.itemView.context.getColor(android.R.color.white)
            )
            holder.ownerArtwork.background = null
            holder.ownerArtwork.scaleType = ImageView.ScaleType.FIT_CENTER
        } else {
            holder.ownerArtwork.imageTintList = null
            holder.ownerArtwork.background = holder.itemView.context.getDrawable(R.drawable.bg_artwork_placeholder)
            holder.ownerArtwork.scaleType = ImageView.ScaleType.CENTER_CROP
            Glide.with(holder.ownerArtwork)
                .load(row.ownerArtwork?.takeIf { it.isNotBlank() })
                .placeholder(R.drawable.bg_artwork_placeholder)
                .error(R.drawable.bg_artwork_placeholder)
                .fallback(R.drawable.bg_artwork_placeholder)
                .circleCrop()
                .into(holder.ownerArtwork)
        }

        val resources = holder.itemView.resources
        val style = if (row.mediaType == MediaType.VIDEO) CardStyle.WIDE else CardStyle.SQUARE
        val screenWidth = holder.cards.width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
        val availableWidth = screenWidth - holder.cards.paddingLeft - holder.cards.paddingRight
        val cardWidth = (
            availableWidth / CardMetrics.visibleCards(resources.configuration, style)
        ).toInt()

        val section = HomeSection(
            id = "live_${row.id}",
            title = "",
            source = PlaybackSource.LIVE,
            style = style,
            cards = row.items.map { item ->
                HomeCard(
                    id = item.id,
                    title = item.title,
                    subtitle = "",
                    image = item.thumb.takeIf { it.isNotBlank() },
                    contentType = ContentType.LIVE,
                    liveItem = item
                )
            }
        )

        holder.cards.layoutManager = LinearLayoutManager(
            holder.itemView.context, RecyclerView.HORIZONTAL, false
        )
        holder.cards.adapter = CardAdapter(
            section = section,
            cardWidth = cardWidth,
            onClick = { _, index ->
                row.items.getOrNull(index)?.let { onClick(it, row.items) }
            }
        )
    }
}
