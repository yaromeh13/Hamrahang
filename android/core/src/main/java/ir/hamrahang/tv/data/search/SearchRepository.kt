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
        response.search.artists?.let { if (it.isNotEmpty()) DatabaseUpdater.artist.syncMini(it) }
        response.search.albums?.let { if (it.isNotEmpty()) DatabaseUpdater.album.syncMini(it) }
        response.search.songs?.let { if (it.isNotEmpty()) DatabaseUpdater.song.syncMini(it) }
        response.search.videos?.let { if (it.isNotEmpty()) videoRepository.sync(it) }
        response.search.musicvideos?.let { if (it.isNotEmpty()) musicVideoRepository.sync(it) }
        response.search.podcasts?.let { if (it.isNotEmpty()) podcastRepository.sync(it) }

        return response
    }

    private companion object {
        val SEARCH_TYPES = setOf(
            "all", "artist", "album", "song", "podcast",
            "video", "musicvideo", "live", "playlist"
        )
    }
}
