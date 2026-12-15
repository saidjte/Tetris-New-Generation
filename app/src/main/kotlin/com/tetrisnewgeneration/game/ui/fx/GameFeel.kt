package com.tetrisnewgeneration.game.ui.fx

import com.tetrisnewgeneration.game.engine.TSpinKind
import korlibs.math.interpolation.Easing
import korlibs.math.interpolation.EasingCubic

/**
 * v1.10.0: game-feel tuning built on the KorGE engine's easing foundation
 * (korlibs-math, the same interpolation system KorGE scenes use for their
 * tweens). The curves are standard cubic-bezier easings expressed with
 * korlibs' [EasingCubic] — `EASE_OUT`-shaped decay and `EASE_OUT_BACK`-shaped
 * recoil — public on every korlibs target (the `Easings` enum is internal
 * on Android, so the explicit curves are the portable spelling). Three
 * modern game-design techniques live here:
 *
 *  - **Hit-stop** — a tiny freeze of the falling clock on the biggest
 *    moments (Tetris, T-spin, perfect clear), the action-game trick that
 *    makes impacts land without touching any motion curve.
 *  - **Zoom punch** — the board instantly peaks, then settles back with a
 *    korlibs-eased recoil under-swing.
 *  - **Lock flash** — the just-locked cells light up and fade on an
 *    eased decay.
 *
 * Pure math, no Android dependency: the ViewModel gates the engine clock
 * with [hitStopMs], the canvas and UI layers consume the curves, and every
 * value is unit-testable on the JVM.
 */
object GameFeel {

    // KorGE easing curves (cubic-bezier control points):
    // fast decay to rest — the "burn off" shape.
    private val EASE_OUT_DECAY: Easing = EasingCubic(0.215f, 0.61f, 0.355f, 1f)
    // overshoot then settle — the "recoil" shape (easeOutBack).
    private val EASE_OUT_RECOIL: Easing = EasingCubic(0.34f, 1.56f, 0.64f, 1f)

    // -------------------------------------- hit-stop (impact freeze)

    /** Freeze budget cap, so no combination ever stalls the round. */
    const val HIT_STOP_MAX_MS = 90L

    /** Perfect clear is the biggest moment in the game. */
    const val HIT_STOP_PERFECT_MS = 90L

    /** A four-line Tetris. */
    const val HIT_STOP_TETRIS_MS = 70L

    /** A full T-spin. */
    const val HIT_STOP_TSPIN_MS = 60L

    /** Extra budget when the moment continues a back-to-back chain. */
    const val HIT_STOP_B2B_MS = 40L

    /**
     * How long the falling clock freezes for one line clear. The biggest
     * moment wins; a back-to-back chain adds a small bonus on top, always
     * capped at [HIT_STOP_MAX_MS]. Small single/double clears stay instant.
     */
    fun hitStopMs(
        perfectClear: Boolean,
        lines: Int,
        tspinKind: TSpinKind,
        backToBack: Boolean
    ): Long {
        val base = when {
            perfectClear -> HIT_STOP_PERFECT_MS
            lines >= 4 -> HIT_STOP_TETRIS_MS
            tspinKind == TSpinKind.FULL -> HIT_STOP_TSPIN_MS
            else -> 0L
        }
        val bonus = if (backToBack && base > 0L) HIT_STOP_B2B_MS else 0L
        return (base + bonus).coerceAtMost(HIT_STOP_MAX_MS)
    }

    // -------------------------------------- board zoom punch

    /** Scale overshoot of a hard-drop punch. */
    const val PUNCH_DROP_AMP = 0.02f

    /** Scale overshoot of a Tetris-or-bigger punch. */
    const val PUNCH_BIG_AMP = 0.05f

    /** Settle time of a hard-drop punch. */
    const val PUNCH_DROP_MS = 150f

    /** Settle time of a Tetris-or-bigger punch. */
    const val PUNCH_BIG_MS = 240f

    /**
     * Board scale during an impact punch: instantly peaks at `1 + amplitude`
     * at birth, then settles back to exactly 1 with a korlibs-eased recoil —
     * the under-swing below rest is the "thud" the player reads as weight.
     * Never moves the board before the punch starts or after it ends.
     */
    fun punchScale(elapsedMs: Float, durationMs: Float, amplitude: Float): Float {
        if (amplitude <= 0f || durationMs <= 0f) return 1f
        if (elapsedMs <= 0f) return 1f + amplitude
        if (elapsedMs >= durationMs) return 1f
        val t = (elapsedMs / durationMs).coerceIn(0f, 1f)
        return 1f + amplitude * (1f - EASE_OUT_RECOIL(t))
    }

    // -------------------------------------- lock flash

    /** How long the locked cells stay lit. */
    const val LOCK_FLASH_MS = 130f

    /** Brightness of the flash at birth. */
    const val LOCK_FLASH_MAX_ALPHA = 0.8f

    /**
     * Alpha of the locked-cell flash at the given progress: bright at birth,
     * decaying on a korlibs-eased curve so the light "burns off" quickly and
     * never lingers.
     */
    fun lockFlashAlpha(progress: Float): Float =
        LOCK_FLASH_MAX_ALPHA * (1f - EASE_OUT_DECAY(progress.coerceIn(0f, 1f)))
}
