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
import com.example.domain.engine.HyderabadRoadGenerator
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RoadObstacle
import com.example.domain.model.RoadObstacleType
import com.example.domain.model.TimeOfDay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multi-layer console-style 2.5D parallax background and Indian road renderer for
 * Charminar Old City, Necklace Road / Hussain Sagar, HITEC Cable Bridge + Metro, and Deccan Hills ORR.
 */
object HyderabadEnvironmentRenderer {

    fun DrawScope.drawSkyAndBackdrop(
        environment: HyderabadEnvironment,
        timeOfDay: TimeOfDay,
        cameraWorldX: Float,
        metroTrainOffset: Float,
        elapsedSec: Float
    ) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.62f

        // 1. Vibrant Sky Gradient by TimeOfDay
        val skyColors = when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> when (environment) {
                HyderabadEnvironment.CHARMINAR_OLD_CITY -> listOf(Color(0xFF1CB5E0), Color(0xFF7CE8FF), Color(0xFFFFE7B8))
                HyderabadEnvironment.NECKLACE_ROAD -> listOf(Color(0xFF0099DC), Color(0xFF56CCF2), Color(0xFFD6F7FF))
                HyderabadEnvironment.HITEC_CITY -> listOf(Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFFDBEAFE))
                HyderabadEnvironment.OUTER_RING_ROAD -> listOf(Color(0xFF0EA5E9), Color(0xFF7DD3FC), Color(0xFFFEF3C7))
            }
            TimeOfDay.GOLDEN_SUNSET -> listOf(Color(0xFF4A1D75), Color(0xFFE95D6F), Color(0xFFFFB549))
            TimeOfDay.FESTIVE_EVENING -> listOf(Color(0xFF0A0F2E), Color(0xFF1A2368), Color(0xFF332D82))
        }

        drawRect(
            brush = Brush.verticalGradient(colors = skyColors, startY = 0f, endY = horizonY + 80f),
            size = Size(w, horizonY + 80f)
        )

        // 2. Sun, Moon & Twinkling Stars
        when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> {
                val sunPos = Offset(w * 0.82f, h * 0.16f)
                drawCircle(color = Color(0x44FFE082), radius = 62f, center = sunPos)
                drawCircle(color = Color(0xFFFFD54F), radius = 34f, center = sunPos)
            }
            TimeOfDay.GOLDEN_SUNSET -> {
                val sunPos = Offset(w * 0.72f, horizonY - h * 0.14f)
                drawCircle(color = Color(0x44FFAB40), radius = 84f, center = sunPos)
                drawCircle(color = Color(0xFFFFE082), radius = 44f, center = sunPos)
            }
            TimeOfDay.FESTIVE_EVENING -> {
                // Crescent Moon & Stars
                val moonPos = Offset(w * 0.84f, h * 0.15f)
                drawCircle(color = Color(0xFFFFF8DC), radius = 26f, center = moonPos)
                drawCircle(color = Color(0xFF101742), radius = 22f, center = Offset(moonPos.x + 10f, moonPos.y - 4f))
                for (i in 0 until 24) {
                    val sx = ((i * 97 + 31) % 100) / 100f * w
                    val sy = ((i * 53 + 17) % 100) / 100f * (horizonY * 0.65f)
                    val twinkle = 0.45f + 0.55f * sin(elapsedSec * 3f + i).coerceIn(-1f, 1f)
                    drawCircle(
                        color = Color(0xFFFFF9C4).copy(alpha = twinkle),
                        radius = if (i % 3 == 0) 3.2f else 2f,
                        center = Offset(sx, sy)
                    )
                }
            }
        }

        // 3. Fluffy Stylized Clouds
        val cloudColor = when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> Color(0xEEFFFFFF)
            TimeOfDay.GOLDEN_SUNSET -> Color(0xCCFFD2A6)
            TimeOfDay.FESTIVE_EVENING -> Color(0x337E8CE0)
        }
        val cloudScroll = (cameraWorldX * 4f + elapsedSec * 6f)
        for (c in 0 until 5) {
            val spacing = w * 0.34f + 160f
            val cx = ((c * spacing - cloudScroll) % (spacing * 5f) + spacing * 5f) % (spacing * 5f) - 100f
            val cy = h * (0.11f + (c % 3) * 0.07f)
            drawCloud(Offset(cx, cy), scale = 0.85f + (c % 2) * 0.3f, color = cloudColor)
        }

        // 4. Environment-Specific Iconic Hyderabad Landmarks (Far Parallax)
        when (environment) {
            HyderabadEnvironment.CHARMINAR_OLD_CITY -> drawCharminarSkyline(cameraWorldX, horizonY, timeOfDay)
            HyderabadEnvironment.NECKLACE_ROAD -> drawNecklaceRoadLake(cameraWorldX, horizonY, timeOfDay, elapsedSec)
            HyderabadEnvironment.HITEC_CITY -> drawHitecCityBridgeAndMetro(cameraWorldX, horizonY, timeOfDay, metroTrainOffset, elapsedSec)
            HyderabadEnvironment.OUTER_RING_ROAD -> drawDeccanHillsOrr(cameraWorldX, horizonY, timeOfDay)
        }

        // 5. Midground Trees & Hyderabad Streetlamps
        drawRoadsidePolesAndTrees(environment, timeOfDay, cameraWorldX, horizonY)
    }

    fun DrawScope.drawIndianRoadSurface(
        cameraWorldX: Float,
        pixelsPerMeter: Float,
        bikeScreenX: Float,
        baseRoadScreenY: Float,
        environment: HyderabadEnvironment,
        roadGenerator: HyderabadRoadGenerator,
        obstacles: List<RoadObstacle>
    ) {
        val w = size.width
        val h = size.height
        val stepPx = 18f

        fun worldToScreenY(worldX: Float): Float {
            val elev = roadGenerator.elevationAt(worldX, environment)
            return baseRoadScreenY - elev * pixelsPerMeter
        }

        // Build terrain top-edge points
        val roadTopPath = Path()
        val shoulderPath = Path()
        val grassPath = Path()

        val firstWorldX = cameraWorldX + (0f - bikeScreenX) / pixelsPerMeter
        val firstY = worldToScreenY(firstWorldX)

        grassPath.moveTo(0f, firstY - 26f)
        shoulderPath.moveTo(0f, firstY - 8f)
        roadTopPath.moveTo(0f, firstY)

        var sx = 0f
        while (sx <= w + stepPx) {
            val wx = cameraWorldX + (sx - bikeScreenX) / pixelsPerMeter
            val sy = worldToScreenY(wx)
            grassPath.lineTo(sx, sy - 24f)
            shoulderPath.lineTo(sx, sy - 6f)
            roadTopPath.lineTo(sx, sy)
            sx += stepPx
        }

        grassPath.lineTo(w + stepPx, h)
        grassPath.lineTo(0f, h)
        grassPath.close()

        shoulderPath.lineTo(w + stepPx, h)
        shoulderPath.lineTo(0f, h)
        shoulderPath.close()

        roadTopPath.lineTo(w + stepPx, h)
        roadTopPath.lineTo(0f, h)
        roadTopPath.close()

        val vergeColor = when (environment) {
            HyderabadEnvironment.CHARMINAR_OLD_CITY -> Color(0xFFD7A86E)
            HyderabadEnvironment.NECKLACE_ROAD -> Color(0xFF2EB872)
            HyderabadEnvironment.HITEC_CITY -> Color(0xFF34B37A)
            HyderabadEnvironment.OUTER_RING_ROAD -> Color(0xFF4CAF50)
        }
        drawPath(path = grassPath, color = vergeColor)
        drawPath(path = shoulderPath, color = Color(0xFFC89F6E))

        // Asphalt surface with depth gradient
        drawPath(
            path = roadTopPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF454B5E), Color(0xFF2B3040), Color(0xFF1D212E)),
                startY = baseRoadScreenY - 60f,
                endY = h
            )
        )

        // Crisp white road curb line + Indian dashed yellow/white lane dividers
        val curbPath = Path()
        curbPath.moveTo(0f, firstY + 4f)
        var cx = 0f
        while (cx <= w + stepPx) {
            val wx = cameraWorldX + (cx - bikeScreenX) / pixelsPerMeter
            curbPath.lineTo(cx, worldToScreenY(wx) + 4f)
            cx += stepPx
        }
        drawPath(
            path = curbPath,
            color = Color(0xDDE2E8F0),
            style = Stroke(width = 3.5f)
        )

        // Scrolling lane dashes
        val dashSpacingMeters = 10f
        val startDashIndex = ((cameraWorldX - 20f) / dashSpacingMeters).toInt()
        val endDashIndex = ((cameraWorldX + 70f) / dashSpacingMeters).toInt()
        for (d in startDashIndex..endDashIndex) {
            val wx1 = d * dashSpacingMeters
            val wx2 = wx1 + 4.5f
            val x1 = bikeScreenX + (wx1 - cameraWorldX) * pixelsPerMeter
            val x2 = bikeScreenX + (wx2 - cameraWorldX) * pixelsPerMeter
            if (x2 < -20f || x1 > w + 20f) continue
            val y1 = worldToScreenY(wx1) + 42f
            val y2 = worldToScreenY(wx2) + 42f
            drawLine(
                color = Color(0xCCFFE082),
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }

        // Draw Indian Speed Breakers, Rumble Strips, and Road Patches
        for (obs in obstacles) {
            val screenX = bikeScreenX + (obs.worldX - cameraWorldX) * pixelsPerMeter
            if (screenX < -100f || screenX > w + 100f) continue
            val roadY = worldToScreenY(obs.worldX)
            val obsW = obs.widthMeters * pixelsPerMeter

            when (obs.type) {
                RoadObstacleType.SPEED_BREAKER -> {
                    // Authentic Hyderabad black & yellow/white striped speed breaker hump
                    val humpPath = Path().apply {
                        moveTo(screenX - obsW * 0.5f, roadY + 28f)
                        quadraticTo(screenX, roadY - 14f, screenX + obsW * 0.5f, roadY + 28f)
                        close()
                    }
                    drawPath(path = humpPath, color = Color(0xFF1F2430))
                    // Bright yellow warning stripes
                    for (stripe in -1..1) {
                        val sxStripe = screenX + stripe * (obsW * 0.24f)
                        drawRoundRect(
                            color = Color(0xFFFFD600),
                            topLeft = Offset(sxStripe - 5f, roadY + 2f),
                            size = Size(10f, 22f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }
                }
                RoadObstacleType.RUMBLE_STRIP -> {
                    for (bar in 0 until 5) {
                        val bx = screenX - obsW * 0.45f + bar * (obsW * 0.22f)
                        drawLine(
                            color = Color(0xFFFFF8E1),
                            start = Offset(bx, roadY + 6f),
                            end = Offset(bx - 6f, roadY + 54f),
                            strokeWidth = 5f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                RoadObstacleType.ROAD_PATCH -> {
                    drawOval(
                        color = Color(0xFF1A1E2A),
                        topLeft = Offset(screenX - obsW * 0.45f, roadY + 14f),
                        size = Size(obsW * 0.9f, 22f)
                    )
                    drawOval(
                        color = Color(0xFF64748B),
                        topLeft = Offset(screenX - obsW * 0.45f, roadY + 14f),
                        size = Size(obsW * 0.9f, 22f),
                        style = Stroke(width = 2.5f)
                    )
                }
            }
        }
    }

    private fun DrawScope.drawCharminarSkyline(
        cameraWorldX: Float,
        horizonY: Float,
        timeOfDay: TimeOfDay
    ) {
        val w = size.width
        val isLit = timeOfDay != TimeOfDay.SUNNY_MORNING
        val stoneBase = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF6B5344) else Color(0xFFE6C291)
        val stoneDark = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF47352B) else Color(0xFFC49964)

        // Far bazaar domes
        val scrollFar = cameraWorldX * 8f
        val tileW = 420f
        val startTile = (scrollFar / tileW).toInt() - 1
        for (t in startTile..startTile + (w / tileW).toInt() + 2) {
            val baseX = t * tileW - scrollFar
            // Iconic Charminar monument silhouette + 4 ornate minarets
            val cmX = baseX + 180f
            // Central square structure
            drawRect(
                color = stoneBase,
                topLeft = Offset(cmX - 58f, horizonY - 120f),
                size = Size(116f, 125f)
            )
            // Grand central arch
            drawArc(
                color = Color(0xFF2C2338),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cmX - 30f, horizonY - 68f),
                size = Size(60f, 70f)
            )
            drawRect(
                color = Color(0xFF2C2338),
                topLeft = Offset(cmX - 30f, horizonY - 34f),
                size = Size(60f, 38f)
            )
            // 4 iconic minarets (2 front tall, 2 rear slightly inset)
            val minaretOffsets = listOf(-64f to 198f, -38f to 176f, 38f to 176f, 64f to 198f)
            for ((mx, mh) in minaretOffsets) {
                drawRect(
                    color = if (mx == -64f || mx == 64f) stoneBase else stoneDark,
                    topLeft = Offset(cmX + mx - 10f, horizonY - mh),
                    size = Size(20f, mh + 5f)
                )
                // Minaret balconies
                drawRect(
                    color = stoneDark,
                    topLeft = Offset(cmX + mx - 14f, horizonY - mh + 48f),
                    size = Size(28f, 7f)
                )
                drawRect(
                    color = stoneDark,
                    topLeft = Offset(cmX + mx - 14f, horizonY - mh + 102f),
                    size = Size(28f, 7f)
                )
                // Onion dome top
                drawCircle(
                    color = if (isLit) Color(0xFFFFD54F) else Color(0xFFF5DEB3),
                    radius = 12f,
                    center = Offset(cmX + mx, horizonY - mh - 4f)
                )
            }
            // Golden festive lighting garland on Charminar
            if (isLit) {
                for (dot in 0..8) {
                    drawCircle(
                        color = Color(0xFFFFE082),
                        radius = 3f,
                        center = Offset(cmX - 52f + dot * 13f, horizonY - 110f)
                    )
                }
            }

            // Colorful Laad Bazaar shop awnings alongside
            val shopColors = listOf(Color(0xFFE53935), Color(0xFFFFB300), Color(0xFF00ACC1))
            for (s in 0 until 3) {
                val sx = baseX + s * 62f - 10f
                drawRect(
                    color = stoneDark,
                    topLeft = Offset(sx, horizonY - 64f),
                    size = Size(54f, 68f)
                )
                drawRect(
                    color = shopColors[s % shopColors.size],
                    topLeft = Offset(sx - 3f, horizonY - 38f),
                    size = Size(60f, 12f)
                )
            }
        }
    }

    private fun DrawScope.drawNecklaceRoadLake(
        cameraWorldX: Float,
        horizonY: Float,
        timeOfDay: TimeOfDay,
        elapsedSec: Float
    ) {
        val w = size.width
        val lakeTopY = horizonY - 96f

        // Distant Hyderabad city skyline across Hussain Sagar
        val scrollFar = cameraWorldX * 5f
        for (b in 0 until 18) {
            val bx = ((b * 90f - scrollFar) % (w + 180f) + (w + 180f)) % (w + 180f) - 90f
            val bh = 38f + (b * 23 % 54)
            drawRect(
                color = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFF1F2A5E) else Color(0xFF5D7CA6),
                topLeft = Offset(bx, lakeTopY - bh),
                size = Size(52f, bh + 4f)
            )
        }

        // Iconic Buddha Statue Island in Hussain Sagar Lake
        val statueX = ((w * 0.65f - cameraWorldX * 3.5f) % (w + 260f) + (w + 260f)) % (w + 260f) - 80f
        drawRoundRect(
            color = Color(0xFF8D6E63),
            topLeft = Offset(statueX - 38f, lakeTopY + 10f),
            size = Size(76f, 16f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Statue silhouette
        val statueColor = if (timeOfDay == TimeOfDay.FESTIVE_EVENING) Color(0xFFFFE082) else Color(0xFF334155)
        drawRect(
            color = statueColor,
            topLeft = Offset(statueX - 9f, lakeTopY - 56f),
            size = Size(18f, 66f)
        )
        drawCircle(
            color = statueColor,
            radius = 9f,
            center = Offset(statueX, lakeTopY - 64f)
        )

        // Sparkling Hussain Sagar Lake Water
        val waterColors = when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> listOf(Color(0xFF00B4D8), Color(0xFF0077B6))
            TimeOfDay.GOLDEN_SUNSET -> listOf(Color(0xFFFF8A65), Color(0xFF00838F))
            TimeOfDay.FESTIVE_EVENING -> listOf(Color(0xFF0F2B5B), Color(0xFF071738))
        }
        drawRect(
            brush = Brush.verticalGradient(waterColors, startY = lakeTopY + 12f, endY = horizonY + 10f),
            topLeft = Offset(0f, lakeTopY + 12f),
            size = Size(w, horizonY - lakeTopY)
        )

        // Animated water sparkles
        for (i in 0 until 16) {
            val sx = ((i * 83f - cameraWorldX * 14f) % w + w) % w
            val sy = lakeTopY + 22f + (i % 4) * 16f
            val alpha = 0.35f + 0.45f * sin(elapsedSec * 4f + i).coerceIn(-1f, 1f)
            drawLine(
                color = Color(0xFFFFF8E1).copy(alpha = alpha),
                start = Offset(sx, sy),
                end = Offset(sx + 22f, sy),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }

    private fun DrawScope.drawHitecCityBridgeAndMetro(
        cameraWorldX: Float,
        horizonY: Float,
        timeOfDay: TimeOfDay,
        metroTrainOffset: Float,
        elapsedSec: Float
    ) {
        val w = size.width
        val isLit = timeOfDay != TimeOfDay.SUNNY_MORNING

        // Cyber Towers & Glass IT Park Skyline
        val scrollFar = cameraWorldX * 7f
        val tileW = 460f
        val startTile = (scrollFar / tileW).toInt() - 1
        for (t in startTile..startTile + (w / tileW).toInt() + 2) {
            val bx = t * tileW - scrollFar
            // Iconic cylindrical Cyber Towers
            drawRoundRect(
                color = if (isLit) Color(0xFF283569) else Color(0xFF7CA4CC),
                topLeft = Offset(bx + 20f, horizonY - 140f),
                size = Size(86f, 145f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // Glass windows
            for (row in 0 until 6) {
                drawLine(
                    color = if (isLit) Color(0xFFFFD54F) else Color(0xFFDBEAFE),
                    start = Offset(bx + 28f, horizonY - 126f + row * 19f),
                    end = Offset(bx + 98f, horizonY - 126f + row * 19f),
                    strokeWidth = 4f
                )
            }

            // Iconic Durgam Cheruvu Cable-Stayed Bridge Pylon & Glowing Cables!
            val pylonX = bx + 260f
            val pylonTopY = horizonY - 190f
            val cableColor = if (isLit) {
                val hueShift = ((elapsedSec * 0.5f + t) % 2f)
                if (hueShift < 1f) Color(0xFF38E8FF) else Color(0xFFFF6EC7)
            } else {
                Color(0xFFE2E8F0)
            }
            for (c in 1..6) {
                val spread = c * 22f
                drawLine(
                    color = cableColor.copy(alpha = 0.85f),
                    start = Offset(pylonX, pylonTopY + c * 10f),
                    end = Offset(pylonX - spread, horizonY - 35f),
                    strokeWidth = 2.4f
                )
                drawLine(
                    color = cableColor.copy(alpha = 0.85f),
                    start = Offset(pylonX, pylonTopY + c * 10f),
                    end = Offset(pylonX + spread, horizonY - 35f),
                    strokeWidth = 2.4f
                )
            }
            // Twin A-frame pylon legs
            drawLine(
                color = Color(0xFFF1F5F9),
                start = Offset(pylonX, pylonTopY),
                end = Offset(pylonX - 24f, horizonY + 5f),
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFF1F5F9),
                start = Offset(pylonX, pylonTopY),
                end = Offset(pylonX + 24f, horizonY + 5f),
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )
        }

        // Elevated Hyderabad Metro Viaduct + Gliding Teal/White Metro Train!
        val viaductY = horizonY - 66f
        drawRect(
            color = Color(0xFFCBD5E1),
            topLeft = Offset(0f, viaductY),
            size = Size(w, 12f)
        )
        val pillarScroll = (cameraWorldX * 18f) % 160f
        var px = -pillarScroll
        while (px < w + 80f) {
            drawRect(
                color = Color(0xFF94A3B8),
                topLeft = Offset(px, viaductY + 12f),
                size = Size(16f, horizonY - viaductY),
            )
            px += 160f
        }

        // Animated Hyderabad Metro Train gliding overhead
        val trainX = w - ((metroTrainOffset * 1.4f) % (w + 480f)) + 160f
        for (coach in 0 until 3) {
            val cx = trainX + coach * 106f
            drawRoundRect(
                color = Color(0xFFF8FAFC),
                topLeft = Offset(cx, viaductY - 26f),
                size = Size(98f, 26f),
                cornerRadius = CornerRadius(7f, 7f)
            )
            // Iconic Hyderabad Metro teal stripe
            drawRect(
                color = Color(0xFF00B4A6),
                topLeft = Offset(cx + 2f, viaductY - 10f),
                size = Size(94f, 6f)
            )
            // Coach windows
            for (win in 0 until 4) {
                drawRoundRect(
                    color = if (isLit) Color(0xFFFFF59D) else Color(0xFF1E293B),
                    topLeft = Offset(cx + 10f + win * 21f, viaductY - 21f),
                    size = Size(15f, 9f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }
        }
    }

    private fun DrawScope.drawDeccanHillsOrr(
        cameraWorldX: Float,
        horizonY: Float,
        timeOfDay: TimeOfDay
    ) {
        val w = size.width
        val farHillColor = when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> Color(0xFF5C8D76)
            TimeOfDay.GOLDEN_SUNSET -> Color(0xFF7B4362)
            TimeOfDay.FESTIVE_EVENING -> Color(0xFF1C2754)
        }
        val nearHillColor = when (timeOfDay) {
            TimeOfDay.SUNNY_MORNING -> Color(0xFF3E7B58)
            TimeOfDay.GOLDEN_SUNSET -> Color(0xFF563150)
            TimeOfDay.FESTIVE_EVENING -> Color(0xFF141D42)
        }

        // Rolling Deccan Plateau hills
        val farPath = Path().apply {
            moveTo(0f, horizonY + 10f)
            var x = 0f
            while (x <= w + 24f) {
                val wx = x + cameraWorldX * 5f
                val y = horizonY - 75f - sin(wx * 0.008f) * 38f - cos(wx * 0.017f) * 18f
                lineTo(x, y)
                x += 24f
            }
            lineTo(w + 24f, horizonY + 20f)
            close()
        }
        drawPath(farPath, farHillColor)

        val nearPath = Path().apply {
            moveTo(0f, horizonY + 20f)
            var x = 0f
            while (x <= w + 24f) {
                val wx = x + cameraWorldX * 11f
                val y = horizonY - 38f - sin(wx * 0.012f) * 26f
                lineTo(x, y)
                x += 24f
            }
            lineTo(w + 24f, horizonY + 20f)
            close()
        }
        drawPath(nearPath, nearHillColor)

        // Iconic Hyderabad Deccan Granite Boulders perched on hills
        val boulderScroll = cameraWorldX * 14f
        val spacing = 260f
        val startB = (boulderScroll / spacing).toInt() - 1
        for (b in startB..startB + (w / spacing).toInt() + 2) {
            val bx = b * spacing - boulderScroll
            drawOval(
                color = Color(0xFF78716C),
                topLeft = Offset(bx, horizonY - 56f),
                size = Size(58f, 40f)
            )
            drawOval(
                color = Color(0xFFA8A29E),
                topLeft = Offset(bx + 12f, horizonY - 78f),
                size = Size(34f, 28f)
            )
        }
    }

    private fun DrawScope.drawRoadsidePolesAndTrees(
        environment: HyderabadEnvironment,
        timeOfDay: TimeOfDay,
        cameraWorldX: Float,
        horizonY: Float
    ) {
        val w = size.width
        val isLit = timeOfDay != TimeOfDay.SUNNY_MORNING
        val spacing = 190f
        val scroll = cameraWorldX * 26f
        val startIdx = (scroll / spacing).toInt() - 1

        for (i in startIdx..startIdx + (w / spacing).toInt() + 2) {
            val x = i * spacing - scroll
            if (i % 2 == 0) {
                // Hyderabad Streetlamp
                drawLine(
                    color = Color(0xFF475569),
                    start = Offset(x, horizonY + 4f),
                    end = Offset(x, horizonY - 82f),
                    strokeWidth = 5f
                )
                drawLine(
                    color = Color(0xFF475569),
                    start = Offset(x, horizonY - 82f),
                    end = Offset(x + 18f, horizonY - 78f),
                    strokeWidth = 4f
                )
                if (isLit) {
                    drawCircle(
                        color = Color(0x55FFE082),
                        radius = 28f,
                        center = Offset(x + 18f, horizonY - 74f)
                    )
                    drawCircle(
                        color = Color(0xFFFFF59D),
                        radius = 6f,
                        center = Offset(x + 18f, horizonY - 75f)
                    )
                }
            } else {
                // Tropical Palm or Gulmohar Blossom Tree
                drawLine(
                    color = Color(0xFF6D4C41),
                    start = Offset(x, horizonY + 6f),
                    end = Offset(x + 4f, horizonY - 54f),
                    strokeWidth = 8f,
                    cap = StrokeCap.Round
                )
                val canopyColor = when (environment) {
                    HyderabadEnvironment.OUTER_RING_ROAD -> Color(0xFFFF5722) // Vibrant Gulmohar orange!
                    else -> Color(0xFF22C55E)
                }
                val highlightColor = when (environment) {
                    HyderabadEnvironment.OUTER_RING_ROAD -> Color(0xFFFFAB40)
                    else -> Color(0xFF4ADE80)
                }
                drawCircle(color = canopyColor, radius = 26f, center = Offset(x + 4f, horizonY - 62f))
                drawCircle(color = highlightColor, radius = 17f, center = Offset(x - 6f, horizonY - 70f))
            }
        }
    }

    private fun DrawScope.drawCloud(center: Offset, scale: Float, color: Color) {
        drawCircle(color = color, radius = 24f * scale, center = center)
        drawCircle(color = color, radius = 18f * scale, center = Offset(center.x - 20f * scale, center.y + 6f * scale))
        drawCircle(color = color, radius = 20f * scale, center = Offset(center.x + 22f * scale, center.y + 5f * scale))
    }
}
