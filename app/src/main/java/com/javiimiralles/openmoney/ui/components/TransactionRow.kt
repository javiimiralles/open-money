package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionSource
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.data.model.TransactionWithDetails
import com.javiimiralles.openmoney.domain.formatDateEs
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun TransactionRow(
    transaction: TransactionWithDetails,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDate: Boolean = true,
    showDivider: Boolean = true,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val isTransfer = transaction.type == TransactionType.TRANSFER
    val isIncome = transaction.type == TransactionType.INCOME
    val isInvestment = transaction.type == TransactionType.INVESTMENT
    val signedAmount = if (isIncome) transaction.amount else -transaction.amount

    val title = if (isTransfer) {
        "${transaction.accountName} → ${transaction.destinationAccountName ?: "?"}"
    } else {
        transaction.categoryName ?: when (transaction.type) {
            TransactionType.INCOME -> "Ingreso"
            TransactionType.INVESTMENT -> "Inversión"
            else -> "Sin categoría"
        }
    }

    val notes = transaction.notes?.trim()?.takeIf { it.isNotEmpty() }
    val subtitle = buildString {
        if (isTransfer) {
            if (showDate) append(formatDateEs(transaction.date))
            if (transaction.destinationAmount != null && transaction.destinationAmount != transaction.amount) {
                if (isNotEmpty()) append(" · ")
                append(formatMoney(transaction.destinationAmount, transaction.destinationCurrency ?: transaction.currency))
            }
        } else {
            append(transaction.accountName)
            if (showDate) {
                append(" · ")
                append(formatDateEs(transaction.date))
            }
        }
        if (transaction.source == TransactionSource.RECURRING) {
            if (isNotEmpty()) append(" · ")
            append("Recurrente")
        }
    }

    val amountColor = when {
        isTransfer -> colors.textSecondary
        isIncome -> colors.positive
        isInvestment -> colors.investment
        else -> colors.ink
    }

    val formattedAmount = when {
        isTransfer -> formatMoney(transaction.amount, transaction.currency)
        isIncome -> "+${formatMoney(transaction.amount, transaction.currency)}"
        else -> formatMoney(signedAmount, transaction.currency)
    }

    val icon = if (isTransfer) {
        Icons.Rounded.SwapHoriz
    } else {
        resolveCategoryIcon(transaction.categoryIcon)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = Spacing.screen, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(Radii.sm))
                    .background(colors.surfaceSubtle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Text(
                    text = title,
                    style = typography.bodyMdMedium,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = typography.caption,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (notes != null) {
                    Text(
                        text = notes,
                        style = typography.caption,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = formattedAmount,
                style = typography.amountMd,
                color = amountColor,
                maxLines = 1,
                textAlign = TextAlign.End,
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = Spacing.screen + 38.dp + Spacing.md, end = Spacing.screen),
                thickness = Hairline.width,
                color = colors.borderSubtle,
            )
        }
    }
}
