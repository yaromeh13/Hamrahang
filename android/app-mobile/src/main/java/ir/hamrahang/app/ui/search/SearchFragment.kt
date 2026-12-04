package ir.hamrahang.app.ui.search

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.R
import ir.hamrahang.app.ui.AudioAutoPlayPreferences
import ir.hamrahang.app.ui.VideoAutoPlayPreferences
import ir.hamrahang.app.ui.home.CardStyle
import ir.hamrahang.app.ui.home.HomeCard
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.app.ui.player.PlaybackStarter
import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.artist.ArtistDto
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.SearchHistoryStore
import ir.hamrahang.tv.data.search.SearchRepository
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.video.VideoDto
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.util.ImageResolver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Mobile search with category filters matching the TV search flow. */
open class SearchFragment : Fragment(R.layout.fragment_search) {

    private var searchJob: Job? = null
    private var searchInput: EditText? = null
    private var status: TextView? = null
    private var tabsScroll: HorizontalScrollView? = null
    private var results: RecyclerView? = null
    private var adapter: SearchResultsAdapter? = null
    private var allRows: List<SearchRow> = emptyList()
    /** Null represents the All tab. */
    private var selectedType: ContentType? = null
    private var tabs: List<Pair<TextView, ContentType?>> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        searchInput = view.findViewById(R.id.searchInput)
        status = view.findViewById(R.id.searchStatus)
        tabsScroll = view.findViewById(R.id.searchTabs)
        results = view.findViewById(R.id.searchResults)
        adapter = SearchResultsAdapter { row -> openResult(row) }
        results?.layoutManager = LinearLayoutManager(requireContext())
        results?.adapter = adapter
        results?.setHasFixedSize(false)
        bindTabs(view)
        showMessage(getString(R.string.library_empty))

        searchInput?.setOnEditorActionListener { input, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                val query = input.text?.toString().orEmpty().trim()
                if (query.isNotEmpty()) {
                    SearchHistoryStore.add(requireContext(), query)
                    input.clearFocus()
                    (requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                        ?.hideSoftInputFromWindow(input.windowToken, 0)
                    searchJob?.cancel()
                    searchJob = viewLifecycleOwner.lifecycleScope.launch { search(query) }
                }
                true
            } else {
                false
            }
        }

