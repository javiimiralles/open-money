package com.javiimiralles.openmoney.ui.screens.account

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.theme.ACCOUNT_COLORS
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor

private val CURRENCIES = listOf("EUR", "USD", "GBP", "CHF", "JPY", "SEK", "MXN", "COP", "ARS")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountFormScreen(
    uiState: AccountFormUiState,
    onNameChange: (String) -> Unit,
    onIdentifierChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onInitialBalanceChange: (String) -> Unit,
    onColorChange: (String?) -> Unit,
    onIsPrimaryChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onRequestDelete: ((DeleteCheckResult) -> Unit) -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var deleteDialog by remember { mutableStateOf<DeleteCheckResult?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        OpenMoneyTextField(
            label = "Nombre",
            value = uiState.values.name,
            onValueChange = onNameChange,
            placeholder = "Ej. Banco Santander",
            error = uiState.errors.name,
        )
        OpenMoneyTextField(
            label = "Identificador (opcional)",
            value = uiState.values.identifier,
            onValueChange = onIdentifierChange,
            placeholder = "Ej. ES91 2100 0418 4502 0005 1332",
            capitalization = KeyboardCapitalization.None,
        )
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = "Divisa", style = typography.bodySmStrong, color = colors.ink)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                CURRENCIES.forEach { code ->
                    val selected = uiState.values.currency == code
                    Box(
                        modifier = Modifier
                            .alpha(if (uiState.currencyLocked && !selected) 0.4f else 1f)
                            .clip(RoundedCornerShape(Radii.pill))
                            .background(if (selected) colors.ink else colors.paper)
                            .border(1.dp, colors.ink, RoundedCornerShape(Radii.pill))
                            .clickable(enabled = !uiState.currencyLocked) { onCurrencyChange(code) }
                            .padding(vertical = Spacing.sm, horizontal = Spacing.lg),
                    ) {
                        Text(
                            text = code,
                            style = typography.bodySmStrong,
                            color = if (selected) colors.white else colors.ink,
                        )
                    }
                }
            }
            if (uiState.currencyLocked) {
                Text(
                    text = "La divisa no se puede cambiar porque la cuenta tiene movimientos.",
                    style = typography.caption,
                    color = colors.graphite,
                )
            }
        }
        OpenMoneyTextField(
            label = "Saldo inicial",
            value = uiState.values.initialBalance,
            onValueChange = onInitialBalanceChange,
            placeholder = "0,00",
            keyboardType = KeyboardType.Decimal,
            error = uiState.errors.initialBalance,
        )
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = "Color", style = typography.bodySmStrong, color = colors.ink)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.white)
                        .border(
                            width = 3.dp,
                            color = if (uiState.values.color == null) colors.ink else colors.slate,
                            shape = CircleShape,
                        )
                        .clickable { onColorChange(null) }
                        .semantics { contentDescription = "Sin color" },
                )
                ACCOUNT_COLORS.forEach { hex ->
                    val selected = uiState.values.color == hex
                    val swatchColor = parseComposeColor(hex) ?: colors.white
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .then(
                                if (selected) Modifier.border(3.dp, colors.ink, CircleShape) else Modifier,
                            )
                            .clickable { onColorChange(hex) }
                            .semantics { contentDescription = "Color $hex" },
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Text(text = "Cuenta principal", style = typography.bodySmStrong, color = colors.ink)
                Text(
                    text = "Aparece la primera en el listado y preseleccionada en los movimientos.",
                    style = typography.caption,
                    color = colors.graphite,
                )
            }
            Switch(
                checked = uiState.values.isPrimary,
                onCheckedChange = onIsPrimaryChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = colors.ink,
                    checkedThumbColor = colors.white,
                    uncheckedTrackColor = colors.silver,
                    uncheckedThumbColor = colors.ink,
                ),
            )
        }
        OpenMoneyButton(
            label = if (uiState.isEditing) "Guardar cambios" else "Crear cuenta",
            loading = uiState.saving,
            onClick = onSave,
        )
        if (uiState.isEditing) {
            OpenMoneyButton(
                label = "Eliminar cuenta",
                variant = ButtonVariant.Tertiary,
                loading = uiState.deleting,
                onClick = { onRequestDelete { deleteDialog = it } },
            )
        }
    }

    when (val dialog = deleteDialog) {
        is DeleteCheckResult.Blocked -> AlertDialog(
            onDismissRequest = { deleteDialog = null },
            title = { Text("No se puede eliminar la cuenta") },
            text = {
                Text(
                    "La cuenta está en uso por ${dialog.recurringRules} regla(s) recurrente(s) activa(s). Reasigna o elimina esas reglas antes de borrarla.",
                )
            },
            confirmButton = {
                TextButton(onClick = { deleteDialog = null }) {
                    Text("Entendido", color = colors.ink)
                }
            },
        )
        is DeleteCheckResult.Confirm -> AlertDialog(
            onDismissRequest = { deleteDialog = null },
            title = { Text("Eliminar cuenta") },
            text = {
                Text(
                    if (dialog.transactions > 0) {
                        "La cuenta tiene ${dialog.transactions} movimiento(s) que se eliminarán también. ¿Continuar?"
                    } else {
                        "¿Eliminar esta cuenta?"
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteDialog = null
                        onConfirmDelete()
                    },
                ) {
                    Text("Eliminar", color = colors.negativeDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteDialog = null }) {
                    Text("Cancelar", color = colors.ink)
                }
            },
        )
        null -> Unit
    }
}
