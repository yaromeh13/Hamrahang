package ir.hamrahang.app.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

object AppDialogStyle {

    fun apply(
        dialog: AlertDialog,
        context: Context,
        positiveColor: Int = Color.parseColor("#BB231A")
    ) {
        dialog.setOnShowListener {
            val density = context.resources.displayMetrics.density
            val background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(Color.parseColor("#202027"))
                cornerRadius = 20f * density
                setStroke(
                    (density * 1f).toInt().coerceAtLeast(1),
                    Color.parseColor("#2FFFFFFF")
                )
            }
            dialog.window?.setBackgroundDrawable(background)
            dialog.findViewById<TextView>(androidx.appcompat.R.id.alertTitle)
                ?.setTextColor(Color.WHITE)
            dialog.findViewById<TextView>(android.R.id.message)
                ?.setTextColor(Color.parseColor("#D0D0D6"))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                ?.setTextColor(Color.parseColor("#BFC0C8"))
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                ?.setTextColor(positiveColor)
        }
    }
}
