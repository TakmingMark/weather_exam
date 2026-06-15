package com.weather.feature.cities

import androidx.lifecycle.ViewModel
import com.weather.core.domain.model.CityGroup
import com.weather.core.domain.usecase.GetCityCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CitiesViewModel @Inject constructor(
    getCityCatalog: GetCityCatalogUseCase,
) : ViewModel() {

    val groups: List<CityGroup> = getCityCatalog()
}
