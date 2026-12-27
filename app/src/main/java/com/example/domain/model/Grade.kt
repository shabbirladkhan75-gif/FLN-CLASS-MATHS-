package com.example.domain.model

/**
 * Shared FLN Maths syllabus scaled across Grades 3 to 7 (سوم تا ہفتم).
 */
enum class GradeLevel(
    val number: Int,
    val urduOrdinal: String,
    val urduTitle: String,
    val levelLabel: String,
    val maxCounting: Int,
    val maxTable: Int,
    val addMaxDigits: Int,
    val mulMaxFactor: Int,
    val divMaxDivisor: Int,
    val questionCountPerQuiz: Int
) {
    GRADE_3(
        number = 3,
        urduOrdinal = "سوم",
        urduTitle = "جماعت سوم",
        levelLabel = "بنیادی سطح",
        maxCounting = 100,
        maxTable = 10,
        addMaxDigits = 2,
        mulMaxFactor = 9,
        divMaxDivisor = 6,
        questionCountPerQuiz = 6
    ),
    GRADE_4(
        number = 4,
        urduOrdinal = "چہارم",
        urduTitle = "جماعت چہارم",
        levelLabel = "ابتدائی سطح",
        maxCounting = 500,
        maxTable = 12,
        addMaxDigits = 3,
        mulMaxFactor = 12,
        divMaxDivisor = 9,
        questionCountPerQuiz = 8
    ),
    GRADE_5(
        number = 5,
        urduOrdinal = "پنجم",
        urduTitle = "جماعت پنجم",
        levelLabel = "درمیانی سطح",
        maxCounting = 1000,
        maxTable = 15,
        addMaxDigits = 4,
        mulMaxFactor = 25,
        divMaxDivisor = 12,
        questionCountPerQuiz = 10
    ),
    GRADE_6(
        number = 6,
        urduOrdinal = "ششم",
        urduTitle = "جماعت ششم",
        levelLabel = "مضبوط سطح",
        maxCounting = 5000,
        maxTable = 18,
        addMaxDigits = 5,
        mulMaxFactor = 45,
        divMaxDivisor = 15,
        questionCountPerQuiz = 10
    ),
    GRADE_7(
        number = 7,
        urduOrdinal = "ہفتم",
        urduTitle = "جماعت ہفتم",
        levelLabel = "اعلیٰ سطح",
        maxCounting = 10000,
        maxTable = 20,
        addMaxDigits = 5,
        mulMaxFactor = 99,
        divMaxDivisor = 20,
        questionCountPerQuiz = 12
    );

    companion object {
        fun fromNumber(number: Int): GradeLevel =
            entries.firstOrNull { it.number == number } ?: GRADE_3
    }
}
