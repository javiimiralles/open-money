package com.javiimiralles.openmoney.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    uiState: TransactionsUiState,
    onSearchChange: (String) -> Unit,
    onTypeChange: (TransactionType?) -> Unit,
    onAccountChange: (Long) -> Unit,
    onCategoryChange: (Long) -> Unit,
    onFromDateChange: (String?) -> Unit,
    onToDateChange: (String?) -> Unit,
    onResetFilters: () -> Unit,
    onLoadMore: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onAddTransaction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var panelOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= (layoutInfo.totalItemsCount - 3).coerceAtLeast(0)
        }
    }

    LaunchedEffect(shouldLoadMore, uiState.hasMore, uiState.groups.size) {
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
                        .padding(horizontal = Spacing.screen)
                        .padding(top = Spacing.md, bottom = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Movimientos",
                            style = typography.screenTitle,
                            color = colors.ink,
                        )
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

                    FilterBar(
                        search = uiState.filters.search,
                        onSearchChange = onSearchChange,
                        activeCount = uiState.activeCount,
                        activeLabels = uiState.activeLabels,
                        panelOpen = panelOpen,
                        onTogglePanel = { panelOpen = !panelOpen },
                        onClear = onResetFilters,
                    )

                    if (!uiState.loading && uiState.summary.count > 0) {
                        val noun = if (uiState.summary.count == 1) "movimiento" else "movimientos"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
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

            if (!uiState.loading && uiState.groups.isEmpty()) {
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
            } else {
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
                if (uiState.hasMore) {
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
                )
                OpenMoneyButton(
                    label = "Aplicar filtros",
                    onClick = { panelOpen = false },
                )
            }
        }
    }
}
