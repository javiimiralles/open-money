package com.javiimiralles.openmoney.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

data class SelectOption<T>(
    val label: String,
    val value: T,
    val iconKey: String? = null,
)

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
    var expanded by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.value == value }
    val shape = RoundedCornerShape(Radii.xl)
    val borderColor = if (error != null) colors.negative else colors.slate

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(text = label, style = typography.bodySmStrong, color = colors.ink)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.white, shape)
                .border(1.dp, borderColor, shape)
                .clickable { expanded = !expanded }
                .padding(vertical = Spacing.sm, horizontal = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            if (selected?.iconKey != null) {
                Icon(
                    imageVector = resolveCategoryIcon(selected.iconKey),
                    contentDescription = null,
                    tint = colors.ink,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = selected?.label ?: placeholder,
                style = typography.bodyMd.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = if (selected != null) colors.ink else colors.slate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.ink,
                modifier = Modifier.size(20.dp),
            )
        }
        if (error != null) {
            Text(text = error, style = typography.caption, color = colors.negativeDarkest)
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .border(1.dp, colors.slate, shape),
            ) {
                options.forEach { option ->
                    val isSelected = option.value == value
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) colors.infoBannerBg else colors.white)
                            .clickable {
                                onChange(option.value)
                                expanded = false
                            }
                            .padding(vertical = Spacing.sm, horizontal = Spacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        if (option.iconKey != null) {
                            Icon(
                                imageVector = resolveCategoryIcon(option.iconKey),
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = option.label,
                            style = (if (isSelected) typography.bodyMdStrong else typography.bodyMd)
                                .copy(fontSize = 14.sp, lineHeight = 20.sp),
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
