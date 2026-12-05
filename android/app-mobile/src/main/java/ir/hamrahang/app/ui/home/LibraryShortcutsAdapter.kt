package ir.hamrahang.app.ui.home

import android.content.res.Configuration
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.app.databinding.ItemLibraryShortcutsBinding
import ir.hamrahang.app.databinding.ItemLibraryShortcutBinding

class LibraryShortcutsAdapter(
    /** Settings shows every box in portrait too; Home keeps the extra ones for landscape. */
    private val showAllInPortrait: Boolean = false,
    private val onClick: (LibraryCategory) -> Unit
) : RecyclerView.Adapter<LibraryShortcutsAdapter.Holder>() {

    class Holder(val binding: ItemLibraryShortcutsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemLibraryShortcutsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        binding.shortcuts.isNestedScrollingEnabled = false
        return Holder(binding)
    }

    override fun getItemCount(): Int = 1

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val landscape = holder.itemView.resources.configuration.orientation ==
            Configuration.ORIENTATION_LANDSCAPE
        val categories = if (landscape || showAllInPortrait) {
            LibraryCategory.entries.toList()
        } else {
            LibraryCategory.entries.filter { it < LibraryCategory.ALBUMS }
        }
        holder.binding.shortcuts.layoutManager =
            GridLayoutManager(holder.itemView.context, if (landscape) 4 else 2)
        holder.binding.shortcuts.adapter = ShortcutItemsAdapter(categories, onClick)
    }

    /** 2 columns in portrait and 4 in landscape; call after a rotation. */
    fun updateOrientation() {
        notifyItemChanged(0)
    }

    private class ShortcutItemsAdapter(
        private val categories: List<LibraryCategory>,
        private val onClick: (LibraryCategory) -> Unit
    ) : RecyclerView.Adapter<ShortcutItemsAdapter.ItemHolder>() {

        class ItemHolder(val binding: ItemLibraryShortcutBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemHolder {
            val binding = ItemLibraryShortcutBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ItemHolder(binding)
        }

        override fun getItemCount(): Int = categories.size

        override fun onBindViewHolder(holder: ItemHolder, position: Int) {
            val category = categories[position]
            val binding = holder.binding
            binding.title.setText(category.titleRes)
            binding.icon.setImageResource(category.iconRes)
            binding.iconPanel.setBackgroundColor(holder.itemView.context.getColor(category.accentColorRes))
            holder.itemView.setOnClickListener { onClick(category) }
        }
    }
}
