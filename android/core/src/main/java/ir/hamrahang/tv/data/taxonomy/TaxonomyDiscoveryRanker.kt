package ir.hamrahang.tv.data.taxonomy

/**
 * Shared deterministic ordering for the Search Genre and Mode discovery sections.
 *
 * The ranker accepts signals as data so their acquisition can evolve without
 * introducing Mobile- or TV-specific recommendation logic.
 */
data class TaxonomyDiscoverySignals(
    val personalAffinity: Map<Int, Double> = emptyMap(),
    val globalPopularity: Map<Int, Double> = emptyMap(),
    val localeMatch: Map<Int, Boolean> = emptyMap()
)

object TaxonomyDiscoveryRanker {
    const val SECTION_LIMIT = 10

    /**
     * Manual pins always lead their own taxonomy section. Remaining candidates
     * are compared by personal affinity, platform popularity, interface-locale
     * translation availability, then stable taxonomy ID.
     *
     * [nameLanguages] is deliberately used for interface-locale matching;
     * [TaxonomyOption.languageCodes] is content-language scope and is not a
     * presentation-locale signal.
     */
    fun rank(
        options: List<TaxonomyOption>,
        interfaceLocale: String,
        signals: TaxonomyDiscoverySignals = TaxonomyDiscoverySignals()
    ): List<TaxonomyOption> {
        val unique = options.distinctBy(TaxonomyOption::id)
        val pinned = unique
            .filter(TaxonomyOption::discoveryEnabled)
            .sortedWith(
                compareBy<TaxonomyOption> { it.discoveryPriority.takeIf { p -> p > 0 } ?: Int.MAX_VALUE }
                    .thenBy(TaxonomyOption::id)
            )
        val automatic = unique
            .filterNot(TaxonomyOption::discoveryEnabled)
            .sortedWith(
                compareByDescending<TaxonomyOption> {
                    signals.personalAffinity[it.id]?.takeIf(Double::isFinite) ?: 0.0
                }.thenByDescending {
                    signals.globalPopularity[it.id]?.takeIf(Double::isFinite) ?: it.globalPopularity.toDouble()
                }.thenByDescending {
                    signals.localeMatch[it.id] ?: hasLocaleName(it, interfaceLocale)
                }.thenBy(TaxonomyOption::id)
            )
        return pinned + automatic
    }

    fun visible(
        options: List<TaxonomyOption>,
        interfaceLocale: String,
        signals: TaxonomyDiscoverySignals = TaxonomyDiscoverySignals()
    ): List<TaxonomyOption> = rank(options, interfaceLocale, signals).take(SECTION_LIMIT)

    private fun hasLocaleName(option: TaxonomyOption, locale: String): Boolean {
        val code = locale.trim().lowercase().replace('_', '-')
        if (code.isEmpty()) return false
        return option.nameLanguages.any { available ->
            available == code || available.substringBefore('-') == code.substringBefore('-')
        }
    }
}
