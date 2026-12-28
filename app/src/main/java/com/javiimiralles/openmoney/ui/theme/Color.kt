package com.javiimiralles.openmoney.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class OpenMoneyColors(
    val ink: Color = Color(0xFF101010),
    val actionBlue: Color = Color(0xFF0099FF),
    val white: Color = Color(0xFFFFFFFF),
    val paper: Color = Color(0xFFF4F4F4),
    val graphite: Color = Color(0xFF242424),
    val slate: Color = Color(0xFF6B7280),
    val stone: Color = Color(0xFF898989),
    val silver: Color = Color(0xFFE5E7EB),
    val infoBannerBg: Color = Color(0xFFEFF6FE),
    val positive: Color = Color(0xFF2EAD4B),
    val positiveDeep: Color = Color(0xFF054D28),
    val warning: Color = Color(0xFFFFD11A),
    val warningDeep: Color = Color(0xFFB86700),
    val warningContent: Color = Color(0xFF4A3B1C),
    val negative: Color = Color(0xFFD03238),
    val negativeDeep: Color = Color(0xFFA72027),
    val negativeDarkest: Color = Color(0xFFA7000D),
    val negativeBg: Color = Color(0xFF320707),
)

val LightOpenMoneyColors = OpenMoneyColors()

val ACCOUNT_COLORS: List<String> = listOf(
    "#81b760",
    "#38c8ff",
    "#4f9cf9",
    "#b691ff",
    "#ffc091",
    "#ffd11a",
    "#2ead4b",
    "#d03238",
)

val CHART_COLORS: List<Color> = listOf(
    Color(0xFF38C8FF),
    Color(0xFF4F9CF9),
    Color(0xFFB691FF),
    Color(0xFFEF6F9C),
    Color(0xFFFFC091),
    Color(0xFFFFD11A),
    Color(0xFF2DD4BF),
    Color(0xFF94A3B8),
)

fun chartColorAt(index: Int): Color = CHART_COLORS[index % CHART_COLORS.size]
