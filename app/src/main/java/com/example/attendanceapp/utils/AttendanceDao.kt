package com.example.attendanceapp.utils

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.attendanceapp.models.PendingAttendance

@Dao
interface AttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: PendingAttendance)

    @Update
    suspend fun update(record: PendingAttendance)

    @Query("SELECT * FROM pending_attendance WHERE synced = 0")
    suspend fun getUnsynced(): List<PendingAttendance>

    @Query("SELECT * FROM pending_attendance WHERE docId = :docId LIMIT 1")
    suspend fun getByDocId(docId: String): PendingAttendance?

    @Query("UPDATE pending_attendance SET synced = 1 WHERE docId = :docId")
    suspend fun markSynced(docId: String)
}