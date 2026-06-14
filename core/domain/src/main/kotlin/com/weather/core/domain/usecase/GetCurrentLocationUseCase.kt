package com.weather.core.domain.usecase

import com.weather.core.domain.location.LocationProvider
import com.weather.core.domain.model.Coordinates
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val locationProvider: LocationProvider,
) {
    suspend operator fun invoke(): Coordinates? = locationProvider.getCurrentCoordinates()
}
