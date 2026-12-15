package com.tetrisnewgeneration.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.collectAsState
import com.tetrisnewgeneration.game.R
import kotlinx.coroutines.delay
import com.tetrisnewgeneration.game.audio.SfxEngine
import com.tetrisnewgeneration.game.engine.GameAction
import com.tetrisnewgeneration.game.engine.GameSave
import com.tetrisnewgeneration.game.modes.AdventureLevels
import com.tetrisnewgeneration.game.modes.Challenges
import com.tetrisnewgeneration.game.modes.ModeConfig
import com.tetrisnewgeneration.game.modes.Modes
import com.tetrisnewgeneration.game.modes.Puzzles
import com.tetrisnewgeneration.game.themes.EffectPackDef
import com.tetrisnewgeneration.game.themes.PackDefs
import com.tetrisnewgeneration.game.themes.ParticleStyle
import com.tetrisnewgeneration.game.themes.ThemeDef
import com.tetrisnewgeneration.game.ui.components.BoardCanvas
import com.tetrisnewgeneration.game.ui.components.DropTrailFx
import com.tetrisnewgeneration.game.ui.components.LockFlashFx
import com.tetrisnewgeneration.game.ui.components.MiniPiece
import com.tetrisnewgeneration.game.ui.components.Particle
import com.tetrisnewgeneration.game.ui.components.RowFlash
import com.tetrisnewgeneration.game.ui.components.ScorePopup
import com.tetrisnewgeneration.game.ui.components.ShockwaveFx
import com.tetrisnewgeneration.game.ui.components.localizedText
import com.tetrisnewgeneration.game.ui.fx.CountdownSteps
import com.tetrisnewgeneration.game.ui.fx.FxMath
import com.tetrisnewgeneration.game.ui.fx.GameFeel
import com.tetrisnewgeneration.game.ui.fx.glass
import com.tetrisnewgeneration.game.ui.fx.glassSource
import com.tetrisnewgeneration.game.ui.fx.rememberGlassState
import com.tetrisnewgeneration.game.ui.vm.GameViewModel
import androidx.compose.runtime.withFrameNanos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.min
import kotlin.random.Random

/**
 * The playfield screen: HUD, board canvas, touch controls, pause and
 * round-summary dialogs.
 */
