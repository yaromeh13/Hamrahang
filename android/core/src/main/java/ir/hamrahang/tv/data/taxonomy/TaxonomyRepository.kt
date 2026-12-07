package ir.hamrahang.tv.data.taxonomy

import android.content.Context
import ir.hamrahang.tv.data.auth.AuthSessionStore
import ir.hamrahang.tv.data.favorite.UacAction
import ir.hamrahang.tv.data.favorite.UacRequest
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.entity.TaxonomyCacheEntity
import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** Combined active-profile affinity and the Genre graph needed to rank Search results. */
data class TaxonomyProfileAffinity(
    val genreOptions: List<TaxonomyOption>,
    val genres: Map<Int, Double>,
    val modes: Map<Int, Double>
)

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

    /** Returns cached server options immediately; startup owns background expiry refresh. */
    suspend fun options(key: String, language: String): List<TaxonomyOption> {
        require(key == GENRE || key == MODE) { "Only Genre and Mode have selectable options" }
        val cachedJson = cached(key)
        val current = parseTaxonomyOptions(cachedJson, language)
        if (current.isNotEmpty()) return TaxonomyDiscoveryRanker.rank(current, language)
        refreshOne(key, System.currentTimeMillis())
        return TaxonomyDiscoveryRanker.rank(parseTaxonomyOptions(cached(key), language), language)
    }

    /**
     * Loads both taxonomy sections and applies the active profile to the Core
     * ranker. Signed-in accounts use the authenticated server aggregate;
     * signed-out users use their private Room Favorites and History locally.
     */
    suspend fun discovery(
        language: String,
        context: Context
    ): Pair<List<TaxonomyOption>, List<TaxonomyOption>> {
        val genres = options(GENRE, language)
        val modes = options(MODE, language)
        val loggedIn = AuthSessionStore.isLoggedIn(context)
        val profile = loadProfileAffinity(context, genres)
        val genreSignals = TaxonomyDiscoverySignals(personalAffinity = profile.genres)
        val modeSignals = TaxonomyDiscoverySignals(personalAffinity = profile.modes)

        val orderStore = context.getSharedPreferences("taxonomy_discovery_order", Context.MODE_PRIVATE)
        fun previousOrder(key: String): List<Int> = orderStore.getString(key, null)
            ?.split(",")
            ?.mapNotNull(String::toIntOrNull)
            ?.filter { it > 0 }
            .orEmpty()
        fun rememberOrder(key: String, ordered: List<TaxonomyOption>) {
            val ids = ordered.asSequence()
                .take(TaxonomyDiscoveryRanker.SECTION_LIMIT)
                .filterNot(TaxonomyOption::discoveryEnabled)
                .joinToString(",") { it.id.toString() }
            orderStore.edit().putString(key, ids).apply()
        }

        val localeKey = language.trim().lowercase().replace('_', '-').ifBlank { "default" }
        // Never carry one account's ordering into another account or the guest profile.
        val profileKey = if (loggedIn) {
            "user:${AuthSessionStore.userId(context).ifBlank { "unknown" }}"
        } else "guest"
        val genreKey = "$profileKey:genre:$localeKey"
        val modeKey = "$profileKey:mode:$localeKey"
        val rankedGenres = TaxonomyDiscoveryRanker.rank(
            genres,
            language,
            genreSignals,
            previousOrder(genreKey),
            diversifyGenreBranches = true
        )
        val rankedModes = TaxonomyDiscoveryRanker.rank(
            modes,
            language,
            modeSignals,
            previousOrder(modeKey)
        )
        rememberOrder(genreKey, rankedGenres)
        rememberOrder(modeKey, rankedModes)
        return rankedGenres to rankedModes
    }

    /** Loads the active profile signals for Search result ranking as well as discovery cards. */
    suspend fun profileAffinity(context: Context, language: String): TaxonomyProfileAffinity {
        val genres = try {
            options(GENRE, language)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            emptyList()
        }
        return loadProfileAffinity(context.applicationContext, genres)
    }

    private suspend fun loadProfileAffinity(
        context: Context,
        genres: List<TaxonomyOption>
    ): TaxonomyProfileAffinity {
        // Session identity, not token availability, determines the active profile.
        // If an account session exists but its access token is unavailable, do not
        // fall back to the device's guest profile or mix data across profiles.
        val loggedIn = AuthSessionStore.isLoggedIn(context)
        val token = if (loggedIn) AuthSessionStore.accessToken(context) else null
        val profile = if (loggedIn && !token.isNullOrBlank()) {
            runCatching {
                ApiClient.api.favoriteAccountAction(
                    authorization = "Bearer $token",
                    body = UacRequest(UacAction(a = "get_discovery_affinity"))
                ).takeIf { it.error == null }
            }.getOrNull()
        } else null

        fun scores(values: Map<String, Double>?): Map<Int, Double> =
            values.orEmpty().mapNotNull { (key, value) ->
                val id = key.toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
                if (!value.isFinite() || value < 0.0) return@mapNotNull null
                id to value
            }.toMap()

        // Guests are personalized entirely on-device. Never upload local
        // Favorite/History IDs or use the account endpoint for a guest profile.
        val local = if (loggedIn) null else try {
            TaxonomyLocalProfile.load(genres)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }

        return TaxonomyProfileAffinity(
            genreOptions = genres,
            genres = if (loggedIn) scores(profile?.genre_affinity) else local?.genres.orEmpty(),
            modes = if (loggedIn) scores(profile?.mode_affinity) else local?.modes.orEmpty()
        )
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
