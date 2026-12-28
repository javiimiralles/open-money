package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.NetWorthPoint
import com.javiimiralles.openmoney.domain.formatCompactAmount
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

private val LINE_PLOT_HEIGHT = 172.dp
private val LINE_LABEL_HEIGHT = 24.dp
private val LINE_Y_GUTTER = 52.dp
private val LINE_RIGHT_PAD = 8.dp
private const val LINE_TICKS = 4

@Composable
fun NetWorthLineChart(
    points: List<NetWorthPoint>,
    currency: String = "EUR",
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = typography.axisLabel.copy(color = colors.textMuted)
    var selectedIndex by remember(points) { mutableStateOf<Int?>(null) }

    val activePoint = selectedIndex?.let { points.getOrNull(it) } ?: points.last()
    val firstValue = points.first().valueEur
    val delta = activePoint.valueEur - firstValue

    val rawMin = points.minOf { it.valueEur }
    val rawMax = points.maxOf { it.valueEur }
    val (yMin, yMax) = computeRangeBounds(rawMin, rawMax)
    val span = (yMax - yMin).coerceAtLeast(1.0)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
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
                val dateLabel = if (activePoint.dateKey.length == 10) {
                    formatDateEs(activePoint.dateKey)
                } else {
                    activePoint.label
                }
                Text(
                    text = if (selectedIndex != null) dateLabel else "Cierre del período · $dateLabel",
                    style = typography.caption,
                    color = colors.textMuted,
                )
                Text(
                    text = formatMoney(activePoint.valueEur, currency),
                    style = typography.amountMd,
                    color = colors.ink,
                )
            }
            val prefix = if (delta > 0.0) "+" else ""
            Text(
                text = "$prefix${formatMoney(delta, currency)}",
                style = typography.amountSm,
                color = when {
                    delta > 0.0 -> colors.positive
                    delta < 0.0 -> colors.negative
                    else -> colors.textSecondary
                },
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(LINE_PLOT_HEIGHT + LINE_LABEL_HEIGHT)
                .pointerInput(points) {
                    val yGutterPx = LINE_Y_GUTTER.toPx()
                    val rightPadPx = LINE_RIGHT_PAD.toPx()
                    val plotWidth = (size.width - yGutterPx - rightPadPx).coerceAtLeast(1f)
                    fun indexAt(x: Float): Int {
                        if (points.size <= 1) return 0
                        val ratio = ((x - yGutterPx) / plotWidth).coerceIn(0f, 1f)
                        return (ratio * (points.size - 1)).roundToInt()
                    }
                    detectTapGestures { offset ->
                        val hit = indexAt(offset.x)
                        selectedIndex = if (selectedIndex == hit) null else hit
                    }
                }
                .pointerInput(points) {
                    val yGutterPx = LINE_Y_GUTTER.toPx()
                    val rightPadPx = LINE_RIGHT_PAD.toPx()
                    val plotWidth = (size.width - yGutterPx - rightPadPx).coerceAtLeast(1f)
                    fun indexAt(x: Float): Int {
                        if (points.size <= 1) return 0
                        val ratio = ((x - yGutterPx) / plotWidth).coerceIn(0f, 1f)
                        return (ratio * (points.size - 1)).roundToInt()
                    }
                    detectHorizontalDragGestures(
                        onDragEnd = { selectedIndex = null },
                        onDragCancel = { selectedIndex = null },
                        onHorizontalDrag = { change, _ ->
                            selectedIndex = indexAt(change.position.x)
                        },
                    )
                },
        ) {
            val plotHeightPx = LINE_PLOT_HEIGHT.toPx()
            val yGutterPx = LINE_Y_GUTTER.toPx()
            val rightPadPx = LINE_RIGHT_PAD.toPx()
            val topPadPx = 10.dp.toPx()
            val usableHeight = (plotHeightPx - topPadPx).coerceAtLeast(1f)
            val plotWidth = (size.width - yGutterPx - rightPadPx).coerceAtLeast(1f)

            fun xFor(index: Int): Float =
                if (points.size <= 1) yGutterPx + plotWidth / 2f
                else yGutterPx + (index.toFloat() / (points.size - 1)) * plotWidth

            fun yFor(value: Double): Float =
                (topPadPx + usableHeight * (1.0 - (value - yMin) / span)).toFloat()

            for (i in 0 until LINE_TICKS) {
                val tickValue = yMin + (span * i) / (LINE_TICKS - 1)
                val y = yFor(tickValue)
                drawLine(
                    color = if (i == 0) colors.border else colors.borderSubtle,
                    start = Offset(yGutterPx, y),
                    end = Offset(size.width - rightPadPx, y),
                    strokeWidth = 1.dp.toPx(),
                )
                val measured = textMeasurer.measure(formatCompactAmount(tickValue), style = axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        x = (yGutterPx - Spacing.sm.toPx() - measured.size.width).coerceAtLeast(0f),
                        y = y - measured.size.height / 2f,
                    ),
                )
            }

            if (yMin < 0.0 && yMax > 0.0) {
                val zeroY = yFor(0.0)
                drawLine(
                    color = colors.textMuted,
                    start = Offset(yGutterPx, zeroY),
                    end = Offset(size.width - rightPadPx, zeroY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                )
            }

            val linePath = Path()
            val areaPath = Path()
            points.forEachIndexed { index, pt ->
                val x = xFor(index)
                val y = yFor(pt.valueEur)
                if (index == 0) {
                    linePath.moveTo(x, y)
                    areaPath.moveTo(x, plotHeightPx)
                    areaPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    areaPath.lineTo(x, y)
                }
            }
            areaPath.lineTo(xFor(points.lastIndex), plotHeightPx)
            areaPath.close()

            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(colors.ink.copy(alpha = 0.12f), Color.Transparent),
                    startY = topPadPx,
                    endY = plotHeightPx,
                ),
            )
            drawPath(
                path = linePath,
                color = colors.ink,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            val labelIndices = pickSparseLabelIndices(points.size, maxLabels = 6)
            labelIndices.forEach { index ->
                val measured = textMeasurer.measure(points[index].label, style = axisStyle)
                val rawX = xFor(index) - measured.size.width / 2f
                val clampedX = rawX.coerceIn(yGutterPx, size.width - rightPadPx - measured.size.width)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(clampedX, plotHeightPx + 6.dp.toPx()),
                )
            }

            val highlightIdx = selectedIndex ?: points.lastIndex
            val hx = xFor(highlightIdx)
            val hy = yFor(points[highlightIdx].valueEur)
            if (selectedIndex != null) {
                drawLine(
                    color = colors.border,
                    start = Offset(hx, topPadPx),
                    end = Offset(hx, plotHeightPx),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            drawCircle(
                color = colors.canvas,
                radius = 5.5.dp.toPx(),
                center = Offset(hx, hy),
            )
            drawCircle(
                color = colors.ink,
                radius = 3.8.dp.toPx(),
                center = Offset(hx, hy),
            )
        }
    }
}

