package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.domain.MONEY_MASK
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor

@Composable
fun AccountListRow(
    account: AccountListItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    showDivider: Boolean = true,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val dotColor = account.color?.let(::parseComposeColor) ?: colors.ink
    val showEurEquivalent = account.currency != "EUR"
    val subtitle = buildString {
        if (!account.identifier.isNullOrBlank()) {
            append(account.identifier)
        } else if (showEurEquivalent) {
            append(if (hidden) MONEY_MASK else formatMoney(account.balance, account.currency))
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = Spacing.lg, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    Text(
                        text = account.name,
                        style = typography.bodyMdMedium,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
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
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = typography.caption,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                Text(
                    text = if (hidden) {
                        MONEY_MASK
                    } else if (showEurEquivalent) {
                        formatMoney(account.eurEquivalent, "EUR")
                    } else {
                        formatMoney(account.balance, account.currency)
                    },
                    style = typography.amountMd,
                    color = colors.ink,
                    maxLines = 1,
                    textAlign = TextAlign.End,
                )
                if (showEurEquivalent && !account.identifier.isNullOrBlank()) {
                    Text(
                        text = if (hidden) MONEY_MASK else formatMoney(account.balance, account.currency),
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = if (account.rateMissing) colors.warning else colors.textMuted,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                    )
                } else if (showEurEquivalent && account.rateMissing) {
                    Text(
                        text = "Tasa 1:1",
                        style = typography.caption,
                        color = colors.warning,
                        maxLines = 1,
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = Spacing.lg),
                thickness = Hairline.width,
                color = colors.border,
            )
        }
    }
}

@Composable
fun AccountCard(
    account: AccountListItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    selected: Boolean = false,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val dotColor = account.color?.let(::parseComposeColor) ?: colors.ink
    val shape = RoundedCornerShape(Radii.md)
    val showEurEquivalent = account.currency != "EUR"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 96.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) colors.canvas else colors.surfaceSubtle,
        border = BorderStroke(
            width = if (selected) 1.5.dp else Hairline.width,
            color = if (selected) colors.ink else colors.border,
        ),
    ) {
        Box {
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(Spacing.sm)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(colors.ink),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Seleccionada",
                        tint = colors.onInk,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 96.dp)
                    .padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.padding(end = if (selected) Spacing.xl else 0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                    Text(
                        text = account.name,
                        style = typography.bodySmStrong,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Text(
                        text = if (hidden) MONEY_MASK else formatMoney(account.balance, account.currency),
                        style = typography.amountMd,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val secondaryLine = when {
                        showEurEquivalent -> if (hidden) "≈ $MONEY_MASK" else "≈ ${formatMoney(account.eurEquivalent, "EUR")}"
                        !account.identifier.isNullOrBlank() -> account.identifier
                        else -> " "
                    }
                    Text(
                        text = secondaryLine,
                        style = typography.caption.copy(fontFeatureSettings = "tnum"),
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
