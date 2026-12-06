package ir.hamrahang.tv.data

/** A single ordered API page. The API look-ahead row is excluded from [items]. */
data class PageResult<T>(
    val items: List<T>,
    val hasMore: Boolean
) {
    companion object {
        const val PAGE_SIZE = 20
    }
}
