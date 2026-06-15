package com.weather.core.data.repository

import com.weather.core.domain.model.Region
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class CityRepositoryImplTest {

    private val repository = CityRepositoryImpl()

    @Test
    fun catalogCoversAllRegions() {
        val catalog = repository.getCatalog()

        assertEquals(
            listOf(Region.ASIA, Region.EUROPE, Region.AMERICAS),
            catalog.map { it.region },
        )
        assertTrue(catalog.all { it.cities.isNotEmpty() })
    }
}
