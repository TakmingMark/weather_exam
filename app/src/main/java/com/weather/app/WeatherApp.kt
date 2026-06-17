package com.weather.app

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.weather.core.navigation.Destination
import com.weather.core.navigation.NavigationAction
import com.weather.core.navigation.Navigator
import com.weather.feature.cities.CitiesScreen
import com.weather.feature.forecast.ForecastScreen
import com.weather.feature.settings.SettingsScreen
import kotlinx.coroutines.launch

@Composable
fun WeatherApp(navigator: Navigator) {
    val navController = rememberNavController()

    ObserveAsEvents(navigator.navigationActions) { action ->
        when (action) {
            is NavigationAction.Navigate ->
                navController.navigate(action.destination) { action.navOptions(this) }

            NavigationAction.NavigateUp -> navController.navigateUp()
        }
    }

    NavHost(navController = navController, startDestination = navigator.startDestination) {
        composable<Destination.Home> {
            HomeScreen()
        }
        composable<Destination.Forecast> { entry ->
            ForecastDetailScreen(
                route = entry.toRoute<Destination.Forecast>(),
                onNavigateUp = { navController.navigateUp() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForecastDetailScreen(
    route: Destination.Forecast,
    onNavigateUp: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.forecast_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_up),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        ForecastScreen(
            route = route,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Composable
private fun HomeScreen() {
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
                WeatherTab.Settings -> SettingsScreen()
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
    Settings(icon = Icons.Filled.Settings, labelRes = R.string.tab_settings),
}
