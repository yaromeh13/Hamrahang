package ir.hamrahang.tv.data.taxonomy

import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.entity.TaxonomyCacheEntity
import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Shared server taxonomy cache for Genre, Mode and Language.
 * Each dataset has its own 30-day successful-fetch timestamp.
 */
object TaxonomyRepository {
    const val GENRE = "genre"
    const val MODE = "mode"
    const val LANGUAGE = "language"
    const val TTL_MILLIS = 30L * 24L * 60L * 60L * 1000L

    private fun dao() = DatabaseProvider.database().taxonomyCacheDao()

    suspend fun cached(key: String): String? = dao().get(key)?.data

    /** Reads cached server options immediately; expired datasets refresh without blocking callers. */
    suspend fun options(key: String, language: String): List<TaxonomyOption> {
        require(key == GENRE || key == MODE) { "Only Genre and Mode have selectable options" }
        val cached = cached(key)
        val current = parseTaxonomyOptions(cached, language)
        if (current.isNotEmpty()) {
            refreshOne(key, System.currentTimeMillis())
            return current
        }
        refreshOne(key, System.currentTimeMillis())
        return parseTaxonomyOptions(cached(key), language)
    }

    suspend fun refreshIfExpired(now: Long = System.currentTimeMillis()) = coroutineScope {
        listOf(
            async { refreshOne(GENRE, now) },
            async { refreshOne(MODE, now) },
            async { refreshOne(LANGUAGE, now) }
        ).forEach { it.await() }
    }

    private suspend fun refreshOne(key: String, now: Long) {
        try {
            val old = dao().get(key)
            if (old != null && now - old.lastFetchedAt < TTL_MILLIS) return

            val response = when (key) {
                GENRE -> ApiClient.api.getGenres()
                MODE -> ApiClient.api.getModes()
                LANGUAGE -> ApiClient.api.getLanguages()
                else -> return
            }

            val arrayKey = when (key) {
                GENRE -> "gnr"
                MODE -> "mod"
                else -> "lan"
            }
            // Reject malformed / empty responses without deleting stale cache
            // or advancing its successful-fetch timestamp.
            val rows = response.getAsJsonArray(arrayKey)
            if (rows == null || rows.size() == 0) return

            dao().put(
                TaxonomyCacheEntity(
                    key = key,
                    data = response.toString(),
                    lastFetchedAt = System.currentTimeMillis()
                )
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Keep the previous cached response and timestamp on all failures.
        }
    }

    /** Deletes taxonomy only; never touches user-owned or offline content data. */
    suspend fun clearCache() {
        dao().clear()
    }

    /** Explicit user refresh: discard only taxonomy, then fetch all three now. */
    suspend fun clearCacheAndRefresh() {
        clearCache()
        refreshIfExpired()
    }
}
