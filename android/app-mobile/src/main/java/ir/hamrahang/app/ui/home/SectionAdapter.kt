package ir.hamrahang.app.ui.home

import android.os.Parcelable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs
import ir.hamrahang.app.databinding.ItemSectionBinding

class SectionAdapter(
    private val onCardClick: (HomeSection, Int) -> Unit,
    private val onSeeAll: (HomeSection) -> Unit,
    /** Shared by the rows of one screen; card styles are separated by view type. */
    private val cardPool: RecyclerView.RecycledViewPool = newCardPool()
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
        val old = sections
        val result = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = old.size
            override fun getNewListSize() = newSections.size
            override fun areItemsTheSame(oldPosition: Int, newPosition: Int) =
                old[oldPosition].id == newSections[newPosition].id
            override fun areContentsTheSame(oldPosition: Int, newPosition: Int) =
                old[oldPosition] == newSections[newPosition]
            // A payload keeps the same row holder, and with it the card adapter.
            override fun getChangePayload(oldPosition: Int, newPosition: Int): Any =
                PAYLOAD_CONTENT
        })
        sections = newSections
        result.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding =
            ItemSectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        binding.cards.layoutManager =
            LinearLayoutManager(parent.context, LinearLayoutManager.HORIZONTAL, false)
        // Width-only updates change existing item layout params; no row animation.
        binding.cards.itemAnimator = null
        binding.cards.isNestedScrollingEnabled = false
        binding.cards.setHasFixedSize(true)
        // Set once: swapping pools while cards are attached would move them
        // into the wrong pool.
        binding.cards.setRecycledViewPool(cardPool)
        return Holder(binding)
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

        // Card width comes from the current window configuration, not row measurement.
        updateCards(holder)
    }

    override fun onBindViewHolder(holder: Holder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty() && payloads.all { it == PAYLOAD_WIDTH }) {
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
        val density = cards.resources.displayMetrics.density
        // screenWidthDp is available before this nested RecyclerView is measured.
        val calculatedWidth = CardMetrics.homeCardWidthPx(
            cards.resources.configuration,
            density,
            section.style
        )
        if (calculatedWidth <= 0) return

        val existing = cards.adapter as? CardAdapter
        val bound = holder.boundSection
        val sameRow = existing != null && bound != null &&
            bound.id == section.id && bound.style == section.style

        // Same row: keep the adapter. New data is diffed; a rotation updates only
        // dimensions, so Glide requests and horizontal scroll remain untouched.
        if (sameRow) {
            if (bound != section) {
                // Keep a row that rests at its start there when cards are
                // inserted before the first one, such as new playback history.
                val manager = cards.layoutManager as LinearLayoutManager
                val atStart = manager.findFirstCompletelyVisibleItemPosition() == 0
                holder.boundSection = section
                existing!!.submit(section)
                if (atStart) manager.scrollToPosition(0)
            }
            // Ignore sub-threshold width changes.
            if (abs(calculatedWidth - holder.cardWidth) >=
                CardMetrics.widthChangeThresholdPx(density)
            ) {
                holder.cardWidth = calculatedWidth
                updateCardsRowHeight(cards, calculatedWidth, section)
                existing!!.updateCardWidth(calculatedWidth)
            }
            return
        }

        val state = if (bound?.id == section.id) {
            cards.layoutManager?.onSaveInstanceState()
        } else {
            scrollStates[section.id]
        }
        holder.boundSection = section
        holder.cardWidth = calculatedWidth
        updateCardsRowHeight(cards, calculatedWidth, section)
        cards.adapter = CardAdapter(section, calculatedWidth, onCardClick)
        state?.let { cards.layoutManager?.onRestoreInstanceState(it) }
    }

    fun refreshCardWidths() {
        if (itemCount > 0) notifyItemRangeChanged(0, itemCount, PAYLOAD_WIDTH)
    }

    private fun updateCardsRowHeight(
        cards: RecyclerView,
        cardWidth: Int,
        section: HomeSection
    ) {
        val desiredHeight = CardMetrics.cardItemHeightPx(
            cardWidth,
            section.style,
            cards.resources.displayMetrics.density
        ) + cards.paddingTop + cards.paddingBottom
        val params = cards.layoutParams
        if (params.height != desiredHeight) {
            params.height = desiredHeight
            cards.layoutParams = params
        }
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

    companion object {
        private const val PAYLOAD_WIDTH = "section-width"
        private const val PAYLOAD_CONTENT = "section-content"
        private const val MAX_POOLED_CARDS_PER_STYLE = 24

        fun newCardPool(): RecyclerView.RecycledViewPool =
            RecyclerView.RecycledViewPool().apply {
                CardStyle.entries.forEach {
                    setMaxRecycledViews(it.ordinal, MAX_POOLED_CARDS_PER_STYLE)
                }
            }
    }
}
