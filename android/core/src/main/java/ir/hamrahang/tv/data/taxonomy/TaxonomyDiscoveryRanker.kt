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
    const val GENRE_BRANCH_LIMIT = 3
    const val REORDER_IMPROVEMENT_RATIO = 1.10

    /**
     * Manual pins always lead their own taxonomy section.
     *
     * Automatic candidates use the canonical lexicographic order:
     * personal affinity, all-time popularity, interface locale, stable ID.
     * Genre automatic candidates are then diversified to at most three cards
     * per top-level Genre branch. Previous automatic ordering is retained
     * unless a candidate's first differing numeric signal is at least 10%
     * stronger than the item it would pass.
     *
     * [nameLanguages] is deliberately used for interface-locale matching;
     * [TaxonomyOption.languageCodes] is content-language scope and is not a
     * presentation-locale signal.
     */
    fun rank(
        options: List<TaxonomyOption>,
        interfaceLocale: String,
        signals: TaxonomyDiscoverySignals = TaxonomyDiscoverySignals(),
        previousOrder: List<Int> = emptyList(),
        diversifyGenreBranches: Boolean = false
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
            .sortedWith(automaticComparator(interfaceLocale, signals))

        val stable = applyHysteresis(automatic, previousOrder, signals, interfaceLocale)
        val ordered = pinned + stable
        return if (diversifyGenreBranches) {
            applyGenreBranchLimit(ordered, unique)
        } else ordered
    }

    fun visible(
        options: List<TaxonomyOption>,
        interfaceLocale: String,
        signals: TaxonomyDiscoverySignals = TaxonomyDiscoverySignals(),
        previousOrder: List<Int> = emptyList(),
        diversifyGenreBranches: Boolean = false
    ): List<TaxonomyOption> = rank(
        options, interfaceLocale, signals, previousOrder, diversifyGenreBranches
    ).take(SECTION_LIMIT)

    private fun automaticComparator(
        locale: String,
        signals: TaxonomyDiscoverySignals
    ): Comparator<TaxonomyOption> =
        compareByDescending<TaxonomyOption> {
            signals.personalAffinity[it.id]?.takeIf { value -> value.isFinite() && value >= 0.0 } ?: 0.0
        }.thenByDescending {
            signals.globalPopularity[it.id]?.takeIf { value -> value.isFinite() && value >= 0.0 }
                ?: it.globalPopularity.toDouble()
        }.thenByDescending {
            signals.localeMatch[it.id] ?: hasLocaleName(it, locale)
        }.thenBy(TaxonomyOption::id)

    /**
     * Begin with the previous visible automatic order, append newly available
     * candidates in their current baseline order, then promote candidates only
     * when their first differing numeric signal clears the approved 10% margin.
     */
    private fun applyHysteresis(
        baseline: List<TaxonomyOption>,
        previousOrder: List<Int>,
        signals: TaxonomyDiscoverySignals,
        locale: String
    ): List<TaxonomyOption> {
        if (baseline.isEmpty() || previousOrder.isEmpty()) return baseline
        val byId = baseline.associateBy(TaxonomyOption::id)
        val baselineIds = baseline.map(TaxonomyOption::id)
        val ordered = (previousOrder.distinct().filter(byId::containsKey) +
            baselineIds.filterNot(previousOrder.toSet()::contains))
            .mapNotNull(byId::get)
            .toMutableList()

        // Process candidates from strongest to weakest. A candidate may pass
        // an incumbent only when its first differing numeric signal is >10%.
        baseline.forEach { candidate ->
            var candidateIndex = ordered.indexOfFirst { it.id == candidate.id }
            while (candidateIndex > 0) {
                val incumbent = ordered[candidateIndex - 1]
                if (!materiallyOutranks(candidate, incumbent, signals, locale)) break
                ordered[candidateIndex] = incumbent
                ordered[candidateIndex - 1] = candidate
                candidateIndex--
            }
        }
        return ordered
    }

    private fun materiallyOutranks(
        candidate: TaxonomyOption,
        incumbent: TaxonomyOption,
        signals: TaxonomyDiscoverySignals,
        locale: String
    ): Boolean {
        val candidateAffinity = signals.personalAffinity[candidate.id]
            ?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        val incumbentAffinity = signals.personalAffinity[incumbent.id]
            ?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        if (candidateAffinity != incumbentAffinity) {
            return exceedsMargin(candidateAffinity, incumbentAffinity)
        }

        val candidatePopularity = signals.globalPopularity[candidate.id]
            ?.takeIf { it.isFinite() && it >= 0.0 } ?: candidate.globalPopularity.toDouble()
        val incumbentPopularity = signals.globalPopularity[incumbent.id]
            ?.takeIf { it.isFinite() && it >= 0.0 } ?: incumbent.globalPopularity.toDouble()
        if (candidatePopularity != incumbentPopularity) {
            return exceedsMargin(candidatePopularity, incumbentPopularity)
        }

        // Locale and ID are deterministic tie-breakers, not numeric reasons
        // strong enough to defeat the user's previous ordering.
        return false
    }

    private fun exceedsMargin(candidate: Double, incumbent: Double): Boolean =
        candidate > 0.0 && (incumbent <= 0.0 || candidate >= incumbent * REORDER_IMPROVEMENT_RATIO)

    private fun applyGenreBranchLimit(
        options: List<TaxonomyOption>,
        allOptions: List<TaxonomyOption>
    ): List<TaxonomyOption> {
        if (options.isEmpty()) return options
        val byId = allOptions.associateBy(TaxonomyOption::id)

        fun rootBranches(option: TaxonomyOption): Set<Int> {
            val roots = mutableSetOf<Int>()
            val visited = mutableSetOf<Int>()
            fun visit(id: Int) {
                if (!visited.add(id)) return
                val parents = byId[id]?.parentIds.orEmpty().filter(byId::containsKey)
                if (parents.isEmpty()) {
                    roots += id
                } else {
                    parents.forEach(::visit)
                }
            }
            visit(option.id)
            return roots.ifEmpty { setOf(option.id) }
        }

        val counts = mutableMapOf<Int, Int>()
        return options.filter { option ->
            val branches = rootBranches(option)
            val allowed = branches.all { (counts[it] ?: 0) < GENRE_BRANCH_LIMIT }
            if (allowed) branches.forEach { branch -> counts[branch] = (counts[branch] ?: 0) + 1 }
            allowed
        }
    }

    private fun hasLocaleName(option: TaxonomyOption, locale: String): Boolean {
        val code = locale.trim().lowercase().replace('_', '-')
        if (code.isEmpty()) return false
        return option.nameLanguages.any { available ->
            available == code || available.substringBefore('-') == code.substringBefore('-')
        }
    }
}
