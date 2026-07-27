package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alex Johnson",
    val email: String = "alex.johnson@college.edu",
    val department: String = "Computer Science & Engineering",
    val semester: String = "6th Semester",
    val rollNo: String = "CS2026-89",
    val gpa: Double = 3.88
)

@Entity(tableName = "attendance")
data class AttendanceItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectCode: String,
    val subjectName: String,
    val attendedClasses: Int,
    val totalClasses: Int,
    val facultyName: String
) {
    val percentage: Int
        get() = if (totalClasses > 0) ((attendedClasses.toDouble() / totalClasses) * 100).toInt() else 0
}

@Entity(tableName = "notes")
data class NoteItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val fileType: String = "PDF",
    val fileSize: String = "2.4 MB",
    val uploadDate: String = "July 2026",
    val isDownloaded: Boolean = false
)

@Entity(tableName = "assignments")
data class AssignmentItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val dueDate: String,
    val isCompleted: Boolean = false,
    val priority: String = "High"
)

@Entity(tableName = "timetable")
data class TimetableSlot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String, // Monday, Tuesday, etc.
    val timeSlot: String,  // 10:00 AM - 11:30 AM
    val subject: String,
    val roomNo: String
)
