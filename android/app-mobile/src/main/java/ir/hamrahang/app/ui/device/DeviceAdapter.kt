package ir.hamrahang.app.ui.device

import android.graphics.drawable.LayerDrawable
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Device files shown with the app's own card (grid) and song row (list) layouts.
 * Rows have a More button; cards open More with a long press.
 */
class DeviceAdapter(
    private val tracks: List<DeviceTrack>,
    private val grid: Boolean,
    private val columns: Int,
    private val scope: CoroutineScope,
    private val onClick: (Int) -> Unit,
    private val onMore: (DeviceTrack) -> Unit
) : RecyclerView.Adapter<DeviceAdapter.Holder>() {

    class Holder(
        view: View,
        val image: ImageView,
        val title: TextView,
        val subtitle: TextView
    ) : RecyclerView.ViewHolder(view) {
        var artworkJob: Job? = null
    }

    override fun getItemCount(): Int = tracks.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        val video = tracks.firstOrNull()?.video == true
        val density = parent.resources.displayMetrics.density
        if (grid) {
            val view = inflater.inflate(R.layout.item_card, parent, false)
            view.layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
            val width = parent.measuredWidth.takeIf { it > 0 }
                ?: parent.resources.displayMetrics.widthPixels
            val cell = (width - parent.paddingLeft - parent.paddingRight) / columns
            val imageWidth = cell - view.paddingLeft - view.paddingRight
            val image = view.findViewById<ImageView>(R.id.cardImage)
            image.layoutParams = image.layoutParams.apply {
                height = (imageWidth * if (video) 9f / 16f else 1f).toInt().coerceAtLeast(1)
            }
            return Holder(
                view, image,
                view.findViewById(R.id.cardTitle), view.findViewById(R.id.cardSubtitle)
            )
        }
        val view = inflater.inflate(R.layout.item_media_list, parent, false)
        val image = view.findViewById<ImageView>(R.id.artwork)
        // Video rows get a 16:9 thumbnail; the row itself is the same as for songs.
        if (video) image.layoutParams = image.layoutParams.apply { width = (135 * density).toInt() }
        return Holder(view, image, view.findViewById(R.id.title), view.findViewById(R.id.subtitle))
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val track = tracks[position]
        holder.title.text = track.title
        val duration = if (track.durationMs > 0) {
            DateUtils.formatElapsedTime(track.durationMs / 1000)
        } else ""
        holder.subtitle.text = listOf(track.detail, duration)
            .filter { it.isNotBlank() }
            .joinToString(" · ")

        holder.artworkJob?.cancel()
        val context = holder.itemView.context
        val cached = DeviceArtwork.cached(context, track)
        showArtwork(holder.image, track, cached)
        if (cached == null) {
            holder.artworkJob = scope.launch {
                DeviceArtwork.load(context, track)?.let { showArtwork(holder.image, track, it) }
            }
        }

        holder.itemView.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) onClick(index)
        }
        if (grid) {
            holder.itemView.setOnLongClickListener {
                onMore(track)
                true
            }
        } else {
            holder.itemView.findViewById<View>(R.id.songMore).setOnClickListener { onMore(track) }
        }
    }

    override fun onViewRecycled(holder: Holder) {
        holder.artworkJob?.cancel()
        holder.artworkJob = null
    }

    private fun showArtwork(view: ImageView, track: DeviceTrack, path: String?) {
        val resource = if (track.video) ir.hamrahang.core.R.drawable.bg_placeholder_video
        else ir.hamrahang.core.R.drawable.bg_placeholder_song
        val placeholder = requireNotNull(view.context.getDrawable(resource)).mutate()
        if (placeholder is LayerDrawable && placeholder.numberOfLayers > 1) {
            // Same muted preview icon as the online cards.
            placeholder.getDrawable(1).mutate().setTint(0xFF9697A1.toInt())
        }
        val radius = (8 * view.resources.displayMetrics.density).toInt()
        Glide.with(view)
            .load(path)
            .placeholder(placeholder)
            .error(placeholder)
            .fallback(placeholder)
            .transform(CenterCrop(), RoundedCorners(radius))
            .into(view)
    }
}
