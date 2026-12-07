package ir.hamrahang.tv.data.taxonomy

import android.graphics.Color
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
    /** Stable per-ID hue keeps cards visually distinct without relying on grid order. */
    fun color(key: String): Int {
        val hash = key.lowercase().hashCode()
        val hue = Math.floorMod(hash, 360).toFloat()
        val saturation = 0.58f + Math.floorMod(hash ushr 8, 3) * 0.05f
        val value = 0.70f + Math.floorMod(hash ushr 16, 2) * 0.06f
        return Color.HSVToColor(floatArrayOf(hue, saturation, value))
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
