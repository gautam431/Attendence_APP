package com.example.attendanceapp.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.attendanceapp.R
import com.example.attendanceapp.models.Employee

class EmployeeAdapter(
    private val items: MutableList<Employee> = mutableListOf(),
    private val onEdit: (Employee) -> Unit,
    private val onDelete: (Employee) -> Unit
) : RecyclerView.Adapter<EmployeeAdapter.ViewHolder>() {

    fun submitList(newItems: List<Employee>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvEmail: TextView = view.findViewById(R.id.tvEmail)
        val tvDepartment: TextView = view.findViewById(R.id.tvDepartment)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_employee, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val employee = items[position]
        holder.tvName.text = employee.name
        holder.tvEmail.text = employee.email
        holder.tvDepartment.text = employee.department.ifEmpty { "—" }
        holder.btnEdit.setOnClickListener { onEdit(employee) }
        holder.btnDelete.setOnClickListener { onDelete(employee) }
    }

    override fun getItemCount() = items.size
}
