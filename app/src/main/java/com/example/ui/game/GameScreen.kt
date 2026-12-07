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
import com.example.domain.model.TimeOfDay
import com.example.ui.game.renderer.HyderabadEnvironmentRenderer.drawIndianRoadSurface
import com.example.ui.game.renderer.HyderabadEnvironmentRenderer.drawSkyAndBackdrop
import com.example.ui.game.renderer.HyderabadTrafficRenderer.drawCollectibles
import com.example.ui.game.renderer.HyderabadTrafficRenderer.drawHyderabadTraffic
import com.example.ui.game.renderer.UnicornBikeRenderer.drawUnicornBike

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onExitToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause cleanly on system Back gesture
    BackHandler {
        if (uiState.isRideFinished) {
            onExitToHome()
        } else {
            viewModel.onPauseToggled(!uiState.isPaused)
        }
    }

    // Lifecycle-aware procedural engine sound start/stop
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

    // Smooth 60 FPS Compose frame loop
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
        // Full-bleed 2.5D Console Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val isPortrait = size.height > size.width
            val pixelsPerMeter = if (isPortrait) size.width / 17f else size.width / 26f
            val bikeScreenX = size.width * if (isPortrait) 0.30f else 0.27f
            val baseRoadScreenY = size.height * if (isPortrait) 0.68f else 0.72f
            val bikeScale = (pixelsPerMeter / 36f).coerceIn(0.68f, 1.32f)

            // 1. Multi-layer Sky, Landmarks & Hyderabad Skyline
            drawSkyAndBackdrop(
                environment = prefs.environment,
                timeOfDay = prefs.timeOfDay,
                cameraWorldX = snapshot.bike.worldX,
                metroTrainOffset = snapshot.metroTrainOffset,
                elapsedSec = snapshot.elapsedSec
            )

            // 2. Rolling Indian Road, Speed Breakers & Rumble Strips
            drawIndianRoadSurface(
                cameraWorldX = snapshot.bike.worldX,
                pixelsPerMeter = pixelsPerMeter,
                bikeScreenX = bikeScreenX,
                baseRoadScreenY = baseRoadScreenY,
                environment = prefs.environment,
                roadGenerator = viewModel.roadGenerator,
                obstacles = snapshot.obstacles
            )

            // 3. Background Hyderabad Traffic (Auto-Rickshaws, TSRTC Buses, Cows, Chai Stalls)
            drawHyderabadTraffic(
                traffic = snapshot.traffic,
                cameraWorldX = snapshot.bike.worldX,
                pixelsPerMeter = pixelsPerMeter,
                bikeScreenX = bikeScreenX,
                baseRoadScreenY = baseRoadScreenY,
                environment = prefs.environment,
                roadGenerator = viewModel.roadGenerator,
                elapsedSec = snapshot.elapsedSec
            )

            // 4. Golden Stars, Irani Chai Boosts & Trophies
            drawCollectibles(
                collectibles = snapshot.collectibles,
                cameraWorldX = snapshot.bike.worldX,
                pixelsPerMeter = pixelsPerMeter,
                bikeScreenX = bikeScreenX,
                baseRoadScreenY = baseRoadScreenY,
                environment = prefs.environment,
                roadGenerator = viewModel.roadGenerator,
                elapsedSec = snapshot.elapsedSec
            )

            // 5. Player Honda Unicorn 160 & Kid Rider
            val bikeGroundY = baseRoadScreenY - snapshot.bike.altitudeY * pixelsPerMeter + 26f
            drawUnicornBike(
                anchorX = bikeScreenX,
                groundY = bikeGroundY,
                scale = bikeScale,
                bike = snapshot.bike,
                bikeColor = prefs.bikeColor,
                helmetStyle = prefs.helmetStyle,
                isEvening = prefs.timeOfDay == TimeOfDay.FESTIVE_EVENING,
                elapsedSec = snapshot.elapsedSec
            )
        }

        // Top Honda Unicorn 3-Pod Instrument HUD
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

        // Cheerful Landmark / Stunt Callout Banner
        LandmarkBanner(
            text = snapshot.activeBanner,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 86.dp)
        )

        // Bottom Multi-Touch Kid-Friendly Console Pedals
        if (!uiState.isPaused && !uiState.isRideFinished) {
            TouchControlsOverlay(
                onThrottleChanged = viewModel::setThrottle,
                onBrakeChanged = viewModel::setBrake,
                onLeanBackChanged = viewModel::setLeanBack,
                onLeanForwardChanged = viewModel::setLeanForward,
                onHornPress = viewModel::setHorn,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Pause / Ride Complete Scorecard Overlay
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
