package ir.hamrahang.tv.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import java.util.WeakHashMap

/**
 * Enlarges the drawable inside a fixed-size ImageView without scaling the View itself.
 */
object TvIconFocusAnimator {

    private const val NORMAL_PADDING_DP = 9f
    private const val FOCUSED_PADDING_DP = 2f
    private const val ANIMATION_DURATION_MS = 170L

    private val animators = WeakHashMap<ImageView, ValueAnimator>()

    fun setFocused(
        image: ImageView,
        focused: Boolean,
        animate: Boolean = true
    ) {
        animators.remove(image)?.cancel()

        val density = image.resources.displayMetrics.density
        val targetPadding = dpToPx(
            if (focused) FOCUSED_PADDING_DP else NORMAL_PADDING_DP,
            density
        )
        val currentPadding = image.paddingLeft

        if (!animate || currentPadding == targetPadding) {
            image.setPadding(targetPadding, targetPadding, targetPadding, targetPadding)
            return
        }

        val animator = ValueAnimator.ofInt(currentPadding, targetPadding).apply {
            duration = ANIMATION_DURATION_MS
            interpolator = DecelerateInterpolator()
            addUpdateListener { valueAnimator ->
                val padding = valueAnimator.animatedValue as Int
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
