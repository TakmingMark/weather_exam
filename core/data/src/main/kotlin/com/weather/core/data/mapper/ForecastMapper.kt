package com.weather.core.data.mapper

import com.weather.core.domain.model.HourlyForecast
import com.weather.core.network.dto.ForecastResponseDto
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Maps the transport [ForecastResponseDto] into domain [HourlyForecast] slices. The city-level
 * timezone offset is applied to every slice's UTC timestamp to get local wall-clock time, so the
 * aggregator can group by local date.
 */
fun ForecastResponseDto.toHourlyForecasts(): List<HourlyForecast> =
    items.map { item ->
        val primary = item.weather.firstOrNull()
        HourlyForecast(
            dateTime = LocalDateTime.ofEpochSecond(
                item.timestampUtcSeconds + city.timezoneOffsetSeconds,
                0,
                ZoneOffset.UTC,
            ),
            temperature = item.main.temp,
            condition = primary?.main.toWeatherCondition(),
            description = primary?.description.orEmpty(),
            iconCode = primary?.icon.orEmpty(),
            precipitationProbability = item.precipitationProbability,
        )
    }
