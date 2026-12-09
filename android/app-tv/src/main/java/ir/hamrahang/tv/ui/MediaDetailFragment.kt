package ir.hamrahang.tv.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.leanback.widget.VerticalGridView
import androidx.leanback.widget.HorizontalGridView
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.LyricsEntry
import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.domain.hero.HeroContent
import ir.hamrahang.tv.hero.HeroManager
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.BackgroundManager
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.ui.hero.HeroWidget
import ir.hamrahang.tv.ui.rows.ContentRows
import ir.hamrahang.tv.ui.rows.ContentRowsAdapter
import ir.hamrahang.tv.lyrics.LyricsParser
import ir.hamrahang.tv.lyrics.LyricsEngine
import ir.hamrahang.tv.lyrics.LyricsScope
import ir.hamrahang.tv.util.TvImageLoader
import ir.hamrahang.tv.util.displayTitle
import ir.hamrahang.tv.ui.message.MessageManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class MediaDetailFragment : Fragment(R.layout.fragment_media_detail) {

    private lateinit var heroWidget: HeroWidget
    private lateinit var rows: VerticalGridView
    private lateinit var actions: View
    private lateinit var playButton: Button
    private lateinit var bookmarkButton: ImageButton
    private lateinit var infoButton: ImageButton
    private lateinit var moreButton: ImageButton
    private lateinit var lyricsView: TextView

    private var contentType: ContentType = ContentType.SONG
    private var contentId: String = ""
    private var album: ir.hamrahang.tv.domain.album.Album? = null
    private var song: ir.hamrahang.tv.domain.song.Song? = null
    private var podcast: ir.hamrahang.tv.domain.podcast.Podcast? = null
    private var video: ir.hamrahang.tv.domain.video.Video? = null
    private var pendingPlaybackSession: PlaybackSession? = null
    private var detailLyricsTitle: String = ""
    private var detailLyricsBody: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        contentType = ContentType.values().firstOrNull {
            it.name == arguments?.getString(ARG_TYPE)
        } ?: ContentType.SONG
        contentId = arguments?.getString(ARG_ID).orEmpty()
        pendingPlaybackSession = UiNavigator.consumePendingDetailSession()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        heroWidget = HeroWidget(view.findViewById(R.id.heroContainer), viewLifecycleOwner)
        rows = view.findViewById(R.id.detailRows)
        rows.setNumColumns(1)
        rows.setItemAlignmentOffset(0)
        rows.setItemAlignmentOffsetPercent(0f)
        rows.setWindowAlignment(androidx.leanback.widget.BaseGridView.WINDOW_ALIGN_LOW_EDGE)
        rows.setWindowAlignmentOffset(0)
        rows.setWindowAlignmentOffsetPercent(0f)

        actions = view.findViewById(R.id.singleItemActions)
        playButton = view.findViewById(R.id.btnDetailPlay)
        bookmarkButton = view.findViewById(R.id.btnDetailBookmark)
        infoButton = view.findViewById(R.id.btnDetailInfo)
        moreButton = view.findViewById(R.id.btnDetailMore)
        lyricsView = view.findViewById(R.id.detailLyrics)
        lyricsView.setOnClickListener {
            val body = detailLyricsBody ?: return@setOnClickListener
            UiNavigator.openLyricsDetail(detailLyricsTitle, body)
        }

        playButton.setOnClickListener { playCurrentDetail() }
        infoButton.setOnClickListener { }
        bookmarkButton.setOnClickListener {
            val mediaId = contentId.toLongOrNull()
            if (mediaId == null) {
                MessageManager.info("This item cannot be bookmarked")
            } else {
                viewLifecycleOwner.lifecycleScope.launch {
                    val saved = FavoriteManager.toggle(mediaId, contentType)
                    bookmarkButton.isSelected = saved
                    bookmarkButton.alpha = 1f
                    bookmarkButton.setImageResource(
                        if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline
                    )
                    MessageManager.info(if (saved) "Added to bookmarks" else "Removed from bookmarks")
                }
            }
        }
        moreButton.setOnClickListener {
            val item = when (contentType) {
                ContentType.ALBUM -> album?.let {
                    PlaybackItem(it.id, it.displayTitle(), it.thumb, emptyList(), ContentType.ALBUM, it.meta?.ncp)
                }
                ContentType.SONG -> song?.let {
                    PlaybackItem(it.id, it.displayTitle(), it.thumb, it.artists, ContentType.SONG, it.meta?.ncp)
                }
                ContentType.PODCAST -> podcast?.let {
                    PlaybackItem(it.id, it.displayTitle(), it.thumb, it.artists, ContentType.PODCAST, it.meta?.ncp)
                }
                ContentType.VIDEO, ContentType.MUSICVIDEO -> video?.let {
                    PlaybackItem(it.id, it.displayTitle(), it.thumb, it.artists, it.contentType, it.meta?.ncp)
                }
                else -> null
            }
            if (item != null) {
                MoreOptionsPanel.show(this, item, moreButton)
            } else {
                MessageManager.info("Item details are still loading")
            }
        }

        loadDetails()
    }

    private fun bindBookmarkState() {
        val mediaId = contentId.toLongOrNull() ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val saved = FavoriteManager.isFavorite(mediaId, contentType)
            bookmarkButton.isSelected = saved
            bookmarkButton.alpha = 1f
            bookmarkButton.setImageResource(
                if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline
            )
        }
    }

    private fun loadDetails() {
        if (contentId.isBlank()) return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                when (contentType) {
                    ContentType.ALBUM -> loadAlbum()
                    ContentType.SONG -> loadSong()
                    ContentType.PODCAST -> loadPodcast()
                    ContentType.VIDEO -> loadVideo(false)
                    ContentType.MUSICVIDEO -> loadVideo(true)
                    ContentType.LIVE -> loadLive()
                    else -> Unit
                }
            } catch (error: Exception) {
                Toast.makeText(requireContext(), "Unable to load item details", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun loadAlbum() {
        val item = AlbumRepository().getAlbum(contentId)
        album = item
        bindBookmarkState()
        BackgroundManager.set(item.heroBackground)
        HeroManager.show(HeroContent.AlbumHero(item))

        val albumSongs = SongRepository().getByIds(item.songs)
        val data = ContentRows {
            songs(
                items = albumSongs,
                title = null,
                sessionId = item.id,
                sessionTitle = item.displayTitle(),
                sessionSource = PlaybackSource.ALBUM
            )
        }
        rows.adapter = ContentRowsAdapter(
            rows = data,
            onHeroFocus = { },
            onBackgroundChange = { },
            onItemClick = { event ->
                UiActionDispatcher.dispatch(UiNavigator, event)
            },
            onNavigateUp = {
                playButton.requestFocus()
            },
            onNavigateLeft = {
                requireActivity().findViewById<View>(R.id.menuHome)?.requestFocus()
            }
        )
        rows.visibility = View.VISIBLE
        actions.visibility = View.VISIBLE
        playButton.setOnKeyListener { _, keyCode, event ->
            if (event.action == android.view.KeyEvent.ACTION_DOWN &&
                keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN
            ) {
                requestAlbumListFocus()
                true
            } else false
        }
        playButton.post { playButton.requestFocus() }
    }

    private suspend fun loadSong() {
        SongRepository().observeForDetail(contentId).collect { item ->
            song = item
            bindBookmarkState()
            showSingle(HeroContent.SongHero(item), item.heroBackground, item.lyrics)
        }
    }

    private suspend fun loadPodcast() {
        PodcastRepository().observeForDetail(contentId).collect { item ->
            podcast = item
            bindBookmarkState()
            showSingle(HeroContent.PodcastHero(item), item.heroBackground, item.lyrics)
        }
    }

    private suspend fun loadLive() {
        val session = pendingPlaybackSession ?: return
        val selectedItem = session.items.getOrNull(session.currentIndex) ?: return
        val liveId = selectedItem.publicId ?: contentId
        LiveRepository().observeForDetail(liveId).collect { item ->
            bindBookmarkState()
            BackgroundManager.set(item.thumb.takeIf { it.isNotBlank() })

            val heroRoot = view?.findViewById<View>(R.id.heroRoot) ?: return@collect
            heroRoot.findViewById<View>(R.id.musicVideoHero)?.visibility = View.GONE
            heroRoot.findViewById<View>(R.id.artistHero)?.visibility = View.GONE
            heroRoot.findViewById<View>(R.id.itemHero)?.visibility = View.VISIBLE

            heroRoot.findViewById<TextView>(R.id.itemTitle).text = item.title
            heroRoot.findViewById<TextView>(R.id.itemSubTitle).apply {
                text = item.owner?.name.orEmpty()
                visibility = if (text.isNullOrBlank()) View.GONE else View.VISIBLE
            }
            val cover = heroRoot.findViewById<android.widget.ImageView>(R.id.itemCover)
            TvImageLoader.request(cover, item.thumb, ir.hamrahang.core.R.drawable.ic_live)
                .centerCrop()
                .into(cover)

            rows.visibility = View.GONE
            actions.visibility = View.VISIBLE
            bookmarkButton.visibility = if (contentId.toLongOrNull() != null) View.VISIBLE else View.GONE
            moreButton.visibility = View.GONE
            lyricsView.visibility = View.GONE
            playButton.post { playButton.requestFocus() }
        }
    }

    private suspend fun loadVideo(isMusicVideo: Boolean) {
        if (isMusicVideo) {
            MusicVideoRepository().observeForDetail(contentId).collect { item ->
                video = item
                bindBookmarkState()
                showSingle(HeroContent.MusicVideoHero(item), item.heroBackground, item.lyrics)
            }
        } else {
            VideoRepository().observeForDetail(contentId).collect { item ->
                video = item
                bindBookmarkState()
                showSingle(HeroContent.VideoHero(item), item.heroBackground, item.lyrics)
            }
        }
    }

    private fun showSingle(hero: HeroContent, background: String?, lyrics: List<LyricsEntry>) {
        BackgroundManager.set(background)
        HeroManager.show(hero)
        rows.visibility = View.GONE
        actions.visibility = View.VISIBLE

        val cardPreferences = LyricsEngine.defaultPreferences(LyricsScope.CARD)
        val selected = LyricsParser.selectEntry(lyrics, cardPreferences.language)
        val cardEngine = LyricsEngine().apply { load(selected?.body) }
        val parsed = cardEngine.current()
        lyricsView.textSize = cardPreferences.fontSize.toFloat()
        val text = parsed.lines.filterNot { it.isIntro }
            .take(6)
            .joinToString("\n") { it.text }
        detailLyricsTitle = when (contentType) {
            ContentType.SONG -> song?.displayTitle().orEmpty()
            ContentType.PODCAST -> podcast?.displayTitle().orEmpty()
            ContentType.VIDEO, ContentType.MUSICVIDEO -> video?.displayTitle().orEmpty()
            else -> ""
        }
        detailLyricsBody = selected?.body?.takeIf { it.isNotBlank() }
        lyricsView.text = text
        lyricsView.visibility = if (text.isNotBlank() && detailLyricsBody != null) View.VISIBLE else View.GONE
        playButton.setOnKeyListener { _, keyCode, event ->
            if (event.action == android.view.KeyEvent.ACTION_DOWN &&
                keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN && lyricsView.visibility == View.VISIBLE
            ) {
                lyricsView.requestFocus()
                true
            } else false
        }
        lyricsView.setOnKeyListener { _, keyCode, event ->
            if (event.action == android.view.KeyEvent.ACTION_DOWN &&
                keyCode == android.view.KeyEvent.KEYCODE_DPAD_UP
            ) {
                playButton.requestFocus()
                true
            } else false
        }
        playButton.post { playButton.requestFocus() }
    }

    private fun requestAlbumListFocus() {
        rows.post {
            val rowView = rows.findViewHolderForAdapterPosition(0)?.itemView
            val horizontal = rowView?.findViewById<HorizontalGridView>(R.id.horizontalRecycler)
            horizontal?.post {
                horizontal.setSelectedPosition(0)
                horizontal.post {
                    horizontal.getChildAt(0)?.requestFocus() ?: horizontal.requestFocus()
                }
            }
        }
    }

    private fun playCurrentDetail() {
        viewLifecycleOwner.lifecycleScope.launch {
            val rowSession = pendingPlaybackSession
            if (rowSession != null) {
                PlaybackManager.start(rowSession)
            } else {
                when (contentType) {
                    ContentType.ALBUM -> {
                        val item = album ?: return@launch
                        PlaybackManager.startAlbum(item)
                    }
                    ContentType.SONG -> {
                        val item = song ?: return@launch
                        PlaybackManager.start(singleSession(
                            item.id, item.displayTitle(), item.thumb, item.artists,
                            ContentType.SONG, MediaType.AUDIO
                        ))
                    }
                    ContentType.PODCAST -> {
                        val item = podcast ?: return@launch
                        PlaybackManager.start(singleSession(
                            item.id, item.displayTitle(), item.thumb, item.artists,
                            ContentType.PODCAST, MediaType.AUDIO
                        ))
                    }
                    ContentType.VIDEO, ContentType.MUSICVIDEO -> {
                        val item = video ?: return@launch
                        PlaybackManager.start(singleSession(
                            item.id, item.displayTitle(), item.thumb, item.artists,
                            item.contentType, MediaType.VIDEO
                        ))
                    }
                    else -> return@launch
                }
            }
            val mediaType = rowSession?.mediaType ?: when (contentType) {
                ContentType.VIDEO, ContentType.MUSICVIDEO -> MediaType.VIDEO
                else -> MediaType.AUDIO
            }
            if (mediaType == MediaType.VIDEO) {
                UiNavigator.openFullscreenPlayer()
            } else {
                UiNavigator.openPlayback()
            }
        }
    }

    private fun singleSession(
        id: String,
        title: String,
        artwork: String,
        artists: List<ir.hamrahang.tv.domain.artist.Artist>,
        type: ContentType,
        mediaType: MediaType
    ) = PlaybackSession(
        id = id,
        title = title,
        source = PlaybackSource.HOME,
        items = listOf(
            PlaybackItem(
                id = id,
                title = title,
                artwork = artwork,
                artists = artists,
                contentType = type
            )
        ),
        currentIndex = 0,
        mediaType = mediaType
    )

    companion object {
        private const val ARG_TYPE = "detail_type"
        private const val ARG_ID = "detail_id"

        fun newInstance(type: ContentType, id: String) = MediaDetailFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_TYPE, type.name)
                putString(ARG_ID, id)
            }
        }
    }
}
