package ir.hamrahang.tv.ui.search

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.artist.ArtistDto
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.podcast.PodcastDto
import ir.hamrahang.tv.data.search.SearchCoordinator
import ir.hamrahang.tv.data.search.SearchDto
import ir.hamrahang.tv.data.search.SearchSection
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.video.VideoArtistDto
import ir.hamrahang.tv.data.video.VideoDto
import ir.hamrahang.tv.domain.album.Album
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.domain.podcast.Podcast
import ir.hamrahang.tv.domain.song.Song
import ir.hamrahang.tv.domain.video.Video
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ir.hamrahang.tv.data.taxonomy.TaxonomyRepository
import ir.hamrahang.tv.data.auth.AuthSessionStore

/** TV-specific mapping and StateFlow adapter over the shared Core coordinator. */
class SearchViewModel : ViewModel() {
    private var requestGeneration = 0
    private val coordinator = SearchCoordinator(viewModelScope)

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

    init {
        viewModelScope.launch {
            coordinator.state.collect { shared ->
                _result.value = shared.content?.let(::mapContent).orEmpty()
                _liveResult.value = shared.lives
                _pagination.value = shared.hasMore
                _contentLoading.value = shared.contentLoading
                _liveLoading.value = shared.liveLoading
                _contentFailed.value = shared.contentFailed
                _liveFailed.value = shared.liveFailed
                _pageLoading.value = shared.pageLoading
                _pageFailed.value = shared.pageFailed
            }
        }
    }

    fun search(query: String, context: Context) {
        val request = ++requestGeneration
        val appContext = context.applicationContext
        viewModelScope.launch {
            val loggedIn = AuthSessionStore.isLoggedIn(appContext)
            val token = if (loggedIn) AuthSessionStore.accessToken(appContext) else null
            if (request != requestGeneration) return@launch
            if (loggedIn) {
                // A missing/unreadable account token must never switch to guest Room data.
                coordinator.search(query, authorization = token?.takeIf { it.isNotBlank() }?.let { "Bearer $it" })
            } else {
                val language = appContext.resources.configuration.locale?.language ?: "en"
                val profile = withContext(Dispatchers.IO) {
                    TaxonomyRepository.profileAffinity(appContext, language)
                }
                if (request != requestGeneration) return@launch
                coordinator.search(query, profile.genreOptions, profile.genres, modeAffinity = profile.modes)
            }
        }
    }

    fun searchTaxonomy(type: String, id: Int, context: Context) {
        val request = ++requestGeneration
        val appContext = context.applicationContext
        viewModelScope.launch {
            val loggedIn = AuthSessionStore.isLoggedIn(appContext)
            val token = if (loggedIn) AuthSessionStore.accessToken(appContext) else null
            if (request != requestGeneration) return@launch
            if (loggedIn) {
                // Preserve account identity even when its access token is unavailable.
                coordinator.searchTaxonomy(
                    type, id,
                    authorization = token?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }
                )
            } else {
                val language = appContext.resources.configuration.locale?.language ?: "en"
                val profile = withContext(Dispatchers.IO) {
                    TaxonomyRepository.profileAffinity(appContext, language)
                }
                if (request != requestGeneration) return@launch
                coordinator.searchTaxonomy(type, id, profile.genreOptions, profile.genres, modeAffinity = profile.modes)
            }
        }
    }

    fun reset() {
        requestGeneration++
        coordinator.reset()
    }

    fun retryInitial() = coordinator.retryInitial()

    fun hasMore(type: String): Boolean = coordinator.state.value.hasMore[type] == true

    fun loadMore(type: String) = coordinator.loadMore(type)

    /** Presentation mapping intentionally remains in the TV module. */
    private fun mapContent(found: SearchDto): List<SearchSection> {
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
