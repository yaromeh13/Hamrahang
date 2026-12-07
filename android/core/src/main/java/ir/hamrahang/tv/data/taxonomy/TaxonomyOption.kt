package ir.hamrahang.tv.data.taxonomy

import android.graphics.Color
import com.google.gson.JsonParser

/**
 * UI-neutral option parsed from the server-owned Genre / Mode response.
 *
 * [languageCodes] contains direct language scope from data.lan. An empty list
 * means that the taxonomy option does not assert a language restriction.
 * [parentIds] contains direct Genre parents from data.gnr.parent; Mode options
 * intentionally keep this list empty unless the server defines that contract.
 */
data class TaxonomyOption(
    val id: Int,
    val slug: String,
    val name: String,
    val color: Int,
    val languageCodes: List<String> = emptyList(),
    val parentIds: List<Int> = emptyList(),
    val discoveryEnabled: Boolean = false,
    val discoveryPriority: Int = 0,
    /** Languages for which an explicit translated taxonomy label exists. */
    val nameLanguages: Set<String> = emptySet(),
    val globalPopularity: Long = 0L
)

/** Stable palette shared by Mobile and TV; color never depends on grid position. */
object TaxonomyPalette {
    /** Stable per-ID hue keeps cards visually distinct without relying on grid order. */
    fun color(key: String): Int {
        val hash = key.lowercase().hashCode()
        val hue = Math.floorMod(hash, 360).toFloat()
        val saturation = 0.58f + Math.floorMod(hash ushr 8, 3) * 0.05f
        val value = 0.70f + Math.floorMod(hash ushr 16, 2) * 0.06f
        return Color.HSVToColor(floatArrayOf(hue, saturation, value))
    }
}

/**
 * Shared, deterministic relationship queries for the server-owned Genre graph.
 * The input list controls output order; malformed or cyclic parent references
 * cannot cause recursion loops.
 */
object TaxonomyRelations {
    fun parentsOf(options: List<TaxonomyOption>, optionId: Int): List<TaxonomyOption> {
        val byId = options.associateBy(TaxonomyOption::id)
        return byId[optionId]?.parentIds.orEmpty().mapNotNull(byId::get)
    }

    fun childrenOf(options: List<TaxonomyOption>, parentId: Int): List<TaxonomyOption> =
        options.filter { parentId in it.parentIds }

    fun ancestorsOf(options: List<TaxonomyOption>, optionId: Int): List<TaxonomyOption> {
        val byId = options.associateBy(TaxonomyOption::id)
        val visited = mutableSetOf(optionId)
        val result = mutableListOf<TaxonomyOption>()

        fun visit(id: Int) {
            byId[id]?.parentIds.orEmpty().forEach { parentId ->
                if (visited.add(parentId)) {
                    byId[parentId]?.let {
                        result += it
                        visit(parentId)
                    }
                }
            }
        }

        visit(optionId)
        return result
    }

    fun descendantsOf(options: List<TaxonomyOption>, parentId: Int): List<TaxonomyOption> {
        val visited = mutableSetOf(parentId)
        val resultIds = mutableSetOf<Int>()
        var frontier = listOf(parentId)

        while (frontier.isNotEmpty()) {
            val next = options.filter { option ->
                option.id !in visited && option.parentIds.any(frontier::contains)
            }
            if (next.isEmpty()) break
            next.forEach { visited += it.id; resultIds += it.id }
            frontier = next.map(TaxonomyOption::id)
        }

        return options.filter { it.id in resultIds }
    }

    /** Returns ancestors, the selected option and all descendants in source order. */
    fun familyOf(options: List<TaxonomyOption>, optionId: Int): List<TaxonomyOption> {
        val familyIds = ancestorsOf(options, optionId).mapTo(mutableSetOf(), TaxonomyOption::id)
        familyIds += optionId
        familyIds += descendantsOf(options, optionId).map(TaxonomyOption::id)
        return options.filter { it.id in familyIds }
    }

    /**
     * Applies only explicit language scope. Language-neutral options remain
     * eligible for every language; this is not a content-language ranking rule.
     */
    fun forLanguage(
        options: List<TaxonomyOption>,
        languageCode: String
    ): List<TaxonomyOption> {
        val code = languageCode.trim().lowercase()
        if (code.isEmpty()) return options
        return options.filter { it.languageCodes.isEmpty() || code in it.languageCodes }
    }
}

internal fun parseTaxonomyOptions(json: String?, language: String): List<TaxonomyOption> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val root = JsonParser.parseString(json).asJsonObject
        val arrayKey = when {
            root.has("gnr") -> "gnr"
            root.has("mod") -> "mod"
            else -> return@runCatching emptyList()
        }
        root.getAsJsonArray(arrayKey).mapNotNull { element ->
            val item = element.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            val id = item.get("id")?.takeUnless { it.isJsonNull }?.asInt ?: return@mapNotNull null
            val slug = item.get("slug")?.takeUnless { it.isJsonNull }?.asString.orEmpty()
            val fallback = item.get("name")?.takeUnless { it.isJsonNull }?.asString.orEmpty()
            val data = item.get("data")?.takeIf { it.isJsonObject }?.asJsonObject
            val names = data?.get("names")?.takeIf { it.isJsonObject }?.asJsonObject
            val localized = names?.get(language)?.takeUnless { it.isJsonNull }?.asString
                ?: names?.get("en")?.takeUnless { it.isJsonNull }?.asString
            val name = localized?.takeIf { it.isNotBlank() } ?: fallback
            if (name.isBlank()) return@mapNotNull null

            val languageCodes = data?.get("lan")
                ?.takeIf { it.isJsonArray }
                ?.asJsonArray
                ?.mapNotNull { value ->
                    value.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                        ?.asString?.trim()?.lowercase()?.takeIf(String::isNotEmpty)
                }
                ?.distinct()
                .orEmpty()

            val parentIds = data?.get("gnr")
                ?.takeIf { it.isJsonObject }
                ?.asJsonObject
                ?.get("parent")
                ?.takeIf { it.isJsonArray }
                ?.asJsonArray
                ?.mapNotNull { value ->
                    runCatching {
                        value.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
                            ?.asInt?.takeIf { it > 0 }
                    }.getOrNull()
                }
                ?.distinct()
                .orEmpty()

            val discovery = data?.get("discovery")
                ?.takeIf { it.isJsonObject }
                ?.asJsonObject
            val discoveryEnabled = discovery?.get("enabled")
                ?.takeUnless { it.isJsonNull }
                ?.let { runCatching { it.asBoolean }.getOrNull() }
                ?: false
            val globalPopularity = item.get("popularity")
                ?.takeUnless { it.isJsonNull }
                ?.let { runCatching { it.asLong }.getOrNull() }
                ?.coerceAtLeast(0L) ?: 0L

            val discoveryPriority = discovery?.get("priority")
                ?.takeUnless { it.isJsonNull }
                ?.let { runCatching { it.asInt }.getOrNull() }
                ?.takeIf { it in 1..999 }
                ?: 0

            TaxonomyOption(
                id = id,
                slug = slug,
                name = name,
                color = TaxonomyPalette.color("$arrayKey:$id"),
                languageCodes = languageCodes,
                parentIds = if (arrayKey == "gnr") parentIds else emptyList(),
                discoveryEnabled = discoveryEnabled,
                discoveryPriority = discoveryPriority,
                nameLanguages = names?.keySet()?.map { it.trim().lowercase() }
                    ?.filter(String::isNotEmpty)?.toSet().orEmpty(),
                globalPopularity = globalPopularity
            )
        }
    }.getOrDefault(emptyList())
}
