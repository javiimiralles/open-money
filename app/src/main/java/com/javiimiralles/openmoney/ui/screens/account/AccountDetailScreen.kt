package com.javiimiralles.openmoney.ui.screens.account

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.domain.MONEY_MASK
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.domain.parseAmount
import com.javiimiralles.openmoney.ui.components.AccountSparkline
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.components.OpenMoneyTextField
import com.javiimiralles.openmoney.ui.components.TransactionRow
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailScreen(
    uiState: AccountDetailUiState,
    onQuickAction: (TransactionType) -> Unit,
    onTransactionClick: (Long) -> Unit,
    onViewAllTransactions: () -> Unit,
    onReconcile: (String, () -> Unit) -> Unit,
    onClearReconcileError: () -> Unit,
    onAccountMissing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var reconcileOpen by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.accountMissing) {
        if (uiState.accountMissing) {
            onAccountMissing()
        }
    }

    val account = uiState.account ?: return
    val dotColor = account.color?.let(::parseComposeColor) ?: colors.ink

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(bottom = Spacing.xxl),
    ) {
        item(key = "hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                    Text(
                        text = account.name,
                        style = typography.sectionTitle,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (account.isPrimary) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Cuenta principal",
                            tint = colors.textMuted,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                if (!account.identifier.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(Spacing.xxs))
                    Text(
                        text = account.identifier,
                        style = typography.caption,
                        color = colors.textMuted,
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.sm))
                BalanceHeadline(
                    amount = account.balance,
                    currency = account.currency,
                    hidden = uiState.balancesHidden,
                )
                if (account.currency != "EUR") {
                    Spacer(modifier = Modifier.height(Spacing.xxs))
                    Text(
                        text = if (uiState.balancesHidden) {
                            "≈ $MONEY_MASK"
                        } else {
                            "≈ ${formatMoney(account.eurEquivalent, "EUR")}"
                        },
                        style = typography.captionMedium.copy(fontFeatureSettings = "tnum"),
                        color = if (account.rateMissing) colors.warning else colors.textMuted,
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    ScopedActionTile(
                        icon = Icons.Rounded.Remove,
                        label = "Gasto",
                        emphasized = true,
                        onClick = { onQuickAction(TransactionType.EXPENSE) },
                        modifier = Modifier.weight(1f),
                    )
                    ScopedActionTile(
                        icon = Icons.Rounded.Add,
                        label = "Ingreso",
                        onClick = { onQuickAction(TransactionType.INCOME) },
                        modifier = Modifier.weight(1f),
                    )
                    ScopedActionTile(
                        icon = Icons.Rounded.SwapHoriz,
                        label = "Transf.",
                        onClick = { onQuickAction(TransactionType.TRANSFER) },
                        modifier = Modifier.weight(1f),
                    )
                    ScopedActionTile(
                        icon = Icons.Rounded.Balance,
                        label = "Ajustar",
                        onClick = {
                            onClearReconcileError()
                            reconcileOpen = true
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            HorizontalDivider(thickness = Hairline.width, color = colors.border)
        }

        item(key = "evolution") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screen, vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Text(
                    text = "Evolución (30 días)",
                    style = typography.sectionTitle,
                    color = colors.ink,
                )
                if (uiState.balanceHistory.isNotEmpty()) {
                    AccountSparkline(
                        points = uiState.balanceHistory,
                        currency = account.currency,
                        hidden = uiState.balancesHidden,
                        lineColor = dotColor,
                    )
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radii.lg),
                    color = colors.surfaceSubtle,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        FlowSummaryRow(
                            label = "Entradas este mes",
                            value = if (uiState.balancesHidden) MONEY_MASK else "+${formatMoney(uiState.monthFlow.inflows, account.currency)}",
                            valueColor = colors.positive,
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Spacing.lg),
                            thickness = Hairline.width,
                            color = colors.border,
                        )
                        FlowSummaryRow(
                            label = "Salidas este mes",
                            value = if (uiState.balancesHidden) MONEY_MASK else formatMoney(-uiState.monthFlow.outflows, account.currency),
                            valueColor = colors.ink,
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = Spacing.lg),
                            thickness = Hairline.width,
                            color = colors.border,
                        )
                        val netPrefix = if (uiState.monthFlow.net > 0.0) "+" else ""
                        FlowSummaryRow(
                            label = "Flujo neto",
                            value = if (uiState.balancesHidden) MONEY_MASK else "$netPrefix${formatMoney(uiState.monthFlow.net, account.currency)}",
                            valueColor = if (uiState.monthFlow.net >= 0.0) colors.positive else colors.negative,
                        )
                    }
                }
            }
            HorizontalDivider(thickness = Hairline.width, color = colors.border)
        }

        item(key = "recent-header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.screen)
                    .padding(top = Spacing.lg, bottom = Spacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Últimos movimientos",
                    style = typography.sectionTitle,
                    color = colors.ink,
                )
                if (uiState.recentTransactions.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(Radii.sm))
                            .clickable(onClick = onViewAllTransactions)
                            .padding(horizontal = Spacing.sm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Ver todo",
                            style = typography.captionMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        }

        if (uiState.recentTransactions.isEmpty() && !uiState.loading) {
            item(key = "empty") {
                Box(modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.sm)) {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Text(
                            text = "Esta cuenta todavía no tiene movimientos.",
                            style = typography.bodySm,
                            color = colors.textSecondary,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(uiState.recentTransactions, key = { _, tx -> tx.id }) { index, tx ->
                TransactionRow(
                    transaction = tx,
                    onClick = { onTransactionClick(tx.id) },
                    showDate = true,
                    showDivider = index < uiState.recentTransactions.lastIndex,
                )
            }
        }
    }

    if (reconcileOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var realBalanceText by remember { mutableStateOf("") }
        val parsed = parseAmount(realBalanceText)
        val delta = parsed?.let { it - account.balance }

        ModalBottomSheet(
            onDismissRequest = { reconcileOpen = false },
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
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    Text("Ajustar saldo", style = typography.topBarTitle, color = colors.ink)
                    Text(
                        text = "Saldo registrado: ${formatMoney(account.balance, account.currency)}",
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = colors.textMuted,
                    )
                }
                OpenMoneyTextField(
                    label = "Saldo real (${account.currency})",
                    value = realBalanceText,
                    onValueChange = {
                        realBalanceText = it
                        onClearReconcileError()
                    },
                    placeholder = "0,00",
                    keyboardType = KeyboardType.Decimal,
                    error = uiState.reconcileError,
                )
                if (delta != null && abs(delta) >= 0.005) {
                    val prefix = if (delta > 0.0) "+" else ""
                    OpenMoneyCard(
                        variant = CardVariant.Tonal,
                        contentPadding = PaddingValues(Spacing.md),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Se creará un ajuste de",
                                style = typography.bodySm,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = "$prefix${formatMoney(delta, account.currency)}",
                                style = typography.amountMd,
                                color = if (delta > 0.0) colors.positive else colors.ink,
                            )
                        }
                    }
                }
                OpenMoneyButton(
                    label = "Aplicar ajuste",
                    loading = uiState.reconciling,
                    onClick = {
                        onReconcile(realBalanceText) { reconcileOpen = false }
                    },
                )
            }
        }
    }
}

