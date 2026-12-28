package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.RecurringRuleRow
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun RecurringScreen(
    uiState: RecurringUiState,
    onAddRule: () -> Unit,
    onRuleClick: (Long) -> Unit,
    onToggleActive: (Long, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                Text(
                    text = "Crea ingresos, gastos o transferencias periódicas. Se aplicarán automáticamente al abrir la app.",
                    style = typography.bodyMd,
                    color = colors.graphite,
                )
                OpenMoneyButton(label = "Nueva regla", onClick = onAddRule)
            }
        }

        if (!uiState.loading && uiState.items.isEmpty()) {
            item(key = "empty") {
                OpenMoneyCard(variant = CardVariant.Sage) {
                    Text(
                        text = "Todavía no tienes reglas recurrentes.",
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                }
            }
        } else {
            items(uiState.items, key = { it.id }) { rule ->
                RecurringRuleRow(
                    rule = rule,
                    onClick = { onRuleClick(rule.id) },
                    onToggleActive = { onToggleActive(rule.id, rule.active) },
                )
            }
        }
    }
}
