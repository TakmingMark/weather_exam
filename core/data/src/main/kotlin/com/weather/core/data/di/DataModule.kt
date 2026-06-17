package com.weather.core.data.di

import com.weather.core.data.repository.CityRepositoryImpl
import com.weather.core.data.repository.UserPreferencesRepositoryImpl
import com.weather.core.data.repository.WeatherRepositoryImpl
import com.weather.core.domain.repository.CityRepository
import com.weather.core.domain.repository.UserPreferencesRepository
import com.weather.core.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindCityRepository(impl: CityRepositoryImpl): CityRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl,
    ): UserPreferencesRepository
}
