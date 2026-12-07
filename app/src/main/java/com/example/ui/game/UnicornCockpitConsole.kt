package com.example.ui.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BikeColor
import com.example.domain.model.BikeState
import com.example.domain.model.RideStats
import com.example.domain.model.TurnIndicator
import com.example.ui.theme.CharminarGold
import com.example.ui.theme.ControlBrakeRed
import com.example.ui.theme.ControlGasGreen
import com.example.ui.theme.ControlHeadlightCyan
import com.example.ui.theme.ControlHornYellow
import com.example.ui.theme.HussainSagarTeal
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.UnicornImperialRed
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full Rider's Driving POV Honda Unicorn 160 Cockpit:
 * - Prominent sculpted painted front Headlamp Dome & smoked windscreen visor
 * - Physical protruding Left & Right Amber Turn Indicator blinkers on the dome flanks
 * - Twin chrome rear-view mirrors reflecting the sky
 * - Wide handlebars, clutch/brake levers, switchgear pods & BOTH gloved rider hands gripping the handles
 * - Iconic 3-Pod 100% ALL-ANALOG Instrument Console (every gauge uses a physical sweeping needle):
 *   • Left Pod: Analog Fuel Gauge (E–F) + Analog Engine Heat Gauge (C–H)
 *   • Center Pod: Analog Speedometer (0–120 km/h) + Mechanical Rolling Drum Odometer
 *   • Right Pod: Analog Gear & Neutral Dial (N, 1, 2, 3, 4, 5) + RPM Redline Ring
 *   • Chrome Bridge Jewel Bulbs: Left Turn ◄, Neutral N, High-Beam, Right Turn ►
 */
