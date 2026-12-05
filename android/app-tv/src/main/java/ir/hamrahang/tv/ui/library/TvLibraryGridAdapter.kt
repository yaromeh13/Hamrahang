package ir.hamrahang.tv.ui.library

import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.R

/** Reusable TV-native grid adapter shared by Library and Search category tabs. */
class TvLibraryGridAdapter(
    private var items: List<TvLibraryCard> = emptyList(),
    private val onClick: (TvLibraryCard, Int) -> Unit,
    private val onFocus: (TvLibraryCard) -> Unit,
    private val onNavigateUp: () -> Unit,
    private val isFirstRowPosition: (Int) -> Boolean
) : RecyclerView.Adapter<TvLibraryGridAdapter.Holder>() {
    private var wideCardWidthPx: Int? = null

    inner class Holder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        init {
            itemView.setOnFocusChangeListener { _, focused ->
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    TvMediaCard.setFocused(itemView, focused)
                    if (focused) onFocus(items[position])
                }
            }
            itemView.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN &&
                    keyCode == KeyEvent.KEYCODE_DPAD_UP &&
                    isFirstRowPosition(bindingAdapterPosition)
                ) {
                    onNavigateUp()
                    true
                } else false
            }
            itemView.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onClick(items[position], position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_tv_media_card, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        TvMediaCard.bind(holder.itemView, items[position], holder.itemView.hasFocus(), wideCardWidthPx)
    }

    override fun getItemCount(): Int = items.size

    fun setWideCardWidth(widthPx: Int?) {
        if (wideCardWidthPx == widthPx) return
        wideCardWidthPx = widthPx
        notifyDataSetChanged()
    }

    fun submit(newItems: List<TvLibraryCard>) {
        items = newItems
        notifyDataSetChanged()
    }
}
