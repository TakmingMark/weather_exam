package com.weather.core.data.mapper

import com.weather.core.domain.model.WeatherCondition
import com.weather.core.network.dto.ForecastCityDto
import com.weather.core.network.dto.ForecastItemDto
import com.weather.core.network.dto.ForecastResponseDto
import com.weather.core.network.dto.MainDto
import com.weather.core.network.dto.WeatherDto
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class ForecastMapperTest {

    @Test
    @DisplayName("maps each slice, applying the city timezone offset and condition word")
    fun mapsSlices() {
        val dto = ForecastResponseDto(
            items = listOf(
                item("Rain", temp = 24.0, pop = 0.6, dt = 1781353652),
                item("Clear", temp = 28.0, pop = 0.0, dt = 1781364452),
            ),
            city = ForecastCityDto(timezoneOffsetSeconds = 28800),
        )

        val result = dto.toHourlyForecasts()

        assertEquals(2, result.size)
        assertEquals(
            LocalDateTime.ofEpochSecond(1781353652 + 28800, 0, ZoneOffset.UTC),
            result[0].dateTime,
        )
        assertEquals(24.0, result[0].temperature)
        assertEquals(WeatherCondition.RAIN, result[0].condition)
        assertEquals(0.6, result[0].precipitationProbability)
        assertEquals(WeatherCondition.CLEAR, result[1].condition)
    }

    @Test
    @DisplayName("empty weather list on a slice falls back to UNKNOWN")
    fun emptyWeatherFallsBack() {
        val dto = ForecastResponseDto(
            items = listOf(
                ForecastItemDto(
                    timestampUtcSeconds = 1781353652,
                    main = MainDto(temp = 20.0, feelsLike = 20.0, tempMin = 19.0, tempMax = 21.0, pressure = 1006, humidity = 60),
                    weather = emptyList(),
                    precipitationProbability = 0.1,
                ),
            ),
            city = ForecastCityDto(timezoneOffsetSeconds = 0),
        )

        assertEquals(WeatherCondition.UNKNOWN, dto.toHourlyForecasts().single().condition)
    }

    private fun item(main: String, temp: Double, pop: Double, dt: Long) = ForecastItemDto(
        timestampUtcSeconds = dt,
        main = MainDto(temp = temp, feelsLike = temp, tempMin = temp, tempMax = temp, pressure = 1006, humidity = 60),
        weather = listOf(WeatherDto(id = 500, main = main, description = main.lowercase(), icon = "10d")),
        precipitationProbability = pop,
    )
}
