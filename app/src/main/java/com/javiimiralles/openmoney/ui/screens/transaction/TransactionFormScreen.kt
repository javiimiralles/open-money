package com.javiimiralles.openmoney.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.ui.components.AccountCardScroller
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.DateField
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.SelectField
import com.javiimiralles.openmoney.ui.components.SelectOption
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private data class TypeOption(
    val type: TransactionType,
    val label: String,
    val icon: ImageVector,
)

private val TYPE_OPTIONS = listOf(
    TypeOption(TransactionType.INCOME, "Ingreso", Icons.Rounded.NorthEast),
    TypeOption(TransactionType.EXPENSE, "Gasto", Icons.Rounded.SouthWest),
    TypeOption(TransactionType.INVESTMENT, "Inversión", Icons.AutoMirrored.Rounded.TrendingUp),
    TypeOption(TransactionType.TRANSFER, "Transferencia", Icons.Rounded.SwapHoriz),
)

@Composable
fun TransactionFormScreen(
    uiState: TransactionFormUiState,
    onTypeChange: (TransactionType) -> Unit,
    onDateChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onAccountChange: (Long) -> Unit,
    onDestinationAccountChange: (Long) -> Unit,
    onFxRateChange: (String) -> Unit,
    onDestinationAmountChange: (String) -> Unit,
    onCategoryChange: (Long) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                TYPE_OPTIONS.forEach { option ->
                    val selected = uiState.values.type == option.type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(Radii.pill))
                            .background(if (selected) colors.ink else colors.paper)
                            .border(1.dp, colors.ink, RoundedCornerShape(Radii.pill))
                            .clickable { onTypeChange(option.type) }
                            .semantics { contentDescription = option.label }
                            .padding(vertical = Spacing.md),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = option.icon,
                            contentDescription = null,
                            tint = if (selected) colors.white else colors.ink,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        DateField(
            label = "Fecha",
            value = uiState.values.date,
            onChange = { iso -> if (iso != null) onDateChange(iso) },
            clearable = false,
        )

        OpenMoneyTextField(
            label = "Importe",
            value = uiState.values.amount,
            onValueChange = onAmountChange,
            placeholder = "0,00",
            keyboardType = KeyboardType.Decimal,
            error = uiState.errors.amount,
        )

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                text = if (uiState.values.type == TransactionType.TRANSFER) "Cuenta de origen" else "Cuenta",
                style = typography.bodySmStrong,
                color = colors.ink,
            )
            if (uiState.accountCards.isNotEmpty()) {
                AccountCardScroller(
                    accounts = uiState.accountCards,
                    selectedId = uiState.values.accountId,
                    onAccountClick = onAccountChange,
                )
            } else {
                Text(
                    text = "Todavía no tienes cuentas. Crea la primera desde el Panel.",
                    style = typography.bodyMd,
                    color = colors.graphite,
                )
            }
            if (uiState.errors.accountId != null) {
                Text(text = uiState.errors.accountId, style = typography.caption, color = colors.negativeDarkest)
            }
        }

        if (uiState.values.type == TransactionType.TRANSFER) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(text = "Cuenta de destino", style = typography.bodySmStrong, color = colors.ink)
                if (uiState.accountCards.isNotEmpty()) {
                    AccountCardScroller(
                        accounts = uiState.accountCards,
                        selectedId = uiState.values.destinationAccountId,
                        onAccountClick = onDestinationAccountChange,
                    )
                } else {
                    Text(
                        text = "Todavía no tienes cuentas. Crea la primera desde el Panel.",
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                }
                if (uiState.errors.destinationAccountId != null) {
                    Text(
                        text = uiState.errors.destinationAccountId,
                        style = typography.caption,
                        color = colors.negativeDarkest,
                    )
                }
            }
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

        OpenMoneyTextField(
            label = "Notas (opcional)",
            value = uiState.values.notes,
            onValueChange = onNotesChange,
            placeholder = "Ej. Supermercado semanal",
        )

        OpenMoneyButton(
            label = if (uiState.isEditing) "Guardar cambios" else "Guardar movimiento",
            loading = uiState.saving,
            onClick = onSave,
        )

        if (uiState.isEditing) {
            OpenMoneyButton(
                label = "Eliminar movimiento",
                variant = ButtonVariant.Tertiary,
                loading = uiState.deleting,
                onClick = { showDeleteConfirm = true },
            )
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Eliminar movimiento") },
            text = { Text("¿Eliminar este movimiento?") },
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
