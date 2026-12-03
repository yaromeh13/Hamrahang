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
    private val recycledPools = mutableMapOf<CardStyle, RecyclerView.RecycledViewPool>()

    class Holder(val binding: ItemSectionBinding) : RecyclerView.ViewHolder(binding.root) {
        var sectionId: String? = null
        var section: HomeSection? = null
        var boundSection: HomeSection? = null
        var cardWidth: Int = 0
        var widthUpdate: Runnable? = null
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
        // Width updates must not cross-fade or restart the row.
        binding.cards.itemAnimator = null

        val holder = Holder(binding)
        val update = Runnable { updateCards(holder) }
        holder.widthUpdate = update
        // A section can be nested in a constrained parent. Re-measure from its own
        // RecyclerView whenever that viewport obtains or changes its actual width.
        // Post the update so a rotation cannot rebuild cards inside the layout pass,
        // and keep only the latest size when several passes arrive back-to-back.
        binding.cards.addOnLayoutChangeListener { view, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (right - left == oldRight - oldLeft) return@addOnLayoutChangeListener
            view.removeCallbacks(update)
            view.post(update)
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

    override fun onBindViewHolder(holder: Holder, position: Int, payloads: MutableList<Any>) {
        if (payloads.contains(PAYLOAD_WIDTH)) {
            val section = sections[position]
            holder.sectionId = section.id
            holder.section = section
            updateCards(holder)
            return
        }
        super.onBindViewHolder(holder, position, payloads)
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
        // Policy: never size cards from screen width. Wait until this row is measured.
        if (available == 0) return

        val measuredCardWidth = (
            available / CardMetrics.visibleCards(
                cards.resources.configuration,
                section.style
            )
        ).toInt().coerceAtLeast(1)

        val pool = poolFor(section.style)
        if (cards.recycledViewPool !== pool) {
            cards.setRecycledViewPool(pool)
        }

        val existing = cards.adapter as? CardAdapter
        // Same section data: only the measured width changed. Keep the adapter,
        // its view holders, and the user's scroll position.
        if (existing != null && holder.boundSection == section) {
            if (holder.cardWidth == measuredCardWidth) return
            holder.cardWidth = measuredCardWidth
            existing.updateCardWidth(measuredCardWidth)
            return
        }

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

    fun refreshCardWidths() {
        if (itemCount > 0) notifyItemRangeChanged(0, itemCount, PAYLOAD_WIDTH)
    }

    private fun poolFor(style: CardStyle): RecyclerView.RecycledViewPool =
        recycledPools.getOrPut(style) {
            RecyclerView.RecycledViewPool().apply {
                setMaxRecycledViews(0, 24)
            }
        }

    override fun onViewRecycled(holder: Holder) {
        holder.widthUpdate?.let { holder.binding.cards.removeCallbacks(it) }
        holder.sectionId?.let {
            scrollStates[it] = holder.binding.cards.layoutManager?.onSaveInstanceState()
        }
        holder.section = null
        holder.boundSection = null
        holder.cardWidth = 0
        super.onViewRecycled(holder)
    }

    private companion object {
        const val PAYLOAD_WIDTH = "section-width"
    }
}
