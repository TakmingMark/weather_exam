package com.weather.core.data.repository

import com.weather.core.data.mapper.toDomain
import com.weather.core.data.mapper.toHourlyForecasts
import com.weather.core.data.util.safeApiCall
import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.HourlyForecast
import com.weather.core.domain.repository.WeatherRepository
import com.weather.core.domain.util.DataResult
import com.weather.core.network.WeatherApi
import javax.inject.Inject

internal class WeatherRepositoryImpl @Inject constructor(
    private val weatherApi: WeatherApi,
) : WeatherRepository {

    override suspend fun getCurrentWeather(coordinates: Coordinates): DataResult<CurrentWeather> =
        safeApiCall {
            weatherApi.getCurrentWeather(coordinates.latitude, coordinates.longitude).toDomain()
        }

    override suspend fun getHourlyForecast(coordinates: Coordinates): DataResult<List<HourlyForecast>> =
        safeApiCall {
            weatherApi.getForecast(coordinates.latitude, coordinates.longitude).toHourlyForecasts()
        }
}
