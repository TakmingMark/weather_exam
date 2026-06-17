package com.weather.core.navigation

import kotlinx.serialization.Serializable

sealed interface Destination {
    @Serializable
    data object Home : Destination

    @Serializable
    data class Forecast(
        val latitude: Double,
        val longitude: Double,
    ) : Destination
}
