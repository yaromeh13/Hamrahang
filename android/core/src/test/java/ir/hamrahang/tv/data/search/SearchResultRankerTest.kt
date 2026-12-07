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
        affinity: Map<Int, Double>,
        modeAffinity: Map<Int, Double> = emptyMap()
    ) = SearchResultRanker.rank(
        items = items,
        query = query,
        taxonomyType = taxonomyType,
        genreBranchIds = branch,
        genreAffinity = affinity,
        tags = Result::genres,
        name = Result::name,
        modeAffinity = modeAffinity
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
        val sameScore = Result("B", listOf(14))
        val strongerSingleTag = Result("C", listOf(13))
        val lowerScore = Result("D", listOf(12))
        val outsideBranch = Result("E", listOf(20))
        val untagged = Result("F", emptyList())

        val ranked = rank(
            items = listOf(multiTagged, sameScore, strongerSingleTag, lowerScore, outsideBranch, untagged),
            branch = setOf(10, 11, 12, 13, 14),
            affinity = mapOf(11 to 1.5, 12 to 1.0, 13 to 2.0, 14 to 1.5, 20 to 100.0)
        )

        // A receives max(1.5, 1), not 1.5 + 1; E's unrelated tag is ignored.
        assertEquals(
            listOf(strongerSingleTag, multiTagged, sameScore, lowerScore, outsideBranch, untagged),
            ranked
        )
    }

    @Test
    fun modeBrowseUsesExactModeAffinityAndIgnoresGenreScores() {
        val first = Result("First", listOf(1, 2))
        val second = Result("Second", listOf(3))

        val ranked = rank(
            items = listOf(first, second),
            taxonomyType = "mode",
            affinity = mapOf(1 to 100.0, 2 to 100.0, 3 to 0.0),
            modeAffinity = mapOf(1 to 0.5, 2 to 0.5, 3 to 2.0)
        )

        // Mode tags are direct IDs: no hierarchy and no sum of multiple tags.
        assertEquals(listOf(second, first), ranked)
    }
}
