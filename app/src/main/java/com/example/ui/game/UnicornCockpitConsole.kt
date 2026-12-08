package com.example.ui.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.UnicornImperialRed
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Authentic First-Person Honda Unicorn 160 Rider POV Cockpit modeled directly after the real
 * Honda Unicorn 3-pod overlapping all-analog instrument cluster:
 * - Curved black headlamp dome cowl & flashing side amber blinkers
 * - Overlapping 3 chrome-bezel cylindrical analog pods:
 *   • Left Pod: Analog RPM Tachometer (0–10 x1000 r/min, redline 9–10, orange needle, mechanical gear drum N/1–5)
 *   • Center Pod (largest, in front): Brushed silver Analog Speedometer (0–160 km/h, orange needle,
 *     upper total odometer drum + lower trip meter drum)
 *   • Right Pod: Analog Fuel Gauge (E–F orange needle), Analog Engine Heat mini-needle (C–H) +
 *     engine temp warning lamp, and the 3 bottom jewel lenses (Neutral N, Turn Indicators ◄ ►, High-Beam)
 * - Center round Ignition Key Cylinder (OFF / ON / LOCK) & Golden Wing Emblem badge
 * - Brushed-aluminum 4-bolt Handlebar Riser Clamp, Chrome Steering Stem Dome Nut & Triple-Tree Yoke
 * - Shiny Chrome Handlebars, Clutch/Brake Levers, Switchgear Pods & Gloved Rider Hands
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
    val vibrationY = sin(elapsedSec * (18f + bike.rpm * 0.005f)) * (0.9f + bike.exhaustPuff * 1.1f)
    val leanTilt = bike.leanAngleDeg * 0.30f
    val pitchLift = -bike.pitchDeg * 0.65f + bike.frontSuspension * 6f

    val leftBlinkerLit = bike.turnIndicator == TurnIndicator.LEFT && blinkerOnPhase
    val rightBlinkerLit = bike.turnIndicator == TurnIndicator.RIGHT && blinkerOnPhase
    val anyBlinkerLit = leftBlinkerLit || rightBlinkerLit

    val textPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
        }
    }
    val monoPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        val isPortrait = maxHeight >= maxWidth
        val cockpitBottomPad = if (isPortrait) 122.dp else 72.dp
        val cockpitHeight = if (isPortrait) {
            (maxHeight * 0.40f).coerceIn(235.dp, 325.dp)
        } else {
            (maxHeight * 0.56f).coerceIn(185.dp, 265.dp)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = cockpitBottomPad)
                .graphicsLayer {
                    rotationZ = leanTilt
                    translationY = vibrationY + pitchLift
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cockpitHeight)
                    .testTag("unicorn_instrument_console")
            ) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val unit = (w.coerceAtMost(h * 1.38f)) / 400f // scales cleanly on phones & tablets!
            val primaryColor = Color(bikeColor.primaryArgb)
            val darkColor = Color(bikeColor.darkShadeArgb)

            // --- 1. Physical Protruding Amber Turn Indicators on Outer Dome Flanks ---
            drawDomeBlinker(
                base = Offset(cx - 148f * unit, h * 0.42f),
                tip = Offset(cx - 182f * unit, h * 0.39f),
                unit = unit,
                isLit = leftBlinkerLit
            )
            drawDomeBlinker(
                base = Offset(cx + 148f * unit, h * 0.42f),
                tip = Offset(cx + 182f * unit, h * 0.39f),
                unit = unit,
                isLit = rightBlinkerLit
            )

            // --- 2. Twin Chrome Mirrors angled outward ---
            val leftMirrorBase = Offset(cx - 126f * unit, h * 0.62f)
            val leftMirrorHead = Offset(cx - 172f * unit, h * 0.16f)
            val rightMirrorBase = Offset(cx + 126f * unit, h * 0.62f)
            val rightMirrorHead = Offset(cx + 172f * unit, h * 0.16f)
            drawLine(Color(0xFFCBD5E1), leftMirrorBase, leftMirrorHead, strokeWidth = 7f * unit, cap = StrokeCap.Round)
            drawLine(Color(0xFF475569), leftMirrorBase, leftMirrorHead, strokeWidth = 3f * unit, cap = StrokeCap.Round)
            drawLine(Color(0xFFCBD5E1), rightMirrorBase, rightMirrorHead, strokeWidth = 7f * unit, cap = StrokeCap.Round)
            drawLine(Color(0xFF475569), rightMirrorBase, rightMirrorHead, strokeWidth = 3f * unit, cap = StrokeCap.Round)
            for (mp in listOf(leftMirrorHead, rightMirrorHead)) {
                drawRoundRect(
                    color = Color(0xFF1A1E26),
                    topLeft = Offset(mp.x - 30f * unit, mp.y - 14f * unit),
                    size = Size(60f * unit, 28f * unit),
                    cornerRadius = CornerRadius(12f * unit, 12f * unit)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF7DD3FC), Color(0xFF38BDF8), Color(0xFF334155)),
                        startY = mp.y - 10f * unit,
                        endY = mp.y + 10f * unit
                    ),
                    topLeft = Offset(mp.x - 25f * unit, mp.y - 10f * unit),
                    size = Size(50f * unit, 20f * unit),
                    cornerRadius = CornerRadius(9f * unit, 9f * unit)
                )
            }

            // --- 3. Iconic Deep Curved Black Honda Unicorn Headlamp Dome & Painted Outer Cowling ---
            val outerDomePath = Path().apply {
                moveTo(cx - 164f * unit, h * 0.56f)
                quadraticTo(cx - 154f * unit, h * 0.05f, cx, h * 0.01f)
                quadraticTo(cx + 154f * unit, h * 0.05f, cx + 164f * unit, h * 0.56f)
                lineTo(cx + 148f * unit, h * 0.72f)
                lineTo(cx - 148f * unit, h * 0.72f)
                close()
            }
            // Outer painted cowl rim visible around dome arch
            drawPath(
                path = outerDomePath,
                brush = Brush.verticalGradient(listOf(primaryColor, darkColor), startY = 0f, endY = h * 0.72f)
            )
            // Thick textured matte-black Unicorn inner hood surrounding the 3 pods (exact photo look!)
            val innerHoodPath = Path().apply {
                moveTo(cx - 156f * unit, h * 0.57f)
                quadraticTo(cx - 144f * unit, h * 0.08f, cx, h * 0.04f)
                quadraticTo(cx + 144f * unit, h * 0.08f, cx + 156f * unit, h * 0.57f)
                lineTo(cx + 124f * unit, h * 0.72f)
                lineTo(cx - 124f * unit, h * 0.72f)
                close()
            }
            drawPath(
                path = innerHoodPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF343942), Color(0xFF1D2026), Color(0xFF14161B)),
                    startY = h * 0.04f,
                    endY = h * 0.72f
                )
            )
            // Subtle molded bevel ridge along top inner dome arch
            val archHighlight = Path().apply {
                moveTo(cx - 146f * unit, h * 0.44f)
                quadraticTo(cx - 126f * unit, h * 0.11f, cx, h * 0.068f)
                quadraticTo(cx + 126f * unit, h * 0.11f, cx + 146f * unit, h * 0.44f)
            }
            drawPath(
                path = archHighlight,
                color = Color(0x44FFFFFF),
                style = Stroke(width = 3f * unit, cap = StrokeCap.Round)
            )

            // --- 4. Console Mounting Plate, Center Ignition Key Cylinder & Golden Wing Badge ---
            val platePath = Path().apply {
                moveTo(cx - 104f * unit, h * 0.44f)
                lineTo(cx + 104f * unit, h * 0.44f)
                lineTo(cx + 84f * unit, h * 0.74f)
                lineTo(cx - 84f * unit, h * 0.74f)
                close()
            }
            drawPath(platePath, Color(0xFF1D2027))

            // Small black rubber Trip Reset Button (between Left Tachometer & Center Speedometer)
            drawCircle(Color(0xFF0E1015), 7.5f * unit, Offset(cx - 46f * unit, h * 0.61f))
            drawCircle(Color(0xFF2D333E), 4.5f * unit, Offset(cx - 46f * unit, h * 0.61f))

            // Center Round Ignition Key Cylinder (OFF / ON / PUSH / LOCK) right below Center Pod!
            val ignCenter = Offset(cx + 2f * unit, h * 0.655f)
            drawCircle(Color(0xFF111318), 21f * unit, ignCenter)
            drawCircle(Color(0xFF4B5563), 19.5f * unit, ignCenter, style = Stroke(width = 2.2f * unit))
            drawCircle(Color(0xFFB8C0CC), 12f * unit, ignCenter)
            drawCircle(Color(0xFF6B7280), 9.5f * unit, ignCenter)
            // Vertical silver key slot (turned to ON position)
            drawLine(
                color = Color(0xFF111827),
                start = Offset(ignCenter.x - 3f * unit, ignCenter.y - 6f * unit),
                end = Offset(ignCenter.x + 3f * unit, ignCenter.y + 6f * unit),
                strokeWidth = 3.2f * unit,
                cap = StrokeCap.Round
            )
            drawIntoCanvas { canvas ->
                monoPaint.textSize = 5.5f * unit
                monoPaint.color = Color(0xFFD1D5DB).toArgb()
                canvas.nativeCanvas.drawText("IGNITION", ignCenter.x, ignCenter.y - 13.5f * unit, monoPaint)
            }

            // Golden Metallic Wing Badge Plaque right below Right Pod (matching real photo!)
            val badgeTopLeft = Offset(cx + 46f * unit, h * 0.61f)
            val badgeSize = Size(28f * unit, 21f * unit)
            drawRoundRect(
                color = Color(0xFF14161B),
                topLeft = badgeTopLeft,
                size = badgeSize,
                cornerRadius = CornerRadius(3f * unit, 3f * unit)
            )
            drawRoundRect(
                color = Color(0xFFD4AF37),
                topLeft = badgeTopLeft,
                size = badgeSize,
                cornerRadius = CornerRadius(3f * unit, 3f * unit),
                style = Stroke(width = 1.6f * unit)
            )
            // Stylized golden wing feathers + HONDA micro-label inside plaque
            for (feather in 0..2) {
                val fy = badgeTopLeft.y + (4.5f + feather * 3.4f) * unit
                drawLine(
                    color = Color(0xFFFFD54F),
                    start = Offset(badgeTopLeft.x + 5f * unit, fy + 1.8f * unit),
                    end = Offset(badgeTopLeft.x + (23f - feather * 2.5f) * unit, fy - 1.2f * unit),
                    strokeWidth = 1.8f * unit,
                    cap = StrokeCap.Round
                )
            }
            drawIntoCanvas { canvas ->
                monoPaint.textSize = 4.6f * unit
                monoPaint.color = Color(0xFFFFD54F).toArgb()
                canvas.nativeCanvas.drawText(
                    "HONDA",
                    badgeTopLeft.x + badgeSize.width * 0.5f,
                    badgeTopLeft.y + badgeSize.height - 2.6f * unit,
                    monoPaint
                )
            }

            // --- 5. ICONIC OVERLAPPING 3-POD ALL-ANALOG CLUSTER (Left & Right behind Center!) ---
            val leftPodCenter = Offset(cx - 90f * unit, h * 0.45f)
            val leftPodR = 48f * unit
            val rightPodCenter = Offset(cx + 90f * unit, h * 0.43f)
            val rightPodR = 49f * unit
            val centerPodCenter = Offset(cx, h * 0.365f)
            val centerPodR = 68f * unit

            // A) LEFT POD: Analog RPM Tachometer (0–10 x1000 r/min + redline 9–10 + gear drum N/1–5)
            drawLeftTachometerPod(
                center = leftPodCenter,
                radius = leftPodR,
                rpm = bike.rpm,
                gear = bike.gear,
                textPaint = textPaint,
                monoPaint = monoPaint
            )

            // B) RIGHT POD: Analog Fuel Gauge (E–F) + Analog Engine Heat (C–H) + 3 Bottom Jewel Lenses (N, ◄►, High-Beam)
            drawRightFuelHeatAndLampsPod(
                center = rightPodCenter,
                radius = rightPodR,
                fuelLevel = bike.fuelLevel,
                engineTempC = bike.engineTempC,
                isNeutral = bike.isNeutral,
                blinkerLit = anyBlinkerLit,
                headlightOn = bike.headlightOn,
                isEngineHot = bike.isEngineHot,
                monoPaint = monoPaint
            )

            // C) CENTER MAIN POD (Drawn LAST so its gleaming metallic bezel overlaps Left & Right pods just like the photo!)
            drawCenterSpeedometerPod(
                center = centerPodCenter,
                radius = centerPodR,
                speedKmh = bike.speedKmh,
                distanceKm = stats.distanceKm,
                textPaint = textPaint,
                monoPaint = monoPaint
            )

            // --- 6. Fuel Tank Top Crest peeking beneath the Triple-Tree ---
            val tankPath = Path().apply {
                moveTo(cx - 132f * unit, h + 6f)
                quadraticTo(cx - 92f * unit, h * 0.84f, cx, h * 0.82f)
                quadraticTo(cx + 92f * unit, h * 0.84f, cx + 132f * unit, h + 6f)
                close()
            }
            drawPath(
                path = tankPath,
                brush = Brush.verticalGradient(listOf(primaryColor, darkColor), startY = h * 0.82f, endY = h)
            )

            // --- 7. Iconic Brushed-Aluminum Triple-Tree Yoke, Chrome Stem Nut & 4-Bolt Handlebar Clamp ---
            val yokePath = Path().apply {
                moveTo(cx - 86f * unit, h * 0.72f)
                lineTo(cx + 86f * unit, h * 0.72f)
                lineTo(cx + 28f * unit, h * 0.96f)
                quadraticTo(cx, h * 1.01f, cx - 28f * unit, h * 0.96f)
                close()
            }
            drawPath(
                path = yokePath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFDDE2E8), Color(0xFFB5BDC7), Color(0xFF8E97A4)),
                    startY = h * 0.72f,
                    endY = h
                )
            )
            drawPath(yokePath, Color(0xFF64748B), style = Stroke(width = 2f * unit))

            // Side Fork Cap Bolts on Yoke
            for (fx in listOf(cx - 66f * unit, cx + 66f * unit)) {
                drawCircle(Color(0xFF94A3B8), 11f * unit, Offset(fx, h * 0.78f))
                drawCircle(Color(0xFFE2E8F0), 8f * unit, Offset(fx, h * 0.78f))
            }

            // Big Gleaming Chrome Steering Stem Dome Nut right in center of Yoke!
            val stemNutCenter = Offset(cx, h * 0.895f)
            drawCircle(Color(0xFF64748B), 17.5f * unit, stemNutCenter)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFD5DCE4), Color(0xFF6B7280)),
                    center = Offset(stemNutCenter.x - 4f * unit, stemNutCenter.y - 4f * unit),
                    radius = 16f * unit
                ),
                radius = 15f * unit,
                center = stemNutCenter
            )

            // --- 8. Shiny Chrome Tubular Handlebar Sweeping Left & Right ---
            val barY = h * 0.78f
            val leftGripOuter = Offset(cx - 194f * unit, barY + 12f * unit)
            val leftGripInner = Offset(cx - 122f * unit, barY + 2f * unit)
            val rightGripInner = Offset(cx + 122f * unit, barY + 2f * unit)
            val rightGripOuter = Offset(cx + 194f * unit, barY + 12f * unit)

            // Chrome handlebar dark underside + bright metallic top sheen
            drawLine(Color(0xFF525A66), leftGripOuter, rightGripOuter, strokeWidth = 22f * unit, cap = StrokeCap.Round)
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF8FAFC), Color(0xFFB8C2CE), Color(0xFF4B5563)),
                    startY = barY - 11f * unit,
                    endY = barY + 14f * unit
                ),
                start = leftGripOuter,
                end = rightGripOuter,
                strokeWidth = 18f * unit,
                cap = StrokeCap.Round
            )
            // Specular white chrome reflection line
            drawLine(
                color = Color(0xCCFFFFFF),
                start = Offset(cx - 140f * unit, barY - 4f * unit),
                end = Offset(cx + 140f * unit, barY - 4f * unit),
                strokeWidth = 3.5f * unit,
                cap = StrokeCap.Round
            )

            // Authentic Brushed-Aluminum 4-Bolt Handlebar Riser Clamp Bridge (exact photo detail!)
            val clampRectTop = barY - 22f * unit
            val clampRectH = 44f * unit
            // Center connecting H-bridge
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFE5E9EE), Color(0xFFBFC6CF), Color(0xFF9AA3AF)),
                    startY = clampRectTop,
                    endY = clampRectTop + clampRectH
                ),
                topLeft = Offset(cx - 56f * unit, clampRectTop + 7f * unit),
                size = Size(112f * unit, 30f * unit),
                cornerRadius = CornerRadius(8f * unit, 8f * unit)
            )
            // Left & Right 2-Bolt Clamp Straps
            for (strapCenterX in listOf(cx - 44f * unit, cx + 44f * unit)) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFF1F5F9), Color(0xFFC4CBD4), Color(0xFF8C95A2)),
                        startY = clampRectTop,
                        endY = clampRectTop + clampRectH
                    ),
                    topLeft = Offset(strapCenterX - 16f * unit, clampRectTop),
                    size = Size(32f * unit, clampRectH),
                    cornerRadius = CornerRadius(7f * unit, 7f * unit)
                )
                drawRoundRect(
                    color = Color(0xFF64748B),
                    topLeft = Offset(strapCenterX - 16f * unit, clampRectTop),
                    size = Size(32f * unit, clampRectH),
                    cornerRadius = CornerRadius(7f * unit, 7f * unit),
                    style = Stroke(width = 1.6f * unit)
                )
                // Top & Bottom Chrome Hex Socket Bolts (4 total bolts!)
                for (boltY in listOf(clampRectTop + 10f * unit, clampRectTop + clampRectH - 10f * unit)) {
                    drawCircle(Color(0xFF64748B), 7f * unit, Offset(strapCenterX, boltY))
                    drawCircle(Color(0xFFF1F5F9), 5.5f * unit, Offset(strapCenterX, boltY))
                    drawCircle(Color(0xFF94A3B8), 2.5f * unit, Offset(strapCenterX, boltY))
                }
            }

            // --- 9. Clutch & Brake Levers, Switchgear Pods, Rubber Grips & Gloved Rider Hands ---
            val brakePull = if (brakeActive) 10f * unit else 0f
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(cx - 108f * unit, barY - 12f * unit),
                end = Offset(cx - 174f * unit, barY - 22f * unit),
                strokeWidth = 6.5f * unit,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(cx + 108f * unit, barY - 12f * unit),
                end = Offset(cx + 174f * unit, barY - 22f * unit + brakePull),
                strokeWidth = 6.5f * unit,
                cap = StrokeCap.Round
            )

            // Rubber Handlebar Grips
            drawLine(Color(0xFF141820), leftGripOuter, leftGripInner, strokeWidth = 24f * unit, cap = StrokeCap.Round)
            drawLine(Color(0xFF141820), rightGripOuter, rightGripInner, strokeWidth = 24f * unit, cap = StrokeCap.Round)

            // Left Switchgear Pod (Indicators + Horn + High-Beam)
            val lPod = Offset(cx - 124f * unit, barY - 15f * unit)
            drawRoundRect(Color(0xFF1A1E26), lPod, Size(28f * unit, 30f * unit), CornerRadius(6f * unit, 6f * unit))
            drawRoundRect(
                color = if (bike.turnIndicator != TurnIndicator.OFF) Color(0xFFFF9800) else Color(0xFF64748B),
                topLeft = Offset(lPod.x + 6f * unit, lPod.y + 5f * unit),
                size = Size(16f * unit, 7f * unit),
                cornerRadius = CornerRadius(3f * unit, 3f * unit)
            )
            drawCircle(
                color = if (hornActive) ControlHornYellow else Color(0xFF94A3B8),
                radius = 5.5f * unit,
                center = Offset(lPod.x + 14f * unit, lPod.y + 21f * unit)
            )

            // Right Switchgear Pod (Red Kill Switch + Starter)
            val rPod = Offset(cx + 96f * unit, barY - 15f * unit)
            drawRoundRect(Color(0xFF1A1E26), rPod, Size(28f * unit, 30f * unit), CornerRadius(6f * unit, 6f * unit))
            drawRoundRect(UnicornImperialRed, Offset(rPod.x + 6f * unit, rPod.y + 5f * unit), Size(16f * unit, 9f * unit), CornerRadius(3f * unit, 3f * unit))
            drawCircle(Color(0xFFE2E8F0), 5f * unit, Offset(rPod.x + 14f * unit, rPod.y + 21f * unit))

            // Both Gloved Rider Hands gripping the left & right handles!
            drawRiderGlovedHand(
                isRight = false,
                gripCenter = Offset((leftGripOuter.x + leftGripInner.x) * 0.5f, (leftGripOuter.y + leftGripInner.y) * 0.5f),
                forearmExit = Offset(cx - 182f * unit, h + 16f * unit),
                unit = unit,
                isTwistingThrottle = false,
                isPullingLever = false,
                thumbReachingSwitch = hornActive || bike.turnIndicator != TurnIndicator.OFF
            )
            drawRiderGlovedHand(
                isRight = true,
                gripCenter = Offset((rightGripOuter.x + rightGripInner.x) * 0.5f, (rightGripOuter.y + rightGripInner.y) * 0.5f),
                forearmExit = Offset(cx + 182f * unit, h + 16f * unit),
                unit = unit,
                isTwistingThrottle = throttleActive,
                isPullingLever = brakeActive,
                thumbReachingSwitch = false
            )
            }
        }
    }
}

