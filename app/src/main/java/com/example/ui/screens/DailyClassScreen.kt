package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.DailyClassPhase
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathTopic
import com.example.domain.model.NumeralMode
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.components.GradeSelectorStrip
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
fun DailyClassScreen(
    selectedGrade: GradeLevel,
    numeralMode: NumeralMode,
    onSelectGrade: (GradeLevel) -> Unit,
    onOpenTopic: (MathTopic) -> Unit,
    onSaveClassLog: (completedPhases: Int, totalMinutes: Int, notesUrdu: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val phases = DailyClassPhase.entries
    var activeIndex by remember { mutableIntStateOf(0) }
    val activePhase = phases[activeIndex]
    var secondsLeft by remember(activeIndex) { mutableIntStateOf(activePhase.durationMinutes * 60) }
    var isRunning by remember { mutableStateOf(false) }
    val completedIndices = remember { mutableStateListOf<Int>() }
    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, activeIndex) {
        while (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        if (isRunning && secondsLeft == 0) {
            isRunning = false
            if (!completedIndices.contains(activeIndex)) {
                completedIndices.add(activeIndex)
            }
            if (activeIndex < phases.lastIndex) {
                activeIndex++
            }
        }
    }

    val mm = secondsLeft / 60
    val ss = secondsLeft % 60
    val timeText = String.format(java.util.Locale.US, "%02d:%02d", mm, ss).withNumeralMode(numeralMode)
    val totalSeconds = activePhase.durationMinutes * 60
    val progress = 1f - (secondsLeft.toFloat() / totalSeconds.coerceAtLeast(1))

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            SectionTitle(
                title = "روزانہ FLN Maths کلاس",
                subtitle = "50 منٹ کا مکمل منصوبہ: 4 عملی حصے".withNumeralMode(numeralMode)
            )
        }
        item {
            GradeSelectorStrip(
                selectedGrade = selectedGrade,
                numeralMode = numeralMode,
                onGradeSelected = onSelectGrade
            )
        }

        // Active Timer Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SaffronSecondary
                    ) {
                        Text(
                            text = "حصہ ${activePhase.order.formatNum(numeralMode)} از 4 • ${activePhase.durationMinutes.formatNum(numeralMode)} منٹ".withNumeralMode(numeralMode),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = activePhase.titleUrdu,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge,
                        color = SaffronContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        color = SaffronSecondary,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { isRunning = !isRunning },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = EmeraldPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("daily_timer_play_pause")
                        ) {
                            Icon(if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isRunning) "روکیں" else "شروع کریں", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                secondsLeft = activePhase.durationMinutes * 60
                            },
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "دوبارہ شروع")
                        }
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                if (!completedIndices.contains(activeIndex)) {
                                    completedIndices.add(activeIndex)
                                }
                                if (activeIndex < phases.lastIndex) activeIndex++
                            },
                            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "اگلا حصہ")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(
                        onClick = { onOpenTopic(activePhase.targetTopic) },
                        colors = ButtonDefaults.textButtonColors(contentColor = SaffronContainer),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("اس حصے کی مشق کھولیں ←", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // All 4 Phase Cards
        itemsIndexed(phases) { idx, phase ->
            val isActive = idx == activeIndex
            val isDone = completedIndices.contains(idx)
            Card(
                onClick = {
                    isRunning = false
                    activeIndex = idx
                },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isDone -> SuccessContainer.copy(alpha = 0.7f)
                        isActive -> EmeraldContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isDone) SuccessGreen else if (isActive) EmeraldPrimary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isDone) SuccessGreen else EmeraldPrimary)
                            ) {
                                if (isDone) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "مکمل", tint = Color.White, modifier = Modifier.size(20.dp))
                                } else {
                                    Text(
                                        text = phase.order.formatNum(numeralMode),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = phase.titleUrdu,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SaffronContainer
                        ) {
                            Text(
                                text = "${phase.durationMinutes.formatNum(numeralMode)} منٹ",
                                style = MaterialTheme.typography.labelSmall,
                                color = SaffronDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = phase.descriptionUrdu.withNumeralMode(numeralMode),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.TipsAndUpdates, contentDescription = null, tint = SaffronDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "استاد کے لیے مشورہ: ${phase.teacherTipUrdu}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SaffronDark
                        )
                    }
                }
            }
        }

        // Save Completed Class Button
        item {
            if (savedBanner) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SuccessContainer,
                    border = BorderStroke(1.dp, SuccessGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "آج کی ${selectedGrade.urduTitle} FLN کلاس کا ریکارڈ محفوظ کر دیا گیا!",
                        style = MaterialTheme.typography.labelLarge,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Button(
                onClick = {
                    val doneCount = completedIndices.size.coerceAtLeast(1)
                    val doneMins = if (completedIndices.isEmpty()) 50
                    else completedIndices.sumOf { phases[it].durationMinutes }
                    onSaveClassLog(
                        doneCount,
                        doneMins,
                        "${selectedGrade.urduTitle} کی روزانہ FLN کلاس مکمل"
                    )
                    savedBanner = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("save_daily_class_button")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("آج کی کلاس مکمل کے طور پر محفوظ کریں", fontWeight = FontWeight.Bold)
            }
        }
    }
}
