package com.javiimiralles.openmoney.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.StatsPeriod
import com.javiimiralles.openmoney.domain.StatsPeriodRange
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.components.CategoryDonutChart
import com.javiimiralles.openmoney.ui.components.MaikelAvatar
import com.javiimiralles.openmoney.ui.components.MonthlyBarsChart
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.SegmentedOption
import com.javiimiralles.openmoney.ui.components.StatsPeriodPicker
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing

private const val REPORT_CURRENCY = "EUR"

private val NET_PERIOD_OPTIONS = listOf(
    SegmentedOption(StatsPeriod.MONTH.label, StatsPeriod.MONTH),
    SegmentedOption(StatsPeriod.SIX_MONTHS.label, StatsPeriod.SIX_MONTHS),
    SegmentedOption(StatsPeriod.YEAR.label, StatsPeriod.YEAR),
    SegmentedOption(StatsPeriod.CUSTOM.label, StatsPeriod.CUSTOM),
)

private val MONTHLY_PERIOD_OPTIONS = listOf(
    SegmentedOption(StatsPeriod.SIX_MONTHS.label, StatsPeriod.SIX_MONTHS),
    SegmentedOption(StatsPeriod.YEAR.label, StatsPeriod.YEAR),
    SegmentedOption(StatsPeriod.CUSTOM.label, StatsPeriod.CUSTOM),
)

@Composable
fun StatsScreen(
    uiState: StatsUiState,
    onNetPeriodChange: (StatsPeriod) -> Unit,
    onNetCustomRangeChange: (StatsPeriodRange) -> Unit,
    onMonthlyPeriodChange: (StatsPeriod) -> Unit,
    onMonthlyCustomRangeChange: (StatsPeriodRange) -> Unit,
    onCategoryPeriodChange: (StatsPeriod) -> Unit,
    onCategoryCustomRangeChange: (StatsPeriodRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val net = uiState.net
    val netTotal = net.income - net.expense - net.investment
    val hasNetData = net.income > 0.0 || net.expense > 0.0 || net.investment > 0.0
    val hasMonthlyData = uiState.monthlySeries.any { it.income > 0.0 || it.expense > 0.0 || it.investment > 0.0 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(rememberScrollState())
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            MaikelAvatar()
            Text(
                text = "Estadísticas",
                style = typography.displayXs,
                color = colors.ink,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(text = "Balance neto", style = typography.bodyMdStrong, color = colors.ink)
            StatsPeriodPicker(
                options = NET_PERIOD_OPTIONS,
                period = uiState.netSelection.period,
                onPeriodChange = onNetPeriodChange,
                customRange = uiState.netSelection.customRange,
                onCustomRangeChange = onNetCustomRangeChange,
            )
            OpenMoneyCard {
                if (uiState.loading || hasNetData) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        NetRow("Ingresos", formatMoney(net.income, REPORT_CURRENCY), colors.positive, false)
                        NetRow("Gastos", formatMoney(net.expense, REPORT_CURRENCY), colors.negative, false)
                        NetRow("Inversiones", formatMoney(net.investment, REPORT_CURRENCY), colors.actionBlue, false)
                        HorizontalDivider(thickness = 1.dp, color = colors.paper)
                        NetRow(
                            "Neto",
                            formatMoney(netTotal, REPORT_CURRENCY),
                            if (netTotal >= 0.0) colors.positive else colors.negative,
                            true,
                        )
                        if (uiState.hasMissingRates) {
                            Text(
                                text = "Alguna divisa no tiene tasa de cambio guardada; se muestra con tasa 1:1.",
                                style = typography.caption,
                                color = colors.warningDeep,
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Sin movimientos en este período.",
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(text = "Comparativa mensual", style = typography.bodyMdStrong, color = colors.ink)
            StatsPeriodPicker(
                options = MONTHLY_PERIOD_OPTIONS,
                period = uiState.monthlySelection.period,
                onPeriodChange = onMonthlyPeriodChange,
                customRange = uiState.monthlySelection.customRange,
                onCustomRangeChange = onMonthlyCustomRangeChange,
            )
            OpenMoneyCard {
                if (uiState.loading || hasMonthlyData) {
                    MonthlyBarsChart(data = uiState.monthlySeries)
                } else {
                    Text(
                        text = "Sin movimientos en este período.",
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(text = "Gastos por categoría", style = typography.bodyMdStrong, color = colors.ink)
            StatsPeriodPicker(
                options = NET_PERIOD_OPTIONS,
                period = uiState.categorySelection.period,
                onPeriodChange = onCategoryPeriodChange,
                customRange = uiState.categorySelection.customRange,
                onCustomRangeChange = onCategoryCustomRangeChange,
            )
            OpenMoneyCard {
                if (uiState.loading || uiState.breakdown.isNotEmpty()) {
                    CategoryDonutChart(segments = uiState.breakdown, currency = REPORT_CURRENCY)
                } else {
                    Text(
                        text = "Sin gastos en este período.",
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                }
            }
        }
    }
}

@Composable
private fun NetRow(label: String, value: String, valueColor: Color, boldLabel: Boolean) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (boldLabel) typography.bodyMdStrong else typography.bodyMd,
            color = if (boldLabel) colors.ink else colors.graphite,
        )
        Text(
            text = value,
            style = typography.bodyMdStrong,
            color = valueColor,
        )
    }
}
