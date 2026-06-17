package com.weather.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.weather.core.domain.model.ThemeMode
import com.weather.core.domain.repository.UserPreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPreferencesRepository {

    override val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        preferences[THEME_MODE]?.toThemeMode() ?: ThemeMode.SYSTEM
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { preferences -> preferences[THEME_MODE] = themeMode.name }
    }

    override val apiKey: Flow<String> = dataStore.data.map { preferences ->
        preferences[API_KEY].orEmpty()
    }

    override suspend fun setApiKey(apiKey: String) {
        dataStore.edit { preferences -> preferences[API_KEY] = apiKey }
    }

    // Tolerate values written by older/newer builds: fall back to SYSTEM instead of crashing.
    private fun String.toThemeMode(): ThemeMode =
        ThemeMode.entries.firstOrNull { it.name == this } ?: ThemeMode.SYSTEM

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val API_KEY = stringPreferencesKey("api_key")
    }
}
