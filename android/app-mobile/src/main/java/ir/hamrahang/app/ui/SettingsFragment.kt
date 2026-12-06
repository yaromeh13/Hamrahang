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
import com.bumptech.glide.Glide
import ir.hamrahang.app.MainActivity
import ir.hamrahang.app.R
import ir.hamrahang.app.databinding.FragmentSettingsBinding
import ir.hamrahang.app.ui.AccountSyncAction
import ir.hamrahang.app.ui.home.LibraryShortcutsAdapter
import ir.hamrahang.app.ui.VideoAutoPlayPreferences
import ir.hamrahang.tv.player.MediaType
import ir.hamrahang.tv.data.auth.AuthSessionStore
import ir.hamrahang.tv.data.auth.AuthRequest
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.network.ApiClient
import android.graphics.Color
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
        binding.loginAction.setOnClickListener { (activity as? MainActivity)?.openLogin() }
        binding.devicesAction.setOnClickListener {
            MoreSheetDialogFragment.showDevices(parentFragmentManager)
        }
        binding.logoutAction.setOnClickListener { confirmLogout() }
        renderAccountState(binding)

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
        binding.audioAutoPlaySwitch.isChecked = AudioAutoPlayPreferences.isEnabled(requireContext())
        binding.videoAutoPlaySwitch.isChecked = VideoAutoPlayPreferences.isEnabled(requireContext())
        binding.searchAutoPaginationSwitch.isChecked = SearchPaginationPreferences.isAutoEnabled(requireContext())
        binding.audioAutoPlaySwitch.setOnCheckedChangeListener { _, enabled ->
            AudioAutoPlayPreferences.setEnabled(requireContext(), enabled)
        }
        binding.audioAutoPlay.setOnClickListener {
            binding.audioAutoPlaySwitch.isChecked = !binding.audioAutoPlaySwitch.isChecked
        }
        binding.videoAutoPlaySwitch.setOnCheckedChangeListener { _, enabled ->
            VideoAutoPlayPreferences.setEnabled(requireContext(), enabled)
        }
        binding.videoAutoPlay.setOnClickListener {
            binding.videoAutoPlaySwitch.isChecked = !binding.videoAutoPlaySwitch.isChecked
        }
        binding.searchAutoPaginationSwitch.setOnCheckedChangeListener { _, enabled ->
            SearchPaginationPreferences.setAutoEnabled(requireContext(), enabled)
        }
        binding.searchAutoPagination.setOnClickListener {
            binding.searchAutoPaginationSwitch.isChecked = !binding.searchAutoPaginationSwitch.isChecked
        }

        binding.syncAction.setOnClickListener { syncAccountData() }
        binding.clearAction.setOnClickListener {
            MoreSheetDialogFragment.showClearOptions(parentFragmentManager)
        }
        binding.resetAction.setOnClickListener { confirmResetSettings() }

        // Not supported yet.
        listOf(
            binding.themeLight,
            binding.receiveNotification,
            binding.notificationAlert
        ).forEach { it.setOnClickListener { showComingSoon() } }
    }

    override fun onResume() {
        super.onResume()
        refreshAccountState()
    }

    fun refreshAccountState() {
        view?.let { renderAccountState(FragmentSettingsBinding.bind(it)) }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        shortcutsAdapter?.updateOrientation()
    }

    override fun onDestroyView() {
        shortcutsAdapter = null
        super.onDestroyView()
    }

    private fun renderAccountState(binding: FragmentSettingsBinding) {
        val context = binding.root.context
        val loggedIn = AuthSessionStore.isLoggedIn(context)
        binding.loginAction.visibility = if (loggedIn) View.GONE else View.VISIBLE
        binding.accountInfo.visibility = if (loggedIn) View.VISIBLE else View.GONE
        binding.devicesAction.visibility = if (loggedIn) View.VISIBLE else View.GONE
        binding.logoutAction.visibility = if (loggedIn) View.VISIBLE else View.GONE

        if (loggedIn) {
            binding.accountName.text = AuthSessionStore.displayName(context)
                .ifBlank { context.getString(R.string.settings_account) }
            binding.accountEmail.text = AuthSessionStore.email(context)
            binding.accountEmail.visibility =
                if (binding.accountEmail.text.isNullOrBlank()) View.GONE else View.VISIBLE
            binding.accountUsername.text = getString(
                R.string.auth_username_value,
                AuthSessionStore.username(context).ifBlank { "—" }
            )
            binding.accountId.text = getString(
                R.string.auth_user_id_value,
                AuthSessionStore.userId(context).ifBlank { "—" }
            )

            val avatarUrl = AuthSessionStore.avatarUrl(context)
            if (avatarUrl.isNullOrBlank()) {
                binding.accountAvatar.setImageResource(R.drawable.ic_profile)
                binding.accountAvatar.scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
            } else {
                binding.accountAvatar.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                Glide.with(binding.accountAvatar)
                    .load(avatarUrl)
                    .circleCrop()
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .into(binding.accountAvatar)
            }
        }
    }

    private fun confirmLogout() {
        val context = requireContext()
        val dialog = AlertDialog.Builder(context)
            .setTitle(R.string.settings_logout_title)
            .setMessage(R.string.settings_logout_confirm)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.settings_logout) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val appContext = context.applicationContext
                    val refreshToken = AuthSessionStore.refreshToken(appContext)
                    runCatching {
                        ApiClient.api.authAction(
                            body = AuthRequest(
                                a = "logout",
                                refresh_token = refreshToken,
                                did = AuthSessionStore.deviceId(appContext)
                            )
                        )
                    }
                    // Logout is local-first: never let a network failure retain the UI session.
                    AuthSessionStore.clear(appContext)
                    FavoriteManager.setAccessToken(null)
                    view?.let { renderAccountState(FragmentSettingsBinding.bind(it)) }
                    if (isAdded) showLogoutInfo()
                }
            }
            .create()

        AppDialogStyle.apply(dialog, context, Color.parseColor("#B3261E"))
        dialog.show()
    }

    private fun showLogoutInfo() {
        val context = context ?: return
        val dialog = AlertDialog.Builder(context)
            .setTitle(R.string.settings_logout_done_title)
            .setMessage(R.string.settings_logout_done_message)
            .setPositiveButton(android.R.string.ok, null)
            .create()
        AppDialogStyle.apply(dialog, context, Color.parseColor("#BFC0C8"))
        dialog.show()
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
            val success = AccountSyncAction.sync(context)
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
                AudioAutoPlayPreferences.reset(requireContext())
                VideoAutoPlayPreferences.reset(requireContext())
                SearchPaginationPreferences.setAutoEnabled(requireContext(), false)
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
                currentBinding.audioAutoPlaySwitch.isChecked = true
                currentBinding.videoAutoPlaySwitch.isChecked = true
                currentBinding.searchAutoPaginationSwitch.isChecked = false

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

        AppDialogStyle.apply(dialog, requireContext())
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
