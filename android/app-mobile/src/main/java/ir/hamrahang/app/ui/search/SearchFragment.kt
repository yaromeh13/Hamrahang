package ir.hamrahang.app.ui.search

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.R
import ir.hamrahang.app.ui.AppDialogStyle
import ir.hamrahang.tv.data.local.SearchHistoryStore

/** Search input and history. Results open in See All after the user submits. */
open class SearchFragment : Fragment(R.layout.fragment_search) {

    private var searchInput: EditText? = null
    private var historyHeader: View? = null
    private var historyList: RecyclerView? = null
    private var hint: TextView? = null
    private var adapter: HistoryAdapter? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        searchInput = view.findViewById(R.id.searchInput)
        historyHeader = view.findViewById(R.id.searchHistoryHeader)
        historyList = view.findViewById(R.id.searchHistory)
        hint = view.findViewById(R.id.searchHint)
        adapter = HistoryAdapter(
            onSelect = { query ->
                searchInput?.setText(query)
                searchInput?.setSelection(searchInput?.text?.length ?: 0)
                submit(query)
            },
            onRemove = { query ->
                SearchHistoryStore.remove(requireContext(), query)
                renderHistory()
            }
        )
        historyList?.layoutManager = LinearLayoutManager(requireContext())
        historyList?.adapter = adapter
        view.findViewById<View>(R.id.searchClearAll).setOnClickListener { confirmClear() }

        searchInput?.setOnEditorActionListener { input, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                submit(input.text?.toString().orEmpty())
                true
            } else {
                false
            }
        }
        // Typing only filters the local history; nothing is sent until the user submits.
        searchInput?.doAfterTextChanged { renderHistory() }
        renderHistory()
    }

    override fun onResume() {
        super.onResume()
        renderHistory()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) renderHistory()
    }

    private fun submit(value: String) {
        val query = value.trim()
        if (query.isEmpty()) return
        val input = searchInput ?: return
        SearchHistoryStore.add(requireContext(), query)
        input.clearFocus()
        (requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
            ?.hideSoftInputFromWindow(input.windowToken, 0)
        (activity as? MainActivity)?.openSearchResults(query)
    }

    private fun renderHistory() {
        val context = context ?: return
        val typed = searchInput?.text?.toString()?.trim().orEmpty()
        val items = SearchHistoryStore.list(context)
            .filter { it.contains(typed, ignoreCase = true) }
        adapter?.submit(items)
        historyHeader?.isVisible = items.isNotEmpty()
        historyList?.isVisible = items.isNotEmpty()
        hint?.isVisible = items.isEmpty()
    }

    private fun confirmClear() {
        val context = requireContext()
        val dialog = AlertDialog.Builder(context)
            .setMessage(ir.hamrahang.core.R.string.search_history_clear_confirm)
            .setNegativeButton(ir.hamrahang.core.R.string.dialog_cancel, null)
            .setPositiveButton(ir.hamrahang.core.R.string.search_history_clear_all) { _, _ ->
                SearchHistoryStore.clear(context)
                renderHistory()
            }
            .create()
        AppDialogStyle.apply(dialog, context)
        dialog.show()
    }

    override fun onDestroyView() {
        searchInput = null
        historyHeader = null
        historyList = null
        hint = null
        adapter = null
        super.onDestroyView()
    }
}

private class HistoryAdapter(
    private val onSelect: (String) -> Unit,
    private val onRemove: (String) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.Holder>() {

    private var items: List<String> = emptyList()

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val query: TextView = view.findViewById(R.id.historyQuery)
        val remove: View = view.findViewById(R.id.historyRemove)
    }

    fun submit(next: List<String>) {
        if (next == items) return
        items = next
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_search_history, parent, false)
    )

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val value = items[position]
        holder.query.text = value
        holder.itemView.setOnClickListener { onSelect(value) }
        holder.remove.setOnClickListener { onRemove(value) }
    }
}
