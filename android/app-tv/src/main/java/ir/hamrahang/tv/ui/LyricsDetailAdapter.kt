package ir.hamrahang.tv.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.R
import ir.hamrahang.tv.lyrics.LyricsLine
import ir.hamrahang.tv.lyrics.LyricsPreferences

class LyricsDetailAdapter(
    private val preferences: LyricsPreferences,
    private val playerMode: Boolean,
    private val onLineClick: (LyricsLine) -> Unit
) : RecyclerView.Adapter<LyricsDetailAdapter.Holder>() {

    private var lines: List<LyricsLine> = emptyList()
    private var activeIndex = -1

    fun submit(next: List<LyricsLine>, active: Int, synced: Boolean) {
        lines = next
        activeIndex = if (synced) active else -1
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val density = parent.resources.displayMetrics.density
        val text = TextView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (8 * density).toInt() }
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            textDirection = View.TEXT_DIRECTION_FIRST_STRONG
            setPadding(
                (24 * density).toInt(),
                (14 * density).toInt(),
                (24 * density).toInt(),
                (14 * density).toInt()
            )
            minHeight = (56 * density).toInt()
            setTextColor(Color.WHITE)
            isFocusable = true
            isFocusableInTouchMode = true
            background = parent.context.getDrawable(R.drawable.bg_settings_row_focus)
        }
        return Holder(text)
    }

    override fun getItemCount(): Int = lines.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val line = lines[position]
        val active = position == activeIndex
        holder.text.apply {
            text = line.text
            textSize = preferences.fontSize.toFloat()
            typeface = resolveTypeface(line.text, this.context)
            setTypeface(typeface, if (active) Typeface.BOLD else Typeface.NORMAL)
            alpha = if (playerMode && activeIndex >= 0 && !active) 0.62f else 1f
            isClickable = playerMode && line.timeMs != null
            setOnClickListener {
                if (playerMode && line.timeMs != null) onLineClick(line)
            }
            background = if (active) GradientDrawable().apply {
                setColor(0x2EFFFFFF)
                cornerRadius = 12f * resources.displayMetrics.density
            } else context.getDrawable(R.drawable.bg_settings_row_focus)
        }
    }


    private fun resolveTypeface(value: CharSequence, context: Context): Typeface {
        val selected = when (preferences.fontFamily) {
            "f1" -> ResourcesCompat.getFont(context, R.font.vazir) ?: Typeface.DEFAULT
            "f2" -> Typeface.SERIF
            "f3" -> Typeface.create("sans-serif", Typeface.NORMAL)
            "f4" -> Typeface.MONOSPACE
            else -> null
        }
        if (selected != null) return selected

        val arabicScriptRanges = listOf(
            0x0600..0x06FF,
            0x0750..0x077F,
            0x08A0..0x08FF,
            0xFB50..0xFDFF,
            0xFE70..0xFEFF
        )
        val containsArabicScript = value.any { char ->
            arabicScriptRanges.any { char.code in it }
        }
        return if (containsArabicScript) {
            ResourcesCompat.getFont(context, R.font.font_family) ?: Typeface.DEFAULT
        } else {
            Typeface.create("sans-serif", Typeface.NORMAL)
        }
    }

    class Holder(val text: TextView) : RecyclerView.ViewHolder(text)
}
