package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "maqamat_prefs")

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

enum class StartTab {
  WEB,
  ARTICLES,
}

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val startTab: StartTab = StartTab.WEB,
  val textZoomPercent: Int = 100,
)

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val START_TAB = stringPreferencesKey("start_tab")
    val TEXT_ZOOM = intPreferencesKey("text_zoom_percent")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      val theme =
        prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
          ?: ThemeMode.SYSTEM
      val startTab =
        prefs[Keys.START_TAB]?.let { runCatching { StartTab.valueOf(it) }.getOrNull() }
          ?: StartTab.WEB
      val zoom = (prefs[Keys.TEXT_ZOOM] ?: 100).coerceIn(85, 145)
      UserPreferences(themeMode = theme, startTab = startTab, textZoomPercent = zoom)
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setStartTab(tab: StartTab) {
    context.dataStore.edit { it[Keys.START_TAB] = tab.name }
  }

  suspend fun setTextZoomPercent(percent: Int) {
    context.dataStore.edit { it[Keys.TEXT_ZOOM] = percent.coerceIn(85, 145) }
  }
}
