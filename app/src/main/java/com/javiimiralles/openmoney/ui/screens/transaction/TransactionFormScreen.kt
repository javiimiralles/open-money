package com.javiimiralles.openmoney.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.todayIso
import java.time.LocalDate
import com.javiimiralles.openmoney.ui.components.AccountCardScroller
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.DateField
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.SegmentedControl
import com.javiimiralles.openmoney.ui.components.SegmentedOption
import com.javiimiralles.openmoney.ui.components.SelectField
import com.javiimiralles.openmoney.ui.components.SelectOption
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private val TYPE_SEGMENT_OPTIONS = listOf(
    SegmentedOption("Gasto", TransactionType.EXPENSE),
    SegmentedOption("Ingreso", TransactionType.INCOME),
    SegmentedOption("Inversión", TransactionType.INVESTMENT),
    SegmentedOption("Transf.", TransactionType.TRANSFER),
)

@Composable
fun TransactionFormScreen(
    uiState: TransactionFormUiState,
    onTypeChange: (TransactionType) -> Unit,
    onDateChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onAppendOperator: (String) -> Unit,
    onAccountChange: (Long) -> Unit,
    onDestinationAccountChange: (Long) -> Unit,
    onFxRateChange: (String) -> Unit,
    onDestinationAmountChange: (String) -> Unit,
    onCategoryChange: (Long) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onDuplicate: (Long) -> Unit,
    onMakeRecurring: (Long) -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val selectedAccountCurrency = uiState.accountCards
        .firstOrNull { it.id == uiState.values.accountId }
        ?.currency ?: "EUR"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        SegmentedControl(
            options = TYPE_SEGMENT_OPTIONS,
            value = uiState.values.type,
            onChange = onTypeChange,
            modifier = Modifier.padding(horizontal = Spacing.screen),
        )

        HeroAmountInput(
            value = uiState.values.amount,
            currency = selectedAccountCurrency,
            expressionPreview = uiState.expressionPreview,
            onValueChange = onAmountChange,
            onAppendOperator = onAppendOperator,
            error = uiState.errors.amount,
            modifier = Modifier.padding(horizontal = Spacing.screen),
        )

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(
                text = if (uiState.values.type == TransactionType.TRANSFER) "Cuenta de origen" else "Cuenta",
                style = typography.bodySmMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = Spacing.screen),
            )
            if (uiState.accountCards.isNotEmpty()) {
                AccountCardScroller(
                    accounts = uiState.accountCards,
                    selectedId = uiState.values.accountId,
                    contentPadding = PaddingValues(horizontal = Spacing.screen),
                    onAccountClick = onAccountChange,
                )
            } else {
                Box(modifier = Modifier.padding(horizontal = Spacing.screen)) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Text(
                            text = "Todavía no tienes cuentas. Crea la primera desde el Panel.",
                            style = typography.bodySm,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
            if (uiState.errors.accountId != null) {
                Text(
                    text = uiState.errors.accountId,
                    style = typography.caption,
                    color = colors.negative,
                    modifier = Modifier.padding(horizontal = Spacing.screen),
                )
            }
        }

        if (uiState.values.type == TransactionType.TRANSFER) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    text = "Cuenta de destino",
                    style = typography.bodySmMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = Spacing.screen),
                )
                if (uiState.accountCards.isNotEmpty()) {
                    AccountCardScroller(
                        accounts = uiState.accountCards,
                        selectedId = uiState.values.destinationAccountId,
                        contentPadding = PaddingValues(horizontal = Spacing.screen),
                        onAccountClick = onDestinationAccountChange,
                    )
                } else {
                    Box(modifier = Modifier.padding(horizontal = Spacing.screen)) {
                        OpenMoneyCard(variant = CardVariant.Tonal) {
                            Text(
                                text = "Todavía no tienes cuentas. Crea la primera desde el Panel.",
                                style = typography.bodySm,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
                if (uiState.errors.destinationAccountId != null) {
                    Text(
                        text = uiState.errors.destinationAccountId,
                        style = typography.caption,
                        color = colors.negative,
                        modifier = Modifier.padding(horizontal = Spacing.screen),
                    )
                }
            }
            if (uiState.isCrossCurrency) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.screen),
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
                modifier = Modifier.padding(horizontal = Spacing.screen),
            )
        }

        val today = remember { todayIso() }
        val yesterday = remember { LocalDate.parse(today).minusDays(1).toString() }
        Column(
            modifier = Modifier.padding(horizontal = Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                DateShortcutPill("Hoy", uiState.values.date == today) { onDateChange(today) }
                DateShortcutPill("Ayer", uiState.values.date == yesterday) { onDateChange(yesterday) }
            }
            DateField(
                label = "Fecha",
                value = uiState.values.date,
                onChange = { iso -> if (iso != null) onDateChange(iso) },
                clearable = false,
            )
        }

        OpenMoneyTextField(
            label = "Notas (opcional)",
            value = uiState.values.notes,
            onValueChange = onNotesChange,
            placeholder = "Ej. Supermercado semanal",
            modifier = Modifier.padding(horizontal = Spacing.screen),
        )

        Column(
            modifier = Modifier
                .padding(horizontal = Spacing.screen)
                .padding(top = Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            OpenMoneyButton(
                label = if (uiState.isEditing) "Guardar cambios" else "Guardar movimiento",
                loading = uiState.saving,
                onClick = onSave,
            )
            if (uiState.isEditing && uiState.editingTransactionId != null) {
                OpenMoneyButton(
                    label = "Duplicar movimiento",
                    variant = ButtonVariant.Secondary,
                    onClick = { onDuplicate(uiState.editingTransactionId) },
                )
                if (uiState.values.type != TransactionType.INVESTMENT) {
                    OpenMoneyButton(
                        label = "Hacer recurrente",
                        variant = ButtonVariant.Tertiary,
                        onClick = { onMakeRecurring(uiState.editingTransactionId) },
                    )
                }
                OpenMoneyButton(
                    label = "Eliminar movimiento",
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
            title = { Text("Eliminar movimiento", style = typography.topBarTitle) },
            text = { Text("¿Eliminar este movimiento de forma permanente?", style = typography.bodySm) },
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

private val EXPRESSION_OPERATORS = listOf("+", "-", "×", "÷", "=")

@Composable
private fun HeroAmountInput(
    value: String,
    currency: String,
    expressionPreview: String?,
    onValueChange: (String) -> Unit,
    onAppendOperator: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(Radii.lg)
    val borderColor = when {
        error != null -> colors.negative
        focused -> colors.ink
        else -> colors.border
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "Importe", style = typography.bodySmMedium, color = colors.textSecondary)
            if (expressionPreview != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radii.pill))
                        .background(colors.positiveSubtle)
                        .padding(horizontal = Spacing.sm, vertical = 2.dp),
                ) {
                    Text(
                        text = expressionPreview,
                        style = typography.captionStrong.copy(fontFeatureSettings = "tnum"),
                        color = colors.positive,
                    )
                }
            }
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = typography.headlineAmount.copy(color = colors.ink),
            cursorBrush = SolidColor(colors.ink),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(colors.surfaceSubtle, shape)
                        .border(if (focused || error != null) 1.5.dp else Hairline.width, borderColor, shape)
                        .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = "0,00",
                                style = typography.headlineAmount,
                                color = colors.textMuted,
                            )
                        }
                        innerTextField()
                    }
                    Text(
                        text = currency,
                        style = typography.sectionTitle,
                        color = colors.textMuted,
                    )
                }
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            EXPRESSION_OPERATORS.forEach { op ->
                val isEquals = op == "="
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(Radii.md))
                        .background(if (isEquals) colors.ink else colors.surfaceSubtle)
                        .border(
                            Hairline.width,
                            if (isEquals) colors.ink else colors.border,
                            RoundedCornerShape(Radii.md),
                        )
                        .clickable { onAppendOperator(op) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = op,
                        style = typography.topBarTitle,
                        color = if (isEquals) colors.onInk else colors.ink,
                    )
                }
            }
        }
        if (error != null) {
            Text(text = error, style = typography.caption, color = colors.negative)
        }
    }
}

@Composable
private fun DateShortcutPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val shape = RoundedCornerShape(Radii.pill)
    Box(
        modifier = Modifier
            .heightIn(min = 36.dp)
            .clip(shape)
            .background(if (selected) colors.ink else colors.surfaceSubtle, shape)
            .border(Hairline.width, if (selected) colors.ink else colors.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.md, vertical = Spacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (selected) typography.captionStrong else typography.captionMedium,
            color = if (selected) colors.onInk else colors.ink,
        )
    }
}
