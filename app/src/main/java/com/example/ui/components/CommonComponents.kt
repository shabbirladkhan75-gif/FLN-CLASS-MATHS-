package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.SwapHoriz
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathQuestion
import com.example.domain.model.NumeralMode
import com.example.domain.model.VisualKind
import com.example.domain.model.VisualSpec
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.gradeAccentColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NumeralToggleChip(
    mode: NumeralMode,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("numeral_mode_toggle")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.SwapHoriz,
                contentDescription = "ہندسوں کا انداز تبدیل کریں",
                tint = SaffronDark,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (mode == NumeralMode.WESTERN) "123 → ١٢٣" else "١٢٣ → 123",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GradeSelectorStrip(
    selectedGrade: GradeLevel,
    numeralMode: NumeralMode,
    onGradeSelected: (GradeLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GradeLevel.entries.forEach { grade ->
            val selected = grade == selectedGrade
            val accent = gradeAccentColor(grade.number)
            Surface(
                onClick = { onGradeSelected(grade) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) accent else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (selected) 0.dp else 1.2.dp,
                    color = if (selected) accent else accent.copy(alpha = 0.35f)
                ),
                shadowElevation = if (selected) 3.dp else 0.dp,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("grade_button_${grade.number}")
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "جماعت ${grade.number.formatNum(numeralMode)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color.White else accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = grade.urduOrdinal,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveStudentBanner(
    studentName: String?,
    grade: GradeLevel,
    numeralMode: NumeralMode,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onTap,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("active_student_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(EmeraldContainer)
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = "طالب علم",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = studentName ?: "کوئی طالب علم منتخب نہیں (عمومی مشق)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${grade.urduTitle} (${grade.levelLabel}) • تبدیل کرنے کے لیے دبائیں".withNumeralMode(numeralMode),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun VisualAidBox(
    visual: VisualSpec,
    numeralMode: NumeralMode,
    modifier: Modifier = Modifier
) {
    if (visual.kind == VisualKind.NONE) return
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            when (visual.kind) {
                VisualKind.CLOCK -> AnalogClockCanvas(
                    hour = visual.hour,
                    minute = visual.minute,
                    modifier = Modifier.size(156.dp)
                )
                VisualKind.FRACTION_BAR -> FractionBarCanvas(
                    numerator = visual.numerator,
                    denominator = visual.denominator,
                    numeralMode = numeralMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                )
                VisualKind.GEOMETRY_SHAPE -> GeometryShapeCanvas(
                    shapeName = visual.shapeName,
                    modifier = Modifier.size(144.dp)
                )
                VisualKind.MONEY_NOTES -> MoneyNotesRow(
                    amounts = visual.moneyAmounts,
                    numeralMode = numeralMode
                )
                VisualKind.NONE -> Unit
            }
        }
    }
}

@Composable
fun AnalogClockCanvas(
    hour: Int,
    minute: Int,
    modifier: Modifier = Modifier
) {
    val ringColor = EmeraldPrimary
    val handColor = Color(0xFF182A26)
    val accentColor = SaffronSecondary
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f - 8f

        drawCircle(color = Color.White, radius = radius, center = center)
        drawCircle(
            color = ringColor,
            radius = radius,
            center = center,
            style = Stroke(width = 7f)
        )

        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val inner = radius - if (i % 3 == 0) 18f else 11f
            val start = Offset(
                center.x + (inner * cos(angle)).toFloat(),
                center.y + (inner * sin(angle)).toFloat()
            )
            val end = Offset(
                center.x + ((radius - 4f) * cos(angle)).toFloat(),
                center.y + ((radius - 4f) * sin(angle)).toFloat()
            )
            drawLine(
                color = if (i % 3 == 0) ringColor else Color(0xFF6B7F7A),
                start = start,
                end = end,
                strokeWidth = if (i % 3 == 0) 5f else 2.5f
            )
        }

        // Hour hand
        val hourAngle = ((hour % 12) + minute / 60f) * 30f - 90f
        val hourRad = hourAngle * PI / 180.0
        drawLine(
            color = handColor,
            start = center,
            end = Offset(
                center.x + (radius * 0.52f * cos(hourRad)).toFloat(),
                center.y + (radius * 0.52f * sin(hourRad)).toFloat()
            ),
            strokeWidth = 7f
        )

        // Minute hand
        val minAngle = minute * 6f - 90f
        val minRad = minAngle * PI / 180.0
        drawLine(
            color = accentColor,
            start = center,
            end = Offset(
                center.x + (radius * 0.76f * cos(minRad)).toFloat(),
                center.y + (radius * 0.76f * sin(minRad)).toFloat()
            ),
            strokeWidth = 4.5f
        )

        drawCircle(color = ringColor, radius = 7f, center = center)
    }
}

@Composable
fun FractionBarCanvas(
    numerator: Int,
    denominator: Int,
    numeralMode: NumeralMode,
    modifier: Modifier = Modifier
) {
    val safeDen = denominator.coerceAtLeast(1)
    val safeNum = numerator.coerceIn(0, safeDen)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
        ) {
            val gap = 4f
            val totalGap = gap * (safeDen - 1)
            val partWidth = (size.width - totalGap) / safeDen
            for (i in 0 until safeDen) {
                val x = i * (partWidth + gap)
                val filled = i < safeNum
                drawRoundRect(
                    color = if (filled) EmeraldPrimary else Color.White,
                    topLeft = Offset(x, 0f),
                    size = Size(partWidth, size.height),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = if (filled) EmeraldPrimary else Color(0xFFB6C6C1),
                    topLeft = Offset(x, 0f),
                    size = Size(partWidth, size.height),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 3f)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${safeDen.formatNum(numeralMode)} میں سے ${safeNum.formatNum(numeralMode)} حصے رنگین ہیں",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun GeometryShapeCanvas(
    shapeName: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.14f
        when (shapeName.lowercase()) {
            "square" -> {
                drawRoundRect(
                    color = EmeraldPrimary.copy(alpha = 0.22f),
                    topLeft = Offset(pad, pad),
                    size = Size(w - 2 * pad, h - 2 * pad),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = EmeraldPrimary,
                    topLeft = Offset(pad, pad),
                    size = Size(w - 2 * pad, h - 2 * pad),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 6f)
                )
            }
            "rectangle" -> {
                val top = h * 0.24f
                val boxH = h * 0.52f
                drawRect(
                    color = Color(0xFF0D7490).copy(alpha = 0.22f),
                    topLeft = Offset(pad * 0.7f, top),
                    size = Size(w - pad * 1.4f, boxH)
                )
                drawRect(
                    color = Color(0xFF0D7490),
                    topLeft = Offset(pad * 0.7f, top),
                    size = Size(w - pad * 1.4f, boxH),
                    style = Stroke(width = 6f)
                )
            }
            "triangle" -> {
                val path = Path().apply {
                    moveTo(w / 2f, pad)
                    lineTo(w - pad, h - pad)
                    lineTo(pad, h - pad)
                    close()
                }
                drawPath(path, color = SaffronSecondary.copy(alpha = 0.25f))
                drawPath(path, color = SaffronSecondary, style = Stroke(width = 6f))
            }
            "circle" -> {
                val r = (w.coerceAtMost(h) / 2f) - pad
                drawCircle(color = IndigoTertiary.copy(alpha = 0.2f), radius = r)
                drawCircle(color = IndigoTertiary, radius = r, style = Stroke(width = 6f))
            }
            "cube" -> {
                val s = w * 0.48f
                val x0 = w * 0.18f
                val y0 = h * 0.34f
                val dx = w * 0.18f
                val dy = -h * 0.16f
                // Top face
                val top = Path().apply {
                    moveTo(x0, y0)
                    lineTo(x0 + dx, y0 + dy)
                    lineTo(x0 + s + dx, y0 + dy)
                    lineTo(x0 + s, y0)
                    close()
                }
                drawPath(top, color = Color(0xFF28A58B))
                // Right face
                val right = Path().apply {
                    moveTo(x0 + s, y0)
                    lineTo(x0 + s + dx, y0 + dy)
                    lineTo(x0 + s + dx, y0 + s + dy)
                    lineTo(x0 + s, y0 + s)
                    close()
                }
                drawPath(right, color = Color(0xFF0A5243))
                // Front face
                drawRect(color = EmeraldPrimary, topLeft = Offset(x0, y0), size = Size(s, s))
            }
            "cone" -> {
                val baseW = w * 0.6f
                val baseH = h * 0.18f
                val baseLeft = (w - baseW) / 2f
                val baseTop = h * 0.7f
                val tri = Path().apply {
                    moveTo(w / 2f, pad)
                    lineTo(baseLeft + baseW, baseTop + baseH / 2f)
                    lineTo(baseLeft, baseTop + baseH / 2f)
                    close()
                }
                drawPath(tri, color = SaffronSecondary)
                drawOval(
                    color = SaffronDark,
                    topLeft = Offset(baseLeft, baseTop),
                    size = Size(baseW, baseH)
                )
            }
            "cylinder" -> {
                val cylW = w * 0.56f
                val cylX = (w - cylW) / 2f
                val ovalH = h * 0.18f
                val topY = h * 0.18f
                val botY = h * 0.66f
                drawRect(color = Color(0xFFD96459), topLeft = Offset(cylX, topY + ovalH / 2f), size = Size(cylW, botY - topY))
                drawOval(color = Color(0xFFBA493E), topLeft = Offset(cylX, botY), size = Size(cylW, ovalH))
                drawOval(color = Color(0xFFEA867C), topLeft = Offset(cylX, topY), size = Size(cylW, ovalH))
            }
            else -> {
                val r = (w.coerceAtMost(h) / 2f) - pad
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF8191FF), IndigoTertiary, Color(0xFF1D2A8A)),
                        center = Offset(w * 0.36f, h * 0.34f),
                        radius = r * 1.4f
                    ),
                    radius = r
                )
            }
        }
    }
}

