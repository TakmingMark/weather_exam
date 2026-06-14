package com.weather.core.domain.util

sealed interface DataError {

    /** No connectivity, timeout, or other IO failure. */
    data object Network : DataError

    /** Missing or invalid credentials, e.g. a bad API key (HTTP 401/403). */
    data object Unauthorized : DataError

    /** The requested resource does not exist (HTTP 404). */
    data object NotFound : DataError

    /** Any other non-success HTTP status, e.g. a 500, exposed via [code]. */
    data class Http(val code: Int) : DataError

    /** Anything else: JSON parsing, unexpected exceptions, etc. [cause] is kept for logging. */
    data class Unknown(val cause: Throwable? = null) : DataError
}
