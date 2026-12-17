package com.example.simulation

import kotlin.math.roundToInt

enum class InteractionMode {
    STEER_STORM,
    DRIVE_VEHICLE,
    ON_FOOT,
    BUILD_PROPS,
    LIGHTNING_STRIKE,
    ORBIT_CAMERA
}

enum class PropType(
    val displayName: String,
    val minEfToLift: Int,
    val dollarValue: Long,
    val mass: Float,
    val isExplosive: Boolean = false
) {
    HOUSE("House", minEfToLift = 1, dollarValue = 185_000L, mass = 1.55f),
    BARN("Barn", minEfToLift = 1, dollarValue = 120_000L, mass = 1.40f),
    TREE("Tree", minEfToLift = 0, dollarValue = 4_500L, mass = 0.70f),
    CAR("Car", minEfToLift = 1, dollarValue = 32_000L, mass = 1.10f),
    WATER_TOWER("Tower", minEfToLift = 3, dollarValue = 420_000L, mass = 2.35f),
    FUEL_TANK("Fuel Tank", minEfToLift = 2, dollarValue = 260_000L, mass = 1.75f, isExplosive = true),
    COW("Cow", minEfToLift = 0, dollarValue = 2_200L, mass = 0.52f),
    CITY_BUILDING("City Tower", minEfToLift = 3, dollarValue = 680_000L, mass = 2.60f),
    TOWN_HALL("Town Hall", minEfToLift = 4, dollarValue = 1_250_000L, mass = 3.20f)
}

enum class ScenarioPreset(
    val title: String,
    val subtitle: String,
    val hasBunker: Boolean = false
) {
    HIGHWAY_CITY_BUNKER(
        title = "Highway, City & Bunker",
        subtitle = "Interstate highway, village homes, city Town Hall & wind-turbine bunker",
        hasBunker = true
    ),
    STORM_PLAINS("Green Plains Road", "Vibrant green plains, golden dirt road & overcast storm sky"),
    PRAIRIE_TOWN("Prairie Town", "Main street homes, cars & water tower on the green plains"),
    HEARTLAND_FARM("Heartland Farm", "Red barns, grazing cows & timber windbreaks"),
    INDUSTRIAL_YARD("Refinery Yard", "Volatile fuel tanks, heavy towers & trucks"),
    OPEN_PLAINS("Open Plains", "Clear green plains ready for storm intercepts & building")
}

enum class PropState {
    INTACT,
    SWIRLING,
    THROWN,
    DESTROYED
}

enum class ParticleShape {
    SHARD,
    LEAF,
    SPARK,
    SMOKE,
    WATER
}

// --- Custom Drawn / Photo Aerodynamic Silhouette ---

data class ProfilePoint(
    val x: Float, // 0f (rear tail) .. 1f (front nose)
    val y: Float  // 0.08f .. 1.0f (relative height)
)

enum class AeroSourceMode(val label: String) {
    PRESET_FRAME("Frame Sliders"),
    DRAWN_SILHOUETTE("Drawn Aero"),
    PHOTO_SILHOUETTE("Photo Aero")
}

// --- Aerodynamic Vehicle Frame & Weldable Parts ---

enum class WeldSlot(
    val title: String,
    val zoneLabel: String,
    val aeroEffect: String,
    val dragDelta: Float,
    val downforceDelta: Float,
    val weldTimeLabel: String,
    val dollarCost: Int,
    val weightLbs: Int
) {
    FRONT_WEDGE_NOSE(
        title = "Front Wedge Plow",
        zoneLabel = "FRONT BUMPER",
        aeroEffect = "-0.16 Cd • Deflects headwind over frame",
        dragDelta = -0.16f,
        downforceDelta = 0.30f,
        weldTimeLabel = "4 Seam Welds",
        dollarCost = 2_400,
        weightLbs = 680
    ),
    LEFT_AERO_SKIRT(
        title = "Port Drop Skirt",
        zoneLabel = "LEFT SIDE RAIL",
        aeroEffect = "Seals left underbody against updraft lift",
        dragDelta = -0.05f,
        downforceDelta = 0.24f,
        weldTimeLabel = "6 Hinge Welds",
        dollarCost = 1_350,
        weightLbs = 320
    ),
    RIGHT_AERO_SKIRT(
        title = "Starboard Drop Skirt",
        zoneLabel = "RIGHT SIDE RAIL",
        aeroEffect = "Seals right underbody against crosswind",
        dragDelta = -0.05f,
        downforceDelta = 0.24f,
        weldTimeLabel = "6 Hinge Welds",
        dollarCost = 1_350,
        weightLbs = 320
    ),
    REAR_DIFFUSER(
        title = "Rear Venturi Diffuser",
        zoneLabel = "REAR TAIL",
        aeroEffect = "-0.12 Cd • Pulls low-pressure ground suction",
        dragDelta = -0.12f,
        downforceDelta = 0.22f,
        weldTimeLabel = "5 Fin Welds",
        dollarCost = 1_100,
        weightLbs = 260
    ),
    ROOF_SPOILER(
        title = "Roof Downforce Foil",
        zoneLabel = "UPPER CABIN",
        aeroEffect = "+0.32 Downforce • Presses chassis into tarmac",
        dragDelta = 0.04f,
        downforceDelta = 0.32f,
        weldTimeLabel = "4 Strut Welds",
        dollarCost = 1_800,
        weightLbs = 210
    ),
    FRAME_GUSSETS(
        title = "Roll-Cage Gussets",
        zoneLabel = "CORE FRAME",
        aeroEffect = "Stiffens frame against EF4–EF5 torsion",
        dragDelta = 0f,
        downforceDelta = 0.16f,
        weldTimeLabel = "8 Rib Welds",
        dollarCost = 650,
        weightLbs = 490
    ),
    ANCHOR_BRACKETS(
        title = "Hydraulic Spike Mounts",
        zoneLabel = "LOWER CHASSIS",
        aeroEffect = "Locks ground-piercing hydraulic spikes in core pass",
        dragDelta = 0.02f,
        downforceDelta = 0.34f,
        weldTimeLabel = "6 Heavy Welds",
        dollarCost = 3_200,
        weightLbs = 540
    )
}

