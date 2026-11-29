package dev.money.ledger.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.money.ledger.data.security.TokenCipher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.syncDataStore by preferencesDataStore(name = "sync_settings")

data class SyncConfig(
    val owner: String,
    val repo: String,
    val branch: String,
    val token: String,
) {
    val isConfigured: Boolean
        get() = owner.isNotBlank() && repo.isNotBlank() && token.isNotBlank()
}

data class SyncConfigView(
    val owner: String = "",
    val repo: String = "",
    val branch: String = "main",
    val hasToken: Boolean = false,
)

class SyncSettingsRepository(
    private val context: Context,
    private val tokenCipher: TokenCipher,
) {
    val configView: Flow<SyncConfigView> = context.syncDataStore.data.map { preferences ->
        SyncConfigView(
            owner = preferences[OWNER].orEmpty(),
            repo = preferences[REPO].orEmpty(),
            branch = preferences[BRANCH] ?: "main",
            hasToken = !preferences[TOKEN].isNullOrBlank(),
        )
    }

    suspend fun readConfig(): SyncConfig {
        val preferences = context.syncDataStore.data.first()
        return SyncConfig(
            owner = preferences[OWNER].orEmpty().trim(),
            repo = preferences[REPO].orEmpty().trim(),
            branch = preferences[BRANCH].orEmpty().trim().ifBlank { "main" },
            token = tokenCipher.decrypt(preferences[TOKEN].orEmpty()).orEmpty(),
        )
    }

    suspend fun save(
        owner: String,
        repo: String,
        branch: String,
        token: String,
    ) {
        context.syncDataStore.edit { preferences ->
            preferences[OWNER] = owner.trim()
            preferences[REPO] = repo.trim()
            preferences[BRANCH] = branch.trim().ifBlank { "main" }
            if (token.isNotBlank()) {
                preferences[TOKEN] = tokenCipher.encrypt(token.trim())
            }
        }
    }

    private companion object {
        val OWNER = stringPreferencesKey("owner")
        val REPO = stringPreferencesKey("repo")
        val BRANCH = stringPreferencesKey("branch")
        val TOKEN = stringPreferencesKey("token_cipher")
    }
}
