package ir.hamrahang.tv.data.home

import ir.hamrahang.tv.data.MediaMeta
import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.video.VideoArtistDto
import ir.hamrahang.tv.data.video.VideoDto

data class HomeFeedResponse(
    val items: List<HomeFeedItemDto> = emptyList()
)

/** A complete Mini Card plus its original position in the mixed feed. */
data class HomeFeedItemDto(
    val position: Int,
    val type: String,
    val id: String,
    val name: String? = null,
    val url: String? = null,
    val names: Map<String, String>? = null,
    val artists: List<VideoArtistDto>? = null,
    val meta: MediaMeta? = null
) {
    fun toSongDto() = SongDto(
        id = id,
        name = name,
        names = names,
        artists = artists,
        meta = meta?.copy(type = type) ?: MediaMeta(type = type)
    )

    fun toVideoDto() = VideoDto(
        id = id,
        name = name,
        url = url,
        names = names,
        artists = artists,
        meta = meta?.copy(type = type) ?: MediaMeta(type = type)
    )

    fun toAlbumDto() = AlbumDto(
        id = id,
        name = name,
        url = url,
        names = names,
        artists = artists,
        meta = meta?.copy(type = type) ?: MediaMeta(type = type)
    )
}
