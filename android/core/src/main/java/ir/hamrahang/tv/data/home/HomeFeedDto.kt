package ir.hamrahang.tv.data.home

import ir.hamrahang.tv.data.MediaMeta
import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.video.VideoArtistDto
import ir.hamrahang.tv.data.video.VideoDto

/**
 * Promoted cards are grouped by their canonical server table.
 * Each card keeps its globally unique position to rebuild the mixed feed.
 */
data class HomeFeedResponse(
    val song: List<HomeFeedItemDto> = emptyList(),
    val video: List<HomeFeedItemDto> = emptyList(),
    val album: List<HomeFeedItemDto> = emptyList()
)

data class HomeFeedItemDto(
    val position: Int,
    val id: String,
    val name: String? = null,
    val url: String? = null,
    val names: Map<String, String>? = null,
    val artists: List<VideoArtistDto>? = null,
    val meta: MediaMeta? = null
) {
    fun toSongDto(contentType: String) = SongDto(
        id = id,
        name = name,
        names = names,
        artists = artists,
        meta = meta?.copy(type = contentType) ?: MediaMeta(type = contentType)
    )

    fun toVideoDto(contentType: String) = VideoDto(
        id = id,
        name = name,
        url = url,
        names = names,
        artists = artists,
        meta = meta?.copy(type = contentType) ?: MediaMeta(type = contentType)
    )

    fun toAlbumDto() = AlbumDto(
        id = id,
        name = name,
        url = url,
        names = names,
        artists = artists,
        meta = meta?.copy(type = "album") ?: MediaMeta(type = "album")
    )
}
