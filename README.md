# CampusConnect AI - Smart College Workspace

**CampusConnect AI** is a complete responsive web application created for a college summer project. It integrates Firebase Authentication, Cloud Firestore, and Gemini AI to empower students with attendance tracking, notes management, assignment organizers, class timetables, and student profiles.

---

## 📁 File Structure & Placement

Place all the generated files in your web server or repository root directory:

```
campusconnect-ai/
├── index.html         # Landing page with hero, features & navigation
├── login.html         # Student authentication page
├── register.html      # Student registration & profile creation
├── dashboard.html     # Main student portal (Attendance, Notes, Assignments, Timetable)
├── style.css          # Centralized CSS with Dark Mode & Glassmorphism design system
├── script.js          # Core JavaScript interaction logic & UI state handling
├── firebase.js        # Firebase SDK imports and Firestore setup
└── README.md          # Setup & Deployment Guide
```

---

## 🚀 Quick Setup & Dependencies

### 1. Firebase Credentials Setup
Open `firebase.js` and replace `firebaseConfig` with your real Firebase Project details:

```javascript
const firebaseConfig = {
    apiKey: "YOUR_ACTUAL_API_KEY",
    authDomain: "YOUR_PROJECT_ID.firebaseapp.com",
    projectId: "YOUR_PROJECT_ID",
    storageBucket: "YOUR_PROJECT_ID.appspot.com",
    messagingSenderId: "YOUR_SENDER_ID",
    appId: "YOUR_APP_ID"
};
```

### 2. Enabling Firebase Services
In the [Firebase Console](https://console.firebase.google.com/):
1. Navigate to **Authentication** -> Enable **Email/Password** provider.
2. Navigate to **Firestore Database** -> Click **Create Database** -> Start in Test Mode or set read/write security rules for authenticated students.

---

## 🌐 Deployment Options

### Option A: Firebase Hosting (Recommended)
1. Install Firebase CLI:
   ```bash
   npm install -g firebase-tools
   ```
2. Log in and initialize:
   ```bash
   firebase login
   firebase init hosting
   ```
3. Set public directory as `.` (or root) and deploy:
   ```bash
   firebase deploy
   ```

### Option B: Vercel or Netlify
1. Drag and drop the folder containing `index.html`, `login.html`, `register.html`, `dashboard.html`, `style.css`, `script.js`, and `firebase.js`.
2. Instant live production URL is generated!

---

## ✨ Features Checklist
- [x] Responsive Landing Page
- [x] Student Login & Registration
- [x] Dashboard Analytics (GPA, Stats, Daily AI Summary)
- [x] Real-time Attendance Tracker with Present/Absent controls
- [x] Notes Upload and Instant PDF Downloads
- [x] Assignment Deadline Manager
- [x] Weekly Class Timetable Grid
- [x] Student Profile Details
- [x] One-click Dark Mode Toggle
- [x] Mobile Responsive Layout
