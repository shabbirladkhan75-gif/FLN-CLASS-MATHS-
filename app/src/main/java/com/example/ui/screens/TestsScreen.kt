package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.generator.MathQuestionGenerator
import com.example.domain.model.AssessmentType
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathQuestion
import com.example.domain.model.MathTopic
import com.example.domain.model.NumeralMode
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.components.GradeSelectorStrip
import com.example.ui.components.QuizQuestionCard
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
import kotlinx.coroutines.delay

@Composable
fun TestsScreen(
    selectedGrade: GradeLevel,
    numeralMode: NumeralMode,
    weakTopics: List<Pair<MathTopic, Int>>,
    onSelectGrade: (GradeLevel) -> Unit,
    onOpenTopic: (MathTopic) -> Unit,
    onOpenWorksheets: () -> Unit,
    onSaveAssessmentResult: (
        type: AssessmentType,
        score: Int,
        totalMarks: Int,
        correct: Int,
        totalQ: Int,
        durationSeconds: Int
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeType by remember { mutableStateOf<AssessmentType?>(null) }
    var questions by remember { mutableStateOf<List<MathQuestion>>(emptyList()) }
    var qIndex by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    var remainingSeconds by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var showKeyReview by remember { mutableStateOf(false) }
    var startTimeSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeType, finished) {
        if (activeType != null && !finished) {
            while (remainingSeconds > 0 && !finished) {
                delay(1000L)
                remainingSeconds--
            }
            if (remainingSeconds == 0 && !finished) {
                val type = activeType!!
                val correct = questions.indices.count { answers[it] == questions[it].correctIndex }
                val score = questions.indices.sumOf { if (answers[it] == questions[it].correctIndex) questions[it].marks else 0 }
                onSaveAssessmentResult(type, score, type.totalMarks, correct, questions.size, startTimeSeconds)
                finished = true
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        if (activeType == null) {
            item {
                SectionTitle(
                    title = "ٹیسٹ اور جائزہ (Assessment)",
                    subtitle = "روزانہ، ہفتہ وار 30، ماہانہ 50 اور سہ ماہی FLN ٹیسٹ مع جوابی کلید".withNumeralMode(numeralMode)
                )
            }
            item {
                GradeSelectorStrip(
                    selectedGrade = selectedGrade,
                    numeralMode = numeralMode,
                    onGradeSelected = onSelectGrade
                )
            }

            // Link to Weekly Printable PDF Worksheets
            item {
                OutlinedButton(
                    onClick = onOpenWorksheets,
                    border = BorderStroke(1.2.dp, EmeraldPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_worksheets_from_tests")
                ) {
                    Text("ہفتہ وار PDF ورک شیٹس کھولیں ←", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                }
            }

            // 4 Assessment Cards
            items(AssessmentType.entries) { type ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Assignment, contentDescription = null, tint = EmeraldPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = type.titleUrdu.withNumeralMode(numeralMode),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(shape = RoundedCornerShape(50), color = SaffronContainer) {
                                Text(
                                    text = "${type.totalMarks.formatNum(numeralMode)} نمبر",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SaffronDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${type.subtitleUrdu} • ${type.questionCount.formatNum(numeralMode)} سوالات • ${type.durationMinutes.formatNum(numeralMode)} منٹ".withNumeralMode(numeralMode),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val qs = MathQuestionGenerator.generateAssessment(type, selectedGrade)
                                questions = qs
                                answers.clear()
                                qIndex = 0
                                finished = false
                                showKeyReview = false
                                startTimeSeconds = type.durationMinutes * 60
                                remainingSeconds = startTimeSeconds
                                activeType = type
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("start_assessment_${type.id}")
                        ) {
                            Text("ٹیسٹ شروع کریں", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Remedial weak topics suggestion card
            if (weakTopics.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = ErrorContainer.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Warning, contentDescription = null, tint = ErrorCrimson)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "کمزور موضوعات — اضافی مشق (Remedial)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ErrorCrimson,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            weakTopics.forEach { (topic, avg) ->
                                Surface(
                                    onClick = { onOpenTopic(topic) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(topic.titleUrdu, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${avg.formatNum(numeralMode)}% — مشق کریں ←",
                                            color = ErrorCrimson,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (!finished) {
            val type = activeType!!
            val mm = remainingSeconds / 60
            val ss = remainingSeconds % 60
            val timerStr = String.format(java.util.Locale.US, "%02d:%02d", mm, ss).withNumeralMode(numeralMode)

            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(type.titleUrdu, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                text = "کل نمبر: ${type.totalMarks.formatNum(numeralMode)}",
                                color = SaffronContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Timer, contentDescription = "وقت", tint = SaffronContainer)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(timerStr, color = SaffronContainer, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            val q = questions[qIndex]
            item {
                QuizQuestionCard(
                    question = q,
                    questionNumber = qIndex + 1,
                    totalQuestions = questions.size,
                    selectedIndex = answers[qIndex],
                    numeralMode = numeralMode,
                    showExplanation = false,
                    onOptionSelected = { answers[qIndex] = it }
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        enabled = qIndex > 0,
                        onClick = { qIndex-- },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("پچھلا")
                    }
                    Button(
                        onClick = {
                            if (qIndex < questions.lastIndex) {
                                qIndex++
                            } else {
                                val correct = questions.indices.count { answers[it] == questions[it].correctIndex }
                                val score = questions.indices.sumOf {
                                    if (answers[it] == questions[it].correctIndex) questions[it].marks else 0
                                }
                                val elapsed = (startTimeSeconds - remainingSeconds).coerceAtLeast(1)
                                onSaveAssessmentResult(type, score, type.totalMarks, correct, questions.size, elapsed)
                                finished = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (qIndex == questions.lastIndex) SaffronSecondary else EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(if (qIndex == questions.lastIndex) "ٹیسٹ جمع کروائیں" else "اگلا سوال ←", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val type = activeType!!
            val correct = questions.indices.count { answers[it] == questions[it].correctIndex }
            val score = questions.indices.sumOf {
                if (answers[it] == questions[it].correctIndex) questions[it].marks else 0
            }
            val pct = if (type.totalMarks > 0) (score * 100) / type.totalMarks else 0

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = if (pct >= 60) SuccessContainer else SaffronContainer),
                    border = BorderStroke(1.5.dp, if (pct >= 60) SuccessGreen else SaffronSecondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(22.dp)) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (pct >= 60) SuccessGreen else SaffronDark,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(type.titleUrdu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${score.formatNum(numeralMode)} / ${type.totalMarks.formatNum(numeralMode)}",
                            style = MaterialTheme.typography.displayLarge,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "درست جواب: ${correct.formatNum(numeralMode)} از ${questions.size.formatNum(numeralMode)}  (${pct.formatNum(numeralMode)}%)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showKeyReview = !showKeyReview },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.Key, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showKeyReview) "کلید چھپائیں" else "جوابی کلید")
                            }
                            Button(
                                onClick = { activeType = null },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("واپس جائیں", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (showKeyReview) {
                items(questions.indices.toList()) { i ->
                    val q = questions[i]
                    val userPick = answers[i]
                    val isRight = userPick == q.correctIndex
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isRight) SuccessContainer.copy(alpha = 0.55f) else ErrorContainer.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${(i + 1).formatNum(numeralMode)}. ${q.promptUrdu.withNumeralMode(numeralMode)}",
                                fontWeight = FontWeight.Bold
                            )
                            q.expression?.let {
                                Text(it.withNumeralMode(numeralMode), color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "درست جواب: ${q.correctAnswer.withNumeralMode(numeralMode)}",
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "حل: ${q.explanationUrdu.withNumeralMode(numeralMode)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
