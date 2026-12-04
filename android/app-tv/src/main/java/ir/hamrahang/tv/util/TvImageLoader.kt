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
        val request = Glide.with(imageView)
            .load(url?.trim()?.takeIf { it.isNotEmpty() })
        if (fallback != null) {
            request.placeholder(fallback).error(fallback).fallback(fallback)
        } else {
            request.placeholder(fallbackDrawable).error(fallbackDrawable).fallback(fallbackDrawable)
        }
        return request
    }
}