/**
 * LEFT POD: Authentic Honda Unicorn Analog RPM Tachometer (0–10 x1000 r/min) with redline 9–10,
 * orange-red sweeping needle, and a classic mechanical gear drum window (N, 1–5).
 */
private fun DrawScope.drawLeftTachometerPod(
    center: Offset,
    radius: Float,
    rpm: Float,
    gear: Int,
    textPaint: Paint,
    monoPaint: Paint
) {
    // Deep cylindrical outer chrome/silver tunnel bezel
    drawPodTunnelBezel(center, radius)

    val dialR = radius * 0.84f
    // Dark charcoal tachometer dial face
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF393E47), Color(0xFF20242B), Color(0xFF14171D)),
            center = center,
            radius = dialR
        ),
        radius = dialR,
        center = center
    )

    // 0..10 RPM ticks (start 125° bottom-left, sweep 250° clockwise up to 15°)
    val startDeg = 128f
    val sweepDeg = 248f
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        textPaint.textSize = dialR * 0.21f
        for (i in 0..10) {
            val frac = i / 10f
            val deg = startDeg + frac * sweepDeg
            val rad = deg * (PI / 180.0)
            val isRedline = i >= 9
            val tickColor = if (isRedline) Color(0xFFEF4444) else Color(0xFFE5E7EB)
            drawLine(
                color = tickColor,
                start = Offset(center.x + cos(rad).toFloat() * dialR * 0.77f, center.y + sin(rad).toFloat() * dialR * 0.77f),
                end = Offset(center.x + cos(rad).toFloat() * dialR * 0.94f, center.y + sin(rad).toFloat() * dialR * 0.94f),
                strokeWidth = if (isRedline) 3f else 2f,
                cap = StrokeCap.Round
            )
            // Numerals 0..10
            val numR = dialR * 0.59f
            textPaint.color = tickColor.toArgb()
            nc.drawText(
                "$i",
                center.x + cos(rad).toFloat() * numR,
                center.y + sin(rad).toFloat() * numR + textPaint.textSize * 0.34f,
                textPaint
            )
        }

        // "x1000 r/min" legend at bottom-right just like real Unicorn
        monoPaint.textSize = dialR * 0.145f
        monoPaint.color = Color(0xFFD1D5DB).toArgb()
        nc.drawText("x1000", center.x + dialR * 0.34f, center.y + dialR * 0.34f, monoPaint)
        monoPaint.textSize = dialR * 0.125f
        nc.drawText("r/min", center.x + dialR * 0.34f, center.y + dialR * 0.49f, monoPaint)

        // Small classic mechanical Gear Drum Window (N / 1..5) tucked neatly at bottom of tach
        val gearBoxW = dialR * 0.46f
        val gearBoxH = dialR * 0.34f
        val gx = center.x - gearBoxW * 0.5f
        val gy = center.y + dialR * 0.44f
        drawRoundRect(Color(0xFF0A0C10), Offset(gx, gy), Size(gearBoxW, gearBoxH), CornerRadius(3f, 3f))
        drawRoundRect(
            color = if (gear == 0) ControlGasGreen else CharminarGold,
            topLeft = Offset(gx, gy),
            size = Size(gearBoxW, gearBoxH),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(width = 1.4f)
        )
        monoPaint.textSize = dialR * 0.25f
        monoPaint.color = (if (gear == 0) ControlGasGreen else CharminarGold).toArgb()
        nc.drawText(if (gear == 0) "N" else "$gear", center.x, gy + gearBoxH * 0.78f, monoPaint)
    }

    // Sweeping Coral-Orange Analog RPM Needle
    val rpmFrac = ((rpm - 800f) / 9200f).coerceIn(0f, 1f)
    val needleRad = (startDeg + rpmFrac * sweepDeg) * (PI / 180.0)
    drawAnalogOrangeNeedle(center, dialR * 0.78f, needleRad)
}

