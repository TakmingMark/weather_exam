package com.weather.core.data.mapper

import com.weather.core.domain.model.WeatherCondition
import com.weather.core.network.dto.CloudsDto
import com.weather.core.network.dto.CoordDto
import com.weather.core.network.dto.CurrentWeatherDto
import com.weather.core.network.dto.MainDto
import com.weather.core.network.dto.SysDto
import com.weather.core.network.dto.WeatherDto
import com.weather.core.network.dto.WindDto
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class CurrentWeatherMapperTest {

    @Test
    fun mapsScalarFieldsAndLocalTime() {
        val dto = baseDto().copy(
            main = MainDto(
                temp = 25.25,
                feelsLike = 25.16,
                tempMin = 24.08,
                tempMax = 25.52,
                pressure = 1006,
                humidity = 51
            ),
            wind = WindDto(speed = 0.45),
            timestampUtcSeconds = 1781353652,
            timezoneOffsetSeconds = 28800,
        )

        val bo = dto.toDomain()

        assertEquals(25.25, bo.temperature)
        assertEquals(25.16, bo.feelsLike)
        assertEquals(51, bo.humidity)
        assertEquals(0.45, bo.windSpeed)
        // 1781353652 (UTC) + 28800 (UTC+8) read as a UTC wall clock == the city's local time.
        assertEquals(
            LocalDateTime.ofEpochSecond(1781353652 + 28800, 0, ZoneOffset.UTC),
            bo.updatedAt,
        )
    }

    @ParameterizedTest
    @CsvSource(
        "Clear, CLEAR",
        "Clouds, CLOUDS",
        "Rain, RAIN",
        "Drizzle, DRIZZLE",
        "Thunderstorm, THUNDERSTORM",
        "Snow, SNOW",
        "Mist, MIST",
        "Haze, MIST",
        "Tornado, MIST",
        "Pizza, UNKNOWN",
    )
    fun mapsConditionWord(apiMain: String, expected: WeatherCondition) {
        val dto = baseDto().copy(
            weather = listOf(WeatherDto(id = 0, main = apiMain, description = "x", icon = "01d")),
        )

        assertEquals(expected, dto.toDomain().condition)
    }

    @Test
    fun emptyWeatherListFallsBack() {
        val dto = baseDto().copy(weather = emptyList())

        val bo = dto.toDomain()

        assertEquals(WeatherCondition.UNKNOWN, bo.condition)
        assertEquals("", bo.description)
        assertEquals("", bo.iconCode)
    }

    private fun baseDto() = CurrentWeatherDto(
        coord = CoordDto(longitude = 121.5654, latitude = 25.033),
        weather = listOf(
            WeatherDto(
                id = 804,
                main = "Clouds",
                description = "overcast clouds",
                icon = "04n"
            )
        ),
        main = MainDto(
            temp = 25.25,
            feelsLike = 25.16,
            tempMin = 24.08,
            tempMax = 25.52,
            pressure = 1006,
            humidity = 51
        ),
        wind = WindDto(speed = 0.45),
        clouds = CloudsDto(all = 100),
        timestampUtcSeconds = 1781353652,
        sys = SysDto(country = "TW", sunriseUtcSeconds = 1781298213, sunsetUtcSeconds = 1781347440),
        timezoneOffsetSeconds = 28800,
        cityId = 1675720,
        cityName = "Taipei",
    )
}
