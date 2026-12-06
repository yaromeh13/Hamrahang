package ir.hamrahang.app.ui.home

import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ir.hamrahang.app.R

class CardAdapter(
    private var section: HomeSection,
    private var cardWidth: Int,
    private val onClick: (HomeSection, Int) -> Unit,
    private val fillCell: Boolean = false
) : RecyclerView.Adapter<CardAdapter.Holder>() {

    private val showTypeIcon = section.id == "home_promoted"

    class Holder(
        itemView: View,
        val cardImage: ImageView,
        val cardTitle: TextView,
        val cardSubtitle: TextView,
        val cardTypeIcon: ImageView
    ) : RecyclerView.ViewHolder(itemView)

    /**
     * Resize cards already on screen. A width-only payload keeps the bound
     * image, so rotation does not reload artwork or rebuild the row.
     */
    fun updateCardWidth(width: Int) {
        if (fillCell || width <= 0 || width == cardWidth) return
        cardWidth = width
        notifyItemRangeChanged(0, itemCount, PAYLOAD_WIDTH)
    }

    /**
     * Replace the row data and update only the cards that differ. The caller
     * keeps one adapter for a section as long as its id and style are the same.
     */
    fun submit(newSection: HomeSection) {
        val old = section.cards
        val new = newSection.cards
        val result = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = old.size
            override fun getNewListSize() = new.size
            override fun areItemsTheSame(oldPosition: Int, newPosition: Int) =
                old[oldPosition].id == new[newPosition].id &&
                    old[oldPosition].contentType == new[newPosition].contentType
            override fun areContentsTheSame(oldPosition: Int, newPosition: Int) =
                old[oldPosition] == new[newPosition]
        })
        section = newSection
        result.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val root = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_card, parent, false)
        val cardImage = root.findViewById<ImageView>(R.id.cardImage)
        val cardTitle = root.findViewById<TextView>(R.id.cardTitle)
        val cardSubtitle = root.findViewById<TextView>(R.id.cardSubtitle)
        val cardTypeIcon = root.findViewById<ImageView>(R.id.cardTypeIcon)
        if (section.style == CardStyle.WIDE) {
            root.setPadding(root.paddingLeft, 0, root.paddingRight, root.paddingBottom)
        }
        val holder = Holder(root, cardImage, cardTitle, cardSubtitle, cardTypeIcon)
        applyItemSize(holder, parent)
        return holder
    }

    override fun getItemCount(): Int = section.cards.size

    // Rows share a view pool. A distinct type per style keeps a holder built for
    // one card shape from ever being reused by another.
    override fun getItemViewType(position: Int): Int = section.style.ordinal

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val (imageWidth, imageHeight) = applyItemSize(holder, holder.itemView.parent as? View)
        val card = section.cards[position]
        holder.cardTypeIcon.isVisible = showTypeIcon && !card.isLoadMore
        holder.cardTitle.text = card.title
        holder.cardTitle.gravity = if (section.style == CardStyle.CIRCLE) {
            Gravity.CENTER
        } else {
            Gravity.START
        }
        holder.cardSubtitle.text = card.subtitle
        holder.cardSubtitle.isVisible = section.style != CardStyle.CIRCLE && !card.isLoadMore

        val placeholderDrawable =
            CardPlaceholders.drawable(holder.itemView.context, section, card)
        if (placeholderDrawable is LayerDrawable && placeholderDrawable.numberOfLayers > 1) {
            holder.cardTypeIcon.setImageDrawable(placeholderDrawable.getDrawable(1))
        } else {
            holder.cardTypeIcon.setImageDrawable(null)
        }

        if (card.isLoadMore) {
            // Reuse the exact card frame/shape; the continuation glyph replaces artwork.
            Glide.with(holder.cardImage).clear(holder.cardImage)
            holder.cardImage.setImageResource(ir.hamrahang.core.R.drawable.ic_plus)
            holder.cardImage.imageTintList = android.content.res.ColorStateList.valueOf(0xFFFFFFFF.toInt())
            holder.cardImage.scaleType = ImageView.ScaleType.CENTER
            holder.cardImage.background = if (placeholderDrawable is LayerDrawable && placeholderDrawable.numberOfLayers > 0) {
                placeholderDrawable.getDrawable(0)
            } else placeholderDrawable
            holder.cardImage.clipToOutline = section.style == CardStyle.CIRCLE
        } else {
            holder.cardImage.imageTintList = null
            holder.cardImage.background = null
            holder.cardImage.scaleType = ImageView.ScaleType.FIT_CENTER
            // Circle for cover, error, and empty state so the dark plate stays round.
            CardPlaceholders.loadArtwork(
                holder.cardImage,
                card.image,
                placeholderDrawable,
                section.style == CardStyle.CIRCLE,
                imageWidth,
                imageHeight
            )
        }

        holder.itemView.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onClick(section, index)
        }
    }

    override fun onBindViewHolder(holder: Holder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty() && payloads.all { it == PAYLOAD_WIDTH }) {
            applyItemSize(holder, holder.itemView.parent as? View)
            return
        }
        super.onBindViewHolder(holder, position, payloads)
    }

    override fun onViewRecycled(holder: Holder) {
        // A shared pool can move this holder to another row. Cancel its previous
        // image request before it is rebound to a different card.
        Glide.with(holder.cardImage).clear(holder.cardImage)
        holder.cardImage.setImageDrawable(null)
        super.onViewRecycled(holder)
    }

    /** Applies the card dimensions and returns the image box size in pixels. */
    private fun applyItemSize(holder: Holder, host: View?): Pair<Int, Int> {
        val root = holder.itemView
        val targetWidth = if (fillCell) ViewGroup.LayoutParams.MATCH_PARENT else cardWidth
        val targetHeight = if (fillCell) {
            ViewGroup.LayoutParams.WRAP_CONTENT
        } else {
            CardMetrics.cardItemHeightPx(
                cardWidth,
                section.style,
                root.resources.displayMetrics.density
            )
        }
        val params = (root.layoutParams as? RecyclerView.LayoutParams)
            ?: RecyclerView.LayoutParams(targetWidth, targetHeight)
        if (params.width != targetWidth || params.height != targetHeight) {
            params.width = targetWidth
            params.height = targetHeight
            root.layoutParams = params
        }
        val imageWidth = imageContentWidth(holder, host).coerceAtLeast(1)
        val imageHeight = (imageWidth * section.style.heightRatio).toInt().coerceAtLeast(1)
        val size = imageWidth to imageHeight
        val imageParams = holder.cardImage.layoutParams ?: return size
        if (imageParams.height != imageHeight) {
            imageParams.width = ViewGroup.LayoutParams.MATCH_PARENT
            imageParams.height = imageHeight
            holder.cardImage.layoutParams = imageParams
        }
        return size
    }

    private fun imageContentWidth(holder: Holder, host: View?): Int {
        val root = holder.itemView
        if (!fillCell) return cardWidth - root.paddingLeft - root.paddingRight
        val recycler = host as? RecyclerView
        val spans = (recycler?.layoutManager as? GridLayoutManager)
            ?.spanCount
            ?.coerceAtLeast(1)
            ?: 2
        val hostWidth = recycler?.width?.takeIf { it > 0 } ?: recycler?.measuredWidth ?: 0
        val cell = if (recycler != null && hostWidth > 0) {
            (hostWidth - recycler.paddingLeft - recycler.paddingRight) / spans
        } else {
            cardWidth
        }
        return cell - root.paddingLeft - root.paddingRight
    }

    private companion object {
        const val PAYLOAD_WIDTH = "card-width"
    }
}
