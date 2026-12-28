package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(bottom = Spacing.xxl),
    ) {
            item(key = "header") {
                Text(
                    text = "Ingresos, gastos o transferencias periódicas. Se aplican automáticamente al abrir la app.",
                    style = typography.bodySm,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.lg),
                )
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
