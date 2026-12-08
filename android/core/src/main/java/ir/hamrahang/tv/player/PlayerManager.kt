package ir.hamrahang.tv.player

import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import ir.hamrahang.tv.data.MediaSource
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.playback.PlaybackSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.media3.common.C
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector

import kotlinx.coroutines.SupervisorJob

object PlayerManager {

    /** Set by each app to show player messages in its own UI. */
    var notifier: PlayerNotifier? = null

    /** Set by the mobile app when Cast is available; null on TV (no behavior change). */
    var remote: RemotePlayback? = null

    /** Set by the TV app while a phone controls it; see [ReceiverEvents]. */
    var receiverEvents: ReceiverEvents? = null

    /** True while the current item plays on the remote device instead of the local ExoPlayer. */
    private var routedRemote = false

    /** True while a full queue snapshot is executing remotely; the phone remains its logical owner. */
    var queueHandedOff = false
        private set
    private var lastRemoteState = PlaybackState.PLAYING
    private var lastRemotePosition = 0L
    private var lastRemoteDuration = 0L

    private var player: ExoPlayer? = null
    private var currentMedia: PlayerMedia? = null
    private var currentUrlIndex = 0
    private var mediaPrepared = false
    private var currentAutoPlay = true
    private var progressJob: Job? = null
    private var loadingTimeoutJob: Job? = null
    private val supervisorJob = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Main + supervisorJob)

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                publishUi()
                delay(150)
            }
        }
    }

    private fun startLoadingTimeout() {

        loadingTimeoutJob?.cancel()

        loadingTimeoutJob = scope.launch {

            delay(60_000)

            if (PlayerState.uiState.value.playbackState ==
                PlaybackState.LOADING) {
                notifier?.info(
                    "Connecting..."
                )
                Log.e(
                    "PLAYER",
                    "Loading timeout"
                )

                playNextUrl()

            }

        }

    }
    private fun cancelLoadingTimeout() {
        loadingTimeoutJob?.cancel()
        loadingTimeoutJob = null
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    fun getPlayer(context: Context): ExoPlayer {

        if (player != null) return player!!

        val trackSelector = DefaultTrackSelector(context.applicationContext)
        trackSelector.setParameters(
            trackSelector.buildUponParameters()
                .setTrackTypeDisabled(C.TRACK_TYPE_IMAGE, true)
        )

        player =
            ExoPlayer.Builder(context.applicationContext)
                .setTrackSelector(trackSelector)
                .build()

        /*player =
            ExoPlayer.Builder(
                context.applicationContext
            ).build()*/

        player!!.volume = if (PlayerState.uiState.value.muted) 0f else 1f
        // Queue repeat/shuffle are managed by PlaybackManager because ExoPlayer
        // holds only one media item at a time in this architecture.
        player!!.repeatMode = Player.REPEAT_MODE_OFF
        player!!.shuffleModeEnabled = false
        player!!.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (routedRemote) return
                when (state) {
                    Player.STATE_IDLE -> {
                        mediaPrepared = false
                        stopProgressUpdates()
                        PlayerState.setPlaybackState(PlaybackState.IDLE)
                    }

                    Player.STATE_BUFFERING -> {
                        stopProgressUpdates()
                        PlayerState.setPlaybackState(PlaybackState.LOADING)
                        startLoadingTimeout()
                    }

                    Player.STATE_READY -> {
                        mediaPrepared = true
                        cancelLoadingTimeout()
                        if (player!!.isPlaying) {
                            PlayerState.setPlaybackState(PlaybackState.PLAYING)
                            startProgressUpdates()
                        } else {
                            PlayerState.setPlaybackState(PlaybackState.PAUSED)
                            stopProgressUpdates()
                        }
                        publishUi()
                    }

                    Player.STATE_ENDED -> {
                        cancelLoadingTimeout()
                        stopProgressUpdates()
                        receiverEvents?.let { it.onEnded(); return }
                        PlaybackManager.next()
                    }
                }
            }

            override fun onPlayWhenReadyChanged(
                playWhenReady: Boolean,
                reason: Int
            ) {
                if (routedRemote) return
                currentAutoPlay = playWhenReady
            }

            override fun onIsPlayingChanged(
                isPlaying: Boolean
            ) {
                if (routedRemote) return

                PlayerState.setPlaybackState(
                    if (isPlaying) PlaybackState.PLAYING else PlaybackState.PAUSED
                )
                if (isPlaying) PlaybackManager.onPlaybackStarted()

                if (isPlaying) {

                    startProgressUpdates()

                } else {

                    stopProgressUpdates()

                }

                publishUi()

            }

            override fun onPlayerError(
                error: PlaybackException
            ) {
                if (routedRemote) return
                cancelLoadingTimeout()

                Log.e(
                    "PLAYER_ERROR",
                    "Playback failed: " +
                        "code=${error.errorCode}, " +
                        "name=${error.errorCodeName}, " +
                        "message=${error.message}",
                    error
                )

                playNextUrl()
            }

            override fun onRepeatModeChanged(repeatMode: Int) {

                PlayerState.setRepeatMode(repeatMode)

            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {

                PlayerState.setShuffle(shuffleModeEnabled)

            }
        })

        return player!!
    }
    fun play(
        context: Context,
        media: PlayerMedia,
        autoPlay: Boolean = true,
        startPositionMs: Long = 0L
    ) {
        getPlayer(context)
        currentMedia = media
        currentUrlIndex = 0
        mediaPrepared = false
        currentAutoPlay = autoPlay

        //publishStatic()
       // PlayerState.setMediaType(media.type)

        /*PlayerState.setSong(
            id = media.id,
            title = media.title,
            artist = media.artist,
            artwork = media.artwork
        )*/
        PlayerState.updatePlaybackInfo {
            copy(
                visible = true,
                mediaId = media.id,
                mediaType = media.type,
                artwork = media.artwork,
                title = media.title ?: "",
            )
        }

        PlayerState.update {
            copy(
                playbackState = PlaybackState.LOADING,
                position = 0L,
                duration = 0L
            )
        }
        //PlayerState.setPlaybackState(PlaybackState.LOADING)

        notifier?.info("Connecting...")

        if (media.sources.isEmpty()) {

            PlayerState.setPlaybackState(
                PlaybackState.ERROR
            )

            return
        }

        playCurrentUrl(startPositionMs = startPositionMs, autoplay = currentAutoPlay)
    }
    private fun playCurrentUrl(
        startPositionMs: Long = 0L,
        autoplay: Boolean = currentAutoPlay
    ) {
        val media = currentMedia ?: return
        val source = media.sources.getOrNull(currentUrlIndex)
        if (source == null) {
            PlayerState.setPlaybackState(PlaybackState.ERROR)
            return
        }
        PlayerState.updatePlaybackInfo {
            copy(selectedSource = source)
        }
        mediaPrepared = false
        val bridge = remote
        if (bridge != null && bridge.isConnected && queueHandedOff) {
            // The remote device runs the queue: keep the local player silent and show its state.
            routedRemote = true
            player?.apply {
                stop()
                clearMediaItems()
            }
            cancelLoadingTimeout()
            stopProgressUpdates()
            PlayerState.update {
                copy(
                    playbackState = lastRemoteState,
                    position = lastRemotePosition,
                    duration = lastRemoteDuration
                )
            }
            return
        }
        val remoteUrl = if (bridge != null && bridge.isConnected) bridge.resolveUrl(source.url) else null
        if (bridge != null && remoteUrl != null) {
            // Cast: the receiver streams the URL itself; the local player stays silent.
            routedRemote = true
            player?.apply {
                stop()
                clearMediaItems()
            }
            cancelLoadingTimeout()
            stopProgressUpdates()
            PlayerState.setPlaybackState(PlaybackState.LOADING)
            bridge.load(
                url = remoteUrl,
                mime = source.mime,
                title = media.title.orEmpty(),
                artist = media.artist,
                artworkUrl = media.artwork?.let { bridge.resolveUrl(it) },
                isVideo = media.type == MediaType.VIDEO,
                startMs = startPositionMs.coerceAtLeast(0L),
                autoPlay = autoplay
            )
            return
        }
        queueHandedOff = false
        if (routedRemote) {
            routedRemote = false
            if (bridge?.isConnected == true) bridge.stop()
        }
        player?.apply {
            stop()
            clearMediaItems()
            val metadata = MediaMetadata.Builder()
                .setTitle(media.title.orEmpty())
                .setArtist(media.artist)
                .apply {
                    media.artwork?.takeIf { it.isNotBlank() }?.let {
                        setArtworkUri(android.net.Uri.parse(it))
                    }
                }
                .build()
            val mediaItem = MediaItem.Builder()
                .setUri(source.url)
                .setMediaId(media.id.orEmpty())
                .setMediaMetadata(metadata)
                .build()
            setMediaItem(mediaItem, startPositionMs.coerceAtLeast(0L))
            playWhenReady = autoplay
            PlayerState.setPlaybackState(PlaybackState.LOADING)
            prepare()
        }
    }

    /*private fun publishStatic() {

        val media = currentMedia ?: return

        PlayerState.update {

            copy(

                visible = true,

                mediaId = media.id,

                artwork = media.artwork,

                title = media.title ?: "",

                artist = media.artist

            )
        }
    }*/
    private fun publishUi() {
        //val media = currentMedia ?: return
        PlayerState.update {
            if (
                duration == getDuration() &&
                position == getCurrentPosition()
            ) {
                this
            } else {
                copy(
                    duration = getDuration(),
                    position = getCurrentPosition()
                )
            }
        }
    }
    fun toggleRepeat() {
        PlaybackManager.toggleRepeat()
    }
    fun toggleMute() {
        val muted = !PlayerState.uiState.value.muted
        player?.volume = if (muted) 0f else 1f
        PlayerState.setMute(muted)
    }
    fun toggle() {
        if (routedRemote) {
            if (PlayerState.uiState.value.playbackState == PlaybackState.PLAYING) pause() else resume()
            return
        }
        val p = player ?: return
        if (p.isPlaying) {
            currentAutoPlay = false
            p.pause()
        } else {
            currentAutoPlay = true
            p.play()
        }
        // Listener خودش state رو آپدیت میکنه
    }

    fun pause() {
        currentAutoPlay = false
        if (routedRemote) remote?.pause() else player?.pause()
    }

    fun resume() {
        currentAutoPlay = true
        if (routedRemote) remote?.play() else player?.play()
    }

    fun stop() {
        cancelLoadingTimeout()
        stopProgressUpdates()
        mediaPrepared = false
        queueHandedOff = false
        if (routedRemote) {
            routedRemote = false
            remote?.stop()
        }
        player?.stop()
        PlayerState.update {
            copy(
                playbackState = PlaybackState.IDLE,
                //visible = false,
                position = 0L,
                duration = 0L
            )
        }
    }

    fun release() {
        cancelLoadingTimeout()
        stopProgressUpdates()
        mediaPrepared = false
        queueHandedOff = false
        if (routedRemote) {
            routedRemote = false
            remote?.stop()
        }
        player?.release()
        player = null
        currentMedia = null
        currentUrlIndex = 0
        PlayerState.reset()
    }

    fun seekTo(position: Long) {
        if (routedRemote) {
            remote?.seekTo(position)
            PlayerState.update { copy(position = position) }
            return
        }
        player?.seekTo(position)
        publishUi()
    }

    fun getDuration(): Long {
        if (routedRemote) return PlayerState.uiState.value.duration
        val d = player?.duration ?: 0L
        return if (d > 0) d else 0L
    }

    fun getCurrentPosition(): Long {
        if (routedRemote) return PlayerState.uiState.value.position
        return player?.currentPosition ?: 0L
    }

    fun isPlaying(): Boolean {
        return PlayerState.uiState.value.playbackState == PlaybackState.PLAYING
    }

    fun getCurrentMedia(): PlayerMedia? {
        return currentMedia
    }

    fun isMediaPending(): Boolean = currentMedia != null && !mediaPrepared

    fun isCurrent(media: PlayerMedia): Boolean {
        return currentMedia?.id == media.id
    }
    fun toggleShuffle() {
        PlaybackManager.toggleShuffle()
    }

    fun restartCurrent() {
        if (routedRemote) {
            currentAutoPlay = true
            seekTo(0L)
            remote?.play()
            return
        }
        val activePlayer = player ?: return
        currentAutoPlay = true
        activePlayer.seekTo(0L)
        activePlayer.play()
    }

    // ---- Remote (Cast) callbacks, called by the RemotePlayback implementation ----

    /** A remote session just became available: move the current item to it. */
    fun onRemoteSessionStarted() {
        // A new target starts fresh; whether it can own the queue is decided below.
        queueHandedOff = false
        val session = PlaybackManager.session.value
        if (currentMedia == null && session == null) return
        val activePlayer = player
        // Switching from one remote target to another continues from the remote position.
        val position = if (routedRemote) PlayerState.uiState.value.position
        else activePlayer?.currentPosition ?: 0L
        val autoplay = if (routedRemote) {
            PlayerState.uiState.value.playbackState != PlaybackState.PAUSED
        } else {
            activePlayer?.playWhenReady ?: currentAutoPlay
        }
        currentAutoPlay = autoplay
        // Prefer handing the whole queue over, so the phone is free for other things.
        val bridge = remote
        if (session != null && bridge != null && bridge.isConnected &&
            bridge.handOffQueue(session, position, autoplay)
        ) {
            queueHandedOff = true
            routedRemote = true
            player?.apply {
                stop()
                clearMediaItems()
            }
            cancelLoadingTimeout()
            stopProgressUpdates()
            return
        }
        if (currentMedia == null) return
        playCurrentUrl(startPositionMs = position, autoplay = autoplay)
    }

    /** A new queue was just started on the phone: hand it to the remote device if connected. */
    fun onQueueSessionStarted(session: PlaybackSession) {
        val bridge = remote
        queueHandedOff = bridge != null && bridge.isConnected &&
            bridge.handOffQueue(session, 0L, session.autoPlay)
    }

    /** Forwards a queue command while the phone-owned queue is executing on a remote target. */
    fun isQueueHandedOff(): Boolean = queueHandedOff

    fun sendQueueCommand(command: QueueCommand): Boolean {
        val bridge = remote
        if (!queueHandedOff || bridge == null || !bridge.isConnected) return false
        bridge.sendQueueCommand(command)
        return true
    }

    /** The remote session ended: continue the current item locally from where the remote was. */
    fun onRemoteSessionEnded(positionMs: Long, wasPlaying: Boolean) {
        if (!routedRemote) return
        queueHandedOff = false
        currentAutoPlay = wasPlaying
        playCurrentUrl(startPositionMs = positionMs, autoplay = wasPlaying)
    }

    fun onRemoteState(state: PlaybackState) {
        if (!routedRemote) return
        if (state == PlaybackState.PLAYING || state == PlaybackState.PAUSED) lastRemoteState = state
        when (state) {
            PlaybackState.PLAYING -> {
                val wasPlaying = PlayerState.uiState.value.playbackState == PlaybackState.PLAYING
                mediaPrepared = true
                PlayerState.setPlaybackState(PlaybackState.PLAYING)
                if (!wasPlaying) PlaybackManager.onPlaybackStarted()
            }
            PlaybackState.PAUSED -> {
                mediaPrepared = true
                PlayerState.setPlaybackState(PlaybackState.PAUSED)
            }
            else -> PlayerState.setPlaybackState(state)
        }
    }

    fun onRemoteProgress(positionMs: Long, durationMs: Long) {
        if (!routedRemote) return
        lastRemotePosition = positionMs.coerceAtLeast(0L)
        lastRemoteDuration = durationMs.coerceAtLeast(0L)
        PlayerState.setProgress(positionMs.coerceAtLeast(0L), durationMs.coerceAtLeast(0L))
    }

    fun onRemoteFinished() {
        if (!routedRemote) return
        PlaybackManager.next()
    }

    fun onRemoteError() {
        if (!routedRemote) return
        playNextUrl()
    }

    private fun playNextUrl() {
        val media = currentMedia ?: return
        if (currentUrlIndex < media.sources.lastIndex) {
            currentUrlIndex++
            notifier?.warning(
                "Trying another source..."
            )
            playCurrentUrl(autoplay = currentAutoPlay)
        } else {
            notifier?.error(
                "This source failed."
            )
            //player?.stop()
            //player?.clearMediaItems()
            receiverEvents?.let { it.onFailed(); return }

            /*PlayerState.setPlaybackState(
                PlaybackState.ERROR
            )*/
            PlaybackManager.next(fromError = true)
        }
    }

    fun switchToSource(
        source: MediaSource
    ) {
        val media = currentMedia ?: return

        val index = media.sources.indexOfFirst {
            it.url == source.url
        }

        if (index == -1 || index == currentUrlIndex) {
            return
        }

        val activePlayer = player ?: return
        val resumePosition = activePlayer.currentPosition.coerceAtLeast(0L)
        val resumePlayback = activePlayer.playWhenReady
        currentAutoPlay = resumePlayback

        currentUrlIndex = index
        PlayerState.updatePlaybackInfo {
            copy(selectedSource = source)
        }

        playCurrentUrl(
            startPositionMs = resumePosition,
            autoplay = resumePlayback
        )
    }
}

enum class MediaType {
    AUDIO,
    VIDEO
}

data class PlayerMedia(
    val id: String?,
    val title: String?,
    val artist: String,
    val artwork: String?,
    val sources: List<MediaSource>,
    val type: MediaType,
    val contentType: ContentType? = null
)

