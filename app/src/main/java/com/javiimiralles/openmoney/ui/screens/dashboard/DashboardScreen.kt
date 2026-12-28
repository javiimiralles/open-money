package com.javiimiralles.openmoney.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.RecurringRuleType
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.BudgetStatus
import com.javiimiralles.openmoney.domain.MONEY_MASK
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.formatRelativeDaysEs
import com.javiimiralles.openmoney.ui.components.AccountListRow
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.OpenMoneyProgressBar
import com.javiimiralles.openmoney.ui.components.QuickActions
import com.javiimiralles.openmoney.ui.components.TransactionRow
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onToggleBalancesHidden: () -> Unit,
    onAccountClick: (Long) -> Unit,
    onAddAccountClick: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onQuickAction: (TransactionType) -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenExchangeRates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(bottom = Spacing.xxl),
    ) {
        item(key = "top-bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .padding(horizontal = Spacing.screen, vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Open Money",
                    style = typography.topBarTitle,
                    color = colors.ink,
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceSubtle)
                        .clickable(onClick = onToggleBalancesHidden)
                        .semantics {
                            contentDescription = if (uiState.balancesHidden) {
                                "Mostrar importes"
                            } else {
                                "Ocultar importes"
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (uiState.balancesHidden) {
                            Icons.Rounded.VisibilityOff
                        } else {
                            Icons.Rounded.Visibility
                        },
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        item(key = "hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screen)
                    .padding(top = Spacing.xxs, bottom = Spacing.lg),
            ) {
                Text(
                    text = "Patrimonio neto · EUR",
                    style = typography.captionMedium,
                    color = colors.textMuted,
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                NetWorthHeadline(
                    amountEur = uiState.netWorthEur,
                    hidden = uiState.balancesHidden,
                )

                val positiveAccounts = uiState.accounts.filter { it.eurEquivalent > 0.0 }
                val hasNegativeAccounts = uiState.accounts.any { it.eurEquivalent < 0.0 }
                if (positiveAccounts.isNotEmpty() && !uiState.balancesHidden) {
                    Spacer(modifier = Modifier.height(Spacing.md))
                    AccountAllocationBar(accounts = positiveAccounts)
                    if (hasNegativeAccounts) {
                        Spacer(modifier = Modifier.height(Spacing.xs))
                        Text(
                            text = "Distribución de saldos positivos",
                            style = typography.caption,
                            color = colors.textMuted,
                        )
                    }
                }

                if (uiState.hasMissingRates) {
                    Spacer(modifier = Modifier.height(Spacing.sm))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radii.lg))
                            .clickable(onClick = onOpenExchangeRates),
                    ) {
                        OpenMoneyCard(
                            variant = CardVariant.Warning,
                            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                        ) {
                            Text(
                                text = "Alguna divisa no tiene tasa guardada; se estima 1:1. Pulsa para configurar.",
                                style = typography.caption,
                                color = colors.warning,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.md + 2.dp))
                QuickActions(onSelect = onQuickAction)

                Spacer(modifier = Modifier.height(Spacing.md))
                ThisMonthSummaryStrip(
                    income = uiState.currentMonthNet.income,
                    expense = uiState.currentMonthNet.expense,
                    hidden = uiState.balancesHidden,
                    onClick = onOpenStats,
                )
            }
            HorizontalDivider(thickness = Hairline.width, color = colors.border)
        }

        item(key = "accounts") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screen)
                    .padding(top = Spacing.lg),
            ) {
                SectionHeader(
                    title = "Cuentas",
                    actionLabel = "+ Añadir",
                    onAction = onAddAccountClick,
                )
                Spacer(modifier = Modifier.height(Spacing.sm))
                if (uiState.accounts.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radii.lg),
                        color = colors.surfaceSubtle,
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            uiState.accounts.forEachIndexed { index, account ->
                                AccountListRow(
                                    account = account,
                                    onClick = { onAccountClick(account.id) },
                                    hidden = uiState.balancesHidden,
                                    showDivider = index < uiState.accounts.lastIndex,
                                )
                            }
                        }
                    }
                } else if (!uiState.loading) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        OpenMoneyCard(variant = CardVariant.Tonal) {
                            Text(
                                text = "Todavía no tienes cuentas. Crea la primera para empezar a organizar tu dinero.",
                                style = typography.bodySm,
                                color = colors.textSecondary,
                            )
                        }
                        OpenMoneyButton(label = "Nueva cuenta", onClick = onAddAccountClick)
                    }
                }
            }
        }

        if (uiState.budgetSummary != null && uiState.topBudgets.isNotEmpty()) {
            item(key = "budgets") {
                val summary = uiState.budgetSummary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.screen)
                        .padding(top = Spacing.lg),
                ) {
                    SectionHeader(
                        title = "Presupuestos del mes",
                        actionLabel = "Gestionar",
                        onAction = onOpenBudgets,
                    )
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radii.lg))
                            .clickable(onClick = onOpenBudgets),
                        shape = RoundedCornerShape(Radii.lg),
                        color = colors.surfaceSubtle,
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            val overallColor = when {
                                summary.totalSpentEur > summary.totalLimitEur + 1e-9 -> colors.negative
                                summary.overallProgress >= 0.8 -> colors.warning
                                else -> colors.ink
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = if (uiState.balancesHidden) {
                                            "Total del mes"
                                        } else {
                                            "${formatMoney(summary.totalSpentEur, "EUR")} / ${formatMoney(summary.totalLimitEur, "EUR")}"
                                        },
                                        style = typography.captionStrong.copy(fontFeatureSettings = "tnum"),
                                        color = colors.ink,
                                    )
                                    Text(
                                        text = "${(summary.overallProgress * 100.0).roundToInt()} %",
                                        style = typography.captionStrong.copy(fontFeatureSettings = "tnum"),
                                        color = overallColor,
                                    )
                                }
                                OpenMoneyProgressBar(
                                    progress = summary.overallProgress.toFloat(),
                                    height = 6.dp,
                                    fillColor = overallColor,
                                )
                            }
                            uiState.topBudgets.forEach { item ->
                                val barColor = when (item.status) {
                                    BudgetStatus.EXCEEDED -> colors.negative
                                    BudgetStatus.WARNING -> colors.warning
                                    BudgetStatus.OK -> colors.ink
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = item.budget.categoryName,
                                            style = typography.captionMedium,
                                            color = colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = if (uiState.balancesHidden) {
                                                MONEY_MASK
                                            } else {
                                                "${formatMoney(item.spentEur, "EUR")} / ${formatMoney(item.budget.monthlyLimit, "EUR")}"
                                            },
                                            style = typography.axisLabel,
                                            color = if (item.status == BudgetStatus.EXCEEDED) colors.negative else colors.textMuted,
                                        )
                                    }
                                    OpenMoneyProgressBar(
                                        progress = item.progress.toFloat(),
                                        height = 4.dp,
                                        fillColor = barColor,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.activeGoals.isNotEmpty()) {
            item(key = "goals") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.screen)
                        .padding(top = Spacing.lg),
                ) {
                    SectionHeader(
                        title = "Metas de ahorro",
                        actionLabel = "Ver todo",
                        onAction = onOpenGoals,
                    )
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radii.lg))
                            .clickable(onClick = onOpenGoals),
                        shape = RoundedCornerShape(Radii.lg),
                        color = colors.surfaceSubtle,
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            uiState.activeGoals.forEach { item ->
                                val barColor = item.goal.color?.let(::parseComposeColor) ?: colors.ink
                                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = item.goal.name,
                                            style = typography.bodySmMedium,
                                            color = colors.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = if (uiState.balancesHidden) {
                                                "${(item.progress * 100.0).roundToInt()} %"
                                            } else {
                                                "${formatMoney(item.currentEur, "EUR")} · ${(item.progress * 100.0).roundToInt()} %"
                                            },
                                            style = typography.axisLabel,
                                            color = colors.textMuted,
                                        )
                                    }
                                    OpenMoneyProgressBar(
                                        progress = item.progress.toFloat(),
                                        height = 5.dp,
                                        fillColor = barColor,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.upcomingRecurring.isNotEmpty()) {
            item(key = "upcoming") {
                val expensesTotal = uiState.upcomingRecurring
                    .filter { it.rule.type == RecurringRuleType.EXPENSE }
                    .sumOf { it.amountEur }
                val count = uiState.upcomingRecurring.size
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.screen)
                        .padding(top = Spacing.lg),
                ) {
                    SectionHeader(
                        title = "Próximos pagos (30 días)",
                        actionLabel = "Ver todo",
                        onAction = onOpenRecurring,
                    )
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radii.lg))
                            .clickable(onClick = onOpenRecurring),
                        shape = RoundedCornerShape(Radii.lg),
                        color = colors.surfaceSubtle,
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "$count ${if (count == 1) "regla programada" else "reglas programadas"}",
                                    style = typography.captionMedium,
                                    color = colors.textMuted,
                                )
                                if (expensesTotal > 0.0) {
                                    Text(
                                        text = if (uiState.balancesHidden) MONEY_MASK else "−${formatMoney(expensesTotal, "EUR")}",
                                        style = typography.captionStrong.copy(fontFeatureSettings = "tnum"),
                                        color = colors.ink,
                                    )
                                }
                            }
                            uiState.upcomingRecurring.take(2).forEachIndexed { idx, item ->
                                if (idx > 0) {
                                    HorizontalDivider(thickness = Hairline.width, color = colors.border)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.rule.notes?.takeIf { it.isNotBlank() }
                                                ?: item.rule.categoryName
                                                ?: item.rule.accountName,
                                            style = typography.bodySmMedium,
                                            color = colors.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = formatRelativeDaysEs(item.daysUntil),
                                            style = typography.axisLabel,
                                            color = colors.textMuted,
                                        )
                                    }
                                    val prefix = if (item.rule.type == RecurringRuleType.INCOME) "+" else ""
                                    val amtColor = if (item.rule.type == RecurringRuleType.INCOME) colors.positive else colors.ink
                                    Text(
                                        text = if (uiState.balancesHidden) MONEY_MASK else "$prefix${formatMoney(item.rule.amount, item.rule.currency)}",
                                        style = typography.amountSm,
                                        color = amtColor,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "recent-header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screen)
                    .padding(top = Spacing.lg, bottom = Spacing.xs),
            ) {
                SectionHeader(
                    title = "Últimos movimientos",
                    actionLabel = if (uiState.recentTransactions.isNotEmpty()) "Ver todo" else null,
                    onAction = onViewAllTransactions,
                )
            }
        }

        if (uiState.recentTransactions.isEmpty() && !uiState.loading) {
            item(key = "empty") {
                Box(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.sm)) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Text(
                            text = "Todavía no hay movimientos. Usa los accesos rápidos para registrar el primero.",
                            style = typography.bodySm,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(uiState.recentTransactions, key = { _, tx -> tx.id }) { index, transaction ->
                TransactionRow(
                    transaction = transaction,
                    onClick = { onTransactionClick(transaction.id) },
                    showDate = true,
                    showDivider = index < uiState.recentTransactions.lastIndex,
                )
            }
        }
    }
}

