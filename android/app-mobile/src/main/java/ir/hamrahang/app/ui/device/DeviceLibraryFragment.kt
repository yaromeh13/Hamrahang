package ir.hamrahang.app.ui.device

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.FragmentDeviceLibraryBinding
import ir.hamrahang.app.ui.home.CardMetrics
import ir.hamrahang.app.ui.home.CardStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Music and videos already stored on this phone. */
class DeviceLibraryFragment : Fragment(R.layout.fragment_device_library) {

    private var binding: FragmentDeviceLibraryBinding? = null
    private var showVideos = false
    private var grid = false
    private var tracks: List<DeviceTrack> = emptyList()
    private var loadJob: Job? = null

    private val permissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { load() }

    private val preferences
        get() = requireContext().getSharedPreferences("device_library", Context.MODE_PRIVATE)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val bound = FragmentDeviceLibraryBinding.bind(view)
        binding = bound
        showVideos = preferences.getBoolean(KEY_VIDEOS, false)
        grid = preferences.getBoolean(KEY_GRID, false)

        bound.deviceTabSongs.setOnClickListener { selectCategory(videos = false) }
        bound.deviceTabVideos.setOnClickListener { selectCategory(videos = true) }
        bound.deviceViewMode.setOnClickListener {
            grid = !grid
            preferences.edit().putBoolean(KEY_GRID, grid).apply()
            renderHeader()
            renderList()
        }
        bound.deviceAllow.setOnClickListener { permissionRequest.launch(arrayOf(permission())) }

        tracks = emptyList()
        renderHeader()
    }

    override fun onResume() {
        super.onResume()
        if (!isHidden) load()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        // Files may have been added or removed while another tab was open.
        if (!hidden && view != null) load()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        binding?.deviceList?.post { renderList() }
    }

    override fun onDestroyView() {
        loadJob?.cancel()
        binding = null
        super.onDestroyView()
    }

    private fun selectCategory(videos: Boolean) {
        if (videos == showVideos) return
        showVideos = videos
        preferences.edit().putBoolean(KEY_VIDEOS, videos).apply()
        tracks = emptyList()
        renderHeader()
        renderList()
        load()
    }

    private fun renderHeader() {
        val bound = binding ?: return
        bound.deviceTabSongs.isSelected = !showVideos
        bound.deviceTabVideos.isSelected = showVideos
        // The button shows the view it switches to.
        bound.deviceViewMode.setImageResource(if (grid) R.drawable.ic_view_list else R.drawable.ic_view_grid)
        bound.deviceViewMode.contentDescription =
            getString(if (grid) R.string.device_view_list else R.string.device_view_grid)
    }

    private fun renderList() {
        val bound = binding ?: return
        val list = bound.deviceList
        val columns = if (grid) {
            CardMetrics.seeAllColumns(
                resources.configuration, if (showVideos) CardStyle.WIDE else CardStyle.SQUARE
            )
        } else 1
        // The grid uses the same side padding as the More pages; rows have their own margin.
        val side = if (grid) (10 * resources.displayMetrics.density).toInt() else 0
        list.updatePadding(left = side, right = side)
        list.layoutManager = if (grid) {
            GridLayoutManager(requireContext(), columns)
        } else {
            LinearLayoutManager(requireContext())
        }
        val shown = tracks
        list.adapter = DeviceAdapter(
            tracks = shown,
            grid = grid,
            columns = columns,
            scope = viewLifecycleOwner.lifecycleScope,
            onClick = { index -> play(shown, index) },
            onMore = { track ->
                DeviceMoreSheet.show(
                    parentFragmentManager,
                    DeviceQueue.item(
                        track.uri, track.title, track.detail, track.video,
                        DeviceArtwork.cached(requireContext(), track)
                    )
                )
            }
        )
    }

    private fun play(items: List<DeviceTrack>, index: Int) {
        val track = items.getOrNull(index) ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            // So the player and the notification have the cover from the start.
            DeviceArtwork.load(requireContext(), track)
            DeviceQueue.play(requireContext(), items, index)
        }
    }

    private fun permission(): String = when {
        Build.VERSION.SDK_INT < 33 -> Manifest.permission.READ_EXTERNAL_STORAGE
        showVideos -> Manifest.permission.READ_MEDIA_VIDEO
        else -> Manifest.permission.READ_MEDIA_AUDIO
    }

    private fun load() {
        loadJob?.cancel()
        val bound = binding ?: return
        val allowed = ContextCompat.checkSelfPermission(requireContext(), permission()) ==
            PackageManager.PERMISSION_GRANTED
        if (!allowed) {
            showMessage(R.string.device_permission, askPermission = true)
            return
        }
        bound.deviceMessage.isVisible = false
        val videos = showVideos
        val context = requireContext().applicationContext
        loadJob = viewLifecycleOwner.lifecycleScope.launch {
            val found = withContext(Dispatchers.IO) { query(context, videos) }
            // Keep the scroll position when nothing changed.
            if (found != tracks || binding?.deviceList?.adapter == null) {
                tracks = found
                renderList()
            }
            if (found.isEmpty()) {
                showMessage(R.string.device_empty, askPermission = false)
            } else {
                binding?.deviceList?.isVisible = true
            }
        }
    }

    private fun showMessage(text: Int, askPermission: Boolean) {
        val bound = binding ?: return
        bound.deviceList.isVisible = false
        bound.deviceMessage.isVisible = true
        bound.deviceMessageText.setText(text)
        bound.deviceAllow.isVisible = askPermission
    }

    private fun query(context: Context, videos: Boolean): List<DeviceTrack> {
        val uri: Uri = if (videos) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val detailColumn = if (videos) MediaStore.Video.Media.BUCKET_DISPLAY_NAME
        else MediaStore.Audio.Media.ARTIST
        val durationColumn = if (videos) MediaStore.Video.Media.DURATION
        else MediaStore.Audio.Media.DURATION
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.TITLE,
            detailColumn,
            durationColumn,
            MediaStore.MediaColumns.DATE_MODIFIED
        )
        return runCatching {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                buildList {
                    while (cursor.moveToNext()) {
                        val title = cursor.getString(1)?.takeIf { it.isNotBlank() } ?: continue
                        val detail = cursor.getString(2)
                            ?.takeIf { it != "<unknown>" }
                            .orEmpty()
                        add(
                            DeviceTrack(
                                uri = ContentUris.withAppendedId(uri, cursor.getLong(0)),
                                title = title,
                                detail = detail,
                                video = videos,
                                durationMs = cursor.getLong(3),
                                modified = cursor.getLong(4)
                            )
                        )
                    }
                }
            }.orEmpty().sortedBy { it.title.lowercase() }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val KEY_VIDEOS = "show_videos"
        const val KEY_GRID = "grid"
    }
}
