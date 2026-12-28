package com.javiimiralles.openmoney.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Sell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class CategoryIconsTest {
    @Test
    fun all65CategoryIconsResolve() {
        assertEquals(65, CATEGORY_ICONS.size)
        assertEquals(CATEGORY_ICONS.toSet(), CATEGORY_ICON_VECTORS.keys)
        CATEGORY_ICONS.forEach { key ->
            assertNotNull("Missing icon for $key", CATEGORY_ICON_VECTORS[key])
        }
    }

    @Test
    fun unknownOrNullFallsBackToSell() {
        assertEquals(Icons.Rounded.Sell, resolveCategoryIcon(null))
        assertEquals(Icons.Rounded.Sell, resolveCategoryIcon("non-existent-icon"))
    }
}
