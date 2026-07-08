package com.example.attendanceapp.utils

import androidx.core.content.FileProvider
import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImageHelper{
    fun createSelfieFile(context: Context): Pair<File,android.net.Uri>{
        val dir = File(context.getExternalFilesDir(null),"selfies")
        if(!dir.exists()) dir.mkdirs()

        val timestamp= SimpleDateFormat("yyyyMMdd_HHmmss",Locale.getDefault()).format(Date())
        val file= File(dir,"selfies_$timestamp.jpg")

        val uri= FileProvider.getUriForFile(
            context,"${context.packageName}.fileprovider",file
        )
        return Pair(file, uri)
    }
}