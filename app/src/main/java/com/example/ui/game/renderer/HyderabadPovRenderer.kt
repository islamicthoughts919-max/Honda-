package com.example.ui.game.renderer

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.domain.engine.HyderabadRoadGenerator
import com.example.domain.model.Collectible
import com.example.domain.model.CollectibleType
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RoadObstacle
import com.example.domain.model.RoadObstacleType
import com.example.domain.model.SimulationSnapshot
import com.example.domain.model.TimeOfDay
import com.example.domain.model.TrafficEntity
import com.example.domain.model.TrafficType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * First-Person Driving POV 3D perspective road & Hyderabad world renderer.
 * Projects curving, undulating Indian avenues with speed breakers, auto-rickshaws, TSRTC buses,
 * roadside cows, Irani Chai stalls, petrol cans, stars, and iconic Hyderabad skylines.
 */
object HyderabadPovRenderer {

    private data class SlicePoint(
        val worldZ: Float,
        val screenY: Float,
        val centerX: Float,
        val roadHalfWidth: Float,
        val scale: Float
    )

    fun DrawScope.drawDrivingPovWorld(
        snapshot: SimulationSnapshot,
        environment: HyderabadEnvironment,
        timeOfDay: TimeOfDay,
        roadGenerator: HyderabadRoadGenerator
    ) {
        val w = size.width
        val h = size.height
        val bike = snapshot.bike
        val isPortrait = h > w

        // Dynamic horizon shifts slightly with wheelie/pitch & suspension bounce
        val pitchShiftPx = bike.pitchDeg * (h * 0.0038f) - bike.altitudeY * 14f
        val suspBouncePx = (bike.frontSuspension * 0.6f + bike.rearSuspension * 0.4f) * 14f
        val horizonY = (h * if (isPortrait) 0.41f else 0.44f + pitchShiftPx / h).coerceIn(h * 0.28f, h * 0.56f) + suspBouncePx
        val roadBottomY = h + 30f

        // Slight banking camera roll when leaning into corners!
        val cameraRollDeg = -bike.leanAngleDeg * 0.24f

        rotate(degrees = cameraRollDeg, pivot = Offset(w * 0.5f, horizonY)) {
            // 1. Vibrant Sky, Sun/Moon, Clouds & Hyderabad Horizon Landmarks
            drawPovSkyAndHorizon(
                environment = environment,
                timeOfDay = timeOfDay,
                horizonY = horizonY,
                cameraWorldX = bike.worldX,
                laneOffset = bike.lanePosition,
                metroTrainOffset = snapshot.metroTrainOffset,
                elapsedSec = snapshot.elapsedSec
            )

            // 2. Build 3D Perspective Road Slices from far horizon (110m) to foreground (1.8m)
            val sliceCount = 38
            val maxDist = 112f
            val minDist = 1.9f
            val baseRoadHalfW = w * if (isPortrait) 0.56f else 0.42f
            val baseElev = roadGenerator.elevationAt(bike.worldX, environment)

            val slices = ArrayList<SlicePoint>(sliceCount + 1)
            var curveAccum = 0f
            var curveDx = 0f

            // Precompute near-to-far curve accumulation so the road sweeps naturally into the distance
            val zValues = FloatArray(sliceCount + 1) { i ->
                val t = i.toFloat() / sliceCount // 0 = near, 1 = far
                minDist + (maxDist - minDist) * (t * t * 0.82f + t * 0.18f)
            }
            val curveOffsets = FloatArray(sliceCount + 1)
            for (i in 0..sliceCount) {
                val z = zValues[i]
                val segCurve = roadGenerator.curveAt(bike.worldX + z, environment)
                curveDx += segCurve * 0.55f
                curveAccum += curveDx
                curveOffsets[i] = curveAccum
            }

            // Build far-to-near for painter's algorithm rendering
            for (i in sliceCount downTo 0) {
                val z = zValues[i]
                val perspective = minDist / z // 1.0 at bottom, ~0.017 at horizon
                val elevDelta = roadGenerator.elevationAt(bike.worldX + z, environment) - baseElev
                val sy = horizonY + (roadBottomY - horizonY) * perspective - elevDelta * perspective * (h * 0.22f)
                val cx = w * 0.5f - bike.lanePosition * baseRoadHalfW * 0.72f * perspective +
                    curveOffsets[i] * (w * 0.0022f)
                val halfW = (baseRoadHalfW * perspective).coerceAtLeast(8f)
                slices += SlicePoint(
                    worldZ = z,
                    screenY = sy,
                    centerX = cx,
                    roadHalfWidth = halfW,
                    scale = perspective
                )
            }

            // 3. Draw Segmented Ground, Shoulders, Indian Asphalt Road & Lane Markings
            drawRoadSegments(
                slices = slices,
                worldX = bike.worldX,
                environment = environment,
                timeOfDay = timeOfDay
            )

            // 4. Draw Approaching Speed Breakers, Rumble Strips & Road Patches in 3D Perspective
            drawPovObstacles(
                obstacles = snapshot.obstacles,
                cameraWorldX = bike.worldX,
                slices = slices
            )

            // 5. Headlight Bright Cone on Road Surface (Evening or Headlight ON)
            if (bike.headlightOn || timeOfDay == TimeOfDay.FESTIVE_EVENING) {
                val coneAlpha = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) 0.42f else 0.22f
                val lightPath = Path().apply {
                    moveTo(w * 0.5f - w * 0.08f, h * 0.76f)
                    lineTo(w * 0.5f - w * 0.34f, horizonY + (h - horizonY) * 0.14f)
                    lineTo(w * 0.5f + w * 0.34f, horizonY + (h - horizonY) * 0.14f)
                    lineTo(w * 0.5f + w * 0.08f, h * 0.76f)
                    close()
                }
                drawPath(
                    path = lightPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x00FFF59D),
                            Color(0xFFFFF59D).copy(alpha = coneAlpha * 0.65f),
                            Color(0xFFFFFDE7).copy(alpha = coneAlpha)
                        ),
                        startY = horizonY + (h - horizonY) * 0.14f,
                        endY = h * 0.78f
                    )
                )
            }

            // 6. Draw Roadside Props, Trees, Streetlamps, Cable Bridge Arches, Traffic & Collectibles (Back-to-Front)
            drawPovRoadsideScenery(
                cameraWorldX = bike.worldX,
                environment = environment,
                timeOfDay = timeOfDay,
                slices = slices,
                elapsedSec = snapshot.elapsedSec
            )

            drawPovTrafficAndCollectibles(
                traffic = snapshot.traffic,
                collectibles = snapshot.collectibles,
                cameraWorldX = bike.worldX,
                slices = slices,
                elapsedSec = snapshot.elapsedSec
            )
        }
    }

    private fun DrawScope.drawPovSkyAndHorizon(
        environment: HyderabadEnvironment,
        timeOfDay: TimeOfDay,
        horizonY: Float,
        cameraWorldX: Float,
        laneOffset: Float,
        metroTrainOffset: Float,
        elapsedSec: Float
    ) {
        val w = size.width
        val pad = w * 0.22f // extra overscan so camera roll never reveals blank corners

        val skyColors = when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> when (environment) {
                HyderabadEnvironment.CHARMINAR_OLD_CITY -> listOf(Color(0xFF0FA9E6), Color(0xFF6DE2FF), Color(0xFFFFE5B4))
                HyderabadEnvironment.NECKLACE_ROAD -> listOf(Color(0xFF0090D8), Color(0xFF56CCF2), Color(0xFFD8F7FF))
                HyderabadEnvironment.HITEC_CITY -> listOf(Color(0xFF1D4ED8), Color(0xFF60A5FA), Color(0xFFDBEAFE))
                HyderabadEnvironment.OUTER_RING_ROAD -> listOf(Color(0xFF0284C7), Color(0xFF7DD3FC), Color(0xFFFEF3C7))
            }
            TimeOfDay.GOLDEN_SUNSET -> listOf(Color(0xFF3E1866), Color(0xFFE9586E), Color(0xFFFFB74D))
            TimeOfDay.FESTIVE_EVENING -> listOf(Color(0xFF090E2B), Color(0xFF182261), Color(0xFF322D80))
        }

        drawRect(
            brush = Brush.verticalGradient(colors = skyColors, startY = -pad, endY = horizonY + 24f),
            topLeft = Offset(-pad, -pad),
            size = Size(w + pad * 2f, horizonY + pad + 24f)
        )

        // Sun / Moon & Stars
        when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> {
                val sun = Offset(w * 0.78f - laneOffset * 18f, horizonY * 0.36f)
                drawCircle(color = Color(0x44FFE082), radius = 64f, center = sun)
                drawCircle(color = Color(0xFFFFD54F), radius = 34f, center = sun)
            }
            TimeOfDay.GOLDEN_SUNSET -> {
                val sun = Offset(w * 0.50f - laneOffset * 20f, horizonY - 26f)
                drawCircle(color = Color(0x44FFAB40), radius = 92f, center = sun)
                drawCircle(color = Color(0xFFFFE082), radius = 48f, center = sun)
            }
            TimeOfDay.FESTIVE_EVENING -> {
                val moon = Offset(w * 0.80f - laneOffset * 16f, horizonY * 0.32f)
                drawCircle(color = Color(0xFFFFF8DC), radius = 24f, center = moon)
                drawCircle(color = Color(0xFF111848), radius = 20f, center = Offset(moon.x + 9f, moon.y - 3f))
                for (i in 0 until 26) {
                    val sx = ((i * 89 + 19) % 100) / 100f * w
                    val sy = ((i * 47 + 13) % 100) / 100f * (horizonY * 0.72f)
                    val twinkle = 0.4f + 0.6f * sin(elapsedSec * 3.2f + i).coerceIn(-1f, 1f)
                    drawCircle(
                        color = Color(0xFFFFF9C4).copy(alpha = twinkle),
                        radius = if (i % 3 == 0) 3.2f else 2f,
                        center = Offset(sx, sy)
                    )
                }
            }
        }

        // Fluffy Clouds
        val cloudColor = when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> Color(0xEEFFFFFF)
            TimeOfDay.GOLDEN_SUNSET -> Color(0xCCFFD2A6)
            TimeOfDay.FESTIVE_EVENING -> Color(0x337E8CE0)
        }
        for (c in 0 until 5) {
            val cx = ((w * (0.12f + c * 0.22f) + elapsedSec * 5f - laneOffset * 24f) % (w + 180f) + (w + 180f)) % (w + 180f) - 90f
            val cy = horizonY * (0.22f + (c % 3) * 0.16f)
            drawCircle(cloudColor, 22f, Offset(cx, cy))
            drawCircle(cloudColor, 16f, Offset(cx - 18f, cy + 5f))
            drawCircle(cloudColor, 18f, Offset(cx + 18f, cy + 4f))
        }

        // Iconic Hyderabad Horizon Landmark per Environment
        val panX = -laneOffset * 28f
        val isLit = timeOfDay != TimeOfDay.SUNNY_MORNING

        when (environment) {
            HyderabadEnvironment.CHARMINAR_OLD_CITY -> {
                // Towering Charminar rising right above the Old City road horizon!
                val cmX = w * 0.5f + panX + sin(cameraWorldX * 0.008f) * 35f
                val stone = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF795C49) else Color(0xFFE7C291)
                val stoneDark = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF4F3B2F) else Color(0xFFC59962)

                // Old City skyline silhouette flanking Charminar
                drawRect(stoneDark.copy(alpha = 0.72f), Offset(-pad, horizonY - 46f), Size(w + pad * 2f, 52f))
                // Central Charminar body
                drawRect(stone, Offset(cmX - 58f, horizonY - 108f), Size(116f, 112f))
                // Grand Archway
                drawArc(
                    color = Color(0xFF231D33),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cmX - 28f, horizonY - 62f),
                    size = Size(56f, 62f)
                )
                drawRect(Color(0xFF231D33), Offset(cmX - 28f, horizonY - 31f), Size(56f, 34f))
                // Four Iconic Minarets
                val minarets = listOf(-62f to 176f, -34f to 154f, 34f to 154f, 62f to 176f)
                for ((mx, mh) in minarets) {
                    drawRect(
                        color = if (abs(mx) > 50f) stone else stoneDark,
                        topLeft = Offset(cmX + mx - 9f, horizonY - mh),
                        size = Size(18f, mh + 4f)
                    )
                    drawRect(stoneDark, Offset(cmX + mx - 13f, horizonY - mh + 44f), Size(26f, 6f))
                    drawRect(stoneDark, Offset(cmX + mx - 13f, horizonY - mh + 90f), Size(26f, 6f))
                    drawCircle(
                        color = if (isLit) Color(0xFFFFD54F) else Color(0xFFF7E2B8),
                        radius = 11f,
                        center = Offset(cmX + mx, horizonY - mh - 4f)
                    )
                }
                if (isLit) {
                    for (dot in 0..8) {
                        drawCircle(Color(0xFFFFE082), 3f, Offset(cmX - 50f + dot * 12.5f, horizonY - 98f))
                    }
                }
            }

            HyderabadEnvironment.NECKLACE_ROAD -> {
                // Distant Tank Bund skyline + Hussain Sagar Lake shimmer + Buddha Statue on left horizon!
                val skylineColor = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF1F2B61) else Color(0xFF5A7CA8)
                for (b in 0 until 14) {
                    val bx = (b * (w / 11f)) + panX - 40f
                    val bh = 28f + (b * 19 % 46)
                    drawRect(skylineColor, Offset(bx, horizonY - 22f - bh), Size(46f, bh + 6f))
                }
                // Lake band along horizon
                val lakeColors = when (timeOfDay) {
                    TimeOfDay.SUNNY_MORNING -> listOf(Color(0xFF00B4D8), Color(0xFF0077B6))
                    TimeOfDay.GOLDEN_SUNSET -> listOf(Color(0xFFFF8A65), Color(0xFF00838F))
                    TimeOfDay.FESTIVE_EVENING -> listOf(Color(0xFF0E2958), Color(0xFF071636))
                }
                drawRect(
                    brush = Brush.verticalGradient(lakeColors, startY = horizonY - 28f, endY = horizonY + 8f),
                    topLeft = Offset(-pad, horizonY - 28f),
                    size = Size(w + pad * 2f, 36f)
                )
                // Iconic Buddha Statue Island on left side of Hussain Sagar
                val statueX = w * 0.24f + panX
                drawRoundRect(
                    color = Color(0xFF8D6E63),
                    topLeft = Offset(statueX - 30f, horizonY - 22f),
                    size = Size(60f, 12f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                val statueColor = if (isLit) Color(0xFFFFE082) else Color(0xFF283548)
                drawRect(statueColor, Offset(statueX - 7f, horizonY - 78f), Size(14f, 58f))
                drawCircle(statueColor, 8f, Offset(statueX, horizonY - 84f))
            }

            HyderabadEnvironment.HITEC_CITY -> {
                // Cyber Towers + Glass IT Towers + Durgam Cheruvu Cable Bridge Pylons + Overhead Metro!
                val towerColor = if (isLit) Color(0xFF243163) else Color(0xFF6B93BD)
                // Cyber Towers cylindrical building on left
                val ctX = w * 0.16f + panX
                drawRoundRect(towerColor, Offset(ctX - 38f, horizonY - 108f), Size(76f, 112f), CornerRadius(12f, 12f))
                for (r in 0 until 5) {
                    drawLine(
                        color = if (isLit) Color(0xFFFFD54F) else Color(0xFFDBEAFE),
                        start = Offset(ctX - 30f, horizonY - 94f + r * 16f),
                        end = Offset(ctX + 30f, horizonY - 94f + r * 16f),
                        strokeWidth = 3.5f
                    )
                }
                // Modern Glass Towers on right
                val rightTowers = listOf(0.76f to 124f, 0.85f to 96f, 0.93f to 112f)
                for ((rx, rh) in rightTowers) {
                    val tx = w * rx + panX
                    drawRect(towerColor, Offset(tx - 24f, horizonY - rh), Size(48f, rh + 6f))
                    if (isLit) {
                        for (row in 0 until 5) {
                            drawLine(Color(0xFF38E8FF), Offset(tx - 18f, horizonY - rh + 14f + row * 16f), Offset(tx + 18f, horizonY - rh + 14f + row * 16f), 3f)
                        }
                    }
                }
                // Iconic Durgam Cheruvu Cable-Stayed Pylon rising above the bridge horizon
                val pylonX = w * 0.50f + panX
                val pylonTop = horizonY - 148f
                val cableColor = if (isLit) Color(0xFF38E8FF) else Color(0xFFE2E8F0)
                for (c in 1..6) {
                    drawLine(cableColor.copy(alpha = 0.8f), Offset(pylonX, pylonTop + c * 9f), Offset(pylonX - c * 28f, horizonY - 6f), 2.2f)
                    drawLine(cableColor.copy(alpha = 0.8f), Offset(pylonX, pylonTop + c * 9f), Offset(pylonX + c * 28f, horizonY - 6f), 2.2f)
                }
                drawLine(Color(0xFFF8FAFC), Offset(pylonX, pylonTop), Offset(pylonX - 24f, horizonY + 4f), 8f, StrokeCap.Round)
                drawLine(Color(0xFFF8FAFC), Offset(pylonX, pylonTop), Offset(pylonX + 24f, horizonY + 4f), 8f, StrokeCap.Round)

                // Elevated Hyderabad Metro Viaduct + Gliding Metro Train right across the sky!
                val metroY = horizonY - 48f
                drawRect(Color(0xFFCBD5E1), Offset(-pad, metroY), Size(w + pad * 2f, 9f))
                val trainX = w - ((metroTrainOffset * 1.4f) % (w + 460f)) + 140f
                for (coach in 0 until 3) {
                    val cx = trainX + coach * 86f
                    drawRoundRect(Color(0xFFF8FAFC), Offset(cx, metroY - 20f), Size(80f, 20f), CornerRadius(5f, 5f))
                    drawRect(Color(0xFF00B4A6), Offset(cx + 2f, metroY - 8f), Size(76f, 5f))
                    for (win in 0 until 4) {
                        drawRoundRect(
                            color = if (isLit) Color(0xFFFFF59D) else Color(0xFF1E293B),
                            topLeft = Offset(cx + 7f + win * 17f, metroY - 16f),
                            size = Size(12f, 7f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                }
            }

            HyderabadEnvironment.OUTER_RING_ROAD -> {
                // Rolling Deccan Hills & Iconic Stacked Granite Boulders
                val hillBack = when (timeOfDay) {
                    TimeOfDay.SUNNY_MORNING -> Color(0xFF4D8A6B)
                    TimeOfDay.GOLDEN_SUNSET -> Color(0xFF7B4362)
                    TimeOfDay.FESTIVE_EVENING -> Color(0xFF1B2752)
                }
                val hillPath = Path().apply {
                    moveTo(-pad, horizonY + 8f)
                    var x = -pad
                    while (x <= w + pad + 24f) {
                        val y = horizonY - 42f - sin((x - panX) * 0.009f) * 34f - cos((x - panX) * 0.019f) * 16f
                        lineTo(x, y)
                        x += 24f
                    }
                    lineTo(w + pad, horizonY + 8f)
                    close()
                }
                drawPath(hillPath, hillBack)
                // Deccan granite boulders
                drawOval(Color(0xFF8D7B68), Offset(w * 0.20f + panX, horizonY - 54f), Size(54f, 38f))
                drawOval(Color(0xFFA6927E), Offset(w * 0.24f + panX, horizonY - 72f), Size(32f, 26f))
                drawOval(Color(0xFF8D7B68), Offset(w * 0.74f + panX, horizonY - 48f), Size(62f, 34f))
            }
        }
    }

    private fun DrawScope.drawRoadSegments(
        slices: List<SlicePoint>,
        worldX: Float,
        environment: HyderabadEnvironment,
        timeOfDay: TimeOfDay
    ) {
        val w = size.width
        val pad = w * 0.25f

        val (grassLight, grassDark) = when {
            timeOfDay == TimeOfDay.FESTIVE_EVENING -> Color(0xFF16283D) to Color(0xFF101F30)
            environment == HyderabadEnvironment.CHARMINAR_OLD_CITY -> Color(0xFFD9AE76) to Color(0xFFC99B61)
            environment == HyderabadEnvironment.NECKLACE_ROAD -> Color(0xFF28B573) to Color(0xFF1E9B60)
            environment == HyderabadEnvironment.HITEC_CITY -> Color(0xFF33AE76) to Color(0xFF279563)
            else -> Color(0xFF4CAF50) to Color(0xFF3E9A42)
        }

        val asphaltLight = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF2A2F42) else Color(0xFF3D4357)
        val asphaltDark = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF222738) else Color(0xFF34394B)

        for (i in 0 until slices.size - 1) {
            val far = slices[i]
            val near = slices[i + 1]
            if (near.screenY <= far.screenY) continue

            val stripeIndex = ((worldX + far.worldZ) / 6f).toInt()
            val isAlt = stripeIndex % 2 == 0

            // Ground band spanning full width
            drawRect(
                color = if (isAlt) grassLight else grassDark,
                topLeft = Offset(-pad, far.screenY),
                size = Size(w + pad * 2f, near.screenY - far.screenY + 1.5f)
            )

            // Neckace Road shimmering lake on the far left verge!
            if (environment == HyderabadEnvironment.NECKLACE_ROAD) {
                val lakeRightFar = far.centerX - far.roadHalfWidth * 1.35f
                val lakeRightNear = near.centerX - near.roadHalfWidth * 1.35f
                val lakePath = Path().apply {
                    moveTo(-pad, far.screenY)
                    lineTo(lakeRightFar, far.screenY)
                    lineTo(lakeRightNear, near.screenY + 1.5f)
                    lineTo(-pad, near.screenY + 1.5f)
                    close()
                }
                drawPath(
                    lakePath,
                    if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF0A214A) else Color(0xFF0096C7)
                )
            }

            // Indian road alternating kerbs (Yellow & Black / Red & White)
            val kerbFactor = 1.13f
            val kerbColor = if (isAlt) Color(0xFFFFD600) else Color(0xFF1F2430)
            drawQuad(
                far.centerX - far.roadHalfWidth * kerbFactor, far.screenY,
                far.centerX + far.roadHalfWidth * kerbFactor, far.screenY,
                near.centerX + near.roadHalfWidth * kerbFactor, near.screenY + 1.5f,
                near.centerX - near.roadHalfWidth * kerbFactor, near.screenY + 1.5f,
                kerbColor
            )

            // Main Asphalt Road
            drawQuad(
                far.centerX - far.roadHalfWidth, far.screenY,
                far.centerX + far.roadHalfWidth, far.screenY,
                near.centerX + near.roadHalfWidth, near.screenY + 1.5f,
                near.centerX - near.roadHalfWidth, near.screenY + 1.5f,
                if (isAlt) asphaltLight else asphaltDark
            )

            // Crisp White Outer Lane Lines
            val lineWFar = (far.roadHalfWidth * 0.035f).coerceAtLeast(1.2f)
            val lineWNear = (near.roadHalfWidth * 0.035f).coerceAtLeast(1.6f)
            drawQuad(
                far.centerX - far.roadHalfWidth * 0.94f, far.screenY,
                far.centerX - far.roadHalfWidth * 0.94f + lineWFar, far.screenY,
                near.centerX - near.roadHalfWidth * 0.94f + lineWNear, near.screenY + 1.5f,
                near.centerX - near.roadHalfWidth * 0.94f, near.screenY + 1.5f,
                Color(0xCCE2E8F0)
            )
            drawQuad(
                far.centerX + far.roadHalfWidth * 0.94f - lineWFar, far.screenY,
                far.centerX + far.roadHalfWidth * 0.94f, far.screenY,
                near.centerX + near.roadHalfWidth * 0.94f, near.screenY + 1.5f,
                near.centerX + near.roadHalfWidth * 0.94f - lineWNear, near.screenY + 1.5f,
                Color(0xCCE2E8F0)
            )

            // 3-Lane Dashed Dividers (at -0.33 and +0.33 of road width)
            if (isAlt) {
                for (laneDiv in listOf(-0.33f, 0.33f)) {
                    val fx = far.centerX + far.roadHalfWidth * laneDiv
                    val nx = near.centerX + near.roadHalfWidth * laneDiv
                    drawQuad(
                        fx - lineWFar * 0.7f, far.screenY,
                        fx + lineWFar * 0.7f, far.screenY,
                        nx + lineWNear * 0.7f, near.screenY + 1.5f,
                        nx - lineWNear * 0.7f, near.screenY + 1.5f,
                        Color(0xDDFFE082)
                    )
                }
            }
        }
    }

    private fun DrawScope.drawPovObstacles(
        obstacles: List<RoadObstacle>,
        cameraWorldX: Float,
        slices: List<SlicePoint>
    ) {
        for (obs in obstacles) {
            val z = obs.worldX - cameraWorldX
            if (z < 2.2f || z > 105f) continue
            val pt = interpolateSlice(slices, z) ?: continue
            val halfW = pt.roadHalfWidth * 0.96f
            val h = (18f * pt.scale).coerceAtLeast(3f)

            when (obs.type) {
                RoadObstacleType.SPEED_BREAKER -> {
                    // Authentic black & yellow striped Indian speed breaker spanning the road!
                    drawRoundRect(
                        color = Color(0xFF1A1E29),
                        topLeft = Offset(pt.centerX - halfW, pt.screenY - h * 0.6f),
                        size = Size(halfW * 2f, h),
                        cornerRadius = CornerRadius(h * 0.4f, h * 0.4f)
                    )
                    val stripes = 7
                    val segW = (halfW * 2f) / (stripes * 2f)
                    for (s in 0 until stripes) {
                        val sx = pt.centerX - halfW + (s * 2 + 0.5f) * segW
                        drawRect(
                            color = Color(0xFFFFD600),
                            topLeft = Offset(sx, pt.screenY - h * 0.55f),
                            size = Size(segW * 0.95f, h * 0.9f)
                        )
                    }
                }
                RoadObstacleType.RUMBLE_STRIP -> {
                    for (r in 0..2) {
                        val ry = pt.screenY - r * (h * 0.45f)
                        drawLine(
                            color = Color(0xDDFFF8E1),
                            start = Offset(pt.centerX - halfW, ry),
                            end = Offset(pt.centerX + halfW, ry),
                            strokeWidth = (3.5f * pt.scale).coerceAtLeast(1.5f)
                        )
                    }
                }
                RoadObstacleType.ROAD_PATCH -> {
                    drawOval(
                        color = Color(0xFF1D2230),
                        topLeft = Offset(pt.centerX - halfW * 0.35f, pt.screenY - h * 0.4f),
                        size = Size(halfW * 0.7f, h * 1.1f)
                    )
                }
            }
        }
    }

    private fun DrawScope.drawPovRoadsideScenery(
        cameraWorldX: Float,
        environment: HyderabadEnvironment,
        timeOfDay: TimeOfDay,
        slices: List<SlicePoint>,
        elapsedSec: Float
    ) {
        val isLit = timeOfDay != TimeOfDay.SUNNY_MORNING
        val spacing = 18f
        val firstPropIndex = (cameraWorldX / spacing).toInt() + 1
        val lastPropIndex = ((cameraWorldX + 108f) / spacing).toInt()

        // Draw far-to-near
        for (idx in lastPropIndex downTo firstPropIndex) {
            val z = idx * spacing - cameraWorldX
            if (z < 2.2f || z > 106f) continue
            val pt = interpolateSlice(slices, z) ?: continue
            val s = pt.scale

            // Both left and right shoulders
            for (side in listOf(-1f, 1f)) {
                // Skip left trees in Necklace Road so the Hussain Sagar Lake view stays open!
                if (environment == HyderabadEnvironment.NECKLACE_ROAD && side < 0f && idx % 2 != 0) continue

                val px = pt.centerX + side * pt.roadHalfWidth * 1.32f
                val py = pt.screenY

                if (idx % 2 == 0) {
                    // Hyderabad Streetlamp
                    val poleH = 155f * s
                    val armLen = 30f * s * (-side)
                    drawLine(
                        color = Color(0xFF64748B),
                        start = Offset(px, py),
                        end = Offset(px, py - poleH),
                        strokeWidth = (6f * s).coerceAtLeast(1.8f)
                    )
                    drawLine(
                        color = Color(0xFF64748B),
                        start = Offset(px, py - poleH),
                        end = Offset(px + armLen, py - poleH + 6f * s),
                        strokeWidth = (4.5f * s).coerceAtLeast(1.4f)
                    )
                    if (isLit) {
                        val lampPos = Offset(px + armLen, py - poleH + 8f * s)
                        drawCircle(Color(0x55FFE082), radius = (34f * s).coerceAtLeast(5f), center = lampPos)
                        drawCircle(Color(0xFFFFF59D), radius = (8f * s).coerceAtLeast(2f), center = lampPos)
                    }
                } else {
                    when (environment) {
                        HyderabadEnvironment.CHARMINAR_OLD_CITY -> {
                            // Colorful Laad Bazaar Shop Fronts with Striped Awnings
                            val shopW = 92f * s
                            val shopH = 108f * s
                            val shopX = px + (if (side > 0) 0f else -shopW)
                            drawRect(
                                color = if (isLit) Color(0xFF5D4638) else Color(0xFFE1B883),
                                topLeft = Offset(shopX, py - shopH),
                                size = Size(shopW, shopH)
                            )
                            val awningColor = if (idx % 4 == 1) Color(0xFFE53935) else Color(0xFFFFB300)
                            drawRect(
                                color = awningColor,
                                topLeft = Offset(shopX - 3f * s, py - shopH * 0.56f),
                                size = Size(shopW + 6f * s, 18f * s)
                            )
                            if (isLit) {
                                drawRect(
                                    color = Color(0xFFFFE082),
                                    topLeft = Offset(shopX + shopW * 0.2f, py - shopH * 0.36f),
                                    size = Size(shopW * 0.6f, shopH * 0.28f)
                                )
                            }
                        }
                        HyderabadEnvironment.HITEC_CITY -> {
                            // Glowing Cable Bridge Light Arch / Modern Highway Pillar
                            val pillarH = 148f * s
                            drawRect(
                                color = Color(0xFFE2E8F0),
                                topLeft = Offset(px - 8f * s, py - pillarH),
                                size = Size(16f * s, pillarH)
                            )
                            if (isLit) {
                                val neon = if ((idx + (elapsedSec * 2f).toInt()) % 2 == 0) Color(0xFF38E8FF) else Color(0xFFFF6EC7)
                                drawLine(
                                    color = neon,
                                    start = Offset(px, py - pillarH),
                                    end = Offset(px, py - pillarH * 0.15f),
                                    strokeWidth = (4f * s).coerceAtLeast(1.5f)
                                )
                            }
                        }
                        else -> {
                            // Lush Palm / Gulmohar Blossom Trees
                            val trunkH = 110f * s
                            drawLine(
                                color = Color(0xFF6D4C41),
                                start = Offset(px, py),
                                end = Offset(px, py - trunkH),
                                strokeWidth = (12f * s).coerceAtLeast(2.5f),
                                cap = StrokeCap.Round
                            )
                            val canopyMain = if (environment == HyderabadEnvironment.OUTER_RING_ROAD) Color(0xFFFF5722) else Color(0xFF22C55E)
                            val canopyHighlight = if (environment == HyderabadEnvironment.OUTER_RING_ROAD) Color(0xFFFFAB40) else Color(0xFF4ADE80)
                            drawCircle(canopyMain, radius = (44f * s).coerceAtLeast(5f), center = Offset(px, py - trunkH - 12f * s))
                            drawCircle(canopyHighlight, radius = (28f * s).coerceAtLeast(3.5f), center = Offset(px - 10f * s, py - trunkH - 24f * s))
                        }
                    }
                }
            }
        }
    }

    private fun DrawScope.drawPovTrafficAndCollectibles(
        traffic: List<TrafficEntity>,
        collectibles: List<Collectible>,
        cameraWorldX: Float,
        slices: List<SlicePoint>,
        elapsedSec: Float
    ) {
        // Combine and sort far-to-near so nearer cars/stars always draw on top cleanly
        data class DrawItem(val z: Float, val draw: () -> Unit)
        val items = mutableListOf<DrawItem>()

        for (v in traffic) {
            val z = v.worldX - cameraWorldX
            if (z < 2.8f || z > 105f) continue
            val pt = interpolateSlice(slices, z) ?: continue
            val sx = pt.centerX + v.lanePosition * pt.roadHalfWidth * 0.74f
            val bounce = if (v.honkReactionTimer > 0f) -abs(sin(elapsedSec * 14f)) * 18f * pt.scale else 0f
            items += DrawItem(z) {
                when (v.type) {
                    TrafficType.AUTO_RICKSHAW -> drawRearAutoRickshaw(sx, pt.screenY + bounce, pt.scale, v.honkReactionTimer > 0f)
                    TrafficType.TSRTC_BUS -> drawRearTsrtcBus(sx, pt.screenY + bounce, pt.scale, v.honkReactionTimer > 0f)
                    TrafficType.ROADSIDE_COW -> drawPovCow(sx, pt.screenY + bounce, pt.scale, v.honkReactionTimer > 0f)
                    TrafficType.CHAI_STALL -> drawPovChaiStall(sx, pt.screenY, pt.scale)
                }
            }
        }

        for (c in collectibles) {
            if (c.collected) continue
            val z = c.worldX - cameraWorldX
            if (z < 2.2f || z > 102f) continue
            val pt = interpolateSlice(slices, z) ?: continue
            val sx = pt.centerX + c.lanePosition * pt.roadHalfWidth * 0.72f
            val bob = sin(elapsedSec * 5.5f + c.id) * 14f * pt.scale
            val cy = pt.screenY - 46f * pt.scale + bob
            items += DrawItem(z) {
                when (c.type) {
                    CollectibleType.GOLD_STAR -> drawPovStar(Offset(sx, cy), (34f * pt.scale).coerceAtLeast(6f))
                    CollectibleType.IRANI_CHAI -> drawPovChaiCup(Offset(sx, cy), pt.scale)
                    CollectibleType.FUEL_CAN -> drawPovFuelCan(Offset(sx, cy), pt.scale)
                    CollectibleType.HYD_TROPHY -> drawPovTrophy(Offset(sx, cy), pt.scale)
                }
            }
        }

        items.sortByDescending { it.z }
        items.forEach { it.draw() }
    }

    private fun DrawScope.drawRearAutoRickshaw(x: Float, y: Float, s: Float, reacted: Boolean) {
        val w = 112f * s
        val h = 118f * s
        // Ground shadow
        drawOval(Color(0x55000000), Offset(x - w * 0.56f, y - 9f * s), Size(w * 1.12f, 18f * s))
        // Rear wheels
        drawRoundRect(Color(0xFF141821), Offset(x - w * 0.48f, y - 28f * s), Size(20f * s, 28f * s), CornerRadius(5f * s, 5f * s))
        drawRoundRect(Color(0xFF141821), Offset(x + w * 0.48f - 20f * s, y - 28f * s), Size(20f * s, 28f * s), CornerRadius(5f * s, 5f * s))
        // Green lower rear body
        drawRoundRect(Color(0xFF0E8A42), Offset(x - w * 0.46f, y - h * 0.48f), Size(w * 0.92f, h * 0.36f), CornerRadius(10f * s, 10f * s))
        // Bright yellow upper body
        drawRoundRect(Color(0xFFFFCA00), Offset(x - w * 0.44f, y - h * 0.86f), Size(w * 0.88f, h * 0.42f), CornerRadius(12f * s, 12f * s))
        // Black arched canopy roof
        drawRoundRect(Color(0xFF1E2330), Offset(x - w * 0.47f, y - h), Size(w * 0.94f, h * 0.22f), CornerRadius(14f * s, 14f * s))
        // Rear plastic window
        drawRoundRect(Color(0xFF28354D), Offset(x - w * 0.26f, y - h * 0.78f), Size(w * 0.52f, h * 0.22f), CornerRadius(6f * s, 6f * s))
        // Classic bright tail lights
        drawCircle(Color(0xFFFF1744), radius = 8f * s, center = Offset(x - w * 0.34f, y - h * 0.30f))
        drawCircle(Color(0xFFFF1744), radius = 8f * s, center = Offset(x + w * 0.34f, y - h * 0.30f))
        // Telangana Yellow Auto Plate
        drawRoundRect(Color(0xFFFFE500), Offset(x - w * 0.16f, y - h * 0.28f), Size(w * 0.32f, 14f * s), CornerRadius(3f * s, 3f * s))
        if (reacted) {
            drawCircle(Color(0xFFFFD600), radius = 16f * s, center = Offset(x, y - h - 22f * s))
            drawCircle(Color(0xFF0E8A42), radius = 7f * s, center = Offset(x, y - h - 22f * s))
        }
    }

    private fun DrawScope.drawRearTsrtcBus(x: Float, y: Float, s: Float, reacted: Boolean) {
        val w = 178f * s
        val h = 196f * s
        drawOval(Color(0x55000000), Offset(x - w * 0.55f, y - 10f * s), Size(w * 1.1f, 20f * s))
        // Dual rear tires
        drawRoundRect(Color(0xFF141821), Offset(x - w * 0.48f, y - 34f * s), Size(28f * s, 34f * s), CornerRadius(6f * s, 6f * s))
        drawRoundRect(Color(0xFF141821), Offset(x + w * 0.48f - 28f * s, y - 34f * s), Size(28f * s, 34f * s), CornerRadius(6f * s, 6f * s))
        // Cream Bus Body
        drawRoundRect(Color(0xFFFFF8E7), Offset(x - w * 0.48f, y - h), Size(w * 0.96f, h - 18f * s), CornerRadius(14f * s, 14f * s))
        // Iconic TSRTC Red Lower Band & Roof Cap
        drawRoundRect(Color(0xFFD92626), Offset(x - w * 0.48f, y - h * 0.44f), Size(w * 0.96f, h * 0.35f), CornerRadius(8f * s, 8f * s))
        drawRect(Color(0xFFD92626), Offset(x - w * 0.46f, y - h), Size(w * 0.92f, 18f * s))
        // Rear Windshield
        drawRoundRect(Color(0xFF2B384F), Offset(x - w * 0.38f, y - h * 0.84f), Size(w * 0.76f, h * 0.32f), CornerRadius(8f * s, 8f * s))
        // Brake Lights
        drawRoundRect(Color(0xFFFF1744), Offset(x - w * 0.42f, y - h * 0.28f), Size(20f * s, 12f * s), CornerRadius(4f * s, 4f * s))
        drawRoundRect(Color(0xFFFF1744), Offset(x + w * 0.42f - 20f * s, y - h * 0.28f), Size(20f * s, 12f * s), CornerRadius(4f * s, 4f * s))
        if (reacted) {
            drawCircle(Color(0xFF38E8FF), radius = 16f * s, center = Offset(x, y - h - 20f * s))
        }
    }

    private fun DrawScope.drawPovCow(x: Float, y: Float, s: Float, reacted: Boolean) {
        val w = 78f * s
        val h = 64f * s
        drawRoundRect(Color(0xFFFFFAF0), Offset(x - w * 0.4f, y - h * 0.85f), Size(w * 0.8f, h * 0.5f), CornerRadius(14f * s, 14f * s))
        drawCircle(Color(0xFFA16207), radius = 12f * s, center = Offset(x - 6f * s, y - h * 0.62f))
        drawCircle(Color(0xFFFFFAF0), radius = 16f * s, center = Offset(x + w * 0.34f, y - h * 0.82f))
        drawLine(Color(0xFFE7E0D3), Offset(x - w * 0.25f, y - h * 0.4f), Offset(x - w * 0.25f, y), (7f * s).coerceAtLeast(2f))
        drawLine(Color(0xFFE7E0D3), Offset(x + w * 0.25f, y - h * 0.4f), Offset(x + w * 0.25f, y), (7f * s).coerceAtLeast(2f))
        if (reacted) {
            drawCircle(Color(0xFFFF4081), radius = 12f * s, center = Offset(x + w * 0.34f, y - h * 1.15f))
        }
    }

    private fun DrawScope.drawPovChaiStall(x: Float, y: Float, s: Float) {
        val w = 110f * s
        val h = 112f * s
        drawRoundRect(Color(0xFF8D5524), Offset(x - w * 0.45f, y - h * 0.46f), Size(w * 0.9f, h * 0.46f), CornerRadius(6f * s, 6f * s))
        drawLine(Color(0xFF5D4037), Offset(x - w * 0.4f, y - h * 0.46f), Offset(x - w * 0.4f, y - h * 0.92f), (6f * s).coerceAtLeast(2f))
        drawLine(Color(0xFF5D4037), Offset(x + w * 0.4f, y - h * 0.46f), Offset(x + w * 0.4f, y - h * 0.92f), (6f * s).coerceAtLeast(2f))
        for (i in 0 until 5) {
            drawRect(
                color = if (i % 2 == 0) Color(0xFFFF6D00) else Color(0xFFFFF8E1),
                topLeft = Offset(x - w * 0.5f + i * (w * 0.2f), y - h),
                size = Size(w * 0.2f, 20f * s)
            )
        }
    }

    private fun DrawScope.drawPovStar(center: Offset, radius: Float) {
        drawCircle(Color(0x55FFD600), radius = radius * 1.4f, center = center)
        val starPath = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) radius else radius * 0.44f
            val angle = -PI / 2.0 + i * PI / 5.0
            val px = center.x + cos(angle).toFloat() * r
            val py = center.y + sin(angle).toFloat() * r
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(starPath, Color(0xFFFFD600))
        drawPath(starPath, Color(0xFFFF8F00), style = Stroke(width = (3f * (radius / 30f)).coerceAtLeast(1.2f)))
    }

    private fun DrawScope.drawPovChaiCup(center: Offset, s: Float) {
        val r = (36f * s).coerceAtLeast(7f)
        drawCircle(Color(0x66FF9100), radius = r * 1.25f, center = center)
        drawRoundRect(Color(0xFFFFFFFF), Offset(center.x - r * 0.55f, center.y - r * 0.45f), Size(r * 1.1f, r * 0.9f), CornerRadius(r * 0.25f, r * 0.25f))
        drawOval(Color(0xFFC67C4E), Offset(center.x - r * 0.45f, center.y - r * 0.55f), Size(r * 0.9f, r * 0.28f))
    }

    private fun DrawScope.drawPovFuelCan(center: Offset, s: Float) {
        val r = (36f * s).coerceAtLeast(7f)
        drawCircle(Color(0x66FF1744), radius = r * 1.25f, center = center)
        // Bright Red Indian Petrol Canister with Yellow Nozzle!
        drawRoundRect(
            color = Color(0xFFE53935),
            topLeft = Offset(center.x - r * 0.52f, center.y - r * 0.56f),
            size = Size(r * 1.04f, r * 1.15f),
            cornerRadius = CornerRadius(r * 0.2f, r * 0.2f)
        )
        drawRect(
            color = Color(0xFFFFD600),
            topLeft = Offset(center.x - r * 0.32f, center.y - r * 0.14f),
            size = Size(r * 0.64f, r * 0.34f)
        )
        drawLine(
            color = Color(0xFFFFD600),
            start = Offset(center.x + r * 0.2f, center.y - r * 0.56f),
            end = Offset(center.x + r * 0.48f, center.y - r * 0.85f),
            strokeWidth = (r * 0.18f).coerceAtLeast(2f),
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.drawPovTrophy(center: Offset, s: Float) {
        val r = (36f * s).coerceAtLeast(7f)
        drawCircle(Color(0x6638E8FF), radius = r * 1.3f, center = center)
        drawRoundRect(Color(0xFFFFCA28), Offset(center.x - r * 0.5f, center.y - r * 0.6f), Size(r, r * 0.85f), CornerRadius(r * 0.22f, r * 0.22f))
        drawRect(Color(0xFF795548), Offset(center.x - r * 0.42f, center.y + r * 0.36f), Size(r * 0.84f, r * 0.24f))
    }

    private fun DrawScope.drawQuad(
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        x3: Float, y3: Float,
        x4: Float, y4: Float,
        color: Color
    ) {
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
            lineTo(x3, y3)
            lineTo(x4, y4)
            close()
        }
        drawPath(path, color)
    }

    private fun interpolateSlice(slices: List<SlicePoint>, z: Float): SlicePoint? {
        if (slices.size < 2) return null
        // slices are sorted far (high z) to near (low z)
        for (i in 0 until slices.size - 1) {
            val a = slices[i]
            val b = slices[i + 1]
            if (z <= a.worldZ && z >= b.worldZ) {
                val span = (a.worldZ - b.worldZ).coerceAtLeast(0.001f)
                val t = (a.worldZ - z) / span
                return SlicePoint(
                    worldZ = z,
                    screenY = a.screenY + (b.screenY - a.screenY) * t,
                    centerX = a.centerX + (b.centerX - a.centerX) * t,
                    roadHalfWidth = a.roadHalfWidth + (b.roadHalfWidth - a.roadHalfWidth) * t,
                    scale = a.scale + (b.scale - a.scale) * t
                )
            }
        }
        return null
    }
}
