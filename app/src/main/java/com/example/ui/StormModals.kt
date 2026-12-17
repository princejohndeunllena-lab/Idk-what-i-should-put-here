package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cyclone
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardType
import com.example.audio.MusicPlayerUiState
import com.example.simulation.AIRBAG_SUSPENSION_COST
import com.example.simulation.AeroSourceMode
import com.example.simulation.AuxGearPart
import com.example.simulation.CameraOpticsMode
import com.example.simulation.DashLedPalette
import com.example.simulation.DashboardTheme
import com.example.simulation.GARAGE_SLOT_COUNT
import com.example.simulation.HydraulicSpikeRig
import com.example.simulation.InstrumentPod
import com.example.simulation.InterceptorMaterial
import com.example.simulation.NightVisionPalette
import com.example.simulation.ProbeType
import com.example.simulation.ProfilePoint
import com.example.simulation.RadarSystemTier
import com.example.simulation.SavedGarageSlot
import com.example.simulation.ScenarioPreset
import com.example.simulation.SteeringWheelStyle
import com.example.simulation.StormConfig
import com.example.simulation.TornadoVehicleSpec
import com.example.simulation.VehicleChassis
import com.example.simulation.VehicleLivery
import com.example.simulation.WeldSlot
import com.example.simulation.formatTornadoRating
import com.example.ui.theme.BunkerBayFloor
import com.example.ui.theme.BunkerConcrete
import com.example.ui.theme.BunkerSteel
import com.example.ui.theme.DopplerCyan
import com.example.ui.theme.Ef7Color
import com.example.ui.theme.Ef8PremiumColor
import com.example.ui.theme.FireEmber
import com.example.ui.theme.HazardYellow
import com.example.ui.theme.MistWhite
import com.example.ui.theme.NightVisionGreen
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.StormNight
import com.example.ui.theme.StormSlate
import com.example.ui.theme.StormSurfaceHigh
import com.example.ui.theme.VortexTeal
import com.example.ui.theme.WarningAmber
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleBuilderSheet(
    spec: TornadoVehicleSpec,
    stormConfig: StormConfig,
    bankrollDollars: Long,
    shopAlertMessage: String?,
    musicState: MusicPlayerUiState,
    uploadedPhoto: ImageBitmap?,
    onDismiss: () -> Unit,
    onDismissShopAlert: () -> Unit,
    onSelectAeroMode: (AeroSourceMode) -> Unit,
    onDrawnStroke: (List<ProfilePoint>) -> Unit,
    onResetDrawnAero: () -> Unit,
    onPhotoPicked: (android.content.Context, android.net.Uri) -> Unit,
    onSelectChassis: (VehicleChassis) -> Unit,
    onNoseSlopeChanged: (Float) -> Unit,
    onStanceWidthChanged: (Float) -> Unit,
    onRideHeightChanged: (Float) -> Unit,
    onToggleAirbags: () -> Unit,
    onAirbagPressureChanged: (Float) -> Unit,
    onToggleWeldPart: (WeldSlot) -> Unit,
    onWeldAllParts: () -> Unit,
    onToggleMaterial: (InterceptorMaterial) -> Unit,
    onAddAllMaterials: () -> Unit,
    onToggleAuxGear: (AuxGearPart) -> Unit,
    onEquipAllAuxGear: () -> Unit,
    onSelectOpticsMode: (CameraOpticsMode) -> Unit,
    onSelectNvPalette: (NightVisionPalette) -> Unit,
    onNightVisionGainChanged: (Float) -> Unit,
    onToggleMesonetHud: () -> Unit,
    onSelectHydraulicSpikes: (HydraulicSpikeRig) -> Unit,
    onHydraulicPressureChanged: (Float) -> Unit,
    onSelectPod: (InstrumentPod) -> Unit,
    onSelectRadarTier: (RadarSystemTier) -> Unit,
    onSelectLivery: (VehicleLivery) -> Unit,
    onSelectDashboardTheme: (DashboardTheme) -> Unit,
    onSelectDashLed: (DashLedPalette) -> Unit,
    onSelectSteeringWheel: (SteeringWheelStyle) -> Unit,
    onDriverEyeOffsetChanged: (Float) -> Unit,
    onSelectProbeType: (ProbeType) -> Unit,
    onLoadMusicFile: (android.content.Context, android.net.Uri) -> Unit,
    onOpenSavedGarage: () -> Unit,
    onDeployAndDrive: () -> Unit,
    onDeployAndIntercept: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var weldSparkPulse by remember { mutableFloatStateOf(0f) }
    var lastWeldedSlot by remember { mutableStateOf<WeldSlot?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPhotoPicked(context, uri)
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onLoadMusicFile(context, uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BunkerConcrete,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
                .navigationBarsPadding()
        ) {
            // Subterranean Bunker Caution Hazard Trim
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            ) {
                drawRect(color = Color(0xFF0B0E12))
                val stripeW = 24f
                var x = -size.height
                while (x < size.width + size.height) {
                    val path = Path().apply {
                        moveTo(x, size.height)
                        lineTo(x + stripeW * 0.55f, size.height)
                        lineTo(x + stripeW * 0.55f + size.height, 0f)
                        lineTo(x + size.height, 0f)
                        close()
                    }
                    drawPath(path, color = HazardYellow.copy(alpha = 0.85f))
                    x += stripeW
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fixed Bunker Bay Header + Parked Fleet Wind-Tunnel Preview + Aero Telemetry Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BAY 02 • ${stringResource(R.string.sheet_vehicle_builder_title).uppercase()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = HazardYellow
                        )
                        Text(
                            text = if (stormConfig.isSandboxMode) {
                                "${spec.chassis.title} • ${spec.installedPartCount} Parts • ${formatCommaDollars(spec.totalWeightLbs.toLong())} lbs • SANDBOX FREE"
                            } else {
                                "${spec.chassis.title} • ${spec.installedPartCount} Parts • ${formatCommaDollars(spec.totalWeightLbs.toLong())} lbs • $${formatCommaDollars(spec.totalBuildCostDollars.toLong())}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = VortexTeal
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NightVisionGreen.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, NightVisionGreen.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("garage_bankroll_badge")
                        ) {
                            Text(
                                text = if (stormConfig.isSandboxMode) "FREE MODE" else "$${formatCommaDollars(bankrollDollars)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NightVisionGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (spec.maxSafeWindMph >= 750) Ef8PremiumColor.copy(alpha = 0.2f) else BunkerSteel,
                            border = BorderStroke(
                                1.dp,
                                if (spec.maxSafeWindMph >= 750) Ef8PremiumColor.copy(alpha = 0.75f) else HazardYellow.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.testTag("garage_wind_limit_badge")
                        ) {
                            Text(
                                text = "LIMIT ${spec.maxSafeWindMph} MPH",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (spec.maxSafeWindMph >= 750) Ef8PremiumColor else HazardYellow,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (shopAlertMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SevereCrimson.copy(alpha = 0.20f),
                        border = BorderStroke(1.dp, SevereCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onDismissShopAlert)
                            .testTag("garage_shop_alert")
                    ) {
                        Text(
                            text = shopAlertMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Bunker Garage Bay Preview (Concrete walls, blast doors, neighboring fleet + active wind-tunnel bay)
                AeroWindTunnelPreview(
                    spec = spec,
                    stormConfig = stormConfig,
                    uploadedPhoto = uploadedPhoto,
                    weldSparkPulse = weldSparkPulse,
                    lastWeldedSlot = lastWeldedSlot,
                    onSparkDecay = { weldSparkPulse = it }
                )

                // Live Vehicle Limit, Parts, Weight & Aerodynamics Telemetry Bar
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = BunkerSteel,
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatBadge(
                            icon = Icons.Rounded.Air,
                            label = "Wind Limit",
                            value = "${spec.maxSafeWindMph} mph",
                            tint = DopplerCyan
                        )
                        StatBadge(
                            icon = Icons.Rounded.Build,
                            label = "Parts",
                            value = "${spec.installedPartCount}/${TornadoVehicleSpec.MAX_PART_SLOTS}",
                            tint = VortexTeal
                        )
                        StatBadge(
                            icon = Icons.Rounded.Shield,
                            label = "HP / Lbs",
                            value = "${spec.maxHp}HP • ${formatCommaDollars(spec.totalWeightLbs.toLong())}",
                            tint = HazardYellow
                        )
                        StatBadge(
                            icon = Icons.Rounded.Speed,
                            label = "Downforce",
                            value = String.format("+%.1fG", spec.downforceScore),
                            tint = if (spec.liftRiskRatio > 0.45f) SevereCrimson else WarningAmber
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable Workshop: Custom Draw / Post Photo / Sliders + Scroll-to-Every-Weld-Part List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("weld_parts_scroll_list"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    BuilderSectionTitle("1. Bunker Fleet: Starter Pickup & Real-Life Rigs (${VehicleChassis.entries.size})")
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VehicleChassis.entries.forEach { chassis ->
                            val isSelected = spec.chassis == chassis
                            val accent = Color(chassis.defaultLivery.accentArgb)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) accent.copy(alpha = 0.20f) else BunkerSteel,
                                border = BorderStroke(
                                    width = if (isSelected) 1.8.dp else 1.dp,
                                    color = if (isSelected) accent else Color(0xFF334155)
                                ),
                                modifier = Modifier
                                    .width(156.dp)
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        onSelectChassis(chassis)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    .testTag("chassis_${chassis.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = chassis.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MistWhite
                                        )
                                        Text(
                                            text = formatPartDollarLabel(chassis.dollarCost, stormConfig.isSandboxMode),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (stormConfig.isSandboxMode || chassis.dollarCost == 0) VortexTeal else NightVisionGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = chassis.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                    Text(
                                        text = "${chassis.windRangeLabel} • ${chassis.baseMaxHp} HP • ${formatCommaDollars(chassis.weightLbs.toLong())} lb",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HazardYellow,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    BuilderSectionTitle("2. Make Frame, Suspension & Weld Parts (${spec.weldedParts.size}/${WeldSlot.entries.size})")
                }

                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = BunkerSteel,
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (spec.aeroSourceMode == AeroSourceMode.PRESET_FRAME) {
                                AeroSliderRow(
                                    label = "Nose Wedge Slope",
                                    valueText = "${spec.noseSlopeDegrees.toInt()}° ${if (spec.noseSlopeDegrees <= 35f) "(Sleek)" else if (spec.noseSlopeDegrees >= 58f) "(Boxy)" else ""}",
                                    value = spec.noseSlopeDegrees,
                                    range = 20f..75f,
                                    accent = DopplerCyan,
                                    onValueChange = onNoseSlopeChanged,
                                    testTag = "slider_nose_slope"
                                )
                            }
                            AeroSliderRow(
                                label = "Frame Stance Width",
                                valueText = String.format("%.2fx", spec.frameStanceWidth),
                                value = spec.frameStanceWidth,
                                range = 0.85f..1.30f,
                                accent = VortexTeal,
                                onValueChange = onStanceWidthChanged,
                                testTag = "slider_stance_width"
                            )
                            AeroSliderRow(
                                label = "Underbody Clearance",
                                valueText = String.format("%.2fm", spec.effectiveClearance),
                                value = spec.rideHeightClearance,
                                range = 0.05f..0.38f,
                                accent = if (spec.effectiveClearance > 0.24f) SevereCrimson else WarningAmber,
                                onValueChange = onRideHeightChanged,
                                testTag = "slider_ride_height"
                            )
                        }
                    }
                }

                item {
                    AirbagsSuspensionCard(
                        spec = spec,
                        isSandboxMode = stormConfig.isSandboxMode,
                        onToggleAirbags = onToggleAirbags,
                        onAirbagPressureChanged = onAirbagPressureChanged
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuilderSectionTitle("Weld Frame Slots (${spec.weldedParts.size}/${WeldSlot.entries.size})")
                        TextButton(
                            onClick = {
                                onWeldAllParts()
                                weldSparkPulse = 1f
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            modifier = Modifier.testTag("weld_all_button")
                        ) {
                            Text("Weld All", color = WarningAmber)
                        }
                    }
                }

                items(WeldSlot.entries) { slot ->
                    val isWelded = spec.weldedParts.contains(slot)
                    WeldPartStationCard(
                        slot = slot,
                        isWelded = isWelded,
                        isSandboxMode = stormConfig.isSandboxMode,
                        onToggleWeld = {
                            onToggleWeldPart(slot)
                            lastWeldedSlot = slot
                            weldSparkPulse = 1f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    )
                }

                item {
                    BuilderSectionTitle("3. Draw Interceptor Shape, Post Photo, or Frame")
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AeroModeTabButton(
                            label = "Frame",
                            icon = Icons.Rounded.Tune,
                            selected = spec.aeroSourceMode == AeroSourceMode.PRESET_FRAME,
                            accent = VortexTeal,
                            onClick = { onSelectAeroMode(AeroSourceMode.PRESET_FRAME) },
                            modifier = Modifier.weight(1f),
                            testTag = "aero_tab_frame"
                        )
                        AeroModeTabButton(
                            label = stringResource(R.string.action_draw_aero),
                            icon = Icons.Rounded.Brush,
                            selected = spec.aeroSourceMode == AeroSourceMode.DRAWN_SILHOUETTE,
                            accent = DopplerCyan,
                            onClick = { onSelectAeroMode(AeroSourceMode.DRAWN_SILHOUETTE) },
                            modifier = Modifier.weight(1f),
                            testTag = "aero_tab_draw"
                        )
                        AeroModeTabButton(
                            label = stringResource(R.string.action_post_photo),
                            icon = Icons.Rounded.AddPhotoAlternate,
                            selected = spec.aeroSourceMode == AeroSourceMode.PHOTO_SILHOUETTE,
                            accent = WarningAmber,
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "aero_tab_photo"
                        )
                    }
                }

                // Big Scaled Draw Pad OR Posted Photo Card (1:1 geometry with 3D model)
                if (spec.aeroSourceMode == AeroSourceMode.DRAWN_SILHOUETTE) {
                    item {
                        AeroDrawPadCard(
                            chassis = spec.chassis,
                            currentProfile = spec.customProfile,
                            onStrokeFinished = onDrawnStroke,
                            onReset = onResetDrawnAero
                        )
                    }
                } else if (spec.aeroSourceMode == AeroSourceMode.PHOTO_SILHOUETTE) {
                    item {
                        PostedPhotoAeroCard(
                            uploadedPhoto = uploadedPhoto,
                            spec = spec,
                            onPickAnother = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuilderSectionTitle("4. Interceptor Materials (${spec.materials.size}/${InterceptorMaterial.entries.size})")
                        TextButton(
                            onClick = {
                                onAddAllMaterials()
                                weldSparkPulse = 1f
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            modifier = Modifier.testTag("add_all_materials_button")
                        ) {
                            Icon(Icons.Rounded.Layers, contentDescription = null, tint = DopplerCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_add_all_materials), color = DopplerCyan)
                        }
                    }
                }

                items(InterceptorMaterial.entries) { material ->
                    val isAdded = spec.materials.contains(material)
                    MaterialLayerCard(
                        material = material,
                        isAdded = isAdded,
                        isSandboxMode = stormConfig.isSandboxMode,
                        onToggle = {
                            onToggleMaterial(material)
                            weldSparkPulse = 1f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuilderSectionTitle("5. Mesonet, IMAX & Night Vision Parts (${spec.auxGear.size}/${AuxGearPart.entries.size})")
                        TextButton(
                            onClick = {
                                onEquipAllAuxGear()
                                weldSparkPulse = 1f
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            modifier = Modifier.testTag("equip_all_gear_button")
                        ) {
                            Text(stringResource(R.string.action_equip_all_gear), color = NightVisionGreen)
                        }
                    }
                }

                items(AuxGearPart.entries) { part ->
                    AuxGearPartCard(
                        part = part,
                        isEquipped = spec.auxGear.contains(part),
                        isSandboxMode = stormConfig.isSandboxMode,
                        onToggle = {
                            onToggleAuxGear(part)
                            weldSparkPulse = 1f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    )
                }

                item {
                    CameraOpticsCustomizerCard(
                        stormConfig = stormConfig,
                        onSelectOpticsMode = onSelectOpticsMode,
                        onSelectNvPalette = onSelectNvPalette,
                        onNightVisionGainChanged = onNightVisionGainChanged,
                        onToggleMesonetHud = onToggleMesonetHud
                    )
                }

                item {
                    BuilderSectionTitle("6. Hydraulic Spikes Rig (${spec.effectiveSpikeCount} Ground Spikes)")
                }

                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = BunkerSteel,
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HydraulicSpikeRig.entries.forEach { rig ->
                                    BuilderChoiceChip(
                                        title = rig.title,
                                        subtitle = "${formatPartDollarLabel(rig.dollarCost, stormConfig.isSandboxMode)} • ${rig.subtitle}",
                                        selected = spec.hydraulicSpikes == rig,
                                        accent = WarningAmber,
                                        onClick = {
                                            onSelectHydraulicSpikes(rig)
                                            lastWeldedSlot = WeldSlot.ANCHOR_BRACKETS
                                            weldSparkPulse = 1f
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        },
                                        testTag = "spikes_${rig.name.lowercase()}"
                                    )
                                }
                            }
                            AeroSliderRow(
                                label = "Hydraulic Ram Pressure",
                                valueText = "${(spec.hydraulicPressurePsi / 1000f).toInt()},000 PSI",
                                value = spec.hydraulicPressurePsi,
                                range = 5_000f..35_000f,
                                accent = WarningAmber,
                                onValueChange = onHydraulicPressureChanged,
                                testTag = "slider_hydraulic_psi"
                            )
                        }
                    }
                }

                item {
                    BuilderSectionTitle("7. Storm Doppler Radar System (${spec.radarTier.title})")
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RadarSystemTier.entries.forEach { tier ->
                            BuilderChoiceChip(
                                title = tier.title,
                                subtitle = "${formatPartDollarLabel(tier.dollarCost, stormConfig.isSandboxMode)} • ${tier.subtitle}",
                                selected = spec.radarTier == tier,
                                accent = DopplerCyan,
                                onClick = {
                                    onSelectRadarTier(tier)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                testTag = "radar_tier_${tier.name.lowercase()}"
                            )
                        }
                    }
                }

                item {
                    BuilderSectionTitle("8. Roof Probe & Paint Livery")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InstrumentPod.entries.forEach { pod ->
                                BuilderChoiceChip(
                                    title = pod.title,
                                    subtitle = "${formatPartDollarLabel(pod.dollarCost, stormConfig.isSandboxMode)} • ${(pod.probeBoost * 100).toInt()}% gain",
                                    selected = spec.pod == pod,
                                    accent = VortexTeal,
                                    onClick = { onSelectPod(pod) },
                                    testTag = "pod_${pod.name.lowercase()}"
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VehicleLivery.entries.forEach { livery ->
                                val isSelected = spec.livery == livery
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BunkerSteel,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Color(livery.accentArgb) else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSelectLivery(livery) }
                                        .testTag("livery_${livery.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(Color(livery.accentArgb))
                                        )
                                        Text(
                                            text = livery.title.substringBefore(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MistWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    BuilderSectionTitle("9. Customized Driver View & In-Cab Stereo")
                }

                item {
                    CustomizedDriverViewCard(
                        spec = spec,
                        musicState = musicState,
                        isSandboxMode = stormConfig.isSandboxMode,
                        onSelectDashboardTheme = onSelectDashboardTheme,
                        onSelectDashLed = onSelectDashLed,
                        onSelectSteeringWheel = onSelectSteeringWheel,
                        onDriverEyeOffsetChanged = onDriverEyeOffsetChanged,
                        onPickMusicFile = {
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                        }
                    )
                }

                item {
                    BuilderSectionTitle("10. Deployable Tornado Probes (${ProbeType.entries.size} Kinds)")
                }

                item {
                    ProbeArsenalCard(
                        selectedProbe = spec.selectedProbeType,
                        isSandboxMode = stormConfig.isSandboxMode,
                        onSelectProbeType = onSelectProbeType
                    )
                }
            }

            // Fixed Bottom Deploy & Drive / Intercept Bar
            Surface(
                color = StormNight,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenSavedGarage,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = BunkerSteel,
                            contentColor = HazardYellow
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("garage_open_save_bays_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save Bays", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bays", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onDeployAndDrive,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarningAmber,
                            contentColor = StormNight
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("deploy_and_drive_button")
                    ) {
                        Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(stringResource(R.string.action_deploy_vehicle), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onDeployAndIntercept,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VortexTeal,
                            contentColor = StormNight
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("deploy_and_intercept_button")
                    ) {
                        Icon(Icons.Rounded.Sensors, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Wind Tunnel", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AeroModeTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else StormSurfaceHigh,
        border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outline),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MistWhite else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AeroDrawPadCard(
    chassis: VehicleChassis,
    currentProfile: List<ProfilePoint>,
    onStrokeFinished: (List<ProfilePoint>) -> Unit,
    onReset: () -> Unit
) {
    val activeStroke = remember { mutableStateListOf<ProfilePoint>() }
    val scaleFactor = (chassis.bodyLength / 1.08f).coerceIn(0.75f, 1.0f)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = BunkerConcrete,
        border = BorderStroke(1.2.dp, DopplerCyan.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bunker Blueprint Pad • ${chassis.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MistWhite
                    )
                    Text(
                        text = "1:1 Pickup Scale (${String.format("%.1fm", chassis.bodyLength * 4.4f)}, ${chassis.wheelCount}x${chassis.wheelCount}) • Draw Rear -> Front Nose",
                        style = MaterialTheme.typography.labelSmall,
                        color = DopplerCyan
                    )
                }
                TextButton(onClick = onReset, modifier = Modifier.testTag("reset_draw_button")) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_clear_drawing), color = WarningAmber)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A1422))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("aero_draw_canvas")
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    activeStroke.clear()
                                    val wF = size.width.toFloat().coerceAtLeast(1f)
                                    val hF = size.height.toFloat().coerceAtLeast(1f)
                                    val baseY = hF * 0.88f
                                    val drawH = hF * 0.80f
                                    val nx = (offset.x / wF).coerceIn(0f, 1f)
                                    val ny = ((baseY - offset.y) / drawH).coerceIn(0.06f, 1.0f)
                                    activeStroke.add(ProfilePoint(nx, ny))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val wF = size.width.toFloat().coerceAtLeast(1f)
                                    val hF = size.height.toFloat().coerceAtLeast(1f)
                                    val baseY = hF * 0.88f
                                    val drawH = hF * 0.80f
                                    val nx = (change.position.x / wF).coerceIn(0f, 1f)
                                    val ny = ((baseY - change.position.y) / drawH).coerceIn(0.06f, 1.0f)
                                    activeStroke.add(ProfilePoint(nx, ny))
                                },
                                onDragEnd = {
                                    if (activeStroke.size >= 3) {
                                        onStrokeFinished(activeStroke.toList())
                                    }
                                    activeStroke.clear()
                                }
                            )
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    // Calibrated CAD Blueprint Grid
                    for (gx in 1..9) {
                        drawLine(Color(0x2238BDF8), Offset(w * gx / 10f, 0f), Offset(w * gx / 10f, h), 1f)
                    }
                    for (gy in 1..5) {
                        drawLine(Color(0x2238BDF8), Offset(0f, h * gy / 6f), Offset(w, h * gy / 6f), 1f)
                    }

                    // Exact 1:1 coordinate frame matching touch input (baseLineY -> topLineY = 0.80f * h)
                    val baseLineY = h * 0.88f
                    val drawH = h * 0.80f
                    drawLine(HazardYellow.copy(alpha = 0.55f), Offset(0f, baseLineY), Offset(w, baseLineY), 2f)

                    val guideSpan = w * (0.64f + 0.28f * scaleFactor)
                    val guideStart = (w - guideSpan) * 0.5f
                    val guideTop = baseLineY - drawH * (0.55f + 0.20f * (chassis.bodyHeight / 0.40f))
                    drawRect(
                        color = Color(0x33FACC15),
                        topLeft = Offset(guideStart, guideTop),
                        size = Size(guideSpan, baseLineY - guideTop),
                        style = Stroke(
                            width = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    )

                    // Ghost wheel-arch references matching selected rig (4 or 6 wheels)
                    val wheelRadius = 17f * scaleFactor
                    val wheelPositions = if (chassis.wheelCount == 6) {
                        listOf(0.18f, 0.45f, 0.80f)
                    } else {
                        listOf(0.20f, 0.80f)
                    }
                    for (frac in wheelPositions) {
                        drawCircle(
                            color = Color(0x4438BDF8),
                            radius = wheelRadius,
                            center = Offset(guideStart + guideSpan * frac, baseLineY - wheelRadius * 0.7f),
                            style = Stroke(width = 2f)
                        )
                    }

                    // Draw saved / active aerodynamic profile polygon using exact same Y formula as touch
                    val displayPts = if (activeStroke.size >= 2) activeStroke else currentProfile
                    if (displayPts.size >= 2) {
                        val poly = Path().apply {
                            moveTo(displayPts.first().x * w, baseLineY)
                            for (p in displayPts) {
                                lineTo(p.x * w, baseLineY - p.y * drawH)
                            }
                            lineTo(displayPts.last().x * w, baseLineY)
                            close()
                        }
                        drawPath(poly, color = DopplerCyan.copy(alpha = 0.25f))
                        val linePath = Path().apply {
                            displayPts.forEachIndexed { i, p ->
                                val px = p.x * w
                                val py = baseLineY - p.y * drawH
                                if (i == 0) moveTo(px, py) else lineTo(px, py)
                            }
                        }
                        drawPath(linePath, color = DopplerCyan, style = Stroke(width = 5.5f, cap = StrokeCap.Round))
                    }
                }
            }
        }
    }
}

@Composable
private fun PostedPhotoAeroCard(
    uploadedPhoto: ImageBitmap?,
    spec: TornadoVehicleSpec,
    onPickAnother: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = StormNight,
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uploadedPhoto != null) {
                Image(
                    bitmap = uploadedPhoto,
                    contentDescription = "Posted vehicle aerodynamics photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp, 58.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spec.photoLabel ?: "Photo Aero Active",
                    style = MaterialTheme.typography.titleMedium,
                    color = MistWhite
                )
                Text(
                    text = "Extracted slope ${spec.effectiveNoseSlope.toInt()}° • Cd ${String.format("%.2f", spec.dragCoefficient)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningAmber
                )
            }
            FilledTonalButton(
                onClick = onPickAnother,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = StormSurfaceHigh,
                    contentColor = WarningAmber
                ),
                modifier = Modifier.testTag("repick_photo_button")
            ) {
                Text("Change")
            }
        }
    }
}

@Composable
private fun AeroWindTunnelPreview(
    spec: TornadoVehicleSpec,
    stormConfig: StormConfig,
    uploadedPhoto: ImageBitmap?,
    weldSparkPulse: Float,
    lastWeldedSlot: WeldSlot?,
    onSparkDecay: (Float) -> Unit
) {
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    val dt = (ns - lastNs) / 1_000_000_000f
                    animTime += dt
                    if (weldSparkPulse > 0f) {
                        onSparkDecay((weldSparkPulse - dt * 2.2f).coerceAtLeast(0f))
                    }
                }
                lastNs = ns
            }
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = Color(0xFF10151C),
        border = BorderStroke(1.dp, HazardYellow.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (spec.aeroSourceMode == AeroSourceMode.PHOTO_SILHOUETTE && uploadedPhoto != null) {
                Image(
                    bitmap = uploadedPhoto,
                    contentDescription = "Photo backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.24f)
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val groundY = h * 0.87f
                val beamY = h * 0.08f
                val postLeftX = w * 0.36f
                val postRightX = w * 0.64f
                val liftGroundY = h * 0.45f

                // 1. Subterranean Bunker Concrete Back Wall, Overhead Gantry Rail & Floodlights
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0C1118), Color(0xFF17202B), Color(0xFF1E2630)),
                        startY = 0f,
                        endY = groundY
                    ),
                    size = Size(w, groundY)
                )
                // Steel bay ribs & concrete column seams
                for (bx in listOf(0.24f, 0.76f)) {
                    drawRect(
                        color = Color(0xFF28323E),
                        topLeft = Offset(w * bx - 5f, 0f),
                        size = Size(10f, groundY)
                    )
                    drawLine(HazardYellow.copy(alpha = 0.45f), Offset(w * bx, 0f), Offset(w * bx, groundY), 1.8f)
                }
                // Overhead I-beam crane rail + rolling chain hoist trolley
                drawRect(Color(0xFF334155), Offset(0f, beamY - 4f), Size(w, 7f))
                val trolleyX = w * (0.48f + 0.04f * sin(animTime * 0.9f))
                drawRect(HazardYellow, Offset(trolleyX - 10f, beamY - 5f), Size(20f, 10f))
                drawLine(Color(0xFF94A3B8), Offset(trolleyX, beamY + 5f), Offset(trolleyX, beamY + 18f), 2f)
                // Overhead bunker sodium floodlight cones
                for (lx in listOf(0.14f, 0.50f, 0.86f)) {
                    drawRect(Color(0xFFFEF08A), Offset(w * lx - 14f, 3f), Size(28f, 4f))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x26FDE047), Color.Transparent),
                            center = Offset(w * lx, 10f),
                            radius = h * 0.70f
                        ),
                        radius = h * 0.70f,
                        center = Offset(w * lx, 10f)
                    )
                }

                // Concrete bunker garage floor + hazard bay markings
                drawRect(BunkerBayFloor, topLeft = Offset(0f, groundY), size = Size(w, h - groundY))
                drawLine(HazardYellow.copy(alpha = 0.75f), Offset(0f, groundY), Offset(w, groundY), strokeWidth = 2.4f)
                drawLine(HazardYellow.copy(alpha = 0.40f), Offset(w * 0.25f, groundY), Offset(w * 0.21f, h), strokeWidth = 2f)
                drawLine(HazardYellow.copy(alpha = 0.40f), Offset(w * 0.75f, groundY), Offset(w * 0.79f, h), strokeWidth = 2f)

                // 2. Parked "Other" Vehicles on the Concrete Floor (Left Pickup + Right Sloped Interceptor)
                // Left Floor Vehicle: 4x4 Pickup Truck facing right toward the lift
                val leftX0 = w * 0.03f
                val leftX1 = w * 0.23f
                val leftW = leftX1 - leftX0
                val leftPickupPath = Path().apply {
                    moveTo(leftX0, groundY - 6f)
                    lineTo(leftX1, groundY - 6f)
                    lineTo(leftX1, groundY - 22f)
                    lineTo(leftX0 + leftW * 0.68f, groundY - 24f)
                    lineTo(leftX0 + leftW * 0.56f, groundY - 40f)
                    lineTo(leftX0 + leftW * 0.34f, groundY - 40f)
                    lineTo(leftX0 + leftW * 0.34f, groundY - 22f)
                    lineTo(leftX0, groundY - 22f)
                    close()
                }
                drawPath(leftPickupPath, color = Color(0xFF334155))
                drawPath(leftPickupPath, color = Color(0xFF94A3B8).copy(alpha = 0.6f), style = Stroke(width = 1.6f))
                drawCircle(Color(0xFF090D12), 7.5f, Offset(leftX0 + leftW * 0.22f, groundY - 7f))
                drawCircle(Color(0xFF64748B), 3.4f, Offset(leftX0 + leftW * 0.22f, groundY - 7f))
                drawCircle(Color(0xFF090D12), 7.5f, Offset(leftX0 + leftW * 0.80f, groundY - 7f))
                drawCircle(Color(0xFF64748B), 3.4f, Offset(leftX0 + leftW * 0.80f, groundY - 7f))

                // Right Floor Vehicle: Sloped Storm Interceptor facing left/right
                val rightX0 = w * 0.77f
                val rightX1 = w * 0.97f
                val rightW = rightX1 - rightX0
                val rightCarPath = Path().apply {
                    moveTo(rightX0, groundY - 6f)
                    lineTo(rightX1, groundY - 6f)
                    lineTo(rightX1 - 4f, groundY - 22f)
                    lineTo(rightX0 + rightW * 0.66f, groundY - 38f)
                    lineTo(rightX0 + rightW * 0.30f, groundY - 38f)
                    lineTo(rightX0 + 6f, groundY - 22f)
                    close()
                }
                drawPath(rightCarPath, color = Color(0xFF991B1B))
                drawPath(rightCarPath, color = Color(0xFFFBBF24).copy(alpha = 0.6f), style = Stroke(width = 1.6f))
                drawCircle(Color(0xFF090D12), 7.5f, Offset(rightX0 + rightW * 0.22f, groundY - 7f))
                drawCircle(Color(0xFF64748B), 3.4f, Offset(rightX0 + rightW * 0.22f, groundY - 7f))
                drawCircle(Color(0xFF090D12), 7.5f, Offset(rightX0 + rightW * 0.78f, groundY - 7f))
                drawCircle(Color(0xFF64748B), 3.4f, Offset(rightX0 + rightW * 0.78f, groundY - 7f))
                drawLine(Color(0xFFCBD5E1), Offset(rightX0 + rightW * 0.50f, groundY - 38f), Offset(rightX0 + rightW * 0.50f, groundY - 54f), 2f)

                // 3. Mechanical & Welding Shop Machines Flanking the Center Lift
                // Left Machine Bay: MIG/TIG Welder Cart + Dual Argon Gas Cylinders
                val welderX = w * 0.265f
                drawRect(Color(0xFF0284C7), Offset(welderX, groundY - 30f), Size(20f, 26f))
                drawCircle(Color(0xFF090D12), 3.5f, Offset(welderX + 4f, groundY - 3f))
                drawCircle(Color(0xFF090D12), 3.5f, Offset(welderX + 16f, groundY - 3f))
                // Two tall shielding gas cylinders
                drawRect(Color(0xFF14B8A6), Offset(welderX + 22f, groundY - 40f), Size(6.5f, 38f))
                drawRect(Color(0xFF64748B), Offset(welderX + 30f, groundY - 36f), Size(6.5f, 34f))

                // Right Machine Bay: Hydraulic Lift Pump Unit + Rolling Red Tool Chest
                val pumpX = w * 0.66f
                drawRect(HazardYellow, Offset(pumpX, groundY - 36f), Size(12f, 34f))
                drawRect(Color(0xFF1E293B), Offset(pumpX + 2f, groundY - 46f), Size(8f, 10f))
                drawLine(Color(0xFF0F172A), Offset(pumpX, groundY - 26f), Offset(postRightX + 4f, groundY - 26f), 2.5f)
                val chestX = w * 0.70f
                drawRect(Color(0xFFDC2626), Offset(chestX, groundY - 32f), Size(22f, 29f))
                for (drawer in 0..3) {
                    drawLine(Color(0xFFE2E8F0), Offset(chestX + 3f, groundY - 26f + drawer * 6f), Offset(chestX + 19f, groundY - 26f + drawer * 6f), 1.4f)
                }

                // 4. Center 2-Post Heavy Hydraulic Vehicle Lift Holding "My Vehicle" Elevated
                // Lift baseplates & vertical steel posts
                drawRect(Color(0xFF1E293B), Offset(postLeftX - 9f, groundY - 5f), Size(18f, 5f))
                drawRect(Color(0xFF1E293B), Offset(postRightX - 9f, groundY - 5f), Size(18f, 5f))
                drawRect(Color(0xFF475569), Offset(postLeftX - 4.5f, beamY + 4f), Size(9f, groundY - beamY - 9f))
                drawRect(Color(0xFF475569), Offset(postRightX - 4.5f, beamY + 4f), Size(9f, groundY - beamY - 9f))
                drawLine(HazardYellow, Offset(postLeftX, beamY + 6f), Offset(postLeftX, groundY - 6f), 2f)
                drawLine(HazardYellow, Offset(postRightX, beamY + 6f), Offset(postRightX, groundY - 6f), 2f)
                // Lift carriage & elevated support platform + hydraulic arms under player vehicle
                drawRect(HazardYellow.copy(alpha = 0.90f), Offset(postLeftX - 6f, liftGroundY - 2f), Size(12f, 18f))
                drawRect(HazardYellow.copy(alpha = 0.90f), Offset(postRightX - 6f, liftGroundY - 2f), Size(12f, 18f))
                drawRect(Color(0xFF64748B), Offset(postLeftX - 2f, liftGroundY + 3f), Size(postRightX - postLeftX + 4f, 6f))
                drawLine(HazardYellow, Offset(postLeftX - 2f, liftGroundY + 3f), Offset(postRightX + 2f, liftGroundY + 3f), 2.5f)

                // Articulated Robotic Welding Arm on floor aiming torch upward toward lifted vehicle
                val botBaseX = postLeftX + 18f
                val botJoint1 = Offset(botBaseX + 14f, groundY - 40f)
                val botTorchTip = Offset(w * 0.45f, liftGroundY + 12f)
                drawRect(Color(0xFFF59E0B), Offset(botBaseX - 8f, groundY - 14f), Size(16f, 14f))
                drawLine(Color(0xFFF97316), Offset(botBaseX, groundY - 14f), botJoint1, strokeWidth = 6f, cap = StrokeCap.Round)
                drawLine(Color(0xFFCBD5E1), botJoint1, botTorchTip, strokeWidth = 4.2f, cap = StrokeCap.Round)
                drawCircle(Color(0xFF334155), 5f, botJoint1)
                drawCircle(if (weldSparkPulse > 0.05f) Color(0xFF38BDF8) else Color(0xFFFDE047), 3.2f, botTorchTip)

                // 5. Elevated Center Bay ("My Vehicle") on the 2-Post Lift!
                val scaleLen = (spec.chassis.bodyLength / 1.08f).coerceIn(0.76f, 1.02f)
                val carLen = w * 0.28f * scaleLen
                val carLeft = (w - carLen) * 0.5f
                val carRight = carLeft + carLen
                val clearancePx = (spec.effectiveClearance * 44f).coerceIn(2f, 20f)
                val chassisBottom = liftGroundY - clearancePx
                val bodyH = (spec.chassis.bodyHeight * 76f)
                val chassisTop = chassisBottom - bodyH
                val slopeOffset = ((75f - spec.effectiveNoseSlope) / 55f) * (carLen * 0.36f)
                val roofFrontX = carRight - slopeOffset - carLen * 0.12f
                val roofRearX = carLeft + carLen * 0.14f
                val roofY = chassisTop - 10f

                val primary = Color(spec.effectivePrimaryArgb)
                val accent = Color(spec.effectiveAccentArgb)
                val welded = spec.weldedParts

                // Wind Tunnel Streamlines passing over lifted vehicle
                val flowColor = if (spec.dragCoefficient <= 0.45f) DopplerCyan else WarningAmber
                for (lineIdx in 0..2) {
                    val yBase = h * (0.14f + lineIdx * 0.10f)
                    val path = Path().apply {
                        for (step in 0..18) {
                            val t = step / 18f
                            val x = w * 0.32f + (w * 0.36f) * (1f - t)
                            val overCar = if (x in (carLeft - 14f)..(carRight + 14f)) {
                                val local = 1f - ((x - carLeft) / carLen).coerceIn(0f, 1f)
                                val deflection = if (lineIdx >= 1) (1f - (spec.effectiveNoseSlope - 20f) / 70f) * 18f else 12f
                                -sin(local * 3.14f) * deflection
                            } else 0f
                            val y = yBase + overCar
                            if (step == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = flowColor.copy(alpha = 0.44f),
                        style = Stroke(
                            width = 1.8f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), animTime * 150f)
                        )
                    )
                }

                if (!spec.underbodySealed) {
                    drawLine(
                        color = SevereCrimson.copy(alpha = 0.78f),
                        start = Offset(carRight + 10f, liftGroundY - 2f),
                        end = Offset(carLeft - 8f, liftGroundY - clearancePx * 0.5f),
                        strokeWidth = 2.4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), animTime * 140f)
                    )
                } else if (spec.isAirbagSlammed) {
                    drawLine(
                        color = VortexTeal.copy(alpha = 0.85f),
                        start = Offset(carLeft + 4f, liftGroundY + 1f),
                        end = Offset(carRight - 4f, liftGroundY + 1f),
                        strokeWidth = 3f
                    )
                }

                // Airbags Suspension bellows preview on lifted frame
                if (spec.hasAirbagSuspension) {
                    val bagCol = when {
                        spec.isAirbagSlammed -> VortexTeal
                        spec.isAirbagHighSingleGap -> WarningAmber
                        else -> DopplerCyan
                    }
                    for (bxFrac in listOf(0.28f, 0.72f)) {
                        val bx = carLeft + carLen * bxFrac
                        drawRect(
                            color = bagCol,
                            topLeft = Offset(bx - 4f, chassisBottom),
                            size = Size(8f, clearancePx.coerceAtLeast(2f))
                        )
                    }
                }

                // Wheels hanging on the elevated lift cradle (6 wheels for TIV-2, 4 for others)
                val wheelXFracs = if (spec.chassis.wheelCount == 6) {
                    listOf(0.18f, 0.46f, 0.80f)
                } else {
                    listOf(0.22f, 0.78f)
                }
                for (wf in wheelXFracs) {
                    val wx = carLeft + carLen * wf
                    val wy = liftGroundY - 5f
                    drawCircle(Color(0xFF0F172A), radius = 8.5f, center = Offset(wx, wy))
                    drawCircle(Color(0xFF475569), radius = 3.8f, center = Offset(wx, wy))
                }

                // Lifted Vehicle Body Silhouette (custom drawn/photo 1:1 OR Starter Pickup / Interceptor Frame)
                if (spec.aeroSourceMode != AeroSourceMode.PRESET_FRAME && spec.customProfile.size >= 4) {
                    val maxDrawnH = bodyH * 1.48f
                    val customPath = Path().apply {
                        moveTo(carLeft, chassisBottom)
                        for (pt in spec.customProfile) {
                            val px = carLeft + pt.x * carLen
                            val py = chassisBottom - pt.y * maxDrawnH
                            lineTo(px, py)
                        }
                        lineTo(carRight, chassisBottom)
                        close()
                    }
                    drawPath(customPath, color = primary)
                    drawPath(customPath, color = accent, style = Stroke(width = 2.2f))
                } else if (spec.chassis == VehicleChassis.STARTER_PICKUP) {
                    val bedX = carLeft + carLen * 0.36f
                    val cabFrontX = carLeft + carLen * 0.70f
                    val hoodY = chassisTop + bodyH * 0.30f
                    val hullPath = Path().apply {
                        moveTo(carLeft, chassisBottom)
                        lineTo(carRight, chassisBottom)
                        lineTo(carRight, hoodY)
                        lineTo(cabFrontX + 6f, hoodY)
                        lineTo(cabFrontX, roofY)
                        lineTo(bedX, roofY)
                        lineTo(bedX, hoodY + 2f)
                        lineTo(carLeft, hoodY + 2f)
                        close()
                    }
                    drawPath(hullPath, color = primary)
                    drawPath(hullPath, color = accent, style = Stroke(width = 2.2f))
                } else {
                    val hullPath = Path().apply {
                        moveTo(carLeft, chassisBottom)
                        lineTo(carRight, chassisBottom)
                        lineTo(roofFrontX, roofY)
                        lineTo(roofRearX, roofY)
                        lineTo(carLeft, chassisTop + 5f)
                        close()
                    }
                    drawPath(hullPath, color = primary)
                    drawPath(hullPath, color = accent, style = Stroke(width = 2.2f))
                }

                // Material Layers Overlay on Lifted Vehicle
                val mats = spec.materials
                if (mats.contains(InterceptorMaterial.TUNGSTEN_BALLAST)) {
                    drawRect(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(carLeft + 8f, chassisBottom - 5f),
                        size = Size(carLen - 16f, 4f)
                    )
                }
                if (mats.contains(InterceptorMaterial.REINFORCED_STEEL)) {
                    drawRect(
                        color = Color(0xFF64748B).copy(alpha = 0.88f),
                        topLeft = Offset(carLeft + 14f, chassisTop + 8f),
                        size = Size(carLen - 34f, (chassisBottom - chassisTop - 12f).coerceAtLeast(5f))
                    )
                }
                if (mats.contains(InterceptorMaterial.LINE_X_CERAMIC)) {
                    drawLine(
                        color = Color(0xFF0F172A),
                        start = Offset(carLeft + 6f, chassisTop + 3f),
                        end = Offset(carRight - 10f, chassisTop + 3f),
                        strokeWidth = 3.5f
                    )
                }
                if (mats.contains(InterceptorMaterial.CARBON_KEVLAR)) {
                    drawLine(
                        color = Color(0xFF14B8A6),
                        start = Offset(roofRearX, roofY + 3f),
                        end = Offset(carRight - 14f, chassisBottom - 8f),
                        strokeWidth = 2.6f
                    )
                }
                if (mats.contains(InterceptorMaterial.POLYCARBONATE_SHIELD)) {
                    drawLine(
                        color = Color(0xFF38BDF8),
                        start = Offset(roofFrontX - 8f, roofY + 2f),
                        end = Offset(carRight - 16f, chassisTop + 3f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
                if (mats.contains(InterceptorMaterial.TITANIUM_RIBS)) {
                    drawLine(Color(0xFFE2E8F0), Offset(roofRearX + 6f, roofY), Offset(roofRearX + 6f, chassisBottom - 3f), 2.5f)
                    drawLine(Color(0xFFE2E8F0), Offset(roofFrontX - 5f, roofY), Offset(roofFrontX - 5f, chassisBottom - 3f), 2.5f)
                }

                // Mesonet, IMAX, Night Vision Camera & Hail Louvers Preview
                val gear = spec.auxGear
                if (gear.contains(AuxGearPart.HAIL_CAGE_LOUVERS)) {
                    drawLine(Color(0xFFCBD5E1), Offset(roofFrontX + 2f, roofY + 3f), Offset(carRight - 12f, chassisTop + 6f), 3f)
                }
                if (spec.hasImaxTurret) {
                    val turretCx = (roofRearX + roofFrontX) * 0.56f
                    drawCircle(Color(0xFFF59E0B), radius = 7.5f, center = Offset(turretCx, roofY - 5f))
                    drawCircle(Color(0xFF38BDF8), radius = 3.2f, center = Offset(turretCx + 3f, roofY - 6f))
                }
                if (spec.hasMesonet) {
                    val mastX = roofRearX + 8f
                    drawLine(Color(0xFF38BDF8), Offset(mastX, roofY), Offset(mastX, roofY - 20f), 2.2f)
                    drawLine(Color(0xFFE2E8F0), Offset(mastX - 6f, roofY - 15f), Offset(mastX + 6f, roofY - 15f), 1.8f)
                    drawCircle(Color(0xFF2DD4BF), radius = 3f, center = Offset(mastX, roofY - 21f))
                }
                if (spec.hasNightVisionCamera) {
                    val nvX = roofFrontX - 2f
                    drawRect(Color(0xFF22C55E), Offset(nvX - 4f, roofY - 8f), Size(9f, 6f))
                    drawCircle(NightVisionGreen, radius = 2.2f, center = Offset(nvX + 3f, roofY - 5f))
                }

                // Welded Parts & Hydraulic Spikes Underneath Lifted Vehicle
                if (welded.contains(WeldSlot.FRONT_WEDGE_NOSE)) {
                    val nose = Path().apply {
                        moveTo(carRight - 3f, chassisBottom)
                        lineTo(carRight + 16f, chassisBottom + 2f)
                        lineTo(carRight - 2f, chassisTop + 6f)
                        close()
                    }
                    drawPath(nose, color = Color(0xFFCBD5E1))
                }
                if (welded.contains(WeldSlot.LEFT_AERO_SKIRT) || welded.contains(WeldSlot.RIGHT_AERO_SKIRT)) {
                    drawRect(
                        color = accent.copy(alpha = 0.85f),
                        topLeft = Offset(carLeft + 10f, chassisBottom - 2f),
                        size = Size(carLen - 20f, clearancePx + 1f)
                    )
                }
                if (welded.contains(WeldSlot.REAR_DIFFUSER)) {
                    drawRect(
                        color = Color(0xFF475569),
                        topLeft = Offset(carLeft - 10f, chassisBottom - 13f),
                        size = Size(12f, 13f)
                    )
                }
                if (welded.contains(WeldSlot.ROOF_SPOILER)) {
                    drawLine(
                        color = WarningAmber,
                        start = Offset(roofRearX - 8f, roofY - 6f),
                        end = Offset(roofRearX + 14f, roofY - 11f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
                if (welded.contains(WeldSlot.FRAME_GUSSETS)) {
                    drawLine(Color(0xFFE2E8F0), Offset(roofRearX, roofY), Offset(carRight - 22f, chassisBottom), strokeWidth = 2.2f)
                    drawLine(Color(0xFFE2E8F0), Offset(roofFrontX, roofY), Offset(carLeft + 22f, chassisBottom), strokeWidth = 2.2f)
                }
                if (welded.contains(WeldSlot.ANCHOR_BRACKETS) || spec.effectiveSpikeCount > 0) {
                    val count = spec.effectiveSpikeCount.coerceAtLeast(2)
                    for (idx in 0 until count) {
                        val t = (idx + 1f) / (count + 1f)
                        val sx = carLeft + 10f + (carLen - 20f) * t
                        drawRect(
                            color = WarningAmber,
                            topLeft = Offset(sx - 3f, chassisBottom - 2f),
                            size = Size(6f, clearancePx * 0.7f + 4f)
                        )
                        val spikePath = Path().apply {
                            moveTo(sx - 2.5f, chassisBottom + clearancePx * 0.65f)
                            lineTo(sx + 2.5f, chassisBottom + clearancePx * 0.65f)
                            lineTo(sx, liftGroundY + 14f)
                            close()
                        }
                        drawPath(spikePath, color = Color(0xFFE2E8F0))
                    }
                }

                // Optics Tint Preview in Bunker Bay Monitor
                when (stormConfig.opticsMode) {
                    CameraOpticsMode.NIGHT_VISION -> {
                        val tint = Color(stormConfig.nightVisionPalette.phosphorArgb)
                        drawRect(tint.copy(alpha = (0.14f * stormConfig.nightVisionGain).coerceIn(0.08f, 0.28f)))
                    }
                    CameraOpticsMode.THERMAL_FLIR -> {
                        drawRect(Color(0x28A855F7))
                    }
                    CameraOpticsMode.IMAX_CINEMA -> {
                        drawRect(Color.Black, topLeft = Offset.Zero, size = Size(w, 7f))
                        drawRect(Color.Black, topLeft = Offset(0f, h - 7f), size = Size(w, 7f))
                    }
                    CameraOpticsMode.STANDARD -> Unit
                }

                // Welding Spark Burst from Robotic Welding Arm & Welded Slot
                if (weldSparkPulse > 0.01f) {
                    val sparkCenter = when (lastWeldedSlot) {
                        WeldSlot.FRONT_WEDGE_NOSE -> Offset(carRight + 8f, chassisBottom - 6f)
                        WeldSlot.REAR_DIFFUSER -> Offset(carLeft - 5f, chassisBottom - 8f)
                        WeldSlot.ROOF_SPOILER -> Offset(roofRearX + 5f, roofY - 8f)
                        WeldSlot.ANCHOR_BRACKETS -> Offset(carLeft + carLen * 0.48f, liftGroundY + 8f)
                        else -> botTorchTip
                    }
                    for (i in 0..12) {
                        val ang = i * 0.56f + animTime * 14f
                        val dist = (1f - weldSparkPulse) * 32f + 5f
                        drawCircle(
                            color = if (i % 2 == 0) Color(0xFFFDE047) else FireEmber,
                            radius = 3.5f * weldSparkPulse,
                            center = Offset(
                                sparkCenter.x + cos(ang) * dist,
                                sparkCenter.y + sin(ang) * dist
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AeroSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = MistWhite)
            Text(text = valueText, style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = StormNight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun WeldPartStationCard(
    slot: WeldSlot,
    isWelded: Boolean,
    isSandboxMode: Boolean,
    onToggleWeld: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isWelded) VortexTeal.copy(alpha = 0.13f) else StormSurfaceHigh,
        border = BorderStroke(
            width = if (isWelded) 1.5.dp else 1.dp,
            color = if (isWelded) VortexTeal else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weld_card_${slot.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = slot.zoneLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isWelded) VortexTeal else WarningAmber
                    )
                    Text(
                        text = "• ${formatPartDollarLabel(slot.dollarCost, isSandboxMode)} • ${slot.weldTimeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NightVisionGreen
                    )
                }
                Text(text = slot.title, style = MaterialTheme.typography.titleMedium, color = MistWhite)
                Text(
                    text = slot.aeroEffect,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            FilledTonalButton(
                onClick = onToggleWeld,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isWelded) VortexTeal.copy(alpha = 0.25f) else WarningAmber.copy(alpha = 0.22f),
                    contentColor = if (isWelded) VortexTeal else WarningAmber
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("weld_btn_${slot.name.lowercase()}")
            ) {
                Icon(
                    imageVector = if (isWelded) Icons.Rounded.CheckCircle else Icons.Rounded.Whatshot,
                    contentDescription = if (isWelded) "Welded" else "Weld part",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isWelded) "Welded" else formatPartDollarLabel(slot.dollarCost, isSandboxMode),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StatBadge(icon: ImageVector, label: String, value: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.labelMedium, color = MistWhite)
        }
    }
}

@Composable
private fun BuilderSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun BuilderChoiceChip(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else StormSurfaceHigh,
        border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = MistWhite)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AuxGearPartCard(
    part: AuxGearPart,
    isEquipped: Boolean,
    isSandboxMode: Boolean,
    onToggle: () -> Unit
) {
    val accent = Color(part.accentArgb)
    val icon = when (part) {
        AuxGearPart.MESONET_STATION -> Icons.Rounded.Thermostat
        AuxGearPart.IMAX_DOME -> Icons.Rounded.Videocam
        AuxGearPart.NIGHT_VISION_CAMERA -> Icons.Rounded.Visibility
        AuxGearPart.HAIL_CAGE_LOUVERS -> Icons.Rounded.Shield
    }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isEquipped) accent.copy(alpha = 0.14f) else BunkerSteel,
        border = BorderStroke(
            width = if (isEquipped) 1.5.dp else 1.dp,
            color = if (isEquipped) accent else Color(0xFF334155)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("aux_gear_card_${part.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = icon, contentDescription = part.title, tint = accent, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = part.title, style = MaterialTheme.typography.titleMedium, color = MistWhite)
                        Text(
                            text = formatPartDollarLabel(part.dollarCost, isSandboxMode),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NightVisionGreen
                        )
                    }
                    Text(
                        text = part.specNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onToggle,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isEquipped) accent.copy(alpha = 0.25f) else StormNight,
                    contentColor = if (isEquipped) accent else MistWhite
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("aux_gear_btn_${part.name.lowercase()}")
            ) {
                Text(if (isEquipped) "Owned" else formatPartDollarLabel(part.dollarCost, isSandboxMode), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CameraOpticsCustomizerCard(
    stormConfig: StormConfig,
    onSelectOpticsMode: (CameraOpticsMode) -> Unit,
    onSelectNvPalette: (NightVisionPalette) -> Unit,
    onNightVisionGainChanged: (Float) -> Unit,
    onToggleMesonetHud: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = BunkerSteel,
        border = BorderStroke(1.dp, NightVisionGreen.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = NightVisionGreen, modifier = Modifier.size(20.dp))
                Text(
                    text = "Night Vision, Thermal & IMAX Camera Customization",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MistWhite
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CameraOpticsMode.entries.forEach { mode ->
                    val selected = stormConfig.opticsMode == mode
                    val accent = when (mode) {
                        CameraOpticsMode.STANDARD -> DopplerCyan
                        CameraOpticsMode.NIGHT_VISION -> Color(stormConfig.nightVisionPalette.phosphorArgb)
                        CameraOpticsMode.THERMAL_FLIR -> FireEmber
                        CameraOpticsMode.IMAX_CINEMA -> HazardYellow
                    }
                    BuilderChoiceChip(
                        title = mode.title,
                        subtitle = mode.shortLabel,
                        selected = selected,
                        accent = accent,
                        onClick = { onSelectOpticsMode(mode) },
                        testTag = "optics_mode_${mode.name.lowercase()}"
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NightVisionPalette.entries.forEach { pal ->
                    val selected = stormConfig.nightVisionPalette == pal
                    val swatch = Color(pal.phosphorArgb)
                    Surface(
                        shape = CircleShape,
                        color = if (selected) swatch.copy(alpha = 0.22f) else StormNight,
                        border = BorderStroke(1.dp, if (selected) swatch else Color(0xFF334155)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectNvPalette(pal) }
                            .testTag("nv_palette_${pal.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                            )
                            Text(pal.title, style = MaterialTheme.typography.labelMedium, color = MistWhite)
                        }
                    }
                }
            }

            AeroSliderRow(
                label = "Night Vision Sensor Gain",
                valueText = String.format("%.1fx", stormConfig.nightVisionGain),
                value = stormConfig.nightVisionGain,
                range = 0.6f..1.6f,
                accent = Color(stormConfig.nightVisionPalette.phosphorArgb),
                onValueChange = onNightVisionGainChanged,
                testTag = "slider_nv_gain"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleMesonetHud)
                    .testTag("toggle_mesonet_hud"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Mesonet Atmospheric HUD",
                    style = MaterialTheme.typography.labelLarge,
                    color = MistWhite
                )
                Switch(
                    checked = stormConfig.showMesonetHud,
                    onCheckedChange = { onToggleMesonetHud() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = StormNight,
                        checkedTrackColor = DopplerCyan
                    )
                )
            }
        }
    }
}

@Composable
private fun MaterialLayerCard(
    material: InterceptorMaterial,
    isAdded: Boolean,
    isSandboxMode: Boolean,
    onToggle: () -> Unit
) {
    val accent = Color(material.tintArgb)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isAdded) DopplerCyan.copy(alpha = 0.14f) else BunkerSteel,
        border = BorderStroke(
            width = if (isAdded) 1.5.dp else 1.dp,
            color = if (isAdded) DopplerCyan else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("material_card_${material.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = material.title, style = MaterialTheme.typography.titleMedium, color = MistWhite)
                        Text(
                            text = formatPartDollarLabel(material.dollarCost, isSandboxMode),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NightVisionGreen
                        )
                    }
                    Text(
                        text = material.specNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onToggle,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isAdded) DopplerCyan.copy(alpha = 0.24f) else StormNight,
                    contentColor = if (isAdded) DopplerCyan else MistWhite
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("material_btn_${material.name.lowercase()}")
            ) {
                Text(if (isAdded) "Added" else formatPartDollarLabel(material.dollarCost, isSandboxMode), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CustomTornadoRatingDialog(
    currentRating: Float,
    isPremiumStorm: Boolean,
    onDismiss: () -> Unit,
    onTogglePremium: () -> Unit,
    onApplyRating: (Float, Boolean) -> Unit
) {
    var draftRating by remember(currentRating) { mutableFloatStateOf(currentRating) }
    var textValue by remember(currentRating) {
        mutableStateOf(String.format("%.1f", currentRating))
    }
    val maxCap = if (isPremiumStorm) 8.1f else 7.0f

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StormSlate,
        titleContentColor = MistWhite,
        textContentColor = MistWhite,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.action_custom_rating), style = MaterialTheme.typography.headlineSmall)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isPremiumStorm) Ef8PremiumColor.copy(alpha = 0.2f) else Ef7Color.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (isPremiumStorm) Ef8PremiumColor else Ef7Color)
                ) {
                    Text(
                        text = formatTornadoRating(draftRating),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isPremiumStorm && draftRating > 7.0f) Ef8PremiumColor else MistWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isPremiumStorm) {
                        "Premium Hyper-Storm active: set any rating up to F8.1."
                    } else {
                        "Standard max rating is F7.0. Unlock Premium for ₱699.00 PHP to reach F8.1."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Premium F8.1 Real-Money ₱699 Lock Card
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isPremiumStorm) Ef8PremiumColor.copy(alpha = 0.14f) else StormNight,
                    border = BorderStroke(1.dp, if (isPremiumStorm) Ef8PremiumColor else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTogglePremium() }
                        .testTag("premium_rating_switch")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Ef8PremiumColor)
                            Column {
                                Text(stringResource(R.string.action_premium_storm), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (isPremiumStorm) "Max F8.1 Unlocked" else "Real-money unlock: ₱699.00 PHP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Ef8PremiumColor
                                )
                            }
                        }
                        if (isPremiumStorm) {
                            Switch(
                                checked = true,
                                onCheckedChange = { onTogglePremium() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = StormNight,
                                    checkedTrackColor = Ef8PremiumColor
                                )
                            )
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = Ef8PremiumColor
                            ) {
                                Text(
                                    text = "₱699",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StormNight,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Fine 0.1 Step Slider
                Slider(
                    value = draftRating.coerceIn(0f, maxCap),
                    onValueChange = { v ->
                        val stepped = (kotlin.math.round(v * 10f) / 10f).coerceIn(0f, maxCap)
                        draftRating = stepped
                        textValue = String.format("%.1f", stepped)
                    },
                    valueRange = 0f..maxCap,
                    colors = SliderDefaults.colors(
                        thumbColor = if (draftRating > 7.0f) Ef8PremiumColor else Ef7Color,
                        activeTrackColor = if (draftRating > 7.0f) Ef8PremiumColor else Ef7Color,
                        inactiveTrackColor = StormNight
                    ),
                    modifier = Modifier.testTag("custom_rating_slider")
                )

                // Direct Custom Number Input (e.g. 4.8, 7.0, 8.1)
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { raw ->
                        textValue = raw
                        val parsed = raw.toFloatOrNull()
                        if (parsed != null) {
                            draftRating = parsed.coerceIn(0f, maxCap)
                        }
                    },
                    label = { Text("Enter custom F-rating (0.0 – ${if (isPremiumStorm) "8.1" else "7.0"})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_rating_input")
                )

                // Quick Preset Ratings
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(2.5f to "F2.5", 5.0f to "F5", 7.0f to "F7", 8.1f to "F8.1★ ₱699").forEach { (valF, lbl) ->
                        val needsPremium = valF > 7.0f
                        Surface(
                            shape = CircleShape,
                            color = if (needsPremium) Ef8PremiumColor.copy(alpha = 0.2f) else StormSurfaceHigh,
                            border = BorderStroke(1.dp, if (needsPremium) Ef8PremiumColor else VortexTeal),
                            modifier = Modifier
                                .clickable {
                                    if (needsPremium && !isPremiumStorm) {
                                        onTogglePremium()
                                    } else {
                                        draftRating = valF
                                        textValue = String.format("%.1f", valF)
                                    }
                                }
                                .testTag("preset_rating_${valF}")
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (needsPremium) Ef8PremiumColor else MistWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = textValue.toFloatOrNull() ?: draftRating
                    onApplyRating(parsed, isPremiumStorm)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = VortexTeal, contentColor = StormNight),
                modifier = Modifier.testTag("apply_custom_rating_button")
            ) {
                Text("Apply Rating", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MistWhite)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StormLabSheet(
    config: StormConfig,
    isPremiumUnlocked: Boolean,
    onDismiss: () -> Unit,
    onToggleSandboxMode: () -> Unit,
    onTogglePremiumStorm: () -> Unit,
    onToggleFirenado: () -> Unit,
    onToggleTwinVortex: () -> Unit,
    onToggleAutoRoam: () -> Unit,
    onToggleCyclicTornado: () -> Unit,
    onTriggerNewTornado: () -> Unit,
    onToggleSupercellWeather: () -> Unit,
    onToggleSlowMotion: () -> Unit,
    onToggleScreenShake: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StormSlate,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.sheet_storm_lab_title),
                style = MaterialTheme.typography.headlineSmall
            )
            LabToggleRow(
                icon = Icons.Rounded.Tune,
                tint = WarningAmber,
                title = "Sandbox Mode",
                description = if (config.isSandboxMode) {
                    "ON: Free storm sandbox (do not earn money on intercepts)"
                } else {
                    "OFF: Chase Mode active (earn money when intercepting tornadoes)"
                },
                checked = config.isSandboxMode,
                onCheckedChange = onToggleSandboxMode,
                testTag = "toggle_sandbox_mode"
            )
            LabToggleRow(
                icon = Icons.Rounded.AutoAwesome,
                tint = Ef8PremiumColor,
                title = if (isPremiumUnlocked) {
                    stringResource(R.string.toggle_premium_storm)
                } else {
                    "Premium Hyper-Storm (₱699.00 PHP)"
                },
                description = if (isPremiumUnlocked) {
                    stringResource(R.string.toggle_premium_storm_desc)
                } else {
                    "Requires real-money ₱699.00 Google Play purchase to unlock F7.1–F8.1"
                },
                checked = config.isPremiumStorm,
                onCheckedChange = onTogglePremiumStorm,
                testTag = "toggle_premium_storm"
            )
            LabToggleRow(
                icon = Icons.Rounded.LocalFireDepartment,
                tint = FireEmber,
                title = stringResource(R.string.toggle_firenado),
                description = stringResource(R.string.toggle_firenado_desc),
                checked = config.isFirenado,
                onCheckedChange = onToggleFirenado,
                testTag = "toggle_firenado"
            )
            LabToggleRow(
                icon = Icons.Rounded.Cyclone,
                tint = VortexTeal,
                title = stringResource(R.string.toggle_twin_vortex),
                description = stringResource(R.string.toggle_twin_vortex_desc),
                checked = config.isTwinVortex,
                onCheckedChange = onToggleTwinVortex,
                testTag = "toggle_twin_vortex"
            )
            LabToggleRow(
                icon = Icons.Rounded.Explore,
                tint = DopplerCyan,
                title = stringResource(R.string.toggle_auto_roam),
                description = stringResource(R.string.toggle_auto_roam_desc),
                checked = config.isAutoRoam,
                onCheckedChange = onToggleAutoRoam,
                testTag = "toggle_auto_roam"
            )
            LabToggleRow(
                icon = Icons.Rounded.Cyclone,
                tint = WarningAmber,
                title = "Cyclic Tornado Formation",
                description = "Vortex ropes out and forms fresh funnel touchdowns automatically",
                checked = config.isCyclicTornado,
                onCheckedChange = onToggleCyclicTornado,
                testTag = "toggle_cyclic_tornado"
            )
            Button(
                onClick = {
                    onTriggerNewTornado()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = VortexTeal, contentColor = StormNight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Form New Tornado Now", fontWeight = FontWeight.Bold)
            }
            LabToggleRow(
                icon = Icons.Rounded.Bolt,
                tint = WarningAmber,
                title = stringResource(R.string.toggle_supercell_rain),
                description = stringResource(R.string.toggle_supercell_rain_desc),
                checked = config.isSupercellWeather,
                onCheckedChange = onToggleSupercellWeather,
                testTag = "toggle_supercell_weather"
            )
            LabToggleRow(
                icon = Icons.Rounded.SlowMotionVideo,
                tint = VortexTeal,
                title = stringResource(R.string.toggle_slow_motion),
                description = stringResource(R.string.toggle_slow_motion_desc),
                checked = config.isSlowMotion,
                onCheckedChange = onToggleSlowMotion,
                testTag = "toggle_slow_motion"
            )
            LabToggleRow(
                icon = Icons.Rounded.Vibration,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                title = stringResource(R.string.toggle_screen_shake),
                description = stringResource(R.string.toggle_screen_shake_desc),
                checked = config.isScreenShakeEnabled,
                onCheckedChange = onToggleScreenShake,
                testTag = "toggle_screen_shake"
            )
        }
    }
}

@Composable
private fun LabToggleRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: () -> Unit,
    testTag: String
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = StormSurfaceHigh,
        border = BorderStroke(1.dp, if (checked) tint.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCheckedChange)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = { onCheckedChange() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = StormNight,
                    checkedTrackColor = tint
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetsSheet(
    currentPreset: ScenarioPreset,
    onDismiss: () -> Unit,
    onSelectPreset: (ScenarioPreset) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StormSlate,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.sheet_presets_title),
                style = MaterialTheme.typography.headlineSmall
            )
            ScenarioPreset.entries.forEach { preset ->
                val isSelected = preset == currentPreset
                val icon = when (preset) {
                    ScenarioPreset.HIGHWAY_CITY_BUNKER -> Icons.Rounded.LocationCity
                    ScenarioPreset.STORM_PLAINS -> Icons.Rounded.Landscape
                    ScenarioPreset.PRAIRIE_TOWN -> Icons.Rounded.Apartment
                    ScenarioPreset.HEARTLAND_FARM -> Icons.Rounded.Agriculture
                    ScenarioPreset.INDUSTRIAL_YARD -> Icons.Rounded.Factory
                    ScenarioPreset.OPEN_PLAINS -> Icons.Rounded.Landscape
                }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) VortexTeal.copy(alpha = 0.14f) else StormSurfaceHigh,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) VortexTeal else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectPreset(preset) }
                        .testTag("preset_card_${preset.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = preset.title,
                            tint = if (isSelected) VortexTeal else WarningAmber,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = preset.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AirbagsSuspensionCard(
    spec: TornadoVehicleSpec,
    isSandboxMode: Boolean,
    onToggleAirbags: () -> Unit,
    onAirbagPressureChanged: (Float) -> Unit
) {
    val accent = when {
        !spec.hasAirbagSuspension -> MaterialTheme.colorScheme.onSurfaceVariant
        spec.isAirbagSlammed -> VortexTeal
        spec.isAirbagHighSingleGap -> WarningAmber
        else -> DopplerCyan
    }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = BunkerSteel,
        border = BorderStroke(1.dp, if (spec.hasAirbagSuspension) accent.copy(alpha = 0.7f) else Color(0xFF334155)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleAirbags)
                    .testTag("airbags_toggle_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Airbags Suspension • ${formatPartDollarLabel(AIRBAG_SUSPENSION_COST, isSandboxMode)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MistWhite
                    )
                    Text(
                        text = if (spec.hasAirbagSuspension) {
                            "${spec.airbagStatusLabel} • Very low slams to tarmac; high leaves single gap"
                        } else {
                            "Enable air suspension to slam ground-flush or lift single gap"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
                Switch(
                    checked = spec.hasAirbagSuspension,
                    onCheckedChange = { onToggleAirbags() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = StormNight,
                        checkedTrackColor = accent
                    ),
                    modifier = Modifier.testTag("airbags_switch")
                )
            }

            if (spec.hasAirbagSuspension) {
                AeroSliderRow(
                    label = "Airbag PSI Setting",
                    valueText = "${spec.airbagPressurePsi.toInt()} PSI (${String.format("%.2fm", spec.effectiveClearance)})",
                    value = spec.airbagPressurePsi,
                    range = 0f..120f,
                    accent = accent,
                    onValueChange = onAirbagPressureChanged,
                    testTag = "slider_airbag_psi"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple(0f, "Slam 0 PSI", VortexTeal),
                        Triple(45f, "Cruise 45", DopplerCyan),
                        Triple(110f, "High Gap 110", WarningAmber)
                    ).forEach { (psiVal, label, col) ->
                        val active = kotlin.math.abs(spec.airbagPressurePsi - psiVal) <= 10f
                        Surface(
                            shape = CircleShape,
                            color = if (active) col.copy(alpha = 0.24f) else StormNight,
                            border = BorderStroke(1.dp, if (active) col else Color(0xFF334155)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { onAirbagPressureChanged(psiVal) }
                                .testTag("airbag_preset_${psiVal.toInt()}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) col else MistWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomizedDriverViewCard(
    spec: TornadoVehicleSpec,
    musicState: MusicPlayerUiState,
    isSandboxMode: Boolean,
    onSelectDashboardTheme: (DashboardTheme) -> Unit,
    onSelectDashLed: (DashLedPalette) -> Unit,
    onSelectSteeringWheel: (SteeringWheelStyle) -> Unit,
    onDriverEyeOffsetChanged: (Float) -> Unit,
    onPickMusicFile: () -> Unit
) {
    val ledColor = Color(spec.dashLedPalette.ledArgb)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = BunkerSteel,
        border = BorderStroke(1.dp, ledColor.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Customized Driver View",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ledColor
                )
                Text(
                    text = spec.dashboardTheme.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MistWhite
                )
            }

            // Dashboard Material Selection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardTheme.entries.forEach { theme ->
                    BuilderChoiceChip(
                        title = theme.title,
                        subtitle = "${formatPartDollarLabel(theme.dollarCost, isSandboxMode)} • ${theme.subtitle}",
                        selected = spec.dashboardTheme == theme,
                        accent = ledColor,
                        onClick = { onSelectDashboardTheme(theme) },
                        testTag = "dash_theme_${theme.name.lowercase()}"
                    )
                }
            }

            // LED Backlight Palette
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashLedPalette.entries.forEach { pal ->
                    val selected = spec.dashLedPalette == pal
                    val col = Color(pal.ledArgb)
                    Surface(
                        shape = CircleShape,
                        color = if (selected) col.copy(alpha = 0.24f) else StormNight,
                        border = BorderStroke(1.dp, if (selected) col else Color(0xFF334155)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectDashLed(pal) }
                            .testTag("dash_led_${pal.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(col)
                            )
                            Text(pal.title, style = MaterialTheme.typography.labelSmall, color = MistWhite)
                        }
                    }
                }
            }

            // Steering Wheel Style
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SteeringWheelStyle.entries.forEach { wheel ->
                    BuilderChoiceChip(
                        title = wheel.title,
                        subtitle = "${formatPartDollarLabel(wheel.dollarCost, isSandboxMode)} • ${wheel.subtitle}",
                        selected = spec.steeringWheelStyle == wheel,
                        accent = WarningAmber,
                        onClick = { onSelectSteeringWheel(wheel) },
                        testTag = "wheel_style_${wheel.name.lowercase()}"
                    )
                }
            }

            AeroSliderRow(
                label = "Driver Seat Height Offset",
                valueText = "${if (spec.driverEyeOffset >= 0f) "+" else ""}${String.format("%.2fm", spec.driverEyeOffset)}",
                value = spec.driverEyeOffset,
                range = -0.25f..0.25f,
                accent = ledColor,
                onValueChange = onDriverEyeOffsetChanged,
                testTag = "slider_driver_eye"
            )

            // Load Music File to Dash Stereo
            FilledTonalButton(
                onClick = onPickMusicFile,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = StormNight,
                    contentColor = DopplerCyan
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("builder_load_music_button")
            ) {
                Icon(Icons.Rounded.LibraryMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (musicState.hasTrack) "Loaded: ${musicState.trackName}" else "Load Audio Track (.mp3 / .wav)",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ProbeArsenalCard(
    selectedProbe: ProbeType,
    isSandboxMode: Boolean,
    onSelectProbeType: (ProbeType) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = BunkerSteel,
        border = BorderStroke(1.dp, DopplerCyan.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Radar, contentDescription = null, tint = DopplerCyan, modifier = Modifier.size(20.dp))
                Text(
                    text = "Select Probe Pod to Deploy in Core",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MistWhite
                )
            }
            ProbeType.entries.forEach { probe ->
                val active = selectedProbe == probe
                val col = Color(probe.tintArgb)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) col.copy(alpha = 0.18f) else StormNight,
                    border = BorderStroke(1.dp, if (active) col else Color(0xFF334155)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectProbeType(probe) }
                        .testTag("probe_select_${probe.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${probe.title} (${formatPartDollarLabel(probe.dollarCost, isSandboxMode)})", style = MaterialTheme.typography.labelLarge, color = MistWhite)
                            Text(
                                probe.specNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (active) "EQUIPPED" else "${probe.dataMultiplier}x",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = col
                        )
                    }
                }
            }
        }
    }
}