@Composable
private fun ThisMonthSummaryStrip(
    income: Double,
    expense: Double,
    hidden: Boolean,
    onClick: () -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val savingsRate = if (income > 0.0) ((income - expense) / income * 100.0).roundToInt() else null
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.lg))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(Radii.lg),
        color = colors.surfaceSubtle,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MonthMetric(
                label = "Ingresos mes",
                value = if (hidden) MONEY_MASK else "+${formatMoney(income, "EUR")}",
                valueColor = colors.positive,
                modifier = Modifier.weight(1f),
            )
            MonthMetric(
                label = "Gastos mes",
                value = if (hidden) MONEY_MASK else formatMoney(-expense, "EUR"),
                valueColor = colors.ink,
                modifier = Modifier.weight(1f),
            )
            MonthMetric(
                label = "Ahorro",
                value = when {
                    hidden -> MONEY_MASK
                    savingsRate == null -> "—"
                    else -> "$savingsRate %"
                },
                valueColor = when {
                    hidden || savingsRate == null -> colors.textMuted
                    savingsRate >= 0 -> colors.positive
                    else -> colors.negative
                },
                modifier = Modifier.weight(0.75f),
            )
        }
    }
}

@Composable
private fun MonthMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = typography.axisLabel,
            color = colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = typography.amountSm,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NetWorthHeadline(
    amountEur: Double,
    hidden: Boolean,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography

    if (hidden) {
        Text(
            text = MONEY_MASK,
            style = typography.displayAmount,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        return
    }

    val formatted = formatMoney(amountEur, "EUR")
    val commaIndex = formatted.lastIndexOf(',')
    if (commaIndex <= 0) {
        Text(
            text = formatted,
            style = typography.displayAmount,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        return
    }

    val integerPart = formatted.substring(0, commaIndex)
    val decimalPart = formatted.substring(commaIndex)
    val styled = buildAnnotatedString {
        withStyle(
            SpanStyle(
                fontFamily = typography.displayAmount.fontFamily,
                fontWeight = typography.displayAmount.fontWeight,
                fontSize = typography.displayAmount.fontSize,
                letterSpacing = typography.displayAmount.letterSpacing,
                fontFeatureSettings = typography.displayAmount.fontFeatureSettings,
                color = colors.ink,
            ),
        ) {
            append(integerPart)
        }
        withStyle(
            SpanStyle(
                fontFamily = typography.displayAmountCents.fontFamily,
                fontWeight = typography.displayAmountCents.fontWeight,
                fontSize = typography.displayAmountCents.fontSize,
                letterSpacing = typography.displayAmountCents.letterSpacing,
                fontFeatureSettings = typography.displayAmountCents.fontFeatureSettings,
                color = colors.textMuted,
            ),
        ) {
            append(decimalPart)
        }
    }

    Text(
        text = styled,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun AccountAllocationBar(accounts: List<AccountListItem>) {
    val colors = OpenMoneyTheme.colors
    val total = accounts.sumOf { it.eurEquivalent }.coerceAtLeast(0.01)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(Radii.pill)),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        accounts.forEach { account ->
            val weight = (account.eurEquivalent / total).toFloat().coerceAtLeast(0.02f)
            val sliceColor = account.color?.let(::parseComposeColor) ?: colors.ink
            Box(
                modifier = Modifier
                    .weight(weight)
                    .fillMaxHeight()
                    .background(sliceColor),
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String?,
    onAction: () -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = typography.sectionTitle,
            color = colors.ink,
        )
        if (actionLabel != null) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(Radii.sm))
                    .clickable(onClick = onAction)
                    .padding(horizontal = Spacing.sm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = typography.captionMedium,
                    color = colors.textSecondary,
                )
            }
        }
    }
}
