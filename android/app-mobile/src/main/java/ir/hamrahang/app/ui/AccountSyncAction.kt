package ir.hamrahang.app.ui

import android.content.Context
import ir.hamrahang.tv.data.auth.AuthSessionManager
import ir.hamrahang.tv.data.auth.AuthSessionStore
import ir.hamrahang.tv.data.favorite.AccountSyncRepository

/** Single account-sync entry point shared by Settings and Library. */
object AccountSyncAction {
    suspend fun sync(context: Context): Boolean {
        val appContext = context.applicationContext
        if (!AuthSessionStore.isLoggedIn(appContext)) return false
        val token = AuthSessionManager.refreshSession(appContext, force = true)
        return !token.isNullOrBlank() && runCatching {
            AccountSyncRepository(appContext).syncLocalData(token)
        }.getOrDefault(false)
    }
}
