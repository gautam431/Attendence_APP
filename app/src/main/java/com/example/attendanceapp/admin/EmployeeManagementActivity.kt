package com.example.attendanceapp.admin

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.attendanceapp.R
import com.example.attendanceapp.models.Employee
import com.example.attendanceapp.utils.FirebaseUtil
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

/**
 * Module 5: Employee Management (Admin).
 * Add / Edit / Delete / Search employees.
 *
 * Note on Delete: this removes the employee's Firestore profile (and their attendance
 * access), but deleting their Firebase Auth account itself requires the Admin SDK on a
 * backend (e.g. a Cloud Function), since the client SDK can't delete other users' accounts.
 */
class EmployeeManagementActivity : AppCompatActivity() {

    private lateinit var adapter: EmployeeAdapter
    private var allEmployees: List<Employee> = emptyList()
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee_management)
        WindowCompat.setDecorFitsSystemWindows(window, true)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        tvEmpty = findViewById(R.id.tvEmpty)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        adapter = EmployeeAdapter(
            onEdit = { employee ->
                val intent = Intent(this, AddEditEmployeeActivity::class.java)
                intent.putExtra("uid", employee.uid)
                startActivity(intent)
            },
            onDelete = { employee -> confirmDelete(employee) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<TextInputEditText>(R.id.etSearch).addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filter(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditEmployeeActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadEmployees()
    }

    private fun loadEmployees() {
        FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).get()
            .addOnSuccessListener { snapshot ->
                allEmployees = snapshot.toObjects(Employee::class.java)
                adapter.submitList(allEmployees)
                tvEmpty.visibility = if (allEmployees.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            }
    }

    private fun filter(query: String) {
        val filtered = if (query.isBlank()) allEmployees else allEmployees.filter {
            it.name.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true)
        }
        adapter.submitList(filtered)
        tvEmpty.visibility = if (filtered.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun confirmDelete(employee: Employee) {
        AlertDialog.Builder(this)
            .setTitle("Delete employee")
            .setMessage("Remove ${employee.name}'s profile? This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                FirebaseUtil.db.collection(FirebaseUtil.COLLECTION_EMPLOYEES).document(employee.uid)
                    .delete()
                    .addOnSuccessListener { loadEmployees() }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
