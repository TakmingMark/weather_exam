package com.weather.core.navigation.di

import com.weather.core.navigation.DefaultNavigator
import com.weather.core.navigation.Navigator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NavigationModule {

    @Binds
    @Singleton
    abstract fun bindNavigator(impl: DefaultNavigator): Navigator
}
