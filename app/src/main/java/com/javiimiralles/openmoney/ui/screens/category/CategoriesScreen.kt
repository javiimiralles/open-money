package com.javiimiralles.openmoney.ui.screens.category

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiimiralles.openmoney.ui.components.CardVariant
import com.javiimiralles.openmoney.ui.components.OpenMoneyButton
import com.javiimiralles.openmoney.ui.components.OpenMoneyCard
import com.javiimiralles.openmoney.ui.icons.resolveCategoryIcon
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme
import com.javiimiralles.openmoney.ui.theme.Radii
import com.javiimiralles.openmoney.ui.theme.Spacing

@Composable
fun CategoriesScreen(
    uiState: CategoriesUiState,
    onAddCategory: () -> Unit,
    onCategoryClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpenMoneyTheme.colors
    val typography = OpenMoneyTheme.typography
    val isEmpty = uiState.sections.all { it.items.isEmpty() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        item(key = "header") {
            OpenMoneyButton(label = "Nueva categoría", onClick = onAddCategory)
        }

        if (!uiState.loading && isEmpty) {
            item(key = "empty") {
                OpenMoneyCard(variant = CardVariant.Sage) {
                    Text(
                        text = "Todavía no tienes categorías.",
                        style = typography.bodyMd,
                        color = colors.graphite,
                    )
                }
            }
        } else {
            uiState.sections.forEach { section ->
                item(key = "section-${section.title}") {
                    Text(
                        text = "${section.title} · ${section.items.size}",
                        style = typography.bodySmStrong,
                        color = colors.graphite,
                    )
                }
                items(section.items, key = { it.id }) { category ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radii.xl))
                            .clickable { onCategoryClick(category.id) },
                        shape = RoundedCornerShape(Radii.xl),
                        color = colors.white,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.xl),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.paper),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = resolveCategoryIcon(category.icon),
                                    contentDescription = null,
                                    tint = colors.ink,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Text(
                                text = category.name,
                                style = typography.bodyMdStrong,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
