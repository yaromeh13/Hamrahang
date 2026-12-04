package ir.hamrahang.tv.ui

import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.RecyclerView
import ir.hamrahang.tv.util.TvImageLoader
import ir.hamrahang.tv.util.TvMediaPlaceholders
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import ir.hamrahang.tv.domain.song.Song
import ir.hamrahang.tv.R
import ir.hamrahang.tv.data.local.ContentType
import ir.hamrahang.tv.util.displayTitle



class SongAdapter(
    private var items: List<Song>,
    private val onFocus: (Song) -> Unit,
    private val onClick: (Song, Int) -> Unit,
    private val onNavigateUp: (() -> Unit)? = null,
    private val onNavigateLeft: (() -> Unit)? = null
) : RecyclerView.Adapter<SongAdapter.VH>() {

    companion object {
        @LayoutRes
        val ITEM_LAYOUT_RES = R.layout.item_content  //  منبع حقیقت برای لایوت
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.itemTitle)
        val artist: TextView = view.findViewById(R.id.itemSubtitle)
        val cover: ImageView = view.findViewById(R.id.itemCover)
        val coverFrame: View = view.findViewById(R.id.coverFrame)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(ITEM_LAYOUT_RES, parent, false)   // به جای item_song، از ثابت بالا استفاده شد
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {

        val item = items[position]

        holder.title.text = item.displayTitle()
        //holder.artist.text = item.artists.joinToString(" - ") { it.displayTitle() }

        TvImageLoader.request(holder.cover, item.thumb, TvMediaPlaceholders.forContent(ContentType.SONG))
            .transform(CenterCrop(), RoundedCorners(7))
            .into(holder.cover)

        holder.itemView.setOnFocusChangeListener { v, hasFocus ->
            holder.coverFrame.isSelected = hasFocus
            if (hasFocus) {
                android.util.Log.d("FOCUS_TEST", item.displayTitle())
                onFocus(item)
            }
        }
        holder.itemView.setOnKeyListener { _, keyCode, event ->
            if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> {
                    onNavigateUp?.invoke()
                    onNavigateUp != null
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    if (holder.bindingAdapterPosition == 0 && onNavigateLeft != null) {
                        onNavigateLeft.invoke()
                        true
                    } else false
                }
                else -> false
            }
        }
        holder.itemView.setOnClickListener {
            val index = holder.bindingAdapterPosition
            if (index != RecyclerView.NO_POSITION) {
                onClick(item, index)
            }
        }
    }

    override fun getItemCount() = items.size

    fun submit(newItems: List<Song>) {
        items = newItems
        notifyDataSetChanged()
    }


}