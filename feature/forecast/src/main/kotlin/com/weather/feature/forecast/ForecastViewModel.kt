package com.weather.feature.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weather.core.domain.usecase.GetCurrentLocationUseCase
import com.weather.core.domain.usecase.GetCurrentWeatherUseCase
import com.weather.core.domain.util.DataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val getCurrentWeather: GetCurrentWeatherUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ForecastUiState>(ForecastUiState.Loading)
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = ForecastUiState.Loading
            val coordinates = getCurrentLocation()
            _uiState.value = if (coordinates == null) {
                ForecastUiState.LocationUnavailable
            } else {
                when (val result = getCurrentWeather(coordinates)) {
                    is DataResult.Success -> ForecastUiState.Success(result.data)
                    is DataResult.Failure -> ForecastUiState.Error(result.error)
                }
            }
        }
    }
}
