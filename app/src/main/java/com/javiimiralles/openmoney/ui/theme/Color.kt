package com.javiimiralles.openmoney.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class OpenMoneyColors(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val surfaceElevated: Color,
    val border: Color,
    val borderSubtle: Color,
    val ink: Color,
    val onInk: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val positive: Color,
    val positiveSubtle: Color,
    val negative: Color,
    val negativeSubtle: Color,
    val investment: Color,
    val investmentSubtle: Color,
    val warning: Color,
    val warningSubtle: Color,
)

val LightOpenMoneyColors = OpenMoneyColors(
    isDark = false,
    canvas = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFF4F4F5),
    surfaceElevated = Color(0xFFFAFAFA),
    border = Color(0xFFE4E4E7),
    borderSubtle = Color(0xFFF0F0F2),
    ink = Color(0xFF09090B),
    onInk = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF52525B),
    textMuted = Color(0xFF5E5E66),
    positive = Color(0xFF15803D),
    positiveSubtle = Color(0xFFDCFCE7),
    negative = Color(0xFFB91C1C),
    negativeSubtle = Color(0xFFFEE2E2),
    investment = Color(0xFF2563EB),
    investmentSubtle = Color(0xFFDBEAFE),
    warning = Color(0xFFB45309),
    warningSubtle = Color(0xFFFEF3C7),
)

val DarkOpenMoneyColors = OpenMoneyColors(
    isDark = true,
    canvas = Color(0xFF09090B),
    surface = Color(0xFF09090B),
    surfaceSubtle = Color(0xFF18181B),
    surfaceElevated = Color(0xFF111113),
    border = Color(0xFF27272A),
    borderSubtle = Color(0xFF1F1F23),
    ink = Color(0xFFFAFAFA),
    onInk = Color(0xFF09090B),
    textSecondary = Color(0xFFA1A1AA),
    textMuted = Color(0xFF8E8E98),
    positive = Color(0xFF4ADE80),
    positiveSubtle = Color(0xFF052E16),
    negative = Color(0xFFF87171),
    negativeSubtle = Color(0xFF450A0A),
    investment = Color(0xFF60A5FA),
    investmentSubtle = Color(0xFF172554),
    warning = Color(0xFFFBBF24),
    warningSubtle = Color(0xFF451A03),
)

val ACCOUNT_COLORS: List<String> = listOf(
    "#18181b",
    "#2563eb",
    "#16a34a",
    "#0d9488",
    "#7c3aed",
    "#d97706",
    "#dc2626",
    "#64748b",
)

val CHART_COLORS_LIGHT: List<Color> = listOf(
    Color(0xFF18181B),
    Color(0xFF2563EB),
    Color(0xFF15803D),
    Color(0xFFD97706),
    Color(0xFF7C3AED),
    Color(0xFF0D9488),
    Color(0xFFDC2626),
    Color(0xFF71717A),
)

val CHART_COLORS_DARK: List<Color> = listOf(
    Color(0xFFE4E4E7),
    Color(0xFF60A5FA),
    Color(0xFF4ADE80),
    Color(0xFFFBBF24),
    Color(0xFFA78BFA),
    Color(0xFF2DD4BF),
    Color(0xFFF87171),
    Color(0xFF94A3B8),
)

val CHART_COLORS: List<Color> = CHART_COLORS_LIGHT

fun chartColorAt(index: Int, isDark: Boolean = false): Color {
    val palette = if (isDark) CHART_COLORS_DARK else CHART_COLORS_LIGHT
    return palette[index % palette.size]
}
