package com.example.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.game.renderer.HyderabadPovRenderer.drawDrivingPovWorld

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onExitToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler {
        if (uiState.isRideFinished) {
            onExitToHome()
        } else {
            viewModel.onPauseToggled(!uiState.isPaused)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.startOrResumeSession()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.pauseAudioOnly()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.pauseAudioOnly()
        }
    }

    // Smooth 60 FPS Compose game loop
    LaunchedEffect(uiState.isPaused, uiState.isRideFinished) {
        if (!uiState.isPaused && !uiState.isRideFinished) {
            var lastNanos = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                val dtSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.045f)
                lastNanos = now
                viewModel.stepFrame(dtSec)
            }
        }
    }

    val snapshot = uiState.snapshot
    val prefs = uiState.preferences

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Full-bleed First-Person Driving POV 3D Perspective Hyderabad Road & Landmarks
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawDrivingPovWorld(
                snapshot = snapshot,
                environment = prefs.environment,
                timeOfDay = prefs.timeOfDay,
                roadGenerator = viewModel.roadGenerator
            )
        }

        // 2. Full-scale Rider POV Honda Unicorn 160 Dome, Hands, Blinkers & All-Analog Console
        UnicornCockpitOverlay(
            bike = snapshot.bike,
            stats = snapshot.stats,
            bikeColor = prefs.bikeColor,
            throttleActive = uiState.throttleActive,
            brakeActive = uiState.brakeActive,
            hornActive = uiState.hornActive,
            blinkerOnPhase = uiState.blinkerOnPhase,
            elapsedSec = snapshot.elapsedSec,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // 3. Compact Top HUD Bar (Route, Stars, Headlight, Sound, Pause)
        ConsoleHudBar(
            bike = snapshot.bike,
            stats = snapshot.stats,
            environment = prefs.environment,
            soundEnabled = prefs.soundEnabled,
            headlightOn = uiState.headlightOn,
            onToggleSound = viewModel::onToggleSound,
            onToggleHeadlight = viewModel::onToggleHeadlight,
            onPauseClick = { viewModel.onPauseToggled(true) },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // 4. Cheerful Landmark / Refuel / Stunt Callout Banner
        LandmarkBanner(
            text = snapshot.activeBanner,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp)
        )

        // 5. Bottom Multi-Touch Controls (Indicators, Beam, Left, Right, Horn, Brake, Gas)
        if (!uiState.isPaused && !uiState.isRideFinished) {
            TouchControlsOverlay(
                turnIndicator = uiState.turnIndicator,
                blinkerOnPhase = uiState.blinkerOnPhase,
                headlightOn = uiState.headlightOn,
                onThrottleChanged = viewModel::setThrottle,
                onBrakeChanged = viewModel::setBrake,
                onSteerLeftChanged = viewModel::setSteerLeft,
                onSteerRightChanged = viewModel::setSteerRight,
                onToggleLeftIndicator = { viewModel.onToggleTurnIndicator(com.example.domain.model.TurnIndicator.LEFT) },
                onToggleRightIndicator = { viewModel.onToggleTurnIndicator(com.example.domain.model.TurnIndicator.RIGHT) },
                onToggleHeadlight = viewModel::onToggleHeadlight,
                onHornPress = viewModel::setHorn,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // 6. Pause / Ride Complete Scorecard Overlay
        if (uiState.isPaused || uiState.isRideFinished) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA080B20)),
                contentAlignment = Alignment.Center
            ) {
                PauseAndSummaryDialog(
                    isFinished = uiState.isRideFinished,
                    environment = prefs.environment,
                    stats = snapshot.stats,
                    onResume = { viewModel.onPauseToggled(false) },
                    onFinishRide = viewModel::onFinishRide,
                    onRestart = viewModel::onRestartRide,
                    onExitHome = onExitToHome
                )
            }
        }
    }
}
