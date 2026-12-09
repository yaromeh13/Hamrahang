package ir.hamrahang.tv.playback

import android.content.Context
import android.util.Log
import androidx.media3.common.Player
import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.data.local.playback.PlaybackHistoryRepository
import ir.hamrahang.tv.data.video.VideoRepository
import ir.hamrahang.tv.data.musicvideo.MusicVideoRepository
import ir.hamrahang.tv.data.podcast.PodcastRepository
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.domain.album.Album
import ir.hamrahang.tv.player.PlaybackArtwork
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerMedia
import ir.hamrahang.tv.player.PlayerState
import ir.hamrahang.tv.player.QueueCommand
import ir.hamrahang.tv.player.SourceSelector
import ir.hamrahang.tv.player.SourceQualityUtils
import ir.hamrahang.tv.settings.PlaybackQualityManager
import ir.hamrahang.tv.settings.SettingsManager
import ir.hamrahang.tv.util.CoverArtBinder
import ir.hamrahang.tv.util.displayTitle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object PlaybackManager {

    // Repositories // =========================================================
    private val songRepository = SongRepository()
    private val videoRepository = VideoRepository()
    private val musicVideoRepository = MusicVideoRepository()
    private val podcastRepository = PodcastRepository()
    private val albumRepository = AlbumRepository()
    private val liveRepository = LiveRepository()

    private val playbackHistoryRepository =
        PlaybackHistoryRepository(
            DatabaseProvider
                .database()
                .playbackHistoryDao()
        )

    // Coroutine
    // =========================================================
    private val supervisorJob = SupervisorJob()
    private val scope = CoroutineScope( Dispatchers.Main.immediate + supervisorJob )
    private var appContext: Context? = null
    private var playCurrentJob: Job? = null
    private var queueMetadataJob: Job? = null
    private var currentContentType: ContentType? = null

    // Session
    // --------------------------------------------------
    private val _session = MutableStateFlow<PlaybackSession?>(null)
    val session: StateFlow<PlaybackSession?> get() = _session

    // Current Queue Item
    // --------------------------------------------------
    private val _currentItem = MutableStateFlow<PlaybackItem?>(null)
    val currentItem: StateFlow<PlaybackItem?> get() = _currentItem

    private var autoPlayJob: Job? = null

    // Queue navigation state (mirrors web SN.player)
    private val playedInShuffle = mutableSetOf<String>()
    private val shuffleHistory = mutableListOf<String>()
    private var shuffleHistoryIndex = -1

    // Init
    // --------------------------------------------------

    fun init(context: Context) {
        if (appContext != null) return
        appContext = context.applicationContext
        PlayerState.setRepeatMode(
            when (SettingsManager.getRepeatMode()) {
                "one" -> Player.REPEAT_MODE_ONE
                "all" -> Player.REPEAT_MODE_ALL
                else -> Player.REPEAT_MODE_OFF
            }
        )
        PlayerState.setShuffle(false)
        scope.launch {
            _currentItem.collectLatest {
                it ?: return@collectLatest
                playCurrent()
            }
        }

        /*scope.launch {
            _currentItem.collectLatest { item ->
                item ?: return@collectLatest
                playCurrent()
            }
        }*/
        //scope.launch { _currentItem.collectLatest { if (it == null) return@collectLatest playCurrent() } }
        /*autoPlayJob =
            CoroutineScope(
                Dispatchers.Main
            ).launch {
                _currentItem.collectLatest { item ->
                    item ?: return@collectLatest
                    playCurrent()
                }
            }*/
    }

    // SESSION
    // ==================================================
    /**
     * Detach any previous queue before starting standalone media such as Live.
     * This prevents PlayerManager error/end callbacks from advancing an old song queue.
     */
    fun clearSession() {
        playCurrentJob?.cancel()
        autoPlayJob?.cancel()
        queueMetadataJob?.cancel()
        _session.value = null
        _currentItem.value = null
        currentContentType = null
        resetShuffleMemory()
    }

    fun start(newSession: PlaybackSession) {
        if (newSession.items.isEmpty()) {
            Log.e( "PLAYBACK", "Cannot start empty session" )
            return
        }
        if (
            newSession.currentIndex !in
            newSession.items.indices
        ) {
            Log.e( "PLAYBACK", "Invalid currentIndex=${newSession.currentIndex}" )
            return
        }
        queueMetadataJob?.cancel()
        resetShuffleMemory()
        _session.value = newSession
        // Connected to a TV: hand it the whole queue before the item starts loading.
        PlayerManager.onQueueSessionStarted(newSession)
        updateCurrentItem()
        if (!PlayerManager.isQueueHandedOff()) resolveQueueMetadata(newSession.sessionId)
    }

    // ---- Remote TV queue state mirroring (phone remains logical owner) ----

    /**
     * The item Next would pick, or null when that cannot be known in advance (shuffle picks at
     * random, Repeat One restarts the current item) or there is none. Has no side effects.
     */
    fun peekNextItem(): PlaybackItem? {
        val session = _session.value ?: return null
        val ui = PlayerState.uiState.value
        if (ui.shuffle || ui.repeatMode == Player.REPEAT_MODE_ONE) return null
        val index = nextQueueIndex(session, false)
        if (index < 0 || index == session.currentIndex) return null
        return session.items.getOrNull(index)
    }

    /**
     * The item Previous would pick, or null when that cannot be known in advance (shuffle)
     * or there is none. Has no side effects.
     */
    fun peekPreviousItem(): PlaybackItem? {
        val session = _session.value ?: return null
        if (PlayerState.uiState.value.shuffle) return null
        val index = previousQueueIndex(session)
        if (index < 0 || index == session.currentIndex) return null
        return session.items.getOrNull(index)
    }

    /** Snapshot of the current session queue for remote mirrors (e.g. DLNA ContentDirectory). */
    fun queueSnapshot(): List<PlaybackItem> {
        val session = _session.value ?: return emptyList()
        return session.items.toList()
    }

    fun queueCurrentKey(): String? {
        val session = _session.value ?: return null
        return session.items.getOrNull(session.currentIndex)?.let(::queueKey)
    }

    /** Starts a fresh remote handoff epoch without changing the phone-owned queue contents. */
    fun rotateSessionForRemoteHandoff(expectedSessionId: String): PlaybackSession? {
        val current = _session.value ?: return null
        if (current.sessionId != expectedSessionId) return null
        val updated = current.copy(
            sessionId = java.util.UUID.randomUUID().toString(),
            queueRevision = 0L
        )
        _session.value = updated
        return updated
    }

    /** Applies a TV playback-position report only for the current queue session/revision. */
    fun syncRemoteIndex(sessionId: String, revision: Long, key: String) {
        val current = _session.value ?: return
        if (current.sessionId != sessionId || revision < current.queueRevision) return
        val index = current.items.indexOfFirst { queueKey(it) == key }
        if (index < 0) return
        _session.value = current.copy(
            currentIndex = index,
            queueRevision = maxOf(current.queueRevision, revision)
        )
        current.items.getOrNull(index)?.let(::markPlayed)
        if (index != current.currentIndex) updateCurrentItem()
    }

    /** Legacy non-Hamrahang-TV remote target hook (for example DLNA URI tracking). */
    fun syncRemoteIndex(key: String) {
        val current = _session.value ?: return
        val index = current.items.indexOfFirst { queueKey(it) == key }
        if (index < 0 || index == current.currentIndex) return
        _session.value = current.copy(
            currentIndex = index,
            queueRevision = current.queueRevision + 1L
        )
        current.items.getOrNull(index)?.let(::markPlayed)
        updateCurrentItem()
    }

    /** Mirrors a TV queue edit only when it belongs to this logical session and is not stale. */
    fun applyRemoteOrder(sessionId: String, revision: Long, keys: List<String>) {
        val current = _session.value ?: return
        if (current.sessionId != sessionId || revision < current.queueRevision) return
        val byKey = current.items.associateBy(::queueKey)
        val items = keys.mapNotNull { byKey[it] }
        if (keys.isEmpty()) {
            queueMetadataJob?.cancel()
            _session.value = null
            _currentItem.value = null
            currentContentType = null
            PlayerManager.stop()
            return
        }
        if (items.size != keys.size) return
        val currentKey = current.items.getOrNull(current.currentIndex)?.let(::queueKey)
        val index = items.indexOfFirst { queueKey(it) == currentKey }.takeIf { it >= 0 } ?: 0
        _session.value = current.copy(
            items = items,
            currentIndex = index,
            queueRevision = maxOf(current.queueRevision, revision)
        )
        if (index != current.currentIndex || items != current.items) updateCurrentItem()
    }

    fun applyRemoteMode(sessionId: String, revision: Long, shuffle: Boolean, repeatMode: Int) {
        val current = _session.value ?: return
        if (current.sessionId != sessionId || revision < current.queueRevision) return
        if (PlayerState.uiState.value.shuffle != shuffle) resetShuffleMemory()
        PlayerState.setShuffle(shuffle)
        PlayerState.setRepeatMode(repeatMode)
        _session.value = current.copy(queueRevision = maxOf(current.queueRevision, revision))
    }

    // CURRENT ITEM
    // ==================================================

    private fun updateCurrentItem() {

        val session =
            _session.value
                ?: return

        _currentItem.value =
            session.items.getOrNull(
                session.currentIndex
            )
    }

    /**
     * Apply a queue order selected in the UI without restarting the current media.
     * The current item is tracked by its media identity, not by its old index.
     */
    fun reorder(items: List<PlaybackItem>) {
        val current = _session.value ?: return
        if (items.size != current.items.size) return

        fun key(item: PlaybackItem) = "${item.contentType.value}:${item.id}"
        if (items.map(::key).toSet() != current.items.map(::key).toSet()) return

        val currentKey = current.items.getOrNull(current.currentIndex)?.let(::key)
        val newIndex = items.indexOfFirst { key(it) == currentKey }
        if (newIndex == -1) return

        PlayerManager.sendQueueCommand(QueueCommand.Reorder(items.map(::queueKey)))
        _session.value = current.copy(
            items = items.toList(),
            currentIndex = newIndex,
            queueRevision = current.queueRevision + 1L
        )
    }

    /**
     * Append a playable item to the active queue without changing the current item.
     * The queue may contain both audio and video; each item determines its own player.
     */
    fun addToQueue(item: PlaybackItem): Boolean {
        if (item.contentType !in setOf(
                ContentType.SONG,
                ContentType.PODCAST,
                ContentType.VIDEO,
                ContentType.MUSICVIDEO
            )
        ) return false

        val current = _session.value ?: return false
        val key = queueKey(item)
        if (current.items.any { queueKey(it) == key }) return false

        PlayerManager.sendQueueCommand(QueueCommand.Add(item))
        _session.value = current.copy(
            items = current.items + item,
            queueRevision = current.queueRevision + 1L
        )
        if (!PlayerManager.isQueueHandedOff()) resolveQueueMetadata(current.sessionId)
        return true
    }

    // PLAY SPECIFIC INDEX
    // ==================================================

    fun play(
        index: Int
    ) {
        val session = _session.value ?: return
        if (index !in session.items.indices) { return }
        if (session.currentIndex == index) { return }
        PlayerManager.sendQueueCommand(QueueCommand.Jump(queueKey(session.items[index])))
        _session.value = session.copy(
            currentIndex = index,
            queueRevision = session.queueRevision + 1L
        )
        updateCurrentItem()
    }

    private fun queueKey(item: PlaybackItem): String =
        "${item.contentType.value}:${item.id}"

    private fun resetShuffleMemory() {
        playedInShuffle.clear()
        shuffleHistory.clear()
        shuffleHistoryIndex = -1
    }

    private fun markPlayed(item: PlaybackItem) {
        if (!PlayerState.uiState.value.shuffle) return

        val key = queueKey(item)
        playedInShuffle.add(key)

        if (shuffleHistoryIndex < -1 || shuffleHistoryIndex >= shuffleHistory.size) {
            shuffleHistoryIndex = shuffleHistory.lastIndex
        }
        if (shuffleHistoryIndex == -1 && shuffleHistory.isNotEmpty()) {
            shuffleHistoryIndex = shuffleHistory.lastIndex
        }

        if (shuffleHistoryIndex >= 0 && shuffleHistory[shuffleHistoryIndex] == key) return

        if (shuffleHistoryIndex > 0 && shuffleHistory[shuffleHistoryIndex - 1] == key) {
            shuffleHistoryIndex--
            return
        }

        if (shuffleHistoryIndex >= 0 &&
            shuffleHistoryIndex + 1 < shuffleHistory.size &&
            shuffleHistory[shuffleHistoryIndex + 1] == key
        ) {
            shuffleHistoryIndex++
            return
        }

        while (shuffleHistory.size > shuffleHistoryIndex + 1) {
            shuffleHistory.removeAt(shuffleHistory.lastIndex)
        }
        shuffleHistory.add(key)
        shuffleHistoryIndex = shuffleHistory.lastIndex
    }

    /** Called by PlayerManager only after ExoPlayer actually starts this queue item. */
    fun onPlaybackStarted() {
        val current = _session.value ?: return
        current.items.getOrNull(current.currentIndex)?.let(::markPlayed)
    }

    fun toggleShuffle() {
        val enabled = !PlayerState.uiState.value.shuffle
        PlayerManager.sendQueueCommand(QueueCommand.SetShuffle(enabled))
        PlayerState.setShuffle(enabled)
        resetShuffleMemory()
        _session.value?.let { current ->
            _session.value = current.copy(queueRevision = current.queueRevision + 1L)
        }
        if (enabled && PlayerManager.isPlaying()) {
            _session.value?.let { session ->
                session.items.getOrNull(session.currentIndex)?.let(::markPlayed)
            }
        }
    }

    fun toggleRepeat() {
        val nextMode = when (PlayerState.uiState.value.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ONE
            Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_ALL
            else -> Player.REPEAT_MODE_OFF
        }
        PlayerManager.sendQueueCommand(QueueCommand.SetRepeat(nextMode))
        setRepeatMode(nextMode)
    }

    /** Applies a validated repeat-mode update and advances the queue revision. */
    fun setRepeatMode(mode: Int) {
        if (mode !in setOf(Player.REPEAT_MODE_OFF, Player.REPEAT_MODE_ONE, Player.REPEAT_MODE_ALL)) return
        PlayerState.setRepeatMode(mode)
        _session.value?.let { current ->
            _session.value = current.copy(queueRevision = current.queueRevision + 1L)
        }
        SettingsManager.saveRepeatMode(
            when (mode) {
                Player.REPEAT_MODE_ONE -> "one"
                Player.REPEAT_MODE_ALL -> "all"
                else -> "off"
            }
        )
    }

    private fun findQueueIndex(key: String): Int {
        val items = _session.value?.items ?: return -1
        return items.indexOfFirst { queueKey(it) == key }
    }

    private fun nextQueueIndex(session: PlaybackSession, fromError: Boolean): Int {
        val current = session.currentIndex
        val repeatMode = PlayerState.uiState.value.repeatMode
        if (!PlayerState.uiState.value.shuffle) {
            val next = current + 1
            return if (next < session.items.size) next
            else if (repeatMode == Player.REPEAT_MODE_ALL) 0
            else -1
        }

        // If the user previously went Back, follow the already-heard future first.
        val historyNext = shuffleHistoryIndex + 1
        if (historyNext in shuffleHistory.indices) {
            val index = findQueueIndex(shuffleHistory[historyNext])
            if (index >= 0) return index
        }

        val remaining = session.items.indices.filter { index ->
            (fromError || index != current) &&
                queueKey(session.items[index]) !in playedInShuffle
        }
        if (remaining.isNotEmpty()) return remaining.random()

        if (repeatMode != Player.REPEAT_MODE_ALL) return -1

        resetShuffleMemory()
        val nextCycle = session.items.indices.filter { it != current }
        return nextCycle.randomOrNull() ?: current
    }

    private fun previousQueueIndex(session: PlaybackSession): Int {
        val current = session.currentIndex
        val repeatMode = PlayerState.uiState.value.repeatMode

        if (!PlayerState.uiState.value.shuffle) {
            val previous = current - 1
            return if (previous >= 0) previous
            else if (repeatMode == Player.REPEAT_MODE_ALL) session.items.lastIndex
            else -1
        }

        val currentKey = session.items.getOrNull(current)?.let(::queueKey).orEmpty()
        if (shuffleHistoryIndex in shuffleHistory.indices &&
            shuffleHistory[shuffleHistoryIndex] != currentKey
        ) {
            return findQueueIndex(shuffleHistory[shuffleHistoryIndex])
        }

        val historyPrevious = shuffleHistoryIndex - 1
        if (historyPrevious in shuffleHistory.indices) {
            return findQueueIndex(shuffleHistory[historyPrevious])
        }

        val previous = current - 1
        return if (previous >= 0) previous
        else if (repeatMode == Player.REPEAT_MODE_ALL) session.items.lastIndex
        else -1
    }

    fun next(fromError: Boolean = false) {
        PlayerManager.receiverEvents?.let { it.onSkip(+1); return }
        val session = _session.value ?: return
        if (session.items.isEmpty()) return

        // Match web PlayNext(): Repeat One restarts the current item except on source failure.
        if (!fromError && PlayerState.uiState.value.repeatMode == Player.REPEAT_MODE_ONE) {
            PlayerManager.restartCurrent()
            return
        }

        val nextIndex = nextQueueIndex(session, fromError)
        if (nextIndex < 0) return

        if (nextIndex == session.currentIndex) {
            PlayerManager.restartCurrent()
        } else {
            play(nextIndex)
        }
    }

    fun previous() {
        PlayerManager.receiverEvents?.let { it.onSkip(-1); return }
        val session = _session.value ?: return
        if (session.items.isEmpty()) return

        val currentItem = session.items.getOrNull(session.currentIndex) ?: return
        val isPendingLoad = PlayerManager.isMediaPending()

        // Live has no meaningful restart point: Previous must navigate the queue.
        // For finite media, preserve the usual 3-second restart behavior.
        if (
            currentItem.contentType != ContentType.LIVE &&
            !isPendingLoad &&
            PlayerManager.getCurrentPosition() > 3_000L
        ) {
            PlayerManager.restartCurrent()
            return
        }

        val previousIndex = previousQueueIndex(session)
        if (previousIndex >= 0) play(previousIndex)
    }

    /**
     * Remove a queue row without disturbing the current playback unless the
     * removed row is the one currently playing.
     */
    fun remove(index: Int) {
        val current = _session.value ?: return
        if (index !in current.items.indices) return
        PlayerManager.sendQueueCommand(QueueCommand.Remove(queueKey(current.items[index])))

        val removedItem = current.items[index]
        val removedKey = queueKey(removedItem)
        playedInShuffle.remove(removedKey)
        for (historyIndex in shuffleHistory.lastIndex downTo 0) {
            if (shuffleHistory[historyIndex] == removedKey) {
                shuffleHistory.removeAt(historyIndex)
                if (historyIndex <= shuffleHistoryIndex) shuffleHistoryIndex--
            }
        }
        if (shuffleHistory.isEmpty()) shuffleHistoryIndex = -1
        else if (shuffleHistoryIndex >= shuffleHistory.size) shuffleHistoryIndex = shuffleHistory.lastIndex

        val updatedItems = current.items.toMutableList().apply { removeAt(index) }
        if (updatedItems.isEmpty()) {
            playCurrentJob?.cancel()
            queueMetadataJob?.cancel()
            _session.value = null
            _currentItem.value = null
            currentContentType = null
            PlayerManager.stop()
            return
        }

        val wasCurrent = index == current.currentIndex
        val nextIndex = when {
            index < current.currentIndex -> current.currentIndex - 1
            wasCurrent -> current.currentIndex.coerceAtMost(updatedItems.lastIndex)
            else -> current.currentIndex
        }

        _session.value = current.copy(
            items = updatedItems,
            currentIndex = nextIndex,
            queueRevision = current.queueRevision + 1L
        )
        if (wasCurrent) updateCurrentItem()
    }

    // QUEUE METADATA
    // ==================================================

    /** Resolve identity-only rows on the TV without changing playback or queue revision. */
    private fun resolveQueueMetadata(sessionId: String) {
        queueMetadataJob?.cancel()
        queueMetadataJob = scope.launch {
            val initial = _session.value?.takeIf { it.sessionId == sessionId } ?: return@launch
            initial.items.forEachIndexed { index, item ->
                if (index == initial.currentIndex || item.liveMedia != null) return@forEachIndexed
                if (item.title.isNotBlank() && item.artwork != null && item.artists.isNotEmpty()) {
                    return@forEachIndexed
                }
                val resolved = try {
                    when (item.contentType) {
                        ContentType.SONG -> songRepository.getSong(item.id).let {
                            item.copy(title = it.displayTitle(), artwork = CoverArtBinder.resolve(it), artists = it.artists)
                        }
                        ContentType.PODCAST -> podcastRepository.getPodcast(item.id).let {
                            item.copy(title = it.displayTitle(), artwork = it.thumb, artists = it.artists)
                        }
                        ContentType.VIDEO -> videoRepository.getVideo(item.id).let {
                            item.copy(title = it.displayTitle(), artwork = it.thumb, artists = it.artists)
                        }
                        ContentType.MUSICVIDEO -> musicVideoRepository.getMusicVideo(item.id).let {
                            item.copy(title = it.displayTitle(), artwork = it.thumb, artists = it.artists)
                        }
                        ContentType.LIVE -> {
                            val apiId = item.publicId?.takeIf { it.isNotBlank() }
                                ?: item.id.removePrefix("live_").takeIf { it.isNotBlank() && it != item.id }
                                ?: item.id
                            val candidates = linkedSetOf(apiId, item.id).filter { it.isNotBlank() }
                            val live = liveRepository.resolveByIds(candidates).firstOrNull()
                                ?: liveRepository.getByIds(candidates).firstOrNull()
                            if (live == null) item else item.copy(
                                title = live.displayTitle(),
                                artwork = live.thumb.takeIf { it.isNotBlank() }
                            )
                        }
                        else -> item
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    Log.w("PLAYBACK_QUEUE", "Metadata resolve failed for " + item.contentType + ":" + item.id, error)
                    item
                }
                if (resolved != item) updateQueueItemMetadata(
                    item, resolved.title, resolved.artwork, resolved.artists
                )
            }
        }
    }

    private fun updateQueueItemMetadata(
        item: PlaybackItem,
        title: String,
        artwork: Any?,
        artists: List<ir.hamrahang.tv.domain.artist.Artist>
    ) {
        val current = _session.value ?: return
        val key = queueKey(item)
        var changed = false
        val updated = current.items.map { old ->
            if (queueKey(old) != key) {
                old
            } else {
                old.copy(
                    title = title.ifBlank { old.title },
                    artwork = artwork ?: old.artwork,
                    artists = artists.ifEmpty { old.artists }
                ).also { if (it != old) changed = true }
            }
        }
        if (changed) {
            _session.value = current.copy(items = updated)
        }
    }

    // PLAY CURRENT
    // ==================================================

    private suspend fun playCurrent() {
        val context = appContext ?: return
        if (PlayerManager.isQueueHandedOff()) return
        val item = _currentItem.value ?: return
        val autoPlay = _session.value?.autoPlay ?: true

        // Ready-made streams (phone-local files, or Live already carrying sources).
        if (item.liveMedia != null) {
            val media = item.liveMedia
            val currentMedia = PlayerManager.getCurrentMedia()
            if (
                currentMedia?.id == (media.id ?: item.id) &&
                currentMedia.type == media.type &&
                currentContentType == item.contentType
            ) return
            playLive(context, item, autoPlay)
            return
        }

        // Live identity-only (remote queue handoff): resolve from API/DB like other types.
        if (item.contentType == ContentType.LIVE) {
            val currentMedia = PlayerManager.getCurrentMedia()
            if (currentMedia?.id == item.id && currentContentType == ContentType.LIVE) return
            playLiveStation(context, item, autoPlay)
            return
        }

        val mediaType = when (item.contentType) {
            ContentType.SONG, ContentType.PODCAST -> MediaType.AUDIO
            ContentType.VIDEO, ContentType.MUSICVIDEO -> MediaType.VIDEO
            else -> return
        }

        // Avoid restarting when the same queue item remains selected.
        val currentMedia = PlayerManager.getCurrentMedia()
        val targetMediaId = item.id
        if (
            currentMedia?.id == targetMediaId &&
            currentMedia.type == mediaType &&
            currentContentType == item.contentType
        ) return

        when {
            mediaType == MediaType.AUDIO && item.contentType == ContentType.PODCAST ->
                playPodcast(context, item)
            mediaType == MediaType.AUDIO -> playSong(context, item)
            else -> playVideo(context, item, autoPlay)
        }
    }

    /** Plays a Live station selected from the active Owner queue (sources already on the item). */
    private fun playLive(context: Context, item: PlaybackItem, autoPlay: Boolean) {
        val media = item.liveMedia ?: return
        val playableSources = media.sources.mapNotNull { source ->
            val rawUrl = source.url.trim()
            if (rawUrl.isEmpty()) return@mapNotNull null
            val uri = android.net.Uri.parse(rawUrl)
            // Files on the device are played as they are; only streams get the cache buster.
            val url = if (uri.scheme == "content" || uri.scheme == "file") {
                rawUrl
            } else {
                uri.buildUpon()
                    .appendQueryParameter("dt", System.currentTimeMillis().toString())
                    .build()
                    .toString()
            }
            source.copy(url = url)
        }
        if (playableSources.isEmpty()) return

        val artwork = media.artwork
        val selected = playableSources.firstOrNull()
        PlayerState.updatePlaybackInfo {
            copy(
                visible = true,
                mediaId = media.id,
                mediaType = media.type,
                artwork = artwork,
                title = media.title.orEmpty(),
                artists = emptyList(),
                metadata = null,
                lyrics = null,
                lyricsEntries = emptyList(),
                sources = playableSources,
                selectedSource = selected
            )
        }
        PlaybackArtwork.show(artwork)
        currentContentType = item.contentType
        PlayerManager.play(context, media.copy(sources = playableSources), autoPlay = autoPlay)
    }

    /**
     * Resolves a Live channel by id from the shared Live repository (same path as catalog items)
     * and plays it. Used when the remote queue sends identity-only Live rows.
     */
    private suspend fun playLiveStation(context: Context, item: PlaybackItem, autoPlay: Boolean) {
        val apiId = item.publicId?.takeIf { it.isNotBlank() }
            ?: item.id.removePrefix("live_").takeIf { it.isNotBlank() && it != item.id }
            ?: item.id
        val candidates = linkedSetOf(apiId, item.id).filter { it.isNotBlank() }
        val resolved = liveRepository.resolveByIds(candidates).firstOrNull()
            ?: liveRepository.getByIds(candidates).firstOrNull()
            ?: return
        if (resolved.sources.isEmpty()) return

        val mediaType = if (resolved.isVideo) MediaType.VIDEO else MediaType.AUDIO
        val queueId = item.id.ifBlank { "live_${resolved.id}" }
        val title = resolved.displayTitle()
        val artwork = resolved.thumb.takeIf { it.isNotBlank() }
        updateQueueItemMetadata(item, title, artwork, item.artists)
        val media = PlayerMedia(
            id = queueId,
            title = title,
            artist = resolved.owner?.name.orEmpty(),
            artwork = artwork,
            sources = resolved.sources,
            type = mediaType,
            contentType = ContentType.LIVE
        )
        playLive(
            context,
            item.copy(
                id = queueId,
                title = title,
                artwork = artwork,
                contentType = ContentType.LIVE,
                liveMedia = media,
                publicId = resolved.id
            ),
            autoPlay
        )
    }

    // PLAY SONG
    private suspend fun playSong(
        context: Context,
        item: PlaybackItem
    ) {
        val fullSong = songRepository.getByIds(listOf(item.id), requireFull = true).single()
        val cover = CoverArtBinder.resolve(fullSong)
        updateQueueItemMetadata(item, fullSong.displayTitle(), cover, fullSong.artists)

        playbackHistoryRepository.record(
            mediaId = fullSong.id.toLong(),
            type = ContentType.SONG.value,
        )

        // Quality // -----------------------------------------------------
        val preferredQuality = PlaybackQualityManager.getPreferredQuality( MediaType.AUDIO )

        // Sources // -----------------------------------------------------
        val selectedSources = SourceSelector.select( sources = fullSong.sources, type = MediaType.AUDIO, preferredQuality = preferredQuality )

        Log.d( "SOURCE_SELECTOR", "Song=${fullSong.id}" )
        Log.d( "SOURCE_SELECTOR", "Quality=$preferredQuality" )
        Log.d( "SOURCE_SELECTOR", "Sources=${selectedSources.map { "${it.bit}:${it.type}" }}" )

        // Full Player State
        val album = fullSong.parents .firstOrNull() ?.id ?.let { albumRepository.getAlbum( it ) }
        val artists = fullSong.artists

        //val cover = fullSong.thumb

        PlayerState.updatePlaybackInfo {
            copy(
                visible = true,
                mediaId = fullSong.id,
                mediaType = MediaType.AUDIO,
                artwork = cover,
                title = fullSong.displayTitle(),
                song = null,//fullSong,
                album = album,
                artists = fullSong.artists,
                liked = false,
                favorite = false,
                downloaded = false,
                metadata = fullSong.meta,
                lyricsEntries = fullSong.lyrics,
                lyrics = fullSong.lyrics.firstOrNull { it.lng?.equals("fa", true) == true && !it.body.isNullOrBlank() }?.body
                    ?: fullSong.lyrics.firstOrNull { !it.body.isNullOrBlank() }?.body,
                sources = SourceQualityUtils.playableSources(fullSong.sources),
                selectedSource = selectedSources.firstOrNull()
            )
        }
        PlaybackArtwork.show(cover)

        // PlayerManager
        // -----------------------------------------------------
        currentContentType = ContentType.SONG
        PlayerManager.play(
            context,
            PlayerMedia(
                id = fullSong.id,
                title = fullSong.displayTitle(),
                artist = fullSong.artists.joinToString( " - " ) { it.displayTitle() },
                artwork = fullSong.thumb,
                //artwork = CoverArtBinder.resolve( fullSong ),
                sources = selectedSources,
                type = MediaType.AUDIO,
                contentType = ContentType.SONG )
        )
    }

    // PLAY PODCAST
    private suspend fun playPodcast(
        context: Context,
        item: PlaybackItem
    ) {
        val podcast = podcastRepository.getByIds(listOf(item.id), requireFull = true).single()
        updateQueueItemMetadata(item, podcast.displayTitle(), podcast.thumb, podcast.artists)

        playbackHistoryRepository.record(
            mediaId = podcast.id.toLong(),
            type = ContentType.PODCAST.value
        )

        val preferredQuality =
            PlaybackQualityManager.getPreferredQuality(MediaType.AUDIO)

        val selectedSources = SourceSelector.select(
            sources = podcast.sources,
            type = MediaType.AUDIO,
            preferredQuality = preferredQuality
        )

        val cover = podcast.thumb

        PlayerState.updatePlaybackInfo {
            copy(
                visible = true,
                mediaId = podcast.id,
                mediaType = MediaType.AUDIO,
                artwork = cover,
                title = podcast.displayTitle(),
                song = null,
                album = null,
                artists = podcast.artists,
                liked = false,
                favorite = false,
                downloaded = false,
                metadata = podcast.meta,
                lyricsEntries = podcast.lyrics,
                lyrics = podcast.lyrics.firstOrNull { it.lng?.equals("fa", true) == true && !it.body.isNullOrBlank() }?.body
                    ?: podcast.lyrics.firstOrNull { !it.body.isNullOrBlank() }?.body,
                sources = SourceQualityUtils.playableSources(podcast.sources),
                selectedSource = selectedSources.firstOrNull()
            )
        }

        PlaybackArtwork.show(cover)

        currentContentType = ContentType.PODCAST
        PlayerManager.play(
            context,
            PlayerMedia(
                id = podcast.id,
                title = podcast.displayTitle(),
                artist = podcast.artists.joinToString(" - ") { it.displayTitle() },
                artwork = cover,
                sources = selectedSources,
                type = MediaType.AUDIO,
                contentType = ContentType.PODCAST
            )
        )
    }

    // PLAY VIDEO / MUSIC VIDEO
    private suspend fun playVideo(
        context: Context,
        item: PlaybackItem,
        autoPlay: Boolean
    ) {
        val fullVideo = if (item.contentType == ContentType.MUSICVIDEO) {
            musicVideoRepository.getByIds(listOf(item.id), requireFull = true).single()
        } else {
            videoRepository.getByIds(listOf(item.id), requireFull = true).single()
        }

        playbackHistoryRepository.record(
            mediaId = fullVideo.id.toLong(),
            type = fullVideo.contentType.value
        )

        val preferredQuality =
            PlaybackQualityManager.getPreferredQuality(MediaType.VIDEO)

        val selectedSources = SourceSelector.select(
            sources = fullVideo.sources,
            type = MediaType.VIDEO,
            preferredQuality = preferredQuality
        )

        Log.d("SOURCE_SELECTOR", "Video=${fullVideo.id}")
        Log.d("SOURCE_SELECTOR", "VideoType=${fullVideo.contentType}")
        Log.d("SOURCE_SELECTOR", "Quality=$preferredQuality")
        Log.d("SOURCE_SELECTOR", "Sources=${selectedSources.map { "${it.bit}:${it.type}" }}")

        val cover = fullVideo.thumb
        updateQueueItemMetadata(item, fullVideo.displayTitle(), cover, fullVideo.artists)

        PlayerState.updatePlaybackInfo {
            copy(
                visible = true,
                mediaId = fullVideo.id,
                mediaType = MediaType.VIDEO,
                artwork = cover,
                title = fullVideo.displayTitle(),
                song = null,
                album = null,
                artists = fullVideo.artists,
                liked = false,
                favorite = false,
                downloaded = false,
                metadata = fullVideo.meta,
                lyricsEntries = fullVideo.lyrics,
                lyrics = fullVideo.lyrics.firstOrNull { it.lng?.equals("fa", true) == true && !it.body.isNullOrBlank() }?.body
                    ?: fullVideo.lyrics.firstOrNull { !it.body.isNullOrBlank() }?.body,
                sources = SourceQualityUtils.playableSources(fullVideo.sources),
                selectedSource = selectedSources.firstOrNull()
            )
        }

        PlaybackArtwork.show(cover)

        currentContentType = fullVideo.contentType
        PlayerManager.play(
            context,
            PlayerMedia(
                id = fullVideo.id,
                title = fullVideo.displayTitle(),
                artist = fullVideo.artists.joinToString(" - ") { it.displayTitle() },
                artwork = cover,
                sources = selectedSources,
                type = MediaType.VIDEO,
                contentType = fullVideo.contentType
            ),
            autoPlay = autoPlay
        )
    }

    // ALBUM
    // ==================================================
    suspend fun startAlbum(
        album: Album
    ) {
        val details = albumRepository.getAlbum( album.id )
        val songs = songRepository.getByIds( details.songs )
        val items = songs.map {
            PlaybackItem(
                id = it.id,
                title = it.displayTitle(),
                artwork = it.thumb,
                artists = it.artists
            )
        }

        start(
            PlaybackSession(
                id = details.id,
                title = details.displayTitle(),
                source = PlaybackSource.ALBUM,
                items = items,
                currentIndex = 0,
                mediaType = MediaType.AUDIO
            )
        )
    }

    // STOP SESSION
    fun stop() {
        playCurrentJob?.cancel()
        queueMetadataJob?.cancel()
        _session.value = null
        _currentItem.value = null
    }
}

/*package ir.hamrahang.tv.playback

import android.util.Log
import ir.hamrahang.tv.data.album.AlbumRepository
import ir.hamrahang.tv.data.song.SongRepository
import ir.hamrahang.tv.domain.album.Album
import ir.hamrahang.tv.domain.song.Song
import ir.hamrahang.tv.player.BackgroundManager
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerMedia
import ir.hamrahang.tv.player.PlayerMetadata
import ir.hamrahang.tv.player.PlayerState
import ir.hamrahang.tv.player.SourceSelector
import ir.hamrahang.tv.settings.PlaybackQualityManager
import ir.hamrahang.tv.util.CoverArtBinder
import ir.hamrahang.tv.util.displayTitle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object PlaybackManager {
    private val repository = SongRepository()
    private val albumRepository = AlbumRepository()
    //private val userRepository = UserRepository()   // بعدا میسازی
    // Session فعلی
    private val _session = MutableStateFlow<PlaybackSession?>(null)
    val session: StateFlow<PlaybackSession?> get() = _session

    // آهنگ انتخاب شده فعلی
    private val _currentItem  = MutableStateFlow<Song?>(null)
    val currentItem: StateFlow<Song?> get() = _currentItem
    private var appContext: android.content.Context? = null
    private var autoPlayJob: kotlinx.coroutines.Job? = null

    fun init(context: android.content.Context) {

        if (appContext != null) return

        appContext = context.applicationContext

        autoPlayJob = kotlinx.coroutines.CoroutineScope(
            kotlinx.coroutines.Dispatchers.Main
        ).launch {
            _currentItem.collectLatest { song ->
                song ?: return@collectLatest
                playCurrent()
            }
        }
    }
/*
    private suspend fun playCurrent() {

        val ctx = appContext ?: return
        val fullSong = ensureCurrentSong() ?: return

        //val currentId = PlayerState.uiState.value.mediaId
        val currentId = PlayerState.playbackInfo.value.mediaId
        if (currentId == fullSong.id) return

        val selectedSources =
            SourceSelector.select(
                sources = fullSong.sources,
                type = MediaType.AUDIO
            )

        PlayerManager.play(
            ctx,
            PlayerMedia(
                id = fullSong.id,
                title = fullSong.displayTitle(),
                artist = fullSong.artists.joinToString(" - ") { it.displayTitle() },
                artwork = fullSong.thumb,
                sources = selectedSources,
                type = MediaType.AUDIO
            )
        )
    }*/
/*
    private suspend fun playCurrent() {

        val ctx = appContext ?: return
        val song = _currentSong.value ?: return

        val currentMedia = PlayerManager.getCurrentMedia()

        if (currentMedia?.id == song.id) {
            return
        }

        val fullSong = ensureCurrentSong() ?: return

        val quality =
            PlaybackQualityManager.getPreferredQuality(
                MediaType.AUDIO
            )

        val sources =
            SourceSelector.select(
                sources = fullSong.sources,
                preferredQuality = quality
            )

        PlayerManager.play(
            ctx,
            PlayerMedia(
                id = fullSong.id,
                title = fullSong.displayTitle(),
                artist = fullSong.artists.joinToString(" - ") {
                    it.displayTitle()
                },
                artwork = fullSong.thumb,
                sources = sources,
                type = MediaType.AUDIO
            )
        )
    }*/
    private suspend fun playCurrent() {

        val ctx = appContext ?: return
        val song = _currentSong.value ?: return

        val currentMedia = PlayerManager.getCurrentMedia()

        if (currentMedia?.id == song.id) {
            return
        }

        val fullSong = ensureCurrentSong() ?: return

        val preferredQuality =
            PlaybackQualityManager.getPreferredQuality(
                MediaType.AUDIO
            )

        val selectedSources =
            SourceSelector.select(
                sources = fullSong.sources,
                type = MediaType.AUDIO,
                preferredQuality = preferredQuality
            )
    Log.d(
        "SOURCE_SELECTOR",
        "Song=${fullSong.id}"
    )

    Log.d(
        "SOURCE_SELECTOR",
        "Quality=$preferredQuality"
    )

    Log.d(
        "SOURCE_SELECTOR",
        "Sources=${selectedSources.map { "${it.bit}:${it.type}" }}"
    )
        PlayerManager.play(
            ctx,
            PlayerMedia(
                id = fullSong.id,
                title = fullSong.displayTitle(),
                artist = fullSong.artists.joinToString(" - ") {
                    it.displayTitle()
                },
                artwork = fullSong.thumb,
                sources = selectedSources,
                type = MediaType.AUDIO
            )
        )
    }

    fun start(session: PlaybackSession) {
         _session.value = session
        updateCurrentItem()
    }

    private fun updateCurrentItem() {
        val session = _session.value ?: return
        _currentItem.value = session.items.getOrNull(session.currentIndex)
    }

    fun play(index: Int) {
        val session = _session.value ?: return
        if (index !in session.songs.indices) return
        if (session.currentIndex == index) return
        _session.value = session.copy(currentIndex = index)
        updateCurrentSong()
    }

    fun next() {
        val session = _session.value ?: return
        val next = (session.currentIndex + 1) % session.songs.size
        _session.value = session.copy(currentIndex = next)
        updateCurrentSong()
    }

    fun previous() {
        val session = _session.value ?: return
        val previous =
            if (session.currentIndex == 0) session.songs.lastIndex
            else session.currentIndex - 1
        _session.value = session.copy(currentIndex = previous)
        updateCurrentSong()
    }
    fun updateCurrentSong(song: Song) {

        val session = _session.value ?: return
        val list = session.songs.toMutableList()
        val index = session.currentIndex
        if (index !in list.indices) return

        list[index] = song
        _session.value = session.copy(songs = list)
        _currentSong.value = song
    }
    suspend fun ensureCurrentSong(): Song? {

        val song = _currentSong.value ?: return null
        val fullSong = repository.getByIds(listOf(song.id), requireFull = true).single()
        updateCurrentSong(fullSong)

        //----------------------Album--------------------------
         val album = fullSong.parents.firstOrNull()?.id?.let { albumRepository.getAlbum(it) }

        //-----------------------Artists-------------------------
        val artists = fullSong.artists

        //------------------------------------------------
        // User
        //------------------------------------------------

        //val liked = userRepository.isLiked(fullSong.id)

        //val favorite = userRepository.isFavorite(fullSong.id)

        //val downloaded = userRepository.isDownloaded(fullSong.id)

        //------------------------------------------------
        val cover = CoverArtBinder.resolve(fullSong)
        val metadata = PlayerMetadata(
            release = fullSong.meta?.rls,
            playCount = fullSong.meta?.ncp,
            albumName = album?.displayTitle()
        )
        /*PlayerState.updateMetadata(
            song = fullSong,
            album = album,
            artists = artists,
            liked = false,
            favorite = false,
            downloaded = false
        )*/

        /*PlayerState.update {
            copy(
                visible = true,
                mediaId = fullSong.id,
                artwork = cover,
                title = fullSong.displayTitle(),
                artist = artists.joinToString(" - ") {it.displayTitle()}
            )
        }*/
        PlayerState.updatePlaybackInfo {

            copy(

                visible = true,

                mediaId = fullSong.id,

                mediaType = MediaType.AUDIO,

                artwork = cover,

                title = fullSong.displayTitle(),

                song = fullSong,

                album = album,

                artists = artists,

                liked = false,

                favorite = false,

                downloaded = false,
                metadata = metadata

            )
        }

        //PlayerState.setArtwork(cover)
        BackgroundManager.set(cover)

        return fullSong

    }

    suspend fun startAlbum(album: Album) {

        val details = albumRepository.getAlbum(album.id)
        val songs = repository.getByIds(album.songs)

        start(
            PlaybackSession(
                id = details.id,
                title = details.displayTitle(),
                source = PlaybackSource.ALBUM,
                songs = songs,
                currentIndex = 0
            )
        )
    }
}
*/



