package com.example.domain.engine

import com.example.domain.model.Collectible
import com.example.domain.model.CollectibleType
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RoadObstacle
import com.example.domain.model.RoadObstacleType
import com.example.domain.model.TrafficEntity
import com.example.domain.model.TrafficType
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sin

/**
 * Deterministic road elevation and Hyderabad street-life chunk generator.
 * Produces repeatable, kid-friendly Indian road features tailored to each Hyderabad locale.
 */
class HyderabadRoadGenerator {

    data class GeneratedChunk(
        val obstacles: List<RoadObstacle>,
        val collectibles: List<Collectible>,
        val traffic: List<TrafficEntity>,
        val nextEntityId: Int
    )

    /**
     * Returns road surface height in meters at [worldX] for the given [environment].
     */
    fun elevationAt(worldX: Float, environment: HyderabadEnvironment): Float {
        if (worldX <= 12f) return 0f
        val x = worldX - 12f
        val amp = environment.hillAmplitude
        return when (environment) {
            HyderabadEnvironment.CHARMINAR_OLD_CITY -> {
                // Mostly flat bustling Old City road with subtle historic slope
                (sin(x * 0.025f) * 0.6f + sin(x * 0.06f) * 0.25f) * amp
            }
            HyderabadEnvironment.NECKLACE_ROAD -> {
                // Gentle lakeside boulevard curves and rolling promenade
                (sin(x * 0.022f) * 0.85f + cos(x * 0.048f) * 0.35f) * amp
            }
            HyderabadEnvironment.HITEC_CITY -> {
                // Iconic Cable Bridge arch + modern flyover spans
                val bridgeSpan = sin(x * 0.018f) * 1.1f
                val smoothWave = sin(x * 0.042f) * 0.35f
                (bridgeSpan + smoothWave) * amp
            }
            HyderabadEnvironment.OUTER_RING_ROAD -> {
                // Playful Deccan granite rolling hills great for kid-safe air time
                (sin(x * 0.028f) * 1.0f + sin(x * 0.055f) * 0.55f + cos(x * 0.014f) * 0.45f) * amp
            }
        }
    }

    /**
     * Returns road pitch angle in degrees (positive = uphill) at [worldX].
     */
    fun slopeDegreesAt(worldX: Float, environment: HyderabadEnvironment): Float {
        val delta = 0.6f
        val h1 = elevationAt(worldX - delta, environment)
        val h2 = elevationAt(worldX + delta, environment)
        val slope = (h2 - h1) / (2f * delta)
        return (atan(slope) * (180.0 / PI)).toFloat()
    }

