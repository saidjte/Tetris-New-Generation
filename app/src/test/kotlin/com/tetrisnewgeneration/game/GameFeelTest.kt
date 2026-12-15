package com.tetrisnewgeneration.game

import com.tetrisnewgeneration.game.engine.TSpinKind
import com.tetrisnewgeneration.game.ui.fx.GameFeel
import korlibs.math.interpolation.EasingCubic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v1.10.0: the game-feel tuning stays inside the designed ranges —
 * hit-stop is capped, the zoom punch peaks on impact and settles exactly
 * at rest, and the lock flash burns off monotonically. Also proves the
 * KorGE foundation (korlibs-math Easings) is wired into the JVM tests.
 */
class GameFeelTest {

    // ------------------------------------------------------ hit-stop

    @Test
    fun `hit stop follows the moment size and stays capped`() {
        assertEquals(90L, GameFeel.hitStopMs(true, 4, TSpinKind.NONE, false))
        assertEquals(70L, GameFeel.hitStopMs(false, 4, TSpinKind.NONE, false))
        assertEquals(60L, GameFeel.hitStopMs(false, 2, TSpinKind.FULL, false))
        assertEquals(0L, GameFeel.hitStopMs(false, 1, TSpinKind.NONE, false))
        assertEquals(0L, GameFeel.hitStopMs(false, 2, TSpinKind.MINI, false))
        // Back-to-back adds a bonus but the cap always wins.
        assertEquals(90L, GameFeel.hitStopMs(false, 4, TSpinKind.NONE, true))
        assertEquals(90L, GameFeel.hitStopMs(true, 4, TSpinKind.FULL, true))
        // B2B alone (tiny clear) freezes nothing.
        assertEquals(0L, GameFeel.hitStopMs(false, 1, TSpinKind.NONE, true))
    }

    // ------------------------------------------------- zoom punch

    @Test
    fun `zoom punch peaks on impact and settles exactly at rest`() {
        val amp = GameFeel.PUNCH_BIG_AMP
        assertEquals(1f + amp, GameFeel.punchScale(0f, GameFeel.PUNCH_BIG_MS, amp), 1e-6f)
        assertEquals(1f, GameFeel.punchScale(GameFeel.PUNCH_BIG_MS, GameFeel.PUNCH_BIG_MS, amp), 1e-6f)
        assertEquals(1f, GameFeel.punchScale(10_000f, GameFeel.PUNCH_BIG_MS, amp), 1e-6f)
        // Never moves without an amplitude or a duration.
        assertEquals(1f, GameFeel.punchScale(50f, 200f, 0f), 1e-6f)
        assertEquals(1f, GameFeel.punchScale(50f, 0f, amp), 1e-6f)
    }

    @Test
    fun `zoom punch never blows up mid recoil`() {
        var t = 0f
        while (t <= GameFeel.PUNCH_BIG_MS) {
            val s = GameFeel.punchScale(t, GameFeel.PUNCH_BIG_MS, GameFeel.PUNCH_BIG_AMP)
            assertTrue("scale $s at t=$t is off-range", s in 0.97f..1.06f)
            t += 5f
        }
    }

    // ------------------------------------------------- lock flash

    @Test
    fun `lock flash burns off monotonically`() {
        assertEquals(GameFeel.LOCK_FLASH_MAX_ALPHA, GameFeel.lockFlashAlpha(0f), 1e-6f)
        assertEquals(0f, GameFeel.lockFlashAlpha(1f), 1e-6f)
        var last = 2f
        var p = 0f
        while (p <= 1f) {
            val a = GameFeel.lockFlashAlpha(p)
            assertTrue("flash alpha rose at p=$p", a <= last)
            last = a
            p += 0.05f
        }
    }

    // --------------------------------------- korlibs (KorGE) wiring

    @Test
    fun `korlibs easings behave on the endpoints`() {
        val decay = EasingCubic(0.215f, 0.61f, 0.355f, 1f)
        assertEquals(0f, decay(0f), 1e-4f)
        assertEquals(1f, decay(1f), 1e-4f)
        val recoil = EasingCubic(0.34f, 1.56f, 0.64f, 1f)
        assertEquals(0f, recoil(0f), 1e-4f)
        assertEquals(1f, recoil(1f), 1e-4f)
        assertTrue(recoil(0.75f) > 1f) // the recoil overshoot
    }
}
