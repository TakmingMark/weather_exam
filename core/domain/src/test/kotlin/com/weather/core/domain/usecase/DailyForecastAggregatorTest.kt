package com.weather.core.domain.usecase

import com.weather.core.domain.model.HourlyForecast
import com.weather.core.domain.model.WeatherCondition
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class DailyForecastAggregatorTest {

    private val aggregator = DailyForecastAggregator()

    @Test
    @DisplayName("groups slices by local date, output ascending by date")
    fun groupsByDateAscending() {
        val slices = listOf(
            slice("2026-06-13T09:00"),
            slice("2026-06-12T09:00"),
            slice("2026-06-12T15:00"),
        )

        val result = aggregator.aggregate(slices)

        assertEquals(
            listOf(LocalDate.parse("2026-06-12"), LocalDate.parse("2026-06-13")),
            result.map { it.date },
        )
    }

    @Test
    @DisplayName("temperature min/max per day, precipitation takes the day's max")
    fun aggregatesTemperatureAndPrecipitation() {
        val slices = listOf(
            slice("2026-06-12T06:00", temperature = 21.0, pop = 0.1),
            slice("2026-06-12T12:00", temperature = 30.5, pop = 0.8),
            slice("2026-06-12T18:00", temperature = 25.0, pop = 0.3),
        )

        val day = aggregator.aggregate(slices).single()

        assertEquals(21.0, day.minTemperature)
        assertEquals(30.5, day.maxTemperature)
        assertEquals(0.8, day.precipitationProbability)
    }

    @Test
    @DisplayName("representative condition uses daytime (06-18) slices, ignoring overnight ones")
    fun dominantConditionUsesDaytime() {
        val slices = listOf(
            slice("2026-06-12T00:00", condition = WeatherCondition.THUNDERSTORM),
            slice("2026-06-12T03:00", condition = WeatherCondition.THUNDERSTORM),
            slice("2026-06-12T09:00", condition = WeatherCondition.CLEAR),
            slice("2026-06-12T12:00", condition = WeatherCondition.CLEAR),
            slice("2026-06-12T15:00", condition = WeatherCondition.CLOUDS),
        )

        assertEquals(WeatherCondition.CLEAR, aggregator.aggregate(slices).single().condition)
    }

    @Test
    @DisplayName("ties break toward the more severe condition")
    fun dominantConditionTieBreaksBySeverity() {
        val slices = listOf(
            slice("2026-06-12T09:00", condition = WeatherCondition.CLEAR),
            slice("2026-06-12T12:00", condition = WeatherCondition.RAIN),
        )

        assertEquals(WeatherCondition.RAIN, aggregator.aggregate(slices).single().condition)
    }

    @Test
    @DisplayName("falls back to all slices when a day has no daytime data")
    fun fallsBackToAllSlices() {
        val slices = listOf(slice("2026-06-12T21:00", condition = WeatherCondition.SNOW))

        assertEquals(WeatherCondition.SNOW, aggregator.aggregate(slices).single().condition)
    }

    @Test
    @DisplayName("empty input yields empty output")
    fun emptyInput() {
        assertTrue(aggregator.aggregate(emptyList()).isEmpty())
    }

    private fun slice(
        dateTime: String,
        temperature: Double = 25.0,
        condition: WeatherCondition = WeatherCondition.CLEAR,
        pop: Double = 0.0,
    ) = HourlyForecast(
        dateTime = LocalDateTime.parse(dateTime),
        temperature = temperature,
        condition = condition,
        description = condition.name.lowercase(),
        iconCode = "01d",
        precipitationProbability = pop,
    )
}
