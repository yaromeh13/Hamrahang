package ir.hamrahang.tv.util

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

/**
 * Formats an API date as "year - localized month name - day".
 *
 * Date-only values are interpreted as Gregorian calendar dates in UTC so that
 * their day cannot change because of the device time zone.
 * Unknown formats are returned unchanged rather than displaying a guessed date.
 */
fun formatDisplayDate(
    rawDate: String?,
    locale: Locale = Locale.getDefault()
): String {
    val value = rawDate?.trim().orEmpty()
    if (value.isEmpty()) return ""

    // API date fields may contain an ISO timestamp; these fields represent a
    // calendar date, so preserve the yyyy-MM-dd portion and ignore its time.
    val datePart = if (
        value.length >= 10 &&
        value[4] == '-' &&
        value[7] == '-' &&
        (value.length == 10 || value[10] == 'T' || value[10].isWhitespace())
    ) {
        value.substring(0, 10)
    } else {
        value
    }

    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        calendar = GregorianCalendar(UTC, Locale.US)
        isLenient = false
        timeZone = UTC
    }
    val position = ParsePosition(0)
    val parsed: Date? = parser.parse(datePart, position)
        ?.takeIf { position.index == datePart.length }

    // Preserve an unfamiliar API value; never silently invent a date.
    if (parsed == null) return value

    val formatter = SimpleDateFormat("yyyy - MMMM - d", locale).apply {
        calendar = GregorianCalendar(UTC, locale)
        timeZone = UTC
    }
    return formatter.format(parsed)
}

private val UTC: TimeZone
    get() = TimeZone.getTimeZone("UTC")
