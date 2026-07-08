package com.example.attendanceapp.employee

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.attendanceapp.R
import com.example.attendanceapp.models.Attendance

/** Reused by Attendance History (employee) and Reports (admin). */
class AttendanceAdapter(
    private val items: MutableList<Attendance> = mutableListOf(),
    private val showEmployeeName: Boolean = false
) : RecyclerView.Adapter<AttendanceAdapter.ViewHolder>() {

    fun submitList(newItems: List<Attendance>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvTimes: TextView = view.findViewById(R.id.tvTimes)
        val tvHours: TextView = view.findViewById(R.id.tvHours)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_attendance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvDate.text = if (showEmployeeName) "${item.employeeName}  •  ${item.date}" else item.date
        holder.tvStatus.text = item.status
        holder.tvStatus.setTextColor(
            holder.itemView.context.getColor(
                if (item.status == "Present") R.color.present else R.color.absent
            )
        )
        holder.tvTimes.text = "In: ${item.checkInTime.ifEmpty { "--" }}   Out: ${item.checkOutTime.ifEmpty { "--" }}"
        holder.tvHours.text = "Working hours: ${item.workingHours()}"
    }

    override fun getItemCount() = items.size
}
