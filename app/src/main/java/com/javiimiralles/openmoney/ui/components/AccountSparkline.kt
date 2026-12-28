package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.AccountBalancePoint
import com.javiimiralles.openmoney.domain.MONEY_MASK
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun AccountSparkline(
    points: List<AccountBalancePoint>,
    currency: String,
    hidden: Boolean = false,
    lineColor: Color = OpenMoneyTheme.colors.ink,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val minVal = points.minOf { it.balance }
    val maxVal = points.maxOf { it.balance }
    val range = (maxVal - minVal).takeIf { it > 1e-6 } ?: 1.0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
        ) {
            val topPad = 8.dp.toPx()
            val bottomPad = 6.dp.toPx()
            val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            fun xFor(i: Int): Float =
                if (points.size <= 1) size.width / 2f
                else (i.toFloat() / (points.size - 1)) * size.width

            fun yFor(v: Double): Float =
                if (minVal == maxVal) size.height / 2f
                else (topPad + usableH * (1.0 - (v - minVal) / range)).toFloat()

            val linePath = Path()
            val fillPath = Path()
            points.forEachIndexed { idx, pt ->
                val x = xFor(idx)
                val y = yFor(pt.balance)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(xFor(points.lastIndex), size.height)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.14f), Color.Transparent),
                ),
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawCircle(
                color = lineColor,
                radius = 3.5.dp.toPx(),
                center = Offset(xFor(points.lastIndex), yFor(points.last().balance)),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (hidden) "Mín. $MONEY_MASK" else "Mín. ${formatMoney(minVal, currency)}",
                style = typography.axisLabel,
                color = colors.textMuted,
            )
            Text(
                text = if (hidden) "Máx. $MONEY_MASK" else "Máx. ${formatMoney(maxVal, currency)}",
                style = typography.axisLabel,
                color = colors.textMuted,
            )
        }
    }
}
