package com.weather.feature.cities

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weather.core.designsystem.theme.AppTheme
import com.weather.core.domain.model.City
import com.weather.core.domain.model.CityGroup
import com.weather.core.domain.model.Region

@Composable
fun CitiesScreen(
    modifier: Modifier = Modifier,
    viewModel: CitiesViewModel = hiltViewModel(),
) {
    CitiesContent(
        groups = viewModel.groups,
        onCityClick = viewModel::onCityClick,
        modifier = modifier,
    )
}

@Composable
internal fun CitiesContent(
    groups: List<CityGroup>,
    onCityClick: (City) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
    ) {
        groups.forEach { group ->
            item(key = group.region) {
                Text(
                    text = group.region.label(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            items(
                items = group.cities,
                key = { city -> "${city.latitude},${city.longitude}" },
            ) { city ->
                CityRow(city = city, onClick = { onCityClick(city) })
            }
        }
    }
}

@Composable
private fun CityRow(city: City, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = city.name,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = city.country,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun Region.label(): String = stringResource(
    when (this) {
        Region.ASIA -> R.string.region_asia
        Region.EUROPE -> R.string.region_europe
        Region.AMERICAS -> R.string.region_americas
    },
)

@Preview
@Composable
private fun CitiesPreview() {
    AppTheme {
        CitiesContent(
            groups = listOf(
                CityGroup(
                    region = Region.ASIA,
                    cities = listOf(
                        City(name = "Taipei", country = "TW", latitude = 25.03, longitude = 121.56),
                        City(name = "Tokyo", country = "JP", latitude = 35.68, longitude = 139.65),
                    ),
                ),
            ),
            onCityClick = {},
        )
    }
}
