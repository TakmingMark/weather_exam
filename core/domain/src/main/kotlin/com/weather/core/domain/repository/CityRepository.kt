package com.weather.core.domain.repository

import com.weather.core.domain.model.CityGroup

interface CityRepository {

    fun getCatalog(): List<CityGroup>

}
