package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun TransactionRow(
    transaction: TransactionWithDetails,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val isTransfer = transaction.type == TransactionType.TRANSFER
    val isIncome = transaction.type == TransactionType.INCOME
    val isInvestment = transaction.type == TransactionType.INVESTMENT
    val signedAmount = if (isIncome) transaction.amount else -transaction.amount

    val detail = if (isTransfer) {
        buildString {
            append("${transaction.accountName} → ${transaction.destinationAccountName ?: "?"}")
            if (transaction.destinationAmount != null && transaction.destinationAmount != transaction.amount) {
                append(" · ${formatMoney(transaction.destinationAmount, transaction.destinationCurrency ?: transaction.currency)}")
            }
        }
    } else {
        "${transaction.accountName} · ${transaction.categoryName ?: "Sin categoría"}"
    }

    val amountColor = when {
        isTransfer -> colors.ink
        isIncome -> colors.positiveDeep
        isInvestment -> colors.actionBlue
        else -> colors.negativeDeep
    }

    val notes = transaction.notes?.trim()?.takeIf { it.isNotEmpty() }
    val shape = RoundedCornerShape(Radii.xl)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = colors.white,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Text(
                    text = formatDateEs(transaction.date),
                    style = typography.caption,
                    color = colors.slate,
                )
                Text(
                    text = detail,
                    style = typography.bodyMdStrong,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (notes != null) {
                    Text(
                        text = notes,
                        style = typography.caption,
                        color = colors.slate,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (transaction.source == TransactionSource.RECURRING) {
                    Text(
                        text = "Recurrente",
                        style = typography.caption.copy(fontStyle = FontStyle.Italic),
                        color = colors.slate,
                    )
                }
            }
            Text(
                text = if (isTransfer) {
                    formatMoney(transaction.amount, transaction.currency)
                } else {
                    formatMoney(signedAmount, transaction.currency)
                },
                style = typography.bodyMdStrong,
                color = amountColor,
                maxLines = 1,
            )
        }
    }
}
