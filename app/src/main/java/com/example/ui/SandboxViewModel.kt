package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.InCabMusicPlayer
import com.example.audio.MusicPlayerUiState
import com.example.audio.PurchaseSoundPlayer
import com.example.billing.PremiumBillingManager
import com.example.billing.PremiumBillingUiState
import com.example.simulation.AeroProfileAnalyzer
import com.example.simulation.AeroSourceMode
import com.example.simulation.AuxGearPart
import com.example.simulation.CameraBasis
import com.example.simulation.CameraOpticsMode
import com.example.simulation.DashLedPalette
import com.example.simulation.DashboardTheme
import com.example.simulation.GARAGE_SLOT_COUNT
import com.example.simulation.GarageSlotStorage
import com.example.simulation.HydraulicSpikeRig
import com.example.simulation.InstrumentPod
import com.example.simulation.InteractionMode
import com.example.simulation.InterceptorMaterial
import com.example.simulation.NightVisionPalette
import com.example.simulation.PhoneMessage
import com.example.simulation.ProbeType
import com.example.simulation.ProfilePoint
import com.example.simulation.PropType
import com.example.simulation.RadarMode
import com.example.simulation.RadarSystemTier
import com.example.simulation.SavedGarageSlot
import com.example.simulation.ScenarioPreset
import com.example.simulation.SteeringWheelStyle
import com.example.simulation.StormCaptureEntry
import com.example.simulation.TelemetrySnapshot
import com.example.simulation.TornadoEngine
import com.example.simulation.TornadoVehicleSpec
import com.example.simulation.VehicleChassis
import com.example.simulation.VehicleLivery
import com.example.simulation.WeldSlot
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SandboxViewModel(application: Application) : AndroidViewModel(application) {

    val engine = TornadoEngine()
    private val inCabMusicPlayer = InCabMusicPlayer()
    val musicState: StateFlow<MusicPlayerUiState> = inCabMusicPlayer.state
    private val purchaseSoundPlayer = PurchaseSoundPlayer()
    private val premiumBillingManager = PremiumBillingManager(application) {
        onPremiumPurchaseUnlocked()
    }
    val billingState: StateFlow<PremiumBillingUiState> = premiumBillingManager.state

    private val _telemetry = MutableStateFlow(engine.getTelemetry())
    val telemetry: StateFlow<TelemetrySnapshot> = _telemetry.asStateFlow()

    private val _isMainMenuOpen = MutableStateFlow(true)
    val isMainMenuOpen: StateFlow<Boolean> = _isMainMenuOpen.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _isMoreMenuOpen = MutableStateFlow(false)
    val isMoreMenuOpen: StateFlow<Boolean> = _isMoreMenuOpen.asStateFlow()

    private val _isPremiumDialogOpen = MutableStateFlow(false)
    val isPremiumDialogOpen: StateFlow<Boolean> = _isPremiumDialogOpen.asStateFlow()

    private val _purchaseSoundEnabled = MutableStateFlow(true)
    val purchaseSoundEnabled: StateFlow<Boolean> = _purchaseSoundEnabled.asStateFlow()

    private val _isStormLabOpen = MutableStateFlow(false)
    val isStormLabOpen: StateFlow<Boolean> = _isStormLabOpen.asStateFlow()

    private val _isPresetsOpen = MutableStateFlow(false)
    val isPresetsOpen: StateFlow<Boolean> = _isPresetsOpen.asStateFlow()

    private val _isVehicleBuilderOpen = MutableStateFlow(false)
    val isVehicleBuilderOpen: StateFlow<Boolean> = _isVehicleBuilderOpen.asStateFlow()

    private val _isCustomRatingOpen = MutableStateFlow(false)
    val isCustomRatingOpen: StateFlow<Boolean> = _isCustomRatingOpen.asStateFlow()

    private val _isChaserPhoneOpen = MutableStateFlow(false)
    val isChaserPhoneOpen: StateFlow<Boolean> = _isChaserPhoneOpen.asStateFlow()

    private val _isDriverCustomOpen = MutableStateFlow(false)
    val isDriverCustomOpen: StateFlow<Boolean> = _isDriverCustomOpen.asStateFlow()

    private val _isRadarConsoleOpen = MutableStateFlow(false)
    val isRadarConsoleOpen: StateFlow<Boolean> = _isRadarConsoleOpen.asStateFlow()

    private val _isSavedGarageOpen = MutableStateFlow(false)
    val isSavedGarageOpen: StateFlow<Boolean> = _isSavedGarageOpen.asStateFlow()

    private val garageSlotStorage = GarageSlotStorage(application)
    private val _savedGarageSlots = MutableStateFlow<List<SavedGarageSlot?>>(
        garageSlotStorage.loadSlots(GARAGE_SLOT_COUNT)
    )
    val savedGarageSlots: StateFlow<List<SavedGarageSlot?>> = _savedGarageSlots.asStateFlow()

    private val _shopAlertMessage = MutableStateFlow<String?>(null)
    val shopAlertMessage: StateFlow<String?> = _shopAlertMessage.asStateFlow()

    private val _phoneMessages = MutableStateFlow(
        listOf(
            PhoneMessage(1L, "NWS Norman", "TOR WARNING: Multi-vortex mesocyclone tightening over Green Plains Rd.", "21:10"),
            PhoneMessage(2L, "Scout-01", "Hook echo intensifying on base velocity. Drop probes ahead of RFD.", "21:12"),
            PhoneMessage(3L, "Bunker Ops", "Airbags & hydraulic spikes cleared for core intercept.", "21:14")
        )
    )
    val phoneMessages: StateFlow<List<PhoneMessage>> = _phoneMessages.asStateFlow()

    private val _phoneNotes = MutableStateFlow(
        "Storm Log:\n- Core pressure dropping fast\n- Drop airbags <=10 PSI when flaps unequipped\n- Deploy Dorothy & Rocket probes in inflow"
    )
    val phoneNotes: StateFlow<String> = _phoneNotes.asStateFlow()

    private val _capturedPhotos = MutableStateFlow<List<StormCaptureEntry>>(emptyList())
    val capturedPhotos: StateFlow<List<StormCaptureEntry>> = _capturedPhotos.asStateFlow()

    private val _uploadedPhotoBitmap = MutableStateFlow<ImageBitmap?>(null)
    val uploadedPhotoBitmap: StateFlow<ImageBitmap?> = _uploadedPhotoBitmap.asStateFlow()

    private var lastTelemetrySyncNs = 0L
    private var nextMsgId = 10L
    private var nextSnapId = 1L

    init {
        premiumBillingManager.initialize()
        engine.isPremiumUnlocked = billingState.value.isUnlocked
        setupMainMenuShowcase()
    }

    private fun setupMainMenuShowcase() {
        engine.updateConfig {
            it.copy(
                efLevel = 3.2f,
                isAutoRoam = true,
                isCyclicTornado = true,
                isSupercellWeather = true,
                isInteriorCam = false,
                isChaseCam = false
            )
        }
        engine.deployCustomVehicle(
            TornadoVehicleSpec(chassis = VehicleChassis.TIV_2, livery = com.example.simulation.VehicleLivery.STEALTH_SLATE),
            wx = -4.2f,
            wz = 2.0f,
            replaceActive = true
        )
        engine.deployCustomVehicle(
            TornadoVehicleSpec(chassis = VehicleChassis.DOMINATOR_3, livery = com.example.simulation.VehicleLivery.CRIMSON_INTERCEPT),
            wx = -1.6f,
            wz = 3.4f,
            replaceActive = false
        )
        engine.deployCustomVehicle(
            engine.currentVehicleSpec,
            wx = -5.6f,
            wz = 0.6f,
            replaceActive = false
        )
        engine.camera.distance = 11.8f
        engine.camera.pitch = 0.20f
        syncTelemetryNow()
    }

    override fun onCleared() {
        premiumBillingManager.release()
        inCabMusicPlayer.release()
        super.onCleared()
    }

    fun onFrameStep(frameTimeNanos: Long, dt: Float) {
        if (_isMainMenuOpen.value) {
            engine.orbitCamera(deltaYaw = dt * 0.14f, deltaPitch = 0f)
        }
        engine.step(dt)
        if (frameTimeNanos - lastTelemetrySyncNs >= 150_000_000L) {
            lastTelemetrySyncNs = frameTimeNanos
            _telemetry.value = engine.getTelemetry()
        }
    }

    fun syncTelemetryNow() {
        _telemetry.value = engine.getTelemetry()
    }

    fun onPlayFromMainMenu() {
        _isMainMenuOpen.value = false
        _isSettingsOpen.value = false
        _isMoreMenuOpen.value = false
        engine.deployCustomVehicle(engine.currentVehicleSpec, wx = -3.8f, wz = 2.13f, replaceActive = true)
        engine.interactionMode = InteractionMode.DRIVE_VEHICLE
        engine.resetCamera()
        engine.updateConfig { it.copy(isAutoRoam = true, isCyclicTornado = true, isInteriorCam = false, isChaseCam = true) }
        syncTelemetryNow()
    }

    fun openMainMenu() {
        if (engine.interactionMode == InteractionMode.ON_FOOT) {
            engine.enterVehicleFromFoot(useInteriorCam = false)
        }
        engine.updateConfig { it.copy(isInteriorCam = false, isChaseCam = false) }
        _isMainMenuOpen.value = true
        syncTelemetryNow()
    }

    fun openSettings(open: Boolean) {
        _isSettingsOpen.value = open
    }

    fun openMoreMenu(open: Boolean) {
        _isMoreMenuOpen.value = open
    }

    fun openPremiumDialog(open: Boolean) {
        if (open) premiumBillingManager.clearStatusMessage()
        _isPremiumDialogOpen.value = open
    }

    fun onPurchasePremium(activity: Activity?) {
        premiumBillingManager.launchPremiumPurchase(activity)
    }

    fun onRestorePremium() {
        premiumBillingManager.queryExistingPurchases()
    }

    private fun onPremiumPurchaseUnlocked() {
        engine.isPremiumUnlocked = true
        engine.updateConfig { it.copy(isPremiumStorm = true) }
        purchaseSoundPlayer.playPremiumFanfare()
        _isPremiumDialogOpen.value = false
        syncTelemetryNow()
    }

    fun onTogglePurchaseSound() {
        val next = !_purchaseSoundEnabled.value
        _purchaseSoundEnabled.value = next
        purchaseSoundPlayer.isEnabled = next
        if (next) purchaseSoundPlayer.playPurchaseChime()
    }

    fun onEfLevelChanged(newLevel: Float) {
        val maxCap = engine.config.maxAllowedRating
        val stepped = ((newLevel.coerceIn(0f, maxCap) * 10f).roundToInt() / 10f)
        engine.updateConfig { it.copy(efLevel = stepped) }
        syncTelemetryNow()
    }

    fun onTogglePremiumStorm() {
        if (!billingState.value.isUnlocked) {
            openPremiumDialog(true)
            return
        }
        engine.updateConfig { cfg ->
            val nextPremium = !cfg.isPremiumStorm
            val clampedEf = if (nextPremium) cfg.efLevel else cfg.efLevel.coerceAtMost(7.0f)
            cfg.copy(isPremiumStorm = nextPremium, efLevel = clampedEf)
        }
        syncTelemetryNow()
    }

    fun onApplyCustomRating(rating: Float, enablePremiumIfNeeded: Boolean) {
        val unlocked = billingState.value.isUnlocked
        if (rating > 7.0f && !unlocked) {
            openPremiumDialog(true)
        }
        engine.updateConfig { cfg ->
            val nextPremium = unlocked && (cfg.isPremiumStorm || (enablePremiumIfNeeded && rating > 7.0f))
            val maxCap = if (nextPremium) 8.1f else 7.0f
            val stepped = ((rating.coerceIn(0f, maxCap) * 10f).roundToInt() / 10f)
            cfg.copy(isPremiumStorm = nextPremium, efLevel = stepped)
        }
        syncTelemetryNow()
    }

    fun openCustomRating(open: Boolean) {
        _isCustomRatingOpen.value = open
    }

    fun onModeChanged(mode: InteractionMode) {
        if (mode == InteractionMode.DRIVE_VEHICLE) {
            if (engine.vehicles.isEmpty()) {
                engine.deployCustomVehicle(engine.currentVehicleSpec)
            }
            if (engine.isTestingIntercept) {
                engine.stopTestIntercept()
            }
            engine.updateConfig { it.copy(isChaseCam = true) }
        } else if (mode == InteractionMode.ON_FOOT) {
            engine.exitVehicleOnFoot()
            syncTelemetryNow()
            return
        } else if (engine.interactionMode == InteractionMode.DRIVE_VEHICLE ||
            engine.interactionMode == InteractionMode.ON_FOOT
        ) {
            engine.manualSteerInput = 0f
            engine.manualThrottleInput = 0f
            engine.personMoveForward = 0f
            engine.personMoveStrafe = 0f
            if (!engine.isTestingIntercept) {
                engine.updateConfig { it.copy(isChaseCam = false, isInteriorCam = false) }
            }
        }
        engine.interactionMode = mode
        syncTelemetryNow()
    }

    fun onExitVehicleOnFoot() {
        engine.exitVehicleOnFoot()
        syncTelemetryNow()
    }

    fun onEnterVehicleFromFoot(useInteriorCam: Boolean = false) {
        engine.enterVehicleFromFoot(useInteriorCam)
        syncTelemetryNow()
    }

    fun setOnFootMove(forward: Float, strafe: Float) {
        engine.personMoveForward = forward.coerceIn(-1f, 1f)
        engine.personMoveStrafe = strafe.coerceIn(-1f, 1f)
    }

    fun onPropSelected(propType: PropType) {
        engine.selectedPropType = propType
        engine.interactionMode = InteractionMode.BUILD_PROPS
        syncTelemetryNow()
    }

    fun onCanvasTapOrStart(screenX: Float, screenY: Float, width: Float, height: Float) {
        if (engine.interactionMode == InteractionMode.ORBIT_CAMERA ||
            engine.interactionMode == InteractionMode.DRIVE_VEHICLE ||
            engine.interactionMode == InteractionMode.ON_FOOT
        ) return
        val basis = CameraBasis.build(engine.camera, width, height)
        val (wx, wz) = basis.screenToGroundXZ(screenX, screenY)
        when (engine.interactionMode) {
            InteractionMode.STEER_STORM -> {
                if (engine.config.isAutoRoam) {
                    engine.updateConfig { it.copy(isAutoRoam = false) }
                }
                engine.setStormTarget(wx, wz)
            }
            InteractionMode.BUILD_PROPS -> {
                engine.spawnProp(engine.selectedPropType, wx, wz)
                syncTelemetryNow()
            }
            InteractionMode.LIGHTNING_STRIKE -> {
                engine.strikeLightning(wx, wz)
                syncTelemetryNow()
            }
            InteractionMode.ORBIT_CAMERA, InteractionMode.DRIVE_VEHICLE, InteractionMode.ON_FOOT -> Unit
        }
    }

    fun onCanvasDrag(screenX: Float, screenY: Float, deltaX: Float, deltaY: Float, width: Float, height: Float) {
        if (engine.interactionMode == InteractionMode.ON_FOOT) {
            engine.lookOnFoot(deltaYaw = -deltaX * 0.0055f, deltaPitch = deltaY * 0.0038f)
            return
        }
        if (engine.interactionMode == InteractionMode.ORBIT_CAMERA) {
            engine.orbitCamera(deltaYaw = -deltaX * 0.0065f, deltaPitch = deltaY * 0.0055f)
            return
        }
        if (engine.interactionMode == InteractionMode.DRIVE_VEHICLE) {
            // Allow subtle camera look-around while driving
            engine.orbitCamera(deltaYaw = -deltaX * 0.0045f, deltaPitch = deltaY * 0.004f)
            return
        }
        if (engine.interactionMode == InteractionMode.STEER_STORM) {
            val basis = CameraBasis.build(engine.camera, width, height)
            val (wx, wz) = basis.screenToGroundXZ(screenX, screenY)
            engine.setStormTarget(wx, wz)
        }
    }

    fun onPinchZoom(zoomFactor: Float) {
        engine.zoomCamera(zoomFactor)
    }

    fun onOrbitStep(deltaYaw: Float, deltaPitch: Float) {
        engine.orbitCamera(deltaYaw, deltaPitch)
    }

    fun onResetCamera() {
        engine.resetCamera()
        engine.updateConfig { it.copy(isChaseCam = false, isInteriorCam = false) }
        syncTelemetryNow()
    }

    fun onToggleChaseCam() {
        engine.updateConfig { it.copy(isChaseCam = !it.isChaseCam, isInteriorCam = false) }
        syncTelemetryNow()
    }

    fun onToggleInteriorCam() {
        if (engine.vehicles.isEmpty()) {
            engine.deployCustomVehicle(engine.currentVehicleSpec)
        }
        val nextInterior = !engine.config.isInteriorCam
        if (nextInterior) {
            if (engine.interactionMode != InteractionMode.DRIVE_VEHICLE && !engine.isTestingIntercept) {
                engine.interactionMode = InteractionMode.DRIVE_VEHICLE
            }
            engine.updateConfig { it.copy(isInteriorCam = true, isChaseCam = true) }
        } else {
            engine.updateConfig { it.copy(isInteriorCam = false) }
        }
        syncTelemetryNow()
    }

    fun onToggleWipers() {
        engine.updateConfig { it.copy(wipersEnabled = !it.wipersEnabled) }
        syncTelemetryNow()
    }

    fun onWashVehicle() {
        engine.washVehicleStains()
        syncTelemetryNow()
    }

    fun setDriveSteer(steer: Float) {
        engine.manualSteerInput = steer.coerceIn(-1f, 1f)
    }

    fun setDriveThrottle(throttle: Float) {
        engine.manualThrottleInput = throttle.coerceIn(-1f, 1f)
    }

    fun onToggleManualAnchor() {
        engine.manualAnchorDrop = !engine.manualAnchorDrop
        syncTelemetryNow()
    }

    fun onSuctionPulse() {
        engine.triggerSuctionPulse()
        syncTelemetryNow()
    }

    fun onReleaseDebris() {
        engine.releaseAirborneDebris()
        syncTelemetryNow()
    }

    fun onSpawnWave() {
        engine.spawnWave()
        syncTelemetryNow()
    }

    fun onClearMap() {
        engine.loadPreset(ScenarioPreset.STORM_PLAINS)
        syncTelemetryNow()
    }

    fun onPresetSelected(preset: ScenarioPreset) {
        engine.loadPreset(preset)
        _isPresetsOpen.value = false
        syncTelemetryNow()
    }

    // --- Aerodynamic Frame, Custom Drawing, Photo Upload & Welding ---

    fun onRepairVehicle() {
        engine.repairActiveVehicle()
        syncTelemetryNow()
    }

    fun onTestInterceptClicked() {
        if (engine.isTestingIntercept) {
            engine.stopTestIntercept()
        } else {
            engine.startTestIntercept()
        }
        syncTelemetryNow()
    }

    fun onSetWindTunnelSpeed(targetMph: Int, autoRamp: Boolean) {
        engine.setWindTunnelSpeed(targetMph, autoRamp)
        syncTelemetryNow()
    }

    fun onRetestWindTunnel() {
        engine.retestWindTunnel()
        syncTelemetryNow()
    }

    fun openSavedGarage(open: Boolean) {
        if (open) _shopAlertMessage.value = null
        _isSavedGarageOpen.value = open
    }

    fun onSaveVehicleToSlot(slotNumber: Int, customName: String) {
        val idx = (slotNumber - 1).coerceIn(0, GARAGE_SLOT_COUNT - 1)
        val spec = engine.currentVehicleSpec
        val cleanedName = customName.trim().ifEmpty { "${spec.chassis.title} #${idx + 1}" }
        val updated = _savedGarageSlots.value.toMutableList()
        while (updated.size < GARAGE_SLOT_COUNT) updated.add(null)
        updated[idx] = SavedGarageSlot(
            slotNumber = idx + 1,
            name = cleanedName,
            spec = spec,
            savedAtMillis = System.currentTimeMillis()
        )
        _savedGarageSlots.value = updated
        garageSlotStorage.saveSlots(updated)
        purchaseSoundPlayer.playPurchaseChime()
        _shopAlertMessage.value = null
    }

    fun onRenameGarageSlot(slotNumber: Int, newName: String) {
        val idx = (slotNumber - 1).coerceIn(0, GARAGE_SLOT_COUNT - 1)
        val existing = _savedGarageSlots.value.getOrNull(idx) ?: return
        val cleaned = newName.trim().ifEmpty { "${existing.spec.chassis.title} #${idx + 1}" }
        val updated = _savedGarageSlots.value.toMutableList()
        updated[idx] = existing.copy(name = cleaned)
        _savedGarageSlots.value = updated
        garageSlotStorage.saveSlots(updated)
    }

    fun onReleaseGarageSlot(slotNumber: Int) {
        val idx = (slotNumber - 1).coerceIn(0, GARAGE_SLOT_COUNT - 1)
        val slot = _savedGarageSlots.value.getOrNull(idx) ?: return
        val err = engine.tryPurchaseVehicleSpec(slot.spec)
        if (err != null) {
            _shopAlertMessage.value = err
            return
        }
        _shopAlertMessage.value = null
        val lead = engine.vehicles.lastOrNull()
        val spawnX = if (engine.currentPreset.hasBunker) TornadoEngine.BUNKER_X else (lead?.x ?: -3.8f)
        val spawnZ = if (engine.currentPreset.hasBunker) TornadoEngine.BUNKER_APRON_Z else (lead?.z ?: 2.13f)
        engine.deployCustomVehicle(
            spec = slot.spec,
            wx = spawnX,
            wz = spawnZ,
            replaceActive = true
        )
        _isSavedGarageOpen.value = false
        _isVehicleBuilderOpen.value = false
        if (engine.isTestingIntercept) engine.stopTestIntercept()
        engine.interactionMode = InteractionMode.DRIVE_VEHICLE
        engine.updateConfig { it.copy(isChaseCam = true, isInteriorCam = false) }
        if (engine.camera.pitch < 0.14f) {
            engine.camera.pitch = 0.22f
            engine.camera.distance = 10.5f
        }
        purchaseSoundPlayer.playPurchaseChime()
        syncTelemetryNow()
    }

    fun onClearGarageSlot(slotNumber: Int) {
        val idx = (slotNumber - 1).coerceIn(0, GARAGE_SLOT_COUNT - 1)
        val updated = _savedGarageSlots.value.toMutableList()
        if (idx < updated.size) {
            updated[idx] = null
            _savedGarageSlots.value = updated
            garageSlotStorage.saveSlots(updated)
        }
    }

    fun onUpdateVehicleSpec(transform: (TornadoVehicleSpec) -> TornadoVehicleSpec) {
        val previousCost = engine.currentVehicleSpec.totalBuildCostDollars
        val updated = transform(engine.currentVehicleSpec)
        val err = engine.tryPurchaseVehicleSpec(updated)
        if (err != null) {
            _shopAlertMessage.value = err
        } else {
            _shopAlertMessage.value = null
            if (updated.totalBuildCostDollars > previousCost) {
                purchaseSoundPlayer.playPurchaseChime()
            }
            syncTelemetryNow()
        }
    }

    fun dismissShopAlert() {
        _shopAlertMessage.value = null
    }

    fun onSelectChassis(chassis: VehicleChassis) = onUpdateVehicleSpec { spec ->
        spec.copy(
            chassis = chassis,
            livery = chassis.defaultLivery,
            noseSlopeDegrees = if (spec.aeroSourceMode == AeroSourceMode.PRESET_FRAME) {
                chassis.defaultNoseSlope
            } else {
                spec.noseSlopeDegrees
            }
        )
    }
    fun onSelectPod(pod: InstrumentPod) = onUpdateVehicleSpec { it.copy(pod = pod) }
    fun onSelectRadarTier(tier: RadarSystemTier) = onUpdateVehicleSpec { it.copy(radarTier = tier) }

    fun openRadarConsole(open: Boolean) {
        _isRadarConsoleOpen.value = open
    }

    fun onSelectRadarMode(mode: RadarMode) {
        if (engine.setRadarMode(mode)) {
            _shopAlertMessage.value = null
            syncTelemetryNow()
        } else {
            val neededTier = if (mode == RadarMode.VELOCITY) RadarSystemTier.MOBILE_DOPPLER else RadarSystemTier.DOW_PHASED_ARRAY
            _shopAlertMessage.value = "${mode.shortLabel} requires ${neededTier.title} ($${neededTier.dollarCost})"
        }
    }

    fun onCycleRadarRange() {
        engine.cycleRadarRange()
        syncTelemetryNow()
    }

    fun onSelectLivery(livery: VehicleLivery) = onUpdateVehicleSpec { it.copy(livery = livery) }
    fun onNoseSlopeChanged(deg: Float) = onUpdateVehicleSpec {
        it.copy(aeroSourceMode = AeroSourceMode.PRESET_FRAME, noseSlopeDegrees = deg.coerceIn(20f, 75f))
    }
    fun onStanceWidthChanged(w: Float) = onUpdateVehicleSpec { it.copy(frameStanceWidth = w.coerceIn(0.85f, 1.30f)) }
    fun onRideHeightChanged(c: Float) = onUpdateVehicleSpec { it.copy(rideHeightClearance = c.coerceIn(0.05f, 0.38f)) }

    fun onSelectAeroSourceMode(mode: AeroSourceMode) {
        onUpdateVehicleSpec { spec ->
            val profile = if (mode == AeroSourceMode.DRAWN_SILHOUETTE && spec.customProfile.isEmpty()) {
                AeroProfileAnalyzer.defaultWedgeProfile()
            } else {
                spec.customProfile
            }
            spec.copy(aeroSourceMode = mode, customProfile = profile)
        }
    }

    fun onDrawnAeroStroke(rawPoints: List<ProfilePoint>) {
        val resampled = AeroProfileAnalyzer.resampleDrawnPoints(rawPoints)
        onUpdateVehicleSpec {
            it.copy(
                aeroSourceMode = AeroSourceMode.DRAWN_SILHOUETTE,
                customProfile = resampled
            )
        }
    }

    fun onResetDrawnAero() {
        onUpdateVehicleSpec {
            it.copy(
                aeroSourceMode = AeroSourceMode.DRAWN_SILHOUETTE,
                customProfile = AeroProfileAnalyzer.defaultWedgeProfile()
            )
        }
    }

    fun onPhotoPicked(context: Context, uri: Uri) {
        viewModelScope.launch {
            val decoded = withContext(Dispatchers.IO) {
                decodeDownsampledBitmap(context, uri, targetSize = 160)
            } ?: return@launch

            val result = withContext(Dispatchers.Default) {
                AeroProfileAnalyzer.extractFromBitmap(decoded)
            }
            _uploadedPhotoBitmap.value = decoded.asImageBitmap()
            onUpdateVehicleSpec {
                it.copy(
                    aeroSourceMode = AeroSourceMode.PHOTO_SILHOUETTE,
                    customProfile = result.profile,
                    photoLabel = "Custom Photo Aero",
                    photoPrimaryArgb = result.primaryColorArgb,
                    photoAccentArgb = result.accentColorArgb
                )
            }
        }
    }

    private fun decodeDownsampledBitmap(context: Context, uri: Uri, targetSize: Int): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > targetSize * 2 ||
                boundsOpts.outHeight / sampleSize > targetSize * 2
            ) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null
            Bitmap.createScaledBitmap(raw, targetSize, (targetSize * 0.65f).toInt().coerceAtLeast(48), true)
        } catch (_: Exception) {
            null
        }
    }

    fun onToggleWeldPart(slot: WeldSlot) {
        onUpdateVehicleSpec { spec ->
            val updated = if (spec.weldedParts.contains(slot)) {
                spec.weldedParts - slot
            } else {
                spec.weldedParts + slot
            }
            spec.copy(weldedParts = updated)
        }
    }

    fun onWeldAllParts() {
        if (engine.config.isSandboxMode) {
            onUpdateVehicleSpec { it.copy(weldedParts = WeldSlot.entries.toSet()) }
            return
        }
        val current = engine.currentVehicleSpec
        var welds = current.weldedParts
        var budget = engine.bankrollDollars
        var missed = 0
        for (slot in WeldSlot.entries) {
            if (!welds.contains(slot)) {
                if (budget >= slot.dollarCost) {
                    welds = welds + slot
                    budget -= slot.dollarCost
                } else {
                    missed++
                }
            }
        }
        onUpdateVehicleSpec { it.copy(weldedParts = welds) }
        if (missed > 0) {
            _shopAlertMessage.value = "Welded affordable parts; earn more dollars for $missed remaining slots."
        }
    }

    fun onToggleMaterial(material: InterceptorMaterial) {
        onUpdateVehicleSpec { spec ->
            val updated = if (spec.materials.contains(material)) {
                spec.materials - material
            } else {
                spec.materials + material
            }
            spec.copy(materials = updated)
        }
    }

    fun onAddAllMaterials() {
        if (engine.config.isSandboxMode) {
            onUpdateVehicleSpec { it.copy(materials = InterceptorMaterial.entries.toSet()) }
            return
        }
        val current = engine.currentVehicleSpec
        var mats = current.materials
        var budget = engine.bankrollDollars
        var missed = 0
        for (mat in InterceptorMaterial.entries) {
            if (!mats.contains(mat)) {
                if (budget >= mat.dollarCost) {
                    mats = mats + mat
                    budget -= mat.dollarCost
                } else {
                    missed++
                }
            }
        }
        onUpdateVehicleSpec { it.copy(materials = mats) }
        if (missed > 0) {
            _shopAlertMessage.value = "Installed affordable armor; earn more dollars for $missed remaining materials."
        }
    }

    fun onSelectHydraulicSpikes(rig: HydraulicSpikeRig) {
        onUpdateVehicleSpec { spec ->
            val welds = if (rig != HydraulicSpikeRig.NONE) {
                spec.weldedParts + WeldSlot.ANCHOR_BRACKETS
            } else {
                spec.weldedParts
            }
            spec.copy(hydraulicSpikes = rig, weldedParts = welds)
        }
    }

    fun onHydraulicPressureChanged(psi: Float) {
        onUpdateVehicleSpec { it.copy(hydraulicPressurePsi = psi.coerceIn(5_000f, 35_000f)) }
    }

    fun onToggleAuxGear(part: AuxGearPart) {
        val hadPart = engine.currentVehicleSpec.auxGear.contains(part)
        onUpdateVehicleSpec { spec ->
            val updated = if (spec.auxGear.contains(part)) {
                spec.auxGear - part
            } else {
                spec.auxGear + part
            }
            spec.copy(auxGear = updated)
        }
        // Auto-activate Night Vision optics if player just installed Night Vision Cam from standard view
        if (!hadPart && part == AuxGearPart.NIGHT_VISION_CAMERA &&
            engine.currentVehicleSpec.auxGear.contains(AuxGearPart.NIGHT_VISION_CAMERA) &&
            engine.config.opticsMode == CameraOpticsMode.STANDARD
        ) {
            engine.updateConfig { it.copy(opticsMode = CameraOpticsMode.NIGHT_VISION) }
            syncTelemetryNow()
        }
    }

    fun onEquipAllAuxGear() {
        if (engine.config.isSandboxMode) {
            onUpdateVehicleSpec { it.copy(auxGear = AuxGearPart.entries.toSet()) }
            return
        }
        val current = engine.currentVehicleSpec
        var gear = current.auxGear
        var budget = engine.bankrollDollars
        var missed = 0
        for (part in AuxGearPart.entries) {
            if (!gear.contains(part)) {
                if (budget >= part.dollarCost) {
                    gear = gear + part
                    budget -= part.dollarCost
                } else {
                    missed++
                }
            }
        }
        onUpdateVehicleSpec { it.copy(auxGear = gear) }
        if (missed > 0) {
            _shopAlertMessage.value = "Installed affordable gear; earn more dollars for $missed remaining parts."
        }
    }

    fun onSelectOpticsMode(mode: CameraOpticsMode) {
        engine.updateConfig { it.copy(opticsMode = mode) }
        syncTelemetryNow()
    }

    fun onCycleOpticsMode() {
        val entries = CameraOpticsMode.entries
        val next = entries[(entries.indexOf(engine.config.opticsMode) + 1) % entries.size]
        engine.updateConfig { it.copy(opticsMode = next) }
        syncTelemetryNow()
    }

    fun onSelectNvPalette(palette: NightVisionPalette) {
        engine.updateConfig {
            val mode = if (it.opticsMode == CameraOpticsMode.STANDARD || it.opticsMode == CameraOpticsMode.IMAX_CINEMA) {
                CameraOpticsMode.NIGHT_VISION
            } else {
                it.opticsMode
            }
            it.copy(nightVisionPalette = palette, opticsMode = mode)
        }
        syncTelemetryNow()
    }

    fun onNightVisionGainChanged(gain: Float) {
        engine.updateConfig { it.copy(nightVisionGain = gain.coerceIn(0.6f, 1.6f)) }
        syncTelemetryNow()
    }

    fun onToggleMesonetHud() {
        engine.updateConfig { it.copy(showMesonetHud = !it.showMesonetHud) }
        syncTelemetryNow()
    }

    // --- Airbags Suspension, Customized Driver View, Probes, Music & Chaser Phone ---

    fun onToggleAirbags() = onUpdateVehicleSpec {
        it.copy(hasAirbagSuspension = !it.hasAirbagSuspension)
    }

    fun onAirbagPressureChanged(psi: Float) = onUpdateVehicleSpec {
        it.copy(hasAirbagSuspension = true, airbagPressurePsi = psi.coerceIn(0f, 120f))
    }

    fun onSelectDashboardTheme(theme: DashboardTheme) = onUpdateVehicleSpec {
        it.copy(dashboardTheme = theme)
    }

    fun onSelectDashLed(palette: DashLedPalette) = onUpdateVehicleSpec {
        it.copy(dashLedPalette = palette)
    }

    fun onSelectSteeringWheel(style: SteeringWheelStyle) = onUpdateVehicleSpec {
        it.copy(steeringWheelStyle = style)
    }

    fun onDriverEyeOffsetChanged(offset: Float) = onUpdateVehicleSpec {
        it.copy(driverEyeOffset = offset.coerceIn(-0.25f, 0.25f))
    }

    fun onSelectProbeType(type: ProbeType) = onUpdateVehicleSpec {
        it.copy(selectedProbeType = type)
    }

    fun onDropProbe() {
        engine.deployProbe(engine.currentVehicleSpec.selectedProbeType)
        syncTelemetryNow()
    }

    fun onLoadMusicFile(context: Context, uri: Uri) {
        inCabMusicPlayer.loadTrack(context, uri)
    }

    fun onTogglePlayPauseMusic() = inCabMusicPlayer.togglePlayPause()
    fun onSeekMusic(posMs: Int) = inCabMusicPlayer.seekTo(posMs)
    fun onToggleMusicLoop() = inCabMusicPlayer.toggleLoop()
    fun onMusicVolumeChanged(vol: Float) = inCabMusicPlayer.setVolume(vol)

    fun openChaserPhone(open: Boolean) {
        _isChaserPhoneOpen.value = open
    }

    fun openDriverCustom(open: Boolean) {
        _isDriverCustomOpen.value = open
    }

    fun onSendPhoneMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val msg = PhoneMessage(
            id = nextMsgId++,
            sender = "You (Chase 1)",
            text = trimmed,
            timeLabel = "Now",
            isSelf = true
        )
        val snap = engine.getTelemetry()
        val reply = PhoneMessage(
            id = nextMsgId++,
            sender = "NWS Dispatch",
            text = "Copy Chase 1. Radar shows ${snap.ratingLabel} at ${snap.interceptReport.vortexDistanceMeters}m, ${snap.interceptReport.minPressureMb} mb.",
            timeLabel = "Now",
            isSelf = false
        )
        _phoneMessages.value = _phoneMessages.value + msg + reply
    }

    fun onUpdatePhoneNotes(notes: String) {
        _phoneNotes.value = notes
    }

    fun onCaptureStormSnap() {
        val wasLifted = engine.isLeadVehicleLifted()
        val isSandbox = engine.config.isSandboxMode
        val earned = engine.captureTornadoPhotoIntercept()
        val snap = engine.getTelemetry()
        val entry = StormCaptureEntry(
            id = nextSnapId++,
            title = "${snap.ratingLabel} Intercept #${nextSnapId - 1}",
            ratingLabel = snap.ratingLabel,
            windMph = snap.windSpeedMph,
            pressureMb = snap.interceptReport.minPressureMb,
            distanceMeters = snap.interceptReport.vortexDistanceMeters,
            opticsLabel = snap.activeConfig.opticsMode.shortLabel,
            earnedDollars = earned
        )
        _capturedPhotos.value = listOf(entry) + _capturedPhotos.value.take(11)
        if (wasLifted && !isSandbox) {
            _shopAlertMessage.value = "Lifted airborne! Land on the ground to earn money from tornado photos."
        } else if (earned > 0L) {
            purchaseSoundPlayer.playPurchaseChime()
            _shopAlertMessage.value = null
        }
        syncTelemetryNow()
    }

    fun onDeployVehicle(startInterceptImmediately: Boolean) {
        val lead = engine.vehicles.lastOrNull()
        val spawnX = lead?.x ?: -3.8f
        val spawnZ = lead?.z ?: 2.13f
        engine.deployCustomVehicle(
            spec = engine.currentVehicleSpec,
            wx = spawnX,
            wz = spawnZ,
            replaceActive = true
        )
        _isVehicleBuilderOpen.value = false
        if (startInterceptImmediately) {
            engine.startTestIntercept()
        } else {
            if (engine.isTestingIntercept) engine.stopTestIntercept()
            engine.interactionMode = InteractionMode.DRIVE_VEHICLE
            engine.updateConfig { it.copy(isChaseCam = true, isInteriorCam = false) }
            if (engine.camera.pitch < 0.14f) {
                engine.camera.pitch = 0.22f
                engine.camera.distance = 10.5f
            }
        }
        syncTelemetryNow()
    }

    fun openVehicleBuilder(open: Boolean) {
        _isVehicleBuilderOpen.value = open
    }

    // --- Storm Lab Toggles ---

    fun onTogglePause() {
        engine.updateConfig { it.copy(isPaused = !it.isPaused) }
        syncTelemetryNow()
    }

    fun onToggleFirenado() {
        engine.updateConfig { it.copy(isFirenado = !it.isFirenado) }
        syncTelemetryNow()
    }

    fun onToggleTwinVortex() {
        engine.updateConfig { it.copy(isTwinVortex = !it.isTwinVortex) }
        syncTelemetryNow()
    }

    fun onToggleSandboxMode() {
        engine.updateConfig { it.copy(isSandboxMode = !it.isSandboxMode) }
        syncTelemetryNow()
    }

    fun onToggleAutoRoam() {
        engine.updateConfig { it.copy(isAutoRoam = !it.isAutoRoam) }
        syncTelemetryNow()
    }

    fun onToggleCyclicTornado() {
        engine.updateConfig { it.copy(isCyclicTornado = !it.isCyclicTornado) }
        syncTelemetryNow()
    }

    fun onTriggerNewTornado() {
        engine.triggerNewTornadoFormation()
        syncTelemetryNow()
    }

    fun onToggleSupercellWeather() {
        engine.updateConfig { it.copy(isSupercellWeather = !it.isSupercellWeather) }
        syncTelemetryNow()
    }

    fun onToggleSlowMotion() {
        engine.updateConfig { it.copy(isSlowMotion = !it.isSlowMotion) }
        syncTelemetryNow()
    }

    fun onToggleScreenShake() {
        engine.updateConfig { it.copy(isScreenShakeEnabled = !it.isScreenShakeEnabled) }
        syncTelemetryNow()
    }

    fun openStormLab(open: Boolean) {
        _isStormLabOpen.value = open
    }

    fun openPresets(open: Boolean) {
        _isPresetsOpen.value = open
    }
}
