package com.weather.core.data.mapper

import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.WeatherCondition
import com.weather.core.network.dto.CurrentWeatherDto
import java.time.LocalDateTime
import java.time.ZoneOffset

fun CurrentWeatherDto.toDomain(): CurrentWeather {
    val primary = weather.firstOrNull()
    return CurrentWeather(
        cityName = cityName,
        temperature = main.temp,
        feelsLike = main.feelsLike,
        humidity = main.humidity,
        windSpeed = wind.speed,
        condition = primary?.main.toWeatherCondition(),
        description = primary?.description.orEmpty(),
        iconCode = primary?.icon.orEmpty(),
        updatedAt = LocalDateTime.ofEpochSecond(
            timestampUtcSeconds + timezoneOffsetSeconds,
            0,
            ZoneOffset.UTC,
        ),
    )
}

private fun String?.toWeatherCondition(): WeatherCondition = when (this) {
    "Clear" -> WeatherCondition.CLEAR
    "Clouds" -> WeatherCondition.CLOUDS
    "Rain" -> WeatherCondition.RAIN
    "Drizzle" -> WeatherCondition.DRIZZLE
    "Thunderstorm" -> WeatherCondition.THUNDERSTORM
    "Snow" -> WeatherCondition.SNOW
    "Mist", "Smoke", "Haze", "Dust", "Fog", "Sand", "Ash", "Squall", "Tornado" -> WeatherCondition.MIST
    else -> WeatherCondition.UNKNOWN
}
