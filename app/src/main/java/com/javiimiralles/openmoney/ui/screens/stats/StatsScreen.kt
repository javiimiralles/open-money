package com.javiimiralles.openmoney.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.EnhancedCategorySegment
import com.javiimiralles.openmoney.domain.PeriodDelta
import com.javiimiralles.openmoney.domain.StatsPeriod
import com.javiimiralles.openmoney.domain.StatsPeriodRange
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.formatPercent
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.CategoryDonutChart
import com.javiimiralles.openmoney.ui.components.CategoryTrendMiniChart
import com.javiimiralles.openmoney.ui.components.CumulativePaceChart
import com.javiimiralles.openmoney.ui.components.DateField
import com.javiimiralles.openmoney.ui.components.MonthlyBarsChart
import com.javiimiralles.openmoney.ui.components.NetWorthLineChart
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.OpenMoneyProgressBar
import com.javiimiralles.openmoney.ui.components.SavingsRateChart
import com.javiimiralles.openmoney.ui.components.SegmentedControl
import com.javiimiralles.openmoney.ui.components.SegmentedOption
import com.javiimiralles.openmoney.ui.components.SpendingHeatmap
import com.javiimiralles.openmoney.ui.components.WeekdayBarsChart
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.chartColorAt
import java.time.YearMonth
import kotlin.math.roundToInt

private const val REPORT_CURRENCY = "EUR"

private val STATS_TAB_OPTIONS = listOf(
    SegmentedOption("Resumen", StatsTab.SUMMARY),
    SegmentedOption("Evolución", StatsTab.EVOLUTION),
    SegmentedOption("Categorías", StatsTab.CATEGORIES),
    SegmentedOption("Patrones", StatsTab.PATTERNS),
)

private val PERIOD_OPTIONS = listOf(
    SegmentedOption("Mes", StatsPeriod.MONTH),
    SegmentedOption("3M", StatsPeriod.THREE_MONTHS),
    SegmentedOption("6M", StatsPeriod.SIX_MONTHS),
    SegmentedOption("Año", StatsPeriod.YEAR),
    SegmentedOption("Rango", StatsPeriod.CUSTOM),
)

private val CATEGORY_TYPE_OPTIONS = listOf(
    SegmentedOption("Gastos", TransactionType.EXPENSE),
    SegmentedOption("Ingresos", TransactionType.INCOME),
    SegmentedOption("Inversiones", TransactionType.INVESTMENT),
)

private val MONTH_NAMES_FULL_ES = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
)

private fun formatMonthTitleEs(ym: YearMonth): String =
    "${MONTH_NAMES_FULL_ES[ym.monthValue - 1]} ${ym.year}"

