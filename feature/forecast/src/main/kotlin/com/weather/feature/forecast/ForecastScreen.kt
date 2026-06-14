package com.weather.feature.forecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weather.core.designsystem.theme.AppTheme
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.WeatherCondition
import com.weather.core.ui.rememberLocationRequest
import com.weather.core.ui.toUserMessage
import com.weather.feature.forecast.R
import java.time.LocalDateTime
import kotlin.math.roundToInt

@Composable
fun ForecastScreen(
    modifier: Modifier = Modifier,
    viewModel: ForecastViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestAndLoad = rememberLocationRequest(onResolved = viewModel::load)

    LaunchedEffect(Unit) { requestAndLoad() }

    ForecastContent(
        uiState = uiState,
        onRetry = requestAndLoad,
        modifier = modifier,
    )
}

@Composable
internal fun ForecastContent(
    uiState: ForecastUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (uiState) {
            ForecastUiState.Loading -> CircularProgressIndicator()
            is ForecastUiState.Success -> CurrentWeatherCard(uiState.weather)
            is ForecastUiState.Error -> MessageWithRetry(uiState.error.toUserMessage(), onRetry)
            ForecastUiState.LocationUnavailable ->
                MessageWithRetry(stringResource(R.string.forecast_location_unavailable), onRetry)
        }
    }
}

@Composable
private fun CurrentWeatherCard(weather: CurrentWeather) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = weather.cityName, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = stringResource(R.string.forecast_temperature, weather.temperature.roundToInt()),
            style = MaterialTheme.typography.displayLarge,
        )
        Text(text = weather.description, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(
                R.string.forecast_stats,
                weather.feelsLike.roundToInt(),
                weather.humidity,
                weather.windSpeed.toString(),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun MessageWithRetry(message: String, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) { Text(stringResource(R.string.forecast_retry)) }
    }
}

private val sampleWeather = CurrentWeather(
    cityName = "Taipei",
    temperature = 25.3,
    feelsLike = 25.2,
    humidity = 51,
    windSpeed = 0.45,
    condition = WeatherCondition.CLOUDS,
    description = "overcast clouds",
    iconCode = "04n",
    updatedAt = LocalDateTime.parse("2026-06-14T18:00"),
)

@Preview
@Composable
private fun ForecastSuccessPreview() {
    AppTheme {
        ForecastContent(uiState = ForecastUiState.Success(sampleWeather), onRetry = {})
    }
}

@Preview
@Composable
private fun ForecastLocationUnavailablePreview() {
    AppTheme {
        ForecastContent(uiState = ForecastUiState.LocationUnavailable, onRetry = {})
    }
}