enum class InterceptorMaterial(
    val title: String,
    val specNote: String,
    val armorBonus: Float,
    val downforceBonus: Float,
    val dragDelta: Float,
    val safeRatingBonus: Float,
    val tintArgb: Long,
    val dollarCost: Int,
    val weightLbs: Int
) {
    REINFORCED_STEEL(
        title = "Reinforced Steel",
        specNote = "1/4\" armored steel shell (+0.75F)",
        armorBonus = 0.25f,
        downforceBonus = 0.22f,
        dragDelta = 0.02f,
        safeRatingBonus = 0.75f,
        tintArgb = 0xFF64748B,
        dollarCost = 3_100,
        weightLbs = 1_850
    ),
    POLYCARBONATE_SHIELD(
        title = "Polycarbonate Armor",
        specNote = "Shatterproof Lexan shield (-0.04 Cd)",
        armorBonus = 0.16f,
        downforceBonus = 0.10f,
        dragDelta = -0.04f,
        safeRatingBonus = 0.35f,
        tintArgb = 0xFF38BDF8,
        dollarCost = 850,
        weightLbs = 280
    ),
    LINE_X_CERAMIC(
        title = "Line-X Ceramic Coat",
        specNote = "Debris-deflecting skin (-0.06 Cd)",
        armorBonus = 0.18f,
        downforceBonus = 0.08f,
        dragDelta = -0.06f,
        safeRatingBonus = 0.40f,
        tintArgb = 0xFF334155,
        dollarCost = 1_150,
        weightLbs = 190
    ),
    TITANIUM_RIBS(
        title = "Titanium Exo-Ribs",
        specNote = "High-tensile torsion cage (+0.65F)",
        armorBonus = 0.24f,
        downforceBonus = 0.20f,
        dragDelta = -0.02f,
        safeRatingBonus = 0.65f,
        tintArgb = 0xFFCBD5E1,
        dollarCost = 2_400,
        weightLbs = 720
    ),
    CARBON_KEVLAR(
        title = "Carbon-Kevlar Weave",
        specNote = "Ultra-light aero panels (-0.08 Cd)",
        armorBonus = 0.20f,
        downforceBonus = 0.14f,
        dragDelta = -0.08f,
        safeRatingBonus = 0.55f,
        tintArgb = 0xFF0F766E,
        dollarCost = 1_750,
        weightLbs = 240
    ),
    TUNGSTEN_BALLAST(
        title = "Tungsten Belly Ballast",
        specNote = "Core-pinning floor mass (+0.90F)",
        armorBonus = 0.22f,
        downforceBonus = 0.55f,
        dragDelta = 0.01f,
        safeRatingBonus = 0.90f,
        tintArgb = 0xFFF59E0B,
        dollarCost = 4_600,
        weightLbs = 2_600
    )
}

enum class HydraulicSpikeRig(
    val title: String,
    val subtitle: String,
    val spikeCount: Int,
    val gripRatingBonus: Float,
    val downforceBonus: Float,
    val penetrationDepth: Float,
    val dollarCost: Int,
    val weightLbs: Int
) {
    NONE("No Spikes", "Chassis weight & aero only", 0, 0f, 0f, 0f, dollarCost = 0, weightLbs = 0),
    DUAL_SIDE_SPIKES("Dual Hydraulic Spikes", "2 twin steel ground rams", 2, 0.25f, 0.22f, 0.52f, dollarCost = 1_600, weightLbs = 420),
    QUAD_PIERCER_SPIKES("4-Corner Hydraulic Spikes", "4 deep-earth hydraulic spikes", 4, 0.85f, 0.55f, 0.80f, dollarCost = 4_400, weightLbs = 920),
    HEX_TITAN_SPIKES("6-Ram Titan Spikes", "6-spike 35k PSI F8.1 core lock", 6, 1.45f, 0.95f, 1.0f, dollarCost = 8_800, weightLbs = 1_450)
}

