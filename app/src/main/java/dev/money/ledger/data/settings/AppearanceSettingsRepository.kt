package dev.money.ledger.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appearanceDataStore by preferencesDataStore(name = "appearance_settings")

enum class AppTheme(val storageKey: String) {
    JADE("jade"),
    INDIGO("indigo"),
    PLUM("plum"),
    FOREST("forest"),
    CORAL("coral"),
    AMBER("amber"),
    ;

    companion object {
        fun fromStorageKey(value: String?): AppTheme =
            entries.firstOrNull { it.storageKey == value } ?: JADE
    }
}

enum class ThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    ;

    companion object {
        fun fromStorageKey(value: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == value } ?: SYSTEM
    }
}

data class AppearanceSettings(
    val theme: AppTheme = AppTheme.JADE,
    val mode: ThemeMode = ThemeMode.SYSTEM,
)

class AppearanceSettingsRepository(private val context: Context) {
    val settings: Flow<AppearanceSettings> = context.appearanceDataStore.data.map { preferences ->
        AppearanceSettings(
            theme = AppTheme.fromStorageKey(preferences[THEME]),
            mode = ThemeMode.fromStorageKey(preferences[MODE]),
        )
    }

    suspend fun setTheme(theme: AppTheme) {
        context.appearanceDataStore.edit { preferences ->
            preferences[THEME] = theme.storageKey
        }
    }

    suspend fun setMode(mode: ThemeMode) {
        context.appearanceDataStore.edit { preferences ->
            preferences[MODE] = mode.storageKey
        }
    }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val MODE = stringPreferencesKey("mode")
    }
}

