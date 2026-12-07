package com.example.domain.model

enum class HyderabadEnvironment(
    val id: String,
    val title: String,
    val subtitle: String,
    val landmarkLabel: String,
    val maxCruiseKmh: Float,
    val hillAmplitude: Float
) {
    CHARMINAR_OLD_CITY(
        id = "charminar",
        title = "Charminar Old City",
        subtitle = "Laad Bazaar arches, Irani Chai & lively autos",
        landmarkLabel = "Charminar",
        maxCruiseKmh = 82f,
        hillAmplitude = 0.25f
    ),
    NECKLACE_ROAD(
        id = "necklace_road",
        title = "Necklace Road",
        subtitle = "Breezy Hussain Sagar Lake & Tank Bund views",
        landmarkLabel = "Hussain Sagar",
        maxCruiseKmh = 96f,
        hillAmplitude = 0.55f
    ),
    HITEC_CITY(
        id = "hitec_city",
        title = "HITEC Cable Bridge",
        subtitle = "Durgam Cheruvu Bridge, Cyber Towers & Metro",
        landmarkLabel = "Cable Bridge",
        maxCruiseKmh = 106f,
        hillAmplitude = 0.85f
    ),
    OUTER_RING_ROAD(
        id = "orr_hills",
        title = "Deccan Hills ORR",
        subtitle = "Rolling granite hills, gulmohar trees & jumps",
        landmarkLabel = "Deccan Hills",
        maxCruiseKmh = 118f,
        hillAmplitude = 1.45f
    );

    companion object {
        fun fromId(id: String?): HyderabadEnvironment =
            entries.firstOrNull { it.id == id } ?: CHARMINAR_OLD_CITY
    }
}

enum class TimeOfDay(val id: String, val label: String) {
    SUNNY_MORNING("morning", "Sunny"),
    GOLDEN_SUNSET("sunset", "Sunset"),
    FESTIVE_EVENING("evening", "Evening");

    companion object {
        fun fromId(id: String?): TimeOfDay =
            entries.firstOrNull { it.id == id } ?: SUNNY_MORNING
    }
}

enum class BikeColor(
    val id: String,
    val displayName: String,
    val primaryArgb: Long,
    val darkShadeArgb: Long,
    val stripeArgb: Long
) {
    IMPERIAL_RED(
        id = "imperial_red",
        displayName = "Imperial Red",
        primaryArgb = 0xFFD91E2A,
        darkShadeArgb = 0xFF8E0F18,
        stripeArgb = 0xFFFFD54F
    ),
    PEARL_BLACK(
        id = "pearl_black",
        displayName = "Igneous Black",
        primaryArgb = 0xFF232736,
        darkShadeArgb = 0xFF10131C,
        stripeArgb = 0xFFE53935
    ),
    MATTE_AXIS_GRAY(
        id = "matte_gray",
        displayName = "Axis Metallic",
        primaryArgb = 0xFF5D6B7E,
        darkShadeArgb = 0xFF35404F,
        stripeArgb = 0xFF38E8FF
    ),
    RADIANT_BLUE(
        id = "radiant_blue",
        displayName = "Deccan Blue",
        primaryArgb = 0xFF1A73E8,
        darkShadeArgb = 0xFF0D47A1,
        stripeArgb = 0xFFFFCA28
    );

    companion object {
        fun fromId(id: String?): BikeColor =
            entries.firstOrNull { it.id == id } ?: IMPERIAL_RED
    }
}

enum class HelmetStyle(
    val id: String,
    val displayName: String,
    val shellArgb: Long,
    val visorArgb: Long,
    val stripeArgb: Long
) {
    RACING_RED("racing_red", "Turbo Red", 0xFFE53935, 0xFF1E293B, 0xFFFFD54F),
    SUNSHINE_YELLOW("sunshine_yellow", "Mango Pop", 0xFFFFC107, 0xFF1E293B, 0xFFFFFFFF),
    MINT_EXPLORER("mint_explorer", "Mint Breeze", 0xFF00C49A, 0xFF132A2E, 0xFFFFF176),
    STARLIGHT_PURPLE("starlight_purple", "Star Cruiser", 0xFF7C4DFF, 0xFF1B1438, 0xFF40E0D0);

    companion object {
        fun fromId(id: String?): HelmetStyle =
            entries.firstOrNull { it.id == id } ?: SUNSHINE_YELLOW
    }
}

enum class RideMode(val id: String, val label: String, val description: String) {
    EASY_CRUISER(
        id = "easy",
        label = "Easy Kids",
        description = "Auto-balance helper for smooth cruising"
    ),
    PRO_BALANCE(
        id = "pro",
        label = "Pro Stunt",
        description = "Full wheelie & Deccan hill balance control"
    );

    companion object {
        fun fromId(id: String?): RideMode =
            entries.firstOrNull { it.id == id } ?: EASY_CRUISER
    }
}

