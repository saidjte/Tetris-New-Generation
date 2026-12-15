package com.tetrisnewgeneration.game

import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.dp
import com.tetrisnewgeneration.game.themes.ThemeDefs
import com.tetrisnewgeneration.game.ui.fx.GlassTokens
import com.tetrisnewgeneration.game.ui.fx.glassStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v1.9.0: every theme derives a complete frosted-glass style, and the glass
 * tokens stay inside the ranges the interface was tuned for.
 */
class GlassStyleTest {

    @Test
    fun `glass style is complete for every theme`() {
        assertTrue("theme catalog is not empty", ThemeDefs.all.isNotEmpty())
        for (theme in ThemeDefs.all) {
            val style = glassStyle(theme)
            assertTrue(
                "backgroundColor must be specified for theme ${theme.id}",
                style.backgroundColor.isSpecified
            )
            assertEquals(
                "one surface tint for theme ${theme.id}",
                1,
                style.tints.size
            )
            assertTrue(
                "tint must be translucent for theme ${theme.id}",
                // Color packs channels to 8-bit sRGB — compare with tolerance.
                kotlin.math.abs(style.tints[0].color.alpha - GlassTokens.TINT_ALPHA) < 0.01f
            )
            assertEquals(
                "blur radius matches the tokens for theme ${theme.id}",
                GlassTokens.BLUR_RADIUS,
                style.blurRadius
            )
            assertTrue(
                "noise factor in range for theme ${theme.id}",
                style.noiseFactor in 0f..1f
            )
            assertTrue(
                "fallback scrim must be more opaque than the tint for theme ${theme.id}",
                style.fallbackTint.color.alpha > style.tints[0].color.alpha
            )
        }
    }

    @Test
    fun `glass tokens keep the tuned ranges`() {
        assertEquals(20.dp, GlassTokens.BLUR_RADIUS)
        assertTrue(GlassTokens.TINT_ALPHA in 0.4f..0.7f)
        assertTrue(GlassTokens.FALLBACK_ALPHA in 0.75f..0.95f)
        assertTrue(GlassTokens.NOISE in 0f..0.2f)
    }
}
