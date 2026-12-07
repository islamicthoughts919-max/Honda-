package com.example.ui.game.renderer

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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.domain.model.BikeColor
import com.example.domain.model.BikeState
import com.example.domain.model.HelmetStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a stylized console-grade Honda Unicorn 160 motorcycle with animated suspension,
 * spinning alloy wheels, chrome exhaust, glowing LED headlight beam, brake light,
 * and a cheerful kid rider wearing a customizable helmet and fluttering scarf.
 */
object UnicornBikeRenderer {

    fun DrawScope.drawUnicornBike(
        anchorX: Float,
        groundY: Float,
        scale: Float,
        bike: BikeState,
        bikeColor: BikeColor,
        helmetStyle: HelmetStyle,
        isEvening: Boolean,
        elapsedSec: Float
    ) {
        val primaryColor = Color(bikeColor.primaryArgb)
        val darkColor = Color(bikeColor.darkShadeArgb)
        val stripeColor = Color(bikeColor.stripeArgb)

        // Pivot around rear wheel contact area for realistic wheelie & pitch rotation
        val wheelRadius = 26f * scale
        val wheelBase = 114f * scale
        val rearWheelX = anchorX - wheelBase * 0.42f
        val rearWheelY = groundY - wheelRadius + bike.rearSuspension * 7f * scale

        // Ground shadow directly beneath the bike
        val shadowWidth = (156f * scale) * (1f - (bike.altitudeY * 0.08f).coerceIn(0f, 0.35f))
        drawOval(
            color = Color(0x550D1020),
            topLeft = Offset(anchorX - shadowWidth * 0.5f, groundY - 7f * scale),
            size = Size(shadowWidth, 14f * scale)
        )

        withTransform({
            rotate(degrees = -bike.pitchDeg, pivot = Offset(rearWheelX, rearWheelY))
        }) {
            val frontWheelX = rearWheelX + wheelBase
            val frontWheelY = rearWheelY - (bike.rearSuspension - bike.frontSuspension) * 6f * scale
            val chassisDipY = (bike.rearSuspension * 0.55f + bike.frontSuspension * 0.45f) * 9f * scale

            // 1. Headlight Beam Cone (when headlight is on or evening mode)
            if (bike.headlightOn || isEvening) {
                val beamOrigin = Offset(frontWheelX + 2f * scale, frontWheelY - 62f * scale + chassisDipY)
                val beamPath = Path().apply {
                    moveTo(beamOrigin.x, beamOrigin.y)
                    lineTo(beamOrigin.x + 260f * scale, beamOrigin.y - 36f * scale)
                    lineTo(beamOrigin.x + 260f * scale, beamOrigin.y + 68f * scale)
                    close()
                }
                drawPath(
                    path = beamPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(if (isEvening) 0xAAFFF59D else 0x66FFF9C4),
                            Color(0x00FFF9C4)
                        ),
                        startX = beamOrigin.x,
                        endX = beamOrigin.x + 260f * scale
                    )
                )
            }

            // 2. Exhaust Puffs / Irani Chai Turbo Flame
            drawExhaustEffects(
                exhaustTip = Offset(rearWheelX - 28f * scale, rearWheelY - 12f * scale + chassisDipY),
                scale = scale,
                bike = bike,
                elapsedSec = elapsedSec
            )

            // 3. Rear & Front Alloy Wheels
            drawAlloyWheel(
                center = Offset(rearWheelX, rearWheelY),
                radius = wheelRadius,
                rotationRad = bike.wheelRotationRad,
                hasDiscBrake = false
            )
            drawAlloyWheel(
                center = Offset(frontWheelX, frontWheelY),
                radius = wheelRadius,
                rotationRad = bike.wheelRotationRad,
                hasDiscBrake = true
            )

