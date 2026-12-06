package ir.hamrahang.tv.ui.library

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.R
import ir.hamrahang.tv.ui.TvIconFocusAnimator

data class LibraryTab(val titleRes: Int, val iconRes: Int, val accentColorRes: Int)

class LibraryTabAdapter(
    private val items: List<LibraryTab>,
    private val onSelected: (Int) -> Unit,
    private val onMoveDown: () -> Unit,
    private val onMoveToMenu: () -> Unit
) : RecyclerView.Adapter<LibraryTabAdapter.Holder>() {

    var selectedPosition: Int = 0
        private set

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val root: View = view.findViewById(R.id.root)
        val icon: ImageView = view.findViewById(R.id.icon)
        val title: TextView = view.findViewById(R.id.title)

        init {
            root.setOnFocusChangeListener { _, focused ->
                TvIconFocusAnimator.setFocused(icon, focused)
                if (focused) select(bindingAdapterPosition)
            }
            root.setOnClickListener { select(bindingAdapterPosition) }
            root.setOnKeyListener { _, keyCode, event ->
                if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false

                when {
                    keyCode == KeyEvent.KEYCODE_DPAD_DOWN -> {
                        onMoveDown()
                        true
                    }
                    bindingAdapterPosition == 0 &&
                        keyCode == if (root.layoutDirection == View.LAYOUT_DIRECTION_RTL)
                            KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT -> {
                        onMoveToMenu()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_setting_category, parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        holder.title.setText(item.titleRes)
        holder.icon.setImageResource(item.iconRes)
        holder.icon.setColorFilter(Color.WHITE)
        TvIconFocusAnimator.setFocused(holder.icon, holder.root.hasFocus(), animate = false)
        holder.root.isSelected = false
        val color = if (position == selectedPosition) {
            ContextCompat.getColor(holder.root.context, item.accentColorRes)
        } else Color.parseColor("#222222")
        holder.root.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = 16f * holder.root.resources.displayMetrics.density
        }
        holder.title.isSelected = position == selectedPosition
    }

    private fun select(position: Int) {
        if (position !in items.indices || position == selectedPosition) return
        val previous = selectedPosition
        selectedPosition = position
        notifyItemChanged(previous)
        notifyItemChanged(selectedPosition)
        onSelected(position)
    }
}
