package com.weather.core.data.mapper

import com.weather.core.domain.model.WeatherCondition

internal fun String?.toWeatherCondition(): WeatherCondition = when (this) {
    "Clear" -> WeatherCondition.CLEAR
    "Clouds" -> WeatherCondition.CLOUDS
    "Rain" -> WeatherCondition.RAIN
    "Drizzle" -> WeatherCondition.DRIZZLE
    "Thunderstorm" -> WeatherCondition.THUNDERSTORM
    "Snow" -> WeatherCondition.SNOW
    "Mist", "Smoke", "Haze", "Dust", "Fog", "Sand", "Ash", "Squall", "Tornado" -> WeatherCondition.MIST
    else -> WeatherCondition.UNKNOWN
}
