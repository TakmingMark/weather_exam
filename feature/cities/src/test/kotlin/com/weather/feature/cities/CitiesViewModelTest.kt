package com.weather.feature.cities

import com.weather.core.domain.model.City
import com.weather.core.domain.model.CityGroup
import com.weather.core.domain.model.Region
import com.weather.core.domain.usecase.GetCityCatalogUseCase
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class CitiesViewModelTest {

    @Test
    fun exposesCatalog() {
        val catalog = listOf(
            CityGroup(
                region = Region.ASIA,
                cities = listOf(City(name = "Taipei", country = "TW", latitude = 25.03, longitude = 121.56)),
            ),
        )
        val getCityCatalog = mockk<GetCityCatalogUseCase> { every { this@mockk() } returns catalog }

        val viewModel = CitiesViewModel(getCityCatalog)

        assertEquals(catalog, viewModel.groups)
    }
}
