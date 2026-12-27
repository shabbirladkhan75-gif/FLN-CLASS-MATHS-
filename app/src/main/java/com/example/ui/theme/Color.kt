package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Academic Emerald & Warm Ivory Notebook palette
val EmeraldPrimary = Color(0xFF0E6B58)
val EmeraldDark = Color(0xFF084B3E)
val EmeraldLight = Color(0xFF1A8C74)
val EmeraldContainer = Color(0xFFD5F2EA)
val OnEmeraldContainer = Color(0xFF052E25)

val SaffronSecondary = Color(0xFFD98A1C)
val SaffronDark = Color(0xFFB36D0A)
val SaffronContainer = Color(0xFFFFECCB)
val OnSaffronContainer = Color(0xFF3E2400)

val IndigoTertiary = Color(0xFF3B4FC4)
val IndigoContainer = Color(0xFFE0E4FF)
val OnIndigoContainer = Color(0xFF101D6E)

val IvoryBackground = Color(0xFFFAF7F2)
val IvorySurface = Color(0xFFFFFFFF)
val IvorySurfaceVariant = Color(0xFFF0ECE4)
val NotebookLine = Color(0xFFE3DDD1)

val InkPrimary = Color(0xFF182A26)
val InkSecondary = Color(0xFF475C57)
val InkMuted = Color(0xFF728681)

val SuccessGreen = Color(0xFF16803C)
val SuccessContainer = Color(0xFFDCFCE7)
val ErrorCrimson = Color(0xFFC22D2D)
val ErrorContainer = Color(0xFFFEE2E2)
val WarningAmber = Color(0xFFB45309)
val WarningContainer = Color(0xFFFEF3C7)

// Dark Theme tokens
val DarkBackground = Color(0xFF0D1715)
val DarkSurface = Color(0xFF152420)
val DarkSurfaceVariant = Color(0xFF1F332E)
val DarkPrimary = Color(0xFF5CD6BA)
val DarkOnPrimary = Color(0xFF00382C)
val DarkPrimaryContainer = Color(0xFF0B5243)
val DarkOnPrimaryContainer = Color(0xFFA9F4E0)
val DarkSecondary = Color(0xFFF6BA5E)
val DarkOnSecondary = Color(0xFF462A00)
val DarkSecondaryContainer = Color(0xFF663F00)
val DarkOnSecondaryContainer = Color(0xFFFFDFB2)
val DarkTextPrimary = Color(0xFFEAF3F0)
val DarkTextSecondary = Color(0xFFB2C7C1)

// Grade badge colors (Grades 3 to 7)
val Grade3Color = Color(0xFF0E7C64)
val Grade4Color = Color(0xFF0D7490)
val Grade5Color = Color(0xFF3B4FC4)
val Grade6Color = Color(0xFFB45309)
val Grade7Color = Color(0xFF86198F)

fun gradeAccentColor(grade: Int): Color = when (grade) {
    3 -> Grade3Color
    4 -> Grade4Color
    5 -> Grade5Color
    6 -> Grade6Color
    7 -> Grade7Color
    else -> EmeraldPrimary
}
