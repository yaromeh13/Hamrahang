package ir.hamrahang.app.ui.artist

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.util.TypedValue
import androidx.core.graphics.ColorUtils
import androidx.core.os.ConfigurationCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import jp.wasabeef.glide.transformations.BlurTransformation
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.FragmentArtistBinding
import ir.hamrahang.app.ui.home.CardAdapter
import ir.hamrahang.app.ui.home.CardMetrics
import ir.hamrahang.app.ui.home.CardStyle
import ir.hamrahang.app.ui.home.HomeCard
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.app.ui.home.MediaListAdapter
import ir.hamrahang.app.ui.MoreSheetDialogFragment
import ir.hamrahang.app.ui.AudioAutoPlayPreferences
import ir.hamrahang.app.ui.VideoAutoPlayPreferences
import ir.hamrahang.app.ui.player.PlaybackStarter
import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.domain.album.Album
import ir.hamrahang.tv.domain.artist.Artist
import ir.hamrahang.tv.domain.song.Song
import ir.hamrahang.tv.domain.video.Video
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.util.displayTitle
import ir.hamrahang.tv.util.formatDisplayDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class ArtistFragment : Fragment(R.layout.fragment_artist) {

    private var _binding: FragmentArtistBinding? = null
    private val binding get() = _binding!!

    private var artist: Artist? = null
    private var songs: List<Song> = emptyList()
    private var followed = false
    private var followerCount = 0L
    private var surfaceColor = 0
    private var contentTop = 0
    private var isLandscape = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentArtistBinding.bind(view)
        isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        binding.backButton.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.headerArtistName.visibility = if (isLandscape) View.VISIBLE else View.INVISIBLE
        surfaceColor = com.google.android.material.color.MaterialColors.getColor(
            binding.root,
            com.google.android.material.R.attr.colorSurface
        )
        binding.artistHeader.setBackgroundColor(
            if (isLandscape) surfaceColor else ColorUtils.setAlphaComponent(surfaceColor, 0)
        )
        binding.heroOverlay.alpha = if (isLandscape) 1f else 0f
        contentTop = dp(350)
        if (!isLandscape) {
            binding.scroll.setOnScrollChangeListener(
                NestedScrollView.OnScrollChangeListener { _, _, _, _, _ -> updateScrollEffects() }
            )
        }
        // The activity handles rotation itself, so resize the hero when the page size changes.
        binding.root.addOnLayoutChangeListener { root, left, top, right, bottom,
                                                 oldLeft, oldTop, oldRight, oldBottom ->
            if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) {
                root.post { applyHeroSize() }
            }
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val top = insets.getInsets(
                WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()
            ).top
            val params = binding.artistHeader.layoutParams as android.widget.FrameLayout.LayoutParams
            // Extend the animated header behind the status bar/device status icons.
            // Keep the Back button and title in the content area below those icons.
            params.topMargin = 0
            params.height = top + dp(56)
            binding.artistHeader.layoutParams = params
            binding.artistHeader.setPaddingRelative(dp(8), top, dp(8), 0)
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)

        binding.playAll.setOnClickListener { playArtistSongs() }
        binding.follow.setOnClickListener { toggleFollow() }
        binding.moreButton.setOnClickListener { showArtistMore() }
        listenForFollowChanges()

        loadArtist()
    }

    /** Portrait keeps the scrolling hero; landscape uses a fixed two-column layout. */
    private fun applyHeroSize() {
        if (isLandscape) return
        val page = _binding ?: return
        val height = page.root.height
        if (height == 0) return

        contentTop = (height * 0.4f).toInt().coerceIn(dp(100), dp(350))
        val heroHeight = minOf(contentTop + dp(170), height)
        val fadeTop = contentTop - dp(40)

        page.heroImage.updateLayoutParams { this.height = heroHeight }
        page.heroFade.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            topMargin = fadeTop
            this.height = heroHeight - fadeTop
        }
        page.artistContent.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            topMargin = contentTop
        }
        page.scroll.post { updateScrollEffects() }
    }

    private fun updateScrollEffects() {
        if (isLandscape) return
        val page = _binding ?: return
        if (page.scroll.visibility != View.VISIBLE) return

        // Fade a surface-colored filter over the fixed hero. The hero layers stay
        // opaque, so the image edge never shows through while fading.
        page.heroOverlay.alpha =
            (page.scroll.scrollY.toFloat() / contentTop.coerceAtLeast(1)).coerceIn(0f, 1f)

        val nameLocation = IntArray(2)
        val headerLocation = IntArray(2)
        page.artistName.getLocationOnScreen(nameLocation)
        page.artistHeader.getLocationOnScreen(headerLocation)

        val headerBottom = headerLocation[1] + page.artistHeader.height
        // Never longer than the resting gap, so the header stays clear before scrolling.
        val restingGap = contentTop + dp(28) - page.artistHeader.height
        val fadeDistance = minOf(dp(110), restingGap).coerceAtLeast(1)
        val progress = (
            (headerBottom + fadeDistance - nameLocation[1]).toFloat() / fadeDistance
        ).coerceIn(0f, 1f)

        // The header surface and compact title fade in continuously with the sheet.
        page.artistHeader.setBackgroundColor(
            ColorUtils.setAlphaComponent(surfaceColor, (progress * 255).toInt())
        )
        page.headerArtistName.visibility = if (progress > 0f) View.VISIBLE else View.INVISIBLE
        page.headerArtistName.alpha = progress
    }

    private fun loadArtist() {
        val id = requireArguments().getString(ARG_ARTIST_ID).orEmpty()
        if (id.isBlank()) {
            showError()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            binding.loading.visibility = View.VISIBLE
            binding.scroll.visibility = View.INVISIBLE
            binding.error.visibility = View.GONE

            try {
                val details = ArtistRepository().getArtist(id)
                val loadedSongs = SongRepository().getByIds(details.songIds)
                val albums = AlbumRepository().getByIds(details.albumIds)
                val musicVideos = MusicVideoRepository().getByIds(details.musicVideoIds)

                artist = details
                songs = loadedSongs

                bindArtist(details, loadedSongs, albums, musicVideos)
                binding.loading.visibility = View.GONE
                binding.scroll.visibility = View.VISIBLE

                val mediaId = details.id.toLongOrNull()
                if (mediaId != null) {
                    followed = FavoriteManager.isFavorite(mediaId, ContentType.ARTIST)
                    updateFollowButton()
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                android.util.Log.e("ArtistFragment", "Failed to load artist id=$id", error)
                showError(error.localizedMessage)
            }
        }
    }

    private fun bindArtist(
        details: Artist,
        allSongs: List<Song>,
        albums: List<Album>,
        musicVideos: List<Video>
    ) {
        val name = details.displayTitle()
        followerCount = details.meta?.flw ?: 0L

        binding.artistName.text = name
        binding.headerArtistName.text = name
        updateStats(details, allSongs.size)
        val heroRequest = Glide.with(binding.heroImage)
            .load(details.heroBackground ?: details.thumb)
            .placeholder(ir.hamrahang.core.R.drawable.bg_placeholder_artist)
            .error(ir.hamrahang.core.R.drawable.bg_placeholder_artist)
            .centerCrop()
        if (isLandscape) {
            heroRequest.transform(CenterCrop(), BlurTransformation(24, 3)).into(binding.heroImage)
            binding.root.findViewById<ImageView>(R.id.artistThumb)?.let { artistThumb ->
                Glide.with(artistThumb)
                    .load(details.thumb)
                    .placeholder(ir.hamrahang.core.R.drawable.bg_placeholder_artist)
                    .error(ir.hamrahang.core.R.drawable.bg_placeholder_artist)
                    .transform(CenterCrop(), CircleCrop())
                    .into(artistThumb)
            }
        } else {
            heroRequest.into(binding.heroImage)
        }

        val topSongs = allSongs
            .sortedWith(
                compareByDescending<Song> { it.meta?.ncp ?: 0L }
                    .thenByDescending { it.meta?.rls.orEmpty() }
            )
            .take(7)

        val topSection = HomeSection(
            id = "artist_top_${details.id}",
            title = getString(R.string.artist_top_songs),
            source = PlaybackSource.ARTIST,
            style = CardStyle.SQUARE,
            cards = topSongs.map { it.toArtistCard(showPlayCount = true) }
        )
        binding.topSongsSection.visibility = if (topSongs.isEmpty()) View.GONE else View.VISIBLE
        binding.topSongs.layoutManager = LinearLayoutManager(requireContext())
        binding.topSongs.adapter = MediaListAdapter(
            section = topSection,
            onClick = { section, index ->
                openArtistCard(section, index)
            },
            onMore = { section, index -> showSongMore(section, index) }
        )
        binding.topSongsMore.setOnClickListener { openAllSongs(details.id) }

        val latestSection = HomeSection(
            id = "artist_latest_${details.id}",
            title = getString(R.string.artist_latest_songs),
            source = PlaybackSource.ARTIST,
            style = CardStyle.SQUARE,
            cards = allSongs.map { it.toArtistCard() }
        )
        binding.latestSection.visibility = if (allSongs.isEmpty()) View.GONE else View.VISIBLE
        bindHorizontal(binding.latestSongs, latestSection) { section, index ->
            openArtistCard(section, index)
        }
        binding.latestMore.setOnClickListener { openAllSongs(details.id) }

        val videoSection = HomeSection(
            id = "artist_musicvideos_${details.id}",
            title = getString(R.string.artist_music_videos),
            source = PlaybackSource.ARTIST,
            style = CardStyle.WIDE,
            cards = musicVideos.map { video ->
                HomeCard(
                    id = video.id,
                    title = video.displayTitle(),
                    subtitle = video.artists.joinToString(" · ") { it.displayTitle() },
                    image = video.thumb,
                    contentType = ContentType.MUSICVIDEO,
                    artists = video.artists,
                    playCount = video.meta?.ncp
                )
            }
        )
        binding.musicVideosSection.visibility =
            if (musicVideos.isEmpty()) View.GONE else View.VISIBLE
        bindHorizontal(binding.musicVideos, videoSection) { section, index ->
            openArtistCard(section, index)
        }

        val albumSection = HomeSection(
            id = "artist_albums_${details.id}",
            title = getString(R.string.artist_albums),
            source = PlaybackSource.ARTIST,
            style = CardStyle.SQUARE,
            cards = albums.map { album ->
                HomeCard(
                    id = album.id,
                    title = album.displayTitle(),
                    subtitle = name,
                    image = album.thumb,
                    contentType = null
                )
            }
        )
        binding.albumsSection.visibility = if (albums.isEmpty()) View.GONE else View.VISIBLE
        bindHorizontal(binding.albums, albumSection) { clicked, index ->
            clicked.cards.getOrNull(index)?.let { card ->
                (activity as? MainActivity)?.openAlbum(card.id)
            }
        }

        val description = details.meta?.des.orEmpty().trim()
        val bornRaw = details.meta?.bd?.trim().orEmpty()
        val born = formatDisplayDate(bornRaw, currentLocale())
        val country = details.meta?.nat?.trim()?.takeIf { it.isNotEmpty() }
            ?: details.meta?.cc?.trim().orEmpty()

        binding.aboutBorn.text = born
        binding.aboutBornRow.visibility = if (bornRaw.isNotEmpty()) View.VISIBLE else View.GONE

        binding.aboutCountry.text = country
        binding.aboutCountryRow.visibility = if (country.isNotEmpty()) View.VISIBLE else View.GONE

        binding.aboutExtraRows.removeAllViews()
        val alternateNames = details.names.values.map { it.trim() }.filter { it.isNotEmpty() }
            .distinct().joinToString(" · ")
        bindAboutField(
            binding.aboutExtraRows,
            R.string.artist_also_known_as,
            alternateNames
        )

        binding.aboutDescription.text = description
        binding.aboutDescriptionRow.visibility =
            if (description.isNotEmpty()) View.VISIBLE else View.GONE

        binding.aboutSocialRows.removeAllViews()
        val instagram = details.meta?.ins?.trim().orEmpty()
        val telegram = details.meta?.tlg?.trim().orEmpty()
        val youtubeMusic = details.meta?.ytm?.trim().orEmpty()
        bindAboutField(
            binding.aboutSocialRows,
            R.string.artist_instagram,
            instagram.removePrefix("@").takeIf { instagram.isNotEmpty() },
            socialProfileUrl("https://www.instagram.com/", instagram)
        )
        bindAboutField(
            binding.aboutSocialRows,
            R.string.artist_telegram,
            telegram.removePrefix("@").takeIf { telegram.isNotEmpty() },
            socialProfileUrl("https://t.me/", telegram)
        )
        bindAboutField(
            binding.aboutSocialRows,
            R.string.artist_youtube_music,
            youtubeMusic.takeIf { it.isNotEmpty() },
            youtubeMusic.takeIf { it.startsWith("https://", true) || it.startsWith("http://", true) }
        )

        binding.aboutSection.visibility =
            if (description.isNotEmpty() || country.isNotEmpty() || bornRaw.isNotEmpty() ||
                binding.aboutExtraRows.childCount > 0 || binding.aboutSocialRows.childCount > 0
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }

        binding.topSongsTitle.text = getString(R.string.artist_top_songs)
        binding.latestTitle.text = getString(R.string.artist_latest_songs)
        binding.musicVideosTitle.text = getString(R.string.artist_music_videos)
        binding.albumsTitle.text = getString(R.string.artist_albums)
        binding.aboutTitle.text = getString(R.string.artist_about)
    }

    private fun formatCount(raw: String?): String? {
        val count = raw?.toLongOrNull() ?: return raw?.takeIf { it.isNotBlank() }
        return NumberFormat.getIntegerInstance(currentLocale()).format(count)
    }

    private fun bindAboutField(
        container: LinearLayout,
        labelRes: Int,
        rawValue: String?,
        url: String? = null
    ) {
        val value = rawValue?.trim()?.takeIf { it.isNotEmpty() } ?: return
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val topMarginPx = dp(22)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = topMarginPx }
        }
        val label = TextView(requireContext()).apply {
            setText(labelRes)
            setTextColor(Color.parseColor("#88878D"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        }
        val content = TextView(requireContext()).apply {
            text = value
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            setPadding(0, dp(3), 0, 0)
            if (!url.isNullOrBlank()) {
                isClickable = true
                isFocusable = true
                setOnClickListener { openExternalLink(url) }
            }
        }
        row.addView(label)
        row.addView(content)
        container.addView(row)
    }

    private fun socialProfileUrl(base: String, rawValue: String): String? {
        val value = rawValue.trim().removePrefix("@").trim('/')
        if (value.isBlank()) return null
        return if (value.startsWith("https://", true) || value.startsWith("http://", true)) {
            value
        } else {
            base + value
        }
    }

    private fun openExternalLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (error: Exception) {
            android.util.Log.w("ArtistFragment", "No app can open link: $url", error)
        }
    }

    private fun bindHorizontal(
        recycler: androidx.recyclerview.widget.RecyclerView,
        section: HomeSection,
        onClick: (HomeSection, Int) -> Unit
    ) {
        recycler.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )
        val available = resources.displayMetrics.widthPixels - dp(28)
        val cardWidth = if (isLandscape) {
            val visibleCards = CardMetrics.visibleCards(resources.configuration, section.style)
            (available / visibleCards).toInt()
        } else {
            val divisor = if (section.style == CardStyle.WIDE) 1.65f else 2.3f
            (available / divisor).toInt()
        }.coerceAtLeast(dp(120))
        recycler.adapter = CardAdapter(section, cardWidth, onClick)
    }

    private fun Song.toArtistCard(showPlayCount: Boolean = false): HomeCard {
        val artistsText = artists.joinToString(" · ") { it.displayTitle() }
        val playCount = meta?.ncp
        val playText = if (showPlayCount && playCount != null) {
            NumberFormat.getIntegerInstance().format(playCount) + " plays"
        } else ""
        val subtitle = listOf(artistsText, playText).filter { it.isNotBlank() }.joinToString(" · ")
        return HomeCard(
            id = id,
            title = displayTitle(),
            subtitle = subtitle,
            image = thumb,
            contentType = ContentType.SONG,
            artists = artists,
            playCount = playCount
        )
    }

    /**
     * Artist-page cards follow the same mobile auto-play preferences as Home.
     * Disabled auto-play opens the matching detail screen; explicit Play there
     * remains available and is not blocked by this preference.
     */
    private fun openArtistCard(section: HomeSection, index: Int) {
        val card = section.cards.getOrNull(index) ?: return
        val type = card.contentType ?: return
        val context = requireContext()
        when {
            type == ContentType.SONG || type == ContentType.PODCAST -> {
                if (!AudioAutoPlayPreferences.isEnabled(context)) {
                    (activity as? MainActivity)?.openAudioDetail(card.id, type, section, index)
                } else {
                    PlaybackStarter.open(context, section, index)
                }
            }
            type == ContentType.VIDEO || type == ContentType.MUSICVIDEO -> {
                if (!VideoAutoPlayPreferences.isEnabled(context)) {
                    (activity as? MainActivity)?.openVideoDetail(
                        card.id, card.title, card.subtitle, card.image, type
                    )
                } else {
                    PlaybackStarter.open(context, section, index)
                }
            }
            else -> PlaybackStarter.open(context, section, index)
        }
    }

    private fun showSongMore(section: HomeSection, index: Int) {
        val card = section.cards.getOrNull(index) ?: return
        val type = card.contentType ?: return
        MoreSheetDialogFragment.show(
            parentFragmentManager,
            PlaybackItem(
                id = card.id,
                title = card.title,
                artwork = card.image,
                artists = card.artists,
                contentType = type,
                playCount = card.playCount
            ),
            section,
            index
        )
    }

    private fun showArtistMore() {
        val details = artist ?: return
        MoreSheetDialogFragment.show(
            parentFragmentManager,
            PlaybackItem(
                id = details.id,
                title = details.displayTitle(),
                artwork = details.thumb,
                artists = emptyList(),
                contentType = ContentType.ARTIST
            )
        )
    }

    /** Keeps the Follow button in sync when the artist is followed from the More sheet. */
    private fun listenForFollowChanges() {
        val id = requireArguments().getString(ARG_ARTIST_ID).orEmpty()
        parentFragmentManager.setFragmentResultListener(
            MoreSheetDialogFragment.followResultKey(id),
            viewLifecycleOwner
        ) { _, result ->
            val nowFollowed = result.getBoolean(MoreSheetDialogFragment.RESULT_FOLLOWED)
            if (nowFollowed != followed) {
                followed = nowFollowed
                followerCount = (followerCount + if (nowFollowed) 1L else -1L).coerceAtLeast(0L)
                updateFollowButton()
                artist?.let { updateStats(it, songs.size) }
            }
        }
    }

    private fun openAllSongs(id: String) {
        (activity as? MainActivity)?.openArtistSongs(id)
    }

    private fun playArtistSongs() {
        val details = artist ?: return
        val items = songs.map { song ->
            PlaybackItem(
                id = song.id,
                title = song.displayTitle(),
                artwork = song.thumb,
                artists = song.artists,
                contentType = ContentType.SONG,
                playCount = song.meta?.ncp
            )
        }
        if (items.isEmpty()) {
            Toast.makeText(requireContext(), R.string.artist_no_songs, Toast.LENGTH_SHORT).show()
            return
        }
        PlaybackManager.start(
            PlaybackSession(
                id = details.id,
                title = details.displayTitle(),
                source = PlaybackSource.ARTIST,
                items = items,
                currentIndex = 0,
                mediaType = MediaType.AUDIO
            )
        )
    }

    private fun toggleFollow() {
        val id = artist?.id?.toLongOrNull() ?: return
        val wasFollowed = followed

        // Update the button immediately; reconcile with the database result below.
        followed = !wasFollowed
        updateFollowButton()
        binding.follow.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val nowFollowed = FavoriteManager.toggle(id, ContentType.ARTIST)
                followed = nowFollowed
                if (nowFollowed != wasFollowed) {
                    followerCount = (
                        followerCount + if (nowFollowed) 1L else -1L
                    ).coerceAtLeast(0L)
                }
                updateFollowButton()
                artist?.let { updateStats(it, songs.size) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                followed = wasFollowed
                _binding?.let { updateFollowButton() }
                android.util.Log.e("ArtistFragment", "Failed to toggle artist follow", error)
            } finally {
                _binding?.follow?.isEnabled = true
            }
        }
    }

    private fun updateFollowButton() {
        binding.follow.text = getString(
            if (followed) R.string.artist_following else R.string.artist_follow
        )
        binding.follow.setIconResource(
            if (followed) R.drawable.ic_favorite_filled else R.drawable.ic_favorite
        )
    }

    private fun updateStats(details: Artist, songCount: Int) {
        val stats = binding.artistStats
        stats.removeAllViews()

        fun addStat(iconRes: Int, count: Long, label: String) {
            if (count <= 0L) return

            val item = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                contentDescription = "$label: ${NumberFormat.getIntegerInstance(currentLocale()).format(count)}"
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = 0 }
            }
            val icon = android.widget.ImageView(requireContext()).apply {
                setImageResource(iconRes)
                setColorFilter(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(dp(17), dp(17)).apply {
                    marginStart = dp(6)
                }
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            val value = TextView(requireContext()).apply {
                text = NumberFormat.getIntegerInstance(currentLocale()).format(count)
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                alpha = 0.78f
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            item.addView(value)
            item.addView(icon)
            stats.addView(item)
        }

        if (followerCount > 0L) {
            val followers = TextView(requireContext()).apply {
                text = "${NumberFormat.getIntegerInstance(currentLocale()).format(followerCount)} ${getString(R.string.artist_followers_label)}"
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                alpha = 0.78f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = 0 }
            }
            stats.addView(followers)
        }
        addStat(
            ir.hamrahang.core.R.drawable.ic_song,
            details.meta?.ncs?.toLongOrNull() ?: songCount.toLong(),
            getString(R.string.artist_songs_label)
        )
        addStat(ir.hamrahang.core.R.drawable.ic_album, details.meta?.nca?.toLongOrNull() ?: 0L, getString(R.string.artist_album_count))
        addStat(ir.hamrahang.core.R.drawable.ic_music_video, details.meta?.ncm?.toLongOrNull() ?: 0L, getString(R.string.artist_music_video_count))
        addStat(ir.hamrahang.core.R.drawable.ic_podcast, details.meta?.ncp?.toLongOrNull() ?: 0L, getString(R.string.artist_podcast_count))
        addStat(ir.hamrahang.core.R.drawable.ic_video, details.meta?.ncv?.toLongOrNull() ?: 0L, getString(R.string.artist_video_count))

        for (index in 1 until stats.childCount) {
            val separator = TextView(requireContext()).apply {
                text = "·"
                setTextColor(Color.WHITE)
                alpha = 0.55f
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginStart = dp(5)
                    marginEnd = dp(5)
                }
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            stats.addView(separator, index * 2 - 1)
        }

        binding.artistStatsScroll.visibility =
            if (stats.childCount > 0) View.VISIBLE else View.GONE
    }

    private fun showError(message: String? = null) {
        _binding?.let {
            it.loading.visibility = View.GONE
            it.scroll.visibility = View.GONE
            it.error.text = message?.takeIf { text -> text.isNotBlank() }
                ?: getString(R.string.home_empty)
            it.error.visibility = View.VISIBLE
        }
    }

    /**
     * MainActivity consumes orientation changes through manifest configChanges,
     * so Fragment.onConfigurationChanged is not dispatched. The host calls this
     * method to re-inflate layout/ or layout-land immediately.
     */
    fun onHostConfigurationChanged(newConfig: Configuration) {
        val landscape = newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (landscape == isLandscape || !isAdded || isHidden) return

        isLandscape = landscape

        // Recreate only this visible screen so ViewBinding is inflated from the
        // new layout-land/layout resource immediately. Keep the Fragment instance
        // and its arguments/back-stack entry intact.
        parentFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .detach(this)
            .attach(this)
            .commitNow()
    }

    private fun currentLocale(): Locale =
        ConfigurationCompat.getLocales(resources.configuration)[0] ?: Locale.getDefault()

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_ARTIST_ID = "artist_id"

        fun newInstance(id: String) = ArtistFragment().apply {
            arguments = Bundle().apply { putString(ARG_ARTIST_ID, id) }
        }
    }
}
