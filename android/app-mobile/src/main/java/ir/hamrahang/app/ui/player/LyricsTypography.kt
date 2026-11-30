package ir.hamrahang.app.ui.player

import android.content.Context
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import ir.hamrahang.app.R

/**
 * Uses the app's Yekan family for Arabic-script lyrics (including Persian),
 * and Android's native sans-serif family for other scripts.
 */
internal object LyricsTypography {
    private val arabicScriptRanges = listOf(
        0x0600..0x06FF,
        0x0750..0x077F,
        0x08A0..0x08FF,
        0xFB50..0xFDFF,
        0xFE70..0xFEFF
    )

    fun forText(context: Context, text: CharSequence?, bold: Boolean = false): Typeface {
        val value = text?.toString().orEmpty()
        val useYekan = value.any { char ->
            val code = char.code
            arabicScriptRanges.any { code in it }
        }
        val base = if (useYekan) {
            ResourcesCompat.getFont(context, R.font.font_family) ?: Typeface.DEFAULT
        } else {
            Typeface.create("sans-serif", Typeface.NORMAL)
        }
        return Typeface.create(base, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }
}
