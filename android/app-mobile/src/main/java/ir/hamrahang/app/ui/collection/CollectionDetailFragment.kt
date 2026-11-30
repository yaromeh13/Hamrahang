package ir.hamrahang.app.ui.collection

import android.os.Bundle
import android.view.View
import androidx.core.os.ConfigurationCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.FragmentCollectionDetailBinding
import ir.hamrahang.app.ui.home.CardStyle
import ir.hamrahang.app.ui.home.HomeCard
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.app.ui.home.SongListAdapter
import ir.hamrahang.app.ui.player.ArtworkAtmosphere
import ir.hamrahang.app.ui.MoreSheetDialogFragment
import ir.hamrahang.app.ui.player.PlaybackStarter
import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.playlist.PlaylistMedia
import ir.hamrahang.tv.data.playlist.PlaylistRepository
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.network.ApiClient
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.util.displayTitle
import ir.hamrahang.tv.util.formatDisplayDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/** Shared detail surface for album and playlist collections. */
class CollectionDetailFragment : Fragment(R.layout.fragment_collection_detail) {

    private var _binding: FragmentCollectionDetailBinding? = null
    private val binding get() = _binding!!
    private var section: HomeSection? = null
    private var collectionFavoriteId: Long? = null
    private var collectionFavoriteType: ContentType? = null
    private var bookmarked = false
    private var collectionTitleText = ""
    private var collectionArtworkUrl: String? = null
    private var collectionArtists: List<Artist> = emptyList()
    private var collectionType: ContentType? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentCollectionDetailBinding.bind(view)

