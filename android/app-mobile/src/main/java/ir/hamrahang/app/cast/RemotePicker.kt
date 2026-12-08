package ir.hamrahang.app.cast

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.mediarouter.media.MediaRouteSelector
import androidx.mediarouter.media.MediaRouter
import ir.hamrahang.app.R
import ir.hamrahang.app.remote.DlnaDevice
import ir.hamrahang.app.remote.DlnaDiscovery
import ir.hamrahang.app.remote.DlnaLink
import ir.hamrahang.app.remote.TvDevice
import ir.hamrahang.app.remote.TvDiscovery
import ir.hamrahang.app.remote.TvLink
import ir.hamrahang.app.ui.AppDialogStyle
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * One list for every playback target: Hamrahang TV apps found on the network and Cast devices.
 * Shows a disconnect row while a target is active.
 */
object RemotePicker {
    private const val SECONDARY = "#BFC0C8"

    fun show(activity: FragmentActivity) {
        val density = activity.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        val list = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
        val scroll = ScrollView(activity).apply { addView(list) }
        val dialog = AlertDialog.Builder(activity)
            .setTitle(R.string.remote_picker_title)
            .setView(scroll)
            .setNegativeButton(android.R.string.cancel, null)
            .create()
        AppDialogStyle.apply(dialog, activity)

        val router = MediaRouter.getInstance(activity)
        val selector: MediaRouteSelector? = CastBridge.castContext?.mergedSelector

        fun header(text: String) = TextView(activity).apply {
            this.text = text
            setTextColor(Color.parseColor(SECONDARY))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(14), 0, dp(6))
            textAlignment = View.TEXT_ALIGNMENT_VIEW_START
        }