@Composable
fun UnicornCockpitOverlay(
    bike: BikeState,
    stats: RideStats,
    bikeColor: BikeColor,
    throttleActive: Boolean,
    brakeActive: Boolean,
    hornActive: Boolean,
    blinkerOnPhase: Boolean,
    elapsedSec: Float,
    modifier: Modifier = Modifier
) {
    val vibrationY = sin(elapsedSec * (18f + bike.rpm * 0.005f)) * (1.0f + bike.exhaustPuff * 1.2f)
    val leanTilt = bike.leanAngleDeg * 0.34f
    val pitchLift = -bike.pitchDeg * 0.75f + bike.frontSuspension * 7f

    val leftBlinkerLit = bike.turnIndicator == TurnIndicator.LEFT && blinkerOnPhase
    val rightBlinkerLit = bike.turnIndicator == TurnIndicator.RIGHT && blinkerOnPhase

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 126.dp) // Keeps entire dome, console, handlebars & hands 100% visible above pedals!
            .graphicsLayer {
                rotationZ = leanTilt
                translationY = vibrationY + pitchLift
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. Sculpted Headlamp Dome, Flashing Side Blinkers, Mirrors, Handlebars, Gloved Hands & Tank Crest
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(265.dp)
                .testTag("unicorn_pov_cockpit_canvas")
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val primaryColor = Color(bikeColor.primaryArgb)
            val darkColor = Color(bikeColor.darkShadeArgb)
            val stripeColor = Color(bikeColor.stripeArgb)

            // --- A. Physical Amber Turn Indicators jutting out from left & right sides of the Dome ---
            drawDomeTurnIndicator(
                base = Offset(cx - w * 0.27f, h * 0.44f),
                tip = Offset(cx - w * 0.355f, h * 0.42f),
                isLit = leftBlinkerLit
            )
            drawDomeTurnIndicator(
                base = Offset(cx + w * 0.27f, h * 0.44f),
                tip = Offset(cx + w * 0.355f, h * 0.42f),
                isLit = rightBlinkerLit
            )

            // --- B. Twin Chrome Rear-View Mirrors ---
            val leftMirrorBase = Offset(cx - w * 0.23f, h * 0.48f)
            val leftMirrorHead = Offset(cx - w * 0.37f, h * 0.14f)
            val rightMirrorBase = Offset(cx + w * 0.23f, h * 0.48f)
            val rightMirrorHead = Offset(cx + w * 0.37f, h * 0.14f)

            drawLine(Color(0xFFCBD5E1), leftMirrorBase, leftMirrorHead, strokeWidth = 8.5f, cap = StrokeCap.Round)
            drawLine(Color(0xFF475569), leftMirrorBase, leftMirrorHead, strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(Color(0xFFCBD5E1), rightMirrorBase, rightMirrorHead, strokeWidth = 8.5f, cap = StrokeCap.Round)
            drawLine(Color(0xFF475569), rightMirrorBase, rightMirrorHead, strokeWidth = 3.5f, cap = StrokeCap.Round)

            for (mirrorPos in listOf(leftMirrorHead, rightMirrorHead)) {
                drawRoundRect(
                    color = Color(0xFF1A202E),
                    topLeft = Offset(mirrorPos.x - 40f, mirrorPos.y - 19f),
                    size = Size(80f, 38f),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF7DD3FC), Color(0xFF38BDF8), Color(0xFF334155)),
                        startY = mirrorPos.y - 14f,
                        endY = mirrorPos.y + 14f
                    ),
                    topLeft = Offset(mirrorPos.x - 34f, mirrorPos.y - 13f),
                    size = Size(68f, 26f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }

            // --- C. Prominent Glossy Honda Unicorn Headlamp Dome (Fairing Cowl) & Smoked Visor ---
            // Smoked windscreen curving prominently above the console
            val visorPath = Path().apply {
                moveTo(cx - w * 0.24f, h * 0.36f)
                quadraticTo(cx, h * 0.01f, cx + w * 0.24f, h * 0.36f)
                lineTo(cx + w * 0.27f, h * 0.56f)
                lineTo(cx - w * 0.27f, h * 0.56f)
                close()
            }
            drawPath(
                path = visorPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xCC0C1326), Color(0xEE1A243B)),
                    startY = h * 0.03f,
                    endY = h * 0.56f
                )
            )
            // Glossy visor edge highlight
            val visorHighlight = Path().apply {
                moveTo(cx - w * 0.22f, h * 0.34f)
                quadraticTo(cx, h * 0.03f, cx + w * 0.22f, h * 0.34f)
            }
            drawPath(
                path = visorHighlight,
                color = Color(0x55FFFFFF),
                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
            )

            // Painted Unicorn Front Dome Wings sweeping around both sides of the visor
            val domeOuterPath = Path().apply {
                moveTo(cx - w * 0.31f, h * 0.54f)
                quadraticTo(cx - w * 0.28f, h * 0.24f, cx - w * 0.16f, h * 0.22f)
                lineTo(cx - w * 0.14f, h * 0.34f)
                quadraticTo(cx, h * 0.27f, cx + w * 0.14f, h * 0.34f)
                lineTo(cx + w * 0.16f, h * 0.22f)
                quadraticTo(cx + w * 0.28f, h * 0.24f, cx + w * 0.31f, h * 0.54f)
                lineTo(cx + w * 0.27f, h * 0.72f)
                lineTo(cx - w * 0.27f, h * 0.72f)
                close()
            }
            drawPath(
                path = domeOuterPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor, darkColor),
                    startY = h * 0.20f,
                    endY = h * 0.72f
                )
            )
            // Sporty Unicorn dome graphic accent lines
            drawLine(
                color = stripeColor,
                start = Offset(cx - w * 0.27f, h * 0.44f),
                end = Offset(cx - w * 0.19f, h * 0.28f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = stripeColor,
                start = Offset(cx + w * 0.27f, h * 0.44f),
                end = Offset(cx + w * 0.19f, h * 0.28f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )

            // --- D. Triple-Clamp & Sculpted Painted Fuel Tank Crest ---
            val tankPath = Path().apply {
                moveTo(cx - w * 0.24f, h)
                quadraticTo(cx - w * 0.20f, h * 0.78f, cx, h * 0.75f)
                quadraticTo(cx + w * 0.20f, h * 0.78f, cx + w * 0.24f, h)
                close()
            }
            drawPath(
                path = tankPath,
                brush = Brush.verticalGradient(listOf(primaryColor, darkColor), startY = h * 0.75f, endY = h)
            )
            drawCircle(color = Color(0xFFCBD5E1), radius = 19f, center = Offset(cx, h * 0.90f))
            drawCircle(color = Color(0xFF475569), radius = 13f, center = Offset(cx, h * 0.90f))

            // --- E. Wide Chrome Handlebars, Levers & Switch Pods ---
            val barY = h * 0.72f
            val leftGripOuter = Offset(cx - w * 0.47f, barY + 18f)
            val leftGripInner = Offset(cx - w * 0.30f, barY + 4f)
            val rightGripInner = Offset(cx + w * 0.30f, barY + 4f)
            val rightGripOuter = Offset(cx + w * 0.47f, barY + 18f)

            // Chrome handlebar tubes
            drawLine(Color(0xFFCBD5E1), leftGripOuter, Offset(cx - w * 0.18f, barY - 6f), strokeWidth = 17f, cap = StrokeCap.Round)
            drawLine(Color(0xFFCBD5E1), rightGripOuter, Offset(cx + w * 0.18f, barY - 6f), strokeWidth = 17f, cap = StrokeCap.Round)

            // Chrome Clutch Lever (Left) & Brake Lever (Right — pulls inward on brake!)
            val brakePull = if (brakeActive) 12f else 0f
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(cx - w * 0.26f, barY - 10f),
                end = Offset(cx - w * 0.42f, barY - 22f),
                strokeWidth = 7.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(cx + w * 0.26f, barY - 10f),
                end = Offset(cx + w * 0.42f, barY - 22f + brakePull),
                strokeWidth = 7.5f,
                cap = StrokeCap.Round
            )

            // Rubber Handlebar Grips
            drawLine(Color(0xFF141821), leftGripOuter, leftGripInner, strokeWidth = 26f, cap = StrokeCap.Round)
            drawLine(Color(0xFF141821), rightGripOuter, rightGripInner, strokeWidth = 26f, cap = StrokeCap.Round)

            // Left Switch Pod (Turn Indicator Slider + Horn Button)
            val leftPodTopLeft = Offset(cx - w * 0.31f, barY - 16f)
            drawRoundRect(Color(0xFF1E2433), leftPodTopLeft, Size(34f, 34f), CornerRadius(8f, 8f))
            // Blinker slider on left pod
            drawRoundRect(
                color = if (bike.turnIndicator != TurnIndicator.OFF) Color(0xFFFF9800) else Color(0xFF64748B),
                topLeft = Offset(leftPodTopLeft.x + 8f, leftPodTopLeft.y + 6f),
                size = Size(18f, 8f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Horn button on left pod
            drawCircle(
                color = if (hornActive) ControlHornYellow else Color(0xFF94A3B8),
                radius = 6.5f,
                center = Offset(leftPodTopLeft.x + 17f, leftPodTopLeft.y + 24f)
            )

            // Right Switch Pod (Red Kill Switch + Electric Start Button)
            val rightPodTopLeft = Offset(cx + w * 0.31f - 34f, barY - 16f)
            drawRoundRect(Color(0xFF1E2433), rightPodTopLeft, Size(34f, 34f), CornerRadius(8f, 8f))
            drawRoundRect(UnicornImperialRed, Offset(rightPodTopLeft.x + 8f, rightPodTopLeft.y + 6f), Size(18f, 10f), CornerRadius(4f, 4f))
            drawCircle(Color(0xFFE2E8F0), radius = 5.5f, center = Offset(rightPodTopLeft.x + 17f, rightPodTopLeft.y + 24f))

            // --- F. Rider Gloved Hands & Forearms Gripping BOTH Handlebars! ---
            drawRiderGlovedHand(
                isRight = false,
                gripCenter = Offset((leftGripOuter.x + leftGripInner.x) * 0.5f, (leftGripOuter.y + leftGripInner.y) * 0.5f),
                forearmExit = Offset(cx - w * 0.44f, h + 18f),
                isTwistingThrottle = false,
                isPullingLever = false,
                thumbReachingSwitch = hornActive || bike.turnIndicator != TurnIndicator.OFF
            )
            drawRiderGlovedHand(
                isRight = true,
                gripCenter = Offset((rightGripOuter.x + rightGripInner.x) * 0.5f, (rightGripOuter.y + rightGripInner.y) * 0.5f),
                forearmExit = Offset(cx + w * 0.44f, h + 18f),
                isTwistingThrottle = throttleActive,
                isPullingLever = brakeActive,
                thumbReachingSwitch = false
            )
        }

        // 2. Iconic 3-Pod ALL-ANALOG Honda Unicorn Instrument Console Mounted on the Dome!
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp, start = 8.dp, end = 8.dp)
                .widthIn(max = 390.dp)
                .fillMaxWidth(0.86f)
        ) {
            AllAnalogUnicornConsole(
                bike = bike,
                stats = stats,
                leftBlinkerLit = leftBlinkerLit,
                rightBlinkerLit = rightBlinkerLit
            )
        }
    }
}

