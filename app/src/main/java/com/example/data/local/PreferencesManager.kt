package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.GradeLevel
import com.example.domain.model.NumeralMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.flnDataStore by preferencesDataStore(name = "fln_preferences")

class PreferencesManager(private val context: Context) {

    private val keyGrade = intPreferencesKey("selected_grade")
    private val keyNumeralMode = stringPreferencesKey("numeral_mode")
    private val keyActiveStudentId = longPreferencesKey("active_student_id")

    val selectedGrade: Flow<GradeLevel> = context.flnDataStore.data.map { prefs ->
        GradeLevel.fromNumber(prefs[keyGrade] ?: 3)
    }

    val numeralMode: Flow<NumeralMode> = context.flnDataStore.data.map { prefs ->
        val raw = prefs[keyNumeralMode] ?: NumeralMode.WESTERN.name
        NumeralMode.entries.firstOrNull { it.name == raw } ?: NumeralMode.WESTERN
    }

    val activeStudentId: Flow<Long?> = context.flnDataStore.data.map { prefs ->
        prefs[keyActiveStudentId]?.takeIf { it > 0L }
    }

    suspend fun setSelectedGrade(grade: GradeLevel) {
        context.flnDataStore.edit { it[keyGrade] = grade.number }
    }

    suspend fun setNumeralMode(mode: NumeralMode) {
        context.flnDataStore.edit { it[keyNumeralMode] = mode.name }
    }

    suspend fun setActiveStudentId(studentId: Long?) {
        context.flnDataStore.edit {
            if (studentId != null && studentId > 0L) {
                it[keyActiveStudentId] = studentId
            } else {
                it.remove(keyActiveStudentId)
            }
        }
    }
}
