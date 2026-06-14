package com.weather.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response of the OWM Current Weather API (https://openweathermap.org/current).
 *
 * @property coord Geographic coordinates the API resolved the request to.
 * @property weather Weather condition entries; the primary one is the first element.
 * @property base Internal parameter from the API, e.g. "stations".
 * @property main Temperature, pressure and humidity block.
 * @property visibility Visibility in meters, capped at 10000, e.g. 10000.
 * @property wind Wind block.
 * @property clouds Cloudiness block.
 * @property rain Rain volume block; present only while it is raining.
 * @property snow Snow volume block; present only while it is snowing.
 * @property timestampUtcSeconds Observation time as a UTC epoch in seconds, e.g. 1781353652.
 * @property sys Country/sunrise/sunset block.
 * @property timezoneOffsetSeconds The city's offset from UTC in seconds, e.g. 28800 for UTC+8.
 * @property cityId OpenWeatherMap city id, e.g. 1675720.
 * @property cityName City name resolved by the API, e.g. "Taipei".
 * @property cod Internal response code from the API, e.g. 200.
 */
@Serializable
data class CurrentWeatherDto(
    @SerialName("coord") val coord: CoordDto,
    @SerialName("weather") val weather: List<WeatherDto>,
    @SerialName("base") val base: String? = null,
    @SerialName("main") val main: MainDto,
    @SerialName("visibility") val visibility: Int? = null,
    @SerialName("wind") val wind: WindDto,
    @SerialName("clouds") val clouds: CloudsDto,
    @SerialName("rain") val rain: PrecipitationDto? = null,
    @SerialName("snow") val snow: PrecipitationDto? = null,
    @SerialName("dt") val timestampUtcSeconds: Long,
    @SerialName("sys") val sys: SysDto,
    @SerialName("timezone") val timezoneOffsetSeconds: Int,
    @SerialName("id") val cityId: Long,
    @SerialName("name") val cityName: String,
    @SerialName("cod") val cod: Int? = null,
)

/**
 * @property longitude Longitude in decimal degrees, e.g. 121.5654.
 * @property latitude Latitude in decimal degrees, e.g. 25.033.
 */
@Serializable
data class CoordDto(
    @SerialName("lon") val longitude: Double,
    @SerialName("lat") val latitude: Double,
)

/**
 * @property id OWM condition id used for fine-grained grouping, e.g. 804.
 * @property main Coarse category word that maps to the domain [com.weather.core.domain.model.WeatherCondition],
 *   e.g. "Clear", "Clouds", "Rain".
 * @property description Human-readable detail, e.g. "overcast clouds".
 * @property icon OpenWeatherMap icon code, e.g. "04n".
 */
@Serializable
data class WeatherDto(
    @SerialName("id") val id: Int,
    @SerialName("main") val main: String,
    @SerialName("description") val description: String,
    @SerialName("icon") val icon: String,
)

/**
 * @property temp Actual air temperature in Celsius, e.g. 25.25.
 * @property feelsLike Perceived temperature in Celsius, e.g. 25.16.
 * @property tempMin Minimum observed temperature in Celsius, e.g. 24.08.
 * @property tempMax Maximum observed temperature in Celsius, e.g. 25.52.
 * @property pressure Sea-level atmospheric pressure in hPa, e.g. 1006.
 * @property humidity Relative humidity as a percentage, e.g. 51.
 * @property seaLevelPressure Atmospheric pressure at sea level in hPa; sometimes omitted, e.g. 1006.
 * @property groundLevelPressure Atmospheric pressure at ground level in hPa; sometimes omitted, e.g. 985.
 */
@Serializable
data class MainDto(
    @SerialName("temp") val temp: Double,
    @SerialName("feels_like") val feelsLike: Double,
    @SerialName("temp_min") val tempMin: Double,
    @SerialName("temp_max") val tempMax: Double,
    @SerialName("pressure") val pressure: Int,
    @SerialName("humidity") val humidity: Int,
    @SerialName("sea_level") val seaLevelPressure: Int? = null,
    @SerialName("grnd_level") val groundLevelPressure: Int? = null,
)

/**
 * @property speed Wind speed in m/s (units=metric), e.g. 0.45.
 * @property degrees Wind direction in meteorological degrees, e.g. 0.
 * @property gust Wind gust in m/s; sometimes omitted, e.g. 3.58.
 */
@Serializable
data class WindDto(
    @SerialName("speed") val speed: Double,
    @SerialName("deg") val degrees: Int? = null,
    @SerialName("gust") val gust: Double? = null,
)

/**
 * @property all Cloudiness as a percentage, e.g. 100.
 */
@Serializable
data class CloudsDto(
    @SerialName("all") val all: Int,
)

/**
 * @property oneHour Volume for the last hour in mm, e.g. 0.5.
 * @property threeHour Volume for the last three hours in mm, e.g. 1.2.
 */
@Serializable
data class PrecipitationDto(
    @SerialName("1h") val oneHour: Double? = null,
    @SerialName("3h") val threeHour: Double? = null,
)

/**
 * @property type Internal parameter; sometimes omitted, e.g. 2.
 * @property id Internal parameter; sometimes omitted, e.g. 68223.
 * @property country ISO 3166 country code, e.g. "TW".
 * @property sunriseUtcSeconds Sunrise time as a UTC epoch in seconds, e.g. 1781298213.
 * @property sunsetUtcSeconds Sunset time as a UTC epoch in seconds, e.g. 1781347440.
 */
@Serializable
data class SysDto(
    @SerialName("type") val type: Int? = null,
    @SerialName("id") val id: Long? = null,
    @SerialName("country") val country: String,
    @SerialName("sunrise") val sunriseUtcSeconds: Long,
    @SerialName("sunset") val sunsetUtcSeconds: Long,
)
