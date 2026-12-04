package com.example.alertavecinal.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.alertavecinal.domain.model.GeoLocation
import com.example.alertavecinal.domain.repository.LocationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

@Singleton
class AndroidLocationRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : LocationRepository {

    private val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    override suspend fun currentLocation(): Result<GeoLocation> {
        if (!hasPermission()) {
            return Result.failure(SecurityException("Falta el permiso de ubicación"))
        }
        return runCatching {
            // Primero la última posición conocida (respuesta inmediata); si no hay, pedimos una nueva
            lastKnownLocation()?.toGeo()
                ?: requestFreshLocation()?.toGeo()
                ?: error("No se pudo obtener tu ubicación. Activa el GPS e inténtalo al aire libre.")
        }
    }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun enabledProviders(): List<String> =
        listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { manager.isProviderEnabled(it) }

    @SuppressLint("MissingPermission")
    private fun lastKnownLocation(): Location? =
        enabledProviders()
            .mapNotNull { manager.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
            ?.takeIf { System.currentTimeMillis() - it.time < MAX_AGE_MS }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocation(): Location? {
        val provider = enabledProviders().firstOrNull() ?: return null
        return withTimeoutOrNull(TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        manager.removeUpdates(this)
                        if (continuation.isActive) continuation.resume(location)
                    }

                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                }
                manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                continuation.invokeOnCancellation { manager.removeUpdates(listener) }
            }
        }
    }

    private fun Location.toGeo(): GeoLocation = GeoLocation(latitude, longitude)

    private companion object {
        const val MAX_AGE_MS = 10 * 60 * 1000L
        const val TIMEOUT_MS = 15_000L
    }
}
