package com.weather.core.domain.model

/**
 * @property name City name, e.g. "Taipei".
 * @property country ISO 3166 country code, e.g. "TW".
 * @property state Optional state/region, present mainly for US results, e.g. "California"; null otherwise.
 * @property latitude Latitude in decimal degrees, e.g. 25.0330.
 * @property longitude Longitude in decimal degrees, e.g. 121.5654.
 */
data class City(
    val name: String,
    val country: String,
    val state: String? = null,
    val latitude: Double,
    val longitude: Double,
)
