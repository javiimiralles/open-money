package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterBar(
    search: String,
    onSearchChange: (String) -> Unit,
    activeCount: Int,
    activeLabels: List<String>,
    panelOpen: Boolean,
    onTogglePanel: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val filtersActive = panelOpen || activeCount > 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            OpenMoneyTextField(
                value = search,
                onValueChange = onSearchChange,
                placeholder = "Buscar en notas…",
                capitalization = KeyboardCapitalization.None,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (filtersActive) colors.ink else colors.paper)
                    .clickable(onClick = onTogglePanel)
                    .semantics { contentDescription = "Filtros" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = if (filtersActive) colors.white else colors.ink,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        if (activeCount > 0) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                activeLabels.forEach { label ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radii.pill))
                            .background(colors.infoBannerBg)
                            .padding(vertical = Spacing.xs, horizontal = Spacing.md),
                    ) {
                        Text(
                            text = label,
                            style = typography.bodySmStrong,
                            color = colors.graphite,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radii.pill))
                        .background(colors.paper)
                        .border(1.dp, colors.slate, RoundedCornerShape(Radii.pill))
                        .clickable(onClick = onClear)
                        .semantics { contentDescription = "Limpiar filtros" }
                        .padding(vertical = Spacing.xs, horizontal = Spacing.md),
                ) {
                    Text(
                        text = "Limpiar",
                        style = typography.bodySmStrong,
                        color = colors.graphite,
                    )
                }
            }
        }
    }
}