enum class VehicleChassis(
    val title: String,
    val subtitle: String,
    val baseSpeed: Float,
    val baseDrag: Float,
    val bodyLength: Float,
    val bodyWidth: Float,
    val bodyHeight: Float,
    val wheelCount: Int,
    val defaultNoseSlope: Float,
    val chassisBonus: Float,
    val defaultLivery: VehicleLivery,
    val dollarCost: Int,
    val weightLbs: Int,
    val ratedWindMph: Int,
    val windRangeLabel: String,
    val baseMaxHp: Int
) {
    STARTER_PICKUP(
        title = "Starter Pickup",
        subtitle = "4x4 crew pickup frame — weld & draw your aero",
        baseSpeed = 6.4f,
        baseDrag = 0.64f,
        bodyLength = 0.90f,
        bodyWidth = 0.50f,
        bodyHeight = 0.34f,
        wheelCount = 4,
        defaultNoseSlope = 52f,
        chassisBonus = 0.70f,
        defaultLivery = VehicleLivery.STORM_TEAL,
        dollarCost = 0,
        weightLbs = 4_850,
        ratedWindMph = 85,
        windRangeLabel = "85 mph",
        baseMaxHp = 100
    ),
    TIV_2(
        title = "TIV-2",
        subtitle = "14,000 lb 6x6 IMAX armored wedge",
        baseSpeed = 4.2f,
        baseDrag = 0.62f,
        bodyLength = 1.08f,
        bodyWidth = 0.60f,
        bodyHeight = 0.40f,
        wheelCount = 6,
        defaultNoseSlope = 26f,
        chassisBonus = 1.50f,
        defaultLivery = VehicleLivery.STEALTH_SLATE,
        dollarCost = 28_500,
        weightLbs = 14_000,
        ratedWindMph = 230,
        windRangeLabel = "230 mph",
        baseMaxHp = 300
    ),
    TIV_1(
        title = "TIV-1",
        subtitle = "Original 16,000 lb welded steel tank",
        baseSpeed = 3.9f,
        baseDrag = 0.68f,
        bodyLength = 1.04f,
        bodyWidth = 0.58f,
        bodyHeight = 0.39f,
        wheelCount = 4,
        defaultNoseSlope = 34f,
        chassisBonus = 1.40f,
        defaultLivery = VehicleLivery.STEALTH_SLATE,
        dollarCost = 22_000,
        weightLbs = 16_000,
        ratedWindMph = 170,
        windRangeLabel = "160–180 mph",
        baseMaxHp = 260
    ),
    TITUS(
        title = "Titus",
        subtitle = "Dual-turret armored Ram 3500 rig",
        baseSpeed = 4.7f,
        baseDrag = 0.60f,
        bodyLength = 1.02f,
        bodyWidth = 0.56f,
        bodyHeight = 0.37f,
        wheelCount = 4,
        defaultNoseSlope = 38f,
        chassisBonus = 1.30f,
        defaultLivery = VehicleLivery.CRIMSON_INTERCEPT,
        dollarCost = 17_500,
        weightLbs = 11_800,
        ratedWindMph = 170,
        windRangeLabel = "170 mph",
        baseMaxHp = 230
    ),
    DOMINATOR_3(
        title = "Dominator 3",
        subtitle = "Long-wheelbase hydraulic storm wedge",
        baseSpeed = 5.4f,
        baseDrag = 0.52f,
        bodyLength = 0.98f,
        bodyWidth = 0.54f,
        bodyHeight = 0.36f,
        wheelCount = 4,
        defaultNoseSlope = 24f,
        chassisBonus = 1.25f,
        defaultLivery = VehicleLivery.CRIMSON_INTERCEPT,
        dollarCost = 14_000,
        weightLbs = 10_500,
        ratedWindMph = 205,
        windRangeLabel = "205 mph",
        baseMaxHp = 250
    ),
    DOMINATOR_2(
        title = "Dominator 2",
        subtitle = "Yukon XL gullwing armored wedge",
        baseSpeed = 5.6f,
        baseDrag = 0.54f,
        bodyLength = 0.94f,
        bodyWidth = 0.52f,
        bodyHeight = 0.35f,
        wheelCount = 4,
        defaultNoseSlope = 28f,
        chassisBonus = 1.15f,
        defaultLivery = VehicleLivery.CRIMSON_INTERCEPT,
        dollarCost = 10_500,
        weightLbs = 9_200,
        ratedWindMph = 175,
        windRangeLabel = "170–180 mph",
        baseMaxHp = 225
    ),
    DOMINATOR_1(
        title = "Dominator 1",
        subtitle = "Classic Tahoe Line-X chase wedge",
        baseSpeed = 5.9f,
        baseDrag = 0.56f,
        bodyLength = 0.90f,
        bodyWidth = 0.50f,
        bodyHeight = 0.34f,
        wheelCount = 4,
        defaultNoseSlope = 32f,
        chassisBonus = 1.05f,
        defaultLivery = VehicleLivery.STORM_TEAL,
        dollarCost = 7_500,
        weightLbs = 8_400,
        ratedWindMph = 135,
        windRangeLabel = "120–141 mph",
        baseMaxHp = 190
    ),
    SUB_TIV(
        title = "Sub-TIV",
        subtitle = "Compact armored support & probe rig",
        baseSpeed = 6.3f,
        baseDrag = 0.58f,
        bodyLength = 0.86f,
        bodyWidth = 0.48f,
        bodyHeight = 0.33f,
        wheelCount = 4,
        defaultNoseSlope = 36f,
        chassisBonus = 0.90f,
        defaultLivery = VehicleLivery.WARNING_AMBER,
        dollarCost = 4_200,
        weightLbs = 7_600,
        ratedWindMph = 118,
        windRangeLabel = "118 mph",
        baseMaxHp = 155
    ),
    TORNADO_WRANGLER(
        title = "Tornado Wrangler",
        subtitle = "High-clearance 4x4 mesonet crawler",
        baseSpeed = 6.8f,
        baseDrag = 0.66f,
        bodyLength = 0.82f,
        bodyWidth = 0.46f,
        bodyHeight = 0.34f,
        wheelCount = 4,
        defaultNoseSlope = 58f,
        chassisBonus = 0.75f,
        defaultLivery = VehicleLivery.WARNING_AMBER,
        dollarCost = 1_800,
        weightLbs = 5_400,
        ratedWindMph = 105,
        windRangeLabel = "105 mph",
        baseMaxHp = 120
    )
}

enum class AuxGearPart(
    val title: String,
    val specNote: String,
    val probeBoost: Float,
    val safeRatingBonus: Float,
    val armorBonus: Float,
    val accentArgb: Long,
    val dollarCost: Int,
    val weightLbs: Int
) {
    MESONET_STATION(
        title = "Mesonet Weather Mast",
        specNote = "Live core pressure, wind, temp & dewpoint array (+0.3F)",
        probeBoost = 0.35f,
        safeRatingBonus = 0.30f,
        armorBonus = 0.04f,
        accentArgb = 0xFF38BDF8,
        dollarCost = 2_300,
        weightLbs = 140
    ),
    IMAX_DOME(
        title = "IMAX 70mm Turret",
        specNote = "Armored 360° IMAX cinema turret & dome (+0.2F)",
        probeBoost = 0.30f,
        safeRatingBonus = 0.20f,
        armorBonus = 0.08f,
        accentArgb = 0xFFF59E0B,
        dollarCost = 1_650,
        weightLbs = 380
    ),
    NIGHT_VISION_CAMERA(
        title = "Night Vision / FLIR Cam",
        specNote = "Low-light NVG & thermal storm optics (+0.2F)",
        probeBoost = 0.25f,
        safeRatingBonus = 0.20f,
        armorBonus = 0.06f,
        accentArgb = 0xFF22C55E,
        dollarCost = 950,
        weightLbs = 85
    ),
    HAIL_CAGE_LOUVERS(
        title = "Armored Hail Louvers",
        specNote = "Steel windshield & roof cage deflectors (+0.3F)",
        probeBoost = 0.05f,
        safeRatingBonus = 0.30f,
        armorBonus = 0.14f,
        accentArgb = 0xFFCBD5E1,
        dollarCost = 1_200,
        weightLbs = 310
    )
}

enum class CameraOpticsMode(val title: String, val shortLabel: String) {
    STANDARD("Daylight Storm", "STD"),
    NIGHT_VISION("Night Vision", "NVG"),
    THERMAL_FLIR("Thermal FLIR", "FLIR"),
    IMAX_CINEMA("IMAX 70mm", "IMAX")
}

enum class NightVisionPalette(val title: String, val phosphorArgb: Long) {
    PHOSPHOR_GREEN("P43 Green", 0xFF22FF66),
    WHITE_PHOSPHOR("White/Cyan", 0xFF7DD3FC),
    AMBER_TAC("Amber Tac", 0xFFFBBF24)
}

