package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.CategorySegment
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.chartColorAt
import kotlin.math.max
import kotlin.math.roundToInt

private val DONUT_SIZE = 204.dp
private val DONUT_STROKE = 18.dp
private const val SEGMENT_GAP_DEGREES = 2.0f

@Composable
fun CategoryDonutChart(
    segments: List<CategorySegment>,
    currency: String,
    modifier: Modifier = Modifier,
) {
    if (segments.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val total = segments.sumOf { it.total }
    val gapDegrees = if (segments.size > 1) SEGMENT_GAP_DEGREES else 0f

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(DONUT_SIZE)) {
                val strokePx = DONUT_STROKE.toPx()
                val diameter = size.minDimension - strokePx
                val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                val arcSize = Size(diameter, diameter)
                var startAngle = -90f

                segments.forEachIndexed { index, segment ->
                    val sweep = (segment.share * 360.0).toFloat()
                    val visibleSweep = max(sweep - gapDegrees, 0f)
                    val color = if (segment.others) colors.textMuted else chartColorAt(index, colors.isDark)
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = visibleSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt),
                    )
                    startAngle += sweep
                }
            }
            Column(
                modifier = Modifier.widthIn(max = DONUT_SIZE - DONUT_STROKE * 2 - Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Text(
                    text = "Total gastos",
                    style = typography.caption,
                    color = colors.textMuted,
                    maxLines = 1,
                )
                Text(
                    text = formatMoney(total, currency),
                    style = typography.amountMd,
                    color = colors.ink,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.sm),
        ) {
            segments.forEachIndexed { index, segment ->
                val color = if (segment.others) colors.textMuted else chartColorAt(index, colors.isDark)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.sm + 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(color),
                    )
                    Text(
                        text = segment.name,
                        style = typography.bodySmMedium,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${(segment.share * 100.0).roundToInt()} %",
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = colors.textMuted,
                        textAlign = TextAlign.End,
                        modifier = Modifier.widthIn(min = 38.dp),
                    )
                    Text(
                        text = formatMoney(segment.total, currency),
                        style = typography.amountSm,
                        color = colors.ink,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier.widthIn(min = 84.dp),
                    )
                }
                if (index < segments.lastIndex) {
                    HorizontalDivider(thickness = Hairline.width, color = colors.borderSubtle)
                }
            }
        }
    }
}
