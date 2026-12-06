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
    private val _topSongsHasMore = MutableStateFlow(false)
    val topSongsHasMore = _topSongsHasMore.asStateFlow()

    private var job: Job? = null

    init {
        refresh()
    }

    /** Loads the next remote Top Songs page for the shared See All screen. */
    suspend fun loadTopSongsPage(page: Int): Pair<HomeFeedSection, Boolean> =
        repository.getTopSongsPage(page)

    fun refresh() {
        job?.cancel()
        _data.value = HomeData()
        _topSongsHasMore.value = false
        job = viewModelScope.launch {
            launch { runCatching { playlistRepository.refreshFromServer() } }

            // To add, remove or reorder Home sections, edit this list.
            val sources: List<Flow<Loadable>> = listOf(
                remote { repository.buildTopMusicVideosRow() },
                remote {
                    val firstPage = repository.getTopSongsPage(1)
                    _topSongsHasMore.value = firstPage.second
                    firstPage.first
                },
                remote { repository.buildLatestSongsRow() },
                remote { repository.buildLatestPodcastsRow() },
                remote { repository.buildLatestMusicVideosRow() },
                remote { repository.buildArtistRow() },
                remote { repository.buildVideoRow() },
                remote { repository.buildLatestAlbumsRow() },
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
