package com.example.data.local

import kotlinx.coroutines.flow.Flow

class FlnRepository(private val dao: FlnDao) {
    val allStudents: Flow<List<StudentEntity>> = dao.observeAllStudents()
    val allRecords: Flow<List<AssessmentRecordEntity>> = dao.observeAllRecords()
    val dailyLogs: Flow<List<DailyClassLogEntity>> = dao.observeDailyLogs()

    fun recordsForStudent(studentId: Long): Flow<List<AssessmentRecordEntity>> =
        dao.observeRecordsForStudent(studentId)

    suspend fun addStudent(name: String, rollNumber: String, grade: Int): Long =
        dao.insertStudent(
            StudentEntity(
                name = name.trim(),
                rollNumber = rollNumber.trim(),
                grade = grade
            )
        )

    suspend fun updateStudent(student: StudentEntity) = dao.updateStudent(student)

    suspend fun deleteStudent(student: StudentEntity) = dao.deleteStudent(student)

    suspend fun saveRecord(record: AssessmentRecordEntity): Long = dao.insertRecord(record)

    suspend fun deleteRecord(recordId: Long) = dao.deleteRecordById(recordId)

    suspend fun logDailyClass(grade: Int, completedPhases: Int, totalMinutes: Int, notesUrdu: String): Long =
        dao.insertDailyLog(
            DailyClassLogEntity(
                grade = grade,
                completedPhases = completedPhases,
                totalMinutes = totalMinutes,
                notesUrdu = notesUrdu
            )
        )
}