data class UserPreferences(
    val environment: HyderabadEnvironment = HyderabadEnvironment.CHARMINAR_OLD_CITY,
    val timeOfDay: TimeOfDay = TimeOfDay.SUNNY_MORNING,
    val bikeColor: BikeColor = BikeColor.IMPERIAL_RED,
    val helmetStyle: HelmetStyle = HelmetStyle.SUNSHINE_YELLOW,
    val rideMode: RideMode = RideMode.EASY_CRUISER,
    val soundEnabled: Boolean = true,
    val bestStars: Int = 0
)

enum class TurnIndicator {
    OFF,
    LEFT,
    RIGHT
}

data class ControlInput(
    val throttle: Boolean = false,
    val brake: Boolean = false,
    val leanBack: Boolean = false,
    val leanForward: Boolean = false,
    val steerLeft: Boolean = false,
    val steerRight: Boolean = false,
    val hornPressed: Boolean = false,
    val headlightOn: Boolean = false,
    val turnIndicator: TurnIndicator = TurnIndicator.OFF
)

enum class RoadObstacleType {
    SPEED_BREAKER,
    ROAD_PATCH,
    RUMBLE_STRIP
}

data class RoadObstacle(
    val id: Int,
    val worldX: Float,
    val widthMeters: Float,
    val heightMeters: Float,
    val type: RoadObstacleType,
    val triggered: Boolean = false
)

enum class CollectibleType(val points: Int) {
    GOLD_STAR(10),
    IRANI_CHAI(25),
    HYD_TROPHY(50),
    FUEL_CAN(15)
}

data class Collectible(
    val id: Int,
    val worldX: Float,
    val altitudeOffset: Float,
    val type: CollectibleType,
    val lanePosition: Float = 0f, // -0.68f = left lane, 0f = center, +0.68f = right lane
    val collected: Boolean = false
)

enum class TrafficType {
    AUTO_RICKSHAW,
    TSRTC_BUS,
    ROADSIDE_COW,
    CHAI_STALL
}

data class TrafficEntity(
    val id: Int,
    val worldX: Float,
    val speedMps: Float,
    val type: TrafficType,
    val lanePosition: Float = 0.55f, // -1.1..+1.1 across road & shoulders
    val honkReactionTimer: Float = 0f,
    val depthLayer: Float = 0f
)

data class BikeState(
    val worldX: Float = 0f,
    val altitudeY: Float = 0f,
    val verticalVelocity: Float = 0f,
    val speedMps: Float = 0f,
    val rpm: Float = 1250f,
    val gear: Int = 0, // 0 = Neutral (N), 1..5 = Gears
    val pitchDeg: Float = 0f,
    val pitchVelocity: Float = 0f,
    val lanePosition: Float = 0f, // -1f (left) .. 0f (center) .. +1f (right)
    val leanAngleDeg: Float = 0f, // Negative = lean left, Positive = lean right
    val fuelLevel: Float = 0.92f, // 0f..1f (E..F)
    val engineTempC: Float = 64f, // 55°C (Cold) .. 115°C (Hot)
    val wheelRotationRad: Float = 0f,
    val frontSuspension: Float = 0f,
    val rearSuspension: Float = 0f,
    val isGrounded: Boolean = true,
    val isWheelieActive: Boolean = false,
    val wheelieDurationSec: Float = 0f,
    val wobbleRecoveryTimer: Float = 0f,
    val chaiBoostTimer: Float = 0f,
    val brakeLightOn: Boolean = false,
    val headlightOn: Boolean = false,
    val turnIndicator: TurnIndicator = TurnIndicator.OFF,
    val hornWaveTimer: Float = 0f,
    val exhaustPuff: Float = 0f
) {
    val speedKmh: Float
        get() = speedMps * 3.6f

    val isNeutral: Boolean
        get() = gear == 0

    val isLowFuel: Boolean
        get() = fuelLevel <= 0.22f

    val isEngineHot: Boolean
        get() = engineTempC >= 102f
}

data class RideStats(
    val stars: Int = 0,
    val chaiCups: Int = 0,
    val wheelieBonus: Int = 0,
    val topSpeedKmh: Int = 0,
    val distanceMeters: Float = 0f,
    val totalScore: Int = 0
) {
    val distanceKm: Float
        get() = distanceMeters / 1000f
}

sealed interface GameEvent {
    data class GearShifted(val newGear: Int) : GameEvent
    data object SpeedBreakerHit : GameEvent
    data class CollectiblePicked(val type: CollectibleType) : GameEvent
    data class WheelieAwarded(val bonusPoints: Int) : GameEvent
    data object HornHonked : GameEvent
    data object WobbleRecovered : GameEvent
    data class LandmarkPassed(val name: String) : GameEvent
}

data class SimulationSnapshot(
    val bike: BikeState = BikeState(),
    val stats: RideStats = RideStats(),
    val obstacles: List<RoadObstacle> = emptyList(),
    val collectibles: List<Collectible> = emptyList(),
    val traffic: List<TrafficEntity> = emptyList(),
    val generatedUpToX: Float = 0f,
    val nextEntityId: Int = 1,
    val nextMilestoneX: Float = 250f,
    val activeBanner: String? = null,
    val bannerTimerSec: Float = 0f,
    val metroTrainOffset: Float = 0f,
    val elapsedSec: Float = 0f
)
