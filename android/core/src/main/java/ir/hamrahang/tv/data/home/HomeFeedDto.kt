package ir.hamrahang.tv.data.home

data class HomeFeedResponse(
    val items: List<HomeFeedItemDto> = emptyList()
)

data class HomeFeedItemDto(
    val position: Int,
    val type: String,
    val id: String
)

data class ResolveIdsRequest(
    val ids: List<String>
)
