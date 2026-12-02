package ir.hamrahang.tv.data.local

/**
 * Shared refresh policy for Home JSON feeds.
 *
 * TTL is intentionally disabled while the feeds are under development.
 * Successful fetch timestamps are still stored so enabling TTL later does
 * not require a database schema change.
 */
object HomeFeedCachePolicy {

    const val ENABLED = false
    const val TTL_MILLIS = 60L * 60L * 1000L

    fun shouldFetch(
        lastFetchedAt: Long?,
        now: Long = System.currentTimeMillis()
    ): Boolean {
        if (!ENABLED || lastFetchedAt == null) return true
        return now - lastFetchedAt >= TTL_MILLIS
    }
}
