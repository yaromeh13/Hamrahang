package ir.hamrahang.app.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import ir.hamrahang.core.ui.DialogAppearance

/** Mobile renderer for the shared Core dialog appearance. */
object AppDialogStyle {
    fun apply(
        dialog: AlertDialog,
        context: Context,
        positiveColor: Int = DialogAppearance.positiveColor
    ) {
        dialog.setOnShowListener {
            val density = context.resources.displayMetrics.density
            val background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(DialogAppearance.backgroundColor)
                cornerRadius = DialogAppearance.cornerRadiusDp * density
                setStroke(
                    (DialogAppearance.strokeWidthDp * density).toInt().coerceAtLeast(1),
                    DialogAppearance.strokeColor
                )
            }
            dialog.window?.setBackgroundDrawable(background)
            dialog.findViewById<TextView>(androidx.appcompat.R.id.alertTitle)
                ?.setTextColor(DialogAppearance.titleColor)
            dialog.findViewById<TextView>(android.R.id.message)
                ?.setTextColor(DialogAppearance.messageColor)
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                ?.setTextColor(DialogAppearance.negativeColor)
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                ?.setTextColor(positiveColor)
        }
    }
}
