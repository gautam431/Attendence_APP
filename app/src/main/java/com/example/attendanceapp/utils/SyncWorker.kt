package com.example.attendanceapp.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.attendanceapp.models.Attendance
import kotlinx.coroutines.tasks.await

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!NetworkHelper.isOnline(applicationContext)) {
            return Result.retry()
        }

        val dao = AppDatabase.getInstance(applicationContext).attendanceDao()
        val unsynced = dao.getUnsynced()

        for (record in unsynced) {
            try {
                val attendance = Attendance(
                    uid = record.uid,
                    employeeName = record.employeeName,
                    date = record.date,
                    checkInTime = record.checkInTime,
                    checkOutTime = record.checkOutTime,
                    checkInMillis = record.checkInMillis,
                    checkOutMillis = record.checkOutMillis,
                    status = record.status,
                    selfiePath = record.selfiePath
                )

                if (record.action == "CHECK_IN") {
                    FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE)
                        .document(record.docId).set(attendance).await()
                } else {
                    FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE)
                        .document(record.docId)
                        .update(
                            mapOf(
                                "checkOutTime" to record.checkOutTime,
                                "checkOutMillis" to record.checkOutMillis
                            )
                        ).await()
                }

                dao.markSynced(record.docId)
            } catch (e: Exception) {
                return Result.retry()
            }
        }

        return Result.success()
    }
}