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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor
import com.javiimiralles.openmoney.ui.theme.pickReadableText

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
            .background(colors.canvas)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        OpenMoneyTextField(
            label = "Nombre",
            value = uiState.values.name,
            onValueChange = onNameChange,
            placeholder = "Ej. Cuenta Nómina",
            error = uiState.errors.name,
        )
        OpenMoneyTextField(
            label = "Identificador (opcional)",
            value = uiState.values.identifier,
            onValueChange = onIdentifierChange,
            placeholder = "Ej. ES91 ···· 1332",
            capitalization = KeyboardCapitalization.None,
        )
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(text = "Divisa", style = typography.bodySmMedium, color = colors.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                CURRENCIES.forEach { code ->
                    val selected = uiState.values.currency == code
                    val shape = RoundedCornerShape(Radii.md)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .alpha(if (uiState.currencyLocked && !selected) 0.4f else 1f)
                            .clip(shape)
                            .background(if (selected) colors.ink else colors.surfaceSubtle, shape)
                            .then(
                                if (selected) {
                                    Modifier
                                } else {
                                    Modifier.border(Hairline.width, colors.border, shape)
                                },
                            )
                            .clickable(enabled = !uiState.currencyLocked) { onCurrencyChange(code) }
                            .padding(vertical = Spacing.xs, horizontal = Spacing.md),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = code,
                            style = if (selected) typography.captionStrong else typography.captionMedium,
                            color = if (selected) colors.onInk else colors.ink,
                        )
                    }
                }
            }
            if (uiState.currencyLocked) {
                Text(
                    text = "La divisa no se puede cambiar porque la cuenta tiene movimientos.",
                    style = typography.caption,
                    color = colors.textMuted,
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
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(text = "Color identificador", style = typography.bodySmMedium, color = colors.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                val noColorSelected = uiState.values.color == null
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceSubtle)
                        .border(
                            width = if (noColorSelected) 2.dp else Hairline.width,
                            color = if (noColorSelected) colors.ink else colors.border,
                            shape = CircleShape,
                        )
                        .clickable { onColorChange(null) }
                        .semantics { contentDescription = "Sin color" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
                ACCOUNT_COLORS.forEach { hex ->
                    val selected = uiState.values.color.equals(hex, ignoreCase = true)
                    val swatchColor = parseComposeColor(hex) ?: colors.ink
                    val checkTint = pickReadableText(hex).primary
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .then(
                                if (selected) {
                                    Modifier.border(2.5.dp, colors.ink, CircleShape)
                                } else {
                                    Modifier.border(Hairline.width, colors.border, CircleShape)
                                },
                            )
                            .clickable { onColorChange(hex) }
                            .semantics { contentDescription = "Color $hex" },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = checkTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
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
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                ) {
                    Text(text = "Cuenta principal", style = typography.bodyMdMedium, color = colors.ink)
                    Text(
                        text = "Aparece la primera y preseleccionada al registrar movimientos.",
                        style = typography.caption,
                        color = colors.textMuted,
                    )
                }
                Switch(
                    checked = uiState.values.isPrimary,
                    onCheckedChange = onIsPrimaryChange,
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
        Column(
            modifier = Modifier.padding(top = Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            OpenMoneyButton(
                label = if (uiState.isEditing) "Guardar cambios" else "Crear cuenta",
                loading = uiState.saving,
                onClick = onSave,
            )
            if (uiState.isEditing) {
                OpenMoneyButton(
                    label = "Eliminar cuenta",
                    variant = ButtonVariant.Destructive,
                    loading = uiState.deleting,
                    onClick = { onRequestDelete { deleteDialog = it } },
                )
            }
        }
    }

    when (val dialog = deleteDialog) {
        is DeleteCheckResult.Blocked -> AlertDialog(
            onDismissRequest = { deleteDialog = null },
            containerColor = colors.surfaceElevated,
            titleContentColor = colors.ink,
            textContentColor = colors.textSecondary,
            title = { Text("No se puede eliminar la cuenta", style = typography.topBarTitle) },
            text = {
                Text(
                    "La cuenta está en uso por ${dialog.recurringRules} regla(s) recurrente(s) activa(s). Reasigna o elimina esas reglas antes de borrarla.",
                    style = typography.bodySm,
                )
            },
            confirmButton = {
                TextButton(onClick = { deleteDialog = null }) {
                    Text("Entendido", style = typography.bodySmStrong, color = colors.ink)
                }
            },
        )
        is DeleteCheckResult.Confirm -> AlertDialog(
            onDismissRequest = { deleteDialog = null },
            containerColor = colors.surfaceElevated,
            titleContentColor = colors.ink,
            textContentColor = colors.textSecondary,
            title = { Text("Eliminar cuenta", style = typography.topBarTitle) },
            text = {
                Text(
                    if (dialog.transactions > 0) {
                        "La cuenta tiene ${dialog.transactions} movimiento(s) que se eliminarán también. ¿Continuar?"
                    } else {
                        "¿Eliminar esta cuenta?"
                    },
                    style = typography.bodySm,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteDialog = null
                        onConfirmDelete()
                    },
                ) {
                    Text("Eliminar", style = typography.bodySmStrong, color = colors.negative)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteDialog = null }) {
                    Text("Cancelar", style = typography.bodySmMedium, color = colors.textSecondary)
                }
            },
        )
        null -> Unit
    }
}
