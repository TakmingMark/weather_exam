package com.weather.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.weather.core.domain.model.WeatherCondition

/** Short, localized label for a [WeatherCondition], shared across features. */
@Composable
fun WeatherCondition.label(): String = stringResource(
    when (this) {
        WeatherCondition.CLEAR -> R.string.condition_clear
        WeatherCondition.CLOUDS -> R.string.condition_clouds
        WeatherCondition.MIST -> R.string.condition_mist
        WeatherCondition.DRIZZLE -> R.string.condition_drizzle
        WeatherCondition.RAIN -> R.string.condition_rain
        WeatherCondition.SNOW -> R.string.condition_snow
        WeatherCondition.THUNDERSTORM -> R.string.condition_thunderstorm
        WeatherCondition.UNKNOWN -> R.string.condition_unknown
    },
)
