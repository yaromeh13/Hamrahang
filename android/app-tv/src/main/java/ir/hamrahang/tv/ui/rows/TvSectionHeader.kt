package ir.hamrahang.tv.ui.rows

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import ir.hamrahang.tv.R

/** Reusable Android TV section heading shared by content rows and discovery screens. */
class TvSectionHeader @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    init {
        id = R.id.rowHeader
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPaddingRelative(dp(16), 0, 0, dp(10))
        isFocusable = false

        addView(ImageView(context).apply {
            id = R.id.rowIcon
            layoutParams = LayoutParams(dp(34), dp(34))
            background = context.getDrawable(R.drawable.card_thumbnail_surface)
            scaleType = ImageView.ScaleType.CENTER_CROP
            visibility = GONE
            isFocusable = false
        })

        addView(TextView(context).apply {
            id = R.id.rowTitle
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 20f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            isFocusable = false
        })
    }
}