enum class InstrumentPod(
    val title: String,
    val probeBoost: Float,
    val dollarCost: Int,
    val weightLbs: Int
) {
    MESONET_ARRAY("Mesonet Rack", probeBoost = 1.30f, dollarCost = 1_400, weightLbs = 140),
    IMAX_TURRET("IMAX Cinema Dome", probeBoost = 1.40f, dollarCost = 2_450, weightLbs = 360),
    DOPPLER_DISH("Spinning Doppler Dish", probeBoost = 1.35f, dollarCost = 1_950, weightLbs = 290),
    ANEMOMETER("Anemometer Mast", probeBoost = 1.0f, dollarCost = 450, weightLbs = 45),
    LIGHTNING_ROD("Lightning Shield Array", probeBoost = 1.2f, dollarCost = 900, weightLbs = 95)
}

enum class RadarSystemTier(
    val title: String,
    val subtitle: String,
    val sweepRate: Float,
    val rangeMetersMax: Int,
    val unlocksVelocity: Boolean,
    val unlocksDebrisAndProbes: Boolean,
    val dollarCost: Int,
    val weightLbs: Int
) {
    BASIC_SCANNER(
        title = "Pocket Storm Scanner",
        subtitle = "Base reflectivity & tornado bearing",
        sweepRate = 1.0f,
        rangeMetersMax = 500,
        unlocksVelocity = false,
        unlocksDebrisAndProbes = false,
        dollarCost = 0,
        weightLbs = 15
    ),
    MOBILE_DOPPLER(
        title = "NEXRAD Mobile Doppler",
        subtitle = "Adds SR-Velocity couplets & motion vector",
        sweepRate = 1.4f,
        rangeMetersMax = 900,
        unlocksVelocity = true,
        unlocksDebrisAndProbes = false,
        dollarCost = 1_600,
        weightLbs = 180
    ),
    DOW_PHASED_ARRAY(
        title = "DOW Phased-Array Dish",
        subtitle = "Full TDS debris ball, storm trail & live probe blips",
        sweepRate = 2.0f,
        rangeMetersMax = 1_500,
        unlocksVelocity = true,
        unlocksDebrisAndProbes = true,
        dollarCost = 4_500,
        weightLbs = 640
    )
}

enum class RadarMode(val shortLabel: String, val fullLabel: String) {
    REFLECTIVITY("REFLECT", "Base Reflectivity"),
    VELOCITY("SR-VEL", "Storm-Rel Velocity"),
    DEBRIS_BALL("TDS BALL", "Debris Signature"),
    STORM_TRACK("TRACK", "Vortex Track & Probes")
}

enum class VehicleLivery(
    val title: String,
    val primaryArgb: Long,
    val accentArgb: Long
) {
    STORM_TEAL("Storm Teal", 0xFF0F766E, 0xFF2DD4BF),
    WARNING_AMBER("Chase Amber", 0xFFB45309, 0xFFFBBF24),
    CRIMSON_INTERCEPT("Crimson Core", 0xFF991B1B, 0xFFEF4444),
    STEALTH_SLATE("Stealth Ops", 0xFF1E293B, 0xFF38BDF8)
}

enum class DashboardTheme(
    val title: String,
    val subtitle: String,
    val dashPrimaryArgb: Long,
    val dashTrimArgb: Long,
    val dashBezelArgb: Long,
    val dollarCost: Int
) {
    STOCK_CHARCOAL("Stock Truck", "OEM matte vinyl & brushed cluster", 0xFF1B1F26, 0xFF333B47, 0xFF0E1116, dollarCost = 0),
    CARBON_TACTICAL("Carbon Fiber", "Storm-chaser woven carbon pod", 0xFF121821, 0xFF283444, 0xFF090D12, dollarCost = 450),
    RANCH_LEATHER("Ranch Leather", "Saddle tan leather & oak trim", 0xFF3F261D, 0xFF784E3B, 0xFF24140F, dollarCost = 350),
    MIL_SPEC_STEEL("Armored Steel", "Riveted TIV-spec plate dash", 0xFF28323F, 0xFF526275, 0xFF141A22, dollarCost = 700),
    NEON_CYBER("Doppler Neon", "Night-ops luminous command deck", 0xFF0D1429, 0xFF1F3263, 0xFF060914, dollarCost = 900)
}

enum class DashLedPalette(
    val title: String,
    val ledArgb: Long
) {
    CYAN("Doppler Cyan", 0xFF38BDF8),
    AMBER("Hazard Amber", 0xFFFBBF24),
    NVG_GREEN("Phosphor Green", 0xFF22FF66),
    CRIMSON("Core Redline", 0xFFEF4444)
}

enum class SteeringWheelStyle(
    val title: String,
    val subtitle: String,
    val dollarCost: Int
) {
    SPORT_D_SHAPE("D-Shape Tactical", "Flat-bottom racing & storm grip", dollarCost = 280),
    CLASSIC_RUGGED("Heavy Truck 4-Spoke", "Full steel-core interceptor wheel", dollarCost = 0),
    YOKE_COMMAND("Radar Yoke", "Open-top view of dash radar", dollarCost = 520)
}

enum class ProbeType(
    val title: String,
    val shortTitle: String,
    val specNote: String,
    val tintArgb: Long,
    val dataMultiplier: Float,
    val dollarCost: Int
) {
    DOROTHY_POD(
        title = "Dorothy Sensor Drum",
        shortTitle = "Dorothy",
        specNote = "Releases swirling micro-sensors into updraft",
        tintArgb = 0xFF38BDF8,
        dataMultiplier = 1.35f,
        dollarCost = 450
    ),
    TURTLE_DISK(
        title = "Turtle Ground Pancake",
        shortTitle = "Turtle",
        specNote = "Heavy 110 lb tarmac pressure & wind shear pod",
        tintArgb = 0xFFF59E0B,
        dataMultiplier = 1.25f,
        dollarCost = 250
    ),
    ROCKET_PROBE(
        title = "Bore-Sight Rocket Probe",
        shortTitle = "Rocket",
        specNote = "Fires upward into the spinning funnel cloud wall",
        tintArgb = 0xFFEF4444,
        dataMultiplier = 1.50f,
        dollarCost = 950
    ),
    SONIC_SPIKE(
        title = "3D Sonic Anemometer",
        shortTitle = "Sonic",
        specNote = "Ultrasonic 3-axis turbulence mast probe",
        tintArgb = 0xFF22C55E,
        dataMultiplier = 1.30f,
        dollarCost = 350
    ),
    CHAFF_TRACER(
        title = "Doppler Chaff & Tracer",
        shortTitle = "Chaff",
        specNote = "Ejects radar-reflective chaff + swirl tracers",
        tintArgb = 0xFFA855F7,
        dataMultiplier = 1.40f,
        dollarCost = 650
    )
}