@Composable
private fun BalanceHeadline(amount: Double, currency: String, hidden: Boolean) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    if (hidden) {
        Text(text = MONEY_MASK, style = typography.displayAmount, color = colors.ink, maxLines = 1)
        return
    }
    val formatted = formatMoney(amount, currency)
    val commaIndex = formatted.lastIndexOf(',')
    if (commaIndex <= 0) {
        Text(text = formatted, style = typography.displayAmount, color = colors.ink, maxLines = 1)
        return
    }
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontFamily = typography.displayAmount.fontFamily,
                    fontWeight = typography.displayAmount.fontWeight,
                    fontSize = typography.displayAmount.fontSize,
                    letterSpacing = typography.displayAmount.letterSpacing,
                    fontFeatureSettings = typography.displayAmount.fontFeatureSettings,
                    color = colors.ink,
                ),
            ) { append(formatted.substring(0, commaIndex)) }
            withStyle(
                SpanStyle(
                    fontFamily = typography.displayAmountCents.fontFamily,
                    fontWeight = typography.displayAmountCents.fontWeight,
                    fontSize = typography.displayAmountCents.fontSize,
                    letterSpacing = typography.displayAmountCents.letterSpacing,
                    fontFeatureSettings = typography.displayAmountCents.fontFeatureSettings,
                    color = colors.textMuted,
                ),
            ) { append(formatted.substring(commaIndex)) }
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun ScopedActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val bg = if (emphasized) colors.ink else colors.surfaceSubtle
    val fg = if (emphasized) colors.onInk else colors.ink
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Radii.md))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs, Alignment.CenterVertically),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            style = typography.captionMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FlowSummaryRow(label: String, value: String, valueColor: Color) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = typography.bodySm, color = colors.textSecondary)
        Text(text = value, style = typography.amountSm, color = valueColor)
    }
}
