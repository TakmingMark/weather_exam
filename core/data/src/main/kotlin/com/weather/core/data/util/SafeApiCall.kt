package com.weather.core.data.util

import com.weather.core.domain.util.DataError
import com.weather.core.domain.util.DataResult
import java.io.IOException
import retrofit2.HttpException

/**
 * Runs a suspending API call and folds its outcome into a [DataResult], translating transport
 * exceptions into a typed [DataError] once and for all.
 *
 * This is the single place the "try/catch + classify HTTP status" boilerplate lives: every
 * repository method is then a one-liner — `safeApiCall { api.something().toDomain() }` — instead of
 * repeating the same error handling per endpoint. Mapping DTO → domain happens inside [apiCall], so
 * a malformed payload surfaces as [DataError.Unknown] too.
 */
internal suspend fun <T> safeApiCall(apiCall: suspend () -> T): DataResult<T> =
    try {
        DataResult.Success(apiCall())
    } catch (e: HttpException) {
        DataResult.Failure(
            when (e.code()) {
                401, 403 -> DataError.Unauthorized
                404 -> DataError.NotFound
                else -> DataError.Http(e.code())
            },
        )
    } catch (e: IOException) {
        DataResult.Failure(DataError.Network)
    } catch (e: Exception) {
        DataResult.Failure(DataError.Unknown(e))
    }
