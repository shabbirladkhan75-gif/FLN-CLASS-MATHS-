package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FlnDao {

    @Query("SELECT * FROM students ORDER BY grade ASC, rollNumber ASC, name ASC")
    fun observeAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE grade = :grade ORDER BY rollNumber ASC, name ASC")
    fun observeStudentsByGrade(grade: Int): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("SELECT * FROM assessment_records ORDER BY timestamp DESC")
    fun observeAllRecords(): Flow<List<AssessmentRecordEntity>>

    @Query("SELECT * FROM assessment_records WHERE studentId = :studentId ORDER BY timestamp DESC")
    fun observeRecordsForStudent(studentId: Long): Flow<List<AssessmentRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: AssessmentRecordEntity): Long

    @Query("DELETE FROM assessment_records WHERE id = :recordId")
    suspend fun deleteRecordById(recordId: Long)

    @Query("SELECT * FROM daily_class_logs ORDER BY timestamp DESC LIMIT 30")
    fun observeDailyLogs(): Flow<List<DailyClassLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLog(log: DailyClassLogEntity): Long
}