const val AIRBAG_SUSPENSION_COST: Int = 2_100
const val AIRBAG_SUSPENSION_WEIGHT_LBS: Int = 340
const val WIND_TUNNEL_MAX_MPH: Int = 1_080
const val GARAGE_SLOT_COUNT: Int = 8
const val STARTING_BANKROLL_DOLLARS: Long = 1_000L
const val CAPTURE_PAYOUT_DOLLARS: Long = 157L
const val INTERCEPT_PAYOUT_DOLLARS: Long = 220L

class DeployedProbe(
    val id: Int,
    val type: ProbeType,
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var age: Float = 0f,
    var peakWindMph: Int = 0,
    var minPressureMb: Int = 1006,
    var inCore: Boolean = false,
    var dataPackets: Int = 0,
    var dataAccumulator: Float = 0f
)

data class PhoneMessage(
    val id: Long,
    val sender: String,
    val text: String,
    val timeLabel: String,
    val isSelf: Boolean = false
)

data class StormCaptureEntry(
    val id: Long,
    val title: String,
    val ratingLabel: String,
    val windMph: Int,
    val pressureMb: Int,
    val distanceMeters: Int,
    val opticsLabel: String,
    val earnedDollars: Long = 0L
)

data class RadarProbeBlip(
    val relX: Float,
    val relZ: Float,
    val tintArgb: Long,
    val inCore: Boolean
)

data class RadarSnapshot(
    val mode: RadarMode = RadarMode.REFLECTIVITY,
    val rangeIndex: Int = 1, // 0 = 450m, 1 = 800m, 2 = 1350m
    val tier: RadarSystemTier = RadarSystemTier.MOBILE_DOPPLER,
    val vortexRelX: Float = 0.25f,
    val vortexRelZ: Float = -0.35f,
    val twinRelX: Float? = null,
    val twinRelZ: Float? = null,
    val motionDx: Float = 0f,
    val motionDz: Float = 0f,
    val trailPoints: List<Pair<Float, Float>> = emptyList(),
    val probeBlips: List<RadarProbeBlip> = emptyList(),
    val tdsIntensity: Float = 0.35f,
    val threatAlertText: String = "MESOCYCLONE TRACKING"
)

