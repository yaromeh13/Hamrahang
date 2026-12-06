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
    private val _contentLoading = MutableStateFlow(false)
    val contentLoading: StateFlow<Boolean> = _contentLoading
    private val _liveLoading = MutableStateFlow(false)
    val liveLoading: StateFlow<Boolean> = _liveLoading
    private val _contentFailed = MutableStateFlow(false)
    val contentFailed: StateFlow<Boolean> = _contentFailed
    private val _liveFailed = MutableStateFlow(false)
    val liveFailed: StateFlow<Boolean> = _liveFailed
    private val _pageLoading = MutableStateFlow<Set<String>>(emptySet())
    val pageLoading: StateFlow<Set<String>> = _pageLoading
    private val _pageFailed = MutableStateFlow<Set<String>>(emptySet())
    val pageFailed: StateFlow<Set<String>> = _pageFailed

    private var searchJob: Job? = null
    private var currentQuery: String? = null
    private var searchGeneration = 0
    private val nextPage = mutableMapOf<String, Int>()
    private val hasMore = mutableMapOf<String, Boolean>()

    fun search(query: String) {
        val term = query.trim()
        if (term.isEmpty()) return
        searchJob?.cancel()
        searchGeneration++
        currentQuery = term
        nextPage.clear()
        hasMore.clear()
        _pagination.value = emptyMap()
        _pageLoading.value = emptySet()
        _pageFailed.value = emptySet()
        _result.value = emptyList()
        _liveResult.value = emptyList()
        _contentFailed.value = false
        _liveFailed.value = false
        loadInitial(term, content = true, live = true)
    }

    /** Return to the idle Search screen without changing locally stored history. */
    fun reset() {
        searchGeneration++
        searchJob?.cancel()
        searchJob = null
        currentQuery = null
        nextPage.clear()
        hasMore.clear()
        _result.value = emptyList()
        _liveResult.value = emptyList()
        _pagination.value = emptyMap()
        _contentLoading.value = false
        _liveLoading.value = false
        _contentFailed.value = false
        _liveFailed.value = false
        _pageLoading.value = emptySet()
        _pageFailed.value = emptySet()
    }

    fun retryInitial() {
        val query = currentQuery ?: return
        val retryContent = _contentFailed.value
        val retryLive = _liveFailed.value
        if (!retryContent && !retryLive) return
        loadInitial(query, content = retryContent, live = retryLive)
    }

    private fun loadInitial(query: String, content: Boolean, live: Boolean) {
        searchJob?.cancel()
        val generation = searchGeneration
        if (content) {
            _contentLoading.value = true
            _contentFailed.value = false
        }
        if (live) {
            _liveLoading.value = true
            _liveFailed.value = false
        }
        searchJob = viewModelScope.launch {
            if (content) {
                launch {
                    try {
                        val response = repository.search(query)
                        if (currentQuery != query || searchGeneration != generation) return@launch
                        updatePagination(response.search.pagination.orEmpty())
                        _result.value = mapContent(response.search)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        android.util.Log.w(TAG, "Content search failed", error)
                        if (currentQuery == query && searchGeneration == generation) _contentFailed.value = true
                    } finally {
                        if (currentQuery == query && searchGeneration == generation) _contentLoading.value = false
                    }
                }
            }
            if (live) {
                launch {
                    try {
                        val found = liveRepository.search(query)
                        if (currentQuery == query && searchGeneration == generation) _liveResult.value = found
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        android.util.Log.w(TAG, "Live search failed", error)
                        if (currentQuery == query && searchGeneration == generation) _liveFailed.value = true
                    } finally {
                        if (currentQuery == query && searchGeneration == generation) _liveLoading.value = false
                    }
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
        if (hasMore[type] != true || type in _pageLoading.value) return
        val page = nextPage[type] ?: 2
        val generation = searchGeneration
        _pageLoading.value = _pageLoading.value + type
        _pageFailed.value = _pageFailed.value - type
        viewModelScope.launch {
            try {
                if (type == "live") {
                    val nextPageResult = liveRepository.searchPage(query, page)
                    if (currentQuery != query || searchGeneration != generation) return@launch
                    _liveResult.value = (_liveResult.value + nextPageResult.items).distinctBy { it.id }
                    hasMore[type] = nextPageResult.hasMore
                    nextPage[type] = page + 1
                    _pagination.value = hasMore.toMap()
                } else {
                    val response = repository.search(query, type, page).search
                    if (currentQuery != query || searchGeneration != generation) return@launch
                    updatePagination(response.pagination.orEmpty())
                    val incoming = mapContent(response)
                    val old = _result.value
                    val merged = (old + incoming).groupBy { it::class }.map { (_, sections) ->
                        when (val first = sections.first()) {
                            is SearchSection.Songs -> SearchSection.Songs(
                                sections.filterIsInstance<SearchSection.Songs>().flatMap { section -> section.items }.distinctBy { item -> item.id })
                            is SearchSection.Artists -> SearchSection.Artists(
                                sections.filterIsInstance<SearchSection.Artists>().flatMap { section -> section.items }.distinctBy { item -> item.id })
                            is SearchSection.Albums -> SearchSection.Albums(
                                sections.filterIsInstance<SearchSection.Albums>().flatMap { section -> section.items }.distinctBy { item -> item.id })
                            is SearchSection.MusicVideos -> SearchSection.MusicVideos(
                                sections.filterIsInstance<SearchSection.MusicVideos>().flatMap { section -> section.items }.distinctBy { item -> item.id })
                            is SearchSection.Podcasts -> SearchSection.Podcasts(
                                sections.filterIsInstance<SearchSection.Podcasts>().flatMap { section -> section.items }.distinctBy { item -> item.id })
                            is SearchSection.Videos -> SearchSection.Videos(
                                sections.filterIsInstance<SearchSection.Videos>().flatMap { section -> section.items }.distinctBy { item -> item.id })
                        }
                    }
                    _result.value = merged
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.util.Log.w(TAG, "Search page failed: " + type, error)
                if (currentQuery == query && searchGeneration == generation) _pageFailed.value = _pageFailed.value + type
            } finally {
                if (currentQuery == query && searchGeneration == generation) _pageLoading.value = _pageLoading.value - type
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
