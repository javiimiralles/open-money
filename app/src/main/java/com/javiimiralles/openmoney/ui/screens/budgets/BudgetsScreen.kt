package com.javiimiralles.openmoney.ui.screens.budgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.domain.BudgetProgressItem
import com.javiimiralles.openmoney.domain.BudgetStatus
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.formatNumberForField
import com.javiimiralles.openmoney.ui.components.ButtonVariant
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.OpenMoneyProgressBar
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.SelectField
import com.javiimiralles.openmoney.ui.components.SelectOption
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import java.time.YearMonth
import kotlin.math.abs
import kotlin.math.roundToInt

private val MONTH_NAMES_ES = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
)

private val THRESHOLD_OPTIONS = listOf(0.7, 0.8, 0.9)

private fun formatYearMonthEs(ym: YearMonth): String =
    "${MONTH_NAMES_ES[ym.monthValue - 1]} ${ym.year}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    uiState: BudgetsUiState,
    showAddSheet: Boolean,
    onDismissAddSheet: () -> Unit,
    onRequestAddSheet: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddBudget: (Long?, String, Double, () -> Unit) -> Unit,
    onUpdateBudget: (Long, String, Double, () -> Unit) -> Unit,
    onDeleteBudget: (Long, () -> Unit) -> Unit,
    onClearError: () -> Unit,
    onViewCategoryMovements: (Long, YearMonth) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var editingItem by remember { mutableStateOf<BudgetProgressItem?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(bottom = Spacing.xxl),
    ) {
        item(key = "stepper") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.sm, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Mes anterior",
                        tint = colors.ink,
                    )
                }
                Text(
                    text = formatYearMonthEs(uiState.selectedMonth),
                    style = typography.topBarTitle,
                    color = colors.ink,
                )
                IconButton(onClick = onNextMonth) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Mes siguiente",
                        tint = colors.ink,
                    )
                }
            }
        }

        if (uiState.items.isNotEmpty()) {
            item(key = "summary") {
                val summary = uiState.summary
                val progressColor = when {
                    summary.totalSpentEur > summary.totalLimitEur + 1e-9 -> colors.negative
                    summary.overallProgress >= 0.8 -> colors.warning
                    else -> colors.ink
                }
                Box(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.sm)) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                                    Text(
                                        text = "Gastado en el mes · EUR",
                                        style = typography.caption,
                                        color = colors.textMuted,
                                    )
                                    Text(
                                        text = formatMoney(summary.totalSpentEur, "EUR"),
                                        style = typography.headlineAmount,
                                        color = colors.ink,
                                    )
                                }
                                Text(
                                    text = "de ${formatMoney(summary.totalLimitEur, "EUR")}",
                                    style = typography.captionMedium.copy(fontFeatureSettings = "tnum"),
                                    color = colors.textSecondary,
                                )
                            }
                            OpenMoneyProgressBar(
                                progress = summary.overallProgress.toFloat(),
                                height = 8.dp,
                                fillColor = progressColor,
                            )
                            val remText = if (summary.remainingEur >= 0.0) {
                                "Disponible: ${formatMoney(summary.remainingEur, "EUR")}"
                            } else {
                                "Excedido en ${formatMoney(abs(summary.remainingEur), "EUR")}"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = remText,
                                    style = typography.captionMedium.copy(fontFeatureSettings = "tnum"),
                                    color = if (summary.remainingEur >= 0.0) colors.textSecondary else colors.negative,
                                )
                                Text(
                                    text = "${(summary.overallProgress * 100.0).roundToInt()} %",
                                    style = typography.captionStrong.copy(fontFeatureSettings = "tnum"),
                                    color = progressColor,
                                )
                            }
                            summary.safeDailySpendEur?.let { daily ->
                                val dayNoun = if (summary.daysRemainingInMonth == 1) "día" else "días"
                                Text(
                                    text = "Puedes gastar ${formatMoney(daily, "EUR")}/día los próximos ${summary.daysRemainingInMonth} $dayNoun.",
                                    style = typography.caption,
                                    color = colors.textMuted,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.md))
            }

            itemsIndexed(uiState.items, key = { _, item -> item.budget.id }) { index, item ->
                BudgetCategoryRow(
                    item = item,
                    onClick = {
                        onClearError()
                        editingItem = item
                    },
                    showDivider = index < uiState.items.lastIndex,
                )
            }
        } else if (!uiState.loading) {
            item(key = "empty") {
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Text(
                            text = "No tienes presupuestos mensuales todavía. Define límites por categoría para controlar tu gasto con calma.",
                            style = typography.bodySm,
                            color = colors.textSecondary,
                        )
                    }
                    OpenMoneyButton(
                        label = "Crear presupuesto",
                        onClick = {
                            onClearError()
                            onRequestAddSheet()
                        },
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var selectedCategoryId by remember {
            mutableStateOf(uiState.availableCategories.firstOrNull()?.id)
        }
        var limitText by remember { mutableStateOf("") }
        var threshold by remember { mutableDoubleStateOf(0.8) }
        val suggestedAvg = selectedCategoryId?.let { uiState.avg3MonthsByCategory[it] }
            ?.takeIf { it > 0.0 }

        ModalBottomSheet(
            onDismissRequest = onDismissAddSheet,
            sheetState = sheetState,
            containerColor = colors.canvas,
            contentColor = colors.ink,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing.screen)
                    .padding(bottom = Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                Text("Nuevo presupuesto", style = typography.topBarTitle, color = colors.ink)
                if (uiState.availableCategories.isEmpty()) {
                    Text(
                        text = "Todas tus categorías de gasto ya tienen presupuesto asignado.",
                        style = typography.bodySm,
                        color = colors.textSecondary,
                    )
                } else {
                    SelectField(
                        label = "Categoría",
                        value = selectedCategoryId,
                        options = uiState.availableCategories.map { SelectOption(it.name, it.id, it.icon) },
                        onChange = {
                            selectedCategoryId = it
                            onClearError()
                        },
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        OpenMoneyTextField(
                            label = "Límite mensual (EUR)",
                            value = limitText,
                            onValueChange = {
                                limitText = it
                                onClearError()
                            },
                            placeholder = "0,00",
                            keyboardType = KeyboardType.Decimal,
                            error = uiState.formError,
                        )
                        if (suggestedAvg != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(Radii.pill))
                                    .background(colors.surfaceSubtle)
                                    .border(Hairline.width, colors.border, RoundedCornerShape(Radii.pill))
                                    .clickable {
                                        limitText = formatNumberForField(suggestedAvg)
                                        onClearError()
                                    }
                                    .padding(horizontal = Spacing.md, vertical = Spacing.xs + 2.dp),
                            ) {
                                Text(
                                    text = "Usar media 3 meses: ${formatMoney(suggestedAvg, "EUR")}",
                                    style = typography.captionMedium.copy(fontFeatureSettings = "tnum"),
                                    color = colors.ink,
                                )
                            }
                        }
                    }
                    ThresholdSelector(selected = threshold, onSelect = { threshold = it })
                    OpenMoneyButton(
                        label = "Guardar presupuesto",
                        loading = uiState.saving,
                        onClick = {
                            onAddBudget(selectedCategoryId, limitText, threshold) {
                                onDismissAddSheet()
                            }
                        },
                    )
                }
            }
        }
    }

    editingItem?.let { item ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var limitText by remember(item.budget.id) {
            mutableStateOf(formatNumberForField(item.budget.monthlyLimit))
        }
        var threshold by remember(item.budget.id) { mutableDoubleStateOf(item.budget.alertThreshold) }

        ModalBottomSheet(
            onDismissRequest = { editingItem = null },
            sheetState = sheetState,
            containerColor = colors.canvas,
            contentColor = colors.ink,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing.screen)
                    .padding(bottom = Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.budget.categoryName,
                        style = typography.topBarTitle,
                        color = colors.ink,
                    )
                    Text(
                        text = "${formatMoney(item.spentEur, "EUR")} gastado",
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = colors.textMuted,
                    )
                }
                OpenMoneyTextField(
                    label = "Límite mensual (EUR)",
                    value = limitText,
                    onValueChange = {
                        limitText = it
                        onClearError()
                    },
                    placeholder = "0,00",
                    keyboardType = KeyboardType.Decimal,
                    error = uiState.formError,
                )
                ThresholdSelector(selected = threshold, onSelect = { threshold = it })
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OpenMoneyButton(
                        label = "Guardar cambios",
                        loading = uiState.saving,
                        onClick = {
                            onUpdateBudget(item.budget.id, limitText, threshold) {
                                editingItem = null
                            }
                        },
                    )
                    OpenMoneyButton(
                        label = "Ver movimientos del mes",
                        variant = ButtonVariant.Secondary,
                        onClick = {
                            editingItem = null
                            onViewCategoryMovements(item.budget.categoryId, uiState.selectedMonth)
                        },
                    )
                    OpenMoneyButton(
                        label = "Eliminar presupuesto",
                        variant = ButtonVariant.Destructive,
                        onClick = {
                            onDeleteBudget(item.budget.id) { editingItem = null }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetCategoryRow(
    item: BudgetProgressItem,
    onClick: () -> Unit,
    showDivider: Boolean,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val fillColor = when (item.status) {
        BudgetStatus.EXCEEDED -> colors.negative
        BudgetStatus.WARNING -> colors.warning
        BudgetStatus.OK -> colors.ink
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = Spacing.screen, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(Radii.sm))
                        .background(colors.surfaceSubtle),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = resolveCategoryIcon(item.budget.categoryIcon),
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = item.budget.categoryName,
                        style = typography.bodyMdMedium,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (item.remainingEur >= 0.0) {
                            "Quedan ${formatMoney(item.remainingEur, "EUR")}"
                        } else {
                            "Excedido en ${formatMoney(abs(item.remainingEur), "EUR")}"
                        },
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = if (item.status == BudgetStatus.EXCEEDED) colors.negative else colors.textMuted,
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = formatMoney(item.spentEur, "EUR"),
                        style = typography.amountSm,
                        color = if (item.status == BudgetStatus.EXCEEDED) colors.negative else colors.ink,
                    )
                    Text(
                        text = "de ${formatMoney(item.budget.monthlyLimit, "EUR")} · ${(item.progress * 100.0).roundToInt()} %",
                        style = typography.axisLabel,
                        color = colors.textMuted,
                    )
                }
            }
            OpenMoneyProgressBar(
                progress = item.progress.toFloat(),
                height = 6.dp,
                fillColor = fillColor,
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = Spacing.screen),
                thickness = Hairline.width,
                color = colors.borderSubtle,
            )
        }
    }
}

@Composable
private fun ThresholdSelector(selected: Double, onSelect: (Double) -> Unit) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text("Aviso preventivo", style = typography.bodySmMedium, color = colors.textSecondary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            THRESHOLD_OPTIONS.forEach { value ->
                val isSelected = abs(selected - value) < 0.01
                val shape = RoundedCornerShape(Radii.md)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .clickable { onSelect(value) },
                    shape = shape,
                    color = if (isSelected) colors.ink else colors.surfaceSubtle,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${(value * 100).roundToInt()} %",
                            style = if (isSelected) typography.captionStrong else typography.captionMedium,
                            color = if (isSelected) colors.onInk else colors.ink,
                        )
                    }
                }
            }
        }
    }
}
