package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.HeatmapDayCell
import com.javiimiralles.openmoney.domain.MonthlyHeatmapData
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private val HEATMAP_HEADERS = listOf("L", "M", "X", "J", "V", "S", "D")

@Composable
fun SpendingHeatmap(
    data: MonthlyHeatmapData,
    currency: String = "EUR",
    onViewDay: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var selectedDate by remember(data.yearMonth) { mutableStateOf<String?>(null) }
    val selectedCell = selectedDate?.let { date -> data.cells.firstOrNull { it.date == date } }

    val paddedCells: List<HeatmapDayCell?> = buildList {
        repeat(data.leadingEmptySlots) { add(null) }
        addAll(data.cells)
        while (size % 7 != 0) add(null)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            HEATMAP_HEADERS.forEach { header ->
                Text(
                    text = header,
                    style = typography.axisLabel,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        paddedCells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                week.forEach { cell ->
                    if (cell == null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        )
                    } else {
                        val isSelected = selectedDate == cell.date
                        val bgColor = when (cell.intensityLevel) {
                            1 -> colors.ink.copy(alpha = 0.14f)
                            2 -> colors.ink.copy(alpha = 0.30f)
                            3 -> colors.ink.copy(alpha = 0.56f)
                            4 -> colors.ink.copy(alpha = 0.88f)
                            else -> colors.surfaceSubtle
                        }
                        val textColor = when (cell.intensityLevel) {
                            3, 4 -> colors.onInk
                            0 -> colors.textMuted
                            else -> colors.ink
                        }
                        val shape = RoundedCornerShape(Radii.xs)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(shape)
                                .background(bgColor)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(1.5.dp, colors.ink, shape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable {
                                    selectedDate = if (isSelected) null else cell.date
                                }
                                .semantics {
                                    contentDescription = "${formatDateEs(cell.date)}: ${formatMoney(cell.totalEur, currency)}"
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${cell.dayOfMonth}",
                                style = typography.axisLabel,
                                color = textColor,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.xxs),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Menos", style = typography.axisLabel, color = colors.textMuted)
            Row(
                modifier = Modifier.padding(horizontal = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                listOf(
                    colors.surfaceSubtle,
                    colors.ink.copy(alpha = 0.14f),
                    colors.ink.copy(alpha = 0.30f),
                    colors.ink.copy(alpha = 0.56f),
                    colors.ink.copy(alpha = 0.88f),
                ).forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(swatch),
                    )
                }
            }
            Text("Más", style = typography.axisLabel, color = colors.textMuted)
        }

        if (selectedCell != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radii.md))
                    .background(colors.surfaceSubtle)
                    .padding(start = Spacing.md, end = Spacing.sm, top = Spacing.xs, bottom = Spacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                ) {
                    Text(
                        text = formatDateEs(selectedCell.date),
                        style = typography.captionStrong,
                        color = colors.ink,
                    )
                    val noun = if (selectedCell.txCount == 1) "gasto" else "gastos"
                    Text(
                        text = if (selectedCell.txCount > 0) {
                            "${formatMoney(selectedCell.totalEur, currency)} · ${selectedCell.txCount} $noun"
                        } else {
                            "Sin gastos registrados"
                        },
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = colors.textSecondary,
                    )
                }
                if (selectedCell.txCount > 0) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(Radii.sm))
                            .clickable { onViewDay(selectedCell.date) }
                            .padding(horizontal = Spacing.md),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Ver día",
                            style = typography.captionStrong,
                            color = colors.ink,
                        )
                    }
                }
            }
        }
    }
}
