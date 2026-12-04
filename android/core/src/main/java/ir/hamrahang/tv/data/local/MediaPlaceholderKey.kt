package ir.hamrahang.tv.data.local

/** Stable semantic key shared by Mobile and TV renderers. */
enum class MediaPlaceholderKey { SONG, PODCAST, MUSIC_VIDEO, VIDEO, ALBUM, ARTIST, PLAYLIST, LIVE_AUDIO, LIVE_VIDEO }

/** Central content-to-placeholder contract; Android resources stay in each app's renderer. */
fun ContentType.toMediaPlaceholderKey(isVideoLive: Boolean = false): MediaPlaceholderKey = when (this) {
    ContentType.SONG -> MediaPlaceholderKey.SONG
    ContentType.PODCAST -> MediaPlaceholderKey.PODCAST
    ContentType.MUSICVIDEO -> MediaPlaceholderKey.MUSIC_VIDEO
    ContentType.VIDEO -> MediaPlaceholderKey.VIDEO
    ContentType.ALBUM -> MediaPlaceholderKey.ALBUM
    ContentType.ARTIST -> MediaPlaceholderKey.ARTIST
    ContentType.PLAYLIST -> MediaPlaceholderKey.PLAYLIST
    ContentType.LIVE -> if (isVideoLive) MediaPlaceholderKey.LIVE_VIDEO else MediaPlaceholderKey.LIVE_AUDIO
}
