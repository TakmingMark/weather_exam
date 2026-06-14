package com.weather.core.domain.util

sealed interface DataResult<out T> {

    /** The operation succeeded and carries its [data], e.g. a [com.weather.core.domain.model.CurrentWeather]. */
    data class Success<out T>(val data: T) : DataResult<T>

    /** The operation failed with a [DataError], e.g. [DataError.Unauthorized]. */
    data class Failure(val error: DataError) : DataResult<Nothing>
}
