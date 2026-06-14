package com.weather.core.domain.usecase

import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.HourlyForecast
import com.weather.core.domain.model.WeatherCondition
import com.weather.core.domain.repository.WeatherRepository
import com.weather.core.domain.util.DataError
import com.weather.core.domain.util.DataResult
import io.mockk.coEvery
import io.mockk.mockk
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class GetWeeklyForecastUseCaseTest {

    private val repository = mockk<WeatherRepository>()
    private val useCase = GetWeeklyForecastUseCase(repository, DailyForecastAggregator())

    private val coordinates = Coordinates(latitude = 25.033, longitude = 121.5654)

    @Test
    fun aggregatesSlices() = runTest {
        coEvery { repository.getHourlyForecast(coordinates) } returns DataResult.Success(
            listOf(
                slice("2026-06-12T09:00", 24.0),
                slice("2026-06-12T15:00", 31.0),
                slice("2026-06-13T09:00", 22.0),
            ),
        )

        val result = useCase(coordinates)

        require(result is DataResult.Success)
        assertEquals(2, result.data.size)
        assertEquals(LocalDate.parse("2026-06-12"), result.data[0].date)
        assertEquals(24.0, result.data[0].minTemperature)
        assertEquals(31.0, result.data[0].maxTemperature)
    }

    @Test
    fun propagatesFailure() = runTest {
        coEvery { repository.getHourlyForecast(coordinates) } returns
            DataResult.Failure(DataError.Unauthorized)

        val result = useCase(coordinates)

        require(result is DataResult.Failure)
        assertEquals(DataError.Unauthorized, result.error)
    }

    private fun slice(dateTime: String, temperature: Double) = HourlyForecast(
        dateTime = LocalDateTime.parse(dateTime),
        temperature = temperature,
        condition = WeatherCondition.CLEAR,
        description = "clear sky",
        iconCode = "01d",
        precipitationProbability = 0.0,
    )
}
