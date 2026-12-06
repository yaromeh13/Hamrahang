package ir.hamrahang.tv.ui.settings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.R
import ir.hamrahang.tv.ui.TvIconFocusAnimator

data class SettingCategory(
    val title: String,
    val icon: Int
)

class SettingsCategoryAdapter(
    private val items: List<SettingCategory>,
    private val onSelected: (Int) -> Unit
) : RecyclerView.Adapter<SettingsCategoryAdapter.Holder>() {

    private var selected = 0

    inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val root = v.findViewById<View>(R.id.root)
        val icon = v.findViewById<ImageView>(R.id.icon)
        val title = v.findViewById<TextView>(R.id.title)

        init {
            root.setOnFocusChangeListener { _, hasFocus ->
                TvIconFocusAnimator.setFocused(icon, hasFocus)

                if (hasFocus) {
                    val old = selected
                    selected = bindingAdapterPosition

                    notifyItemChanged(old)
                    notifyItemChanged(selected)

                    onSelected(selected)
                }
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): Holder {
        return Holder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_setting_category, parent, false)
        )
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(
        holder: Holder,
        position: Int
    ) {
        val item = items[position]
        holder.title.text = item.title
        holder.icon.setImageResource(item.icon)
        TvIconFocusAnimator.setFocused(holder.icon, holder.root.hasFocus(), animate = false)
        holder.root.isSelected = position == selected
    }
}
