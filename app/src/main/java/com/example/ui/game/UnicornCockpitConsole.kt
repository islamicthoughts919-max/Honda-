package com.example.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BikeColor
import com.example.domain.model.BikeState
import com.example.domain.model.RideStats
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
 * Full-scale Rider's Driving POV Honda Unicorn 160 Cockpit:
 * - Sculpted front windscreen visor, painted cowl & fuel tank crest in selected BikeColor
 * - Twin chrome rear-view mirrors, wide handlebars, rubber grips, brake/clutch levers
 * - Illuminated Hybrid Analog + Digital Instrument Console:
 *   • Analog Speedometer (0–120 km/h sweeping luminous needle + digital odometer)
 *   • Digital Gear Indicator (1–5) + dedicated Glowing Green Neutral (N) lamp
 *   • Segmented Fuel Gauge (E–F) with Low Fuel alert
 *   • Engine Heat / Temperature Gauge (C–H) with live °C readout
 */
@Composable
fun UnicornCockpitOverlay(
    bike: BikeState,
    stats: RideStats,
    bikeColor: BikeColor,
    throttleActive: Boolean,
    brakeActive: Boolean,
    hornActive: Boolean,
    elapsedSec: Float,
    modifier: Modifier = Modifier
) {
    val vibrationY = sin(elapsedSec * (18f + bike.rpm * 0.005f)) * (1.2f + bike.exhaustPuff * 1.4f)
    val leanTilt = bike.leanAngleDeg * 0.35f
    val pitchLift = -bike.pitchDeg * 0.85f + bike.frontSuspension * 8f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationZ = leanTilt
                translationY = vibrationY + pitchLift
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. Background Rider-POV Bike Front End: Mirrors, Windscreen, Handlebars, Grips & Fuel Tank
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val primaryColor = Color(bikeColor.primaryArgb)
            val darkColor = Color(bikeColor.darkShadeArgb)
            val stripeColor = Color(bikeColor.stripeArgb)

            // Twin Chrome Rear-View Mirrors rising left & right
            val leftMirrorStemBase = Offset(cx - w * 0.22f, h * 0.44f)
            val leftMirrorHead = Offset(cx - w * 0.37f, h * 0.16f)
            val rightMirrorStemBase = Offset(cx + w * 0.22f, h * 0.44f)
            val rightMirrorHead = Offset(cx + w * 0.37f, h * 0.16f)

            drawLine(Color(0xFFCBD5E1), leftMirrorStemBase, leftMirrorHead, strokeWidth = 9f, cap = StrokeCap.Round)
            drawLine(Color(0xFF475569), leftMirrorStemBase, leftMirrorHead, strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(Color(0xFFCBD5E1), rightMirrorStemBase, rightMirrorHead, strokeWidth = 9f, cap = StrokeCap.Round)
            drawLine(Color(0xFF475569), rightMirrorStemBase, rightMirrorHead, strokeWidth = 4f, cap = StrokeCap.Round)

            // Mirror housings with reflective sky glass
            for (mirrorPos in listOf(leftMirrorHead, rightMirrorHead)) {
                drawRoundRect(
                    color = Color(0xFF1E2433),
                    topLeft = Offset(mirrorPos.x - 44f, mirrorPos.y - 22f),
                    size = Size(88f, 44f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF7DD3FC), Color(0xFF38BDF8), Color(0xFF334155)),
                        startY = mirrorPos.y - 16f,
                        endY = mirrorPos.y + 16f
                    ),
                    topLeft = Offset(mirrorPos.x - 38f, mirrorPos.y - 16f),
                    size = Size(76f, 32f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }

            // Sculpted Tinted Front Windscreen Visor behind Console
            val visorPath = Path().apply {
                moveTo(cx - w * 0.23f, h * 0.38f)
                quadraticTo(cx, h * 0.04f, cx + w * 0.23f, h * 0.38f)
                lineTo(cx + w * 0.27f, h * 0.62f)
                lineTo(cx - w * 0.27f, h * 0.62f)
                close()
            }
            drawPath(
                path = visorPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xCC0F172A), Color(0xEE1E293B)),
                    startY = h * 0.08f,
                    endY = h * 0.62f
                )
            )
            // Painted Honda Unicorn Front Cowl Wings flanking the visor
            val leftCowl = Path().apply {
                moveTo(cx - w * 0.29f, h * 0.50f)
                lineTo(cx - w * 0.19f, h * 0.31f)
                lineTo(cx - w * 0.16f, h * 0.62f)
                lineTo(cx - w * 0.31f, h * 0.68f)
                close()
            }
            val rightCowl = Path().apply {
                moveTo(cx + w * 0.29f, h * 0.50f)
                lineTo(cx + w * 0.19f, h * 0.31f)
                lineTo(cx + w * 0.16f, h * 0.62f)
                lineTo(cx + w * 0.31f, h * 0.68f)
                close()
            }
            drawPath(leftCowl, primaryColor)
            drawPath(rightCowl, primaryColor)

            // Wide Chrome & Matte-Black Handlebars sweeping across screen
            val barY = h * 0.52f
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(cx - w * 0.48f, barY + 14f),
                end = Offset(cx - w * 0.18f, barY - 6f),
                strokeWidth = 20f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(cx + w * 0.48f, barY + 14f),
                end = Offset(cx + w * 0.18f, barY - 6f),
                strokeWidth = 20f,
                cap = StrokeCap.Round
            )

            // Chrome Clutch Lever (Left) & Front Disc Brake Lever (Right — pulls inward when braking!)
            val brakePull = if (brakeActive) 10f else 0f
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(cx - w * 0.28f, barY - 12f),
                end = Offset(cx - w * 0.43f, barY - 22f),
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(cx + w * 0.28f, barY - 12f),
                end = Offset(cx + w * 0.43f, barY - 22f + brakePull),
                strokeWidth = 8f,
                cap = StrokeCap.Round
            )

            // Left & Right Textured Rubber Handlebar Grips
            drawLine(
                color = Color(0xFF11141D),
                start = Offset(cx - w * 0.49f, barY + 15f),
                end = Offset(cx - w * 0.34f, barY + 4f),
                strokeWidth = 30f,
                cap = StrokeCap.Round
            )
            // Right Twist-Throttle Grip (highlights green-tinted ring when revving!)
            drawLine(
                color = if (throttleActive) Color(0xFF1F2937) else Color(0xFF11141D),
                start = Offset(cx + w * 0.49f, barY + 15f),
                end = Offset(cx + w * 0.34f, barY + 4f),
                strokeWidth = 30f,
                cap = StrokeCap.Round
            )

            // Left Switch Pod (Horn / Pass Light) & Right Switch Pod (Red Engine Kill Switch)
            drawRoundRect(
                color = Color(0xFF1E2230),
                topLeft = Offset(cx - w * 0.34f, barY - 14f),
                size = Size(34f, 32f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawCircle(
                color = if (hornActive) ControlHornYellow else Color(0xFF64748B),
                radius = 7f,
                center = Offset(cx - w * 0.34f + 17f, barY + 5f)
            )

            drawRoundRect(
                color = Color(0xFF1E2230),
                topLeft = Offset(cx + w * 0.34f - 34f, barY - 14f),
                size = Size(34f, 32f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = UnicornImperialRed,
                topLeft = Offset(cx + w * 0.34f - 25f, barY - 8f),
                size = Size(16f, 12f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Sculpted Painted Honda Unicorn Fuel Tank Crest at Bottom Center!
            val tankPath = Path().apply {
                moveTo(cx - w * 0.28f, h)
                quadraticTo(cx - w * 0.24f, h * 0.72f, cx, h * 0.68f)
                quadraticTo(cx + w * 0.24f, h * 0.72f, cx + w * 0.28f, h)
                close()
            }
            drawPath(
                path = tankPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor, darkColor),
                    startY = h * 0.68f,
                    endY = h
                )
            )
            // Sporty Tank Racing Stripes & Chrome Petrol Cap
            drawLine(
                color = stripeColor,
                start = Offset(cx - w * 0.14f, h * 0.75f),
                end = Offset(cx - w * 0.18f, h * 0.98f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = stripeColor,
                start = Offset(cx + w * 0.14f, h * 0.75f),
                end = Offset(cx + w * 0.18f, h * 0.98f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            drawCircle(color = Color(0xFFCBD5E1), radius = 24f, center = Offset(cx, h * 0.88f))
            drawCircle(color = Color(0xFF475569), radius = 17f, center = Offset(cx, h * 0.88f))
            drawCircle(color = Color(0xFF94A3B8), radius = 11f, center = Offset(cx, h * 0.88f))
        }

        // 2. Illuminated Honda Unicorn Hybrid Analog + Digital Instrument Cluster
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(bottom = 96.dp, start = 10.dp, end = 10.dp)
                .widthIn(max = 430.dp)
                .fillMaxWidth(0.92f)
        ) {
            UnicornInstrumentConsole(
                bike = bike,
                stats = stats
            )
        }
    }
}

@Composable
private fun UnicornInstrumentConsole(
    bike: BikeState,
    stats: RideStats
) {
    Surface(
        color = Color(0xF00D1226),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(
            width = 2.5.dp,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF64748B), Color(0xFFE2E8F0), Color(0xFF64748B))
            )
        ),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unicorn_instrument_console")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // LEFT POD: Classic Analog Speedometer Dial (0–120 km/h) + Digital Speed/Trip
            AnalogSpeedometerDial(
                speedKmh = bike.speedKmh,
                distanceKm = stats.distanceKm,
                modifier = Modifier.size(124.dp)
            )

            // RIGHT POD: Digital Console LCD — Gear + Neutral Lamp, RPM Bar, Fuel Gauge, Engine Heat
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Top Row: RPM Strip + Telltale Lamps (Neutral N + High-Beam) + Digital Gear Box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Big Digital Gear Display (N, 1, 2, 3, 4, 5)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF070B18))
                                .border(
                                    width = 1.5.dp,
                                    color = if (bike.isNeutral) ControlGasGreen else CharminarGold,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .testTag("console_gear_indicator"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (bike.isNeutral) "N" else "${bike.gear}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp,
                                    color = if (bike.isNeutral) ControlGasGreen else CharminarGold
                                )
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "GEAR",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontSize = 9.sp,
                                    letterSpacing = 1.sp
                                )
                            )
                            // Dedicated Glowing Neutral Indicator Lamp!
                            Surface(
                                color = if (bike.isNeutral) ControlGasGreen else Color(0xFF172B22),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (bike.isNeutral) Color(0xFF86EFAC) else Color(0xFF234D39)
                                ),
                                modifier = Modifier.testTag("console_neutral_lamp")
                            ) {
                                Text(
                                    text = "NEUTRAL",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (bike.isNeutral) Color(0xFF042611) else Color(0xFF476959),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // High-Beam Indicator Lamp & Live RPM readout
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (bike.headlightOn) ControlHeadlightCyan else Color(0xFF1B243E)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Highlight,
                                contentDescription = null,
                                tint = if (bike.headlightOn) Color(0xFF06202C) else Color(0xFF475569),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "${(bike.rpm / 100).toInt() * 100} RPM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = Color(0xFFCBD5E1),
                                fontSize = 9.sp
                            )
                        )
                    }
                }

                // Segmented Fuel Gauge (E — F)
                DigitalGaugeRow(
                    icon = Icons.Default.LocalGasStation,
                    iconTint = if (bike.isLowFuel) ControlBrakeRed else CharminarGold,
                    leftLabel = "E",
                    rightLabel = "F",
                    title = if (bike.isLowFuel) "LOW FUEL" else "FUEL",
                    titleColor = if (bike.isLowFuel) ControlBrakeRed else Color(0xFFCBD5E1),
                    fraction = bike.fuelLevel.coerceIn(0f, 1f),
                    segments = 8,
                    activeColorForIndex = { idx, total ->
                        when {
                            idx < 2 -> ControlBrakeRed
                            idx < 4 -> CharminarGold
                            else -> ControlGasGreen
                        }
                    },
                    valueText = "${(bike.fuelLevel * 100).toInt()}%",
                    testTag = "console_fuel_gauge"
                )

                // Segmented Engine Heat Gauge (C — H)
                val tempFraction = ((bike.engineTempC - 55f) / 60f).coerceIn(0f, 1f)
                DigitalGaugeRow(
                    icon = Icons.Default.DeviceThermostat,
                    iconTint = if (bike.isEngineHot) ControlBrakeRed else HussainSagarTeal,
                    leftLabel = "C",
                    rightLabel = "H",
                    title = if (bike.isEngineHot) "HOT!" else "HEAT",
                    titleColor = if (bike.isEngineHot) ControlBrakeRed else Color(0xFFCBD5E1),
                    fraction = tempFraction,
                    segments = 8,
                    activeColorForIndex = { idx, _ ->
                        when {
                            idx < 2 -> HussainSagarTeal
                            idx < 5 -> ControlGasGreen
                            idx < 6 -> CharminarGold
                            else -> ControlBrakeRed
                        }
                    },
                    valueText = "${bike.engineTempC.toInt()}°C",
                    testTag = "console_heat_gauge"
                )
            }
        }
    }
}

