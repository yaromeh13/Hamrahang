package ir.hamrahang.app.ui.home

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import android.widget.ImageView
import androidx.annotation.DrawableRes
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.MediaPlaceholderKey
import ir.hamrahang.tv.data.local.toMediaPlaceholderKey

/** Default cover art icons mirrored from the Android TV app. */
object CardPlaceholders {

    /** The placeholder for a card, with its centered preview icon tinted. */
    fun drawable(context: Context, section: HomeSection, card: HomeCard): Drawable {
        val drawable = requireNotNull(context.getDrawable(forCard(section, card))).mutate()
        if (drawable is LayerDrawable && drawable.numberOfLayers > 1) {
            // Tint only the centered preview icon; keep the dark placeholder surface unchanged.
            drawable.getDrawable(1).mutate().setTint(0xFF9697A1.toInt())
        }
        return drawable
    }

    /** Shared artwork request of grid cards and list rows, cropped to the given box. */
    fun loadArtwork(
        target: ImageView,
        url: String?,
        placeholder: Drawable,
        circle: Boolean,
        width: Int,
        height: Int
    ) {
        val radius = (8 * target.resources.displayMetrics.density).toInt()
        Glide.with(target)
            .load(url?.takeIf { it.isNotBlank() })
            .placeholder(placeholder)
            .error(placeholder)
            .fallback(placeholder)
            // Crop for the current image box. A recycled view may still report
            // its previous size until the next layout pass.
            .override(width, height)
            .transform(CenterCrop(), if (circle) CircleCrop() else RoundedCorners(radius))
            .into(target)
    }

    @DrawableRes
    fun forCard(section: HomeSection, card: HomeCard): Int {
        if (section.style == CardStyle.CIRCLE) return ir.hamrahang.core.R.drawable.bg_placeholder_artist
        val key = card.contentType?.toMediaPlaceholderKey(card.liveItem?.isVideo == true)
        return when (key) {
            MediaPlaceholderKey.SONG -> ir.hamrahang.core.R.drawable.bg_placeholder_song
            MediaPlaceholderKey.PODCAST -> ir.hamrahang.core.R.drawable.bg_placeholder_podcast
            MediaPlaceholderKey.MUSIC_VIDEO -> ir.hamrahang.core.R.drawable.bg_placeholder_music_video
            MediaPlaceholderKey.VIDEO -> ir.hamrahang.core.R.drawable.bg_placeholder_video
            MediaPlaceholderKey.LIVE_AUDIO -> ir.hamrahang.core.R.drawable.bg_placeholder_live_radio
            MediaPlaceholderKey.LIVE_VIDEO -> ir.hamrahang.core.R.drawable.bg_placeholder_live_tv
            MediaPlaceholderKey.ALBUM -> ir.hamrahang.core.R.drawable.bg_placeholder_album
            MediaPlaceholderKey.PLAYLIST -> ir.hamrahang.core.R.drawable.bg_placeholder_playlist
            MediaPlaceholderKey.ARTIST -> ir.hamrahang.core.R.drawable.bg_placeholder_artist
            null -> when (section.style) {
                CardStyle.WIDE -> ir.hamrahang.core.R.drawable.bg_placeholder_video
                CardStyle.CIRCLE -> ir.hamrahang.core.R.drawable.bg_placeholder_artist
                CardStyle.SQUARE -> ir.hamrahang.core.R.drawable.bg_placeholder_song
            }
        }
    }
}
