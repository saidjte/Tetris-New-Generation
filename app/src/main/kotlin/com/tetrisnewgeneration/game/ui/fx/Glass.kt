package com.tetrisnewgeneration.game.ui.fx

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tetrisnewgeneration.game.themes.ThemeDef
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/**
 * v1.9.0: glassmorphism for the whole interface, built on the Haze library
 * (dev.chrisbanes.haze:haze). A screen owns one HazeState, marks the moving
 * backdrop (photo layer / falling-block silhouettes) as the blur source with
 * [Modifier.glassSource], and every surface placed above it — cards, HUD
 * chips, control pad, dialogs — draws that backdrop blurred behind a
 * theme-tinted frosted layer with [Modifier.glass].
 *
 * On Android 12+ the blur is real; on older platforms Haze automatically
 * replaces it with the style's [GlassTokens.FALLBACK_ALPHA] scrim, so every
 * theme still reads correctly instead of blurring at any cost.
 */
object GlassTokens {

    /** Blur radius used by every glass surface (Haze default). */
    val BLUR_RADIUS: Dp = 20.dp

    /** Alpha of the theme-surface tint drawn over the blurred backdrop. */
    const val TINT_ALPHA: Float = 0.55f

    /** Alpha of the theme-surface scrim used when the platform cannot blur. */
    const val FALLBACK_ALPHA: Float = 0.86f

    /** Amount of film grain mixed into the glass (keeps gradients lively). */
    const val NOISE: Float = 0.12f
}

/** Per-screen Haze state owner. */
@Composable
fun rememberGlassState(): HazeState = rememberHazeState()

/** Mark a composable as content that glass surfaces above it will blur. */
fun Modifier.glassSource(state: HazeState): Modifier = hazeSource(state)

/** Theme-derived frosted-glass style shared by every glass surface. */
fun glassStyle(theme: ThemeDef): HazeStyle = HazeStyle(
    backgroundColor = theme.backgroundBottom,
    tints = listOf(HazeTint(theme.surface.copy(alpha = GlassTokens.TINT_ALPHA))),
    blurRadius = GlassTokens.BLUR_RADIUS,
    noiseFactor = GlassTokens.NOISE,
    fallbackTint = HazeTint(theme.surface.copy(alpha = GlassTokens.FALLBACK_ALPHA)),
)

/**
 * Draw the frosted-glass surface of [state] behind this node's content.
 * With a null state this is a plain no-op, so callers that have no glass
 * context keep whatever background they already apply.
 */
fun Modifier.glass(state: HazeState?, theme: ThemeDef): Modifier =
    if (state == null) this else this.hazeEffect(state, glassStyle(theme))
