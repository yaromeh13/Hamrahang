package ir.hamrahang.app.ui.player

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.Player
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.player.PlaybackState
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerState
import ir.hamrahang.tv.util.displayTitle
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Full-screen now-playing view; background follows the cover color wash. */
class NowPlayingFragment : Fragment(R.layout.fragment_now_playing) {

    private var seekUserDragging = false
    private var favoriteJob: Job? = null

    private lateinit var portraitRoot: View
    private lateinit var landscapeRoot: View

    // Portrait
    private lateinit var art: ShapeableImageView
    private lateinit var title: TextView
    private lateinit var subtitle: TextView
    private lateinit var playPause: ImageButton
    private lateinit var bookmark: ImageButton
    private lateinit var seek: SeekBar
    private lateinit var positionTv: TextView
    private lateinit var durationTv: TextView
    private lateinit var lyricsBox: View
    private lateinit var lyricsPreview: TextView
    private lateinit var queueRv: RecyclerView

    // Landscape mirrors
    private lateinit var artLand: ShapeableImageView
    private lateinit var titleLand: TextView
    private lateinit var subtitleLand: TextView
    private lateinit var playPauseLand: ImageButton
    private lateinit var bookmarkLand: ImageButton
    private lateinit var seekLand: SeekBar
    private lateinit var positionLand: TextView
    private lateinit var durationLand: TextView
    private lateinit var queueRvLand: RecyclerView

    private val queueAdapter = QueueAdapter { item ->
        val session = PlaybackManager.session.value ?: return@QueueAdapter
        val index = session.items.indexOfFirst { it.id == item.id }
        if (index >= 0) PlaybackManager.play(index)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        portraitRoot = view.findViewById(R.id.nowPlayingPortrait)
        landscapeRoot = view.findViewById(R.id.nowPlayingLandscape)

        art = view.findViewById(R.id.nowPlayingArt)
        title = view.findViewById(R.id.nowPlayingTitle)
        subtitle = view.findViewById(R.id.nowPlayingSubtitle)
        playPause = view.findViewById(R.id.nowPlayingPlayPause)
        bookmark = view.findViewById(R.id.nowPlayingBookmark)
        seek = view.findViewById(R.id.nowPlayingSeek)
        positionTv = view.findViewById(R.id.nowPlayingPosition)
        durationTv = view.findViewById(R.id.nowPlayingDuration)
        lyricsBox = view.findViewById(R.id.nowPlayingLyricsBox)
        lyricsPreview = view.findViewById(R.id.nowPlayingLyricsPreview)
        queueRv = view.findViewById(R.id.nowPlayingQueue)

        artLand = view.findViewById(R.id.nowPlayingArtLand)
        titleLand = view.findViewById(R.id.nowPlayingTitleLand)
        subtitleLand = view.findViewById(R.id.nowPlayingSubtitleLand)
        playPauseLand = view.findViewById(R.id.nowPlayingPlayPauseLand)
        bookmarkLand = view.findViewById(R.id.nowPlayingBookmarkLand)
        seekLand = view.findViewById(R.id.nowPlayingSeekLand)
        positionLand = view.findViewById(R.id.nowPlayingPositionLand)
        durationLand = view.findViewById(R.id.nowPlayingDurationLand)
        queueRvLand = view.findViewById(R.id.nowPlayingQueueLand)

        queueRv.layoutManager = LinearLayoutManager(requireContext())
        queueRv.adapter = queueAdapter
        queueRvLand.layoutManager = LinearLayoutManager(requireContext())
        queueRvLand.adapter = queueAdapter

        bindClicks(view)
        applyOrientation(resources.configuration.orientation)
        collectState()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyOrientation(newConfig.orientation)
    }

    private fun applyOrientation(orientation: Int) {
        val landscape = orientation == Configuration.ORIENTATION_LANDSCAPE
        portraitRoot.visibility = if (landscape) View.GONE else View.VISIBLE
        landscapeRoot.visibility = if (landscape) View.VISIBLE else View.GONE
    }

