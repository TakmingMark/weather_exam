package com.weather.core.domain.repository

import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.util.DataResult

interface WeatherRepository {

    suspend fun getCurrentWeather(coordinates: Coordinates): DataResult<CurrentWeather>
}
