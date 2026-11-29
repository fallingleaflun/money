package dev.money.ledger

import android.app.Application
import dev.money.ledger.data.AppContainer
import dev.money.ledger.data.settings.SyncConfig
import dev.money.ledger.data.sync.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MoneyApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        applicationScope.launch {
            container.moneyRepository.ensureSeeded()
            val config: SyncConfig = container.syncSettingsRepository.readConfig()
            if (config.isConfigured) {
                SyncScheduler.schedule(this@MoneyApplication)
            }
        }
    }
}
