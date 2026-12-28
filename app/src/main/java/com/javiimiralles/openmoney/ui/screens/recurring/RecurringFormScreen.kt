package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.DateField
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.SelectField
import com.javiimiralles.openmoney.ui.components.SelectOption
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private val RULE_TYPE_OPTIONS = listOf(
    RecurringRuleType.EXPENSE to "Gasto",
    RecurringRuleType.INCOME to "Ingreso",
    RecurringRuleType.TRANSFER to "Transferencia",
)

private val FREQUENCY_OPTIONS = listOf(
    RecurrenceFrequency.WEEKLY to "Semanal",
    RecurrenceFrequency.MONTHLY to "Mensual",
    RecurrenceFrequency.YEARLY to "Anual",
    RecurrenceFrequency.EVERY_N_DAYS to "Cada N días",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecurringFormScreen(
    uiState: RecurringFormUiState,
    onTypeChange: (RecurringRuleType) -> Unit,
    onAmountChange: (String) -> Unit,
    onAccountChange: (Long) -> Unit,
    onDestinationAccountChange: (Long) -> Unit,
    onFxRateChange: (String) -> Unit,
    onDestinationAmountChange: (String) -> Unit,
    onCategoryChange: (Long) -> Unit,
    onFrequencyChange: (RecurrenceFrequency) -> Unit,
    onIntervalDaysChange: (String) -> Unit,
    onNextExecutionChange: (String?) -> Unit,
    onActiveChange: (Boolean) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onToggleActive: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = "Tipo", style = typography.bodySmStrong, color = colors.ink)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                RULE_TYPE_OPTIONS.forEach { (type, label) ->
                    val selected = uiState.values.type == type
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radii.pill))
                            .background(if (selected) colors.ink else colors.paper)
                            .border(1.dp, colors.ink, RoundedCornerShape(Radii.pill))
                            .clickable { onTypeChange(type) }
                            .padding(vertical = Spacing.md, horizontal = Spacing.lg),
                    ) {
                        Text(
                            text = label,
                            style = typography.bodyMdStrong,
                            color = if (selected) colors.white else colors.ink,
                        )
                    }
                }
            }
        }

        OpenMoneyTextField(
            label = "Importe",
            value = uiState.values.amount,
            onValueChange = onAmountChange,
            placeholder = "0,00",
            keyboardType = KeyboardType.Decimal,
            error = uiState.errors.amount,
        )

        SelectField(
            label = if (uiState.values.type == RecurringRuleType.TRANSFER) "Cuenta de origen" else "Cuenta",
            value = uiState.values.accountId,
            options = uiState.accountOptions,
            onChange = onAccountChange,
            placeholder = "Selecciona una cuenta",
            error = uiState.errors.accountId,
        )

        if (uiState.values.type == RecurringRuleType.TRANSFER) {
            SelectField(
                label = "Cuenta de destino",
                value = uiState.values.destinationAccountId,
                options = uiState.accountOptions,
                onChange = onDestinationAccountChange,
                placeholder = "Selecciona la cuenta de destino",
                error = uiState.errors.destinationAccountId,
            )
            if (uiState.isCrossCurrency) {
                OpenMoneyTextField(
                    label = "Tasa de cambio",
                    value = uiState.values.fxRate,
                    onValueChange = onFxRateChange,
                    placeholder = "1,00",
                    keyboardType = KeyboardType.Decimal,
                    error = uiState.errors.fxRate,
                )
                OpenMoneyTextField(
                    label = "Importe de destino",
                    value = uiState.values.destinationAmount,
                    onValueChange = onDestinationAmountChange,
                    placeholder = "0,00",
                    keyboardType = KeyboardType.Decimal,
                    error = uiState.errors.destinationAmount,
                )
            }
        } else {
            SelectField(
                label = "Categoría (opcional)",
                value = uiState.values.categoryId,
                options = listOf(SelectOption("Sin categoría", 0L)) + uiState.categoryOptions,
                onChange = onCategoryChange,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = "Frecuencia", style = typography.bodySmStrong, color = colors.ink)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                FREQUENCY_OPTIONS.forEach { (freq, label) ->
                    val selected = uiState.values.frequency == freq
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radii.pill))
                            .background(if (selected) colors.ink else colors.paper)
                            .border(1.dp, colors.ink, RoundedCornerShape(Radii.pill))
                            .clickable { onFrequencyChange(freq) }
                            .padding(vertical = Spacing.sm, horizontal = Spacing.lg),
                    ) {
                        Text(
                            text = label,
                            style = typography.bodySmStrong,
                            color = if (selected) colors.white else colors.ink,
                        )
                    }
                }
            }
            if (uiState.errors.frequency != null) {
                Text(text = uiState.errors.frequency, style = typography.caption, color = colors.negativeDarkest)
            }
        }

        if (uiState.values.frequency == RecurrenceFrequency.EVERY_N_DAYS) {
            OpenMoneyTextField(
                label = "Cada cuántos días",
                value = uiState.values.intervalDays,
                onValueChange = onIntervalDaysChange,
                placeholder = "Ej. 14",
                keyboardType = KeyboardType.Number,
                error = uiState.errors.intervalDays,
            )
        }

        DateField(
            label = "Próxima ejecución",
            value = uiState.values.nextExecution,
            onChange = { iso -> if (iso != null) onNextExecutionChange(iso) },
            clearable = false,
        )
        if (uiState.errors.nextExecution != null) {
            Text(text = uiState.errors.nextExecution, style = typography.caption, color = colors.negativeDarkest)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = "Activa", style = typography.bodySmStrong, color = colors.ink)
            Switch(
                checked = uiState.values.active,
                onCheckedChange = onActiveChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = colors.ink,
                    checkedThumbColor = colors.white,
                    uncheckedTrackColor = colors.silver,
                    uncheckedThumbColor = colors.ink,
                ),
            )
        }

        OpenMoneyTextField(
            label = "Notas (opcional)",
            value = uiState.values.notes,
            onValueChange = onNotesChange,
            placeholder = "Ej. Alquiler, suscripción…",
        )

        OpenMoneyButton(
            label = if (uiState.isEditing) "Guardar cambios" else "Crear regla",
            loading = uiState.saving,
            onClick = onSave,
        )

        if (uiState.isEditing) {
            OpenMoneyButton(
                label = if (uiState.values.active) "Pausar regla" else "Reanudar regla",
                variant = ButtonVariant.Secondary,
                loading = uiState.toggling,
                onClick = onToggleActive,
            )
            OpenMoneyButton(
                label = "Eliminar regla",
                variant = ButtonVariant.Tertiary,
                loading = uiState.deleting,
                onClick = { showDeleteConfirm = true },
            )
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Eliminar regla") },
            text = { Text("¿Eliminar esta regla? Los movimientos ya aplicados se conservarán.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onConfirmDelete()
                    },
                ) {
                    Text("Eliminar", color = colors.negativeDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar", color = colors.ink)
                }
            },
        )
    }
}