            // 4. Rear Swingarm & Mono-Shock Suspension (Signature Unicorn feature!)
            val swingPivot = Offset(rearWheelX + 44f * scale, rearWheelY - 8f * scale + chassisDipY)
            drawLine(
                color = Color(0xFF475569),
                start = Offset(rearWheelX, rearWheelY),
                end = swingPivot,
                strokeWidth = 7f * scale,
                cap = StrokeCap.Round
            )
            // Red mono-shock spring coil
            drawLine(
                color = Color(0xFFFF3D00),
                start = Offset(rearWheelX + 26f * scale, rearWheelY - 12f * scale + chassisDipY),
                end = Offset(rearWheelX + 36f * scale, rearWheelY - 38f * scale + chassisDipY),
                strokeWidth = 6f * scale,
                cap = StrokeCap.Round
            )

            // 5. Air-cooled 162.7cc Engine Block & Crankcase
            val engineTopLeft = Offset(rearWheelX + 36f * scale, rearWheelY - 40f * scale + chassisDipY)
            drawRoundRect(
                color = Color(0xFF2B3242),
                topLeft = engineTopLeft,
                size = Size(38f * scale, 34f * scale),
                cornerRadius = CornerRadius(7f * scale, 7f * scale)
            )
            // Cooling fins
            for (fin in 0 until 4) {
                val fy = engineTopLeft.y + (6f + fin * 5.2f) * scale
                drawLine(
                    color = Color(0xFF94A3B8),
                    start = Offset(engineTopLeft.x + 6f * scale, fy),
                    end = Offset(engineTopLeft.x + 32f * scale, fy),
                    strokeWidth = 2f * scale
                )
            }
            // Silver clutch cover emblem
            drawCircle(
                color = Color(0xFFCBD5E1),
                radius = 9f * scale,
                center = Offset(engineTopLeft.x + 18f * scale, engineTopLeft.y + 24f * scale)
            )
            drawCircle(
                color = Color(0xFF475569),
                radius = 4f * scale,
                center = Offset(engineTopLeft.x + 18f * scale, engineTopLeft.y + 24f * scale)
            )

