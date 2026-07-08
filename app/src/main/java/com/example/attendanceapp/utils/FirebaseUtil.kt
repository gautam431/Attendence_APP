package com.example.attendanceapp.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/** Central access point for Firebase Auth and Firestore, plus collection name constants. */
object FirebaseUtil {
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    const val COLLECTION_EMPLOYEES = "employees"
    const val COLLECTION_ATTENDANCE = "attendance"

    fun currentUid(): String? = auth.currentUser?.uid
}
