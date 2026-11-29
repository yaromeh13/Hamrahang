package ir.hamrahang.app.ui.device

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Collections

/**
 * Thumbnails taken from the media files themselves (embedded cover or video frame),
 * saved as small files so lists, the player and the notification can all load them.
 */
object DeviceArtwork {

    private const val SIZE = 512
    private val permits = Semaphore(3)
    private val missing: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())

    private fun file(context: Context, track: DeviceTrack): File =
        File(
            File(context.cacheDir, "device_art"),
            "${track.uri.toString().hashCode()}_${track.modified}.jpg"
        )

    /** The already extracted thumbnail, if there is one. */
    fun cached(context: Context, track: DeviceTrack): String? =
        file(context, track).takeIf { it.exists() }?.let { Uri.fromFile(it).toString() }

    /** Extracts the thumbnail when needed; null when the file has none. */
    suspend fun load(context: Context, track: DeviceTrack): String? {
        cached(context, track)?.let { return it }
        val target = file(context, track)
        if (target.name in missing) return null
        val app = context.applicationContext
        return permits.withPermit {
            withContext(Dispatchers.IO) {
                val bitmap = runCatching { extract(app, track) }.getOrNull()
                if (bitmap == null) {
                    missing.add(target.name)
                    null
                } else {
                    runCatching {
                        target.parentFile?.mkdirs()
                        val part = File.createTempFile("art", ".part", target.parentFile)
                        part.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                        part.renameTo(target)
                    }
                    cached(app, track)
                }
            }
        }
    }

    private fun extract(context: Context, track: DeviceTrack): Bitmap? {
        if (Build.VERSION.SDK_INT >= 29) {
            return context.contentResolver.loadThumbnail(track.uri, Size(SIZE, SIZE), null)
        }
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, track.uri)
            val bitmap = if (track.video) {
                retriever.getFrameAtTime(1_000_000L)
            } else {
                retriever.embeddedPicture?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
            }
            bitmap?.let(::shrink)
        } finally {
            retriever.release()
        }
    }

    private fun shrink(bitmap: Bitmap): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= SIZE) return bitmap
        val scale = SIZE.toFloat() / largest
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt().coerceAtLeast(1),
            (bitmap.height * scale).toInt().coerceAtLeast(1),
            true
        )
    }
}
