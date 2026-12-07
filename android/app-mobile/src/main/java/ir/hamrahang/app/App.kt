package ir.hamrahang.app

import android.app.Application
import android.widget.Toast
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.network.NetworkMonitor
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerNotifier
import ir.hamrahang.tv.settings.SettingsManager
import ir.hamrahang.tv.data.taxonomy.TaxonomyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        DatabaseProvider.init(applicationContext)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { TaxonomyRepository.refreshIfExpired() }
        }
        NetworkMonitor.init(this)
        SettingsManager.init(this)

        PlayerManager.notifier = object : PlayerNotifier {
            override fun info(text: String) = toast(text)
            override fun warning(text: String) = toast(text)
            override fun error(text: String) = toast(text)
        }
        PlaybackManager.init(this)
        PlayerManager.remote = ir.hamrahang.app.cast.RemotePlaybackRouter
        ir.hamrahang.app.cast.RemotePlaybackRouter.init(this)
        ir.hamrahang.app.remote.LocalMediaServer.init(this)
        ir.hamrahang.app.remote.DlnaMediaServer.init(this)
        ir.hamrahang.app.remote.TvLink.init(this)
        ir.hamrahang.app.cast.CastBridge.init(this)
    }

    private fun toast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }
}
