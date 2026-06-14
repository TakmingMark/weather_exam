package com.weather.core.domain.repository

import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.HourlyForecast
import com.weather.core.domain.util.DataResult

interface WeatherRepository {

    suspend fun getCurrentWeather(coordinates: Coordinates): DataResult<CurrentWeather>

    /** Future 3-hour forecast slices (OWM 5day/3hour), ascending by time. */
    suspend fun getHourlyForecast(coordinates: Coordinates): DataResult<List<HourlyForecast>>
}
