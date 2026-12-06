package ir.hamrahang.tv.ui

import android.app.Dialog
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.Button
import android.widget.TextView
import ir.hamrahang.core.ui.DialogAppearance

/** TV renderer for shared Core tokens, with explicit D-pad focus feedback. */
object TvDialogStyle {
    fun apply(
        dialog: Dialog,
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
            (dialog.findViewById<TextView>(androidx.appcompat.R.id.alertTitle)
                ?: dialog.findViewById(android.R.id.alertTitle))
                ?.setTextColor(DialogAppearance.titleColor)
            dialog.findViewById<TextView>(android.R.id.message)
                ?.setTextColor(DialogAppearance.messageColor)

            val negative = dialog.findViewById<Button>(android.R.id.button2)
            val positive = dialog.findViewById<Button>(android.R.id.button1)

            fun styleButton(button: Button?, normalColor: Int) {
                button ?: return
                button.isFocusable = true
                button.isFocusableInTouchMode = true
                button.setTextColor(normalColor)
                button.setOnFocusChangeListener { view, hasFocus ->
                    view.background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = DialogAppearance.buttonCornerRadiusDp * density
                        setColor(if (hasFocus) DialogAppearance.focusBackgroundColor else android.graphics.Color.TRANSPARENT)
                    }
                    button.setTextColor(if (hasFocus) DialogAppearance.titleColor else normalColor)
                }
            }

            styleButton(negative, DialogAppearance.negativeColor)
            styleButton(positive, positiveColor)
            dialog.window?.decorView?.post {
                (positive?.takeIf { it.visibility == View.VISIBLE }
                    ?: negative?.takeIf { it.visibility == View.VISIBLE })?.requestFocus()
            }
        }
    }
}