    private fun bindClicks(view: View) {
        val minimize = {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingMinimize).setOnClickListener { minimize() }
        view.findViewById<ImageButton>(R.id.nowPlayingMinimizeLand).setOnClickListener { minimize() }

        playPause.setOnClickListener { PlayerManager.toggle() }
        playPauseLand.setOnClickListener { PlayerManager.toggle() }

        view.findViewById<ImageButton>(R.id.nowPlayingPrev).setOnClickListener {
            PlaybackManager.previous()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingPrevLand).setOnClickListener {
            PlaybackManager.previous()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingNext).setOnClickListener {
            PlaybackManager.next()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingNextLand).setOnClickListener {
            PlaybackManager.next()
        }

        view.findViewById<ImageButton>(R.id.nowPlayingShuffle).setOnClickListener {
            PlaybackManager.toggleShuffle()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingShuffleLand).setOnClickListener {
            PlaybackManager.toggleShuffle()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingRepeat).setOnClickListener {
            PlaybackManager.toggleRepeat()
        }
        view.findViewById<ImageButton>(R.id.nowPlayingRepeatLand).setOnClickListener {
            PlaybackManager.toggleRepeat()
        }

        bookmark.setOnClickListener { toggleFavorite() }
        bookmarkLand.setOnClickListener { toggleFavorite() }

        // More / cast / share / download / add playlist / lyrics / fullscreen: no-op for now
        // (wired later)

        bindSeek(seek)
        bindSeek(seekLand)
    }