/**
 * CENTER MAIN POD (Largest, overlapping Left & Right pods):
 * Brushed silver-grey metallic Honda Unicorn Analog Speedometer (0–160 km/h),
 * upper mechanical rolling total odometer drum, lower trip meter drum, and vivid orange needle.
 */
private fun DrawScope.drawCenterSpeedometerPod(
    center: Offset,
    radius: Float,
    speedKmh: Float,
    distanceKm: Float,
    textPaint: Paint,
    monoPaint: Paint
) {
    drawPodTunnelBezel(center, radius)

    val dialR = radius * 0.85f
    // Signature Honda Unicorn Brushed Metallic Silver-Grey Dial Face!
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFC5CBD2), Color(0xFFA0A7B0), Color(0xFF7B828C)),
            center = Offset(center.x, center.y - dialR * 0.1f),
            radius = dialR * 1.05f
        ),
        radius = dialR,
        center = center
    )
    // Inner dark contrast track ring
    drawCircle(
        color = Color(0xFF474E59),
        radius = dialR * 0.94f,
        center = center,
        style = Stroke(width = dialR * 0.08f)
    )

    val startDeg = 135f
    val sweepDeg = 265f
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        // 0..160 km/h ticks (every 10 km/h = 17 ticks, major every 20 km/h)
        for (t in 0..16) {
            val frac = t / 16f
            val deg = startDeg + frac * sweepDeg
            val rad = deg * (PI / 180.0)
            val isMajor = t % 2 == 0
            val innerR = dialR * if (isMajor) 0.78f else 0.85f
            val outerR = dialR * 0.96f
            drawLine(
                color = Color(0xFFF8FAFC),
                start = Offset(center.x + cos(rad).toFloat() * innerR, center.y + sin(rad).toFloat() * innerR),
                end = Offset(center.x + cos(rad).toFloat() * outerR, center.y + sin(rad).toFloat() * outerR),
                strokeWidth = if (isMajor) 2.8f else 1.5f,
                cap = StrokeCap.Round
            )
            if (isMajor && t > 0) {
                val labelR = dialR * 0.62f
                textPaint.textSize = dialR * 0.165f
                textPaint.color = Color(0xFF1F242D).toArgb()
                val tx = center.x + cos(rad).toFloat() * labelR
                val ty = center.y + sin(rad).toFloat() * labelR + textPaint.textSize * 0.35f
                nc.drawText("${t * 10}", tx + 1f, ty + 1f, textPaint)
                textPaint.color = Color(0xFFFFFFFF).toArgb()
                nc.drawText("${t * 10}", tx, ty, textPaint)
            }
        }

        // Upper Mechanical Rolling Drum Total Odometer (e.g. 78330 km — exact Unicorn placement!)
        val odoW = dialR * 0.78f
        val odoH = dialR * 0.21f
        val odoTop = center.y - dialR * 0.34f
        drawRoundRect(Color(0xFF111318), Offset(center.x - odoW * 0.5f, odoTop), Size(odoW, odoH), CornerRadius(3f, 3f))
        val totalKm = 78330 + distanceKm.toInt()
        monoPaint.textSize = dialR * 0.165f
        monoPaint.color = Color(0xFFF1F5F9).toArgb()
        nc.drawText(String.format(Locale.US, "%05d", totalKm), center.x, odoTop + odoH * 0.78f, monoPaint)

        // Small "km" right below total odometer
        monoPaint.textSize = dialR * 0.115f
        monoPaint.color = Color(0xFF1E242E).toArgb()
        nc.drawText("km", center.x + dialR * 0.26f, odoTop + odoH + dialR * 0.12f, monoPaint)

        // Lower Mechanical Rolling Drum Trip Meter (4 drums, last tenths drum white!)
        val tripW = dialR * 0.66f
        val tripH = dialR * 0.20f
        val tripTop = center.y + dialR * 0.24f
        drawRoundRect(Color(0xFF1A1D24), Offset(center.x - tripW * 0.5f, tripTop), Size(tripW, tripH), CornerRadius(3f, 3f))
        // White tenths drum on the right side just like real Honda Unicorn!
        drawRoundRect(
            color = Color(0xFFE5E7EB),
            topLeft = Offset(center.x + tripW * 0.24f, tripTop + 1.5f),
            size = Size(tripW * 0.24f, tripH - 3f),
            cornerRadius = CornerRadius(2f, 2f)
        )
        val tripWhole = distanceKm.toInt() % 1000
        val tripTenths = ((distanceKm * 10f).toInt()) % 10
        monoPaint.textSize = dialR * 0.155f
        monoPaint.color = Color(0xFFF8FAFC).toArgb()
        nc.drawText(String.format(Locale.US, "%03d", tripWhole), center.x - tripW * 0.12f, tripTop + tripH * 0.77f, monoPaint)
        monoPaint.color = Color(0xFF111827).toArgb()
        nc.drawText("$tripTenths", center.x + tripW * 0.36f, tripTop + tripH * 0.77f, monoPaint)

        // "km/h" label at bottom center just like the photo!
        textPaint.textSize = dialR * 0.16f
        textPaint.color = Color(0xFFFFFFFF).toArgb()
        nc.drawText("km/h", center.x, center.y + dialR * 0.66f, textPaint)
    }

    // Vivid Coral-Orange Sweeping Analog Speedometer Needle (0–160 km/h)
    val speedFrac = (speedKmh.coerceIn(0f, 160f) / 160f)
    val needleRad = (startDeg + speedFrac * sweepDeg) * (PI / 180.0)
    drawAnalogOrangeNeedle(center, dialR * 0.82f, needleRad)
}

