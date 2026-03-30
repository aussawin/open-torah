package com.opentorah.thaibible.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.opentorah.thaibible.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferences(private val context: Context) {

    private val fontSizeKey = floatPreferencesKey("font_size_sp")
    private val themeModeKey = stringPreferencesKey("theme_mode")

    companion object {
        const val MIN_FONT_SIZE = 14f
        const val MAX_FONT_SIZE = 32f
        const val DEFAULT_FONT_SIZE = 18f
        const val FONT_SIZE_STEP = 2f
    }

    val fontSizeSp: Flow<Float> = context.dataStore.data
        .map { prefs -> prefs[fontSizeKey] ?: DEFAULT_FONT_SIZE }

    val themeMode: Flow<ThemeMode> = context.dataStore.data
        .map { prefs ->
            when (prefs[themeModeKey]) {
                ThemeMode.SEPIA.name -> ThemeMode.SEPIA
                ThemeMode.DARK.name -> ThemeMode.DARK
                else -> ThemeMode.NORMAL
            }
        }

    suspend fun increaseFontSize() {
        context.dataStore.edit { prefs ->
            val current = prefs[fontSizeKey] ?: DEFAULT_FONT_SIZE
            prefs[fontSizeKey] = (current + FONT_SIZE_STEP).coerceAtMost(MAX_FONT_SIZE)
        }
    }

    suspend fun decreaseFontSize() {
        context.dataStore.edit { prefs ->
            val current = prefs[fontSizeKey] ?: DEFAULT_FONT_SIZE
            prefs[fontSizeKey] = (current - FONT_SIZE_STEP).coerceAtLeast(MIN_FONT_SIZE)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun cycleThemeMode(current: ThemeMode) {
        val next = when (current) {
            ThemeMode.NORMAL -> ThemeMode.SEPIA
            ThemeMode.SEPIA -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.NORMAL
        }
        setThemeMode(next)
    }
}
