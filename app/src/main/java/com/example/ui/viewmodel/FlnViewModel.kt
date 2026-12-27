package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AssessmentRecordEntity
import com.example.data.local.DailyClassLogEntity
import com.example.data.local.FlnDatabase
import com.example.data.local.FlnRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.StudentEntity
import com.example.domain.model.AssessmentType
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathTopic
import com.example.domain.model.NumeralMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FlnUiState(
    val selectedGrade: GradeLevel = GradeLevel.GRADE_3,
    val numeralMode: NumeralMode = NumeralMode.WESTERN,
    val students: List<StudentEntity> = emptyList(),
    val activeStudent: StudentEntity? = null,
    val records: List<AssessmentRecordEntity> = emptyList(),
    val dailyLogs: List<DailyClassLogEntity> = emptyList()
) {
    val gradeStudents: List<StudentEntity>
        get() = students.filter { it.grade == selectedGrade.number }

    val averagePercentage: Int
        get() = if (records.isEmpty()) 0 else records.map { it.percentage }.average().toInt()

    val weakTopics: List<Pair<MathTopic, Int>>
        get() {
            if (records.isEmpty()) return emptyList()
            return records
                .filter { it.topicId != "mixed" }
                .groupBy { MathTopic.fromId(it.topicId) }
                .mapValues { (_, list) -> list.map { it.percentage }.average().toInt() }
                .toList()
                .filter { it.second < 65 }
                .sortedBy { it.second }
        }

    fun topicAveragesFor(studentId: Long?): Map<MathTopic, Int> {
        val subset = if (studentId == null) records else records.filter { it.studentId == studentId }
        return subset
            .filter { it.topicId != "mixed" }
            .groupBy { MathTopic.fromId(it.topicId) }
            .mapValues { (_, list) -> list.map { it.percentage }.average().toInt() }
    }
}

class FlnViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val database = FlnDatabase.getInstance(application)
    private val repository = FlnRepository(database.flnDao())
    private val prefs = PreferencesManager(application)

    private val _baseState = combine(
        prefs.selectedGrade,
        prefs.numeralMode,
        prefs.activeStudentId,
        repository.allStudents
    ) { grade, mode, activeId, students ->
        Triple(grade to mode, activeId, students)
    }

    val uiState: StateFlow<FlnUiState> = combine(
        _baseState,
        repository.allRecords,
        repository.dailyLogs
    ) { (gradeAndMode, activeId, students), records, logs ->
        val active = students.firstOrNull { it.id == activeId }
        FlnUiState(
            selectedGrade = gradeAndMode.first,
            numeralMode = gradeAndMode.second,
            students = students,
            activeStudent = active,
            records = records,
            dailyLogs = logs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FlnUiState()
    )

    fun selectGrade(grade: GradeLevel) {
        viewModelScope.launch { prefs.setSelectedGrade(grade) }
    }

    fun toggleNumeralMode() {
        val next = uiState.value.numeralMode.next()
        viewModelScope.launch { prefs.setNumeralMode(next) }
    }

    fun setNumeralMode(mode: NumeralMode) {
        viewModelScope.launch { prefs.setNumeralMode(mode) }
    }

    fun selectActiveStudent(studentId: Long?) {
        viewModelScope.launch { prefs.setActiveStudentId(studentId) }
    }

    fun addStudent(name: String, rollNumber: String, grade: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newId = repository.addStudent(name, rollNumber.ifBlank { "1" }, grade)
            prefs.setActiveStudentId(newId)
        }
    }

    fun updateStudent(student: StudentEntity) {
        if (student.name.isBlank()) return
        viewModelScope.launch { repository.updateStudent(student) }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            if (uiState.value.activeStudent?.id == student.id) {
                prefs.setActiveStudentId(null)
            }
        }
    }

    fun saveQuizOrTestResult(
        topic: MathTopic?,
        assessmentType: AssessmentType?,
        titleUrdu: String,
        score: Int,
        totalMarks: Int,
        correctCount: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ) {
        val state = uiState.value
        val student = state.activeStudent
        viewModelScope.launch {
            repository.saveRecord(
                AssessmentRecordEntity(
                    studentId = student?.id,
                    studentNameSnapshot = student?.name ?: "مشق (عمومی)",
                    grade = state.selectedGrade.number,
                    topicId = topic?.id ?: "mixed",
                    assessmentTypeId = assessmentType?.id ?: "quiz",
                    titleUrdu = titleUrdu,
                    score = score,
                    totalMarks = totalMarks,
                    correctCount = correctCount,
                    totalQuestions = totalQuestions,
                    durationSeconds = durationSeconds
                )
            )
        }
    }

    fun deleteRecord(recordId: Long) {
        viewModelScope.launch { repository.deleteRecord(recordId) }
    }

    fun logDailyClassCompleted(completedPhases: Int, totalMinutes: Int, notesUrdu: String) {
        val grade = uiState.value.selectedGrade.number
        viewModelScope.launch {
            repository.logDailyClass(grade, completedPhases, totalMinutes, notesUrdu)
        }
    }
}
