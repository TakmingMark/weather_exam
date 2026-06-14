package com.weather.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @property items The 3-hour slices (~40 of them, ascending by time).
 * @property city Carries the timezone offset, applied to every slice's UTC timestamp.
 */
@Serializable
data class ForecastResponseDto(
    @SerialName("list") val items: List<ForecastItemDto>,
    @SerialName("city") val city: ForecastCityDto,
)

/**
 * One 3-hour slice.
 *
 * @property timestampUtcSeconds Slice time as a UTC epoch in seconds, e.g. 1781353652.
 * @property main Temperature block.
 * @property weather Weather conditions; the primary one is the first element.
 * @property precipitationProbability Chance of precipitation 0.0–1.0 (`pop`), e.g. 0.32.
 */
@Serializable
data class ForecastItemDto(
    @SerialName("dt") val timestampUtcSeconds: Long,
    @SerialName("main") val main: MainDto,
    @SerialName("weather") val weather: List<WeatherDto>,
    @SerialName("pop") val precipitationProbability: Double = 0.0,
)

/**
 * The `city` block. Only the timezone is consumed.
 *
 * @property timezoneOffsetSeconds The city's offset from UTC in seconds, e.g. 28800 for UTC+8.
 */
@Serializable
data class ForecastCityDto(
    @SerialName("timezone") val timezoneOffsetSeconds: Int,
)
