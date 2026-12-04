package ir.hamrahang.app.ui.device

import android.app.Dialog
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.format.DateUtils
import android.text.format.Formatter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** More menu for a file on the phone: only actions that work without the server. */
class DeviceMoreSheet : BottomSheetDialogFragment() {

    private val uri: Uri get() = Uri.parse(requireArguments().getString(ARG_URI))
    private val title: String get() = requireArguments().getString(ARG_TITLE).orEmpty()
    private val detail: String get() = requireArguments().getString(ARG_DETAIL).orEmpty()
    private val artwork: String? get() = requireArguments().getString(ARG_ARTWORK)
    private val video: Boolean get() = requireArguments().getBoolean(ARG_VIDEO)

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        BottomSheetDialog(requireContext()).apply {
            setOnShowListener { dialog ->
                val sheet = (dialog as? BottomSheetDialog)
                    ?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                    ?: return@setOnShowListener
                sheet.setBackgroundResource(R.drawable.bg_more_sheet)
                BottomSheetBehavior.from(sheet).apply {
                    skipCollapsed = true
                    state = BottomSheetBehavior.STATE_EXPANDED
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_more_sheet, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<TextView>(R.id.moreSheetTitle).text = title
        view.findViewById<TextView>(R.id.moreSheetSubtitle).text = detail
        val placeholder = if (video) ir.hamrahang.core.R.drawable.bg_placeholder_video else ir.hamrahang.core.R.drawable.bg_placeholder_song
        Glide.with(this)
            .load(artwork)
            .placeholder(placeholder)
            .error(placeholder)
            .fallback(placeholder)
            .centerCrop()
            .into(view.findViewById(R.id.moreSheetArtwork))
        renderMenu()
    }

    private fun body(): LinearLayout = requireView().findViewById(R.id.moreSheetContent)

    private fun renderMenu() {
        body().removeAllViews()
        requireView().findViewById<View>(R.id.moreSheetBackButton).visibility = View.GONE

        val type = if (video) ContentType.VIDEO else ContentType.SONG
        val id = DeviceQueue.id(uri)
        val session = PlaybackManager.session.value
        val queueIndex = session?.items?.indexOfFirst { it.id == id && it.contentType == type } ?: -1
        val isCurrent = session != null && queueIndex == session.currentIndex

        if (session != null && !isCurrent) {
            addRow(R.drawable.ic_player_next, getString(R.string.device_play_next)) {
                playNext()
            }
            if (queueIndex < 0) {
                addRow(R.drawable.ic_add_circle, getString(R.string.more_add_queue)) {
                    PlaybackManager.addToQueue(queueItem())
                    finish(R.string.more_added_queue)
                }
            } else {
                addRow(R.drawable.ic_queue_music, getString(R.string.more_remove_queue)) {
                    PlaybackManager.remove(queueIndex)
                    finish(R.string.more_removed_queue)
                }
            }
        }
        addRow(R.drawable.ic_share, getString(R.string.more_share)) { share() }
        addRow(
            if (video) ir.hamrahang.core.R.drawable.ic_video else ir.hamrahang.core.R.drawable.ic_song,
            getString(R.string.device_file_info)
        ) { showInfo() }
    }

    private fun queueItem(): PlaybackItem = DeviceQueue.item(uri, title, detail, video, artwork)

    /** Moves (or adds) this file right after the one that is playing. */
    private fun playNext() {
        val item = queueItem()
        PlaybackManager.addToQueue(item)
        val session = PlaybackManager.session.value ?: return
        val current = session.items.getOrNull(session.currentIndex) ?: return
        val items = session.items.toMutableList()
        val moving = items.firstOrNull { it.id == item.id && it.contentType == item.contentType }
            ?: return
        items.remove(moving)
        items.add(items.indexOf(current) + 1, moving)
        PlaybackManager.reorder(items)
        finish(R.string.device_play_next_done)
    }

    private fun share() {
        val mime = requireContext().contentResolver.getType(uri)
            ?: if (video) "video/*" else "audio/*"
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(title, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(send, getString(R.string.more_share)))
        dismiss()
    }

    private fun showInfo() {
        val context = requireContext().applicationContext
        val file = uri
        viewLifecycleOwner.lifecycleScope.launch {
            val lines = withContext(Dispatchers.IO) { readInfo(context, file) }
            body().removeAllViews()
            requireView().findViewById<ImageView>(R.id.moreSheetBackButton).apply {
                visibility = View.VISIBLE
                setOnClickListener { renderMenu() }
            }
            lines.forEach { (label, value) ->
                body().addView(TextView(requireContext()).apply {
                    text = getString(R.string.device_info_line, getString(label), value)
                    textSize = 14f
                    setTextColor(0xFFF5F5F7.toInt())
                    setPadding(0, dp(10), 0, dp(10))
                    textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                })
            }
        }
    }

    private fun readInfo(context: android.content.Context, file: Uri): List<Pair<Int, String>> =
        runCatching {
            val projection = arrayOf(
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.SIZE,
                MediaStore.MediaColumns.MIME_TYPE,
                "duration"
            )
            context.contentResolver.query(file, projection, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return@use emptyList<Pair<Int, String>>()
                listOf(
                    R.string.device_info_name to cursor.getString(0).orEmpty(),
                    R.string.device_info_size to Formatter.formatShortFileSize(context, cursor.getLong(1)),
                    R.string.device_info_format to cursor.getString(2).orEmpty(),
                    R.string.device_info_duration to DateUtils.formatElapsedTime(cursor.getLong(3) / 1000)
                )
            }.orEmpty()
        }.getOrDefault(emptyList())

    private fun addRow(icon: Int, label: String, onClick: () -> Unit) {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            minimumHeight = dp(56)
            setPaddingRelative(dp(12), dp(12), dp(12), dp(12))
            val ripple = requireContext().obtainStyledAttributes(
                intArrayOf(android.R.attr.selectableItemBackground)
            )
            background = ripple.getDrawable(0)
            ripple.recycle()
            addView(ImageView(context).apply {
                setImageResource(icon)
                setColorFilter(0xFF9697A1.toInt())
                layoutParams = LinearLayout.LayoutParams(dp(26), dp(26)).apply { marginEnd = dp(14) }
            })
            addView(TextView(context).apply {
                text = label
                textSize = 17f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(0xFFF5F5F7.toInt())
            })
            setOnClickListener { onClick() }
        }
        body().addView(
            row,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun finish(message: Int) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        dismiss()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val TAG = "hamrahang_device_more"
        private const val ARG_URI = "uri"
        private const val ARG_TITLE = "title"
        private const val ARG_DETAIL = "detail"
        private const val ARG_ARTWORK = "artwork"
        private const val ARG_VIDEO = "video"

        /** [item] must be one built by [DeviceQueue.item]. */
        fun show(manager: FragmentManager, item: PlaybackItem) {
            if (manager.isStateSaved || manager.findFragmentByTag(TAG) != null) return
            val media = item.liveMedia ?: return
            val url = media.sources.firstOrNull()?.url ?: return
            DeviceMoreSheet().apply {
                arguments = bundleOf(
                    ARG_URI to url,
                    ARG_TITLE to item.title,
                    ARG_DETAIL to media.artist,
                    ARG_ARTWORK to media.artwork,
                    ARG_VIDEO to (item.contentType == ContentType.VIDEO)
                )
            }.show(manager, TAG)
        }
    }
}
