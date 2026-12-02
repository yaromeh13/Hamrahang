package ir.hamrahang.app.ui.player

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.widget.FrameLayout

/**
 * Container that sees every touch event (dispatchTouchEvent) and feeds a ScaleGestureDetector,
 * so pinch-zoom works regardless of which child (RecyclerView, clickable lines) handles the touch.
 * Single-finger touches are never consumed here; once a second finger lands (or a scale is in
 * progress) children get ACTION_CANCEL and the rest of the gesture belongs to this layout.
 */
class PinchZoomLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    /** Called with the incremental scale factor of each pinch step. */
    var onScaleStep: ((Float) -> Unit)? = null

    val isScaling: Boolean get() = detector.isInProgress

    private var consuming = false

    private val detector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }

            override fun onScale(detector: ScaleGestureDetector): Boolean {
                onScaleStep?.invoke(detector.scaleFactor)
                return true
            }
        }
    )

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        detector.onTouchEvent(ev)
        val handled = super.dispatchTouchEvent(ev)
        if (ev.actionMasked == MotionEvent.ACTION_UP || ev.actionMasked == MotionEvent.ACTION_CANCEL) {
            consuming = false
        }
        return handled
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (ev.pointerCount > 1 || detector.isInProgress) {
            consuming = true
            return true
        }
        return super.onInterceptTouchEvent(ev)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean = consuming || super.onTouchEvent(event)
}
