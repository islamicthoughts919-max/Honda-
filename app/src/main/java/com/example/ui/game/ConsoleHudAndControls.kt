package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.BikeState
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RideStats
import com.example.ui.theme.CharminarGold
import com.example.ui.theme.ControlBalanceBlue
import com.example.ui.theme.ControlBalanceBlueDark
import com.example.ui.theme.ControlBrakeRed
import com.example.ui.theme.ControlBrakeRedDark
import com.example.ui.theme.ControlGasGreen
import com.example.ui.theme.ControlGasGreenDark
import com.example.ui.theme.ControlHeadlightCyan
import com.example.ui.theme.ControlHornYellow
import com.example.ui.theme.ControlWheelieAmber
import com.example.ui.theme.ControlWheelieAmberDark
import com.example.ui.theme.DeccanNightSurface
import com.example.ui.theme.HussainSagarTeal
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.UnicornImperialRed
import java.util.Locale

/**
 * Compact Top HUD Bar keeping the Driving POV sky and horizon completely clear while showing
 * Hyderabad Route, Stars, Distance, Headlight, Sound, and Pause controls.
 */
@Composable
fun ConsoleHudBar(
    bike: BikeState,
    stats: RideStats,
    environment: HyderabadEnvironment,
    soundEnabled: Boolean,
    headlightOn: Boolean,
    onToggleSound: () -> Unit,
    onToggleHeadlight: () -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Left: Hyderabad Route & Stars/Score Pill
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                color = DeccanNightSurface.copy(alpha = 0.84f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, CharminarGold.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = HussainSagarTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = environment.landmarkLabel,
                        style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                    )
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = CharminarGold,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "${stats.stars}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = CharminarGold
                        ),
                        modifier = Modifier.testTag("hud_stars_count")
                    )
                }
            }

            // Live Boost / Status Pill
            AnimatedVisibility(
                visible = bike.chaiBoostTimer > 0f || bike.isLowFuel,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                val isBoost = bike.chaiBoostTimer > 0f
                Surface(
                    color = if (isBoost) Color(0xFFFF6D00) else ControlBrakeRed,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isBoost) "IRANI CHAI TURBO!" else "GRAB RED FUEL CAN!",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Right: Headlight, Sound & Pause Quick Actions
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (headlightOn) ControlHeadlightCyan.copy(alpha = 0.25f) else DeccanNightSurface.copy(alpha = 0.84f),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, if (headlightOn) ControlHeadlightCyan else Color(0xFF4251A8))
            ) {
                IconButton(
                    onClick = onToggleHeadlight,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hud_headlight_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Highlight,
                        contentDescription = stringResource(R.string.cd_headlight_toggle),
                        tint = if (headlightOn) ControlHeadlightCyan else Color.White
                    )
                }
            }

            Surface(
                color = DeccanNightSurface.copy(alpha = 0.84f),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, Color(0xFF4251A8))
            ) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hud_sound_button")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(R.string.cd_sound_toggle),
                        tint = if (soundEnabled) CharminarGold else Color(0xFF94A3B8)
                    )
                }
            }

            Surface(
                color = UnicornImperialRed,
                shape = CircleShape,
                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.5f))
            ) {
                IconButton(
                    onClick = onPauseClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hud_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = stringResource(R.string.cd_pause_game),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Animated celebratory callout toast shown in upper-center of gameplay screen.
 */
@Composable
fun LandmarkBanner(
    text: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !text.isNullOrBlank(),
        enter = fadeIn() + scaleIn(initialScale = 0.85f),
        exit = fadeOut() + scaleOut(targetScale = 0.9f),
        modifier = modifier
    ) {
        Surface(
            color = DeccanNightSurface.copy(alpha = 0.88f),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, CharminarGold)
        ) {
            Text(
                text = text.orEmpty(),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = CharminarGold,
                    fontWeight = FontWeight.ExtraBold
                ),
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }
    }
}

/**
 * Kid-friendly multi-touch Driving POV console controls docked neatly below the handlebars:
 * - Left: LEFT & RIGHT steering pads + Left/Right Turn Indicator toggles
 * - Center: HORN ("PEEP!") & HEADLIGHT toggle
 * - Right: BRAKE & GAS throttle pads
 */
