package ir.hamrahang.app.ui.player

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.app.R
import ir.hamrahang.tv.lyrics.LyricsLine

class LyricsDetailAdapter(
    private val playerMode: Boolean,
    private val onTimedLineClick: (LyricsLine) -> Unit
) : RecyclerView.Adapter<LyricsDetailAdapter.LineHolder>() {

    private var lines: List<LyricsLine> = emptyList()
    private var activeIndex = -1
    private var textSizeSp = 18f

    fun setTextSizeSp(size: Float) {
        val nextSize = size.coerceIn(14f, 38f)
        if (kotlin.math.abs(nextSize - textSizeSp) < 0.25f) return
        textSizeSp = nextSize
        notifyDataSetChanged()
    }

    fun submit(next: List<LyricsLine>, active: Int, synced: Boolean) {
        lines = next
        activeIndex = if (synced) active else -1
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LineHolder {
        val density = parent.resources.displayMetrics.density
        val text = TextView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (8 * density).toInt()
            }
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            textDirection = View.TEXT_DIRECTION_FIRST_STRONG
            setPadding(
                (20 * density).toInt(),
                (14 * density).toInt(),
                (20 * density).toInt(),
                (14 * density).toInt()
            )
            minHeight = (52 * density).toInt()
            setTextColor(Color.WHITE)
            textSize = textSizeSp
        }
        return LineHolder(text)
    }

    override fun getItemCount(): Int = lines.size

    override fun onBindViewHolder(holder: LineHolder, position: Int) {
        val line = lines[position]
        val active = position == activeIndex
        holder.text.apply {
            text = line.text
            textSize = this@LyricsDetailAdapter.textSizeSp
            typeface = LyricsTypography.forText(context, line.text, bold = active)
            alpha = if (playerMode && activeIndex >= 0 && !active) 0.62f else 1f
            isClickable = playerMode && line.timeMs != null
            setOnClickListener {
                if (playerMode && line.timeMs != null) onTimedLineClick(line)
            }
            background = GradientDrawable().apply {
                setColor(if (active) 0x2EFFFFFF else Color.TRANSPARENT)
                cornerRadius = 12f * resources.displayMetrics.density
            }
        }
    }

    class LineHolder(val text: TextView) : RecyclerView.ViewHolder(text)
}
