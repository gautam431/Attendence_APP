package com.example.attendanceapp.models

import android.R

/**
 * A single day's attendance record, stored in Firestore under
 * "attendance/{uid}_{yyyy-MM-dd}" so that there can only ever be
 * one check-in per employee per day.
 */
data class Attendance(
    var uid: String = "",
    var employeeName: String = "",
    var date: String = "",          // yyyy-MM-dd
    var checkInTime: String = "",   // HH:mm:ss
    var checkOutTime: String = "",  // HH:mm:ss, empty until checked out
    var checkInMillis: Long = 0L,
    var checkOutMillis: Long = 0L,
    var status: String = "Present",  // Present / Absent
    var selfiePath: String =""//local file path of the check-in selfie
) {
    fun workingHours(): String {
        if (checkInMillis == 0L || checkOutMillis == 0L || checkOutMillis <= checkInMillis) return "--"
        val totalMinutes = (checkOutMillis - checkInMillis) / 60000
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return "${h}h ${m}m"
    }
}