        fun row(title: String, subtitle: String?, onClick: () -> Unit) = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(12), dp(4), dp(12))
            isClickable = true
            isFocusable = true
            val ripple = android.util.TypedValue()
            activity.theme.resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)
            setBackgroundResource(ripple.resourceId)
            addView(TextView(activity).apply {
                text = title
                setTextColor(Color.WHITE)
                textSize = 16f
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            })
            if (!subtitle.isNullOrBlank()) addView(TextView(activity).apply {
                text = subtitle
                setTextColor(Color.parseColor(SECONDARY))
                textSize = 12f
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
            })
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        fun hint(text: String) = TextView(activity).apply {
            this.text = text
            setTextColor(Color.parseColor(SECONDARY))
            textSize = 13f
            setPadding(dp(4), dp(4), dp(4), dp(8))
            textAlignment = View.TEXT_ALIGNMENT_VIEW_START
        }

        var discoveryStartedAt = 0L

        fun render() {
            list.removeAllViews()
            val label = RemotePlaybackRouter.connectedLabel.value
            if (label != null) {
                list.addView(header(activity.getString(R.string.remote_connected_header)))
                list.addView(row(
                    activity.getString(R.string.remote_playing_on, label.ifBlank { "—" }),
                    activity.getString(R.string.remote_disconnect)
                ) {
                    dialog.dismiss()
                    RemotePlaybackRouter.disconnectActive()
                })
                val volumeTarget = when {
                    RemotePlaybackRouter.isActive(DlnaLink) && DlnaLink.supportsVolume -> DlnaVolume
                    RemotePlaybackRouter.isActive(TvLink) && TvLink.supportsVolume -> HamrahangTvVolume
                    else -> null
                }
                if (volumeTarget != null) {
                    list.addView(hint(activity.getString(R.string.remote_volume)))
                    list.addView(android.widget.SeekBar(activity).apply {
                        max = 100
                        progress = volumeTarget.volume ?: 30
                        setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                            override fun onProgressChanged(bar: android.widget.SeekBar?, value: Int, fromUser: Boolean) {
                                if (fromUser) volumeTarget.setVolume(value)
                            }
                            override fun onStartTrackingTouch(bar: android.widget.SeekBar?) = Unit
                            override fun onStopTrackingTouch(bar: android.widget.SeekBar?) = Unit
                        })
                    })
                }
                val muteTarget = when {
                    RemotePlaybackRouter.isActive(DlnaLink) && DlnaLink.supportsMute -> DlnaVolume
                    RemotePlaybackRouter.isActive(TvLink) && TvLink.supportsMute -> HamrahangTvVolume
                    else -> null
                }
                if (muteTarget != null) {
                    val isMuted = muteTarget.muted == true
                    list.addView(row(
                        activity.getString(
                            if (isMuted) R.string.remote_unmute else R.string.remote_mute
                        ),
                        null
                    ) {
                        muteTarget.setMuted(!isMuted)
                        render()
                    })
                }
            }

            list.addView(header(activity.getString(R.string.remote_section_tv)))
            val tvs = TvDiscovery.devices.value
            if (tvs.isEmpty()) {
                val waited = discoveryStartedAt > 0L &&
                    System.currentTimeMillis() - discoveryStartedAt >= TV_EMPTY_HINT_AFTER_MS
                list.addView(
                    hint(
                        activity.getString(
                            if (waited) R.string.remote_tv_open_hint else R.string.remote_searching
                        )
                    )
                )
            }
            tvs.forEach { tv ->
                val status = activity.getString(
                    if (TvLink.isPaired(tv.id)) R.string.remote_paired else R.string.remote_needs_pairing
                )
                list.addView(row(tv.name, status) {
                    dialog.dismiss()
                    connectTv(activity, tv)
                })
            }

            list.addView(header(activity.getString(R.string.remote_section_dlna)))
            val dlnaDevices = DlnaDiscovery.devices.value
            if (dlnaDevices.isEmpty()) list.addView(hint(activity.getString(R.string.remote_dlna_none)))
            dlnaDevices.forEach { tv ->
                list.addView(row(tv.name, activity.getString(R.string.remote_dlna_hint)) {
                    dialog.dismiss()
                    connectDlna(activity, tv)
                })
            }

            if (selector != null) {
                list.addView(header(activity.getString(R.string.remote_section_cast)))
                val routes = router.routes.filter {
                    !it.isDefaultOrBluetooth && it.isEnabled && it.matchesSelector(selector)
                }
                if (routes.isEmpty()) list.addView(hint(activity.getString(R.string.remote_no_cast)))
                routes.forEach { route ->
                    list.addView(row(route.name, route.description) {
                        dialog.dismiss()
                        router.selectRoute(route)
                    })
                }
            }
        }

        val routerCallback = object : MediaRouter.Callback() {
            override fun onRouteAdded(router: MediaRouter, route: MediaRouter.RouteInfo) = render()
            override fun onRouteRemoved(router: MediaRouter, route: MediaRouter.RouteInfo) = render()
            override fun onRouteChanged(router: MediaRouter, route: MediaRouter.RouteInfo) = render()
        }
        var collectJob: Job? = null
        val mainHandler = Handler(Looper.getMainLooper())
        val refreshEmptyHint = Runnable { render() }

        // Not a show listener: AppDialogStyle already owns the dialog's OnShowListener.
        fun begin() {
            discoveryStartedAt = System.currentTimeMillis()
            TvDiscovery.start(activity)
            DlnaDiscovery.start(activity)
            if (selector != null) {
                router.addCallback(
                    selector, routerCallback,
                    MediaRouter.CALLBACK_FLAG_REQUEST_DISCOVERY or MediaRouter.CALLBACK_FLAG_PERFORM_ACTIVE_SCAN
                )
            }
            collectJob = activity.lifecycleScope.launch {
                launch { TvDiscovery.devices.collect { render() } }
                launch { DlnaDiscovery.devices.collect { render() } }
                launch { RemotePlaybackRouter.connectedLabel.collect { render() } }
            }
            // After a short search, explain that the TV app must be open / keep-alive running.
            mainHandler.postDelayed(refreshEmptyHint, TV_EMPTY_HINT_AFTER_MS)
        }
        dialog.setOnDismissListener {
            collectJob?.cancel()
            mainHandler.removeCallbacks(refreshEmptyHint)
            TvDiscovery.stop()
            DlnaDiscovery.stop()
            if (selector != null) router.removeCallback(routerCallback)
        }
        render()
        dialog.show()
        begin()
    }

    private const val TV_EMPTY_HINT_AFTER_MS = 3_500L

    private interface VolumeControls {
        val volume: Int?
        val muted: Boolean?
        fun setVolume(level: Int)
        fun setMuted(mute: Boolean)
    }

    private object DlnaVolume : VolumeControls {
        override val volume: Int? get() = DlnaLink.volume
        override val muted: Boolean? get() = DlnaLink.muted
        override fun setVolume(level: Int) = DlnaLink.setVolume(level)
        override fun setMuted(mute: Boolean) = DlnaLink.setMuted(mute)
    }

    private object HamrahangTvVolume : VolumeControls {
        override val volume: Int? get() = TvLink.volume
        override val muted: Boolean? get() = TvLink.muted
        override fun setVolume(level: Int) = TvLink.setVolume(level)
        override fun setMuted(mute: Boolean) = TvLink.setMuted(mute)
    }

    private fun connectDlna(activity: FragmentActivity, tv: DlnaDevice) {
        Toast.makeText(activity, activity.getString(R.string.remote_connecting, tv.name), Toast.LENGTH_SHORT).show()
        DlnaLink.connect(tv) { error ->
            if (error != null) Toast.makeText(activity, R.string.remote_dlna_failed, Toast.LENGTH_LONG).show()
        }
    }

    private fun connectTv(activity: FragmentActivity, tv: TvDevice) {
        Toast.makeText(activity, activity.getString(R.string.remote_connecting, tv.name), Toast.LENGTH_SHORT).show()
        var codeDialog: AlertDialog? = null
        TvLink.connect(
            tv,
            onNeedCode = { retry -> codeDialog = askCode(activity, tv, retry, codeDialog) },
            onDone = { error ->
                codeDialog?.dismiss()
                if (error != null) {
                    val message = when (error) {
                        "pair" -> R.string.remote_pair_failed
                        else -> R.string.remote_connect_failed
                    }
                    Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    private fun askCode(activity: Activity, tv: TvDevice, retry: Boolean, previous: AlertDialog?): AlertDialog {
        previous?.dismiss()
        val density = activity.resources.displayMetrics.density
        val input = EditText(activity).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = activity.getString(R.string.remote_pair_hint)
            gravity = Gravity.CENTER
            textSize = 24f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#80FFFFFF"))
            filters = arrayOf(android.text.InputFilter.LengthFilter(6))
        }
        val box = LinearLayout(activity).apply {
            setPadding((24 * density).toInt(), (8 * density).toInt(), (24 * density).toInt(), 0)
            addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        val dialog = AlertDialog.Builder(activity)
            .setTitle(activity.getString(R.string.remote_pair_title, tv.name))
            .setMessage(if (retry) R.string.remote_pair_wrong else R.string.remote_pair_message)
            .setView(box)
            .setCancelable(false)
            .setPositiveButton(android.R.string.ok) { _, _ -> TvLink.submitCode(input.text.toString()) }
            .setNegativeButton(android.R.string.cancel) { _, _ -> TvLink.cancelPairing() }
            .create()
        AppDialogStyle.apply(dialog, activity)
        dialog.show()
        return dialog
    }
}