    /**
     * Generates Indian road obstacles, collectibles, and Hyderabad traffic between [fromX] and [toX].
     */
    fun generateChunk(
        fromX: Float,
        toX: Float,
        environment: HyderabadEnvironment,
        startEntityId: Int
    ): GeneratedChunk {
        val obstacles = mutableListOf<RoadObstacle>()
        val collectibles = mutableListOf<Collectible>()
        val traffic = mutableListOf<TrafficEntity>()
        var id = startEntityId

        val startSegment = (fromX / 45f).toInt().coerceAtLeast(1)
        val endSegment = (toX / 45f).toInt()

        for (seg in startSegment..endSegment) {
            val baseX = seg * 45f
            if (baseX < fromX || baseX >= toX) continue

            // Place authentic Indian road obstacle every segment or alternate segments
            val obstacleType = when {
                environment == HyderabadEnvironment.CHARMINAR_OLD_CITY && seg % 2 == 0 ->
                    RoadObstacleType.SPEED_BREAKER
                seg % 3 == 0 -> RoadObstacleType.SPEED_BREAKER
                seg % 3 == 1 -> RoadObstacleType.RUMBLE_STRIP
                else -> RoadObstacleType.ROAD_PATCH
            }

            val obstacleX = baseX + 12f + ((seg * 7) % 10)
            obstacles += RoadObstacle(
                id = id++,
                worldX = obstacleX,
                widthMeters = when (obstacleType) {
                    RoadObstacleType.SPEED_BREAKER -> 2.4f
                    RoadObstacleType.RUMBLE_STRIP -> 3.6f
                    RoadObstacleType.ROAD_PATCH -> 2.8f
                },
                heightMeters = when (obstacleType) {
                    RoadObstacleType.SPEED_BREAKER -> 0.24f
                    RoadObstacleType.RUMBLE_STRIP -> 0.08f
                    RoadObstacleType.ROAD_PATCH -> 0.14f
                },
                type = obstacleType
            )

            // Arc of golden stars rewarding smooth jumps or cruising
            val starStartX = obstacleX - 2f
            for (s in 0 until 3) {
                val arcHeight = if (s == 1) 1.35f else 0.9f
                collectibles += Collectible(
                    id = id++,
                    worldX = starStartX + s * 4.2f,
                    altitudeOffset = arcHeight,
                    type = CollectibleType.GOLD_STAR
                )
            }

            // Irani Chai cup or Hyderabad Trophy every 2nd segment
            if (seg % 2 == 0) {
                val rewardType = if (seg % 6 == 0) {
                    CollectibleType.HYD_TROPHY
                } else {
                    CollectibleType.IRANI_CHAI
                }
                collectibles += Collectible(
                    id = id++,
                    worldX = baseX + 34f,
                    altitudeOffset = 1.05f,
                    type = rewardType
                )
            }

            // Authentic Hyderabad traffic & street life in background lane
            val trafficType = when (environment) {
                HyderabadEnvironment.CHARMINAR_OLD_CITY -> when (seg % 4) {
                    0 -> TrafficType.AUTO_RICKSHAW
                    1 -> TrafficType.CHAI_STALL
                    2 -> TrafficType.ROADSIDE_COW
                    else -> TrafficType.TSRTC_BUS
                }
                HyderabadEnvironment.NECKLACE_ROAD -> when (seg % 3) {
                    0 -> TrafficType.AUTO_RICKSHAW
                    1 -> TrafficType.CHAI_STALL
                    else -> TrafficType.TSRTC_BUS
                }
                HyderabadEnvironment.HITEC_CITY -> when (seg % 3) {
                    0 -> TrafficType.TSRTC_BUS
                    1 -> TrafficType.AUTO_RICKSHAW
                    else -> TrafficType.AUTO_RICKSHAW
                }
                HyderabadEnvironment.OUTER_RING_ROAD -> when (seg % 3) {
                    0 -> TrafficType.TSRTC_BUS
                    1 -> TrafficType.ROADSIDE_COW
                    else -> TrafficType.AUTO_RICKSHAW
                }
            }

            val trafficSpeed = when (trafficType) {
                TrafficType.AUTO_RICKSHAW -> 7.5f + (seg % 3) * 1.2f
                TrafficType.TSRTC_BUS -> 9.2f
                TrafficType.ROADSIDE_COW -> 0f
                TrafficType.CHAI_STALL -> 0f
            }

            traffic += TrafficEntity(
                id = id++,
                worldX = baseX + 26f,
                speedMps = trafficSpeed,
                type = trafficType,
                depthLayer = if (trafficType == TrafficType.CHAI_STALL || trafficType == TrafficType.ROADSIDE_COW) 0f else 1f
            )
        }

        return GeneratedChunk(
            obstacles = obstacles,
            collectibles = collectibles,
            traffic = traffic,
            nextEntityId = id
        )
    }

    fun landmarkCallout(environment: HyderabadEnvironment, milestoneIndex: Int): String {
        val list = when (environment) {
            HyderabadEnvironment.CHARMINAR_OLD_CITY -> listOf(
                "Charminar Arch Ahead!",
                "Laad Bazaar Sparkles!",
                "Nimrah Irani Chai Zone!",
                "Mecca Masjid Road!"
            )
            HyderabadEnvironment.NECKLACE_ROAD -> listOf(
                "Hussain Sagar Lake Breeze!",
                "Tank Bund Promenade!",
                "Lumbini Park View!",
                "Eat Street Cruiser!"
            )
            HyderabadEnvironment.HITEC_CITY -> listOf(
                "Durgam Cheruvu Cable Bridge!",
                "Cyber Towers Flyover!",
                "Hyderabad Metro Overhead!",
                "Mindspace Express!"
            )
            HyderabadEnvironment.OUTER_RING_ROAD -> listOf(
                "Deccan Granite Hills!",
                "Shamirpet Lake Curve!",
                "Gulmohar Blossom Highway!",
                "Outer Ring Road Cruise!"
            )
        }
        return list[milestoneIndex % list.size]
    }
}
