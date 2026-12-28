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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.MONEY_MASK
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.components.AccountListRow
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.QuickActions
import com.javiimiralles.openmoney.ui.components.TransactionRow
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onToggleBalancesHidden: () -> Unit,
    onAccountClick: (Long) -> Unit,
    onAddAccountClick: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onQuickAction: (TransactionType) -> Unit,
    onViewAllTransactions: () -> Unit,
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
                    OpenMoneyCard(
                        variant = CardVariant.Warning,
                        contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                    ) {
                        Text(
                            text = "Alguna divisa no tiene tasa de cambio guardada; se estima 1:1.",
                            style = typography.caption,
                            color = colors.warning,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.md + 2.dp))
                QuickActions(onSelect = onQuickAction)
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
