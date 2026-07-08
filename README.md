# Attendance App (Android, Kotlin + Firebase)

A native Android app for employee attendance tracking, matching the spec doc:
Login → Dashboard → Attendance → Attendance History → Employee Management (Admin) → Reports (Admin) → Profile.

Bonus features (GPS validation, selfie capture, offline sync, notifications, dark mode)
are **not** included in this pass — this is the core-module build you asked for first.

## 1. Firebase setup (required before this will run)

1. Go to the [Firebase Console](https://console.firebase.google.com) → Create a project.
2. Add an Android app with package name `com.example.attendanceapp`.
3. Download the generated **`google-services.json`** and place it at:
   `app/google-services.json` (it is not included here — it's project-specific and
   contains your Firebase keys).
4. In the Firebase Console:
   - **Authentication** → Sign-in method → enable **Email/Password**.
   - **Firestore Database** → Create database (start in production mode).

## 2. Firestore structure

- `employees/{uid}` → `{ uid, name, email, phone, department, role }` (`role` is `"employee"` or `"admin"`)
- `attendance/{uid}_{yyyy-MM-dd}` → `{ uid, employeeName, date, checkInTime, checkOutTime, checkInMillis, checkOutMillis, status }`

Using `{uid}_{date}` as the document ID is what enforces "one check-in per day" —
the app checks for that doc's existence before allowing a check-in.

## 3. Recommended Firestore security rules (starting point)

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function isAdmin() {
      return get(/databases/$(database)/documents/employees/$(request.auth.uid)).data.role == "admin";
    }
    match /employees/{uid} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && (request.auth.uid == uid || isAdmin());
    }
    match /attendance/{docId} {
      allow read: if request.auth != null;
      allow create, update: if request.auth != null &&
        (request.resource.data.uid == request.auth.uid || isAdmin());
    }
  }
}
```

## 4. Creating your first Admin user

Since there's no employee yet to log in as an admin and create the first admin, do this once:
1. In Firebase Console → Authentication → add a user manually (email + password).
2. In Firestore → create a document in `employees` with that user's **UID** as the document ID, with `role: "admin"`.
3. Log in with that email/password in the app — you'll land on the Admin Dashboard, and can add every other employee from there (Employee Management → + button).

## 5. Opening the project

Open this folder in Android Studio (Koala or newer), let Gradle sync, add
`google-services.json` as above, then Run.

## 6. Known limitations (by design, for this first core-module pass)

- **Deleting an employee** removes their Firestore profile but not their Firebase Auth
  account — fully deleting the auth account requires the Admin SDK on a backend (e.g. a
  Cloud Function), which the client app can't do directly.
- **Change Password** may ask the admin/employee to re-login first if their session is old
  (a Firebase Auth security requirement for sensitive operations).
- No GPS/selfie/offline-sync/notifications/dark-mode yet — say the word and I'll add
  them as a follow-up pass.

## Module map (matches your doc)

| Doc module | Files |
|---|---|
| 1. Login | `LoginActivity.kt` |
| 2. Dashboard | `employee/EmployeeDashboardActivity.kt`, `admin/AdminDashboardActivity.kt` |
| 3. Attendance | check-in/out logic inside `EmployeeDashboardActivity.kt` |
| 4. Attendance History | `employee/AttendanceHistoryActivity.kt` |
| 5. Employee Management | `admin/EmployeeManagementActivity.kt`, `admin/AddEditEmployeeActivity.kt` |
| 6. Reports | `admin/ReportsActivity.kt` |
| 7. Profile | `employee/ProfileActivity.kt` |
