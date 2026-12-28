package com.northfield.bandkey.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.bandkey.domain.LicenseClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.bandKeyDataStore: DataStore<Preferences> by preferencesDataStore(name = "bandkey_prefs")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val selectedClass: LicenseClass = LicenseClass.TECHNICIAN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val dailyQotdEnabled: Boolean = false,
    val qotdStreak: Int = 0,
    val lastQotdAnsweredEpochDay: Long = -1L,
    val debugProPreviewEnabled: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val selectedClass = stringPreferencesKey("selected_class")
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val dailyQotd = booleanPreferencesKey("daily_qotd")
        val qotdStreak = intPreferencesKey("qotd_streak")
        val lastQotdDay = longPreferencesKey("last_qotd_day")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview")
        val lastSyncMs = longPreferencesKey("last_sync_ms")
    }

    val preferencesFlow: Flow<UserPreferences> = context.bandKeyDataStore.data
        .map { prefs ->
            UserPreferences(
                selectedClass = runCatching {
                    LicenseClass.valueOf(prefs[Keys.selectedClass] ?: LicenseClass.TECHNICIAN.name)
                }.getOrDefault(LicenseClass.TECHNICIAN),
                themeMode = runCatching {
                    ThemeMode.valueOf(prefs[Keys.themeMode] ?: ThemeMode.SYSTEM.name)
                }.getOrDefault(ThemeMode.SYSTEM),
                dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
                dailyQotdEnabled = prefs[Keys.dailyQotd] ?: false,
                qotdStreak = prefs[Keys.qotdStreak] ?: 0,
                lastQotdAnsweredEpochDay = prefs[Keys.lastQotdDay] ?: -1L,
                debugProPreviewEnabled = prefs[Keys.debugProPreview] ?: false,
                lastSyncEpochMs = prefs[Keys.lastSyncMs] ?: 0L,
            )
        }
        .flowOn(Dispatchers.IO)

    suspend fun current(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setSelectedClass(licenseClass: LicenseClass) = withContext(Dispatchers.IO) {
        context.bandKeyDataStore.edit { it[Keys.selectedClass] = licenseClass.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) = withContext(Dispatchers.IO) {
        context.bandKeyDataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.bandKeyDataStore.edit { it[Keys.dynamicColor] = enabled }
    }

    suspend fun setDailyQotdEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.bandKeyDataStore.edit { it[Keys.dailyQotd] = enabled }
    }

    suspend fun setDebugProPreviewEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.bandKeyDataStore.edit { it[Keys.debugProPreview] = enabled }
    }

    suspend fun recordQotdAnswer(epochDay: Long, isCorrect: Boolean): Int = withContext(Dispatchers.IO) {
        var resultingStreak = 0
        context.bandKeyDataStore.edit { prefs ->
            val currentStreak = prefs[Keys.qotdStreak] ?: 0
            val lastDay = prefs[Keys.lastQotdDay] ?: -1L
            resultingStreak = when {
                !isCorrect -> 0
                lastDay == epochDay -> currentStreak.coerceAtLeast(1)
                lastDay == epochDay - 1L -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.qotdStreak] = resultingStreak
            prefs[Keys.lastQotdDay] = epochDay
        }
        resultingStreak
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.bandKeyDataStore.edit { it[Keys.lastSyncMs] = epochMs }
        }
    }
}
