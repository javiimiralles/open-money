package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing
import kotlin.math.max

data class CategoryTrendPoint(
    val month: String,
    val label: String,
    val totalEur: Double,
)

private val MINI_PLOT_HEIGHT = 86.dp
private val MINI_LABEL_HEIGHT = 22.dp

@Composable
fun CategoryTrendMiniChart(
    title: String,
    points: List<CategoryTrendPoint>,
    accentColor: Color,
    currency: String = "EUR",
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = typography.axisLabel.copy(color = colors.textMuted)
    val maxValue = max(1.0, points.maxOfOrNull { it.totalEur } ?: 1.0)
    val average = points.map { it.totalEur }.average()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = typography.captionStrong, color = colors.ink)
            Text(
                text = "Media: ${formatMoney(average, currency)}/mes",
                style = typography.caption.copy(fontFeatureSettings = "tnum"),
                color = colors.textMuted,
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(MINI_PLOT_HEIGHT + MINI_LABEL_HEIGHT),
        ) {
            val plotHeightPx = MINI_PLOT_HEIGHT.toPx()
            val topPadPx = 6.dp.toPx()
            val usableHeight = (plotHeightPx - topPadPx).coerceAtLeast(1f)
            val groupWidth = size.width / points.size
            val barWidth = (groupWidth * 0.44f).coerceIn(10.dp.toPx(), 24.dp.toPx())
            val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

            drawLine(
                color = colors.border,
                start = Offset(0f, plotHeightPx),
                end = Offset(size.width, plotHeightPx),
                strokeWidth = 1.dp.toPx(),
            )

            if (average > 0.0) {
                val avgY = (plotHeightPx - (average / maxValue) * usableHeight).toFloat()
                drawLine(
                    color = colors.textMuted,
                    start = Offset(0f, avgY),
                    end = Offset(size.width, avgY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                )
            }

            points.forEachIndexed { index, pt ->
                val centerX = groupWidth * (index + 0.5f)
                val barHeight = ((pt.totalEur / maxValue) * usableHeight).toFloat().coerceAtLeast(0f)
                if (barHeight > 0f) {
                    val alpha = if (index == points.lastIndex) 1f else 0.55f
                    drawRoundRect(
                        color = accentColor.copy(alpha = alpha),
                        topLeft = Offset(centerX - barWidth / 2f, plotHeightPx - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = corner,
                    )
                }
                val measured = textMeasurer.measure(pt.label, style = axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        centerX - measured.size.width / 2f,
                        plotHeightPx + 5.dp.toPx(),
                    ),
                )
            }
        }
    }
}
