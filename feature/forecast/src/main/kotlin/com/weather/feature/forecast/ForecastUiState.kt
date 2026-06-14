package com.weather.feature.forecast

import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.DailyForecast
import com.weather.core.domain.util.DataError

sealed interface ForecastUiState {

    data object LocationUnavailable : ForecastUiState

    data class Content(
        val currentWeather: SectionUiState<CurrentWeather> = SectionUiState.Loading,
        val weeklyForecast: SectionUiState<List<DailyForecast>> = SectionUiState.Loading,
    ) : ForecastUiState
}

sealed interface SectionUiState<out T> {

    data object Loading : SectionUiState<Nothing>

    data class Success<T>(val data: T) : SectionUiState<T>

    data class Error(val error: DataError) : SectionUiState<Nothing>
}
