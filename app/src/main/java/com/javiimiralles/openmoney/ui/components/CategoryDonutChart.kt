package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.EnhancedCategorySegment
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.formatPercent
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.chartColorAt
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

private val DONUT_SIZE = 208.dp
private val DONUT_STROKE = 18.dp
private const val SEGMENT_GAP_DEGREES = 2.0f

@Composable
fun CategoryDonutChart(
    segments: List<EnhancedCategorySegment>,
    currency: String,
    modifier: Modifier = Modifier,
    centerLabel: String = "Total gastos",
    selectedIndex: Int? = null,
    onSegmentSelect: ((Int?) -> Unit)? = null,
    onViewMovements: ((EnhancedCategorySegment) -> Unit)? = null,
) {
    if (segments.isEmpty()) return

    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val total = segments.sumOf { it.totalEur }
    val gapDegrees = if (segments.size > 1) SEGMENT_GAP_DEGREES else 0f
    val selectedSegment = selectedIndex?.let { segments.getOrNull(it) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .size(DONUT_SIZE)
                    .pointerInput(segments, selectedIndex, onSegmentSelect) {
                        if (onSegmentSelect == null) return@pointerInput
                        detectTapGestures { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = offset.x - cx
                            val dy = offset.y - cy
                            val dist = hypot(dx, dy)
                            val outer = size.width / 2f
                            val inner = outer - DONUT_STROKE.toPx() * 2f
                            if (dist < inner) {
                                onSegmentSelect(null)
                                return@detectTapGestures
                            }
                            if (dist > outer + 12.dp.toPx()) return@detectTapGestures
                            var angle = (atan2(dy, dx) * 180.0 / PI).toFloat() + 90f
                            if (angle < 0f) angle += 360f
                            var cursor = 0f
                            segments.forEachIndexed { idx, seg ->
                                val sweep = (seg.share * 360.0).toFloat()
                                if (angle >= cursor && angle < cursor + sweep) {
                                    onSegmentSelect(if (selectedIndex == idx) null else idx)
                                    return@detectTapGestures
                                }
                                cursor += sweep
                            }
                        }
                    },
            ) {
                val strokePx = DONUT_STROKE.toPx()
                val activeStrokePx = strokePx + 4.dp.toPx()
                val diameter = size.minDimension - activeStrokePx
                val topLeft = Offset(activeStrokePx / 2f, activeStrokePx / 2f)
                val arcSize = Size(diameter, diameter)
                var startAngle = -90f

                segments.forEachIndexed { index, segment ->
                    val sweep = (segment.share * 360.0).toFloat()
                    val visibleSweep = max(sweep - gapDegrees, 0f)
                    val baseColor = if (segment.others) colors.textMuted else chartColorAt(index, colors.isDark)
                    val isDimmed = selectedIndex != null && selectedIndex != index
                    val isSelected = selectedIndex == index
                    drawArc(
                        color = if (isDimmed) baseColor.copy(alpha = 0.28f) else baseColor,
                        startAngle = startAngle,
                        sweepAngle = visibleSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(
                            width = if (isSelected) activeStrokePx else strokePx,
                            cap = StrokeCap.Butt,
                        ),
                    )
                    startAngle += sweep
                }
            }
            Column(
                modifier = Modifier.widthIn(max = DONUT_SIZE - DONUT_STROKE * 2 - Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Text(
                    text = selectedSegment?.name ?: centerLabel,
                    style = typography.caption,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatMoney(selectedSegment?.totalEur ?: total, currency),
                    style = typography.amountMd,
                    color = colors.ink,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (selectedSegment != null) {
                    Text(
                        text = "${(selectedSegment.share * 100.0).roundToInt()} %",
                        style = typography.axisLabel,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.xs),
        ) {
            segments.forEachIndexed { index, segment ->
                val color = if (segment.others) colors.textMuted else chartColorAt(index, colors.isDark)
                val isSelected = selectedIndex == index
                val shape = RoundedCornerShape(Radii.md)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(if (isSelected) colors.surfaceSubtle else colors.canvas)
                        .clickable(enabled = onSegmentSelect != null) {
                            onSegmentSelect?.invoke(if (isSelected) null else index)
                        }
                        .padding(horizontal = Spacing.sm, vertical = Spacing.sm + 2.dp),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = segment.name,
                                style = if (isSelected) typography.bodySmStrong else typography.bodySmMedium,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val meta = buildString {
                                val noun = if (segment.txCount == 1) "mov." else "movs."
                                append("${segment.txCount} $noun")
                                if (segment.budgetLimitEur != null && segment.budgetLimitEur > 0.0) {
                                    append(" · Pres. ${formatMoney(segment.budgetLimitEur, currency)}")
                                }
                            }
                            Text(
                                text = meta,
                                style = typography.axisLabel,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = formatMoney(segment.totalEur, currency),
                                style = typography.amountSm,
                                color = colors.ink,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${(segment.share * 100.0).roundToInt()} %",
                                    style = typography.axisLabel,
                                    color = colors.textMuted,
                                )
                                segment.deltaRatio?.let { ratio ->
                                    Text(
                                        text = formatPercent(ratio),
                                        style = typography.axisLabel,
                                        color = if (ratio <= 0.0) colors.positive else colors.warning,
                                    )
                                }
                            }
                        }
                    }

                    if (isSelected && !segment.others && onViewMovements != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Media: ${formatMoney(segment.averageTicketEur, currency)} / mov.",
                                style = typography.caption.copy(fontFeatureSettings = "tnum"),
                                color = colors.textSecondary,
                                modifier = Modifier.padding(start = 17.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(Radii.sm))
                                    .clickable { onViewMovements(segment) }
                                    .padding(horizontal = Spacing.sm),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Ver movimientos",
                                    style = typography.captionStrong,
                                    color = colors.ink,
                                )
                            }
                        }
                    }
                }
                if (index < segments.lastIndex && !isSelected && selectedIndex != index + 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = Spacing.sm),
                        thickness = Hairline.width,
                        color = colors.borderSubtle,
                    )
                }
            }
        }
    }
}
