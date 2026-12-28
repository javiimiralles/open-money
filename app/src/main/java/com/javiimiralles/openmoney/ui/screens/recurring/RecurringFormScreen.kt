package com.javiimiralles.openmoney.ui.screens.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardType
import com.javiimiralles.openmoney.data.model.RecurrenceFrequency
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.DateField
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.SegmentedControl
import com.javiimiralles.openmoney.ui.components.SegmentedOption
import com.javiimiralles.openmoney.ui.components.SelectField
import com.javiimiralles.openmoney.ui.components.SelectOption
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private val RULE_TYPE_OPTIONS = listOf(
    SegmentedOption("Gasto", RecurringRuleType.EXPENSE),
    SegmentedOption("Ingreso", RecurringRuleType.INCOME),
    SegmentedOption("Transf.", RecurringRuleType.TRANSFER),
)

private val FREQUENCY_OPTIONS = listOf(
    SegmentedOption("Semanal", RecurrenceFrequency.WEEKLY),
    SegmentedOption("Mensual", RecurrenceFrequency.MONTHLY),
    SegmentedOption("Anual", RecurrenceFrequency.YEARLY),
    SegmentedOption("Cada N d.", RecurrenceFrequency.EVERY_N_DAYS),
)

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
            .background(colors.canvas)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = "Tipo", style = typography.bodySmMedium, color = colors.textSecondary)
            SegmentedControl(
                options = RULE_TYPE_OPTIONS,
                value = uiState.values.type,
                onChange = onTypeChange,
            )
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    OpenMoneyTextField(
                        label = "Tasa de cambio",
                        value = uiState.values.fxRate,
                        onValueChange = onFxRateChange,
                        placeholder = "1,00",
                        keyboardType = KeyboardType.Decimal,
                        error = uiState.errors.fxRate,
                        modifier = Modifier.weight(1f),
                    )
                    OpenMoneyTextField(
                        label = "Importe destino",
                        value = uiState.values.destinationAmount,
                        onValueChange = onDestinationAmountChange,
                        placeholder = "0,00",
                        keyboardType = KeyboardType.Decimal,
                        error = uiState.errors.destinationAmount,
                        modifier = Modifier.weight(1f),
                    )
                }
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
            Text(text = "Frecuencia", style = typography.bodySmMedium, color = colors.textSecondary)
            SegmentedControl(
                options = FREQUENCY_OPTIONS,
                value = uiState.values.frequency,
                onChange = onFrequencyChange,
            )
            if (uiState.errors.frequency != null) {
                Text(text = uiState.errors.frequency, style = typography.caption, color = colors.negative)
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

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            DateField(
                label = "Próxima ejecución",
                value = uiState.values.nextExecution,
                onChange = { iso -> if (iso != null) onNextExecutionChange(iso) },
                clearable = false,
            )
            if (uiState.errors.nextExecution != null) {
                Text(text = uiState.errors.nextExecution, style = typography.caption, color = colors.negative)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radii.lg),
            color = colors.surfaceSubtle,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Text(text = "Regla activa", style = typography.bodyMdMedium, color = colors.ink)
                    Text(
                        text = "Se ejecutará automáticamente en la próxima fecha.",
                        style = typography.caption,
                        color = colors.textMuted,
                    )
                }
                Switch(
                    checked = uiState.values.active,
                    onCheckedChange = onActiveChange,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = colors.ink,
                        checkedThumbColor = colors.onInk,
                        uncheckedTrackColor = colors.canvas,
                        uncheckedBorderColor = colors.border,
                        uncheckedThumbColor = colors.textMuted,
                    ),
                )
            }
        }

        OpenMoneyTextField(
            label = "Notas (opcional)",
            value = uiState.values.notes,
            onValueChange = onNotesChange,
            placeholder = "Ej. Alquiler, suscripción…",
        )

        Column(
            modifier = Modifier.padding(top = Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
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
                    variant = ButtonVariant.Destructive,
                    loading = uiState.deleting,
                    onClick = { showDeleteConfirm = true },
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.surfaceElevated,
            titleContentColor = colors.ink,
            textContentColor = colors.textSecondary,
            title = { Text("Eliminar regla", style = typography.topBarTitle) },
            text = {
                Text(
                    "¿Eliminar esta regla? Los movimientos ya aplicados se conservarán.",
                    style = typography.bodySm,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onConfirmDelete()
                    },
                ) {
                    Text("Eliminar", style = typography.bodySmStrong, color = colors.negative)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancelar", style = typography.bodySmMedium, color = colors.textSecondary)
                }
            },
        )
    }
}
