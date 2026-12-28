package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.data.model.TransactionType
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Spacing

private data class QuickActionItem(
    val type: TransactionType,
    val icon: ImageVector,
    val label: String,
)

private val QUICK_ACTIONS = listOf(
    QuickActionItem(TransactionType.INCOME, Icons.Rounded.NorthEast, "Nuevo ingreso"),
    QuickActionItem(TransactionType.EXPENSE, Icons.Rounded.SouthWest, "Nuevo gasto"),
    QuickActionItem(TransactionType.INVESTMENT, Icons.AutoMirrored.Rounded.TrendingUp, "Nueva inversión"),
    QuickActionItem(TransactionType.TRANSFER, Icons.Rounded.SwapHoriz, "Nueva transferencia"),
)

@Composable
fun QuickActions(
    onSelect: (TransactionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = Spacing.sm),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        QUICK_ACTIONS.forEach { action ->
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.paper)
                    .clickable { onSelect(action.type) }
                    .semantics { contentDescription = action.label },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}
