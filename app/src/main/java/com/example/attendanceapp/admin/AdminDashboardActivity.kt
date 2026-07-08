package com.example.attendanceapp.admin

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import com.example.attendanceapp.LoginActivity
import com.example.attendanceapp.R
import com.example.attendanceapp.employee.ProfileActivity
import com.example.attendanceapp.utils.FirebaseUtil
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.view.WindowCompat
import com.example.attendanceapp.utils.BarChartView
import java.util.Calendar


/**
 * Module 2 (Admin Dashboard): Total Employees, Today's Present, Today's Absent,
 * plus navigation into Employee Management and Reports.
 */
class AdminDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true // already on the dashboard
                R.id.nav_work_update -> {
                    startActivity(Intent(this, com.example.attendanceapp.employee.WorkUpdateActivity::class.java))
                    true
                }
                R.id.nav_join_meeting -> {
                    startActivity(Intent(this, com.example.attendanceapp.employee.JoinMeetingActivity::class.java))
                    true
                }
                else -> false
            }
        }
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        findViewById<MaterialButton>(R.id.btnEmployeeManagement).setOnClickListener {
            startActivity(Intent(this, EmployeeManagementActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnReports).setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        loadStats()
        loadWeeklyChart()
    }

    override fun onResume() {
        super.onResume()
        loadStats()
        loadWeeklyChart()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_dashboard, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            FirebaseUtil.auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadStats() {
        val tvTotal = findViewById<TextView>(R.id.tvTotalEmployees)
        val tvPresent = findViewById<TextView>(R.id.tvPresentToday)
        val tvAbsent = findViewById<TextView>(R.id.tvAbsentToday)
        val tvRate = findViewById<TextView>(R.id.tvAttendanceRate)

        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).get()
            .addOnSuccessListener { snapshot ->
                val total = snapshot.size()
                tvTotal.text = total.toString()

                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE)
                    .whereEqualTo("date", today)
                    .get()
                    .addOnSuccessListener { attendanceSnapshot ->
                        val present = attendanceSnapshot.size()
                        tvPresent.text = present.toString()
                        tvAbsent.text = (total - present).coerceAtLeast(0).toString()
                        val rate = if (total > 0) (present * 100 / total) else 0
                        tvRate.text = "$rate%"
                    }
            }
    }
    private fun loadWeeklyChart() {
        val barChart = findViewById<BarChartView>(R.id.barChart)
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val labelFormat = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())

        val calendar = Calendar.getInstance()
        val dates = mutableListOf<String>()
        val labels = mutableListOf<String>()

        // Build the last 7 days, oldest first.
        for (i in 6 downTo 0) {
            val cal = calendar.clone() as Calendar
            cal.add(Calendar.DAY_OF_YEAR, -i)
            dates.add(dateFormat.format(cal.time))
            labels.add(labelFormat.format(cal.time))
        }

        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE)
            .whereGreaterThanOrEqualTo("date", dates.first())
            .whereLessThanOrEqualTo("date", dates.last())
            .get()
            .addOnSuccessListener { snapshot ->
                val countByDate = dates.associateWith { d -> 0 }.toMutableMap()
                for (doc in snapshot.documents) {
                    val date = doc.getString("date") ?: continue
                    if (countByDate.containsKey(date)) {
                        countByDate[date] = (countByDate[date] ?: 0) + 1
                    }
                }
                val values = dates.map { countByDate[it] ?: 0 }
                barChart.setData(labels, values)
            }
    }

}
