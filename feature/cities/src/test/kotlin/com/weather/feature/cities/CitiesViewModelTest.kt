package com.weather.feature.cities

import com.weather.core.domain.model.City
import com.weather.core.domain.model.CityGroup
import com.weather.core.domain.model.Region
import com.weather.core.domain.usecase.GetCityCatalogUseCase
import com.weather.core.navigation.Destination
import com.weather.core.navigation.Navigator
import com.weather.core.testing.MainDispatcherExtension
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

@OptIn(ExperimentalCoroutinesApi::class)
class CitiesViewModelTest {

    @JvmField
    @RegisterExtension
    val mainDispatcherExtension = MainDispatcherExtension()

    private val navigator = mockk<Navigator>(relaxed = true)

    @Test
    fun exposesCatalog() {
        val catalog = listOf(
            CityGroup(
                region = Region.ASIA,
                cities = listOf(City(name = "Taipei", country = "TW", latitude = 25.03, longitude = 121.56)),
            ),
        )

        val viewModel = CitiesViewModel(catalogUseCase(catalog), navigator)

        assertEquals(catalog, viewModel.groups)
    }

    @Test
    fun onCityClickNavigatesToForecast() = runTest {
        val taipei = City(name = "Taipei", country = "TW", latitude = 25.03, longitude = 121.56)
        val viewModel = CitiesViewModel(catalogUseCase(emptyList()), navigator)

        viewModel.onCityClick(taipei)

        coVerify {
            navigator.navigate(Destination.Forecast(latitude = 25.03, longitude = 121.56), any())
        }
    }

    private fun catalogUseCase(catalog: List<CityGroup>) =
        mockk<GetCityCatalogUseCase> { every { this@mockk() } returns catalog }
}