@Composable
fun StatsScreen(
    uiState: StatsUiState,
    onTabChange: (StatsTab) -> Unit,
    onPeriodChange: (StatsPeriod) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCustomRangeChange: (StatsPeriodRange) -> Unit,
    onCategoryTypeChange: (TransactionType) -> Unit,
    onSelectCategoryIndex: (Int?) -> Unit,
    onViewCategoryMovements: (EnhancedCategorySegment) -> Unit,
    onViewDayMovements: (String) -> Unit,
    onViewMerchantMovements: (String) -> Unit,
    onOpenTransaction: (Long) -> Unit,
    onOpenExchangeRates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .verticalScroll(rememberScrollState())
            .padding(bottom = Spacing.xxl),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screen)
                .padding(top = Spacing.md, bottom = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(
                text = "Estadísticas",
                style = typography.screenTitle,
                color = colors.ink,
            )
            SegmentedControl(
                options = STATS_TAB_OPTIONS,
                value = uiState.tab,
                onChange = onTabChange,
            )
            SegmentedControl(
                options = PERIOD_OPTIONS,
                value = uiState.period,
                onChange = onPeriodChange,
            )
            if (uiState.period == StatsPeriod.MONTH) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onPreviousMonth) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Mes anterior",
                            tint = colors.ink,
                        )
                    }
                    Text(
                        text = formatMonthTitleEs(uiState.selectedMonth),
                        style = typography.sectionTitle,
                        color = colors.ink,
                    )
                    IconButton(onClick = onNextMonth) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Mes siguiente",
                            tint = colors.ink,
                        )
                    }
                }
            } else if (uiState.period == StatsPeriod.CUSTOM) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    DateField(
                        label = "Desde",
                        value = uiState.customRange.fromDate,
                        clearable = false,
                        onChange = { iso ->
                            if (iso != null) onCustomRangeChange(uiState.customRange.copy(fromDate = iso))
                        },
                        modifier = Modifier.weight(1f),
                    )
                    DateField(
                        label = "Hasta",
                        value = uiState.customRange.toDate,
                        clearable = false,
                        onChange = { iso ->
                            if (iso != null) onCustomRangeChange(uiState.customRange.copy(toDate = iso))
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (uiState.hasMissingRates) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radii.lg))
                        .clickable(onClick = onOpenExchangeRates),
                ) {
                    OpenMoneyCard(
                        variant = CardVariant.Warning,
                        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                    ) {
                        Text(
                            text = "Alguna divisa no tiene tasa guardada; se estima 1:1. Pulsa para configurar.",
                            style = typography.caption,
                            color = colors.warning,
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = Hairline.width, color = colors.border)

        when (uiState.tab) {
            StatsTab.SUMMARY -> SummaryTabContent(uiState)
            StatsTab.EVOLUTION -> EvolutionTabContent(uiState)
            StatsTab.CATEGORIES -> CategoriesTabContent(
                uiState = uiState,
                onCategoryTypeChange = onCategoryTypeChange,
                onSelectCategoryIndex = onSelectCategoryIndex,
                onViewCategoryMovements = onViewCategoryMovements,
            )
            StatsTab.PATTERNS -> PatternsTabContent(
                uiState = uiState,
                onViewDayMovements = onViewDayMovements,
                onViewMerchantMovements = onViewMerchantMovements,
                onOpenTransaction = onOpenTransaction,
            )
        }
    }
}