        searchInput?.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(editable: android.text.Editable?) {
                val query = editable?.toString()?.trim().orEmpty()
                searchJob?.cancel()
                if (query.isEmpty()) {
                    allRows = emptyList()
                    adapter?.submit(emptyList())
                    selectedType = null
                    updateTabSelection()
                    showMessage(getString(R.string.library_empty))
                    return
                }
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(350)
                    search(query)
                }
            }
        })
    }

    private fun bindTabs(view: View) {
        val all = view.findViewById<TextView>(R.id.tabResult)
        val tracks = view.findViewById<TextView>(R.id.tabTracks)
        val artists = view.findViewById<TextView>(R.id.tabArtists)
        val musicVideos = view.findViewById<TextView>(R.id.tabMusicVideos)
        val podcasts = view.findViewById<TextView>(R.id.tabPodcasts)
        val videos = view.findViewById<TextView>(R.id.tabVideos)
        val albums = view.findViewById<TextView>(R.id.tabAlbums)
        tabs = listOf(
            all to null,
            tracks to ContentType.SONG,
            artists to ContentType.ARTIST,
            musicVideos to ContentType.MUSICVIDEO,
            podcasts to ContentType.PODCAST,
            videos to ContentType.VIDEO,
            albums to ContentType.ALBUM
        )
        tabs.forEach { (tab, type) ->
            tab.setOnClickListener {
                selectedType = type
                updateTabSelection()
                applySelectedFilter()
            }
        }
        updateTabSelection()
    }

    private suspend fun search(query: String) {
        if (!isAdded) return
        showMessage(getString(R.string.nav_search) + "…")
        try {
            val response = SearchRepository().search(query)
            if (!isAdded) return
            val rows = buildList {
                val data = response.search
                data.artists.orEmpty().mapNotNull { it.toCard() }
                    .addSection(this, getString(R.string.section_artists), ContentType.ARTIST, CardStyle.CIRCLE)
                data.songs.orEmpty().mapNotNull { it.toCard(ContentType.SONG) }
                    .addSection(this, getString(R.string.library_songs), ContentType.SONG, CardStyle.SQUARE)
                data.podcasts.orEmpty().mapNotNull { it.toCard(ContentType.PODCAST) }
                    .addSection(this, getString(R.string.library_podcasts), ContentType.PODCAST, CardStyle.SQUARE)
                data.albums.orEmpty().mapNotNull { it.toCard() }
                    .addSection(this, getString(R.string.library_albums), ContentType.ALBUM, CardStyle.SQUARE)
                data.musicvideos.orEmpty().mapNotNull { it.toCard(ContentType.MUSICVIDEO) }
                    .addSection(this, getString(R.string.section_musicvideos), ContentType.MUSICVIDEO, CardStyle.WIDE)
                data.videos.orEmpty().mapNotNull { it.toCard(ContentType.VIDEO) }
                    .addSection(this, getString(R.string.section_videos), ContentType.VIDEO, CardStyle.WIDE)
            }
            allRows = rows
            updateTabVisibility(rows)
            if (rows.any { it.card != null }) {
                applySelectedFilter()
            } else {
                adapter?.submit(emptyList())
                showMessage(getString(R.string.library_empty))
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            android.util.Log.w("SearchFragment", "Search failed", error)
            allRows = emptyList()
            adapter?.submit(emptyList())
            updateTabVisibility(emptyList())
            showMessage(getString(R.string.home_empty))
        }
    }

    private fun updateTabVisibility(rows: List<SearchRow>) {
        var selectedStillAvailable = selectedType == null
        tabs.forEach { (tab, type) ->
            val available = type == null || rows.any { it.card != null && it.type == type }
            tab.visibility = if (available) View.VISIBLE else View.GONE
            if (type == selectedType && available) selectedStillAvailable = true
        }
        if (!selectedStillAvailable) selectedType = null
        tabsScroll?.visibility = if (rows.any { it.card != null }) View.VISIBLE else View.GONE
        updateTabSelection()
    }

    private fun updateTabSelection() {
        tabs.forEach { (tab, type) ->
            val selected = type == selectedType
            tab.isSelected = selected
            tab.setTextColor(if (selected) Color.WHITE else 0xFFBDBDBD.toInt())
            tab.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18).toFloat()
                setColor(if (selected) 0xFF5945B8.toInt() else Color.TRANSPARENT)
            }
        }
    }

    private fun applySelectedFilter() {
        val filtered = if (selectedType == null) allRows else allRows.filter { it.type == selectedType }
        adapter?.submit(filtered)
        val hasItems = filtered.any { it.card != null }
        if (hasItems) {
            status?.visibility = View.GONE
            tabsScroll?.visibility = View.VISIBLE
            results?.visibility = View.VISIBLE
        } else if (allRows.isNotEmpty()) {
            showMessage(getString(R.string.library_empty))
        }
    }

    private fun showMessage(message: String) {
        status?.text = message
        status?.visibility = View.VISIBLE
        tabsScroll?.visibility = View.GONE
        results?.visibility = View.GONE
    }

    private fun openResult(row: SearchRow) {
        val card = row.card ?: return
        val section = row.section ?: return
        val host = activity as? MainActivity ?: return
        when (card.contentType) {
            ContentType.ARTIST -> host.openArtist(card.id)
            ContentType.ALBUM -> host.openAlbum(card.id)
            ContentType.SONG, ContentType.PODCAST -> {
                if (!AudioAutoPlayPreferences.isEnabled(requireContext())) {
                    host.openAudioDetail(card.id, card.contentType, section, row.index)
                } else {
                    PlaybackStarter.open(requireContext(), section, row.index, launchVideoActivity = false)
                }
            }
            ContentType.VIDEO, ContentType.MUSICVIDEO -> {
                if (!VideoAutoPlayPreferences.isEnabled(requireContext())) {
                    host.openVideoDetail(card.id, card.title, card.subtitle, card.image, card.contentType)
                } else {
                    PlaybackStarter.open(requireContext(), section, row.index)
                }
            }
            else -> Unit
        }
    }

    override fun onDestroyView() {
        searchJob?.cancel()
        searchJob = null
        searchInput = null
        status = null
        tabsScroll = null
        results = null
        adapter = null
        tabs = emptyList()
        allRows = emptyList()
        super.onDestroyView()
    }

    private fun SongDto.toCard(type: ContentType): HomeCard? {
        val id = id?.takeIf(String::isNotBlank) ?: return null
        val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
        val artistsText = artists.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) ?: it.names?.values?.firstOrNull() }
            .joinToString(" · ")
        val image = if (type == ContentType.PODCAST) ImageResolver.podcast(meta) else ImageResolver.song(meta)
        return HomeCard(id, title.ifBlank { id }, artistsText, image, type, playCount = meta?.ncp)
    }

    private fun ArtistDto.toCard(): HomeCard? {
        val id = id.takeIf(String::isNotBlank) ?: return null
        val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
        return HomeCard(id, title.ifBlank { id }, "", ImageResolver.artist(meta), ContentType.ARTIST)
    }

    private fun AlbumDto.toCard(): HomeCard? {
        val id = id.takeIf(String::isNotBlank) ?: return null
        val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
        val artistsText = artists.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) ?: it.names?.values?.firstOrNull() }
            .joinToString(" · ")
        return HomeCard(id, title.ifBlank { id }, artistsText, ImageResolver.album(meta), ContentType.ALBUM)
    }

    private fun VideoDto.toCard(type: ContentType): HomeCard? {
        val id = id?.takeIf(String::isNotBlank) ?: return null
        val title = name?.takeIf(String::isNotBlank) ?: names?.values?.firstOrNull().orEmpty()
        val artistsText = artists.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) ?: it.names?.values?.firstOrNull() }
            .joinToString(" · ")
        val image = if (type == ContentType.MUSICVIDEO) ImageResolver.musicVideo(meta) else ImageResolver.video(meta)
        return HomeCard(id, title.ifBlank { id }, artistsText, image, type, playCount = meta?.ncp)
    }

    private fun List<HomeCard>.addSection(
        rows: MutableList<SearchRow>,
        title: String,
        type: ContentType,
        style: CardStyle
    ) {
        if (isEmpty()) return
        val section = HomeSection(
            id = "mobile_search_${type.apiKey}",
            title = title,
            source = PlaybackSource.SEARCH,
            style = style,
            cards = this
        )
        rows += SearchRow(header = title, type = type)
        forEachIndexed { index, card -> rows += SearchRow(card = card, section = section, index = index, type = type) }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

private data class SearchRow(
    val header: String? = null,
    val card: HomeCard? = null,
    val section: HomeSection? = null,
    val index: Int = 0,
    val type: ContentType? = null
)

private class SearchResultsAdapter(
    private val onClick: (SearchRow) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val rows = mutableListOf<SearchRow>()

    fun submit(items: List<SearchRow>) {
        rows.clear()
        rows.addAll(items)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int = if (rows[position].card == null) TYPE_HEADER else TYPE_ITEM
    override fun getItemCount(): Int = rows.size

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = android.view.LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            val title = TextView(parent.context).apply {
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 17f
                setTypeface(typeface, Typeface.BOLD)
                val density = resources.displayMetrics.density
                setPadding((8 * density).toInt(), (18 * density).toInt(), 8, (8 * density).toInt())
            }
            HeaderHolder(title)
        } else {
            ItemHolder(inflater.inflate(R.layout.item_media_list, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val row = rows[position]
        if (holder is HeaderHolder) {
            holder.title.text = row.header.orEmpty()
        } else if (holder is ItemHolder) {
            val card = row.card ?: return
            holder.title.text = card.title
            holder.subtitle.text = card.subtitle
            holder.subtitle.visibility = if (card.subtitle.isBlank()) View.GONE else View.VISIBLE
            holder.more.visibility = View.GONE
            Glide.with(holder.artwork)
                .load(card.image)
                .placeholder(R.drawable.bg_artwork_placeholder)
                .error(R.drawable.bg_artwork_placeholder)
                .centerCrop()
                .into(holder.artwork)
            holder.itemView.setOnClickListener { onClick(row) }
        }
    }

    private class HeaderHolder(val title: TextView) : RecyclerView.ViewHolder(title)
    private class ItemHolder(view: View) : RecyclerView.ViewHolder(view) {
        val artwork: ImageView = view.findViewById(R.id.artwork)
        val title: TextView = view.findViewById(R.id.title)
        val subtitle: TextView = view.findViewById(R.id.subtitle)
        val more: ImageButton = view.findViewById(R.id.songMore)
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ITEM = 1
    }
}
