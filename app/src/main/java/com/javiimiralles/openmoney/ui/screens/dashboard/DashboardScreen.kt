package com.javiimiralles.openmoney.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.MONEY_MASK
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.getGreeting
import com.javiimiralles.openmoney.ui.components.AccountCardScroller
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.MaikelAvatar
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.QuickActions
import com.javiimiralles.openmoney.ui.components.TransactionRow
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing
import java.time.LocalTime

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onToggleBalancesHidden: () -> Unit,
    onAccountClick: (Long) -> Unit,
    onAddAccountClick: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onQuickAction: (TransactionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val greeting = remember { getGreeting(LocalTime.now().hour) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        modifier = Modifier.weight(1f),
                    ) {
                        MaikelAvatar()
                        Text(
                            text = greeting,
                            style = typography.displayXs,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onToggleBalancesHidden)
                            .semantics {
                                contentDescription = if (uiState.balancesHidden) {
                                    "Mostrar importes"
                                } else {
                                    "Ocultar importes"
                                }
                            }
                            .padding(Spacing.xs),
                    ) {
                        Icon(
                            imageVector = if (uiState.balancesHidden) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = null,
                            tint = colors.graphite,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                OpenMoneyCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        Text(
                            text = "Patrimonio neto",
                            style = typography.bodySm,
                            color = colors.graphite,
                        )
                        Text(
                            text = if (uiState.balancesHidden) {
                                MONEY_MASK
                            } else {
                                formatMoney(uiState.netWorthEur, "EUR")
                            },
                            style = typography.displayMd,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (uiState.hasMissingRates) {
                            Text(
                                text = "Alguna divisa no tiene tasa de cambio guardada; se muestra con tasa 1:1.",
                                style = typography.caption,
                                color = colors.warningDeep,
                            )
                        }
                        QuickActions(onSelect = onQuickAction)
                    }
                }

                Text(
                    text = "Cuentas",
                    style = typography.bodyMdStrong,
                    color = colors.ink,
                )

                if (uiState.accounts.isNotEmpty()) {
                    AccountCardScroller(
                        accounts = uiState.accounts,
                        onAccountClick = onAccountClick,
                        hidden = uiState.balancesHidden,
                        onAddAccount = onAddAccountClick,
                    )
                } else if (!uiState.loading) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                        OpenMoneyCard(variant = CardVariant.Sage) {
                            Text(
                                text = "Todavía no tienes cuentas. Crea la primera para empezar a organizar tu dinero.",
                                style = typography.bodyMd,
                                color = colors.graphite,
                            )
                        }
                        OpenMoneyButton(label = "Nueva cuenta", onClick = onAddAccountClick)
                    }
                }

                Text(
                    text = "Últimos movimientos",
                    style = typography.bodyMdStrong,
                    color = colors.ink,
                )
            }
        }

        if (uiState.recentTransactions.isEmpty() && !uiState.loading) {
            item(key = "empty") {
                OpenMoneyCard(variant = CardVariant.Sage) {
                    Text(
                        text = "Todavía no hay movimientos. Usa los accesos rápidos para registrar el primero.",
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                }
            }
        } else {
            items(uiState.recentTransactions, key = { it.id }) { transaction ->
                TransactionRow(
                    transaction = transaction,
                    onClick = { onTransactionClick(transaction.id) },
                )
            }
        }
    }
}
