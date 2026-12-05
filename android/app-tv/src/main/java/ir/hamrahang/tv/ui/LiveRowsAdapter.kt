package ir.hamrahang.tv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.leanback.widget.BaseGridView
import androidx.leanback.widget.HorizontalGridView
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.SourceOwner
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.util.ImageResolver
import ir.hamrahang.tv.util.TvImageLoader

data class LiveOwnerRow(
    val owner: SourceOwner?,
    val items: List<LiveItem>,
    val mediaType: MediaType,
    val systemOwner: Boolean = false,
    val showHeader: Boolean = true
)

class LiveRowsAdapter(
    private var rows: List<LiveOwnerRow>,
    private val onItemClick: (LiveItem, List<LiveItem>) -> Unit,
    private val onItemFocus: (LiveItem) -> Unit
) : RecyclerView.Adapter<LiveRowsAdapter.RowVH>() {

    inner class RowVH(view: View) : RecyclerView.ViewHolder(view) {
        private val ownerHeader: View = view.findViewById(R.id.liveOwnerHeader)
        private val ownerIcon: ImageView = view.findViewById(R.id.liveOwnerIcon)
        private val ownerName: TextView = view.findViewById(R.id.liveOwnerName)
        private val recycler: HorizontalGridView = view.findViewById(R.id.liveCardsRecycler)

        fun bind(row: LiveOwnerRow, isFirstRow: Boolean) {
            ownerHeader.visibility = if (row.showHeader) View.VISIBLE else View.GONE
            if (row.systemOwner) {
                ownerName.text = if (row.mediaType == MediaType.VIDEO) "Live Video" else "Live Audio"
                ownerIcon.scaleType = ImageView.ScaleType.CENTER_INSIDE
                com.bumptech.glide.Glide.with(ownerIcon.context).clear(ownerIcon)
                ownerIcon.setImageResource(ir.hamrahang.core.R.drawable.ic_live)
            } else {
                ownerName.text = row.owner?.name?.takeIf { it.isNotBlank() } ?: "Unknown Owner"
                ownerIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                TvImageLoader.request(
                    ownerIcon,
                    ImageResolver.owner(row.owner),
                    ir.hamrahang.core.R.drawable.ic_live
                ).centerCrop().into(ownerIcon)
            }

            recycler.setNumRows(1)

            // Match Home rows: no extra gap between cards and the same trailing edge inset.
            recycler.setHorizontalSpacing(0)
            val edge = itemView.resources.getDimensionPixelSize(R.dimen.content_edge_spacing)
            recycler.setPaddingRelative(
                recycler.paddingStart,
                recycler.paddingTop,
                edge,
                recycler.paddingBottom
            )

            recycler.setWindowAlignment(BaseGridView.WINDOW_ALIGN_BOTH_EDGE)
            recycler.setWindowAlignmentOffset(0)
            recycler.setWindowAlignmentOffsetPercent(50f)
            recycler.setItemAlignmentOffset(0)
            recycler.setItemAlignmentOffsetPercent(50f)
            recycler.adapter = LiveAdapter(row.items, { item -> onItemClick(item, row.items) }, onItemFocus, isFirstRow)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_live_row, parent, false)
        return RowVH(view)
    }

    override fun onBindViewHolder(holder: RowVH, position: Int) {
        holder.bind(rows[position], position == 0)
    }

    override fun getItemCount(): Int = rows.size

    fun submit(newRows: List<LiveOwnerRow>) {
        rows = newRows
        notifyDataSetChanged()
    }
}
