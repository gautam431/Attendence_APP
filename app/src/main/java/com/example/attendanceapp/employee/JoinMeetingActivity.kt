package com.example.attendanceapp.employee

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.attendanceapp.R

class JoinMeetingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_join_meeting)
        val meetingUrl="http://meet.google.com/rbd-qxcb-dno"
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(meetingUrl)))
        finish()
    }
}