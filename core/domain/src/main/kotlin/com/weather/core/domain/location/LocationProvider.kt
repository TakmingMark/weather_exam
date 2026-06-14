package com.weather.core.domain.location

import com.weather.core.domain.model.Coordinates

interface LocationProvider {

    suspend fun getCurrentCoordinates(): Coordinates?
}