@Composable
private fun SummaryTabContent(uiState: StatsUiState) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val net = uiState.net
    val netTotal = net.income - net.expense - net.investment
    val hasNetData = net.income > 0.0 || net.expense > 0.0 || net.investment > 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screen, vertical = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        if (!hasNetData && !uiState.loading) {
            OpenMoneyCard(variant = CardVariant.Tonal) {
                Text(
                    text = "Sin movimientos en este período.",
                    style = typography.bodySm,
                    color = colors.textSecondary,
                )
            }
            return
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text("Balance neto · EUR", style = typography.captionMedium, color = colors.textMuted)
            val prefix = if (netTotal > 0.0) "+" else ""
            Text(
                text = "$prefix${formatMoney(netTotal, REPORT_CURRENCY)}",
                style = typography.headlineAmount,
                color = if (netTotal >= 0.0) colors.positive else colors.negative,
            )
            val prevDelta = uiState.netDelta.deltaAmount
            if (kotlin.math.abs(prevDelta) > 0.01) {
                val deltaPrefix = if (prevDelta > 0.0) "+" else ""
                Text(
                    text = "$deltaPrefix${formatMoney(prevDelta, REPORT_CURRENCY)} vs. período anterior",
                    style = typography.caption.copy(fontFeatureSettings = "tnum"),
                    color = if (prevDelta >= 0.0) colors.positive else colors.negative,
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radii.lg),
            color = colors.surfaceSubtle,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                NetDeltaRow("Ingresos", "+${formatMoney(net.income, REPORT_CURRENCY)}", colors.positive, uiState.incomeDelta, higherIsBetter = true)
                HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.lg), thickness = Hairline.width, color = colors.border)
                NetDeltaRow("Gastos", formatMoney(-net.expense, REPORT_CURRENCY), colors.ink, uiState.expenseDelta, higherIsBetter = false)
                HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.lg), thickness = Hairline.width, color = colors.border)
                NetDeltaRow("Inversiones", formatMoney(-net.investment, REPORT_CURRENCY), colors.investment, uiState.investmentDelta, higherIsBetter = true)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text("Indicadores clave", style = typography.sectionTitle, color = colors.ink)
            val kpis = uiState.kpis
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                KpiTile(
                    label = "Tasa de ahorro",
                    value = kpis.savingsRate?.let(::formatPercent) ?: "—",
                    valueColor = when {
                        kpis.savingsRate == null -> colors.textMuted
                        kpis.savingsRate >= 0.0 -> colors.positive
                        else -> colors.negative
                    },
                    modifier = Modifier.weight(1f),
                )
                KpiTile(
                    label = "Gasto medio / día",
                    value = formatMoney(kpis.dailyAverageExpense, REPORT_CURRENCY),
                    valueColor = colors.ink,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                val thirdLabel = if (kpis.projectedMonthEndExpense != null) "Proyección mes" else "Media mensual"
                val thirdVal = kpis.projectedMonthEndExpense ?: kpis.monthlyAverageExpense
                KpiTile(
                    label = thirdLabel,
                    value = formatMoney(thirdVal, REPORT_CURRENCY),
                    valueColor = colors.ink,
                    modifier = Modifier.weight(1f),
                )
                KpiTile(
                    label = "Días sin gasto",
                    value = "${kpis.noSpendDays} / ${kpis.elapsedDays}",
                    valueColor = colors.ink,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (net.income > 0.0) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Distribución del ingreso", style = typography.sectionTitle, color = colors.ink)
                val expShare = (net.expense / net.income).coerceAtLeast(0.0)
                val invShare = (net.investment / net.income).coerceAtLeast(0.0)
                val savShare = (1.0 - expShare - invShare).coerceAtLeast(0.0)
                val barSum = (expShare + invShare + savShare).coerceAtLeast(0.01)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(Radii.pill)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (expShare > 0.0) Box(Modifier.weight((expShare / barSum).toFloat().coerceAtLeast(0.02f)).fillMaxHeight().background(colors.ink))
                    if (invShare > 0.0) Box(Modifier.weight((invShare / barSum).toFloat().coerceAtLeast(0.02f)).fillMaxHeight().background(colors.investment))
                    if (savShare > 0.0) Box(Modifier.weight((savShare / barSum).toFloat().coerceAtLeast(0.02f)).fillMaxHeight().background(colors.positive))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Gastos ${(expShare * 100).roundToInt()} %", style = typography.axisLabel, color = colors.ink)
                    Text("Inversión ${(invShare * 100).roundToInt()} %", style = typography.axisLabel, color = colors.investment)
                    Text("Ahorro ${(savShare * 100).roundToInt()} %", style = typography.axisLabel, color = colors.positive)
                }
            }
        }

        val fvv = uiState.fixedVsVariable
        if (fvv.fixedEur > 0.0 || fvv.variableEur > 0.0) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Gastos fijos vs. variables", style = typography.sectionTitle, color = colors.ink)
                OpenMoneyCard(variant = CardVariant.Tonal) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        OpenMoneyProgressBar(
                            progress = fvv.fixedShare.toFloat(),
                            height = 8.dp,
                            fillColor = colors.ink,
                            trackColor = colors.border,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Fijos (recurrentes)", style = typography.caption, color = colors.textMuted)
                                Text(
                                    text = "${formatMoney(fvv.fixedEur, REPORT_CURRENCY)} · ${(fvv.fixedShare * 100).roundToInt()} %",
                                    style = typography.amountSm,
                                    color = colors.ink,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Variables (manuales)", style = typography.caption, color = colors.textMuted)
                                Text(
                                    text = "${formatMoney(fvv.variableEur, REPORT_CURRENCY)} · ${(fvv.variableShare * 100).roundToInt()} %",
                                    style = typography.amountSm,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.currencyAllocation.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Patrimonio por divisa", style = typography.sectionTitle, color = colors.ink)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.lg),
                    color = colors.surfaceSubtle,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        uiState.currencyAllocation.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(item.currency, style = typography.bodySmStrong, color = colors.ink)
                                    if (item.currency != "EUR") {
                                        Text(
                                            text = formatMoney(item.nativeTotal, item.currency),
                                            style = typography.axisLabel,
                                            color = colors.textMuted,
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = formatMoney(item.eurTotal, REPORT_CURRENCY),
                                        style = typography.amountSm,
                                        color = colors.ink,
                                    )
                                    Text(
                                        text = "${(item.share * 100).roundToInt()} %",
                                        style = typography.axisLabel,
                                        color = colors.textMuted,
                                    )
                                }
                            }
                            if (idx < uiState.currencyAllocation.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.lg), thickness = Hairline.width, color = colors.border)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EvolutionTabContent(uiState: StatsUiState) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val hasMonthlyData = uiState.monthlySeries.any { it.income > 0.0 || it.expense > 0.0 || it.investment > 0.0 }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screen, vertical = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text("Evolución del patrimonio neto", style = typography.sectionTitle, color = colors.ink)
            if (uiState.netWorthHistory.isNotEmpty()) {
                NetWorthLineChart(points = uiState.netWorthHistory, currency = REPORT_CURRENCY)
            } else {
                EmptyStatsCard("Sin datos suficientes para trazar la evolución.")
            }
        }

        HorizontalDivider(thickness = Hairline.width, color = colors.border)

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text("Comparativa mensual", style = typography.sectionTitle, color = colors.ink)
            if (hasMonthlyData) {
                MonthlyBarsChart(data = uiState.monthlySeries, currency = REPORT_CURRENCY)
            } else {
                EmptyStatsCard("Sin movimientos en este período.")
            }
        }

        HorizontalDivider(thickness = Hairline.width, color = colors.border)

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text("Ritmo de gasto del mes", style = typography.sectionTitle, color = colors.ink)
            if (uiState.cumulativePace.points.any { it.previousEur > 0.0 || (it.currentEur ?: 0.0) > 0.0 }) {
                CumulativePaceChart(summary = uiState.cumulativePace, currency = REPORT_CURRENCY)
            } else {
                EmptyStatsCard("Sin gastos para comparar el ritmo mensual.")
            }
        }

        HorizontalDivider(thickness = Hairline.width, color = colors.border)

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text("Tasa de ahorro mensual", style = typography.sectionTitle, color = colors.ink)
            if (uiState.savingsRateSeries.any { it.rate != null }) {
                SavingsRateChart(points = uiState.savingsRateSeries, currency = REPORT_CURRENCY)
            } else {
                EmptyStatsCard("Sin ingresos suficientes para calcular la tasa de ahorro.")
            }
        }
    }
}

