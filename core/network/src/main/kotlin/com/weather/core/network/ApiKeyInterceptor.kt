package com.weather.core.network

import com.weather.core.domain.repository.UserPreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class ApiKeyInterceptor @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // Interceptors run on OkHttp's background threads, so briefly blocking to read the
        // persisted key is safe; DataStore serves it from its in-memory cache after first read.
        // Read per request so a Save/Reset in settings takes effect on the next call.
        val userKey = runBlocking { userPreferencesRepository.apiKey.first() }
        val appId = userKey.ifBlank { BuildConfig.OWM_API_KEY }

        val original = chain.request()
        val url = original.url.newBuilder()
            .addQueryParameter("appid", appId)
            .build()
        return chain.proceed(original.newBuilder().url(url).build())
    }
}
