package ir.hamrahang.tv.data.search

import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.artist.ArtistDto
import ir.hamrahang.tv.data.podcast.PodcastDto
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.video.VideoDto
import ir.hamrahang.tv.data.live.LiveDto

data class SearchResponseDto(
    val search: SearchDto
)

data class SearchDto(
    val q: String? = null,
    val artists: List<ArtistDto>? = null,
    val albums: List<AlbumDto>? = null,
    val songs: List<SongDto>? = null,
    val musicvideos: List<VideoDto>? = null,
    val podcasts: List<PodcastDto>? = null,
    val videos: List<VideoDto>? = null,
    val lives: List<LiveDto>? = null,
    val playlists: List<com.google.gson.JsonObject>? = null,
    val pagination: Map<String, SearchPaginationDto>? = null
)

data class SearchPaginationDto(
    val page: Int = SearchApiContract.FIRST_PAGE,
    val per_page: Int = SearchApiContract.PAGE_SIZE,
    val has_more: Boolean = false
)
