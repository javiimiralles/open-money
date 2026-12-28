package com.javiimiralles.openmoney.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.javiimiralles.openmoney.domain.StatsPeriod
import com.javiimiralles.openmoney.domain.StatsPeriodRange
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.CategoryDonutChart
import com.javiimiralles.openmoney.ui.components.MonthlyBarsChart
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.SegmentedOption
import com.javiimiralles.openmoney.ui.components.StatsPeriodPicker
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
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
            .background(colors.canvas)
            .verticalScroll(rememberScrollState())
            .padding(bottom = Spacing.xxl),
    ) {
        Text(
            text = "Estadísticas",
            style = typography.screenTitle,
            color = colors.ink,
            modifier = Modifier
                .padding(horizontal = Spacing.screen)
                .padding(top = Spacing.md, bottom = Spacing.lg),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screen)
                .padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(text = "Balance neto", style = typography.sectionTitle, color = colors.ink)
            StatsPeriodPicker(
                options = NET_PERIOD_OPTIONS,
                period = uiState.netSelection.period,
                onPeriodChange = onNetPeriodChange,
                customRange = uiState.netSelection.customRange,
                onCustomRangeChange = onNetCustomRangeChange,
            )
            if (hasNetData) {
                Column(modifier = Modifier.padding(top = Spacing.xs)) {
                    Text(
                        text = "Resultado del período · EUR",
                        style = typography.captionMedium,
                        color = colors.textMuted,
                    )
                    Spacer(modifier = Modifier.height(Spacing.xxs))
                    val prefix = if (netTotal > 0.0) "+" else ""
                    Text(
                        text = "$prefix${formatMoney(netTotal, REPORT_CURRENCY)}",
                        style = typography.headlineAmount,
                        color = if (netTotal >= 0.0) colors.positive else colors.negative,
                    )
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.lg),
                    color = colors.surfaceSubtle,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        NetRow("Ingresos", "+${formatMoney(net.income, REPORT_CURRENCY)}", colors.positive)
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Spacing.lg),
                            thickness = Hairline.width,
                            color = colors.border,
                        )
                        NetRow("Gastos", formatMoney(-net.expense, REPORT_CURRENCY), colors.ink)
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Spacing.lg),
                            thickness = Hairline.width,
                            color = colors.border,
                        )
                        NetRow("Inversiones", formatMoney(-net.investment, REPORT_CURRENCY), colors.investment)
                    }
                }
                if (uiState.hasMissingRates) {
                    OpenMoneyCard(
                        variant = CardVariant.Warning,
                        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                    ) {
                        Text(
                            text = "Alguna divisa no tiene tasa de cambio guardada; se estima 1:1.",
                            style = typography.caption,
                            color = colors.warning,
                        )
                    }
                }
            } else if (!uiState.loading) {
                OpenMoneyCard(variant = CardVariant.Tonal) {
                    Text(
                        text = "Sin movimientos en este período.",
                        style = typography.bodySm,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        HorizontalDivider(thickness = Hairline.width, color = colors.border)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screen, vertical = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(text = "Comparativa mensual", style = typography.sectionTitle, color = colors.ink)
            StatsPeriodPicker(
                options = MONTHLY_PERIOD_OPTIONS,
                period = uiState.monthlySelection.period,
                onPeriodChange = onMonthlyPeriodChange,
                customRange = uiState.monthlySelection.customRange,
                onCustomRangeChange = onMonthlyCustomRangeChange,
            )
            if (hasMonthlyData) {
                MonthlyBarsChart(
                    data = uiState.monthlySeries,
                    modifier = Modifier.padding(top = Spacing.xs),
                )
            } else if (!uiState.loading) {
                OpenMoneyCard(variant = CardVariant.Tonal) {
                    Text(
                        text = "Sin movimientos en este período.",
                        style = typography.bodySm,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        HorizontalDivider(thickness = Hairline.width, color = colors.border)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screen, vertical = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(text = "Gastos por categoría", style = typography.sectionTitle, color = colors.ink)
            StatsPeriodPicker(
                options = NET_PERIOD_OPTIONS,
                period = uiState.categorySelection.period,
                onPeriodChange = onCategoryPeriodChange,
                customRange = uiState.categorySelection.customRange,
                onCustomRangeChange = onCategoryCustomRangeChange,
            )
            if (uiState.breakdown.isNotEmpty()) {
                CategoryDonutChart(
                    segments = uiState.breakdown,
                    currency = REPORT_CURRENCY,
                    modifier = Modifier.padding(top = Spacing.xs),
                )
            } else if (!uiState.loading) {
                OpenMoneyCard(variant = CardVariant.Tonal) {
                    Text(
                        text = "Sin gastos en este período.",
                        style = typography.bodySm,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun NetRow(label: String, value: String, valueColor: Color) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = typography.bodyMd,
            color = colors.textSecondary,
        )
        Text(
            text = value,
            style = typography.amountMd,
            color = valueColor,
        )
    }
}
