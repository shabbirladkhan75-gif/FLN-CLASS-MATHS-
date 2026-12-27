package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.generator.MathQuestionGenerator
import com.example.domain.model.GradeLevel
import com.example.domain.model.NumeralMode
import com.example.domain.model.VisualKind
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.components.GradeSelectorStrip
import com.example.ui.components.SectionTitle
import com.example.ui.components.VisualAidBox
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.util.PdfWorksheetExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WorksheetsScreen(
    selectedGrade: GradeLevel,
    numeralMode: NumeralMode,
    onSelectGrade: (GradeLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var weekNumber by remember { mutableIntStateOf(1) }
    var showAnswerKey by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    val worksheet = remember(selectedGrade, weekNumber) {
        MathQuestionGenerator.generateWeeklyWorksheet(selectedGrade, weekNumber)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            SectionTitle(
                title = "ہفتہ وار ورک شیٹس (PDF)",
                subtitle = "جماعت 3 تا 7 کے لیے 10 یکساں موضوعات پر مشتمل پرنٹ ایبل ورک شیٹ".withNumeralMode(numeralMode)
            )
        }

        item {
            GradeSelectorStrip(
                selectedGrade = selectedGrade,
                numeralMode = numeralMode,
                onGradeSelected = onSelectGrade
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ہفتہ منتخب کریں:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    (1..12).forEach { w ->
                        FilterChip(
                            selected = weekNumber == w,
                            onClick = { weekNumber = w },
                            label = { Text("ہفتہ ${w.formatNum(numeralMode)}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronSecondary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        // Export & Print Actions Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = worksheet.titleUrdu.withNumeralMode(numeralMode),
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "کل ${worksheet.sections.size.formatNum(numeralMode)} حصے • ${worksheet.totalQuestions.formatNum(numeralMode)} سوالات",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Key, contentDescription = null, tint = SaffronDark)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("کلید", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = showAnswerKey,
                                onCheckedChange = { showAnswerKey = it },
                                modifier = Modifier.testTag("worksheet_answer_key_switch")
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            enabled = !isExporting,
                            onClick = {
                                isExporting = true
                                scope.launch {
                                    try {
                                        val file = withContext(Dispatchers.IO) {
                                            PdfWorksheetExporter.generateWorksheetPdf(
                                                context, worksheet, numeralMode, showAnswerKey
                                            )
                                        }
                                        PdfWorksheetExporter.sharePdf(context, file, worksheet.titleUrdu)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "PDF بنانے میں مسئلہ: ${e.message}", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isExporting = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_pdf_button")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isExporting) "تیار ہو رہی ہے..." else "PDF ڈاؤن لوڈ/شیئر", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            enabled = !isExporting,
                            onClick = {
                                isExporting = true
                                scope.launch {
                                    try {
                                        val file = withContext(Dispatchers.IO) {
                                            PdfWorksheetExporter.generateWorksheetPdf(
                                                context, worksheet, numeralMode, showAnswerKey
                                            )
                                        }
                                        PdfWorksheetExporter.printPdf(context, file, worksheet.titleUrdu)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "پرنٹ شروع نہ ہو سکا", Toast.LENGTH_SHORT).show()
                                    } finally {
                                        isExporting = false
                                    }
                                }
                            },
                            border = BorderStroke(1.2.dp, EmeraldPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("print_worksheet_button")
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = "پرنٹ", tint = EmeraldPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("پرنٹ", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // All 10 Worksheet Sections Preview
        items(worksheet.sections) { section ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SaffronContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = section.titleUrdu.withNumeralMode(numeralMode),
                                style = MaterialTheme.typography.titleMedium,
                                color = SaffronDark,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = section.instructionUrdu,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    section.questions.forEachIndexed { idx, q ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${(idx + 1).formatNum(numeralMode)}. ${q.promptUrdu.withNumeralMode(numeralMode)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            q.expression?.let { expr ->
                                Text(
                                    text = expr.withNumeralMode(numeralMode),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (q.visual.kind != VisualKind.NONE) {
                                VisualAidBox(visual = q.visual, numeralMode = numeralMode)
                            }
                            if (showAnswerKey) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SuccessContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "جواب: ${q.correctAnswer.withNumeralMode(numeralMode)} — ${q.explanationUrdu.withNumeralMode(numeralMode)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
