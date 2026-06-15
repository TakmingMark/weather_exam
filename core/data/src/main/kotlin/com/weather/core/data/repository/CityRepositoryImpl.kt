package com.weather.core.data.repository

import com.weather.core.domain.model.City
import com.weather.core.domain.model.CityGroup
import com.weather.core.domain.model.Region
import com.weather.core.domain.repository.CityRepository
import javax.inject.Inject

internal class CityRepositoryImpl @Inject constructor() : CityRepository {

    override fun getCatalog(): List<CityGroup> = CATALOG

    private companion object {
        val CATALOG = listOf(
            CityGroup(
                region = Region.ASIA,
                cities = listOf(
                    City(name = "Taipei", country = "TW", latitude = 25.0330, longitude = 121.5654),
                    City(name = "Tokyo", country = "JP", latitude = 35.6762, longitude = 139.6503),
                    City(name = "Seoul", country = "KR", latitude = 37.5665, longitude = 126.9780),
                    City(name = "Singapore", country = "SG", latitude = 1.3521, longitude = 103.8198),
                ),
            ),
            CityGroup(
                region = Region.EUROPE,
                cities = listOf(
                    City(name = "London", country = "GB", latitude = 51.5074, longitude = -0.1278),
                    City(name = "Paris", country = "FR", latitude = 48.8566, longitude = 2.3522),
                    City(name = "Berlin", country = "DE", latitude = 52.5200, longitude = 13.4050),
                ),
            ),
            CityGroup(
                region = Region.AMERICAS,
                cities = listOf(
                    City(name = "New York", country = "US", latitude = 40.7128, longitude = -74.0060),
                    City(name = "San Francisco", country = "US", latitude = 37.7749, longitude = -122.4194),
                    City(name = "São Paulo", country = "BR", latitude = -23.5505, longitude = -46.6333),
                ),
            ),
        )
    }
}
