package com.weather.feature.cities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weather.core.domain.model.City
import com.weather.core.domain.model.CityGroup
import com.weather.core.domain.usecase.GetCityCatalogUseCase
import com.weather.core.navigation.Destination
import com.weather.core.navigation.Navigator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class CitiesViewModel @Inject constructor(
    getCityCatalog: GetCityCatalogUseCase,
    private val navigator: Navigator,
) : ViewModel() {

    val groups: List<CityGroup> = getCityCatalog()

    fun onCityClick(city: City) {
        viewModelScope.launch {
            navigator.navigate(Destination.Forecast(latitude = city.latitude, longitude = city.longitude))
        }
    }
}