/**
 * RIGHT POD: Exact Honda Unicorn layout —
 * Top half: Analog Fuel Gauge (E — Fuel Icon — F) with orange needle + Engine Heat (C–H) mini analog needle
 * Right side: Engine Heat / Check warning symbol
 * Bottom arc inside pod: 3 round incandescent jewel lenses:
 *   [Left = Green Neutral N]  [Center = Green Turn Blinkers ◄►]  [Right = Blue High-Beam]
 */
private fun DrawScope.drawRightFuelHeatAndLampsPod(
    center: Offset,
    radius: Float,
    fuelLevel: Float,
    engineTempC: Float,
    isNeutral: Boolean,
    blinkerLit: Boolean,
    headlightOn: Boolean,
    isEngineHot: Boolean,
    monoPaint: Paint
) {
    drawPodTunnelBezel(center, radius)

    val dialR = radius * 0.84f
    // Warm silver-charcoal metallic face matching photo's right pod
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF6B7078), Color(0xFF42474F), Color(0xFF282C33)),
            center = center,
            radius = dialR
        ),
        radius = dialR,
        center = center
    )

    // --- TOP ARC: ANALOG FUEL GAUGE (E -> F) ---
    val fuelPivot = Offset(center.x + dialR * 0.04f, center.y + dialR * 0.04f)
    val fuelArcR = dialR * 0.74f
    // Red reserve zone at E (215°..238°) + Crisp white arc to F (240°..318°)
    drawArc(
        color = ControlBrakeRed,
        startAngle = 215f,
        sweepAngle = 24f,
        useCenter = false,
        topLeft = Offset(fuelPivot.x - fuelArcR, fuelPivot.y - fuelArcR),
        size = Size(fuelArcR * 2f, fuelArcR * 2f),
        style = Stroke(width = 3.6f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xFFF1F5F9),
        startAngle = 242f,
        sweepAngle = 76f,
        useCenter = false,
        topLeft = Offset(fuelPivot.x - fuelArcR, fuelPivot.y - fuelArcR),
        size = Size(fuelArcR * 2f, fuelArcR * 2f),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round)
    )
    // Fuel ticks
    for (t in 0..4) {
        val rad = (215f + t * 25.7f) * (PI / 180.0)
        drawLine(
            color = if (t == 0) ControlBrakeRed else Color.White,
            start = Offset(fuelPivot.x + cos(rad).toFloat() * fuelArcR * 0.80f, fuelPivot.y + sin(rad).toFloat() * fuelArcR * 0.80f),
            end = Offset(fuelPivot.x + cos(rad).toFloat() * fuelArcR * 1.02f, fuelPivot.y + sin(rad).toFloat() * fuelArcR * 1.02f),
            strokeWidth = 2f
        )
    }
    // Sweeping Orange-Red Analog Fuel Needle
    val fuelRad = (215f + fuelLevel.coerceIn(0f, 1f) * 103f) * (PI / 180.0)
    drawLine(
        color = Color(0xFFFF5A36),
        start = fuelPivot,
        end = Offset(fuelPivot.x + cos(fuelRad).toFloat() * (fuelArcR * 0.88f), fuelPivot.y + sin(fuelRad).toFloat() * (fuelArcR * 0.88f)),
        strokeWidth = 3.8f,
        cap = StrokeCap.Round
    )
    drawCircle(Color(0xFF1F242D), 5f, fuelPivot)

    // --- RIGHT SIDE MINI ANALOG ENGINE HEAT GAUGE (C–H) ---
    val heatCenter = Offset(center.x + dialR * 0.54f, center.y - dialR * 0.04f)
    val heatR = dialR * 0.24f
    val tempFrac = ((engineTempC - 55f) / 60f).coerceIn(0f, 1f)
    drawArc(
        color = HussainSagarTeal,
        startAngle = 140f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(heatCenter.x - heatR, heatCenter.y - heatR),
        size = Size(heatR * 2f, heatR * 2f),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round)
    )
    drawArc(
        color = ControlBrakeRed,
        startAngle = 215f,
        sweepAngle = 75f,
        useCenter = false,
        topLeft = Offset(heatCenter.x - heatR, heatCenter.y - heatR),
        size = Size(heatR * 2f, heatR * 2f),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round)
    )
    val heatRad = (140f + tempFrac * 150f) * (PI / 180.0)
    drawLine(
        color = if (isEngineHot) ControlBrakeRed else CharminarGold,
        start = heatCenter,
        end = Offset(heatCenter.x + cos(heatRad).toFloat() * (heatR * 0.92f), heatCenter.y + sin(heatRad).toFloat() * (heatR * 0.92f)),
        strokeWidth = 2.5f,
        cap = StrokeCap.Round
    )
    drawCircle(if (isEngineHot) ControlBrakeRed else Color(0xFFCBD5E1), 2.8f, heatCenter)

    // --- BOTTOM ARC INSIDE RIGHT POD: 3 Authentic Circular Jewel Indicator Lenses! ---
    val lensR = dialR * 0.19f
    val neutralPos = Offset(center.x - dialR * 0.44f, center.y + dialR * 0.44f)
    val blinkerPos = Offset(center.x + dialR * 0.02f, center.y + dialR * 0.62f)
    val beamPos = Offset(center.x + dialR * 0.48f, center.y + dialR * 0.44f)

    // 1. Neutral (N) Green Jewel Lens
    drawPodJewelLens(neutralPos, lensR, isNeutral, ControlGasGreen, Color(0xFF47524A))
    // 2. Turn Signal (◄ ►) Green Jewel Lens
    drawPodJewelLens(blinkerPos, lensR, blinkerLit, ControlGasGreen, Color(0xFF47524A))
    // 3. High-Beam Blue Jewel Lens
    drawPodJewelLens(beamPos, lensR, headlightOn, ControlHeadlightCyan, Color(0xFF464D59))

    // Labels: E, F, C/H, N, ◄►, Beam
    drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        monoPaint.textSize = dialR * 0.18f
        monoPaint.color = ControlBrakeRed.toArgb()
        nc.drawText("E", center.x - dialR * 0.42f, center.y - dialR * 0.14f, monoPaint)
        monoPaint.color = Color.White.toArgb()
        nc.drawText("F", center.x + dialR * 0.24f, center.y - dialR * 0.22f, monoPaint)

        // Crisp miniature fuel pump icon centered between E and F (matching real Unicorn photo)
        val pumpX = center.x - dialR * 0.12f
        val pumpY = center.y - dialR * 0.44f
        drawRoundRect(
            color = Color(0xFFF1F5F9),
            topLeft = Offset(pumpX, pumpY),
            size = Size(dialR * 0.14f, dialR * 0.19f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
        drawRect(
            color = Color(0xFF282C33),
            topLeft = Offset(pumpX + dialR * 0.025f, pumpY + dialR * 0.025f),
            size = Size(dialR * 0.09f, dialR * 0.07f)
        )
        drawLine(
            color = Color(0xFFF1F5F9),
            start = Offset(pumpX + dialR * 0.15f, pumpY + dialR * 0.04f),
            end = Offset(pumpX + dialR * 0.21f, pumpY + dialR * 0.15f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round
        )

        monoPaint.textSize = dialR * 0.10f
        monoPaint.color = if (isEngineHot) ControlBrakeRed.toArgb() else Color(0xFFE2E8F0).toArgb()
        nc.drawText("H", heatCenter.x + heatR * 0.6f, heatCenter.y - heatR * 0.7f, monoPaint)
        monoPaint.color = HussainSagarTeal.toArgb()
        nc.drawText("C", heatCenter.x - heatR * 0.7f, heatCenter.y + heatR * 1.15f, monoPaint)

        // Lens icons
        monoPaint.textSize = lensR * 1.25f
        monoPaint.color = if (isNeutral) Color(0xFF042611).toArgb() else Color(0xFF9CA3AF).toArgb()
        nc.drawText("N", neutralPos.x, neutralPos.y + lensR * 0.42f, monoPaint)

        monoPaint.textSize = lensR * 0.92f
        monoPaint.color = if (blinkerLit) Color(0xFF042611).toArgb() else Color(0xFF9CA3AF).toArgb()
        nc.drawText("◄►", blinkerPos.x, blinkerPos.y + lensR * 0.34f, monoPaint)

        monoPaint.textSize = lensR * 1.05f
        monoPaint.color = if (headlightOn) Color(0xFF06202C).toArgb() else Color(0xFF9CA3AF).toArgb()
        nc.drawText("≡D", beamPos.x, beamPos.y + lensR * 0.38f, monoPaint)
    }
}

private fun DrawScope.drawPodTunnelBezel(center: Offset, radius: Float) {
    // Drop shadow behind overlapping pod
    drawCircle(Color(0x88000000), radius * 1.04f, Offset(center.x, center.y + 3f))
    // Outer metallic satin chrome ring
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFF1F5F9), Color(0xFF94A3B8), Color(0xFF475569), Color(0xFFE2E8F0)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        radius = radius,
        center = center
    )
    // Deep recessed dark metallic tunnel wall
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF0B0D12), Color(0xFF282D36)),
            center = center,
            radius = radius * 0.95f
        ),
        radius = radius * 0.94f,
        center = center
    )
}

