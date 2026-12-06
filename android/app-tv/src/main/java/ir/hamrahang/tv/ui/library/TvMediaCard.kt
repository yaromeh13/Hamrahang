package ir.hamrahang.tv.ui.library

import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.util.TvImageLoader
import ir.hamrahang.tv.util.TvMediaPlaceholders

/** Shared TV card renderer: content type controls placeholder, crop ratio and artist shape. */
object TvMediaCard {
    fun bind(root: View, card: TvLibraryCard, focused: Boolean, wideCardWidthPx: Int? = null) {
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
        val wideWidth = wideCardWidthPx?.takeIf { landscape }
        root.layoutParams = root.layoutParams.apply {
            width = wideWidth ?: (180f * density).toInt()
        }
        frame.layoutParams = frame.layoutParams.apply {
            width = wideWidth ?: (170f * density).toInt()
            height = if (wideWidth != null) wideWidth * 9 / 16
                else ((if (landscape) 96f else 170f) * density).toInt()
        }
        frame.setBackgroundResource(
            if (card.contentType == ContentType.ARTIST) R.drawable.artist_card_bg
            else R.drawable.card_bg
        )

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

        if (card.isLoadMore) {
            Glide.with(cover).clear(cover)
            cover.setImageResource(ir.hamrahang.core.R.drawable.ic_plus)
            cover.imageTintList = android.content.res.ColorStateList.valueOf(0xFFFFFFFF.toInt())
            cover.scaleType = ImageView.ScaleType.CENTER
            cover.setBackgroundResource(R.drawable.card_thumbnail_surface)
        } else {
            cover.imageTintList = null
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
    }

    fun setFocused(root: View, focused: Boolean) {
        root.findViewById<View>(R.id.tvMediaCoverFrame).isSelected = focused
    }
}
