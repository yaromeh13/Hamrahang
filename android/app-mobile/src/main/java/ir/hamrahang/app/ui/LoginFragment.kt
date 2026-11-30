package ir.hamrahang.app.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import ir.hamrahang.app.R
import ir.hamrahang.tv.data.auth.AuthRequest
import ir.hamrahang.tv.data.auth.AuthSessionStore
import ir.hamrahang.tv.data.favorite.AccountSyncRepository
import ir.hamrahang.tv.favorite.FavoriteManager
import ir.hamrahang.tv.network.ApiClient
import kotlinx.coroutines.launch

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var registerMode = false
    private var busy = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<View>(R.id.loginBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<View>(R.id.loginSubmit).setOnClickListener {
            if (registerMode) submitRegistration(view) else submitLogin(view)
        }
        view.findViewById<View>(R.id.loginSwitchMode).setOnClickListener {
            setMode(view, !registerMode)
        }
        setMode(view, registerMode)
    }

    private fun setMode(root: View, register: Boolean) {
        registerMode = register
        root.findViewById<View>(R.id.loginUsername).visibility =
            if (register) View.GONE else View.VISIBLE
        root.findViewById<View>(R.id.loginEmail).visibility =
            if (register) View.VISIBLE else View.GONE
        root.findViewById<View>(R.id.loginOptionalUsername).visibility =
            if (register) View.VISIBLE else View.GONE
        root.findViewById<View>(R.id.loginConfirmPassword).visibility =
            if (register) View.VISIBLE else View.GONE
        root.findViewById<TextView>(R.id.loginTitle).setText(
            if (register) R.string.auth_register_title else R.string.auth_login_title
        )
        root.findViewById<TextView>(R.id.loginSubmit).setText(
            if (register) R.string.auth_register else R.string.auth_login_title
        )
        root.findViewById<TextView>(R.id.loginSwitchMode).setText(
            if (register) R.string.auth_back_to_login else R.string.auth_create_account
        )
        root.findViewById<View>(R.id.loginError).visibility = View.GONE
        root.findViewById<View>(R.id.loginStatus).visibility = View.GONE
    }

    private fun submitLogin(root: View) {
        val username = root.findViewById<EditText>(R.id.loginUsername).text.toString().trim()
        val password = root.findViewById<EditText>(R.id.loginPassword).text.toString()
        if (username.isBlank() || password.isBlank()) {
            showError(root, R.string.auth_missing_credentials)
            return
        }
        if (busy) return
        setBusy(root, true)
        val host = activity ?: run {
            setBusy(root, false)
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val context = host.applicationContext
                val response = ApiClient.api.authAction(
                    body = AuthRequest(
                        a = "login_password",
                        username = username,
                        password = password,
                        did = AuthSessionStore.deviceId(context),
                        device_type = "mobile_app"
                    )
                )
                if (!isAdded) return@launch
                val accessToken = response.access_token?.takeIf { it.isNotBlank() }
                if (accessToken == null) {
                    showError(root, loginErrorResource(response.error))
                    return@launch
                }

                AuthSessionStore.save(context, response)
                FavoriteManager.setAccessToken(accessToken)
                val repository = AccountSyncRepository(context)
                runCatching { repository.pullServerData(accessToken) }
                val hasLocalData = runCatching {
                    repository.hasLocalDataToSync()
                }.getOrDefault(false)

                parentFragmentManager.popBackStackImmediate()
                // MainActivity hides Settings while Login is shown, so Settings may not
                // receive a new onResume callback when this back-stack entry is popped.
                (host.supportFragmentManager.fragments
                    .filterIsInstance<SettingsFragment>()
                    .firstOrNull())
                    ?.refreshAccountState()
                if (hasLocalData) showSyncPrompt(host, repository, accessToken)
            } catch (_: Exception) {
                if (isAdded) showError(root, R.string.auth_network_error)
            } finally {
                if (isAdded) setBusy(root, false)
            }
        }
    }

    private fun submitRegistration(root: View) {
        val email = root.findViewById<EditText>(R.id.loginEmail).text.toString().trim()
        val username = root.findViewById<EditText>(R.id.loginOptionalUsername).text.toString().trim()
        val password = root.findViewById<EditText>(R.id.loginPassword).text.toString()
        val confirm = root.findViewById<EditText>(R.id.loginConfirmPassword).text.toString()

        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(root, R.string.auth_invalid_email)
            return
        }
        if (password.length < 6) {
            showError(root, R.string.auth_password_too_short)
            return
        }
        if (password != confirm) {
            showError(root, R.string.auth_password_mismatch)
            return
        }
        if (busy) return
        setBusy(root, true)
        val host = activity ?: run {
            setBusy(root, false)
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = ApiClient.api.authAction(
                    body = AuthRequest(
                        a = "register_email",
                        email = email,
                        username = username.ifBlank { null },
                        password = password
                    )
                )
                if (!isAdded) return@launch
                val registrationError = response.error
                if (!registrationError.isNullOrBlank()) {
                    showError(root, registerErrorResource(registrationError.orEmpty()))
                    return@launch
                }
                val message = if (response.mail_sent == false) {
                    R.string.auth_register_mail_failed
                } else {
                    R.string.auth_register_success
                }
                root.findViewById<View>(R.id.loginError).visibility = View.GONE
                root.findViewById<TextView>(R.id.loginStatus).apply {
                    setText(message)
                    visibility = View.VISIBLE
                }
            } catch (_: Exception) {
                if (isAdded) showError(root, R.string.auth_network_error)
            } finally {
                if (isAdded) setBusy(root, false)
            }
        }
    }

    private fun showSyncPrompt(
        host: androidx.fragment.app.FragmentActivity,
        repository: AccountSyncRepository,
        token: String,
        retry: Boolean = false
    ) {
        if (host.isFinishing || host.isDestroyed) return
        val dialog = AlertDialog.Builder(host)
            .setTitle(R.string.auth_sync_title)
            .setMessage(if (retry) R.string.auth_sync_failed else R.string.auth_sync_prompt)
            .setNegativeButton(R.string.auth_sync_no, null)
            .setPositiveButton(
                if (retry) R.string.auth_sync_retry else R.string.auth_sync_yes
            ) { _, _ ->
                host.lifecycleScope.launch {
                    val success = runCatching {
                        repository.syncLocalData(token)
                    }.getOrDefault(false)
                    if (success) {
                        showInfoDialog(host, R.string.auth_sync_title, R.string.auth_sync_success)
                    } else {
                        showSyncPrompt(host, repository, token, retry = true)
                    }
                }
            }
            .create()
        AppDialogStyle.apply(dialog, host, Color.parseColor("#218A4B"))
        dialog.show()
    }

    private fun showInfoDialog(
        host: androidx.fragment.app.FragmentActivity,
        title: Int,
        message: Int
    ) {
        if (host.isFinishing || host.isDestroyed) return
        val dialog = AlertDialog.Builder(host)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .create()
        AppDialogStyle.apply(dialog, host, Color.parseColor("#218A4B"))
        dialog.show()
    }

    private fun showError(root: View, message: Int) {
        root.findViewById<TextView>(R.id.loginStatus).visibility = View.GONE
        root.findViewById<TextView>(R.id.loginError).apply {
            setText(message)
            visibility = View.VISIBLE
        }
    }

    private fun setBusy(root: View, value: Boolean) {
        busy = value
        root.findViewById<View>(R.id.loginSubmit).isEnabled = !value
        root.findViewById<View>(R.id.loginSwitchMode).isEnabled = !value
        root.findViewById<TextView>(R.id.loginSubmit).alpha = if (value) 0.55f else 1f
    }

    private fun loginErrorResource(error: String?): Int = when (error) {
        "missing_credentials" -> R.string.auth_missing_credentials
        "email_not_verified" -> R.string.auth_email_not_verified
        "account_disabled" -> R.string.auth_account_disabled
        "rate_limited" -> R.string.auth_rate_limited
        "invalid_credentials" -> R.string.auth_invalid_credentials
        else -> R.string.auth_network_error
    }

    private fun registerErrorResource(error: String): Int = when (error) {
        "invalid_email" -> R.string.auth_invalid_email
        "password_too_short" -> R.string.auth_password_too_short
        "email_taken" -> R.string.auth_email_taken
        "invalid_username" -> R.string.auth_invalid_username
        "rate_limited" -> R.string.auth_rate_limited
        else -> R.string.auth_network_error
    }
}
