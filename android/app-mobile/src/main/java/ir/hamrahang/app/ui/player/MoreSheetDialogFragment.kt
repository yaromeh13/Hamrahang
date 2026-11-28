package ir.hamrahang.app.ui.player

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.MediaSource
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerState
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.util.displayTitle

/**
 * One shared More surface for list rows, queue entries and the now-playing screen.
 * The Material bottom sheet owns drag-to-dismiss and its enter/exit motion.
 */
class MoreSheetDialogFragment : BottomSheetDialogFragment() {

    private data class ItemData(
        val id: String,
        val title: String,
        val artwork: String?,
        val artists: List<String>,
        val type: String,
        val playCount: Long?,
        val albumName: String?,
        val release: String?
    )

    private var item: ItemData? = null
    private var content: LinearLayout? = null
    private var detailJob: Job? = null
    private var loadedSources: List<MediaSource>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        item = savedInstanceState?.getBundle(KEY_SAVED_ITEM)?.let(::readItem)
            ?: readItem(requireArguments())
    }

    override fun onDestroyView() {
        detailJob?.cancel()
        detailJob = null
        content = null
        super.onDestroyView()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        item?.let { outState.putBundle(KEY_SAVED_ITEM, bundleFor(it)) }
        super.onSaveInstanceState(outState)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return BottomSheetDialog(requireContext()).apply {
            setOnShowListener { dialog ->
                val sheet = (dialog as? BottomSheetDialog)
                    ?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                sheet?.setBackgroundResource(R.drawable.bg_more_sheet)
                sheet?.let {
                    it.layoutParams = it.layoutParams.apply {
                        height = (resources.displayMetrics.heightPixels * 0.86f).toInt()
                    }
                    it.requestLayout()
                    val behavior = BottomSheetBehavior.from(it)
                    behavior.isDraggable = true
                    behavior.isHideable = true
                    behavior.skipCollapsed = true
                    behavior.state = BottomSheetBehavior.STATE_EXPANDED
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_more_sheet, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        content = view.findViewById(R.id.moreSheetContent)
        render(view)
    }

    private fun render(root: View, fetchDetails: Boolean = true) {
        val data = item ?: return
        root.findViewById<TextView>(R.id.moreSheetTitle).text = data.title
        root.findViewById<TextView>(R.id.moreSheetSubtitle).text =
            data.artists.joinToString(" · ").ifBlank { data.type.replaceFirstChar { it.uppercase() } }

        Glide.with(root.findViewById<ImageView>(R.id.moreSheetArtwork))
            .load(data.artwork)
            .placeholder(R.drawable.bg_placeholder_song)
            .error(R.drawable.bg_placeholder_song)
            .centerCrop()
            .into(root.findViewById(R.id.moreSheetArtwork))

        val body = content ?: return
        body.removeAllViews()

        if (data.artists.isNotEmpty()) {
            addSectionTitle(body, getString(R.string.more_artists))
            data.artists.forEach { artist ->
                addInfoRow(body, artist, null)
            }
        }

        val info = PlayerState.playbackInfo.value
        val currentMediaId = PlayerManager.getCurrentMedia()?.id
        val isCurrent = data.id == info.mediaId || data.id == currentMediaId
        data.albumName?.let { addInfoRow(body, getString(R.string.more_album, it), null) }
        data.release?.let { addInfoRow(body, getString(R.string.more_release, it), null) }
        data.playCount?.let { addInfoRow(body, getString(R.string.more_play_count, it), null) }
        val sources = if (isCurrent) PlayerManager.getCurrentMedia()?.sources.orEmpty() else loadedSources.orEmpty()
        addSectionTitle(body, getString(R.string.more_sources))
        if (sources.isEmpty()) {
            addInfoRow(
                body,
                getString(if (isCurrent) R.string.more_no_sources else R.string.more_play_to_view_sources),
                null
            )
        } else {
            sources.forEachIndexed { index, source ->
                val selected = source.url == info.selectedSource?.url
                val label = buildString {
                    append(source.bit?.takeIf { it.isNotBlank() } ?: source.type?.takeIf { it.isNotBlank() }
                        ?: getString(R.string.more_source_number, index + 1))
                    source.owner?.name?.takeIf { it.isNotBlank() }?.let {
                        append(" · ").append(it)
                    }
                    if (selected) append("  ✓")
                }
                addInfoRow(body, label, if (isCurrent) {
                    { PlayerManager.switchToSource(source); dismiss() }
                } else null)
            }
        }

        val contentView = root.findViewById<View>(R.id.moreSheetCard)
        contentView.alpha = 0f
        contentView.translationY = 18f * resources.displayMetrics.density
        contentView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(220L)
            .start()

        if (fetchDetails && !isCurrent && loadedSources == null) loadTrackDetails(data, root)
    }

    private data class LoadedDetails(
        val artists: List<String>,
        val sources: List<MediaSource>,
        val playCount: Long?,
        val release: String?
    )

    private fun loadTrackDetails(data: ItemData, root: View) {
        detailJob?.cancel()
        detailJob = viewLifecycleOwner.lifecycleScope.launch {
            val details = try {
                when (data.type) {
                    "song" -> SongRepository().getSong(data.id).let {
                        LoadedDetails(
                            it.artists.map { artist -> artist.displayTitle() },
                            it.sources,
                            it.meta?.ncp,
                            it.meta?.rls
                        )
                    }
                    "podcast" -> PodcastRepository().getPodcast(data.id).let {
                        LoadedDetails(
                            it.artists.map { artist -> artist.displayTitle() },
                            it.sources,
                            it.meta?.ncp,
                            it.meta?.rls
                        )
                    }
                    "musicvideo" -> MusicVideoRepository().getMusicVideo(data.id).let {
                        LoadedDetails(
                            it.artists.map { artist -> artist.displayTitle() },
                            it.sources,
                            it.meta?.ncp,
                            it.meta?.rls
                        )
                    }
                    "video" -> VideoRepository().getVideo(data.id).let {
                        LoadedDetails(
                            it.artists.map { artist -> artist.displayTitle() },
                            it.sources,
                            it.meta?.ncp,
                            it.meta?.rls
                        )
                    }
                    else -> null
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            } ?: return@launch

            if (item?.id != data.id || !isAdded || view == null) return@launch
            loadedSources = details.sources
            item = data.copy(
                artists = details.artists.ifEmpty { data.artists },
                playCount = data.playCount ?: details.playCount,
                release = data.release ?: details.release
            )
            render(root, fetchDetails = false)
        }
    }

    private fun addSectionTitle(parent: LinearLayout, title: String) {
        parent.addView(TextView(requireContext()).apply {
            text = title
            setTextColor(0x99FFFFFF.toInt())
            textSize = 12f
            setPadding(0, dp(14), 0, dp(6))
        })
    }

    private fun addInfoRow(parent: LinearLayout, label: String, onClick: (() -> Unit)?) {
        parent.addView(TextView(requireContext()).apply {
            text = label
            textSize = 14f
            setTextColor(0xFFF5F5F7.toInt())
            setPadding(dp(12), dp(12), dp(12), dp(12))
            if (onClick != null) {
                isClickable = true
                setBackgroundResource(android.R.drawable.list_selector_background)
                setOnClickListener { onClick() }
            }
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun readItem(bundle: Bundle): ItemData = ItemData(
        id = bundle.getString(ARG_ID).orEmpty(),
        title = bundle.getString(ARG_TITLE).orEmpty(),
        artwork = bundle.getString(ARG_ARTWORK),
        artists = bundle.getStringArrayList(ARG_ARTISTS).orEmpty(),
        type = bundle.getString(ARG_TYPE).orEmpty(),
        playCount = bundle.getLong(ARG_PLAY_COUNT).takeIf { bundle.containsKey(ARG_PLAY_COUNT) },
        albumName = bundle.getString(ARG_ALBUM),
        release = bundle.getString(ARG_RELEASE)
    )

    private fun updateItem(next: ItemData) {
        item = next
        loadedSources = null
        detailJob?.cancel()
        view?.let { root ->
            val card = root.findViewById<View>(R.id.moreSheetCard)
            card.animate().cancel()
            card.alpha = 0f
            card.translationY = dp(12).toFloat()
            render(root)
        }
    }

    companion object {
        private const val TAG = "hamrahang_more_sheet"
        private const val KEY_SAVED_ITEM = "saved_more_item"
        private const val ARG_ID = "item_id"
        private const val ARG_TITLE = "item_title"
        private const val ARG_ARTWORK = "item_artwork"
        private const val ARG_ARTISTS = "item_artists"
        private const val ARG_TYPE = "item_type"
        private const val ARG_PLAY_COUNT = "item_play_count"
        private const val ARG_ALBUM = "item_album"
        private const val ARG_RELEASE = "item_release"

        private fun bundleFor(item: ItemData) = bundleOf(
            ARG_ID to item.id,
            ARG_TITLE to item.title,
            ARG_ARTWORK to item.artwork,
            ARG_ARTISTS to ArrayList(item.artists),
            ARG_TYPE to item.type,
            ARG_PLAY_COUNT to item.playCount,
            ARG_ALBUM to item.albumName,
            ARG_RELEASE to item.release
        )

        private fun from(item: PlaybackItem): ItemData {
            val info = PlayerState.playbackInfo.value
            val isCurrent = item.id == info.mediaId || item.id == PlayerManager.getCurrentMedia()?.id
            return ItemData(
                id = item.publicId ?: item.id,
                title = item.title,
                artwork = item.artwork?.toString(),
                artists = item.artists.map { it.displayTitle() },
                type = item.contentType.apiKey,
                playCount = item.playCount ?: if (isCurrent) info.metadata?.ncp else null,
                albumName = if (isCurrent) info.album?.displayTitle() else null,
                release = if (isCurrent) info.metadata?.rls else null
            )
        }

        fun show(manager: FragmentManager, item: PlaybackItem) {
            if (manager.isStateSaved) return
            val next = from(item)
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.updateItem(next)
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleFor(next)
            }.show(manager, TAG)
        }

        fun showCurrent(manager: FragmentManager) {
            val info = PlayerState.playbackInfo.value
            val current = PlaybackManager.currentItem.value
            val item = current ?: PlaybackItem(
                id = info.mediaId ?: return,
                publicId = info.mediaId,
                title = info.title,
                artwork = info.artwork,
                artists = info.artists,
                contentType = when (info.mediaType) {
                    MediaType.VIDEO -> ContentType.VIDEO
                    else -> ContentType.SONG
                }
            )
            show(manager, item)
        }

    }
}