        binding.toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_more) {
                showCollectionMore()
                true
            } else {
                false
            }
        }
        binding.tracks.layoutManager = LinearLayoutManager(requireContext())
        binding.tracks.isNestedScrollingEnabled = false
        binding.playAll.setOnClickListener {
            val current = section ?: return@setOnClickListener
            if (current.cards.isEmpty()) return@setOnClickListener
            PlaybackStarter.open(requireContext(), current, 0)
        }
        binding.bookmark.setOnClickListener { toggleBookmark() }

        loadCollection()
    }

    private fun loadCollection() {
        val id = requireArguments().getString(ARG_ID).orEmpty()
        val kind = requireArguments().getString(ARG_KIND).orEmpty()
        if (id.isBlank()) {
            showError()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            binding.loading.isVisible = true
            binding.content.isVisible = false
            binding.error.isVisible = false
            try {
                when (kind) {
                    KIND_ALBUM -> loadAlbum(id)
                    KIND_PLAYLIST -> loadPlaylist(id)
                    KIND_SONG -> loadSong(id)
                    KIND_PODCAST -> loadPodcast(id)
                    else -> showError()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                android.util.Log.e("CollectionDetail", "Failed to load $kind id=$id", error)
                showError()
            }
        }
    }

    private suspend fun loadAlbum(id: String) {
        val album = AlbumRepository().getAlbum(id)
        val songs = SongRepository().getByIds(album.songs)
        val artists = ArtistRepository().getByIds(album.artists)
        val artistNames = artists.joinToString(" · ") { it.displayTitle() }
        collectionArtists = artists
        collectionType = ContentType.ALBUM

        bindHeader(
            title = album.displayTitle(),
            subtitle = artistNames,
            artwork = album.thumb,
            count = songs.size
        )
        bindBookmark(album.id.toLongOrNull(), ContentType.ALBUM)
        bindAbout(
            releaseDate = album.meta?.rls,
            genres = album.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
            description = album.meta?.des
        )

        val cards = songs.map { song ->
            HomeCard(
                id = song.id,
                title = song.displayTitle(),
                subtitle = song.artists.joinToString(" · ") { it.displayTitle() },
                image = song.thumb,
                contentType = ContentType.SONG,
                artists = song.artists,
                playCount = song.meta?.ncp
            )
        }
        bindTracks(
            HomeSection(
                id = "album_$id",
                title = album.displayTitle(),
                source = PlaybackSource.ALBUM,
                style = CardStyle.SQUARE,
                cards = cards
            )
        )
    }

    private suspend fun loadSong(id: String) {
        val item = SongRepository().getSong(id)
        bindSingleMedia(item.id, item.displayTitle(), item.artists, item.thumb, ContentType.SONG, item.meta?.ncp, item.meta?.rls, item.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) }, item.meta?.des)
    }

    private suspend fun loadPodcast(id: String) {
        val item = PodcastRepository().getPodcast(id)
        bindSingleMedia(item.id, item.displayTitle(), item.artists, item.thumb, ContentType.PODCAST, item.meta?.ncp, item.meta?.rls, item.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) }, item.meta?.des)
    }

    private suspend fun bindSingleMedia(
        id: String, title: String, artists: List<Artist>, artwork: String?, type: ContentType,
        playCount: Long?, releaseDate: String?, genres: List<String>, description: String?
    ) {
        val subtitle = artists.joinToString(" · ") { it.displayTitle() }
        collectionArtists = artists
        collectionType = type
        bindHeader(title, subtitle, artwork, count = 0, showCount = false)
        bindBookmark(id.toLongOrNull(), type)
        bindAbout(releaseDate = releaseDate, genres = genres, description = description)
        section = HomeSection(
            id = "${type.name.lowercase()}_$id", title = title, source = PlaybackSource.HOME,
            style = CardStyle.SQUARE,
            cards = listOf(HomeCard(id, title, subtitle, artwork, type, artists, playCount))
        )
        binding.playAll.contentDescription = getString(R.string.media_play)
        binding.tracksTitle.isVisible = false
        binding.tracks.isVisible = false
        binding.empty.isVisible = false
        binding.loading.isVisible = false
        binding.content.isVisible = true
        binding.error.isVisible = false
        binding.playAll.isEnabled = true
    }

    private suspend fun loadPlaylist(id: String) {
        val repository = PlaylistRepository(requireContext())
        val playlist = repository.getPlaylist(id)
            ?: repository.getFavoritePlaylists(listOf(id.removePrefix("remote_"))).firstOrNull()
            ?: error("Playlist not found")

        val audioItems = repository.getPlaylistContent(playlist.localId).mapNotNull { media ->
            when (media) {
                is PlaylistMedia.SongItem -> {
                    val song = media.value
                    HomeCard(
                        id = song.id,
                        title = song.displayTitle(),
                        subtitle = song.artists.joinToString(" · ") { it.displayTitle() },
                        image = song.thumb,
                        contentType = ContentType.SONG,
                        artists = song.artists,
                        playCount = song.meta?.ncp
                    )
                }
                is PlaylistMedia.PodcastItem -> {
                    val podcast = media.value
                    HomeCard(
                        id = podcast.id,
                        title = podcast.displayTitle(),
                        subtitle = podcast.artists.joinToString(" · ") { it.displayTitle() },
                        image = podcast.thumb,
                        contentType = ContentType.PODCAST,
                        artists = podcast.artists,
                        playCount = podcast.meta?.ncp
                    )
                }
                else -> null
            }
        }

        collectionArtists = emptyList()
        collectionType = ContentType.PLAYLIST
        bindHeader(
            title = playlist.name,
            subtitle = "",
            artwork = playlist.thumbnail,
            count = audioItems.size
        )
        val favoriteId = playlist.remoteId?.toLongOrNull()
            ?: playlist.localId.removePrefix("remote_").toLongOrNull()
        bindBookmark(favoriteId, ContentType.PLAYLIST)
        val playlistDescription = playlist.remoteId?.let { remoteId ->
            runCatching { ApiClient.api.getPlaylist(remoteId).playlist?.meta?.des }.getOrNull()
        }
        bindAbout(description = playlistDescription)
        bindTracks(
            HomeSection(
                id = "playlist_${playlist.localId}",
                title = playlist.name,
                source = PlaybackSource.PLAYLIST,
                style = CardStyle.SQUARE,
                cards = audioItems
            )
        )
    }

    private fun bindHeader(title: String, subtitle: String, artwork: String?, count: Int, showCount: Boolean = true) {
        collectionTitleText = title
        collectionArtworkUrl = artwork
        binding.collectionTitle.text = title
        binding.collectionSubtitle.text = subtitle
        binding.collectionSubtitle.isVisible = subtitle.isNotBlank()
        binding.toolbar.title = title
        binding.trackCount.text = getString(
            R.string.collection_track_count,
            NumberFormat.getIntegerInstance().format(count)
        )
        binding.trackCount.isVisible = showCount
        Glide.with(binding.collectionArtwork)
            .load(artwork?.takeIf { it.isNotBlank() })
            .placeholder(R.drawable.bg_artwork_placeholder)
            .error(R.drawable.bg_artwork_placeholder)
            .centerCrop()
            .into(binding.collectionArtwork)

        // Match the player: derive the whole screen's color atmosphere from its thumbnail.
        ArtworkAtmosphere.apply(requireView(), artwork)
    }

    private fun bindAbout(
        releaseDate: String? = null,
        genres: List<String> = emptyList(),
        description: String? = null
    ) {
        val releaseRaw = releaseDate?.trim().orEmpty()
        val release = formatDisplayDate(releaseRaw, currentLocale())
        val genreText = genres.filter { it.isNotBlank() }.distinct().joinToString(" · ")
        val details = description
            ?.replace("\r\n", "\n")
            ?.replace("\r", "\n")
            ?.trim()
            .orEmpty()

        binding.aboutReleaseDate.text = release
        binding.aboutReleaseRow.isVisible = releaseRaw.isNotEmpty()

        binding.aboutGenres.text = genreText
        binding.aboutGenresRow.isVisible = genreText.isNotEmpty()

        // TextView renders embedded newline characters as separate lines/paragraphs.
        binding.aboutDescription.text = details
        binding.aboutDescriptionRow.isVisible = details.isNotEmpty()

        binding.aboutSection.isVisible =
            releaseRaw.isNotEmpty() || genreText.isNotEmpty() || details.isNotEmpty()
    }

    private fun showCollectionMore() {
        val id = collectionFavoriteId?.toString()
            ?: requireArguments().getString(ARG_ID).orEmpty()
        val type = collectionType ?: return
        if (id.isBlank()) return

        MoreSheetDialogFragment.show(
            parentFragmentManager,
            PlaybackItem(
                id = id,
                title = collectionTitleText,
                artwork = collectionArtworkUrl,
                artists = collectionArtists,
                contentType = type
            )
        )
    }

    private suspend fun bindBookmark(id: Long?, type: ContentType) {
        collectionFavoriteId = id
        collectionFavoriteType = type
        binding.bookmark.isVisible = id != null
        if (id == null) return

        bookmarked = FavoriteManager.isFavorite(id, type)
        updateBookmarkButton()
    }

    private fun toggleBookmark() {
        val id = collectionFavoriteId ?: return
        val type = collectionFavoriteType ?: return
        binding.bookmark.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                bookmarked = FavoriteManager.toggle(id, type)
                updateBookmarkButton()
            } catch (error: Exception) {
                android.util.Log.e("CollectionDetail", "Failed to update bookmark", error)
            } finally {
                _binding?.bookmark?.isEnabled = true
            }
        }
    }

    private fun updateBookmarkButton() {
        _binding?.bookmark?.let { button ->
            button.setText(
                if (bookmarked) R.string.collection_bookmarked
                else R.string.collection_bookmark
            )
            button.setIconResource(
                if (bookmarked) R.drawable.ic_bookmark
                else R.drawable.ic_bookmark_outline
            )
        }
    }

    private fun bindTracks(next: HomeSection) {
        section = next
        binding.playAll.contentDescription = getString(R.string.collection_play_all)
        binding.tracksTitle.isVisible = true
        binding.tracks.isVisible = true
        binding.tracks.adapter = SongListAdapter(
            section = next,
            onClick = { clicked, index ->
                PlaybackStarter.open(requireContext(), clicked, index)
            },
            onMore = { clicked, index ->
                val card = clicked.cards.getOrNull(index)
                val type = card?.contentType
                if (card != null && type != null) {
                    MoreSheetDialogFragment.show(
                        parentFragmentManager,
                        PlaybackItem(
                            id = card.id,
                            title = card.title,
                            artwork = card.image,
                            artists = card.artists,
                            contentType = type,
                            playCount = card.playCount
                        )
                    )
                }
            }
        )
        binding.loading.isVisible = false
        binding.content.isVisible = true
        binding.error.isVisible = false
        binding.empty.isVisible = next.cards.isEmpty()
        binding.playAll.isEnabled = next.cards.isNotEmpty()
    }

    private fun currentLocale(): Locale =
        ConfigurationCompat.getLocales(resources.configuration)[0] ?: Locale.getDefault()

    private fun showError() {
        _binding?.let {
            it.loading.isVisible = false
            it.content.isVisible = false
            it.error.isVisible = true
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_KIND = "collection_kind"
        private const val ARG_ID = "collection_id"
        private const val KIND_ALBUM = "album"
        private const val KIND_PLAYLIST = "playlist"
        private const val KIND_SONG = "song"
        private const val KIND_PODCAST = "podcast"

        fun newAlbum(id: String) = newInstance(KIND_ALBUM, id)
        fun newPlaylist(id: String) = newInstance(KIND_PLAYLIST, id)
        fun newSong(id: String) = newInstance(KIND_SONG, id)
        fun newPodcast(id: String) = newInstance(KIND_PODCAST, id)

        private fun newInstance(kind: String, id: String) = CollectionDetailFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_KIND, kind)
                putString(ARG_ID, id)
            }
        }
    }
}
