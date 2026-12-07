package ir.hamrahang.tv.data.taxonomy

import android.graphics.Color
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/** UI-neutral option parsed from the server-owned Genre / Mode response. */
data class TaxonomyOption(
    val id: Int,
    val slug: String,
    val name: String,
    val color: Int
)

/** Stable palette shared by Mobile and TV; color never depends on grid position. */
object TaxonomyPalette {
    private val colors = intArrayOf(
        Color.rgb(156, 92, 157), Color.rgb(185, 78, 78),
        Color.rgb(183, 123, 54), Color.rgb(57, 125, 168),
        Color.rgb(99, 124, 157), Color.rgb(130, 112, 168),
        Color.rgb(98, 102, 109), Color.rgb(65, 107, 145),
        Color.rgb(140, 128, 81), Color.rgb(155, 102, 80),
        Color.rgb(71, 139, 131), Color.rgb(184, 94, 66),
        Color.rgb(83, 121, 168), Color.rgb(157, 87, 145),
        Color.rgb(85, 93, 145), Color.rgb(180, 93, 118),
        Color.rgb(100, 125, 155), Color.rgb(177, 138, 54),
        Color.rgb(84, 139, 104), Color.rgb(146, 113, 77)
    )

    fun color(key: String): Int {
        val hash = key.lowercase().fold(0) { acc, char -> acc * 31 + char.code }
        return colors[(hash and Int.MAX_VALUE) % colors.size]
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
            TaxonomyOption(id, slug, name, TaxonomyPalette.color("$arrayKey:$id"))
        }
    }.getOrDefault(emptyList())
}
