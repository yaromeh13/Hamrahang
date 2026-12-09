package ir.hamrahang.app.ui.collection

import android.os.Bundle
import android.content.res.Configuration
import android.content.ComponentName
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.graphics.drawable.LayerDrawable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ImageSpan
import androidx.core.os.ConfigurationCompat
import androidx.core.view.doOnLayout
import androidx.core.widget.NestedScrollView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterInside
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.common.util.concurrent.ListenableFuture
import ir.hamrahang.app.R
import ir.hamrahang.app.playback.MobilePlaybackService
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import ir.hamrahang.app.databinding.FragmentCollectionDetailBinding
import ir.hamrahang.app.ui.home.CardStyle
import ir.hamrahang.app.ui.home.CardAdapter
import ir.hamrahang.app.ui.home.CardMetrics
import ir.hamrahang.app.ui.home.HomeCard
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.app.ui.home.DetailPlaybackQueue
import ir.hamrahang.app.ui.home.DetailPlaybackQueueStore
import ir.hamrahang.app.ui.home.MediaListAdapter
import ir.hamrahang.app.ui.player.ArtworkAtmosphere
import ir.hamrahang.app.ui.player.LyricsTypography
import ir.hamrahang.app.ui.MoreSheetDialogFragment
import ir.hamrahang.app.ui.player.PlaybackStarter
import ir.hamrahang.tv.util.formatCompactCount
import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.lyrics.LyricsEngine
import ir.hamrahang.tv.lyrics.LyricsParser
import ir.hamrahang.tv.lyrics.LyricsScope
import ir.hamrahang.tv.data.playlist.PlaylistMedia
import ir.hamrahang.tv.data.playlist.PlaylistRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.data.live.LiveItem
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.app.ui.live.LivePlayback
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.network.ApiClient
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.util.displayTitle
import ir.hamrahang.tv.util.formatDisplayDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.Executor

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
    private var artistsSection: HomeSection? = null
    private var artistsPortraitWidth = -1
    private var artistsLandscapeWidth = -1
    private var artistsPortraitLayoutListener: View.OnLayoutChangeListener? = null
    private var artistsLandscapeLayoutListener: View.OnLayoutChangeListener? = null
    private var collectionType: ContentType? = null
    private var detailLyricsBody: String? = null
    private val lyricsEngine = LyricsEngine()
    private var selectedLiveAudio: LiveItem? = null
    private var liveAudioOwnerItems: List<LiveItem> = emptyList()
    private var playlistLiveItems: List<LiveItem> = emptyList()
    private var detailPlaybackQueueToken: String? = null
    private var detailPlaybackQueue: DetailPlaybackQueue? = null
    private var contentLoaded = false
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private val directExecutor = Executor { command -> command.run() }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = updateSingleMediaPlayButton()
        override fun onPlaybackStateChanged(playbackState: Int) = updateSingleMediaPlayButton()
        override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) =
            updateSingleMediaPlayButton()
    }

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
        binding.tracksLand.layoutManager = LinearLayoutManager(requireContext())
        binding.tracksLand.isNestedScrollingEnabled = false

        binding.landBack.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.landMore.setOnClickListener { showCollectionMore() }
        binding.playAll.setOnClickListener { onPlayAllClicked() }
        binding.playAllLand.setOnClickListener { onPlayAllClicked() }
        binding.bookmark.setOnClickListener { toggleBookmark() }
        binding.bookmarkLand.setOnClickListener { toggleBookmark() }
        binding.detailLyrics.setOnClickListener { openLyricsDetail() }
        binding.detailLyricsLand.setOnClickListener { openLyricsDetail() }

        applyOrientationLayout(resources.configuration.orientation)
        loadCollection()
    }

    private fun onPlayAllClicked() {
        val current = section ?: return
        if (current.cards.isEmpty()) return
        val type = collectionType
        val selectedId = current.cards.firstOrNull()?.id
        if (type == ContentType.LIVE) {
            val queue = detailPlaybackQueue as? DetailPlaybackQueue.Live
            val selected = queue?.selected ?: selectedLiveAudio ?: return
            val ownerItems = queue?.ownerItems ?: liveAudioOwnerItems
            LivePlayback.play(requireContext(), selected, ownerItems)
            updateSingleMediaPlayButton()
        } else if ((type == ContentType.SONG || type == ContentType.PODCAST) && selectedId != null) {
            val wasSelectedItemPlaying = isSelectedAudioCurrent(selectedId, type) && PlayerManager.isPlaying()
            val queue = detailPlaybackQueue as? DetailPlaybackQueue.Section
            if (queue != null && queue.section.cards.getOrNull(queue.index)?.id == selectedId) {
                PlaybackStarter.open(requireContext(), queue.section, queue.index)
            } else {
                PlaybackStarter.open(requireContext(), current, 0)
            }
            // Even when this item was already active, install the originating row
            // as the queue first; then preserve the Play/Pause toggle behavior.
            if (wasSelectedItemPlaying) PlayerManager.pause()
            updateSingleMediaPlayButton()
        } else PlaybackStarter.open(requireContext(), current, 0)
    }

    private fun openLyricsDetail() {
        val body = detailLyricsBody ?: return
        (activity as? ir.hamrahang.app.MainActivity)?.openStaticLyrics(collectionTitleText, body)
    }

    fun onHostConfigurationChanged(newConfig: Configuration) {
        if (_binding != null) applyOrientationLayout(newConfig.orientation)
    }

    private fun applyOrientationLayout(orientation: Int) {
        val landscapeDetail = orientation == Configuration.ORIENTATION_LANDSCAPE
        val showEmpty = binding.empty.isVisible || binding.emptyLand.isVisible
        binding.empty.isVisible = showEmpty && !landscapeDetail
        binding.emptyLand.isVisible = showEmpty && landscapeDetail
        binding.content.isVisible = contentLoaded && !landscapeDetail
        binding.landscapeRoot.isVisible = contentLoaded && landscapeDetail
        binding.toolbar.isVisible = !landscapeDetail

        if (landscapeDetail) {
            // The landscape root may have been GONE before rotation, so a plain
            // post() can run while its parent still has a 0x0 size and lock the
            // artwork view to 1x1. Wait until the container has been measured.
            val artwork = binding.collectionArtworkLand
            val container = artwork.parent as? View ?: return
            container.doOnLayout { laidOutContainer ->
                val availableWidth = laidOutContainer.width -
                    laidOutContainer.paddingLeft - laidOutContainer.paddingRight
                val availableHeight = laidOutContainer.height -
                    laidOutContainer.paddingTop - laidOutContainer.paddingBottom
                val side = minOf(availableWidth, availableHeight)
                if (side <= 0) return@doOnLayout
                val params = artwork.layoutParams as? android.widget.FrameLayout.LayoutParams
                    ?: return@doOnLayout
                if (params.width != side || params.height != side) {
                    params.width = side
                    params.height = side
                    params.gravity = Gravity.CENTER
                    artwork.layoutParams = params
                }
            }
        }

        // Bind only the RecyclerView belonging to the currently visible layout.
        // The other orientation's root is GONE and therefore may never receive
        // a layout pass while this screen is open.
        if (contentLoaded && collectionArtists.isNotEmpty()) {
            bindVisibleArtistsRecycler(landscapeDetail)
        }
    }

    private fun refreshContentVisibility() {
        contentLoaded = true
        binding.loading.isVisible = false
        binding.error.isVisible = false
        applyOrientationLayout(resources.configuration.orientation)
    }

    private fun loadCollection() {
        val id = requireArguments().getString(ARG_ID).orEmpty()
        val kind = requireArguments().getString(ARG_KIND).orEmpty()
        detailPlaybackQueueToken = requireArguments().getString(ARG_QUEUE_TOKEN)
        detailPlaybackQueue = DetailPlaybackQueueStore.get(detailPlaybackQueueToken)
        if (id.isBlank()) {
            showError()
            return
        }

        contentLoaded = false
        viewLifecycleOwner.lifecycleScope.launch {
            binding.loading.isVisible = true
            binding.content.isVisible = false
            binding.landscapeRoot.isVisible = false
            binding.error.isVisible = false
            applyOrientationLayout(resources.configuration.orientation)
            try {
                when (kind) {
                    KIND_ALBUM -> loadAlbum(id)
                    KIND_PLAYLIST -> loadPlaylist(id)
                    KIND_SONG -> loadSong(id)
                    KIND_PODCAST -> loadPodcast(id)
                    KIND_LIVE_AUDIO -> loadLiveAudio(id)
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
        collectionArtists = (artists + songs.flatMap { it.artists }).distinctBy { it.id }
        collectionType = ContentType.ALBUM
        bindArtistsSection(collectionArtists)

        bindHeader(
            title = album.displayTitle(),
            subtitle = artistNames,
            artwork = album.thumb,
            audioCount = songs.size,
            durationSeconds = album.meta?.dur,
            playCount = album.meta?.ncp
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
        SongRepository().observeForDetail(id).collect { item ->
            bindSingleMedia(
                item.id, item.displayTitle(), item.artists, item.thumb, ContentType.SONG,
                item.meta?.ncp, item.meta?.dur, item.meta?.rls,
                item.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
                item.meta?.des, LyricsParser.selectEntry(item.lyrics, "fa")?.body
            )
        }
    }

    private suspend fun loadPodcast(id: String) {
        PodcastRepository().observeForDetail(id).collect { item ->
            bindSingleMedia(
                item.id, item.displayTitle(), item.artists, item.thumb, ContentType.PODCAST,
                item.meta?.ncp, item.meta?.dur, item.meta?.rls,
                item.meta?.genres.orEmpty().mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) },
                item.meta?.des, LyricsParser.selectEntry(item.lyrics, "fa")?.body
            )
        }
    }

    private suspend fun bindSingleMedia(
        id: String, title: String, artists: List<Artist>, artwork: String?, type: ContentType,
        playCount: Long?, durationSeconds: Long?, releaseDate: String?,
        genres: List<String>, description: String?, lyricsBody: String?
    ) {
        val subtitle = artists.joinToString(" · ") { it.displayTitle() }
        collectionArtists = artists.distinctBy { it.id }
        collectionType = type
        bindArtistsSection(collectionArtists)
        bindHeader(
            title, subtitle, artwork, audioCount = 0,
            durationSeconds = durationSeconds, showCount = false, playCount = playCount
        )
        bindBookmark(id.toLongOrNull(), type)
        detailLyricsBody = lyricsBody?.takeIf { it.isNotBlank() }
        bindLyricsPreview()
        bindAbout(releaseDate = releaseDate, genres = genres, description = description)
        section = HomeSection(
            id = "${type.name.lowercase()}_$id", title = title, source = PlaybackSource.HOME,
            style = CardStyle.SQUARE,
            cards = listOf(HomeCard(id, title, subtitle, artwork, type, artists, playCount))
        )
        binding.playAll.contentDescription = getString(R.string.media_play)
        binding.playAllLand.contentDescription = getString(R.string.media_play)
        binding.tracksTitle.isVisible = false
        binding.tracksTitleLand.isVisible = false
        binding.tracks.isVisible = false
        binding.tracksLand.isVisible = false
        binding.empty.isVisible = false
        binding.emptyLand.isVisible = false
        binding.playAll.isEnabled = true
        binding.playAllLand.isEnabled = true
        refreshContentVisibility()
        updateSingleMediaPlayButton()
    }


    private suspend fun loadLiveAudio(id: String) {
        LiveRepository().observeForDetail(id).collect { selected ->
            if (selected.isVideo) error("Requested Live item is not audio")
            val cached = LiveRepository().getCached()
            val ownerId = selected.owner?.id ?: 0L
            val ownerItems = cached.filter { !it.isVideo && (it.owner?.id ?: 0L) == ownerId }
            selectedLiveAudio = selected
            liveAudioOwnerItems = ownerItems
            collectionArtists = emptyList()
            collectionType = ContentType.LIVE
            bindArtistsSection(emptyList())

            val genres = selected.genres.mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) }
            val languages = selected.languages.map { it.trim() }.filter { it.isNotEmpty() }
            bindHeader(
                title = selected.displayTitle(),
                subtitle = selected.owner?.name.orEmpty(),
                artwork = selected.thumb,
                audioCount = 0,
                metaLabel = "LIVE",
                showCount = false
            )
            bindBookmark(selected.id.toLongOrNull(), ContentType.LIVE)
            bindAbout(
                genres = (genres + languages).distinct(),
                description = selected.meta?.des
            )
            detailLyricsBody = null
            binding.detailLyricsSection.isVisible = false
            binding.detailLyricsSectionLand.isVisible = false

            // A Live Audio detail represents one radio station, not an album or
            // playlist collection. Keep its selected item as the Play target, but
            // do not render a duplicate card under a Tracks section.
            section = HomeSection(
                id = "live_audio_$id",
                title = selected.displayTitle(),
                source = PlaybackSource.LIVE,
                style = CardStyle.SQUARE,
                cards = listOf(
                    HomeCard(
                        id = selected.id,
                        title = selected.displayTitle(),
                        subtitle = selected.owner?.name.orEmpty(),
                        image = selected.thumb,
                        contentType = ContentType.LIVE,
                        playCount = null
                    )
                )
            )
            binding.tracksTitle.isVisible = false
            binding.tracksTitleLand.isVisible = false
            binding.tracks.isVisible = false
            binding.tracksLand.isVisible = false
            binding.empty.isVisible = false
            binding.emptyLand.isVisible = false
            binding.playAll.contentDescription = getString(R.string.media_play)
            binding.playAllLand.contentDescription = getString(R.string.media_play)
            binding.playAll.isEnabled = true
            binding.playAllLand.isEnabled = true
            refreshContentVisibility()
            updateSingleMediaPlayButton()
    }

        }
    }

    private suspend fun loadPlaylist(id: String) {
        val repository = PlaylistRepository(requireContext())
        val playlist = repository.getPlaylist(id)
            ?: repository.getFavoritePlaylists(listOf(id.removePrefix("remote_"))).firstOrNull()
            ?: error("Playlist not found")

        val mediaItems = repository.getPlaylistContent(playlist.localId)
        playlistLiveItems = mediaItems.filterIsInstance<PlaylistMedia.LiveChannelItem>().map { it.value }
        val playlistItems = mediaItems.mapNotNull { media ->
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
                is PlaylistMedia.VideoItem -> {
                    val video = media.value
                    HomeCard(
                        id = video.id,
                        title = video.displayTitle(),
                        subtitle = video.artists.joinToString(" · ") { it.displayTitle() },
                        image = video.thumb,
                        contentType = ContentType.VIDEO,
                        artists = video.artists
                    )
                }
                is PlaylistMedia.MusicVideoItem -> {
                    val video = media.value
                    HomeCard(
                        id = video.id,
                        title = video.displayTitle(),
                        subtitle = video.artists.joinToString(" · ") { it.displayTitle() },
                        image = video.thumb,
                        contentType = ContentType.MUSICVIDEO,
                        artists = video.artists
                    )
                }
                is PlaylistMedia.LiveChannelItem -> {
                    val live = media.value
                    HomeCard(
                        id = live.id,
                        title = live.title,
                        subtitle = live.owner?.name.orEmpty(),
                        image = live.thumb.takeIf(String::isNotBlank),
                        contentType = ContentType.LIVE,
                        liveItem = live
                    )
                }
            }
        }
        val audioCount = playlistItems.count {
            it.contentType == ContentType.SONG || it.contentType == ContentType.PODCAST ||
                (it.contentType == ContentType.LIVE && it.liveItem?.isVideo == false)
        }
        val videoCount = playlistItems.count {
            it.contentType == ContentType.VIDEO || it.contentType == ContentType.MUSICVIDEO ||
                (it.contentType == ContentType.LIVE && it.liveItem?.isVideo == true)
        }

        collectionArtists = playlistItems
            .flatMap { it.artists }
            .distinctBy { it.id }
        collectionType = ContentType.PLAYLIST
        bindArtistsSection(collectionArtists)
        bindHeader(
            title = playlist.name,
            subtitle = "",
            artwork = playlist.thumbnail,
            audioCount = audioCount,
            videoCount = videoCount
        )
        val favoriteId = playlist.remoteId?.toLongOrNull()
            ?: playlist.localId.removePrefix("remote_").toLongOrNull()
        bindBookmark(favoriteId, ContentType.PLAYLIST)
        // Render the collection and its artist row before making the optional
        // network request for the playlist description.
        bindAbout()
        bindTracks(
            HomeSection(
                id = "playlist_${playlist.localId}",
                title = playlist.name,
                source = PlaybackSource.PLAYLIST,
                style = CardStyle.SQUARE,
                cards = playlistItems
            )
        )

        val playlistDescription = playlist.remoteId?.let { remoteId ->
            runCatching { ApiClient.api.getPlaylist(remoteId).playlist?.meta?.des }.getOrNull()
        }
        if (_binding != null) bindAbout(description = playlistDescription)
    }

    private fun bindHeader(
        title: String,
        subtitle: String,
        artwork: String?,
        audioCount: Int,
        videoCount: Int = 0,
        durationSeconds: Long? = null,
        metaLabel: String? = null,
        showCount: Boolean = true,
        playCount: Long? = null
    ) {
        collectionTitleText = title
        collectionArtworkUrl = artwork
        binding.collectionTitle.text = title
        binding.collectionTitleLand.text = title
        binding.collectionSubtitle.text = subtitle
        binding.collectionSubtitleLand.text = subtitle
        binding.collectionSubtitle.isVisible = subtitle.isNotBlank()
        binding.collectionSubtitleLand.isVisible = subtitle.isNotBlank()
        binding.toolbar.title = title
        val countText = SpannableStringBuilder()
        val numberFormat = NumberFormat.getIntegerInstance()
        fun appendIcon(iconRes: Int, sizeDp: Int = 14) {
            val drawable = requireNotNull(requireContext().getDrawable(iconRes)).mutate()
            val iconSize = (sizeDp * resources.displayMetrics.density).toInt()
            drawable.setBounds(0, 0, iconSize, iconSize)
            drawable.setTint(0xFF99FFFFFF.toInt())
            val start = countText.length
            countText.append(" ")
            countText.setSpan(
                VerticallyCenteredImageSpan(drawable),
                start,
                countText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        fun appendSeparator() {
            if (countText.isNotEmpty()) countText.append("   ")
        }
        fun appendCount(count: Int, iconRes: Int) {
            if (count <= 0) return
            appendSeparator()
            countText.append(numberFormat.format(count))
            appendIcon(iconRes)
        }
        if (showCount) {
            appendCount(audioCount, ir.hamrahang.core.R.drawable.ic_song)
            appendCount(videoCount, ir.hamrahang.core.R.drawable.ic_video)
        }
        durationSeconds?.takeIf { it > 0L }?.let { duration ->
            appendSeparator()
            appendIcon(R.drawable.ic_time, sizeDp = 24)
            countText.append(" ")
            countText.append(formatCollectionDuration(duration))
        }
        formatCompactCount(playCount)?.let { formattedCount ->
            appendSeparator()
            appendIcon(R.drawable.ic_play, sizeDp = 24)
            countText.append(" ")
            countText.append(formattedCount)
        }
        metaLabel?.trim()?.takeIf { it.isNotEmpty() }?.let { label ->
            appendSeparator()
            countText.append(label)
        }
        binding.collectionMeta.text = countText
        binding.collectionMetaLand.text = SpannableStringBuilder(countText)
        binding.collectionMeta.isVisible = countText.isNotEmpty()
        binding.collectionMetaLand.isVisible = countText.isNotEmpty()
        val placeholderRes = when (collectionType) {
            ContentType.ALBUM -> ir.hamrahang.core.R.drawable.bg_placeholder_album
            ContentType.PLAYLIST -> ir.hamrahang.core.R.drawable.bg_placeholder_playlist
            ContentType.ARTIST -> ir.hamrahang.core.R.drawable.bg_placeholder_artist
            ContentType.VIDEO, ContentType.MUSICVIDEO, ContentType.LIVE -> ir.hamrahang.core.R.drawable.bg_placeholder_video
            ContentType.SONG, ContentType.PODCAST, null -> ir.hamrahang.core.R.drawable.bg_placeholder_song
        }
        fun newArtworkPlaceholder(): LayerDrawable {
            val drawable = requireNotNull(
                requireContext().getDrawable(placeholderRes)
            ).mutate() as LayerDrawable
            if (drawable.numberOfLayers > 1) {
                drawable.getDrawable(1).mutate().setTint(0xFF9697A1.toInt())
            }
            return drawable
        }

        // Each ImageView must own its own drawable instance. A Drawable has a
        // single callback, so sharing one placeholder between both views can
        // prevent the icon from being drawn in one of the orientations.
        binding.collectionArtwork.background = newArtworkPlaceholder()
        binding.collectionArtworkLand.background = newArtworkPlaceholder()

        val artworkUrl = artwork?.takeIf { it.isNotBlank() }
        Glide.with(binding.collectionArtwork)
            .load(artworkUrl)
            .centerCrop()
            .into(binding.collectionArtwork)
        val artworkCornerRadius = (8 * resources.displayMetrics.density).toInt()
        Glide.with(binding.collectionArtworkLand)
            .load(artworkUrl)
            .transform(CenterCrop(), RoundedCorners(artworkCornerRadius))
            .into(binding.collectionArtworkLand)

        // Match the player: derive the whole screen's color atmosphere from its thumbnail.
        ArtworkAtmosphere.apply(requireView(), artwork)
    }

    private fun bindLyricsPreview() {
        // Same engine as the player and the full lyrics page (CARD scope hides intro lines).
        lyricsEngine.load(detailLyricsBody)
        val lines = lyricsEngine.frame(
            positionMs = 0L,
            preferences = LyricsEngine.defaultPreferences(LyricsScope.CARD),
            scope = LyricsScope.CARD
        ).lines.take(10)
        val text = lines.joinToString("\n") { it.text }
        binding.detailLyrics.text = text
        binding.detailLyricsLand.text = text
        val lyricsTypeface = LyricsTypography.forText(requireContext(), text)
        binding.detailLyrics.typeface = lyricsTypeface
        binding.detailLyricsLand.typeface = lyricsTypeface
        binding.detailLyricsSection.isVisible = text.isNotBlank()
        binding.detailLyricsSectionLand.isVisible = text.isNotBlank()
    }

    /**
     * Reuses Home's circular artist cards and sizing so Collection looks and
     * behaves exactly like the Artists row on Home.
     */
    private fun clearPendingArtistLayoutListeners() {
        _binding?.artistsCards?.let { recycler ->
            artistsPortraitLayoutListener?.let(recycler::removeOnLayoutChangeListener)
        }
        _binding?.artistsCardsLand?.let { recycler ->
            artistsLandscapeLayoutListener?.let(recycler::removeOnLayoutChangeListener)
        }
        artistsPortraitLayoutListener = null
        artistsLandscapeLayoutListener = null
    }

    /**
     * Reuses Home's circular artist cards and sizing so Collection looks and
     * behaves exactly like the Artists row on Home.
     */
    private fun bindArtistsSection(artists: List<Artist>) {
        clearPendingArtistLayoutListeners()
        val uniqueArtists = artists.distinctBy { it.id }
        val visible = uniqueArtists.isNotEmpty()
        binding.artistsSection.isVisible = visible
        binding.artistsSectionLand.isVisible = visible

        if (!visible) {
            artistsSection = null
            artistsPortraitWidth = -1
            artistsLandscapeWidth = -1
            binding.artistsCards.adapter = null
            binding.artistsCardsLand.adapter = null
            return
        }

        artistsSection = CollectionArtistsBinder.createSection(
            context = requireContext(),
            artists = uniqueArtists
        )
        artistsPortraitWidth = -1
        artistsLandscapeWidth = -1
        binding.artistsCards.adapter = null
        binding.artistsCardsLand.adapter = null
    }

    /**
     * Attach the Home-style artist adapter immediately. If this layout has not
     * been measured yet, use the screen width as a temporary estimate and
     * correct the card width when the RecyclerView receives its real bounds.
     */
    private fun bindVisibleArtistsRecycler(landscape: Boolean) {
        val artistSection = artistsSection ?: return
        val recycler = if (landscape) binding.artistsCardsLand else binding.artistsCards
        val inactiveRecycler = if (landscape) binding.artistsCards else binding.artistsCardsLand

        // Only the active orientation keeps a resize listener.
        clearPendingArtistLayoutListeners()
        inactiveRecycler.adapter = null

        recycler.layoutManager = recycler.layoutManager ?: LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        fun updateAdapter(availableWidth: Int) {
            if (_binding == null || !contentLoaded || artistsSection !== artistSection) return
            val currentlyLandscape =
                resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            if (currentlyLandscape != landscape || availableWidth <= 0) return

            val cardWidth = (
                availableWidth / CardMetrics.visibleCards(resources.configuration, CardStyle.CIRCLE)
            ).toInt().coerceAtLeast(1)
            val previousWidth = if (landscape) artistsLandscapeWidth else artistsPortraitWidth
            if (recycler.adapter != null && previousWidth == cardWidth) return

            recycler.adapter = CardAdapter(
                section = artistSection,
                cardWidth = cardWidth,
                onClick = { _, index ->
                    artistSection.cards.getOrNull(index)?.let { card ->
                        (activity as? ir.hamrahang.app.MainActivity)?.openArtist(card.id)
                    }
                }
            )
            if (landscape) artistsLandscapeWidth = cardWidth
            else artistsPortraitWidth = cardWidth
        }

        val horizontalPadding = recycler.paddingLeft + recycler.paddingRight

        // In landscape the artist row belongs to the details column's
        // NestedScrollView, not to the full screen (the first column is artwork).
        var detailsScroll: NestedScrollView? = null
        var ancestor: android.view.ViewParent? = recycler.parent
        while (ancestor != null) {
            if (ancestor is NestedScrollView) {
                detailsScroll = ancestor
                break
            }
            ancestor = ancestor.parent
        }

        val measuredWidth = recycler.width - horizontalPadding
        val detailsColumnWidth = detailsScroll?.let { scroll ->
            (scroll.width - scroll.paddingLeft - scroll.paddingRight) - horizontalPadding
        } ?: 0

        val initialAvailableWidth = when {
            measuredWidth > 0 -> measuredWidth
            landscape && detailsColumnWidth > 0 -> detailsColumnWidth
            landscape -> {
                // Match the XML column weights (artwork 0.9 : details 1.45),
                // excluding the horizontal padding around the two-column row.
                val rootWidth = binding.landscapeRoot.width
                    .takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
                val outerPadding = (24 * resources.displayMetrics.density).toInt()
                val rowWidth = (rootWidth - outerPadding).coerceAtLeast(1)
                val detailsWidth = (rowWidth * 1.45f / (0.9f + 1.45f)).toInt()
                val scrollPadding = detailsScroll?.let { it.paddingLeft + it.paddingRight }
                    ?: (12 * resources.displayMetrics.density).toInt()
                detailsWidth - scrollPadding - horizontalPadding
            }
            else -> resources.displayMetrics.widthPixels - horizontalPadding
        }
        updateAdapter(initialAvailableWidth)

        // The temporary width is corrected as soon as the active row is measured.
        lateinit var listener: View.OnLayoutChangeListener
        listener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            if (_binding == null || !contentLoaded || artistsSection !== artistSection) {
                recycler.removeOnLayoutChangeListener(listener)
                if (landscape) artistsLandscapeLayoutListener = null
                else artistsPortraitLayoutListener = null
                return@OnLayoutChangeListener
            }

            val currentlyLandscape =
                resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            if (currentlyLandscape != landscape) {
                recycler.removeOnLayoutChangeListener(listener)
                if (landscape) artistsLandscapeLayoutListener = null
                else artistsPortraitLayoutListener = null
                return@OnLayoutChangeListener
            }

            val available = recycler.width - recycler.paddingLeft - recycler.paddingRight
            if (available > 0) updateAdapter(available)
        }

        if (landscape) artistsLandscapeLayoutListener = listener
        else artistsPortraitLayoutListener = listener
        recycler.addOnLayoutChangeListener(listener)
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
        binding.aboutReleaseDateLand.text = release
        binding.aboutReleaseRow.isVisible = releaseRaw.isNotEmpty()
        binding.aboutReleaseRowLand.isVisible = releaseRaw.isNotEmpty()

        binding.aboutGenres.text = genreText
        binding.aboutGenresLand.text = genreText
        binding.aboutGenresRow.isVisible = genreText.isNotEmpty()
        binding.aboutGenresRowLand.isVisible = genreText.isNotEmpty()

        // TextView renders embedded newline characters as separate lines/paragraphs.
        binding.aboutDescription.text = details
        binding.aboutDescriptionLand.text = details
        binding.aboutDescriptionRow.isVisible = details.isNotEmpty()
        binding.aboutDescriptionRowLand.isVisible = details.isNotEmpty()

        val hasAbout = releaseRaw.isNotEmpty() || genreText.isNotEmpty() || details.isNotEmpty()
        binding.aboutSection.isVisible = hasAbout
        binding.aboutSectionLand.isVisible = hasAbout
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
            ),
            originQueueToken = detailPlaybackQueueToken
        )
    }

    private suspend fun bindBookmark(id: Long?, type: ContentType) {
        collectionFavoriteId = id
        collectionFavoriteType = type
        binding.bookmark.isVisible = id != null
        binding.bookmarkLand.isVisible = id != null
        if (id == null) return

        bookmarked = FavoriteManager.isFavorite(id, type)
        updateBookmarkButton()
    }

    private fun toggleBookmark() {
        val id = collectionFavoriteId ?: return
        val type = collectionFavoriteType ?: return
        binding.bookmark.isEnabled = false
        binding.bookmarkLand.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                bookmarked = FavoriteManager.toggle(id, type)
                updateBookmarkButton()
            } catch (error: Exception) {
                android.util.Log.e("CollectionDetail", "Failed to update bookmark", error)
            } finally {
                _binding?.bookmark?.isEnabled = true
                _binding?.bookmarkLand?.isEnabled = true
            }
        }
    }

    private fun updateBookmarkButton() {
        listOfNotNull(_binding?.bookmark, _binding?.bookmarkLand).forEach { button ->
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
        binding.tracksTitleLand.isVisible = true
        binding.tracks.isVisible = true
        binding.tracksLand.isVisible = true
        binding.tracks.adapter = createTracksAdapter(next)
        binding.tracksLand.adapter = createTracksAdapter(next)
        binding.empty.isVisible = next.cards.isEmpty()
        binding.emptyLand.isVisible = next.cards.isEmpty()
        binding.playAll.isEnabled = next.cards.isNotEmpty()
        binding.playAllLand.isEnabled = next.cards.isNotEmpty()
        refreshContentVisibility()
        updateSingleMediaPlayButton()
    }

    private fun createTracksAdapter(next: HomeSection) = MediaListAdapter(
        section = next,
        onClick = { clicked, index ->
            val card = clicked.cards.getOrNull(index)
            val type = card?.contentType
            if (
                card != null &&
                (type == ContentType.SONG || type == ContentType.PODCAST) &&
                !ir.hamrahang.app.ui.AudioAutoPlayPreferences.isEnabled(requireContext())
            ) {
                (activity as? ir.hamrahang.app.MainActivity)
                    ?.openAudioDetail(card.id, type, clicked, index)
            } else if (type == ContentType.LIVE) {
                val live = card?.let { selected -> playlistLiveItems.firstOrNull { it.id == selected.id } }
                    ?: selectedLiveAudio
                if (live != null) {
                    val autoPlay = if (live.isVideo) {
                        ir.hamrahang.app.ui.VideoAutoPlayPreferences.isEnabled(requireContext())
                    } else {
                        ir.hamrahang.app.ui.AudioAutoPlayPreferences.isEnabled(requireContext())
                    }
                    if (autoPlay) {
                        PlaybackStarter.open(requireContext(), clicked, index)
                    } else {
                        val host = activity as? ir.hamrahang.app.MainActivity
                        if (live.isVideo) {
                            host?.openVideoDetail(live.id, live.title, live.owner?.name.orEmpty(), live.thumb, ContentType.LIVE)
                        } else {
                            host?.openLiveDetail(live.id, live, playlistLiveItems.ifEmpty { liveAudioOwnerItems })
                        }
                    }
                }
            } else {
                PlaybackStarter.open(requireContext(), clicked, index)
            }
        },
        onMore = { clicked, index ->
            val card = clicked.cards.getOrNull(index)
            val type = card?.contentType
            if (card != null && type != null) {
                MoreSheetDialogFragment.show(
                    parentFragmentManager,
                    PlaybackStarter.toPlaybackItem(card) ?: return@MediaListAdapter,
                    clicked,
                    index
                )
            }
        }
    )

    private fun isSelectedAudioCurrent(id: String, type: ContentType): Boolean {
        val current = PlayerManager.getCurrentMedia() ?: return false
        return current.id == id && current.contentType == type
    }

    private fun updateSingleMediaPlayButton() {
        val buttons = listOfNotNull(_binding?.playAll, _binding?.playAllLand)
        if (buttons.isEmpty()) return
        val type = collectionType
        val id = section?.cards?.firstOrNull()?.id
        val isSingleAudio = type == ContentType.SONG || type == ContentType.PODCAST
        val isLiveCurrent = type == ContentType.LIVE && id != null &&
            PlayerManager.getCurrentMedia()?.let { it.id == "live_$id" && it.contentType == ContentType.LIVE } == true
        val isCurrent = (isSingleAudio && id != null && isSelectedAudioCurrent(id, type!!)) || isLiveCurrent
        val isPlaying = isCurrent && (mediaController?.isPlaying ?: PlayerManager.isPlaying())
        buttons.forEach { button ->
            button.setIconResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            button.contentDescription = getString(if (isPlaying) R.string.media_pause else R.string.media_play)
        }
    }

    override fun onStart() {
        super.onStart()
        val token = SessionToken(
            requireContext(),
            ComponentName(requireContext(), MobilePlaybackService::class.java)
        )
        val future = MediaController.Builder(requireContext(), token).buildAsync()
        controllerFuture = future
        future.addListener({
            if (controllerFuture === future && isAdded) {
                runCatching { future.get() }.onSuccess { controller ->
                    mediaController = controller
                    controller.addListener(playerListener)
                    updateSingleMediaPlayButton()
                }
            }
        }, directExecutor)
    }

    override fun onStop() {
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
        super.onStop()
    }

    private fun formatCollectionDuration(totalSeconds: Long): String {
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            "${hours}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
        } else {
            "${minutes}:${seconds.toString().padStart(2, '0')}"
        }
    }

    private fun currentLocale(): Locale =
        ConfigurationCompat.getLocales(resources.configuration)[0] ?: Locale.getDefault()

    private fun showError() {
        _binding?.let {
            contentLoaded = false
            it.loading.isVisible = false
            it.content.isVisible = false
            it.landscapeRoot.isVisible = false
            it.empty.isVisible = false
            it.emptyLand.isVisible = false
            it.toolbar.isVisible = resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
            it.error.isVisible = true
        }
    }

    override fun onDestroyView() {
        clearPendingArtistLayoutListeners()
        _binding = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        DetailPlaybackQueueStore.remove(detailPlaybackQueueToken)
        detailPlaybackQueueToken = null
        detailPlaybackQueue = null
        super.onDestroy()
    }

    companion object {
        private const val ARG_KIND = "collection_kind"
        private const val ARG_ID = "collection_id"
        private const val ARG_QUEUE_TOKEN = "detail_queue_token"
        private const val KIND_ALBUM = "album"
        private const val KIND_PLAYLIST = "playlist"
        private const val KIND_SONG = "song"
        private const val KIND_PODCAST = "podcast"
        private const val KIND_LIVE_AUDIO = "live_audio"

        fun newAlbum(id: String) = newInstance(KIND_ALBUM, id)
        fun newPlaylist(id: String) = newInstance(KIND_PLAYLIST, id)
        fun newSong(id: String, queueToken: String? = null) = newInstance(KIND_SONG, id, queueToken)
        fun newPodcast(id: String, queueToken: String? = null) = newInstance(KIND_PODCAST, id, queueToken)
        fun newLiveAudio(id: String, queueToken: String? = null) =
            newInstance(KIND_LIVE_AUDIO, id, queueToken)

        private fun newInstance(kind: String, id: String, queueToken: String? = null) =
            CollectionDetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_KIND, kind)
                    putString(ARG_ID, id)
                    putString(ARG_QUEUE_TOKEN, queueToken)
                }
            }
    }
}

/** Draws metadata icons centered against the text's font metrics without changing line height. */
private class VerticallyCenteredImageSpan(drawable: Drawable) :
    ImageSpan(drawable, ImageSpan.ALIGN_BASELINE) {

    override fun getSize(
        paint: Paint,
        text: CharSequence,
        start: Int,
        end: Int,
        fm: Paint.FontMetricsInt?
    ): Int = drawable.bounds.width()

    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        val image = drawable
        val metrics = paint.fontMetricsInt
        val imageTop = y + (metrics.ascent + metrics.descent - image.bounds.height()) / 2
        canvas.save()
        canvas.translate(x, imageTop.toFloat())
        image.draw(canvas)
        canvas.restore()
    }
}
