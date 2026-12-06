package ir.hamrahang.tv.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.PathInterpolator
import android.widget.ImageView
import java.util.WeakHashMap
import kotlin.math.roundToInt

/**
 * Enlarges the drawable inside a fixed-size ImageView without scaling the View itself.
 */
object TvIconFocusAnimator {

    private const val NORMAL_PADDING_DP = 6f
    private const val FOCUSED_PADDING_DP = 1f
    private const val ANIMATION_DURATION_MS = 240L

    private val focusInterpolator = PathInterpolator(0.4f, 0f, 0.2f, 1f)
    private val animators = WeakHashMap<ImageView, ValueAnimator>()

    fun setFocused(
        image: ImageView,
        focused: Boolean,
        animate: Boolean = true
    ) {
        animators.remove(image)?.cancel()

        val density = image.resources.displayMetrics.density
        val targetPadding = if (focused) FOCUSED_PADDING_DP else NORMAL_PADDING_DP
        val targetPaddingPx = targetPadding * density
        val currentPaddingPx = image.paddingLeft.toFloat()

        if (!animate || currentPaddingPx == targetPaddingPx) {
            val padding = dpToPx(targetPadding, density)
            image.setPadding(padding, padding, padding, padding)
            return
        }

        val animator = ValueAnimator.ofFloat(currentPaddingPx, targetPaddingPx).apply {
            duration = ANIMATION_DURATION_MS
            interpolator = focusInterpolator
            addUpdateListener { valueAnimator ->
                val padding = (valueAnimator.animatedValue as Float).roundToInt()
                image.setPadding(padding, padding, padding, padding)
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (animators[image] === animation) {
                        animators.remove(image)
                    }
                }
            })
        }

        animators[image] = animator
        animator.start()
    }

    private fun dpToPx(value: Float, density: Float): Int =
        (value * density + 0.5f).toInt()
}
