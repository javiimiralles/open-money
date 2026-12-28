package com.javiimiralles.openmoney.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

data class RgbColor(val r: Int, val g: Int, val b: Int)

data class ReadableTextColors(
    val primaryHex: String,
    val secondaryHex: String,
    val primary: Color,
    val secondary: Color,
)

private val HEX_REGEX = Regex("^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$")

val DARK_READABLE_TEXT = ReadableTextColors(
    primaryHex = "#101010",
    secondaryHex = "rgba(16, 16, 16, 0.65)",
    primary = Color(0xFF101010),
    secondary = Color(0xFF101010).copy(alpha = 0.65f),
)

val LIGHT_READABLE_TEXT = ReadableTextColors(
    primaryHex = "#ffffff",
    secondaryHex = "rgba(255, 255, 255, 0.8)",
    primary = Color(0xFFFFFFFF),
    secondary = Color(0xFFFFFFFF).copy(alpha = 0.8f),
)

fun parseHexColor(value: String): RgbColor? {
    val match = HEX_REGEX.matchEntire(value.trim()) ?: return null
    val hex = match.groupValues[1]
    return if (hex.length == 3) {
        RgbColor(
            r = "${hex[0]}${hex[0]}".toInt(16),
            g = "${hex[1]}${hex[1]}".toInt(16),
            b = "${hex[2]}${hex[2]}".toInt(16),
        )
    } else {
        RgbColor(
            r = hex.substring(0, 2).toInt(16),
            g = hex.substring(2, 4).toInt(16),
            b = hex.substring(4, 6).toInt(16),
        )
    }
}

fun parseComposeColor(value: String): Color? {
    val rgb = parseHexColor(value) ?: return null
    return Color(red = rgb.r, green = rgb.g, blue = rgb.b)
}

private fun channelLuminance(channel: Int): Double {
    val normalized = channel / 255.0
    return if (normalized <= 0.03928) {
        normalized / 12.92
    } else {
        ((normalized + 0.055) / 1.055).pow(2.4)
    }
}

fun relativeLuminance(color: RgbColor): Double =
    0.2126 * channelLuminance(color.r) +
        0.7152 * channelLuminance(color.g) +
        0.0722 * channelLuminance(color.b)

private fun contrastRatio(first: Double, second: Double): Double {
    val lighter = max(first, second)
    val darker = min(first, second)
    return (lighter + 0.05) / (darker + 0.05)
}

fun pickReadableText(background: String): ReadableTextColors {
    val parsed = parseHexColor(background) ?: return DARK_READABLE_TEXT
    val backgroundLuminance = relativeLuminance(parsed)
    val darkLuminance = relativeLuminance(RgbColor(0x10, 0x10, 0x10))
    return if (contrastRatio(backgroundLuminance, darkLuminance) >= contrastRatio(backgroundLuminance, 1.0)) {
        DARK_READABLE_TEXT
    } else {
        LIGHT_READABLE_TEXT
    }
}
