package ir.hamrahang.app.ui.search

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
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
import ir.hamrahang.tv.data.local.SearchHistoryStore
import ir.hamrahang.tv.data.search.SearchRepository
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.video.VideoDto
import ir.hamrahang.tv.data.song.SongDto
import ir.hamrahang.tv.data.album.AlbumDto
import ir.hamrahang.tv.data.artist.ArtistDto
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.util.ImageResolver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Mobile search for songs, podcasts, artists, albums, music videos, and videos. */
open class SearchFragment : Fragment(R.layout.fragment_search) {

    private var searchJob: Job? = null
    private var searchInput: EditText? = null
    private var status: TextView? = null
    private var results: RecyclerView? = null
    private var adapter: SearchResultsAdapter? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        searchInput = view.findViewById(R.id.searchInput)
        status = view.findViewById(R.id.searchStatus)
        results = view.findViewById(R.id.searchResults)
        adapter = SearchResultsAdapter { row -> openResult(row) }

        results?.layoutManager = LinearLayoutManager(requireContext())
        results?.adapter = adapter
        results?.setHasFixedSize(false)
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
                    adapter?.submit(emptyList())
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
            adapter?.submit(rows)
            if (rows.any { it.card != null }) {
                status?.visibility = View.GONE
                results?.visibility = View.VISIBLE
            } else {
                showMessage(getString(R.string.library_empty))
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            android.util.Log.w("SearchFragment", "Search failed", error)
            adapter?.submit(emptyList())
            showMessage(getString(R.string.home_empty))
        }
    }

    private fun showMessage(message: String) {
        status?.text = message
        status?.visibility = View.VISIBLE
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
        results = null
        adapter = null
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
        rows += SearchRow(header = title)
        forEachIndexed { index, card -> rows += SearchRow(card = card, section = section, index = index) }
    }
}

private data class SearchRow(
    val header: String? = null,
    val card: HomeCard? = null,
    val section: HomeSection? = null,
    val index: Int = 0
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
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding((8 * resources.displayMetrics.density).toInt(), (18 * resources.displayMetrics.density).toInt(), 8, (8 * resources.displayMetrics.density).toInt())
            }
            HeaderHolder(title)
        } else {
            ItemHolder(inflater.inflate(R.layout.item_song_list, parent, false))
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
