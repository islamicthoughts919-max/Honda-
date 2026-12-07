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
 * Deterministic road elevation, curvature, and Hyderabad street-life chunk generator.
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
            HyderabadEnvironment.CHARMINAR_OLD_CITY ->
                (sin(x * 0.025f) * 0.6f + sin(x * 0.06f) * 0.25f) * amp
            HyderabadEnvironment.NECKLACE_ROAD ->
                (sin(x * 0.022f) * 0.85f + cos(x * 0.048f) * 0.35f) * amp
            HyderabadEnvironment.HITEC_CITY ->
                (sin(x * 0.018f) * 1.1f + sin(x * 0.042f) * 0.35f) * amp
            HyderabadEnvironment.OUTER_RING_ROAD ->
                (sin(x * 0.028f) * 1.0f + sin(x * 0.055f) * 0.55f + cos(x * 0.014f) * 0.45f) * amp
        }
    }

    /**
     * Returns smooth road horizontal curvature (-1..+1) at [worldX] for Driving POV perspective bends.
     */
    fun curveAt(worldX: Float, environment: HyderabadEnvironment): Float {
        if (worldX <= 16f) return 0f
        val x = worldX - 16f
        return when (environment) {
            HyderabadEnvironment.CHARMINAR_OLD_CITY -> sin(x * 0.011f) * 0.38f
            HyderabadEnvironment.NECKLACE_ROAD -> sin(x * 0.013f) * 0.72f + cos(x * 0.006f) * 0.22f
            HyderabadEnvironment.HITEC_CITY -> sin(x * 0.009f) * 0.52f
            HyderabadEnvironment.OUTER_RING_ROAD -> sin(x * 0.010f) * 0.64f + cos(x * 0.019f) * 0.25f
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
     * Generates Indian road obstacles, collectibles (stars, Irani chai, fuel cans),
     * and multi-lane Hyderabad traffic between [fromX] and [toX].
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
        val lanes = listOf(-0.58f, 0f, 0.58f)

        for (seg in startSegment..endSegment) {
            val baseX = seg * 45f
            if (baseX < fromX || baseX >= toX) continue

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

            // Line of 3 golden stars along a smooth steering lane
            val starLane = lanes[seg % lanes.size]
            val starStartX = obstacleX - 2f
            for (s in 0 until 3) {
                val arcHeight = if (s == 1) 1.35f else 0.9f
                collectibles += Collectible(
                    id = id++,
                    worldX = starStartX + s * 4.5f,
                    altitudeOffset = arcHeight,
                    type = CollectibleType.GOLD_STAR,
                    lanePosition = starLane
                )
            }

            // Fuel can every 3rd segment, Irani Chai or Trophy on other segments
            val bonusType = when {
                seg % 3 == 0 -> CollectibleType.FUEL_CAN
                seg % 6 == 2 -> CollectibleType.HYD_TROPHY
                else -> CollectibleType.IRANI_CHAI
            }
            collectibles += Collectible(
                id = id++,
                worldX = baseX + 34f,
                altitudeOffset = 1.0f,
                type = bonusType,
                lanePosition = lanes[(seg + 1) % lanes.size]
            )

            // Authentic Hyderabad traffic & roadside landmarks across lanes & shoulders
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
                TrafficType.AUTO_RICKSHAW -> 8.0f + (seg % 3) * 1.2f
                TrafficType.TSRTC_BUS -> 9.6f
                TrafficType.ROADSIDE_COW -> 0f
                TrafficType.CHAI_STALL -> 0f
            }

            val trafficLane = when (trafficType) {
                TrafficType.ROADSIDE_COW -> if (seg % 2 == 0) -1.25f else 1.25f
                TrafficType.CHAI_STALL -> if (seg % 2 == 0) 1.38f else -1.38f
                TrafficType.AUTO_RICKSHAW -> if (seg % 2 == 0) -0.54f else 0.54f
                TrafficType.TSRTC_BUS -> if (seg % 2 == 0) 0.56f else -0.56f
            }

            traffic += TrafficEntity(
                id = id++,
                worldX = baseX + 26f,
                speedMps = trafficSpeed,
                type = trafficType,
                lanePosition = trafficLane,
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
