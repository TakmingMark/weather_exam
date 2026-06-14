package com.weather.core.data.repository

import com.weather.core.domain.model.City
import com.weather.core.domain.util.DataError
import com.weather.core.domain.util.DataResult
import com.weather.core.network.WeatherApi
import com.weather.core.network.dto.CloudsDto
import com.weather.core.network.dto.CoordDto
import com.weather.core.network.dto.CurrentWeatherDto
import com.weather.core.network.dto.MainDto
import com.weather.core.network.dto.SysDto
import com.weather.core.network.dto.WeatherDto
import com.weather.core.network.dto.WindDto
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import retrofit2.Response

class WeatherRepositoryImplTest {

    private val api = mockk<WeatherApi>()
    private val repository = WeatherRepositoryImpl(api)

    private val taipei = City(name = "Taipei", country = "TW", latitude = 25.033, longitude = 121.5654)

    @Test
    fun mapsSuccessfulResponse() = runTest {
        coEvery { api.getCurrentWeather(any(), any(), any()) } returns dto()

        val result = repository.getCurrentWeather(taipei)

        require(result is DataResult.Success)
        assertEquals("Taipei", result.data.cityName)
        assertEquals(25.25, result.data.temperature)
    }

    @Test
    fun maps401ToUnauthorized() = runTest {
        coEvery { api.getCurrentWeather(any(), any(), any()) } throws httpException(401)

        val result = repository.getCurrentWeather(taipei)

        require(result is DataResult.Failure)
        assertEquals(DataError.Unauthorized, result.error)
    }

    @Test
    fun maps404ToNotFound() = runTest {
        coEvery { api.getCurrentWeather(any(), any(), any()) } throws httpException(404)

        val result = repository.getCurrentWeather(taipei)

        require(result is DataResult.Failure)
        assertEquals(DataError.NotFound, result.error)
    }

    @Test
    fun mapsIoExceptionToNetwork() = runTest {
        coEvery { api.getCurrentWeather(any(), any(), any()) } throws IOException()

        val result = repository.getCurrentWeather(taipei)

        require(result is DataResult.Failure)
        assertEquals(DataError.Network, result.error)
    }

    private fun httpException(code: Int): HttpException =
        HttpException(Response.error<Any>(code, "{}".toResponseBody("application/json".toMediaType())))

    private fun dto() = CurrentWeatherDto(
        coord = CoordDto(longitude = 121.5654, latitude = 25.033),
        weather = listOf(WeatherDto(id = 804, main = "Clouds", description = "overcast clouds", icon = "04n")),
        main = MainDto(temp = 25.25, feelsLike = 25.16, tempMin = 24.08, tempMax = 25.52, pressure = 1006, humidity = 51),
        wind = WindDto(speed = 0.45),
        clouds = CloudsDto(all = 100),
        timestampUtcSeconds = 1781353652,
        sys = SysDto(country = "TW", sunriseUtcSeconds = 1781298213, sunsetUtcSeconds = 1781347440),
        timezoneOffsetSeconds = 28800,
        cityId = 1675720,
        cityName = "Taipei",
    )
}
