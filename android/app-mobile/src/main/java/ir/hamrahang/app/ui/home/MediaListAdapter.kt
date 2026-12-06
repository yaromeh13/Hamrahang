package ir.hamrahang.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.app.databinding.ItemMediaListBinding

/** Every list row has a More button unless its section ID is listed here. */
private val SECTIONS_WITHOUT_MORE = emptySet<String>()

private fun hasMoreButton(sectionId: String) = sectionId !in SECTIONS_WITHOUT_MORE

class MediaListAdapter(
    private val section: HomeSection,
    private val onClick: (HomeSection, Int) -> Unit,
    private val onMore: (HomeSection, Int) -> Unit,
    /**
     * Shape each row from the section style and content type, as cards do.
     * Off for screens that only list tracks.
     */
    private val adaptive: Boolean = false
) : RecyclerView.Adapter<MediaListAdapter.Holder>() {

    class Holder(val binding: ItemMediaListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemMediaListBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return Holder(binding)
    }

    override fun getItemCount(): Int = section.cards.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val card = section.cards[position]
        val binding = holder.binding
        binding.title.text = card.title
        binding.subtitle.text = card.subtitle
        val isAudio = card.contentType == ContentType.SONG ||
            card.contentType == ContentType.PODCAST
        val circle = adaptive && section.style == CardStyle.CIRCLE
        val wide = adaptive && !isAudio && section.style == CardStyle.WIDE
        binding.subtitle.isVisible = !circle && !card.isLoadMore
        binding.songMore.isVisible = !card.isLoadMore && hasMoreButton(section.id)

        val density = binding.root.resources.displayMetrics.density
        val rowSize = (ROW_HEIGHT_DP * density).toInt()
        val height = if (circle) (CIRCLE_SIZE_DP * density).toInt() else rowSize
        val width = if (wide) (rowSize * 16f / 9f).toInt() else height
        val params = binding.artwork.layoutParams as ViewGroup.MarginLayoutParams
        params.width = width
        params.height = height
        params.marginStart = if (circle) (rowSize - height) / 2 else 0
        binding.artwork.layoutParams = params

        val placeholder = CardPlaceholders.drawable(binding.root.context, section, card)
        if (card.isLoadMore) {
            binding.artwork.setImageResource(ir.hamrahang.core.R.drawable.ic_plus)
            binding.artwork.imageTintList = android.content.res.ColorStateList.valueOf(0xFFFFFFFF.toInt())
            binding.artwork.scaleType = android.widget.ImageView.ScaleType.CENTER
            binding.artwork.background = (placeholder as? android.graphics.drawable.LayerDrawable)
                ?.takeIf { it.numberOfLayers > 0 }?.getDrawable(0) ?: placeholder
            binding.artwork.clipToOutline = circle
        } else {
            binding.artwork.imageTintList = null
            binding.artwork.background = null
            binding.artwork.scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            CardPlaceholders.loadArtwork(
                binding.artwork,
                card.image,
                placeholder,
                circle,
                width,
                height
            )
        }
        holder.itemView.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onClick(section, index)
        }
        binding.songMore.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onMore(section, index)
        }
    }

    private companion object {
        const val ROW_HEIGHT_DP = 76
        const val CIRCLE_SIZE_DP = 64
    }
}
