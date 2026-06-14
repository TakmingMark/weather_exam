package com.weather.core.domain.usecase

import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.DailyForecast
import com.weather.core.domain.repository.WeatherRepository
import com.weather.core.domain.util.DataResult
import javax.inject.Inject

class GetWeeklyForecastUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val aggregator: DailyForecastAggregator,
) {
    suspend operator fun invoke(coordinates: Coordinates): DataResult<List<DailyForecast>> =
        when (val result = weatherRepository.getHourlyForecast(coordinates)) {
            is DataResult.Success -> DataResult.Success(aggregator.aggregate(result.data))
            is DataResult.Failure -> result
        }
}
