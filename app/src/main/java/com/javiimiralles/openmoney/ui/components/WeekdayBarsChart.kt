package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.WeekdaySpendDatum
import com.javiimiralles.openmoney.domain.formatCompactAmount
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing
import kotlin.math.max
import kotlin.math.roundToInt

private enum class WeekdayChartMode {
    TOTAL,
    AVERAGE,
}

private val WEEKDAY_PLOT_HEIGHT = 132.dp
private val WEEKDAY_LABEL_HEIGHT = 24.dp
private val WEEKDAY_Y_GUTTER = 44.dp
private val WEEKDAY_MODE_OPTIONS = listOf(
    SegmentedOption("Total", WeekdayChartMode.TOTAL),
    SegmentedOption("Media diaria", WeekdayChartMode.AVERAGE),
)

@Composable
fun WeekdayBarsChart(
    data: List<WeekdaySpendDatum>,
    currency: String = "EUR",
    modifier: Modifier = Modifier,
) {
    if (data.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = typography.axisLabel.copy(color = colors.textMuted)
    var mode by remember { mutableStateOf(WeekdayChartMode.TOTAL) }

    val values = data.map { if (mode == WeekdayChartMode.TOTAL) it.totalEur else it.averageEur }
    val maxVal = max(1.0, values.maxOrNull() ?: 1.0)
    val peakIndex = values.indices.maxByOrNull { values[it] } ?: 0
    val peakDay = data[peakIndex]
    val hasData = values.any { it > 0.0 }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        SegmentedControl(
            options = WEEKDAY_MODE_OPTIONS,
            value = mode,
            onChange = { mode = it },
        )

        if (hasData) {
            val peakPct = (peakDay.share * 100.0).roundToInt()
            val summary = if (mode == WeekdayChartMode.TOTAL) {
                "Los ${peakDay.fullLabel.lowercase()} concentran el $peakPct % de tu gasto (${formatMoney(peakDay.totalEur, currency)})."
            } else {
                "Media más alta: ${peakDay.fullLabel.lowercase()} (${formatMoney(peakDay.averageEur, currency)}/día)."
            }
            Text(
                text = summary,
                style = typography.caption,
                color = colors.textSecondary,
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(WEEKDAY_PLOT_HEIGHT + WEEKDAY_LABEL_HEIGHT),
        ) {
            val plotHeightPx = WEEKDAY_PLOT_HEIGHT.toPx()
            val yGutterPx = WEEKDAY_Y_GUTTER.toPx()
            val topPadPx = 10.dp.toPx()
            val usableHeight = (plotHeightPx - topPadPx).coerceAtLeast(1f)
            val plotWidth = (size.width - yGutterPx).coerceAtLeast(1f)
            val groupWidth = plotWidth / data.size
            val barWidth = (groupWidth * 0.52f).coerceIn(14.dp.toPx(), 32.dp.toPx())
            val corner = CornerRadius(5.dp.toPx(), 5.dp.toPx())

            drawLine(
                color = colors.border,
                start = Offset(yGutterPx, plotHeightPx),
                end = Offset(size.width, plotHeightPx),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = colors.borderSubtle,
                start = Offset(yGutterPx, topPadPx),
                end = Offset(size.width, topPadPx),
                strokeWidth = 1.dp.toPx(),
            )
            val topLabel = textMeasurer.measure(formatCompactAmount(maxVal), style = axisStyle)
            drawText(
                textLayoutResult = topLabel,
                topLeft = Offset(
                    (yGutterPx - Spacing.sm.toPx() - topLabel.size.width).coerceAtLeast(0f),
                    topPadPx - topLabel.size.height / 2f,
                ),
            )
            val zeroLabel = textMeasurer.measure("0", style = axisStyle)
            drawText(
                textLayoutResult = zeroLabel,
                topLeft = Offset(
                    (yGutterPx - Spacing.sm.toPx() - zeroLabel.size.width).coerceAtLeast(0f),
                    plotHeightPx - zeroLabel.size.height / 2f,
                ),
            )

            data.forEachIndexed { index, datum ->
                val value = values[index]
                val barHeight = ((value / maxVal) * usableHeight).toFloat().coerceAtLeast(0f)
                val centerX = yGutterPx + groupWidth * (index + 0.5f)
                val isPeak = hasData && index == peakIndex
                val labelMeasured = textMeasurer.measure(
                    datum.shortLabel,
                    style = axisStyle.copy(color = if (isPeak) colors.ink else colors.textMuted),
                )
                drawText(
                    textLayoutResult = labelMeasured,
                    topLeft = Offset(
                        centerX - labelMeasured.size.width / 2f,
                        plotHeightPx + 6.dp.toPx(),
                    ),
                )
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = if (isPeak) colors.ink else colors.textMuted.copy(alpha = 0.4f),
                        topLeft = Offset(centerX - barWidth / 2f, plotHeightPx - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = corner,
                    )
                }
            }
        }
    }
}