private fun DrawScope.drawDomeTurnIndicator(
    base: Offset,
    tip: Offset,
    isLit: Boolean
) {
    // Black rubber mounting stalk
    drawLine(
        color = Color(0xFF1E2433),
        start = base,
        end = tip,
        strokeWidth = 10f,
        cap = StrokeCap.Round
    )
    // Glowing amber halo when flashing!
    if (isLit) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xDDFFAB00), Color(0x66FF9100), Color.Transparent),
                center = tip,
                radius = 38f
            ),
            radius = 38f,
            center = tip
        )
    }
    // Housing & faceted amber lens
    drawOval(
        color = Color(0xFF1F2430),
        topLeft = Offset(tip.x - 16f, tip.y - 11f),
        size = Size(32f, 22f)
    )
    drawOval(
        color = if (isLit) Color(0xFFFFD600) else Color(0xFFB45309),
        topLeft = Offset(tip.x - 13f, tip.y - 8.5f),
        size = Size(26f, 17f)
    )
    if (isLit) {
        drawOval(
            color = Color(0xFFFFFDE7),
            topLeft = Offset(tip.x - 7f, tip.y - 4.5f),
            size = Size(14f, 9f)
        )
    }
}

private fun DrawScope.drawRiderGlovedHand(
    isRight: Boolean,
    gripCenter: Offset,
    forearmExit: Offset,
    isTwistingThrottle: Boolean,
    isPullingLever: Boolean,
    thumbReachingSwitch: Boolean
) {
    val dir = if (isRight) 1f else -1f
    val wristShiftY = if (isTwistingThrottle) 7f else 0f
    val wristCenter = Offset(gripCenter.x - dir * 6f, gripCenter.y + 24f + wristShiftY)

    // Sporty Kid Rider Jacket Forearm
    drawLine(
        color = Color(0xFF0284C7),
        start = forearmExit,
        end = wristCenter,
        strokeWidth = 34f,
        cap = StrokeCap.Round
    )
    // White racing stripe along sleeve
    drawLine(
        color = Color(0xFFE0F2FE),
        start = Offset(forearmExit.x + dir * 7f, forearmExit.y),
        end = Offset(wristCenter.x + dir * 6f, wristCenter.y),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
    // Glove wrist cuff strap
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(wristCenter.x - 20f, wristCenter.y - 8f),
        size = Size(40f, 18f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Glove Back-of-Hand & Padded Knuckle Guard
    val handCenter = Offset(gripCenter.x, gripCenter.y + 4f + wristShiftY * 0.5f)
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(handCenter.x - 28f, handCenter.y - 16f),
        size = Size(56f, 34f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Red/Gold sporty knuckle protector strip
    drawRoundRect(
        color = Color(0xFFD91E2A),
        topLeft = Offset(handCenter.x - 22f, handCenter.y - 13f),
        size = Size(44f, 9f),
        cornerRadius = CornerRadius(5f, 5f)
    )

    // 4 Gloved Fingers wrapping over the handlebar grip (index & middle reach forward on Brake!)
    for (f in 0 until 4) {
        val fx = handCenter.x - 19f + f * 12.5f
        val reachesBrake = isRight && isPullingLever && f <= 1
        val fingerTopY = if (reachesBrake) handCenter.y - 30f else handCenter.y - 21f
        val fingerH = if (reachesBrake) 22f else 14f
        drawRoundRect(
            color = Color(0xFF334155),
            topLeft = Offset(fx - 5f, fingerTopY),
            size = Size(10f, fingerH),
            cornerRadius = CornerRadius(5f, 5f)
        )
    }

    // Rider Thumb gripping inner handle / pressing Horn or Indicator switch!
    val thumbEnd = Offset(
        handCenter.x - dir * (if (thumbReachingSwitch) 38f else 28f),
        handCenter.y - (if (thumbReachingSwitch) 10f else 2f)
    )
    drawLine(
        color = Color(0xFF334155),
        start = Offset(handCenter.x - dir * 18f, handCenter.y + 6f),
        end = thumbEnd,
        strokeWidth = 11f,
        cap = StrokeCap.Round
    )
}

/**
 * 100% ALL-ANALOG 3-Pod Honda Unicorn Instrument Cluster:
 * - Left Pod: Twin Analog Dials (Fuel E-F needle + Engine Heat C-H needle)
 * - Center Pod: Classic Analog Speedometer (0–120 km/h needle + mechanical rolling drum odometer)
 * - Right Pod: Analog Gear & Neutral Dial (N-1-2-3-4-5 sweeping needle + RPM arc)
 * - Top Jewel Bulb Strip: Left Turn ◄, Neutral N, High-Beam, Right Turn ►
 */
@Composable
private fun AllAnalogUnicornConsole(
    bike: BikeState,
    stats: RideStats,
    leftBlinkerLit: Boolean,
    rightBlinkerLit: Boolean
) {
    Surface(
        color = Color(0xF5101526),
        shape = RoundedCornerShape(32.dp),
        border = BorderStroke(
            width = 2.5.dp,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF64748B))
            )
        ),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unicorn_instrument_console")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Top Chrome Bridge: 4 Classic Round Incandescent Analog Jewel Telltale Lamps!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Turn Indicator Jewel Lamp
                JewelIndicatorBulb(
                    isLit = leftBlinkerLit,
                    litColor = ControlGasGreen,
                    dimColor = Color(0xFF153322),
                    testTag = "console_left_blinker_lamp"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Left indicator",
                        tint = if (leftBlinkerLit) Color(0xFF042611) else Color(0xFF3E6951),
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Glowing Green NEUTRAL (N) Jewel Lamp
                JewelIndicatorBulb(
                    isLit = bike.isNeutral,
                    litColor = ControlGasGreen,
                    dimColor = Color(0xFF153322),
                    testTag = "console_neutral_lamp"
                ) {
                    Text(
                        text = "N",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = if (bike.isNeutral) Color(0xFF042611) else Color(0xFF3E6951)
                    )
                }

                // Cobalt Blue HIGH-BEAM Headlight Jewel Lamp
                JewelIndicatorBulb(
                    isLit = bike.headlightOn,
                    litColor = ControlHeadlightCyan,
                    dimColor = Color(0xFF152940),
                    testTag = "console_highbeam_lamp"
                ) {
                    Icon(
                        imageVector = Icons.Default.Highlight,
                        contentDescription = "High beam",
                        tint = if (bike.headlightOn) Color(0xFF05202E) else Color(0xFF3F5B78),
                        modifier = Modifier.size(13.dp)
                    )
                }

                // Right Turn Indicator Jewel Lamp
                JewelIndicatorBulb(
                    isLit = rightBlinkerLit,
                    litColor = ControlGasGreen,
                    dimColor = Color(0xFF153322),
                    testTag = "console_right_blinker_lamp"
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Right indicator",
                        tint = if (rightBlinkerLit) Color(0xFF042611) else Color(0xFF3E6951),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Iconic 3-Pod ALL-ANALOG Dial Row!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT POD: Dual Analog Fuel (E-F) & Engine Heat (C-H) Needles
                AnalogFuelAndHeatPod(
                    fuelFraction = bike.fuelLevel,
                    engineTempC = bike.engineTempC,
                    modifier = Modifier
                        .size(92.dp)
                        .testTag("console_fuel_heat_analog_pod")
                )

                // CENTER MAIN POD: Large Analog Speedometer (0–120 km/h) + Mechanical Drum Odometer
                AnalogSpeedometerPod(
                    speedKmh = bike.speedKmh,
                    distanceKm = stats.distanceKm,
                    modifier = Modifier
                        .size(116.dp)
                        .testTag("console_analog_speedometer")
                )

                // RIGHT POD: Analog Gear & Neutral Needle Dial (N, 1, 2, 3, 4, 5) + RPM Ring
                AnalogGearAndRpmPod(
                    gear = bike.gear,
                    rpm = bike.rpm,
                    modifier = Modifier
                        .size(92.dp)
                        .testTag("console_gear_analog_pod")
                )
            }
        }
    }
}

