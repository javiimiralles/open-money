package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

enum class ButtonVariant {
    Primary,
    Secondary,
    Tertiary,
}

@Composable
fun OpenMoneyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    loading: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val isEnabled = enabled && !loading

    val (containerColor, contentColor, borderColor) = when (variant) {
        ButtonVariant.Primary -> Triple(colors.ink, colors.white, null)
        ButtonVariant.Secondary -> Triple(colors.paper, colors.ink, colors.silver)
        ButtonVariant.Tertiary -> Triple(colors.white, colors.ink, colors.silver)
    }

    MaterialButton(
        onClick = onClick,
        enabled = isEnabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        shape = RoundedCornerShape(Radii.xl),
        border = borderColor?.let { BorderStroke(1.dp, it) },
        contentPadding = PaddingValues(vertical = Spacing.md, horizontal = Spacing.lg),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.5f),
        ),
    ) {
        Text(
            text = if (loading) "…" else label,
            style = typography.buttonMd,
            color = if (isEnabled) contentColor else Color(contentColor.red, contentColor.green, contentColor.blue, 0.7f),
        )
    }
}
