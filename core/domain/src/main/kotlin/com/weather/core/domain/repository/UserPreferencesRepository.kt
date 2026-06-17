package com.weather.core.domain.repository

import com.weather.core.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {

    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(themeMode: ThemeMode)


    val apiKey: Flow<String>

    suspend fun setApiKey(apiKey: String)
}