data class TornadoVehicleSpec(
    val chassis: VehicleChassis = VehicleChassis.STARTER_PICKUP,
    val pod: InstrumentPod = InstrumentPod.ANEMOMETER,
    val radarTier: RadarSystemTier = RadarSystemTier.BASIC_SCANNER,
    val livery: VehicleLivery = VehicleLivery.STORM_TEAL,
    val noseSlopeDegrees: Float = 52f, // 20° .. 75°
    val frameStanceWidth: Float = 1.00f, // 0.85f .. 1.30f
    val rideHeightClearance: Float = 0.14f, // 0.05f .. 0.38f
    val hasAirbagSuspension: Boolean = false,
    val airbagPressurePsi: Float = 45f, // 0f (slammed to ground) .. 120f (single tall gap)
    val dashboardTheme: DashboardTheme = DashboardTheme.STOCK_CHARCOAL,
    val dashLedPalette: DashLedPalette = DashLedPalette.CYAN,
    val steeringWheelStyle: SteeringWheelStyle = SteeringWheelStyle.CLASSIC_RUGGED,
    val driverEyeOffset: Float = 0f, // -0.25f .. 0.25f
    val selectedProbeType: ProbeType = ProbeType.TURTLE_DISK,
    val weldedParts: Set<WeldSlot> = emptySet(),
    val materials: Set<InterceptorMaterial> = emptySet(),
    val auxGear: Set<AuxGearPart> = emptySet(),
    val hydraulicSpikes: HydraulicSpikeRig = HydraulicSpikeRig.NONE,
    val hydraulicPressurePsi: Float = 20_000f, // 5_000f .. 35_000f
    val aeroSourceMode: AeroSourceMode = AeroSourceMode.PRESET_FRAME,
    val customProfile: List<ProfilePoint> = emptyList(),
    val photoLabel: String? = null,
    val photoPrimaryArgb: Long? = null,
    val photoAccentArgb: Long? = null
) {
    val totalBuildCostDollars: Int
        get() = chassis.dollarCost +
            pod.dollarCost +
            radarTier.dollarCost +
            (if (hasAirbagSuspension) AIRBAG_SUSPENSION_COST else 0) +
            dashboardTheme.dollarCost +
            steeringWheelStyle.dollarCost +
            selectedProbeType.dollarCost +
            hydraulicSpikes.dollarCost +
            weldedParts.sumOf { it.dollarCost } +
            materials.sumOf { it.dollarCost } +
            auxGear.sumOf { it.dollarCost }

    val installedPartCount: Int
        get() = weldedParts.size +
            materials.size +
            auxGear.size +
            (if (hydraulicSpikes != HydraulicSpikeRig.NONE) 1 else 0) +
            (if (hasAirbagSuspension) 1 else 0) +
            (if (pod != InstrumentPod.ANEMOMETER) 1 else 0) +
            (if (radarTier != RadarSystemTier.BASIC_SCANNER) 1 else 0) +
            (if (aeroSourceMode != AeroSourceMode.PRESET_FRAME) 1 else 0)

    val totalWeightLbs: Int
        get() = chassis.weightLbs +
            pod.weightLbs +
            radarTier.weightLbs +
            (if (hasAirbagSuspension) AIRBAG_SUSPENSION_WEIGHT_LBS else 0) +
            hydraulicSpikes.weightLbs +
            weldedParts.sumOf { it.weightLbs } +
            materials.sumOf { it.weightLbs } +
            auxGear.sumOf { it.weightLbs }

    companion object {
        const val MAX_PART_SLOTS: Int = 22
    }
    val effectivePrimaryArgb: Long
        get() = if (aeroSourceMode == AeroSourceMode.PHOTO_SILHOUETTE && photoPrimaryArgb != null) {
            photoPrimaryArgb
        } else {
            livery.primaryArgb
        }

    val effectiveAccentArgb: Long
        get() = if (aeroSourceMode == AeroSourceMode.PHOTO_SILHOUETTE && photoAccentArgb != null) {
            photoAccentArgb
        } else {
            livery.accentArgb
        }

    val effectiveNoseSlope: Float
        get() = if (aeroSourceMode != AeroSourceMode.PRESET_FRAME && customProfile.size >= 4) {
            AeroProfileAnalyzer.computeMetrics(customProfile).noseSlopeDegrees
        } else {
            noseSlopeDegrees
        }

    private val customProfileMetrics: AeroProfileMetrics?
        get() = if (aeroSourceMode != AeroSourceMode.PRESET_FRAME && customProfile.size >= 4) {
            AeroProfileAnalyzer.computeMetrics(customProfile)
        } else {
            null
        }

    val dragCoefficient: Float
        get() {
            val custom = customProfileMetrics
            val basePlusShape = if (custom != null) {
                0.30f + custom.frontalArea * 0.32f + ((custom.noseSlopeDegrees - 20f) / 55f) * 0.24f
            } else {
                chassis.baseDrag + ((noseSlopeDegrees - 20f) / 55f) * 0.24f
            }
            val weldedDrag = weldedParts.sumOf { it.dragDelta.toDouble() }.toFloat()
            val materialDrag = materials.sumOf { it.dragDelta.toDouble() }.toFloat()
            return (basePlusShape + weldedDrag + materialDrag).coerceIn(0.14f, 0.95f)
        }

    val effectiveClearance: Float
        get() = if (hasAirbagSuspension) {
            val psi = airbagPressurePsi.coerceIn(0f, 120f)
            when {
                psi <= 15f -> 0.02f + (psi / 15f) * 0.02f // Slammed flush on tarmac (0.02m .. 0.04m)
                psi <= 80f -> 0.04f + ((psi - 15f) / 65f) * 0.20f // Mid cruise clearance (0.04m .. 0.24m)
                else -> 0.24f + ((psi - 80f) / 40f) * 0.20f // High PSI single underbody gap (0.24m .. 0.44m)
            }
        } else {
            rideHeightClearance.coerceIn(0.05f, 0.38f)
        }

    val isAirbagSlammed: Boolean
        get() = hasAirbagSuspension && airbagPressurePsi <= 18f

    val isAirbagHighSingleGap: Boolean
        get() = hasAirbagSuspension && airbagPressurePsi >= 80f

    val airbagStatusLabel: String
        get() = when {
            !hasAirbagSuspension -> "Coil Springs"
            isAirbagSlammed -> "Slammed Ground Seal (${airbagPressurePsi.toInt()} PSI)"
            isAirbagHighSingleGap -> "High Single Gap (${airbagPressurePsi.toInt()} PSI)"
            else -> "Air Ride (${airbagPressurePsi.toInt()} PSI)"
        }

    val underbodySealed: Boolean
        get() = isAirbagSlammed || (
            weldedParts.contains(WeldSlot.LEFT_AERO_SKIRT) &&
                weldedParts.contains(WeldSlot.RIGHT_AERO_SKIRT)
            )

    val hasHydraulicSpikes: Boolean
        get() = hydraulicSpikes != HydraulicSpikeRig.NONE || weldedParts.contains(WeldSlot.ANCHOR_BRACKETS)

    val hasAnchorsWelded: Boolean
        get() = hasHydraulicSpikes

    val effectiveSpikeCount: Int
        get() = when {
            hydraulicSpikes != HydraulicSpikeRig.NONE -> hydraulicSpikes.spikeCount
            weldedParts.contains(WeldSlot.ANCHOR_BRACKETS) -> 2
            else -> 0
        }

    val pressureFactor: Float
        get() = ((hydraulicPressurePsi - 5_000f) / 30_000f).coerceIn(0f, 1f)

    val armorStrength: Float
        get() {
            val matArmor = materials.sumOf { it.armorBonus.toDouble() }.toFloat()
            val gearArmor = auxGear.sumOf { it.armorBonus.toDouble() }.toFloat()
            return (1f + matArmor + gearArmor).coerceIn(0.8f, 2.8f)
        }

    val hasMesonet: Boolean
        get() = auxGear.contains(AuxGearPart.MESONET_STATION) || pod == InstrumentPod.MESONET_ARRAY

    val hasImaxTurret: Boolean
        get() = auxGear.contains(AuxGearPart.IMAX_DOME) || pod == InstrumentPod.IMAX_TURRET

    val hasNightVisionCamera: Boolean
        get() = auxGear.contains(AuxGearPart.NIGHT_VISION_CAMERA)

    val downforceScore: Float
        get() {
            val custom = customProfileMetrics
            val slopeBonus = if (custom != null) {
                ((75f - custom.noseSlopeDegrees) / 55f) * 0.55f + custom.rearDownforceKick * 0.45f
            } else {
                ((75f - noseSlopeDegrees) / 55f) * 0.55f
            }
            val clearanceBonus = ((0.44f - effectiveClearance) / 0.42f) * 0.44f
            val airbagSlamBonus = if (isAirbagSlammed) 0.40f else 0f
            val stanceBonus = (frameStanceWidth - 0.85f) * 0.50f
            val weldBonus = weldedParts.sumOf { it.downforceDelta.toDouble() }.toFloat()
            val materialDownforce = materials.sumOf { it.downforceBonus.toDouble() }.toFloat()
            val spikeDownforce = hydraulicSpikes.downforceBonus * (0.75f + 0.35f * pressureFactor)
            return (slopeBonus + clearanceBonus + airbagSlamBonus + stanceBonus + weldBonus + materialDownforce + spikeDownforce)
                .coerceIn(0.1f, 5.4f)
        }

    val liftRiskRatio: Float
        get() {
            val slope = effectiveNoseSlope
            val clearanceRisk = (effectiveClearance / 0.44f) * 0.46f
            val unsealedPenalty = if (underbodySealed) 0f else 0.38f
            val singleGapPenalty = if (isAirbagHighSingleGap) 0.16f else 0f
            val boxyPenalty = ((slope - 20f) / 55f) * 0.28f
            val spoilerOffset = if (weldedParts.contains(WeldSlot.ROOF_SPOILER)) -0.18f else 0f
            val spikeOffset = -hydraulicSpikes.penetrationDepth * 0.14f
            return (clearanceRisk + unsealedPenalty + singleGapPenalty + boxyPenalty + spoilerOffset + spikeOffset)
                .coerceIn(0.03f, 1.0f)
        }

    val maxSafeRating: Float
        get() {
            val baseAero = downforceScore * 1.12f - liftRiskRatio * 1.15f
            val extraMaterials = (materials - InterceptorMaterial.REINFORCED_STEEL)
                .sumOf { it.safeRatingBonus.toDouble() }.toFloat()
            val gearBonus = auxGear.sumOf { it.safeRatingBonus.toDouble() }.toFloat()
            val extraSpikes = hydraulicSpikes.gripRatingBonus * (0.70f + 0.40f * pressureFactor)
            val raw = chassis.chassisBonus + baseAero + extraMaterials * 0.72f + gearBonus * 0.65f + extraSpikes
            return (((raw * 10f).roundToInt()) / 10f).coerceIn(0f, 8.1f)
        }

    val unanchoredCoreRating: Float
        get() {
            val spikeDownforce = hydraulicSpikes.downforceBonus * (0.75f + 0.35f * pressureFactor)
            val aeroHold = (downforceScore - spikeDownforce).coerceAtLeast(0f)
            val sealedBonus = if (underbodySealed) 0.40f else -0.35f
            val raw = 0.55f + aeroHold * 0.28f + sealedBonus - liftRiskRatio * 0.65f
            return (((raw * 10f).roundToInt()) / 10f).coerceIn(0.4f, 2.0f)
        }

    val maxSafeEf: Int
        get() = maxSafeRating.roundToInt().coerceIn(0, 8)

    val maxHp: Int
        get() {
            val weldHp = weldedParts.size * 10
            val matHp = materials.size * 22
            val gearHp = auxGear.size * 8
            val spikeHp = hydraulicSpikes.spikeCount * 6
            return (chassis.baseMaxHp + weldHp + matHp + gearHp + spikeHp).coerceIn(100, 620)
        }

    /**
     * Maximum wind speed (MPH) this vehicle can withstand before losing traction/anchors and lofting.
     * Starts at the chassis's real-world wind rating when stock, then scales with installed parts,
     * added armor/gear pounds, aerodynamic downforce, ground seal, and hydraulic spikes.
     */
    val maxSafeWindMph: Int
        get() {
            val addedWeightLbs = (totalWeightLbs - chassis.weightLbs).coerceAtLeast(0)
            val stockSlopeDownforce = ((75f - chassis.defaultNoseSlope) / 55f) * 0.55f +
                ((0.44f - 0.14f) / 0.42f) * 0.44f + (1.00f - 0.85f) * 0.50f
            val extraDownforce = (downforceScore - stockSlopeDownforce).coerceAtLeast(0f)
            val weightBoost = (addedWeightLbs / 1000f) * 19.5f
            val partBoost = installedPartCount * 16.5f
            val aeroBoost = extraDownforce * 40f
            val sealBonus = if (underbodySealed) 42f else 0f
            val spikeBonus = if (hasHydraulicSpikes) {
                effectiveSpikeCount * 14f + pressureFactor * 42f
            } else 0f
            val raw = chassis.ratedWindMph + weightBoost + partBoost + aeroBoost + sealBonus + spikeBonus
            return raw.roundToInt().coerceIn(chassis.ratedWindMph, 1_055)
        }

    val aerodynamicGrade: String
        get() = when {
            maxSafeRating >= 8.0f -> "Hyper-Core F8.1 Titan"
            maxSafeRating >= 6.5f -> "S-Class F7 Interceptor"
            maxSafeRating >= 5.0f -> "A-Class EF5 Wedge"
            maxSafeRating >= 3.0f -> "B-Class Storm Rig"
            else -> "Unwelded / High Lift"
        }

    val effectiveSpeed: Float
        get() = (chassis.baseSpeed * (1.28f - dragCoefficient * 0.42f)).coerceIn(2.6f, 8.8f)
}

