package ir.hamrahang.tv.ui.search

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import ir.hamrahang.tv.data.taxonomy.TaxonomyOption

/** TV-owned card renderer; Core supplies only taxonomy identity, labels and colors. */
class TvTaxonomyDiscoveryView(
    context: Context,
    private val onSelect: (String, TaxonomyOption) -> Unit
) : LinearLayout(context) {
    private val density = resources.displayMetrics.density
    var firstFocusable: View? = null
        private set

    init {
        orientation = VERTICAL
        isFocusable = false
    }

    fun render(genres: List<TaxonomyOption>, modes: List<TaxonomyOption>) {
        removeAllViews()
        firstFocusable = null
        addSection(ir.hamrahang.core.R.string.Genres, "genre", genres.take(10))
        addSection(ir.hamrahang.core.R.string.Modes, "mode", modes.take(10))
    }

    private fun addSection(titleRes: Int, type: String, items: List<TaxonomyOption>) {
        if (items.isEmpty()) return
        addView(TextView(context).apply {
            text = context.getString(titleRes)
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 17f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
            setPadding((2 * density).toInt(), (10 * density).toInt(), 0, (6 * density).toInt())
            isFocusable = false
        }, LayoutParams(LayoutParams.MATCH_PARENT, (36 * density).toInt()))

        val grid = GridLayout(context).apply {
            columnCount = 5
            useDefaultMargins = false
            alignmentMode = GridLayout.ALIGN_BOUNDS
            isFocusable = false
        }
        items.forEach { option ->
            val card = TextView(context).apply {
                text = option.name
                gravity = Gravity.CENTER
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                textSize = 16f
                maxLines = 2
                setTextColor(0xFFFFFFFF.toInt())
                setPadding((12 * density).toInt(), 0, (12 * density).toInt(), 0)
                background = GradientDrawable().apply {
                    setColor(option.color)
                    cornerRadius = 9 * density
                }
                isFocusable = true
                isFocusableInTouchMode = true
                isClickable = true
                contentDescription = option.name
                setOnFocusChangeListener { focusedView, focused ->
                    (focusedView.background as? GradientDrawable)?.setStroke(
                        (if (focused) 3 else 0) * density.toInt(),
                        0xFFFFFFFF.toInt()
                    )
                    focusedView.animate().scaleX(if (focused) 1.035f else 1f)
                        .scaleY(if (focused) 1.035f else 1f).setDuration(130).start()
                }
                setOnClickListener { onSelect(type, option) }
                setOnKeyListener { _, keyCode, event ->
                    if (event.action == android.view.KeyEvent.ACTION_DOWN &&
                        keyCode == android.view.KeyEvent.KEYCODE_DPAD_CENTER
                    ) {
                        performClick()
                    } else false
                }
            }
            if (firstFocusable == null) firstFocusable = card
            val params = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ).apply {
                width = 0
                height = (78 * density).toInt()
                setMargins((4 * density).toInt(), (4 * density).toInt(), (4 * density).toInt(), (4 * density).toInt())
            }
            grid.addView(card, params)
        }
        addView(grid, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }
}
