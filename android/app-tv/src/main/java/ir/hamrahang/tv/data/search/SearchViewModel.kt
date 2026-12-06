package ir.hamrahang.tv.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.artist.ArtistDto
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.podcast.PodcastDto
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
    private val _pagination = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val pagination: StateFlow<Map<String, Boolean>> = _pagination
    private var searchJob: Job? = null
    private var currentQuery: String? = null
    private val nextPage = mutableMapOf<String, Int>()
    private val hasMore = mutableMapOf<String, Boolean>()
    private val loadingTypes = mutableSetOf<String>()

    fun search(query: String) {
        val term = query.trim()
        searchJob?.cancel()
        currentQuery = term
        nextPage.clear()
        hasMore.clear()
        loadingTypes.clear()
        _pagination.value = emptyMap()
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
                    val response = repository.search(term)
                    updatePagination(response.search.pagination.orEmpty())
                    _result.value = mapContent(response.search)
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

    private fun mapContent(found: ir.hamrahang.tv.data.search.SearchDto): List<SearchSection> {
        val artists = found.artists.orEmpty().map(ArtistDto::toDomain)
        val albums = found.albums.orEmpty().map(AlbumDto::toDomain)
        val songs = found.songs.orEmpty().mapNotNull(SongDto::toDomain)
        val musicVideos = found.musicvideos.orEmpty().mapNotNull(VideoDto::toDomain)
        val videos = found.videos.orEmpty().mapNotNull(VideoDto::toDomain)
        val podcasts = found.podcasts.orEmpty().mapNotNull(PodcastDto::toDomain)

        return buildList {
            if (songs.isNotEmpty()) add(SearchSection.Songs(songs))
            if (artists.isNotEmpty()) add(SearchSection.Artists(artists))
            if (musicVideos.isNotEmpty()) add(SearchSection.MusicVideos(musicVideos))
            if (podcasts.isNotEmpty()) add(SearchSection.Podcasts(podcasts))
            if (videos.isNotEmpty()) add(SearchSection.Videos(videos))
            if (albums.isNotEmpty()) add(SearchSection.Albums(albums))
        }
    }

    private fun updatePagination(values: Map<String, ir.hamrahang.tv.data.search.SearchPaginationDto>) {
        values.forEach { (type, page) ->
            hasMore[type] = page.has_more
            nextPage[type] = page.page + 1
        }
        _pagination.value = hasMore.toMap()
    }

    fun hasMore(type: String): Boolean = hasMore[type] == true

    fun loadMore(type: String) {
        val query = currentQuery ?: return
        if (hasMore[type] != true || !loadingTypes.add(type)) return
        val page = nextPage[type] ?: 2
        viewModelScope.launch {
            try {
                if (type == "live") {
                    val nextPageResult = liveRepository.searchPage(query, page)
                    if (currentQuery != query) return@launch
                    _liveResult.value = (_liveResult.value + nextPageResult.items).distinctBy { it.id }
                    hasMore[type] = nextPageResult.hasMore
                    nextPage[type] = page + 1
                    _pagination.value = hasMore.toMap()
                    return@launch
                }
                val response = repository.search(query, type, page).search
                if (currentQuery != query) return@launch
                updatePagination(response.pagination.orEmpty())
                val incoming = mapContent(response)
                val old = _result.value
                val merged = (old + incoming).groupBy { it::class }.map { (_, sections) ->
                    when (val first = sections.first()) {
                        is SearchSection.Songs -> SearchSection.Songs(
                            (sections.filterIsInstance<SearchSection.Songs>().flatMap { it.items }).distinctBy { it.id })
                        is SearchSection.Artists -> SearchSection.Artists(
                            sections.filterIsInstance<SearchSection.Artists>().flatMap { it.items }.distinctBy { it.id })
                        is SearchSection.Albums -> SearchSection.Albums(
                            sections.filterIsInstance<SearchSection.Albums>().flatMap { it.items }.distinctBy { it.id })
                        is SearchSection.MusicVideos -> SearchSection.MusicVideos(
                            sections.filterIsInstance<SearchSection.MusicVideos>().flatMap { it.items }.distinctBy { it.id })
                        is SearchSection.Podcasts -> SearchSection.Podcasts(
                            sections.filterIsInstance<SearchSection.Podcasts>().flatMap { it.items }.distinctBy { it.id })
                        is SearchSection.Videos -> SearchSection.Videos(
                            sections.filterIsInstance<SearchSection.Videos>().flatMap { it.items }.distinctBy { it.id })
                    }
                }
                _result.value = merged
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.util.Log.w(TAG, "Search page failed: $type", error)
            } finally {
                if (currentQuery == query) loadingTypes.remove(type)
            }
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
