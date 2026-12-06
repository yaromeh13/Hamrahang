package ir.hamrahang.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.hamrahang.tv.data.home.HomeRepository
import ir.hamrahang.tv.data.home.HomeFeedEntry
import ir.hamrahang.tv.data.home.HomeFeedRepository
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.entity.PlaylistEntity
import ir.hamrahang.tv.data.playlist.PlaylistRepository
import ir.hamrahang.tv.domain.home.HomeFeedSection
import ir.hamrahang.tv.favorite.FavoriteManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Raw data only; titles are resolved by the UI so they follow the current language. */
data class HomeData(
    val loading: Boolean = true,
    val sections: List<HomeFeedSection> = emptyList(),
    val playlists: List<PlaylistEntity> = emptyList(),
    val favoritePlaylists: List<PlaylistEntity> = emptyList(),
    val liveChannels: List<LiveItem> = emptyList(),
    val promotedFeed: List<HomeFeedEntry> = emptyList()
) {
    val isEmpty: Boolean
        get() = sections.isEmpty() && playlists.isEmpty() &&
            favoritePlaylists.isEmpty() && liveChannels.isEmpty() && promotedFeed.none { it.content != null }
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HomeRepository()
    private val homeFeedRepository = HomeFeedRepository()
    private val playlistRepository = PlaylistRepository(application)
    private val liveRepository = LiveRepository()

    private val _data = MutableStateFlow(HomeData())
    val data = _data.asStateFlow()
    private val _homeHasMore = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val homeHasMore = _homeHasMore.asStateFlow()

    private var job: Job? = null

    init {
        refresh()
    }

    /** Loads a page from the endpoint belonging to the requested Home section. */
    suspend fun loadHomePage(sectionId: String, page: Int): Pair<HomeFeedSection, Boolean> {
        val result = repository.getHomePage(sectionId, page)
        _homeHasMore.update { it + (sectionId to result.second) }
        return result
    }

    fun hasMore(sectionId: String): Boolean = _homeHasMore.value[sectionId] == true

    private suspend fun loadInitialHomePage(sectionId: String): HomeFeedSection? {
        val (section, hasMore) = repository.getHomePage(sectionId, 1)
        _homeHasMore.update { it + (sectionId to hasMore) }
        val hasItems = when (section) {
            is HomeFeedSection.Songs -> section.items.isNotEmpty()
            is HomeFeedSection.Podcasts -> section.items.isNotEmpty()
            is HomeFeedSection.Videos -> section.items.isNotEmpty()
            is HomeFeedSection.MusicVideos -> section.items.isNotEmpty()
            is HomeFeedSection.Artists -> section.items.isNotEmpty()
            is HomeFeedSection.Albums -> section.items.isNotEmpty()
        }
        return section.takeIf { hasItems }
    }

    fun refresh() {
        job?.cancel()
        _data.value = HomeData()
        _homeHasMore.value = emptyMap()
        job = viewModelScope.launch {
            launch { runCatching { playlistRepository.refreshFromServer() } }

            // Startup feed refresh: each remote section below runs independently.
            // Latest Podcasts refreshes /song/latest?t=podcast into Podcast Room;
            // Videos loads page 1 from /video/latest?t=video into Video Room.
            // Keep these calls here so both sections are populated on Home startup.
            // To add, remove or reorder Home sections, edit this list.
            val sources: List<Flow<Loadable>> = listOf(
                remote { loadInitialHomePage("home_musicvideo") },
                remote { loadInitialHomePage("home_song") },
                remote { loadInitialHomePage("home_latest_songs") },
                remote { repository.buildLatestPodcastsRow() },
                remote { loadInitialHomePage("home_latest_musicvideos") },
                remote { loadInitialHomePage("home_artist") },
                remote { loadInitialHomePage("home_videos") },
                remote { loadInitialHomePage("home_latest_albums") },
                local(repository.observePlaybackHistorySongsRow()),
                local(repository.observePlaybackHistoryMusicVideosRow()),
                local(repository.observePlaybackHistoryVideosRow()),
                local(repository.observeFavoriteMusicVideosRow()),
                local(repository.observeFavoriteSongsRow()),
                local(repository.observeFavoritePodcastsRow()),
                local(repository.observeFavoriteArtistsRow()),
                local(repository.observeFavoriteVideosRow()),
                local(repository.observeFavoriteAlbumsRow())
            )

            val sections = combine(sources) { results -> results.toList() }

            val playlists = playlistRepository.observePlaylists()
                .catch { emit(emptyList()) }

            val favoritePlaylists = FavoriteManager
                .observeFavorites(ContentType.PLAYLIST)
                .map { favorites ->
                    playlistRepository.getFavoritePlaylists(
                        favorites.map { it.mediaId.toString() }
                    )
                }
                .onStart { emit(emptyList()) }
                .catch { emit(emptyList()) }

            // Followed live channels (used by the Library box only).
            val liveChannels = FavoriteManager
                .observeFavorites(ContentType.LIVE)
                .map { favorites -> followedLives(favorites.map { it.mediaId.toString() }) }
                .onStart { emit(emptyList()) }
                .catch { emit(emptyList()) }

            val homeState = combine(sections, playlists, favoritePlaylists, liveChannels) { results, own, favorites, lives ->
                HomeData(
                    loading = results.any { it.pending },
                    sections = results.mapNotNull { it.section },
                    playlists = own,
                    favoritePlaylists = favorites,
                    liveChannels = lives
                )
            }

            val promotedFeed = flow {
                emit(emptyList<HomeFeedEntry>())
                emit(homeFeedRepository.getPromotedFeed())
            }.catch { emit(emptyList()) }

            combine(homeState, promotedFeed) { state, promoted ->
                state.copy(promotedFeed = promoted)
            }.collect { _data.value = it }
        }
    }

    /** Reads from the cache and asks the server only when a followed channel is missing. */
    private suspend fun followedLives(ids: List<String>): List<LiveItem> {
        val cached = liveRepository.getByIds(ids)
        if (cached.size == ids.size) return cached
        return try {
            liveRepository.refresh()
            liveRepository.getByIds(ids)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            cached
        }
    }

    private class Loadable(val section: HomeFeedSection?, val pending: Boolean = false)

    private fun remote(load: suspend () -> HomeFeedSection?): Flow<Loadable> = flow {
        emit(Loadable(null, pending = true))
        val section = try {
            load()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        emit(Loadable(section))
    }

    private fun local(source: Flow<HomeFeedSection?>): Flow<Loadable> = flow {
        emit(Loadable(null))
        source.collect { emit(Loadable(it)) }
    }.catch { emit(Loadable(null)) }
}
