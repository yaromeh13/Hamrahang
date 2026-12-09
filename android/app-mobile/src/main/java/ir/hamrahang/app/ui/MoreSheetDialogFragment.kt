package ir.hamrahang.app.ui

import android.Manifest
import android.app.Dialog
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import ir.hamrahang.app.R
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.ui.device.DeviceMoreSheet
import ir.hamrahang.app.ui.home.HomeSection
import ir.hamrahang.app.ui.home.DetailPlaybackQueueStore
import ir.hamrahang.app.ui.device.DeviceQueue
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.taxonomy.TaxonomyRepository
import ir.hamrahang.tv.data.local.SearchHistoryStore
import ir.hamrahang.tv.data.local.playback.PlaybackHistoryRepository
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.data.auth.AuthDevice
import ir.hamrahang.tv.data.auth.AuthRequest
import ir.hamrahang.tv.data.auth.AuthSessionManager
import ir.hamrahang.tv.data.auth.AuthSessionStore
import ir.hamrahang.tv.network.ApiClient
import androidx.appcompat.app.AlertDialog
import android.graphics.Color
import java.text.DateFormat
import java.util.Date
import ir.hamrahang.tv.data.MediaSource
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.playlist.PlaylistRepository
import ir.hamrahang.tv.data.artist.ArtistRepository
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerState
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.util.displayTitle
import ir.hamrahang.tv.util.ImageResolver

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
        val artistIds: List<String>,
        val type: String,
        val playCount: Long?,
        val albumName: String?,
        val release: String?,
        val liveIsVideo: Boolean = false
    )

    private var item: ItemData? = null
    private var originQueueToken: String? = null
    private var clearOptionsMode = false
    private var devicesMode = false
    private var downloadMode = false
    private var playbackSourcesMode = false
    private var devices: List<AuthDevice> = emptyList()
    private var devicesList: LinearLayout? = null
    private var devicesRefreshButton: TextView? = null
    private var content: LinearLayout? = null
    private var detailJob: Job? = null
    private var loadedSources: List<MediaSource>? = null
    private var pendingDownload: Triple<MediaSource, ItemData, Int>? = null

    private val storagePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingDownload
        pendingDownload = null
        if (granted && pending != null) {
            enqueueDownload(pending.first, pending.second, pending.third)
        } else if (pending != null) {
            showMessage(getString(R.string.more_download_permission_denied))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        clearOptionsMode = savedInstanceState?.getBoolean(KEY_CLEAR_OPTIONS)
            ?: requireArguments().getBoolean(ARG_CLEAR_OPTIONS)
        devicesMode = savedInstanceState?.getBoolean(KEY_DEVICES)
            ?: requireArguments().getBoolean(ARG_DEVICES)
        downloadMode = savedInstanceState?.getBoolean(KEY_DOWNLOAD)
            ?: requireArguments().getBoolean(ARG_DOWNLOAD)
        playbackSourcesMode = savedInstanceState?.getBoolean(KEY_PLAYBACK_SOURCES)
            ?: requireArguments().getBoolean(ARG_PLAYBACK_SOURCES)
        item = savedInstanceState?.getBundle(KEY_SAVED_ITEM)?.let(::readItem)
            ?: if (clearOptionsMode || devicesMode) null else readItem(requireArguments())
        originQueueToken = savedInstanceState?.getString(KEY_QUEUE_TOKEN)
            ?: requireArguments().getString(ARG_QUEUE_TOKEN)
    }

    override fun onDismiss(dialog: android.content.DialogInterface) {
        if (originQueueToken != null) {
            DetailPlaybackQueueStore.remove(originQueueToken)
            originQueueToken = null
        }
        super.onDismiss(dialog)
    }

    override fun onDestroyView() {
        detailJob?.cancel()
        detailJob = null
        content = null
        devicesList = null
        devicesRefreshButton = null
        super.onDestroyView()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        item?.let { outState.putBundle(KEY_SAVED_ITEM, bundleFor(it)) }
        outState.putString(KEY_QUEUE_TOKEN, originQueueToken)
        outState.putBoolean(KEY_CLEAR_OPTIONS, clearOptionsMode)
        outState.putBoolean(KEY_DEVICES, devicesMode)
        outState.putBoolean(KEY_DOWNLOAD, downloadMode)
        outState.putBoolean(KEY_PLAYBACK_SOURCES, playbackSourcesMode)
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
        setHeaderBackAction(null)
        when {
            clearOptionsMode -> renderClearOptions(view)
            devicesMode -> renderDevices(view)
            downloadMode -> renderDownload(view)
            else -> {
                render(view, fetchDetails = !playbackSourcesMode)
                if (playbackSourcesMode) item?.let { data ->
                    content?.let { renderPlaybackSources(data, it) }
                }
            }
        }
    }

    private fun renderDownload(root: View) {
        val data = item ?: return
        render(root, fetchDetails = false)
        val body = content ?: return
        showDownloadSources(data, body)
    }

    private fun renderClearOptions(root: View) {
        root.findViewById<ImageView>(R.id.moreSheetArtwork).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetSubtitle).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetTitle).apply {
            text = getString(R.string.settings_clear_title)
            (parent as? View)?.let { header ->
                (header.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                    it.marginStart = 0
                    header.layoutParams = it
                }
            }
        }
        setHeaderBackAction(null)
        val body = content ?: return
        body.removeAllViews()

        addActionRow(body, R.drawable.ic_action_clear, getString(R.string.settings_clear_recent)) {
            clearLocalData(0)
        }
        addActionRow(body, ir.hamrahang.core.R.drawable.ic_search, getString(R.string.settings_clear_search)) {
            clearLocalData(1)
        }
        addActionRow(body, R.drawable.ic_favorite, getString(R.string.settings_clear_favorites)) {
            clearLocalData(2)
        }
        addActionRow(body, R.drawable.ic_action_clear, getString(R.string.settings_clear_taxonomy)) {
            clearLocalData(3)
        }
    }

    private fun switchToDevices() {
        devicesMode = true
        clearOptionsMode = false
        item = null
        loadedSources = null
        detailJob?.cancel()
        view?.let(::renderDevices)
    }

    private fun renderDevices(root: View) {
        root.findViewById<ImageView>(R.id.moreSheetArtwork).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetSubtitle).visibility = View.GONE
        root.findViewById<TextView>(R.id.moreSheetTitle).apply {
            text = getString(R.string.settings_devices_title)
            (parent as? View)?.let { header ->
                (header.layoutParams as? ViewGroup.MarginLayoutParams)?.let {
                    it.marginStart = 0
                    header.layoutParams = it
                }
            }
        }
        setHeaderBackAction(null)
        val body = content ?: return
        body.removeAllViews()
        devicesList = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        body.addView(devicesList, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        devicesRefreshButton = TextView(requireContext()).apply {
            text = getString(R.string.settings_devices_refresh)
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(0xFFF5F5F7.toInt())
            gravity = android.view.Gravity.CENTER
            minHeight = dp(48)
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(0xFF30313A.toInt())
                setStroke(dp(1), 0x44FFFFFF)
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { loadDevices() }
        }
        body.addView(devicesRefreshButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        ).apply { topMargin = dp(14) })
        renderDeviceRows()
        loadDevices()
    }

    private fun renderDeviceRows(message: String? = null) {
        val list = devicesList ?: return
        list.removeAllViews()
        if (message != null || devices.isEmpty()) {
            list.addView(TextView(requireContext()).apply {
                text = message ?: getString(R.string.settings_devices_empty)
                textSize = 14f
                setTextColor(0xFFBFC0C8.toInt())
                setPadding(dp(8), dp(18), dp(8), dp(18))
                gravity = android.view.Gravity.CENTER
            })
            return
        }
        val currentDid = AuthSessionStore.deviceId(requireContext())
        devices.forEach { device ->
            val isCurrent = device.is_current || device.did == currentDid
            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutDirection = View.LAYOUT_DIRECTION_LOCALE
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPaddingRelative(dp(12), dp(12), dp(12), dp(12))
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = dp(12).toFloat()
                    setColor(if (isCurrent) 0x1429B765 else 0x0AFFFFFF)
                    setStroke(dp(1), if (isCurrent) 0x6629B765 else 0x22FFFFFF)
                }
            }
            val type = (device.device_type ?: device.device_label.orEmpty()).lowercase()
            val iconRes = when {
                type.contains("tv") || type.contains("smart") || type.contains("webos") ||
                    type.contains("tizen") -> R.drawable.ic_device_tv
                type.contains("web") || type.contains("desktop") || type.contains("browser") ||
                    type.contains("pc") -> R.drawable.ic_device_desktop
                else -> R.drawable.ic_device_phone
            }
            row.addView(ImageView(requireContext()).apply {
                setImageResource(iconRes)
                setColorFilter(0xFFD0D2DA.toInt())
                layoutParams = LinearLayout.LayoutParams(dp(28), dp(28)).apply {
                    marginEnd = dp(12)
                }
            })
            val info = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                layoutDirection = View.LAYOUT_DIRECTION_LOCALE
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            info.addView(TextView(requireContext()).apply {
                text = buildString {
                    append(device.device_label?.takeIf { it.isNotBlank() }
                        ?: device.device_type?.takeIf { it.isNotBlank() }
                        ?: getString(R.string.settings_devices))
                    if (isCurrent) append(" · ").append(getString(R.string.settings_device_this_device))
                }
                textSize = 14f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(0xFFF1F1F4.toInt())
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.START
            })
            val metaParts = mutableListOf<String>()
            device.device_type?.takeIf { it.isNotBlank() }?.let(metaParts::add)
            device.ip?.takeIf { it.isNotBlank() }?.let {
                metaParts.add(getString(R.string.settings_device_ip, it))
            }
            device.last_active?.takeIf { it > 0L }?.let {
                val date = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                    .format(Date(it * 1000L))
                metaParts.add(getString(R.string.settings_device_last_active, date))
            }
            info.addView(TextView(requireContext()).apply {
                text = metaParts.joinToString(" · ")
                textSize = 11f
                setTextColor(0xFF9B9DA8.toInt())
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START
                gravity = android.view.Gravity.START
                setPaddingRelative(0, dp(4), 0, 0)
            })
            row.addView(info)
            if (isCurrent) {
                row.addView(TextView(requireContext()).apply {
                    text = getString(R.string.settings_device_current)
                    textSize = 11f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(0xFF39C978.toInt())
                    setPadding(dp(10), dp(6), dp(10), dp(6))
                    background = android.graphics.drawable.GradientDrawable().apply {
                        shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                        cornerRadius = dp(30).toFloat()
                        setColor(0x2229B765)
                        setStroke(dp(1), 0x6639C978)
                    }
                })
            } else {
                row.addView(TextView(requireContext()).apply {
                    text = getString(R.string.settings_device_sign_out)
                    textSize = 12f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setTextColor(0xFFFFD6D6.toInt())
                    gravity = android.view.Gravity.CENTER
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                    background = android.graphics.drawable.GradientDrawable().apply {
                        cornerRadius = dp(8).toFloat()
                        setColor(0x447F1D1D)
                        setStroke(dp(1), 0x887F1D1D.toInt())
                    }
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { confirmRevokeDevice(device) }
                })
            }
            list.addView(row, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(9) })
        }
    }

    private fun loadDevices() {
        val context = context ?: return
        devicesRefreshButton?.apply {
            isEnabled = false
            alpha = 0.55f
            text = getString(R.string.settings_devices_loading)
        }
        renderDeviceRows(getString(R.string.settings_devices_loading))
        viewLifecycleOwner.lifecycleScope.launch {
            val token = AuthSessionManager.refreshSession(context)
            val response = if (token.isNullOrBlank()) null else runCatching {
                ApiClient.api.deviceAction(
                    authorization = "Bearer $token",
                    body = AuthRequest(
                        a = "list_devices",
                        did = AuthSessionStore.deviceId(context)
                    )
                )
            }.getOrNull()
            if (!isAdded || !devicesMode) return@launch
            devicesRefreshButton?.apply {
                isEnabled = true
                alpha = 1f
                text = getString(R.string.settings_devices_refresh)
            }
            val responseDevices = response?.devices
            if (response != null && response.error.isNullOrBlank() && responseDevices != null) {
                devices = responseDevices
                renderDeviceRows()
            } else {
                renderDeviceRows(getString(R.string.settings_devices_failed))
            }
        }
    }

    private fun confirmRevokeDevice(device: AuthDevice) {
        val targetDid = device.did?.takeIf { it.isNotBlank() } ?: return
        if (targetDid == AuthSessionStore.deviceId(requireContext()) || device.is_current) return
        val context = requireContext()
        val dialog = AlertDialog.Builder(context)
            .setTitle(R.string.settings_device_sign_out_title)
            .setMessage(R.string.settings_device_sign_out_message)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.settings_device_sign_out) { _, _ ->
                revokeDevice(targetDid)
            }
            .create()
        AppDialogStyle.apply(dialog, context, Color.parseColor("#B3261E"))
        dialog.show()
    }

    private fun revokeDevice(targetDid: String) {
        val context = context ?: return
        if (targetDid == AuthSessionStore.deviceId(context)) return
        viewLifecycleOwner.lifecycleScope.launch {
            val token = AuthSessionManager.refreshSession(context)
            val response = if (token.isNullOrBlank()) null else runCatching {
                ApiClient.api.deviceAction(
                    authorization = "Bearer $token",
                    body = AuthRequest(a = "revoke_device", did = targetDid)
                )
            }.getOrNull()
            if (!isAdded || !devicesMode) return@launch
            if (response?.ok == true) {
                devices = devices.filterNot { it.did == targetDid }
                renderDeviceRows()
                Toast.makeText(context, R.string.settings_device_signed_out, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, R.string.settings_device_sign_out_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearLocalData(action: Int) {
        val context = requireContext()
        viewLifecycleOwner.lifecycleScope.launch {
            val success = runCatching {
                when (action) {
                    0 -> PlaybackHistoryRepository(
                        DatabaseProvider.database().playbackHistoryDao()
                    ).clear()
                    1 -> SearchHistoryStore.clear(context)
                    2 -> DatabaseProvider.database().favoriteDao().clearAll()
                    3 -> TaxonomyRepository.clearCacheAndRefresh()
                }
            }.isSuccess
            if (!isAdded) return@launch
            val messageRes = when {
                !success -> R.string.settings_clear_failed
                action == 3 -> R.string.settings_clear_taxonomy_success
                else -> R.string.settings_clear_success
            }
            showMessage(getString(messageRes))
            dismiss()
        }
    }

    private fun switchToClearOptions() {
        clearOptionsMode = true
        item = null
        loadedSources = null
        detailJob?.cancel()
        view?.let(::renderClearOptions)
    }

    private fun render(root: View, fetchDetails: Boolean = true) {
        val data = item ?: return
        val currentMedia = PlayerManager.getCurrentMedia()
        val isCurrent = data.id == PlayerState.playbackInfo.value.mediaId ||
            data.id == currentMedia?.id
        root.findViewById<TextView>(R.id.moreSheetTitle).text = data.title
        root.findViewById<TextView>(R.id.moreSheetSubtitle).text =
            data.artists.joinToString(" · ").ifBlank {
                if (data.type.equals("artist", ignoreCase = true)) {
                    getString(R.string.artist_type_label)
                } else {
                    data.type.replaceFirstChar { it.uppercase() }
                }
            }

        Glide.with(root.findViewById<ImageView>(R.id.moreSheetArtwork))
            .load(data.artwork)
            .placeholder(ir.hamrahang.core.R.drawable.bg_placeholder_song)
            .error(ir.hamrahang.core.R.drawable.bg_placeholder_song)
            .centerCrop()
            .into(root.findViewById(R.id.moreSheetArtwork))

        setHeaderBackAction(null)
        val body = content ?: return
        body.removeAllViews()

        renderMenu(body, data)

        val contentView = root.findViewById<View>(R.id.moreSheetCard)
        contentView.alpha = 0f
        contentView.translationY = 18f * resources.displayMetrics.density
        contentView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(220L)
            .start()

        if (fetchDetails && loadedSources == null) loadTrackDetails(data, root)
    }

    private data class LoadedDetails(
        val artists: List<String>,
        val artistIds: List<String>,
        val sources: List<MediaSource>,
        val playCount: Long?,
        val release: String?
    )

    private fun loadTrackDetails(data: ItemData, root: View) {
        detailJob?.cancel()
        detailJob = viewLifecycleOwner.lifecycleScope.launch {
            val details = try {
                when (data.type) {
                    "song" -> SongRepository().getByIds(listOf(data.id), requireFull = true).single().let {
                        LoadedDetails(
                            it.artists.map { artist -> artist.displayTitle() },
                            it.artists.map { artist -> artist.id },
                            it.sources,
                            it.meta?.ncp,
                            it.meta?.rls
                        )
                    }
                    "podcast" -> PodcastRepository().getByIds(listOf(data.id), requireFull = true).single().let {
                        LoadedDetails(
                            it.artists.map { artist -> artist.displayTitle() },
                            it.artists.map { artist -> artist.id },
                            it.sources,
                            it.meta?.ncp,
                            it.meta?.rls
                        )
                    }
                    "musicvideo" -> MusicVideoRepository().getByIds(listOf(data.id), requireFull = true).single().let {
                        LoadedDetails(
                            it.artists.map { artist -> artist.displayTitle() },
                            it.artists.map { artist -> artist.id },
                            it.sources,
                            it.meta?.ncp,
                            it.meta?.rls
                        )
                    }
                    "video" -> VideoRepository().getByIds(listOf(data.id), requireFull = true).single().let {
                        LoadedDetails(
                            it.artists.map { artist -> artist.displayTitle() },
                            it.artists.map { artist -> artist.id },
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
                artistIds = details.artistIds.ifEmpty { data.artistIds },
                playCount = data.playCount ?: details.playCount,
                release = data.release ?: details.release
            )
            render(root, fetchDetails = false)
        }
    }


    private fun renderMenu(body: LinearLayout, data: ItemData) {
        val info = PlayerState.playbackInfo.value
        val media = PlayerManager.getCurrentMedia()
        val isCurrent = data.id == info.mediaId || data.id == media?.id
        val type = runCatching { ContentType.valueOf(data.type.uppercase()) }.getOrDefault(ContentType.SONG)
        val mediaId = data.id.toLongOrNull()
        val session = PlaybackManager.session.value
        val queueIndex = session?.items?.indexOfFirst { it.id == data.id && it.contentType == type } ?: -1
        val queued = queueIndex >= 0

        val isArtist = type == ContentType.ARTIST
        val likeText = if (isArtist) R.string.artist_follow else R.string.more_like
        val unlikeText = if (isArtist) R.string.artist_following else R.string.more_unlike
        val likeRow = addActionRow(body, R.drawable.ic_favorite, getString(likeText)) {
            if (mediaId == null) return@addActionRow
            viewLifecycleOwner.lifecycleScope.launch {
                val added = FavoriteManager.toggle(mediaId, type)
                if (isArtist) {
                    parentFragmentManager.setFragmentResult(
                        followResultKey(data.id),
                        bundleOf(RESULT_FOLLOWED to added)
                    )
                }
                showMessage(getString(if (added) R.string.more_liked else R.string.more_unliked))
                body.removeAllViews()
                renderMenu(body, item ?: data)
            }
        }
        if (mediaId != null) {
            viewLifecycleOwner.lifecycleScope.launch {
                val liked = FavoriteManager.isFavorite(mediaId, type)
                val icon = likeRow.getChildAt(0) as? ImageView
                val label = likeRow.getChildAt(1) as? TextView
                icon?.setImageResource(if (liked) R.drawable.ic_favorite_filled else R.drawable.ic_favorite)
                label?.text = getString(if (liked) unlikeText else likeText)
            }
        }

        if (type in setOf(ContentType.SONG, ContentType.PODCAST, ContentType.VIDEO, ContentType.MUSICVIDEO, ContentType.LIVE)) {
            addActionRow(body, ir.hamrahang.core.R.drawable.ic_playlist, getString(R.string.more_add_to_playlist)) {
                showAddToPlaylist(data, type, body)
            }
        }

        if (type in setOf(ContentType.SONG, ContentType.PODCAST, ContentType.VIDEO, ContentType.MUSICVIDEO)) {
            addActionRow(body, if (queued) android.R.drawable.ic_menu_delete else R.drawable.ic_add_circle,
                getString(if (queued) R.string.more_remove_queue else R.string.more_add_queue)) {
                if (queued) {
                    PlaybackManager.remove(queueIndex)
                    showMessage(getString(R.string.more_removed_queue))
                    body.removeAllViews()
                    renderMenu(body, item ?: data)
                } else addItemToQueue(data, type)
            }
            addActionRow(body, R.drawable.ic_download, getString(R.string.more_download)) {
                showDownloadSources(data, body)
            }
        }

        val destinationLabel = when (type) {
            ContentType.SONG -> R.string.more_go_song
            ContentType.PODCAST -> R.string.more_go_podcast
            ContentType.MUSICVIDEO -> R.string.more_go_musicvideo
            ContentType.VIDEO -> R.string.more_go_video
            ContentType.LIVE -> R.string.more_go_channel
            ContentType.ALBUM -> R.string.more_go_album
            ContentType.PLAYLIST -> R.string.more_go_playlist
            ContentType.ARTIST -> R.string.more_go_artist
        }
        val destinationIcon = when (type) {
            ContentType.SONG -> ir.hamrahang.core.R.drawable.ic_song
            ContentType.PODCAST -> ir.hamrahang.core.R.drawable.ic_podcast
            ContentType.MUSICVIDEO -> ir.hamrahang.core.R.drawable.ic_music_video
            ContentType.VIDEO -> ir.hamrahang.core.R.drawable.ic_video
            ContentType.LIVE -> ir.hamrahang.core.R.drawable.ic_live
            ContentType.ALBUM -> ir.hamrahang.core.R.drawable.ic_album
            ContentType.PLAYLIST -> ir.hamrahang.core.R.drawable.ic_playlist
            ContentType.ARTIST -> ir.hamrahang.core.R.drawable.ic_artist
        }
        addActionRow(body, destinationIcon, getString(destinationLabel)) {
            openContentPage(data, type)
        }

        if (data.artistIds.isNotEmpty() || data.artists.isNotEmpty()) {
            addActionRow(body, ir.hamrahang.core.R.drawable.ic_artist, getString(R.string.more_go_artists)) {
                showArtists(data, body)
            }
        }

        if (!isArtist && isCurrent && media?.sources?.isNotEmpty() == true) {
            addActionRow(body, R.drawable.ic_disk, getString(R.string.more_playback_sources)) {
                renderPlaybackSources(data, body)
            }
        }

        addActionRow(body, R.drawable.ic_share, getString(R.string.more_share)) {
            val routeType = if (type == ContentType.MUSICVIDEO) "video" else data.type
            val shareText = data.title + " — " + data.artists.joinToString(" · ") +
                "\nhttps://hamrahang.ir/" + routeType + "/" + data.id
            val send = Intent(Intent.ACTION_SEND).apply {
                setType("text/plain")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(send, getString(R.string.more_share)))
        }

        addActionRow(body, android.R.drawable.ic_dialog_alert, getString(R.string.more_report)) {
            showMessage(getString(R.string.more_report_unavailable))
        }
    }


    private fun showAddToPlaylist(data: ItemData, type: ContentType, body: LinearLayout) {
        body.removeAllViews()
        setHeaderBackAction {
            body.removeAllViews()
            setHeaderBackAction(null)
            renderMenu(body, data)
        }
        addSectionTitle(body, getString(R.string.more_add_to_playlist))
        viewLifecycleOwner.lifecycleScope.launch {
            val repository = PlaylistRepository(requireContext())
            runCatching { repository.refreshFromServer() }
            val playlists = runCatching { repository.getPlaylists() }.getOrDefault(emptyList())
            if (playlists.isEmpty()) {
                addInfoRow(body, getString(R.string.more_no_playlists), null)
                return@launch
            }
            playlists.forEach { playlist ->
                addActionRow(body, ir.hamrahang.core.R.drawable.ic_playlist, playlist.name) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        try {
                            val playbackItem = PlaybackItem(
                                id = data.id,
                                title = data.title,
                                artwork = data.artwork,
                                artists = emptyList(),
                                contentType = type,
                                publicId = data.id
                            )
                            val added = repository.addItem(playlist, playbackItem)
                            showMessage(getString(if (added) R.string.more_added_to_playlist else R.string.more_already_in_playlist))
                            body.removeAllViews()
                            setHeaderBackAction(null)
                            renderMenu(body, data)
                        } catch (_: Exception) {
                            showMessage(getString(R.string.more_playlist_add_failed))
                        }
                    }
                }
            }
        }
    }

    private fun setHeaderBackAction(onClick: (() -> Unit)?) {
        view?.findViewById<ImageView>(R.id.moreSheetBackButton)?.apply {
            visibility = if (onClick == null) View.GONE else View.VISIBLE
            setOnClickListener { onClick?.invoke() }
        }
    }

    private fun addSourceRow(
        parent: LinearLayout,
        source: MediaSource,
        ownerName: String,
        quality: String,
        selected: Boolean,
        actionIcon: Int,
        onClick: () -> Unit
    ): LinearLayout {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            isClickable = true
            minimumHeight = dp(56)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            applyTouchRipple(this)
        }
        val avatar = ImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(dp(34), dp(34))
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundResource(ir.hamrahang.core.R.drawable.bg_placeholder_artist)
            clipToOutline = true
        }
        Glide.with(this)
            .load(ImageResolver.owner(source.owner))
            .placeholder(ir.hamrahang.core.R.drawable.bg_placeholder_artist)
            .error(ir.hamrahang.core.R.drawable.bg_placeholder_artist)
            .circleCrop()
            .into(avatar)
        row.addView(avatar)
        row.addView(TextView(requireContext()).apply {
            text = ownerName
            textSize = 14f
            setTextColor(0xFFF1F1F4.toInt())
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(dp(12), 0, dp(8), 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        row.addView(TextView(requireContext()).apply {
            text = quality
            textSize = 11f
            setTextColor(0xFFE5E7EB.toInt())
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = dp(7).toFloat()
                setColor(0x33FFFFFF)
                setStroke(dp(1), 0x55FFFFFF)
            }
        })
        row.addView(ImageView(requireContext()).apply {
            setImageResource(if (selected) R.drawable.ic_more_check else actionIcon)
            setColorFilter(if (selected) 0xFF80CBC4.toInt() else 0xFFBFC5CE.toInt())
            layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply {
                marginStart = dp(10)
            }
        })
        row.setOnClickListener { onClick() }
        parent.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(4)
        })
        return row
    }

    private fun addActionRow(
        parent: LinearLayout,
        iconRes: Int,
        label: String,
        onClick: () -> Unit
    ): LinearLayout {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_LOCALE
            gravity = android.view.Gravity.CENTER_VERTICAL
            isClickable = true
            minimumHeight = dp(52)
            setPaddingRelative(dp(12), dp(10), dp(12), dp(10))
            applyTouchRipple(this)

            addView(ImageView(context).apply {
                setImageResource(iconRes)
                setColorFilter(0xFF9697A1.toInt())
                layoutParams = LinearLayout.LayoutParams(dp(26), dp(26)).apply {
                    // Keep the icon-to-label gap on the logical end side in both RTL and LTR.
                    marginEnd = dp(14)
                }
            })

            addView(TextView(context).apply {
                text = label
                textSize = 17f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(0xFFF5F5F7.toInt())
                gravity = android.view.Gravity.CENTER_VERTICAL or android.view.Gravity.START
                layoutParams = LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            })
        }
        row.setOnClickListener { onClick() }
        parent.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(2)
        })
        return row
    }

    private fun applyTouchRipple(view: View) {
        val attributes = requireContext().obtainStyledAttributes(
            intArrayOf(android.R.attr.selectableItemBackground)
        )
        val ripple = attributes.getDrawable(0)
        attributes.recycle()
        view.background = ripple
    }

    private fun renderPlaybackSources(data: ItemData, body: LinearLayout) {
        body.removeAllViews()
        setHeaderBackAction {
            body.removeAllViews()
            setHeaderBackAction(null)
            renderMenu(body, data)
        }
        addSectionTitle(body, getString(R.string.more_playback_sources))
        val media = PlayerManager.getCurrentMedia()
        val sources = media?.sources.orEmpty()
        val selectedUrl = PlayerState.playbackInfo.value.selectedSource?.url
        if (sources.isEmpty()) {
            addInfoRow(body, getString(R.string.more_no_sources), null)
            return
        }
        sources.forEachIndexed { index, source ->
            val selected = source.url == selectedUrl
            val owner = source.owner?.name?.takeIf { it.isNotBlank() }
                ?: Uri.parse(source.url).host.orEmpty()
            val bit = source.bit?.toIntOrNull() ?: 0
            val video = media?.type == MediaType.VIDEO
            val quality = when {
                bit <= 0 -> source.type ?: getString(R.string.more_source_number, index + 1)
                video && bit >= 240 -> bit.toString() + "p"
                else -> bit.toString() + "k"
            }
            val row = addSourceRow(body, source, owner, quality, selected, R.drawable.ic_disk) {
                if (!selected) {
                    PlayerManager.switchToSource(source)
                    dismiss()
                }
            }
            row.alpha = if (selected) 1f else 0.86f
        }
    }

    private fun showDownloadSources(data: ItemData, body: LinearLayout) {
        body.removeAllViews()
        setHeaderBackAction {
            body.removeAllViews()
            setHeaderBackAction(null)
            renderMenu(body, data)
        }
        addSectionTitle(body, getString(R.string.more_download_sources))
        viewLifecycleOwner.lifecycleScope.launch {
            val sources = runCatching { loadSources(data) }
                .getOrDefault(emptyList())
                .sortedByDescending { it.bit?.toIntOrNull() ?: 0 }
            if (item?.id != data.id || !isAdded) return@launch
            if (sources.isEmpty()) {
                addInfoRow(body, getString(R.string.more_no_sources), null)
                return@launch
            }
            sources.forEachIndexed { index, source ->
                val bit = source.bit?.toIntOrNull() ?: 0
                val video = data.type == "video" || data.type == "musicvideo"
                val quality = when {
                    bit <= 0 -> source.type ?: getString(R.string.more_source_number, index + 1)
                    video && bit >= 240 -> bit.toString() + "p"
                    else -> bit.toString() + "k"
                }
                val owner = source.owner?.name?.takeIf { it.isNotBlank() }
                    ?: Uri.parse(source.url).host.orEmpty()
                addSourceRow(body, source, owner, quality, false, R.drawable.ic_download) {
                    downloadSource(source, data, index)
                }
            }
        }
    }

    private suspend fun loadSources(data: ItemData): List<MediaSource> {
        return when (data.type) {
            "song" -> SongRepository().getByIds(listOf(data.id), requireFull = true).single().sources
            "podcast" -> PodcastRepository().getByIds(listOf(data.id), requireFull = true).single().sources
            "video" -> VideoRepository().getByIds(listOf(data.id), requireFull = true).single().sources
            "musicvideo" -> MusicVideoRepository().getByIds(listOf(data.id), requireFull = true).single().sources
            else -> emptyList()
        }
    }

    private fun downloadSource(source: MediaSource, data: ItemData, index: Int) {
        if (
            Build.VERSION.SDK_INT <= 28 &&
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingDownload = Triple(source, data, index)
            storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            return
        }
        enqueueDownload(source, data, index)
    }

    private fun enqueueDownload(source: MediaSource, data: ItemData, index: Int) {
        try {
            val video = data.type == "video" || data.type == "musicvideo"
            val base = data.title.ifBlank { "hamrahang-" + data.id }
            val safeBase = base.filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '_' }
                .trim().ifBlank { "hamrahang-" + data.id }
            val filename = safeBase + "-" + (source.bit ?: index.toString()) +
                if (video) ".mp4" else ".mp3"
            val request = DownloadManager.Request(Uri.parse(source.url))
                .setTitle(base)
                .setDescription(getString(R.string.more_download))
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setDestinationInExternalPublicDir(
                    android.os.Environment.DIRECTORY_DOWNLOADS,
                    filename
                )
            val manager = requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            showMessage(getString(R.string.more_download_started))
            dismiss()
        } catch (_: Exception) {
            showMessage(getString(R.string.more_download_failed))
        }
    }

    private fun openContentPage(data: ItemData, type: ContentType) {
        val host = activity as? MainActivity ?: return
        val queueToken = if (type == ContentType.SONG || type == ContentType.PODCAST) {
            originQueueToken.also { originQueueToken = null }
        } else null
        dismiss()
        host.window.decorView.post {
            when (type) {
                ContentType.SONG, ContentType.PODCAST ->
                    host.openAudioDetail(data.id, type, queueToken = queueToken)
                ContentType.VIDEO, ContentType.MUSICVIDEO -> host.openVideoDetail(
                    data.id, data.title, data.artists.joinToString(" · "), data.artwork, type
                )
                ContentType.LIVE -> {
                    if (data.liveIsVideo) {
                        host.openVideoDetail(
                            data.id, data.title, data.artists.joinToString(" · "), data.artwork, ContentType.LIVE
                        )
                    } else {
                        host.openLiveDetail(data.id.removePrefix("live_"))
                    }
                }
                ContentType.ALBUM -> host.openAlbum(data.id)
                ContentType.PLAYLIST -> host.openPlaylist(data.id)
                ContentType.ARTIST -> host.openArtist(data.id)
            }
        }
    }

    private fun showArtists(data: ItemData, body: LinearLayout) {
        body.removeAllViews()
        setHeaderBackAction {
            body.removeAllViews()
            setHeaderBackAction(null)
            renderMenu(body, data)
        }
        addSectionTitle(body, getString(R.string.more_artists))
        viewLifecycleOwner.lifecycleScope.launch {
            val artists = runCatching {
                val ids = data.artistIds
                val cached = ArtistRepository().getByIds(ids)
                if (cached.isNotEmpty()) cached else when (data.type) {
                    "song" -> SongRepository().getByIds(listOf(data.id), requireFull = true).single().artists
                    "podcast" -> PodcastRepository().getByIds(listOf(data.id), requireFull = true).single().artists
                    "video" -> VideoRepository().getByIds(listOf(data.id), requireFull = true).single().artists
                    "musicvideo" -> MusicVideoRepository().getByIds(listOf(data.id), requireFull = true).single().artists
                    else -> emptyList()
                }
            }.getOrDefault(emptyList())
            if (artists.isEmpty()) {
                data.artists.forEach { addInfoRow(body, it, null) }
            } else {
                artists.forEach { artist ->
                    addActionRow(body, ir.hamrahang.core.R.drawable.ic_artist, artist.displayTitle()) {
                        val host = activity as? MainActivity
                        dismiss()
                        host?.window?.decorView?.post { host.openArtist(artist.id) }
                    }
                }
            }
        }
    }

    private fun addItemToQueue(data: ItemData, type: ContentType) {
        viewLifecycleOwner.lifecycleScope.launch {
            val next = try {
                when (type) {
                    ContentType.SONG -> SongRepository().getSong(data.id).let {
                        PlaybackItem(it.id, it.displayTitle(), it.thumb, it.artists, type)
                    }
                    ContentType.PODCAST -> PodcastRepository().getPodcast(data.id).let {
                        PlaybackItem(it.id, it.displayTitle(), it.thumb, it.artists, type)
                    }
                    ContentType.VIDEO -> VideoRepository().getVideo(data.id).let {
                        PlaybackItem(it.id, it.displayTitle(), it.thumb, it.artists, type)
                    }
                    ContentType.MUSICVIDEO -> MusicVideoRepository().getMusicVideo(data.id).let {
                        PlaybackItem(it.id, it.displayTitle(), it.thumb, it.artists, type)
                    }
                    else -> return@launch
                }
            } catch (_: Exception) {
                showMessage(getString(R.string.more_action_failed))
                return@launch
            }
            if (PlaybackManager.addToQueue(next)) {
                showMessage(getString(R.string.more_added_queue))
                bodyRefresh()
            } else showMessage(getString(R.string.more_queue_unavailable))
        }
    }

    private fun bodyRefresh() {
        val root = view ?: return
        render(root)
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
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
                applyTouchRipple(this)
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
        artistIds = bundle.getStringArrayList(ARG_ARTIST_IDS).orEmpty(),
        type = bundle.getString(ARG_TYPE).orEmpty(),
        playCount = (bundle.get(ARG_PLAY_COUNT) as? Number)?.toLong(),
        albumName = bundle.getString(ARG_ALBUM),
        release = bundle.getString(ARG_RELEASE),
        liveIsVideo = bundle.getBoolean(ARG_LIVE_IS_VIDEO)
    )

    private fun updateItemForDownload(next: ItemData) {
        item = next
        downloadMode = true
        clearOptionsMode = false
        devicesMode = false
        loadedSources = null
        detailJob?.cancel()
        view?.let(::renderDownload)
    }

    private fun updateItemForPlaybackSources(next: ItemData) {
        item = next
        playbackSourcesMode = true
        downloadMode = false
        clearOptionsMode = false
        devicesMode = false
        loadedSources = null
        detailJob?.cancel()
        view?.let { root ->
            render(root, fetchDetails = false)
            content?.let { renderPlaybackSources(next, it) }
        }
    }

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
        const val RESULT_FOLLOWED = "followed"

        fun followResultKey(artistId: String) = "artist_follow_$artistId"
        private const val KEY_SAVED_ITEM = "saved_more_item"
        private const val KEY_QUEUE_TOKEN = "saved_origin_queue_token"
        private const val ARG_QUEUE_TOKEN = "origin_queue_token"
        private const val KEY_CLEAR_OPTIONS = "saved_clear_options"
        private const val KEY_DEVICES = "saved_devices_mode"
        private const val KEY_DOWNLOAD = "saved_download_mode"
        private const val KEY_PLAYBACK_SOURCES = "saved_playback_sources_mode"
        private const val ARG_CLEAR_OPTIONS = "clear_options"
        private const val ARG_DEVICES = "devices_mode"
        private const val ARG_DOWNLOAD = "download_mode"
        private const val ARG_PLAYBACK_SOURCES = "playback_sources_mode"
        private const val ARG_ID = "item_id"
        private const val ARG_TITLE = "item_title"
        private const val ARG_ARTWORK = "item_artwork"
        private const val ARG_ARTISTS = "item_artists"
        private const val ARG_ARTIST_IDS = "item_artist_ids"
        private const val ARG_TYPE = "item_type"
        private const val ARG_PLAY_COUNT = "item_play_count"
        private const val ARG_ALBUM = "item_album"
        private const val ARG_RELEASE = "item_release"
        private const val ARG_LIVE_IS_VIDEO = "item_live_is_video"

        private fun bundleFor(item: ItemData) = bundleOf(
            ARG_ID to item.id,
            ARG_TITLE to item.title,
            ARG_ARTWORK to item.artwork,
            ARG_ARTISTS to ArrayList(item.artists),
            ARG_ARTIST_IDS to ArrayList(item.artistIds),
            ARG_TYPE to item.type,
            ARG_PLAY_COUNT to item.playCount,
            ARG_ALBUM to item.albumName,
            ARG_RELEASE to item.release,
            ARG_LIVE_IS_VIDEO to item.liveIsVideo
        )

        private fun from(item: PlaybackItem): ItemData {
            val info = PlayerState.playbackInfo.value
            val isCurrent = item.id == info.mediaId || item.id == PlayerManager.getCurrentMedia()?.id
            return ItemData(
                id = item.publicId ?: item.id,
                title = item.title,
                artwork = item.artwork?.toString(),
                artists = item.artists.map { it.displayTitle() },
                artistIds = item.artists.map { it.id },
                type = item.contentType.apiKey,
                playCount = item.playCount ?: if (isCurrent) info.metadata?.ncp else null,
                albumName = if (isCurrent) info.album?.displayTitle() else null,
                release = if (isCurrent) info.metadata?.rls else null,
                liveIsVideo = item.liveMedia?.type == MediaType.VIDEO
            )
        }

        fun showPlaybackSources(manager: FragmentManager, item: PlaybackItem) {
            if (manager.isStateSaved) return
            if (DeviceQueue.isDeviceId(item.id)) {
                DeviceMoreSheet.show(manager, item)
                return
            }
            val next = from(item)
            val existing = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (existing != null && existing.isAdded) {
                existing.updateItemForPlaybackSources(next)
            } else {
                MoreSheetDialogFragment().apply {
                    arguments = bundleFor(next).apply {
                        putBoolean(ARG_PLAYBACK_SOURCES, true)
                    }
                }.show(manager, TAG)
            }
        }

        fun show(
            manager: FragmentManager,
            item: PlaybackItem,
            section: HomeSection? = null,
            index: Int = 0,
            originQueueToken: String? = null
        ) {
            if (manager.isStateSaved) return
            // Files on the phone have their own menu.
            if (DeviceQueue.isDeviceId(item.id)) {
                DeviceMoreSheet.show(manager, item)
                return
            }
            val next = from(item)
            val queueToken = section?.let { DetailPlaybackQueueStore.putSection(it, index) }
                ?: DetailPlaybackQueueStore.duplicate(originQueueToken)
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.updateItem(next)
                current.originQueueToken?.let(DetailPlaybackQueueStore::remove)
                current.originQueueToken = queueToken
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleFor(next).apply {
                    putString(ARG_QUEUE_TOKEN, queueToken)
                }
            }.show(manager, TAG)
        }

        fun showClearOptions(manager: FragmentManager) {
            if (manager.isStateSaved) return
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.switchToClearOptions()
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleOf(ARG_CLEAR_OPTIONS to true)
            }.show(manager, TAG)
        }

        fun showDevices(manager: FragmentManager) {
            if (manager.isStateSaved) return
            val current = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (current != null && current.isAdded) {
                current.switchToDevices()
                return
            }
            MoreSheetDialogFragment().apply {
                arguments = bundleOf(ARG_DEVICES to true)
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

        fun showDownloadCurrent(manager: FragmentManager) {
            if (manager.isStateSaved) return
            val info = PlayerState.playbackInfo.value
            val current = PlaybackManager.currentItem.value
            val playbackItem = current ?: PlaybackItem(
                id = info.mediaId ?: return,
                publicId = info.mediaId,
                title = info.title,
                artwork = info.artwork,
                artists = info.artists,
                contentType = if (info.mediaType == MediaType.VIDEO) ContentType.VIDEO else ContentType.SONG
            )
            if (DeviceQueue.isDeviceId(playbackItem.id)) {
                DeviceMoreSheet.show(manager, playbackItem)
                return
            }
            val next = from(playbackItem)
            val existing = manager.findFragmentByTag(TAG) as? MoreSheetDialogFragment
            if (existing != null && existing.isAdded) {
                existing.updateItemForDownload(next)
            } else {
                MoreSheetDialogFragment().apply {
                    arguments = bundleFor(next).apply { putBoolean(ARG_DOWNLOAD, true) }
                }.show(manager, TAG)
            }
        }

    }
}