private fun formatPartDollarLabel(cost: Int, isSandboxMode: Boolean = false): String =
    if (isSandboxMode || cost <= 0) "FREE" else "$${formatCommaDollars(cost.toLong())}"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizedDriverViewSheet(
    spec: TornadoVehicleSpec,
    stormConfig: StormConfig,
    musicState: MusicPlayerUiState,
    onDismiss: () -> Unit,
    onSelectDashboardTheme: (DashboardTheme) -> Unit,
    onSelectDashLed: (DashLedPalette) -> Unit,
    onSelectSteeringWheel: (SteeringWheelStyle) -> Unit,
    onDriverEyeOffsetChanged: (Float) -> Unit,
    onToggleWipers: () -> Unit,
    onToggleAirbags: () -> Unit,
    onAirbagPressureChanged: (Float) -> Unit,
    onLoadMusicFile: (android.content.Context, android.net.Uri) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onLoadMusicFile(context, uri)
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BunkerConcrete,
        contentColor = MistWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Customized Driver View",
                style = MaterialTheme.typography.headlineSmall,
                color = HazardYellow,
                fontWeight = FontWeight.Bold
            )

            CustomizedDriverViewCard(
                spec = spec,
                musicState = musicState,
                isSandboxMode = stormConfig.isSandboxMode,
                onSelectDashboardTheme = onSelectDashboardTheme,
                onSelectDashLed = onSelectDashLed,
                onSelectSteeringWheel = onSelectSteeringWheel,
                onDriverEyeOffsetChanged = onDriverEyeOffsetChanged,
                onPickMusicFile = { audioPickerLauncher.launch(arrayOf("audio/*")) }
            )

            AirbagsSuspensionCard(
                spec = spec,
                isSandboxMode = stormConfig.isSandboxMode,
                onToggleAirbags = onToggleAirbags,
                onAirbagPressureChanged = onAirbagPressureChanged
            )

            LabToggleRow(
                icon = Icons.Rounded.Air,
                tint = DopplerCyan,
                title = "Windshield Rain Wipers",
                description = "Animated dual wipers across cab windshield",
                checked = stormConfig.wipersEnabled,
                onCheckedChange = onToggleWipers,
                testTag = "driver_wipers_toggle"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedGarageBaysSheet(
    currentSpec: TornadoVehicleSpec,
    stormConfig: StormConfig,
    bankrollDollars: Long,
    slots: List<SavedGarageSlot?>,
    shopAlertMessage: String?,
    onDismiss: () -> Unit,
    onDismissShopAlert: () -> Unit,
    onSaveToSlot: (Int, String) -> Unit,
    onRenameSlot: (Int, String) -> Unit,
    onReleaseSlot: (Int) -> Unit,
    onClearSlot: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingSlotNumber by remember { mutableStateOf<Int?>(null) }
    var editingIsSaveAction by remember { mutableStateOf(true) }
    var draftVehicleName by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BunkerConcrete,
        contentColor = MistWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .navigationBarsPadding()
        ) {
            // Bunker Garage Hazard Trim
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            ) {
                drawRect(color = Color(0xFF0B0E12))
                val stripeW = 24f
                var x = -size.height
                while (x < size.width + size.height) {
                    val path = Path().apply {
                        moveTo(x, size.height)
                        lineTo(x + stripeW * 0.55f, size.height)
                        lineTo(x + stripeW * 0.55f + size.height, 0f)
                        lineTo(x + size.height, 0f)
                        close()
                    }
                    drawPath(path, color = HazardYellow.copy(alpha = 0.85f))
                    x += stripeW
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BUNKER STORAGE BAYS (01–0$GARAGE_SLOT_COUNT)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = HazardYellow
                        )
                        Text(
                            text = "Current Rig: ${currentSpec.chassis.title} • ${currentSpec.maxSafeWindMph} mph • ${currentSpec.maxHp} HP • ${currentSpec.installedPartCount}p",
                            style = MaterialTheme.typography.labelSmall,
                            color = DopplerCyan
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NightVisionGreen.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, NightVisionGreen.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = if (stormConfig.isSandboxMode) "SANDBOX FREE" else "$${formatCommaDollars(bankrollDollars)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NightVisionGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }

                if (shopAlertMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SevereCrimson.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, SevereCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onDismissShopAlert)
                            .testTag("garage_bays_alert")
                    ) {
                        Text(
                            text = shopAlertMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("garage_bays_list"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(GARAGE_SLOT_COUNT) { idx ->
                    val slotNum = idx + 1
                    val saved = slots.getOrNull(idx)
                    val bayCode = if (slotNum < 10) "0$slotNum" else "$slotNum"
                    val accent = saved?.let { Color(it.spec.effectiveAccentArgb) } ?: Color(0xFF475569)

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (saved != null) StormNight else BunkerSteel.copy(alpha = 0.55f),
                        border = BorderStroke(
                            width = if (saved != null) 1.5.dp else 1.dp,
                            color = if (saved != null) accent.copy(alpha = 0.8f) else Color(0xFF334155)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("garage_bay_card_$slotNum")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Garage Bay Roll-Up Shutter Door Top Header with Number Plate
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (saved != null) Color(0xFF141C26) else Color(0xFF10151D))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Stenciled Concrete Garage Bay Number Badge
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (saved != null) HazardYellow else Color(0xFF283342),
                                            border = BorderStroke(1.dp, Color(0xFF0F172A))
                                        ) {
                                            Text(
                                                text = "BAY $bayCode",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Black,
                                                color = if (saved != null) StormNight else MistWhite,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                            )
                                        }

                                        if (saved != null) {
                                            Column {
                                                Text(
                                                    text = saved.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MistWhite
                                                )
                                                Text(
                                                    text = "${saved.spec.chassis.title} • ${saved.spec.maxSafeWindMph} mph limit • ${saved.spec.maxHp} HP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DopplerCyan
                                                )
                                            }
                                        } else {
                                            Column {
                                                Text(
                                                    text = "EMPTY GARAGE BAY #$bayCode",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "Park & save your current build on purpose",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    if (saved != null) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    editingSlotNumber = slotNum
                                                    editingIsSaveAction = false
                                                    draftVehicleName = saved.name
                                                },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("rename_bay_$slotNum")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Rename Vehicle in Bay $bayCode",
                                                    tint = HazardYellow,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onClearSlot(slotNum) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("clear_bay_$slotNum")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Delete,
                                                    contentDescription = "Clear Bay $bayCode",
                                                    tint = SevereCrimson,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (saved != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${saved.spec.installedPartCount}p • ${formatCommaDollars(saved.spec.totalWeightLbs.toLong())} lb • ${saved.spec.effectiveSpikeCount} Spikes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistWhite,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilledTonalButton(
                                        onClick = {
                                            editingSlotNumber = slotNum
                                            editingIsSaveAction = true
                                            draftVehicleName = saved.name
                                        },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = BunkerSteel,
                                            contentColor = HazardYellow
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("overwrite_bay_$slotNum")
                                    ) {
                                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Save Here", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onReleaseSlot(slotNum) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = VortexTeal,
                                            contentColor = StormNight
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("release_bay_$slotNum")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Release", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = {
                                            editingSlotNumber = slotNum
                                            editingIsSaveAction = true
                                            draftVehicleName = "${currentSpec.chassis.title} #$slotNum"
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = HazardYellow,
                                            contentColor = StormNight
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("save_to_bay_$slotNum")
                                    ) {
                                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Save Vehicle to Bay $bayCode", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val targetSlot = editingSlotNumber
    if (targetSlot != null) {
        val bayLabel = if (targetSlot < 10) "0$targetSlot" else "$targetSlot"
        AlertDialog(
            onDismissRequest = { editingSlotNumber = null },
            containerColor = StormNight,
            titleContentColor = HazardYellow,
            textContentColor = MistWhite,
            title = {
                Text(
                    text = if (editingIsSaveAction) "Save Vehicle in Bay $bayLabel" else "Rename Vehicle in Bay $bayLabel",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (editingIsSaveAction) {
                            "Give this ${currentSpec.chassis.title} build a custom name before parking it in Bay $bayLabel."
                        } else {
                            "Enter a new custom name for Bay $bayLabel."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MistWhite
                    )
                    OutlinedTextField(
                        value = draftVehicleName,
                        onValueChange = { draftVehicleName = it.take(28) },
                        label = { Text("Vehicle Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bay_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editingIsSaveAction) {
                            onSaveToSlot(targetSlot, draftVehicleName)
                        } else {
                            onRenameSlot(targetSlot, draftVehicleName)
                        }
                        editingSlotNumber = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HazardYellow, contentColor = StormNight),
                    modifier = Modifier.testTag("bay_name_confirm_button")
                ) {
                    Text(if (editingIsSaveAction) "Save Vehicle" else "Save Name", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSlotNumber = null }) {
                    Text("Cancel", color = MistWhite)
                }
            }
        )
    }
}

