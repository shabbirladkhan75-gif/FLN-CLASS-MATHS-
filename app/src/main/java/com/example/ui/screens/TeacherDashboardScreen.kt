package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathTopic
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.components.SectionTitle
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.gradeAccentColor
import com.example.ui.viewmodel.FlnUiState

@Composable
fun TeacherDashboardScreen(
    uiState: FlnUiState,
    onAddStudent: (name: String, roll: String, grade: Int) -> Unit,
    onSelectActiveStudent: (Long?) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onOpenTopic: (MathTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    val mode = uiState.numeralMode
    var showAddDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newRoll by remember { mutableStateOf("") }
    var newGrade by remember { mutableIntStateOf(uiState.selectedGrade.number) }

    val activeTopicAvgs = remember(uiState.records, uiState.activeStudent) {
        uiState.topicAveragesFor(uiState.activeStudent?.id)
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("نیا طالب علم شامل کریں", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("طالب علم کا نام") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("student_name_input")
                    )
                    OutlinedTextField(
                        value = newRoll,
                        onValueChange = { newRoll = it },
                        label = { Text("رول نمبر") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("student_roll_input")
                    )
                    Text("جماعت:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        (3..7).forEach { g ->
                            FilterChip(
                                selected = newGrade == g,
                                onClick = { newGrade = g },
                                label = { Text(g.formatNum(mode)) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onAddStudent(newName, newRoll, newGrade)
                            newName = ""
                            newRoll = ""
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.testTag("confirm_add_student")
                ) {
                    Text("محفوظ کریں")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("منسوخ") }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionTitle(
                        title = "ٹیچر ڈیش بورڈ",
                        subtitle = "طلبہ کا ریکارڈ اور کارکردگی رپورٹ (اس ڈیوائس پر محفوظ)"
                    )
                }
                Button(
                    onClick = {
                        newGrade = uiState.selectedGrade.number
                        showAddDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("add_student_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("نیا طالب علم")
                }
            }
        }

        // Overview Metrics Row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    label = "کل طلبہ",
                    value = uiState.students.size.formatNum(mode),
                    bgColor = EmeraldContainer,
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "ٹیسٹ ریکارڈ",
                    value = uiState.records.size.formatNum(mode),
                    bgColor = SaffronContainer,
                    accent = SaffronDark,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "اوسط فیصد",
                    value = "${uiState.averagePercentage.formatNum(mode)}%",
                    bgColor = SuccessContainer,
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Subject Accuracy Bar Chart
        if (activeTopicAvgs.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = uiState.activeStudent?.let { "کارکردگی گراف: ${it.name}" } ?: "مجموعی موضوعاتی کارکردگی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        activeTopicAvgs.entries.forEach { (topic, pct) ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(topic.shortTitleUrdu, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    Text("${pct.formatNum(mode)}%", style = MaterialTheme.typography.bodySmall, color = if (pct < 65) ErrorCrimson else EmeraldPrimary, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                                    drawRoundRect(
                                        color = Color(0xFFE7ECEA),
                                        topLeft = Offset.Zero,
                                        size = size,
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    val barW = size.width * (pct / 100f).coerceIn(0f, 1f)
                                    drawRoundRect(
                                        color = if (pct < 65) ErrorCrimson else EmeraldPrimary,
                                        topLeft = Offset.Zero,
                                        size = Size(barW, size.height),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Weak Topics Remedial Card
        if (uiState.weakTopics.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ErrorContainer.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = ErrorCrimson)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اضافی مشق کے محتاج موضوعات (<65%)".withNumeralMode(mode), color = ErrorCrimson, fontWeight = FontWeight.Bold)
                        }
                        uiState.weakTopics.forEach { (topic, avg) ->
                            Surface(
                                onClick = { onOpenTopic(topic) },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(topic.titleUrdu, fontWeight = FontWeight.Bold)
                                    Text("${avg.formatNum(mode)}% • مشق کروائیں", color = ErrorCrimson, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Students List
        item {
            SectionTitle(title = "طلبہ کی فہرست (فعال منتخب کریں)")
        }

        if (uiState.students.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp).fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("ابھی کوئی طالب علم شامل نہیں", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "ہر بچے کی کارکردگی الگ محفوظ رکھنے کے لیے اوپر 'نیا طالب علم' بٹن دبائیں۔",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.students, key = { it.id }) { student ->
                val isActive = uiState.activeStudent?.id == student.id
                val badgeColor = gradeAccentColor(student.grade)
                val studentRecs = uiState.records.filter { it.studentId == student.id }
                val avg = if (studentRecs.isEmpty()) null else studentRecs.map { it.percentage }.average().toInt()
                Card(
                    onClick = { onSelectActiveStudent(if (isActive) null else student.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isActive) EmeraldContainer else MaterialTheme.colorScheme.surface),
                    border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) EmeraldPrimary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(badgeColor)
                        ) {
                            Text(
                                text = student.grade.formatNum(mode),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(student.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (isActive) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "منتخب", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = "رول: ${student.rollNumber.withNumeralMode(mode)} • ${GradeLevel.fromNumber(student.grade).urduTitle} • ${avg?.let { "${it.formatNum(mode)}%" } ?: "کوئی ٹیسٹ نہیں"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteStudent(student) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "حذف کریں", tint = ErrorCrimson)
                        }
                    }
                }
            }
        }

        // Recent Assessment Records
        if (uiState.records.isNotEmpty()) {
            item {
                SectionTitle(title = "حالیہ ٹیسٹ اور کوئز ریکارڈ")
            }
            items(uiState.records.take(15), key = { it.id }) { rec ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.titleUrdu.withNumeralMode(mode), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${rec.studentNameSnapshot} • جماعت ${rec.grade.formatNum(mode)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (rec.percentage >= 65) SuccessContainer else ErrorContainer
                        ) {
                            Text(
                                text = "${rec.score.formatNum(mode)}/${rec.totalMarks.formatNum(mode)} (${rec.percentage.formatNum(mode)}%)",
                                color = if (rec.percentage >= 65) SuccessGreen else ErrorCrimson,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Daily Class Completion History
        if (uiState.dailyLogs.isNotEmpty()) {
            item {
                SectionTitle(title = "روزانہ کلاس لاگ")
            }
            items(uiState.dailyLogs.take(5), key = { it.id }) { log ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SaffronContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(Icons.Filled.School, contentDescription = null, tint = SaffronDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${log.notesUrdu} (${log.completedPhases.formatNum(mode)} حصے • ${log.totalMinutes.formatNum(mode)} منٹ)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    bgColor: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF2F3E3B))
        }
    }
}
