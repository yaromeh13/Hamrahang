package ir.hamrahang.app.cast

import android.widget.Toast
import androidx.fragment.app.FragmentActivity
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
        val factory = MediaRouteDialogFactory.getDefault()
        if (!route.isDefaultOrBluetooth && route.matchesSelector(selector)) {
            factory.onCreateControllerDialogFragment().show(fm, TAG)
        } else {
            val chooser = factory.onCreateChooserDialogFragment()
            chooser.routeSelector = selector
            chooser.show(fm, TAG)
        }
    }
}
