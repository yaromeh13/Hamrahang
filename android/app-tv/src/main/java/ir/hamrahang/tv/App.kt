package ir.hamrahang.tv

import android.app.Application
import ir.hamrahang.tv.channel.HomeChannelPublisher
import ir.hamrahang.tv.data.local.DatabaseProvider
import ir.hamrahang.tv.playback.PlaybackManager
import ir.hamrahang.tv.util.Ui
import ir.hamrahang.tv.network.NetworkMonitor

import ir.hamrahang.tv.player.BackgroundManager
import ir.hamrahang.tv.player.PlaybackArtwork
import ir.hamrahang.tv.player.PlayerManager
import ir.hamrahang.tv.player.PlayerNotifier
import ir.hamrahang.tv.ui.message.MessageManager
import ir.hamrahang.tv.settings.SettingsManager
import ir.hamrahang.tv.data.taxonomy.TaxonomyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        Ui.init(this)
        DatabaseProvider.init(applicationContext)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { TaxonomyRepository.refreshIfExpired() }
        }
        NetworkMonitor.init(this)
        SettingsManager.init(this)
        PlayerManager.notifier = object : PlayerNotifier {
            override fun info(text: String) { MessageManager.info(text) }
            override fun warning(text: String) { MessageManager.warning(text) }
            override fun error(text: String) { MessageManager.error(text) }
        }
        PlaybackArtwork.listener = BackgroundManager::set
        PlaybackManager.init(this)
        HomeChannelPublisher.publish(this)
        // Starts the LAN receiver and a foreground keep-alive so the phone can still
        // discover this TV after the UI is no longer in the foreground.
        ir.hamrahang.tv.remote.TvRemoteKeepAliveService.start(this)
    }
}