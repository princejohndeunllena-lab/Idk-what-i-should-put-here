package com.example.simulation

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class TornadoEngine {

    val props = mutableListOf<WorldProp>()
    val vehicles = mutableListOf<TornadoVehicleEntity>()
    val probes = mutableListOf<DeployedProbe>()
    val particles = mutableListOf<DebrisParticle>()
    val scars = mutableListOf<GroundScar>()
    val shockwaves = mutableListOf<ShockwaveRing>()
    val bolts = mutableListOf<LightningBolt>()

    val primaryVortex = VortexCore(x = -3.8f, z = 0.2f, targetX = -3.8f, targetZ = 0.2f)
    val secondaryVortex = VortexCore(x = -1.8f, z = 1.6f, targetX = -1.8f, targetZ = 1.6f)
    val camera = Camera3D()

    var config = StormConfig()
        private set
    var interactionMode = InteractionMode.STEER_STORM
    var selectedPropType = PropType.HOUSE
    var currentPreset = ScenarioPreset.HIGHWAY_CITY_BUNKER
        private set

    var currentVehicleSpec = TornadoVehicleSpec()
        private set

    // Manual Drive Controls
    var manualSteerInput: Float = 0f
    var manualThrottleInput: Float = 0f
    var manualAnchorDrop: Boolean = false

    // First-Person On-Foot Controls (after exiting vehicle)
    var personX: Float = -4.9f
    var personY: Float = 0f
    var personZ: Float = 2.13f
    var personYaw: Float = 0.3f
    var personPitch: Float = -0.07f
    var personMoveForward: Float = 0f
    var personMoveStrafe: Float = 0f
    private var personWindMph: Int = 0
    private var personBuffeted: Boolean = false

    // Dynamic Tornado Lifecycle (roam + rope-out + reform touchdown)
    var funnelFormationScale: Float = 1f
        private set
    private var stormCycleTimer: Float = 0f
    private var stormCycleLabel: String = "MATURE VORTEX"

    // Intercept test telemetry (Dedicated 1,080 MPH Wind Tunnel)
    var isTestingIntercept: Boolean = false
        private set
    var windTunnelElapsed: Float = 0f
        private set
    var windTunnelMph: Int = 0
        private set
    var windTunnelTargetMph: Int = WIND_TUNNEL_MAX_MPH
        private set
    var windTunnelAutoRamp: Boolean = true
        private set
    var windTunnelBreachMph: Int = 0
        private set
    private var windTunnelRewardGranted: Boolean = false
    private var preTunnelVehicleX: Float = -3.8f
    private var preTunnelVehicleZ: Float = 1.65f
    private var preTunnelVehicleHeading: Float = 0f
    private var interceptStatus = InterceptStatus.IDLE
    private var interceptCoreTime = 0f
    private var peakInterceptWind = 0
    private var minInterceptPressure = 1008

    var totalDamageDollars: Long = 0L
        private set
    var bankrollDollars: Long = STARTING_BANKROLL_DOLLARS
        private set
    var lastInterceptPayoutDollars: Long = 0L
        private set
    var lastInterceptPayoutSource: String = ""
        private set
    var interceptPayoutCounter: Long = 0L
        private set
    var totalProbeDataPackets: Int = 0
        private set
    var isPremiumUnlocked: Boolean = false
    var radarMode: RadarMode = RadarMode.REFLECTIVITY
    var radarRangeIndex: Int = 1 // 0 = Close (450m), 1 = Sector (800m), 2 = Wide (1350m)
        private set
    var impactCounter: Long = 0L
        private set
    var skyFlashAlpha: Float = 0f
        private set
    var screenShakeAmount: Float = 0f
        private set
    var elapsedTime: Float = 0f
        private set

    private var nextPropId = 1
    private var nextVehicleId = 1
    private var nextProbeId = 1
    private var scarAccumulator = 0f
    private var radarTrailAccumulator = 0f
    private var probeRewardAccumulator = 0f
    private var coreInterceptRewardTimer = 0f
    private var lastPhotoCaptureTime = -10f
    private var savedChaseSpec: TornadoVehicleSpec? = null
    private val vortexTrailWorld = ArrayDeque<Pair<Float, Float>>(18)
    private var roamLegIndex = 0
    private var roamLegTimer = 0f
    private var roamWayX = -6.2f
    private var roamWayZ = -1.6f
    private var roamDirSign = -1f
    private var roamSideSign = 1f
    private var lightningTimer = 2.8f
    private var sisterSideTimer = 0f
    private var lastAutoProbeTime = -10f
    private var smoothedSteerVisual = 0f
    private var wasInteriorCam = false
    private var wasOnFootCam = false
    private var savedExtPitch = 0.22f
    private var savedExtDistance = 12.5f
    private val rng = Random(42)
    private val explodeScratch = ArrayList<WorldProp>(16)

    init {
        loadPreset(ScenarioPreset.HIGHWAY_CITY_BUNKER)
    }

    companion object {
        const val BUNKER_X = -4.8f
        const val BUNKER_Z = -5.6f
        const val BUNKER_APRON_Z = -4.0f
    }

    fun updateConfig(transform: (StormConfig) -> StormConfig) {
        val prevSandbox = config.isSandboxMode
        val next = transform(config)
        config = next
        if (!prevSandbox && next.isSandboxMode) {
            savedChaseSpec = currentVehicleSpec
        } else if (prevSandbox && !next.isSandboxMode) {
            savedChaseSpec?.let { restored ->
                currentVehicleSpec = restored
                if (vehicles.isNotEmpty()) {
                    vehicles.last().spec = restored
                }
                clampRadarModeToSpec(restored)
            }
            savedChaseSpec = null
        }
    }

    fun isLeadVehicleLifted(): Boolean {
        val lead = vehicles.lastOrNull()
        val vehicleAirborne = lead != null && lead.y > 0.18f
        val tunnelLofted = isTestingIntercept && interceptStatus == InterceptStatus.LOFTED_BREACH
        return vehicleAirborne || tunnelLofted
    }

    private fun awardDollars(
        amount: Long,
        isInterceptReward: Boolean = false,
        sourceLabel: String = "TORNADO INTERCEPT"
    ) {
        if (config.isSandboxMode || amount <= 0L || isLeadVehicleLifted()) return
        bankrollDollars += amount
        if (isInterceptReward) {
            lastInterceptPayoutDollars = amount
            lastInterceptPayoutSource = sourceLabel
            interceptPayoutCounter++
        }
    }

    /**
     * Captures a live tornado photo for intercept research & pays strictly $157
     * unless Sandbox Mode is enabled or the player's vehicle is currently lifted off the ground.
     */
    fun captureTornadoPhotoIntercept(): Long {
        if (config.isSandboxMode || isLeadVehicleLifted()) return 0L
        if (config.efLevel < 0.4f || funnelFormationScale < 0.15f) return 0L
        if (elapsedTime - lastPhotoCaptureTime < 1.5f) return 0L

        val payout = CAPTURE_PAYOUT_DOLLARS
        lastPhotoCaptureTime = elapsedTime
        awardDollars(payout, isInterceptReward = true, sourceLabel = "TORNADO CAPTURE")
        return payout
    }

    fun updateVehicleSpec(spec: TornadoVehicleSpec) {
        currentVehicleSpec = spec
    }

    /**
     * Applies a vehicle/equipment upgrade or removal against [bankrollDollars].
     * Installing higher-value parts costs the difference; removing parts refunds 100%.
     * Returns null on success or a short shortfall message if funds are insufficient.
     */
    fun tryPurchaseVehicleSpec(newSpec: TornadoVehicleSpec): String? {
        if (!config.isSandboxMode) {
            val deltaCost = (newSpec.totalBuildCostDollars - currentVehicleSpec.totalBuildCostDollars).toLong()
            if (deltaCost > bankrollDollars) {
                val shortfall = deltaCost - bankrollDollars
                return "Need $${shortfall} more! Earn funds from storm intercepts & probes."
            }
            bankrollDollars -= deltaCost
        }
        currentVehicleSpec = newSpec
        if (vehicles.isEmpty()) {
            deployCustomVehicle(newSpec)
        } else {
            val lead = vehicles.last()
            val prevMaxHp = lead.spec.maxHp
            lead.spec = newSpec
            val hpDelta = (newSpec.maxHp - prevMaxHp).coerceAtLeast(0)
            lead.hp = (lead.hp + hpDelta).coerceIn(0f, newSpec.maxHp.toFloat())
            lead.armorIntegrity = (lead.hp / newSpec.maxHp.toFloat()).coerceIn(0f, 1f)
        }
        clampRadarModeToSpec(newSpec)
        return null
    }

    private fun clampRadarModeToSpec(spec: TornadoVehicleSpec) {
        if (!spec.radarTier.unlocksVelocity && radarMode != RadarMode.REFLECTIVITY) {
            radarMode = RadarMode.REFLECTIVITY
        } else if (!spec.radarTier.unlocksDebrisAndProbes &&
            (radarMode == RadarMode.DEBRIS_BALL || radarMode == RadarMode.STORM_TRACK)
        ) {
            radarMode = RadarMode.VELOCITY
        }
    }

    fun setRadarMode(mode: RadarMode): Boolean {
        val tier = currentVehicleSpec.radarTier
        val allowed = when (mode) {
            RadarMode.REFLECTIVITY -> true
            RadarMode.VELOCITY -> tier.unlocksVelocity
            RadarMode.DEBRIS_BALL, RadarMode.STORM_TRACK -> tier.unlocksDebrisAndProbes
        }
        if (!allowed) return false
        radarMode = mode
        return true
    }

    fun cycleRadarRange() {
        radarRangeIndex = (radarRangeIndex + 1) % 3
    }

    fun deployCustomVehicle(
        spec: TornadoVehicleSpec = currentVehicleSpec,
        wx: Float = -3.8f,
        wz: Float = 2.13f,
        replaceActive: Boolean = false
    ): TornadoVehicleEntity {
        currentVehicleSpec = spec
        if (replaceActive) {
            vehicles.clear()
        } else if (vehicles.size >= 5) {
            vehicles.removeAt(0)
        }
        val clampedX = wx.coerceIn(-8.8f, 8.8f)
        val clampedZ = wz.coerceIn(-8.8f, 8.8f)
        val entity = TornadoVehicleEntity(
            id = nextVehicleId++,
            spec = spec,
            x = clampedX,
            y = 0f,
            z = clampedZ,
            heading = atan2(primaryVortex.x - clampedX, primaryVortex.z - clampedZ)
        )
        vehicles.add(entity)
        return entity
    }

    fun washVehicleStains() {
        for (i in 0 until vehicles.size) {
            vehicles[i].rainStainLevel = 0f
            vehicles[i].mudStainLevel = 0f
        }
    }

    fun applyVehicleDamage(vehicle: TornadoVehicleEntity, rawHpDamage: Float) {
        if (rawHpDamage <= 0f) return
        val maxHp = vehicle.spec.maxHp.toFloat().coerceAtLeast(1f)
        vehicle.hp = (vehicle.hp - rawHpDamage).coerceIn(0f, maxHp)
        vehicle.armorIntegrity = (vehicle.hp / maxHp).coerceIn(0f, 1f)
    }

    fun repairActiveVehicle() {
        for (i in 0 until vehicles.size) {
            val v = vehicles[i]
            v.hp = v.spec.maxHp.toFloat()
            v.armorIntegrity = 1f
            v.roll = 0f
            v.pitch = 0f
        }
    }

    fun isOnPavedSurface(x: Float, z: Float): Boolean {
        if (currentPreset != ScenarioPreset.HIGHWAY_CITY_BUNKER) return false
        val onHighway = z in 0.70f..2.50f
        val onBunkerApron = x in -6.35f..-3.25f && z in -5.85f..1.05f
        val onCityPavement = x in 1.15f..8.85f && z in -6.50f..6.50f
        return onHighway || onBunkerApron || onCityPavement
    }

    fun isOnMudZone(x: Float, z: Float): Boolean {
        if (!isOnPavedSurface(x, z)) return true
        for (i in 0 until scars.size) {
            val scar = scars[i]
            if (hypot(x - scar.x, z - scar.z) <= scar.radius + 0.55f) {
                return true
            }
        }
        return false
    }

    fun exitVehicleOnFoot() {
        val lead = vehicles.lastOrNull() ?: deployCustomVehicle(currentVehicleSpec)
        if (isTestingIntercept) {
            stopTestIntercept()
        }
        manualSteerInput = 0f
        manualThrottleInput = 0f
        personMoveForward = 0f
        personMoveStrafe = 0f
        personX = (lead.x + cos(lead.heading) * 1.15f).coerceIn(-8.8f, 8.8f)
        personZ = (lead.z - sin(lead.heading) * 1.15f).coerceIn(-8.8f, 8.8f)
        personY = 0f
        personYaw = lead.heading
        personPitch = -0.07f
        interactionMode = InteractionMode.ON_FOOT
        config = config.copy(isInteriorCam = false, isChaseCam = false)
    }

    fun enterVehicleFromFoot(useInteriorCam: Boolean = false) {
        if (vehicles.isEmpty()) {
            deployCustomVehicle(currentVehicleSpec)
        }
        personMoveForward = 0f
        personMoveStrafe = 0f
        personBuffeted = false
        personWindMph = 0
        interactionMode = InteractionMode.DRIVE_VEHICLE
        config = config.copy(isChaseCam = true, isInteriorCam = useInteriorCam)
    }

    fun lookOnFoot(deltaYaw: Float, deltaPitch: Float) {
        personYaw += deltaYaw
        personPitch = (personPitch + deltaPitch).coerceIn(-0.42f, 0.26f)
    }

    fun triggerNewTornadoFormation() {
        stormCycleTimer = 27.6f
        funnelFormationScale = 0.14f
        stormCycleLabel = "FUNNEL TOUCHDOWN!"
        val nx = ((rng.nextFloat() - 0.5f) * 10.5f).coerceIn(-6.8f, 6.8f)
        val nz = ((rng.nextFloat() - 0.5f) * 9.0f).coerceIn(-6.2f, 6.2f)
        primaryVortex.x = nx
        primaryVortex.z = nz
        primaryVortex.targetX = nx
        primaryVortex.targetZ = nz
        skyFlashAlpha = max(skyFlashAlpha, 0.45f)
    }

    fun startTestIntercept() {
        val lead = vehicles.lastOrNull() ?: deployCustomVehicle(currentVehicleSpec)
        if (!isTestingIntercept) {
            preTunnelVehicleX = lead.x
            preTunnelVehicleZ = lead.z
            preTunnelVehicleHeading = lead.heading
        }
        lead.hp = lead.spec.maxHp.toFloat()
        lead.armorIntegrity = 1f
        lead.x = 0f
        lead.y = 0f
        lead.z = 0f
        lead.heading = 0f
        lead.vx = 0f
        lead.vy = 0f
        lead.vz = 0f
        lead.pitch = 0f
        lead.roll = 0f
        lead.anchorsDeployed = false
        lead.spikeExtension = 0f

        isTestingIntercept = true
        windTunnelElapsed = 0f
        windTunnelMph = if (windTunnelAutoRamp) 75 else windTunnelTargetMph.coerceIn(75, WIND_TUNNEL_MAX_MPH)
        windTunnelBreachMph = 0
        windTunnelRewardGranted = false
        interceptStatus = InterceptStatus.APPROACHING
        interceptCoreTime = 0f
        peakInterceptWind = windTunnelMph
        minInterceptPressure = 1006
        funnelFormationScale = 1f
        if (!config.isInteriorCam) {
            camera.targetX = 0f
            camera.targetY = 0.72f
            camera.targetZ = 0.25f
            camera.yaw = 0.68f
            camera.pitch = 0.16f
            camera.distance = 8.2f
        }
        config = config.copy(isChaseCam = true)
    }

    fun setWindTunnelSpeed(targetMph: Int, autoRamp: Boolean = false) {
        windTunnelAutoRamp = autoRamp
        windTunnelTargetMph = targetMph.coerceIn(75, WIND_TUNNEL_MAX_MPH)
        if (isTestingIntercept && !autoRamp) {
            // Allow immediate wind speed selection & recovery if user dials speed back down
            if (windTunnelTargetMph <= (vehicles.lastOrNull()?.spec?.maxSafeWindMph ?: WIND_TUNNEL_MAX_MPH) &&
                interceptStatus == InterceptStatus.LOFTED_BREACH
            ) {
                retestWindTunnel()
            } else {
                windTunnelMph = windTunnelTargetMph
                if (windTunnelMph > peakInterceptWind) {
                    peakInterceptWind = windTunnelMph
                }
            }
        }
    }

    fun retestWindTunnel() {
        if (!isTestingIntercept) {
            startTestIntercept()
            return
        }
        val lead = vehicles.lastOrNull() ?: return
        lead.hp = lead.spec.maxHp.toFloat()
        lead.armorIntegrity = 1f
        lead.x = 0f
        lead.y = 0f
        lead.z = 0f
        lead.heading = 0f
        lead.vx = 0f
        lead.vy = 0f
        lead.vz = 0f
        lead.pitch = 0f
        lead.roll = 0f
        lead.anchorsDeployed = false
        lead.spikeExtension = 0f
        windTunnelElapsed = 0f
        windTunnelMph = if (windTunnelAutoRamp) 75 else windTunnelTargetMph.coerceIn(75, WIND_TUNNEL_MAX_MPH)
        windTunnelBreachMph = 0
        windTunnelRewardGranted = false
        interceptStatus = InterceptStatus.APPROACHING
        interceptCoreTime = 0f
        peakInterceptWind = windTunnelMph
    }

    fun stopTestIntercept() {
        val wasTesting = isTestingIntercept
        isTestingIntercept = false
        windTunnelElapsed = 0f
        windTunnelMph = 0
        windTunnelBreachMph = 0
        windTunnelRewardGranted = false
        interceptStatus = InterceptStatus.IDLE
        manualAnchorDrop = false
        config = config.copy(isChaseCam = false)
        for (v in vehicles) {
            v.anchorsDeployed = false
            v.spikeExtension = 0f
        }
        if (wasTesting) {
            vehicles.lastOrNull()?.let { lead ->
                lead.x = preTunnelVehicleX.coerceIn(-8.8f, 8.8f)
                lead.y = 0f
                lead.z = preTunnelVehicleZ.coerceIn(-8.8f, 8.8f)
                lead.heading = preTunnelVehicleHeading
                lead.vx = 0f
                lead.vy = 0f
                lead.vz = 0f
                lead.pitch = 0f
                lead.roll = 0f
            }
        }
    }

    fun orbitCamera(deltaYaw: Float, deltaPitch: Float) {
        camera.yaw += deltaYaw
        camera.pitch = (camera.pitch + deltaPitch).coerceIn(0.14f, 1.18f)
    }

    fun zoomCamera(scaleFactor: Float) {
        camera.distance = (camera.distance / scaleFactor).coerceIn(5.5f, 22.5f)
    }

    fun resetCamera() {
        camera.targetX = 0f
        camera.targetY = 1.4f
        camera.targetZ = 0f
        camera.yaw = 0.24f
        camera.pitch = 0.22f
        camera.distance = 13.5f
    }

    fun deployProbe(probeType: ProbeType = currentVehicleSpec.selectedProbeType): DeployedProbe {
        if (probes.size >= 16) {
            probes.removeAt(0)
        }
        val lead = vehicles.lastOrNull()
        val spawnX = when {
            interactionMode == InteractionMode.ON_FOOT -> (personX + sin(personYaw) * 0.45f).coerceIn(-8.9f, 8.9f)
            lead != null -> (lead.x - sin(lead.heading) * 0.4f).coerceIn(-8.9f, 8.9f)
            else -> (primaryVortex.x - 1.8f).coerceIn(-8.9f, 8.9f)
        }
        val spawnZ = when {
            interactionMode == InteractionMode.ON_FOOT -> (personZ + cos(personYaw) * 0.45f).coerceIn(-8.9f, 8.9f)
            lead != null -> (lead.z - cos(lead.heading) * 0.4f).coerceIn(-8.9f, 8.9f)
            else -> (primaryVortex.z + 1.4f).coerceIn(-8.9f, 8.9f)
        }
        val dx = primaryVortex.x - spawnX
        val dz = primaryVortex.z - spawnZ
        val d = max(hypot(dx, dz), 0.1f)
        val isRocket = probeType == ProbeType.ROCKET_PROBE
        val isChaff = probeType == ProbeType.CHAFF_TRACER
        val probe = DeployedProbe(
            id = nextProbeId++,
            type = probeType,
            x = spawnX,
            y = if (isRocket) 0.45f else 0.08f,
            z = spawnZ,
            vx = if (isRocket) (dx / d) * 6.8f else 0f,
            vy = if (isRocket) 6.5f else 0f,
            vz = if (isRocket) (dz / d) * 6.8f else 0f
        )
        probes.add(probe)
        if (isChaff) {
            repeat(16) {
                spawnParticle(
                    x = spawnX,
                    y = 0.5f,
                    z = spawnZ,
                    colorArgb = if (it % 2 == 0) 0xFFA855F7 else 0xFF38BDF8,
                    shape = ParticleShape.LEAF,
                    isEmber = true,
                    speedMult = 1.25f
                )
            }
        } else if (isRocket) {
            repeat(10) {
                spawnParticle(
                    x = spawnX,
                    y = 0.4f,
                    z = spawnZ,
                    colorArgb = 0xFFEF4444,
                    shape = ParticleShape.SPARK,
                    isEmber = true,
                    speedMult = 0.9f
                )
            }
        }
        impactCounter++
        return probe
    }

    fun loadPreset(preset: ScenarioPreset) {
        currentPreset = preset
        props.clear()
        vehicles.clear()
        probes.clear()
        particles.clear()
        scars.clear()
        shockwaves.clear()
        bolts.clear()
        isTestingIntercept = false
        windTunnelElapsed = 0f
        windTunnelMph = 0
        windTunnelBreachMph = 0
        windTunnelRewardGranted = false
        interceptStatus = InterceptStatus.IDLE
        totalDamageDollars = 0L
        screenShakeAmount = 0f
        skyFlashAlpha = 0f
        lastAutoProbeTime = -10f
        vortexTrailWorld.clear()
        primaryVortex.x = 2.6f
        primaryVortex.z = -1.6f
        primaryVortex.targetX = 2.6f
        primaryVortex.targetZ = -1.6f
        primaryVortex.vx = 0f
        primaryVortex.vz = 0f
        roamLegIndex = 0
        roamLegTimer = 0f
        roamDirSign = -1f
        roamSideSign = 1f
        roamWayX = -5.8f
        roamWayZ = -1.6f

        when (preset) {
            ScenarioPreset.HIGHWAY_CITY_BUNKER -> populateHighwayCityBunker()
            ScenarioPreset.STORM_PLAINS -> Unit
            ScenarioPreset.PRAIRIE_TOWN -> populatePrairieTown()
            ScenarioPreset.HEARTLAND_FARM -> populateHeartlandFarm()
            ScenarioPreset.INDUSTRIAL_YARD -> populateIndustrialYard()
            ScenarioPreset.OPEN_PLAINS -> Unit
        }
        // Always load the player's vehicle onto the road / highway ready to drive or intercept
        val startZ = if (preset == ScenarioPreset.HIGHWAY_CITY_BUNKER) 1.65f else 2.13f
        deployCustomVehicle(currentVehicleSpec, wx = -3.8f, wz = startZ, replaceActive = true)
    }

    private fun populateHighwayCityBunker() {
        // 1. Village District (West / Southwest side along village lane)
        val villageHouses = listOf(
            -7.4f to 3.8f, -5.2f to 4.2f, -3.1f to 3.9f,
            -6.8f to 6.1f, -4.2f to 6.2f, -7.8f to -1.2f
        )
        villageHouses.forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.HOUSE, x, z, variant = idx % 3)
        }
        spawnProp(PropType.BARN, -2.2f, 5.8f, variant = 0)
        listOf(
            -8.2f to 2.8f, -6.2f to 5.0f, -1.8f to 3.6f,
            -8.0f to -3.0f, -7.4f to -5.4f, -2.2f to -4.6f
        ).forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.TREE, x, z, variant = idx % 2)
        }

        // 2. City District + Prominent Town Hall (East side plaza)
        spawnProp(PropType.TOWN_HALL, 5.0f, -3.8f, variant = 0)
        val cityTowers = listOf(
            2.0f to -4.8f, 7.6f to -4.6f,
            2.2f to -1.2f, 7.4f to -1.2f,
            2.4f to 4.2f, 5.4f to 4.8f, 7.8f to 4.4f
        )
        cityTowers.forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.CITY_BUILDING, x, z, variant = idx % 3)
        }
        spawnProp(PropType.WATER_TOWER, 0.4f, -4.6f)

        // 3. Highway & City / Village Vehicles (clear of Bunker apron at x=-4.8, z=-5.6..-3.0)
        listOf(
            -6.6f to 1.95f, -0.4f to 1.25f, 3.2f to 1.95f,
            6.8f to 1.25f, -4.2f to 5.0f, 4.9f to -1.6f
        ).forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.CAR, x, z, variant = idx % 3)
        }
        listOf(0.8f to 4.4f, 6.6f to -2.4f, 1.2f to -2.0f).forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.TREE, x, z, variant = idx % 2)
        }
    }

    private fun populatePrairieTown() {
        val houseCoords = listOf(
            -2.4f to -3.2f, 0.6f to -3.4f, 3.6f to -3.0f, 6.0f to -2.8f,
            -2.0f to 2.0f, 1.4f to 2.2f, 4.6f to 2.0f, 6.8f to 3.2f,
            -3.4f to 5.0f, 2.8f to 5.4f
        )
        houseCoords.forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.HOUSE, x, z, variant = idx % 3)
        }
        spawnProp(PropType.WATER_TOWER, 2.6f, -0.6f)
        listOf(
            -3.8f to -0.6f, -0.6f to -0.5f, 4.4f to -0.5f,
            6.8f to -0.6f, 0.2f to 3.8f
        ).forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.CAR, x, z, variant = idx % 3)
        }
        listOf(
            -6.2f to -4.6f, -4.2f to -4.2f, -0.8f to -5.2f, 5.2f to -5.0f,
            7.4f to -4.2f, -5.6f to 4.2f, -1.2f to 5.8f, 5.6f to 5.6f,
            7.6f to 4.8f, 0.8f to -1.2f
        ).forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.TREE, x, z, variant = idx % 2)
        }
    }

    private fun populateHeartlandFarm() {
        listOf(-1.8f to -2.4f, 4.2f to -1.8f, 1.2f to 3.8f).forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.BARN, x, z, variant = idx % 2)
        }
        spawnProp(PropType.HOUSE, -3.6f, 1.8f)
        spawnProp(PropType.WATER_TOWER, 5.4f, 2.6f)
        repeat(11) {
            val cx = -4.0f + rng.nextFloat() * 10.5f
            val cz = -4.4f + rng.nextFloat() * 9.0f
            spawnProp(PropType.COW, cx, cz)
        }
        repeat(12) { idx ->
            val tx = -6.5f + (idx % 6) * 2.6f + rng.nextFloat() * 0.6f
            val tz = if (idx < 6) -5.4f + rng.nextFloat() * 0.8f else 5.2f + rng.nextFloat() * 0.8f
            spawnProp(PropType.TREE, tx, tz, variant = idx % 2)
        }
        spawnProp(PropType.CAR, -0.8f, 0.2f, variant = 1)
    }

    private fun populateIndustrialYard() {
        listOf(
            -2.4f to -2.8f, 0.2f to -2.8f, 2.8f to -2.8f,
            -1.2f to 1.2f, 1.6f to 1.2f, 4.4f to 1.2f,
            0.2f to 4.8f, 3.4f to 4.8f
        ).forEach { (x, z) ->
            spawnProp(PropType.FUEL_TANK, x, z)
        }
        spawnProp(PropType.WATER_TOWER, 5.8f, -2.6f)
        spawnProp(PropType.WATER_TOWER, -3.2f, 4.2f)
        listOf(-3.6f to -0.4f, 5.6f to 3.8f, 6.8f to -0.4f).forEachIndexed { idx, (x, z) ->
            spawnProp(PropType.CAR, x, z, variant = idx % 3)
        }
    }

    fun spawnProp(type: PropType, wx: Float, wz: Float, variant: Int = rng.nextInt(3)) {
        if (props.size > 140) {
            val deadIndex = props.indexOfFirst { it.state == PropState.DESTROYED }
            if (deadIndex >= 0) props.removeAt(deadIndex) else props.removeAt(0)
        }
        props.add(
            WorldProp(
                id = nextPropId++,
                type = type,
                x = wx.coerceIn(-9.0f, 9.0f),
                y = 0.45f,
                z = wz.coerceIn(-9.0f, 9.0f),
                yaw = (rng.nextFloat() - 0.5f) * 0.35f,
                orbitPhase = rng.nextFloat() * (2f * PI.toFloat()),
                variant = variant
            )
        )
    }

    fun spawnWave() {
        val types = listOf(
            PropType.HOUSE, PropType.BARN, PropType.TREE,
            PropType.CAR, PropType.FUEL_TANK, PropType.COW, PropType.WATER_TOWER,
            PropType.CITY_BUILDING, PropType.TOWN_HALL
        )
        repeat(8) {
            val type = types[rng.nextInt(types.size)]
            val wx = -7.2f + rng.nextFloat() * 14.4f
            val wz = -6.8f + rng.nextFloat() * 13.6f
            spawnProp(type, wx, wz)
        }
    }

    fun setStormTarget(wx: Float, wz: Float) {
        if (config.isAutoRoam) {
            config = config.copy(isAutoRoam = false)
        }
        funnelFormationScale = 1f
        stormCycleLabel = "MATURE VORTEX"
        primaryVortex.targetX = wx.coerceIn(-9.0f, 9.0f)
        primaryVortex.targetZ = wz.coerceIn(-9.0f, 9.0f)
    }

    fun triggerSuctionPulse() {
        primaryVortex.pulseBoost = 1.0f
        if (config.isTwinVortex) secondaryVortex.pulseBoost = 0.9f
        val efColor = if (config.isFirenado) 0xFFFF6B2B else 0xFF2DD4BF
        shockwaves.add(
            ShockwaveRing(
                x = primaryVortex.x,
                y = 0.12f,
                z = primaryVortex.z,
                radius = 0.4f,
                maxRadius = 5.2f,
                alpha = 0.95f,
                colorArgb = efColor
            )
        )
        for (prop in props) {
            if (prop.state == PropState.DESTROYED) continue
            val dx = primaryVortex.x - prop.x
            val dz = primaryVortex.z - prop.z
            val dist = hypot(dx, dz)
            if (dist < 5.6f && dist > 0.02f) {
                val strength = (1f - dist / 5.6f) * 10.5f / prop.type.mass
                prop.vx += (dx / dist) * strength
                prop.vz += (dz / dist) * strength
                prop.vy += 6.2f / prop.type.mass
                prop.state = PropState.SWIRLING
            }
        }
        addShake(0.45f)
        impactCounter++
    }

    fun releaseAirborneDebris() {
        var flungAny = false
        for (prop in props) {
            if (prop.state == PropState.SWIRLING || prop.y > 0.8f) {
                val dx = prop.x - primaryVortex.x
                val dz = prop.z - primaryVortex.z
                val angle = atan2(dz, dx) + 0.55f
                val speed = 10.5f + config.efLevel * 2.6f
                prop.vx = cos(angle) * speed
                prop.vz = sin(angle) * speed
                prop.vy = 3.5f
                prop.state = PropState.THROWN
                flungAny = true
            }
        }
        if (flungAny) {
            shockwaves.add(
                ShockwaveRing(
                    x = primaryVortex.x,
                    y = 0.2f,
                    z = primaryVortex.z,
                    radius = 0.8f,
                    maxRadius = 4.4f,
                    alpha = 0.85f,
                    colorArgb = 0xFFFBBF24
                )
            )
            addShake(0.35f)
            impactCounter++
        }
    }

    fun strikeLightning(wx: Float, wz: Float) {
        val targetX = wx.coerceIn(-9.0f, 9.0f)
        val targetZ = wz.coerceIn(-9.0f, 9.0f)
        val segments = 9
        val px = FloatArray(segments)
        val py = FloatArray(segments)
        val pz = FloatArray(segments)
        val startX = (targetX + (rng.nextFloat() - 0.5f) * 2.6f).coerceIn(-9.2f, 9.2f)
        val startZ = (targetZ + (rng.nextFloat() - 0.5f) * 2.6f).coerceIn(-9.2f, 9.2f)
        for (i in 0 until segments) {
            val t = i.toFloat() / (segments - 1)
            val jitter = if (i == 0 || i == segments - 1) 0f else (rng.nextFloat() - 0.5f) * 0.95f
            px[i] = startX + (targetX - startX) * t + jitter
            py[i] = 7.4f * (1f - t)
            pz[i] = startZ + (targetZ - startZ) * t + (if (i == 0 || i == segments - 1) 0f else (rng.nextFloat() - 0.5f) * 0.95f)
        }
        bolts.add(LightningBolt(px, py, pz, life = 0.36f, maxLife = 0.36f))
        skyFlashAlpha = 0.78f
        shockwaves.add(
            ShockwaveRing(
                x = targetX,
                y = 0.08f,
                z = targetZ,
                radius = 0.25f,
                maxRadius = 2.8f,
                alpha = 0.95f,
                colorArgb = 0xFF38BDF8
            )
        )
        scars.add(GroundScar(targetX, targetZ, radius = 0.52f, intensity = 0.85f, scorched = true))
        if (scars.size > 160) scars.removeAt(0)

        for (prop in props) {
            if (prop.state == PropState.DESTROYED) continue
            val dx = prop.x - targetX
            val dz = prop.z - targetZ
            val dist = hypot(dx, dz)
            if (dist < 2.2f) {
                prop.onFire = true
                val push = (1f - dist / 2.2f) * 8.5f
                val safeDist = max(dist, 0.05f)
                prop.vx += (dx / safeDist) * push
                prop.vz += (dz / safeDist) * push
                prop.vy += 5.4f
                prop.health -= 0.65f
                if (prop.type.isExplosive || prop.health <= 0f) {
                    destroyProp(prop, explosiveBlast = prop.type.isExplosive)
                }
            }
        }
        for (vehicle in vehicles) {
            val dx = vehicle.x - targetX
            val dz = vehicle.z - targetZ
            val dist = hypot(dx, dz)
            if (dist < 2.4f) {
                val lightningShield = if (vehicle.spec.pod == InstrumentPod.LIGHTNING_ROD) 0.55f else 1.0f
                val boltDmg = (34f * (1f - dist / 2.4f) * lightningShield) / vehicle.spec.armorStrength
                applyVehicleDamage(vehicle, boltDmg)
                vehicle.roll += (rng.nextFloat() - 0.5f) * 0.45f
            }
        }
        repeat(18) {
            spawnParticle(
                x = targetX,
                y = 0.5f,
                z = targetZ,
                colorArgb = if (it % 2 == 0) 0xFF38BDF8 else 0xFFFBBF24,
                shape = ParticleShape.SPARK,
                isEmber = true,
                speedMult = 1.6f
            )
        }
        addShake(0.55f)
        impactCounter++
    }

    fun step(rawDt: Float) {
        if (config.isPaused) return
        val timeScale = if (config.isSlowMotion) 0.35f else 1.0f
        val dt = min(rawDt, 0.05f) * timeScale
        elapsedTime += dt

        skyFlashAlpha = max(0f, skyFlashAlpha - rawDt * 2.4f)
        screenShakeAmount = max(0f, screenShakeAmount - rawDt * 2.6f)

        // Dynamic Cyclic Tornado Lifecycle in Sandbox Mode (mature roaming -> rope-out -> new touchdown)
        if (config.isCyclicTornado && !isTestingIntercept && config.efLevel >= 0.8f) {
            stormCycleTimer = (stormCycleTimer + dt) % 32.0f
            when {
                stormCycleTimer < 25.0f -> {
                    funnelFormationScale += (1.0f - funnelFormationScale) * min(1f, dt * 3.5f)
                    stormCycleLabel = "MATURE VORTEX"
                }
                stormCycleTimer < 27.6f -> {
                    // Rope-out & occlusion
                    val t = (stormCycleTimer - 25.0f) / 2.6f
                    funnelFormationScale = (1f - t * 0.88f).coerceIn(0.10f, 1f)
                    stormCycleLabel = "ROPING OUT"
                }
                else -> {
                    // Wall cloud lowers a newly formed tornado funnel
                    val prevLabel = stormCycleLabel
                    val t = ((stormCycleTimer - 27.6f) / 4.4f).coerceIn(0f, 1f)
                    funnelFormationScale = (0.12f + t * 0.88f).coerceIn(0.12f, 1f)
                    stormCycleLabel = "NEW TORNADO FORMING"
                    if (prevLabel == "ROPING OUT") {
                        val shiftX = (rng.nextFloat() - 0.5f) * 7.5f
                        val shiftZ = (rng.nextFloat() - 0.5f) * 6.5f
                        primaryVortex.targetX = (primaryVortex.x + shiftX).coerceIn(-7.2f, 7.2f)
                        primaryVortex.targetZ = (primaryVortex.z + shiftZ).coerceIn(-6.8f, 6.8f)
                        skyFlashAlpha = max(skyFlashAlpha, 0.35f)
                    }
                }
            }
        } else {
            funnelFormationScale = 1f
            stormCycleLabel = "MATURE VORTEX"
        }

        var evadingVehicle = false
        if (config.isAutoRoam) {
            // Check if any player vehicle is approaching to intercept -> active left/right/sideways evasion!
            val lead = vehicles.lastOrNull()
            if (lead != null) {
                val vxToTor = primaryVortex.x - lead.x
                val vzToTor = primaryVortex.z - lead.z
                val dVeh = hypot(vxToTor, vzToTor)
                if (dVeh < 4.9f) {
                    evadingVehicle = true
                    val safeD = max(dVeh, 0.1f)
                    val awayX = vxToTor / safeD
                    val awayZ = vzToTor / safeD
                    // Pure perpendicular sideways vector (left/right relative to approach)
                    val perpX = -awayZ
                    val perpZ = awayX
                    val sideSign = if ((roamLegIndex and 1) == 0) 1f else -1f
                    // Choose sideways escape direction that keeps tornado well inside bounds
                    val candX = primaryVortex.x + perpX * sideSign * 5.2f + awayX * 3.4f
                    val candZ = primaryVortex.z + perpZ * sideSign * 5.2f + awayZ * 3.4f
                    val flippedX = primaryVortex.x - perpX * sideSign * 5.2f + awayX * 3.4f
                    val flippedZ = primaryVortex.z - perpZ * sideSign * 5.2f + awayZ * 3.4f
                    val pickFlipped = (candX !in -7.8f..7.8f || candZ !in -7.2f..7.2f) &&
                        (flippedX in -8.0f..8.0f && flippedZ in -7.5f..7.5f)
                    roamWayX = (if (pickFlipped) flippedX else candX).coerceIn(-7.6f, 7.6f)
                    roamWayZ = (if (pickFlipped) flippedZ else candZ).coerceIn(-7.0f, 7.0f)
                    roamLegTimer = 0f
                }
            }

            if (!evadingVehicle) {
                roamLegTimer += dt
                val dWay = hypot(roamWayX - primaryVortex.x, roamWayZ - primaryVortex.z)
                if (dWay < 0.90f || roamLegTimer >= 2.4f) {
                    roamLegTimer = 0f
                    roamLegIndex++
                    // Alternate strictly between Left/Right sweeps and Sideways shifts (no circling!)
                    if ((roamLegIndex and 1) == 0) {
                        roamDirSign = -roamDirSign
                        roamWayX = (roamDirSign * (4.6f + rng.nextFloat() * 3.0f)).coerceIn(-7.6f, 7.6f)
                        roamWayZ = (primaryVortex.z + (rng.nextFloat() - 0.5f) * 1.4f).coerceIn(-6.8f, 6.8f)
                    } else {
                        roamSideSign = -roamSideSign
                        roamWayX = (primaryVortex.x + (rng.nextFloat() - 0.5f) * 2.0f).coerceIn(-7.6f, 7.6f)
                        roamWayZ = (roamSideSign * (3.2f + rng.nextFloat() * 3.4f)).coerceIn(-6.8f, 6.8f)
                    }
                }
            }

            val steerRate = if (evadingVehicle) 11.5f else 4.8f
            val blend = min(1f, dt * steerRate)
            primaryVortex.targetX += (roamWayX - primaryVortex.targetX) * blend
            primaryVortex.targetZ += (roamWayZ - primaryVortex.targetZ) * blend
        }

        updateVortexMotion(primaryVortex, dt, stiffness = if (evadingVehicle) 12.0f else 7.8f)

        if (config.isTwinVortex) {
            sisterSideTimer += dt * 1.15f
            // Linear ping-pong triangle wave sideways offset (-1..+1) instead of circular orbit
            val cyc = sisterSideTimer % 2.0f
            val pingPong = if (cyc < 1.0f) cyc * 2f - 1f else 3f - cyc * 2f
            val sideDist = (2.4f + config.efLevel * 0.22f) * pingPong
            secondaryVortex.targetX = (primaryVortex.x + sideDist).coerceIn(-8.6f, 8.6f)
            secondaryVortex.targetZ = (primaryVortex.z + 1.1f * (if (pingPong >= 0f) 1f else -1f)).coerceIn(-8.6f, 8.6f)
            updateVortexMotion(secondaryVortex, dt, stiffness = 8.8f)
        }

        scarAccumulator += dt
        if (scarAccumulator >= 0.10f) {
            scarAccumulator = 0f
            val scarRadius = 0.36f + config.efLevel * 0.11f
            scars.add(
                GroundScar(
                    x = primaryVortex.x,
                    z = primaryVortex.z,
                    radius = scarRadius,
                    intensity = 0.35f + config.efLevel * 0.10f,
                    scorched = config.isFirenado
                )
            )
            if (scars.size > 90) scars.removeAt(0)
        }

        radarTrailAccumulator += dt
        if (radarTrailAccumulator >= 0.40f) {
            radarTrailAccumulator = 0f
            if (vortexTrailWorld.size >= 16) vortexTrailWorld.removeFirst()
            vortexTrailWorld.addLast(primaryVortex.x to primaryVortex.z)
        }

        if (isTestingIntercept) {
            windTunnelElapsed += dt
            windTunnelMph = if (windTunnelAutoRamp) {
                (75f + windTunnelElapsed * 69.35f).toInt().coerceIn(75, windTunnelTargetMph.coerceIn(75, WIND_TUNNEL_MAX_MPH))
            } else {
                val target = windTunnelTargetMph.coerceIn(75, WIND_TUNNEL_MAX_MPH)
                val diff = target - windTunnelMph
                val maxDelta = max(1, (540f * dt).toInt())
                when {
                    abs(diff) <= maxDelta -> target
                    diff > 0 -> windTunnelMph + maxDelta
                    else -> windTunnelMph - maxDelta
                }
            }
            if (windTunnelMph > peakInterceptWind) {
                peakInterceptWind = windTunnelMph
            }
            minInterceptPressure = (1008 - (windTunnelMph / 1080f) * 212f).toInt().coerceAtLeast(792)

            // Spawn high-velocity horizontal wind-tunnel airflow streaks from turbine (+Z) toward exhaust (-Z)
            val tunnelRatio = (windTunnelMph / 1080f).coerceIn(0.05f, 1f)
            val tunnelParticles = (2 + (tunnelRatio * 6f).toInt()).coerceAtMost(8)
            if (particles.size < 130) {
                val streakColor = when {
                    windTunnelMph >= 750 -> 0xFFF8FAFC
                    windTunnelMph >= 420 -> 0xFFFBBF24
                    else -> 0xFF38BDF8
                }
                for (si in 0 until tunnelParticles) {
                    particles.add(
                        DebrisParticle(
                            x = (rng.nextFloat() - 0.5f) * 3.8f,
                            y = 0.12f + rng.nextFloat() * 1.75f,
                            z = 4.9f + rng.nextFloat() * 0.5f,
                            vx = (rng.nextFloat() - 0.5f) * 1.4f,
                            vy = (rng.nextFloat() - 0.5f) * 0.7f,
                            vz = -(11f + tunnelRatio * 26f),
                            size = 0.08f + tunnelRatio * 0.08f,
                            rotation = 0f,
                            rotSpeed = 0f,
                            colorArgb = streakColor,
                            life = 0.35f + (1f - tunnelRatio) * 0.30f,
                            maxLife = 0.65f,
                            shape = ParticleShape.LEAF,
                            isEmber = windTunnelMph >= 650
                        )
                    )
                }
            }
        } else {
            val spawnTarget = (1 + config.efLevel.toInt() * 2).coerceAtMost(8)
            if (particles.size < 115) {
                for (si in 0 until spawnTarget) {
                    spawnVortexAmbientParticle(primaryVortex, strengthScale = 1f)
                    if (config.isTwinVortex && (si and 1) == 0 && particles.size < 125) {
                        spawnVortexAmbientParticle(secondaryVortex, strengthScale = 0.7f)
                    }
                }
            }
        }

        if (!isTestingIntercept && config.isSupercellWeather && config.efLevel >= 1.5f) {
            lightningTimer -= dt
            if (lightningTimer <= 0f) {
                lightningTimer = max(1.4f, 6.2f - config.efLevel * 0.85f) + rng.nextFloat() * 2.5f
                val lx = (primaryVortex.x + (rng.nextFloat() - 0.5f) * 9.5f).coerceIn(-8.5f, 8.5f)
                val lz = (primaryVortex.z + (rng.nextFloat() - 0.5f) * 7.5f).coerceIn(-8.5f, 8.5f)
                strikeLightning(lx, lz)
            }
        }

        // Update 3D Props
        val toExplode = explodeScratch
        toExplode.clear()
        for (pi in 0 until props.size) {
            val prop = props[pi]
            if (prop.state == PropState.DESTROYED) continue

            applyVortexToProp(prop, primaryVortex, powerScale = 1.0f, dt = dt)
            if (config.isTwinVortex) {
                applyVortexToProp(prop, secondaryVortex, powerScale = 0.72f, dt = dt)
            }

            if (prop.y > 0f || prop.vy > 0f) {
                prop.vy -= 11.5f * prop.type.mass * dt
                prop.y += prop.vy * dt
                if (prop.y <= 0f) {
                    val impactSpeed = -prop.vy
                    prop.y = 0f
                    prop.vy = 0f
                    if (impactSpeed > 4.6f) {
                        prop.health -= (impactSpeed / 18f) * 0.9f
                        prop.vx *= 0.45f
                        prop.vz *= 0.45f
                        if (prop.type.isExplosive || prop.health <= 0f) {
                            toExplode.add(prop)
                        } else {
                            prop.state = PropState.INTACT
                            prop.rotSpeed *= 0.2f
                            prop.pitch *= 0.2f
                            prop.roll *= 0.2f
                        }
                    } else {
                        prop.state = PropState.INTACT
                        prop.vx *= 0.6f
                        prop.vz *= 0.6f
                        prop.rotSpeed = 0f
                        prop.pitch = 0f
                        prop.roll = 0f
                    }
                }
            } else {
                prop.vx *= max(0f, 1f - 6.5f * dt)
                prop.vz *= max(0f, 1f - 6.5f * dt)
            }

            prop.x += prop.vx * dt
            prop.z += prop.vz * dt
            prop.yaw += prop.rotSpeed * dt
            if (prop.y > 0.1f) {
                prop.pitch += prop.rotSpeed * 0.55f * dt
                prop.roll += prop.rotSpeed * 0.4f * dt
            }

            if (prop.x < -9.1f) {
                prop.x = -9.1f
                prop.vx = abs(prop.vx) * 0.6f
            } else if (prop.x > 9.1f) {
                prop.x = 9.1f
                prop.vx = -abs(prop.vx) * 0.6f
            }
            if (prop.z < -9.1f) {
                prop.z = -9.1f
                prop.vz = abs(prop.vz) * 0.6f
            } else if (prop.z > 9.1f) {
                prop.z = 9.1f
                prop.vz = -abs(prop.vz) * 0.6f
            }

            if (prop.onFire) {
                prop.health -= 0.18f * dt
                if (rng.nextFloat() < 0.22f) {
                    spawnParticle(
                        x = prop.x,
                        y = prop.y + 0.35f,
                        z = prop.z,
                        colorArgb = if (rng.nextBoolean()) 0xFFFF6B2B else 0xFFFBBF24,
                        shape = ParticleShape.SPARK,
                        isEmber = true,
                        speedMult = 0.6f
                    )
                }
                if (prop.health <= 0f) {
                    toExplode.add(prop)
                }
            }
        }

        for (ei in 0 until toExplode.size) {
            val prop = toExplode[ei]
            if (prop.state != PropState.DESTROYED) {
                destroyProp(prop, explosiveBlast = prop.type.isExplosive)
            }
        }
        toExplode.clear()

        // Update Tornado Intercept Vehicles & Deployed Probes
        updateVehicles(dt)
        updateProbes(dt)

        // Update First-Person On-Foot Player Movement & Tornado Wind Buffeting
        val onFootNow = interactionMode == InteractionMode.ON_FOOT
        if (onFootNow) {
            val fwdX = sin(personYaw)
            val fwdZ = cos(personYaw)
            val rightX = -cos(personYaw)
            val rightZ = sin(personYaw)
            val walkSpeed = 2.45f
            personX = (personX + (fwdX * personMoveForward + rightX * personMoveStrafe) * walkSpeed * dt)
                .coerceIn(-8.8f, 8.8f)
            personZ = (personZ + (fwdZ * personMoveForward + rightZ * personMoveStrafe) * walkSpeed * dt)
                .coerceIn(-8.8f, 8.8f)

            val pDx = primaryVortex.x - personX
            val pDz = primaryVortex.z - personZ
            val pDist = hypot(pDx, pDz)
            val dangerRadius = (1.7f + config.efLevel * 0.38f) * (0.35f + 0.65f * funnelFormationScale)
            val windScale = (1f - (pDist / (dangerRadius * 2.2f)).coerceIn(0f, 1f))
            personWindMph = (18 + (68 + config.efLevel * 50f) * windScale * funnelFormationScale).toInt()
            if (pDist < dangerRadius && config.efLevel >= 1.0f && funnelFormationScale >= 0.35f) {
                personBuffeted = true
                val safeD = max(pDist, 0.1f)
                val pushBack = (1f - pDist / dangerRadius) * (1.8f + config.efLevel * 0.55f)
                personX = (personX - (pDx / safeD) * pushBack * dt).coerceIn(-8.8f, 8.8f)
                personZ = (personZ - (pDz / safeD) * pushBack * dt).coerceIn(-8.8f, 8.8f)
                if (config.efLevel >= 3.0f) {
                    personY = ((1f - pDist / dangerRadius) * 0.25f).coerceIn(0f, 0.28f)
                } else {
                    personY = 0f
                }
                addShake(0.14f)
            } else {
                personBuffeted = false
                personY = max(0f, personY - dt * 2.5f)
            }
        } else {
            personBuffeted = false
            personWindMph = 0
        }

        // Smooth visual steering wheel deflection for Driver View cab
        val targetSteerVisual = if (interactionMode == InteractionMode.DRIVE_VEHICLE && !isTestingIntercept) {
            manualSteerInput
        } else {
            0f
        }
        smoothedSteerVisual += (targetSteerVisual - smoothedSteerVisual) * min(1f, dt * 8.5f)

        // Continuous scientific vortex or wind-tunnel rumble screen shake
        if (config.isScreenShakeEnabled && (isTestingIntercept || config.efLevel >= 0.6f)) {
            val rumbleFloor = if (isTestingIntercept) {
                ((windTunnelMph / 1080f) * 0.42f).coerceIn(0.02f, 0.45f)
            } else {
                val lead = vehicles.lastOrNull()
                val distRef = when {
                    onFootNow -> hypot(primaryVortex.x - personX, primaryVortex.z - personZ)
                    lead != null && (config.isInteriorCam || config.isChaseCam || interactionMode == InteractionMode.DRIVE_VEHICLE) ->
                        hypot(primaryVortex.x - lead.x, primaryVortex.z - lead.z)
                    else -> hypot(primaryVortex.x - camera.targetX, primaryVortex.z - camera.targetZ) * 0.72f
                }
                val prox = (1f - distRef / 7.5f).coerceIn(0f, 1f)
                ((0.03f + config.efLevel * 0.048f) * (0.20f + 0.80f * prox) * funnelFormationScale)
                    .coerceIn(0f, 0.52f)
            }
            if (screenShakeAmount < rumbleFloor) {
                screenShakeAmount = rumbleFloor
            }
        }

        // Camera tracking: First-Person On-Foot OR Driver View (inside cab) OR Wind Tunnel Test OR 3D Chase Cam OR Orbit Target
        val interiorNow = config.isInteriorCam && vehicles.isNotEmpty() && !onFootNow
        if ((interiorNow && !wasInteriorCam) || (onFootNow && !wasOnFootCam)) {
            if (!wasInteriorCam && !wasOnFootCam) {
                savedExtPitch = camera.pitch.coerceIn(0.16f, 0.88f)
                savedExtDistance = camera.distance.coerceIn(7.5f, 18.0f)
            }
        } else if (!interiorNow && !onFootNow && (wasInteriorCam || wasOnFootCam)) {
            camera.pitch = savedExtPitch.coerceIn(0.16f, 0.88f)
            camera.distance = savedExtDistance.coerceIn(7.5f, 18.0f)
            vehicles.lastOrNull()?.let { lead ->
                camera.targetX = lead.x
                camera.targetY = 1.15f
                camera.targetZ = lead.z
            }
        }
        wasInteriorCam = interiorNow
        wasOnFootCam = onFootNow

        if (onFootNow) {
            val eyeH = (0.58f + personY).coerceAtLeast(0.55f)
            val lookDist = 6.5f
            val cosP = cos(personPitch)
            val sinP = sin(personPitch)
            camera.targetX = personX + sin(personYaw) * cosP * lookDist
            camera.targetZ = personZ + cos(personYaw) * cosP * lookDist
            camera.targetY = eyeH - sinP * lookDist
            camera.yaw = personYaw + PI.toFloat()
            camera.pitch = personPitch
            camera.distance = lookDist
        } else if (interiorNow) {
            val lead = vehicles.last()
            val eyeH = (0.50f + lead.y + lead.spec.effectiveClearance * 0.72f + lead.spec.driverEyeOffset)
                .coerceAtLeast(0.45f)
            val lookDist = 6.5f
            camera.targetX = lead.x + sin(lead.heading) * lookDist
            camera.targetZ = lead.z + cos(lead.heading) * lookDist
            camera.targetY = eyeH + 0.34f + lead.pitch * 1.1f
            camera.yaw = lead.heading + PI.toFloat()
            camera.pitch = -0.046f
            camera.distance = lookDist
        } else if (isTestingIntercept && vehicles.isNotEmpty()) {
            val lead = vehicles.last()
            camera.targetX += (lead.x * 0.45f - camera.targetX) * min(1f, dt * 5f)
            camera.targetZ += (lead.z * 0.45f - camera.targetZ) * min(1f, dt * 5f)
            camera.targetY += ((0.72f + lead.y * 0.35f) - camera.targetY) * min(1f, dt * 5f)
        } else if (config.isChaseCam && vehicles.isNotEmpty()) {
            val lead = vehicles.last()
            if (interactionMode == InteractionMode.DRIVE_VEHICLE) {
                camera.targetX += (lead.x - camera.targetX) * min(1f, dt * 6f)
                camera.targetZ += (lead.z - camera.targetZ) * min(1f, dt * 6f)
                camera.targetY += ((1.25f + lead.y * 0.5f) - camera.targetY) * min(1f, dt * 6f)
                // Smoothly swing camera behind vehicle heading
                val desiredYaw = lead.heading + PI.toFloat()
                var yawDiff = (desiredYaw - camera.yaw) % (2f * PI.toFloat())
                if (yawDiff > PI.toFloat()) yawDiff -= 2f * PI.toFloat()
                if (yawDiff < -PI.toFloat()) yawDiff += 2f * PI.toFloat()
                camera.yaw += yawDiff * min(1f, dt * 2.8f)
            } else {
                val camTargetX = (lead.x + primaryVortex.x) * 0.5f
                val camTargetZ = (lead.z + primaryVortex.z) * 0.5f
                camera.targetX += (camTargetX - camera.targetX) * min(1f, dt * 4f)
                camera.targetZ += (camTargetZ - camera.targetZ) * min(1f, dt * 4f)
                camera.targetY += ((1.5f + lead.y * 0.5f) - camera.targetY) * min(1f, dt * 4f)
            }
        } else {
            camera.targetX += (0f - camera.targetX) * min(1f, dt * 3f)
            camera.targetY += (1.6f - camera.targetY) * min(1f, dt * 3f)
            camera.targetZ += (0f - camera.targetZ) * min(1f, dt * 3f)
        }

        // Update 3D particles
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.life -= dt
            if (p.life <= 0f) {
                pIter.remove()
                continue
            }
            if (!isTestingIntercept) {
                applyVortexToParticle(p, primaryVortex, powerScale = 1f, dt = dt)
                if (config.isTwinVortex) {
                    applyVortexToParticle(p, secondaryVortex, powerScale = 0.65f, dt = dt)
                }
                p.vy -= 6.5f * dt
            }
            p.x += p.vx * dt
            p.y = max(0f, p.y + p.vy * dt)
            p.z += p.vz * dt
            p.rotation += p.rotSpeed * dt
        }

        val sIter = shockwaves.iterator()
        while (sIter.hasNext()) {
            val sw = sIter.next()
            sw.radius += (sw.maxRadius - sw.radius) * min(1f, dt * 8.5f) + dt * 3.5f
            sw.alpha -= dt * 2.1f
            if (sw.alpha <= 0f || sw.radius >= sw.maxRadius) sIter.remove()
        }

        val bIter = bolts.iterator()
        while (bIter.hasNext()) {
            val b = bIter.next()
            b.life -= dt
            if (b.life <= 0f) bIter.remove()
        }
    }

    private fun updateVehicles(dt: Float) {
        val stormRating = config.efLevel
        for (index in 0 until vehicles.size) {
            val vehicle = vehicles[index]
            vehicle.radarSpin += (4.5f + if (vehicle.spec.pod == InstrumentPod.DOPPLER_DISH) 5f else 1.5f) * dt
            val isLead = index == vehicles.lastIndex
            val dx = primaryVortex.x - vehicle.x
            val dz = primaryVortex.z - vehicle.z
            val dist = hypot(dx, dz)

            // 1. Dedicated 1,080 MPH Wind Tunnel Physics (ONLY during Test Intercept!)
            if (isTestingIntercept && isLead) {
                val safeWindLimit = vehicle.spec.maxSafeWindMph
                val loadRatio = (windTunnelMph.toFloat() / safeWindLimit.toFloat()).coerceIn(0f, 1.8f)
                val breached = windTunnelMph > safeWindLimit || interceptStatus == InterceptStatus.LOFTED_BREACH

                if (!breached) {
                    vehicle.heading = 0f
                    vehicle.x += (0f - vehicle.x) * min(1f, dt * 8f)
                    vehicle.z += (0f - vehicle.z) * min(1f, dt * 8f)
                    vehicle.vx = 0f
                    vehicle.vz = 0f
                    if (vehicle.spec.hasHydraulicSpikes && windTunnelMph >= 95 && vehicle.y <= 0.12f) {
                        vehicle.anchorsDeployed = true
                    }
                    val isF7Wind = windTunnelMph >= 446 || stormRating >= 7.0f
                    val f7Mult = if (isF7Wind) 1.45f else 1.0f
                    // Realistic aerodynamic buffeting climbing as tunnel speed nears the vehicle's MPH limit
                    val buffetScale = (0.015f + loadRatio * loadRatio * 0.065f) / (1f + vehicle.spec.downforceScore * 0.25f)
                    vehicle.roll = sin(elapsedTime * 36f) * buffetScale
                    vehicle.pitch = -0.025f * loadRatio + cos(elapsedTime * 29f) * buffetScale * 0.65f
                    // Slow HP wear while NOT over the vehicle's wind limit yet; slightly faster at F7+ winds
                    applyVehicleDamage(vehicle, (0.55f * loadRatio * loadRatio * f7Mult / vehicle.spec.armorStrength) * dt)

                    interceptCoreTime += dt
                    if (interceptCoreTime >= 2.2f) {
                        interceptStatus = InterceptStatus.SUCCESSFUL_PROBE
                        if (!windTunnelRewardGranted && !isLeadVehicleLifted()) {
                            windTunnelRewardGranted = true
                            impactCounter++
                            awardDollars(
                                INTERCEPT_PAYOUT_DOLLARS,
                                isInterceptReward = true,
                                sourceLabel = "WIND TUNNEL INTERCEPT"
                            )
                        }
                    } else {
                        interceptStatus = if (vehicle.anchorsDeployed || windTunnelMph >= 120) {
                            InterceptStatus.ANCHORED_IN_CORE
                        } else {
                            InterceptStatus.APPROACHING
                        }
                    }
                } else {
                    // Vehicle's structural & aerodynamic MPH limit reached — anchors rip & rig blows backward!
                    if (interceptStatus != InterceptStatus.LOFTED_BREACH) {
                        interceptStatus = InterceptStatus.LOFTED_BREACH
                        windTunnelBreachMph = windTunnelMph
                        addShake(0.65f)
                        impactCounter++
                    }
                    vehicle.anchorsDeployed = false
                    val excess = ((windTunnelMph - safeWindLimit).coerceAtLeast(20) / 140f).coerceIn(0.4f, 3.2f)
                    vehicle.vz -= (7.5f + excess * 6.5f) * (0.65f + vehicle.spec.dragCoefficient * 0.7f) * dt
                    vehicle.vx += sin(elapsedTime * 9f) * 2.4f * dt
                    if (vehicle.y < 2.2f) {
                        vehicle.vy += (15.8f + excess * 5.2f) * (0.6f + vehicle.spec.liftRiskRatio * 0.8f) * dt
                    } else {
                        vehicle.vy *= max(0f, 1f - 3.0f * dt)
                    }
                    vehicle.heading += 1.6f * dt
                    vehicle.roll += 4.6f * dt
                    vehicle.pitch -= 3.2f * dt
                    val breachF7Mult = if (windTunnelMph >= 446 || stormRating >= 7.0f) 1.30f else 1.0f
                    applyVehicleDamage(vehicle, ((16f + excess * 12f) * breachF7Mult / vehicle.spec.armorStrength) * dt)
                }

                // Animate hydraulic spikes driving into or retracting from tunnel floor pad
                if (vehicle.anchorsDeployed && vehicle.spec.hasHydraulicSpikes && vehicle.y <= 0.15f) {
                    vehicle.spikeExtension = min(1f, vehicle.spikeExtension + dt * 6.0f)
                } else {
                    vehicle.spikeExtension = max(0f, vehicle.spikeExtension - dt * 6.0f)
                }

                // Vertical gravity integration + keep blown vehicle inside the tunnel bounds
                if (vehicle.y > 0f || vehicle.vy > 0f) {
                    vehicle.vy -= 14.5f * dt
                    vehicle.y += vehicle.vy * dt
                    if (vehicle.y <= 0f) {
                        if (vehicle.vy < -3.2f) {
                            applyVehicleDamage(vehicle, ((-vehicle.vy - 3.0f) * 6.0f) / vehicle.spec.armorStrength)
                        }
                        vehicle.y = 0f
                        vehicle.vy = 0f
                        vehicle.roll *= 0.25f
                        vehicle.pitch *= 0.25f
                    }
                }
                vehicle.x = (vehicle.x + vehicle.vx * dt).coerceIn(-1.95f, 1.95f)
                vehicle.z = (vehicle.z + vehicle.vz * dt).coerceIn(-4.85f, 3.85f)
                continue
            }

            // 2. Normal Open-World Driving & Outdoor Tornado Physics (NOT Wind Tunnel)
            val activeFunnel = stormRating >= 0.4f && funnelFormationScale >= 0.15f
            val suctionRadius = 2.8f + stormRating * 0.80f + primaryVortex.pulseBoost * 1.5f
            val coreRadius = (1.65f + stormRating * 0.36f + primaryVortex.pulseBoost * 1.1f).coerceAtMost(suctionRadius * 0.85f)
            val tooCloseRadius = (1.10f + stormRating * 0.25f + primaryVortex.pulseBoost * 0.65f).coerceAtMost(coreRadius * 0.84f)
            val inSuctionZone = activeFunnel && dist < suctionRadius
            val suctionFalloff = if (inSuctionZone) (1f - dist / suctionRadius).coerceIn(0f, 1f) else 0f

            val isWrecked = vehicle.hp <= 0f
            if (isLead && interactionMode == InteractionMode.DRIVE_VEHICLE && vehicle.y <= 0.12f && !isWrecked) {
                // Player-driven 3D vehicle controls
                if (manualAnchorDrop && vehicle.spec.hasHydraulicSpikes) {
                    vehicle.anchorsDeployed = true
                    vehicle.vx *= max(0f, 1f - 9f * dt)
                    vehicle.vz *= max(0f, 1f - 9f * dt)
                } else {
                    vehicle.anchorsDeployed = false
                    val steerDir = if (manualThrottleInput < -0.1f) -1f else 1f
                    vehicle.heading += manualSteerInput * 2.55f * steerDir * dt
                    val inflowGrip = if (inSuctionZone) (1f - suctionFalloff * 0.65f).coerceIn(0.28f, 1f) else 1f
                    if (abs(manualThrottleInput) > 0.02f) {
                        val targetSpeed = manualThrottleInput * vehicle.spec.effectiveSpeed * 1.15f
                        val targetVx = sin(vehicle.heading) * targetSpeed
                        val targetVz = cos(vehicle.heading) * targetSpeed
                        vehicle.vx += (targetVx - vehicle.vx) * min(1f, dt * 6.5f * inflowGrip)
                        vehicle.vz += (targetVz - vehicle.vz) * min(1f, dt * 6.5f * inflowGrip)
                    } else {
                        val coastDrag = if (inSuctionZone) dt * 1.4f else dt * 5.8f
                        vehicle.vx *= max(0f, 1f - coastDrag)
                        vehicle.vz *= max(0f, 1f - coastDrag)
                    }

                    val spd = hypot(vehicle.vx, vehicle.vz)
                    if (spd > 1.2f && rng.nextFloat() < 0.35f) {
                        spawnParticle(
                            x = vehicle.x - sin(vehicle.heading) * 0.5f,
                            y = 0.08f,
                            z = vehicle.z - cos(vehicle.heading) * 0.5f,
                            colorArgb = 0xFF94A3B8,
                            shape = ParticleShape.SMOKE,
                            isEmber = false,
                            speedMult = 0.35f
                        )
                    }
                    // Ramming collision with 3D props (damages BOTH prop and vehicle HP, interceptor or not)
                    if (spd > 1.5f) {
                        for (prop in props) {
                            if (prop.state == PropState.DESTROYED || prop.y > 1.0f) continue
                            val pdx = prop.x - vehicle.x
                            val pdz = prop.z - vehicle.z
                            val pDist = hypot(pdx, pdz)
                            if (pDist < 0.95f) {
                                val safeD = max(pDist, 0.05f)
                                val knock = (spd * 1.3f) / prop.type.mass
                                prop.vx += (pdx / safeD) * knock
                                prop.vz += (pdz / safeD) * knock
                                prop.vy += 2.2f / prop.type.mass
                                prop.health -= 0.45f
                                val crashHpDmg = ((4.5f + spd * 2.4f) * prop.type.mass) / vehicle.spec.armorStrength
                                applyVehicleDamage(vehicle, crashHpDmg)
                                if (prop.type.isExplosive || prop.health <= 0f) {
                                    destroyProp(prop, explosiveBlast = prop.type.isExplosive)
                                }
                            }
                        }
                    }
                }
            } else if (isWrecked && rng.nextFloat() < 0.32f && particles.size < 130) {
                spawnParticle(
                    x = vehicle.x + sin(vehicle.heading) * 0.35f,
                    y = vehicle.y + 0.32f,
                    z = vehicle.z + cos(vehicle.heading) * 0.35f,
                    colorArgb = 0xFF334155,
                    shape = ParticleShape.SMOKE,
                    isEmber = false,
                    speedMult = 0.3f
                )
            }

            // Animate hydraulic spikes driving into or retracting from the soil
            val prevSpike = vehicle.spikeExtension
            if (vehicle.anchorsDeployed && vehicle.spec.hasHydraulicSpikes && vehicle.y <= 0.15f) {
                vehicle.spikeExtension = min(1f, vehicle.spikeExtension + dt * 5.5f)
                if (prevSpike < 0.25f && vehicle.spikeExtension >= 0.25f) {
                    repeat(6) {
                        spawnParticle(
                            x = vehicle.x,
                            y = 0.08f,
                            z = vehicle.z,
                            colorArgb = 0xFFA37E24,
                            shape = ParticleShape.SHARD,
                            isEmber = false,
                            speedMult = 0.45f
                        )
                    }
                }
            } else {
                vehicle.spikeExtension = max(0f, vehicle.spikeExtension - dt * 5.5f)
            }

            // Tornado aerodynamic forces on the vehicle:
            // - Close to tornado (tooCloseRadius <= dist < suctionRadius): pull straight toward vortex
            // - Too close to tornado (dist < tooCloseRadius): lift airborne unless validly anchored
            if (inSuctionZone) {
                val safeD = max(dist, 0.08f)
                val nx = dx / safeD
                val nz = dz / safeD
                val tx = -nz
                val tz = nx
                val gearProbeBoost = 1f + vehicle.spec.auxGear.sumOf { it.probeBoost.toDouble() }.toFloat() * 0.25f
                val localWind = ((70 + config.efLevel * 54f) * (0.65f + 0.35f * suctionFalloff) * vehicle.spec.pod.probeBoost * gearProbeBoost).toInt()

                val isUninterceptableRoam = config.isAutoRoam
                val inCore = dist < coreRadius
                val tooClose = dist < tooCloseRadius
                val effectiveSafeRating = if ((inCore || tooClose) && !vehicle.anchorsDeployed) {
                    vehicle.spec.unanchoredCoreRating
                } else {
                    vehicle.spec.maxSafeRating
                }
                val windExceedsLimit = localWind > vehicle.spec.maxSafeWindMph && (inCore || tooClose)
                val ratingExceeded = stormRating > (effectiveSafeRating + 0.12f) || windExceedsLimit
                val roamCoreHit = isUninterceptableRoam && dist < coreRadius * 1.18f
                val anchoredHold = vehicle.anchorsDeployed &&
                    !ratingExceeded &&
                    !roamCoreHit &&
                    vehicle.y <= 0.15f

                val f7WearMult = if (stormRating >= 7.0f) 1.45f else 1.0f
                val f7BreachMult = if (stormRating >= 7.0f) 1.30f else 1.0f

                if (anchoredHold) {
                    // Hydraulic spikes, multi-layer materials & downforce keep frame planted
                    val stabilityRelief = (1f / (1f + vehicle.spec.downforceScore * 0.5f)).coerceIn(0.20f, 1f)
                    val buffet = (0.04f + 0.035f * config.efLevel) * stabilityRelief * suctionFalloff
                    vehicle.roll = sin(elapsedTime * 28f) * buffet
                    vehicle.pitch = cos(elapsedTime * 23f) * buffet * 0.7f
                    // Not over limit yet -> slow HP wear, slightly faster when storm is F7+
                    val baseWear = if (vehicle.spec.weldedParts.contains(WeldSlot.FRAME_GUSSETS)) 0.55f else 0.95f
                    val wearRate = (baseWear * (0.4f + stormRating * 0.14f) * f7WearMult) / vehicle.spec.armorStrength
                    applyVehicleDamage(vehicle, wearRate * dt)

                    if (!isUninterceptableRoam && isLead && stormRating >= 0.8f && funnelFormationScale >= 0.35f) {
                        val interceptHoldRadius = max(coreRadius * 1.15f, 2.35f)
                        if (dist < interceptHoldRadius) {
                            coreInterceptRewardTimer += dt * 1.35f
                            if (coreInterceptRewardTimer >= 1.6f) {
                                coreInterceptRewardTimer = 0f
                                awardDollars(INTERCEPT_PAYOUT_DOLLARS, isInterceptReward = true)
                            }
                        } else {
                            coreInterceptRewardTimer = max(0f, coreInterceptRewardTimer - dt * 0.5f)
                        }
                    }
                } else if (tooClose || vehicle.y > 0.18f) {
                    // TOO CLOSE TO TORNADO: rip any anchors and lift vehicle strongly into the air!
                    vehicle.anchorsDeployed = false
                    if (isLead && (vehicle.y > 0.35f || roamCoreHit || ratingExceeded || tooClose)) {
                        manualAnchorDrop = false
                    }
                    if (isLead) {
                        interceptCoreTime = 0f
                        coreInterceptRewardTimer = 0f
                    }
                    val coreFalloff = (1f - dist / max(tooCloseRadius, coreRadius)).coerceIn(0.28f, 1f)
                    val liftPush = (0.95f + vehicle.spec.liftRiskRatio * 0.85f) * 1.35f
                    val inwardCorePull = if (dist > 0.28f) (10.5f + stormRating * 3.2f) * coreFalloff else 0f
                    val airborneSwirl = if (vehicle.y > 0.38f) (5.2f + stormRating * 1.35f) * coreFalloff else 0f
                    vehicle.vx += (nx * inwardCorePull + tx * airborneSwirl) * dt
                    vehicle.vz += (nz * inwardCorePull + tz * airborneSwirl) * dt
                    if (vehicle.y < 5.4f) {
                        val updraftAccel = (22.5f + stormRating * 3.8f) * liftPush * (0.55f + 0.45f * coreFalloff)
                        vehicle.vy += updraftAccel * dt
                    } else {
                        vehicle.vy *= max(0f, 1f - 3.5f * dt)
                    }
                    vehicle.heading += (1.5f + if (vehicle.y > 0.38f) 1.1f else 0f) * dt
                    vehicle.roll += 4.2f * dt
                    vehicle.pitch += 3.1f * dt
                    applyVehicleDamage(vehicle, ((16.0f + stormRating * 3.5f) * f7BreachMult / vehicle.spec.armorStrength) * dt)
                } else {
                    // CLOSE TO TORNADO: break failed anchors if exceeded, and pull straight toward the tornado!
                    if (vehicle.anchorsDeployed && (ratingExceeded || roamCoreHit)) {
                        vehicle.anchorsDeployed = false
                        if (isLead) {
                            manualAnchorDrop = false
                            interceptCoreTime = 0f
                            coreInterceptRewardTimer = 0f
                        }
                    }
                    val dragScale = 0.72f + vehicle.spec.dragCoefficient * 0.55f
                    val straightPullAccel = (11.5f + stormRating * 4.4f) * (0.38f + 0.62f * suctionFalloff) * dragScale
                    vehicle.vx += nx * straightPullAccel * dt
                    vehicle.vz += nz * straightPullAccel * dt

                    // Cancel sideways drift so the vehicle tracks straight toward the tornado core
                    val radialVel = vehicle.vx * nx + vehicle.vz * nz
                    val crossVx = vehicle.vx - nx * radialVel
                    val crossVz = vehicle.vz - nz * radialVel
                    val alignDamp = min(1f, dt * (2.6f + suctionFalloff * 4.8f))
                    vehicle.vx -= crossVx * alignDamp
                    vehicle.vz -= crossVz * alignDamp

                    val buffet = (0.04f + 0.04f * stormRating) * suctionFalloff
                    vehicle.roll = sin(elapsedTime * 30f) * buffet
                    vehicle.pitch = cos(elapsedTime * 24f) * buffet * 0.7f
                    // Slow wear when within vehicle's wind/rating limit; faster once over limit or at F7+
                    val overLimit = localWind > vehicle.spec.maxSafeWindMph || stormRating > (vehicle.spec.maxSafeRating + 0.12f)
                    val inflowDmgRate = if (overLimit) {
                        (4.5f + stormRating * 2.4f) * suctionFalloff * f7BreachMult
                    } else {
                        (0.65f + stormRating * 0.22f) * suctionFalloff * f7WearMult
                    }
                    applyVehicleDamage(vehicle, (inflowDmgRate / vehicle.spec.armorStrength) * dt)
                    if (rng.nextFloat() < 0.35f && particles.size < 130 && hypot(vehicle.vx, vehicle.vz) > 1.0f) {
                        spawnParticle(
                            x = vehicle.x,
                            y = 0.08f,
                            z = vehicle.z,
                            colorArgb = 0xFF78716C,
                            shape = ParticleShape.SHARD,
                            isEmber = false,
                            speedMult = 0.35f
                        )
                    }
                }
            } else {
                if (isLead) {
                    coreInterceptRewardTimer = max(0f, coreInterceptRewardTimer - dt * 0.5f)
                }
                vehicle.roll *= max(0f, 1f - 6f * dt)
                vehicle.pitch *= max(0f, 1f - 6f * dt)
            }

            // Vehicle gravity & motion integration (hard vertical landings deal real HP impact damage)
            if (vehicle.y > 0f || vehicle.vy > 0f) {
                vehicle.vy -= 14.5f * dt
                vehicle.y += vehicle.vy * dt
                if (vehicle.y <= 0f) {
                    if (vehicle.vy < -3.0f) {
                        val slamDmg = ((-vehicle.vy - 2.8f) * 8.0f) / vehicle.spec.armorStrength
                        applyVehicleDamage(vehicle, slamDmg)
                        addShake(0.35f)
                    }
                    vehicle.y = 0f
                    vehicle.vy = 0f
                    vehicle.roll *= 0.2f
                    vehicle.pitch *= 0.2f
                }
            } else {
                val groundDamp = if (inSuctionZone && !vehicle.anchorsDeployed) 1.2f else 5.0f
                vehicle.vx *= max(0f, 1f - groundDamp * dt)
                vehicle.vz *= max(0f, 1f - groundDamp * dt)
            }

            vehicle.x = (vehicle.x + vehicle.vx * dt).coerceIn(-9.1f, 9.1f)
            vehicle.z = (vehicle.z + vehicle.vz * dt).coerceIn(-9.1f, 9.1f)

            // Dynamic Rain & Mud Stain Accumulation on Vehicle Body and Windshield
            val liveSpeed = hypot(vehicle.vx, vehicle.vz)
            val onMudSurface = vehicle.y <= 0.14f && isOnMudZone(vehicle.x, vehicle.z)
            if (config.isSupercellWeather) {
                val stormInflowFactor = if (dist < suctionRadius * 1.45f) {
                    1f + (1f - dist / (suctionRadius * 1.45f)).coerceIn(0f, 1f) * 1.3f
                } else 1f
                val rainRate = (0.11f + liveSpeed * 0.045f + config.efLevel * 0.018f) * stormInflowFactor
                vehicle.rainStainLevel = (vehicle.rainStainLevel + rainRate * dt).coerceIn(0f, 1f)
            } else {
                // Rain droplets evaporate only very gradually once clear skies return
                vehicle.rainStainLevel = max(0f, vehicle.rainStainLevel - 0.014f * dt)
            }

            if (onMudSurface && liveSpeed > 0.35f) {
                val wetMultiplier = if (config.isSupercellWeather) 1.45f else 1.0f
                val mudRate = (0.12f + liveSpeed * 0.085f) * wetMultiplier
                vehicle.mudStainLevel = (vehicle.mudStainLevel + mudRate * dt).coerceIn(0f, 1f)
                if (rng.nextFloat() < 0.28f && particles.size < 140) {
                    spawnParticle(
                        x = vehicle.x - sin(vehicle.heading) * 0.45f,
                        y = 0.09f,
                        z = vehicle.z - cos(vehicle.heading) * 0.45f,
                        colorArgb = 0xFF5C3A1E,
                        shape = ParticleShape.SHARD,
                        isEmber = false,
                        speedMult = 0.42f
                    )
                }
            } else if (dist < suctionRadius && vehicle.y <= 0.28f && config.efLevel >= 1.0f) {
                val falloff = (1f - dist / suctionRadius).coerceIn(0f, 1f)
                val tornadoDirtRate = (0.08f + config.efLevel * 0.025f) * falloff
                vehicle.mudStainLevel = (vehicle.mudStainLevel + tornadoDirtRate * dt).coerceIn(0f, 1f)
            }
        }
    }

    private fun updateProbes(dt: Float) {
        val activeFunnel = config.efLevel >= 0.4f && funnelFormationScale >= 0.15f
        val suctionRadius = 2.8f + config.efLevel * 0.80f + primaryVortex.pulseBoost * 1.5f
        val coreRadius = (1.85f + config.efLevel * 0.55f).coerceAtMost(suctionRadius * 0.85f)
        val gearBoost = 1f + currentVehicleSpec.auxGear.sumOf { it.probeBoost.toDouble() }.toFloat() * 0.25f

        val iter = probes.iterator()
        while (iter.hasNext()) {
            val probe = iter.next()
            probe.age += dt
            val dx = primaryVortex.x - probe.x
            val dz = primaryVortex.z - probe.z
            val dist = hypot(dx, dz)
            probe.inCore = activeFunnel && dist < coreRadius
            val inDataZone = activeFunnel && dist < suctionRadius

            if (inDataZone) {
                val falloff = (1f - dist / suctionRadius).coerceIn(0f, 1f)
                val wind = ((74 + config.efLevel * 54f) * (0.58f + 0.42f * falloff) * probe.type.dataMultiplier * gearBoost).toInt()
                val press = (1006 - (config.efLevel * 21f + 12f) * (0.45f + 0.55f * falloff)).toInt().coerceAtLeast(812)
                if (wind > probe.peakWindMph) probe.peakWindMph = wind
                if (press < probe.minPressureMb) probe.minPressureMb = press

                val rateMult = (if (probe.inCore) 2.1f else 1.2f) * probe.type.dataMultiplier * gearBoost
                probe.dataAccumulator += dt * rateMult
                val threshold = if (probe.dataPackets == 0) 0.25f else 1.0f
                if (probe.dataAccumulator >= threshold) {
                    probe.dataAccumulator -= threshold
                    probe.dataPackets++
                    totalProbeDataPackets++
                }
            }
            when (probe.type) {
                ProbeType.ROCKET_PROBE -> {
                    val safeD = max(dist, 0.1f)
                    val tx = -dz / safeD
                    val tz = dx / safeD
                    probe.vx += ((dx / safeD) * 5.2f + tx * 9.5f - probe.vx) * min(1f, dt * 2.5f)
                    probe.vz += ((dz / safeD) * 5.2f + tz * 9.5f - probe.vz) * min(1f, dt * 2.5f)
                    probe.vy = (probe.vy - 1.5f * dt).coerceIn(-2f, 6.5f)
                    probe.x = (probe.x + probe.vx * dt).coerceIn(-9.0f, 9.0f)
                    probe.y = (probe.y + probe.vy * dt).coerceIn(0.1f, 6.4f)
                    probe.z = (probe.z + probe.vz * dt).coerceIn(-9.0f, 9.0f)
                    if (rng.nextFloat() < 0.35f) {
                        spawnParticle(probe.x, probe.y, probe.z, 0xFFFCA5A5, ParticleShape.SMOKE, isEmber = false, speedMult = 0.25f)
                    }
                    if (probe.age > 9.5f) iter.remove()
                }
                ProbeType.DOROTHY_POD -> {
                    if (probe.inCore && rng.nextFloat() < 0.45f && particles.size < 300) {
                        spawnParticle(probe.x, probe.y + 0.25f, probe.z, 0xFF38BDF8, ParticleShape.SPARK, isEmber = true, speedMult = 0.8f)
                    }
                    if (probe.age > 24f) iter.remove()
                }
                ProbeType.CHAFF_TRACER -> {
                    if (probe.inCore && rng.nextFloat() < 0.55f && particles.size < 300) {
                        spawnParticle(probe.x, probe.y + 0.30f, probe.z, 0xFFD946EF, ParticleShape.LEAF, isEmber = true, speedMult = 1.0f)
                    }
                    if (probe.age > 20f) iter.remove()
                }
                ProbeType.TURTLE_DISK, ProbeType.SONIC_SPIKE -> {
                    if (probe.age > 30f) iter.remove()
                }
            }
        }
    }

    private fun updateVortexMotion(vortex: VortexCore, dt: Float, stiffness: Float) {
        val dx = vortex.targetX - vortex.x
        val dz = vortex.targetZ - vortex.z
        vortex.vx = (vortex.vx + dx * stiffness * dt) * max(0f, 1f - 5.2f * dt)
        vortex.vz = (vortex.vz + dz * stiffness * dt) * max(0f, 1f - 5.2f * dt)
        vortex.x = (vortex.x + vortex.vx * dt).coerceIn(-9.0f, 9.0f)
        vortex.z = (vortex.z + vortex.vz * dt).coerceIn(-9.0f, 9.0f)

        val targetTiltX = (-vortex.vx * 0.35f).coerceIn(-2.2f, 2.2f)
        val targetTiltZ = (-vortex.vz * 0.35f).coerceIn(-2.2f, 2.2f)
        vortex.tiltX += (targetTiltX - vortex.tiltX) * min(1f, dt * 8f)
        vortex.tiltZ += (targetTiltZ - vortex.tiltZ) * min(1f, dt * 8f)
        vortex.swirlAngle += (5.0f + config.efLevel * 2.2f) * dt
        vortex.pulseBoost = max(0f, vortex.pulseBoost - dt * 1.8f)
    }

    private fun applyVortexToProp(prop: WorldProp, vortex: VortexCore, powerScale: Float, dt: Float) {
        val dx = vortex.x - prop.x
        val dz = vortex.z - prop.z
        val dist = hypot(dx, dz)
        val ef = config.efLevel * powerScale
        val suctionRadius = 1.65f + ef * 0.62f + vortex.pulseBoost * 1.7f
        if (dist > suctionRadius) return

        val falloff = 1f - (dist / suctionRadius)
        val safeDist = max(dist, 0.08f)
        val nx = dx / safeDist
        val nz = dz / safeDist
        val tx = -nz
        val tz = nx

        val canLift = config.efLevel >= prop.type.minEfToLift || prop.health < 0.45f || vortex.pulseBoost > 0.2f

        if (config.isFirenado && dist < suctionRadius * 0.65f) {
            prop.onFire = true
        }

        if (dist < suctionRadius * 0.78f) {
            val damageRate = (0.24f + ef * 0.16f) * falloff / prop.type.mass
            prop.health -= damageRate * dt
            if (rng.nextFloat() < 0.25f * falloff) {
                spawnPropDebris(prop, count = 1)
            }
        }

        if (canLift) {
            prop.state = PropState.SWIRLING
            val desiredOrbit = suctionRadius * 0.30f
            val invMass = 1f / prop.type.mass
            val tangentialSpeed = (5.8f + ef * 2.1f) * kotlin.math.sqrt(invMass)
            val radialSpeed = (dist - desiredOrbit) * (2.8f + ef * 0.65f)
            val targetVx = nx * radialSpeed + tx * tangentialSpeed
            val targetVz = nz * radialSpeed + tz * tangentialSpeed
            val blend = min(1f, (4.8f + ef * 1.2f) * (0.35f + 0.65f * falloff) * invMass * dt)

            prop.vx += (targetVx - prop.vx) * blend
            prop.vz += (targetVz - prop.vz) * blend

            val targetY = (3.4f + ef * 1.1f) * (0.65f + 0.35f * sin(prop.orbitPhase + elapsedTime * 2f))
            if (prop.y < targetY) {
                prop.vy += (16.5f + ef * 6.8f) * invMass * dt
            }
            prop.rotSpeed = (4.5f + ef * 1.8f) * invMass
        } else {
            prop.vx += (nx * 1.4f + (rng.nextFloat() - 0.5f) * 2.4f) * dt
            prop.vz += (nz * 1.4f + (rng.nextFloat() - 0.5f) * 2.4f) * dt
            prop.yaw += (rng.nextFloat() - 0.5f) * 0.06f
        }

        if (prop.health <= 0f) {
            destroyProp(prop, explosiveBlast = prop.type.isExplosive)
        }
    }

    private fun destroyProp(prop: WorldProp, explosiveBlast: Boolean) {
        if (prop.state == PropState.DESTROYED) return
        prop.state = PropState.DESTROYED
        totalDamageDollars += prop.type.dollarValue
        impactCounter++

        if (explosiveBlast) {
            shockwaves.add(
                ShockwaveRing(
                    x = prop.x,
                    y = 0.2f,
                    z = prop.z,
                    radius = 0.35f,
                    maxRadius = 4.2f,
                    alpha = 1.0f,
                    colorArgb = 0xFFFF6B2B
                )
            )
            scars.add(GroundScar(prop.x, prop.z, radius = 0.72f, intensity = 0.9f, scorched = true))
            if (scars.size > 90) scars.removeAt(0)
            addShake(0.65f)
            for (other in props) {
                if (other.id == prop.id || other.state == PropState.DESTROYED) continue
                val dx = other.x - prop.x
                val dz = other.z - prop.z
                val dist = hypot(dx, dz)
                if (dist < 3.2f) {
                    other.onFire = true
                    val safeD = max(dist, 0.1f)
                    val blastPush = (1f - dist / 3.2f) * 12f / other.type.mass
                    other.vx += (dx / safeD) * blastPush
                    other.vz += (dz / safeD) * blastPush
                    other.vy += 6.5f / other.type.mass
                    other.health -= 0.55f
                }
            }
            for (vehicle in vehicles) {
                val dx = vehicle.x - prop.x
                val dz = vehicle.z - prop.z
                val dist = hypot(dx, dz)
                if (dist < 3.6f) {
                    val safeD = max(dist, 0.15f)
                    val blastFactor = 1f - dist / 3.6f
                    val blastDmg = (48f * blastFactor) / vehicle.spec.armorStrength
                    applyVehicleDamage(vehicle, blastDmg)
                    vehicle.vx += (dx / safeD) * blastFactor * 5.2f
                    vehicle.vz += (dz / safeD) * blastFactor * 5.2f
                    vehicle.vy += blastFactor * 3.8f
                }
            }
            repeat(28) {
                spawnParticle(
                    x = prop.x,
                    y = prop.y + 0.4f,
                    z = prop.z,
                    colorArgb = if (it % 3 == 0) 0xFFFBBF24 else 0xFFFF6B2B,
                    shape = ParticleShape.SPARK,
                    isEmber = true,
                    speedMult = 1.8f
                )
            }
        } else {
            addShake(0.18f + prop.type.mass * 0.08f)
            spawnPropDebris(prop, count = 12)
        }
    }

    private fun spawnPropDebris(prop: WorldProp, count: Int) {
        val (primaryColor, secondaryColor, shape) = when (prop.type) {
            PropType.HOUSE -> Triple(0xFFD97706, 0xFFE2E8F0, ParticleShape.SHARD)
            PropType.BARN -> Triple(0xFFDC2626, 0xFF92400E, ParticleShape.SHARD)
            PropType.TREE -> Triple(0xFF22C55E, 0xFF78350F, ParticleShape.LEAF)
            PropType.CAR -> Triple(0xFF38BDF8, 0xFF94A3B8, ParticleShape.SHARD)
            PropType.WATER_TOWER -> Triple(0xFF60A5FA, 0xFFCBD5E1, ParticleShape.WATER)
            PropType.FUEL_TANK -> Triple(0xFFF97316, 0xFF475569, ParticleShape.SPARK)
            PropType.COW -> Triple(0xFFF8FAFC, 0xFF1E293B, ParticleShape.SHARD)
            PropType.CITY_BUILDING -> Triple(0xFF38BDF8, 0xFF475569, ParticleShape.SHARD)
            PropType.TOWN_HALL -> Triple(0xFFE2E8F0, 0xFFF59E0B, ParticleShape.SHARD)
        }
        repeat(count) { i ->
            spawnParticle(
                x = prop.x + (rng.nextFloat() - 0.5f) * 0.4f,
                y = prop.y + 0.3f,
                z = prop.z + (rng.nextFloat() - 0.5f) * 0.4f,
                colorArgb = if (i % 2 == 0) primaryColor else secondaryColor,
                shape = shape,
                isEmber = prop.onFire || config.isFirenado,
                speedMult = 1.0f
            )
        }
    }

    private fun spawnVortexAmbientParticle(vortex: VortexCore, strengthScale: Float) {
        val angle = rng.nextFloat() * 2f * PI.toFloat()
        val radius = (0.45f + rng.nextFloat() * 1.4f) * (0.7f + config.efLevel * 0.14f) * strengthScale
        val color = when {
            config.isFirenado -> if (rng.nextBoolean()) 0xFFFF6B2B else 0xFFFBBF24
            rng.nextFloat() < 0.45f -> 0xFF94A3B8
            rng.nextFloat() < 0.75f -> 0xFF65A30D
            else -> 0xFFA16207
        }
        particles.add(
            DebrisParticle(
                x = vortex.x + cos(angle) * radius,
                y = rng.nextFloat() * 1.1f,
                z = vortex.z + sin(angle) * radius,
                vx = -sin(angle) * 6.5f,
                vy = 4.2f + rng.nextFloat() * 4.2f,
                vz = cos(angle) * 6.5f,
                size = 0.09f + rng.nextFloat() * 0.11f,
                rotation = rng.nextFloat() * 6.28f,
                rotSpeed = (rng.nextFloat() - 0.5f) * 14f,
                colorArgb = color,
                life = 0.9f + rng.nextFloat() * 0.9f,
                maxLife = 1.8f,
                shape = if (config.isFirenado) ParticleShape.SPARK else ParticleShape.LEAF,
                isEmber = config.isFirenado
            )
        )
    }

    private fun spawnParticle(
        x: Float,
        y: Float,
        z: Float,
        colorArgb: Long,
        shape: ParticleShape,
        isEmber: Boolean,
        speedMult: Float
    ) {
        if (particles.size >= 140) particles.removeAt(0)
        val angle = rng.nextFloat() * 2f * PI.toFloat()
        val spd = (2.2f + rng.nextFloat() * 6.0f) * speedMult
        particles.add(
            DebrisParticle(
                x = x,
                y = y,
                z = z,
                vx = cos(angle) * spd,
                vy = (3.2f + rng.nextFloat() * 5.2f) * speedMult,
                vz = sin(angle) * spd,
                size = 0.10f + rng.nextFloat() * 0.12f,
                rotation = rng.nextFloat() * 6.28f,
                rotSpeed = (rng.nextFloat() - 0.5f) * 16f,
                colorArgb = colorArgb,
                life = 1.1f + rng.nextFloat() * 1.1f,
                maxLife = 2.2f,
                shape = shape,
                isEmber = isEmber
            )
        )
    }

    private fun applyVortexToParticle(p: DebrisParticle, vortex: VortexCore, powerScale: Float, dt: Float) {
        val dx = vortex.x - p.x
        val dz = vortex.z - p.z
        val dist = hypot(dx, dz)
        val radius = (1.8f + config.efLevel * 0.6f) * powerScale
        if (dist > radius) return
        val safeD = max(dist, 0.08f)
        val nx = dx / safeD
        val nz = dz / safeD
        val tx = -nz
        val tz = nx
        val falloff = 1f - dist / radius
        p.vx += (nx * 14f + tx * (28f + config.efLevel * 7f)) * falloff * dt
        p.vz += (nz * 14f + tz * (28f + config.efLevel * 7f)) * falloff * dt
        p.vy += (9.5f + config.efLevel * 3.0f) * falloff * dt
    }

    private fun addShake(amount: Float) {
        if (!config.isScreenShakeEnabled) return
        screenShakeAmount = min(1.0f, screenShakeAmount + amount)
    }

    fun getTelemetry(): TelemetrySnapshot {
        val efCat = config.efLevel.toInt().coerceIn(0, 8)
        val mph = (68 + config.efLevel * 54f + primaryVortex.pulseBoost * 24f).toInt()
        var airborne = 0
        var intact = 0
        var destroyed = 0
        for (p in props) {
            when (p.state) {
                PropState.DESTROYED -> destroyed++
                PropState.SWIRLING, PropState.THROWN -> {
                    airborne++
                    intact++
                }
                PropState.INTACT -> intact++
            }
        }
        val leadVehicle = vehicles.lastOrNull()
        val activeSpec = leadVehicle?.spec ?: currentVehicleSpec
        val driveSpeedMph = if (leadVehicle != null) {
            (hypot(leadVehicle.vx, leadVehicle.vz) * 16f).toInt()
        } else 0
        val isOnFoot = interactionMode == InteractionMode.ON_FOOT
        val refX = if (isOnFoot) personX else (leadVehicle?.x ?: 0f)
        val refZ = if (isOnFoot) personZ else (leadVehicle?.z ?: 0f)
        val refHeading = if (isOnFoot) personYaw else (leadVehicle?.heading ?: 0f)
        val distToVehicleMeters = if (leadVehicle != null) {
            (hypot(personX - leadVehicle.x, personZ - leadVehicle.z) * 18f).toInt()
        } else 0
        val vDx = primaryVortex.x - refX
        val vDz = primaryVortex.z - refZ
        val distToCore = hypot(vDx, vDz)
        val proximity = (1f - (distToCore / 8.5f)).coerceIn(0f, 1f)
        val livePressureMb = if (isTestingIntercept) {
            minInterceptPressure
        } else {
            (1006 - (config.efLevel * 18f + 10f) * proximity).toInt().coerceAtLeast(818)
        }
        val mesonetTempF = (76f - proximity * 11f - config.efLevel * 0.7f).toInt().coerceIn(48, 86)
        val mesonetDewpointF = (mesonetTempF - (8f - proximity * 6f).toInt()).coerceIn(44, mesonetTempF)
        val mesonetHumidity = (72 + proximity * 25f).toInt().coerceIn(55, 99)

        // Heading-relative coordinates for in-cab, HUD & phone Doppler radar scope
        val cosH = cos(refHeading)
        val sinH = sin(refHeading)
        val localRight = vDx * cosH - vDz * sinH
        val localFwd = vDx * sinH + vDz * cosH
        val radarSpan = when (radarRangeIndex) {
            0 -> 6.5f
            2 -> 16.5f
            else -> 10.5f
        }
        val relX = (localRight / radarSpan).coerceIn(-0.92f, 0.92f)
        val relZ = (localFwd / radarSpan).coerceIn(-0.92f, 0.92f)
        val bearingDeg = (((atan2(vDx, vDz) * 180f / PI.toFloat()) % 360f) + 360f).toInt() % 360
        val distMeters = (distToCore * 45f).toInt().coerceAtLeast(12)

        val twinDx = secondaryVortex.x - refX
        val twinDz = secondaryVortex.z - refZ
        val twinRelX = if (config.isTwinVortex) ((twinDx * cosH - twinDz * sinH) / radarSpan).coerceIn(-0.92f, 0.92f) else null
        val twinRelZ = if (config.isTwinVortex) ((twinDx * sinH + twinDz * cosH) / radarSpan).coerceIn(-0.92f, 0.92f) else null

        val trailRel = if (activeSpec.radarTier.unlocksDebrisAndProbes || activeSpec.radarTier.unlocksVelocity) {
            vortexTrailWorld.map { (tx, tz) ->
                val tdx = tx - refX
                val tdz = tz - refZ
                val rx = ((tdx * cosH - tdz * sinH) / radarSpan).coerceIn(-0.95f, 0.95f)
                val rz = ((tdx * sinH + tdz * cosH) / radarSpan).coerceIn(-0.95f, 0.95f)
                rx to rz
            }
        } else {
            emptyList()
        }

        val probeBlips = if (activeSpec.radarTier.unlocksDebrisAndProbes) {
            probes.map { p ->
                val pdx = p.x - refX
                val pdz = p.z - refZ
                RadarProbeBlip(
                    relX = ((pdx * cosH - pdz * sinH) / radarSpan).coerceIn(-0.92f, 0.92f),
                    relZ = ((pdx * sinH + pdz * cosH) / radarSpan).coerceIn(-0.92f, 0.92f),
                    tintArgb = p.type.tintArgb,
                    inCore = p.inCore
                )
            }
        } else {
            emptyList()
        }

        val motRight = primaryVortex.vx * cosH - primaryVortex.vz * sinH
        val motFwd = primaryVortex.vx * sinH + primaryVortex.vz * cosH
        val tdsStrength = ((config.efLevel / 8.1f) * 0.65f + (airborne.coerceAtMost(8) / 8f) * 0.35f).coerceIn(0.10f, 1.0f)
        val alertText = when {
            distMeters <= 95 && config.efLevel >= 3.0f -> "PDS TORNADO EMERGENCY • ${distMeters}m"
            config.isTwinVortex -> "TWIN VORTEX COUPLET • ${distMeters}m"
            airborne > 0 && config.efLevel >= 2.0f -> "TDS DEBRIS BALL CONFIRMED"
            config.efLevel >= 4.0f -> "VIOLENT TVS HOOK ECHO"
            else -> "MESOCYCLONE TRACKING"
        }

        val latestProbe = probes.lastOrNull()
        val probeSummary = if (latestProbe != null) {
            val statusTag = if (latestProbe.inCore) "IN CORE" else "DATA"
            "${latestProbe.type.shortTitle} [$statusTag] • ${latestProbe.dataPackets} pkts • ${latestProbe.peakWindMph.coerceAtLeast(mph / 2)} mph • ${latestProbe.minPressureMb} mb"
        } else {
            "${activeSpec.selectedProbeType.shortTitle} Ready • Drop Probe for Data"
        }

        var probeMask = 0
        for (i in 0 until probes.size) {
            probeMask = probeMask or (1 shl probes[i].type.ordinal)
        }
        val probeTypesDeployed = Integer.bitCount(probeMask)

        val nearBunker = currentPreset.hasBunker &&
            hypot(refX - BUNKER_X, refZ - BUNKER_APRON_Z) <= 2.4f

        val liveHp = leadVehicle?.hp?.toInt() ?: activeSpec.maxHp
        val liveMaxHp = activeSpec.maxHp
        val liveHpPct = ((liveHp.toFloat() / liveMaxHp.toFloat()) * 100f).toInt().coerceIn(0, 100)
        val report = InterceptReport(
            isTesting = isTestingIntercept,
            status = interceptStatus,
            vehicleCount = vehicles.size,
            peakWindMph = peakInterceptWind,
            minPressureMb = livePressureMb,
            armorPercent = liveHpPct,
            hp = liveHp,
            maxHp = liveMaxHp,
            hpPercent = liveHpPct,
            isWrecked = leadVehicle != null && leadVehicle.hp <= 0f,
            anchorsDeployed = leadVehicle?.anchorsDeployed ?: false,
            spikeCount = activeSpec.effectiveSpikeCount,
            maxSafeEf = activeSpec.maxSafeEf,
            maxSafeRating = activeSpec.maxSafeRating,
            dragCd = activeSpec.dragCoefficient,
            downforceScore = activeSpec.downforceScore,
            weldedCount = activeSpec.weldedParts.size,
            materialCount = activeSpec.materials.size,
            auxGearCount = activeSpec.auxGear.size,
            hasMesonet = activeSpec.hasMesonet,
            hasImax = activeSpec.hasImaxTurret,
            hasNightVision = activeSpec.hasNightVisionCamera,
            mesonetTempF = mesonetTempF,
            mesonetDewpointF = mesonetDewpointF,
            mesonetHumidity = mesonetHumidity,
            driveSpeedMph = driveSpeedMph,
            hasAirbags = activeSpec.hasAirbagSuspension,
            airbagPsi = activeSpec.airbagPressurePsi.toInt(),
            effectiveClearanceMeters = activeSpec.effectiveClearance,
            underbodySealed = activeSpec.underbodySealed,
            vortexDistanceMeters = distMeters,
            vortexBearingDeg = bearingDeg,
            vortexRelX = relX,
            vortexRelZ = relZ,
            steerAngleNorm = smoothedSteerVisual,
            activeProbeCount = probes.size,
            probeTypesDeployed = probeTypesDeployed,
            selectedProbeType = activeSpec.selectedProbeType,
            probeTelemetryLine = probeSummary,
            isOnFoot = isOnFoot,
            distanceToVehicleMeters = distToVehicleMeters,
            personWindMph = personWindMph,
            personBuffeted = personBuffeted,
            isNearBunker = nearBunker,
            rainStainLevel = leadVehicle?.rainStainLevel ?: 0f,
            mudStainLevel = leadVehicle?.mudStainLevel ?: 0f,
            isOffRoadMud = leadVehicle != null && isOnMudZone(leadVehicle.x, leadVehicle.z),
            isWindTunnelActive = isTestingIntercept,
            windTunnelMph = if (isTestingIntercept) windTunnelMph else 0,
            windTunnelMaxMph = WIND_TUNNEL_MAX_MPH,
            windTunnelTargetMph = windTunnelTargetMph,
            windTunnelAutoRamp = windTunnelAutoRamp,
            windTunnelBreachMph = if (isTestingIntercept) windTunnelBreachMph else 0,
            maxSafeWindMph = activeSpec.maxSafeWindMph,
            chassisWindRangeLabel = activeSpec.chassis.windRangeLabel,
            installedPartCount = activeSpec.installedPartCount,
            totalWeightLbs = activeSpec.totalWeightLbs,
            isLifted = isLeadVehicleLifted(),
            totalProbeDataPackets = totalProbeDataPackets,
            lastPayoutSource = lastInterceptPayoutSource
        )
        val radarSnap = RadarSnapshot(
            mode = radarMode,
            rangeIndex = radarRangeIndex,
            tier = activeSpec.radarTier,
            vortexRelX = relX,
            vortexRelZ = relZ,
            twinRelX = twinRelX,
            twinRelZ = twinRelZ,
            motionDx = (motRight / 5f).coerceIn(-0.4f, 0.4f),
            motionDz = (motFwd / 5f).coerceIn(-0.4f, 0.4f),
            trailPoints = trailRel,
            probeBlips = probeBlips,
            tdsIntensity = tdsStrength,
            threatAlertText = if (isTestingIntercept) {
                "WIND TUNNEL • ${windTunnelMph} / 1,080 MPH"
            } else if (stormCycleLabel != "MATURE VORTEX") {
                "$stormCycleLabel • ${distMeters}m"
            } else {
                alertText
            }
        )
        return TelemetrySnapshot(
            efCategory = efCat,
            tornadoRating = config.efLevel,
            ratingLabel = formatTornadoRating(config.efLevel),
            windSpeedMph = if (isTestingIntercept) windTunnelMph else mph,
            totalDamageDollars = totalDamageDollars,
            bankrollDollars = bankrollDollars,
            airborneCount = airborne,
            intactCount = intact,
            destroyedCount = destroyed,
            activeConfig = config,
            interactionMode = interactionMode,
            selectedPropType = selectedPropType,
            currentPreset = currentPreset,
            vehicleSpec = currentVehicleSpec,
            interceptReport = report,
            radarSnapshot = radarSnap,
            impactEventCounter = impactCounter,
            lastInterceptPayoutDollars = lastInterceptPayoutDollars,
            interceptPayoutCounter = interceptPayoutCounter,
            funnelFormationScale = funnelFormationScale,
            stormCycleLabel = stormCycleLabel,
            isPremiumUnlocked = isPremiumUnlocked
        )
    }
}
