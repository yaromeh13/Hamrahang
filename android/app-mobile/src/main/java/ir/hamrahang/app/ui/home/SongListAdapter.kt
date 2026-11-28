package ir.hamrahang.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.ItemSongListBinding

class SongListAdapter(
    private val section: HomeSection,
    private val onClick: (HomeSection, Int) -> Unit,
    private val onMore: (HomeSection, Int) -> Unit
) : RecyclerView.Adapter<SongListAdapter.Holder>() {

    class Holder(val binding: ItemSongListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemSongListBinding.inflate(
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
        val placeholder = if (card.contentType == ir.hamrahang.tv.data.local.ContentType.PODCAST) {
            R.drawable.bg_placeholder_song
        } else R.drawable.bg_placeholder_song
        Glide.with(binding.artwork)
            .load(card.image?.takeIf { it.isNotBlank() })
            .placeholder(placeholder)
            .error(placeholder)
            .transform(CenterCrop(), RoundedCorners((8 * binding.root.resources.displayMetrics.density).toInt()))
            .into(binding.artwork)
        holder.itemView.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onClick(section, index)
        }
        binding.songMore.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onMore(section, index)
        }
    }
}
