package ir.hamrahang.app.ui.home

import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.app.databinding.ItemCardBinding

class CardAdapter(
    private val section: HomeSection,
    private val cardWidth: Int,
    private val onClick: (HomeSection, Int) -> Unit,
    private val fillCell: Boolean = false
) : RecyclerView.Adapter<CardAdapter.Holder>() {

    class Holder(val binding: ItemCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val width = if (fillCell) ViewGroup.LayoutParams.MATCH_PARENT else cardWidth
        if (section.style == CardStyle.WIDE) {
            binding.root.setPadding(binding.root.paddingLeft, 0, binding.root.paddingRight, binding.root.paddingBottom)
        }
        binding.root.layoutParams = RecyclerView.LayoutParams(
            width,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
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
            cell - binding.root.paddingLeft - binding.root.paddingRight
        } else {
            cardWidth - binding.root.paddingLeft - binding.root.paddingRight
        }
        binding.cardImage.layoutParams = binding.cardImage.layoutParams.apply {
            height = (imageWidth * section.style.heightRatio).toInt().coerceAtLeast(1)
        }
        return Holder(binding)
    }

    override fun getItemCount(): Int = section.cards.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val card = section.cards[position]
        val binding = holder.binding
        binding.cardTitle.text = card.title
        binding.cardTitle.gravity = if (section.style == CardStyle.CIRCLE) {
            Gravity.CENTER
        } else {
            Gravity.START
        }
        binding.cardSubtitle.text = card.subtitle
        binding.cardSubtitle.isVisible = section.style != CardStyle.CIRCLE

        val placeholder = CardPlaceholders.forCard(section, card)
        val placeholderDrawable = requireNotNull(
            binding.root.context.getDrawable(placeholder)
        ).mutate()
        if (placeholderDrawable is LayerDrawable && placeholderDrawable.numberOfLayers > 1) {
            // Tint only the centered preview icon; keep the dark placeholder surface unchanged.
            placeholderDrawable.getDrawable(1).mutate().setTint(0xFF9697A1.toInt())
        }
        val request = Glide.with(binding.cardImage)
            .load(card.image?.takeIf { it.isNotBlank() })
            .placeholder(placeholderDrawable)
            .error(placeholderDrawable)
            .fallback(placeholderDrawable)
        if (section.style == CardStyle.CIRCLE) {
            // Circle for cover, error, and empty state so the dark plate stays round.
            request.transform(CenterCrop(), CircleCrop()).into(binding.cardImage)
        } else {
            val radius = (8 * binding.root.resources.displayMetrics.density).toInt()
            request.transform(CenterCrop(), RoundedCorners(radius)).into(binding.cardImage)
        }

        holder.itemView.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onClick(section, index)
        }
    }
}
