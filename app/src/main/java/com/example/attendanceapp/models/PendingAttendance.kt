package com.example.attendanceapp.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_attendance")
data class PendingAttendance(
    @PrimaryKey
    val docId: String,          // same as Firestore doc id: {uid}_{date}
    val uid: String,
    val employeeName: String,
    val date: String,
    val checkInTime: String,
    val checkOutTime: String,
    val checkInMillis: Long,
    val checkOutMillis: Long,
    val status: String,
    val selfiePath: String,
    val action: String,         // "CHECK_IN" or "CHECK_OUT"
    val synced: Boolean = false
)