private fun DrawScope.drawAnalogOrangeNeedle(center: Offset, length: Float, angleRad: Double) {
    val tip = Offset(center.x + cos(angleRad).toFloat() * length, center.y + sin(angleRad).toFloat() * length)
    val tail = Offset(center.x - cos(angleRad).toFloat() * (length * 0.22f), center.y - sin(angleRad).toFloat() * (length * 0.22f))
    // Subtle drop shadow + signature Honda Unicorn coral-orange needle
    drawLine(Color(0x55000000), Offset(tail.x + 1.5f, tail.y + 2f), Offset(tip.x + 1.5f, tip.y + 2f), strokeWidth = 5.5f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF5A36), tail, tip, strokeWidth = 4.6f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF9E80), tail, tip, strokeWidth = 1.6f, cap = StrokeCap.Round)
    // Dark matte center cap
    drawCircle(Color(0xFF1F242D), length * 0.14f, center)
    drawCircle(Color(0xFF4B5563), length * 0.06f, center)
}

private fun DrawScope.drawPodJewelLens(
    center: Offset,
    radius: Float,
    isLit: Boolean,
    litColor: Color,
    dimColor: Color
) {
    if (isLit) {
        drawCircle(litColor.copy(alpha = 0.45f), radius * 1.5f, center)
    }
    drawCircle(if (isLit) litColor else dimColor, radius, center)
    drawCircle(
        color = if (isLit) Color.White.copy(alpha = 0.85f) else Color(0xFF94A3B8),
        radius = radius,
        center = center,
        style = Stroke(width = 1.5f)
    )
}

