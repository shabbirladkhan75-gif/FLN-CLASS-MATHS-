package com.example.domain.model

enum class MathTopic(
    val id: String,
    val titleUrdu: String,
    val shortTitleUrdu: String,
    val subtitleUrdu: String,
    val symbol: String
) {
    COUNTING(
        id = "counting",
        titleUrdu = "گنتی اور عددی پہچان",
        shortTitleUrdu = "گنتی",
        subtitleUrdu = "1 سے 1000+، الٹی گنتی، طاق/جفت، الفاظ میں اعداد",
        symbol = "۱۲۳"
    ),
    TABLES(
        id = "tables",
        titleUrdu = "پہاڑے (2 سے 20 تک)",
        shortTitleUrdu = "پہاڑے",
        subtitleUrdu = "پہاڑوں کی مشق، الٹے سوالات، خالی جگہ اور کوئز",
        symbol = "×"
    ),
    OPERATIONS(
        id = "operations",
        titleUrdu = "بنیادی ریاضی",
        shortTitleUrdu = "بنیادی عمل",
        subtitleUrdu = "جمع، تفریق، ضرب اور تقسیم (حاصل، ادھار، طویل تقسیم)",
        symbol = "+−"
    ),
    FRACTIONS_DECIMALS(
        id = "fractions",
        titleUrdu = "کسر اور اعشاریہ",
        shortTitleUrdu = "کسر/اعشاریہ",
        subtitleUrdu = "نصف، تہائی، چوتھائی، موازنہ اور جمع/تفریق",
        symbol = "½"
    ),
    MEASUREMENT(
        id = "measurement",
        titleUrdu = "پیمائش",
        shortTitleUrdu = "پیمائش",
        subtitleUrdu = "لمبائی، وزن، گنجائش اور اکائیوں کی تبدیلی",
        symbol = "cm"
    ),
    TIME_CALENDAR(
        id = "time",
        titleUrdu = "وقت اور کیلنڈر",
        shortTitleUrdu = "وقت",
        subtitleUrdu = "گھڑی پڑھنا، گھنٹے منٹ، دن ہفتے مہینے، 12/24 گھنٹے",
        symbol = "◷"
    ),
    MONEY(
        id = "money",
        titleUrdu = "پیسوں کا حساب",
        shortTitleUrdu = "پیسے",
        subtitleUrdu = "روپے، نوٹ اور سکے، خریداری اور بقایا رقم",
        symbol = "₹"
    ),
    GEOMETRY(
        id = "geometry",
        titleUrdu = "جیومیٹری",
        shortTitleUrdu = "جیومیٹری",
        subtitleUrdu = "2D اور 3D شکلیں، زاویے، محیط اور رقبہ",
        symbol = "△"
    ),
    WORD_PROBLEMS(
        id = "word_problems",
        titleUrdu = "لفظی مسائل",
        shortTitleUrdu = "لفظی مسائل",
        subtitleUrdu = "روزمرہ زندگی کے عملی اور کہانی والے سوالات",
        symbol = "؟"
    );

    companion object {
        fun fromId(id: String): MathTopic =
            entries.firstOrNull { it.id == id } ?: COUNTING
    }
}

enum class DailyClassPhase(
    val order: Int,
    val titleUrdu: String,
    val durationMinutes: Int,
    val descriptionUrdu: String,
    val teacherTipUrdu: String,
    val targetTopic: MathTopic
) {
    COUNTING_WARMUP(
        order = 1,
        titleUrdu = "گنتی اور عددی مشق",
        durationMinutes = 10,
        descriptionUrdu = "جماعت کے مطابق سیدھی، الٹی اور دو دو / پانچ پانچ کی گنتی اور طاق جفت اعداد کی دہرائی۔",
        teacherTipUrdu = "تمام طلبہ سے بیک آواز اور فرداً فرداً تالی بجا کر گنتی کروائیں۔",
        targetTopic = MathTopic.COUNTING
    ),
    ORAL_TABLES(
        order = 2,
        titleUrdu = "پہاڑوں کی زبانی مشق",
        durationMinutes = 10,
        descriptionUrdu = "روزانہ 1 یا 2 پہاڑے پڑھیں، بیچ میں سے الٹے سوالات پوچھیں اور تیز جواب کی حوصلہ افزائی کریں۔",
        teacherTipUrdu = "تختہ سیاہ پر صرف ایک پہاڑہ لکھیں اور ہر بچے سے ایک ایک سطر پوچھیں۔",
        targetTopic = MathTopic.TABLES
    ),
    NEW_CONCEPT(
        order = 3,
        titleUrdu = "ریاضی کا نیا سبق",
        durationMinutes = 20,
        descriptionUrdu = "عملی مثالوں، تصویروں اور روزمرہ اشیاء کی مدد سے نیا تصور سمجھائیں۔ صرف رٹا نہ لگوائیں۔",
        teacherTipUrdu = "تین آسان مثالیں خود حل کریں، پھر دو مثالیں طلبہ کے ساتھ مل کر کریں۔",
        targetTopic = MathTopic.OPERATIONS
    ),
    WORKSHEET_TEST(
        order = 4,
        titleUrdu = "ورک شیٹ اور چھوٹا ٹیسٹ",
        durationMinutes = 10,
        descriptionUrdu = "آج کے سبق کی مختصر ورک شیٹ یا آن لائن کوئز کروائیں اور کمزور طلبہ کی شناخت کریں۔",
        teacherTipUrdu = "غلطی پر ڈانٹیں نہیں بلکہ آسان قدموں میں دوبارہ حل کروائیں۔",
        targetTopic = MathTopic.WORD_PROBLEMS
    )
}

