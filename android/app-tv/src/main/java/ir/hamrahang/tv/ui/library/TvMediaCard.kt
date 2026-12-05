package ir.hamrahang.tv.ui.library

import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.util.TvImageLoader
import ir.hamrahang.tv.util.TvMediaPlaceholders

/** Shared TV card renderer: content type controls placeholder, crop ratio and artist shape. */
object TvMediaCard {
    fun bind(root: View, card: TvLibraryCard, focused: Boolean) {
        val frame = root.findViewById<View>(R.id.tvMediaCoverFrame)
        val cover = root.findViewById<ImageView>(R.id.tvMediaCover)
        val title = root.findViewById<TextView>(R.id.tvMediaTitle)
        val subtitle = root.findViewById<TextView>(R.id.tvMediaSubtitle)

        title.text = card.title
        subtitle.text = card.subtitle
        subtitle.visibility = if (card.subtitle.isBlank()) View.GONE else View.VISIBLE

        val density = root.resources.displayMetrics.density
        val landscape = card.contentType == ContentType.VIDEO ||
            card.contentType == ContentType.MUSICVIDEO ||
            (card.contentType == ContentType.LIVE && card.isVideoLive)
        frame.layoutParams = frame.layoutParams.apply {
            height = ((if (landscape) 96f else 170f) * density).toInt()
        }

        // Match Home's square artwork treatment; crop only landscape media.
        cover.scaleType = if (landscape) {
            ImageView.ScaleType.CENTER_CROP
        } else {
            ImageView.ScaleType.CENTER_INSIDE
        }
        cover.outlineProvider = if (card.contentType == ContentType.ARTIST) {
            object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: android.graphics.Outline) {
                    outline.setOval(0, 0, view.width, view.height)
                }
            }
        } else ViewOutlineProvider.BACKGROUND
        cover.clipToOutline = true
        setFocused(root, focused)

        val placeholder = TvMediaPlaceholders.forContent(card.contentType, card.isVideoLive)
        val request = TvImageLoader.request(cover, card.artwork, placeholder)
        when {
            card.contentType == ContentType.ARTIST -> request.circleCrop().into(cover)
            landscape -> request
                .transform(CenterCrop(), RoundedCorners((7 * density).toInt()))
                .into(cover)
            else -> request.into(cover)
        }
    }

    fun setFocused(root: View, focused: Boolean) {
        root.findViewById<View>(R.id.tvMediaCoverFrame).isSelected = focused
    }
}
