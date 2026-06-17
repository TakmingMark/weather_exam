package com.weather.feature.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.usecase.GetCurrentLocationUseCase
import com.weather.core.domain.usecase.GetCurrentWeatherUseCase
import com.weather.core.domain.usecase.GetWeeklyForecastUseCase
import com.weather.core.domain.util.DataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val getCurrentWeather: GetCurrentWeatherUseCase,
    private val getWeeklyForecast: GetWeeklyForecastUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ForecastUiState>(ForecastUiState.Content())
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    fun load(coordinates: Coordinates?) {
        viewModelScope.launch {
            _uiState.value = ForecastUiState.Content()
            val target = coordinates ?: getCurrentLocation()
            if (target == null) {
                _uiState.value = ForecastUiState.LocationUnavailable
                return@launch
            }
            launch {
                val section = getCurrentWeather(target).toSection()
                updateContent { it.copy(currentWeather = section) }
            }
            launch {
                val section = getWeeklyForecast(target).toSection()
                updateContent { it.copy(weeklyForecast = section) }
            }
        }
    }

    private fun updateContent(
        transform: (ForecastUiState.Content) -> ForecastUiState.Content,
    ) = _uiState.update { state ->
        if (state is ForecastUiState.Content) transform(state) else state
    }
}

private fun <T> DataResult<T>.toSection(): SectionUiState<T> = when (this) {
    is DataResult.Success -> SectionUiState.Success(data)
    is DataResult.Failure -> SectionUiState.Error(error)
}
