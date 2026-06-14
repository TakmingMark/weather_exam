package com.weather.core.domain.model

import java.time.LocalDateTime

/**
 * @property cityName Display name of the city, e.g. "Taipei".
 * @property temperature Actual air temperature in Celsius, e.g. 28.5.
 * @property feelsLike Perceived temperature in Celsius, e.g. 31.2.
 * @property humidity Relative humidity as a percentage, e.g. 78.
 * @property windSpeed Wind speed in m/s, e.g. 3.2.
 * @property condition Coarse weather category for icon/branching logic, e.g. [WeatherCondition.CLOUDS].
 * @property description Human-readable detail from the API, e.g. "broken clouds".
 * @property iconCode OpenWeatherMap icon code; the UI decides how to render it, e.g. "04d".
 * @property updatedAt Observation time in the city's local time (the data layer has already applied
 *   the city's timezone offset), e.g. 2026-06-12T18:00.
 */
data class CurrentWeather(
    val cityName: String,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val windSpeed: Double,
    val condition: WeatherCondition,
    val description: String,
    val iconCode: String,
    val updatedAt: LocalDateTime,
)
