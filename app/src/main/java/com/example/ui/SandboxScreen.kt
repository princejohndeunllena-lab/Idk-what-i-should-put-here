package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Cyclone
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalCarWash
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PropaneTank
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.R
import com.example.simulation.CameraOpticsMode
import com.example.simulation.InteractionMode
import com.example.simulation.InterceptReport
import com.example.simulation.InterceptStatus
import com.example.simulation.InterceptorMaterial
import com.example.simulation.PropType
import com.example.simulation.TelemetrySnapshot
import com.example.simulation.formatTornadoRating
import com.example.ui.theme.DopplerCyan
import com.example.ui.theme.Ef0Color
import com.example.ui.theme.Ef1Color
import com.example.ui.theme.Ef2Color
import com.example.ui.theme.Ef3Color
import com.example.ui.theme.Ef4Color
import com.example.ui.theme.Ef5Color
import com.example.ui.theme.Ef6Color
import com.example.ui.theme.Ef7Color
import com.example.ui.theme.Ef8PremiumColor
import com.example.ui.theme.FireEmber
import com.example.ui.theme.MistWhite
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.StormNight
import com.example.ui.theme.StormSlate
import com.example.ui.theme.StormSurfaceHigh
import com.example.ui.theme.VortexTeal
import com.example.ui.theme.WarningAmber

