package com.example

import com.example.simulation.AIRBAG_SUSPENSION_COST
import com.example.simulation.AeroProfileAnalyzer
import com.example.simulation.AeroSourceMode
import com.example.simulation.AuxGearPart
import com.example.simulation.CameraOpticsMode
import com.example.simulation.DashLedPalette
import com.example.simulation.DashboardTheme
import com.example.simulation.HydraulicSpikeRig
import com.example.simulation.InstrumentPod
import com.example.simulation.InteractionMode
import com.example.simulation.InterceptStatus
import com.example.simulation.InterceptorMaterial
import com.example.simulation.NightVisionPalette
import com.example.simulation.ProbeType
import com.example.simulation.ProfilePoint
import com.example.simulation.PropType
import com.example.simulation.RadarMode
import com.example.simulation.RadarSystemTier
import com.example.simulation.ScenarioPreset
import com.example.simulation.SteeringWheelStyle
import com.example.simulation.TornadoEngine
import com.example.simulation.TornadoVehicleSpec
import com.example.simulation.VehicleChassis
import com.example.simulation.WeldSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `ef5 3d vortex lifts and destroys structures`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 5f, isSupercellWeather = false) }
        engine.spawnProp(PropType.HOUSE, 0f, 0f)
        engine.setStormTarget(0f, 0f)

        repeat(180) {
            engine.step(0.03f)
        }

        val telemetry = engine.getTelemetry()
        assertEquals(5, telemetry.efCategory)
        assertTrue(telemetry.totalDamageDollars > 0L || telemetry.airborneCount > 0)
    }

    @Test
    fun `lightning strike destroys nearby 3d fuel tank`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.spawnProp(PropType.FUEL_TANK, 1.5f, -1.5f)
        engine.strikeLightning(1.5f, -1.5f)

        val telemetry = engine.getTelemetry()
        assertEquals(1, telemetry.destroyedCount)
        assertEquals(PropType.FUEL_TANK.dollarValue, telemetry.totalDamageDollars)
    }

    @Test
    fun `welded aerodynamic wedge frame survives ef5 intercept while unwelded boxy frame lofts`() {
        // 1. Unwelded boxy frame fails in EF4
        val boxySpec = TornadoVehicleSpec(
            chassis = VehicleChassis.TORNADO_WRANGLER,
            noseSlopeDegrees = 72f,
            rideHeightClearance = 0.35f,
            weldedParts = emptySet(),
            auxGear = emptySet()
        )
        assertTrue(boxySpec.maxSafeEf < 3)

        // 2. Fully welded sleek wedge frame survives EF5 intercept
        val weldedWedgeSpec = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            noseSlopeDegrees = 22f,
            frameStanceWidth = 1.25f,
            rideHeightClearance = 0.06f,
            weldedParts = WeldSlot.entries.toSet(),
            hydraulicSpikes = HydraulicSpikeRig.QUAD_PIERCER_SPIKES
        )
        assertTrue(weldedWedgeSpec.maxSafeEf >= 5)

        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 5f, isSupercellWeather = false) }
        engine.setStormTarget(0f, 0f)
        engine.deployCustomVehicle(weldedWedgeSpec, wx = -3.2f, wz = 0f)
        engine.startTestIntercept()

        repeat(220) {
            engine.step(0.03f)
        }

        val report = engine.getTelemetry().interceptReport
        assertTrue(report.peakWindMph > 180)
        assertTrue(report.anchorsDeployed)
        assertEquals(7, report.weldedCount)
        assertEquals(InterceptStatus.SUCCESSFUL_PROBE, report.status)
    }

    @Test
    fun `drawn sleek wedge silhouette beats drawn blunt box aerodynamics`() {
        val sleekStroke = AeroProfileAnalyzer.resampleDrawnPoints(
            listOf(
                ProfilePoint(0.05f, 0.72f),
                ProfilePoint(0.35f, 0.78f),
                ProfilePoint(0.65f, 0.56f),
                ProfilePoint(0.95f, 0.20f)
            )
        )
        val bluntStroke = AeroProfileAnalyzer.resampleDrawnPoints(
            listOf(
                ProfilePoint(0.05f, 0.88f),
                ProfilePoint(0.50f, 0.90f),
                ProfilePoint(0.95f, 0.85f)
            )
        )

        val sleekSpec = TornadoVehicleSpec(
            aeroSourceMode = AeroSourceMode.DRAWN_SILHOUETTE,
            customProfile = sleekStroke,
            weldedParts = WeldSlot.entries.toSet()
        )
        val bluntSpec = TornadoVehicleSpec(
            aeroSourceMode = AeroSourceMode.DRAWN_SILHOUETTE,
            customProfile = bluntStroke,
            weldedParts = emptySet()
        )

        assertEquals(28, sleekStroke.size)
        assertTrue(sleekSpec.dragCoefficient < bluntSpec.dragCoefficient)
        assertTrue(sleekSpec.maxSafeEf > bluntSpec.maxSafeEf)
        assertTrue(sleekSpec.effectiveSpeed > bluntSpec.effectiveSpeed)
    }

    @Test
    fun `manual 3d driving steers accelerates rams props and locks anchors`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 0f, isSupercellWeather = false, isAutoRoam = false) }
        val customSpec = TornadoVehicleSpec(
            aeroSourceMode = AeroSourceMode.DRAWN_SILHOUETTE,
            customProfile = AeroProfileAnalyzer.defaultWedgeProfile(),
            weldedParts = WeldSlot.entries.toSet()
        )
        val car = engine.deployCustomVehicle(customSpec, wx = 0f, wz = 0f)
        car.heading = 0f
        engine.spawnProp(PropType.CAR, 0f, 2.2f)

        engine.interactionMode = InteractionMode.DRIVE_VEHICLE
        engine.manualThrottleInput = 1f
        engine.manualSteerInput = 0f

        repeat(45) {
            engine.step(0.03f)
        }

        val movedZ = car.z
        assertTrue("Vehicle should drive forward along +Z, was $movedZ", movedZ > 1.5f)
        assertTrue("Driven speed telemetry should be positive", engine.getTelemetry().interceptReport.driveSpeedMph > 15)

        // Steer left and confirm heading turns positive
        engine.manualSteerInput = 1f
        repeat(20) {
            engine.step(0.03f)
        }
        assertTrue("Steering left should increase heading, was ${car.heading}", car.heading > 0.4f)

        // Drop hydraulic anchors and confirm vehicle locks in place
        engine.manualAnchorDrop = true
        repeat(15) {
            engine.step(0.03f)
        }
        assertTrue(car.anchorsDeployed)
        assertTrue("Hydraulic spikes should extend into ground", car.spikeExtension > 0.7f)
    }

    @Test
    fun `every material plus 6-ram hydraulic spikes survives f7 and premium f8_1 tornado`() {
        val maxInterceptor = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            noseSlopeDegrees = 22f,
            frameStanceWidth = 1.28f,
            rideHeightClearance = 0.05f,
            weldedParts = WeldSlot.entries.toSet(),
            materials = com.example.simulation.InterceptorMaterial.entries.toSet(),
            auxGear = AuxGearPart.entries.toSet(),
            hydraulicSpikes = com.example.simulation.HydraulicSpikeRig.HEX_TITAN_SPIKES,
            hydraulicPressurePsi = 35_000f
        )

        assertEquals(6, maxInterceptor.materials.size)
        assertEquals(6, maxInterceptor.effectiveSpikeCount)
        assertEquals(8.1f, maxInterceptor.maxSafeRating, 0.05f)

        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.STORM_PLAINS)
        // Standard cap is F7.0
        assertEquals(7.0f, engine.config.maxAllowedRating, 0.01f)
        // Enable Premium for F8.1
        engine.updateConfig { it.copy(efLevel = 8.1f, isPremiumStorm = true, isSupercellWeather = false) }
        assertEquals(8.1f, engine.config.maxAllowedRating, 0.01f)
        assertEquals("F8.1", engine.getTelemetry().ratingLabel)

        engine.setStormTarget(0f, 0f)
        engine.deployCustomVehicle(maxInterceptor, wx = -3.0f, wz = 0f)
        engine.startTestIntercept()

        repeat(240) {
            engine.step(0.03f)
        }

        val report = engine.getTelemetry().interceptReport
        assertEquals(6, report.materialCount)
        assertEquals(6, report.spikeCount)
        assertTrue(report.anchorsDeployed)
        assertTrue(report.peakWindMph > 450)
        assertEquals(InterceptStatus.SUCCESSFUL_PROBE, report.status)
    }

    @Test
    fun `real-life fleet mesonet imax and night vision camera parts report properly`() {
        assertEquals(9, VehicleChassis.entries.size)
        assertEquals(6, VehicleChassis.TIV_2.wheelCount)

        val rigSpec = TornadoVehicleSpec(
            chassis = VehicleChassis.TITUS,
            auxGear = AuxGearPart.entries.toSet()
        )
        assertTrue(rigSpec.hasMesonet)
        assertTrue(rigSpec.hasImaxTurret)
        assertTrue(rigSpec.hasNightVisionCamera)

        val engine = TornadoEngine()
        engine.deployCustomVehicle(rigSpec, wx = 1.0f, wz = 0f)
        engine.updateConfig {
            it.copy(
                opticsMode = CameraOpticsMode.NIGHT_VISION,
                nightVisionPalette = NightVisionPalette.PHOSPHOR_GREEN,
                nightVisionGain = 1.4f
            )
        }

        val telemetry = engine.getTelemetry()
        assertEquals(CameraOpticsMode.NIGHT_VISION, telemetry.activeConfig.opticsMode)
        assertTrue(telemetry.interceptReport.hasMesonet)
        assertTrue(telemetry.interceptReport.hasImax)
        assertTrue(telemetry.interceptReport.hasNightVision)
        assertEquals(4, telemetry.interceptReport.auxGearCount)
    }

    @Test
    fun `airbags low psi slams and seals without flaps while high psi lifts single gap`() {
        val noFlaps = setOf(WeldSlot.FRONT_WEDGE_NOSE, WeldSlot.FRAME_GUSSETS)

        val slammedAirbagSpec = TornadoVehicleSpec(
            chassis = VehicleChassis.DOMINATOR_3,
            hasAirbagSuspension = true,
            airbagPressurePsi = 10f,
            weldedParts = noFlaps
        )
        assertTrue(slammedAirbagSpec.isAirbagSlammed)
        assertFalse(slammedAirbagSpec.isAirbagHighSingleGap)
        assertTrue(slammedAirbagSpec.underbodySealed)
        assertTrue(slammedAirbagSpec.effectiveClearance < 0.05f)

        val liftedAirbagSpec = slammedAirbagSpec.copy(airbagPressurePsi = 110f)
        assertFalse(liftedAirbagSpec.isAirbagSlammed)
        assertTrue(liftedAirbagSpec.isAirbagHighSingleGap)
        assertFalse(liftedAirbagSpec.underbodySealed)
        assertTrue(liftedAirbagSpec.effectiveClearance > 0.34f)
        assertTrue(slammedAirbagSpec.downforceScore > liftedAirbagSpec.downforceScore)
    }

    @Test
    fun `all five probe types deploy and record tornado core telemetry`() {
        assertEquals(5, ProbeType.entries.size)
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.STORM_PLAINS)
        engine.updateConfig { it.copy(efLevel = 4.5f, isSupercellWeather = false) }
        engine.setStormTarget(0f, 0f)
        engine.deployCustomVehicle(TornadoVehicleSpec(), wx = -0.8f, wz = 0f)

        ProbeType.entries.forEach { probeType ->
            engine.deployProbe(probeType)
        }
        repeat(60) {
            engine.step(0.03f)
        }

        val report = engine.getTelemetry().interceptReport
        assertEquals(5, report.activeProbeCount)
        assertEquals(5, report.probeTypesDeployed)
        assertTrue(engine.probes.any { it.inCore || it.peakWindMph > 0 })
    }

    @Test
    fun `customized driver view cam and proximity rumble screen shake engage near tornado`() {
        val customCabSpec = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            dashboardTheme = DashboardTheme.MIL_SPEC_STEEL,
            dashLedPalette = DashLedPalette.NVG_GREEN,
            steeringWheelStyle = SteeringWheelStyle.YOKE_COMMAND,
            driverEyeOffset = 0.12f
        )
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.STORM_PLAINS)
        engine.deployCustomVehicle(customCabSpec, wx = 0f, wz = 0f)
        engine.updateConfig {
            it.copy(
                efLevel = 5.0f,
                isInteriorCam = true,
                isScreenShakeEnabled = true,
                isSupercellWeather = false
            )
        }
        engine.primaryVortex.x = 0.6f
        engine.primaryVortex.z = 0.4f
        engine.setStormTarget(0.6f, 0.4f)

        repeat(12) {
            engine.step(0.03f)
        }

        val telemetry = engine.getTelemetry()
        assertTrue(telemetry.activeConfig.isInteriorCam)
        assertEquals(DashboardTheme.MIL_SPEC_STEEL, telemetry.vehicleSpec.dashboardTheme)
        assertEquals(SteeringWheelStyle.YOKE_COMMAND, telemetry.vehicleSpec.steeringWheelStyle)
        assertEquals(6.5f, engine.camera.distance, 0.01f)
        assertTrue("Expected upward Driver View pitch from inside cab", engine.camera.pitch < 0f)
        assertTrue("Expected tornado proximity screen shake", engine.screenShakeAmount > 0.05f)

        // Exiting Driver View restores safe exterior camera pitch & distance
        engine.updateConfig { it.copy(isInteriorCam = false) }
        engine.step(0.03f)
        assertTrue("Expected restored exterior pitch >= 0.16f", engine.camera.pitch >= 0.16f)
        assertTrue("Expected restored exterior distance >= 7.5f", engine.camera.distance >= 7.5f)
    }

    @Test
    fun `starter pickup loads in every preset at pickup scale and preserves drawn heights 1 to 1`() {
        val starter = TornadoVehicleSpec()
        assertEquals(VehicleChassis.STARTER_PICKUP, starter.chassis)
        assertTrue(starter.weldedParts.isEmpty())
        assertTrue("Expected pickup-truck length <= 0.95f", starter.chassis.bodyLength <= 0.95f)
        assertTrue("Expected TIV-2 shorter than old school-bus size", VehicleChassis.TIV_2.bodyLength <= 1.15f)

        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        assertEquals(1, engine.vehicles.size)
        assertEquals(VehicleChassis.STARTER_PICKUP, engine.vehicles.first().spec.chassis)

        val rawStroke = listOf(
            ProfilePoint(0.0f, 0.38f),
            ProfilePoint(0.30f, 0.38f),
            ProfilePoint(0.42f, 0.88f),
            ProfilePoint(0.68f, 0.88f),
            ProfilePoint(0.84f, 0.48f),
            ProfilePoint(1.0f, 0.22f)
        )
        val resampled = AeroProfileAnalyzer.resampleDrawnPoints(rawStroke)
        assertEquals(28, resampled.size)
        assertEquals(0.88f, resampled.maxOf { it.y }, 0.03f)
        assertEquals(0.22f, resampled.last().y, 0.02f)
    }

    @Test
    fun `heavy f8_1 twin firenado simulation bounds particles and scars safely`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.INDUSTRIAL_YARD)
        engine.updateConfig {
            it.copy(
                efLevel = 8.1f,
                isPremiumStorm = true,
                isTwinVortex = true,
                isFirenado = true,
                isSupercellWeather = true
            )
        }
        repeat(300) {
            engine.step(0.03f)
        }
        assertTrue("Expected bounded particle count <= 140, got ${engine.particles.size}", engine.particles.size <= 140)
        assertTrue("Expected bounded scar count <= 90, got ${engine.scars.size}", engine.scars.size <= 90)
    }

    @Test
    fun `vehicle stays planted when deployed in core and lifts when undeployed`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 4.5f, isSupercellWeather = false, isAutoRoam = false) }
        engine.primaryVortex.x = 0f
        engine.primaryVortex.z = 0f
        engine.setStormTarget(0f, 0f)

        val spikedSpec = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            noseSlopeDegrees = 22f,
            frameStanceWidth = 1.25f,
            rideHeightClearance = 0.06f,
            weldedParts = WeldSlot.entries.toSet(),
            hydraulicSpikes = com.example.simulation.HydraulicSpikeRig.HEX_TITAN_SPIKES,
            hydraulicPressurePsi = 28_000f
        )
        val vehicle = engine.deployCustomVehicle(spikedSpec, wx = 0.6f, wz = 0.4f)
        engine.interactionMode = InteractionMode.DRIVE_VEHICLE

        // 1. Anchored in core: stays grounded
        engine.manualAnchorDrop = true
        repeat(45) {
            engine.step(0.03f)
        }
        assertTrue("Expected anchors deployed in core", vehicle.anchorsDeployed)
        assertTrue("Anchored vehicle should remain grounded, y=${vehicle.y}", vehicle.y < 0.1f)

        // 2. Undeploy anchors while still in the core: lifts airborne!
        engine.manualAnchorDrop = false
        repeat(45) {
            engine.step(0.03f)
        }
        assertFalse("Expected anchors retracted when undeployed", vehicle.anchorsDeployed)
        assertTrue("Undeployed vehicle in tornado core should lift airborne, y=${vehicle.y}", vehicle.y > 0.6f)
    }

    @Test
    fun `more useful parts cost strictly more dollars than less useful parts across every category`() {
        // Chassis usefulness (chassisBonus) strictly aligns with dollar price
        assertEquals(0, VehicleChassis.STARTER_PICKUP.dollarCost)
        assertTrue(VehicleChassis.TORNADO_WRANGLER.dollarCost < VehicleChassis.SUB_TIV.dollarCost)
        assertTrue(VehicleChassis.SUB_TIV.dollarCost < VehicleChassis.DOMINATOR_1.dollarCost)
        assertTrue(VehicleChassis.DOMINATOR_1.dollarCost < VehicleChassis.DOMINATOR_3.dollarCost)
        assertTrue(VehicleChassis.DOMINATOR_3.dollarCost < VehicleChassis.TITUS.dollarCost)
        assertTrue(VehicleChassis.TITUS.dollarCost < VehicleChassis.TIV_1.dollarCost)
        assertTrue(VehicleChassis.TIV_1.dollarCost < VehicleChassis.TIV_2.dollarCost)

        // Materials strictly ordered by rating bonus
        assertTrue(InterceptorMaterial.POLYCARBONATE_SHIELD.dollarCost < InterceptorMaterial.LINE_X_CERAMIC.dollarCost)
        assertTrue(InterceptorMaterial.LINE_X_CERAMIC.dollarCost < InterceptorMaterial.CARBON_KEVLAR.dollarCost)
        assertTrue(InterceptorMaterial.CARBON_KEVLAR.dollarCost < InterceptorMaterial.TITANIUM_RIBS.dollarCost)
        assertTrue(InterceptorMaterial.TITANIUM_RIBS.dollarCost < InterceptorMaterial.REINFORCED_STEEL.dollarCost)
        assertTrue(InterceptorMaterial.REINFORCED_STEEL.dollarCost < InterceptorMaterial.TUNGSTEN_BALLAST.dollarCost)

        // Welds, Hydraulic Spikes, Pods, Radar Tiers, Aux Gear, Probes
        assertTrue(WeldSlot.FRAME_GUSSETS.dollarCost < WeldSlot.REAR_DIFFUSER.dollarCost)
        assertTrue(WeldSlot.REAR_DIFFUSER.dollarCost < WeldSlot.FRONT_WEDGE_NOSE.dollarCost)
        assertTrue(WeldSlot.FRONT_WEDGE_NOSE.dollarCost < WeldSlot.ANCHOR_BRACKETS.dollarCost)

        assertTrue(HydraulicSpikeRig.NONE.dollarCost < HydraulicSpikeRig.DUAL_SIDE_SPIKES.dollarCost)
        assertTrue(HydraulicSpikeRig.DUAL_SIDE_SPIKES.dollarCost < HydraulicSpikeRig.QUAD_PIERCER_SPIKES.dollarCost)
        assertTrue(HydraulicSpikeRig.QUAD_PIERCER_SPIKES.dollarCost < HydraulicSpikeRig.HEX_TITAN_SPIKES.dollarCost)

        assertTrue(InstrumentPod.ANEMOMETER.dollarCost < InstrumentPod.DOPPLER_DISH.dollarCost)
        assertTrue(InstrumentPod.DOPPLER_DISH.dollarCost < InstrumentPod.IMAX_TURRET.dollarCost)
        assertTrue(RadarSystemTier.BASIC_SCANNER.dollarCost < RadarSystemTier.MOBILE_DOPPLER.dollarCost)
        assertTrue(RadarSystemTier.MOBILE_DOPPLER.dollarCost < RadarSystemTier.DOW_PHASED_ARRAY.dollarCost)
        assertTrue(ProbeType.TURTLE_DISK.dollarCost < ProbeType.DOROTHY_POD.dollarCost)
        assertTrue(ProbeType.DOROTHY_POD.dollarCost < ProbeType.ROCKET_PROBE.dollarCost)
        assertTrue(AIRBAG_SUSPENSION_COST > 0)
    }

    @Test
    fun `garage starts at 1000 dollars deducts purchases refunds on swap blocks overspend and earns from captures and intercepts`() {
        val engine = TornadoEngine()
        val initialCash = engine.bankrollDollars
        assertEquals(1_000L, initialCash)

        // Buy Polycarbonate Armor (+$850) out of $1,000 starter funds
        val coatedSpec = engine.currentVehicleSpec.copy(
            materials = setOf(InterceptorMaterial.POLYCARBONATE_SHIELD)
        )
        assertNull(engine.tryPurchaseVehicleSpec(coatedSpec))
        assertEquals(initialCash - 850L, engine.bankrollDollars)

        // Buying TIV-2 ($28,500) past $1,000 starter budget is rejected cleanly
        val overBudget = coatedSpec.copy(chassis = VehicleChassis.TIV_2)
        val err = engine.tryPurchaseVehicleSpec(overBudget)
        assertNotNull("Expected budget shortfall error when overspending", err)
        assertEquals(initialCash - 850L, engine.bankrollDollars)

        // Removing Polycarbonate Armor refunds 100% back to $1,000
        val refundedSpec = engine.currentVehicleSpec.copy(materials = emptySet())
        assertNull(engine.tryPurchaseVehicleSpec(refundedSpec))
        assertEquals(initialCash, engine.bankrollDollars)

        // Destroying props earns $0; capturing tornado pays strictly $157
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.spawnProp(PropType.FUEL_TANK, 1.0f, 1.0f)
        engine.strikeLightning(1.0f, 1.0f)
        assertEquals(initialCash, engine.bankrollDollars)

        val earned = engine.captureTornadoPhotoIntercept()
        assertEquals(157L, earned)
        assertEquals(initialCash + 157L, engine.bankrollDollars)
    }

    @Test
    fun `radar system enforces tier unlocks tracks vortex trail twin vortex and probe blips`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 5.2f, isTwinVortex = true, isAutoRoam = false, isSupercellWeather = false) }
        engine.setStormTarget(1.2f, -1.5f)
        engine.deployCustomVehicle(engine.currentVehicleSpec, wx = -6.0f, wz = 6.0f, replaceActive = true)

        // Starter tier is BASIC_SCANNER: REFLECTIVITY works, VELOCITY & DEBRIS_BALL are locked
        assertTrue(engine.setRadarMode(RadarMode.REFLECTIVITY))
        assertFalse(engine.setRadarMode(RadarMode.VELOCITY))
        assertFalse(engine.setRadarMode(RadarMode.DEBRIS_BALL))

        // Earn funds from storm captures ($157 each) so we can afford Mobile Doppler + DOW upgrades ($4,500)
        repeat(24) {
            engine.captureTornadoPhotoIntercept()
            repeat(55) { engine.step(0.03f) }
        }
        assertTrue("Expected earned cash >= $4,500, got ${engine.bankrollDollars}", engine.bankrollDollars >= 4_500L)

        // Upgrade to Mobile Doppler (+$1,600): VELOCITY unlocks, DEBRIS_BALL stays locked
        val dopplerSpec = engine.currentVehicleSpec.copy(radarTier = RadarSystemTier.MOBILE_DOPPLER)
        assertNull(engine.tryPurchaseVehicleSpec(dopplerSpec))
        assertTrue(engine.setRadarMode(RadarMode.VELOCITY))
        assertFalse(engine.setRadarMode(RadarMode.DEBRIS_BALL))

        // Upgrade to DOW Phased-Array Radar ($4,500 total vs $1,600 = +$2,900)
        val dowSpec = engine.currentVehicleSpec.copy(radarTier = RadarSystemTier.DOW_PHASED_ARRAY)
        assertNull(engine.tryPurchaseVehicleSpec(dowSpec))
        assertTrue(engine.setRadarMode(RadarMode.DEBRIS_BALL))

        engine.deployProbe(ProbeType.DOROTHY_POD)
        repeat(45) {
            engine.step(0.03f)
        }
        engine.cycleRadarRange()

        val radar = engine.getTelemetry().radarSnapshot
        assertEquals(RadarSystemTier.DOW_PHASED_ARRAY, radar.tier)
        assertEquals(RadarMode.DEBRIS_BALL, radar.mode)
        assertEquals(2, radar.rangeIndex)
        assertNotNull("Twin vortex should appear on radar", radar.twinRelX)
        assertTrue("Storm trail history should populate over time", radar.trailPoints.isNotEmpty())
        assertTrue("DOW radar should display deployed probe blips", radar.probeBlips.isNotEmpty())
    }

    @Test
    fun `first person exit vehicle mode walks on foot deploys probes and re-enters vehicle`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 1.5f, isAutoRoam = false, isSupercellWeather = false) }
        val car = engine.vehicles.first()
        car.x = 2.0f
        car.z = 2.0f

        engine.exitVehicleOnFoot()
        assertEquals(InteractionMode.ON_FOOT, engine.interactionMode)
        val startX = engine.personX
        val startZ = engine.personZ

        // Walk forward and turn
        engine.lookOnFoot(0.25f, 0.05f)
        engine.personMoveForward = 1f
        repeat(30) {
            engine.step(0.03f)
        }
        val movedDist = kotlin.math.hypot((engine.personX - startX).toDouble(), (engine.personZ - startZ).toDouble())
        assertTrue("Expected player on foot to move, moved=$movedDist", movedDist > 0.35)
        assertTrue(engine.getTelemetry().interceptReport.isOnFoot)

        // Deploy a probe on foot
        engine.deployProbe(ProbeType.TURTLE_DISK)
        assertEquals(1, engine.probes.size)

        // Climb back into cab or exterior drive
        engine.enterVehicleFromFoot(useInteriorCam = true)
        assertEquals(InteractionMode.DRIVE_VEHICLE, engine.interactionMode)
        assertTrue(engine.config.isInteriorCam)
    }

    @Test
    fun `sandbox tornado roams autonomously and forms new funnel cycles`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        assertTrue(engine.config.isAutoRoam)
        assertTrue(engine.config.isCyclicTornado)

        val startX = engine.primaryVortex.x
        val startZ = engine.primaryVortex.z
        repeat(90) {
            engine.step(0.03f)
        }
        val moved = kotlin.math.hypot((engine.primaryVortex.x - startX).toDouble(), (engine.primaryVortex.z - startZ).toDouble())
        assertTrue("Expected autonomous roaming tornado to move across terrain, moved=$moved", moved > 0.15)

        engine.triggerNewTornadoFormation()
        assertTrue("Expected forming funnel scale < 0.5f right after touchdown trigger", engine.funnelFormationScale < 0.5f)
        repeat(150) {
            engine.step(0.03f)
        }
        assertTrue("Expected funnel to grow toward maturity after formation", engine.funnelFormationScale > 0.7f)
    }

    @Test
    fun `intercepting tornado earns money in chase mode and earns zero when sandbox mode is on`() {
        val interceptSpec = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            noseSlopeDegrees = 22f,
            frameStanceWidth = 1.25f,
            rideHeightClearance = 0.05f,
            weldedParts = WeldSlot.entries.toSet(),
            hydraulicSpikes = com.example.simulation.HydraulicSpikeRig.HEX_TITAN_SPIKES,
            hydraulicPressurePsi = 30_000f
        )

        // 1. Sandbox Mode OFF (default): manual tornado intercept earns money
        val chaseEngine = TornadoEngine()
        chaseEngine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        chaseEngine.updateConfig {
            it.copy(efLevel = 4.2f, isSandboxMode = false, isAutoRoam = false, isCyclicTornado = false, isSupercellWeather = false)
        }
        chaseEngine.primaryVortex.x = 0f
        chaseEngine.primaryVortex.z = 0f
        chaseEngine.setStormTarget(0f, 0f)
        chaseEngine.deployCustomVehicle(interceptSpec, wx = 0.6f, wz = 0.4f)
        chaseEngine.interactionMode = InteractionMode.DRIVE_VEHICLE
        chaseEngine.manualAnchorDrop = true

        val startCash = chaseEngine.bankrollDollars
        repeat(45) {
            chaseEngine.step(0.03f)
        }
        assertEquals(
            "Expected tornado intercept to award strictly $220 when Sandbox Mode is OFF (was $startCash -> ${chaseEngine.bankrollDollars})",
            startCash + 220L,
            chaseEngine.bankrollDollars
        )
        assertEquals(220L, chaseEngine.lastInterceptPayoutDollars)
        assertEquals(1L, chaseEngine.interceptPayoutCounter)

        // 2. Sandbox Mode ON: intercepting, deploying probes, and destroying props earn $0
        val sandboxEngine = TornadoEngine()
        sandboxEngine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        sandboxEngine.updateConfig {
            it.copy(efLevel = 4.2f, isSandboxMode = true, isAutoRoam = false, isCyclicTornado = false, isSupercellWeather = false)
        }
        sandboxEngine.primaryVortex.x = 0f
        sandboxEngine.primaryVortex.z = 0f
        sandboxEngine.setStormTarget(0f, 0f)
        sandboxEngine.deployCustomVehicle(interceptSpec, wx = -2.2f, wz = 0f)
        sandboxEngine.startTestIntercept()
        sandboxEngine.deployProbe(ProbeType.DOROTHY_POD)
        sandboxEngine.spawnProp(PropType.FUEL_TANK, 1.5f, 1.5f)
        sandboxEngine.strikeLightning(1.5f, 1.5f)

        val sandboxCashBefore = sandboxEngine.bankrollDollars
        repeat(150) {
            sandboxEngine.step(0.03f)
        }
        assertEquals(
            "Expected NO money earned when Sandbox Mode is ON",
            sandboxCashBefore,
            sandboxEngine.bankrollDollars
        )
        assertEquals(0L, sandboxEngine.interceptPayoutCounter)
    }

    @Test
    fun `tornado keeps moving by itself across populated presets without stalling on one prop`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.PRAIRIE_TOWN)
        assertTrue(engine.config.isAutoRoam)

        val x0 = engine.primaryVortex.x
        val z0 = engine.primaryVortex.z
        repeat(120) {
            engine.step(0.03f)
        }
        val x1 = engine.primaryVortex.x
        val z1 = engine.primaryVortex.z
        val dist1 = kotlin.math.hypot((x1 - x0).toDouble(), (z1 - z0).toDouble())
        assertTrue("Expected tornado to move on its own in Prairie Town, dist=$dist1", dist1 > 0.6)

        repeat(120) {
            engine.step(0.03f)
        }
        val dist2 = kotlin.math.hypot((engine.primaryVortex.x - x1).toDouble(), (engine.primaryVortex.z - z1).toDouble())
        assertTrue("Expected tornado to continue sweeping across terrain, dist2=$dist2", dist2 > 0.5)
    }

    @Test
    fun `sandbox mode makes every part chassis radar and upgrade free and preserves chase rig`() {
        val engine = TornadoEngine()
        assertEquals(1_000L, engine.bankrollDollars)
        assertEquals(VehicleChassis.STARTER_PICKUP, engine.currentVehicleSpec.chassis)

        // Turn Sandbox Mode ON
        engine.updateConfig { it.copy(isSandboxMode = true) }

        val fullSandboxSpec = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            pod = InstrumentPod.IMAX_TURRET,
            radarTier = RadarSystemTier.DOW_PHASED_ARRAY,
            hasAirbagSuspension = true,
            dashboardTheme = DashboardTheme.NEON_CYBER,
            steeringWheelStyle = SteeringWheelStyle.YOKE_COMMAND,
            selectedProbeType = ProbeType.ROCKET_PROBE,
            weldedParts = WeldSlot.entries.toSet(),
            materials = InterceptorMaterial.entries.toSet(),
            auxGear = AuxGearPart.entries.toSet(),
            hydraulicSpikes = HydraulicSpikeRig.HEX_TITAN_SPIKES
        )

        // Buying $60k+ maxed TIV-2 build succeeds with $0 cost in Sandbox Mode
        assertNull(engine.tryPurchaseVehicleSpec(fullSandboxSpec))
        assertEquals(VehicleChassis.TIV_2, engine.currentVehicleSpec.chassis)
        assertEquals(RadarSystemTier.DOW_PHASED_ARRAY, engine.currentVehicleSpec.radarTier)
        assertEquals(1_000L, engine.bankrollDollars)
        assertTrue(engine.setRadarMode(RadarMode.DEBRIS_BALL))

        // Turning Sandbox Mode OFF restores the earned Chase rig & keeps bankroll safe
        engine.updateConfig { it.copy(isSandboxMode = false) }
        assertEquals(VehicleChassis.STARTER_PICKUP, engine.currentVehicleSpec.chassis)
        assertEquals(RadarSystemTier.BASIC_SCANNER, engine.currentVehicleSpec.radarTier)
        assertEquals(1_000L, engine.bankrollDollars)
    }

    @Test
    fun `highway city and bunker preset spawns town hall village highway cars and detects bunker proximity`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.HIGHWAY_CITY_BUNKER)

        assertEquals(ScenarioPreset.HIGHWAY_CITY_BUNKER, engine.currentPreset)
        assertTrue(engine.currentPreset.hasBunker)
        assertTrue("Expected Village houses", engine.props.any { it.type == PropType.HOUSE })
        assertTrue("Expected Highway cars", engine.props.any { it.type == PropType.CAR })
        assertTrue("Expected City buildings", engine.props.any { it.type == PropType.CITY_BUILDING })
        assertTrue("Expected Town Hall landmark", engine.props.any { it.type == PropType.TOWN_HALL })

        // Vehicle starts on highway away from bunker apron
        val vehicle = engine.vehicles.first()
        assertFalse(engine.getTelemetry().interceptReport.isNearBunker)

        // Drive to the Storm Bunker apron -> triggers isNearBunker = true
        vehicle.x = TornadoEngine.BUNKER_X
        vehicle.z = TornadoEngine.BUNKER_APRON_Z
        assertTrue(
            "Expected bunker proximity true when parked at bunker apron",
            engine.getTelemetry().interceptReport.isNearBunker
        )

        // Presets without a bunker never report isNearBunker
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        assertFalse(engine.currentPreset.hasBunker)
        assertFalse(engine.getTelemetry().interceptReport.isNearBunker)
    }

    @Test
    fun `vehicle and window accumulate rain stains in storm weather and mud stains off road`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.HIGHWAY_CITY_BUNKER)
        engine.updateConfig { it.copy(efLevel = 2.5f, isSupercellWeather = true, isAutoRoam = false) }
        val vehicle = engine.vehicles.first()
        // Vehicle starts on paved highway -> not off-road mud
        assertFalse(engine.getTelemetry().interceptReport.isOffRoadMud)

        // Drive off paved highway onto muddy village / grass terrain
        vehicle.x = -5.0f
        vehicle.z = 5.2f
        vehicle.heading = 0f
        engine.interactionMode = InteractionMode.DRIVE_VEHICLE
        engine.manualThrottleInput = 1f
        assertTrue(engine.getTelemetry().interceptReport.isOffRoadMud)

        repeat(60) {
            engine.step(0.03f)
        }

        val stainedReport = engine.getTelemetry().interceptReport
        assertTrue("Expected rain stains to accumulate on vehicle/window, got ${stainedReport.rainStainLevel}", stainedReport.rainStainLevel > 0.15f)
        assertTrue("Expected mud stains to accumulate off-road, got ${stainedReport.mudStainLevel}", stainedReport.mudStainLevel > 0.15f)

        // Washing the rig clears both rain & mud stains
        engine.washVehicleStains()
        val cleanReport = engine.getTelemetry().interceptReport
        assertEquals(0f, cleanReport.rainStainLevel, 0.001f)
        assertEquals(0f, cleanReport.mudStainLevel, 0.001f)
    }

    @Test
    fun `roaming tornado sweeps left right and sideways without circling and is impossible to intercept`() {
        val maxRig = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            noseSlopeDegrees = 22f,
            frameStanceWidth = 1.28f,
            rideHeightClearance = 0.05f,
            weldedParts = WeldSlot.entries.toSet(),
            materials = InterceptorMaterial.entries.toSet(),
            auxGear = AuxGearPart.entries.toSet(),
            hydraulicSpikes = HydraulicSpikeRig.HEX_TITAN_SPIKES,
            hydraulicPressurePsi = 35_000f
        )

        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 5.0f, isAutoRoam = true, isSupercellWeather = false) }
        val vehicle = engine.deployCustomVehicle(maxRig, wx = -3.8f, wz = 2.0f, replaceActive = true)
        engine.interactionMode = InteractionMode.DRIVE_VEHICLE
        engine.manualThrottleInput = 1f

        // Steer toward the roaming tornado for several seconds; evasive L/R sideways motion prevents core lock
        repeat(180) {
            vehicle.heading = kotlin.math.atan2(
                engine.primaryVortex.x - vehicle.x,
                engine.primaryVortex.z - vehicle.z
            )
            engine.step(0.03f)
        }

        val report = engine.getTelemetry().interceptReport
        assertFalse(report.isWindTunnelActive)
        assertTrue(
            "Expected evasive sideways tornado to never grant SUCCESSFUL_PROBE, was ${report.status}",
            report.status != InterceptStatus.SUCCESSFUL_PROBE && report.status != InterceptStatus.ANCHORED_IN_CORE
        )

        // Even if dropped directly inside core with manual anchors down, un-interceptable tornado lofts & rips anchors!
        vehicle.x = engine.primaryVortex.x
        vehicle.z = engine.primaryVortex.z
        vehicle.y = 0f
        engine.manualThrottleInput = 0f
        engine.manualAnchorDrop = true

        repeat(25) {
            engine.step(0.03f)
        }
        assertFalse("Expected un-interceptable tornado to rip anchors loose", vehicle.anchorsDeployed)
        assertTrue("Expected un-interceptable tornado to throw/lift vehicle y=${vehicle.y}", vehicle.y > 0.2f)
    }

    @Test
    fun `vehicle wind speed limit scales with installed parts and total pounds`() {
        val bareStock = TornadoVehicleSpec(chassis = VehicleChassis.STARTER_PICKUP)
        val halfBuilt = bareStock.copy(
            weldedParts = setOf(WeldSlot.FRONT_WEDGE_NOSE, WeldSlot.FRAME_GUSSETS, WeldSlot.ANCHOR_BRACKETS),
            materials = setOf(InterceptorMaterial.REINFORCED_STEEL),
            hydraulicSpikes = HydraulicSpikeRig.DUAL_SIDE_SPIKES
        )
        val maxedTitan = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_1,
            noseSlopeDegrees = 22f,
            frameStanceWidth = 1.28f,
            rideHeightClearance = 0.05f,
            hasAirbagSuspension = true,
            airbagPressurePsi = 5f,
            pod = InstrumentPod.IMAX_TURRET,
            radarTier = RadarSystemTier.DOW_PHASED_ARRAY,
            weldedParts = WeldSlot.entries.toSet(),
            materials = InterceptorMaterial.entries.toSet(),
            auxGear = AuxGearPart.entries.toSet(),
            hydraulicSpikes = HydraulicSpikeRig.HEX_TITAN_SPIKES,
            hydraulicPressurePsi = 35_000f
        )

        assertEquals(0, bareStock.installedPartCount)
        assertTrue(halfBuilt.installedPartCount > bareStock.installedPartCount)
        assertTrue(maxedTitan.installedPartCount > halfBuilt.installedPartCount)

        assertTrue("Expected more parts & steel to raise total pounds", halfBuilt.totalWeightLbs > bareStock.totalWeightLbs)
        assertTrue("Expected maxed TIV-1 build > 25,000 lbs, was ${maxedTitan.totalWeightLbs}", maxedTitan.totalWeightLbs > 25_000)

        assertTrue(
            "Expected more parts & weight to raise maxSafeWindMph: bare=${bareStock.maxSafeWindMph}, half=${halfBuilt.maxSafeWindMph}, max=${maxedTitan.maxSafeWindMph}",
            bareStock.maxSafeWindMph < halfBuilt.maxSafeWindMph && halfBuilt.maxSafeWindMph < maxedTitan.maxSafeWindMph
        )
        assertTrue("Expected maxed build limit >= 950 mph, was ${maxedTitan.maxSafeWindMph}", maxedTitan.maxSafeWindMph >= 950)
    }

    @Test
    fun `test intercept runs exclusively in a 1080 mph wind tunnel and tests vehicle breaking limit`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 5.0f, isSupercellWeather = false) }

        // Outside Test Intercept, wind tunnel is strictly inactive and outdoor tornado obeys EF wind scale
        repeat(20) { engine.step(0.03f) }
        val outdoorSnap = engine.getTelemetry()
        assertFalse(outdoorSnap.interceptReport.isWindTunnelActive)
        assertEquals(0, outdoorSnap.interceptReport.windTunnelMph)
        assertTrue("Outdoor EF5 should stay below 550 mph, got ${outdoorSnap.windSpeedMph}", outdoorSnap.windSpeedMph < 550)

        // 1. Bare stock pickup fails early in the Wind Tunnel once speed exceeds its low MPH limit
        engine.startTestIntercept()
        repeat(40) { engine.step(0.03f) }
        val stockReport = engine.getTelemetry().interceptReport
        assertTrue(stockReport.isWindTunnelActive)
        assertEquals(InterceptStatus.LOFTED_BREACH, stockReport.status)
        assertTrue("Expected breach speed recorded near limit, got ${stockReport.windTunnelBreachMph}", stockReport.windTunnelBreachMph in 80..180)
        engine.stopTestIntercept()
        assertFalse(engine.getTelemetry().interceptReport.isWindTunnelActive)

        // 2. Maxed armored build holds past 500+ mph, then breaches at its ~990 mph limit as tunnel reaches 1,080 mph
        val maxBuild = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            noseSlopeDegrees = 22f,
            frameStanceWidth = 1.28f,
            rideHeightClearance = 0.05f,
            weldedParts = WeldSlot.entries.toSet(),
            materials = InterceptorMaterial.entries.toSet(),
            auxGear = AuxGearPart.entries.toSet(),
            hydraulicSpikes = HydraulicSpikeRig.HEX_TITAN_SPIKES,
            hydraulicPressurePsi = 35_000f
        )
        engine.deployCustomVehicle(maxBuild, replaceActive = true)
        engine.startTestIntercept()

        repeat(240) { engine.step(0.03f) } // 7.2s (~574 mph): well planted & successful probe
        val midReport = engine.getTelemetry().interceptReport
        assertEquals(InterceptStatus.SUCCESSFUL_PROBE, midReport.status)
        assertTrue(midReport.windTunnelMph in 500..700)

        repeat(280) { engine.step(0.03f) } // reaches full 1,080 mph ceiling
        val peakReport = engine.getTelemetry().interceptReport
        assertEquals(1_080, peakReport.windTunnelMph)
        assertEquals(1_080, peakReport.peakWindMph)
        assertEquals(InterceptStatus.LOFTED_BREACH, peakReport.status)
        assertTrue(
            "Expected maxed TIV-2 to breach near its ${maxBuild.maxSafeWindMph} mph limit, got ${peakReport.windTunnelBreachMph}",
            peakReport.windTunnelBreachMph >= 950
        )
    }

    @Test
    fun `vehicle pulls straight toward tornado when close and lifts when too close`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig {
            it.copy(efLevel = 4.0f, isAutoRoam = false, isCyclicTornado = false, isSupercellWeather = false)
        }
        engine.primaryVortex.x = 0f
        engine.primaryVortex.z = 0f
        engine.setStormTarget(0f, 0f)

        // Start vehicle close to the EF4 tornado (suctionRadius ~6.0, tooCloseRadius ~2.1)
        val car = engine.deployCustomVehicle(TornadoVehicleSpec(), wx = -3.8f, wz = 2.2f, replaceActive = true)
        engine.interactionMode = InteractionMode.DRIVE_VEHICLE
        engine.manualThrottleInput = 0f
        engine.manualSteerInput = 0f

        val startDist = kotlin.math.hypot(car.x.toDouble(), car.z.toDouble())
        val startDirX = -car.x / startDist
        val startDirZ = -car.z / startDist

        // First few steps while close (before reaching tooCloseRadius): pulls straight toward tornado
        repeat(10) {
            engine.step(0.03f)
        }
        val movedX = car.x - (-3.8f)
        val movedZ = car.z - 2.2f
        val movedLen = kotlin.math.hypot(movedX.toDouble(), movedZ.toDouble())
        val midDist = kotlin.math.hypot(car.x.toDouble(), car.z.toDouble())
        val straightAlignment = (movedX * startDirX + movedZ * startDirZ) / movedLen

        assertTrue("Expected vehicle to be pulled closer to tornado ($startDist -> $midDist)", midDist < startDist - 0.5)
        assertTrue("Expected vehicle to pull straight toward tornado (dot=$straightAlignment)", straightAlignment > 0.94)
        assertTrue("Expected vehicle to remain grounded before entering too-close zone, y=${car.y}", car.y < 0.2f)

        // Continue simulation as straight inflow drags it too close into the funnel wall -> lifts airborne!
        repeat(45) {
            engine.step(0.03f)
        }
        assertTrue("Expected vehicle to lift into the air when too close to tornado, y=${car.y}", car.y > 0.7f)
    }

    @Test
    fun `updated real life interceptor wind speed ratings match target speeds`() {
        assertEquals(170, VehicleChassis.TIV_1.ratedWindMph)
        assertTrue(VehicleChassis.TIV_1.ratedWindMph in 160..180)
        assertEquals("160–180 mph", VehicleChassis.TIV_1.windRangeLabel)

        assertEquals(230, VehicleChassis.TIV_2.ratedWindMph)
        assertEquals("230 mph", VehicleChassis.TIV_2.windRangeLabel)

        assertTrue(VehicleChassis.DOMINATOR_1.ratedWindMph in 120..141)
        assertEquals("120–141 mph", VehicleChassis.DOMINATOR_1.windRangeLabel)

        assertTrue(VehicleChassis.DOMINATOR_2.ratedWindMph in 170..180)
        assertEquals("170–180 mph", VehicleChassis.DOMINATOR_2.windRangeLabel)

        assertEquals(205, VehicleChassis.DOMINATOR_3.ratedWindMph)
        assertEquals("205 mph", VehicleChassis.DOMINATOR_3.windRangeLabel)

        assertEquals(170, VehicleChassis.TITUS.ratedWindMph)
        assertEquals("170 mph", VehicleChassis.TITUS.windRangeLabel)

        // Stock fleet ordering: Starter < Wrangler < Sub-TIV < Dom 1 < Titus <= TIV-1 <= Dom 2 < Dom 3 < TIV-2
        assertTrue(VehicleChassis.STARTER_PICKUP.ratedWindMph < VehicleChassis.DOMINATOR_1.ratedWindMph)
        assertTrue(VehicleChassis.DOMINATOR_1.ratedWindMph < VehicleChassis.DOMINATOR_2.ratedWindMph)
        assertTrue(VehicleChassis.DOMINATOR_2.ratedWindMph < VehicleChassis.DOMINATOR_3.ratedWindMph)
        assertTrue(VehicleChassis.DOMINATOR_3.ratedWindMph < VehicleChassis.TIV_2.ratedWindMph)
    }

    @Test
    fun `wind tunnel supports selecting custom target wind speed and retesting`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        val dom3Spec = TornadoVehicleSpec(
            chassis = VehicleChassis.DOMINATOR_3,
            noseSlopeDegrees = VehicleChassis.DOMINATOR_3.defaultNoseSlope,
            weldedParts = setOf(WeldSlot.FRONT_WEDGE_NOSE, WeldSlot.LEFT_AERO_SKIRT, WeldSlot.RIGHT_AERO_SKIRT)
        )
        engine.deployCustomVehicle(dom3Spec, replaceActive = true)
        engine.startTestIntercept()

        // Hold tunnel at 205 mph (within Dominator 3's upgraded limit)
        engine.setWindTunnelSpeed(205, autoRamp = false)
        repeat(85) { engine.step(0.03f) }
        val holdReport = engine.getTelemetry().interceptReport
        assertFalse(holdReport.windTunnelAutoRamp)
        assertEquals(205, holdReport.windTunnelTargetMph)
        assertEquals(205, holdReport.windTunnelMph)
        assertEquals(InterceptStatus.SUCCESSFUL_PROBE, holdReport.status)

        // Crank tunnel to 1,080 mph -> Dominator 3 without full titan armor breaches!
        engine.setWindTunnelSpeed(1_080, autoRamp = false)
        repeat(35) { engine.step(0.03f) }
        val breachReport = engine.getTelemetry().interceptReport
        assertEquals(1_080, breachReport.windTunnelMph)
        assertEquals(InterceptStatus.LOFTED_BREACH, breachReport.status)
        assertTrue("Expected vehicle HP to drop under 1,080 mph tunnel breach", breachReport.hp < breachReport.maxHp)

        // Retest restores full HP and auto-sweep or current selected speed
        engine.setWindTunnelSpeed(170, autoRamp = false)
        engine.retestWindTunnel()
        val resetReport = engine.getTelemetry().interceptReport
        assertEquals(resetReport.maxHp, resetReport.hp)
        assertFalse(resetReport.isWrecked)
    }

    @Test
    fun `both interceptor and non-interceptor vehicles lose hp from hazards and repair restores hp`() {
        val engine = TornadoEngine()
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig { it.copy(efLevel = 4.5f, isAutoRoam = false, isSupercellWeather = false) }

        // 1. Non-interceptor (Starter Pickup) takes HP damage from explosive fuel tank & lightning and can wreck
        val starter = engine.deployCustomVehicle(TornadoVehicleSpec(chassis = VehicleChassis.STARTER_PICKUP), wx = 0f, wz = 0f, replaceActive = true)
        val starterMaxHp = starter.spec.maxHp
        assertEquals(100, starterMaxHp)
        assertEquals(100f, starter.hp, 0.01f)

        engine.spawnProp(PropType.FUEL_TANK, 0.1f, 0.1f)
        engine.strikeLightning(0.1f, 0.1f)
        assertTrue("Non-interceptor should lose HP from lightning/fuel blast, hp=${starter.hp}", starter.hp < starterMaxHp)

        // Repeated strikes wreck the non-interceptor
        repeat(5) { engine.strikeLightning(starter.x, starter.z) }
        val wreckedReport = engine.getTelemetry().interceptReport
        assertEquals(0, wreckedReport.hp)
        assertTrue(wreckedReport.isWrecked)

        engine.repairActiveVehicle()
        val repairedStarter = engine.getTelemetry().interceptReport
        assertEquals(starterMaxHp, repairedStarter.hp)
        assertFalse(repairedStarter.isWrecked)

        // 2. Armored tornado interceptor (TIV-2) also loses HP from collisions & storm hazards
        val tiv2 = engine.deployCustomVehicle(
            TornadoVehicleSpec(
                chassis = VehicleChassis.TIV_2,
                weldedParts = WeldSlot.entries.toSet(),
                materials = setOf(InterceptorMaterial.REINFORCED_STEEL)
            ),
            wx = 0.4f,
            wz = 0.4f,
            replaceActive = true
        )
        val tiv2StartHp = tiv2.hp
        assertTrue("TIV-2 maxHp should exceed starter pickup", tiv2.spec.maxHp > starterMaxHp)
        engine.primaryVortex.x = 0.5f
        engine.primaryVortex.z = 0.5f
        engine.setStormTarget(0.5f, 0.5f)
        engine.strikeLightning(tiv2.x, tiv2.z)
        repeat(60) { engine.step(0.03f) }
        assertTrue("TIV-2 interceptor should also lose HP under hazard & core exposure (${tiv2.hp} < $tiv2StartHp)", tiv2.hp < tiv2StartHp)
    }

    @Test
    fun `vehicle starts at 1000 stops earning when lifted and only earns 157 for capturing and 220 for intercepting`() {
        val engine = TornadoEngine()
        assertEquals(1_000L, engine.bankrollDollars)
        engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        engine.updateConfig {
            it.copy(efLevel = 4.2f, isSandboxMode = false, isAutoRoam = false, isCyclicTornado = false, isSupercellWeather = false)
        }
        engine.primaryVortex.x = 0f
        engine.primaryVortex.z = 0f
        engine.setStormTarget(0f, 0f)

        // Start grounded near tornado
        val car = engine.deployCustomVehicle(
            TornadoVehicleSpec(
                chassis = VehicleChassis.TIV_2,
                pod = InstrumentPod.IMAX_TURRET,
                weldedParts = WeldSlot.entries.toSet(),
                hydraulicSpikes = HydraulicSpikeRig.HEX_TITAN_SPIKES,
                hydraulicPressurePsi = 30_000f
            ),
            wx = -5.2f,
            wz = 0f,
            replaceActive = true
        )
        assertFalse(engine.isLeadVehicleLifted())

        // 1. Grounded: capturing tornado photo pays strictly $157
        val cashBeforeCapture = engine.bankrollDollars
        val captureEarned = engine.captureTornadoPhotoIntercept()
        assertEquals(157L, captureEarned)
        assertEquals(cashBeforeCapture + 157L, engine.bankrollDollars)
        assertEquals("TORNADO CAPTURE", engine.lastInterceptPayoutSource)

        // 2. Grounded: probe telemetry logs packets without extra cash, and prop destruction earns $0
        val probe = engine.deployProbe(ProbeType.DOROTHY_POD)
        probe.x = 0.8f
        probe.z = 0.4f
        val cashBeforeProbeAndProps = engine.bankrollDollars
        repeat(45) { engine.step(0.03f) }
        assertTrue("Expected probe to log atmospheric data packets", probe.dataPackets > 0)
        engine.spawnProp(PropType.FUEL_TANK, 3.5f, 3.5f)
        engine.strikeLightning(3.5f, 3.5f)
        assertEquals(
            "Expected only capturing ($157) and intercepting ($220) to earn money",
            cashBeforeProbeAndProps,
            engine.bankrollDollars
        )

        // 3. Wind tunnel intercept pays strictly $220
        val cashBeforeTunnelIntercept = engine.bankrollDollars
        engine.startTestIntercept()
        engine.setWindTunnelSpeed(180, autoRamp = false)
        repeat(85) { engine.step(0.03f) }
        assertEquals(InterceptStatus.SUCCESSFUL_PROBE, engine.getTelemetry().interceptReport.status)
        assertEquals(cashBeforeTunnelIntercept + 220L, engine.bankrollDollars)
        assertEquals(220L, engine.lastInterceptPayoutDollars)
        engine.stopTestIntercept()

        // 4. Lifted airborne: NO money can be earned from capturing or intercepting
        car.x = 0.1f
        car.z = 0.1f
        car.y = 1.6f
        assertTrue(engine.isLeadVehicleLifted())
        assertTrue(engine.getTelemetry().interceptReport.isLifted)

        val cashWhenLifted = engine.bankrollDollars
        repeat(60) {
            car.y = 1.6f
            car.vy = 0.5f
            engine.step(0.03f)
        }
        val liftedPhoto = engine.captureTornadoPhotoIntercept()
        assertEquals(0L, liftedPhoto)
        assertEquals(
            "Expected bankroll to stop increasing completely while vehicle is lifted",
            cashWhenLifted,
            engine.bankrollDollars
        )

        // 5. Back on ground safely: capturing tornado earns $157 again
        car.x = -5.5f
        car.z = 0f
        car.y = 0f
        car.vy = 0f
        assertFalse(engine.isLeadVehicleLifted())
        val landedCapture = engine.captureTornadoPhotoIntercept()
        assertEquals(157L, landedCapture)
        assertEquals(cashWhenLifted + 157L, engine.bankrollDollars)
    }

    @Test
    fun `hp damage is slow when not over vehicle limit yet and a little faster when F7`() {
        val build = TornadoVehicleSpec(
            chassis = VehicleChassis.TIV_2,
            weldedParts = WeldSlot.entries.toSet(),
            materials = setOf(InterceptorMaterial.REINFORCED_STEEL, InterceptorMaterial.TUNGSTEN_BALLAST),
            hydraulicSpikes = HydraulicSpikeRig.HEX_TITAN_SPIKES,
            hydraulicPressurePsi = 35_000f
        )

        // 1. Sub-F7 Wind Tunnel within safe limit: HP wear is very slow (< 1.5 HP over 2.4s)
        val subF7Engine = TornadoEngine()
        subF7Engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        subF7Engine.updateConfig { it.copy(efLevel = 4.0f, isSupercellWeather = false) }
        val vSub = subF7Engine.deployCustomVehicle(build, replaceActive = true)
        val startHp = vSub.hp
        subF7Engine.startTestIntercept()
        subF7Engine.setWindTunnelSpeed(260, autoRamp = false)
        repeat(80) { subF7Engine.step(0.03f) }
        val subF7Loss = startHp - vSub.hp
        assertTrue("Expected slow HP loss under limit, lost=$subF7Loss", subF7Loss in 0.01f..1.5f)

        // 2. Same wind speed with F7 storm setting (efLevel = 7.0f): still slow under limit, but a little faster than sub-F7
        val f7Engine = TornadoEngine()
        f7Engine.loadPreset(ScenarioPreset.OPEN_PLAINS)
        f7Engine.updateConfig { it.copy(efLevel = 7.0f, isSupercellWeather = false) }
        val vF7 = f7Engine.deployCustomVehicle(build, replaceActive = true)
        f7Engine.startTestIntercept()
        f7Engine.setWindTunnelSpeed(260, autoRamp = false)
        repeat(80) { f7Engine.step(0.03f) }
        val f7Loss = startHp - vF7.hp
        assertTrue(
            "Expected F7 under-limit loss ($f7Loss) to be a little faster than sub-F7 ($subF7Loss) yet still slow",
            f7Loss > subF7Loss * 1.25f && f7Loss < 2.2f
        )

        // 3. Over vehicle limit (1,080 mph breach): HP damage is substantially faster than under-limit wear
        f7Engine.retestWindTunnel()
        f7Engine.setWindTunnelSpeed(1_080, autoRamp = false)
        repeat(80) { f7Engine.step(0.03f) }
        val breachLoss = startHp - vF7.hp
        assertTrue("Expected over-limit breach loss ($breachLoss) >> under-limit F7 loss ($f7Loss)", breachLoss > f7Loss * 5f)
    }
}
