package ir.hamrahang.app.ui.search

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import ir.hamrahang.tv.data.taxonomy.TaxonomyOption

/** Mobile-owned rectangular card presentation for the shared Core taxonomy options. */
class TaxonomyDiscoveryView(
    context: Context,
    private val onSelect: (String, TaxonomyOption) -> Unit
) : LinearLayout(context) {
    private val density = resources.displayMetrics.density

    init {
        orientation = VERTICAL
    }

    fun render(genres: List<TaxonomyOption>, modes: List<TaxonomyOption>, columns: Int) {
        removeAllViews()
        addSection(ir.hamrahang.core.R.string.Genres, "genre", genres.take(10), columns)
        addSection(ir.hamrahang.core.R.string.Modes, "mode", modes.take(10), columns)
    }

    private fun addSection(titleRes: Int, type: String, items: List<TaxonomyOption>, columns: Int) {
        if (items.isEmpty()) return
        // Reuse the exact title typography used by category headers in Search's All tab.
        val header = LayoutInflater.from(context)
            .inflate(ir.hamrahang.app.R.layout.view_search_section_title, this, false) as TextView
        header.text = context.getString(titleRes)
        header.setPadding((10 * density).toInt(), (12 * density).toInt(), 0, (6 * density).toInt())
        addView(header, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        val grid = GridLayout(context).apply {
            columnCount = columns
            useDefaultMargins = false
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }
        items.forEach { option ->
            val card = TextView(context).apply {
                text = option.name
                gravity = Gravity.CENTER
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                textSize = 13f
                maxLines = 2
                setTextColor(0xFFFFFFFF.toInt())
                setPadding((6 * density).toInt(), 0, (6 * density).toInt(), 0)
                background = GradientDrawable().apply {
                    setColor(option.color)
                    cornerRadius = 10 * density
                }
                isFocusable = true
                isClickable = true
                contentDescription = option.name
                setOnClickListener { onSelect(type, option) }
            }
            val params = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ).apply {
                width = 0
                height = (64 * density).toInt()
                setMargins((3 * density).toInt(), (3 * density).toInt(), (3 * density).toInt(), (3 * density).toInt())
            }
            grid.addView(card, params)
        }
        addView(grid, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }
}
