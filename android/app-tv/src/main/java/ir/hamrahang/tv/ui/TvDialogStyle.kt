package ir.hamrahang.tv.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat

/** TV renderer for shared Core dialog resources, retaining D-pad-specific focus behavior. */
object TvDialogStyle {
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

            val negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            val positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeColor = ContextCompat.getColor(context, ir.hamrahang.core.R.color.dialog_negative)
            val normalPositiveColor = positiveColor
                ?: ContextCompat.getColor(context, ir.hamrahang.core.R.color.dialog_positive)
            val focusColor = ContextCompat.getColor(context, ir.hamrahang.core.R.color.dialog_focus_background)
            val titleColor = ContextCompat.getColor(context, ir.hamrahang.core.R.color.dialog_title)
            val buttonRadius = context.resources.getDimension(ir.hamrahang.core.R.dimen.dialog_button_corner_radius)

            fun styleButton(button: Button?, normalColor: Int, textStyle: Int) {
                button ?: return
                button.isFocusable = true
                button.isFocusableInTouchMode = true
                button.setTextAppearance(context, textStyle)
                button.setTextColor(normalColor)
                button.setOnFocusChangeListener { view, hasFocus ->
                    view.background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = buttonRadius
                        setColor(if (hasFocus) focusColor else android.graphics.Color.TRANSPARENT)
                    }
                    button.setTextColor(if (hasFocus) titleColor else normalColor)
                }
            }

            styleButton(
                negative,
                negativeColor,
                ir.hamrahang.core.R.style.HamrahangDialogNegativeButton
            )
            styleButton(
                positive,
                normalPositiveColor,
                ir.hamrahang.core.R.style.HamrahangDialogPositiveButton
            )
            dialog.window?.decorView?.post {
                (positive?.takeIf { it.visibility == View.VISIBLE }
                    ?: negative?.takeIf { it.visibility == View.VISIBLE })?.requestFocus()
            }
        }
    }
}
