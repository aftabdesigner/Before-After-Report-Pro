package com.beforeafterreport.core.camera.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import com.beforeafterreport.core.camera.permission.CameraPermissions
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    @SuppressLint("MissingPermission")
    fun lastKnown(): Pair<Double, Double>? {
        if (!CameraPermissions.hasLocation(context)) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        for (provider in providers) {
            try {
                val location = manager.getLastKnownLocation(provider) ?: continue
                return location.latitude to location.longitude
            } catch (_: Exception) {
                // Missing provider or permission race; try the next source.
            }
        }
        return null
    }
}
