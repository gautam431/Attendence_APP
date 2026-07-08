package com.example.attendanceapp.employee

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.attendanceapp.R
import com.example.attendanceapp.models.Employee
import com.example.attendanceapp.utils.FirebaseUtil
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

/**
 * Module 7: Profile.
 * Lets the logged-in user (employee or admin) view/edit Name, Phone, Department,
 * and change their password. Email is shown but not editable (tied to Firebase Auth).
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etDepartment: TextInputEditText
    private lateinit var etNewPassword: TextInputEditText
    private lateinit var tvMessage: TextView
    private lateinit var switchDarkMode: com.google.android.material.switchmaterial.SwitchMaterial

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etDepartment = findViewById(R.id.etDepartment)
        etNewPassword = findViewById(R.id.etNewPassword)
        tvMessage = findViewById(R.id.tvMessage)
        switchDarkMode = findViewById(R.id.switchDarkMode)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        switchDarkMode.isChecked = prefs.getBoolean("dark_mode", false)
        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                if (isChecked) androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
                else androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
            )
        }
        tvMessage = findViewById(R.id.tvMessage)

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener { saveProfile() }
        findViewById<MaterialButton>(R.id.btnChangePassword).setOnClickListener { changePassword() }

        loadProfile()
    }

    private fun loadProfile() {
        val uid = FirebaseUtil.currentUid() ?: return
        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).document(uid).get()
            .addOnSuccessListener { doc ->
                val employee = doc.toObject(Employee::class.java) ?: return@addOnSuccessListener
                etName.setText(employee.name)
                etEmail.setText(employee.email)
                etPhone.setText(employee.phone)
                etDepartment.setText(employee.department)
            }
    }

    private fun saveProfile() {
        val uid = FirebaseUtil.currentUid() ?: return
        val updates = mapOf(
            "name" to etName.text.toString().trim(),
            "phone" to etPhone.text.toString().trim(),
            "department" to etDepartment.text.toString().trim()
        )
        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).document(uid)
            .update(updates)
            .addOnSuccessListener { tvMessage.text = "Profile updated successfully" }
            .addOnFailureListener { tvMessage.text = "Update failed: ${it.localizedMessage}" }
    }

    private fun changePassword() {
        val newPassword = etNewPassword.text.toString().trim()
        if (newPassword.length < 6) {
            tvMessage.text = "Password must be at least 6 characters"
            return
        }
        FirebaseUtil.auth.currentUser?.updatePassword(newPassword)
            ?.addOnSuccessListener {
                tvMessage.text = "Password changed successfully"
                etNewPassword.text?.clear()
            }
            ?.addOnFailureListener {
                tvMessage.text = "Failed: ${it.localizedMessage}. You may need to re-login first."
            }
    }
}