private fun DrawScope.drawDomeBlinker(
    base: Offset,
    tip: Offset,
    unit: Float,
    isLit: Boolean
) {
    drawLine(Color(0xFF1B1F28), base, tip, strokeWidth = 9f * unit, cap = StrokeCap.Round)
    if (isLit) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xDDFFAB00), Color(0x66FF9100), Color.Transparent),
                center = tip,
                radius = 34f * unit
            ),
            radius = 34f * unit,
            center = tip
        )
    }
    drawOval(Color(0xFF1F2430), Offset(tip.x - 14f * unit, tip.y - 10f * unit), Size(28f * unit, 20f * unit))
    drawOval(
        color = if (isLit) Color(0xFFFFD600) else Color(0xFFB45309),
        topLeft = Offset(tip.x - 11.5f * unit, tip.y - 7.5f * unit),
        size = Size(23f * unit, 15f * unit)
    )
}

private fun DrawScope.drawRiderGlovedHand(
    isRight: Boolean,
    gripCenter: Offset,
    forearmExit: Offset,
    unit: Float,
    isTwistingThrottle: Boolean,
    isPullingLever: Boolean,
    thumbReachingSwitch: Boolean
) {
    val dir = if (isRight) 1f else -1f
    val wristShiftY = if (isTwistingThrottle) 6f * unit else 0f
    val wristCenter = Offset(gripCenter.x - dir * 5f * unit, gripCenter.y + 22f * unit + wristShiftY)

    // Sporty Kid Rider Jacket Sleeve
    drawLine(Color(0xFF0284C7), forearmExit, wristCenter, strokeWidth = 30f * unit, cap = StrokeCap.Round)
    drawLine(
        Color(0xFFE0F2FE),
        Offset(forearmExit.x + dir * 6f * unit, forearmExit.y),
        Offset(wristCenter.x + dir * 5f * unit, wristCenter.y),
        strokeWidth = 4.5f * unit,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        Color(0xFF0F172A),
        Offset(wristCenter.x - 18f * unit, wristCenter.y - 7f * unit),
        Size(36f * unit, 16f * unit),
        CornerRadius(7f * unit, 7f * unit)
    )

    val handCenter = Offset(gripCenter.x, gripCenter.y + 3f * unit + wristShiftY * 0.5f)
    drawRoundRect(
        Color(0xFF1E293B),
        Offset(handCenter.x - 24f * unit, handCenter.y - 14f * unit),
        Size(48f * unit, 30f * unit),
        CornerRadius(12f * unit, 12f * unit)
    )
    drawRoundRect(
        Color(0xFFD91E2A),
        Offset(handCenter.x - 18f * unit, handCenter.y - 11f * unit),
        Size(36f * unit, 8f * unit),
        CornerRadius(4f * unit, 4f * unit)
    )
    for (f in 0 until 4) {
        val fx = handCenter.x - 16f * unit + f * 10.5f * unit
        val reachesBrake = isRight && isPullingLever && f <= 1
        val fingerTopY = if (reachesBrake) handCenter.y - 26f * unit else handCenter.y - 18f * unit
        val fingerH = if (reachesBrake) 19f * unit else 12f * unit
        drawRoundRect(
            Color(0xFF334155),
            Offset(fx - 4.2f * unit, fingerTopY),
            Size(8.4f * unit, fingerH),
            CornerRadius(4f * unit, 4f * unit)
        )
    }
    val thumbEnd = Offset(
        handCenter.x - dir * (if (thumbReachingSwitch) 33f else 24f) * unit,
        handCenter.y - (if (thumbReachingSwitch) 9f else 2f) * unit
    )
    drawLine(
        Color(0xFF334155),
        Offset(handCenter.x - dir * 15f * unit, handCenter.y + 5f * unit),
        thumbEnd,
        strokeWidth = 9.5f * unit,
        cap = StrokeCap.Round
    )
}