@Composable
fun SandboxScreen(
    viewModel: SandboxViewModel = viewModel()
) {
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val isMainMenuOpen by viewModel.isMainMenuOpen.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
    val isMoreMenuOpen by viewModel.isMoreMenuOpen.collectAsStateWithLifecycle()
    val isPremiumDialogOpen by viewModel.isPremiumDialogOpen.collectAsStateWithLifecycle()
    val purchaseSoundEnabled by viewModel.purchaseSoundEnabled.collectAsStateWithLifecycle()
    val isStormLabOpen by viewModel.isStormLabOpen.collectAsStateWithLifecycle()
    val isPresetsOpen by viewModel.isPresetsOpen.collectAsStateWithLifecycle()
    val isVehicleBuilderOpen by viewModel.isVehicleBuilderOpen.collectAsStateWithLifecycle()
    val isCustomRatingOpen by viewModel.isCustomRatingOpen.collectAsStateWithLifecycle()
    val isChaserPhoneOpen by viewModel.isChaserPhoneOpen.collectAsStateWithLifecycle()
    val isDriverCustomOpen by viewModel.isDriverCustomOpen.collectAsStateWithLifecycle()
    val isRadarConsoleOpen by viewModel.isRadarConsoleOpen.collectAsStateWithLifecycle()
    val isSavedGarageOpen by viewModel.isSavedGarageOpen.collectAsStateWithLifecycle()
    val savedGarageSlots by viewModel.savedGarageSlots.collectAsStateWithLifecycle()
    val shopAlertMessage by viewModel.shopAlertMessage.collectAsStateWithLifecycle()
    val phoneMessages by viewModel.phoneMessages.collectAsStateWithLifecycle()
    val phoneNotes by viewModel.phoneNotes.collectAsStateWithLifecycle()
    val capturedPhotos by viewModel.capturedPhotos.collectAsStateWithLifecycle()
    val uploadedPhoto by viewModel.uploadedPhotoBitmap.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    BackHandler(enabled = !isMainMenuOpen) {
        when {
            isSavedGarageOpen -> viewModel.openSavedGarage(false)
            isVehicleBuilderOpen -> viewModel.openVehicleBuilder(false)
            telemetry.activeConfig.isInteriorCam -> viewModel.onToggleInteriorCam()
            telemetry.interactionMode == InteractionMode.ON_FOOT -> viewModel.onEnterVehicleFromFoot(false)
            else -> viewModel.openMainMenu()
        }
    }

    LaunchedEffect(telemetry.impactEventCounter) {
        if (telemetry.impactEventCounter > 0L) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    var showPayoutBanner by remember { mutableStateOf(false) }
    LaunchedEffect(telemetry.interceptPayoutCounter) {
        if (telemetry.interceptPayoutCounter > 0L && telemetry.lastInterceptPayoutDollars > 0L) {
            showPayoutBanner = true
            delay(2_200L)
            showPayoutBanner = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed 3D Perspective Physics Canvas isolated from HUD telemetry recompositions
        BattlefieldLayer(
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize()
        )

        if (isMainMenuOpen) {
            TornadoSandboxMainMenu(
                telemetry = telemetry,
                billingState = billingState,
                onPlayClick = viewModel::onPlayFromMainMenu,
                onToggleSandboxMode = viewModel::onToggleSandboxMode,
                onSettingsClick = { viewModel.openSettings(true) },
                onMoreClick = { viewModel.openMoreMenu(true) },
                onPremiumClick = { viewModel.openPremiumDialog(true) }
            )
        }

        if (!isMainMenuOpen && telemetry.activeConfig.isInteriorCam) {
            VehicleInteriorOverlay(
                telemetry = telemetry,
                musicState = musicState,
                anchorsDropped = viewModel.engine.manualAnchorDrop,
                onSteerChange = viewModel::setDriveSteer,
                onThrottleChange = viewModel::setDriveThrottle,
                onToggleAnchors = viewModel::onToggleManualAnchor,
                onToggleAirbags = viewModel::onToggleAirbags,
                onAirbagPressureChanged = viewModel::onAirbagPressureChanged,
                onToggleWipers = viewModel::onToggleWipers,
                onWashVehicle = viewModel::onWashVehicle,
                onRepairVehicle = viewModel::onRepairVehicle,
                onCaptureStormSnap = viewModel::onCaptureStormSnap,
                onSelectProbeType = viewModel::onSelectProbeType,
                onDropProbe = viewModel::onDropProbe,
                onOpenDriverCustom = { viewModel.openDriverCustom(true) },
                onOpenChaserPhone = { viewModel.openChaserPhone(true) },
                onExitInteriorCam = viewModel::onToggleInteriorCam,
                onExitVehicleOnFoot = viewModel::onExitVehicleOnFoot,
                onLoadMusicFile = viewModel::onLoadMusicFile,
                onTogglePlayPauseMusic = viewModel::onTogglePlayPauseMusic,
                onToggleMusicLoop = viewModel::onToggleMusicLoop
            )
        }

        if (!isMainMenuOpen && !telemetry.activeConfig.isInteriorCam &&
            telemetry.interactionMode == InteractionMode.ON_FOOT
        ) {
            FirstPersonOnFootHud(
                telemetry = telemetry,
                onMoveChange = viewModel::setOnFootMove,
                onDropProbe = viewModel::onDropProbe,
                onCaptureStormSnap = viewModel::onCaptureStormSnap,
                onOpenChaserPhone = { viewModel.openChaserPhone(true) },
                onEnterVehicle = viewModel::onEnterVehicleFromFoot
            )
        }

        val showExteriorHud = !isMainMenuOpen && !telemetry.activeConfig.isInteriorCam &&
            telemetry.interactionMode != InteractionMode.ON_FOOT
        if (showExteriorHud) {
        // Top Doppler Telemetry HUD + Live Intercept Card
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(max = 680.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TopTelemetryBar(
                telemetry = telemetry,
                onOpenMainMenu = viewModel::openMainMenu,
                onOpenCustomRating = { viewModel.openCustomRating(true) },
                onOpenRadarConsole = { viewModel.openRadarConsole(true) },
                onTogglePause = viewModel::onTogglePause,
                onOpenChaserPhone = { viewModel.openChaserPhone(true) },
                onToggleInteriorCam = viewModel::onToggleInteriorCam,
                onOpenPresets = { viewModel.openPresets(true) },
                onOpenStormLab = { viewModel.openStormLab(true) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sandboxOn = telemetry.activeConfig.isSandboxMode
                val isLifted = telemetry.interceptReport.isLifted
                Surface(
                    shape = CircleShape,
                    color = when {
                        sandboxOn -> WarningAmber.copy(alpha = 0.22f)
                        isLifted -> SevereCrimson.copy(alpha = 0.28f)
                        else -> com.example.ui.theme.NightVisionGreen.copy(alpha = 0.18f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            sandboxOn -> WarningAmber.copy(alpha = 0.75f)
                            isLifted -> SevereCrimson.copy(alpha = 0.85f)
                            else -> com.example.ui.theme.NightVisionGreen.copy(alpha = 0.68f)
                        }
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = viewModel::onToggleSandboxMode)
                        .testTag("top_sandbox_chip")
                ) {
                    Text(
                        text = when {
                            sandboxOn -> "SANDBOX ON • $0 EARN"
                            isLifted -> "LIFTED • $0 EARN PAUSED"
                            else -> "CHASE • $157 CAPTURE / $220 INTERCEPT"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            sandboxOn -> WarningAmber
                            isLifted -> SevereCrimson
                            else -> com.example.ui.theme.NightVisionGreen
                        },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (isLifted) SevereCrimson.copy(alpha = 0.22f) else WarningAmber.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, if (isLifted) SevereCrimson else WarningAmber),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = viewModel::onCaptureStormSnap)
                        .testTag("top_snap_tornado_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Picture Tornado for Intercept",
                            tint = if (isLifted) SevereCrimson else WarningAmber,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isLifted) "LIFTED ($0)" else "CAPTURE $157",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLifted) SevereCrimson else WarningAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val roamingOn = telemetry.activeConfig.isAutoRoam
                Surface(
                    shape = CircleShape,
                    color = if (roamingOn) DopplerCyan.copy(alpha = 0.16f) else StormNight.copy(alpha = 0.82f),
                    border = BorderStroke(
                        1.dp,
                        if (roamingOn) DopplerCyan.copy(alpha = 0.65f) else WarningAmber.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = viewModel::onToggleAutoRoam)
                        .testTag("top_auto_roam_chip")
                ) {
                    Text(
                        text = if (roamingOn) "TORNADO: L/R SIDEWAYS • UNINTERCEPTABLE" else "TORNADO: MANUAL (TAP TO ROAM)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (roamingOn) DopplerCyan else WarningAmber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                val rep = telemetry.interceptReport
                Surface(
                    shape = CircleShape,
                    color = StormNight.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { viewModel.openVehicleBuilder(true) }
                        .testTag("top_vehicle_limit_chip")
                ) {
                    Text(
                        text = "LIMIT ${rep.maxSafeWindMph} MPH • ${rep.installedPartCount} PARTS • ${formatCommaDollars(rep.totalWeightLbs.toLong())} LBS",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarningAmber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                val hpColor = when {
                    rep.isWrecked -> SevereCrimson
                    rep.hpPercent < 45 -> WarningAmber
                    else -> com.example.ui.theme.NightVisionGreen
                }
                Surface(
                    shape = CircleShape,
                    color = if (rep.isWrecked) SevereCrimson.copy(alpha = 0.28f) else StormNight.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, hpColor.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(enabled = rep.hp < rep.maxHp) { viewModel.onRepairVehicle() }
                        .testTag("top_vehicle_hp_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Vehicle Health",
                            tint = hpColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = when {
                                rep.isWrecked -> "WRECKED 0/${rep.maxHp} HP • TAP REPAIR"
                                rep.hp < rep.maxHp -> "HP ${rep.hp}/${rep.maxHp} (${rep.hpPercent}%) • REPAIR"
                                else -> "HP ${rep.hp}/${rep.maxHp}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = hpColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val occupiedBays = savedGarageSlots.count { it != null }
                Surface(
                    shape = CircleShape,
                    color = StormNight.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, DopplerCyan.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { viewModel.openSavedGarage(true) }
                        .testTag("top_garage_bays_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warehouse,
                            contentDescription = "Saved Garage Bays",
                            tint = DopplerCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "BAYS $occupiedBays/${com.example.simulation.GARAGE_SLOT_COUNT}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DopplerCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showPayoutBanner && !telemetry.activeConfig.isSandboxMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val payoutLabel = telemetry.interceptReport.lastPayoutSource.ifBlank { "TORNADO INTERCEPT" }
                Surface(
                    shape = CircleShape,
                    color = com.example.ui.theme.NightVisionGreen.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MistWhite.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "+$${formatCompactDollars(telemetry.lastInterceptPayoutDollars)} $payoutLabel EARNED!",
                        style = MaterialTheme.typography.labelSmall,
                        color = StormNight,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = telemetry.stormCycleLabel != "MATURE VORTEX",
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = CircleShape,
                    color = WarningAmber.copy(alpha = 0.90f)
                ) {
                    Text(
                        text = telemetry.stormCycleLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = StormNight,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = telemetry.interceptReport.isTesting,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                InterceptTelemetryBanner(
                    report = telemetry.interceptReport,
                    isChaseCam = telemetry.activeConfig.isChaseCam,
                    onToggleChaseCam = viewModel::onToggleChaseCam,
                    onSelectWindSpeed = viewModel::onSetWindTunnelSpeed,
                    onRetest = viewModel::onRetestWindTunnel
                )
            }

            AnimatedVisibility(
                visible = telemetry.activeConfig.showMesonetHud && telemetry.interceptReport.hasMesonet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = CircleShape,
                    color = StormNight.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, DopplerCyan.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Thermostat,
                            contentDescription = "Mesonet Station",
                            tint = DopplerCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "MESONET • ${telemetry.interceptReport.minPressureMb} mb • ${telemetry.interceptReport.mesonetTempF}°F / DP ${telemetry.interceptReport.mesonetDewpointF}°F • RH ${telemetry.interceptReport.mesonetHumidity}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite
                        )
                        if (telemetry.interceptReport.hasImax) {
                            Text(
                                text = "IMAX",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            val hintText = when (telemetry.interactionMode) {
                InteractionMode.STEER_STORM -> stringResource(R.string.hint_drag_to_steer)
                InteractionMode.DRIVE_VEHICLE -> stringResource(R.string.hint_drive_vehicle)
                InteractionMode.ON_FOOT -> "On Foot • Drag to look • Tap Drive Rig to climb back in"
                InteractionMode.BUILD_PROPS -> stringResource(
                    R.string.hint_tap_to_place,
                    telemetry.selectedPropType.displayName
                )
                InteractionMode.LIGHTNING_STRIKE -> stringResource(R.string.hint_tap_lightning)
                InteractionMode.ORBIT_CAMERA -> stringResource(R.string.hint_drag_camera)
            }
            Surface(
                shape = CircleShape,
                color = StormNight.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Text(
                    text = hintText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            AnimatedVisibility(
                visible = telemetry.interceptReport.isNearBunker,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = CircleShape,
                    color = WarningAmber,
                    border = BorderStroke(1.5.dp, MistWhite),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { viewModel.openVehicleBuilder(true) }
                        .testTag("enter_bunker_garage_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Build,
                            contentDescription = "Enter Bunker Garage",
                            tint = StormNight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "ENTER BUNKER GARAGE (LIFT & WELD)",
                            style = MaterialTheme.typography.labelSmall,
                            color = StormNight,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            val hasHeavyStains = telemetry.interceptReport.mudStainLevel > 0.12f || telemetry.interceptReport.rainStainLevel > 0.18f
            AnimatedVisibility(
                visible = hasHeavyStains,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val mudPct = (telemetry.interceptReport.mudStainLevel * 100f).toInt()
                val rainPct = (telemetry.interceptReport.rainStainLevel * 100f).toInt()
                Surface(
                    shape = CircleShape,
                    color = StormNight.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, if (mudPct >= 15) Color(0xFFB45309) else DopplerCyan),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = viewModel::onWashVehicle)
                        .testTag("exterior_wash_rig_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalCarWash,
                            contentDescription = "Wash Vehicle Stains",
                            tint = VortexTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "MUD $mudPct% • RAIN $rainPct% • TAP TO WASH",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (shopAlertMessage != null) {
                Surface(
                    shape = CircleShape,
                    color = SevereCrimson.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MistWhite.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable(onClick = viewModel::dismissShopAlert)
                ) {
                    Text(
                        text = shopAlertMessage ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistWhite,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                CompactRadarHudWidget(
                    telemetry = telemetry,
                    onOpenRadarConsole = { viewModel.openRadarConsole(true) }
                )
            }
        }

        // Bottom Controls: Driving Rig + Test Intercept & Build Vehicle Buttons + Mode Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .widthIn(max = 680.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Live Steering & Pedal Controls when driving your custom vehicle!
            AnimatedVisibility(
                visible = telemetry.interactionMode == InteractionMode.DRIVE_VEHICLE && !telemetry.interceptReport.isTesting,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                DriveVehiclePadBar(
                    report = telemetry.interceptReport,
                    activeMaterials = telemetry.vehicleSpec.materials,
                    opticsMode = telemetry.activeConfig.opticsMode,
                    hasAnchors = telemetry.vehicleSpec.hasAnchorsWelded,
                    anchorsDropped = viewModel.engine.manualAnchorDrop,
                    isChaseCam = telemetry.activeConfig.isChaseCam,
                    isAirbagSlammed = telemetry.vehicleSpec.isAirbagSlammed,
                    onSteerChange = viewModel::setDriveSteer,
                    onThrottleChange = viewModel::setDriveThrottle,
                    onToggleAnchors = viewModel::onToggleManualAnchor,
                    onToggleChaseCam = viewModel::onToggleChaseCam,
                    onToggleInteriorCam = viewModel::onToggleInteriorCam,
                    onExitVehicleOnFoot = viewModel::onExitVehicleOnFoot,
                    onToggleAirbags = {
                        if (!telemetry.vehicleSpec.hasAirbagSuspension) {
                            viewModel.onToggleAirbags()
                            viewModel.onAirbagPressureChanged(0f)
                        } else if (telemetry.vehicleSpec.isAirbagSlammed) {
                            viewModel.onAirbagPressureChanged(110f)
                        } else {
                            viewModel.onAirbagPressureChanged(0f)
                        }
                    },
                    onDropProbe = viewModel::onDropProbe,
                    onCaptureStormSnap = viewModel::onCaptureStormSnap,
                    onOpenChaserPhone = { viewModel.openChaserPhone(true) },
                    onCycleOptics = viewModel::onCycleOpticsMode,
                    onToggleMaterial = viewModel::onToggleMaterial,
                    onAddAllMaterials = viewModel::onAddAllMaterials
                )
            }

            // Dedicated Row for "Test Intercept" and "Build Vehicle" buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val isTesting = telemetry.interceptReport.isTesting
                Button(
                    onClick = viewModel::onTestInterceptClicked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTesting) SevereCrimson else VortexTeal,
                        contentColor = if (isTesting) MistWhite else StormNight
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("test_intercept_button")
                ) {
                    Icon(Icons.Rounded.Sensors, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTesting) {
                            stringResource(R.string.action_stop_intercept)
                        } else {
                            stringResource(R.string.action_test_intercept)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                FilledTonalButton(
                    onClick = { viewModel.openVehicleBuilder(true) },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = StormSlate.copy(alpha = 0.94f),
                        contentColor = WarningAmber
                    ),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("build_vehicle_button")
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_build_vehicle),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            BottomControlDock(
                telemetry = telemetry,
                onModeChanged = viewModel::onModeChanged,
                onEfChanged = viewModel::onEfLevelChanged,
                onOpenCustomRating = { viewModel.openCustomRating(true) },
                onTogglePremiumStorm = viewModel::onTogglePremiumStorm,
                onPropSelected = viewModel::onPropSelected,
                onSuctionPulse = viewModel::onSuctionPulse,
                onReleaseDebris = viewModel::onReleaseDebris,
                onSpawnWave = viewModel::onSpawnWave,
                onClearMap = viewModel::onClearMap,
                onResetCamera = viewModel::onResetCamera,
                onOrbitStep = viewModel::onOrbitStep,
                onCycleOptics = viewModel::onCycleOpticsMode,
                onToggleFirenado = viewModel::onToggleFirenado,
                onToggleTwinVortex = viewModel::onToggleTwinVortex
            )
        }
        } // end exterior HUD
    }

    if (isStormLabOpen) {
        StormLabSheet(
            config = telemetry.activeConfig,
            isPremiumUnlocked = telemetry.isPremiumUnlocked,
            onDismiss = { viewModel.openStormLab(false) },
            onToggleSandboxMode = viewModel::onToggleSandboxMode,
            onTogglePremiumStorm = viewModel::onTogglePremiumStorm,
            onToggleFirenado = viewModel::onToggleFirenado,
            onToggleTwinVortex = viewModel::onToggleTwinVortex,
            onToggleAutoRoam = viewModel::onToggleAutoRoam,
            onToggleCyclicTornado = viewModel::onToggleCyclicTornado,
            onTriggerNewTornado = viewModel::onTriggerNewTornado,
            onToggleSupercellWeather = viewModel::onToggleSupercellWeather,
            onToggleSlowMotion = viewModel::onToggleSlowMotion,
            onToggleScreenShake = viewModel::onToggleScreenShake
        )
    }

    if (isSettingsOpen) {
        SettingsMenuSheet(
            config = telemetry.activeConfig,
            purchaseSoundEnabled = purchaseSoundEnabled,
            isPremiumUnlocked = billingState.isUnlocked,
            onDismiss = { viewModel.openSettings(false) },
            onToggleSandboxMode = viewModel::onToggleSandboxMode,
            onTogglePurchaseSound = viewModel::onTogglePurchaseSound,
            onToggleAutoRoam = viewModel::onToggleAutoRoam,
            onToggleCyclicTornado = viewModel::onToggleCyclicTornado,
            onToggleScreenShake = viewModel::onToggleScreenShake,
            onToggleSupercellWeather = viewModel::onToggleSupercellWeather,
            onOpenPremiumUpgrade = { viewModel.openPremiumDialog(true) }
        )
    }

    if (isMoreMenuOpen) {
        MoreMenuSheet(
            telemetry = telemetry,
            billingState = billingState,
            onDismiss = { viewModel.openMoreMenu(false) },
            onOpenGarage = { viewModel.openVehicleBuilder(true) },
            onOpenRadar = { viewModel.openRadarConsole(true) },
            onOpenPremium = { viewModel.openPremiumDialog(true) },
            onTriggerNewTornado = viewModel::onTriggerNewTornado
        )
    }

    if (isPremiumDialogOpen) {
        PremiumUnlockDialog(
            billingState = billingState,
            onDismiss = { viewModel.openPremiumDialog(false) },
            onPurchaseClick = viewModel::onPurchasePremium,
            onRestoreClick = viewModel::onRestorePremium
        )
    }

    if (isPresetsOpen) {
        PresetsSheet(
            currentPreset = telemetry.currentPreset,
            onDismiss = { viewModel.openPresets(false) },
            onSelectPreset = viewModel::onPresetSelected
        )
    }

    if (isVehicleBuilderOpen) {
        VehicleBuilderSheet(
            spec = telemetry.vehicleSpec,
            stormConfig = telemetry.activeConfig,
            bankrollDollars = telemetry.bankrollDollars,
            shopAlertMessage = shopAlertMessage,
            musicState = musicState,
            uploadedPhoto = uploadedPhoto,
            onDismiss = { viewModel.openVehicleBuilder(false) },
            onDismissShopAlert = viewModel::dismissShopAlert,
            onSelectAeroMode = viewModel::onSelectAeroSourceMode,
            onDrawnStroke = viewModel::onDrawnAeroStroke,
            onResetDrawnAero = viewModel::onResetDrawnAero,
            onPhotoPicked = viewModel::onPhotoPicked,
            onSelectChassis = viewModel::onSelectChassis,
            onNoseSlopeChanged = viewModel::onNoseSlopeChanged,
            onStanceWidthChanged = viewModel::onStanceWidthChanged,
            onRideHeightChanged = viewModel::onRideHeightChanged,
            onToggleAirbags = viewModel::onToggleAirbags,
            onAirbagPressureChanged = viewModel::onAirbagPressureChanged,
            onToggleWeldPart = viewModel::onToggleWeldPart,
            onWeldAllParts = viewModel::onWeldAllParts,
            onToggleMaterial = viewModel::onToggleMaterial,
            onAddAllMaterials = viewModel::onAddAllMaterials,
            onToggleAuxGear = viewModel::onToggleAuxGear,
            onEquipAllAuxGear = viewModel::onEquipAllAuxGear,
            onSelectOpticsMode = viewModel::onSelectOpticsMode,
            onSelectNvPalette = viewModel::onSelectNvPalette,
            onNightVisionGainChanged = viewModel::onNightVisionGainChanged,
            onToggleMesonetHud = viewModel::onToggleMesonetHud,
            onSelectHydraulicSpikes = viewModel::onSelectHydraulicSpikes,
            onHydraulicPressureChanged = viewModel::onHydraulicPressureChanged,
            onSelectPod = viewModel::onSelectPod,
            onSelectRadarTier = viewModel::onSelectRadarTier,
            onSelectLivery = viewModel::onSelectLivery,
            onSelectDashboardTheme = viewModel::onSelectDashboardTheme,
            onSelectDashLed = viewModel::onSelectDashLed,
            onSelectSteeringWheel = viewModel::onSelectSteeringWheel,
            onDriverEyeOffsetChanged = viewModel::onDriverEyeOffsetChanged,
            onSelectProbeType = viewModel::onSelectProbeType,
            onLoadMusicFile = viewModel::onLoadMusicFile,
            onOpenSavedGarage = {
                viewModel.openVehicleBuilder(false)
                viewModel.openSavedGarage(true)
            },
            onDeployAndDrive = { viewModel.onDeployVehicle(startInterceptImmediately = false) },
            onDeployAndIntercept = { viewModel.onDeployVehicle(startInterceptImmediately = true) }
        )
    }

    if (isSavedGarageOpen) {
        SavedGarageBaysSheet(
            currentSpec = telemetry.vehicleSpec,
            stormConfig = telemetry.activeConfig,
            bankrollDollars = telemetry.bankrollDollars,
            slots = savedGarageSlots,
            shopAlertMessage = shopAlertMessage,
            onDismiss = { viewModel.openSavedGarage(false) },
            onDismissShopAlert = viewModel::dismissShopAlert,
            onSaveToSlot = viewModel::onSaveVehicleToSlot,
            onRenameSlot = viewModel::onRenameGarageSlot,
            onReleaseSlot = viewModel::onReleaseGarageSlot,
            onClearSlot = viewModel::onClearGarageSlot
        )
    }

    if (isRadarConsoleOpen) {
        RadarConsoleModal(
            telemetry = telemetry,
            shopAlertMessage = shopAlertMessage,
            onDismiss = { viewModel.openRadarConsole(false) },
            onSelectMode = viewModel::onSelectRadarMode,
            onCycleRange = viewModel::onCycleRadarRange,
            onDropProbe = viewModel::onDropProbe,
            onUpgradeRadarTier = viewModel::onSelectRadarTier
        )
    }

    if (isDriverCustomOpen) {
        CustomizedDriverViewSheet(
            spec = telemetry.vehicleSpec,
            stormConfig = telemetry.activeConfig,
            musicState = musicState,
            onDismiss = { viewModel.openDriverCustom(false) },
            onSelectDashboardTheme = viewModel::onSelectDashboardTheme,
            onSelectDashLed = viewModel::onSelectDashLed,
            onSelectSteeringWheel = viewModel::onSelectSteeringWheel,
            onDriverEyeOffsetChanged = viewModel::onDriverEyeOffsetChanged,
            onToggleWipers = viewModel::onToggleWipers,
            onToggleAirbags = viewModel::onToggleAirbags,
            onAirbagPressureChanged = viewModel::onAirbagPressureChanged,
            onLoadMusicFile = viewModel::onLoadMusicFile
        )
    }

    if (isChaserPhoneOpen) {
        ChaserPhoneModal(
            telemetry = telemetry,
            musicState = musicState,
            messages = phoneMessages,
            notesText = phoneNotes,
            capturedPhotos = capturedPhotos,
            onDismiss = { viewModel.openChaserPhone(false) },
            onDropProbe = viewModel::onDropProbe,
            onSendPhoneMessage = viewModel::onSendPhoneMessage,
            onUpdatePhoneNotes = viewModel::onUpdatePhoneNotes,
            onCaptureStormSnap = viewModel::onCaptureStormSnap,
            onLoadMusicFile = viewModel::onLoadMusicFile,
            onTogglePlayPauseMusic = viewModel::onTogglePlayPauseMusic,
            onSeekMusic = viewModel::onSeekMusic,
            onToggleMusicLoop = viewModel::onToggleMusicLoop,
            onMusicVolumeChanged = viewModel::onMusicVolumeChanged
        )
    }

    if (isCustomRatingOpen) {
        CustomTornadoRatingDialog(
            currentRating = telemetry.tornadoRating,
            isPremiumStorm = telemetry.activeConfig.isPremiumStorm,
            onDismiss = { viewModel.openCustomRating(false) },
            onTogglePremium = viewModel::onTogglePremiumStorm,
            onApplyRating = viewModel::onApplyCustomRating
        )
    }
}

@Composable
private fun BattlefieldLayer(
    viewModel: SandboxViewModel,
    modifier: Modifier = Modifier
) {
    BattlefieldCanvas(
        engine = viewModel.engine,
        onFrameStep = viewModel::onFrameStep,
        onTapOrStart = viewModel::onCanvasTapOrStart,
        onDrag = viewModel::onCanvasDrag,
        onPinchZoom = viewModel::onPinchZoom,
        modifier = modifier
    )
}

@Composable
private fun DriveVehiclePadBar(
    report: InterceptReport,
    activeMaterials: Set<InterceptorMaterial>,
    opticsMode: CameraOpticsMode,
    hasAnchors: Boolean,
    anchorsDropped: Boolean,
    isChaseCam: Boolean,
    isAirbagSlammed: Boolean,
    onSteerChange: (Float) -> Unit,
    onThrottleChange: (Float) -> Unit,
    onToggleAnchors: () -> Unit,
    onToggleChaseCam: () -> Unit,
    onToggleInteriorCam: () -> Unit,
    onExitVehicleOnFoot: () -> Unit,
    onToggleAirbags: () -> Unit,
    onDropProbe: () -> Unit,
    onCaptureStormSnap: () -> Unit = {},
    onOpenChaserPhone: () -> Unit,
    onCycleOptics: () -> Unit,
    onToggleMaterial: (InterceptorMaterial) -> Unit,
    onAddAllMaterials: () -> Unit
) {
    val allEquipped = activeMaterials.size == InterceptorMaterial.entries.size
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StormNight.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Live Interceptor Materials Strip visible while driving
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = "Interceptor Materials",
                        tint = WarningAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${activeMaterials.size}/${InterceptorMaterial.entries.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistWhite,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (allEquipped) VortexTeal.copy(alpha = 0.25f) else StormSurfaceHigh,
                    border = BorderStroke(1.dp, if (allEquipped) VortexTeal else WarningAmber.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .clickable(onClick = onAddAllMaterials)
                        .testTag("drive_mat_all")
                ) {
                    Text(
                        text = if (allEquipped) "All On" else "+ All",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (allEquipped) VortexTeal else WarningAmber,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                InterceptorMaterial.entries.forEach { mat ->
                    val equipped = activeMaterials.contains(mat)
                    val swatch = Color(mat.tintArgb)
                    val shortName = when (mat) {
                        InterceptorMaterial.REINFORCED_STEEL -> "Steel"
                        InterceptorMaterial.POLYCARBONATE_SHIELD -> "Lexan"
                        InterceptorMaterial.LINE_X_CERAMIC -> "Line-X"
                        InterceptorMaterial.TITANIUM_RIBS -> "Titanium"
                        InterceptorMaterial.CARBON_KEVLAR -> "Kevlar"
                        InterceptorMaterial.TUNGSTEN_BALLAST -> "Tungsten"
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (equipped) swatch.copy(alpha = 0.28f) else StormSurfaceHigh,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (equipped) swatch else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .clickable { onToggleMaterial(mat) }
                            .testTag("drive_mat_${mat.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (equipped) swatch else swatch.copy(alpha = 0.45f))
                            )
                            Text(
                                text = shortName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (equipped) MistWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (equipped) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Holdable Left / Right Steering Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HoldControlButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Steer Left",
                        accent = DopplerCyan,
                        onHoldChanged = { pressed -> onSteerChange(if (pressed) 1f else 0f) },
                        testTag = "drive_steer_left"
                    )
                    HoldControlButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Steer Right",
                        accent = DopplerCyan,
                        onHoldChanged = { pressed -> onSteerChange(if (pressed) -1f else 0f) },
                        testTag = "drive_steer_right"
                    )
                }

                // Center: Speedometer + Hydraulic Spikes + Chase Cam
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${report.driveSpeedMph} MPH • SAFE ${formatTornadoRating(report.maxSafeRating)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MistWhite
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .horizontalScroll(rememberScrollState())
                    ) {
                        if (hasAnchors) {
                            Surface(
                                shape = CircleShape,
                                color = if (anchorsDropped) WarningAmber.copy(alpha = 0.25f) else StormSurfaceHigh,
                                border = BorderStroke(1.dp, if (anchorsDropped) WarningAmber else MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .clickable(onClick = onToggleAnchors)
                                    .testTag("drive_anchor_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Anchor,
                                        contentDescription = stringResource(R.string.action_drop_anchors),
                                        tint = if (anchorsDropped) WarningAmber else MistWhite,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (anchorsDropped) "SPIKED" else "${report.spikeCount} Spikes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (anchorsDropped) WarningAmber else MistWhite
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isAirbagSlammed) VortexTeal.copy(alpha = 0.25f) else StormSurfaceHigh,
                            border = BorderStroke(1.dp, if (report.hasAirbags) DopplerCyan else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clickable(onClick = onToggleAirbags)
                                .testTag("drive_airbag_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Compress,
                                    contentDescription = "Airbags",
                                    tint = if (isAirbagSlammed) VortexTeal else DopplerCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (!report.hasAirbags) "Airbag" else if (isAirbagSlammed) "Slam" else "${report.airbagPsi}PSI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistWhite
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = DopplerCyan.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, DopplerCyan),
                            modifier = Modifier
                                .clickable(onClick = onToggleInteriorCam)
                                .testTag("drive_cab_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DirectionsCar,
                                    contentDescription = stringResource(R.string.action_driver_view),
                                    tint = DopplerCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text("Driver Cam", style = MaterialTheme.typography.labelSmall, color = MistWhite)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = VortexTeal.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, VortexTeal),
                            modifier = Modifier
                                .clickable(onClick = onExitVehicleOnFoot)
                                .testTag("drive_exit_on_foot")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ExitToApp,
                                    contentDescription = "Exit Vehicle",
                                    tint = VortexTeal,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text("Exit Rig", style = MaterialTheme.typography.labelSmall, color = MistWhite)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(report.selectedProbeType.tintArgb).copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color(report.selectedProbeType.tintArgb)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onDropProbe)
                                .testTag("drive_drop_probe")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Radar,
                                    contentDescription = stringResource(R.string.action_drop_probe),
                                    tint = Color(report.selectedProbeType.tintArgb),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Probe (${report.activeProbeCount})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistWhite
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (report.isLifted) SevereCrimson.copy(alpha = 0.22f) else WarningAmber.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, if (report.isLifted) SevereCrimson else WarningAmber),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onCaptureStormSnap)
                                .testTag("drive_snap_tornado")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.CameraAlt,
                                    contentDescription = "Picture Tornado",
                                    tint = if (report.isLifted) SevereCrimson else WarningAmber,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (report.isLifted) "Lifted" else "Capture $157",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistWhite
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = StormSurfaceHigh,
                            border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .clickable(onClick = onOpenChaserPhone)
                                .testTag("drive_phone_open")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.PhoneAndroid,
                                    contentDescription = stringResource(R.string.action_chaser_phone),
                                    tint = WarningAmber,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text("Phone", style = MaterialTheme.typography.labelSmall, color = MistWhite)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isChaseCam) VortexTeal.copy(alpha = 0.24f) else StormSurfaceHigh,
                            border = BorderStroke(1.dp, if (isChaseCam) VortexTeal else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clickable(onClick = onToggleChaseCam)
                                .testTag("drive_chase_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Videocam,
                                    contentDescription = stringResource(R.string.action_chase_cam),
                                    tint = if (isChaseCam) VortexTeal else MistWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text("Cam", style = MaterialTheme.typography.labelSmall, color = MistWhite)
                            }
                        }
                        val opticsActive = opticsMode != CameraOpticsMode.STANDARD
                        Surface(
                            shape = CircleShape,
                            color = if (opticsActive) Color(0xFF22FF66).copy(alpha = 0.22f) else StormSurfaceHigh,
                            border = BorderStroke(1.dp, if (opticsActive) Color(0xFF22FF66) else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clickable(onClick = onCycleOptics)
                                .testTag("drive_optics_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Visibility,
                                    contentDescription = stringResource(R.string.action_optics_mode),
                                    tint = if (opticsActive) Color(0xFF22FF66) else MistWhite,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(opticsMode.shortLabel, style = MaterialTheme.typography.labelSmall, color = MistWhite)
                            }
                        }
                    }
                }

                // Right: Holdable Reverse & Gas Pedals
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HoldControlButton(
                        icon = Icons.Rounded.ArrowDownward,
                        contentDescription = "Reverse",
                        accent = SevereCrimson,
                        onHoldChanged = { pressed -> onThrottleChange(if (pressed) -0.75f else 0f) },
                        testTag = "drive_reverse"
                    )
                    HoldControlButton(
                        icon = Icons.Rounded.ArrowUpward,
                        contentDescription = "Gas / Drive Forward",
                        accent = VortexTeal,
                        onHoldChanged = { pressed -> onThrottleChange(if (pressed) 1f else 0f) },
                        testTag = "drive_gas"
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldControlButton(
    icon: ImageVector,
    contentDescription: String,
    accent: Color,
    onHoldChanged: (Boolean) -> Unit,
    testTag: String
) {
    DisposableEffect(Unit) {
        onDispose { onHoldChanged(false) }
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StormSurfaceHigh,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onHoldChanged(true)
                    try {
                        waitForUpOrCancellation()
                    } finally {
                        onHoldChanged(false)
                    }
                }
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = contentDescription, tint = accent, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun InterceptTelemetryBanner(
    report: InterceptReport,
    isChaseCam: Boolean,
    onToggleChaseCam: () -> Unit,
    onSelectWindSpeed: (Int, Boolean) -> Unit,
    onRetest: () -> Unit
) {
    val (statusLabel, statusColor) = when (report.status) {
        InterceptStatus.IDLE -> "WIND TUNNEL STANDBY" to MistWhite
        InterceptStatus.APPROACHING -> "WIND TUNNEL • SPOOLING UP" to DopplerCyan
        InterceptStatus.ANCHORED_IN_CORE -> "WIND TUNNEL • ANCHORED" to WarningAmber
        InterceptStatus.SUCCESSFUL_PROBE -> if (report.windTunnelAutoRamp) {
            "HOLDING • TESTING LIMIT TO 1,080 MPH"
        } else {
            "HOLDING STEADY @ ${report.windTunnelTargetMph} MPH"
        } to VortexTeal
        InterceptStatus.LOFTED_BREACH -> if (report.windTunnelBreachMph > 0) {
            "LIMIT REACHED @ ${report.windTunnelBreachMph} MPH!"
        } else {
            "VEHICLE LOFTED!"
        } to SevereCrimson
    }
    val maxMph = report.windTunnelMaxMph.coerceAtLeast(1_080)
    val tunnelFrac = (report.windTunnelMph.toFloat() / maxMph.toFloat()).coerceIn(0f, 1f)
    val limitFrac = (report.maxSafeWindMph.toFloat() / maxMph.toFloat()).coerceIn(0.05f, 1f)
    val sliderVal = (if (report.windTunnelAutoRamp) report.windTunnelMph else report.windTunnelTargetMph)
        .coerceIn(75, maxMph)
        .toFloat()

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StormNight.copy(alpha = 0.92f),
        border = BorderStroke(1.2.dp, statusColor.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wind_tunnel_telemetry_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                    Text(
                        text = "Tunnel ${report.windTunnelMph} / 1,080 mph • Limit ${report.maxSafeWindMph} mph (${report.chassisWindRangeLabel})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MistWhite
                    )
                    Text(
                        text = "${report.installedPartCount}p • ${formatCommaDollars(report.totalWeightLbs.toLong())} lbs • HP ${report.hp}/${report.maxHp} • ${report.spikeCount} Spikes",
                        style = MaterialTheme.typography.labelSmall,
                        color = DopplerCyan
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = WarningAmber.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onRetest)
                            .testTag("wind_tunnel_retest_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Re-Test Wind Tunnel",
                                tint = WarningAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Re-Test",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (isChaseCam) VortexTeal.copy(alpha = 0.24f) else StormSurfaceHigh,
                        border = BorderStroke(1.dp, if (isChaseCam) VortexTeal else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onToggleChaseCam)
                            .testTag("chase_cam_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = stringResource(R.string.action_chase_cam),
                                tint = if (isChaseCam) VortexTeal else MistWhite,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Cam",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistWhite
                            )
                        }
                    }
                }
            }

            // 0 .. 1,080 MPH Wind Tunnel Speed Gauge with Vehicle Limit Tick
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(StormSurfaceHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(tunnelFrac)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(limitFrac)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(WarningAmber)
                    )
                }
            }

            // Interactive Wind Speed Selector Slider (75 .. 1,080 mph)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (report.windTunnelAutoRamp) "AUTO" else "${report.windTunnelTargetMph} MPH",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningAmber,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = sliderVal,
                    onValueChange = { mph -> onSelectWindSpeed(mph.toInt(), false) },
                    valueRange = 75f..maxMph.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = DopplerCyan,
                        activeTrackColor = DopplerCyan,
                        inactiveTrackColor = StormSurfaceHigh
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("wind_tunnel_speed_slider")
                )
            }

            // Quick Wind Speed Presets (Auto Sweep + Real-Life Interceptor Thresholds + 1,080 Max)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val autoSelected = report.windTunnelAutoRamp
                Surface(
                    shape = CircleShape,
                    color = if (autoSelected) VortexTeal.copy(alpha = 0.25f) else StormSurfaceHigh,
                    border = BorderStroke(1.dp, if (autoSelected) VortexTeal else Color(0xFF475569)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectWindSpeed(maxMph, true) }
                        .testTag("wind_preset_auto")
                ) {
                    Text(
                        text = "Auto 1,080",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (autoSelected) VortexTeal else MistWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                listOf(140, 170, 205, 230, 500, 1080).forEach { mph ->
                    val selected = !report.windTunnelAutoRamp && report.windTunnelTargetMph == mph
                    Surface(
                        shape = CircleShape,
                        color = if (selected) DopplerCyan.copy(alpha = 0.25f) else StormSurfaceHigh,
                        border = BorderStroke(1.dp, if (selected) DopplerCyan else Color(0xFF475569)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectWindSpeed(mph, false) }
                            .testTag("wind_preset_$mph")
                    ) {
                        Text(
                            text = if (mph >= 1000) "1,080 mph" else "$mph mph",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) DopplerCyan else MistWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopTelemetryBar(
    telemetry: TelemetrySnapshot,
    onOpenMainMenu: () -> Unit,
    onOpenCustomRating: () -> Unit,
    onOpenRadarConsole: () -> Unit,
    onTogglePause: () -> Unit,
    onOpenChaserPhone: () -> Unit,
    onToggleInteriorCam: () -> Unit,
    onOpenPresets: () -> Unit,
    onOpenStormLab: () -> Unit
) {
    val efColor = efCategoryColor(telemetry.tornadoRating)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = StormSlate.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = efColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, efColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clickable(onClick = onOpenCustomRating)
                        .testTag("top_rating_pill")
                ) {
                    Text(
                        text = if (telemetry.activeConfig.isPremiumStorm && telemetry.tornadoRating > 7.0f) {
                            "${telemetry.ratingLabel}★"
                        } else {
                            telemetry.ratingLabel
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = efColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                Column {
                    Text(
                        text = stringResource(R.string.label_wind_speed, telemetry.windSpeedMph),
                        style = MaterialTheme.typography.labelMedium,
                        color = MistWhite
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Funds $${formatCompactDollars(telemetry.bankrollDollars)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.NightVisionGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "• Dmg $${formatCompactDollars(telemetry.totalDamageDollars)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarningAmber
                        )
                        AnimatedVisibility(
                            visible = telemetry.airborneCount > 0,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Text(
                                text = "• ${stringResource(R.string.label_debris_count, telemetry.airborneCount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = VortexTeal
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenMainMenu,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Main Menu",
                        tint = MistWhite
                    )
                }

                IconButton(
                    onClick = onOpenRadarConsole,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_radar_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Radar,
                        contentDescription = "Storm Radar",
                        tint = DopplerCyan
                    )
                }

                IconButton(
                    onClick = onToggleInteriorCam,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_driver_cam_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsCar,
                        contentDescription = stringResource(R.string.action_driver_view),
                        tint = WarningAmber
                    )
                }

                IconButton(
                    onClick = onOpenChaserPhone,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_phone_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = stringResource(R.string.action_chaser_phone),
                        tint = DopplerCyan
                    )
                }

                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pause_play_button")
                ) {
                    Icon(
                        imageVector = if (telemetry.activeConfig.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (telemetry.activeConfig.isPaused) {
                            stringResource(R.string.action_play)
                        } else {
                            stringResource(R.string.action_pause)
                        },
                        tint = if (telemetry.activeConfig.isPaused) WarningAmber else MistWhite
                    )
                }

                IconButton(
                    onClick = onOpenPresets,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("presets_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = stringResource(R.string.action_map_presets),
                        tint = DopplerCyan
                    )
                }

                IconButton(
                    onClick = onOpenStormLab,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("storm_lab_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.action_storm_lab),
                        tint = VortexTeal
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomControlDock(
    telemetry: TelemetrySnapshot,
    onModeChanged: (InteractionMode) -> Unit,
    onEfChanged: (Float) -> Unit,
    onOpenCustomRating: () -> Unit,
    onTogglePremiumStorm: () -> Unit,
    onPropSelected: (PropType) -> Unit,
    onSuctionPulse: () -> Unit,
    onReleaseDebris: () -> Unit,
    onSpawnWave: () -> Unit,
    onClearMap: () -> Unit,
    onResetCamera: () -> Unit,
    onOrbitStep: (Float, Float) -> Unit,
    onCycleOptics: () -> Unit,
    onToggleFirenado: () -> Unit,
    onToggleTwinVortex: () -> Unit,
    modifier: Modifier = Modifier
) {
    val efColor = efCategoryColor(telemetry.tornadoRating)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = StormSlate.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 6.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mode Switcher (Steer, Drive, Build, Bolt, 3D Cam)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ModePill(
                    label = stringResource(R.string.mode_steer_storm),
                    icon = Icons.Rounded.Cyclone,
                    selected = telemetry.interactionMode == InteractionMode.STEER_STORM,
                    accent = VortexTeal,
                    onClick = { onModeChanged(InteractionMode.STEER_STORM) },
                    testTag = "mode_steer"
                )
                ModePill(
                    label = stringResource(R.string.mode_drive_vehicle),
                    icon = Icons.Rounded.DirectionsCar,
                    selected = telemetry.interactionMode == InteractionMode.DRIVE_VEHICLE,
                    accent = WarningAmber,
                    onClick = { onModeChanged(InteractionMode.DRIVE_VEHICLE) },
                    testTag = "mode_drive"
                )
                ModePill(
                    label = stringResource(R.string.mode_on_foot),
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    selected = telemetry.interactionMode == InteractionMode.ON_FOOT,
                    accent = DopplerCyan,
                    onClick = { onModeChanged(InteractionMode.ON_FOOT) },
                    testTag = "mode_walk"
                )
                ModePill(
                    label = stringResource(R.string.mode_place_props),
                    icon = Icons.Rounded.Construction,
                    selected = telemetry.interactionMode == InteractionMode.BUILD_PROPS,
                    accent = WarningAmber,
                    onClick = { onModeChanged(InteractionMode.BUILD_PROPS) },
                    testTag = "mode_build"
                )
                ModePill(
                    label = stringResource(R.string.mode_lightning_strike),
                    icon = Icons.Rounded.Bolt,
                    selected = telemetry.interactionMode == InteractionMode.LIGHTNING_STRIKE,
                    accent = DopplerCyan,
                    onClick = { onModeChanged(InteractionMode.LIGHTNING_STRIKE) },
                    testTag = "mode_bolt"
                )
                ModePill(
                    label = stringResource(R.string.mode_camera_orbit),
                    icon = Icons.Rounded.ViewInAr,
                    selected = telemetry.interactionMode == InteractionMode.ORBIT_CAMERA,
                    accent = MistWhite,
                    onClick = { onModeChanged(InteractionMode.ORBIT_CAMERA) },
                    testTag = "mode_camera"
                )
            }

            // Secondary Contextual Controls
            when (telemetry.interactionMode) {
                InteractionMode.BUILD_PROPS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PropType.entries.forEach { propType ->
                                PropPaletteChip(
                                    propType = propType,
                                    selected = telemetry.selectedPropType == propType,
                                    onClick = { onPropSelected(propType) }
                                )
                            }
                        }
                        QuickActionButton(
                            label = stringResource(R.string.action_spawn_wave),
                            icon = Icons.Rounded.AddLocationAlt,
                            tint = VortexTeal,
                            onClick = onSpawnWave,
                            testTag = "wave_button"
                        )
                        QuickActionButton(
                            label = stringResource(R.string.action_clear_map),
                            icon = Icons.Rounded.DeleteSweep,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            onClick = onClearMap,
                            testTag = "clear_button"
                        )
                    }
                }
                InteractionMode.ORBIT_CAMERA -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuickActionButton(
                                label = "Orbit L",
                                icon = Icons.Rounded.RotateLeft,
                                tint = DopplerCyan,
                                onClick = { onOrbitStep(-0.35f, 0f) },
                                testTag = "cam_orbit_left"
                            )
                            QuickActionButton(
                                label = "Orbit R",
                                icon = Icons.Rounded.RotateRight,
                                tint = DopplerCyan,
                                onClick = { onOrbitStep(0.35f, 0f) },
                                testTag = "cam_orbit_right"
                            )
                            QuickActionButton(
                                label = "Low Angle",
                                icon = Icons.Rounded.Videocam,
                                tint = WarningAmber,
                                onClick = { onOrbitStep(0f, -0.15f) },
                                testTag = "cam_low_angle"
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            QuickActionButton(
                                label = "Optics ${telemetry.activeConfig.opticsMode.shortLabel}",
                                icon = Icons.Rounded.Visibility,
                                tint = if (telemetry.activeConfig.opticsMode == CameraOpticsMode.NIGHT_VISION) Color(0xFF22FF66) else WarningAmber,
                                onClick = onCycleOptics,
                                testTag = "cam_optics_toggle"
                            )
                            QuickActionButton(
                                label = "Reset",
                                icon = Icons.Rounded.CenterFocusStrong,
                                tint = VortexTeal,
                                onClick = onResetCamera,
                                testTag = "cam_reset"
                            )
                        }
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isPrem = telemetry.activeConfig.isPremiumStorm
                        val maxCap = telemetry.activeConfig.maxAllowedRating
                        Text(
                            text = "F0",
                            style = MaterialTheme.typography.labelSmall,
                            color = Ef0Color,
                            modifier = Modifier.clickable(onClick = onOpenCustomRating)
                        )
                        Slider(
                            value = telemetry.tornadoRating.coerceIn(0f, maxCap),
                            onValueChange = onEfChanged,
                            valueRange = 0f..maxCap,
                            colors = SliderDefaults.colors(
                                thumbColor = efColor,
                                activeTrackColor = efColor,
                                inactiveTrackColor = StormSurfaceHigh
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ef_slider")
                        )
                        val isUnlocked = telemetry.isPremiumUnlocked
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPrem) Ef8PremiumColor.copy(alpha = 0.22f) else Ef7Color.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, if (isPrem || !isUnlocked) Ef8PremiumColor else Ef7Color),
                            modifier = Modifier
                                .clickable(onClick = onTogglePremiumStorm)
                                .testTag("premium_rating_chip")
                        ) {
                            Text(
                                text = when {
                                    !isUnlocked -> "₱699★"
                                    isPrem -> "F8.1★"
                                    else -> "F8.1"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPrem || !isUnlocked) Ef8PremiumColor else Ef7Color,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }

                        PowerToggleChip(
                            icon = Icons.Rounded.Flare,
                            contentDescription = stringResource(R.string.action_suction_pulse),
                            active = false,
                            activeColor = VortexTeal,
                            onClick = onSuctionPulse,
                            testTag = "pulse_button"
                        )
                        PowerToggleChip(
                            icon = Icons.Rounded.Air,
                            contentDescription = stringResource(R.string.action_release_debris),
                            active = false,
                            activeColor = WarningAmber,
                            onClick = onReleaseDebris,
                            testTag = "fling_button"
                        )
                        PowerToggleChip(
                            icon = Icons.Rounded.LocalFireDepartment,
                            contentDescription = stringResource(R.string.toggle_firenado),
                            active = telemetry.activeConfig.isFirenado,
                            activeColor = FireEmber,
                            onClick = onToggleFirenado,
                            testTag = "quick_firenado"
                        )
                        PowerToggleChip(
                            icon = Icons.Rounded.Cyclone,
                            contentDescription = stringResource(R.string.toggle_twin_vortex),
                            active = telemetry.activeConfig.isTwinVortex,
                            activeColor = DopplerCyan,
                            onClick = onToggleTwinVortex,
                            testTag = "quick_twin"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else StormSurfaceHigh,
        border = BorderStroke(1.dp, if (selected) accent else Color.Transparent),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MistWhite else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    FilledTonalButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = StormSurfaceHigh,
            contentColor = tint
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun PowerToggleChip(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = if (active) activeColor.copy(alpha = 0.24f) else StormSurfaceHigh,
        border = BorderStroke(1.dp, if (active) activeColor else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PropPaletteChip(
    propType: PropType,
    selected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (propType) {
        PropType.HOUSE -> Icons.Rounded.Home
        PropType.BARN -> Icons.Rounded.Warehouse
        PropType.TREE -> Icons.Rounded.Park
        PropType.CAR -> Icons.Rounded.DirectionsCar
        PropType.WATER_TOWER -> Icons.Rounded.WaterDrop
        PropType.FUEL_TANK -> Icons.Rounded.PropaneTank
        PropType.COW -> Icons.Rounded.Pets
        PropType.CITY_BUILDING -> Icons.Rounded.Apartment
        PropType.TOWN_HALL -> Icons.Rounded.AccountBalance
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) WarningAmber.copy(alpha = 0.20f) else StormSurfaceHigh,
        border = BorderStroke(1.dp, if (selected) WarningAmber else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("prop_chip_${propType.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = propType.displayName,
                tint = if (selected) WarningAmber else MistWhite,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = propType.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MistWhite
                )
                Text(
                    text = "EF${propType.minEfToLift}+",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun efCategoryColor(rating: Float): Color = when {
    rating < 1f -> Ef0Color
    rating < 2f -> Ef1Color
    rating < 3f -> Ef2Color
    rating < 4f -> Ef3Color
    rating < 5f -> Ef4Color
    rating < 6f -> Ef5Color
    rating < 7f -> Ef6Color
    rating <= 7.05f -> Ef7Color
    else -> Ef8PremiumColor
}

private fun formatCompactDollars(value: Long): String = when {
    value >= 1_000_000L -> String.format("%.2fM", value / 1_000_000f)
    value >= 1_000L -> "${value / 1_000L}K"
    else -> value.toString()
}
