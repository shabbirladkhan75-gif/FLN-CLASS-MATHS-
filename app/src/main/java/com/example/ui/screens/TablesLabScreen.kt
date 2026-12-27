package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.generator.MathQuestionGenerator
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathTopic
import com.example.domain.model.NumeralMode
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.components.QuizQuestionCard
import com.example.ui.components.SectionTitle
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun TablesLabScreen(
    selectedGrade: GradeLevel,
    numeralMode: NumeralMode,
    onBack: () -> Unit,
    onQuizCompleted: (score: Int, total: Int, durationSec: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Learn 2-20, 1=Reverse/Division, 2=Timed Quiz
    var selectedTable by remember { mutableIntStateOf(selectedGrade.number.coerceIn(2, 20)) }
    var quizSeed by remember { mutableIntStateOf(1) }
    val questions = remember(selectedGrade, quizSeed) {
        MathQuestionGenerator.generateQuiz(MathTopic.TABLES, selectedGrade, count = 8, seed = quizSeed)
    }
    var qIndex by remember(quizSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(quizSeed, qIndex) { mutableStateOf<Int?>(null) }
    var correctCount by remember(quizSeed) { mutableIntStateOf(0) }
    var quizDone by remember(quizSeed) { mutableStateOf(false) }
    var elapsedSeconds by remember(quizSeed) { mutableIntStateOf(0) }

    LaunchedEffect(selectedTab, quizDone, quizSeed) {
        while (selectedTab == 2 && !quizDone) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "واپس")
            }
            SectionTitle(
                title = "پہاڑے لیب (2 تا 20)".withNumeralMode(numeralMode),
                subtitle = "سیدھے، الٹے، ضرب/تقسیم اور وقت والا کوئز"
            )
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("پہاڑہ پڑھیں", fontWeight = FontWeight.Bold) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("الٹا و تقسیم", fontWeight = FontWeight.Bold) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("تیز کوئز", fontWeight = FontWeight.Bold) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (selectedTab != 2) {
                item {
                    Text(
                        text = "پہاڑہ منتخب کریں (2 تا 20):".withNumeralMode(numeralMode),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        (2..20).forEach { t ->
                            FilterChip(
                                selected = selectedTable == t,
                                onClick = { selectedTable = t },
                                label = { Text(t.formatNum(numeralMode), fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("table_chip_$t")
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${selectedTable.formatNum(numeralMode)} کا مکمل پہاڑہ",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                (1..10).forEach { m ->
                                    val prod = selectedTable * m
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (m % 2 == 0) EmeraldContainer.copy(alpha = 0.65f) else SaffronContainer.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "${selectedTable.formatNum(numeralMode)} × ${m.formatNum(numeralMode)}",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "= ${prod.formatNum(numeralMode)}",
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = EmeraldPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, SaffronSecondary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "ضرب اور تقسیم کا تعلق (${selectedTable.formatNum(numeralMode)} کا پہاڑہ)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SaffronDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ہر سطر کو الٹا پڑھیں اور بچے سے خالی جگہ پوچھیں:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                (10 downTo 1).forEach { m ->
                                    val prod = selectedTable * m
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "${selectedTable.formatNum(numeralMode)} × ${m.formatNum(numeralMode)} = ${prod.formatNum(numeralMode)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${prod.formatNum(numeralMode)} ÷ ${selectedTable.formatNum(numeralMode)} = ${m.formatNum(numeralMode)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = EmeraldPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SaffronContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Timer, contentDescription = "وقت", tint = SaffronDark)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "وقت: ${elapsedSeconds.formatNum(numeralMode)} سیکنڈ",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SaffronDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "درست: ${correctCount.formatNum(numeralMode)}/${questions.size.formatNum(numeralMode)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (!quizDone) {
                        val currentQ = questions[qIndex]
                        item {
                            QuizQuestionCard(
                                question = currentQ,
                                questionNumber = qIndex + 1,
                                totalQuestions = questions.size,
                                selectedIndex = selectedOption,
                                numeralMode = numeralMode,
                                showExplanation = true,
                                onOptionSelected = { idx ->
                                    if (selectedOption == null) {
                                        selectedOption = idx
                                        if (idx == currentQ.correctIndex) correctCount++
                                    }
                                }
                            )
                        }
                        if (selectedOption != null) {
                            item {
                                Button(
                                    onClick = {
                                        if (qIndex < questions.lastIndex) {
                                            qIndex++
                                        } else {
                                            quizDone = true
                                            onQuizCompleted(correctCount, questions.size, elapsedSeconds)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("tables_next_button")
                                ) {
                                    Text(if (qIndex < questions.lastIndex) "اگلا سوال ←" else "نتیجہ دیکھیں", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = SuccessContainer),
                                border = BorderStroke(1.5.dp, SuccessGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(22.dp)
                                ) {
                                    Text("مبارک ہو! کوئز مکمل", style = MaterialTheme.typography.headlineMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "${correctCount.formatNum(numeralMode)} / ${questions.size.formatNum(numeralMode)}",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "وقت: ${elapsedSeconds.formatNum(numeralMode)} سیکنڈ • اسکور محفوظ کر لیا گیا",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = { quizSeed++ },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("نیا کوئز شروع کریں", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
