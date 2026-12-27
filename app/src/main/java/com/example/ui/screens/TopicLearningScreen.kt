package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.generator.MathQuestionGenerator
import com.example.domain.generator.SyllabusContent
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathTopic
import com.example.domain.model.NumeralMode
import com.example.domain.model.VisualKind
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.components.GradeSelectorStrip
import com.example.ui.components.QuizQuestionCard
import com.example.ui.components.SectionTitle
import com.example.ui.components.VisualAidBox
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun TopicLearningScreen(
    topic: MathTopic,
    selectedGrade: GradeLevel,
    numeralMode: NumeralMode,
    onSelectGrade: (GradeLevel) -> Unit,
    onBack: () -> Unit,
    onSaveQuizScore: (score: Int, totalMarks: Int, correct: Int, totalQ: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lesson = remember(topic, selectedGrade) { SyllabusContent.lessonFor(topic, selectedGrade) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Lesson, 1=Practice Quiz
    var quizSeed by remember(topic, selectedGrade) { mutableIntStateOf(selectedGrade.number * 13 + topic.ordinal) }
    val questions = remember(topic, selectedGrade, quizSeed) {
        MathQuestionGenerator.generateQuiz(topic, selectedGrade, seed = quizSeed)
    }
    var qIndex by remember(quizSeed) { mutableIntStateOf(0) }
    var selectedOpt by remember(quizSeed, qIndex) { mutableStateOf<Int?>(null) }
    var correctCount by remember(quizSeed) { mutableIntStateOf(0) }
    var quizFinished by remember(quizSeed) { mutableStateOf(false) }

    val geoPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_geometry_showcase) else null

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "واپس")
            }
            SectionTitle(
                title = topic.titleUrdu.withNumeralMode(numeralMode),
                subtitle = "${selectedGrade.urduTitle} • سبق، مثالیں اور خودکار کوئز"
            )
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("سبق اور مثالیں", fontWeight = FontWeight.Bold) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("مشق اور کوئز", fontWeight = FontWeight.Bold) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                GradeSelectorStrip(
                    selectedGrade = selectedGrade,
                    numeralMode = numeralMode,
                    onGradeSelected = onSelectGrade
                )
            }

            if (selectedTab == 0) {
                if (topic == MathTopic.GEOMETRY) {
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = R.drawable.img_geometry_showcase,
                                contentDescription = "2D اور 3D جیومیٹری اشکال",
                                placeholder = geoPreview,
                                error = geoPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                            )
                        }
                    }
                }

                // Intro Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldContainer),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "تعارف",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lesson.introUrdu.withNumeralMode(numeralMode),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Key Points
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("اہم نکات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            lesson.keyPointsUrdu.forEachIndexed { idx, pt ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldPrimary)
                                    ) {
                                        Text(
                                            text = (idx + 1).formatNum(numeralMode),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = pt.withNumeralMode(numeralMode),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Worked Examples
                items(lesson.examples) { ex ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, SaffronSecondary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = ex.titleUrdu.withNumeralMode(numeralMode),
                                style = MaterialTheme.typography.titleMedium,
                                color = SaffronDark,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ex.problemUrdu.withNumeralMode(numeralMode),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (ex.visual.kind != VisualKind.NONE) {
                                VisualAidBox(visual = ex.visual, numeralMode = numeralMode)
                            }
                            ex.stepsUrdu.forEachIndexed { i, s ->
                                Text(
                                    text = "قدم ${(i + 1).formatNum(numeralMode)}: ${s.withNumeralMode(numeralMode)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SuccessContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "جواب: ${ex.answerUrdu.withNumeralMode(numeralMode)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                // Practical Classroom Activity
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SaffronContainer.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = SaffronDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lesson.activityUrdu.withNumeralMode(numeralMode),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { selectedTab = 1 },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text("اب مشق اور کوئز حل کریں ←", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Practice Quiz Tab
                if (!quizFinished) {
                    val q = questions[qIndex]
                    item {
                        QuizQuestionCard(
                            question = q,
                            questionNumber = qIndex + 1,
                            totalQuestions = questions.size,
                            selectedIndex = selectedOpt,
                            numeralMode = numeralMode,
                            showExplanation = true,
                            onOptionSelected = { idx ->
                                if (selectedOpt == null) {
                                    selectedOpt = idx
                                    if (idx == q.correctIndex) correctCount++
                                }
                            }
                        )
                    }
                    if (selectedOpt != null) {
                        item {
                            Button(
                                onClick = {
                                    if (qIndex < questions.lastIndex) {
                                        qIndex++
                                    } else {
                                        quizFinished = true
                                        onSaveQuizScore(correctCount, questions.size, correctCount, questions.size)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("topic_next_question")
                            ) {
                                Text(if (qIndex < questions.lastIndex) "اگلا سوال ←" else "نتیجہ دیکھیں اور محفوظ کریں", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    val pct = if (questions.isNotEmpty()) (correctCount * 100) / questions.size else 0
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = if (pct >= 65) SuccessContainer else SaffronContainer),
                            border = BorderStroke(1.5.dp, if (pct >= 65) SuccessGreen else SaffronSecondary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (pct >= 65) SuccessGreen else SaffronDark,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (pct >= 80) "شاندار کارکردگی!" else if (pct >= 65) "بہت خوب! آگے بڑھیں" else "مزید مشق کی ضرورت ہے",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${correctCount.formatNum(numeralMode)} / ${questions.size.formatNum(numeralMode)}  (${pct.formatNum(numeralMode)}%)",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "نتیجہ خودکار طور پر ریکارڈ میں محفوظ کر دیا گیا۔",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { quizSeed++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("دوبارہ مشق کریں", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
