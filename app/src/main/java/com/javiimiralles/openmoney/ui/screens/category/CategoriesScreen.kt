package com.javiimiralles.openmoney.ui.screens.category

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.Hairline
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun CategoriesScreen(
    uiState: CategoriesUiState,
    onCategoryClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val isEmpty = uiState.sections.all { it.items.isEmpty() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(
            start = Spacing.screen,
            end = Spacing.screen,
            top = Spacing.lg,
            bottom = Spacing.xxl,
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.xl),
    ) {
            if (!uiState.loading && isEmpty) {
                item(key = "empty") {
                    OpenMoneyCard(variant = CardVariant.Tonal) {
                        Text(
                            text = "Todavía no tienes categorías. Pulsa + para crear la primera.",
                            style = typography.bodySm,
                            color = colors.textSecondary,
                        )
                    }
                }
            } else {
                uiState.sections.forEach { section ->
                    if (section.items.isNotEmpty()) {
                        item(key = "section-${section.title}") {
                            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Text(
                                    text = "${section.title.uppercase()} · ${section.items.size}",
                                    style = typography.captionStrong.copy(letterSpacing = 0.8.sp),
                                    color = colors.textMuted,
                                    modifier = Modifier.padding(horizontal = Spacing.xs),
                                )
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(Radii.lg),
                                    color = colors.surfaceSubtle,
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        section.items.forEachIndexed { index, category ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 56.dp)
                                                    .clickable { onCategoryClick(category.id) }
                                                    .padding(horizontal = Spacing.lg, vertical = Spacing.sm + 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(Radii.sm))
                                                        .background(colors.canvas),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = resolveCategoryIcon(category.icon),
                                                        contentDescription = null,
                                                        tint = colors.ink,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                                Text(
                                                    text = category.name,
                                                    style = typography.bodyMdMedium,
                                                    color = colors.ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = colors.textMuted,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                            if (index < section.items.lastIndex) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = Spacing.lg),
                                                    thickness = Hairline.width,
                                                    color = colors.border,
                                                )
                                            }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
