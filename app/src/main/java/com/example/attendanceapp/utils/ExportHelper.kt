package com.example.attendanceapp.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.attendanceapp.models.Attendance
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportHelper {

    fun exportToPdf(context: Context, records: List<Attendance>): Uri {
        val document = PdfDocument()
        val paint = Paint()
        paint.textSize = 12f

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
        var canvas: Canvas = page.canvas
        var y = 40

        paint.textSize = 16f
        canvas.drawText("Attendance Report", 40f, y.toFloat(), paint)
        paint.textSize = 12f
        y += 30

        canvas.drawText("Name", 40f, y.toFloat(), paint)
        canvas.drawText("Date", 160f, y.toFloat(), paint)
        canvas.drawText("In", 260f, y.toFloat(), paint)
        canvas.drawText("Out", 330f, y.toFloat(), paint)
        canvas.drawText("Hours", 400f, y.toFloat(), paint)
        canvas.drawText("Status", 470f, y.toFloat(), paint)
        y += 20

        for (record in records) {
            if (y > 800) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
                canvas = page.canvas
                y = 40
            }
            canvas.drawText(record.employeeName.take(15), 40f, y.toFloat(), paint)
            canvas.drawText(record.date, 160f, y.toFloat(), paint)
            canvas.drawText(record.checkInTime.ifEmpty { "--" }, 260f, y.toFloat(), paint)
            canvas.drawText(record.checkOutTime.ifEmpty { "--" }, 330f, y.toFloat(), paint)
            canvas.drawText(record.workingHours(), 400f, y.toFloat(), paint)
            canvas.drawText(record.status, 470f, y.toFloat(), paint)
            y += 20
        }

        document.finishPage(page)

        val fileName = "attendance_report_${timestamp()}.pdf"
        val file = File(context.getExternalFilesDir(null), fileName)
        document.writeTo(FileOutputStream(file))
        document.close()

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun exportToCsv(context: Context, records: List<Attendance>): Uri {
        val fileName = "attendance_report_${timestamp()}.csv"
        val file = File(context.getExternalFilesDir(null), fileName)

        file.bufferedWriter().use { writer ->
            writer.write("Name,Date,Check In,Check Out,Working Hours,Status\n")
            for (record in records) {
                writer.write(
                    "${record.employeeName},${record.date},${record.checkInTime},${record.checkOutTime},${record.workingHours()},${record.status}\n"
                )
            }
        }

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun timestamp(): String {
        return SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    }
}