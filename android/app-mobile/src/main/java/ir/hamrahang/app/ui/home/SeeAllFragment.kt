package ir.hamrahang.app.ui.home

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.FragmentSeeAllBinding
import ir.hamrahang.app.ui.player.PlaybackStarter
import kotlinx.coroutines.launch

/** All items of one Home section, as a grid that reflows on rotation. */
class SeeAllFragment : Fragment(R.layout.fragment_see_all) {

    private val viewModel: HomeViewModel by activityViewModels()
    private var binding: FragmentSeeAllBinding? = null
    private var section: HomeSection? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val bound = FragmentSeeAllBinding.bind(view)
        binding = bound
        val sectionId = requireArguments().getString(ARG_SECTION_ID)
        bound.toolbar.setNavigationOnClickListener { parentFragmentManager.popBackStack() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.data.collect { data ->
                    val next = data.toUi(requireContext())
                        .firstOrNull { it.id == sectionId } ?: return@collect
                    section = next
                    bound.toolbar.title = next.title
                    // Wait for a real width so Glide/cards size correctly on first paint.
                    bound.grid.post { bindGrid(next) }
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val current = section ?: return
        binding?.grid?.post { bindGrid(current) }
    }

    private fun bindGrid(section: HomeSection) {
        val binding = binding ?: return
        if (!isAdded) return
        val grid = binding.grid
        val width = grid.width - grid.paddingLeft - grid.paddingRight
        if (width <= 0) {
            grid.post { bindGrid(section) }
            return
        }
        val columns = CardMetrics.seeAllColumns(resources.configuration, section.style)
        val cellWidth = (width / columns).coerceAtLeast(1)
        val state = grid.layoutManager?.onSaveInstanceState()
        grid.layoutManager = GridLayoutManager(requireContext(), columns)
        grid.adapter = CardAdapter(
            section = section,
            cardWidth = cellWidth,
            onClick = { clicked, index ->
                PlaybackStarter.open(requireContext(), clicked, index)
            },
            fillCell = true
        )
        state?.let { grid.layoutManager?.onRestoreInstanceState(it) }
        // Force a second layout pass so images bind after cell sizes settle.
        grid.post {
            grid.adapter?.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_SECTION_ID = "section_id"

        fun newInstance(sectionId: String) = SeeAllFragment().apply {
            arguments = bundleOf(ARG_SECTION_ID to sectionId)
        }
    }
}
