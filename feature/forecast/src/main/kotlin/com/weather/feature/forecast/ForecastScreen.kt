package com.weather.feature.forecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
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
import com.weather.core.domain.model.Coordinates
import com.weather.core.domain.model.CurrentWeather
import com.weather.core.domain.model.DailyForecast
import com.weather.core.domain.model.WeatherCondition
import com.weather.core.navigation.Destination
import com.weather.core.ui.label
import com.weather.core.ui.rememberLocationRequest
import com.weather.core.ui.toUserMessage
import com.weather.feature.forecast.R
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ForecastScreen(
    route: Destination.Forecast? = null,
    modifier: Modifier = Modifier,
    viewModel: ForecastViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coordinates = route?.let { Coordinates(latitude = it.latitude, longitude = it.longitude) }

    val requestAndLoad = rememberLocationRequest(onResolved = { viewModel.load(coordinates = null) })
    val load: () -> Unit =
        if (coordinates != null) {
            { viewModel.load(coordinates) }
        } else {
            requestAndLoad
        }

    LaunchedEffect(coordinates) { load() }

    ForecastContent(
        uiState = uiState,
        onRetry = load,
        modifier = modifier,
    )
}

@Composable
internal fun ForecastContent(
    uiState: ForecastUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        ForecastUiState.LocationUnavailable -> Centered(modifier = modifier) {
            MessageWithRetry(
                message = stringResource(R.string.forecast_location_unavailable),
                onRetry = onRetry,
            )
        }

        is ForecastUiState.Content -> ForecastList(
            content = uiState,
            onRetry = onRetry,
            modifier = modifier,
        )
    }
}

@Composable
private fun ForecastList(
    content: ForecastUiState.Content,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            CurrentWeatherSection(
                state = content.currentWeather,
                onRetry = onRetry,
            )
        }
        item {
            Text(
                text = stringResource(R.string.forecast_weekly_title),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        weeklySection(
            state = content.weeklyForecast,
            onRetry = onRetry,
        )
    }
}

@Composable
private fun CurrentWeatherSection(
    state: SectionUiState<CurrentWeather>,
    onRetry: () -> Unit,
) {
    when (state) {
        SectionUiState.Loading -> SectionLoading()

        is SectionUiState.Success -> CurrentWeatherCard(weather = state.data)

        is SectionUiState.Error -> MessageWithRetry(
            message = state.error.toUserMessage(),
            onRetry = onRetry,
        )
    }
}

private fun LazyListScope.weeklySection(
    state: SectionUiState<List<DailyForecast>>,
    onRetry: () -> Unit,
) {
    when (state) {
        SectionUiState.Loading -> item { SectionLoading() }

        is SectionUiState.Success -> items(state.data) { daily ->
            DailyForecastRow(daily = daily)
        }

        is SectionUiState.Error -> item {
            MessageWithRetry(
                message = state.error.toUserMessage(),
                onRetry = onRetry,
            )
        }
    }
}

@Composable
private fun CurrentWeatherCard(weather: CurrentWeather) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = weather.cityName,
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.forecast_temperature, weather.temperature.roundToInt()),
            style = MaterialTheme.typography.displayLarge,
        )
        Text(
            text = weather.description,
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(8.dp))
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
private fun DailyForecastRow(daily: DailyForecast) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Absolute.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = daily.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = daily.condition.label(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(
                R.string.forecast_pop,
                (daily.precipitationProbability * 100).roundToInt(),
            ),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(
                R.string.forecast_temp_range,
                daily.minTemperature.roundToInt(),
                daily.maxTemperature.roundToInt(),
            ),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SectionLoading() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun MessageWithRetry(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.forecast_retry))
        }
    }
}

@Composable
private fun Centered(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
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

private val sampleDaily = listOf(
    DailyForecast(LocalDate.parse("2026-06-14"), 24.0, 31.0, WeatherCondition.CLOUDS, 0.2),
    DailyForecast(LocalDate.parse("2026-06-15"), 25.0, 33.0, WeatherCondition.RAIN, 0.8),
    DailyForecast(LocalDate.parse("2026-06-16"), 23.0, 29.0, WeatherCondition.THUNDERSTORM, 0.9),
)

@Preview
@Composable
private fun ForecastLoadedPreview() {
    AppTheme {
        ForecastContent(
            uiState = ForecastUiState.Content(
                currentWeather = SectionUiState.Success(sampleWeather),
                weeklyForecast = SectionUiState.Success(sampleDaily),
            ),
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun ForecastWeatherReadyWeeklyLoadingPreview() {
    AppTheme {
        ForecastContent(
            uiState = ForecastUiState.Content(
                currentWeather = SectionUiState.Success(sampleWeather),
                weeklyForecast = SectionUiState.Loading,
            ),
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun ForecastLocationUnavailablePreview() {
    AppTheme {
        ForecastContent(
            uiState = ForecastUiState.LocationUnavailable,
            onRetry = {},
        )
    }
}