@Composable
private fun JewelIndicatorBulb(
    isLit: Boolean,
    litColor: Color,
    dimColor: Color,
    testTag: String,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (isLit) litColor else dimColor)
            .border(
                width = 1.5.dp,
                color = if (isLit) Color.White.copy(alpha = 0.9f) else Color(0xFF475569),
                shape = CircleShape
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * LEFT POD: Twin Analog Needle Dials — Top = Fuel (E–F), Bottom = Engine Heat (C–H).
 */
@Composable
private fun AnalogFuelAndHeatPod(
    fuelFraction: Float,
    engineTempC: Float,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    Canvas(
        modifier = modifier
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF1C2545), Color(0xFF0A0E1E))))
            .border(2.dp, Color(0xFFCBD5E1), CircleShape)
    ) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.45f

        // Subtle horizontal divider separating top Fuel analog dial & bottom Heat analog dial
        drawLine(
            color = Color(0x4494A3B8),
            start = Offset(cx - r * 0.85f, cy),
            end = Offset(cx + r * 0.85f, cy),
            strokeWidth = 1.5f
        )

        // --- TOP HALF: ANALOG FUEL GAUGE (E -> F) ---
        val fuelPivot = Offset(cx, cy - r * 0.08f)
        val fuelArcR = r * 0.80f
        // Red reserve arc near E (205°..232°) + white/green normal arc (232°..335°)
        drawArc(
            color = ControlBrakeRed,
            startAngle = 205f,
            sweepAngle = 30f,
            useCenter = false,
            topLeft = Offset(fuelPivot.x - fuelArcR, fuelPivot.y - fuelArcR),
            size = Size(fuelArcR * 2f, fuelArcR * 2f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFE2E8F0),
            startAngle = 237f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = Offset(fuelPivot.x - fuelArcR, fuelPivot.y - fuelArcR),
            size = Size(fuelArcR * 2f, fuelArcR * 2f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
        // Fuel tick marks
        for (t in 0..4) {
            val a = (205f + t * 32.5f) * (PI / 180.0)
            drawLine(
                color = if (t == 0) ControlBrakeRed else Color.White,
                start = Offset(fuelPivot.x + cos(a).toFloat() * fuelArcR * 0.76f, fuelPivot.y + sin(a).toFloat() * fuelArcR * 0.76f),
                end = Offset(fuelPivot.x + cos(a).toFloat() * fuelArcR * 1.02f, fuelPivot.y + sin(a).toFloat() * fuelArcR * 1.02f),
                strokeWidth = 2f
            )
        }
        // Fuel Analog Sweeping Needle
        val fuelAngleRad = (205f + fuelFraction.coerceIn(0f, 1f) * 130f) * (PI / 180.0)
        drawLine(
            color = Color(0xFFFF5722),
            start = fuelPivot,
            end = Offset(fuelPivot.x + cos(fuelAngleRad).toFloat() * (fuelArcR * 0.88f), fuelPivot.y + sin(fuelAngleRad).toFloat() * (fuelArcR * 0.88f)),
            strokeWidth = 3.6f,
            cap = StrokeCap.Round
        )
        drawCircle(color = Color(0xFFE2E8F0), radius = 4.2f, center = fuelPivot)

        // --- BOTTOM HALF: ANALOG ENGINE HEAT GAUGE (C -> H) ---
        val heatPivot = Offset(cx, cy + r * 0.08f)
        val heatArcR = r * 0.80f
        val tempFrac = ((engineTempC - 55f) / 60f).coerceIn(0f, 1f)
        // Cool Blue C (155°..125°), Normal Green (125°..55°), Hot Red H (55°..25°)
        drawArc(
            color = HussainSagarTeal,
            startAngle = 122f,
            sweepAngle = 33f,
            useCenter = false,
            topLeft = Offset(heatPivot.x - heatArcR, heatPivot.y - heatArcR),
            size = Size(heatArcR * 2f, heatArcR * 2f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
        drawArc(
            color = ControlGasGreen,
            startAngle = 58f,
            sweepAngle = 62f,
            useCenter = false,
            topLeft = Offset(heatPivot.x - heatArcR, heatPivot.y - heatArcR),
            size = Size(heatArcR * 2f, heatArcR * 2f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
        drawArc(
            color = ControlBrakeRed,
            startAngle = 25f,
            sweepAngle = 31f,
            useCenter = false,
            topLeft = Offset(heatPivot.x - heatArcR, heatPivot.y - heatArcR),
            size = Size(heatArcR * 2f, heatArcR * 2f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
        // Engine Heat Analog Sweeping Needle (155° = Cold left -> 25° = Hot right)
        val heatAngleRad = (155f - tempFrac * 130f) * (PI / 180.0)
        drawLine(
            color = if (tempFrac > 0.78f) ControlBrakeRed else CharminarGold,
            start = heatPivot,
            end = Offset(heatPivot.x + cos(heatAngleRad).toFloat() * (heatArcR * 0.88f), heatPivot.y + sin(heatAngleRad).toFloat() * (heatArcR * 0.88f)),
            strokeWidth = 3.6f,
            cap = StrokeCap.Round
        )
        drawCircle(color = Color(0xFFE2E8F0), radius = 4.2f, center = heatPivot)

        // Crisp Painted Dial Labels: E, FUEL, F and C, HEAT, H
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            labelPaint.textSize = size.minDimension * 0.115f
            labelPaint.color = ControlBrakeRed.toArgb()
            nc.drawText("E", cx - r * 0.66f, cy - r * 0.24f, labelPaint)
            labelPaint.color = Color.White.toArgb()
            nc.drawText("F", cx + r * 0.66f, cy - r * 0.24f, labelPaint)
            labelPaint.textSize = size.minDimension * 0.095f
            labelPaint.color = CharminarGold.toArgb()
            nc.drawText("FUEL", cx, cy - r * 0.38f, labelPaint)

            labelPaint.textSize = size.minDimension * 0.115f
            labelPaint.color = HussainSagarTeal.toArgb()
            nc.drawText("C", cx - r * 0.66f, cy + r * 0.36f, labelPaint)
            labelPaint.color = ControlBrakeRed.toArgb()
            nc.drawText("H", cx + r * 0.66f, cy + r * 0.36f, labelPaint)
            labelPaint.textSize = size.minDimension * 0.095f
            labelPaint.color = Color(0xFFCBD5E1).toArgb()
            nc.drawText("HEAT", cx, cy + r * 0.48f, labelPaint)
        }
    }
}

/**
 * CENTER MAIN POD: Iconic Honda Unicorn Circular Analog Speedometer (0–120 km/h)
 * with painted radial speed numerals, sweeping luminous red needle & mechanical drum odometer.
 */
@Composable
private fun AnalogSpeedometerPod(
    speedKmh: Float,
    distanceKm: Float,
    modifier: Modifier = Modifier
) {
    val clamped = speedKmh.coerceIn(0f, 120f)
    val numPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    Canvas(
        modifier = modifier
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF1F284A), Color(0xFF0A0E1F))))
            .border(2.5.dp, Color(0xFFE2E8F0), CircleShape)
    ) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.46f
        val startDeg = 135f
        val sweepDeg = 270f

        // Dial outer bezel ring + red speed zone (90–120 km/h)
        drawArc(
            color = Color(0xFF33416B),
            startAngle = startDeg,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
        drawArc(
            color = UnicornImperialRed,
            startAngle = startDeg + sweepDeg * 0.75f,
            sweepAngle = sweepDeg * 0.25f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 5.5f, cap = StrokeCap.Round)
        )

        // Major & Minor Speed Ticks + Painted Numbers (0, 20, 40, 60, 80, 100, 120)
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            numPaint.textSize = size.minDimension * 0.095f

            for (tick in 0..12) {
                val frac = tick / 12f
                val deg = startDeg + frac * sweepDeg
                val rad = deg * (PI / 180.0)
                val isMajor = tick % 2 == 0
                val innerR = r * if (isMajor) 0.78f else 0.86f
                val outerR = r * 0.96f
                drawLine(
                    color = if (tick >= 9) UnicornImperialRed else Color.White,
                    start = Offset(cx + cos(rad).toFloat() * innerR, cy + sin(rad).toFloat() * innerR),
                    end = Offset(cx + cos(rad).toFloat() * outerR, cy + sin(rad).toFloat() * outerR),
                    strokeWidth = if (isMajor) 2.8f else 1.5f,
                    cap = StrokeCap.Round
                )

                if (isMajor) {
                    val labelR = r * 0.62f
                    numPaint.color = if (tick >= 10) UnicornImperialRed.toArgb() else Color.White.toArgb()
                    val tx = cx + cos(rad).toFloat() * labelR
                    val ty = cy + sin(rad).toFloat() * labelR + numPaint.textSize * 0.35f
                    nc.drawText("${tick * 10}", tx, ty, numPaint)
                }
            }

            // "KM/H" dial legend
            numPaint.textSize = size.minDimension * 0.08f
            numPaint.color = CharminarGold.toArgb()
            nc.drawText("KM/H", cx, cy - r * 0.16f, numPaint)

            // Mechanical Rolling Drum Odometer Window (classic analog odometer box)
            val odoW = r * 0.94f
            val odoH = r * 0.28f
            val odoTop = cy + r * 0.36f
            drawRoundRect(
                color = Color(0xFF060812),
                topLeft = Offset(cx - odoW * 0.5f, odoTop),
                size = Size(odoW, odoH),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0xFF64748B),
                topLeft = Offset(cx - odoW * 0.5f, odoTop),
                size = Size(odoW, odoH),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 1.5f)
            )
            numPaint.textSize = size.minDimension * 0.092f
            numPaint.color = Color(0xFFE2E8F0).toArgb()
            val odoText = String.format(Locale.US, "%05.1f", distanceKm)
            nc.drawText(odoText, cx, odoTop + odoH * 0.76f, numPaint)
        }

        // Luminous Red Analog Sweeping Speedometer Needle
        val needleRad = (startDeg + (clamped / 120f) * sweepDeg) * (PI / 180.0)
        val tip = Offset(cx + cos(needleRad).toFloat() * (r * 0.80f), cy + sin(needleRad).toFloat() * (r * 0.80f))
        val tail = Offset(cx - cos(needleRad).toFloat() * (r * 0.22f), cy - sin(needleRad).toFloat() * (r * 0.22f))
        drawLine(Color(0x66FF3D00), tail, tip, strokeWidth = 8.5f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFF3D00), tail, tip, strokeWidth = 4.0f, cap = StrokeCap.Round)
        drawCircle(color = Color(0xFFE2E8F0), radius = 7.5f, center = Offset(cx, cy))
        drawCircle(color = Color(0xFF1E293B), radius = 3.5f, center = Offset(cx, cy))
    }
}

