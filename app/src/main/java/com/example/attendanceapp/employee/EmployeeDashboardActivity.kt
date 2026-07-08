package com.example.attendanceapp.employee

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.attendanceapp.LoginActivity
import com.example.attendanceapp.R
import com.example.attendanceapp.models.Attendance
import com.example.attendanceapp.utils.FirebaseUtil
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.attendanceapp.utils.ImageHelper
import android.net.Uri
import com.example.attendanceapp.models.PendingAttendance
import com.example.attendanceapp.utils.AppDatabase
import com.example.attendanceapp.utils.NetworkHelper
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Module 2 (Employee Dashboard) + Module 3 (Attendance):
 * - Shows today's attendance status
 * - Check In / Check Out buttons
 * - Date & time are saved automatically (server-side via System.currentTimeMillis at write time)
 * - Only one check-in per day is allowed: the document id is "{uid}_{yyyy-MM-dd}", so a
 *   second check-in attempt on the same day is blocked in code before writing.
 */
class EmployeeDashboardActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvCheckInTime: TextView
    private lateinit var tvCheckOutTime: TextView
    private lateinit var btnCheckIn: MaterialButton
    private lateinit var btnCheckOut: MaterialButton

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    private lateinit var todayDocId: String
    private var todayAttendance: Attendance? = null
    private var pendingSelfieFile:java.io.File? = null
    private lateinit var takePictureLauncher: ActivityResultLauncher<android.net.Uri>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee_dashboard)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        takePictureLauncher=registerForActivityResult(ActivityResultContracts.TakePicture()){ success ->
            if (success){
                proceedWithCheckIn()
            }else{
                tvStatus.text ="Status:Selfie cancelled,check-in not saved"
                btnCheckIn.isEnabled=true
            }

        }

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        tvStatus = findViewById(R.id.tvStatus)
        tvCheckInTime = findViewById(R.id.tvCheckInTime)
        tvCheckOutTime = findViewById(R.id.tvCheckOutTime)
        btnCheckIn = findViewById(R.id.btnCheckIn)
        btnCheckOut = findViewById(R.id.btnCheckOut)

        findViewById<MaterialButton>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, AttendanceHistoryActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        val bottomNav=findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId=R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId){
                R.id.nav_home->true
                R.id.nav_work_update->{
                    startActivity(Intent(this, WorkUpdateActivity::class.java))
                    true
                }
                R.id.nav_join_meeting->{
                    startActivity(Intent(this,JoinMeetingActivity::class.java))
                    true
                }
                else -> false
            }
        }

        btnCheckIn.setOnClickListener { checkIn() }
        btnCheckOut.setOnClickListener { checkOut() }

        val uid = FirebaseUtil.currentUid()
        val today = dateFormat.format(Date())
        todayDocId = "${uid}_$today"

        loadTodayStatus()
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

    private fun loadTodayStatus() {
        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE).document(todayDocId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    todayAttendance = doc.toObject(Attendance::class.java)
                    render()
                } else {
                    tvStatus.text = "Status: Not checked in"
                    btnCheckIn.isEnabled = true
                    btnCheckOut.isEnabled = false
                }
            }
    }

    private fun render() {
        val a = todayAttendance ?: return
        tvCheckInTime.text = "Check-in: ${a.checkInTime.ifEmpty { "--" }}"
        tvCheckOutTime.text = "Check-out: ${a.checkOutTime.ifEmpty { "--" }}"
        when {
            a.checkOutTime.isNotEmpty() -> {
                tvStatus.text = "Status: Checked out for today"
                btnCheckIn.isEnabled = false
                btnCheckOut.isEnabled = false
            }
            a.checkInTime.isNotEmpty() -> {
                tvStatus.text = "Status: Checked in — have a good day!"
                btnCheckIn.isEnabled = false
                btnCheckOut.isEnabled = true
            }
        }
    }

    private fun checkIn() {
        if (todayAttendance?.checkInTime?.isNotEmpty() == true) return

        if (androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.CAMERA
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            androidx.core.app.ActivityCompat.requestPermissions(
                this, arrayOf(android.Manifest.permission.CAMERA), 102
            )
            return
        }

        val (file, uri) = ImageHelper.createSelfieFile(this)
        pendingSelfieFile = file
        btnCheckIn.isEnabled = false
        tvStatus.text = "Status: Take a selfie to check in"
        takePictureLauncher.launch(uri)
    }

    private fun proceedWithCheckIn() {
        if (!com.example.attendanceapp.utils.LocationHelper.hasLocationPermission(this)) {
            tvStatus.text = "Status: Location permission required to check in"
            btnCheckIn.isEnabled = true
            return
        }

        tvStatus.text = "Status: Checking your location..."

        com.example.attendanceapp.utils.LocationHelper.getCurrentLocation(this) { location ->
            if (location == null) {
                tvStatus.text = "Status: Couldn't get location. Try again."
                btnCheckIn.isEnabled = true
                return@getCurrentLocation
            }

            if (!com.example.attendanceapp.utils.LocationHelper.isWithinOfficeRadius(location)) {
                tvStatus.text = "Status: You're too far from the office to check in"
                btnCheckIn.isEnabled = true
                return@getCurrentLocation
            }

            val uid = FirebaseUtil.currentUid() ?: return@getCurrentLocation
            val now = Date()
            val attendance = Attendance(
                uid = uid,
                employeeName = FirebaseUtil.auth.currentUser?.displayName ?: "",
                date = dateFormat.format(now),
                checkInTime = timeFormat.format(now),
                checkInMillis = now.time,
                status = "Present",
                selfiePath = pendingSelfieFile?.absolutePath ?: ""
            )

            lifecycleScope.launch {
                val dao = AppDatabase.getInstance(applicationContext).attendanceDao()
                dao.insert(
                    PendingAttendance(
                        docId = todayDocId,
                        uid = attendance.uid,
                        employeeName = attendance.employeeName,
                        date = attendance.date,
                        checkInTime = attendance.checkInTime,
                        checkOutTime = "",
                        checkInMillis = attendance.checkInMillis,
                        checkOutMillis = 0L,
                        status = attendance.status,
                        selfiePath = attendance.selfiePath,
                        action = "CHECK_IN",
                        synced = false
                    )
                )

                if (NetworkHelper.isOnline(applicationContext)) {
                    FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE).document(todayDocId)
                        .set(attendance)
                        .addOnSuccessListener {
                            lifecycleScope.launch {dao.markSynced(todayDocId)  }
                        }
                    tvStatus.text = "Status: Checked in and synced"
                } else {
                    tvStatus.text = "Status: Checked in offline — will sync when online"
                }

                todayAttendance = attendance
                render()
            }
        }
    }
    private fun checkOut() {
        val a = todayAttendance ?: return
        if (a.checkOutTime.isNotEmpty()) return

        val now = Date()
        val checkOutTimeStr = timeFormat.format(now)
        btnCheckOut.isEnabled = false

        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(applicationContext).attendanceDao()
            val existing = dao.getByDocId(todayDocId)

            dao.insert(
                PendingAttendance(
                    docId = todayDocId,
                    uid = a.uid,
                    employeeName = a.employeeName,
                    date = a.date,
                    checkInTime = a.checkInTime,
                    checkOutTime = checkOutTimeStr,
                    checkInMillis = a.checkInMillis,
                    checkOutMillis = now.time,
                    status = a.status,
                    selfiePath = existing?.selfiePath ?: "",
                    action = "CHECK_OUT",
                    synced = false
                )
            )

            if (NetworkHelper.isOnline(applicationContext)) {
                FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_ATTENDANCE).document(todayDocId)
                    .update(mapOf("checkOutTime" to checkOutTimeStr, "checkOutMillis" to now.time))
                    .addOnSuccessListener {
                        lifecycleScope.launch { dao.markSynced(todayDocId) } }
            }

            todayAttendance = a.copy(checkOutTime = checkOutTimeStr, checkOutMillis = now.time)
            render()
        }
    }
}