enum class InterceptStatus {
    IDLE,
    APPROACHING,
    ANCHORED_IN_CORE,
    SUCCESSFUL_PROBE,
    LOFTED_BREACH
}

data class SavedGarageSlot(
    val slotNumber: Int,
    val name: String,
    val spec: TornadoVehicleSpec,
    val savedAtMillis: Long = System.currentTimeMillis()
)

class TornadoVehicleEntity(
    val id: Int,
    var spec: TornadoVehicleSpec,
    var x: Float,
    var y: Float = 0f,
    var z: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var heading: Float = 0f,
    var pitch: Float = 0f,
    var roll: Float = 0f,
    var armorIntegrity: Float = 1f,
    var hp: Float = spec.maxHp.toFloat(),
    var anchorsDeployed: Boolean = false,
    var spikeExtension: Float = 0f,
    var radarSpin: Float = 0f,
    var rainStainLevel: Float = 0f,
    var mudStainLevel: Float = 0f
)

data class InterceptReport(
    val isTesting: Boolean = false,
    val status: InterceptStatus = InterceptStatus.IDLE,
    val vehicleCount: Int = 0,
    val peakWindMph: Int = 0,
    val minPressureMb: Int = 1008,
    val armorPercent: Int = 100,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val hpPercent: Int = 100,
    val isWrecked: Boolean = false,
    val anchorsDeployed: Boolean = false,
    val spikeCount: Int = 2,
    val maxSafeEf: Int = 3,
    val maxSafeRating: Float = 3.5f,
    val dragCd: Float = 0.40f,
    val downforceScore: Float = 1.2f,
    val weldedCount: Int = 3,
    val materialCount: Int = 1,
    val auxGearCount: Int = 2,
    val hasMesonet: Boolean = true,
    val hasImax: Boolean = true,
    val hasNightVision: Boolean = false,
    val mesonetTempF: Int = 68,
    val mesonetDewpointF: Int = 64,
    val mesonetHumidity: Int = 86,
    val driveSpeedMph: Int = 0,
    val hasAirbags: Boolean = false,
    val airbagPsi: Int = 45,
    val effectiveClearanceMeters: Float = 0.14f,
    val underbodySealed: Boolean = true,
    val vortexDistanceMeters: Int = 260,
    val vortexBearingDeg: Int = 0,
    val vortexRelX: Float = 0.25f,
    val vortexRelZ: Float = -0.35f,
    val steerAngleNorm: Float = 0f,
    val activeProbeCount: Int = 0,
    val probeTypesDeployed: Int = 0,
    val selectedProbeType: ProbeType = ProbeType.TURTLE_DISK,
    val probeTelemetryLine: String = "Standby • Select Probe & Drop",
    val isOnFoot: Boolean = false,
    val distanceToVehicleMeters: Int = 0,
    val personWindMph: Int = 0,
    val personBuffeted: Boolean = false,
    val isNearBunker: Boolean = false,
    val rainStainLevel: Float = 0f,
    val mudStainLevel: Float = 0f,
    val isOffRoadMud: Boolean = false,
    val isWindTunnelActive: Boolean = false,
    val windTunnelMph: Int = 0,
    val windTunnelMaxMph: Int = WIND_TUNNEL_MAX_MPH,
    val windTunnelTargetMph: Int = WIND_TUNNEL_MAX_MPH,
    val windTunnelAutoRamp: Boolean = true,
    val windTunnelBreachMph: Int = 0,
    val maxSafeWindMph: Int = 85,
    val chassisWindRangeLabel: String = "85 mph",
    val installedPartCount: Int = 0,
    val totalWeightLbs: Int = 4_910,
    val isLifted: Boolean = false,
    val totalProbeDataPackets: Int = 0,
    val lastPayoutSource: String = ""
)

