package com.weather.core.domain.usecase

import com.weather.core.domain.model.DailyForecast
import com.weather.core.domain.model.HourlyForecast
import com.weather.core.domain.model.WeatherCondition
import javax.inject.Inject

/**
 * Folds 3-hour forecast slices into per-day summaries — the core domain rule behind the weekly view.
 *
 * Rules:
 * - Group by the city's local date, output ascending by date.
 * - Temperature: min / max across the day's slices.
 * - Precipitation probability: the day's max (users care whether it will rain *at all*, not the mean).
 * - Representative condition: the most frequent condition among daytime slices (06:00–18:00); falls
 *   back to all slices when a day has no daytime data. Ties break toward the more severe condition
 *   ([WeatherCondition] ordinal) — better to over-warn than send someone out without an umbrella.
 */
class DailyForecastAggregator @Inject constructor() {

    fun aggregate(slices: List<HourlyForecast>): List<DailyForecast> =
        slices.groupBy { it.dateTime.toLocalDate() }
            .map { (date, daySlices) ->
                DailyForecast(
                    date = date,
                    minTemperature = daySlices.minOf { it.temperature },
                    maxTemperature = daySlices.maxOf { it.temperature },
                    condition = dominantCondition(daySlices),
                    precipitationProbability = daySlices.maxOf { it.precipitationProbability },
                )
            }
            .sortedBy { it.date }

    private fun dominantCondition(daySlices: List<HourlyForecast>): WeatherCondition {
        val representative = daySlices
            .filter { it.dateTime.hour in DAYTIME_HOURS }
            .ifEmpty { daySlices }
        return representative
            .groupingBy { it.condition }
            .eachCount()
            .entries
            .maxWith(compareBy({ it.value }, { it.key.ordinal }))
            .key
    }

    private companion object {
        val DAYTIME_HOURS = 6..18
    }
}
