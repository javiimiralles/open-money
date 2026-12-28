package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun OpenMoneyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    singleLine: Boolean = true,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val textStyle = typography.bodyMd.copy(fontSize = 14.sp, lineHeight = 20.sp, color = colors.ink)
    val borderColor = if (error != null) colors.negative else colors.slate

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        if (label != null) {
            Text(
                text = label,
                style = typography.bodySmStrong,
                color = colors.ink,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = textStyle,
            cursorBrush = SolidColor(colors.ink),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                capitalization = capitalization,
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.white, RoundedCornerShape(Radii.xl))
                        .border(1.dp, borderColor, RoundedCornerShape(Radii.xl))
                        .padding(vertical = Spacing.sm, horizontal = Spacing.md),
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = colors.slate),
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (error != null) {
            Text(
                text = error,
                style = typography.caption,
                color = colors.negativeDarkest,
            )
        }
    }
}
