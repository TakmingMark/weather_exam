package com.weather.feature.forecast

import app.cash.turbine.test
import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.WeatherCondition
import com.weather.core.domain.usecase.GetCurrentLocationUseCase
import com.weather.core.domain.usecase.GetCurrentWeatherUseCase
import com.weather.core.domain.util.DataError
import com.weather.core.domain.util.DataResult
import com.weather.core.testing.MainDispatcherExtension
import io.mockk.coEvery
import io.mockk.mockk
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

    private val coordinates = Coordinates(latitude = 25.033, longitude = 121.5654)

    @Test
    fun showsWeatherOnSuccess() = runTest {
        coEvery { getCurrentLocation() } returns coordinates
        coEvery { getCurrentWeather(coordinates) } returns DataResult.Success(sampleWeather)

        val viewModel = ForecastViewModel(getCurrentLocation, getCurrentWeather)
        viewModel.load()

        viewModel.uiState.test {
            assertEquals(ForecastUiState.Success(sampleWeather), awaitItem())
        }
    }

    @Test
    fun showsErrorOnFetchFailure() = runTest {
        coEvery { getCurrentLocation() } returns coordinates
        coEvery { getCurrentWeather(coordinates) } returns DataResult.Failure(DataError.Unauthorized)

        val viewModel = ForecastViewModel(getCurrentLocation, getCurrentWeather)
        viewModel.load()

        viewModel.uiState.test {
            assertEquals(ForecastUiState.Error(DataError.Unauthorized), awaitItem())
        }
    }

    @Test
    fun showsLocationUnavailableWhenNoLocation() = runTest {
        coEvery { getCurrentLocation() } returns null

        val viewModel = ForecastViewModel(getCurrentLocation, getCurrentWeather)
        viewModel.load()

        viewModel.uiState.test {
            assertEquals(ForecastUiState.LocationUnavailable, awaitItem())
        }
    }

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
}