            // 6. Iconic Gleaming Chrome Muffler / Exhaust Pipe
            val exhaustPath = Path().apply {
                moveTo(engineTopLeft.x + 32f * scale, engineTopLeft.y + 22f * scale)
                lineTo(rearWheelX + 24f * scale, rearWheelY + 2f * scale + chassisDipY)
                lineTo(rearWheelX - 28f * scale, rearWheelY - 14f * scale + chassisDipY)
                lineTo(rearWheelX - 24f * scale, rearWheelY - 24f * scale + chassisDipY)
                lineTo(rearWheelX + 22f * scale, rearWheelY - 6f * scale + chassisDipY)
                close()
            }
            drawPath(
                path = exhaustPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF334155)),
                    startY = rearWheelY - 26f * scale,
                    endY = rearWheelY + 4f * scale
                )
            )
            // Chrome heat shield highlight
            drawLine(
                color = Color(0xFFFFFFFF),
                start = Offset(rearWheelX - 20f * scale, rearWheelY - 17f * scale + chassisDipY),
                end = Offset(rearWheelX + 14f * scale, rearWheelY - 6f * scale + chassisDipY),
                strokeWidth = 2.8f * scale,
                cap = StrokeCap.Round
            )

            // 7. Telescopic Front Fork & Front Mudguard
            val forkTop = Offset(frontWheelX - 18f * scale, frontWheelY - 64f * scale + chassisDipY)
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(frontWheelX, frontWheelY),
                end = forkTop,
                strokeWidth = 6.5f * scale,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(frontWheelX, frontWheelY),
                end = Offset(
                    frontWheelX - 8f * scale,
                    frontWheelY - 28f * scale + chassisDipY * 0.4f
                ),
                strokeWidth = 8.5f * scale,
                cap = StrokeCap.Round
            )
            // Painted front mudguard hugging front wheel
            drawArc(
                color = primaryColor,
                startAngle = 205f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = Offset(frontWheelX - wheelRadius - 5f * scale, frontWheelY - wheelRadius - 5f * scale),
                size = Size((wheelRadius + 5f * scale) * 2f, (wheelRadius + 5f * scale) * 2f),
                style = Stroke(width = 7f * scale, cap = StrokeCap.Round)
            )

            // 8. Rear Tail Cowl, Telangana Plate & Brake Light
            val tailPath = Path().apply {
                moveTo(rearWheelX - 24f * scale, rearWheelY - 46f * scale + chassisDipY)
                lineTo(rearWheelX + 26f * scale, rearWheelY - 48f * scale + chassisDipY)
                lineTo(rearWheelX + 34f * scale, rearWheelY - 30f * scale + chassisDipY)
                lineTo(rearWheelX - 10f * scale, rearWheelY - 34f * scale + chassisDipY)
                close()
            }
            drawPath(path = tailPath, color = primaryColor)
            // Chrome pillion grab rail
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(rearWheelX - 26f * scale, rearWheelY - 48f * scale + chassisDipY),
                end = Offset(rearWheelX - 6f * scale, rearWheelY - 52f * scale + chassisDipY),
                strokeWidth = 4.5f * scale,
                cap = StrokeCap.Round
            )
            // Rear brake tail-light (bright red glow when braking)
            val tailLightCenter = Offset(rearWheelX - 22f * scale, rearWheelY - 40f * scale + chassisDipY)
            if (bike.brakeLightOn) {
                drawCircle(
                    color = Color(0x88FF1744),
                    radius = 14f * scale,
                    center = tailLightCenter
                )
            }
            drawCircle(
                color = if (bike.brakeLightOn) Color(0xFFFF1744) else Color(0xFF991B1B),
                radius = 5.5f * scale,
                center = tailLightCenter
            )

            // 9. Long Comfortable Single-Piece Unicorn Seat
            val seatPath = Path().apply {
                moveTo(rearWheelX - 16f * scale, rearWheelY - 48f * scale + chassisDipY)
                quadraticTo(
                    rearWheelX + 16f * scale,
                    rearWheelY - 55f * scale + chassisDipY,
                    rearWheelX + 46f * scale,
                    rearWheelY - 45f * scale + chassisDipY
                )
                lineTo(rearWheelX + 42f * scale, rearWheelY - 36f * scale + chassisDipY)
                lineTo(rearWheelX - 12f * scale, rearWheelY - 40f * scale + chassisDipY)
                close()
            }
            drawPath(path = seatPath, color = Color(0xFF1F2430))

            // 10. Signature Sculpted Honda Unicorn Fuel Tank + Wing Graphic
            val tankPath = Path().apply {
                moveTo(rearWheelX + 42f * scale, rearWheelY - 43f * scale + chassisDipY)
                quadraticTo(
                    rearWheelX + 64f * scale,
                    rearWheelY - 72f * scale + chassisDipY,
                    rearWheelX + 94f * scale,
                    rearWheelY - 58f * scale + chassisDipY
                )
                lineTo(rearWheelX + 86f * scale, rearWheelY - 36f * scale + chassisDipY)
                lineTo(rearWheelX + 44f * scale, rearWheelY - 36f * scale + chassisDipY)
                close()
            }
            drawPath(
                path = tankPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor, darkColor),
                    startY = rearWheelY - 72f * scale + chassisDipY,
                    endY = rearWheelY - 34f * scale + chassisDipY
                )
            )
            // Glossy specular tank highlight & racing stripe
            drawLine(
                color = stripeColor,
                start = Offset(rearWheelX + 52f * scale, rearWheelY - 47f * scale + chassisDipY),
                end = Offset(rearWheelX + 86f * scale, rearWheelY - 53f * scale + chassisDipY),
                strokeWidth = 4.2f * scale,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0x88FFFFFF),
                start = Offset(rearWheelX + 56f * scale, rearWheelY - 57f * scale + chassisDipY),
                end = Offset(rearWheelX + 82f * scale, rearWheelY - 60f * scale + chassisDipY),
                strokeWidth = 2.8f * scale,
                cap = StrokeCap.Round
            )

            // 11. Front Headlamp Cowl, Windscreen Visor & Handlebar
            val cowlPath = Path().apply {
                moveTo(forkTop.x - 8f * scale, forkTop.y - 10f * scale)
                lineTo(forkTop.x + 18f * scale, forkTop.y - 4f * scale)
                lineTo(forkTop.x + 22f * scale, forkTop.y + 16f * scale)
                lineTo(forkTop.x - 4f * scale, forkTop.y + 14f * scale)
                close()
            }
            drawPath(path = cowlPath, color = primaryColor)
            // Tinted visor
            val visorPath = Path().apply {
                moveTo(forkTop.x - 10f * scale, forkTop.y - 10f * scale)
                lineTo(forkTop.x + 4f * scale, forkTop.y - 24f * scale)
                lineTo(forkTop.x + 16f * scale, forkTop.y - 6f * scale)
                close()
            }
            drawPath(path = visorPath, color = Color(0xFF1E293B))
            // Bright LED headlight lens
            drawOval(
                color = if (bike.headlightOn || isEvening) Color(0xFFFFFDE7) else Color(0xFFE2E8F0),
                topLeft = Offset(forkTop.x + 13f * scale, forkTop.y - 1f * scale),
                size = Size(11f * scale, 15f * scale)
            )
            // Handlebar grip
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(forkTop.x - 6f * scale, forkTop.y - 12f * scale),
                end = Offset(forkTop.x - 14f * scale, forkTop.y - 16f * scale),
                strokeWidth = 5f * scale,
                cap = StrokeCap.Round
            )

            // 12. Joyful Kid Rider with Customizable Helmet & Fluttering Scarf
            drawKidRider(
                hipPos = Offset(rearWheelX + 26f * scale, rearWheelY - 52f * scale + chassisDipY),
                handlePos = Offset(forkTop.x - 10f * scale, forkTop.y - 14f * scale),
                footPegPos = Offset(rearWheelX + 40f * scale, rearWheelY - 12f * scale + chassisDipY),
                scale = scale,
                helmetStyle = helmetStyle,
                speedRatio = (bike.speedKmh / 100f).coerceIn(0f, 1f),
                elapsedSec = elapsedSec
            )

            // 13. Horn Sound Wave Ripples ("PEEP-PEEP!")
            if (bike.hornWaveTimer > 0f) {
                val waveProgress = 1f - (bike.hornWaveTimer / 0.45f).coerceIn(0f, 1f)
                for (ring in 0..2) {
                    val r = (18f + waveProgress * 54f + ring * 16f) * scale
                    val alpha = ((1f - waveProgress) * (0.85f - ring * 0.22f)).coerceIn(0f, 1f)
                    drawArc(
                        color = Color(0xFFFFD400).copy(alpha = alpha),
                        startAngle = -38f,
                        sweepAngle = 76f,
                        useCenter = false,
                        topLeft = Offset(frontWheelX + 10f * scale - r, forkTop.y + 4f * scale - r),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = 4f * scale, cap = StrokeCap.Round)
                    )
                }
            }

            // 14. Wheelie Golden Sparkles under Rear Tire
            if (bike.isWheelieActive) {
                for (sp in 0 until 4) {
                    val phase = (elapsedSec * 9f + sp * 1.6f) % 1f
                    val sx = rearWheelX - (10f + phase * 36f) * scale
                    val sy = rearWheelY + wheelRadius - (4f + sin(phase * PI).toFloat() * 14f) * scale
                    drawCircle(
                        color = Color(0xFFFFD54F).copy(alpha = (1f - phase).coerceIn(0f, 1f)),
                        radius = (4.5f * (1f - phase * 0.5f)) * scale,
                        center = Offset(sx, sy)
                    )
                }
            }
        }
    }

    private fun DrawScope.drawAlloyWheel(
        center: Offset,
        radius: Float,
        rotationRad: Float,
        hasDiscBrake: Boolean
    ) {
        // Outer rubber tire
        drawCircle(
            color = Color(0xFF171A24),
            radius = radius,
            center = center
        )
        // Tire sidewall ring
        drawCircle(
            color = Color(0xFF2B3142),
            radius = radius * 0.8f,
            center = center,
            style = Stroke(width = radius * 0.14f)
        )
        // Metallic alloy rim
        drawCircle(
            color = Color(0xFFCBD5E1),
            radius = radius * 0.64f,
            center = center,
            style = Stroke(width = radius * 0.1f)
        )
        // 5-spoke Honda Unicorn alloy spokes rotating with wheelRotationRad
        for (i in 0 until 5) {
            val angle = rotationRad + i * (2f * PI.toFloat() / 5f)
            val end = Offset(
                x = center.x + cos(angle) * radius * 0.62f,
                y = center.y + sin(angle) * radius * 0.62f
            )
            drawLine(
                color = Color(0xFF94A3B8),
                start = center,
                end = end,
                strokeWidth = radius * 0.11f,
                cap = StrokeCap.Round
            )
        }
        // Front disc brake rotor
        if (hasDiscBrake) {
            drawCircle(
                color = Color(0xFFE2E8F0),
                radius = radius * 0.36f,
                center = center,
                style = Stroke(width = radius * 0.08f)
            )
        }
        // Wheel hub
        drawCircle(
            color = Color(0xFF475569),
            radius = radius * 0.18f,
            center = center
        )
    }

    private fun DrawScope.drawKidRider(
        hipPos: Offset,
        handlePos: Offset,
        footPegPos: Offset,
        scale: Float,
        helmetStyle: HelmetStyle,
        speedRatio: Float,
        elapsedSec: Float
    ) {
        val shoulderPos = Offset(hipPos.x + 14f * scale, hipPos.y - 34f * scale)
        val kneePos = Offset(hipPos.x + 22f * scale, hipPos.y + 12f * scale)

        // Fluttering cheerful scarf behind neck!
        val flutter = sin(elapsedSec * (8f + speedRatio * 14f)) * (4f + speedRatio * 7f) * scale
        val scarfPath = Path().apply {
            moveTo(shoulderPos.x - 4f * scale, shoulderPos.y - 4f * scale)
            quadraticTo(
                shoulderPos.x - (18f + speedRatio * 14f) * scale,
                shoulderPos.y - 8f * scale + flutter,
                shoulderPos.x - (34f + speedRatio * 22f) * scale,
                shoulderPos.y + 2f * scale - flutter * 0.7f
            )
        }
        drawPath(
            path = scarfPath,
            color = Color(helmetStyle.stripeArgb),
            style = Stroke(width = 6.5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Rider Jeans / Leg
        drawLine(
            color = Color(0xFF1D4ED8),
            start = hipPos,
            end = kneePos,
            strokeWidth = 12f * scale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF1E40AF),
            start = kneePos,
            end = footPegPos,
            strokeWidth = 10f * scale,
            cap = StrokeCap.Round
        )
        // Bright kid sneaker
        drawRoundRect(
            color = Color(0xFFFF6D00),
            topLeft = Offset(footPegPos.x - 4f * scale, footPegPos.y - 5f * scale),
            size = Size(16f * scale, 9f * scale),
            cornerRadius = CornerRadius(4f * scale, 4f * scale)
        )

        // Rider Sporty Jacket Torso
        drawLine(
            color = Color(0xFF0EA5E9),
            start = hipPos,
            end = shoulderPos,
            strokeWidth = 19f * scale,
            cap = StrokeCap.Round
        )
        // Racing stripe on jacket
        drawLine(
            color = Color(0xFFFFFFFF),
            start = Offset(hipPos.x + 2f * scale, hipPos.y - 4f * scale),
            end = Offset(shoulderPos.x + 2f * scale, shoulderPos.y + 2f * scale),
            strokeWidth = 4f * scale,
            cap = StrokeCap.Round
        )

        // Rider Arm reaching to handlebar
        val elbowPos = Offset((shoulderPos.x + handlePos.x) * 0.5f - 2f * scale, (shoulderPos.y + handlePos.y) * 0.5f + 8f * scale)
        drawLine(
            color = Color(0xFF0284C7),
            start = shoulderPos,
            end = elbowPos,
            strokeWidth = 9.5f * scale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF0369A1),
            start = elbowPos,
            end = handlePos,
            strokeWidth = 8.5f * scale,
            cap = StrokeCap.Round
        )
        // Riding glove
        drawCircle(
            color = Color(0xFF1E293B),
            radius = 5.5f * scale,
            center = handlePos
        )

        // Kid Rider Helmet
        val headCenter = Offset(shoulderPos.x + 6f * scale, shoulderPos.y - 19f * scale)
        val helmetRadius = 17.5f * scale
        drawCircle(
            color = Color(helmetStyle.shellArgb),
            radius = helmetRadius,
            center = headCenter
        )
        // Helmet racing stripe
        drawArc(
            color = Color(helmetStyle.stripeArgb),
            startAngle = 215f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = Offset(headCenter.x - helmetRadius + 3f * scale, headCenter.y - helmetRadius + 3f * scale),
            size = Size((helmetRadius - 3f * scale) * 2f, (helmetRadius - 3f * scale) * 2f),
            style = Stroke(width = 4.5f * scale, cap = StrokeCap.Round)
        )
        // Glossy tinted visor
        drawArc(
            color = Color(helmetStyle.visorArgb),
            startAngle = -28f,
            sweepAngle = 58f,
            useCenter = true,
            topLeft = Offset(headCenter.x - helmetRadius * 0.85f, headCenter.y - helmetRadius * 0.85f),
            size = Size(helmetRadius * 1.85f, helmetRadius * 1.7f)
        )
        // Visor shine
        drawLine(
            color = Color(0xAAFFFFFF),
            start = Offset(headCenter.x + 8f * scale, headCenter.y - 6f * scale),
            end = Offset(headCenter.x + 12f * scale, headCenter.y + 1f * scale),
            strokeWidth = 2.5f * scale,
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.drawExhaustEffects(
        exhaustTip: Offset,
        scale: Float,
        bike: BikeState,
        elapsedSec: Float
    ) {
        val isBoost = bike.chaiBoostTimer > 0f
        if (isBoost) {
            val flameLen = (24f + sin(elapsedSec * 36f) * 8f) * scale
            val flamePath = Path().apply {
                moveTo(exhaustTip.x, exhaustTip.y - 5f * scale)
                lineTo(exhaustTip.x - flameLen, exhaustTip.y + 2f * scale)
                lineTo(exhaustTip.x, exhaustTip.y + 7f * scale)
                close()
            }
            drawPath(path = flamePath, color = Color(0xFFFF9100))
            drawCircle(
                color = Color(0xFFFFEA00),
                radius = 5.5f * scale,
                center = Offset(exhaustTip.x - 6f * scale, exhaustTip.y + 1f * scale)
            )
        } else {
            val puffCount = if (bike.exhaustPuff > 0.5f) 3 else 2
            for (p in 0 until puffCount) {
                val cycle = (elapsedSec * (2.6f + bike.exhaustPuff * 3f) + p * 0.35f) % 1f
                val px = exhaustTip.x - (6f + cycle * 32f) * scale
                val py = exhaustTip.y - cycle * 12f * scale
                val radius = (3.5f + cycle * 8.5f) * scale * bike.exhaustPuff
                drawCircle(
                    color = Color(0xFFE2E8F0).copy(alpha = (1f - cycle) * 0.45f),
                    radius = radius,
                    center = Offset(px, py)
                )
            }
        }
    }
}
