package com.example.domain.generator

import com.example.domain.model.AssessmentType
import com.example.domain.model.GradeLevel
import com.example.domain.model.MathQuestion
import com.example.domain.model.MathTopic
import com.example.domain.model.VisualKind
import com.example.domain.model.VisualSpec
import com.example.domain.model.WeeklyWorksheet
import com.example.domain.model.WorksheetSection
import com.example.domain.model.toUrduWords
import kotlin.math.abs
import kotlin.random.Random

object MathQuestionGenerator {

    private fun makeOptions(correct: Int, rng: Random, spread: Int = 5, allowNegative: Boolean = false): Pair<List<String>, Int> {
        val set = linkedSetOf(correct)
        var attempts = 0
        while (set.size < 4 && attempts < 60) {
            attempts++
            val delta = rng.nextInt(1, spread + 1) * if (rng.nextBoolean()) 1 else -1
            val candidate = correct + delta
            if (allowNegative || candidate >= 0) {
                set.add(candidate)
            }
        }
        var fallback = correct + 1
        while (set.size < 4) {
            set.add(fallback++)
        }
        val list = set.shuffled(rng).map { it.toString() }
        return list to list.indexOf(correct.toString())
    }

    private fun makeStringOptions(correct: String, distractors: List<String>, rng: Random): Pair<List<String>, Int> {
        val pool = linkedSetOf(correct)
        for (d in distractors.shuffled(rng)) {
            if (pool.size < 4 && d.isNotBlank()) pool.add(d)
        }
        val list = pool.shuffled(rng)
        return list to list.indexOf(correct)
    }

    fun generateQuiz(topic: MathTopic, grade: GradeLevel, count: Int = grade.questionCountPerQuiz, seed: Int = Random.nextInt()): List<MathQuestion> {
        val rng = Random(seed)
        return List(count) { idx ->
            when (topic) {
                MathTopic.COUNTING -> countingQuestion(grade, idx, rng)
                MathTopic.TABLES -> tableQuestion(grade, idx, rng)
                MathTopic.OPERATIONS -> operationQuestion(grade, idx, rng)
                MathTopic.FRACTIONS_DECIMALS -> fractionDecimalQuestion(grade, idx, rng)
                MathTopic.MEASUREMENT -> measurementQuestion(grade, idx, rng)
                MathTopic.TIME_CALENDAR -> timeQuestion(grade, idx, rng)
                MathTopic.MONEY -> moneyQuestion(grade, idx, rng)
                MathTopic.GEOMETRY -> geometryQuestion(grade, idx, rng)
                MathTopic.WORD_PROBLEMS -> wordProblemQuestion(grade, idx, rng)
            }
        }
    }

    fun generateWeeklyWorksheet(grade: GradeLevel, weekNumber: Int): WeeklyWorksheet {
        val rng = Random(grade.number * 1000 + weekNumber * 37)
        val counting = List(10) { i -> countingQuestion(grade, i, rng).copy(subSectionUrdu = "گنتی") }
        val tables = List(10) { i -> tableQuestion(grade, i, rng).copy(subSectionUrdu = "پہاڑے") }
        val addition = List(5) { i -> additionQuestion(grade, i, rng).copy(subSectionUrdu = "جمع") }
        val subtraction = List(5) { i -> subtractionQuestion(grade, i, rng).copy(subSectionUrdu = "تفریق") }
        val multiplication = List(5) { i -> multiplicationQuestion(grade, i, rng).copy(subSectionUrdu = "ضرب") }
        val division = List(5) { i -> divisionQuestion(grade, i, rng).copy(subSectionUrdu = "تقسیم") }
        val fractions = List(4) { i -> fractionDecimalQuestion(grade, i, rng).copy(subSectionUrdu = "کسر و اعشاریہ") }
        val measureTime = listOf(
            measurementQuestion(grade, 0, rng),
            measurementQuestion(grade, 1, rng),
            timeQuestion(grade, 0, rng),
            timeQuestion(grade, 1, rng)
        )
        val geometry = List(4) { i -> geometryQuestion(grade, i, rng).copy(subSectionUrdu = "جیومیٹری") }
        val wordProblems = List(5) { i -> wordProblemQuestion(grade, i, rng).copy(subSectionUrdu = "لفظی مسائل") }

        return WeeklyWorksheet(
            grade = grade,
            weekNumber = weekNumber,
            titleUrdu = "ہفتہ $weekNumber ورک شیٹ — ${grade.urduTitle}",
            sections = listOf(
                WorksheetSection("1۔ گنتی کے سوالات (10)", "ہر سوال کا درست جواب منتخب کریں یا لکھیں۔", counting),
                WorksheetSection("2۔ پہاڑوں کے سوالات (10)", "سیدھے، الٹے اور خالی جگہ والے پہاڑے حل کریں۔", tables),
                WorksheetSection("3۔ جمع کے سوالات (5)", "حاصل کا خاص خیال رکھ کر جمع کریں۔", addition),
                WorksheetSection("4۔ تفریق کے سوالات (5)", "ادھار لے کر یا سادہ طریقے سے تفریق کریں۔", subtraction),
                WorksheetSection("5۔ ضرب کے سوالات (5)", "پہاڑوں اور درست طریقے سے ضرب دیں۔", multiplication),
                WorksheetSection("6۔ تقسیم کے سوالات (5)", "خارج قسمت اور باقی معلوم کریں۔", division),
                WorksheetSection("7۔ کسر اور اعشاریہ (4)", "نصف، تہائی، چوتھائی، موازنہ اور اعشاریہ حل کریں۔", fractions),
                WorksheetSection("8۔ پیمائش اور وقت (4)", "اکائیوں کی تبدیلی اور گھڑی کا وقت بتائیں۔", measureTime),
                WorksheetSection("9۔ جیومیٹری (4)", "2D/3D شکلیں، زاویے، محیط اور رقبہ پہچانیں۔", geometry),
                WorksheetSection("10۔ لفظی مسائل (5)", "سوال غور سے پڑھیں اور مراحل کے ساتھ حل کریں۔", wordProblems)
            )
        )
    }

