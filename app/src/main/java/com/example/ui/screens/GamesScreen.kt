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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.GradeLevel
import com.example.domain.model.NumeralMode
import com.example.domain.model.VisualKind
import com.example.domain.model.VisualSpec
import com.example.domain.model.formatNum
import com.example.domain.model.withNumeralMode
import com.example.ui.components.SectionTitle
import com.example.ui.components.VisualAidBox
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.SaffronContainer
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import kotlin.random.Random

@Composable
fun GamesScreen(
    selectedGrade: GradeLevel,
    numeralMode: NumeralMode,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableIntStateOf(0) } // 0=Odd/Even, 1=Fraction Match, 2=Shop Change
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var round by remember { mutableIntStateOf(0) }

    // Odd/Even State
    val oddEvenNum = remember(round, selectedGrade) { Random.nextInt(2, selectedGrade.maxCounting) }

    // Fraction Match State
    val fracPair = remember(round) {
        val den = listOf(2, 3, 4, 5, 6, 8).random()
        val num = Random.nextInt(1, den)
        num to den
    }
    val fracOptions = remember(fracPair) {
        val (n, d) = fracPair
        val set = linkedSetOf("$n/$d", "${(n + 1).coerceAtMost(d)}/$d", "$d/$n", "1/${d + 1}")
        while (set.size < 4) set.add("${Random.nextInt(1, 5)}/${Random.nextInt(5, 9)}")
        set.shuffled()
    }

    // Shopkeeper Change State
    val shopPaid = remember(round) { listOf(50, 100, 200).random() }
    val shopPrice = remember(round, shopPaid) { Random.nextInt(12, shopPaid - 5) }
    val shopChange = shopPaid - shopPrice
    val shopOptions = remember(shopChange) {
        val set = linkedSetOf(shopChange, shopChange + 5, (shopChange - 5).coerceAtLeast(1), shopChange + 10)
        set.shuffled()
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
                    title = "تعلیمی ریاضی کھیل",
                    subtitle = "تصویری سوالات اور کھیل کھیل میں مضبوط بنیاد"
                )
            }
        }

        // Score strip
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = SaffronContainer, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = SaffronDark)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "اسکور: ${score.formatNum(numeralMode)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SaffronDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "مسلسل درست: ${streak.formatNum(numeralMode)} ⭐",
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Game Tabs
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("طاق / جفت", "کسر میچ", "دکاندار").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activeGame == idx,
                        onClick = {
                            activeGame = idx
                            feedback = null
                            round++
                        },
                        label = { Text(label, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                }
            }
        }

        // Active Game Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(22.dp)
                ) {
                    when (activeGame) {
                        0 -> {
                            Text("بتائیں یہ عدد طاق ہے یا جفت؟", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = EmeraldContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = oddEvenNum.formatNum(numeralMode),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = {
                                        val ok = oddEvenNum % 2 == 0
                                        if (ok) { score += 10; streak++; feedback = "شاباش! ${oddEvenNum.formatNum(numeralMode)} جفت عدد ہے ✅" }
                                        else { streak = 0; feedback = "دوبارہ غور کریں: آخری ہندسہ ${(oddEvenNum % 10).formatNum(numeralMode)} ہے، یہ طاق ہے۔" }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                                ) {
                                    Text("جفت (Even)", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        val ok = oddEvenNum % 2 != 0
                                        if (ok) { score += 10; streak++; feedback = "بہت خوب! ${oddEvenNum.formatNum(numeralMode)} طاق عدد ہے ✅" }
                                        else { streak = 0; feedback = "دوبارہ غور کریں: آخری ہندسہ ${(oddEvenNum % 10).formatNum(numeralMode)} ہے، یہ جفت ہے۔" }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = IndigoTertiary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                                ) {
                                    Text("طاق (Odd)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        1 -> {
                            Text("رنگین حصے کی درست کسر چنیں:", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(14.dp))
                            VisualAidBox(
                                visual = VisualSpec(VisualKind.FRACTION_BAR, numerator = fracPair.first, denominator = fracPair.second),
                                numeralMode = numeralMode
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            fracOptions.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    pair.forEach { opt ->
                                        Button(
                                            onClick = {
                                                val ok = opt == "${fracPair.first}/${fracPair.second}"
                                                if (ok) { score += 10; streak++; feedback = "بالکل درست! کسر ${opt.withNumeralMode(numeralMode)} ✅" }
                                                else { streak = 0; feedback = "درست جواب ${fracPair.first.formatNum(numeralMode)}/${fracPair.second.formatNum(numeralMode)} ہے۔" }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = IndigoContainer, contentColor = IndigoTertiary),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                                        ) {
                                            Text(opt.withNumeralMode(numeralMode), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Text("بقایا رقم معلوم کریں (دکاندار کھیل):", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "گاہک نے دیے: ₹${shopPaid.formatNum(numeralMode)}  •  سامان کی قیمت: ₹${shopPrice.formatNum(numeralMode)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            VisualAidBox(
                                visual = VisualSpec(VisualKind.MONEY_NOTES, moneyAmounts = listOf(shopPaid)),
                                numeralMode = numeralMode
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            shopOptions.chunked(2).forEach { pair ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    pair.forEach { amt ->
                                        Button(
                                            onClick = {
                                                val ok = amt == shopChange
                                                if (ok) { score += 10; streak++; feedback = "بہت اچھا حساب! ₹${shopChange.formatNum(numeralMode)} واپس ملیں گے ✅" }
                                                else { streak = 0; feedback = "${shopPaid.formatNum(numeralMode)} − ${shopPrice.formatNum(numeralMode)} = ₹${shopChange.formatNum(numeralMode)}" }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SaffronContainer, contentColor = SaffronDark),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                                        ) {
                                            Text("₹${amt.formatNum(numeralMode)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    feedback?.let { msg ->
                        Spacer(modifier = Modifier.height(14.dp))
                        val isGood = msg.contains("✅")
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isGood) SuccessContainer else ErrorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msg,
                                color = if (isGood) SuccessGreen else ErrorCrimson,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            feedback = null
                            round++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronSecondary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("اگلا سوال", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
