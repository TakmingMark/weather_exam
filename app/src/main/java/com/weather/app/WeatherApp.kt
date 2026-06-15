package com.weather.app

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.weather.feature.cities.CitiesScreen
import com.weather.feature.forecast.ForecastScreen
import kotlinx.coroutines.launch

@Composable
fun WeatherApp() {
    val pagerState = rememberPagerState(pageCount = { WeatherTab.entries.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            WeatherBottomBar(
                selectedTab = pagerState.currentPage,
                onTabSelected = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
            )
        },
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.padding(innerPadding),
        ) { page ->
            when (WeatherTab.entries[page]) {
                WeatherTab.Current -> ForecastScreen()
                WeatherTab.Cities -> CitiesScreen()
            }
        }
    }
}

@Composable
private fun WeatherBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
) {
    NavigationBar {
        WeatherTab.entries.forEachIndexed { index, tab ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                label = { Text(text = stringResource(tab.labelRes)) },
            )
        }
    }
}

private enum class WeatherTab(
    val icon: ImageVector,
    @StringRes val labelRes: Int,
) {
    Current(icon = Icons.Filled.LocationOn, labelRes = R.string.tab_current),
    Cities(icon = Icons.AutoMirrored.Filled.List, labelRes = R.string.tab_cities),
}
