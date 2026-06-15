package com.weather.core.domain.usecase

import com.weather.core.domain.model.CityGroup
import com.weather.core.domain.repository.CityRepository
import javax.inject.Inject

class GetCityCatalogUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {
    operator fun invoke(): List<CityGroup> = cityRepository.getCatalog()
}
