package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

data class SelectOption<T>(
    val label: String,
    val value: T,
    val iconKey: String? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectField(
    label: String,
    value: T?,
    options: List<SelectOption<T>>,
    onChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Selecciona…",
    error: String? = null,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    var sheetOpen by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.value == value }
    val shape = RoundedCornerShape(Radii.md)
    val borderColor = if (error != null) colors.negative else colors.border

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(text = label, style = typography.bodySmMedium, color = colors.textSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(colors.surfaceSubtle, shape)
                .border(Hairline.width, borderColor, shape)
                .clickable { sheetOpen = true }
                .padding(vertical = Spacing.sm, horizontal = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            if (selected?.iconKey != null) {
                Icon(
                    imageVector = resolveCategoryIcon(selected.iconKey),
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = selected?.label ?: placeholder,
                style = typography.bodyMd,
                color = if (selected != null) colors.ink else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp),
            )
        }
        if (error != null) {
            Text(text = error, style = typography.caption, color = colors.negative)
        }
    }

    if (sheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { sheetOpen = false },
            sheetState = sheetState,
            containerColor = colors.canvas,
            contentColor = colors.ink,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                Text(
                    text = label,
                    style = typography.topBarTitle,
                    color = colors.ink,
                    modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.sm),
                )
                HorizontalDivider(thickness = Hairline.width, color = colors.border)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                ) {
                    itemsIndexed(options) { index, option ->
                        val isSelected = option.value == value
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .background(if (isSelected) colors.surfaceSubtle else colors.canvas)
                                .clickable {
                                    onChange(option.value)
                                    sheetOpen = false
                                }
                                .padding(horizontal = Spacing.screen, vertical = Spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            if (option.iconKey != null) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(Radii.sm))
                                        .background(if (isSelected) colors.canvas else colors.surfaceSubtle),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = resolveCategoryIcon(option.iconKey),
                                        contentDescription = null,
                                        tint = colors.ink,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Text(
                                text = option.label,
                                style = if (isSelected) typography.bodyMdStrong else typography.bodyMd,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Seleccionado",
                                    tint = colors.ink,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (index < options.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = Spacing.screen),
                                thickness = Hairline.width,
                                color = colors.borderSubtle,
                            )
                        }
                    }
                }
            }
        }
    }
}
