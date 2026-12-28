package com.javiimiralles.openmoney.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import com.javiimiralles.openmoney.data.model.TransactionSortOrder
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.todayIso
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.FilterBar
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.TransactionFiltersPanel
import com.javiimiralles.openmoney.ui.components.TransactionRow
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    uiState: TransactionsUiState,
    onSearchChange: (String) -> Unit,
    onTypeChange: (TransactionType?) -> Unit,
    onToggleType: (TransactionType) -> Unit,
    onToggleMonth: (YearMonth) -> Unit,
    onAccountChange: (Long) -> Unit,
    onCategoryChange: (Long) -> Unit,
    onFromDateChange: (String?) -> Unit,
    onToDateChange: (String?) -> Unit,
    onMinAmountChange: (String) -> Unit,
    onMaxAmountChange: (String) -> Unit,
    onSortOrderChange: (TransactionSortOrder) -> Unit,
    onResetFilters: () -> Unit,
    onLoadMore: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onAddTransaction: () -> Unit,
    onExportFilteredCsv: () -> Unit,
    onDismissCsvMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var panelOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val thisMonth = remember { YearMonth.from(LocalDate.parse(todayIso())) }
    val lastMonth = remember { thisMonth.minusMonths(1) }
    val isThisMonth = uiState.filters.fromDate == thisMonth.atDay(1).toString() &&
        uiState.filters.toDate == thisMonth.atEndOfMonth().toString()
    val isLastMonth = uiState.filters.fromDate == lastMonth.atDay(1).toString() &&
        uiState.filters.toDate == lastMonth.atEndOfMonth().toString()
    val isDateGrouped = uiState.filters.sortOrder == TransactionSortOrder.DATE_DESC ||
        uiState.filters.sortOrder == TransactionSortOrder.DATE_ASC

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= (layoutInfo.totalItemsCount - 3).coerceAtLeast(0)
        }
    }

    LaunchedEffect(shouldLoadMore, uiState.hasMore, uiState.flatItems.size) {
        if (shouldLoadMore && uiState.hasMore && !uiState.loading) {
            onLoadMore()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = Spacing.xxl),
        ) {
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.md, bottom = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.screen),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Movimientos",
                            style = typography.screenTitle,
                            color = colors.ink,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (uiState.summary.count > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(Radii.md))
                                        .background(colors.surfaceSubtle)
                                        .border(Hairline.width, colors.border, RoundedCornerShape(Radii.md))
                                        .clickable(enabled = !uiState.exportingCsv, onClick = onExportFilteredCsv)
                                        .semantics { contentDescription = "Exportar movimientos filtrados a CSV" },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (uiState.exportingCsv) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = colors.ink,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.FileUpload,
                                            contentDescription = null,
                                            tint = colors.ink,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(Radii.md))
                                    .background(colors.ink)
                                    .clickable(onClick = onAddTransaction)
                                    .semantics { contentDescription = "Nuevo movimiento" },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = colors.onInk,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    FilterBar(
                        search = uiState.filters.search,
                        onSearchChange = onSearchChange,
                        activeCount = uiState.activeCount,
                        activeLabels = uiState.activeLabels,
                        panelOpen = panelOpen,
                        onTogglePanel = { panelOpen = !panelOpen },
                        onClear = onResetFilters,
                        modifier = Modifier.padding(horizontal = Spacing.screen),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = Spacing.screen),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        QuickChip("Este mes", isThisMonth) { onToggleMonth(thisMonth) }
                        QuickChip("Mes pasado", isLastMonth) { onToggleMonth(lastMonth) }
                        QuickChip("Gasto", uiState.filters.type == TransactionType.EXPENSE) {
                            onToggleType(TransactionType.EXPENSE)
                        }
                        QuickChip("Ingreso", uiState.filters.type == TransactionType.INCOME) {
                            onToggleType(TransactionType.INCOME)
                        }
                        QuickChip("Inversión", uiState.filters.type == TransactionType.INVESTMENT) {
                            onToggleType(TransactionType.INVESTMENT)
                        }
                        QuickChip("Transf.", uiState.filters.type == TransactionType.TRANSFER) {
                            onToggleType(TransactionType.TRANSFER)
                        }
                    }

                    if (uiState.csvMessage != null) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = Spacing.screen)
                                .clickable(onClick = onDismissCsvMessage),
                        ) {
                            OpenMoneyCard(
                                variant = CardVariant.Tonal,
                                contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                            ) {
                                Text(
                                    text = uiState.csvMessage,
                                    style = typography.captionMedium,
                                    color = colors.positive,
                                )
                            }
                        }
                    }

                    if (!uiState.loading && uiState.summary.count > 0) {
                        val noun = if (uiState.summary.count == 1) "movimiento" else "movimientos"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.screen)
                                .clip(RoundedCornerShape(Radii.md))
                                .background(colors.surfaceSubtle)
                                .padding(horizontal = Spacing.md, vertical = Spacing.sm + 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${uiState.summary.count} $noun",
                                style = typography.captionMedium,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = if (uiState.summary.currency != null) {
                                    val prefix = if (uiState.summary.net > 0.0) "+" else ""
                                    "$prefix${formatMoney(uiState.summary.net, uiState.summary.currency)}"
                                } else {
                                    "Divisas mixtas"
                                },
                                style = typography.amountSm,
                                color = when {
                                    uiState.summary.currency == null -> colors.textSecondary
                                    uiState.summary.net > 0.0 -> colors.positive
                                    else -> colors.ink
                                },
                            )
                        }
                    }
                }
            }

            if (!uiState.loading && uiState.flatItems.isEmpty()) {
                item(key = "empty") {
                    Box(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.md)) {
                        OpenMoneyCard(variant = CardVariant.Tonal) {
                            Text(
                                text = if (uiState.activeCount > 0) {
                                    "No hay movimientos que coincidan con los filtros."
                                } else {
                                    "Todavía no hay movimientos. Pulsa + para registrar el primero."
                                },
                                style = typography.bodySm,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            } else if (isDateGrouped) {
                uiState.groups.forEach { group ->
                    item(key = "section-${group.date}") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            HorizontalDivider(thickness = Hairline.width, color = colors.borderSubtle)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.surfaceElevated)
                                    .padding(horizontal = Spacing.screen, vertical = Spacing.sm),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = formatDateEs(group.date),
                                    style = typography.captionStrong,
                                    color = colors.textSecondary,
                                )
                                Text(
                                    text = if (group.currency != null) {
                                        val prefix = if (group.signedTotal > 0.0) "+" else ""
                                        "$prefix${formatMoney(group.signedTotal, group.currency)}"
                                    } else {
                                        "Divisas mixtas"
                                    },
                                    style = typography.amountSm,
                                    color = when {
                                        group.currency == null -> colors.textMuted
                                        group.signedTotal > 0.0 -> colors.positive
                                        else -> colors.textSecondary
                                    },
                                )
                            }
                            HorizontalDivider(thickness = Hairline.width, color = colors.borderSubtle)
                        }
                    }
                    itemsIndexed(group.items, key = { _, tx -> tx.id }) { index, tx ->
                        TransactionRow(
                            transaction = tx,
                            onClick = { onTransactionClick(tx.id) },
                            showDate = false,
                            showDivider = index < group.items.lastIndex,
                        )
                    }
                }
            } else {
                itemsIndexed(uiState.flatItems, key = { _, tx -> tx.id }) { index, tx ->
                    TransactionRow(
                        transaction = tx,
                        onClick = { onTransactionClick(tx.id) },
                        showDate = true,
                        showDivider = index < uiState.flatItems.lastIndex,
                    )
                }
            }

            if (uiState.hasMore && uiState.flatItems.isNotEmpty()) {
                item(key = "loading-more") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.lg),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = colors.ink,
                        )
                    }
                }
            }
        }
    }

    if (panelOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { panelOpen = false },
            sheetState = sheetState,
            containerColor = colors.canvas,
            contentColor = colors.ink,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screen)
                    .padding(bottom = Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 36.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Filtros",
                        style = typography.topBarTitle,
                        color = colors.ink,
                    )
                    if (uiState.activeCount > 0) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(Radii.sm))
                                .clickable(onClick = onResetFilters)
                                .padding(horizontal = Spacing.sm),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Limpiar",
                                style = typography.captionStrong,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
                TransactionFiltersPanel(
                    selectedType = uiState.filters.type,
                    onTypeChange = onTypeChange,
                    accountId = uiState.filters.accountId,
                    accountOptions = uiState.accountOptions,
                    onAccountChange = onAccountChange,
                    categoryId = uiState.filters.categoryId,
                    categoryOptions = uiState.categoryOptions,
                    onCategoryChange = onCategoryChange,
                    fromDate = uiState.filters.fromDate,
                    toDate = uiState.filters.toDate,
                    onFromDateChange = onFromDateChange,
                    onToDateChange = onToDateChange,
                    minAmount = uiState.filters.minAmount,
                    maxAmount = uiState.filters.maxAmount,
                    onMinAmountChange = onMinAmountChange,
                    onMaxAmountChange = onMaxAmountChange,
                    sortOrder = uiState.filters.sortOrder,
                    onSortOrderChange = onSortOrderChange,
                )
                OpenMoneyButton(
                    label = "Aplicar filtros",
                    onClick = { panelOpen = false },
                )
            }
        }
    }
}

@Composable
private fun QuickChip(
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
            .padding(horizontal = Spacing.md, vertical = Spacing.xs + 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = if (selected) typography.captionStrong else typography.captionMedium,
            color = if (selected) colors.onInk else colors.ink,
            maxLines = 1,
        )
    }
}
