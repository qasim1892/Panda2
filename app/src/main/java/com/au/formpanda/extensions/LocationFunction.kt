/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.extensions

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.IntentSender
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.au.formpanda.R
import com.au.formpanda.utils.Utils.hasLocationPermission
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await


@SuppressLint("MissingPermission")
fun Context.getUpdatedLocation(
    onLocationSuccess: (Location) -> Unit, onLocationFailed: (Exception) -> Unit
) {
    if (!hasLocationPermission()) {
        onLocationFailed(Exception("Location permission not granted"))
        return
    }

    val fusedClient = LocationServices.getFusedLocationProviderClient(this)

    val request = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY, 1000L
    ).setMinUpdateIntervalMillis(500L).setWaitForAccurateLocation(true).build()

    val callback = object : LocationCallback() {

        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation
            if (location != null && location.isValid()) {
                fusedClient.removeLocationUpdates(this)
                onLocationSuccess(location)
            }
        }
    }

    fusedClient.requestLocationUpdates(
        request, callback, Looper.getMainLooper()
    )

    Handler(Looper.getMainLooper()).postDelayed({
        fusedClient.removeLocationUpdates(callback)
        onLocationFailed(Exception())
    }, 30_000L)
}

fun Context.isLocationEnabled(): Boolean {
    val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    val gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    return gpsEnabled || networkEnabled
}

suspend fun Context.isLocationEnabledWithHighAccuracy(): Boolean {

    val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

    val isProviderEnabled =
        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER
        )

    if (!isProviderEnabled) return false

    val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY, 1000L
    ).build()

    val settingsRequest =
        LocationSettingsRequest.Builder().addLocationRequest(locationRequest).build()

    return try {
        val client = LocationServices.getSettingsClient(this)
        client.checkLocationSettings(settingsRequest).await()
        true
    } catch (_: Exception) {
        false
    }
}

const val REQ_HIGH_ACCURACY = 7001

fun Activity.ensureHighAccuracyLocation(
    onEnabled: () -> Unit, onUnavailable: () -> Unit
) {

    val request = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY, 1000L
    ).build()

    val settingsRequest =
        LocationSettingsRequest.Builder().addLocationRequest(request).setAlwaysShow(true).build()

    LocationServices.getSettingsClient(this).checkLocationSettings(settingsRequest)
        .addOnSuccessListener {
            onEnabled()
        }.addOnFailureListener { ex ->

            if (ex is ResolvableApiException) {
                try {

                    ex.startResolutionForResult(
                        this, REQ_HIGH_ACCURACY
                    )
                } catch (e: IntentSender.SendIntentException) {
                    onUnavailable()
                }
            } else {
                onUnavailable()
            }
        }
}

@Suppress("DEPRECATION")
fun Geocoder.getAddress(
    latitude: Double, longitude: Double, address: (Address?) -> Unit
) {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getFromLocation(latitude, longitude, 1) { address(it.firstOrNull()) }
        return
    }

    try {
        address(getFromLocation(latitude, longitude, 1)?.firstOrNull())
    } catch (_: Exception) {
        address(null)
    }
}

fun Location?.isValid(): Boolean {
    return this != null && latitude != 0.0 && longitude != 0.0
}

fun Context.formatLatLng(latitude: Double, longitude: Double): String? {
    return if (latitude != 0.0 && longitude != 0.0) {
        "${getString(R.string.lat_title)} $latitude, ${getString(R.string.long_title)} $longitude"
    } else {
        null
    }
}

fun Location.isMockLocationEnabled(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.isMock
    } else {
        @Suppress("DEPRECATION") this.isFromMockProvider
    }
}
