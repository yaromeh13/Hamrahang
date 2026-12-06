package ir.hamrahang.core.ui

/**
 * Shared semantic colors and dimensions for standard Hamrahang AlertDialogs.
 * Core owns tokens only; each app renders them using its own interaction model.
 */
object DialogAppearance {
    val backgroundColor: Int = 0xFF202027.toInt()
    val titleColor: Int = 0xFFFFFFFF.toInt()
    val messageColor: Int = 0xFFD0D0D6.toInt()
    val positiveColor: Int = 0xFFBB231A.toInt()
    val negativeColor: Int = 0xFFBFC0C8.toInt()
    val strokeColor: Int = 0x2FFFFFFF
    val focusColor: Int = 0xFFBB231A.toInt()
    val focusBackgroundColor: Int = 0x33BB231A

    const val cornerRadiusDp = 20f
    const val strokeWidthDp = 1f
    const val buttonCornerRadiusDp = 8f
}
