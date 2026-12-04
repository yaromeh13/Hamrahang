package ir.hamrahang.tv.ui

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.auth.AuthSessionStore
import ir.hamrahang.tv.data.playlist.PlaylistRepository
import ir.hamrahang.tv.data.local.entity.PlaylistEntity
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.ui.message.MessageManager
import ir.hamrahang.tv.util.displayTitle
import kotlinx.coroutines.launch

/**
 * Shared More panel styled like the web More menu and the native Settings cards.
 */
object MoreOptionsPanel {

    fun show(
        fragment: Fragment,
        item: PlaybackItem,
        returnFocus: View? = null,
        playlistLocalId: String? = null,
        canRenamePlaylist: Boolean = false,
        onPlaylistRenamed: ((String) -> Unit)? = null
    ) {
        val context = fragment.requireContext()
        val dialog = Dialog(context)
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
            clipToPadding = false
            setPadding(16.dp(context), 12.dp(context), 16.dp(context), 8.dp(context))
            background = context.getDrawable(R.drawable.bg_setting_player)
        }
        val scroll = ScrollView(context).apply {
            isFillViewport = false
            clipChildren = false
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(content)
        }
        populate(
            fragment, content, item, playlistLocalId, canRenamePlaylist, onPlaylistRenamed
        ) { dialog.dismiss() }
        dialog.setContentView(scroll)
        dialog.window?.let { window ->
            window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window.setLayout(
                (context.resources.displayMetrics.widthPixels * 0.85f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        dialog.setOnDismissListener { returnFocus?.requestFocus() }
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.85f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        content.post { firstFocusable(content)?.requestFocus() }
    }

    fun showCreatePlaylist(
        fragment: Fragment,
        onCreated: (PlaylistEntity) -> Unit
    ) {
        val context = fragment.requireContext()
        if (!AuthSessionStore.isLoggedIn(context)) {
            MessageManager.info(context.getString(R.string.playlist_login_required))
            return
        }
        val dialog = Dialog(context)
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = context.getDrawable(R.drawable.bg_setting_player)
            setPadding(28.dp(context), 24.dp(context), 28.dp(context), 22.dp(context))
        }
        populateCreatePlaylistPanel(
            fragment = fragment,
            panel = panel,
            onCancel = { dialog.dismiss() },
            onCreated = {
                dialog.dismiss()
                onCreated(it)
            }
        )
        dialog.setContentView(panel)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.72f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        panel.findViewWithTag<EditText>("playlist_name")?.requestFocus()
    }

    fun showAddToPlaylist(
        fragment: Fragment,
        item: PlaybackItem,
        returnFocus: View? = null
    ) {
        val context = fragment.requireContext()
        val repository = PlaylistRepository(context)
        val dialog = Dialog(context)
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = context.getDrawable(R.drawable.bg_setting_player)
            setPadding(24.dp(context), 20.dp(context), 24.dp(context), 20.dp(context))
        }
        var selected: PlaylistEntity? = null
        lateinit var renderPicker: (List<PlaylistEntity>) -> Unit

        fun showCreateMode() {
            populateCreatePlaylistPanel(
                fragment = fragment,
                panel = panel,
                onCancel = {
                    fragment.viewLifecycleOwner.lifecycleScope.launch {
                        renderPicker(repository.getPlaylists())
                    }
                },
                onCreated = { created ->
                    selected = created
                    fragment.viewLifecycleOwner.lifecycleScope.launch {
                        renderPicker(repository.getPlaylists())
                    }
                }
            )
        }

        renderPicker = { playlists ->
            if (selected == null || playlists.none { it.localId == selected?.localId }) {
                selected = playlists.firstOrNull()
            }
            panel.removeAllViews()
            panel.addView(TextView(context).apply {
                text = "Add to Playlist"
                textSize = 23f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            })
            val horizontal = HorizontalScrollView(context).apply {
                isHorizontalScrollBarEnabled = false
                clipChildren = false
                clipToPadding = false
            }
            val list = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            horizontal.addView(list)
            playlists.forEach { playlist ->
                val card = TextView(context).apply {
                    text = playlist.name + "\n" + playlist.itemCount + " items"
                    textSize = 17f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    background = context.getDrawable(R.drawable.bg_setting_option)
                    isFocusable = true
                    isFocusableInTouchMode = true
                    setPadding(18.dp(context), 12.dp(context), 18.dp(context), 12.dp(context))
                    setOnClickListener {
                        selected = playlist
                        for (i in 0 until list.childCount) {
                            list.getChildAt(i).alpha = if (list.getChildAt(i) === this) 1f else 0.58f
                        }
                    }
                }
                if (playlist.localId == selected?.localId) card.alpha = 1f else card.alpha = 0.72f
                list.addView(card, LinearLayout.LayoutParams(190.dp(context), 126.dp(context)).apply {
                    marginEnd = 12.dp(context)
                })
            }
            panel.addView(horizontal, LinearLayout.LayoutParams(-1, 140.dp(context)).apply {
                topMargin = 20.dp(context)
            })
            val actions = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(panelButton(context, "Add") {
                val target = selected
                if (target == null) {
                    MessageManager.warning("Select a playlist")
                } else {
                    fragment.viewLifecycleOwner.lifecycleScope.launch {
                        runCatching { repository.addItem(target, item) }
                            .onSuccess { added ->
                                dialog.dismiss()
                                MessageManager.success(if (added) "Added to playlist" else "Already in playlist")
                            }
                            .onFailure {
                                MessageManager.error(
                                    when (it.message) {
                                        "item_limit" -> "Playlist item limit reached"
                                        "unsupported_item_type" -> "This item type cannot be added"
                                        else -> "Unable to add item"
                                    }
                                )
                            }
                    }
                }
            }, LinearLayout.LayoutParams(0, 58.dp(context), 1f))
            actions.addView(panelButton(context, "Cancel") { dialog.dismiss() },
                LinearLayout.LayoutParams(0, 58.dp(context), 1f).apply { marginStart = 12.dp(context) })
            actions.addView(panelButton(context, "Create New") { showCreateMode() },
                LinearLayout.LayoutParams(0, 58.dp(context), 1f).apply { marginStart = 12.dp(context) })
            panel.addView(actions, LinearLayout.LayoutParams(-1, 58.dp(context)).apply {
                topMargin = 18.dp(context)
            })
            if (playlists.isNotEmpty()) {
                val focusIndex = playlists.indexOfFirst { it.localId == selected?.localId }.let {
                    if (it >= 0) it else 0
                }
                list.getChildAt(focusIndex)?.requestFocus()
            } else {
                actions.getChildAt(2)?.requestFocus()
            }
        }

        dialog.setContentView(panel)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.82f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.setOnDismissListener { returnFocus?.requestFocus() }
        fragment.viewLifecycleOwner.lifecycleScope.launch {
            renderPicker(repository.getPlaylists())
        }
    }

