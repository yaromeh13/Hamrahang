package ir.hamrahang.app.ui

import android.content.Context
import ir.hamrahang.tv.data.search.SearchApiContract

/** One mobile-wide paging preference shared by Search and Home See All. */
object PaginationPreferences {
    private const val PREF_NAME = "mobile_search_settings"
    private const val KEY_AUTO_PAGINATION = "auto_pagination"

    const val PAGE_SIZE = SearchApiContract.PAGE_SIZE

    fun isAutoEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_PAGINATION, false)

    fun setAutoEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUTO_PAGINATION, enabled).apply()
    }
}

/** Backward-compatible alias for any older mobile call sites. */
@Deprecated("Use PaginationPreferences")
object SearchPaginationPreferences {
    fun isAutoEnabled(context: Context): Boolean =
        PaginationPreferences.isAutoEnabled(context)

    fun setAutoEnabled(context: Context, enabled: Boolean) =
        PaginationPreferences.setAutoEnabled(context, enabled)
}
