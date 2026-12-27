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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathTopic
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.components.ActiveStudentBanner
import com.example.ui.components.GradeSelectorStrip
import com.example.ui.components.NumeralToggleChip
import com.example.ui.components.SectionTitle
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.UrduDisplayFontFamily
import com.example.ui.theme.gradeAccentColor
import com.example.ui.viewmodel.FlnUiState

@Composable
fun HomeScreen(
    uiState: FlnUiState,
    onSelectGrade: (GradeLevel) -> Unit,
    onToggleNumerals: () -> Unit,
    onOpenTopic: (MathTopic) -> Unit,
    onOpenDailyClass: () -> Unit,
    onOpenCountingLab: () -> Unit,
    onOpenTablesLab: () -> Unit,
    onOpenWorksheets: () -> Unit,
    onOpenTests: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenTeacherDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val grade = uiState.selectedGrade
    val mode = uiState.numeralMode
    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_classroom) else null

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Branded Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_hero_classroom,
                        contentDescription = "FLN Maths تعلیمی مرکز بینر",
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        EmeraldDark.copy(alpha = 0.55f),
                                        EmeraldDark.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SaffronSecondary
                            ) {
                                Text(
                                    text = "جماعت 3 تا 7".withNumeralMode(mode),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            NumeralToggleChip(
                                mode = mode,
                                onToggle = onToggleNumerals
                            )
                        }

                        Column {
                            Text(
                                text = "SHABBIR KHAN",
                                style = MaterialTheme.typography.labelLarge,
                                color = SaffronContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ایف ایل این ریاضی لرننگ سینٹر",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = UrduDisplayFontFamily
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "اردو میڈیم اسکول کے لیے مکمل عملی ریاضی پروگرام".withNumeralMode(mode),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Active Student Selector
        item {
            ActiveStudentBanner(
                studentName = uiState.activeStudent?.name,
                grade = grade,
                numeralMode = mode,
                onTap = onOpenTeacherDashboard
            )
        }

        // Grade 3-7 Selector Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(
                    title = "اپنی جماعت منتخب کریں",
                    subtitle = "تمام جماعتوں کا یکساں سلیبس، اعداد اور مشکل کی سطح جماعت کے مطابق"
                )
                GradeSelectorStrip(
                    selectedGrade = grade,
                    numeralMode = mode,
                    onGradeSelected = onSelectGrade
                )
            }
        }

        // Daily 4-Part FLN Class Card
        item {
            val gradeColor = gradeAccentColor(grade.number)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = gradeColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(18.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = "روزانہ کلاس",
                                tint = SaffronContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "روزانہ 50 منٹ FLN کلاس".withNumeralMode(mode),
                                style = MaterialTheme.typography.labelLarge,
                                color = SaffronContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "10+10+20+10 منٹ کے 4 حصوں میں مکمل سبق".withNumeralMode(mode),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "گنتی • زبانی پہاڑے • نیا تصور • ورک شیٹ و ٹیسٹ",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onOpenDailyClass,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("start_daily_class_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("شروع", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick Lab Actions (Counting, Tables, Games, PDF Worksheets, Tests, Teacher)
        item {
            SectionTitle(title = "اہم سیکشنز اور سہولتیں")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = "گنتی لیب",
                        subtitle = "1 تا ${grade.maxCounting}".withNumeralMode(mode),
                        icon = Icons.Filled.GridOn,
                        bgColor = EmeraldContainer,
                        accentColor = EmeraldPrimary,
                        onClick = onOpenCountingLab,
                        testTag = "quick_counting_lab",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "پہاڑے لیب",
                        subtitle = "2 تا 20 مشق".withNumeralMode(mode),
                        icon = Icons.Filled.Calculate,
                        bgColor = SaffronContainer,
                        accentColor = SaffronDark,
                        onClick = onOpenTablesLab,
                        testTag = "quick_tables_lab",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = "تعلیمی کھیل",
                        subtitle = "کھیل کھیل میں سیکھیں",
                        icon = Icons.Filled.SportsEsports,
                        bgColor = IndigoContainer,
                        accentColor = IndigoTertiary,
                        onClick = onOpenGames,
                        testTag = "quick_games",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "PDF ورک شیٹس",
                        subtitle = "پرنٹ اور ڈاؤن لوڈ",
                        icon = Icons.Filled.Description,
                        bgColor = Color(0xFFE0F2FE),
                        accentColor = Color(0xFF0369A1),
                        onClick = onOpenWorksheets,
                        testTag = "quick_worksheets",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(
                        title = "ٹیسٹ و جائزہ",
                        subtitle = "30/50 نمبر اور کلید".withNumeralMode(mode),
                        icon = Icons.Filled.Assignment,
                        bgColor = Color(0xFFFCE7F3),
                        accentColor = Color(0xFF9D174D),
                        onClick = onOpenTests,
                        testTag = "quick_tests",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        title = "ٹیچر ڈیش بورڈ",
                        subtitle = "${uiState.students.size.formatNum(mode)} طلبہ • رپورٹ",
                        icon = Icons.Filled.Dashboard,
                        bgColor = Color(0xFFEDE9FE),
                        accentColor = Color(0xFF5B21B6),
                        onClick = onOpenTeacherDashboard,
                        testTag = "quick_teacher_dashboard",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // All 9 Core Syllabus Topics
        item {
            SectionTitle(
                title = "مکمل نصاب — 9 بنیادی موضوعات".withNumeralMode(mode),
                subtitle = "${grade.urduTitle} کی سطح پر سبق، مشق اور کوئز"
            )
        }

        item {
            val topics = MathTopic.entries
            val accentColors = listOf(
                Color(0xFF0E7C64), Color(0xFFD98A1C), Color(0xFF3B4FC4),
                Color(0xFF0D7490), Color(0xFFB45309), Color(0xFF0369A1),
                Color(0xFF15803D), Color(0xFF86198F), Color(0xFFBE123C)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                topics.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEachIndexed { colIdx, topic ->
                            val colorIdx = rowIdx * 2 + colIdx
                            val accent = accentColors.getOrElse(colorIdx) { EmeraldPrimary }
                            TopicGridCard(
                                topic = topic,
                                accentColor = accent,
                                numeralMode = mode,
                                onClick = { onOpenTopic(topic) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bgColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)),
        modifier = modifier
            .heightIn(min = 68.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF2F3E3B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TopicGridCard(
    topic: MathTopic,
    accentColor: Color,
    numeralMode: com.example.domain.model.NumeralMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = modifier
            .heightIn(min = 122.dp)
            .testTag("topic_card_${topic.id}")
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = topic.symbol.withNumeralMode(numeralMode),
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = topic.shortTitleUrdu,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = topic.subtitleUrdu.withNumeralMode(numeralMode),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
