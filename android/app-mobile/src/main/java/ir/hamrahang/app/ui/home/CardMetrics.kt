package ir.hamrahang.app.ui.home

import android.content.res.Configuration

/**
 * How many cards fit across the screen. The fraction leaves part of the next card
 * visible so it is clear the row scrolls.
 */
object CardMetrics {

    fun visibleCards(configuration: Configuration, style: CardStyle): Float {
        val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val tablet = configuration.smallestScreenWidthDp >= 600
        val wide = style == CardStyle.WIDE
        return when {
            // All landscape devices share one card density, regardless of phone/tablet size.
            landscape -> if (wide) 2.6f else 5.3f
            tablet -> if (wide) 2.3f else 4.3f
            else -> if (wide) 1.2f else 2.3f
        }
    }

    /**
     * Whole columns for the "More" grid. Music videos (WIDE) use 2 in portrait
     * and 3 in landscape so the page reads as a clean categorized grid.
     */
    fun seeAllColumns(configuration: Configuration, style: CardStyle): Int {
        val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val tablet = configuration.smallestScreenWidthDp >= 600
        return when (style) {
            CardStyle.WIDE -> when {
                // All landscape devices use the same grid column count.
                landscape -> 3
                tablet -> 3
                else -> 2
            }
            CardStyle.CIRCLE -> if (landscape) 5 else 3
            CardStyle.SQUARE -> if (landscape) 4 else 3
        }
    }
}
