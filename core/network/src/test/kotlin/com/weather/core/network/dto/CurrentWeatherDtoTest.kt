package com.weather.core.network.dto

import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class CurrentWeatherDtoTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    @DisplayName("官方文件的完整回應可正確反序列化，未宣告欄位被略過")
    fun parsesFullApiResponse() {
        val body = """
            {
              "coord": {"lon": 121.5654, "lat": 25.033},
              "weather": [
                {"id": 803, "main": "Clouds", "description": "broken clouds", "icon": "04d"}
              ],
              "base": "stations",
              "main": {
                "temp": 28.5, "feels_like": 31.2, "temp_min": 27.0, "temp_max": 30.1,
                "pressure": 1008, "humidity": 78, "sea_level": 1008, "grnd_level": 1007
              },
              "visibility": 10000,
              "wind": {"speed": 3.2, "deg": 90, "gust": 5.1},
              "clouds": {"all": 75},
              "dt": 1749693600,
              "sys": {"type": 1, "id": 7949, "country": "TW", "sunrise": 1749675000, "sunset": 1749723600},
              "timezone": 28800,
              "id": 1668341,
              "name": "Taipei",
              "cod": 200
            }
        """.trimIndent()

        val dto = json.decodeFromString<CurrentWeatherDto>(body)

        assertEquals("Taipei", dto.cityName)
        assertEquals("Clouds", dto.weather.single().main)
        assertEquals("broken clouds", dto.weather.single().description)
        assertEquals("04d", dto.weather.single().icon)
        assertEquals(28.5, dto.main.temp)
        assertEquals(31.2, dto.main.feelsLike)
        assertEquals(78, dto.main.humidity)
        assertEquals(3.2, dto.wind.speed)
        assertEquals(1749693600L, dto.timestampUtcSeconds)
        assertEquals(28800, dto.timezoneOffsetSeconds)
    }
}
