package com.weather.core.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Returns a stable callback that makes sure the location permission has been requested, then runs
 * [onResolved]. If permission is already granted it runs immediately; otherwise it launches the
 * system permission dialog and runs [onResolved] on the result — granted *or* denied, since the data
 * layer reports a null location when permission is missing and the caller surfaces that itself.
 *
 * Lives here (not per-feature) so any screen needing device location reuses one permission flow, and
 * the returned lambda is [remember]ed so it stays identity-stable across recompositions.
 */
@Composable
fun rememberLocationRequest(onResolved: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val currentOnResolved by rememberUpdatedState(onResolved)
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { currentOnResolved() }

    return remember(context, launcher) {
        {
            if (context.hasLocationPermission()) {
                currentOnResolved()
            } else {
                launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ),
                )
            }
        }
    }
}

private fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
