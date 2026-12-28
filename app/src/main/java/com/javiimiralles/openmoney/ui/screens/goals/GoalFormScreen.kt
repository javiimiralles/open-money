package com.javiimiralles.openmoney.ui.screens.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.DateField
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.SelectField
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.ACCOUNT_COLORS
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor
import com.javiimiralles.openmoney.ui.theme.pickReadableText

private val GOAL_ICON_KEYS = listOf(
    "piggy-bank", "airplane", "home", "car", "school", "cellphone",
    "gift", "star", "heart-pulse", "chart-line", "wallet", "trophy",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalFormScreen(
    uiState: GoalFormUiState,
    onNameChange: (String) -> Unit,
    onTargetAmountChange: (String) -> Unit,
    onCurrentAmountChange: (String) -> Unit,
    onLinkedAccountChange: (Long) -> Unit,
    onTargetDateChange: (String?) -> Unit,
    onIconChange: (String) -> Unit,
    onColorChange: (String?) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onToggleArchived: () -> Unit,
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
        OpenMoneyTextField(
            label = "Nombre de la meta",
            value = uiState.values.name,
            onValueChange = onNameChange,
            placeholder = "Ej. Fondo de emergencia",
            error = uiState.errors.name,
        )
        OpenMoneyTextField(
            label = "Objetivo (EUR)",
            value = uiState.values.targetAmount,
            onValueChange = onTargetAmountChange,
            placeholder = "0,00",
            keyboardType = KeyboardType.Decimal,
            error = uiState.errors.targetAmount,
        )
        SelectField(
            label = "Cuenta vinculada (opcional)",
            value = uiState.values.linkedAccountId,
            options = uiState.accountOptions,
            onChange = onLinkedAccountChange,
        )
        if (uiState.values.linkedAccountId == 0L) {
            OpenMoneyTextField(
                label = "Ahorro actual (EUR)",
                value = uiState.values.currentAmount,
                onValueChange = onCurrentAmountChange,
                placeholder = "0,00",
                keyboardType = KeyboardType.Decimal,
                error = uiState.errors.currentAmount,
            )
        }
        DateField(
            label = "Fecha objetivo (opcional)",
            value = uiState.values.targetDate,
            onChange = onTargetDateChange,
            clearable = true,
        )
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text("Icono", style = typography.bodySmMedium, color = colors.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                GOAL_ICON_KEYS.forEach { key ->
                    val selected = uiState.values.icon == key
                    val shape = RoundedCornerShape(Radii.md)
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(shape)
                            .background(if (selected) colors.ink else colors.surfaceSubtle)
                            .border(
                                width = if (selected) 1.5.dp else Hairline.width,
                                color = if (selected) colors.ink else colors.border,
                                shape = shape,
                            )
                            .clickable { onIconChange(key) }
                            .semantics { contentDescription = "Icono $key" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = resolveCategoryIcon(key),
                            contentDescription = null,
                            tint = if (selected) colors.onInk else colors.ink,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text("Color", style = typography.bodySmMedium, color = colors.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                ACCOUNT_COLORS.forEach { hex ->
                    val selected = uiState.values.color.equals(hex, ignoreCase = true)
                    val swatch = parseComposeColor(hex) ?: colors.ink
                    val checkTint = pickReadableText(hex).primary
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(
                                width = if (selected) 2.5.dp else Hairline.width,
                                color = if (selected) colors.ink else colors.border,
                                shape = CircleShape,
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
        OpenMoneyTextField(
            label = "Notas (opcional)",
            value = uiState.values.notes,
            onValueChange = onNotesChange,
            placeholder = "Ej. 6 meses de gastos esenciales",
        )
        Column(
            modifier = Modifier.padding(top = Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            OpenMoneyButton(
                label = if (uiState.isEditing) "Guardar cambios" else "Crear meta",
                loading = uiState.saving,
                onClick = onSave,
            )
            if (uiState.isEditing) {
                OpenMoneyButton(
                    label = if (uiState.values.archived) "Reactivar meta" else "Archivar meta",
                    variant = ButtonVariant.Secondary,
                    onClick = onToggleArchived,
                )
                OpenMoneyButton(
                    label = "Eliminar meta",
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
            title = { Text("Eliminar meta", style = typography.topBarTitle) },
            text = { Text("¿Eliminar esta meta de ahorro de forma permanente?", style = typography.bodySm) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onConfirmDelete()
                }) {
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
