package com.weather.core.domain.usecase

import com.weather.core.domain.model.City
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.WeatherCondition
import com.weather.core.domain.repository.WeatherRepository
import com.weather.core.domain.util.DataError
import com.weather.core.domain.util.DataResult
import io.mockk.coEvery
import io.mockk.mockk
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class GetCurrentWeatherUseCaseTest {

    private val repository = mockk<WeatherRepository>()
    private val useCase = GetCurrentWeatherUseCase(repository)

    private val taipei = City(
        name = "Taipei",
        country = "TW",
        latitude = 25.0330,
        longitude = 121.5654,
    )

    @Test
    fun returnsCurrentWeatherOnSuccess() = runTest {
        val weather = CurrentWeather(
            cityName = "Taipei",
            temperature = 28.5,
            feelsLike = 31.0,
            humidity = 78,
            windSpeed = 3.2,
            condition = WeatherCondition.CLOUDS,
            description = "scattered clouds",
            iconCode = "03d",
            updatedAt = LocalDateTime.parse("2026-06-12T10:00"),
        )
        coEvery { repository.getCurrentWeather(taipei) } returns DataResult.Success(weather)

        val result = useCase(taipei)

        require(result is DataResult.Success)
        assertEquals(weather, result.data)
    }

    @Test
    fun propagatesRepositoryFailure() = runTest {
        val error = DataError.Unauthorized
        coEvery { repository.getCurrentWeather(taipei) } returns DataResult.Failure(error)

        val result = useCase(taipei)

        require(result is DataResult.Failure)
        assertEquals(error, result.error)
    }
}
