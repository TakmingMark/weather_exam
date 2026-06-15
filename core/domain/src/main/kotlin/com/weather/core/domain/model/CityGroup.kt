package com.weather.core.domain.model

data class CityGroup(
    val region: Region,
    val cities: List<City>,
)
