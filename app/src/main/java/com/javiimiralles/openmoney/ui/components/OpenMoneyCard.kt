package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

enum class CardVariant {
    Tonal,
    Outlined,
    Warning,
}

@Composable
fun OpenMoneyCard(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Tonal,
    contentPadding: PaddingValues = PaddingValues(Spacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val backgroundColor = when (variant) {
        CardVariant.Tonal -> colors.surfaceSubtle
        CardVariant.Outlined -> colors.canvas
        CardVariant.Warning -> colors.warningSubtle
    }
    val border = when (variant) {
        CardVariant.Outlined -> BorderStroke(Hairline.width, colors.border)
        CardVariant.Tonal, CardVariant.Warning -> null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.lg),
        color = backgroundColor,
        border = border,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}
