package ir.hamrahang.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.app.databinding.ItemLibraryShortcutsBinding
import ir.hamrahang.app.databinding.ItemLibraryShortcutBinding

class LibraryShortcutsAdapter(
    private val onClick: (LibraryCategory) -> Unit
) : RecyclerView.Adapter<LibraryShortcutsAdapter.Holder>() {

    class Holder(val binding: ItemLibraryShortcutsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemLibraryShortcutsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        binding.shortcuts.layoutManager = GridLayoutManager(parent.context, 2)
        binding.shortcuts.isNestedScrollingEnabled = false
        return Holder(binding)
    }

    override fun getItemCount(): Int = 1

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.binding.shortcuts.adapter = ShortcutItemsAdapter(onClick)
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
