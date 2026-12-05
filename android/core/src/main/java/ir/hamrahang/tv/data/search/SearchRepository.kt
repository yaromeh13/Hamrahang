package ir.hamrahang.tv.data.search

import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.local.DatabaseUpdater
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.network.ApiClient

class SearchRepository(
    private val albumRepository: AlbumRepository = AlbumRepository(),
    private val videoRepository: VideoRepository = VideoRepository(),
    private val musicVideoRepository: MusicVideoRepository = MusicVideoRepository(),
    private val podcastRepository: PodcastRepository = PodcastRepository()
) {
    suspend fun search(
        query: String,
        type: String = "all",
        page: Int = 1
    ): SearchResponseDto {
        val term = query.trim()
        require(type in SEARCH_TYPES) { "Unsupported search type: $type" }
        require(page >= 1) { "Search page must be 1 or greater" }
        if (term.isEmpty()) return SearchResponseDto(SearchDto())

        val response = ApiClient.api.search(
            query = term,
            type = type,
            pageNumber = page
        )

        // Each page contains only the requested category, except the initial All page.
        response.search.artists?.takeIf { it.isNotEmpty() }?.let(DatabaseUpdater.artist::syncMini)
        response.search.albums?.takeIf { it.isNotEmpty() }?.let(DatabaseUpdater.album::syncMini)
        response.search.songs?.takeIf { it.isNotEmpty() }?.let(DatabaseUpdater.song::syncMini)
        response.search.videos?.takeIf { it.isNotEmpty() }?.let(videoRepository::sync)
        response.search.musicvideos?.takeIf { it.isNotEmpty() }?.let(musicVideoRepository::sync)
        response.search.podcasts?.takeIf { it.isNotEmpty() }?.let(podcastRepository::sync)

        return response
    }

    private companion object {
        val SEARCH_TYPES = setOf(
            "all", "artist", "album", "song", "podcast",
            "video", "musicvideo", "live", "playlist"
        )
    }
}