enum class VisualKind {
    NONE,
    CLOCK,
    FRACTION_BAR,
    GEOMETRY_SHAPE,
    MONEY_NOTES
}

data class VisualSpec(
    val kind: VisualKind = VisualKind.NONE,
    val hour: Int = 3,
    val minute: Int = 0,
    val numerator: Int = 1,
    val denominator: Int = 2,
    val shapeName: String = "square",
    val moneyAmounts: List<Int> = emptyList()
)

data class MathQuestion(
    val id: String,
    val topic: MathTopic,
    val promptUrdu: String,
    val expression: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationUrdu: String,
    val workedStepsUrdu: List<String> = emptyList(),
    val visual: VisualSpec = VisualSpec(),
    val marks: Int = 1,
    val subSectionUrdu: String = ""
) {
    val correctAnswer: String
        get() = options.getOrElse(correctIndex) { "" }
}

data class TopicLesson(
    val topic: MathTopic,
    val introUrdu: String,
    val keyPointsUrdu: List<String>,
    val examples: List<LessonExample>,
    val activityUrdu: String
)

data class LessonExample(
    val titleUrdu: String,
    val problemUrdu: String,
    val stepsUrdu: List<String>,
    val answerUrdu: String,
    val visual: VisualSpec = VisualSpec()
)

data class WorksheetSection(
    val titleUrdu: String,
    val instructionUrdu: String,
    val questions: List<MathQuestion>
)

data class WeeklyWorksheet(
    val grade: GradeLevel,
    val weekNumber: Int,
    val titleUrdu: String,
    val sections: List<WorksheetSection>
) {
    val totalQuestions: Int get() = sections.sumOf { it.questions.size }
}

enum class AssessmentType(
    val id: String,
    val titleUrdu: String,
    val subtitleUrdu: String,
    val totalMarks: Int,
    val durationMinutes: Int,
    val questionCount: Int
) {
    DAILY_MINI(
        id = "daily",
        titleUrdu = "روزانہ چھوٹا ٹیسٹ",
        subtitleUrdu = "آج کی مشق کا فوری جائزہ",
        totalMarks = 10,
        durationMinutes = 10,
        questionCount = 10
    ),
    WEEKLY_30(
        id = "weekly_30",
        titleUrdu = "ہفتہ وار 30 نمبر کا ٹیسٹ",
        subtitleUrdu = "تمام بنیادی موضوعات کا ہفتہ وار امتحان",
        totalMarks = 30,
        durationMinutes = 25,
        questionCount = 15
    ),
    MONTHLY_50(
        id = "monthly_50",
        titleUrdu = "ماہانہ 50 نمبر کا ٹیسٹ",
        subtitleUrdu = "مکمل نصاب پر مشتمل تفصیلی جائزہ",
        totalMarks = 50,
        durationMinutes = 40,
        questionCount = 25
    ),
    QUARTERLY_FLN(
        id = "quarterly_fln",
        titleUrdu = "سہ ماہی FLN اسیسمنٹ",
        subtitleUrdu = "بنیادی خواندگی و حسابی صلاحیت کا حتمی جائزہ",
        totalMarks = 50,
        durationMinutes = 45,
        questionCount = 25
    );

    companion object {
        fun fromId(id: String): AssessmentType =
            entries.firstOrNull { it.id == id } ?: DAILY_MINI
    }
}
