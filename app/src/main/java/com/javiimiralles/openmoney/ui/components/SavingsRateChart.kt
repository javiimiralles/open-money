package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.MonthlySavingsRatePoint
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.formatPercent
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import kotlin.math.max
import kotlin.math.min

private val RATE_PLOT_HEIGHT = 148.dp
private val RATE_LABEL_HEIGHT = 24.dp
private val RATE_Y_GUTTER = 44.dp
private val RATE_RIGHT_PAD = 4.dp
private const val TARGET_SAVINGS_RATE = 0.20

@Composable
fun SavingsRateChart(
    points: List<MonthlySavingsRatePoint>,
    currency: String = "EUR",
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = typography.axisLabel.copy(color = colors.textMuted)
    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }

    val ratesOnly = points.mapNotNull { it.rate }
    val minRate = min(0.0, (ratesOnly.minOrNull() ?: 0.0) - 0.05).coerceAtLeast(-1.0)
    val maxRate = max(TARGET_SAVINGS_RATE + 0.05, (ratesOnly.maxOrNull() ?: 0.25) + 0.05).coerceAtMost(1.0)
    val span = (maxRate - minRate).coerceAtLeast(0.1)

    val averageRate = if (ratesOnly.isNotEmpty()) ratesOnly.average() else null
    val selected = selectedIndex?.let { points.getOrNull(it) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        if (selected != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radii.md))
                    .background(colors.surfaceSubtle)
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Text(selected.label.uppercase(), style = typography.captionStrong, color = colors.textMuted)
                    Text(
                        text = "Ing. ${formatMoney(selected.incomeEur, currency)} · Gas. ${formatMoney(selected.expenseEur, currency)}",
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = colors.textSecondary,
                    )
                }
                Text(
                    text = selected.rate?.let(::formatPercent) ?: "—",
                    style = typography.amountSm,
                    color = when {
                        selected.rate == null -> colors.textMuted
                        selected.rate >= 0.0 -> colors.positive
                        else -> colors.negative
                    },
                )
            }
        } else if (averageRate != null) {
            Text(
                text = "Tasa media del período: ${formatPercent(averageRate)} · Objetivo 20 %",
                style = typography.caption,
                color = colors.textMuted,
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(RATE_PLOT_HEIGHT + RATE_LABEL_HEIGHT)
                .pointerInput(points) {
                    val yGutterPx = RATE_Y_GUTTER.toPx()
                    val rightPadPx = RATE_RIGHT_PAD.toPx()
                    val plotWidth = (size.width - yGutterPx - rightPadPx).coerceAtLeast(1f)
                    val groupWidth = plotWidth / points.size
                    detectTapGestures { offset ->
                        if (offset.x >= yGutterPx && offset.x <= size.width - rightPadPx) {
                            val idx = ((offset.x - yGutterPx) / groupWidth).toInt().coerceIn(0, points.lastIndex)
                            selectedIndex = if (selectedIndex == idx) null else idx
                        }
                    }
                },
        ) {
            val plotHeightPx = RATE_PLOT_HEIGHT.toPx()
            val yGutterPx = RATE_Y_GUTTER.toPx()
            val rightPadPx = RATE_RIGHT_PAD.toPx()
            val topPadPx = 10.dp.toPx()
            val usableHeight = (plotHeightPx - topPadPx).coerceAtLeast(1f)
            val plotWidth = (size.width - yGutterPx - rightPadPx).coerceAtLeast(1f)
            val groupWidth = plotWidth / points.size
            val barWidth = min(max(groupWidth * 0.45f, 8.dp.toPx()), 26.dp.toPx())
            val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

            fun yFor(rate: Double): Float =
                (topPadPx + usableHeight * (1.0 - (rate - minRate) / span)).toFloat()

            val zeroY = yFor(0.0)
            drawLine(
                color = colors.border,
                start = Offset(yGutterPx, zeroY),
                end = Offset(size.width - rightPadPx, zeroY),
                strokeWidth = 1.dp.toPx(),
            )
            val zeroLabel = textMeasurer.measure("0 %", style = axisStyle)
            drawText(
                textLayoutResult = zeroLabel,
                topLeft = Offset(
                    (yGutterPx - Spacing.sm.toPx() - zeroLabel.size.width).coerceAtLeast(0f),
                    zeroY - zeroLabel.size.height / 2f,
                ),
            )

            val targetY = yFor(TARGET_SAVINGS_RATE)
            drawLine(
                color = colors.textMuted,
                start = Offset(yGutterPx, targetY),
                end = Offset(size.width - rightPadPx, targetY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
            )
            val targetLabel = textMeasurer.measure("20 %", style = axisStyle)
            drawText(
                textLayoutResult = targetLabel,
                topLeft = Offset(
                    (yGutterPx - Spacing.sm.toPx() - targetLabel.size.width).coerceAtLeast(0f),
                    targetY - targetLabel.size.height / 2f,
                ),
            )

            points.forEachIndexed { index, pt ->
                val centerX = yGutterPx + groupWidth * (index + 0.5f)
                val measured = textMeasurer.measure(pt.label, style = axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        centerX - measured.size.width / 2f,
                        plotHeightPx + 6.dp.toPx(),
                    ),
                )

                val rate = pt.rate ?: return@forEachIndexed
                val clamped = rate.coerceIn(minRate, maxRate)
                val barTop = min(zeroY, yFor(clamped))
                val barHeight = max(kotlin.math.abs(yFor(clamped) - zeroY), 2.dp.toPx())
                val isPositive = rate >= 0.0
                val alpha = if (selectedIndex == null || selectedIndex == index) 1f else 0.35f
                val color = (if (isPositive) colors.positive else colors.negative).copy(alpha = alpha)

                drawRoundRect(
                    color = color,
                    topLeft = Offset(centerX - barWidth / 2f, barTop),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner,
                )
            }
        }
    }
}
