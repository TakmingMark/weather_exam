package com.weather.feature.forecast

import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.DailyForecast
import com.weather.core.domain.model.WeatherCondition
import com.weather.core.domain.usecase.GetCurrentLocationUseCase
import com.weather.core.domain.usecase.GetCurrentWeatherUseCase
import com.weather.core.domain.usecase.GetWeeklyForecastUseCase
import com.weather.core.domain.util.DataError
import com.weather.core.domain.util.DataResult
import com.weather.core.testing.MainDispatcherExtension
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class ForecastViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private val getCurrentLocation = mockk<GetCurrentLocationUseCase>()
    private val getCurrentWeather = mockk<GetCurrentWeatherUseCase>()
    private val getWeeklyForecast = mockk<GetWeeklyForecastUseCase>()

    private val coordinates = Coordinates(latitude = 25.033, longitude = 121.5654)

    @Test
    fun bothSectionsSucceed() = runTest {
        coEvery { getCurrentLocation() } returns coordinates
        coEvery { getCurrentWeather(coordinates) } returns DataResult.Success(sampleWeather)
        coEvery { getWeeklyForecast(coordinates) } returns DataResult.Success(sampleDaily)

        val viewModel = forecastViewModel().apply { load(coordinates = null) }

        assertEquals(
            ForecastUiState.Content(
                currentWeather = SectionUiState.Success(sampleWeather),
                weeklyForecast = SectionUiState.Success(sampleDaily),
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun sectionsAreIndependent() = runTest {
        coEvery { getCurrentLocation() } returns coordinates
        coEvery { getCurrentWeather(coordinates) } returns DataResult.Failure(DataError.Unauthorized)
        coEvery { getWeeklyForecast(coordinates) } returns DataResult.Success(sampleDaily)

        val viewModel = forecastViewModel().apply { load(coordinates = null) }

        assertEquals(
            ForecastUiState.Content(
                currentWeather = SectionUiState.Error(DataError.Unauthorized),
                weeklyForecast = SectionUiState.Success(sampleDaily),
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun noLocation() = runTest {
        coEvery { getCurrentLocation() } returns null

        val viewModel = forecastViewModel().apply { load(coordinates = null) }

        assertEquals(ForecastUiState.LocationUnavailable, viewModel.uiState.value)
    }

    @Test
    fun usesGivenCityWithoutGps() = runTest {
        val tokyo = Coordinates(latitude = 35.68, longitude = 139.65)
        coEvery { getCurrentWeather(tokyo) } returns DataResult.Success(sampleWeather)
        coEvery { getWeeklyForecast(tokyo) } returns DataResult.Success(sampleDaily)

        val viewModel = forecastViewModel().apply { load(coordinates = tokyo) }

        assertEquals(
            ForecastUiState.Content(
                currentWeather = SectionUiState.Success(sampleWeather),
                weeklyForecast = SectionUiState.Success(sampleDaily),
            ),
            viewModel.uiState.value,
        )
        coVerify(exactly = 0) { getCurrentLocation() }
    }

    private fun forecastViewModel() =
        ForecastViewModel(getCurrentLocation, getCurrentWeather, getWeeklyForecast)

    private val sampleWeather = CurrentWeather(
        cityName = "Taipei",
        temperature = 25.3,
        feelsLike = 25.2,
        humidity = 51,
        windSpeed = 0.45,
        condition = WeatherCondition.CLOUDS,
        description = "overcast clouds",
        iconCode = "04n",
        updatedAt = LocalDateTime.parse("2026-06-14T18:00"),
    )

    private val sampleDaily = listOf(
        DailyForecast(LocalDate.parse("2026-06-14"), 24.0, 31.0, WeatherCondition.CLOUDS, 0.2),
    )
}
