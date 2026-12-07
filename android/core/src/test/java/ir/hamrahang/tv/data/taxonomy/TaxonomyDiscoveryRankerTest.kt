package ir.hamrahang.tv.data.taxonomy

import org.junit.Assert.assertEquals
import org.junit.Test

class TaxonomyDiscoveryRankerTest {

    private fun option(
        id: Int,
        parents: List<Int> = emptyList(),
        pinned: Boolean = false,
        priority: Int = 0
    ) = TaxonomyOption(
        id = id,
        slug = "genre-$id",
        name = "Genre $id",
        color = 0,
        parentIds = parents,
        discoveryEnabled = pinned,
        discoveryPriority = priority
    )

    @Test
    fun genreBranchLimitAppliesAcrossPinnedAndAutomaticCards() {
        val options = listOf(
            option(100),
            option(101, listOf(100), pinned = true, priority = 1),
            option(102, listOf(100), pinned = true, priority = 2),
            option(103, listOf(100), pinned = true, priority = 3),
            option(104, listOf(100)),
            option(200),
            option(201, listOf(200)),
            option(202, listOf(200))
        )

        val ranked = TaxonomyDiscoveryRanker.rank(
            options = options,
            interfaceLocale = "en",
            diversifyGenreBranches = true
        )

        assertEquals(listOf(101, 102, 103, 200, 201, 202), ranked.map { it.id })
        assertEquals(3, ranked.count { 100 in it.parentIds || it.id == 100 })
    }

    @Test
    fun hysteresisKeepsPreviousOrderWhenImprovementIsBelowTenPercent() {
        val options = listOf(option(1), option(2))
        val ranked = TaxonomyDiscoveryRanker.rank(
            options = options,
            interfaceLocale = "en",
            signals = TaxonomyDiscoverySignals(
                personalAffinity = mapOf(1 to 1.0, 2 to 1.05)
            ),
            previousOrder = listOf(1, 2)
        )

        assertEquals(listOf(1, 2), ranked.map { it.id })
    }

    @Test
    fun hysteresisAllowsReorderWhenImprovementReachesTenPercent() {
        val options = listOf(option(1), option(2))
        val ranked = TaxonomyDiscoveryRanker.rank(
            options = options,
            interfaceLocale = "en",
            signals = TaxonomyDiscoverySignals(
                personalAffinity = mapOf(1 to 1.0, 2 to 1.10)
            ),
            previousOrder = listOf(1, 2)
        )

        assertEquals(listOf(2, 1), ranked.map { it.id })
    }

    @Test
    fun newCandidatesUseBaselineOrderWithoutPreviousHistory() {
        val options = listOf(option(3), option(2), option(1))
        val ranked = TaxonomyDiscoveryRanker.rank(
            options = options,
            interfaceLocale = "en",
            signals = TaxonomyDiscoverySignals(
                personalAffinity = mapOf(1 to 4.0, 2 to 2.0, 3 to 1.0)
            )
        )

        assertEquals(listOf(1, 2, 3), ranked.map { it.id })
    }
}
