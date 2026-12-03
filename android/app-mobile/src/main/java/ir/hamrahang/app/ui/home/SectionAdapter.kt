package ir.hamrahang.app.ui.home

import android.os.Parcelable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.doOnNextLayout
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.app.databinding.ItemSectionBinding

class SectionAdapter(
    private val onCardClick: (HomeSection, Int) -> Unit,
    private val onSeeAll: (HomeSection) -> Unit
) : RecyclerView.Adapter<SectionAdapter.Holder>() {

    private var sections: List<HomeSection> = emptyList()
    private val scrollStates = mutableMapOf<String, Parcelable?>()

    class Holder(val binding: ItemSectionBinding) : RecyclerView.ViewHolder(binding.root) {
        var sectionId: String? = null
        var boundSection: HomeSection? = null
        var cardWidth: Int = 0
    }

    fun submit(newSections: List<HomeSection>) {
        if (newSections == sections) return
        sections = newSections
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding =
            ItemSectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        binding.binding.cards.layoutManager =
            LinearLayoutManager(parent.context, LinearLayoutManager.HORIZONTAL, false)
        return Holder(binding)
    }

    override fun getItemCount(): Int = sections.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val section = sections[position]
        val binding = holder.binding
        val previousSectionId = holder.sectionId
        if (previousSectionId != null && previousSectionId != section.id) {
            scrollStates[previousSectionId] =
                binding.binding.cards.layoutManager?.onSaveInstanceState()
        }
        holder.sectionId = section.id
        val isPromoted = section.id == "home_promoted"
        binding.sectionHeader.isVisible = !isPromoted
        binding.sectionTitle.text = section.title
        binding.seeAll.setOnClickListener { onSeeAll(section) }

        val resources = binding.root.resources
        val topPadding = if (isPromoted) (16 * resources.displayMetrics.density).toInt() else 0
        binding.cards.setPadding(
            binding.cards.paddingLeft,
            topPadding,
            binding.cards.paddingRight,
            binding.cards.paddingBottom
        )
        // Measure this row's own RecyclerView after layout. Never reuse the outer
        // RecyclerView width: holders may be created/recycled at different times.
        binding.cards.doOnNextLayout { cards ->
            val adapterPosition = holder.bindingAdapterPosition
            if (adapterPosition == RecyclerView.NO_POSITION) return@doOnNextLayout
            val currentSection = sections.getOrNull(adapterPosition) ?: return@doOnNextLayout
            if (currentSection.id != section.id) return@doOnNextLayout

            val available = (
                cards.width - cards.paddingLeft - cards.paddingRight
            ).coerceAtLeast(0)
            if (available == 0) return@doOnNextLayout

            val measuredCardWidth = (
                available / CardMetrics.visibleCards(
                    cards.resources.configuration,
                    section.style
                )
            ).toInt()

            if (holder.boundSection != section || holder.cardWidth != measuredCardWidth) {
                val state = if (holder.boundSection?.id == section.id) {
                    binding.cards.layoutManager?.onSaveInstanceState()
                } else {
                    scrollStates[section.id]
                }
                holder.boundSection = section
                holder.cardWidth = measuredCardWidth
                binding.cards.adapter = CardAdapter(section, measuredCardWidth, onCardClick)
                state?.let { binding.cards.layoutManager?.onRestoreInstanceState(it) }
            }
        }
    }

    fun refreshCardWidths() {
        if (itemCount > 0) notifyItemRangeChanged(0, itemCount)
    }

    override fun onViewRecycled(holder: Holder) {
        holder.sectionId?.let {
            scrollStates[it] = holder.binding.binding.cards.layoutManager?.onSaveInstanceState()
        }
        holder.boundSection = null
        holder.cardWidth = 0
    }
}
