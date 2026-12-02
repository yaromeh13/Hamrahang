package ir.hamrahang.tv.util

import java.util.Locale
import kotlin.math.roundToLong

/**
 * Formats media counters in a compact style: 999, 1K, 1.2K, 11K, 1.2M, 1B.
 *
 * Returns null for missing or non-positive values so callers can omit the counter.
 */
fun formatCompactCount(count: Long?): String? {
    val value = count?.takeIf { it > 0L } ?: return null

    fun compact(amount: Double, suffix: String): String {
        val formatted = if (amount < 10.0) {
            String.format(Locale.US, "%.1f", amount).removeSuffix(".0")
        } else {
            amount.roundToLong().toString()
        }
        return formatted + suffix
    }

    return when {
        value < 1_000L -> value.toString()
        value < 1_000_000L -> compact(value / 1_000.0, "K")
        value < 1_000_000_000L -> compact(value / 1_000_000.0, "M")
        else -> compact(value / 1_000_000_000.0, "B")
    }
}
