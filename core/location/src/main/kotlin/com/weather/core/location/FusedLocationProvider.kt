package com.weather.core.location

import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.weather.core.domain.location.LocationProvider
import com.weather.core.domain.model.Coordinates
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

internal class FusedLocationProvider @Inject constructor(
    private val client: FusedLocationProviderClient,
) : LocationProvider {

    override suspend fun getCurrentCoordinates(): Coordinates? =
        try {
            val cancellationSource = CancellationTokenSource()
            val location = suspendCancellableCoroutine { continuation ->
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellationSource.token)
                    .addOnSuccessListener { continuation.resume(it) }
                    .addOnFailureListener { continuation.resumeWithException(it) }
                continuation.invokeOnCancellation { cancellationSource.cancel() }
            }
            location?.let { Coordinates(latitude = it.latitude, longitude = it.longitude) }
        } catch (e: SecurityException) {
            null
        } catch (e: Exception) {
            null
        }
}
