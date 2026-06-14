package com.weather.core.domain.model

import java.time.LocalDateTime

/**
 * @property dateTime The slice's time in the city's local zone (offset already applied by the mapper).
 * @property precipitationProbability Chance of precipitation in 0.0–1.0.
 */
data class HourlyForecast(
    val dateTime: LocalDateTime,
    val temperature: Double,
    val condition: WeatherCondition,
    val description: String,
    val iconCode: String,
    val precipitationProbability: Double,
)
