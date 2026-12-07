package com.example.ui.game.renderer

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.engine.HyderabadRoadGenerator
import com.example.domain.model.Collectible
import com.example.domain.model.CollectibleType
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.TrafficEntity
import com.example.domain.model.TrafficType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws authentic Hyderabad road traffic (Yellow-Green Auto-Rickshaws, TSRTC Buses,
 * Friendly Roadside Cows, Irani Chai Stalls) and spinning Stars / Chai Boost collectibles.
 */
object HyderabadTrafficRenderer {

    fun DrawScope.drawHyderabadTraffic(
        traffic: List<TrafficEntity>,
        cameraWorldX: Float,
        pixelsPerMeter: Float,
        bikeScreenX: Float,
        baseRoadScreenY: Float,
        environment: HyderabadEnvironment,
        roadGenerator: HyderabadRoadGenerator,
        elapsedSec: Float
    ) {
        val w = size.width
        for (entity in traffic) {
            val sx = bikeScreenX + (entity.worldX - cameraWorldX) * pixelsPerMeter
            if (sx < -160f || sx > w + 160f) continue
            val roadY = baseRoadScreenY - roadGenerator.elevationAt(entity.worldX, environment) * pixelsPerMeter
            // Place in far lane / shoulder so kids see rich Hyderabad life without unfair collision crashes
            val laneY = if (entity.depthLayer < 0.5f) roadY - 12f else roadY - 2f
            val bounce = if (entity.honkReactionTimer > 0f) {
                -kotlin.math.abs(sin(elapsedSec * 14f)) * 9f
            } else {
                0f
            }

            when (entity.type) {
                TrafficType.AUTO_RICKSHAW -> drawAutoRickshaw(sx, laneY + bounce, entity.honkReactionTimer > 0f, elapsedSec)
                TrafficType.TSRTC_BUS -> drawTsrtcBus(sx, laneY - 4f + bounce, entity.honkReactionTimer > 0f)
                TrafficType.ROADSIDE_COW -> drawRoadsideCow(sx, laneY - 6f + bounce, entity.honkReactionTimer > 0f)
                TrafficType.CHAI_STALL -> drawIraniChaiStall(sx, laneY - 10f, elapsedSec)
            }
        }
    }

