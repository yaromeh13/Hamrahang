package ir.hamrahang.app.ui

import android.content.Context

/** Optional scroll-triggered search paging; manual More cards are the default. */
object SearchPaginationPreferences {
    private const val PREF_NAME = "mobile_search_settings"
    private const val KEY_AUTO_PAGINATION = "auto_pagination"

    fun isAutoEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_PAGINATION, false)

    fun setAutoEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUTO_PAGINATION, enabled).apply()
    }
}
