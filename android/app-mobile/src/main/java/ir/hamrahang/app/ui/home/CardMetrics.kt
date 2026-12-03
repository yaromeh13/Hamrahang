package ir.hamrahang.app.ui.home

import android.content.res.Configuration

/**
 * How many cards fit across the screen. The fraction leaves part of the next card
 * visible so it is clear the row scrolls.
 */
object CardMetrics {

    fun visibleCards(configuration: Configuration, style: CardStyle): Float {
        val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val wide = style == CardStyle.WIDE
        return if (landscape) {
            if (wide) 2.6f else 5.3f
        } else {
            if (wide) 1.2f else 2.3f
        }
    }

    /**
     * Whole columns for the "More" grid. Music videos (WIDE) use 2 in portrait
     * and 3 in landscape so the page reads as a clean categorized grid.
     */
    fun seeAllColumns(configuration: Configuration, style: CardStyle): Int {
        val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        return when (style) {
            CardStyle.WIDE -> if (landscape) 3 else 2
            CardStyle.CIRCLE -> if (landscape) 5 else 3
            CardStyle.SQUARE -> if (landscape) 4 else 3
        }
    }
}
