package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun getProfile(): Flow<StudentProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: StudentProfile)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance ORDER BY subjectName ASC")
    fun getAllAttendance(): Flow<List<AttendanceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(item: AttendanceItem)

    @Update
    suspend fun updateAttendance(item: AttendanceItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AttendanceItem>)
}

@Dao
interface NotesDao {
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<NoteItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteItem)

    @Update
    suspend fun updateNote(note: NoteItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NoteItem>)
}

@Dao
interface AssignmentDao {
    @Query("SELECT * FROM assignments ORDER BY isCompleted ASC, id DESC")
    fun getAllAssignments(): Flow<List<AssignmentItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentItem)

    @Update
    suspend fun updateAssignment(assignment: AssignmentItem)

    @Delete
    suspend fun deleteAssignment(assignment: AssignmentItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(assignments: List<AssignmentItem>)
}

@Dao
interface TimetableDao {
    @Query("SELECT * FROM timetable ORDER BY id ASC")
    fun getAllTimetableSlots(): Flow<List<TimetableSlot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(slots: List<TimetableSlot>)
}
