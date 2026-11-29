package dev.money.ledger.data

import android.content.Context
import dev.money.ledger.data.db.MoneyDatabase
import dev.money.ledger.data.security.TokenCipher
import dev.money.ledger.data.settings.AppearanceSettingsRepository
import dev.money.ledger.data.settings.SyncSettingsRepository
import dev.money.ledger.data.sync.GitHubSyncService

class AppContainer(context: Context) {
    private val database = MoneyDatabase.create(context)
    private val tokenCipher = TokenCipher()

    val moneyRepository = MoneyRepository(
        categoryDao = database.categoryDao(),
        transactionDao = database.transactionDao(),
    )
    val syncSettingsRepository = SyncSettingsRepository(context, tokenCipher)
    val appearanceSettingsRepository = AppearanceSettingsRepository(context)
    val githubSyncService = GitHubSyncService(
        repository = moneyRepository,
        settingsRepository = syncSettingsRepository,
    )
}

