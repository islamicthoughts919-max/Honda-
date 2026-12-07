package com.example.domain.engine

import com.example.domain.model.Collectible
import com.example.domain.model.CollectibleType
import com.example.domain.model.ControlInput
import com.example.domain.model.GameEvent
import com.example.domain.model.HyderabadEnvironment
import com.example.domain.model.RideMode
import com.example.domain.model.RoadObstacle
import com.example.domain.model.RoadObstacleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BikePhysicsEngineTest {

    private lateinit var roadGenerator: HyderabadRoadGenerator
    private lateinit var engine: BikePhysicsEngine

    @Before
    fun setUp() {
        roadGenerator = HyderabadRoadGenerator()
        engine = BikePhysicsEngine(roadGenerator)
    }

    @Test
    fun `throttle accelerates Unicorn through gears and climbs RPM`() {
        var snapshot = engine.createInitialSnapshot(HyderabadEnvironment.NECKLACE_ROAD)
        val allEvents = mutableListOf<GameEvent>()

        repeat(180) {
            val (next, events) = engine.step(
                snapshot = snapshot,
                input = ControlInput(throttle = true),
                environment = HyderabadEnvironment.NECKLACE_ROAD,
                rideMode = RideMode.EASY_CRUISER,
                dtSec = 0.016f
            )
            snapshot = next
            allEvents += events
        }

        assertTrue("Expected speed > 40 km/h, got ${snapshot.bike.speedKmh}", snapshot.bike.speedKmh > 40f)
        assertTrue("Expected gear >= 2, got ${snapshot.bike.gear}", snapshot.bike.gear >= 2)
        assertTrue("Expected RPM above idle, got ${snapshot.bike.rpm}", snapshot.bike.rpm > 2400f)
        assertTrue("Expected gear shift event", allEvents.any { it is GameEvent.GearShifted })
    }

    @Test
    fun `braking decelerates bike smoothly and illuminates brake light`() {
        var snapshot = engine.createInitialSnapshot(HyderabadEnvironment.CHARMINAR_OLD_CITY)
        repeat(100) {
            snapshot = engine.step(
                snapshot,
                ControlInput(throttle = true),
                HyderabadEnvironment.CHARMINAR_OLD_CITY,
                RideMode.EASY_CRUISER,
                0.016f
            ).first
        }
        val speedBeforeBrake = snapshot.bike.speedKmh

        repeat(45) {
            snapshot = engine.step(
                snapshot,
                ControlInput(brake = true),
                HyderabadEnvironment.CHARMINAR_OLD_CITY,
                RideMode.EASY_CRUISER,
                0.016f
            ).first
        }

        assertTrue("Bike should slow down under braking", snapshot.bike.speedKmh < speedBeforeBrake - 10f)
        assertTrue("Brake light should be active", snapshot.bike.brakeLightOn)
    }

    @Test
    fun `leaning back while moving pops safe wheelie and awards bonus points`() {
        var snapshot = engine.createInitialSnapshot(HyderabadEnvironment.OUTER_RING_ROAD)
        val events = mutableListOf<GameEvent>()

        // Build speed first
        repeat(60) {
            snapshot = engine.step(
                snapshot,
                ControlInput(throttle = true),
                HyderabadEnvironment.OUTER_RING_ROAD,
                RideMode.PRO_BALANCE,
                0.016f
            ).first
        }

        // Hold leanBack + throttle for ~2 seconds to trigger wheelie bonus
        repeat(120) {
            val (next, stepEvents) = engine.step(
                snapshot,
                ControlInput(throttle = true, leanBack = true),
                HyderabadEnvironment.OUTER_RING_ROAD,
                RideMode.PRO_BALANCE,
                0.016f
            )
            snapshot = next
            events += stepEvents
        }

        assertTrue("Pitch should lift nose up during wheelie", snapshot.bike.pitchDeg > 12f)
        assertTrue(
            "Expected wheelie bonus points or safe wobble recovery",
            snapshot.stats.wheelieBonus > 0 || events.any { it is GameEvent.WobbleRecovered }
        )
    }

    @Test
    fun `speed breaker triggers suspension compression and audio event`() {
        var snapshot = engine.createInitialSnapshot(HyderabadEnvironment.CHARMINAR_OLD_CITY).copy(
            obstacles = listOf(
                RoadObstacle(
                    id = 99,
                    worldX = 2.0f,
                    widthMeters = 2.4f,
                    heightMeters = 0.24f,
                    type = RoadObstacleType.SPEED_BREAKER
                )
            )
        )
        val events = mutableListOf<GameEvent>()

        repeat(40) {
            val (next, stepEvents) = engine.step(
                snapshot,
                ControlInput(throttle = true),
                HyderabadEnvironment.CHARMINAR_OLD_CITY,
                RideMode.EASY_CRUISER,
                0.016f
            )
            snapshot = next
            events += stepEvents
        }

        assertTrue("Speed breaker hit event should fire", events.any { it is GameEvent.SpeedBreakerHit })
    }

    @Test
    fun `collecting gold star and Irani chai updates score and activates boost`() {
        var snapshot = engine.createInitialSnapshot(HyderabadEnvironment.HITEC_CITY).copy(
            collectibles = listOf(
                Collectible(id = 1, worldX = 1.5f, altitudeOffset = 0.9f, type = CollectibleType.GOLD_STAR),
                Collectible(id = 2, worldX = 3.0f, altitudeOffset = 0.9f, type = CollectibleType.IRANI_CHAI)
            )
        )

        repeat(45) {
            snapshot = engine.step(
                snapshot,
                ControlInput(throttle = true),
                HyderabadEnvironment.HITEC_CITY,
                RideMode.EASY_CRUISER,
                0.016f
            ).first
        }

        assertEquals(1, snapshot.stats.stars)
        assertEquals(1, snapshot.stats.chaiCups)
        assertTrue("Irani Chai boost timer should be active", snapshot.bike.chaiBoostTimer > 0f)
    }

    @Test
    fun `horn honk makes nearby Hyderabad traffic react`() {
        val snapshot = engine.createInitialSnapshot(HyderabadEnvironment.CHARMINAR_OLD_CITY)
        val nearTraffic = snapshot.traffic.map { it.copy(worldX = 15f) }.take(1)
        val testSnap = snapshot.copy(traffic = nearTraffic)

        val (next, events) = engine.step(
            testSnap,
            ControlInput(hornPressed = true),
            HyderabadEnvironment.CHARMINAR_OLD_CITY,
            RideMode.EASY_CRUISER,
            0.016f
        )

        assertTrue("HornHonked event should be emitted", events.any { it is GameEvent.HornHonked })
        assertTrue(
            "Nearby traffic should react to horn",
            next.traffic.first().honkReactionTimer > 0f
        )
    }

    @Test
    fun `bike starts in Neutral and consumes fuel while engine warms up under throttle`() {
        var snapshot = engine.createInitialSnapshot(HyderabadEnvironment.NECKLACE_ROAD)
        assertTrue("Bike should start in Neutral", snapshot.bike.isNeutral)
        assertEquals(0, snapshot.bike.gear)
        val initialFuel = snapshot.bike.fuelLevel
        val initialTemp = snapshot.bike.engineTempC

        repeat(150) {
            snapshot = engine.step(
                snapshot,
                ControlInput(throttle = true),
                HyderabadEnvironment.NECKLACE_ROAD,
                RideMode.EASY_CRUISER,
                0.016f
            ).first
        }

        assertTrue("Bike should leave Neutral when riding", !snapshot.bike.isNeutral)
        assertTrue("Fuel should decrease under throttle", snapshot.bike.fuelLevel < initialFuel)
        assertTrue("Engine temperature should warm up under throttle", snapshot.bike.engineTempC > initialTemp)
    }

    @Test
    fun `collecting fuel can refills petrol tank and POV steering changes lane and lean`() {
        var snapshot = engine.createInitialSnapshot(HyderabadEnvironment.HITEC_CITY)
        snapshot = snapshot.copy(
            bike = snapshot.bike.copy(fuelLevel = 0.45f),
            collectibles = listOf(
                Collectible(id = 77, worldX = 2.0f, altitudeOffset = 1.0f, type = CollectibleType.FUEL_CAN, lanePosition = 0f)
            )
        )

        repeat(40) {
            snapshot = engine.step(
                snapshot,
                ControlInput(throttle = true, steerRight = true),
                HyderabadEnvironment.HITEC_CITY,
                RideMode.EASY_CRUISER,
                0.016f
            ).first
        }

        assertTrue("Fuel should refill after picking up fuel can", snapshot.bike.fuelLevel > 0.70f)
        assertTrue("Steering right should shift lane positive", snapshot.bike.lanePosition > 0.1f)
        assertTrue("Steering right should bank lean angle positive", snapshot.bike.leanAngleDeg > 2f)
    }
}