@Composable
fun GameScreen(
    modeKey: String,
    resumeSaveJson: String?,
    theme: ThemeDef,
    reducedMotion: Boolean,
    hapticsEnabled: Boolean,
    gestureControls: Boolean,
    effectPackId: String,
    blockPackId: String,
    fxIntensity: Float,
    imageBackgrounds: Boolean,
    onHome: () -> Unit
) {
    val context = LocalContext.current
    val vm: GameViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val ui by vm.ui.collectAsState()
    val haptics = LocalHapticFeedback.current

    // v1.9.0: two Haze glass states. chromeGlass blurs the near-static
    // backdrop behind HUD chips and the control pad; overlayGlass blurs the
    // whole (frozen while shown) game behind the pause / summary overlays.
    val chromeGlass = rememberGlassState()
    val overlayGlass = rememberGlassState()

    val config = remember(modeKey) { resolveConfig(modeKey) }

    // Particles + flash state
    val particles = remember { mutableStateListOf<Particle>() }
    var flashAlpha by remember { mutableStateOf(0f) }
    var flashColor by remember { mutableStateOf(Color.White) }
    var bannerText by remember { mutableStateOf<String?>(null) }
    var bannerVisible by remember { mutableStateOf(false) }
    var bannerColor by remember { mutableStateOf(theme.accent) }

    // v1.3.0 presentation FX state
    val fxPack = remember(effectPackId) { PackDefs.effectPack(effectPackId) }
    // v1.4.0: T99 sprite skin + real UI frames from the provided asset pack.
    val t99 = remember(blockPackId) { blockPackId == "blocks_t99" }
    val sprites = if (t99) com.tetrisnewgeneration.game.ui.components.rememberT99Sprites() else null
    // v1.5.0 (V2): real rotation frames for the active piece.
    val rotSprites = if (t99) com.tetrisnewgeneration.game.ui.components.rememberT99RotationSprites() else null
    val rowFlashes = remember { mutableStateListOf<RowFlash>() }
    val scorePopups = remember { mutableStateListOf<ScorePopup>() }
    val shockwaves = remember { mutableStateListOf<ShockwaveFx>() }
    val dropTrails = remember { mutableStateListOf<DropTrailFx>() }
    var shakeX by remember { mutableStateOf(0f) }
    var shakeY by remember { mutableStateOf(0f) }
    var shakeElapsed by remember { mutableStateOf(Float.MAX_VALUE) }
    var shakeAmp by remember { mutableStateOf(0f) }
    var shakeDur by remember { mutableStateOf(0f) }
    // v1.10.0: board zoom punch — hard drops and Tetris+ impacts peak
    // instantly, then settle on a korlibs EASE_OUT_BACK recoil.
    var punchScale by remember { mutableStateOf(1f) }
    var punchElapsed by remember { mutableStateOf(Float.MAX_VALUE) }
    var punchAmp by remember { mutableStateOf(0f) }
    var punchDur by remember { mutableStateOf(0f) }
    // v1.10.0: landing light over the just-locked cells.
    val lockFlashes = remember { mutableStateListOf<LockFlashFx>() }
    var countdownLabel by remember { mutableStateOf<String?>(null) }

    fun haptic() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun hapticLight() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    // Start or resume the round once. Fresh rounds play the 3-2-1-GO
    // countdown (v1.3.0, A3) — resumed sessions start immediately.
    LaunchedEffect(modeKey) {
        vm.prepare()
        val save = resumeSaveJson?.let {
            try {
                val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
                json.decodeFromString(GameSave.serializer(), it)
            } catch (_: Exception) { null }
        }
        vm.start(config, save, autoStart = save != null)
        if (save == null) {
            for (step in CountdownSteps.build()) {
                val go = step.label == CountdownSteps.GO_LABEL
                countdownLabel = step.label
                vm.countdownTick(go)
                if (go) {
                    haptic()
                    vm.beginRound() // the round opens with the GO flash
                } else {
                    hapticLight()
                }
                delay(step.durationMs)
            }
            countdownLabel = null
        }
    }

    // Celebration toasts trigger banner text + flash + particles + haptics.
    // v2: every kind is color-coded, haptic-confirmed and stays long enough
    // to be read mid-game; big moments last longer than small ones.
    LaunchedEffect(ui.toastSeq) {
        if (ui.toastSeq == 0) return@LaunchedEffect
        val kind = ui.toastKind ?: return@LaunchedEffect
        bannerText = when (kind) {
            GameViewModel.ToastKind.TETRIS -> context.getString(R.string.hud_tetris)
            GameViewModel.ToastKind.TSPIN -> context.getString(R.string.hud_tspin)
            GameViewModel.ToastKind.TSPIN_MINI -> context.getString(R.string.hud_tspin_mini)
            GameViewModel.ToastKind.B2B -> context.getString(R.string.hud_back_to_back)
            GameViewModel.ToastKind.PERFECT -> context.getString(R.string.hud_perfect)
            GameViewModel.ToastKind.LEVEL_UP -> context.getString(R.string.hud_level_up, ui.level)
            GameViewModel.ToastKind.RECORD -> context.getString(R.string.hud_new_record)
            GameViewModel.ToastKind.COMBO -> context.getString(R.string.hud_combo, ui.combo)
        }
        bannerColor = when (kind) {
            GameViewModel.ToastKind.TETRIS -> Color(0xFF22D3EE)
            GameViewModel.ToastKind.TSPIN -> Color(0xFFA855F7)
            GameViewModel.ToastKind.TSPIN_MINI -> Color(0xFFC084FC)
            GameViewModel.ToastKind.B2B -> Color(0xFFF97316)
            GameViewModel.ToastKind.PERFECT -> Color(0xFFFACC15)
            GameViewModel.ToastKind.LEVEL_UP -> Color(0xFF4ADE80)
            GameViewModel.ToastKind.RECORD -> Color(0xFFFCD34D)
            GameViewModel.ToastKind.COMBO -> Color(0xFF38BDF8)
        }
        when (kind) {
            GameViewModel.ToastKind.TETRIS -> {
                haptic(); flashColor = Color(0xFF22D3EE); flashAlpha = 0.45f * fxIntensity
                spawnBurst(particles, (fxPack.density * fxIntensity * 1.2f).toInt(), Color(0xFF22D3EE), 10f, fxPack.particle)
                shockwaves.add(ShockwaveFx())
            }
            GameViewModel.ToastKind.TSPIN -> {
                haptic(); flashColor = Color(0xFFA855F7); flashAlpha = 0.38f * fxIntensity
                spawnBurst(particles, (fxPack.density * fxIntensity * 0.9f).toInt(), Color(0xFFA855F7), 10f, fxPack.particle)
            }
            GameViewModel.ToastKind.TSPIN_MINI -> {
                hapticLight(); flashColor = Color(0xFFC084FC); flashAlpha = 0.28f * fxIntensity
            }
            GameViewModel.ToastKind.B2B -> {
                haptic(); flashColor = Color(0xFFF97316); flashAlpha = 0.32f * fxIntensity
            }
            GameViewModel.ToastKind.PERFECT -> {
                haptic(); flashColor = Color(0xFFFACC15); flashAlpha = 0.5f * fxIntensity
                spawnBurst(particles, (fxPack.density * fxIntensity * 1.4f).toInt(), Color(0xFFFACC15), 10f, fxPack.particle)
                shockwaves.add(ShockwaveFx())
            }
            GameViewModel.ToastKind.LEVEL_UP -> {
                hapticLight(); flashColor = Color(0xFF4ADE80); flashAlpha = 0.3f * fxIntensity
            }
            GameViewModel.ToastKind.COMBO -> {
                hapticLight()
                spawnBurst(particles, (fxPack.density * fxIntensity * 0.5f).toInt().coerceAtLeast(8), Color(0xFF38BDF8), 10f, fxPack.particle)
            }
            GameViewModel.ToastKind.RECORD -> {
                haptic(); flashColor = Color(0xFFFCD34D); flashAlpha = 0.5f * fxIntensity
                spawnBurst(particles, (fxPack.density * fxIntensity * 1.6f).toInt(), Color(0xFFFCD34D), 10f, fxPack.particle)
            }
        }
        bannerVisible = true
        // Big moments stay on screen longer so they are never missed.
        delay(
            when (kind) {
                GameViewModel.ToastKind.TETRIS,
                GameViewModel.ToastKind.PERFECT,
                GameViewModel.ToastKind.RECORD -> 1800L
                GameViewModel.ToastKind.TSPIN,
                GameViewModel.ToastKind.B2B,
                GameViewModel.ToastKind.LEVEL_UP -> 1500L
                else -> 1300L
            }
        )
        bannerVisible = false
    }

    // Particle physics loop + v1.3.0 FX timers (beams, popups, rings, shake).
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { now ->
                val dt = 1f / 60f
                val dtMs = dt * 1000f
                val it = particles.iterator()
                while (it.hasNext()) {
                    val p = it.next()
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    p.vy += 340f * dt // gravity on particles
                    p.angle += p.spin * dt
                    p.life -= p.decay * dt
                    if (p.life <= 0f) it.remove()
                }
                if (flashAlpha > 0f) flashAlpha = (flashAlpha - dt * 0.9f).coerceAtLeast(0f)

                val flashIt = rowFlashes.iterator()
                while (flashIt.hasNext()) {
                    val f = flashIt.next()
                    f.elapsedMs += dtMs
                    if (f.elapsedMs >= FxMath.BEAM_DURATION_MS) flashIt.remove()
                }
                val popupIt = scorePopups.iterator()
                while (popupIt.hasNext()) {
                    val p = popupIt.next()
                    p.elapsedMs += dtMs
                    if (p.elapsedMs >= FxMath.POPUP_DURATION_MS) popupIt.remove()
                }
                val ringIt = shockwaves.iterator()
                while (ringIt.hasNext()) {
                    val r = ringIt.next()
                    r.elapsedMs += dtMs
                    if (r.elapsedMs >= FxMath.RING_DURATION_MS) ringIt.remove()
                }
                val trailIt = dropTrails.iterator()
                while (trailIt.hasNext()) {
                    val t = trailIt.next()
                    t.elapsedMs += dtMs
                    if (t.elapsedMs >= FxMath.TRAIL_DURATION_MS) trailIt.remove()
                }
                val lockIt = lockFlashes.iterator()
                while (lockIt.hasNext()) {
                    val f = lockIt.next()
                    f.elapsedMs += dtMs
                    if (f.elapsedMs >= GameFeel.LOCK_FLASH_MS) lockIt.remove()
                }
                // v1.10.0: advance the board zoom punch (korlibs-eased recoil).
                if (punchElapsed < punchDur) punchElapsed += dtMs
                punchScale = GameFeel.punchScale(punchElapsed, punchDur, punchAmp)
                if (shakeElapsed < shakeDur) {
                    shakeElapsed += dtMs
                    val off = FxMath.shakeOffset(shakeElapsed, shakeDur, shakeAmp)
                    shakeX = off
                    shakeY = off * 0.45f
                } else if (shakeX != 0f || shakeY != 0f) {
                    shakeX = 0f
                    shakeY = 0f
                }
            }
        }
    }

    // Cleared-row beams + score popup on every line clear (C2/C3).
    LaunchedEffect(ui.clearSeq) {
        if (ui.clearSeq == 0) return@LaunchedEffect
        for (row in ui.clearedRows) rowFlashes.add(RowFlash(row))
        if (ui.clearPoints > 0) scorePopups.add(ScorePopup(ui.clearPoints))
    }

    // Screen shake requests (C4). Reduced motion never shakes.
    LaunchedEffect(ui.shakeSeq) {
        if (ui.shakeSeq == 0 || reducedMotion) return@LaunchedEffect
        shakeAmp = ui.shakeAmpPx
        shakeDur = ui.shakeDurationMs.toFloat()
        shakeElapsed = 0f
    }

    // Hard-drop trail (v1.5.0, V3). Fully off under reduced motion.
    LaunchedEffect(ui.trailSeq) {
        if (ui.trailSeq == 0 || reducedMotion) return@LaunchedEffect
        ui.trailSpec?.let { dropTrails.add(DropTrailFx(it)) }
        if (dropTrails.size > 4) dropTrails.removeAt(0)
    }

    // Impact dust on piece lock (v1.5.0, V3). Off under reduced motion.
    LaunchedEffect(ui.lockSeq) {
        if (ui.lockSeq == 0 || reducedMotion) return@LaunchedEffect
        spawnImpactDust(particles, ui.lockCells, theme, fxIntensity)
    }

    // v1.10.0: zoom punch on every hard drop (small) and Tetris+ clears
    // (big). Reduced motion keeps the board perfectly still.
    LaunchedEffect(ui.trailSeq) {
        if (ui.trailSeq == 0 || reducedMotion) return@LaunchedEffect
        punchAmp = GameFeel.PUNCH_DROP_AMP
        punchDur = GameFeel.PUNCH_DROP_MS
        punchElapsed = 0f
    }
    LaunchedEffect(ui.clearSeq) {
        if (ui.clearSeq == 0 || reducedMotion) return@LaunchedEffect
        if (ui.clearedRows.size >= 4) {
            punchAmp = GameFeel.PUNCH_BIG_AMP
            punchDur = GameFeel.PUNCH_BIG_MS
            punchElapsed = 0f
        }
    }
    // v1.10.0: landing light over the just-locked cells (opacity-only, so it
    // runs even under reduced motion, like the cleared-row beams).
    LaunchedEffect(ui.lockSeq) {
        if (ui.lockSeq == 0) return@LaunchedEffect
        lockFlashes.add(LockFlashFx(ui.lockCells.map { it.first to it.second }))
        if (lockFlashes.size > 3) lockFlashes.removeAt(0)
    }

    // Pause on app background; save session.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> {
                    // v1.6.0 (A6): full silence on background — the round
                    // pauses and saves, music AND the announcer stop at once.
                    vm.onAppBackgrounded()
                }
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                    // Round stays paused until the player presses resume.
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = !ui.finished) {
        vm.pauseRound(saveSession = true)
    }

    Box(modifier = Modifier.fillMaxSize().background(theme.backgroundTop)) {
        // v1.5.0 (V1): optional image backdrop (tinted photo layer + parallax
        // stars). Disabling it in settings restores the plain gradient exactly.
        // v1.9.0: the backdrop is also the blur source of the HUD chrome glass.
        if (imageBackgrounds) {
            com.tetrisnewgeneration.game.ui.fx.BackdropLayer(
                theme = theme,
                reducedMotion = reducedMotion,
                modifier = Modifier.glassSource(chromeGlass)
            )
        }
        // Full-screen gesture layer sits at the BOTTOM of the box: every
        // button, HUD control and dialog above it wins hit-testing first, so
        // gestures only receive touches on empty space — the whole screen
        // becomes the touch surface while the button pad stays functional.
        if (gestureControls && !ui.paused && !ui.finished) {
            BoardGestureLayer(
                onAction = { vm.onAction(it) },
                onHapticLight = { hapticLight() },
                onHapticStrong = { haptic() }
            )
        }

        // v1.9.0: the gameplay column is the blur source of the overlay glass
        // (pause / round summary) — it is static whenever those are on screen.
        Box(modifier = Modifier.fillMaxSize().glassSource(overlayGlass)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            // ---- Top HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudStat(stringResource(R.string.hud_score), formatNumber(ui.score), theme, glass = chromeGlass)
                Spacer(Modifier.width(6.dp))
                HudStat(stringResource(R.string.hud_level), ui.level.toString(), theme, glass = chromeGlass)
                Spacer(Modifier.width(6.dp))
                HudStat(stringResource(R.string.hud_lines), ui.lines.toString(), theme, glass = chromeGlass)
                Spacer(Modifier.weight(1f))
                ui.timeLeftMs?.let { left ->
                    HudStat(stringResource(R.string.hud_time), formatTime(left), theme, glass = chromeGlass)
                    Spacer(Modifier.width(6.dp))
                }
                PauseButton(theme, glass = chromeGlass) { vm.pauseRound(saveSession = true) }
            }

            // ---- Goal progress
            if (ui.goalLines != null || ui.goalScore != null || ui.goalTetrises != null || ui.goalCombo != null) {
                GoalProgress(ui, theme)
            }

            Spacer(Modifier.height(6.dp))

            // ---- Middle: hold + board + next
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(64.dp)
                ) {
                    Text(stringResource(R.string.hud_hold), color = theme.textPrimary, fontSize = 11.sp)
                    HoldBox(theme, ui.holdType, ui.canHold, t99 = t99, glass = chromeGlass)
                    Spacer(Modifier.height(8.dp))
                    if (ui.combo > 0) {
                        // v1.6.0 (V5): the chip scales with the same combo-
                        // pitch ramp the sound uses — one source of truth.
                        val chipScale = FxMath.comboChipScale(
                            com.tetrisnewgeneration.game.audio.ComboPitch.rateFor(ui.combo)
                        )
                        Text(
                            stringResource(R.string.hud_combo, ui.combo),
                            color = theme.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.graphicsLayer {
                                scaleX = chipScale
                                scaleY = chipScale
                            }
                        )
                    }
                    ui.movesLeft?.let {
                        Text(
                            stringResource(R.string.pieces_left, it),
                            color = theme.textPrimary.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // The board shares the weighted middle slot; full-screen
                // gestures are handled by the layer at the bottom of the root box.
                // graphicsLayer applies the v1.3.0 screen shake (C4) and the
                // v1.10.0 korlibs-eased zoom punch.
                // v1.5.0 (V6): the asset-pack frame is used for EVERY theme,
                // tinted with the theme border colour so each theme stamps
                // its mark on the board frame itself.
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight().graphicsLayer {
                        translationX = shakeX
                        translationY = shakeY
                        scaleX = punchScale
                        scaleY = punchScale
                    }
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(
                            com.tetrisnewgeneration.game.R.drawable.t99_border
                        ),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.FillBounds,
                        colorFilter = if (t99) null else androidx.compose.ui.graphics.ColorFilter.tint(
                            theme.boardBackground,
                            androidx.compose.ui.graphics.BlendMode.Multiply
                        )
                    )
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(
                            com.tetrisnewgeneration.game.R.drawable.board_frame_mask
                        ),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.FillBounds,
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                            theme.boardBorder,
                            androidx.compose.ui.graphics.BlendMode.SrcIn
                        )
                    )
                    BoardCanvas(
                        theme = theme,
                        boardGrid = ui.board,
                        activeCells = ui.activeCells,
                        ghostCells = ui.ghostCells,
                        particles = particles,
                        flashAlpha = flashAlpha,
                        flashColor = flashColor,
                        reducedMotion = reducedMotion,
                        rowFlashes = rowFlashes,
                        scorePopups = scorePopups,
                        shockwaves = shockwaves,
                        comboHeat = FxMath.comboHeat(ui.combo),
                        blockSprites = sprites,
                        rotationSprites = rotSprites,
                        activePieceOrigin = ui.activePieceX?.let { x ->
                            ui.activePieceY?.let { y -> x to y }
                        },
                        activeRotation = ui.activeRotation,
                        dropTrails = dropTrails,
                        lockFlashes = lockFlashes,
                        dangerActive = ui.dangerActive,
                        dangerRows = ui.dangerRows,
                        fxIntensity = fxIntensity,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(64.dp)
                ) {
                    Text(stringResource(R.string.hud_next), color = theme.textPrimary, fontSize = 11.sp)
                    ui.nextQueue.take(3).forEachIndexed { index, idx ->
                        Box(
                            modifier = Modifier
                                .size(width = 44.dp, height = 26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .glass(chromeGlass, theme)
                                .border(
                                    1.dp,
                                    // v1.5.0 (V6): the next piece glows while it waits.
                                    if (index == 0 && !ui.paused && !ui.finished) {
                                        theme.accent.copy(alpha = 0.8f)
                                    } else {
                                        Color.Transparent
                                    },
                                    RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (t99) {
                                androidx.compose.foundation.Image(
                                    painter = androidx.compose.ui.res.painterResource(
                                        com.tetrisnewgeneration.game.R.drawable.t99_next
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.matchParentSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.FillBounds
                                )
                            }
                            MiniPiece(theme = theme, typeIndex = idx, cellSize = 7.dp, sprites = sprites)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // ---- Controls
            GameControls(
                theme = theme,
                enabled = !ui.paused && !ui.finished,
                glass = chromeGlass,
                onPress = { action -> vm.onAction(action) }
            )
        }
        } // end overlay-glass source wrapper

        // Transient event banner (T-SPIN / B2B / TETRIS ...) — big, animated,
        // color-coded and pulsing so it is impossible to miss mid-game.
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            AnimatedVisibility(
                visible = bannerVisible,
                enter = if (reducedMotion) {
                    fadeIn()
                } else {
                    scaleIn(
                        initialScale = 0.55f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeIn()
                },
                exit = if (reducedMotion) {
                    fadeOut()
                } else {
                    scaleOut(targetScale = 0.85f, animationSpec = tween(150)) +
                        fadeOut(animationSpec = tween(150))
                }
            ) {
                EventBanner(
                    text = bannerText.orEmpty(),
                    accent = bannerColor,
                    pulse = rememberBannerPulse(reducedMotion)
                )
            }
        }

        // Countdown overlay (v1.3.0, C8) — pure display, never blocks input.
        countdownLabel?.let { label ->
            CountdownOverlay(
                label = if (label == CountdownSteps.GO_LABEL) {
                    context.getString(R.string.countdown_go)
                } else label,
                accent = theme.accent,
                reducedMotion = reducedMotion
            )
        }

        // Pause overlay
        if (ui.paused && !ui.finished) {
            PauseOverlay(
                theme = theme,
                glass = overlayGlass,
                onResume = { vm.resumeRound() },
                onRestart = { vm.restart() },
                onHome = { vm.quitToHome(); onHome() }
            )
        }

        // Round summary dialog
        if (ui.finished) {
            RoundSummaryDialog(
                ui = ui,
                theme = theme,
                glass = overlayGlass,
                modeKey = modeKey,
                onRetry = { vm.restart() },
                onNextStage = { vm.quitToHome(); onHome() },
                onHome = { vm.quitToHome(); onHome() },
                onShare = {
                    val text = context.getString(
                        R.string.share_text_fmt,
                        formatNumber(ui.score), ui.lines, ui.level
                    )
                    val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(
                        android.content.Intent.createChooser(
                            send,
                            context.getString(R.string.summary_share)
                        )
                    )
                }
            )
        }
    }
}

// ---------------------------------------------------------------- helpers

internal fun resolveConfig(modeKey: String): ModeConfig = when {
    modeKey.startsWith("puzzle_") -> {
        val id = modeKey.removePrefix("puzzle_").toIntOrNull() ?: 1
        Puzzles.all.firstOrNull { it.id == id }?.toConfig() ?: Puzzles.all.first().toConfig()
    }
    modeKey.startsWith("adv_") -> {
        val id = modeKey.removePrefix("adv_").toIntOrNull() ?: 1
        AdventureLevels.byId(id)?.config ?: AdventureLevels.all.first().config
    }
    modeKey.startsWith("ch_") -> {
        Challenges.byId(modeKey)?.config ?: Challenges.all.first().config
    }
    modeKey.startsWith("ta_") -> {
        Modes.timeAttack(modeKey.removePrefix("ta_").toIntOrNull() ?: 3)
    }
    modeKey.startsWith("spd_") -> {
        Modes.speed(modeKey.removePrefix("spd_").toIntOrNull() ?: 12)
    }
    else -> Modes.byId(modeKey) ?: Modes.simple.first()
}

internal fun spawnBurst(
    particles: MutableList<Particle>,
    density: Int,
    color: Color,
    width: Float,
    style: ParticleStyle = ParticleStyle.BURST
) {
    val rng = Random(System.nanoTime())
    repeat(density) {
        val angle = rng.nextFloat() * 2f * Math.PI.toFloat()
        val speed = 60f + rng.nextFloat() * 180f
        particles.add(
            Particle(
                x = width / 2 * 40f + rng.nextFloat() * width * 10f,
                y = width * 15f,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 120f,
                life = 1f,
                decay = 1.1f + rng.nextFloat() * 0.8f,
                size = 3f + rng.nextFloat() * 4f,
                color = color,
                spin = if (style == ParticleStyle.SHATTER || style == ParticleStyle.CONFETTI) {
                    (rng.nextFloat() - 0.5f) * 720f
                } else 0f,
                style = style
            )
        )
    }
    if (particles.size > 220) {
        repeat(particles.size - 220) { particles.removeAt(0) }
    }
}

internal fun formatTime(ms: Long): String {
    val totalSec = ms / 1000
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}

internal fun formatNumber(n: Long): String = n.toString()

/** Board-pixel space used by the v1.3.0 particle system (~40 px per cell). */
internal const val FX_CELL_PX = 40f

/**
 * v1.5.0 (V3): small dust puff where the piece just landed. 6-10 particles
 * at MEDIUM intensity (scaled by the effects-intensity factor), spawned at
 * the bottom edge of the lowest cell of each occupied column.
 */
internal fun spawnImpactDust(
    particles: MutableList<Particle>,
    lockCells: List<Triple<Int, Int, Int>>,
    theme: ThemeDef,
    intensityFactor: Float
) {
    if (lockCells.isEmpty()) return
    val count = FxMath.dustCount(intensityFactor)
    // Lowest cell per column = the actual contact points with the stack.
    val contacts = lockCells
        .groupBy { it.first }
        .map { (_, colCells) -> colCells.maxBy { it.second } }
    val rng = Random(System.nanoTime())
    repeat(count) { i ->
        val (cx, cy, typeIdx) = contacts[i % contacts.size]
        particles.add(
            Particle(
                x = cx * FX_CELL_PX + FX_CELL_PX / 2f,
                y = cy * FX_CELL_PX + FX_CELL_PX * 0.9f,
                vx = (rng.nextFloat() - 0.5f) * 90f,
                vy = -(20f + rng.nextFloat() * 55f),
                life = 1f,
                decay = 2.4f + rng.nextFloat() * 1.2f,
                size = 1.6f + rng.nextFloat() * 2.4f,
                color = theme.colorOf(
                    com.tetrisnewgeneration.game.engine.PieceType.entries
                        .getOrElse(typeIdx) { com.tetrisnewgeneration.game.engine.PieceType.I }
                ).copy(alpha = 0.85f),
                style = com.tetrisnewgeneration.game.themes.ParticleStyle.BURST
            )
        )
    }
    if (particles.size > 220) {
        repeat(particles.size - 220) { particles.removeAt(0) }
    }
}