// --- 3D World Entities (X, Z ground plane in [-9..9], Y vertical height >= 0) ---

class WorldProp(
    val id: Int,
    val type: PropType,
    var x: Float,
    var y: Float = 0f,
    var z: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var yaw: Float = 0f,
    var pitch: Float = 0f,
    var roll: Float = 0f,
    var rotSpeed: Float = 0f,
    var health: Float = 1f,
    var state: PropState = PropState.INTACT,
    var onFire: Boolean = false,
    var scale: Float = 1f,
    var orbitPhase: Float = 0f,
    var variant: Int = 0
)

class DebrisParticle(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var size: Float,
    var rotation: Float,
    var rotSpeed: Float,
    var colorArgb: Long,
    var life: Float,
    var maxLife: Float,
    var shape: ParticleShape = ParticleShape.SHARD,
    var isEmber: Boolean = false
)

class GroundScar(
    val x: Float,
    val z: Float,
    val radius: Float,
    var intensity: Float,
    val scorched: Boolean
)

class ShockwaveRing(
    val x: Float,
    val y: Float,
    val z: Float,
    var radius: Float,
    val maxRadius: Float,
    var alpha: Float,
    val colorArgb: Long
)

class LightningBolt(
    val pointsX: FloatArray,
    val pointsY: FloatArray,
    val pointsZ: FloatArray,
    var life: Float,
    val maxLife: Float
)

class VortexCore(
    var x: Float,
    var z: Float,
    var targetX: Float,
    var targetZ: Float,
    var vx: Float = 0f,
    var vz: Float = 0f,
    var tiltX: Float = 0f,
    var tiltZ: Float = 0f,
    var swirlAngle: Float = 0f,
    var pulseBoost: Float = 0f
)

data class Camera3D(
    var targetX: Float = 0f,
    var targetY: Float = 1.4f,
    var targetZ: Float = 0f,
    var yaw: Float = 0.24f,
    var pitch: Float = 0.20f,
    var distance: Float = 14.5f
)

data class StormConfig(
    val efLevel: Float = 2.4f,
    val isSandboxMode: Boolean = false,
    val isPremiumStorm: Boolean = false,
    val isFirenado: Boolean = false,
    val isTwinVortex: Boolean = false,
    val isAutoRoam: Boolean = true,
    val isCyclicTornado: Boolean = true,
    val isSupercellWeather: Boolean = true,
    val isSlowMotion: Boolean = false,
    val isScreenShakeEnabled: Boolean = true,
    val isPaused: Boolean = false,
    val isChaseCam: Boolean = false,
    val isInteriorCam: Boolean = false,
    val wipersEnabled: Boolean = true,
    val opticsMode: CameraOpticsMode = CameraOpticsMode.STANDARD,
    val nightVisionPalette: NightVisionPalette = NightVisionPalette.PHOSPHOR_GREEN,
    val nightVisionGain: Float = 1.0f,
    val showMesonetHud: Boolean = true
) {
    val maxAllowedRating: Float
        get() = if (isPremiumStorm) 8.1f else 7.0f
}

fun formatTornadoRating(rating: Float): String {
    val tenths = (rating * 10f).roundToInt().coerceIn(0, 81)
    return if (tenths % 10 == 0) {
        "F${tenths / 10}"
    } else {
        "F${tenths / 10}.${tenths % 10}"
    }
}

data class TelemetrySnapshot(
    val efCategory: Int = 2,
    val tornadoRating: Float = 2.4f,
    val ratingLabel: String = "F2.4",
    val windSpeedMph: Int = 128,
    val totalDamageDollars: Long = 0L,
    val bankrollDollars: Long = STARTING_BANKROLL_DOLLARS,
    val airborneCount: Int = 0,
    val intactCount: Int = 0,
    val destroyedCount: Int = 0,
    val activeConfig: StormConfig = StormConfig(),
    val interactionMode: InteractionMode = InteractionMode.STEER_STORM,
    val selectedPropType: PropType = PropType.HOUSE,
    val currentPreset: ScenarioPreset = ScenarioPreset.HIGHWAY_CITY_BUNKER,
    val vehicleSpec: TornadoVehicleSpec = TornadoVehicleSpec(),
    val interceptReport: InterceptReport = InterceptReport(),
    val radarSnapshot: RadarSnapshot = RadarSnapshot(),
    val impactEventCounter: Long = 0L,
    val lastInterceptPayoutDollars: Long = 0L,
    val interceptPayoutCounter: Long = 0L,
    val funnelFormationScale: Float = 1f,
    val stormCycleLabel: String = "MATURE VORTEX",
    val isPremiumUnlocked: Boolean = false
)
