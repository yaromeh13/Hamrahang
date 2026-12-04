package ir.hamrahang.tv.util

import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder

/**
 * TV-only image loading adapter. URL selection stays in the shared core module;
 * Android View and Glide operations stay in the TV application.
 */
object TvImageLoader {

    fun request(
        imageView: ImageView,
        url: String?,
        fallbackDrawable: Int
    ): RequestBuilder<Drawable> {
        val fallback = imageView.context.getDrawable(fallbackDrawable)?.mutate()
        if (fallback is LayerDrawable && fallback.numberOfLayers > 1) {
            // Match Mobile's muted preview-icon treatment without changing the shared asset.
            fallback.getDrawable(1).mutate().setTint(0xFF9697A1.toInt())
        }
        return Glide.with(imageView)
            .load(url?.trim()?.takeIf { it.isNotEmpty() })
            .placeholder(fallback ?: fallbackDrawable)
            .error(fallback ?: fallbackDrawable)
            .fallback(fallback ?: fallbackDrawable)
    }
}
