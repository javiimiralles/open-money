package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionSortOrder
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private val FILTER_TYPE_OPTIONS: List<Pair<TransactionType?, String>> = listOf(
    null to "Todos",
    TransactionType.EXPENSE to "Gasto",
    TransactionType.INCOME to "Ingreso",
    TransactionType.INVESTMENT to "Inversión",
    TransactionType.TRANSFER to "Transferencia",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionFiltersPanel(
    selectedType: TransactionType?,
    onTypeChange: (TransactionType?) -> Unit,
    accountId: Long?,
    accountOptions: List<SelectOption<Long>>,
    onAccountChange: (Long) -> Unit,
    categoryId: Long?,
    categoryOptions: List<SelectOption<Long>>,
    onCategoryChange: (Long) -> Unit,
    fromDate: String?,
    toDate: String?,
    onFromDateChange: (String?) -> Unit,
    onToDateChange: (String?) -> Unit,
    minAmount: String,
    maxAmount: String,
    onMinAmountChange: (String) -> Unit,
    onMaxAmountChange: (String) -> Unit,
    sortOrder: TransactionSortOrder,
    onSortOrderChange: (TransactionSortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(text = "Orden", style = typography.bodySmMedium, color = colors.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                TransactionSortOrder.entries.forEach { order ->
                    FilterChipOption(
                        label = order.label,
                        selected = sortOrder == order,
                        onClick = { onSortOrderChange(order) },
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(text = "Tipo", style = typography.bodySmMedium, color = colors.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                FILTER_TYPE_OPTIONS.forEach { (value, label) ->
                    FilterChipOption(
                        label = label,
                        selected = selectedType == value,
                        onClick = { onTypeChange(value) },
                    )
                }
            }
        }
        SelectField(
            label = "Cuenta",
            value = accountId ?: 0L,
            options = accountOptions,
            onChange = onAccountChange,
            placeholder = "Todas las cuentas",
        )
        SelectField(
            label = "Categoría",
            value = categoryId ?: 0L,
            options = categoryOptions,
            onChange = onCategoryChange,
            placeholder = "Todas las categorías",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            OpenMoneyTextField(
                label = "Importe mín.",
                value = minAmount,
                onValueChange = onMinAmountChange,
                placeholder = "0,00",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f),
            )
            OpenMoneyTextField(
                label = "Importe máx.",
                value = maxAmount,
                onValueChange = onMaxAmountChange,
                placeholder = "Sin límite",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            DateField(
                label = "Desde",
                value = fromDate,
                onChange = onFromDateChange,
                modifier = Modifier.weight(1f),
            )
            DateField(
                label = "Hasta",
                value = toDate,
                onChange = onToDateChange,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FilterChipOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val shape = RoundedCornerShape(Radii.pill)
    Box(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(shape)
            .background(if (selected) colors.ink else colors.surfaceSubtle, shape)
            .then(
                if (selected) Modifier else Modifier.border(Hairline.width, colors.border, shape),
            )
            .clickable(onClick = onClick)
            .padding(vertical = Spacing.xs, horizontal = Spacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (selected) typography.captionStrong else typography.captionMedium,
            color = if (selected) colors.onInk else colors.ink,
        )
    }
}
