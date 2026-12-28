package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

enum class CardVariant {
    Content,
    Sage,
    Green,
}

@Composable
fun OpenMoneyCard(
    modifier: Modifier = Modifier,
    variant: CardVariant = CardVariant.Content,
    contentPadding: PaddingValues = PaddingValues(Spacing.xl),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OpenMoneyTheme.colors
    val backgroundColor = when (variant) {
        CardVariant.Content -> colors.white
        CardVariant.Sage -> colors.paper
        CardVariant.Green -> colors.infoBannerBg
    }
    val elevation = if (variant == CardVariant.Sage) 0.dp else 2.dp

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radii.xl),
        color = backgroundColor,
        shadowElevation = elevation,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}
