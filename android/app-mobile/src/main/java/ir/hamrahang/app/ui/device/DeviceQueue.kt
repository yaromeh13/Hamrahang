package ir.hamrahang.app.ui.device

import android.content.Context
import android.content.Intent
import android.net.Uri
import ir.hamrahang.app.ui.player.VideoActivity
import ir.hamrahang.tv.data.MediaSource
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.playback.PlaybackItem
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.playback.PlaybackSession
import ir.hamrahang.tv.playback.PlaybackSource
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerMedia

data class DeviceTrack(
    val uri: Uri,
    val title: String,
    /** Artist for music, folder for videos. */
    val detail: String,
    val video: Boolean,
    val durationMs: Long,
    /** Last modification time; a changed file gets a new thumbnail. */
    val modified: Long
)

/**
 * Files stored on the phone play through the same PlaybackManager queue as online media,
 * so next, previous, repeat, shuffle and the notification behave the same.
 */
object DeviceQueue {

    private const val ID_PREFIX = "device:"

    fun isDeviceId(id: String?): Boolean = id?.startsWith(ID_PREFIX) == true

    fun id(uri: Uri): String = ID_PREFIX + uri

    fun item(uri: Uri, title: String, detail: String, video: Boolean, artwork: String?): PlaybackItem {
        val type = if (video) ContentType.VIDEO else ContentType.SONG
        val media = PlayerMedia(
            id = id(uri),
            title = title,
            artist = detail,
            artwork = artwork,
            sources = listOf(MediaSource(url = uri.toString())),
            type = if (video) MediaType.VIDEO else MediaType.AUDIO,
            contentType = type
        )
        // liveMedia carries ready-made stream data, so nothing is requested from the server.
        return PlaybackItem(
            id = id(uri),
            title = title,
            artwork = artwork,
            artists = emptyList(),
            contentType = type,
            liveMedia = media
        )
    }

    /** Plays the chosen file with the rest of the visible list as the queue. */
    fun play(context: Context, tracks: List<DeviceTrack>, start: Int) {
        val track = tracks.getOrNull(start) ?: return
        val items = tracks.map {
            item(it.uri, it.title, it.detail, it.video, DeviceArtwork.cached(context, it))
        }
        // The manager does not restart the item that is already loaded; resume it instead.
        val alreadyLoaded = PlayerManager.getCurrentMedia()?.id == items[start].id
        PlaybackManager.start(
            PlaybackSession(
                id = if (track.video) "device_videos" else "device_music",
                title = track.detail,
                source = PlaybackSource.HOME,
                items = items,
                currentIndex = start,
                mediaType = if (track.video) MediaType.VIDEO else MediaType.AUDIO
            )
        )
        if (alreadyLoaded) PlayerManager.resume()
        if (track.video) context.startActivity(Intent(context, VideoActivity::class.java))
    }
}
