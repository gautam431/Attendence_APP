package com.example.attendanceapp.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

object LocationHelper {

    // TODO: replace with your actual office coordinates.
    const val OFFICE_LAT =28.059683
    const val OFFICE_LNG = 76.105666
    const val ALLOWED_RADIUS_METERS = 200.0

    fun hasLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun getCurrentLocation(context: Context, onResult: (Location?) -> Unit) {
        if (!hasLocationPermission(context)) {
            onResult(null)
            return
        }
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location -> onResult(location) }
            .addOnFailureListener { onResult(null) }
    }

    fun isWithinOfficeRadius(location: Location): Boolean {
        val officeLocation = Location("office").apply {
            latitude = OFFICE_LAT
            longitude = OFFICE_LNG
        }
        return location.distanceTo(officeLocation) <= ALLOWED_RADIUS_METERS
    }
}