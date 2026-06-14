package com.weather.core.domain.usecase

import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.repository.WeatherRepository
import com.weather.core.domain.util.DataResult
import javax.inject.Inject

class GetCurrentWeatherUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository,
) {
    suspend operator fun invoke(coordinates: Coordinates): DataResult<CurrentWeather> =
        weatherRepository.getCurrentWeather(coordinates)
}
