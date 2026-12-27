package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.NumeralMode
import com.example.domain.model.formatNum
import com.example.domain.model.toUrduWords
import com.example.domain.model.withNumeralMode
import com.example.ui.components.SectionTitle
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronSecondary

@Composable
fun CountingLabScreen(
    numeralMode: NumeralMode,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var rangeStart by remember { mutableIntStateOf(1) }
    var skipStep by remember { mutableIntStateOf(1) }
    var backward by remember { mutableStateOf(false) }
    var filterParity by remember { mutableStateOf("ALL") } // ALL, EVEN, ODD
    var selectedNumber by remember { mutableIntStateOf(1) }
    var wordInput by remember { mutableStateOf("") }

    val rangePresets = listOf(
        "1–100" to 1,
        "101–200" to 101,
        "401–500" to 401,
        "901–1000" to 901,
        "1001–1100" to 1001
    )
    val skipOptions = listOf(1, 2, 3, 4, 5, 10, 20, 50, 100)

    val displayedNumbers = remember(rangeStart, skipStep, backward, filterParity) {
        val base = if (skipStep == 1) {
            (rangeStart until rangeStart + 100).toList()
        } else {
            generateSequence(rangeStart) { it + skipStep }.take(30).toList()
        }
        val parityFiltered = when (filterParity) {
            "EVEN" -> base.filter { it % 2 == 0 }
            "ODD" -> base.filter { it % 2 != 0 }
            else -> base
        }
        if (backward) parityFiltered.reversed() else parityFiltered
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "واپس")
                }
                SectionTitle(
                    title = "گنتی لیب (Counting)",
                    subtitle = "سیدھی، الٹی، چھلانگ والی گنتی، طاق/جفت اور الفاظ".withNumeralMode(numeralMode)
                )
            }
        }

        // Selected Number Inspector Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = selectedNumber.formatNum(numeralMode),
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = selectedNumber.toUrduWords(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SaffronContainer,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        InfoPill(
                            label = "پچھلا",
                            value = (selectedNumber - 1).coerceAtLeast(0).formatNum(numeralMode),
                            modifier = Modifier.weight(1f)
                        )
                        InfoPill(
                            label = "قسم",
                            value = if (selectedNumber % 2 == 0) "جفت" else "طاق",
                            modifier = Modifier.weight(1f)
                        )
                        InfoPill(
                            label = "اگلا",
                            value = (selectedNumber + 1).formatNum(numeralMode),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Range Presets
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("حد (Range) منتخب کریں:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    rangePresets.forEach { (label, start) ->
                        FilterChip(
                            selected = rangeStart == start,
                            onClick = { rangeStart = start },
                            label = { Text(label.withNumeralMode(numeralMode)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = { rangeStart = (rangeStart - 100).coerceAtLeast(1) }) {
                        Icon(Icons.Filled.NavigateNext, contentDescription = "پچھلا سو")
                    }
                    Text(
                        text = "${rangeStart.formatNum(numeralMode)} تا ${(rangeStart + 99).formatNum(numeralMode)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { rangeStart += 100 }) {
                        Icon(Icons.Filled.NavigateBefore, contentDescription = "اگلا سو")
                    }
                }
            }
        }

        // Skip Counting & Controls
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("چھلانگ (Skip Counting):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    skipOptions.forEach { step ->
                        FilterChip(
                            selected = skipStep == step,
                            onClick = { skipStep = step },
                            label = { Text(if (step == 1) "عام (1)".withNumeralMode(numeralMode) else "+${step.formatNum(numeralMode)}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronSecondary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    FilterChip(
                        selected = backward,
                        onClick = { backward = !backward },
                        label = { Text(if (backward) "الٹی گنتی ✓" else "الٹی گنتی") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("toggle_backward_counting")
                    )
                    FilterChip(
                        selected = filterParity == "ALL",
                        onClick = { filterParity = "ALL" },
                        label = { Text("سب") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = filterParity == "EVEN",
                        onClick = { filterParity = "EVEN" },
                        label = { Text("جفت (Even)") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = filterParity == "ODD",
                        onClick = { filterParity = "ODD" },
                        label = { Text("طاق (Odd)") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        // Interactive Counting Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                displayedNumbers.chunked(5).forEach { rowNums ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowNums.forEach { n ->
                            val isSelected = n == selectedNumber
                            val isEven = n % 2 == 0
                            val bg = when {
                                isSelected -> SaffronSecondary
                                isEven -> EmeraldContainer.copy(alpha = 0.75f)
                                else -> IndigoContainer.copy(alpha = 0.6f)
                            }
                            Surface(
                                onClick = { selectedNumber = n },
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(
                                    if (isSelected) 2.dp else 0.8.dp,
                                    if (isSelected) SaffronDark else Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = n.formatNum(numeralMode),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSelected) Color.White else if (isEven) EmeraldPrimary else IndigoTertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        repeat(5 - rowNums.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Number to Urdu Words Converter
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "عدد کو اردو الفاظ میں تبدیل کریں",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = wordInput,
                        onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) wordInput = it },
                        label = { Text("کوئی بھی عدد لکھیں (0 تا 99999)".withNumeralMode(numeralMode)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("number_words_input")
                    )
                    val parsed = wordInput.toIntOrNull()
                    if (parsed != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SaffronContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${parsed.formatNum(numeralMode)} = ${parsed.toUrduWords()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = SaffronDark,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.16f),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
            Text(value, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
