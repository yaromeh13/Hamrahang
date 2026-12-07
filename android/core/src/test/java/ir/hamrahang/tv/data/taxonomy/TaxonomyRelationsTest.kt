package ir.hamrahang.tv.data.taxonomy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaxonomyRelationsTest {

    private fun option(
        id: Int,
        parents: List<Int> = emptyList(),
        languages: List<String> = emptyList()
    ) = TaxonomyOption(
        id = id,
        slug = "genre-$id",
        name = "Genre $id",
        color = id,
        languageCodes = languages,
        parentIds = parents
    )

    @Test
    fun resolvesMultipleDirectParentsAndChildren() {
        val options = listOf(
            option(1),
            option(2),
            option(3, parents = listOf(1, 2)),
            option(4, parents = listOf(1))
        )

        assertEquals(listOf(1, 2), TaxonomyRelations.parentsOf(options, 3).map { it.id })
        assertEquals(listOf(3, 4), TaxonomyRelations.childrenOf(options, 1).map { it.id })
    }

    @Test
    fun resolvesAncestorsDescendantsAndFamilyWithoutLoopingOnCycles() {
        val options = listOf(
            option(1, parents = listOf(2)),
            option(2, parents = listOf(1)),
            option(3, parents = listOf(2)),
            option(4, parents = listOf(3))
        )

        assertEquals(listOf(3, 2, 1), TaxonomyRelations.ancestorsOf(options, 4).map { it.id })
        assertEquals(listOf(2, 3, 4), TaxonomyRelations.descendantsOf(options, 1).map { it.id })
        assertEquals(listOf(1, 2, 3, 4), TaxonomyRelations.familyOf(options, 3).map { it.id })
    }

    @Test
    fun languageScopeKeepsNeutralOptionsAndMatchesCodesCaseInsensitively() {
        val options = listOf(
            option(1),
            option(2, languages = listOf("fa")),
            option(3, languages = listOf("ar", "ku"))
        )

        assertEquals(
            listOf(1, 2),
            TaxonomyRelations.forLanguage(options, "FA").map { it.id }
        )
        assertEquals(options, TaxonomyRelations.forLanguage(options, ""))
    }

    @Test
    fun playlistTagsAreUnionedAndDeduplicatedAcrossCachedItems() {
        val merged = mergePlaylistTaxonomyTags(
            listOf(
                listOf(1, 2) to listOf(10),
                listOf(2, 3) to listOf(10, 11),
                emptyList<Int>() to listOf(12)
            )
        )

        assertEquals(listOf(1, 2, 3), merged.first)
        assertEquals(listOf(10, 11, 12), merged.second)
    }

    @Test
    fun emptyOrUnavailablePlaylistItemsProduceNoTaxonomyTags() {
        assertEquals(
            emptyList<Int>() to emptyList<Int>(),
            mergePlaylistTaxonomyTags(emptyList())
        )
    }

    @Test
    fun ignoresUnknownParentIds() {
        val options = listOf(option(1, parents = listOf(999)))

        assertTrue(TaxonomyRelations.parentsOf(options, 1).isEmpty())
        assertEquals(listOf(1), TaxonomyRelations.familyOf(options, 1).map { it.id })
    }
}