    fun generateAssessment(type: AssessmentType, grade: GradeLevel, seed: Int = Random.nextInt()): List<MathQuestion> {
        val rng = Random(seed)
        val marksPerQuestion = when (type) {
            AssessmentType.DAILY_MINI -> 1
            AssessmentType.WEEKLY_30 -> 2
            AssessmentType.MONTHLY_50 -> 2
            AssessmentType.QUARTERLY_FLN -> 2
        }
        val topics = MathTopic.entries
        return List(type.questionCount) { idx ->
            val topic = topics[idx % topics.size]
            val q = when (topic) {
                MathTopic.COUNTING -> countingQuestion(grade, idx, rng)
                MathTopic.TABLES -> tableQuestion(grade, idx, rng)
                MathTopic.OPERATIONS -> operationQuestion(grade, idx, rng)
                MathTopic.FRACTIONS_DECIMALS -> fractionDecimalQuestion(grade, idx, rng)
                MathTopic.MEASUREMENT -> measurementQuestion(grade, idx, rng)
                MathTopic.TIME_CALENDAR -> timeQuestion(grade, idx, rng)
                MathTopic.MONEY -> moneyQuestion(grade, idx, rng)
                MathTopic.GEOMETRY -> geometryQuestion(grade, idx, rng)
                MathTopic.WORD_PROBLEMS -> wordProblemQuestion(grade, idx, rng)
            }
            q.copy(id = "${type.id}_${idx}_${rng.nextInt(999)}", marks = marksPerQuestion)
        }
    }

