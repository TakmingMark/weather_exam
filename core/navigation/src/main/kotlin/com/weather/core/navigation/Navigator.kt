package com.weather.core.navigation

import androidx.navigation.NavOptionsBuilder
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

interface Navigator {

    val startDestination: Destination
    val navigationActions: Flow<NavigationAction>

    suspend fun navigate(destination: Destination, navOptions: NavOptionsBuilder.() -> Unit = {})

    suspend fun navigateUp()
}

@Singleton
class DefaultNavigator @Inject constructor() : Navigator {

    override val startDestination: Destination = Destination.Home

    private val actions = Channel<NavigationAction>(Channel.BUFFERED)
    override val navigationActions: Flow<NavigationAction> = actions.receiveAsFlow()

    override suspend fun navigate(
        destination: Destination,
        navOptions: NavOptionsBuilder.() -> Unit,
    ) {
        actions.send(NavigationAction.Navigate(destination, navOptions))
    }

    override suspend fun navigateUp() {
        actions.send(NavigationAction.NavigateUp)
    }
}
