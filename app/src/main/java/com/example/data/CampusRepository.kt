package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class CampusRepository(private val db: CampusDatabase) {

    val studentProfile: Flow<StudentProfile?> = db.studentDao().getProfile()
    val attendanceList: Flow<List<AttendanceItem>> = db.attendanceDao().getAllAttendance()
    val notesList: Flow<List<NoteItem>> = db.notesDao().getAllNotes()
    val assignmentList: Flow<List<AssignmentItem>> = db.assignmentDao().getAllAssignments()
    val timetableList: Flow<List<TimetableSlot>> = db.timetableDao().getAllTimetableSlots()

    suspend fun seedInitialDataIfNeeded() {
        if (db.studentDao().getProfile().firstOrNull() == null) {
            db.studentDao().insertOrUpdateProfile(StudentProfile())
        }

        if (db.attendanceDao().getAllAttendance().firstOrNull().isNullOrEmpty()) {
            db.attendanceDao().insertAll(
                listOf(
                    AttendanceItem(subjectCode = "CS601", subjectName = "Machine Learning", attendedClasses = 21, totalClasses = 24, facultyName = "Dr. Alan Turing"),
                    AttendanceItem(subjectCode = "CS602", subjectName = "Cloud Computing", attendedClasses = 15, totalClasses = 20, facultyName = "Prof. Grace Hopper"),
                    AttendanceItem(subjectCode = "CS603", subjectName = "Software Engineering", attendedClasses = 18, totalClasses = 20, facultyName = "Dr. Margaret Hamilton"),
                    AttendanceItem(subjectCode = "CS604", subjectName = "Database Management", attendedClasses = 22, totalClasses = 25, facultyName = "Prof. Edgar Codd")
                )
            )
        }

        if (db.notesDao().getAllNotes().firstOrNull().isNullOrEmpty()) {
            db.notesDao().insertAll(
                listOf(
                    NoteItem(title = "Convolutional Neural Networks Summary", subject = "Machine Learning", fileSize = "3.2 MB"),
                    NoteItem(title = "AWS Serverless Microservices Guide", subject = "Cloud Computing", fileSize = "1.8 MB"),
                    NoteItem(title = "Agile & Scrum Best Practices", subject = "Software Engineering", fileSize = "4.1 MB"),
                    NoteItem(title = "SQL Query Optimization Cheat Sheet", subject = "Database Management", fileSize = "1.2 MB")
                )
            )
        }

        if (db.assignmentDao().getAllAssignments().firstOrNull().isNullOrEmpty()) {
            db.assignmentDao().insertAll(
                listOf(
                    AssignmentItem(title = "Build Neural Network Classifier in PyTorch", subject = "Machine Learning", dueDate = "July 30, 2026", isCompleted = false, priority = "High"),
                    AssignmentItem(title = "Deploy Docker App to Kubernetes Cluster", subject = "Cloud Computing", dueDate = "August 02, 2026", isCompleted = false, priority = "Medium"),
                    AssignmentItem(title = "UML Activity & Class Diagram Submission", subject = "Software Engineering", dueDate = "July 28, 2026", isCompleted = true, priority = "Low")
                )
            )
        }

        if (db.timetableDao().getAllTimetableSlots().firstOrNull().isNullOrEmpty()) {
            db.timetableDao().insertAll(
                listOf(
                    TimetableSlot(dayOfWeek = "Monday", timeSlot = "10:00 AM - 11:30 AM", subject = "Machine Learning Lecture", roomNo = "Hall 302"),
                    TimetableSlot(dayOfWeek = "Tuesday", timeSlot = "11:30 AM - 01:00 PM", subject = "Cloud Computing Lab", roomNo = "Lab 5"),
                    TimetableSlot(dayOfWeek = "Wednesday", timeSlot = "02:00 PM - 03:30 PM", subject = "Software Engineering", roomNo = "Room 108"),
                    TimetableSlot(dayOfWeek = "Thursday", timeSlot = "09:00 AM - 10:30 AM", subject = "Database Management", roomNo = "Room 204"),
                    TimetableSlot(dayOfWeek = "Friday", timeSlot = "03:00 PM - 04:30 PM", subject = "AI Project Seminar", roomNo = "Auditorium")
                )
            )
        }
    }

    suspend fun updateProfile(profile: StudentProfile) {
        db.studentDao().insertOrUpdateProfile(profile)
    }

    suspend fun markAttendance(item: AttendanceItem, attendedIncrement: Int) {
        val updated = item.copy(
            attendedClasses = (item.attendedClasses + attendedIncrement).coerceAtLeast(0),
            totalClasses = (item.totalClasses + 1)
        )
        db.attendanceDao().updateAttendance(updated)
    }

    suspend fun addNote(title: String, subject: String) {
        db.notesDao().insertNote(NoteItem(title = title, subject = subject))
    }

    suspend fun toggleNoteDownloaded(note: NoteItem) {
        db.notesDao().updateNote(note.copy(isDownloaded = !note.isDownloaded))
    }

    suspend fun addAssignment(title: String, subject: String, dueDate: String, priority: String) {
        db.assignmentDao().insertAssignment(
            AssignmentItem(title = title, subject = subject, dueDate = dueDate, priority = priority)
        )
    }

    suspend fun toggleAssignmentCompleted(assignment: AssignmentItem) {
        db.assignmentDao().updateAssignment(assignment.copy(isCompleted = !assignment.isCompleted))
    }

    suspend fun deleteAssignment(assignment: AssignmentItem) {
        db.assignmentDao().deleteAssignment(assignment)
    }
}