    private fun countingQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "cnt_${idx}_${rng.nextInt(10000)}"
        val max = grade.maxCounting
        return when (idx % 7) {
            0 -> {
                val n = rng.nextInt(2, max)
                val (opts, ci) = makeOptions(n + 1, rng, spread = 4)
                MathQuestion(
                    id = id,
                    topic = MathTopic.COUNTING,
                    promptUrdu = "عدد $n کے فوراً بعد (اگلا عدد) کون سا آتا ہے؟",
                    expression = "$n → ؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "اگلا عدد معلوم کرنے کے لیے 1 جمع کرتے ہیں: $n + 1 = ${n + 1}۔",
                    workedStepsUrdu = listOf("دیا گیا عدد: $n", "1 جمع کریں: $n + 1", "جواب: ${n + 1}")
                )
            }
            1 -> {
                val n = rng.nextInt(3, max)
                val (opts, ci) = makeOptions(n - 1, rng, spread = 4)
                MathQuestion(
                    id = id,
                    topic = MathTopic.COUNTING,
                    promptUrdu = "عدد $n سے فوراً پہلے (پچھلا عدد) کون سا آتا ہے؟",
                    expression = "؟ ← $n",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "پچھلا عدد معلوم کرنے کے لیے 1 گھٹاتے ہیں: $n − 1 = ${n - 1}۔",
                    workedStepsUrdu = listOf("دیا گیا عدد: $n", "1 گھٹائیں: $n − 1", "جواب: ${n - 1}")
                )
            }
            2 -> {
                val step = listOf(2, 3, 4, 5, 10, 20, 50, 100)
                    .filter { it <= max / 5 }
                    .random(rng)
                val start = rng.nextInt(1, 10) * step
                val ans = start + step * 2
                val (opts, ci) = makeOptions(ans, rng, spread = step.coerceAtLeast(3))
                MathQuestion(
                    id = id,
                    topic = MathTopic.COUNTING,
                    promptUrdu = "$step ، $step کی گنتی میں خالی جگہ پر کیا آئے گا؟",
                    expression = "$start , ${start + step} , ؟ , ${start + step * 3}",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "ہر قدم میں $step جمع ہو رہا ہے: ${start + step} + $step = $ans۔"
                )
            }
            3 -> {
                val n = rng.nextInt(10, max)
                val isEven = n % 2 == 0
                val correct = if (isEven) "جفت عدد (Even)" else "طاق عدد (Odd)"
                val (opts, ci) = makeStringOptions(
                    correct,
                    listOf(
                        if (isEven) "طاق عدد (Odd)" else "جفت عدد (Even)",
                        "صفر عدد",
                        "منفی عدد"
                    ),
                    rng
                )
                MathQuestion(
                    id = id,
                    topic = MathTopic.COUNTING,
                    promptUrdu = "عدد $n کی پہچان کریں: یہ طاق ہے یا جفت؟",
                    expression = "$n",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "آخری ہندسہ ${n % 10} ہے۔ ${if (isEven) "یہ 2 سے پورا تقسیم ہوتا ہے اس لیے جفت ہے۔" else "یہ 2 سے پورا تقسیم نہیں ہوتا اس لیے طاق ہے۔"}"
                )
            }
            4 -> {
                val a = rng.nextInt(5, max)
                val b = (a + rng.nextInt(1, 40) * if (rng.nextBoolean()) 1 else -1).coerceIn(1, max)
                val safeB = if (b == a) a + 7 else b
                val biggest = maxOf(a, safeB)
                val (opts, ci) = makeStringOptions(
                    biggest.toString(),
                    listOf(minOf(a, safeB).toString(), (a + safeB).toString(), abs(a - safeB).toString()),
                    rng
                )
                MathQuestion(
                    id = id,
                    topic = MathTopic.COUNTING,
                    promptUrdu = "$a اور $safeB میں سے بڑا عدد کون سا ہے؟",
                    expression = "$a  اور  $safeB",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "موازنہ کرنے پر $biggest > ${minOf(a, safeB)}، لہٰذا $biggest بڑا ہے۔"
                )
            }
            5 -> {
                val n = rng.nextInt(10, max.coerceAtMost(999))
                val correct = n.toUrduWords()
                val d1 = (n + 1).toUrduWords()
                val d2 = (n - 1).coerceAtLeast(1).toUrduWords()
                val d3 = (n + 10).toUrduWords()
                val (opts, ci) = makeStringOptions(correct, listOf(d1, d2, d3), rng)
                MathQuestion(
                    id = id,
                    topic = MathTopic.COUNTING,
                    promptUrdu = "عدد $n کو اردو الفاظ میں کیسے لکھیں گے؟",
                    expression = "$n",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "مقامی قیمت کے مطابق $n کو '$correct' لکھا جاتا ہے۔"
                )
            }
            else -> {
                val n = rng.nextInt(12, max)
                val ans = n - 1
                val (opts, ci) = makeOptions(ans, rng, spread = 4)
                MathQuestion(
                    id = id,
                    topic = MathTopic.COUNTING,
                    promptUrdu = "الٹی گنتی میں $n کے بعد کون سا عدد آئے گا؟",
                    expression = "${n + 1} , $n , ؟ , ${n - 2}",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "الٹی گنتی میں ہر بار 1 کم کرتے ہیں: $n − 1 = $ans۔"
                )
            }
        }
    }

    private fun tableQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "tbl_${idx}_${rng.nextInt(10000)}"
        val t = rng.nextInt(2, grade.maxTable + 1)
        val m = rng.nextInt(2, 11)
        val prod = t * m
        return when (idx % 4) {
            0 -> {
                val (opts, ci) = makeOptions(prod, rng, spread = t.coerceAtLeast(4))
                MathQuestion(
                    id = id,
                    topic = MathTopic.TABLES,
                    promptUrdu = "$t کا پہاڑہ: $t × $m کتنا ہوتا ہے؟",
                    expression = "$t × $m = ؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "$t کو $m بار جمع کرنے یا پہاڑہ پڑھنے سے $prod حاصل ہوتا ہے۔"
                )
            }
            1 -> {
                val (opts, ci) = makeOptions(m, rng, spread = 3)
                MathQuestion(
                    id = id,
                    topic = MathTopic.TABLES,
                    promptUrdu = "خالی جگہ پُر کریں (الٹا پہاڑہ):",
                    expression = "$t × [ ؟ ] = $prod",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "$t کا پہاڑہ $prod آنے تک پڑھیں: $t × $m = $prod۔ لہٰذا جواب $m ہے۔"
                )
            }
            2 -> {
                val (opts, ci) = makeOptions(m, rng, spread = 3)
                MathQuestion(
                    id = id,
                    topic = MathTopic.TABLES,
                    promptUrdu = "پہاڑے کی مدد سے تقسیم حل کریں:",
                    expression = "$prod ÷ $t = ؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "کیونکہ $t × $m = $prod، اس لیے $prod ÷ $t = $m ہوگا۔"
                )
            }
            else -> {
                val (opts, ci) = makeOptions(t, rng, spread = 4)
                MathQuestion(
                    id = id,
                    topic = MathTopic.TABLES,
                    promptUrdu = "کس عدد کو $m سے ضرب دیں کہ جواب $prod آئے؟",
                    expression = "[ ؟ ] × $m = $prod",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "$prod کو $m سے تقسیم کریں یا $m کا پہاڑہ پڑھیں: $t × $m = $prod۔"
                )
            }
        }
    }

    private fun operationQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion = when (idx % 4) {
        0 -> additionQuestion(grade, idx, rng)
        1 -> subtractionQuestion(grade, idx, rng)
        2 -> multiplicationQuestion(grade, idx, rng)
        else -> divisionQuestion(grade, idx, rng)
    }

    fun additionQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "add_${idx}_${rng.nextInt(10000)}"
        val maxVal = when (grade.addMaxDigits) {
            2 -> 99
            3 -> 999
            4 -> 4999
            else -> 19999
        }
        val minVal = when (grade.addMaxDigits) {
            2 -> 10
            3 -> 100
            4 -> 1000
            else -> 2000
        }
        val a = rng.nextInt(minVal, maxVal)
        val b = rng.nextInt(minVal / 2, maxVal / 2)
        val ans = a + b
        val (opts, ci) = makeOptions(ans, rng, spread = (minVal / 2).coerceAtLeast(6))
        val onesSum = (a % 10) + (b % 10)
        val carryNote = if (onesSum >= 10) "حاصل 1 اگلے کالم میں گیا۔" else "بغیر حاصل کے سادہ جمع۔"
        return MathQuestion(
            id = id,
            topic = MathTopic.OPERATIONS,
            promptUrdu = "جمع کریں:",
            expression = "$a + $b = ؟",
            options = opts,
            correctIndex = ci,
            explanationUrdu = "اکائی کی طرف سے جمع شروع کریں۔ $onesSum پر $carryNote درست جواب $ans ہے۔",
            workedStepsUrdu = listOf(
                "اکائی: ${a % 10} + ${b % 10} = $onesSum",
                carryNote,
                "مکمل جوڑ: $a + $b = $ans"
            ),
            subSectionUrdu = "جمع"
        )
    }

    fun subtractionQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "sub_${idx}_${rng.nextInt(10000)}"
        val maxVal = when (grade.addMaxDigits) {
            2 -> 99
            3 -> 999
            4 -> 4999
            else -> 19999
        }
        val minVal = when (grade.addMaxDigits) {
            2 -> 20
            3 -> 150
            4 -> 1200
            else -> 3000
        }
        val a = rng.nextInt(minVal, maxVal)
        val b = rng.nextInt(minVal / 4, a - 1)
        val ans = a - b
        val borrowNote = if ((a % 10) < (b % 10)) "دہائی سے 1 ادھار لینا پڑا۔" else "بغیر ادھار کے تفریق۔"
        val (opts, ci) = makeOptions(ans, rng, spread = (minVal / 3).coerceAtLeast(5))
        return MathQuestion(
            id = id,
            topic = MathTopic.OPERATIONS,
            promptUrdu = "تفریق کریں:",
            expression = "$a − $b = ؟",
            options = opts,
            correctIndex = ci,
            explanationUrdu = "$a میں سے $b گھٹائیں۔ $borrowNote جواب $ans ہے۔",
            workedStepsUrdu = listOf(
                "بڑا عدد اوپر لکھیں: $a",
                "چھوٹا عدد نیچے لکھیں: $b",
                borrowNote,
                "فرق: $ans"
            ),
            subSectionUrdu = "تفریق"
        )
    }

    fun multiplicationQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "mul_${idx}_${rng.nextInt(10000)}"
        val a = rng.nextInt(6, grade.mulMaxFactor + 10)
        val b = rng.nextInt(2, if (grade.number <= 4) 10 else 16)
        val ans = a * b
        val (opts, ci) = makeOptions(ans, rng, spread = (b * 2).coerceAtLeast(8))
        return MathQuestion(
            id = id,
            topic = MathTopic.OPERATIONS,
            promptUrdu = "ضرب دیں:",
            expression = "$a × $b = ؟",
            options = opts,
            correctIndex = ci,
            explanationUrdu = "$a × $b کو دو حصوں میں کریں: (${(a / 10) * 10} × $b) + (${a % 10} × $b) = ${(a / 10) * 10 * b} + ${(a % 10) * b} = $ans۔",
            workedStepsUrdu = listOf(
                "دہائی سے ضرب: ${(a / 10) * 10} × $b = ${(a / 10) * 10 * b}",
                "اکائی سے ضرب: ${a % 10} × $b = ${(a % 10) * b}",
                "دونوں کو جمع کریں: $ans"
            ),
            subSectionUrdu = "ضرب"
        )
    }

    fun divisionQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "div_${idx}_${rng.nextInt(10000)}"
        val divisor = rng.nextInt(2, grade.divMaxDivisor + 1)
        val quotient = rng.nextInt(2, 13)
        val hasRemainder = idx % 2 == 1 && grade.number >= 4
        val remainder = if (hasRemainder) rng.nextInt(1, divisor) else 0
        val dividend = divisor * quotient + remainder
        return if (!hasRemainder) {
            val (opts, ci) = makeOptions(quotient, rng, spread = 4)
            MathQuestion(
                id = id,
                topic = MathTopic.OPERATIONS,
                promptUrdu = "تقسیم کریں:",
                expression = "$dividend ÷ $divisor = ؟",
                options = opts,
                correctIndex = ci,
                explanationUrdu = "$divisor × $quotient = $dividend، اس لیے خارج قسمت $quotient ہے اور باقی صفر۔",
                workedStepsUrdu = listOf(
                    "$divisor کا پہاڑہ پڑھیں",
                    "$divisor × $quotient = $dividend",
                    "جواب: $quotient (باقی 0)"
                ),
                subSectionUrdu = "تقسیم"
            )
        } else {
            val correct = "ق=$quotient، ب=$remainder"
            val (opts, ci) = makeStringOptions(
                correct,
                listOf(
                    "ق=${quotient + 1}، ب=$remainder",
                    "ق=$quotient، ب=${(remainder + 1) % divisor}",
                    "ق=${(quotient - 1).coerceAtLeast(1)}، ب=$remainder"
                ),
                rng
            )
            MathQuestion(
                id = id,
                topic = MathTopic.OPERATIONS,
                promptUrdu = "باقی کے ساتھ تقسیم کریں (خارج قسمت 'ق' اور باقی 'ب'):",
                expression = "$dividend ÷ $divisor = ؟",
                options = opts,
                correctIndex = ci,
                explanationUrdu = "$divisor × $quotient = ${divisor * quotient}۔ $dividend − ${divisor * quotient} = $remainder باقی بچا۔",
                workedStepsUrdu = listOf(
                    "قریبی حاصل ضرب: $divisor × $quotient = ${divisor * quotient}",
                    "باقی نکالیں: $dividend − ${divisor * quotient} = $remainder",
                    "جواب: خارج قسمت = $quotient، باقی = $remainder"
                ),
                subSectionUrdu = "تقسیم"
            )
        }
    }

    private fun fractionDecimalQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "frc_${idx}_${rng.nextInt(10000)}"
        return when (idx % 4) {
            0 -> {
                val den = listOf(2, 3, 4, 5, 6, 8).random(rng)
                val num = rng.nextInt(1, den)
                val correct = "$num/$den"
                val (opts, ci) = makeStringOptions(
                    correct,
                    listOf("${(num + 1).coerceAtMost(den)}/$den", "$den/$num", "1/${den + 1}"),
                    rng
                )
                MathQuestion(
                    id = id,
                    topic = MathTopic.FRACTIONS_DECIMALS,
                    promptUrdu = "تصویر میں رنگین حصہ کون سی کسر ظاہر کرتا ہے؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "کل برابر حصے $den ہیں اور ان میں سے $num رنگے ہوئے ہیں۔ اس لیے کسر $num/$den ہے۔",
                    visual = VisualSpec(VisualKind.FRACTION_BAR, numerator = num, denominator = den)
                )
            }
            1 -> {
                val den = listOf(4, 5, 6, 8, 10).random(rng)
                val a = rng.nextInt(1, den - 1)
                val b = rng.nextInt(1, den - a + 1)
                val correct = "${a + b}/$den"
                val (opts, ci) = makeStringOptions(
                    correct,
                    listOf("${(a + b + 1).coerceAtMost(den + 1)}/$den", "${(a + b - 1).coerceAtLeast(1)}/$den", "${a + b}/${den * 2}"),
                    rng
                )
                MathQuestion(
                    id = id,
                    topic = MathTopic.FRACTIONS_DECIMALS,
                    promptUrdu = "کسروں کو جمع کریں:",
                    expression = "$a/$den + $b/$den = ؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "نسب نما ($den) ایک جیسا ہے، صرف شمار کنندہ جمع کریں: $a + $b = ${a + b}، جواب $correct۔"
                )
            }
            2 -> {
                val aTenths = rng.nextInt(11, if (grade.number <= 4) 45 else 95)
                val bTenths = rng.nextInt(5, 35)
                val sum = aTenths + bTenths
                val correct = "${sum / 10}.${sum % 10}"
                val (opts, ci) = makeStringOptions(
                    correct,
                    listOf(
                        "${(sum + 1) / 10}.${(sum + 1) % 10}",
                        "${(sum + 10) / 10}.${(sum + 10) % 10}",
                        "${(sum - 1) / 10}.${(sum - 1) % 10}"
                    ),
                    rng
                )
                MathQuestion(
                    id = id,
                    topic = MathTopic.FRACTIONS_DECIMALS,
                    promptUrdu = "اعشاری اعداد کو جمع کریں:",
                    expression = "${aTenths / 10}.${aTenths % 10} + ${bTenths / 10}.${bTenths % 10} = ؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "اعشاریہ کے نیچے اعشاریہ رکھ کر جمع کرنے پر $correct حاصل ہوتا ہے۔"
                )
            }
            else -> {
                val pairs = listOf(
                    Triple("1/2 (نصف)", "50%", "0.5"),
                    Triple("1/4 (چوتھائی)", "25%", "0.25"),
                    Triple("3/4 (تین چوتھائی)", "75%", "0.75"),
                    Triple("1/5 (پانچواں حصہ)", "20%", "0.2")
                )
                val pick = pairs.random(rng)
                val others = pairs.filter { it != pick }.map { it.third }
                val (opts, ci) = makeStringOptions(pick.third, others, rng)
                MathQuestion(
                    id = id,
                    topic = MathTopic.FRACTIONS_DECIMALS,
                    promptUrdu = "کسر ${pick.first} کو اعشاریہ میں کیسے لکھیں گے؟",
                    expression = "${pick.first} = ؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "شمار کنندہ کو نسب نما سے تقسیم کرنے پر اعشاریہ ${pick.third} ملتا ہے۔"
                )
            }
        }
    }

    private fun measurementQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "msr_${idx}_${rng.nextInt(10000)}"
        return when (idx % 4) {
            0 -> {
                val m = rng.nextInt(2, if (grade.number <= 4) 10 else 25)
                val ans = m * 100
                val (opts, ci) = makeOptions(ans, rng, spread = 100)
                MathQuestion(
                    id = id,
                    topic = MathTopic.MEASUREMENT,
                    promptUrdu = "$m میٹر کتنے سینٹی میٹر (cm) کے برابر ہے؟",
                    expression = "$m m = ؟ cm",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "1 میٹر = 100 سینٹی میٹر۔ اس لیے $m × 100 = $ans cm۔"
                )
            }
            1 -> {
                val kg = rng.nextInt(1, 9)
                val ans = kg * 1000
                val (opts, ci) = makeOptions(ans, rng, spread = 500)
                MathQuestion(
                    id = id,
                    topic = MathTopic.MEASUREMENT,
                    promptUrdu = "$kg کلوگرام (kg) کتنے گرام (g) ہوتے ہیں؟",
                    expression = "$kg kg = ؟ g",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "1 کلوگرام = 1000 گرام۔ لہٰذا $kg × 1000 = $ans g۔"
                )
            }
            2 -> {
                val l = rng.nextInt(2, 8)
                val ans = l * 1000
                val (opts, ci) = makeOptions(ans, rng, spread = 500)
                MathQuestion(
                    id = id,
                    topic = MathTopic.MEASUREMENT,
                    promptUrdu = "$l لیٹر (L) میں کتنے ملی لیٹر (mL) ہوتے ہیں؟",
                    expression = "$l L = ؟ mL",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "1 لیٹر = 1000 ملی لیٹر۔ لہٰذا $l × 1000 = $ans mL۔"
                )
            }
            else -> {
                val cm = rng.nextInt(3, 18)
                val ans = cm * 10
                val (opts, ci) = makeOptions(ans, rng, spread = 10)
                MathQuestion(
                    id = id,
                    topic = MathTopic.MEASUREMENT,
                    promptUrdu = "$cm سینٹی میٹر (cm) کتنے ملی میٹر (mm) کے برابر ہے؟",
                    expression = "$cm cm = ؟ mm",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "1 سینٹی میٹر = 10 ملی میٹر۔ اس لیے $cm × 10 = $ans mm۔"
                )
            }
        }
    }

    private fun timeQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "tim_${idx}_${rng.nextInt(10000)}"
        return when (idx % 4) {
            0 -> {
                val hour = rng.nextInt(1, 13)
                val minute = listOf(0, 15, 30, 45).random(rng)
                val correct = String.format(java.util.Locale.US, "%d:%02d", hour, minute)
                val distractors = listOf(
                    String.format(java.util.Locale.US, "%d:%02d", (hour % 12) + 1, minute),
                    String.format(java.util.Locale.US, "%d:%02d", hour, (minute + 15) % 60),
                    String.format(java.util.Locale.US, "%d:%02d", ((hour + 1) % 12) + 1, (minute + 30) % 60)
                )
                val (opts, ci) = makeStringOptions(correct, distractors, rng)
                MathQuestion(
                    id = id,
                    topic = MathTopic.TIME_CALENDAR,
                    promptUrdu = "گھڑی کو دیکھ کر بتائیں کہ کیا وقت ہوا ہے؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "چھوٹی سوئی $hour پر اور بڑی سوئی ${if (minute == 0) 12 else minute / 5} پر ہے، لہٰذا وقت $correct ہے۔",
                    visual = VisualSpec(VisualKind.CLOCK, hour = hour, minute = minute)
                )
            }
            1 -> {
                val hours = rng.nextInt(2, 6)
                val ans = hours * 60
                val (opts, ci) = makeOptions(ans, rng, spread = 30)
                MathQuestion(
                    id = id,
                    topic = MathTopic.TIME_CALENDAR,
                    promptUrdu = "$hours گھنٹے میں کتنے منٹ ہوتے ہیں؟",
                    expression = "$hours گھنٹے = ؟ منٹ",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "1 گھنٹہ = 60 منٹ، لہٰذا $hours × 60 = $ans منٹ۔"
                )
            }
            2 -> {
                val pmHour = rng.nextInt(1, 10)
                val ans = "${pmHour + 12}:00"
                val (opts, ci) = makeStringOptions(
                    ans,
                    listOf("${pmHour + 10}:00", "${pmHour + 13}:00", "$pmHour:00"),
                    rng
                )
                MathQuestion(
                    id = id,
                    topic = MathTopic.TIME_CALENDAR,
                    promptUrdu = "شام $pmHour:00 بجے کو 24 گھنٹے کے نظام میں کیا لکھیں گے؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "دوپہر 12 کے بعد 12 جمع کریں: $pmHour + 12 = ${pmHour + 12} → $ans۔"
                )
            }
            else -> {
                val weeks = rng.nextInt(2, 9)
                val ans = weeks * 7
                val (opts, ci) = makeOptions(ans, rng, spread = 7)
                MathQuestion(
                    id = id,
                    topic = MathTopic.TIME_CALENDAR,
                    promptUrdu = "$weeks ہفتوں میں کل کتنے دن ہوتے ہیں؟",
                    expression = "$weeks × 7 = ؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "1 ہفتے میں 7 دن ہوتے ہیں۔ اس لیے $weeks × 7 = $ans دن۔"
                )
            }
        }
    }

    private fun moneyQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "mny_${idx}_${rng.nextInt(10000)}"
        return when (idx % 3) {
            0 -> {
                val notes = listOf(10, 20, 50, 100, 200)
                val pick = List(rng.nextInt(2, 5)) { notes.random(rng) }.sortedDescending()
                val sum = pick.sum()
                val (opts, ci) = makeOptions(sum, rng, spread = 20)
                MathQuestion(
                    id = id,
                    topic = MathTopic.MONEY,
                    promptUrdu = "تصویر میں دیے گئے نوٹوں کی کل رقم کتنی ہے؟",
                    options = opts.map { "₹$it" },
                    correctIndex = ci,
                    explanationUrdu = "تمام نوٹوں کو جمع کریں: ${pick.joinToString(" + ")} = ₹$sum۔",
                    visual = VisualSpec(VisualKind.MONEY_NOTES, moneyAmounts = pick)
                )
            }
            1 -> {
                val paid = listOf(100, 200, 500).random(rng)
                val price = rng.nextInt(25, paid - 10)
                val change = paid - price
                val (opts, ci) = makeOptions(change, rng, spread = 15)
                MathQuestion(
                    id = id,
                    topic = MathTopic.MONEY,
                    promptUrdu = "آپ نے دکاندار کو ₹$paid دیے اور ₹$price کا سامان لیا۔ کتنے روپے واپس ملیں گے؟",
                    expression = "$paid − $price = ؟",
                    options = opts.map { "₹$it" },
                    correctIndex = ci,
                    explanationUrdu = "بقایا رقم = دی گئی رقم − کل قیمت = $paid − $price = ₹$change۔"
                )
            }
            else -> {
                val itemPrice = rng.nextInt(12, if (grade.number <= 4) 35 else 85)
                val qty = rng.nextInt(2, 7)
                val total = itemPrice * qty
                val (opts, ci) = makeOptions(total, rng, spread = 12)
                MathQuestion(
                    id = id,
                    topic = MathTopic.MONEY,
                    promptUrdu = "ایک کاپی کی قیمت ₹$itemPrice ہے۔ ایسی $qty کاپیوں کی کل قیمت کیا ہوگی؟",
                    expression = "$itemPrice × $qty = ؟",
                    options = opts.map { "₹$it" },
                    correctIndex = ci,
                    explanationUrdu = "کل قیمت = فی کاپی قیمت × تعداد = $itemPrice × $qty = ₹$total۔"
                )
            }
        }
    }

    private fun geometryQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "geo_${idx}_${rng.nextInt(10000)}"
        val shapes = listOf(
            Triple("square", "مربع (Square)", "4 برابر ضلعے اور 4 قائمہ زاویے ہوتے ہیں۔"),
            Triple("rectangle", "مستطیل (Rectangle)", "آمنے سامنے کے ضلعے برابر ہوتے ہیں۔"),
            Triple("triangle", "مثلث (Triangle)", "اس کے 3 ضلعے اور 3 کونے ہوتے ہیں۔"),
            Triple("circle", "دائرہ (Circle)", "یہ مکمل گول شکل ہے اور اس کا کوئی سیدھا ضلع نہیں۔"),
            Triple("cube", "مکعب (Cube)", "6 برابر چوکور سطحیں ہوتی ہیں جیسے پانسہ۔"),
            Triple("cone", "مخروط (Cone)", "نیچے گول اور اوپر نوکیلا جیسے آئس کریم کون۔"),
            Triple("cylinder", "استوانہ (Cylinder)", "2 گول سرے اور ایک خمیدہ سطح جیسے گلاس۔"),
            Triple("sphere", "کرہ (Sphere)", "مکمل گول ٹھوس شکل جیسے گیند۔")
        )
        return when (idx % 3) {
            0 -> {
                val pick = shapes.random(rng)
                val distractors = shapes.filter { it != pick }.shuffled(rng).take(3).map { it.second }
                val (opts, ci) = makeStringOptions(pick.second, distractors, rng)
                MathQuestion(
                    id = id,
                    topic = MathTopic.GEOMETRY,
                    promptUrdu = "تصویر میں دکھائی گئی شکل کا درست نام کیا ہے؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "${pick.second}: ${pick.third}",
                    visual = VisualSpec(VisualKind.GEOMETRY_SHAPE, shapeName = pick.first)
                )
            }
            1 -> {
                val side = rng.nextInt(4, 15)
                val isArea = grade.number >= 5 && rng.nextBoolean()
                val ans = if (isArea) side * side else side * 4
                val (opts, ci) = makeOptions(ans, rng, spread = 8)
                MathQuestion(
                    id = id,
                    topic = MathTopic.GEOMETRY,
                    promptUrdu = if (isArea)
                        "ایک مربع کا ضلع $side cm ہے۔ اس کا رقبہ (Area) کیا ہوگا؟"
                    else
                        "ایک مربع کا ضلع $side cm ہے۔ اس کا محیط (Perimeter) کیا ہوگا؟",
                    expression = if (isArea) "$side × $side = ؟" else "4 × $side = ؟",
                    options = opts.map { if (isArea) "$it cm²" else "$it cm" },
                    correctIndex = ci,
                    explanationUrdu = if (isArea)
                        "مربع کا رقبہ = ضلع × ضلع = $side × $side = $ans cm²۔"
                    else
                        "مربع کا محیط = 4 × ضلع = 4 × $side = $ans cm۔",
                    visual = VisualSpec(VisualKind.GEOMETRY_SHAPE, shapeName = "square")
                )
            }
            else -> {
                val len = rng.nextInt(6, 16)
                val wid = rng.nextInt(3, len)
                val ans = 2 * (len + wid)
                val (opts, ci) = makeOptions(ans, rng, spread = 6)
                MathQuestion(
                    id = id,
                    topic = MathTopic.GEOMETRY,
                    promptUrdu = "ایک مستطیل کی لمبائی $len cm اور چوڑائی $wid cm ہے۔ محیط معلوم کریں:",
                    expression = "2 × ($len + $wid) = ؟",
                    options = opts.map { "$it cm" },
                    correctIndex = ci,
                    explanationUrdu = "مستطیل کا محیط = 2 × (لمبائی + چوڑائی) = 2 × ${len + wid} = $ans cm۔",
                    visual = VisualSpec(VisualKind.GEOMETRY_SHAPE, shapeName = "rectangle")
                )
            }
        }
    }

    private fun wordProblemQuestion(grade: GradeLevel, idx: Int, rng: Random): MathQuestion {
        val id = "wrd_${idx}_${rng.nextInt(10000)}"
        val names = listOf("احمد", "عائشہ", "سعد", "فاطمہ", "زید", "حرا")
        val n1 = names.random(rng)
        return when (idx % 5) {
            0 -> {
                val boys = rng.nextInt(12, 30 * (grade.number - 1))
                val girls = rng.nextInt(10, 28 * (grade.number - 1))
                val ans = boys + girls
                val (opts, ci) = makeOptions(ans, rng, spread = 8)
                MathQuestion(
                    id = id,
                    topic = MathTopic.WORD_PROBLEMS,
                    promptUrdu = "ایک جماعت میں $boys لڑکے اور $girls لڑکیاں ہیں۔ جماعت میں کل کتنے طلبہ ہیں؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "کل تعداد کے لیے جمع کریں: $boys + $girls = $ans طلبہ۔",
                    workedStepsUrdu = listOf("لڑکے: $boys", "لڑکیاں: $girls", "کل طلبہ: $boys + $girls = $ans")
                )
            }
            1 -> {
                val totalBooks = rng.nextInt(35, 95 * (grade.number - 2))
                val given = rng.nextInt(12, totalBooks - 5)
                val ans = totalBooks - given
                val (opts, ci) = makeOptions(ans, rng, spread = 8)
                MathQuestion(
                    id = id,
                    topic = MathTopic.WORD_PROBLEMS,
                    promptUrdu = "اسکول کی لائبریری میں $totalBooks کتابیں تھیں۔ $given کتابیں بچوں کو پڑھنے کے لیے دی گئیں۔ کتنی باقی رہیں؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "باقی کتابیں = کل کتابیں − دی گئی کتابیں = $totalBooks − $given = $ans۔"
                )
            }
            2 -> {
                val boxes = rng.nextInt(3, 12)
                val pencils = rng.nextInt(6, 15)
                val ans = boxes * pencils
                val (opts, ci) = makeOptions(ans, rng, spread = 10)
                MathQuestion(
                    id = id,
                    topic = MathTopic.WORD_PROBLEMS,
                    promptUrdu = "$n1 کے پاس $boxes ڈبے ہیں۔ ہر ڈبے میں $pencils پنسلیں ہیں۔ کل کتنی پنسلیں ہیں؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "ہر ڈبے میں برابر پنسلیں ہیں اس لیے ضرب دیں: $boxes × $pencils = $ans۔"
                )
            }
            3 -> {
                val kids = rng.nextInt(3, 10)
                val perKid = rng.nextInt(4, 15)
                val total = kids * perKid
                val (opts, ci) = makeOptions(perKid, rng, spread = 4)
                MathQuestion(
                    id = id,
                    topic = MathTopic.WORD_PROBLEMS,
                    promptUrdu = "$total مٹھائیاں $kids بچوں میں برابر بانٹی گئیں۔ ہر بچے کو کتنی مٹھائیاں ملیں؟",
                    options = opts,
                    correctIndex = ci,
                    explanationUrdu = "برابر تقسیم کرنے کے لیے: $total ÷ $kids = $perKid مٹھائیاں۔"
                )
            }
            else -> {
                val morningKm = rng.nextInt(2, 12)
                val eveningKm = rng.nextInt(2, 10)
                val ans = morningKm + eveningKm
                val (opts, ci) = makeOptions(ans, rng, spread = 4)
                MathQuestion(
                    id = id,
                    topic = MathTopic.WORD_PROBLEMS,
                    promptUrdu = "$n1 صبح $morningKm کلومیٹر اور شام $eveningKm کلومیٹر پیدل چلا۔ اس نے کل کتنا فاصلہ طے کیا؟",
                    options = opts.map { "$it km" },
                    correctIndex = ci,
                    explanationUrdu = "کل فاصلہ = $morningKm + $eveningKm = $ans کلومیٹر۔"
                )
            }
        }
    }
}
