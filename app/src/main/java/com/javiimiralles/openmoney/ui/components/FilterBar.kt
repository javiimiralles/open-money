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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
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
import com.javiimiralles.openmoney.ui.theme.Hairline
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
    val buttonShape = RoundedCornerShape(Radii.md)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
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
                leadingIcon = Icons.Rounded.Search,
                clearable = true,
                capitalization = KeyboardCapitalization.None,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(buttonShape)
                    .background(if (filtersActive) colors.ink else colors.surfaceSubtle, buttonShape)
                    .then(
                        if (filtersActive) {
                            Modifier
                        } else {
                            Modifier.border(Hairline.width, colors.border, buttonShape)
                        },
                    )
                    .clickable(onClick = onTogglePanel)
                    .semantics { contentDescription = "Filtros" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = if (filtersActive) colors.onInk else colors.ink,
                    modifier = Modifier.size(20.dp),
                )
                if (activeCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.onInk),
                    )
                }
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
                            .background(colors.surfaceSubtle)
                            .padding(vertical = Spacing.xs + 2.dp, horizontal = Spacing.md),
                    ) {
                        Text(
                            text = label,
                            style = typography.captionMedium,
                            color = colors.ink,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(Radii.pill))
                        .border(Hairline.width, colors.border, RoundedCornerShape(Radii.pill))
                        .clickable(onClick = onClear)
                        .semantics { contentDescription = "Limpiar filtros" }
                        .padding(horizontal = Spacing.md),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Limpiar",
                        style = typography.captionStrong,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}
