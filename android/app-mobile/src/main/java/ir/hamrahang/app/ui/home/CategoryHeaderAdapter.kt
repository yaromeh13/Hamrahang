package ir.hamrahang.app.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.app.R

/** One category title with its See All action, above the preview rows of the All tab. */
class CategoryHeaderAdapter(
    private val title: String,
    private val onSeeAll: () -> Unit
) : RecyclerView.Adapter<CategoryHeaderAdapter.Holder>() {

    class Holder(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_search_category, parent, false)
    )

    override fun getItemCount(): Int = 1

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.itemView.findViewById<TextView>(R.id.categoryTitle).text = title
        holder.itemView.findViewById<View>(R.id.categorySeeAll).setOnClickListener { onSeeAll() }
    }
}
