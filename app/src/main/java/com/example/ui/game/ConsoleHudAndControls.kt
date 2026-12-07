package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * Top Honda Unicorn 3-pod inspired instrument console + score pills & quick actions.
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
        // Left: Authentic Unicorn Speedometer + RPM Arc + Gear Cluster
        Surface(
            color = DeccanNightSurface.copy(alpha = 0.86f),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, Color(0xFF4251A8))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Circular RPM Tachometer + Gear readout
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val rpmFraction = ((bike.rpm - 1200f) / 7200f).coerceIn(0f, 1f)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        val inset = 4.dp.toPx()
                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                        drawArc(
                            color = Color(0xFF283163),
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = stroke
                        )
                        val rpmColor = when {
                            rpmFraction > 0.82f -> UnicornImperialRed
                            rpmFraction > 0.55f -> CharminarGold
                            else -> ControlGasGreen
                        }
                        drawArc(
                            color = rpmColor,
                            startAngle = 140f,
                            sweepAngle = 260f * rpmFraction,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = stroke
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (bike.gear == 0) "N" else "${bike.gear}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (bike.gear == 0) ControlGasGreen else CharminarGold
                            )
                        )
                        Text(
                            text = stringResource(R.string.hud_gear),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                color = Color(0xFFAAB4E6)
                            )
                        )
                    }
                }

                // Speed & Route Label
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format(Locale.US, "%02d", bike.speedKmh.toInt()),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = Color.White,
                                fontSize = 28.sp
                            ),
                            modifier = Modifier.testTag("hud_speed_value")
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.hud_kmh),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = HussainSagarTeal,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Text(
                        text = environment.landmarkLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFFD6DCFF)
                        )
                    )
                }
            }
        }

        // Right: Stars, Distance & Quick Utility Icons
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Star & Score Pill
                Surface(
                    color = DeccanNightSurface.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, CharminarGold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = CharminarGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${stats.stars}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = CharminarGold
                            ),
                            modifier = Modifier.testTag("hud_stars_count")
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, "%.2f km", stats.distanceKm),
                            style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                        )
                    }
                }

                // Headlight Toggle Button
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

                // Sound Toggle Button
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

                // Pause Button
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

            // Live Status Pill (Wheelie / Chai Boost)
            AnimatedVisibility(
                visible = bike.isWheelieActive || bike.chaiBoostTimer > 0f,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Surface(
                    color = if (bike.chaiBoostTimer > 0f) Color(0xFFFF6D00) else CharminarGold,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (bike.chaiBoostTimer > 0f) "IRANI CHAI TURBO!" else "WHEELIE BONUS!",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color(0xFF1A1200),
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
 * Kid-friendly multi-touch console arcade controls:
 * Left: WHEELIE & LEAN balance pads
 * Center: HORN ("PEEP-PEEP!")
 * Right: BRAKE & GAS throttle pads
 */
@Composable
fun TouchControlsOverlay(
    onThrottleChanged: (Boolean) -> Unit,
    onBrakeChanged: (Boolean) -> Unit,
    onLeanBackChanged: (Boolean) -> Unit,
    onLeanForwardChanged: (Boolean) -> Unit,
    onHornPress: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        // Left Cluster: Balance & Wheelie
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            HoldArcadePad(
                label = stringResource(R.string.control_wheelie),
                icon = Icons.AutoMirrored.Filled.RotateLeft,
                topColor = ControlWheelieAmber,
                bottomColor = ControlWheelieAmberDark,
                testTag = "control_wheelie_button",
                onPressedChange = onLeanBackChanged
            )
            HoldArcadePad(
                label = stringResource(R.string.control_balance),
                icon = Icons.AutoMirrored.Filled.RotateRight,
                topColor = ControlBalanceBlue,
                bottomColor = ControlBalanceBlueDark,
                testTag = "control_lean_button",
                onPressedChange = onLeanForwardChanged
            )
        }

        // Center: Classic Indian Peep-Peep Horn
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

        // Right Cluster: Brake & Gas
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
        compact -> 68.dp
        wide -> 90.dp
        else -> 76.dp
    }
    val heightDp = if (compact) 68.dp else 78.dp

    Box(
        modifier = Modifier
            .size(width = widthDp, height = heightDp)
            .scale(if (pressed) 0.93f else 1f)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = if (pressed) listOf(bottomColor, topColor) else listOf(topColor, bottomColor)
                )
            )
            .border(
                width = 2.5.dp,
                color = Color.White.copy(alpha = if (pressed) 0.95f else 0.55f),
                shape = RoundedCornerShape(22.dp)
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
                modifier = Modifier.size(if (compact) 26.dp else 30.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = contentColor,
                    fontSize = if (compact) 11.sp else 12.sp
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

                // Scorecard grid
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
