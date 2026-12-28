package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.MonthlyDatum
import com.javiimiralles.openmoney.domain.formatCompactAmount
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

private val PLOT_HEIGHT = 156.dp
private val LABEL_ROW_HEIGHT = 24.dp
private val Y_GUTTER = 46.dp
private val RIGHT_PAD = 4.dp
private val BAR_GAP = 3.dp
private const val TICKS = 4

@Composable
fun MonthlyBarsChart(
    data: List<MonthlyDatum>,
    currency: String = "EUR",
    modifier: Modifier = Modifier,
) {
    if (data.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = typography.axisLabel.copy(color = colors.textMuted)
    val rawMax = max(1.0, data.flatMap { listOf(it.income, it.expense, it.investment) }.maxOrNull() ?: 1.0)
    val maxValue = niceAxisCeiling(rawMax, TICKS - 1)
    var selectedIndex by remember(data) { mutableStateOf<Int?>(null) }
    val selected = selectedIndex?.let { data.getOrNull(it) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(bottom = Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            LegendDot(label = "Ingresos", color = colors.positive)
            LegendDot(label = "Gastos", color = colors.ink)
            LegendDot(label = "Inversiones", color = colors.investment)
        }
        if (selected != null) {
            val net = selected.income - selected.expense - selected.investment
            val prefix = if (net > 0.0) "+" else ""
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Spacing.sm)
                    .clip(RoundedCornerShape(Radii.md))
                    .background(colors.surfaceSubtle)
                    .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${selected.label.uppercase()} · ${selected.month}",
                        style = typography.captionStrong,
                        color = colors.ink,
                    )
                    Text(
                        text = "Neto: $prefix${formatMoney(net, currency)}",
                        style = typography.amountSm,
                        color = if (net >= 0.0) colors.positive else colors.negative,
                    )
                }
                Text(
                    text = "Ing. ${formatMoney(selected.income, currency)} · Gas. ${formatMoney(selected.expense, currency)} · Inv. ${formatMoney(selected.investment, currency)}",
                    style = typography.caption.copy(fontFeatureSettings = "tnum"),
                    color = colors.textSecondary,
                )
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(PLOT_HEIGHT + LABEL_ROW_HEIGHT)
                .pointerInput(data) {
                    val yGutterPx = Y_GUTTER.toPx()
                    val rightPadPx = RIGHT_PAD.toPx()
                    val plotWidth = (size.width - yGutterPx - rightPadPx).coerceAtLeast(1f)
                    val groupWidth = plotWidth / data.size
                    detectTapGestures { offset ->
                        if (offset.x >= yGutterPx && offset.x <= size.width - rightPadPx) {
                            val idx = ((offset.x - yGutterPx) / groupWidth).toInt().coerceIn(0, data.lastIndex)
                            selectedIndex = if (selectedIndex == idx) null else idx
                        }
                    }
                },
        ) {
            val plotHeightPx = PLOT_HEIGHT.toPx()
            val yGutterPx = Y_GUTTER.toPx()
            val rightPadPx = RIGHT_PAD.toPx()
            val barGapPx = BAR_GAP.toPx()
            val cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())

            val plotWidth = (size.width - yGutterPx - rightPadPx).coerceAtLeast(1f)
            val groupWidth = plotWidth / data.size
            val barWidth = min(max(groupWidth * 0.19f, 3.dp.toPx()), 11.dp.toPx())

            fun barHeight(value: Double): Float =
                ((value / maxValue) * (plotHeightPx - 14.dp.toPx())).toFloat().coerceAtLeast(0f)

            for (index in 0 until TICKS) {
                val tick = (maxValue * index) / (TICKS - 1)
                val y = plotHeightPx - barHeight(tick)
                val baseline = index == 0
                drawLine(
                    color = if (baseline) colors.border else colors.borderSubtle,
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

            data.forEachIndexed { index, datum ->
                val center = yGutterPx + groupWidth * (index + 0.5f)
                val isActive = selectedIndex == null || selectedIndex == index
                val alpha = if (isActive) 1f else 0.35f
                val labelMeasured = textMeasurer.measure(
                    datum.label,
                    style = axisStyle.copy(color = if (selectedIndex == index) colors.ink else colors.textMuted),
                )
                drawText(
                    textLayoutResult = labelMeasured,
                    topLeft = Offset(
                        x = center - labelMeasured.size.width / 2f,
                        y = plotHeightPx + 6.dp.toPx(),
                    ),
                )

                val incomeH = barHeight(datum.income)
                val expenseH = barHeight(datum.expense)
                val investmentH = barHeight(datum.investment)

                drawRoundRect(
                    color = colors.positive.copy(alpha = alpha),
                    topLeft = Offset(center - barWidth * 1.5f - barGapPx, plotHeightPx - incomeH),
                    size = Size(barWidth, incomeH),
                    cornerRadius = cornerRadius,
                )
                drawRoundRect(
                    color = colors.ink.copy(alpha = alpha),
                    topLeft = Offset(center - barWidth / 2f, plotHeightPx - expenseH),
                    size = Size(barWidth, expenseH),
                    cornerRadius = cornerRadius,
                )
                drawRoundRect(
                    color = colors.investment.copy(alpha = alpha),
                    topLeft = Offset(center + barWidth / 2f + barGapPx, plotHeightPx - investmentH),
                    size = Size(barWidth, investmentH),
                    cornerRadius = cornerRadius,
                )
            }
        }
    }
}

private fun niceAxisCeiling(rawMax: Double, intervals: Int): Double {
    val roughStep = (rawMax * 1.08) / intervals
    val magnitude = 10.0.pow(floor(log10(roughStep.coerceAtLeast(1e-6))))
    val normalized = roughStep / magnitude
    val niceStep = when {
        normalized <= 1.0 -> 1.0
        normalized <= 2.0 -> 2.0
        normalized <= 2.5 -> 2.5
        normalized <= 5.0 -> 5.0
        else -> 10.0
    } * magnitude
    val stepCount = ceil(rawMax / niceStep).coerceAtLeast(intervals.toDouble())
    return niceStep * max(intervals.toDouble(), stepCount)
}

@Composable
private fun LegendDot(label: String, color: Color) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs + 2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = typography.captionMedium,
            color = colors.textSecondary,
        )
    }
}
