package com.javiimiralles.openmoney.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ColorUtilsTest {
    @Test
    fun parseHexColor_handlesShortAndLongHex() {
        assertEquals(RgbColor(255, 255, 255), parseHexColor("#fff"))
        assertEquals(RgbColor(16, 16, 16), parseHexColor("#101010"))
        assertNull(parseHexColor("invalid"))
        assertNull(parseHexColor("#12345"))
    }

    @Test
    fun pickReadableText_picksBestContrast() {
        assertEquals("#101010", pickReadableText("#ffffff").primaryHex)
        assertEquals("#101010", pickReadableText("#ffd11a").primaryHex)
        assertEquals("#ffffff", pickReadableText("#101010").primaryHex)
        assertEquals("#101010", pickReadableText("invalid").primaryHex)
    }
}
