package ir.hamrahang.tv.ui

import android.animation.ValueAnimator
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import java.util.WeakHashMap

/**
 * Resizes the drawable's available bounds without scaling the ImageView itself.
 * The 42dp tab icon slot stays fixed; the drawable is rendered at 24dp normally
 * and approximately 32dp while focused.
 */
object TvIconFocusAnimator {

    private const val NORMAL_PADDING_DP = 9f
    private const val FOCUSED_PADDING_DP = 5f
    private const val ANIMATION_DURATION_MS = 170L

    private val runningAnimations = WeakHashMap<ImageView, ValueAnimator>()

    fun animate(view: ImageView, focused: Boolean) {
        val density = view.resources.displayMetrics.density
        val targetPadding = ((if (focused) FOCUSED_PADDING_DP else NORMAL_PADDING_DP) * density)
            .toInt()

        if (view.paddingLeft == targetPadding &&
            view.paddingTop == targetPadding &&
            view.paddingRight == targetPadding &&
            view.paddingBottom == targetPadding
        ) {
            return
        }

        runningAnimations.remove(view)?.cancel()

        val startPadding = view.paddingLeft
        val animator = ValueAnimator.ofInt(startPadding, targetPadding).apply {
            duration = ANIMATION_DURATION_MS
            interpolator = DecelerateInterpolator()
            addUpdateListener { animation ->
                val padding = animation.animatedValue as Int
                view.setPadding(padding, padding, padding, padding)
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (runningAnimations[view] === this@apply) {
                        runningAnimations.remove(view)
                    }
                }
            })
        }

        runningAnimations[view] = animator
        animator.start()
    }
}