@Composable
fun MoneyNotesRow(
    amounts: List<Int>,
    numeralMode: NumeralMode
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        amounts.forEach { amt ->
            val bg = when {
                amt >= 200 -> Color(0xFFDD7A24)
                amt >= 100 -> Color(0xFF6B5B95)
                amt >= 50 -> Color(0xFF0E7C86)
                amt >= 20 -> Color(0xFF6B8E23)
                else -> Color(0xFF8C5A32)
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = bg,
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                shadowElevation = 2.dp
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "₹${amt.formatNum(numeralMode)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun QuizQuestionCard(
    question: MathQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    selectedIndex: Int?,
    numeralMode: NumeralMode,
    onOptionSelected: (Int) -> Unit,
    showExplanation: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldContainer
                ) {
                    Text(
                        text = "سوال ${questionNumber.formatNum(numeralMode)} از ${totalQuestions.formatNum(numeralMode)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnEmeraldContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${question.topic.shortTitleUrdu} • ${question.marks.formatNum(numeralMode)} نمبر",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = question.promptUrdu.withNumeralMode(numeralMode),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            question.expression?.let { expr ->
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SaffronContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, SaffronSecondary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = expr.withNumeralMode(numeralMode),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = SaffronDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 10.dp)
                    )
                }
            }

            if (question.visual.kind != VisualKind.NONE) {
                Spacer(modifier = Modifier.height(12.dp))
                VisualAidBox(visual = question.visual, numeralMode = numeralMode)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEachIndexed { idx, opt ->
                    val isSelected = selectedIndex == idx
                    val isCorrect = idx == question.correctIndex
                    val showResult = selectedIndex != null && showExplanation

                    val bg = when {
                        showResult && isCorrect -> SuccessContainer
                        showResult && isSelected && !isCorrect -> ErrorContainer
                        isSelected -> EmeraldContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    }
                    val borderColor = when {
                        showResult && isCorrect -> SuccessGreen
                        showResult && isSelected && !isCorrect -> ErrorCrimson
                        isSelected -> EmeraldPrimary
                        else -> MaterialTheme.colorScheme.outline
                    }
                    val textColor = when {
                        showResult && isCorrect -> SuccessGreen
                        showResult && isSelected && !isCorrect -> ErrorCrimson
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Surface(
                        onClick = { onOptionSelected(idx) },
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(if (isSelected || (showResult && isCorrect)) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = opt.withNumeralMode(numeralMode),
                                style = MaterialTheme.typography.titleMedium,
                                color = textColor,
                                fontWeight = if (isSelected || (showResult && isCorrect)) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (showResult && isCorrect) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "درست جواب",
                                    tint = SuccessGreen
                                )
                            } else if (showResult && isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "غلط جواب",
                                    tint = ErrorCrimson
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showExplanation && selectedIndex != null) {
                Column {
                    Spacer(modifier = Modifier.height(14.dp))
                    val wasCorrect = selectedIndex == question.correctIndex
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (wasCorrect) SuccessContainer.copy(alpha = 0.7f) else SaffronContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, if (wasCorrect) SuccessGreen.copy(alpha = 0.4f) else SaffronSecondary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = "وضاحت",
                                    tint = if (wasCorrect) SuccessGreen else SaffronDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (wasCorrect) "شاباش! درست جواب — آسان حل:" else "کوئی بات نہیں! سمجھ کر حل دیکھیں:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (wasCorrect) SuccessGreen else SaffronDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = question.explanationUrdu.withNumeralMode(numeralMode),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (question.workedStepsUrdu.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                question.workedStepsUrdu.forEachIndexed { sIdx, step ->
                                    Text(
                                        text = "${(sIdx + 1).formatNum(numeralMode)}. ${step.withNumeralMode(numeralMode)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
fun SectionTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        subtitle?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