@Composable
fun TouchControlsOverlay(
    turnIndicator: com.example.domain.model.TurnIndicator,
    blinkerOnPhase: Boolean,
    headlightOn: Boolean,
    onThrottleChanged: (Boolean) -> Unit,
    onBrakeChanged: (Boolean) -> Unit,
    onSteerLeftChanged: (Boolean) -> Unit,
    onSteerRightChanged: (Boolean) -> Unit,
    onToggleLeftIndicator: () -> Unit,
    onToggleRightIndicator: () -> Unit,
    onToggleHeadlight: () -> Unit,
    onHornPress: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Compact Switchgear Row: Left Blinker, Right Blinker, Headlight Beam & Horn
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Left Cluster: Steer Left & Right + Indicator Switch Pills above
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val leftActive = turnIndicator == com.example.domain.model.TurnIndicator.LEFT
                    SwitchPillButton(
                        label = "◄ IND",
                        isActive = leftActive,
                        isFlashing = leftActive && blinkerOnPhase,
                        activeColor = Color(0xFFFFB300),
                        testTag = "control_left_indicator_button",
                        onClick = onToggleLeftIndicator
                    )
                    val rightActive = turnIndicator == com.example.domain.model.TurnIndicator.RIGHT
                    SwitchPillButton(
                        label = "IND ►",
                        isActive = rightActive,
                        isFlashing = rightActive && blinkerOnPhase,
                        activeColor = Color(0xFFFFB300),
                        testTag = "control_right_indicator_button",
                        onClick = onToggleRightIndicator
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HoldArcadePad(
                        label = stringResource(R.string.control_left),
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        topColor = ControlBalanceBlue,
                        bottomColor = ControlBalanceBlueDark,
                        testTag = "control_left_button",
                        onPressedChange = onSteerLeftChanged
                    )
                    HoldArcadePad(
                        label = stringResource(R.string.control_right),
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        topColor = ControlWheelieAmber,
                        bottomColor = ControlWheelieAmberDark,
                        testTag = "control_right_button",
                        onPressedChange = onSteerRightChanged
                    )
                }
            }

            // Center: Headlight Toggle + Classic Indian Peep-Peep Horn
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                SwitchPillButton(
                    label = if (headlightOn) "BEAM ON" else "BEAM",
                    isActive = headlightOn,
                    isFlashing = false,
                    activeColor = ControlHeadlightCyan,
                    testTag = "control_beam_button",
                    onClick = onToggleHeadlight
                )
                HoldArcadePad(
                    label = stringResource(R.string.action_horn),
                    icon = Icons.Default.Campaign,
                    topColor = ControlHornYellow,
                    bottomColor = Color(0xFFD99A00),
                    contentColor = Color(0xFF1F1600),
                    compact = true,
                    testTag = "control_horn_button",
                    onPressedChange = onHornPress
                )
            }

            // Right Cluster: Brake & Gas
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                HoldArcadePad(
                    label = stringResource(R.string.control_brake),
                    icon = Icons.Default.StopCircle,
                    topColor = ControlBrakeRed,
                    bottomColor = ControlBrakeRedDark,
                    testTag = "control_brake_button",
                    onPressedChange = onBrakeChanged
                )
                HoldArcadePad(
                    label = stringResource(R.string.control_gas),
                    icon = Icons.Default.Speed,
                    topColor = ControlGasGreen,
                    bottomColor = ControlGasGreenDark,
                    wide = true,
                    testTag = "control_gas_button",
                    onPressedChange = onThrottleChanged
                )
            }
        }
    }
}

@Composable
private fun SwitchPillButton(
    label: String,
    isActive: Boolean,
    isFlashing: Boolean,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = when {
            isFlashing -> activeColor
            isActive -> activeColor.copy(alpha = 0.45f)
            else -> DeccanNightSurface.copy(alpha = 0.88f)
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isActive) activeColor else Color(0xFF4B5AA8)
        ),
        modifier = Modifier
            .height(40.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 10.sp,
                    color = if (isFlashing) Color(0xFF141100) else Color.White
                )
            )
        }
    }
}

@Composable
private fun HoldArcadePad(
    label: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    testTag: String,
    contentColor: Color = Color.White,
    compact: Boolean = false,
    wide: Boolean = false,
    onPressedChange: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val widthDp = when {
        compact -> 64.dp
        wide -> 84.dp
        else -> 72.dp
    }
    val heightDp = if (compact) 64.dp else 74.dp

    Box(
        modifier = Modifier
            .size(width = widthDp, height = heightDp)
            .scale(if (pressed) 0.93f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = if (pressed) listOf(bottomColor, topColor) else listOf(topColor, bottomColor)
                )
            )
            .border(
                width = 2.5.dp,
                color = Color.White.copy(alpha = if (pressed) 0.95f else 0.55f),
                shape = RoundedCornerShape(20.dp)
            )
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressedChange(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPressedChange(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(if (compact) 24.dp else 28.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = contentColor,
                    fontSize = if (compact) 10.sp else 11.sp
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Cheerful Console Pause / Ride Scorecard Modal Dialog.
 */
@Composable
fun PauseAndSummaryDialog(
    isFinished: Boolean,
    environment: HyderabadEnvironment,
    stats: RideStats,
    onResume: () -> Unit,
    onFinishRide: () -> Unit,
    onRestart: () -> Unit,
    onExitHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 420.dp),
            color = DeccanNightSurface,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.5.dp, CharminarGold)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isFinished) Icons.Default.EmojiEvents else Icons.Default.Flag,
                        contentDescription = null,
                        tint = CharminarGold,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = if (isFinished) stringResource(R.string.summary_title) else "Ride Paused",
                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                    )
                }

                Text(
                    text = environment.title,
                    style = MaterialTheme.typography.bodyMedium.copy(color = HussainSagarTeal),
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = Color(0xFF1D2660),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScoreRow(stringResource(R.string.summary_stars_earned), "${stats.stars} ★", CharminarGold)
                        ScoreRow(stringResource(R.string.summary_distance), String.format(Locale.US, "%.2f km", stats.distanceKm), Color.White)
                        ScoreRow(stringResource(R.string.summary_top_speed), "${stats.topSpeedKmh} km/h", HussainSagarTeal)
                        ScoreRow(stringResource(R.string.summary_chai_cups), "${stats.chaiCups} cups", Color(0xFFFFAB40))
                        ScoreRow(stringResource(R.string.summary_wheelie_bonus), "+${stats.wheelieBonus}", ControlGasGreen)
                    }
                }

                if (!isFinished) {
                    Button(
                        onClick = onResume,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("dialog_resume_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ControlGasGreen)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dialog_restart_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, CharminarGold)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = CharminarGold)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            stringResource(R.string.action_restart),
                            style = MaterialTheme.typography.labelLarge.copy(color = CharminarGold, fontSize = 12.sp)
                        )
                    }

                    Button(
                        onClick = if (isFinished) onExitHome else onFinishRide,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dialog_exit_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UnicornImperialRed)
                    ) {
                        Icon(
                            if (isFinished) Icons.Default.Home else Icons.Default.Flag,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (isFinished) stringResource(R.string.action_home) else stringResource(R.string.action_finish_ride),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFD1D7F5))
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = valueColor
            )
        )
    }
}
