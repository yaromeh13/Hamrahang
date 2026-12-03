package ir.hamrahang.app.ui.home

import android.os.Parcelable
import android.view.LayoutInflater
import android.view.ViewGroup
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
        var section: HomeSection? = null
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
        binding.cards.layoutManager =
            LinearLayoutManager(parent.context, LinearLayoutManager.HORIZONTAL, false)

        val holder = Holder(binding)
        // A section can be nested in a constrained parent. Re-measure from its own
        // RecyclerView whenever that viewport obtains or changes its actual width.
        binding.cards.addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (right - left != oldRight - oldLeft) {
                updateCards(holder)
            }
        }
        return holder
    }

    override fun getItemCount(): Int = sections.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val section = sections[position]
        val binding = holder.binding
        val previousSectionId = holder.sectionId
        if (previousSectionId != null && previousSectionId != section.id) {
            scrollStates[previousSectionId] =
                binding.cards.layoutManager?.onSaveInstanceState()
        }

        holder.sectionId = section.id
        holder.section = section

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

        // Try immediately when already measured. If width is still zero, the
        // layout-change listener above retries as soon as this row gets a width.
        updateCards(holder)
    }

    private fun updateCards(holder: Holder) {
        val section = holder.section ?: return
        val adapterPosition = holder.bindingAdapterPosition
        if (adapterPosition == RecyclerView.NO_POSITION) return

        val currentSection = sections.getOrNull(adapterPosition) ?: return
        if (currentSection.id != section.id) return

        val cards = holder.binding.cards
        val available = (
            cards.width - cards.paddingLeft - cards.paddingRight
        ).coerceAtLeast(0)
        if (available == 0) return

        val measuredCardWidth = (
            available / CardMetrics.visibleCards(
                cards.resources.configuration,
                section.style
            )
        ).toInt().coerceAtLeast(1)

        if (holder.boundSection != section || holder.cardWidth != measuredCardWidth) {
            val state = if (holder.boundSection?.id == section.id) {
                cards.layoutManager?.onSaveInstanceState()
            } else {
                scrollStates[section.id]
            }
            holder.boundSection = section
            holder.cardWidth = measuredCardWidth
            cards.adapter = CardAdapter(section, measuredCardWidth, onCardClick)
            state?.let { cards.layoutManager?.onRestoreInstanceState(it) }
        }
    }

    fun refreshCardWidths() {
        if (itemCount > 0) notifyItemRangeChanged(0, itemCount)
    }

    override fun onViewRecycled(holder: Holder) {
        holder.sectionId?.let {
            scrollStates[it] = holder.binding.cards.layoutManager?.onSaveInstanceState()
        }
        holder.section = null
        holder.boundSection = null
        holder.cardWidth = 0
        super.onViewRecycled(holder)
    }
}
