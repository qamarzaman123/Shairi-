package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shayariDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "urdu_shayari_prefs"
)

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        val LAST_READ_ID = intPreferencesKey("last_read_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
    }

    val favoriteIds: Flow<Set<Int>> = context.shayariDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    val lastReadId: Flow<Int> = context.shayariDataStore.data.map { prefs ->
        prefs[Keys.LAST_READ_ID] ?: 1
    }

    val themeMode: Flow<ThemeMode> = context.shayariDataStore.data.map { prefs ->
        when (prefs[Keys.THEME_MODE]) {
            ThemeMode.DARK.name -> ThemeMode.DARK
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            else -> ThemeMode.SYSTEM
        }
    }

    val fontScale: Flow<Float> = context.shayariDataStore.data.map { prefs ->
        (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f)
    }

    suspend fun toggleFavorite(id: Int) {
        context.shayariDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS] ?: emptySet()
            val key = id.toString()
            prefs[Keys.FAVORITE_IDS] = if (current.contains(key)) {
                current - key
            } else {
                current + key
            }
        }
    }

    suspend fun setLastReadId(id: Int) {
        context.shayariDataStore.edit { prefs ->
            prefs[Keys.LAST_READ_ID] = id.coerceIn(1, Shayari.TOTAL_SHAYARI_COUNT)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.shayariDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setFontScale(scale: Float) {
        context.shayariDataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f)
        }
    }
}
