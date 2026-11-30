package ir.hamrahang.app.ui

import android.content.res.Configuration
import androidx.appcompat.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.FragmentSettingsBinding
import ir.hamrahang.app.ui.home.LibraryShortcutsAdapter
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.data.auth.AuthSessionManager
import ir.hamrahang.tv.data.auth.AuthSessionStore
import ir.hamrahang.tv.data.favorite.AccountSyncRepository
import ir.hamrahang.tv.settings.PlaybackQualityManager
import ir.hamrahang.tv.settings.QualityLevel
import ir.hamrahang.tv.settings.SettingsManager
import ir.hamrahang.tv.utils.AppState
import kotlinx.coroutines.launch

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private var shortcutsAdapter: LibraryShortcutsAdapter? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentSettingsBinding.bind(view)

        binding.settingsBack.setOnClickListener { (activity as? MainActivity)?.openHomeTab() }

        // Library boxes
        val shortcuts = LibraryShortcutsAdapter(showAllInPortrait = true) { category ->
            (activity as? MainActivity)?.openSection(category.sectionId)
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

        binding.syncAction.setOnClickListener { syncAccountData() }
        binding.clearAction.setOnClickListener {
            MoreSheetDialogFragment.showClearOptions(parentFragmentManager)
        }
        binding.resetAction.setOnClickListener { confirmResetSettings() }

        // Not supported yet.
        listOf(
            binding.themeLight,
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

    private fun syncAccountData() {
        val context = requireContext()
        if (!AuthSessionStore.isLoggedIn(context)) {
            Toast.makeText(context, R.string.settings_sync_sign_in, Toast.LENGTH_SHORT).show()
            return
        }
        bindingSafeSync()
    }

    private fun bindingSafeSync() {
        viewLifecycleOwner.lifecycleScope.launch {
            val context = requireContext()
            val token = AuthSessionManager.refreshSession(context, force = true)
            val success = !token.isNullOrBlank() && runCatching {
                AccountSyncRepository(context).syncLocalData(token)
            }.getOrDefault(false)
            if (!isAdded) return@launch
            Toast.makeText(
                requireContext(),
                if (success) R.string.settings_sync_success else R.string.settings_sync_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    private fun confirmResetSettings() {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_reset_title)
            .setMessage(R.string.settings_reset_message)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.settings_reset) { _, _ ->
                SettingsManager.resetToDefaults()
                PlaybackQualityManager.clearSessionQuality(MediaType.AUDIO)
                PlaybackQualityManager.clearSessionQuality(MediaType.VIDEO)

                // Refresh the visible selections immediately, including when the locale
                // was already Persian and AppCompat does not recreate this screen.
                val currentBinding = FragmentSettingsBinding.bind(requireView())
                currentBinding.audioLow.isSelected = false
                currentBinding.audioMedium.isSelected = true
                currentBinding.audioHigh.isSelected = false
                currentBinding.videoLow.isSelected = false
                currentBinding.videoMedium.isSelected = true
                currentBinding.videoHigh.isSelected = false
                currentBinding.languageEnRadio.isChecked = false
                currentBinding.languageFaRadio.isChecked = true

                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(AppState.language)
                )
                Toast.makeText(
                    requireContext(),
                    R.string.settings_reset_success,
                    Toast.LENGTH_SHORT
                ).show()
            }
            .create()

        dialog.setOnShowListener {
            val density = resources.displayMetrics.density
            val dialogBackground = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                setColor(android.graphics.Color.parseColor("#202027"))
                cornerRadius = 20f * density
                setStroke(
                    (density * 1f).toInt().coerceAtLeast(1),
                    android.graphics.Color.parseColor("#2FFFFFFF")
                )
            }
            dialog.window?.setBackgroundDrawable(dialogBackground)

            dialog.findViewById<android.widget.TextView>(
                androidx.appcompat.R.id.alertTitle
            )?.setTextColor(android.graphics.Color.WHITE)
            dialog.findViewById<android.widget.TextView>(
                android.R.id.message
            )?.setTextColor(android.graphics.Color.parseColor("#D0D0D6"))

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(
                android.graphics.Color.parseColor("#BFC0C8")
            )
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(
                android.graphics.Color.parseColor("#BB231A")
            )
        }
        dialog.show()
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
