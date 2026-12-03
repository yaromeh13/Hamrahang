package ir.hamrahang.app.ui.home

import android.content.res.Configuration
import kotlin.math.roundToInt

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
    /**
     * Home is a full-width page. The available row width is known from the
     * window configuration before RecyclerView measurement: reserve 16dp for
     * the page inset and 20dp for the row's horizontal padding.
     */
    fun homeCardWidthPx(
        configuration: Configuration,
        density: Float,
        style: CardStyle
    ): Int {
        if (configuration.screenWidthDp <= 0 || density <= 0f) return 0
        val availableDp = (configuration.screenWidthDp - HOME_RESERVED_WIDTH_DP).coerceAtLeast(1f)
        val availablePx = (availableDp * density).roundToInt()
        return (availablePx / visibleCards(configuration, style))
            .roundToInt()
            .coerceAtLeast(1)
    }

    /**
     * Artwork height + 6dp info gap + 36dp information row + card vertical padding.
     */
    fun cardItemHeightPx(cardWidthPx: Int, style: CardStyle, density: Float): Int {
        val imageWidth = (cardWidthPx - (CARD_HORIZONTAL_PADDING_DP * density).roundToInt())
            .coerceAtLeast(1)
        val imageHeight = (imageWidth * style.heightRatio).roundToInt()
        val verticalPaddingDp = if (style == CardStyle.WIDE) 6f else 12f
        val fixedInfoHeightDp = 42f
        return imageHeight + ((verticalPaddingDp + fixedInfoHeightDp) * density).roundToInt()
    }

    fun widthChangeThresholdPx(density: Float): Int =
        (WIDTH_CHANGE_THRESHOLD_DP * density).roundToInt().coerceAtLeast(1)

    private const val HOME_RESERVED_WIDTH_DP = 16f + 20f
    private const val CARD_HORIZONTAL_PADDING_DP = 12f
    private const val WIDTH_CHANGE_THRESHOLD_DP = 2f

}
