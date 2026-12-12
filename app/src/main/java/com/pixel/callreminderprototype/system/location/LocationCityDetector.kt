package com.pixel.callreminderprototype.system.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

class LocationCityDetector(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun detectCityOrDistrict(): Result<String> = withContext(Dispatchers.IO) {
        if (!hasLocationPermission()) {
            return@withContext Result.failure(IllegalStateException("Location permission not granted."))
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext Result.failure(IllegalStateException("Location service unavailable."))

        val location = findBestLastKnownLocation(lm)
            ?: return@withContext Result.failure(
                IllegalStateException("No recent device location found. Enter your city manually.")
            )

        if (!Geocoder.isPresent()) {
            return@withContext Result.failure(IllegalStateException("Geocoder unavailable on this device."))
        }

        val geocoder = Geocoder(context, Locale.getDefault())
        val address = reverseGeocode(geocoder, location.latitude, location.longitude)
        val resolved = address?.locality?.takeIf { it.isNotBlank() }
            ?: address?.subAdminArea?.takeIf { it.isNotBlank() }
            ?: address?.adminArea?.takeIf { it.isNotBlank() }

        if (resolved.isNullOrBlank()) {
            Result.failure(IllegalStateException("Could not determine city from location."))
        } else {
            Result.success(resolved)
        }
    }

    @SuppressLint("MissingPermission")
    private fun findBestLastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER,
        )
        return providers.mapNotNull { provider ->
            runCatching {
                if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
            }.getOrNull()
        }.maxByOrNull { it.time }
    }

    private suspend fun reverseGeocode(
        geocoder: Geocoder,
        lat: Double,
        lon: Double,
    ): Address? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        if (cont.isActive) cont.resume(addresses.firstOrNull())
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            }.getOrNull()
        }
    }
}
