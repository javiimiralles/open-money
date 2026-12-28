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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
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
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography

    OpenMoneyCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(text = "Tipo", style = typography.bodySmStrong, color = colors.ink)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    FILTER_TYPE_OPTIONS.forEach { (value, label) ->
                        val selected = selectedType == value
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Radii.pill))
                                .background(if (selected) colors.ink else colors.white)
                                .border(1.dp, colors.ink, RoundedCornerShape(Radii.pill))
                                .clickable { onTypeChange(value) }
                                .padding(vertical = Spacing.xs, horizontal = Spacing.md),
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
}
