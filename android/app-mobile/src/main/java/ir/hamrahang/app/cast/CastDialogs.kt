package ir.hamrahang.app.cast

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.mediarouter.app.MediaRouteChooserDialogFragment
import androidx.mediarouter.app.MediaRouteControllerDialogFragment
import androidx.mediarouter.app.MediaRouteDialogFactory
import androidx.mediarouter.media.MediaRouter
import ir.hamrahang.app.R

/** Opens the standard Cast device picker, or the controller (disconnect) dialog while connected. */
object CastDialogs {
    private const val TAG = "cast_route_dialog"

    fun show(activity: FragmentActivity) {
        val context = CastBridge.castContext
        val selector = context?.mergedSelector
        if (context == null || selector == null) {
            Toast.makeText(activity, R.string.cast_unavailable, Toast.LENGTH_SHORT).show()
            return
        }
        val fm = activity.supportFragmentManager
        if (fm.findFragmentByTag(TAG) != null) return
        val route = MediaRouter.getInstance(activity).selectedRoute
        val factory = HamrahangCastDialogFactory
        if (!route.isDefaultOrBluetooth && route.matchesSelector(selector)) {
            factory.onCreateControllerDialogFragment().show(fm, TAG)
        } else {
            val chooser = factory.onCreateChooserDialogFragment()
            chooser.routeSelector = selector
            chooser.show(fm, TAG)
        }
    }
}

private object HamrahangCastDialogFactory : MediaRouteDialogFactory() {
    override fun onCreateChooserDialogFragment(): MediaRouteChooserDialogFragment =
        HamrahangCastChooserDialogFragment()

    override fun onCreateControllerDialogFragment(): MediaRouteControllerDialogFragment =
        HamrahangCastControllerDialogFragment()
}

class HamrahangCastChooserDialogFragment : MediaRouteChooserDialogFragment() {
    override fun onStart() {
        super.onStart()
        applyHamrahangDialogBackground()
    }
}

class HamrahangCastControllerDialogFragment : MediaRouteControllerDialogFragment() {
    override fun onStart() {
        super.onStart()
        dialog?.window?.let { window ->
            // The dynamic Cast controller uses a tall window by default.
            // Keep its content-sized popup bounds so the rounded background
            // surrounds the dialog instead of filling the screen behind it.
            window.setLayout(
                window.attributes.width,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        applyHamrahangDialogBackground()
    }
}

private fun MediaRouteChooserDialogFragment.applyHamrahangDialogBackground() {
    applyHamrahangCastBackground()
}

private fun MediaRouteControllerDialogFragment.applyHamrahangDialogBackground() {
    applyHamrahangCastBackground()
}

private fun androidx.fragment.app.DialogFragment.applyHamrahangCastBackground() {
    val density = requireContext().resources.displayMetrics.density
    val background = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        setColor(Color.parseColor("#202027"))
        cornerRadius = 20f * density
        setStroke(
            (density * 1f).toInt().coerceAtLeast(1),
            Color.parseColor("#2FFFFFFF")
        )
    }
    dialog?.window?.setBackgroundDrawable(background)
}
