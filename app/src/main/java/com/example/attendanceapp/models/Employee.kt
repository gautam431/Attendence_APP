package com.example.attendanceapp.models

/**
 * Represents an employee profile stored in Firestore under "employees/{uid}".
 * "role" is either "employee" or "admin" and is used to route users after login.
 */
data class Employee(
    var uid: String = "",
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var department: String = "",
    var role: String = "employee" // "employee" or "admin"
) {
    // No-arg constructor required for Firestore deserialization is provided by defaults above.
}
