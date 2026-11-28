package ir.hamrahang.app.ui.home

import android.content.res.Configuration
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.app.databinding.ItemLibraryShortcutsBinding
import ir.hamrahang.app.databinding.ItemLibraryShortcutBinding

class LibraryShortcutsAdapter(
    private val onClick: (LibraryCategory) -> Unit
) : RecyclerView.Adapter<LibraryShortcutsAdapter.Holder>() {

    private var shortcutsGrid: RecyclerView? = null

    class Holder(val binding: ItemLibraryShortcutsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemLibraryShortcutsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        val columns = if (
            parent.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        ) 3 else 2
        binding.shortcuts.layoutManager = GridLayoutManager(parent.context, columns)
        binding.shortcuts.isNestedScrollingEnabled = false
        shortcutsGrid = binding.shortcuts
        return Holder(binding)
    }

    override fun getItemCount(): Int = 1

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.binding.shortcuts.adapter = ShortcutItemsAdapter(onClick)
    }

    /** Keep the six cards at 2x3 in portrait and 3x2 in landscape. */
    fun updateOrientation(configuration: Configuration) {
        val columns = if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 3 else 2
        (shortcutsGrid?.layoutManager as? GridLayoutManager)?.let { manager ->
            if (manager.spanCount != columns) manager.spanCount = columns
        }
    }

    private class ShortcutItemsAdapter(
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

        override fun getItemCount(): Int = LibraryCategory.entries.size

        override fun onBindViewHolder(holder: ItemHolder, position: Int) {
            val category = LibraryCategory.entries[position]
            val binding = holder.binding
            binding.title.setText(category.titleRes)
            binding.icon.setImageResource(category.iconRes)
            binding.iconPanel.setBackgroundColor(category.accentColor)
            holder.itemView.setOnClickListener { onClick(category) }
        }
    }
}
