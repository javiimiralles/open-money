package com.javiimiralles.openmoney.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme

@Composable
fun MaikelAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    val colors = OpenMoneyTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.ink),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Face,
            contentDescription = "Maikel",
            tint = colors.white,
            modifier = Modifier.size(size * 0.62f),
        )
    }
}
