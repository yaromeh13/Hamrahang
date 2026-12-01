package ir.hamrahang.app.ui.live

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.live.LiveRepository
import ir.hamrahang.tv.util.displayTitle
import kotlinx.coroutines.launch

/** Detail surface shown when Live audio auto-play is disabled. */
class LiveDetailFragment : Fragment(R.layout.fragment_live_detail_mobile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<MaterialToolbar>(R.id.liveDetailToolbar)
            .setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        val artwork = view.findViewById<ImageView>(R.id.liveDetailArtwork)
        val title = view.findViewById<TextView>(R.id.liveDetailName)
        val owner = view.findViewById<TextView>(R.id.liveDetailOwner)
        val description = view.findViewById<TextView>(R.id.liveDetailDescription)
        val genres = view.findViewById<TextView>(R.id.liveDetailGenres)
        val languages = view.findViewById<TextView>(R.id.liveDetailLanguages)
        val play = view.findViewById<MaterialButton>(R.id.liveDetailPlay)
        val loading = view.findViewById<View>(R.id.liveDetailLoading)
        val content = view.findViewById<View>(R.id.liveDetailContent)
        val error = view.findViewById<View>(R.id.liveDetailError)

        viewLifecycleOwner.lifecycleScope.launch {
            loading.isVisible = true
            content.isVisible = false
            error.isVisible = false
            val liveId = requireArguments().getString(ARG_LIVE_ID).orEmpty()
            val cached = runCatching { LiveRepository().getCached() }.getOrDefault(emptyList())
            val selected = cached.firstOrNull { it.id == liveId && !it.isVideo }
            if (selected == null) {
                loading.isVisible = false
                error.isVisible = true
                return@launch
            }

            val ownerId = selected.owner?.id ?: 0L
            val ownerItems = cached.filter {
                !it.isVideo && (it.owner?.id ?: 0L) == ownerId
            }
            title.text = selected.displayTitle()
            owner.text = selected.owner
                ?.takeIf { it.id != 0L }
                ?.name?.takeIf { it.isNotBlank() }
                ?.let { getString(R.string.live_detail_owner) + ": " + it }
                .orEmpty()
            owner.isVisible = owner.text.isNotBlank()
            description.text = selected.meta?.des?.trim().orEmpty()
            description.isVisible = description.text.isNotBlank()
            val genreNames = selected.genres.mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) }
                .distinct().joinToString(" · ")
            genres.text = genreNames.takeIf { it.isNotBlank() }
                ?.let { getString(R.string.live_detail_genres) + ": " + it }.orEmpty()
            genres.isVisible = genreNames.isNotBlank()
            val languageNames = selected.languages.map { it.trim() }
                .filter { it.isNotEmpty() }.distinct().joinToString(" · ")
            languages.text = languageNames.takeIf { it.isNotBlank() }
                ?.let { getString(R.string.live_detail_languages) + ": " + it }.orEmpty()
            languages.isVisible = languageNames.isNotBlank()

            Glide.with(artwork)
                .load(selected.thumb.takeIf { it.isNotBlank() })
                .placeholder(R.drawable.bg_artwork_placeholder)
                .error(R.drawable.bg_artwork_placeholder)
                .centerCrop()
                .into(artwork)

            play.setOnClickListener {
                LivePlayback.play(requireContext(), selected, ownerItems)
            }
            loading.isVisible = false
            content.isVisible = true
        }
    }

    companion object {
        private const val ARG_LIVE_ID = "live_id"

        fun newInstance(liveId: String) = LiveDetailFragment().apply {
            arguments = Bundle().apply { putString(ARG_LIVE_ID, liveId) }
        }
    }
}