    private fun bindSeek(bar: SeekBar) {
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                val duration = PlayerState.uiState.value.duration.coerceAtLeast(1L)
                val pos = duration * progress / 1000L
                positionTv.text = formatMs(pos)
                positionLand.text = formatMs(pos)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                seekUserDragging = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                seekUserDragging = false
                val duration = PlayerState.uiState.value.duration.coerceAtLeast(1L)
                val progress = seekBar?.progress ?: 0
                PlayerManager.seekTo(duration * progress / 1000L)
            }
        })
    }

    private fun collectState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    PlayerState.playbackInfo.collect { info ->
                        title.text = info.title
                        titleLand.text = info.title
                        val artistLine = info.artists.joinToString(" · ") { it.displayTitle() }
                            .ifBlank { info.mediaId.orEmpty() }
                        subtitle.text = artistLine
                        subtitleLand.text = artistLine

                        loadArt(art, info.artwork)
                        loadArt(artLand, info.artwork)
                        ArtworkAtmosphere.apply(requireView(), info.artwork)

                        val hasLyrics = !info.lyrics.isNullOrBlank() || info.lyricsEntries.isNotEmpty()
                        if (hasLyrics) {
                            lyricsBox.visibility = View.VISIBLE
                            lyricsPreview.text = info.lyrics
                                ?: info.lyricsEntries.take(4).joinToString("\n") { it.body.orEmpty() }
                        } else {
                            lyricsBox.visibility = View.GONE
                        }

                        refreshFavoriteIcon(info.mediaId, info.mediaType)
                    }
                }
                launch {
                    PlayerState.uiState.collect { state ->
                        val playing = state.playbackState == PlaybackState.PLAYING
                        val playIcon = if (playing) R.drawable.ic_pause else R.drawable.ic_play
                        playPause.setImageResource(playIcon)
                        playPauseLand.setImageResource(playIcon)

                        if (!seekUserDragging) {
                            val duration = state.duration.coerceAtLeast(0L)
                            val position = state.position.coerceAtLeast(0L)
                            val progress = if (duration > 0) {
                                ((position * 1000L) / duration).toInt().coerceIn(0, 1000)
                            } else {
                                0
                            }
                            seek.progress = progress
                            seekLand.progress = progress
                            positionTv.text = formatMs(position)
                            positionLand.text = formatMs(position)
                            durationTv.text = formatMs(duration)
                            durationLand.text = formatMs(duration)
                        }

                        tintShuffle(state.shuffle)
                        tintRepeat(state.repeatMode)
                    }
                }
                launch {
                    PlaybackManager.session.collect { session ->
                        val items = session?.items.orEmpty()
                        queueAdapter.submit(items, session?.currentIndex ?: -1)
                    }
                }
            }
        }
    }

    private fun loadArt(target: ImageView, artwork: Any?) {
        Glide.with(target)
            .load(artwork)
            .placeholder(R.drawable.bg_placeholder_song)
            .error(R.drawable.bg_placeholder_song)
            .centerCrop()
            .into(target)
    }

    private fun tintShuffle(enabled: Boolean) {
        val color = if (enabled) 0xFFE57373.toInt() else 0xFFFFFFFF.toInt()
        view?.findViewById<ImageButton>(R.id.nowPlayingShuffle)?.setColorFilter(color)
        view?.findViewById<ImageButton>(R.id.nowPlayingShuffleLand)?.setColorFilter(color)
    }

    private fun tintRepeat(mode: Int) {
        val icon = when (mode) {
            Player.REPEAT_MODE_ONE -> R.drawable.ic_player_repeat_one
            else -> R.drawable.ic_player_repeat
        }
        val active = mode != Player.REPEAT_MODE_OFF
        val color = if (active) 0xFFE57373.toInt() else 0xFFFFFFFF.toInt()
        listOf(R.id.nowPlayingRepeat, R.id.nowPlayingRepeatLand).forEach { id ->
            view?.findViewById<ImageButton>(id)?.apply {
                setImageResource(icon)
                setColorFilter(color)
            }
        }
    }

    private fun refreshFavoriteIcon(mediaId: String?, mediaType: ir.hamrahang.tv.player.MediaType?) {
        favoriteJob?.cancel()
        if (mediaId.isNullOrBlank()) {
            setBookmarkFilled(false)
            return
        }
        val idLong = mediaId.toLongOrNull()
            ?: mediaId.filter { it.isDigit() }.toLongOrNull()
            ?: run {
                setBookmarkFilled(false)
                return
            }
        val type = when (mediaType) {
            ir.hamrahang.tv.player.MediaType.VIDEO -> ContentType.VIDEO
            else -> ContentType.SONG
        }
        favoriteJob = viewLifecycleOwner.lifecycleScope.launch {
            val fav = FavoriteManager.isFavorite(idLong, type)
            setBookmarkFilled(fav)
        }
    }

    private fun toggleFavorite() {
        val info = PlayerState.playbackInfo.value
        val mediaId = info.mediaId ?: return
        val idLong = mediaId.toLongOrNull()
            ?: mediaId.filter { it.isDigit() }.toLongOrNull()
            ?: return
        val type = FavoriteManager.contentTypeOf(
            info.mediaType ?: ir.hamrahang.tv.player.MediaType.AUDIO
        )
        viewLifecycleOwner.lifecycleScope.launch {
            val added = FavoriteManager.toggle(idLong, type)
            setBookmarkFilled(added)
        }
    }

    private fun setBookmarkFilled(filled: Boolean) {
        val icon = if (filled) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline
        bookmark.setImageResource(icon)
        bookmarkLand.setImageResource(icon)
    }

    private fun formatMs(ms: Long): String {
        if (ms <= 0L) return "0:00"
        val totalSec = ms / 1000
        val m = totalSec / 60
        val s = totalSec % 60
        return "%d:%02d".format(m, s)
    }

    private class QueueAdapter(
        private val onClick: (PlaybackItem) -> Unit
    ) : RecyclerView.Adapter<QueueAdapter.VH>() {

        private var items: List<PlaybackItem> = emptyList()
        private var currentIndex: Int = -1

        fun submit(list: List<PlaybackItem>, current: Int) {
            items = list
            currentIndex = current
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_now_playing_queue, parent, false)
            return VH(v)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.title.text = item.title
            holder.artist.text = item.artists.joinToString(" · ") { it.displayTitle() }
            Glide.with(holder.thumb)
                .load(item.artwork)
                .placeholder(R.drawable.bg_placeholder_song)
                .error(R.drawable.bg_placeholder_song)
                .centerCrop()
                .into(holder.thumb)
            holder.itemView.alpha = if (position == currentIndex) 1f else 0.75f
            holder.itemView.setOnClickListener { onClick(item) }
            // more: no-op for now
            holder.more.setOnClickListener { /* later */ }
        }

        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val thumb: ShapeableImageView = v.findViewById(R.id.queueThumb)
            val title: TextView = v.findViewById(R.id.queueTitle)
            val artist: TextView = v.findViewById(R.id.queueArtist)
            val more: ImageButton = v.findViewById(R.id.queueMore)
        }
    }
}