    private fun showRenamePlaylistDialog(
        fragment: Fragment,
        playlistLocalId: String,
        initialName: String,
        onRenamed: (String) -> Unit
    ) {
        val context = fragment.requireContext()
        val repository = PlaylistRepository(context)
        val dialog = Dialog(context)
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = context.getDrawable(R.drawable.bg_setting_player)
            setPadding(28.dp(context), 24.dp(context), 28.dp(context), 22.dp(context))
        }
        panel.addView(TextView(context).apply {
            text = context.getString(R.string.playlist_rename)
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })
        val input = EditText(context).apply {
            tag = "playlist_name"
            setText(initialName)
            hint = context.getString(R.string.playlist_name_hint)
            setSingleLine(true)
            textSize = 19f
            setTextColor(Color.WHITE)
            setHintTextColor(0xFFAAAAAA.toInt())
            background = context.getDrawable(R.drawable.bg_search_input)
            setPadding(16.dp(context), 8.dp(context), 16.dp(context), 8.dp(context))
        }
        panel.addView(input, LinearLayout.LayoutParams(-1, 58.dp(context)).apply {
            topMargin = 20.dp(context)
        })
        val actions = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(panelButton(context, context.getString(R.string.cancel)) { dialog.dismiss() },
            LinearLayout.LayoutParams(0, 58.dp(context), 1f))
        lateinit var save: TextView
        save = panelButton(context, context.getString(R.string.save)) {
            val name = input.text.toString().trim()
            if (name.isBlank()) {
                MessageManager.warning(context.getString(R.string.playlist_name_required))
            } else {
                save.isEnabled = false
                fragment.viewLifecycleOwner.lifecycleScope.launch {
                    runCatching { repository.renamePlaylist(playlistLocalId, name) }
                        .onSuccess {
                            dialog.dismiss()
                            MessageManager.success(context.getString(R.string.playlist_renamed))
                            onRenamed(it.name)
                        }
                        .onFailure {
                            save.isEnabled = true
                            MessageManager.error(
                                if (it.message == "login_required") {
                                    context.getString(R.string.playlist_login_required)
                                } else {
                                    context.getString(R.string.playlist_rename_failed)
                                }
                            )
                        }
                }
            }
        }
        actions.addView(save, LinearLayout.LayoutParams(0, 58.dp(context), 1f).apply {
            marginStart = 12.dp(context)
        })
        panel.addView(actions, LinearLayout.LayoutParams(-1, 58.dp(context)).apply {
            topMargin = 18.dp(context)
        })
        dialog.setContentView(panel)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.72f).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        input.requestFocus()
        input.setSelection(input.text.length)
    }

    private fun populateCreatePlaylistPanel(
        fragment: Fragment,
        panel: LinearLayout,
        onCancel: () -> Unit,
        onCreated: (PlaylistEntity) -> Unit
    ) {
        val context = fragment.requireContext()
        val repository = PlaylistRepository(context)
        panel.removeAllViews()
        panel.orientation = LinearLayout.VERTICAL
        panel.addView(TextView(context).apply {
            text = "Create New Playlist"
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })
        val input = EditText(context).apply {
            tag = "playlist_name"
            hint = "Playlist name"
            setSingleLine(true)
            textSize = 19f
            setTextColor(Color.WHITE)
            setHintTextColor(0xFFAAAAAA.toInt())
            background = context.getDrawable(R.drawable.bg_search_input)
            setPadding(16.dp(context), 8.dp(context), 16.dp(context), 8.dp(context))
        }
        panel.addView(input, LinearLayout.LayoutParams(-1, 58.dp(context)).apply {
            topMargin = 20.dp(context)
        })
        val actions = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        actions.addView(panelButton(context, "Cancel", onCancel),
            LinearLayout.LayoutParams(0, 58.dp(context), 1f))
        lateinit var save: TextView
        save = panelButton(context, "Save") {
            val name = input.text.toString().trim()
            if (name.isBlank()) {
                MessageManager.warning("Enter a playlist name")
            } else {
                save.isEnabled = false
                fragment.viewLifecycleOwner.lifecycleScope.launch {
                    runCatching { repository.createPlaylist(name) }
                        .onSuccess {
                            MessageManager.success("Playlist created")
                            onCreated(it)
                        }
                        .onFailure {
                            save.isEnabled = true
                            MessageManager.error(
                                when (it.message) {
                                    "playlist_limit" -> "Playlist limit reached"
                                    "login_required" -> "Sign in to create playlists"
                                    else -> "Unable to create playlist"
                                }
                            )
                        }
                }
            }
        }
        actions.addView(save, LinearLayout.LayoutParams(0, 58.dp(context), 1f).apply {
            marginStart = 12.dp(context)
        })
        panel.addView(actions, LinearLayout.LayoutParams(-1, 58.dp(context)).apply {
            topMargin = 18.dp(context)
        })
        input.requestFocus()
    }

    private fun panelButton(
        context: android.content.Context,
        label: String,
        action: () -> Unit
    ): TextView = TextView(context).apply {
        text = label
        textSize = 18f
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        isFocusable = true
        isFocusableInTouchMode = true
        isClickable = true
        background = context.getDrawable(R.drawable.bg_setting_option)
        setOnClickListener { action() }
    }

    fun populate(
        fragment: Fragment,
        container: LinearLayout,
        item: PlaybackItem,
        playlistLocalId: String? = null,
        canRenamePlaylist: Boolean = false,
        onPlaylistRenamed: ((String) -> Unit)? = null,
        close: () -> Unit = {}
    ) {
        container.removeAllViews()
        container.orientation = LinearLayout.VERTICAL
        val context = fragment.requireContext()
        val favoriteId = (item.publicId ?: item.id).toLongOrNull()

        val mainContent = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            clipChildren = false
            clipToPadding = false
        }
        val infoColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP or Gravity.START
            clipChildren = false
            clipToPadding = false
        }
        val cover = ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = item.title
        }
        Glide.with(fragment)
            .load(item.artwork)
            .transform(CenterCrop(), RoundedCorners(12.dp(context)))
            .placeholder(ir.hamrahang.core.R.drawable.ic_song)
            .error(ir.hamrahang.core.R.drawable.ic_song)
            .into(cover)
        infoColumn.addView(cover, LinearLayout.LayoutParams(
            220.dp(context), 220.dp(context)
        ))
        infoColumn.addView(TextView(context).apply {
            text = item.title
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(4.dp(context), 12.dp(context), 4.dp(context), 0)
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        val artistNames = item.artists.joinToString("  •  ") { it.displayTitle() }
        if (artistNames.isNotBlank()) {
            infoColumn.addView(TextView(context).apply {
                text = artistNames
                textSize = 17f
                setTextColor(0xFFFFB7B7.toInt())
                gravity = Gravity.CENTER
                maxLines = 2
                setPadding(4.dp(context), 6.dp(context), 4.dp(context), 0)
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        item.playCount?.let { count ->
            infoColumn.addView(TextView(context).apply {
                text = "$count Plays"
                textSize = 17f
                setTextColor(0xFFBDBDBD.toInt())
                gravity = Gravity.CENTER
                setPadding(4.dp(context), 10.dp(context), 4.dp(context), 0)
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        mainContent.addView(infoColumn, LinearLayout.LayoutParams(
            220.dp(context), ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        val actionsColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
            clipToPadding = false
            setPadding(12.dp(context), 0, 0, 0)
        }
        mainContent.addView(actionsColumn, LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ))
        container.addView(mainContent, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        var bookmarked = false
        var bookmarkStateReady = favoriteId == null
        lateinit var bookmarkCard: View
        val favoriteLabel = if (item.contentType == ContentType.ARTIST) "Follow" else "Bookmark"
        val favoriteDoneLabel = if (item.contentType == ContentType.ARTIST) "Following" else "Bookmarked"
        val isArtist = item.contentType == ContentType.ARTIST
        val favoriteIcon = if (isArtist) ir.hamrahang.core.R.drawable.ic_artist else R.drawable.ic_bookmark_outline

        fun renderFavoriteState(saved: Boolean) {
            bookmarked = saved
            bookmarkCard.tag = if (saved) "bookmarked" else "bookmark"
            bookmarkCard.findViewWithTag<TextView>("action_label")?.text =
                if (saved) favoriteDoneLabel else favoriteLabel
            if (!isArtist) {
                bookmarkCard.findViewWithTag<ImageView>("action_icon")?.setImageResource(
                    if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_outline
                )
            }
        }

        bookmarkCard = addTopAction(
            context, actionsColumn, favoriteIcon, favoriteLabel
        ) {
            if (favoriteId == null) {
                MessageManager.info("This item cannot be bookmarked")
            } else if (bookmarkStateReady) {
                fragment.viewLifecycleOwner.lifecycleScope.launch {
                    val updated = FavoriteManager.toggle(favoriteId, item.contentType)
                    renderFavoriteState(updated)
                    MessageManager.info(
                        when {
                            isArtist && updated -> "Artist followed"
                            isArtist -> "Artist unfollowed"
                            updated -> "Added to bookmarks"
                            else -> "Removed from bookmarks"
                        }
                    )
                }
            }
        }

        if (favoriteId != null) {
            // Wait for the persisted state before allowing a toggle.
            // This prevents the default outline from racing with the database result.
            bookmarkCard.isClickable = false
            fragment.viewLifecycleOwner.lifecycleScope.launch {
                runCatching {
                    FavoriteManager.isFavorite(favoriteId, item.contentType)
                }.onSuccess { saved ->
                    renderFavoriteState(saved)
                    bookmarkStateReady = true
                    bookmarkCard.isClickable = true
                }.onFailure { error ->
                    android.util.Log.e(
                        "MoreOptionsPanel",
                        "Unable to load saved favorite state",
                        error
                    )
                    bookmarkStateReady = true
                    bookmarkCard.isClickable = true
                }
            }
        }

        if (item.contentType != ContentType.PLAYLIST && item.contentType != ContentType.LIVE) {
            addTopAction(context, actionsColumn, R.drawable.ic_add_circle, "to Queue") {
                val added = ir.hamrahang.tv.playback.PlaybackManager.addToQueue(item)
                when {
                    added -> MessageManager.info("Adding items to the queue")
                    ir.hamrahang.tv.playback.PlaybackManager.session.value?.items?.any {
                        it.id == item.id && it.contentType == item.contentType
                    } == true -> MessageManager.info("Already in the current queue")
                    else -> MessageManager.info("Unable to add this item to the queue")
                }
            }
        }
        if (item.contentType in setOf(
                ContentType.SONG,
                ContentType.PODCAST,
                ContentType.MUSICVIDEO,
                ContentType.VIDEO
            ) && AuthSessionStore.isLoggedIn(context)
        ) {
            addTopAction(context, actionsColumn, R.drawable.ic_add_circle, "to Playlist") {
                showAddToPlaylist(fragment, item)
            }
        }
        if (item.contentType == ContentType.PLAYLIST && canRenamePlaylist && playlistLocalId != null) {
            addTopAction(
                context, actionsColumn, ir.hamrahang.core.R.drawable.ic_playlist, context.getString(R.string.playlist_rename)
            ) {
                showRenamePlaylistDialog(
                    fragment = fragment,
                    playlistLocalId = playlistLocalId,
                    initialName = item.title,
                    onRenamed = { updatedName -> onPlaylistRenamed?.invoke(updatedName) }
                )
            }
        }

        addTopAction(
            context,
            actionsColumn,
            R.drawable.ic_error,
            if (item.contentType == ContentType.PLAYLIST) "Report playlist" else "Report"
        ) {
            MessageManager.info(
                if (item.contentType == ContentType.PLAYLIST) {
                    "Reporting playlists via TV is not yet available."
                } else {
                    "Reporting via TV is not yet available."
                }
            )
        }

        val destinationLabel = when (item.contentType) {
            ContentType.SONG -> "Go to song"
            ContentType.PODCAST -> "Go to podcast"
            ContentType.ALBUM -> "Go to album"
            ContentType.VIDEO -> "Go to video"
            ContentType.MUSICVIDEO -> "Go to music video"
            ContentType.ARTIST -> "Go to artist"
            ContentType.PLAYLIST -> "Go to playlist"
            ContentType.LIVE -> null
        }
        if (destinationLabel != null) {
            addNavigationAction(
                context, actionsColumn,
                mediaIcon(item.contentType),
                destinationLabel
            ) {
                close()
                when (item.contentType) {
                    ContentType.PLAYLIST -> {
                        val localId = playlistLocalId ?: item.id
                        UiNavigator.runAfterPlayerDismiss {
                            UiNavigator.openPlaylist(localId)
                        }
                    }
                    ContentType.ARTIST -> {
                        val artist = ir.hamrahang.tv.domain.artist.Artist(
                            id = item.id,
                            name = item.title
                        )
                        UiNavigator.runAfterPlayerDismiss { UiNavigator.openArtist(artist) }
                    }
                    ContentType.LIVE -> Unit
                    else -> {
                        UiNavigator.runAfterPlayerDismiss {
                            UiNavigator.openMediaDetail(item.contentType, item.id)
                        }
                    }
                }
            }
        }

        if (item.contentType != ContentType.ARTIST && item.artists.isNotEmpty()) {
            addNavigationAction(
                context, actionsColumn, ir.hamrahang.core.R.drawable.ic_artist, "Go to artist"
            ) {
                close()
                UiNavigator.runAfterPlayerDismiss {
                    UiNavigator.openArtist(item.artists.first())
                }
            }
        }
    }

    private fun addTopAction(
        context: android.content.Context,
        container: LinearLayout,
        icon: Int,
        label: String,
        action: () -> Unit
    ): View {
        var row = container.findViewWithTag<LinearLayout>("top_actions")
        if (row == null) {
            row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                clipChildren = false
                clipToPadding = false
                tag = "top_actions"
            }
            container.addView(row, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 104.dp(context)
            ).apply { bottomMargin = 12.dp(context) })
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isFocusable = true
            isFocusableInTouchMode = true
            isClickable = true
            background = context.getDrawable(R.drawable.bg_setting_option)
            setPadding(6.dp(context), 8.dp(context), 6.dp(context), 8.dp(context))
            setOnClickListener { action() }
        }
        val actionIcon = ImageView(context).apply {
            tag = "action_icon"
            setImageResource(icon)
            imageTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(44.dp(context), 44.dp(context))
        }
        card.addView(actionIcon)
        card.setOnFocusChangeListener { view, hasFocus ->
            actionIcon.animate()
                .scaleX(if (hasFocus) 1.28f else 1f)
                .scaleY(if (hasFocus) 1.28f else 1f)
                .setDuration(170)
                .start()
        }
        card.addView(TextView(context).apply {
            text = label
            tag = "action_label"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 1
            setPadding(0, 6.dp(context), 0, 0)
        })
        val params = LinearLayout.LayoutParams(0, 104.dp(context), 1f)
        if (row.childCount > 0) params.marginStart = 6.dp(context)
        row.addView(card, params)
        row.post {
            val gap = 6.dp(context)
            val tileSize = minOf(
                104.dp(context),
                ((row.width - gap * 3) / 4).coerceAtLeast(1)
            )
            for (index in 0 until row.childCount) {
                val child = row.getChildAt(index)
                child.layoutParams = (child.layoutParams as LinearLayout.LayoutParams).apply {
                    width = tileSize
                    height = tileSize
                }
            }
        }
        return card
    }

    private fun addNavigationAction(
        context: android.content.Context,
        container: LinearLayout,
        icon: Int,
        label: String,
        action: () -> Unit
    ) {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isFocusable = true
            isFocusableInTouchMode = true
            isClickable = true
            background = context.getDrawable(R.drawable.bg_setting_option)
            setPadding(22.dp(context), 10.dp(context), 22.dp(context), 10.dp(context))
            setOnClickListener { action() }
        }
        val navigationIcon = ImageView(context).apply {
            setImageResource(icon)
            imageTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            layoutParams = LinearLayout.LayoutParams(32.dp(context), 32.dp(context))
        }
        row.addView(navigationIcon)
        row.setOnFocusChangeListener { _, hasFocus ->
            navigationIcon.animate()
                .scaleX(if (hasFocus) 1.35f else 1f)
                .scaleY(if (hasFocus) 1.35f else 1f)
                .setDuration(170)
                .start()
        }
        row.addView(TextView(context).apply {
            text = label
            textSize = 19f
            setTextColor(Color.WHITE)
            setPadding(20.dp(context), 0, 0, 0)
        })
        container.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 64.dp(context)
        ).apply { bottomMargin = 10.dp(context) })
    }

    private fun mediaIcon(type: ContentType): Int = when (type) {
        ContentType.VIDEO, ContentType.MUSICVIDEO -> ir.hamrahang.core.R.drawable.ic_video
        ContentType.ARTIST -> ir.hamrahang.core.R.drawable.ic_artist
        ContentType.ALBUM -> ir.hamrahang.core.R.drawable.ic_album
        ContentType.PLAYLIST -> ir.hamrahang.core.R.drawable.ic_playlist
        else -> ir.hamrahang.core.R.drawable.ic_song
    }

    private fun firstFocusable(parent: ViewGroup): View? {
        for (index in 0 until parent.childCount) {
            val child = parent.getChildAt(index)
            if (child.isFocusable && child.visibility == View.VISIBLE) return child
            if (child is ViewGroup) firstFocusable(child)?.let { return it }
        }
        return null
    }

    private fun Int.dp(context: android.content.Context): Int =
        (this * context.resources.displayMetrics.density).toInt()
}
