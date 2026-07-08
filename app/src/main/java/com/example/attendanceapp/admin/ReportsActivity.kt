package com.example.attendanceapp.admin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.attendanceapp.R
import com.example.attendanceapp.employee.AttendanceAdapter
import com.example.attendanceapp.models.Attendance
import com.example.attendanceapp.utils.FirebaseUtil
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.tabs.TabLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import com.example.attendanceapp.utils.ExportHelper

/**
 * Module 6: Reports (Admin).
 * Daily / Weekly / Monthly tabs filter attendance records across all employees,
 * and a running total of working hours for the selected range is shown at the top.
 */
class ReportsActivity : AppCompatActivity() {

    private lateinit var adapter: AttendanceAdapter
    private lateinit var tvTotalHours: TextView
    private lateinit var tvEmpty: TextView
    private var currentRecords: List<Attendance> = emptyList()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        tvTotalHours = findViewById(R.id.tvTotalHours)
        tvEmpty = findViewById(R.id.tvEmpty)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        adapter = AttendanceAdapter(showEmployeeName = true)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnExportPdf).setOnClickListener {
            if (currentRecords.isEmpty())return@setOnClickListener
            val uri= ExportHelper.exportToPdf(this, currentRecords)
            shareFile(uri,"application/pdf")
        }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnExportExcel).setOnClickListener {
            if (currentRecords.isEmpty())return@setOnClickListener
            val uri= ExportHelper.exportToCsv(this, currentRecords)
            shareFile(uri,"text/csv")
        }

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                when (tab.position) {
                    0 -> loadReport(startOfToday(), Date())
                    1 -> loadReport(daysAgo(7), Date())
                    2 -> loadReport(daysAgo(30), Date())
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        // Default to Daily on open.
        loadReport(startOfToday(), Date())
    }
    private fun shareFile(uri:android.net.Uri,mimeType: String){
        val intent = Intent(Intent.ACTION_SEND).apply {
            type=mimeType
            putExtra(Intent.EXTRA_STREAM,uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent,"Share attendance"))
    }

    private fun startOfToday(): Date {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        return cal.time
    }

    private fun daysAgo(days: Int): Date {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return cal.time
    }

    private fun loadReport(from: Date, to: Date) {
        val fromStr = dateFormat.format(from)
        val toStr = dateFormat.format(to)

        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE)
            .whereGreaterThanOrEqualTo("date", fromStr)
            .whereLessThanOrEqualTo("date", toStr)
            .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                val records = snapshot.toObjects(Attendance::class.java)
                currentRecords = records
                adapter.submitList(records)
                tvEmpty.visibility = if (records.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                tvTotalHours.text = "Total Working Hours: ${totalHours(records)}"
            }
    }

    private fun totalHours(records: List<Attendance>): String {
        var totalMinutes = 0L
        for (r in records) {
            if (r.checkInMillis > 0 && r.checkOutMillis > r.checkInMillis) {
                totalMinutes += (r.checkOutMillis - r.checkInMillis) / 60000
            }
        }
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return "${h}h ${m}m"
    }
}
