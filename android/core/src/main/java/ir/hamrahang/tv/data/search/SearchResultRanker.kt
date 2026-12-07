package ir.hamrahang.tv.data.search

/**
 * Stable per-result Genre affinity ordering shared by Mobile and TV.
 *
 * Text relevance is the primary key for text searches. For Genre-only browse,
 * affinity is primary and the API's existing date order is retained for ties.
 * The score is the maximum matching Genre affinity, never a sum over tags.
 */
internal object SearchResultRanker {
    fun <T> rank(
        items: List<T>?,
        query: String,
        taxonomyType: String?,
        genreBranchIds: Set<Int>,
        genreAffinity: Map<Int, Double>,
        tags: (T) -> List<Int>?,
        name: (T) -> String?,
        modeAffinity: Map<Int, Double> = emptyMap(),
        modeTags: (T) -> List<Int>? = tags
    ): List<T>? {
        val term = query.trim()
        val textSearch = term.isNotEmpty()
        val genreBrowse = taxonomyType == "genre"
        val modeBrowse = taxonomyType == "mode"
        val activeAffinity = if (modeBrowse) modeAffinity else genreAffinity
        if (items == null || items.size < 2 || activeAffinity.isEmpty()) return items
        if (!textSearch && !genreBrowse && !modeBrowse) return items

        return items.withIndex()
            .sortedWith(
                compareBy<IndexedValue<T>> { entry ->
                    if (!textSearch) 0 else {
                        val title = name(entry.value).orEmpty()
                        when {
                            title.equals(term, ignoreCase = true) -> 0
                            title.startsWith(term, ignoreCase = true) -> 1
                            else -> 2
                        }
                    }
                }.thenByDescending { entry ->
                    (if (modeBrowse) modeTags(entry.value) else tags(entry.value)).orEmpty()
                        .asSequence()
                        .filter { tagId -> !genreBrowse || tagId in genreBranchIds }
                        .mapNotNull(activeAffinity::get)
                        .filter { it.isFinite() && it >= 0.0 }
                        .maxOrNull() ?: 0.0
                }.thenBy { it.index }
            )
            .map { it.value }
    }
}