@Composable
private fun CategoriesTabContent(
    uiState: StatsUiState,
    onCategoryTypeChange: (TransactionType) -> Unit,
    onSelectCategoryIndex: (Int?) -> Unit,
    onViewCategoryMovements: (EnhancedCategorySegment) -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val centerLabel = when (uiState.categoryType) {
        TransactionType.INCOME -> "Total ingresos"
        TransactionType.INVESTMENT -> "Total inversiones"
        else -> "Total gastos"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screen, vertical = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        SegmentedControl(
            options = CATEGORY_TYPE_OPTIONS,
            value = uiState.categoryType,
            onChange = onCategoryTypeChange,
        )
        if (uiState.breakdown.isNotEmpty()) {
            CategoryDonutChart(
                segments = uiState.breakdown,
                currency = REPORT_CURRENCY,
                centerLabel = centerLabel,
                selectedIndex = uiState.selectedCategoryIndex,
                onSegmentSelect = onSelectCategoryIndex,
                onViewMovements = onViewCategoryMovements,
            )
            val selIdx = uiState.selectedCategoryIndex
            val selSeg = selIdx?.let { uiState.breakdown.getOrNull(it) }
            if (selSeg != null && !selSeg.others && uiState.selectedCategoryTrend.isNotEmpty()) {
                OpenMoneyCard(variant = CardVariant.Tonal) {
                    CategoryTrendMiniChart(
                        title = "Últimos 6 meses · ${selSeg.name}",
                        points = uiState.selectedCategoryTrend,
                        accentColor = chartColorAt(selIdx, colors.isDark),
                        currency = REPORT_CURRENCY,
                    )
                }
            }
        } else if (!uiState.loading) {
            EmptyStatsCard("Sin movimientos en este período.")
        }
    }
}

