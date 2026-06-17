package com.weather.app

import app.cash.turbine.test
import com.weather.core.domain.model.ThemeMode
import com.weather.core.domain.repository.UserPreferencesRepository
import com.weather.core.testing.MainDispatcherExtension
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private val userPreferencesRepository = mockk<UserPreferencesRepository>(relaxed = true)

    @Test
    fun exposesThemeModeFromRepository() = runTest {
        every { userPreferencesRepository.themeMode } returns flowOf(ThemeMode.DARK)

        val viewModel = MainViewModel(userPreferencesRepository)

        viewModel.themeMode.test {
            // SharingStarted.Eagerly emits the SYSTEM seed first; assert the resolved value.
            assertEquals(ThemeMode.DARK, expectMostRecentItem())
        }
    }

    @Test
    fun defaultsToSystemBeforeRepositoryEmits() = runTest {
        // An empty upstream means stateIn keeps its seed value.
        every { userPreferencesRepository.themeMode } returns flowOf()

        val viewModel = MainViewModel(userPreferencesRepository)

        assertEquals(ThemeMode.SYSTEM, viewModel.themeMode.value)
    }
}
