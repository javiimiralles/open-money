package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.RecurringRuleRow
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun RecurringScreen(
    uiState: RecurringUiState,
    onRuleClick: (Long) -> Unit,
    onToggleActive: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val summary = uiState.monthlySummary

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(bottom = Spacing.xxl),
    ) {
        item(key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Text(
                    text = "Ingresos, gastos o transferencias periódicas. Se aplican automáticamente al abrir la app.",
                    style = typography.bodySm,
                    color = colors.textSecondary,
                )
                if (summary.activeCount > 0) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Text(
                                text = "Compromisos mensuales estimados · EUR",
                                style = typography.captionStrong,
                                color = colors.textMuted,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                CommitmentMetric("Ingresos fijos", "+${formatMoney(summary.monthlyIncomeEur, "EUR")}", colors.positive, Modifier.weight(1f))
                                CommitmentMetric("Gastos fijos", formatMoney(-summary.monthlyExpenseEur, "EUR"), colors.ink, Modifier.weight(1f))
                            }
                            HorizontalDivider(thickness = Hairline.width, color = colors.border)
                            val netPrefix = if (summary.monthlyNetEur > 0.0) "+" else ""
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Flujo neto fijo", style = typography.bodySmMedium, color = colors.textSecondary)
                                Text(
                                    text = "$netPrefix${formatMoney(summary.monthlyNetEur, "EUR")}",
                                    style = typography.amountSm,
                                    color = if (summary.monthlyNetEur >= 0.0) colors.positive else colors.negative,
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(thickness = Hairline.width, color = colors.border)
        }

        if (!uiState.loading && uiState.items.isEmpty()) {
            item(key = "empty") {
                Box(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.lg)) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Text(
                            text = "Todavía no tienes reglas recurrentes. Pulsa + para crear la primera.",
                            style = typography.bodySm,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(uiState.items, key = { _, rule -> rule.id }) { index, rule ->
                RecurringRuleRow(
                    rule = rule,
                    onClick = { onRuleClick(rule.id) },
                    onToggleActive = { onToggleActive(rule.id, rule.active) },
                    showDivider = index < uiState.items.lastIndex,
                )
            }
        }
    }
}

@Composable
private fun CommitmentMetric(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = typography.axisLabel, color = colors.textMuted)
        Text(value, style = typography.amountSm, color = valueColor)
    }
}
