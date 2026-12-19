package com.beforeafterreport.core.camera.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object CameraPermissions {
    val CAMERA = Manifest.permission.CAMERA
    val LOCATION = Manifest.permission.ACCESS_FINE_LOCATION

    fun hasCamera(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, CAMERA) == PackageManager.PERMISSION_GRANTED

    fun hasLocation(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED

    fun hasCameraHardware(context: Context): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
}
