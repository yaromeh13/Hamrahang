package ir.hamrahang.tv.data.search

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchResultRankerTest {

    private data class Result(
        val name: String,
        val genres: List<Int>
    )

    private fun rank(
        items: List<Result>,
        query: String = "",
        taxonomyType: String? = "genre",
        branch: Set<Int> = emptySet(),
        affinity: Map<Int, Double>
    ) = SearchResultRanker.rank(
        items = items,
        query = query,
        taxonomyType = taxonomyType,
        genreBranchIds = branch,
        genreAffinity = affinity,
        tags = Result::genres,
        name = Result::name
    )

    @Test
    fun textRelevanceRemainsPrimaryAndAffinityRanksWithinEachGroup() {
        val exact = Result("Blue", listOf(1))
        val strongerPrefix = Result("Bluegrass", listOf(2))
        val weakerPrefix = Result("Blues", listOf(1))
        val otherMatch = Result("Deep Blue", listOf(3))

        val ranked = rank(
            items = listOf(weakerPrefix, otherMatch, exact, strongerPrefix),
            query = "blue",
            taxonomyType = null,
            affinity = mapOf(1 to 1.0, 2 to 5.0, 3 to 100.0)
        )

        assertEquals(
            listOf(exact, strongerPrefix, weakerPrefix, otherMatch),
            ranked
        )
    }

    @Test
    fun genreBrowseUsesMaximumAffinityOnlyWithinSelectedTree() {
        val multiTagged = Result("A", listOf(11, 12))
        val sameScore = Result("B", listOf(11))
        val lowerScore = Result("C", listOf(12))
        val outsideBranch = Result("D", listOf(20))
        val untagged = Result("E", emptyList())

        val ranked = rank(
            items = listOf(multiTagged, sameScore, lowerScore, outsideBranch, untagged),
            branch = setOf(10, 11, 12),
            affinity = mapOf(11 to 2.0, 12 to 1.0, 20 to 100.0)
        )

        // A receives max(2, 1), not 2 + 1; D's unrelated tag is ignored.
        assertEquals(
            listOf(multiTagged, sameScore, lowerScore, outsideBranch, untagged),
            ranked
        )
    }

    @Test
    fun modeBrowseDoesNotApplyGenreHierarchyOrAffinityOrdering() {
        val first = Result("First", listOf(1))
        val second = Result("Second", listOf(2))

        val ranked = rank(
            items = listOf(first, second),
            taxonomyType = "mode",
            affinity = mapOf(1 to 0.0, 2 to 10.0)
        )

        assertEquals(listOf(first, second), ranked)
    }
}