@Composable
private fun PatternsTabContent(
    uiState: StatsUiState,
    onViewDayMovements: (String) -> Unit,
    onViewMerchantMovements: (String) -> Unit,
    onOpenTransaction: (Long) -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screen, vertical = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text("Gasto por día de la semana", style = typography.sectionTitle, color = colors.ink)
            if (uiState.weekdayDistribution.any { it.totalEur > 0.0 }) {
                WeekdayBarsChart(data = uiState.weekdayDistribution, currency = REPORT_CURRENCY)
            } else {
                EmptyStatsCard("Sin gastos en este período.")
            }
        }

        HorizontalDivider(thickness = Hairline.width, color = colors.border)

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            val hmMonth = runCatching { YearMonth.parse(uiState.heatmap.yearMonth) }.getOrNull()
            Text(
                text = hmMonth?.let { "Mapa de calor · ${formatMonthTitleEs(it)}" } ?: "Mapa de calor diario",
                style = typography.sectionTitle,
                color = colors.ink,
            )
            if (uiState.heatmap.cells.isNotEmpty()) {
                SpendingHeatmap(
                    data = uiState.heatmap,
                    currency = REPORT_CURRENCY,
                    onViewDay = onViewDayMovements,
                )
            }
        }

        if (uiState.topExpenses.isNotEmpty()) {
            HorizontalDivider(thickness = Hairline.width, color = colors.border)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Mayores gastos", style = typography.sectionTitle, color = colors.ink)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.lg),
                    color = colors.surfaceSubtle,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        uiState.topExpenses.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTransaction(item.id) }
                                    .padding(horizontal = Spacing.md, vertical = Spacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(Radii.sm))
                                        .background(colors.canvas),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = resolveCategoryIcon(item.icon),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(item.title, style = typography.bodySmMedium, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${item.subtitle} · ${formatDateEs(item.date)}", style = typography.axisLabel, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(formatMoney(item.amountEur, REPORT_CURRENCY), style = typography.amountSm, color = colors.ink)
                            }
                            if (idx < uiState.topExpenses.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.md), thickness = Hairline.width, color = colors.border)
                            }
                        }
                    }
                }
            }
        }

        if (uiState.topMerchants.isNotEmpty()) {
            HorizontalDivider(thickness = Hairline.width, color = colors.border)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Conceptos más frecuentes", style = typography.sectionTitle, color = colors.ink)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.lg),
                    color = colors.surfaceSubtle,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        uiState.topMerchants.forEachIndexed { idx, merchant ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onViewMerchantMovements(merchant.label) }
                                    .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(merchant.label, style = typography.bodySmMedium, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val noun = if (merchant.count == 1) "compra" else "compras"
                                    Text(
                                        text = "${merchant.count} $noun · media ${formatMoney(merchant.averageEur, REPORT_CURRENCY)}",
                                        style = typography.axisLabel,
                                        color = colors.textMuted,
                                    )
                                }
                                Text(formatMoney(merchant.totalEur, REPORT_CURRENCY), style = typography.amountSm, color = colors.ink)
                            }
                            if (idx < uiState.topMerchants.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.lg), thickness = Hairline.width, color = colors.border)
                            }
                        }
                    }
                }
            }
        }

        if (uiState.ticketBuckets.any { it.count > 0 }) {
            HorizontalDivider(thickness = Hairline.width, color = colors.border)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Tamaño de los gastos", style = typography.sectionTitle, color = colors.ink)
                OpenMoneyCard(variant = CardVariant.Tonal) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        uiState.ticketBuckets.forEach { bucket ->
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(bucket.label, style = typography.captionStrong, color = colors.ink)
                                    Text(
                                        text = "${bucket.count} movs. · ${formatMoney(bucket.totalEur, REPORT_CURRENCY)} (${(bucket.amountShare * 100).roundToInt()} %)",
                                        style = typography.axisLabel,
                                        color = colors.textMuted,
                                    )
                                }
                                OpenMoneyProgressBar(
                                    progress = bucket.amountShare.toFloat(),
                                    height = 6.dp,
                                    fillColor = colors.ink,
                                    trackColor = colors.border,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NetDeltaRow(
    label: String,
    value: String,
    valueColor: Color,
    delta: PeriodDelta,
    higherIsBetter: Boolean,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = typography.bodyMd, color = colors.textSecondary)
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            delta.deltaRatio?.let { ratio ->
                val favorable = if (higherIsBetter) ratio >= 0.0 else ratio <= 0.0
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radii.pill))
                        .background(if (favorable) colors.positiveSubtle else colors.warningSubtle)
                        .padding(horizontal = Spacing.xs + 2.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = formatPercent(ratio),
                        style = typography.axisLabel,
                        color = if (favorable) colors.positive else colors.warning,
                    )
                }
            }
            Text(text = value, style = typography.amountMd, color = valueColor)
        }
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Radii.lg),
        color = colors.surfaceSubtle,
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(label, style = typography.caption, color = colors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = typography.amountMd, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun EmptyStatsCard(text: String) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    OpenMoneyCard(variant = CardVariant.Tonal) {
        Text(text = text, style = typography.bodySm, color = colors.textSecondary)
    }
    Spacer(modifier = Modifier.height(Spacing.xxs))
}
