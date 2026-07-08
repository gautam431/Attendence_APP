# AttendIQ — Smart Attendance System (Android, Kotlin + Firebase)

A native Android app for employee attendance tracking:
Login (role-aware) → Dashboard → Attendance (GPS + selfie check-in/out, offline-first) →
Attendance History (with PDF/Excel export) → Employee Management (Admin) →
Reports (Admin, with PDF/Excel export) → Profile.

## Features

**Employee**
- Email/password login
- Check-in / Check-out with timestamp, GPS location, and selfie capture
- Works fully offline — check-ins/outs queue locally (Room DB) and sync automatically
  once the device is back online (`SyncWorker`)
- Attendance History with PDF / Excel (CSV) export and native share sheet
- Bottom navigation: Home, Work Update, Join Meeting
- Daily check-in reminder notification
- Personal profile with password change

**Admin**
- Dedicated Admin login — enforced role check means an admin account can only sign in
  from the **Admin** tab, and an employee account can only sign in from the
  **Employee** tab (mismatches sign the user back out with a clear error)
- Dashboard with live attendance rate, present/absent/total counts, and a weekly
  overview chart
- Employee management (add/edit employee records)
- Attendance Reports — Daily / Weekly / Monthly views with total working hours,
  PDF/Excel export, and native share sheet
- Bottom navigation: Home, Work Update, Join Meeting

**Shared**
- Teal "AttendIQ" visual theme (light + dark mode)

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

- `employees/{uid}` → `{ uid, name, email, phone, department, role }` (`role` is `"employee"` or `"admin"`, lowercase, exact match — this is what the login screen checks against the selected tab)
- `attendance/{uid}_{yyyy-MM-dd}` → `{ uid, employeeName, date, checkInTime, checkOutTime, checkInMillis, checkOutMillis, status, selfiePath }`

Using `{uid}_{date}` as the document ID is what enforces "one check-in per day" —
the app checks for that doc's existence before allowing a check-in.

## 3. Required Firestore index

The Attendance History screen queries `attendance` with an equality filter on `uid`
plus a sort on `date`, which needs a composite index:

- Collection: `attendance`
- Fields: `uid` (Ascending), `date` (Descending)
- Query scope: Collection

Firestore Console → Firestore Database → **Indexes** tab → **Create Index** → fill in
the above. (The app will also surface a direct console link in the error message the
first time this query runs without the index.)

## 4. Recommended Firestore security rules (starting point)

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

## 5. Creating your first Admin user

Since there's no employee yet to log in as an admin and create the first admin, do this once:
1. In Firebase Console → Authentication → add a user manually (email + password).
2. In Firestore → create a document in `employees` with that user's **UID** as the document ID, with `role: "admin"`.
3. Log in with that email/password in the app, selecting the **Admin** tab — you'll land on the Admin Dashboard, and can add every other employee from there (Employee Management → + button).

## 6. Opening the project

Open this folder in Android Studio (Koala or newer), let Gradle sync, add
`google-services.json` as above, then Run. Min SDK 24, target/compile SDK 35.

## 7. Known limitations

- **Deleting an employee** removes their Firestore profile but not their Firebase Auth
  account — fully deleting the auth account requires the Admin SDK on a backend (e.g. a
  Cloud Function), which the client app can't do directly.
- **Change Password** may ask the admin/employee to re-login first if their session is old
  (a Firebase Auth security requirement for sensitive operations).
- **Join Meeting** currently opens a hardcoded meeting URL — wire this up to a
  per-day/per-team link (e.g. stored in Firestore) if you need dynamic meeting links.

## Module map

| Doc module | Files |
|---|---|
| 1. Login | `LoginActivity.kt` |
| 2. Dashboard | `employee/EmployeeDashboardActivity.kt`, `admin/AdminDashboardActivity.kt` |
| 3. Attendance | check-in/out logic inside `EmployeeDashboardActivity.kt`, offline queue in `utils/AppDatabase.kt` / `utils/AttendanceDao.kt` / `utils/SyncWorker.kt` |
| 4. Attendance History | `employee/AttendanceHistoryActivity.kt` |
| 5. Employee Management | `admin/EmployeeManagementActivity.kt`, `admin/AddEditEmployeeActivity.kt` |
| 6. Reports | `admin/ReportsActivity.kt` |
| 7. Profile | `employee/ProfileActivity.kt` |
| Export (PDF/CSV) | `utils/ExportHelper.kt` |
| GPS | `utils/LocationHelper.kt` |
| Selfie capture | `utils/ImageHelper.kt` |
| Reminders | `utils/ReminderWorker.kt` |

## License

Add a license of your choice (MIT is a common default for personal/portfolio projects) — see [choosealicense.com](https://choosealicense.com/).
