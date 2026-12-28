package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.CumulativePaceSummary
import com.javiimiralles.openmoney.domain.formatCompactAmount
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow

private val PACE_PLOT_HEIGHT = 152.dp
private val PACE_LABEL_HEIGHT = 24.dp
private val PACE_Y_GUTTER = 48.dp
private val PACE_RIGHT_PAD = 8.dp
private const val PACE_TICKS = 4

@Composable
fun CumulativePaceChart(
    summary: CumulativePaceSummary,
    currency: String = "EUR",
    modifier: Modifier = Modifier,
) {
    if (summary.points.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = typography.axisLabel.copy(color = colors.textMuted)

    val rawMax = max(
        1.0,
        summary.points.flatMap { listOfNotNull(it.currentEur, it.previousEur) }.maxOrNull() ?: 1.0,
    )
    val maxValue = paceNiceCeiling(rawMax, PACE_TICKS - 1)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        if (summary.currentDay > 0) {
            val isLess = summary.deltaEur <= 0.0
            val diffFormatted = formatMoney(abs(summary.deltaEur), currency)
            val statusText = if (isLess) {
                "$diffFormatted menos que el mes pasado a día ${summary.currentDay}"
            } else {
                "$diffFormatted más que el mes pasado a día ${summary.currentDay}"
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(Radii.md))
                    .background(if (isLess) colors.positiveSubtle else colors.warningSubtle)
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            ) {
                Text(
                    text = statusText,
                    style = typography.captionMedium,
                    color = if (isLess) colors.positive else colors.warning,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs + 2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.ink),
                )
                Text("Mes actual", style = typography.captionMedium, color = colors.textSecondary)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs + 2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.textMuted),
                )
                Text("Mes anterior", style = typography.captionMedium, color = colors.textSecondary)
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(PACE_PLOT_HEIGHT + PACE_LABEL_HEIGHT),
        ) {
            val plotHeightPx = PACE_PLOT_HEIGHT.toPx()
            val yGutterPx = PACE_Y_GUTTER.toPx()
            val rightPadPx = PACE_RIGHT_PAD.toPx()
            val topPadPx = 10.dp.toPx()
            val usableHeight = (plotHeightPx - topPadPx).coerceAtLeast(1f)
            val plotWidth = (size.width - yGutterPx - rightPadPx).coerceAtLeast(1f)
            val totalDays = summary.points.size.coerceAtLeast(2)

            fun xForDay(day: Int): Float = yGutterPx + ((day - 1).toFloat() / (totalDays - 1)) * plotWidth
            fun yFor(value: Double): Float = (topPadPx + usableHeight * (1.0 - value / maxValue)).toFloat()

            for (i in 0 until PACE_TICKS) {
                val tick = (maxValue * i) / (PACE_TICKS - 1)
                val y = yFor(tick)
                drawLine(
                    color = if (i == 0) colors.border else colors.borderSubtle,
                    start = Offset(yGutterPx, y),
                    end = Offset(size.width - rightPadPx, y),
                    strokeWidth = 1.dp.toPx(),
                )
                val measured = textMeasurer.measure(formatCompactAmount(tick), style = axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        x = (yGutterPx - Spacing.sm.toPx() - measured.size.width).coerceAtLeast(0f),
                        y = y - measured.size.height / 2f,
                    ),
                )
            }

            val prevPath = Path()
            summary.points.forEachIndexed { index, pt ->
                val x = xForDay(pt.day)
                val y = yFor(pt.previousEur)
                if (index == 0) prevPath.moveTo(x, y) else prevPath.lineTo(x, y)
            }
            drawPath(
                path = prevPath,
                color = colors.textMuted,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                ),
            )

            val currentPoints = summary.points.filter { it.currentEur != null }
            if (currentPoints.isNotEmpty()) {
                val curPath = Path()
                currentPoints.forEachIndexed { index, pt ->
                    val x = xForDay(pt.day)
                    val y = yFor(pt.currentEur ?: 0.0)
                    if (index == 0) curPath.moveTo(x, y) else curPath.lineTo(x, y)
                }
                drawPath(
                    path = curPath,
                    color = colors.ink,
                    style = Stroke(
                        width = 2.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
                val last = currentPoints.last()
                drawCircle(
                    color = colors.canvas,
                    radius = 5.5.dp.toPx(),
                    center = Offset(xForDay(last.day), yFor(last.currentEur ?: 0.0)),
                )
                drawCircle(
                    color = colors.ink,
                    radius = 4.dp.toPx(),
                    center = Offset(xForDay(last.day), yFor(last.currentEur ?: 0.0)),
                )
            }

            val labelDays = listOf(1, 10, 20, totalDays).distinct()
            labelDays.forEach { day ->
                val measured = textMeasurer.measure("$day", style = axisStyle)
                val x = (xForDay(day) - measured.size.width / 2f)
                    .coerceIn(yGutterPx, size.width - rightPadPx - measured.size.width)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(x, plotHeightPx + 6.dp.toPx()),
                )
            }
        }
    }
}

private fun paceNiceCeiling(rawMax: Double, intervals: Int): Double {
    val roughStep = (rawMax * 1.1) / intervals
    val mag = 10.0.pow(floor(log10(roughStep.coerceAtLeast(1e-6))))
    val norm = roughStep / mag
    val niceStep = when {
        norm <= 1.0 -> 1.0
        norm <= 2.0 -> 2.0
        norm <= 2.5 -> 2.5
        norm <= 5.0 -> 5.0
        else -> 10.0
    } * mag
    val count = ceil(rawMax / niceStep).coerceAtLeast(intervals.toDouble())
    return niceStep * count
}
