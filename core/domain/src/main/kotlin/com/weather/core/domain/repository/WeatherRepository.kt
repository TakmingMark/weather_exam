package com.weather.core.domain.repository

import com.weather.core.domain.model.City
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.util.DataResult

interface WeatherRepository {

    suspend fun getCurrentWeather(city: City): DataResult<CurrentWeather>
}
