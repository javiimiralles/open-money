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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.AccountListItem
import com.javiimiralles.openmoney.domain.MONEY_MASK
import com.javiimiralles.openmoney.domain.formatMoney
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing
import com.javiimiralles.openmoney.ui.theme.parseComposeColor
import com.javiimiralles.openmoney.ui.theme.pickReadableText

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
    val bgColor = account.color?.let(::parseComposeColor) ?: colors.white
    val readable = if (account.color != null) pickReadableText(account.color) else null
    val primaryText = readable?.primary ?: colors.ink
    val secondaryText = readable?.secondary ?: colors.slate
    val showEurEquivalent = account.currency != "EUR"
    val shape = RoundedCornerShape(Radii.xl)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 128.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = bgColor,
        shadowElevation = 2.dp,
        border = if (selected) BorderStroke(2.dp, colors.ink) else null,
    ) {
        Box {
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(Spacing.sm)
                        .clip(CircleShape)
                        .background(colors.ink)
                        .padding(Spacing.xxs),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Seleccionada",
                        tint = colors.white,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 128.dp)
                    .padding(Spacing.xl),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    ) {
                        Text(
                            text = account.name,
                            style = typography.bodyMdStrong,
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (account.isPrimary) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(primaryText)
                                    .padding(Spacing.xxs),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Cuenta principal",
                                    tint = bgColor,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        }
                    }
                    if (!account.identifier.isNullOrBlank()) {
                        Text(
                            text = account.identifier,
                            style = typography.caption,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                    Text(
                        text = if (hidden) MONEY_MASK else formatMoney(account.balance, account.currency),
                        style = typography.displayXs,
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (showEurEquivalent) {
                        val equiv = if (hidden) {
                            "≈ $MONEY_MASK"
                        } else {
                            "≈ ${formatMoney(account.eurEquivalent, "EUR")}" +
                                if (account.rateMissing) " · tasa no disponible" else ""
                        }
                        Text(
                            text = equiv,
                            style = typography.caption,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
