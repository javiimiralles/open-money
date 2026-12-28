package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

private data class QuickActionItem(
    val type: TransactionType,
    val icon: ImageVector,
    val shortLabel: String,
    val a11yLabel: String,
    val emphasized: Boolean = false,
)

private val QUICK_ACTIONS = listOf(
    QuickActionItem(TransactionType.EXPENSE, Icons.Rounded.Remove, "Gasto", "Nuevo gasto", emphasized = true),
    QuickActionItem(TransactionType.INCOME, Icons.Rounded.Add, "Ingreso", "Nuevo ingreso"),
    QuickActionItem(TransactionType.INVESTMENT, Icons.AutoMirrored.Rounded.TrendingUp, "Inversión", "Nueva inversión"),
    QuickActionItem(TransactionType.TRANSFER, Icons.Rounded.SwapHoriz, "Transf.", "Nueva transferencia"),
)

@Composable
fun QuickActions(
    onSelect: (TransactionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        QUICK_ACTIONS.forEach { action ->
            val containerColor = if (action.emphasized) colors.ink else colors.surfaceSubtle
            val contentColor = if (action.emphasized) colors.onInk else colors.ink
            val shape = RoundedCornerShape(Radii.md)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .clip(shape)
                    .background(containerColor)
                    .clickable { onSelect(action.type) }
                    .semantics { contentDescription = action.a11yLabel }
                    .padding(vertical = 10.dp, horizontal = Spacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs, Alignment.CenterVertically),
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = action.shortLabel,
                    style = typography.captionMedium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
