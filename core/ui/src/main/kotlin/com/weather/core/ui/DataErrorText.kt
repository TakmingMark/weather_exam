package com.weather.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.weather.core.domain.util.DataError

@Composable
fun DataError.toUserMessage(): String = when (this) {
    DataError.Network -> stringResource(R.string.error_network)
    DataError.Unauthorized -> stringResource(R.string.error_unauthorized)
    DataError.NotFound -> stringResource(R.string.error_not_found)
    is DataError.Http -> stringResource(R.string.error_http, code)
    is DataError.Unknown -> stringResource(R.string.error_unknown)
}
