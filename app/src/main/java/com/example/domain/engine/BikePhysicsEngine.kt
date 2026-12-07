package com.example.domain.engine

import com.example.domain.model.BikeState
import com.example.domain.model.CollectibleType
import com.example.domain.model.ControlInput
import com.example.domain.model.GameEvent
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RideMode
import com.example.domain.model.RoadObstacleType
import com.example.domain.model.SimulationSnapshot
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Pure Kotlin 2.5D motorcycle physics engine tuned after the smooth 162.7cc Honda Unicorn 160.
 * Features a 5-speed automatic-assisted gearbox, kid-friendly balance & wheelie dynamics,
 * Indian speed-breaker suspension response, and frustration-free wobble recovery.
 */
class BikePhysicsEngine(
    private val roadGenerator: HyderabadRoadGenerator = HyderabadRoadGenerator()
) {
    companion object {
        private const val GRAVITY = 21.5f
        private const val WHEEL_RADIUS_METERS = 0.32f
        private const val IDLE_RPM = 1250f
        private const val MAX_RPM = 8400f
        private const val CHUNK_LOOKAHEAD_METERS = 240f
        private const val CHUNK_CLEANUP_BEHIND_METERS = 45f
    }

    fun createInitialSnapshot(environment: HyderabadEnvironment): SimulationSnapshot {
        val initialChunk = roadGenerator.generateChunk(
            fromX = 35f,
            toX = CHUNK_LOOKAHEAD_METERS,
            environment = environment,
            startEntityId = 1
        )
        return SimulationSnapshot(
            bike = BikeState(
                worldX = 0f,
                altitudeY = roadGenerator.elevationAt(0f, environment),
                rpm = IDLE_RPM,
                gear = 0
            ),
            obstacles = initialChunk.obstacles,
            collectibles = initialChunk.collectibles,
            traffic = initialChunk.traffic,
            generatedUpToX = CHUNK_LOOKAHEAD_METERS,
            nextEntityId = initialChunk.nextEntityId,
            activeBanner = "Welcome to ${environment.title}!",
            bannerTimerSec = 2.6f
        )
    }

    fun step(
        snapshot: SimulationSnapshot,
        input: ControlInput,
        environment: HyderabadEnvironment,
        rideMode: RideMode,
        dtSec: Float
    ): Pair<SimulationSnapshot, List<GameEvent>> {
        val dt = dtSec.coerceIn(0.001f, 0.05f)
        val events = mutableListOf<GameEvent>()
        var bike = snapshot.bike
        var stats = snapshot.stats
        var banner = snapshot.activeBanner
        var bannerTimer = max(0f, snapshot.bannerTimerSec - dt)
        if (bannerTimer <= 0f) banner = null

        val boostActive = bike.chaiBoostTimer > 0f
        val maxSpeedMps = (environment.maxCruiseKmh / 3.6f) * if (boostActive) 1.18f else 1.0f

        // 1. Longitudinal acceleration, Honda Unicorn linear torque, and braking
        val slopeDeg = roadGenerator.slopeDegreesAt(bike.worldX, environment)
        val slopeAccel = -slopeDeg * 0.14f // gentle uphill resistance / downhill assist

        var speed = bike.speedMps
        if (bike.wobbleRecoveryTimer <= 0f) {
            val throttleAccel = if (input.throttle) {
                val baseTorque = if (boostActive) 12.8f else 9.6f
                // Unicorn signature strong low-mid torque tapering near top speed
                val speedRatio = (speed / maxSpeedMps).coerceIn(0f, 1f)
                baseTorque * (1.05f - 0.58f * speedRatio)
            } else {
                0f
            }

            val brakeDecel = if (input.brake) {
                if (speed > 0.2f) -16.5f else 0f
            } else {
                0f
            }

            val dragDecel = -(0.55f + 0.016f * speed * speed)
            val netAccel = throttleAccel + brakeDecel + (if (speed > 0.1f) dragDecel else 0f) +
                if (bike.isGrounded) slopeAccel else 0f

            speed = (speed + netAccel * dt).coerceIn(0f, maxSpeedMps)
            if (!input.throttle && speed < 0.18f) speed = 0f
        } else {
            // Gently slow during kid-safe wobble recovery
            speed = (speed - 8f * dt).coerceAtLeast(2.5f)
        }

        // 2. 5-Speed Gearbox & Realistic RPM curve
        val speedKmh = speed * 3.6f
        val newGear = computeGear(speedKmh, input.throttle)
        if (newGear != bike.gear && newGear > 0 && bike.gear > 0) {
            events += GameEvent.GearShifted(newGear)
        }
        val targetRpm = computeTargetRpm(speedKmh, newGear, input.throttle, boostActive)
        val rpmSmooth = bike.rpm + (targetRpm - bike.rpm) * (dt * 9.5f).coerceAtMost(1f)

        // 3. Advance forward position & wheel spin
        val newWorldX = bike.worldX + speed * dt
        val newWheelRot = bike.wheelRotationRad + (speed * dt) / WHEEL_RADIUS_METERS

        // 4. Vertical motion, terrain following, and suspension
        val groundY = roadGenerator.elevationAt(newWorldX, environment)
        var altitudeY = bike.altitudeY
        var verticalVel = bike.verticalVelocity
        var isGrounded = bike.isGrounded
        var frontSusp = max(0f, bike.frontSuspension - dt * 4.5f)
        var rearSusp = max(0f, bike.rearSuspension - dt * 4.5f)

        if (isGrounded) {
            val prevGroundY = roadGenerator.elevationAt(bike.worldX, environment)
            val groundVelY = (groundY - prevGroundY) / dt
            // Launch into kid-safe mini air-time over steep Deccan crests at high speed
            val nextSlope = roadGenerator.slopeDegreesAt(newWorldX + 1.5f, environment)
            if (speedKmh > 64f && slopeDeg > 4.5f && nextSlope < slopeDeg - 4.2f) {
                isGrounded = false
                verticalVel = (groundVelY * 0.92f).coerceIn(3.0f, 7.5f)
                altitudeY = groundY + verticalVel * dt
            } else {
                altitudeY = groundY
                verticalVel = groundVelY
            }
        } else {
            verticalVel -= GRAVITY * dt
            altitudeY += verticalVel * dt
            if (altitudeY <= groundY) {
                val impact = abs(verticalVel)
                altitudeY = groundY
                verticalVel = 0f
                isGrounded = true
                val suspHit = (impact / 11f).coerceIn(0.15f, 1f)
                frontSusp = max(frontSusp, suspHit)
                rearSusp = max(rearSusp, suspHit)
            }
        }

        // 5. Pitch / Wheelie & Kid-Friendly Balance Physics
        var pitchDeg = bike.pitchDeg
        var pitchVel = bike.pitchVelocity
        var wobbleTimer = max(0f, bike.wobbleRecoveryTimer - dt)
        var wheelieDuration = bike.wheelieDurationSec
        var isWheelie = false

        val balanceTorque = when {
            input.leanBack && !input.leanForward -> {
                val moveFactor = if (speed > 2.2f || !isGrounded) 1f else 0.25f
                (if (rideMode == RideMode.PRO_BALANCE) 165f else 130f) * moveFactor
            }
            input.leanForward && !input.leanBack -> {
                if (rideMode == RideMode.PRO_BALANCE) -160f else -130f
            }
            else -> 0f
        }

        // Acceleration naturally gives a slight nose lift; braking gives subtle front fork dive
        val accelPitchTorque = when {
            input.throttle && speedKmh in 6f..55f -> 26f
            input.brake && speedKmh > 12f -> {
                frontSusp = max(frontSusp, 0.45f)
                -38f
            }
            else -> 0f
        }

        // Restoring spring toward road slope (stronger in Easy Kids mode)
        val targetNeutralPitch = if (isGrounded) slopeDeg * 0.85f else 0f
        val restoringStrength = when {
            wobbleTimer > 0f -> 18f
            rideMode == RideMode.EASY_CRUISER -> 9.2f
            else -> 4.6f
        }
        val damping = if (rideMode == RideMode.EASY_CRUISER) 6.5f else 4.2f

        val pitchAccel = balanceTorque + accelPitchTorque -
            (pitchDeg - targetNeutralPitch) * restoringStrength -
            pitchVel * damping

        pitchVel += pitchAccel * dt
        pitchDeg += pitchVel * dt

        // Kid-safe bounds: if over-rotated in Pro mode, do a playful bouncy wobble recovery!
        val maxSafeWheelie = if (rideMode == RideMode.EASY_CRUISER) 42f else 66f
        val minSafeNose = if (rideMode == RideMode.EASY_CRUISER) -22f else -42f

        if (pitchDeg > maxSafeWheelie) {
            if (rideMode == RideMode.PRO_BALANCE && wobbleTimer <= 0f) {
                wobbleTimer = 0.85f
                pitchDeg = 46f
                pitchVel = -45f
                events += GameEvent.WobbleRecovered
                banner = "Whoa! Nice Save!"
                bannerTimer = 1.6f
            } else {
                pitchDeg = maxSafeWheelie
                pitchVel = min(pitchVel, 0f)
            }
        } else if (pitchDeg < minSafeNose) {
            pitchDeg = minSafeNose
            pitchVel = max(pitchVel, 0f)
        }

        // Reward wheelies when moving!
        if (pitchDeg > 16f && speedKmh > 14f && wobbleTimer <= 0f) {
            isWheelie = true
            wheelieDuration += dt
            rearSusp = max(rearSusp, 0.35f)
            if (wheelieDuration >= 1.25f) {
                val bonus = 25
                wheelieDuration = 0f
                stats = stats.copy(
                    wheelieBonus = stats.wheelieBonus + bonus,
                    totalScore = stats.totalScore + bonus
                )
                events += GameEvent.WheelieAwarded(bonus)
                banner = "Super Wheelie! +$bonus"
                bannerTimer = 1.6f
            }
        } else {
            wheelieDuration = max(0f, wheelieDuration - dt * 2f)
        }

        // 6. Road Obstacles (Speed Breakers, Rumble Strips, Road Patches)
        val updatedObstacles = snapshot.obstacles.map { obs ->
            if (!obs.triggered && abs(newWorldX - obs.worldX) < obs.widthMeters * 0.55f && isGrounded) {
                events += GameEvent.SpeedBreakerHit
                when (obs.type) {
                    RoadObstacleType.SPEED_BREAKER -> {
                        frontSusp = 0.95f
                        rearSusp = 0.85f
                        if (speedKmh > 42f) {
                            // Fun mini-hop over speed breaker when going fast!
                            isGrounded = false
                            verticalVel = (speedKmh * 0.065f).coerceIn(2.6f, 5.4f)
                            pitchVel += 38f
                            banner = "Speed Breaker Hop!"
                            bannerTimer = 1.3f
                        } else {
                            pitchVel += 16f
                            banner = "Smooth Over Speed Breaker!"
                            bannerTimer = 1.2f
                        }
                    }
                    RoadObstacleType.RUMBLE_STRIP -> {
                        frontSusp = max(frontSusp, 0.45f)
                        rearSusp = max(rearSusp, 0.45f)
                    }
                    RoadObstacleType.ROAD_PATCH -> {
                        frontSusp = max(frontSusp, 0.65f)
                        pitchVel -= 14f
                        speed = (speed * 0.94f).coerceAtLeast(0f)
                    }
                }
                obs.copy(triggered = true)
            } else {
                obs
            }
        }.filter { it.worldX > newWorldX - CHUNK_CLEANUP_BEHIND_METERS }

        // 7. Collectibles (Golden Stars, Irani Chai Boost, Hyderabad Trophies)
        var chaiBoostTimer = max(0f, bike.chaiBoostTimer - dt)
        val updatedCollectibles = snapshot.collectibles.map { item ->
            if (!item.collected) {
                val dx = abs(newWorldX - item.worldX)
                val itemWorldY = roadGenerator.elevationAt(item.worldX, environment) + item.altitudeOffset
                val dy = abs((altitudeY + 0.95f) - itemWorldY)
                if (dx < 2.2f && dy < 1.75f) {
                    events += GameEvent.CollectiblePicked(item.type)
                    when (item.type) {
                        CollectibleType.GOLD_STAR -> {
                            stats = stats.copy(
                                stars = stats.stars + 1,
                                totalScore = stats.totalScore + item.type.points
                            )
                        }
                        CollectibleType.IRANI_CHAI -> {
                            chaiBoostTimer = 3.2f
                            stats = stats.copy(
                                chaiCups = stats.chaiCups + 1,
                                totalScore = stats.totalScore + item.type.points
                            )
                            banner = "Irani Chai Power Boost!"
                            bannerTimer = 1.8f
                        }
                        CollectibleType.HYD_TROPHY -> {
                            stats = stats.copy(
                                stars = stats.stars + 3,
                                totalScore = stats.totalScore + item.type.points
                            )
                            banner = "Hyderabad Star Bonus! +50"
                            bannerTimer = 1.8f
                        }
                    }
                    item.copy(collected = true)
                } else {
                    item
                }
            } else {
                item
            }
        }.filter { !it.collected && it.worldX > newWorldX - CHUNK_CLEANUP_BEHIND_METERS }

        // 8. Horn Wave & Interactive Hyderabad Traffic
        var hornTimer = max(0f, bike.hornWaveTimer - dt)
        val hornTriggeredNow = input.hornPressed && hornTimer <= 0.1f
        if (hornTriggeredNow) {
            hornTimer = 0.45f
            events += GameEvent.HornHonked
        }

        val updatedTraffic = snapshot.traffic.map { vehicle ->
            val reactTimer = if (hornTriggeredNow &&
                vehicle.worldX in (newWorldX - 4f)..(newWorldX + 48f)
            ) {
                2.0f
            } else {
                max(0f, vehicle.honkReactionTimer - dt)
            }
            val effectiveSpeed = if (reactTimer > 0f && vehicle.speedMps > 0f) {
                vehicle.speedMps * 1.45f
            } else {
                vehicle.speedMps
            }
            vehicle.copy(
                worldX = vehicle.worldX + effectiveSpeed * dt,
                honkReactionTimer = reactTimer
            )
        }.filter { it.worldX > newWorldX - CHUNK_CLEANUP_BEHIND_METERS }

        // 9. Landmark Milestones
        var nextMilestoneX = snapshot.nextMilestoneX
        if (newWorldX >= nextMilestoneX) {
            val milestoneIdx = (nextMilestoneX / 250f).toInt()
            val callout = roadGenerator.landmarkCallout(environment, milestoneIdx)
            banner = callout
            bannerTimer = 2.4f
            events += GameEvent.LandmarkPassed(callout)
            nextMilestoneX += 250f
        }

        // 10. Endless Procedural Road Streaming
        var generatedUpTo = snapshot.generatedUpToX
        var nextEntityId = snapshot.nextEntityId
        var finalObstacles = updatedObstacles
        var finalCollectibles = updatedCollectibles
        var finalTraffic = updatedTraffic

        if (newWorldX + CHUNK_LOOKAHEAD_METERS > generatedUpTo) {
            val newEnd = generatedUpTo + 220f
            val chunk = roadGenerator.generateChunk(
                fromX = generatedUpTo,
                toX = newEnd,
                environment = environment,
                startEntityId = nextEntityId
            )
            finalObstacles = updatedObstacles + chunk.obstacles
            finalCollectibles = updatedCollectibles + chunk.collectibles
            finalTraffic = updatedTraffic + chunk.traffic
            generatedUpTo = newEnd
            nextEntityId = chunk.nextEntityId
        }

        // 11. Update ride telemetry
        val topSpeed = max(stats.topSpeedKmh, speedKmh.toInt())
        stats = stats.copy(
            topSpeedKmh = topSpeed,
            distanceMeters = newWorldX
        )

        val exhaustPuff = when {
            input.throttle && boostActive -> 1.0f
            input.throttle -> (0.35f + (rpmSmooth / MAX_RPM) * 0.65f).coerceIn(0f, 1f)
            else -> 0.12f
        }

        bike = bike.copy(
            worldX = newWorldX,
            altitudeY = altitudeY,
            verticalVelocity = verticalVel,
            speedMps = speed,
            rpm = rpmSmooth,
            gear = newGear,
            pitchDeg = pitchDeg,
            pitchVelocity = pitchVel,
            wheelRotationRad = newWheelRot,
            frontSuspension = frontSusp,
            rearSuspension = rearSusp,
            isGrounded = isGrounded,
            isWheelieActive = isWheelie,
            wheelieDurationSec = wheelieDuration,
            wobbleRecoveryTimer = wobbleTimer,
            chaiBoostTimer = chaiBoostTimer,
            brakeLightOn = input.brake,
            headlightOn = input.headlightOn,
            hornWaveTimer = hornTimer,
            exhaustPuff = exhaustPuff
        )

        return snapshot.copy(
            bike = bike,
            stats = stats,
            obstacles = finalObstacles,
            collectibles = finalCollectibles,
            traffic = finalTraffic,
            generatedUpToX = generatedUpTo,
            nextEntityId = nextEntityId,
            nextMilestoneX = nextMilestoneX,
            activeBanner = banner,
            bannerTimerSec = bannerTimer,
            metroTrainOffset = (snapshot.metroTrainOffset + dt * 28f) % 1400f,
            elapsedSec = snapshot.elapsedSec + dt
        ) to events
    }

    internal fun computeGear(speedKmh: Float, throttle: Boolean): Int {
        if (speedKmh < 0.8f && !throttle) return 0 // Neutral
        return when {
            speedKmh < 22f -> 1
            speedKmh < 42f -> 2
            speedKmh < 64f -> 3
            speedKmh < 86f -> 4
            else -> 5
        }
    }

    internal fun computeTargetRpm(
        speedKmh: Float,
        gear: Int,
        throttle: Boolean,
        boostActive: Boolean
    ): Float {
        if (gear == 0) {
            return if (throttle) 3200f else IDLE_RPM
        }
        val (minSpeed, maxSpeed) = when (gear) {
            1 -> 0f to 24f
            2 -> 14f to 46f
            3 -> 30f to 68f
            4 -> 50f to 92f
            else -> 68f to 118f
        }
        val ratio = ((speedKmh - minSpeed) / (maxSpeed - minSpeed)).coerceIn(0f, 1f)
        val baseRpm = 2100f + ratio * 5600f
        val throttleLoad = if (throttle) (if (boostActive) 900f else 550f) else -380f
        return (baseRpm + throttleLoad).coerceIn(IDLE_RPM, MAX_RPM)
    }
}
