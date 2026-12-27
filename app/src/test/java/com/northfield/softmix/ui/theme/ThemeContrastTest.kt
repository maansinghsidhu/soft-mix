package com.northfield.softmix.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {

    @Test
    fun `light color scheme meets wcag aa 4_5 contrast across all text pairs`() {
        verifySchemeContrast("Light", SoftMixLightColorScheme)
    }

    @Test
    fun `dark color scheme meets wcag aa 4_5 contrast across all text pairs`() {
        verifySchemeContrast("Dark", SoftMixDarkColorScheme)
    }

    private fun verifySchemeContrast(label: String, scheme: ColorScheme) {
        val pairs = listOf(
            "primary" to (scheme.primary to scheme.onPrimary),
            "primaryContainer" to (scheme.primaryContainer to scheme.onPrimaryContainer),
            "secondary" to (scheme.secondary to scheme.onSecondary),
            "secondaryContainer" to (scheme.secondaryContainer to scheme.onSecondaryContainer),
            "background" to (scheme.background to scheme.onBackground),
            "surface" to (scheme.surface to scheme.onSurface),
            "surfaceVariant" to (scheme.surfaceVariant to scheme.onSurfaceVariant),
            "error" to (scheme.error to scheme.onError),
        )
        for ((name, pair) in pairs) {
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue(
                "$label $name contrast ratio $ratio is below 4.5:1",
                ratio >= 4.5,
            )
        }
    }

    private fun contrastRatio(a: Color, b: Color): Double {
        val lumA = relativeLuminance(a)
        val lumB = relativeLuminance(b)
        val lighter = max(lumA, lumB)
        val darker = min(lumA, lumB)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(c: Color): Double {
        fun linear(v: Float): Double {
            val d = v.toDouble()
            return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(c.red) + 0.7152 * linear(c.green) + 0.0722 * linear(c.blue)
    }
}
