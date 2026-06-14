package com.weather.feature.forecast

import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.util.DataError

sealed interface ForecastUiState {

    data object Loading : ForecastUiState

    data class Success(val weather: CurrentWeather) : ForecastUiState

    data class Error(val error: DataError) : ForecastUiState

    data object LocationUnavailable : ForecastUiState
}