/**
 * RIGHT POD: 100% Analog Gear & Neutral Dial (`N`, `1`, `2`, `3`, `4`, `5`) with sweeping physical pointer
 * needle + outer analog RPM sweep band.
 */
@Composable
private fun AnalogGearAndRpmPod(
    gear: Int,
    rpm: Float,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    Canvas(
        modifier = modifier
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF1C2545), Color(0xFF0A0E1E))))
            .border(2.dp, Color(0xFFCBD5E1), CircleShape)
    ) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.45f
        val startDeg = 140f
        val sweepDeg = 260f

        // Outer RPM Analog Track + Redline
        drawArc(
            color = Color(0xFF28335C),
            startAngle = startDeg,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
        val rpmFrac = ((rpm - 1200f) / 7200f).coerceIn(0f, 1f)
        drawArc(
            color = if (rpmFrac > 0.8f) UnicornImperialRed else HussainSagarTeal,
            startAngle = startDeg,
            sweepAngle = sweepDeg * rpmFrac,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )

        // 6 Analog Gear Detents around the dial: N, 1, 2, 3, 4, 5
        val gearLabels = listOf("N", "1", "2", "3", "4", "5")
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            for (idx in gearLabels.indices) {
                val deg = startDeg + (idx / 5f) * sweepDeg
                val rad = deg * (PI / 180.0)
                val isSelected = idx == gear.coerceIn(0, 5)

                // Detent tick mark
                drawLine(
                    color = when {
                        idx == 0 -> ControlGasGreen
                        isSelected -> CharminarGold
                        else -> Color.White
                    },
                    start = Offset(cx + cos(rad).toFloat() * (r * 0.78f), cy + sin(rad).toFloat() * (r * 0.78f)),
                    end = Offset(cx + cos(rad).toFloat() * (r * 0.96f), cy + sin(rad).toFloat() * (r * 0.96f)),
                    strokeWidth = if (isSelected) 3.5f else 2f,
                    cap = StrokeCap.Round
                )

                // Painted Gear Numeral on dial face
                val labelR = r * 0.60f
                labelPaint.textSize = size.minDimension * if (isSelected) 0.145f else 0.115f
                labelPaint.color = when {
                    idx == 0 && isSelected -> ControlGasGreen.toArgb()
                    idx == 0 -> Color(0xFF4ADE80).toArgb()
                    isSelected -> CharminarGold.toArgb()
                    else -> Color(0xFFCBD5E1).toArgb()
                }
                val tx = cx + cos(rad).toFloat() * labelR
                val ty = cy + sin(rad).toFloat() * labelR + labelPaint.textSize * 0.35f
                nc.drawText(gearLabels[idx], tx, ty, labelPaint)
            }

            labelPaint.textSize = size.minDimension * 0.09f
            labelPaint.color = Color(0xFF94A3B8).toArgb()
            nc.drawText("GEAR", cx, cy + r * 0.56f, labelPaint)
        }

        // Physical Sweeping Analog Gear Pointer Needle pointing right at N or 1..5!
        val gearAngleRad = (startDeg + (gear.coerceIn(0, 5) / 5f) * sweepDeg) * (PI / 180.0)
        val needleColor = if (gear == 0) ControlGasGreen else CharminarGold
        val tip = Offset(cx + cos(gearAngleRad).toFloat() * (r * 0.78f), cy + sin(gearAngleRad).toFloat() * (r * 0.78f))
        val tail = Offset(cx - cos(gearAngleRad).toFloat() * (r * 0.20f), cy - sin(gearAngleRad).toFloat() * (r * 0.20f))
        drawLine(needleColor.copy(alpha = 0.35f), tail, tip, strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(needleColor, tail, tip, strokeWidth = 3.8f, cap = StrokeCap.Round)
        drawCircle(color = Color(0xFFE2E8F0), radius = 6f, center = Offset(cx, cy))
        drawCircle(color = Color(0xFF1E293B), radius = 2.8f, center = Offset(cx, cy))
    }
}
