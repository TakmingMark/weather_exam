package com.weather.core.domain.model

/**
 * A geographic point. The unit weather/forecast lookups are keyed on — both a device GPS fix and a
 * selected [City] reduce to this.
 *
 * @property latitude Latitude in decimal degrees, e.g. 25.0330.
 * @property longitude Longitude in decimal degrees, e.g. 121.5654.
 */
data class Coordinates(
    val latitude: Double,
    val longitude: Double,
)
