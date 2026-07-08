package com.example.attendanceapp.employee

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.attendanceapp.R
import com.example.attendanceapp.models.Attendance
import com.example.attendanceapp.utils.FirebaseUtil
import com.google.android.material.appbar.MaterialToolbar
import android.content.Intent
import com.example.attendanceapp.utils.ExportHelper

/**
 * Module 4: Attendance History.
 * Shows the logged-in employee's own records: date, check-in/out time,
 * working hours, and status (Present/Absent), most recent first.
 */
class AttendanceHistoryActivity : AppCompatActivity() {

    private lateinit var adapter: AttendanceAdapter
    private var currentRecords: List<Attendance> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = "Attendance History"
        toolbar.setNavigationOnClickListener { finish() }

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        adapter = AttendanceAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnExportPdf).setOnClickListener {
            if (currentRecords.isEmpty()) return@setOnClickListener
            val uri = ExportHelper.exportToPdf(this, currentRecords)
            shareFile(uri, "application/pdf")
        }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnExportExcel).setOnClickListener {
            if (currentRecords.isEmpty()) return@setOnClickListener
            val uri = ExportHelper.exportToCsv(this, currentRecords)
            shareFile(uri, "text/csv")
        }
        val uid = FirebaseUtil.currentUid() ?: return
        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE)
            .whereEqualTo("uid", uid)
            .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                val records = snapshot.toObjects(Attendance::class.java)
                currentRecords = records
                adapter.submitList(records)
                tvEmpty.text = "No records found"
                tvEmpty.visibility = if (records.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            }
            .addOnFailureListener { e ->
                android.util.Log.e("AttendanceHistory", "Failed to load history", e)
                tvEmpty.text = "Couldn't load history: ${e.localizedMessage}"
                tvEmpty.visibility = android.view.View.VISIBLE
            }
    }
    private fun shareFile(uri: android.net.Uri, mimeType: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Share attendance"))
    }
}
