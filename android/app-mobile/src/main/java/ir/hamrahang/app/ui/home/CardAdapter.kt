package ir.hamrahang.app.ui.home

import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.app.R

class CardAdapter(
    private val section: HomeSection,
    private val cardWidth: Int,
    private val onClick: (HomeSection, Int) -> Unit,
    private val fillCell: Boolean = false
) : RecyclerView.Adapter<CardAdapter.Holder>() {

    private val promotedLayout = section.id == "home_promoted"

    class Holder(
        itemView: View,
        val cardImage: ImageView,
        val cardTitle: TextView,
        val cardSubtitle: TextView,
        val cardTypeIcon: ImageView?
    ) : RecyclerView.ViewHolder(itemView)

    override fun getItemViewType(position: Int): Int = if (promotedLayout) 1 else 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val layout = if (promotedLayout) R.layout.item_card_promoted else R.layout.item_card
        val root = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        val cardImage = root.findViewById<ImageView>(R.id.cardImage)
        val cardTitle = root.findViewById<TextView>(R.id.cardTitle)
        val cardSubtitle = root.findViewById<TextView>(R.id.cardSubtitle)
        val cardTypeIcon = if (promotedLayout) {
            root.findViewById<ImageView>(R.id.cardTypeIcon)
        } else {
            null
        }

        val width = if (fillCell) ViewGroup.LayoutParams.MATCH_PARENT else cardWidth
        if (section.style == CardStyle.WIDE) {
            root.setPadding(root.paddingLeft, 0, root.paddingRight, root.paddingBottom)
        }
        root.layoutParams = RecyclerView.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT)

        val imageWidth = if (fillCell) {
            val spans = (parent as? RecyclerView)?.layoutManager
                .let { it as? GridLayoutManager }
                ?.spanCount
                ?.coerceAtLeast(1)
                ?: 2
            val cell = if (parent.measuredWidth > 0) {
                (parent.measuredWidth - parent.paddingLeft - parent.paddingRight) / spans
            } else {
                cardWidth
            }
            cell - root.paddingLeft - root.paddingRight
        } else {
            cardWidth - root.paddingLeft - root.paddingRight
        }
        cardImage.layoutParams = cardImage.layoutParams.apply {
            height = (imageWidth * section.style.heightRatio).toInt().coerceAtLeast(1)
        }
        return Holder(root, cardImage, cardTitle, cardSubtitle, cardTypeIcon)
    }

    override fun getItemCount(): Int = section.cards.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val card = section.cards[position]
        holder.cardTitle.text = card.title
        holder.cardTitle.gravity = if (section.style == CardStyle.CIRCLE) {
            Gravity.CENTER
        } else {
            Gravity.START
        }
        holder.cardSubtitle.text = card.subtitle
        holder.cardSubtitle.isVisible = section.style != CardStyle.CIRCLE

        val placeholder = CardPlaceholders.forCard(section, card)
        val placeholderDrawable = requireNotNull(
            holder.itemView.context.getDrawable(placeholder)
        ).mutate()
        if (placeholderDrawable is LayerDrawable && placeholderDrawable.numberOfLayers > 1) {
            // Tint only the centered preview icon; keep the dark placeholder surface unchanged.
            val typeIcon = placeholderDrawable.getDrawable(1).mutate()
            typeIcon.setTint(0xFF9697A1.toInt())
            holder.cardTypeIcon?.setImageDrawable(typeIcon)
        } else {
            holder.cardTypeIcon?.setImageDrawable(null)
        }

        val request = Glide.with(holder.cardImage)
            .load(card.image?.takeIf { it.isNotBlank() })
            .placeholder(placeholderDrawable)
            .error(placeholderDrawable)
            .fallback(placeholderDrawable)
        if (section.style == CardStyle.CIRCLE) {
            // Circle for cover, error, and empty state so the dark plate stays round.
            request.transform(CenterCrop(), CircleCrop()).into(holder.cardImage)
        } else {
            val radius = (8 * holder.itemView.resources.displayMetrics.density).toInt()
            request.transform(CenterCrop(), RoundedCorners(radius)).into(holder.cardImage)
        }

        holder.itemView.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onClick(section, index)
        }
    }
}