private fun computeRangeBounds(rawMin: Double, rawMax: Double): Pair<Double, Double> {
    if (rawMin == rawMax) {
        val pad = max(absOrOne(rawMax) * 0.1, 10.0)
        return (rawMin - pad) to (rawMax + pad)
    }
    val span = rawMax - rawMin
    val paddedMin = if (rawMin >= 0.0 && rawMin - span * 0.15 < 0.0) 0.0 else rawMin - span * 0.1
    val paddedMax = rawMax + span * 0.12
    val roughStep = (paddedMax - paddedMin) / (LINE_TICKS - 1)
    val mag = 10.0.pow(floor(log10(roughStep.coerceAtLeast(1e-6))))
    val norm = roughStep / mag
    val niceStep = when {
        norm <= 1.0 -> 1.0
        norm <= 2.0 -> 2.0
        norm <= 2.5 -> 2.5
        norm <= 5.0 -> 5.0
        else -> 10.0
    } * mag
    val niceMin = floor(paddedMin / niceStep) * niceStep
    val niceMax = ceil(paddedMax / niceStep) * niceStep
    return niceMin to max(niceMax, niceMin + niceStep * (LINE_TICKS - 1))
}

private fun absOrOne(value: Double): Double = kotlin.math.abs(value).coerceAtLeast(1.0)

private fun pickSparseLabelIndices(size: Int, maxLabels: Int): List<Int> {
    if (size <= maxLabels) return (0 until size).toList()
    val step = ceil((size - 1).toDouble() / (maxLabels - 1)).toInt().coerceAtLeast(1)
    val indices = mutableListOf<Int>()
    var i = 0
    while (i < size) {
        indices.add(i)
        i += step
    }
    if (indices.last() != size - 1) {
        if (size - 1 - indices.last() < step / 2 && indices.size > 1) {
            indices[indices.lastIndex] = size - 1
        } else {
            indices.add(size - 1)
        }
    }
    return indices
}
