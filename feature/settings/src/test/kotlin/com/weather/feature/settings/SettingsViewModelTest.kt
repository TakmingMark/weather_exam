package com.weather.feature.settings

import app.cash.turbine.test
import com.weather.core.domain.model.ThemeMode
import com.weather.core.domain.repository.UserPreferencesRepository
import com.weather.core.testing.MainDispatcherExtension
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private val userPreferencesRepository = mockk<UserPreferencesRepository>(relaxed = true)

    @Test
    fun exposesThemeModeFromRepository() = runTest {
        every { userPreferencesRepository.themeMode } returns flowOf(ThemeMode.DARK)

        val viewModel = SettingsViewModel(userPreferencesRepository)

        viewModel.themeMode.test {
            // skip the SYSTEM seed value that stateIn emits before the upstream flow arrives
            assertEquals(ThemeMode.DARK, expectMostRecentItem())
        }
    }

    @Test
    fun onThemeModeSelectedPersistsChoice() = runTest {
        every { userPreferencesRepository.themeMode } returns flowOf(ThemeMode.SYSTEM)

        val viewModel = SettingsViewModel(userPreferencesRepository)
        viewModel.onThemeModeSelected(ThemeMode.LIGHT)

        coVerify { userPreferencesRepository.setThemeMode(ThemeMode.LIGHT) }
    }

    @Test
    fun exposesApiKeyFromRepository() = runTest {
        every { userPreferencesRepository.apiKey } returns flowOf("my-key")

        val viewModel = SettingsViewModel(userPreferencesRepository)

        viewModel.apiKey.test {
            // skip the empty seed value that stateIn emits before the upstream flow arrives
            assertEquals("my-key", expectMostRecentItem())
        }
    }

    @Test
    fun onApiKeySavedTrimsAndPersists() = runTest {
        every { userPreferencesRepository.apiKey } returns flowOf("")

        val viewModel = SettingsViewModel(userPreferencesRepository)
        viewModel.onApiKeySaved("  abc123  ")

        coVerify { userPreferencesRepository.setApiKey("abc123") }
    }

    @Test
    fun onApiKeyResetClearsStoredKey() = runTest {
        every { userPreferencesRepository.apiKey } returns flowOf("user-key")

        val viewModel = SettingsViewModel(userPreferencesRepository)
        viewModel.onApiKeyReset()

        coVerify { userPreferencesRepository.setApiKey("") }
    }
}
