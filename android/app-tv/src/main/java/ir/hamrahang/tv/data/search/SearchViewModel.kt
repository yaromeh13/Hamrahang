package ir.hamrahang.tv.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.search.SearchRepository
import ir.hamrahang.tv.data.search.SearchSection
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.data.video.VideoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {
    private val repository = SearchRepository()
    private val artistRepository = ArtistRepository()
    private val albumRepository = AlbumRepository()
    private val songRepository = SongRepository()
    private val videoRepository = VideoRepository()
    private val musicVideoRepository = MusicVideoRepository()
    private val podcastRepository = PodcastRepository()
    private val liveRepository = LiveRepository()

    private val _result = MutableStateFlow<List<SearchSection>>(emptyList())
    val result: StateFlow<List<SearchSection>> = _result
    private val _liveResult = MutableStateFlow<List<LiveItem>>(emptyList())
    val liveResult: StateFlow<List<LiveItem>> = _liveResult
    private var searchJob: Job? = null

    fun search(query: String) {
        val term = query.trim()
        searchJob?.cancel()
        if (term.isEmpty()) {
            _result.value = emptyList()
            _liveResult.value = emptyList()
            return
        }
        _result.value = emptyList()
        _liveResult.value = emptyList()
        searchJob = viewModelScope.launch {
            // Keep the content and Live endpoints independent so either category
            // can still be displayed if the other endpoint fails.
            launch {
                try {
                    _result.value = loadContent(term)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    android.util.Log.w(TAG, "Content search failed", error)
                    _result.value = emptyList()
                }
            }
            launch {
                try {
                    _liveResult.value = liveRepository.search(term)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    android.util.Log.w(TAG, "Live search failed", error)
                    _liveResult.value = emptyList()
                }
            }
        }
    }

    private suspend fun loadContent(query: String): List<SearchSection> {
        val dto = repository.search(query)
        // Preserve API ranking while resolving the synced Room records.
        val artists = artistRepository.getByIds(dto.search.artists.orEmpty().mapNotNull { it.id })
        val albums = albumRepository.getByIds(dto.search.albums.orEmpty().mapNotNull { it.id })
        val songs = songRepository.getByIds(dto.search.songs.orEmpty().mapNotNull { it.id })
        val musicVideos = musicVideoRepository.getByIds(
            dto.search.musicvideos.orEmpty().mapNotNull { it.id }
        )
        val videos = videoRepository.getByIds(
            dto.search.videos.orEmpty().mapNotNull { it.id }
        ).filterNot { it.isMusicVideo }
        val podcasts = podcastRepository.getByIds(
            dto.search.podcasts.orEmpty().mapNotNull { it.id }
        )
        return buildList {
            if (songs.isNotEmpty()) add(SearchSection.Songs(songs))
            if (artists.isNotEmpty()) add(SearchSection.Artists(artists))
            if (musicVideos.isNotEmpty()) add(SearchSection.MusicVideos(musicVideos))
            if (podcasts.isNotEmpty()) add(SearchSection.Podcasts(podcasts))
            if (videos.isNotEmpty()) add(SearchSection.Videos(videos))
            if (albums.isNotEmpty()) add(SearchSection.Albums(albums))
        }
    }

    private companion object {
        const val TAG = "SearchViewModel"
    }
}
