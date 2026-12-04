package ir.hamrahang.tv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.data.local.entity.PlaylistEntity
import ir.hamrahang.tv.data.playlist.PlaylistMedia
import ir.hamrahang.tv.util.TvImageLoader
import ir.hamrahang.tv.util.TvMediaPlaceholders
import ir.hamrahang.tv.util.displayTitle

class PlaylistAdapter(
    private var items: List<PlaylistEntity>,
    private val onFocus: (PlaylistEntity) -> Unit,
    private val onClick: (PlaylistEntity) -> Unit
) : RecyclerView.Adapter<PlaylistAdapter.VH>() {

    companion object {
        @LayoutRes
        val ITEM_LAYOUT_RES = R.layout.item_content
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.itemTitle)
        val subtitle: TextView = view.findViewById(R.id.itemSubtitle)
        val cover: ImageView = view.findViewById(R.id.itemCover)
        val coverFrame: View = view.findViewById(R.id.coverFrame)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(ITEM_LAYOUT_RES, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val playlist = items[position]
        holder.title.text = playlist.name
        holder.subtitle.visibility = View.VISIBLE
        holder.subtitle.text = "${playlist.itemCount} items"
        TvImageLoader.request(holder.cover, playlist.thumbnail, TvMediaPlaceholders.forContent(ContentType.PLAYLIST))
            .transform(CenterCrop(), RoundedCorners(7))
            .into(holder.cover)

        holder.itemView.setOnFocusChangeListener { _, focused ->
            holder.coverFrame.isSelected = focused
            if (focused) onFocus(playlist)
        }
        holder.itemView.setOnClickListener { onClick(playlist) }
    }

    override fun getItemCount(): Int = items.size

    fun submit(newItems: List<PlaylistEntity>) {
        items = newItems
        notifyDataSetChanged()
    }
}

class PlaylistMediaAdapter(
    private var items: List<PlaylistMedia>,
    private val onFocus: (PlaylistMedia) -> Unit,
    private val onClick: (PlaylistMedia) -> Unit
) : RecyclerView.Adapter<PlaylistMediaAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.itemTitle)
        val subtitle: TextView = view.findViewById(R.id.itemSubtitle)
        val cover: ImageView = view.findViewById(R.id.itemCover)
        val coverFrame: View = view.findViewById(R.id.coverFrame)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_content, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val media = items[position]
        val title: String
        val subtitle: String
        val image: String?
        val fallback: Int

        when (media) {
            is PlaylistMedia.SongItem -> {
                title = media.value.displayTitle()
                subtitle = media.value.artists.joinToString(" · ") { it.displayTitle() }
                image = media.value.thumb
                fallback = TvMediaPlaceholders.forContent(ContentType.SONG)
            }
            is PlaylistMedia.PodcastItem -> {
                title = media.value.displayTitle()
                subtitle = media.value.artists.joinToString(" · ") { it.displayTitle() }
                image = media.value.thumb
                fallback = TvMediaPlaceholders.forContent(ContentType.PODCAST)
            }
            is PlaylistMedia.VideoItem -> {
                title = media.value.displayTitle()
                subtitle = media.value.artists.joinToString(" · ") { it.displayTitle() }
                image = media.value.thumb
                fallback = TvMediaPlaceholders.forContent(ContentType.VIDEO)
            }
            is PlaylistMedia.MusicVideoItem -> {
                title = media.value.displayTitle()
                subtitle = media.value.artists.joinToString(" · ") { it.displayTitle() }
                image = media.value.thumb
                fallback = TvMediaPlaceholders.forContent(ContentType.MUSICVIDEO)
            }
            is PlaylistMedia.LiveChannelItem -> {
                title = media.value.title
                subtitle = media.value.owner?.name.orEmpty()
                image = media.value.thumb.takeIf { it.isNotBlank() }
                fallback = TvMediaPlaceholders.forContent(ContentType.LIVE, media.value.isVideo)
            }
        }

        holder.title.text = title
        holder.subtitle.text = subtitle
        holder.subtitle.visibility = if (subtitle.isBlank()) View.GONE else View.VISIBLE
        TvImageLoader.request(holder.cover, image, fallback)
            .transform(CenterCrop(), RoundedCorners(7))
            .into(holder.cover)

        holder.itemView.setOnFocusChangeListener { _, focused ->
            holder.coverFrame.isSelected = focused
            if (focused) onFocus(media)
        }
        holder.itemView.setOnClickListener { onClick(media) }
    }

    override fun getItemCount(): Int = items.size

    fun submit(newItems: List<PlaylistMedia>) {
        items = newItems
        notifyDataSetChanged()
    }
}
