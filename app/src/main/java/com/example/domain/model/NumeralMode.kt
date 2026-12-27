package com.example.domain.model

enum class NumeralMode(val label: String, val shortSample: String) {
    WESTERN(label = "انگریزی ہندسے", shortSample = "123"),
    URDU(label = "اردو ہندسے", shortSample = "١٢٣");

    fun next(): NumeralMode = if (this == WESTERN) URDU else WESTERN
}

private val URDU_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

/**
 * Formats any text containing ASCII digits 0-9 into Urdu/Arabic-Indic digits or keeps ASCII digits.
 */
fun String.withNumeralMode(mode: NumeralMode): String {
    if (mode == NumeralMode.WESTERN) return this
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(URDU_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.formatNum(mode: NumeralMode): String = this.toString().withNumeralMode(mode)

fun Long.formatNum(mode: NumeralMode): String = this.toString().withNumeralMode(mode)

fun Double.formatDecimal(mode: NumeralMode, decimals: Int = 2): String {
    val raw = String.format(java.util.Locale.US, "%.${decimals}f", this)
        .trimEnd('0')
        .trimEnd('.')
    return raw.withNumeralMode(mode)
}

/**
 * Accurate Urdu number words table for 0..99 plus compositional hundreds/thousands.
 */
private val URDU_0_TO_99 = arrayOf(
    "صفر", "ایک", "دو", "تین", "چار", "پانچ", "چھ", "سات", "آٹھ", "نو",
    "دس", "گیارہ", "بارہ", "تیرہ", "چودہ", "پندرہ", "سولہ", "سترہ", "اٹھارہ", "انیس",
    "بیس", "اکیس", "بائیس", "تئیس", "چوبیس", "پچیس", "چھبیس", "ستائیس", "اٹھائیس", "انتیس",
    "تیس", "اکتیس", "بتیس", "تینتیس", "چونتیس", "پینتیس", "چھتیس", "سینتیس", "اڑتیس", "انتالیس",
    "چالیس", "اکتالیس", "بیالیس", "تینتالیس", "چوالیس", "پینتالیس", "چھیالیس", "سینتالیس", "اڑتالیس", "انچاس",
    "پچاس", "اکیاون", "باون", "ترپن", "چون", "پچپن", "چھپن", "ستاون", "اٹھاون", "انسٹھ",
    "ساٹھ", "اکسٹھ", "باسٹھ", "ترسٹھ", "چونسٹھ", "پینسٹھ", "چھیاسٹھ", "سڑسٹھ", "اڑسٹھ", "انہتر",
    "ستر", "اکہتر", "بہتر", "تہتر", "چوہتر", "پچہتر", "چھہتر", "ستتر", "اٹھتر", "اناسی",
    "اسی", "اکیاسی", "بیاسی", "تراسی", "چوراسی", "پچاسی", "چھیاسی", "ستاسی", "اٹھاسی", "نواسی",
    "نوے", "اکانوے", "بانوے", "ترانوے", "چورانوے", "پچانوے", "چھیانوے", "ستانوے", "اٹھانوے", "ننانوے"
)

fun Int.toUrduWords(): String {
    if (this < 0) return "منفی ${(-this).toUrduWords()}"
    if (this < 100) return URDU_0_TO_99[this]
    if (this < 1000) {
        val h = this / 100
        val rem = this % 100
        val head = "${URDU_0_TO_99[h]} سو"
        return if (rem == 0) head else "$head ${URDU_0_TO_99[rem]}"
    }
    if (this < 100_000) {
        val th = this / 1000
        val rem = this % 1000
        val head = "${th.toUrduWords()} ہزار"
        return if (rem == 0) head else "$head ${rem.toUrduWords()}"
    }
    return this.toString()
}
