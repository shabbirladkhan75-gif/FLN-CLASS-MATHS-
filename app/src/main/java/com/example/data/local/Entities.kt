package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val rollNumber: String,
    val grade: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "assessment_records",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("studentId"), Index("topicId")]
)
data class AssessmentRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long?,
    val studentNameSnapshot: String,
    val grade: Int,
    val topicId: String,
    val assessmentTypeId: String,
    val titleUrdu: String,
    val score: Int,
    val totalMarks: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
) {
    val percentage: Int
        get() = if (totalMarks > 0) ((score * 100f) / totalMarks).toInt().coerceIn(0, 100) else 0
}

@Entity(tableName = "daily_class_logs")
data class DailyClassLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val grade: Int,
    val completedPhases: Int,
    val totalMinutes: Int,
    val notesUrdu: String,
    val timestamp: Long = System.currentTimeMillis()
)
