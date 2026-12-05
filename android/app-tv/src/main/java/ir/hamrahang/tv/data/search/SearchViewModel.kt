package ir.hamrahang.tv.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.artist.ArtistDto
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.podcast.PodcastDto
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.search.SearchRepository
import ir.hamrahang.tv.data.search.SearchSection
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.video.VideoArtistDto
import ir.hamrahang.tv.data.video.VideoDto
import ir.hamrahang.tv.domain.album.Album
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.domain.podcast.Podcast
import ir.hamrahang.tv.domain.song.Song
import ir.hamrahang.tv.domain.video.Video
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {
    private val repository = SearchRepository()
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
            // Search categories are independent: a failed Live request must not
            // discard content results, and vice versa.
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
        // The mobile Search screen maps the API DTOs directly. Do the same here
        // instead of reading them back through Room getByIds(), which can omit
        // valid API hits when a cached row is absent or stored under another type.
        val found = repository.search(query).search
        val artists = found.artists.orEmpty().map(ArtistDto::toDomain)
        val albums = found.albums.orEmpty().map(AlbumDto::toDomain)
        // The API can return podcasts in the shared "songs" collection.
        // Route by meta.type before creating sections so they never appear as tracks.
        val songDtos = found.songs.orEmpty()
        val songs = songDtos.asSequence()
            .filter { it.meta?.type != "podcast" }
            .mapNotNull(SongDto::toDomain)
            .toList()

        // Some responses expose music videos through "videos" as well as
        // "musicvideos". SearchRepository has already synced both collections
        // into their dedicated Room tables, so load the union by ID.
        val musicVideoIds = (
            found.musicvideos.orEmpty().mapNotNull { it.id } +
                found.videos.orEmpty().filter { it.isMusicVideo }.mapNotNull { it.id }
            ).distinct()
        val musicVideos = MusicVideoRepository().getByIds(musicVideoIds)

        val videos = found.videos.orEmpty().asSequence()
            .filterNot { it.isMusicVideo }
            .mapNotNull(VideoDto::toDomain)
            .toList()

        // SearchRepository syncs podcast DTOs and podcast-typed SongDto entries
        // into the Podcast table before returning the API response.
        val podcastIds = (
            found.podcasts.orEmpty().mapNotNull { it.id } +
                songDtos.filter { it.meta?.type == "podcast" }.mapNotNull { it.id }
            ).distinct()
        val podcasts = PodcastRepository().getByIds(podcastIds)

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

private fun VideoArtistDto.toDomainArtist() = Artist(
    id = id, name = name, names = names.orEmpty(), meta = meta
)

private fun ArtistDto.toDomain() = Artist(
    id = id, name = name, names = names.orEmpty(), meta = meta
)

private fun AlbumDto.toDomain() = Album(
    id = id, name = name, names = names.orEmpty(),
    artists = artists.orEmpty().map { it.id }, meta = meta
)

private fun SongDto.toDomain(): Song? {
    val itemId = id?.takeIf { it.isNotBlank() } ?: return null
    return Song(
        id = itemId, name = name, names = names.orEmpty(),
        artists = artists.orEmpty().map(VideoArtistDto::toDomainArtist),
        parents = parents.orEmpty(), meta = meta, sources = sources.orEmpty(), lyrics = lyrics.orEmpty()
    )
}

private fun PodcastDto.toDomain(): Podcast? {
    val itemId = id?.takeIf { it.isNotBlank() } ?: return null
    return Podcast(
        id = itemId, name = name, names = names.orEmpty(), url = url,
        artists = artists.orEmpty().map(VideoArtistDto::toDomainArtist),
        parents = parents.orEmpty(), meta = meta, sources = sources.orEmpty()
    )
}

private fun VideoDto.toDomain(): Video? {
    val itemId = id?.takeIf { it.isNotBlank() } ?: return null
    return Video(
        id = itemId, name = name, names = names.orEmpty(), url = url,
        artists = artists.orEmpty().map(VideoArtistDto::toDomainArtist),
        songs = songs.orEmpty().mapNotNull { it.id },
        meta = meta, sources = sources.orEmpty(), lyrics = lyrics.orEmpty()
    )
}
