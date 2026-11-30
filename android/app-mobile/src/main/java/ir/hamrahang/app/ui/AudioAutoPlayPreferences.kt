package ir.hamrahang.app.ui

import android.content.Context

/** Mobile-only preference controlling immediate playback for Song and Podcast Home cards. */
object AudioAutoPlayPreferences {
    private const val PREF_NAME = "mobile_playback_settings"
    private const val KEY_AUDIO_AUTO_PLAY = "audio_auto_play"
    private const val DEFAULT_ENABLED = true

    fun isEnabled(context: Context): Boolean = context.applicationContext
        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_AUDIO_AUTO_PLAY, DEFAULT_ENABLED)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUDIO_AUTO_PLAY, enabled).apply()
    }

    fun reset(context: Context) {
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().remove(KEY_AUDIO_AUTO_PLAY).apply()
    }
}
