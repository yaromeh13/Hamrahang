package ir.hamrahang.tv.remote

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log

/**
 * After device boot (or an app update), starts [TvRemoteKeepAliveService] only — never an Activity.
 * The TV home/launcher stays visible; the phone can discover this receiver once Wi‑Fi is up.
 * A short delay lets the network stack come online before NSD registration.
 */
class TvRemoteBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val app = context.applicationContext
        val pending = goAsync()
        // Wi‑Fi / NSD are often not ready at the exact boot broadcast.
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                Log.i(TAG, "starting remote keep-alive after $action")
                TvRemoteKeepAliveService.start(app)
            } catch (e: Exception) {
                Log.w(TAG, "keep-alive start failed after $action", e)
            } finally {
                pending.finish()
            }
        }, START_DELAY_MS)
    }

    companion object {
        private const val TAG = "TvRemoteBoot"
        private const val START_DELAY_MS = 12_000L
    }
}