    fun DrawScope.drawCollectibles(
        collectibles: List<Collectible>,
        cameraWorldX: Float,
        pixelsPerMeter: Float,
        bikeScreenX: Float,
        baseRoadScreenY: Float,
        environment: HyderabadEnvironment,
        roadGenerator: HyderabadRoadGenerator,
        elapsedSec: Float
    ) {
        val w = size.width
        for (item in collectibles) {
            if (item.collected) continue
            val sx = bikeScreenX + (item.worldX - cameraWorldX) * pixelsPerMeter
            if (sx < -60f || sx > w + 60f) continue

            val groundY = baseRoadScreenY - roadGenerator.elevationAt(item.worldX, environment) * pixelsPerMeter
            val bob = sin(elapsedSec * 5f + item.id) * 6f
            val cy = groundY - item.altitudeOffset * pixelsPerMeter * 0.72f + bob

            when (item.type) {
                CollectibleType.GOLD_STAR -> drawGoldStar(Offset(sx, cy), radius = 19f)
                CollectibleType.IRANI_CHAI -> drawIraniChaiCup(Offset(sx, cy), elapsedSec)
                CollectibleType.HYD_TROPHY -> drawHyderabadTrophy(Offset(sx, cy))
                CollectibleType.FUEL_CAN -> drawRoundRect(
                    color = Color(0xFFE53935),
                    topLeft = Offset(sx - 11f, cy - 13f),
                    size = Size(22f, 26f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
        }
    }

    private fun DrawScope.drawAutoRickshaw(x: Float, y: Float, reacted: Boolean, elapsedSec: Float) {
        // Classic Yellow & Green Indian Auto-Rickshaw
        // Shadow
        drawOval(
            color = Color(0x44000000),
            topLeft = Offset(x - 42f, y - 5f),
            size = Size(84f, 11f)
        )
        // Green lower body
        drawRoundRect(
            color = Color(0xFF0E8A42),
            topLeft = Offset(x - 36f, y - 34f),
            size = Size(72f, 24f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Bright yellow upper body & windshield pillar
        drawRoundRect(
            color = Color(0xFFFFCA00),
            topLeft = Offset(x - 32f, y - 56f),
            size = Size(58f, 26f),
            cornerRadius = CornerRadius(9f, 9f)
        )
        // Curved black tarpaulin canopy roof
        drawRoundRect(
            color = Color(0xFF1F2430),
            topLeft = Offset(x - 35f, y - 64f),
            size = Size(64f, 12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Passenger opening & front windshield
        drawRoundRect(
            color = Color(0xFF28344B),
            topLeft = Offset(x - 24f, y - 51f),
            size = Size(24f, 18f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFF93C5FD),
            topLeft = Offset(x + 12f, y - 51f),
            size = Size(12f, 18f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        // Headlight
        drawCircle(color = Color(0xFFFFF59D), radius = 5f, center = Offset(x + 36f, y - 24f))
        // Wheels
        drawCircle(color = Color(0xFF181B24), radius = 11f, center = Offset(x - 20f, y - 8f))
        drawCircle(color = Color(0xFFE2E8F0), radius = 4.5f, center = Offset(x - 20f, y - 8f))
        drawCircle(color = Color(0xFF181B24), radius = 11f, center = Offset(x + 24f, y - 8f))
        drawCircle(color = Color(0xFFE2E8F0), radius = 4.5f, center = Offset(x + 24f, y - 8f))

        // Happy wave indicator when kid honks!
        if (reacted) {
            val pulse = 1f + sin(elapsedSec * 16f) * 0.12f
            drawCircle(
                color = Color(0xFFFFD600),
                radius = 12f * pulse,
                center = Offset(x, y - 80f)
            )
            drawCircle(
                color = Color(0xFF0E8A42),
                radius = 5f * pulse,
                center = Offset(x, y - 80f)
            )
        }
    }

    private fun DrawScope.drawTsrtcBus(x: Float, y: Float, reacted: Boolean) {
        // Iconic Hyderabad TSRTC Red & Cream City Bus
        drawOval(
            color = Color(0x44000000),
            topLeft = Offset(x - 76f, y - 6f),
            size = Size(152f, 13f)
        )
        // Cream upper body
        drawRoundRect(
            color = Color(0xFFFFF8E7),
            topLeft = Offset(x - 72f, y - 78f),
            size = Size(144f, 68f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Iconic TSRTC Red lower band & roof trim
        drawRoundRect(
            color = Color(0xFFD92626),
            topLeft = Offset(x - 72f, y - 38f),
            size = Size(144f, 28f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRect(
            color = Color(0xFFD92626),
            topLeft = Offset(x - 70f, y - 78f),
            size = Size(140f, 10f)
        )
        // Windows row
        for (wIdx in 0 until 5) {
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(x - 62f + wIdx * 26f, y - 62f),
                size = Size(20f, 18f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        // Headlight
        drawCircle(color = Color(0xFFFFF59D), radius = 6f, center = Offset(x + 71f, y - 22f))
        // Wheels
        drawCircle(color = Color(0xFF181B24), radius = 14f, center = Offset(x - 42f, y - 9f))
        drawCircle(color = Color(0xFFCBD5E1), radius = 6f, center = Offset(x - 42f, y - 9f))
        drawCircle(color = Color(0xFF181B24), radius = 14f, center = Offset(x + 44f, y - 9f))
        drawCircle(color = Color(0xFFCBD5E1), radius = 6f, center = Offset(x + 44f, y - 9f))

        if (reacted) {
            drawCircle(color = Color(0xFF38E8FF), radius = 10f, center = Offset(x + 48f, y - 92f))
        }
    }

    private fun DrawScope.drawRoadsideCow(x: Float, y: Float, reacted: Boolean) {
        // Cute friendly stylized Indian roadside cow
        // Legs
        val legXs = listOf(-14f, -6f, 8f, 16f)
        for (lx in legXs) {
            drawLine(
                color = Color(0xFFE7E0D3),
                start = Offset(x + lx, y - 16f),
                end = Offset(x + lx, y),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
        // Body
        drawRoundRect(
            color = Color(0xFFFFFAF0),
            topLeft = Offset(x - 22f, y - 34f),
            size = Size(44f, 22f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Friendly brown patch
        drawCircle(color = Color(0xFFA16207), radius = 7f, center = Offset(x - 4f, y - 24f))
        // Head & little horns
        drawCircle(color = Color(0xFFFFFAF0), radius = 10f, center = Offset(x + 24f, y - 34f))
        drawCircle(color = Color(0xFF1E293B), radius = 2.2f, center = Offset(x + 27f, y - 35f))
        drawLine(
            color = Color(0xFF92400E),
            start = Offset(x + 21f, y - 42f),
            end = Offset(x + 17f, y - 48f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF92400E),
            start = Offset(x + 26f, y - 42f),
            end = Offset(x + 30f, y - 48f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        if (reacted) {
            // Happy pink heart sparkle when honked gently
            drawCircle(color = Color(0xFFFF4081), radius = 8f, center = Offset(x + 26f, y - 58f))
        }
    }

    private fun DrawScope.drawIraniChaiStall(x: Float, y: Float, elapsedSec: Float) {
        // Colorful wooden stall counter
        drawRoundRect(
            color = Color(0xFF8D5524),
            topLeft = Offset(x - 36f, y - 34f),
            size = Size(72f, 34f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        // Roof poles
        drawLine(color = Color(0xFF5D4037), start = Offset(x - 32f, y - 34f), end = Offset(x - 32f, y - 66f), strokeWidth = 4f)
        drawLine(color = Color(0xFF5D4037), start = Offset(x + 32f, y - 34f), end = Offset(x + 32f, y - 66f), strokeWidth = 4f)
        // Festive orange & cream striped awning
        for (stripe in 0 until 5) {
            drawRect(
                color = if (stripe % 2 == 0) Color(0xFFFF6D00) else Color(0xFFFFF8E1),
                topLeft = Offset(x - 40f + stripe * 16f, y - 74f),
                size = Size(16f, 14f)
            )
        }
        // Steaming chai kettle on counter
        drawCircle(color = Color(0xFFE2E8F0), radius = 7f, center = Offset(x, y - 40f))
        val steamY = (elapsedSec * 14f) % 14f
        drawCircle(
            color = Color(0xAAFFFFFF),
            radius = 4f,
            center = Offset(x + sin(elapsedSec * 4f) * 3f, y - 50f - steamY)
        )
    }

    private fun DrawScope.drawGoldStar(center: Offset, radius: Float) {
        // Warm glow aura
        drawCircle(color = Color(0x55FFD600), radius = radius * 1.45f, center = center)
        val starPath = Path()
        val points = 5
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) radius else radius * 0.45f
            val angle = -PI / 2.0 + i * PI / points
            val px = center.x + cos(angle).toFloat() * r
            val py = center.y + sin(angle).toFloat() * r
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(path = starPath, color = Color(0xFFFFD600))
        drawPath(path = starPath, color = Color(0xFFFF8F00), style = Stroke(width = 2.5f))
    }

    private fun DrawScope.drawIraniChaiCup(center: Offset, elapsedSec: Float) {
        drawCircle(color = Color(0x66FF9100), radius = 25f, center = center)
        // Cup saucer
        drawOval(
            color = Color(0xFFFFF8E1),
            topLeft = Offset(center.x - 16f, center.y + 8f),
            size = Size(32f, 8f)
        )
        // Classic white Irani chai cup
        drawRoundRect(
            color = Color(0xFFFFFFFF),
            topLeft = Offset(center.x - 11f, center.y - 8f),
            size = Size(22f, 18f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        // Chai top rim
        drawOval(
            color = Color(0xFFC67C4E),
            topLeft = Offset(center.x - 9f, center.y - 10f),
            size = Size(18f, 6f)
        )
        // Animated steam wisp
        val offset = sin(elapsedSec * 7f) * 3f
        drawLine(
            color = Color(0xDDFFFFFF),
            start = Offset(center.x - 3f, center.y - 13f),
            end = Offset(center.x - 3f + offset, center.y - 23f),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xDDFFFFFF),
            start = Offset(center.x + 4f, center.y - 13f),
            end = Offset(center.x + 4f - offset, center.y - 21f),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.drawHyderabadTrophy(center: Offset) {
        drawCircle(color = Color(0x6638E8FF), radius = 26f, center = center)
        drawRoundRect(
            color = Color(0xFFFFCA28),
            topLeft = Offset(center.x - 12f, center.y - 14f),
            size = Size(24f, 18f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRect(
            color = Color(0xFFFFA000),
            topLeft = Offset(center.x - 4f, center.y + 4f),
            size = Size(8f, 8f)
        )
        drawRoundRect(
            color = Color(0xFF795548),
            topLeft = Offset(center.x - 11f, center.y + 11f),
            size = Size(22f, 6f),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }
}
