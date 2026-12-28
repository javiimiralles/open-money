package com.javiimiralles.openmoney.ui.screens.category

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
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.CategoryKind
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.icons.CATEGORY_ICONS
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.screens.account.DeleteCheckResult
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private val CATEGORY_KINDS = listOf(
    CategoryKind.EXPENSE to "Gasto",
    CategoryKind.INCOME to "Ingreso",
    CategoryKind.INVESTMENT to "Inversión",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryFormScreen(
    uiState: CategoryFormUiState,
    onNameChange: (String) -> Unit,
    onIconChange: (String?) -> Unit,
    onKindChange: (CategoryKind) -> Unit,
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
            value = uiState.name,
            onValueChange = onNameChange,
            placeholder = "Ej. Caprichos",
            error = uiState.nameError,
        )

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = "Icono", style = typography.bodySmStrong, color = colors.ink)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                CATEGORY_ICONS.forEach { key ->
                    val selected = uiState.icon == key
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (selected) colors.ink else colors.white)
                            .border(1.dp, colors.ink, CircleShape)
                            .clickable { onIconChange(if (selected) null else key) }
                            .semantics { contentDescription = key },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = resolveCategoryIcon(key),
                            contentDescription = null,
                            tint = if (selected) colors.white else colors.ink,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            Text(
                text = "Toca un icono para elegirlo; tócalo de nuevo para quitarlo.",
                style = typography.caption,
                color = colors.slate,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = "Tipo", style = typography.bodySmStrong, color = colors.ink)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                CATEGORY_KINDS.forEach { (kind, label) ->
                    val selected = uiState.kind == kind
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radii.pill))
                            .background(if (selected) colors.ink else colors.paper)
                            .border(1.dp, colors.ink, RoundedCornerShape(Radii.pill))
                            .clickable { onKindChange(kind) }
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
        }

        OpenMoneyButton(
            label = if (uiState.isEditing) "Guardar cambios" else "Crear categoría",
            loading = uiState.saving,
            onClick = onSave,
        )

        if (uiState.isEditing) {
            OpenMoneyButton(
                label = "Eliminar categoría",
                variant = ButtonVariant.Tertiary,
                loading = uiState.deleting,
                onClick = { onRequestDelete { deleteDialog = it } },
            )
        }
    }

    when (val dialog = deleteDialog) {
        is DeleteCheckResult.Blocked -> AlertDialog(
            onDismissRequest = { deleteDialog = null },
            title = { Text("No se puede eliminar la categoría") },
            text = {
                Text(
                    "La categoría está en uso por ${dialog.recurringRules} regla(s) recurrente(s) activa(s). Reasigna o elimina esas reglas antes de borrarla.",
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
            title = { Text("Eliminar categoría") },
            text = {
                Text(
                    if (dialog.transactions > 0) {
                        "Los ${dialog.transactions} movimiento(s) de esta categoría pasarán a \"Sin categoría\". ¿Continuar?"
                    } else {
                        "¿Eliminar esta categoría?"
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
