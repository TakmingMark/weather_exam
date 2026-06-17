package com.weather.core.network

import com.weather.core.domain.repository.UserPreferencesRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ApiKeyInterceptorTest {

    private val userPreferencesRepository = mockk<UserPreferencesRepository>()

    @Test
    fun usesUserKeyWhenPresent() {
        every { userPreferencesRepository.apiKey } returns flowOf("user-key")

        val sent = intercept()

        assertEquals("user-key", sent.url.queryParameter("appid"))
    }

    @Test
    fun fallsBackToLocalKeyWhenBlank() {
        every { userPreferencesRepository.apiKey } returns flowOf("   ")

        val sent = intercept()

        assertEquals(BuildConfig.OWM_API_KEY, sent.url.queryParameter("appid"))
    }

    private fun intercept(): Request {
        val interceptor = ApiKeyInterceptor(userPreferencesRepository)
        val request = Request.Builder()
            .url("https://api.openweathermap.org/data/2.5/weather?q=Taipei")
            .build()
        val proceeded = slot<Request>()
        val chain = mockk<Interceptor.Chain> {
            every { request() } returns request
            every { proceed(capture(proceeded)) } returns mockk<Response>(relaxed = true)
        }

        interceptor.intercept(chain)

        return proceeded.captured
    }
}
