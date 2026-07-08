package com.example.attendanceapp.admin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.attendanceapp.R
import com.example.attendanceapp.models.Employee
import com.example.attendanceapp.utils.FirebaseUtil
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth

/**
 * Module 5: Add / Edit Employee (Admin).
 *
 * Adding a new employee creates a Firebase Auth account. Because the client Auth SDK
 * signs in as whichever user was just created, we spin up a *secondary* FirebaseApp
 * instance purely to create the account, then sign out of it immediately — this keeps
 * the admin's own session on the primary FirebaseAuth instance untouched.
 */
class AddEditEmployeeActivity : AppCompatActivity() {

    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etDepartment: TextInputEditText
    private lateinit var cbIsAdmin: MaterialCheckBox
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tvMessage: TextView

    private var editingUid: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_employee)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etPhone = findViewById(R.id.etPhone)
        etDepartment = findViewById(R.id.etDepartment)
        cbIsAdmin = findViewById(R.id.cbIsAdmin)
        tilPassword = findViewById(R.id.tilPassword)
        tvMessage = findViewById(R.id.tvMessage)

        editingUid = intent.getStringExtra("uid")

        if (editingUid != null) {
            toolbar.title = "Edit Employee"
            tilPassword.visibility = android.view.View.GONE
            etEmail.isEnabled = false
            loadEmployee(editingUid!!)
        } else {
            toolbar.title = "Add Employee"
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            if (editingUid != null) updateEmployee(editingUid!!) else createEmployee()
        }
    }

    private fun loadEmployee(uid: String) {
        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).document(uid).get()
            .addOnSuccessListener { doc ->
                val employee = doc.toObject(Employee::class.java) ?: return@addOnSuccessListener
                etName.setText(employee.name)
                etEmail.setText(employee.email)
                etPhone.setText(employee.phone)
                etDepartment.setText(employee.department)
                cbIsAdmin.isChecked = employee.role == "admin"
            }
    }

    private fun updateEmployee(uid: String) {
        val updates = mapOf(
            "name" to etName.text.toString().trim(),
            "phone" to etPhone.text.toString().trim(),
            "department" to etDepartment.text.toString().trim(),
            "role" to if (cbIsAdmin.isChecked) "admin" else "employee"
        )
        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).document(uid)
            .update(updates)
            .addOnSuccessListener { finish() }
            .addOnFailureListener { tvMessage.text = it.localizedMessage }
    }

    private fun createEmployee() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val department = etDepartment.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.length < 6) {
            tvMessage.text = "Name, email, and a password (6+ chars) are required"
            return
        }

        // Secondary Firebase app instance so creating this account doesn't sign the admin out.
        val secondaryApp = FirebaseApp.getApps(this).find { it.name == "SecondaryApp" }
            ?: FirebaseApp.initializeApp(this, FirebaseApp.getInstance().options, "SecondaryApp")
        val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)

        secondaryAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                val employee = Employee(
                    uid = uid,
                    name = name,
                    email = email,
                    phone = phone,
                    department = department,
                    role = if (cbIsAdmin.isChecked) "admin" else "employee"
                )
                FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).document(uid)
                    .set(employee)
                    .addOnSuccessListener {
                        secondaryAuth.signOut()
                        finish()
                    }
                    .addOnFailureListener {
                        tvMessage.text = "Saved auth account but failed to save profile: ${it.localizedMessage}"
                    }
            }
            .addOnFailureListener { tvMessage.text = it.localizedMessage }
    }
}
