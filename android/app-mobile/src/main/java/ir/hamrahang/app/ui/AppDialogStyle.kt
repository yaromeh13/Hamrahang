package ir.hamrahang.app.ui

import android.content.Context
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat

/** Mobile renderer for shared Core dialog resources. */
object AppDialogStyle {
    fun apply(
        dialog: AlertDialog,
        context: Context,
        positiveColor: Int? = null
    ) {
        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawableResource(ir.hamrahang.core.R.drawable.bg_dialog)

            dialog.findViewById<TextView>(androidx.appcompat.R.id.alertTitle)
                ?.setTextAppearance(context, ir.hamrahang.core.R.style.HamrahangDialogTitle)
            dialog.findViewById<TextView>(android.R.id.message)
                ?.setTextAppearance(context, ir.hamrahang.core.R.style.HamrahangDialogMessage)

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.apply {
                setTextAppearance(context, ir.hamrahang.core.R.style.HamrahangDialogNegativeButton)
                setTextColor(ContextCompat.getColor(context, ir.hamrahang.core.R.color.dialog_negative))
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                setTextAppearance(context, ir.hamrahang.core.R.style.HamrahangDialogPositiveButton)
                setTextColor(
                    positiveColor ?: ContextCompat.getColor(context, ir.hamrahang.core.R.color.dialog_positive)
                )
            }
        }
    }
}
