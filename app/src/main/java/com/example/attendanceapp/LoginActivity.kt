package com.example.attendanceapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.attendanceapp.admin.AdminDashboardActivity
import com.example.attendanceapp.employee.EmployeeDashboardActivity
import com.example.attendanceapp.models.Employee
import com.example.attendanceapp.utils.FirebaseUtil
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.WindowCompat
import androidx.core.content.ContextCompat
/**
 * Module 1: Login.
 * A single screen handles both Employee Login and Admin Login: after Firebase Auth
 * succeeds, we look up the employee's role in Firestore and route accordingly.
 * Logout is implemented in each dashboard (see EmployeeDashboardActivity / AdminDashboardActivity).
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private var selectedRoleIsAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)

        btnLogin.setOnClickListener { attemptLogin() }

        val tvRoleEmployee = findViewById<TextView>(R.id.tvRoleEmployee)
        val tvRoleAdmin = findViewById<TextView>(R.id.tvRoleAdmin)
        tvRoleEmployee.setOnClickListener {
            selectedRoleIsAdmin = false
            tvRoleEmployee.setBackgroundResource(R.drawable.bg_toggle_selected)
            tvRoleEmployee.setTextColor(ContextCompat.getColor(this, R.color.white))
            tvRoleAdmin.background = null
            tvRoleAdmin.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            btnLogin.text = "🔒  Sign In as Employee"
        }
        tvRoleAdmin.setOnClickListener {
            selectedRoleIsAdmin = true
            tvRoleAdmin.setBackgroundResource(R.drawable.bg_toggle_selected)
            tvRoleAdmin.setTextColor(ContextCompat.getColor(this, R.color.white))
            tvRoleEmployee.background = null
            tvRoleEmployee.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            btnLogin.text = "🔒  Sign In as Admin"
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this, android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                androidx.core.app.ActivityCompat.requestPermissions(
                    this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100
                )
            }
        }
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            androidx.core.app.ActivityCompat.requestPermissions(
                this, arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), 101
            )
        }
        // If already logged in, skip straight to the right dashboard.
        FirebaseUtil.currentUid()?.let { routeToDashboard(it, enforceRoleCheck = false) }
    }

    private fun attemptLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        tvError.text = ""

        if (email.isEmpty() || password.isEmpty()) {
            tvError.text = "Please enter email and password"
            return
        }

        setLoading(true)
        FirebaseUtil.auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                routeToDashboard(uid, enforceRoleCheck = true)
            }
            .addOnFailureListener { e ->
                setLoading(false)
                tvError.text = e.localizedMessage ?: "Login failed"
            }
    }

    private fun routeToDashboard(uid: String, enforceRoleCheck: Boolean) {
        setLoading(true)
        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).document(uid).get()
            .addOnSuccessListener { doc ->
                setLoading(false)
                val employee = doc.toObject(Employee::class.java)
                val isAdminAccount = employee?.role == "admin"

                if (enforceRoleCheck && isAdminAccount != selectedRoleIsAdmin) {
                    FirebaseUtil.auth.signOut()
                    tvError.text = if (selectedRoleIsAdmin)
                        "This account is not an Admin account. Please use the Employee tab."
                    else
                        "This is an Admin account. Please use the Admin tab to sign in."
                    return@addOnSuccessListener
                }

                val intent = if (isAdminAccount) {
                    Intent(this, AdminDashboardActivity::class.java)
                } else {
                    Intent(this, EmployeeDashboardActivity::class.java)
                }
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                setLoading(false)
                tvError.text = "Could not load profile: ${e.localizedMessage}"
            }
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) android.view.View.VISIBLE else android.view.View.GONE
        btnLogin.isEnabled = !loading
    }
}
