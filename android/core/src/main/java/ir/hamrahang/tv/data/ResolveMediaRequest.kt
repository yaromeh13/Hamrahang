package ir.hamrahang.tv.data

/** Public IDs sent to the lightweight song/video card resolve endpoints. */
data class ResolveMediaRequest(
    val ids: List<String>
)
