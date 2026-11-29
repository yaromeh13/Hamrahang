package ir.hamrahang.app.ui.player

import android.animation.ValueAnimator
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import ir.hamrahang.app.R

/**
 * Spotify / YouTube Music style: pull a soft color from the cover and wash
 * the player chrome with a muted gradient instead of a flat surface color.
 */
object ArtworkAtmosphere {

    private const val ANIM_MS = 420L

    fun apply(target: View, artwork: Any?, fallbackColor: Int = Color.parseColor("#1A1A1A")) {
        if (!target.isAttachedToWindow) {
            target.setBackgroundColor(fallbackColor)
            return
        }
        if (artwork == null) {
            animateTo(target, solid(fallbackColor))
            return
        }
        Glide.with(target)
            .asBitmap()
            .load(artwork)
            .override(64, 64)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    if (!target.isAttachedToWindow) return
                    Palette.from(resource).clearFilters().generate { palette ->
                        if (!target.isAttachedToWindow) return@generate
                        val base = pickColor(palette, fallbackColor)
                        animateTo(target, wash(base))
                    }
                }

                override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {
                    if (target.isAttachedToWindow) animateTo(target, solid(fallbackColor))
                }

                override fun onLoadFailed(errorDrawable: android.graphics.drawable.Drawable?) {
                    if (target.isAttachedToWindow) animateTo(target, solid(fallbackColor))
                }
            })
    }

    /** Extract one muted color from the cover and apply it as a flat background. */
    fun applySolidColor(
        target: View,
        artwork: Any?,
        fallbackColor: Int = Color.parseColor("#1A1A1A")
    ) {
        if (!target.isAttachedToWindow || artwork == null) {
            target.setBackgroundColor(fallbackColor)
            return
        }
        Glide.with(target)
            .asBitmap()
            .load(artwork)
            .override(64, 64)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    if (!target.isAttachedToWindow) return
                    Palette.from(resource).clearFilters().generate { palette ->
                        if (!target.isAttachedToWindow) return@generate
                        target.setBackgroundColor(pickColor(palette, fallbackColor))
                    }
                }

                override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {
                    if (target.isAttachedToWindow) target.setBackgroundColor(fallbackColor)
                }

                override fun onLoadFailed(errorDrawable: android.graphics.drawable.Drawable?) {
                    if (target.isAttachedToWindow) target.setBackgroundColor(fallbackColor)
                }
            })
    }

    /** Soft vertical wash: slightly lifted at the top, deeper at the bottom. */
    private fun wash(base: Int): GradientDrawable {
        val muted = ColorUtils.blendARGB(base, Color.BLACK, 0.35f)
        val top = ColorUtils.blendARGB(muted, Color.WHITE, 0.10f)
        val bottom = ColorUtils.blendARGB(muted, Color.BLACK, 0.55f)
        return GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(top, bottom))
    }

    private fun solid(color: Int): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(color, color))

    private fun pickColor(palette: Palette?, fallback: Int): Int {
        if (palette == null) return fallback
        val candidates = listOfNotNull(
            palette.darkMutedSwatch,
            palette.mutedSwatch,
            palette.darkVibrantSwatch,
            palette.vibrantSwatch,
            palette.dominantSwatch
        )
        val swatch = candidates.firstOrNull() ?: return fallback
        // Keep the wash dark enough for white icons/text.
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(swatch.rgb, hsl)
        hsl[1] = hsl[1].coerceIn(0.25f, 0.55f)
        hsl[2] = hsl[2].coerceIn(0.18f, 0.32f)
        return ColorUtils.HSLToColor(hsl)
    }

    private fun animateTo(target: View, next: GradientDrawable) {
        val from = (target.background as? ColorDrawable)?.color
            ?: (target.getTag(R.id.tag_atmosphere_color) as? Int)
            ?: Color.TRANSPARENT
        val toTop = (next.colors?.getOrNull(0)) ?: Color.TRANSPARENT
        target.setTag(R.id.tag_atmosphere_color, toTop)
        val animator = ValueAnimator.ofFloat(0f, 1f).setDuration(ANIM_MS)
        animator.addUpdateListener { anim ->
            val f = anim.animatedFraction
            val top = ColorUtils.blendARGB(from, toTop, f)
            val bottomColors = next.colors
            val toBottom = bottomColors?.getOrNull(1) ?: toTop
            val bottom = ColorUtils.blendARGB(
                ColorUtils.blendARGB(from, Color.BLACK, 0.4f),
                toBottom,
                f
            )
            target.background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(top, bottom)
            )
        }
        animator.start()
    }
}