@Composable
private fun AnalogSpeedometerDial(
    speedKmh: Float,
    distanceKm: Float,
    modifier: Modifier = Modifier
) {
    val clampedSpeed = speedKmh.coerceIn(0f, 120f)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF1A2242), Color(0xFF0A0E1F))
                )
            )
            .border(2.5.dp, Color(0xFF94A3B8), CircleShape)
            .testTag("console_analog_speedometer"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val r = size.minDimension * 0.48f
            val startAngleDeg = 135f
            val sweepTotalDeg = 270f

            // Outer glowing dial track
            drawArc(
                color = Color(0xFF28335C),
                startAngle = startAngleDeg,
                sweepAngle = sweepTotalDeg,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            // Red high-speed arc (90–120 km/h)
            drawArc(
                color = UnicornImperialRed,
                startAngle = startAngleDeg + sweepTotalDeg * 0.75f,
                sweepAngle = sweepTotalDeg * 0.25f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            // Active illuminated speed sweep
            drawArc(
                color = if (clampedSpeed >= 90f) UnicornImperialRed else HussainSagarTeal,
                startAngle = startAngleDeg,
                sweepAngle = sweepTotalDeg * (clampedSpeed / 120f),
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )

            // 13 Major & Minor Ticks (every 10 km/h from 0 to 120)
            for (tick in 0..12) {
                val frac = tick / 12f
                val angleRad = (startAngleDeg + frac * sweepTotalDeg) * (PI / 180.0)
                val isMajor = tick % 2 == 0
                val innerR = r * if (isMajor) 0.74f else 0.83f
                val outerR = r * 0.94f
                val tickColor = if (tick >= 9) UnicornImperialRed else Color(0xFFE2E8F0)
                drawLine(
                    color = tickColor,
                    start = Offset(cx + cos(angleRad).toFloat() * innerR, cy + sin(angleRad).toFloat() * innerR),
                    end = Offset(cx + cos(angleRad).toFloat() * outerR, cy + sin(angleRad).toFloat() * outerR),
                    strokeWidth = if (isMajor) 3.2f else 1.8f,
                    cap = StrokeCap.Round
                )
            }

            // Sweeping Luminous Red Analog Needle!
            val needleAngleRad = (startAngleDeg + (clampedSpeed / 120f) * sweepTotalDeg) * (PI / 180.0)
            val needleTip = Offset(
                cx + cos(needleAngleRad).toFloat() * (r * 0.80f),
                cy + sin(needleAngleRad).toFloat() * (r * 0.80f)
            )
            val needleTail = Offset(
                cx - cos(needleAngleRad).toFloat() * (r * 0.22f),
                cy - sin(needleAngleRad).toFloat() * (r * 0.22f)
            )
            // Soft glow behind needle
            drawLine(
                color = Color(0x66FF3D00),
                start = needleTail,
                end = needleTip,
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFF3D00),
                start = needleTail,
                end = needleTip,
                strokeWidth = 4.2f,
                cap = StrokeCap.Round
            )
            // Chrome needle pivot cap
            drawCircle(color = Color(0xFFE2E8F0), radius = 8f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF1E293B), radius = 4f, center = Offset(cx, cy))
        }

        // Digital Speed + Odometer inset at bottom of analog dial
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(Locale.US, "%02d", clampedSpeed.toInt()),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color.White
                ),
                modifier = Modifier.testTag("hud_speed_value")
            )
            Text(
                text = String.format(Locale.US, "%.1f km", distanceKm),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = HussainSagarTeal,
                    fontSize = 8.sp
                )
            )
        }
    }
}

@Composable
private fun DigitalGaugeRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    leftLabel: String,
    rightLabel: String,
    title: String,
    titleColor: Color,
    fraction: Float,
    segments: Int,
    activeColorForIndex: (Int, Int) -> Color,
    valueText: String,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = titleColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = Color.White,
                    fontSize = 9.sp
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = Color(0xFF94A3B8),
                    fontSize = 9.sp
                )
            )
            val litCount = (fraction * segments).toInt().coerceIn(if (fraction > 0.02f) 1 else 0, segments)
            for (idx in 0 until segments) {
                val lit = idx < litCount
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (lit) activeColorForIndex(idx, segments) else Color(0xFF1E2644)
                        )
                )
            }
            Text(
                text = rightLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = Color(0xFF94A3B8),
                    fontSize = 9.sp
                )
            )
        }
    }
}
