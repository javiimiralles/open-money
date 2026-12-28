package com.javiimiralles.openmoney.ui.screens.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.FilterBar
import com.javiimiralles.openmoney.ui.components.MaikelAvatar
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.TransactionFiltersPanel
import com.javiimiralles.openmoney.ui.components.TransactionRow
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing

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

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    MaikelAvatar()
                    Text(
                        text = "Movimientos",
                        style = typography.displayXs,
                        color = colors.ink,
                    )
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
                    OpenMoneyCard(
                        variant = CardVariant.Sage,
                        contentPadding = PaddingValues(vertical = Spacing.md, horizontal = Spacing.lg),
                    ) {
                        val noun = if (uiState.summary.count == 1) "movimiento" else "movimientos"
                        val suffix = if (uiState.summary.currency != null) {
                            " · ${formatMoney(uiState.summary.net, uiState.summary.currency)}"
                        } else {
                            " · divisas mixtas"
                        }
                        Text(
                            text = "${uiState.summary.count} $noun$suffix",
                            style = typography.bodyMdStrong,
                            color = colors.ink,
                        )
                    }
                }
            }
        }

        if (!uiState.loading && uiState.groups.isEmpty()) {
            item(key = "empty") {
                OpenMoneyCard(variant = CardVariant.Sage) {
                    Text(
                        text = if (uiState.activeCount > 0) {
                            "No hay movimientos que coincidan con los filtros."
                        } else {
                            "Todavía no hay movimientos. Usa los accesos rápidos del Panel para registrar el primero."
                        },
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                }
            }
        } else {
            uiState.groups.forEach { group ->
                item(key = "section-${group.date}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Spacing.sm, bottom = Spacing.xs),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = formatDateEs(group.date),
                            style = typography.bodySmStrong,
                            color = colors.graphite,
                        )
                        Text(
                            text = if (group.currency != null) {
                                formatMoney(group.signedTotal, group.currency)
                            } else {
                                "Divisas mixtas"
                            },
                            style = typography.bodySmStrong,
                            color = colors.ink,
                        )
                    }
                }
                items(group.items, key = { it.id }) { tx ->
                    TransactionRow(
                        transaction = tx,
                        onClick = { onTransactionClick(tx.id) },
                    )
                }
            }
            if (uiState.hasMore) {
                item(key = "loading-more") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.md),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = colors.ink)
                    }
                }
            }
        }
    }

    if (panelOpen) {
        Dialog(
            onDismissRequest = { panelOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.xl)
                    .verticalScroll(rememberScrollState()),
            ) {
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
            }
        }
    }
}
