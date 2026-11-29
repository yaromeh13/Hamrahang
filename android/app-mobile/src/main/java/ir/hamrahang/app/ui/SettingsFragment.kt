package ir.hamrahang.app.ui

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.FragmentSettingsBinding
import ir.hamrahang.app.ui.home.LibraryShortcutsAdapter
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.settings.PlaybackQualityManager
import ir.hamrahang.tv.settings.QualityLevel
import ir.hamrahang.tv.settings.SettingsManager
import ir.hamrahang.tv.utils.AppState

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private var shortcutsAdapter: LibraryShortcutsAdapter? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentSettingsBinding.bind(view)

        binding.settingsBack.setOnClickListener { (activity as? MainActivity)?.openHomeTab() }

        // Library boxes
        val shortcuts = LibraryShortcutsAdapter(
            showAllInPortrait = true,
            // 3dp plus the 5dp card margin matches the 8dp edge of the settings rows.
            sidePaddingDp = 3
        ) { category ->
            (activity as? MainActivity)?.openLibraryCategory(category.key)
        }
        shortcutsAdapter = shortcuts
        binding.libraryShortcuts.layoutManager = LinearLayoutManager(requireContext())
        binding.libraryShortcuts.adapter = shortcuts

        // Language
        binding.languageEnRadio.isChecked = !AppState.isPersian()
        binding.languageFaRadio.isChecked = AppState.isPersian()
        binding.languageEn.setOnClickListener { setLanguage("en") }
        binding.languageFa.setOnClickListener { setLanguage("fa") }

        // Streaming quality
        bindQuality(
            mapOf(
                QualityLevel.LOW to binding.audioLow,
                QualityLevel.MEDIUM to binding.audioMedium,
                QualityLevel.HIGH to binding.audioHigh
            ),
            current = AppState.audioQuality
        ) { quality ->
            SettingsManager.saveAudioQuality(quality)
            PlaybackQualityManager.clearSessionQuality(MediaType.AUDIO)
        }
        bindQuality(
            mapOf(
                QualityLevel.LOW to binding.videoLow,
                QualityLevel.MEDIUM to binding.videoMedium,
                QualityLevel.HIGH to binding.videoHigh
            ),
            current = AppState.videoQuality
        ) { quality ->
            SettingsManager.saveVideoQuality(quality)
            PlaybackQualityManager.clearSessionQuality(MediaType.VIDEO)
        }

        // Only the dark theme exists on mobile for now.
        binding.themeDarkRadio.isChecked = true
        // Queues advance automatically; there is no setting to turn that off yet.
        binding.audioAutoPlaySwitch.isChecked = true
        binding.videoAutoPlaySwitch.isChecked = true

        // Not supported yet.
        listOf(
            binding.themeLight,
            binding.downloadLow,
            binding.downloadMedium,
            binding.downloadHigh,
            binding.audioAutoPlay,
            binding.videoAutoPlay,
            binding.receiveNotification,
            binding.notificationAlert
        ).forEach { it.setOnClickListener { showComingSoon() } }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        shortcutsAdapter?.updateOrientation()
    }

    override fun onDestroyView() {
        shortcutsAdapter = null
        super.onDestroyView()
    }

    private fun bindQuality(
        options: Map<QualityLevel, View>,
        current: QualityLevel,
        save: (QualityLevel) -> Unit
    ) {
        fun select(quality: QualityLevel) {
            options.forEach { (level, option) -> option.isSelected = level == quality }
        }
        select(current)
        options.forEach { (level, option) ->
            option.setOnClickListener {
                save(level)
                select(level)
            }
        }
    }

    private fun showComingSoon() {
        Toast.makeText(requireContext(), R.string.coming_soon, Toast.LENGTH_SHORT).show()
    }

    private fun setLanguage(language: String) {
        if (language == AppState.language) return
        // Saved first: content titles read AppState.language.
        SettingsManager.saveLanguage(language)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language))
    }
}
