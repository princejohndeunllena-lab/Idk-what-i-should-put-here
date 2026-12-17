package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocalCarWash
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.MusicPlayerUiState
import com.example.simulation.AuxGearPart
import com.example.simulation.ProbeType
import com.example.simulation.SteeringWheelStyle
import com.example.simulation.StormConfig
import com.example.simulation.TornadoVehicleSpec
import com.example.simulation.TelemetrySnapshot
import com.example.simulation.formatTornadoRating
import com.example.ui.theme.DopplerCyan
import com.example.ui.theme.MistWhite
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.StormNight
import com.example.ui.theme.StormSurfaceHigh
import com.example.ui.theme.VortexTeal
import com.example.ui.theme.WarningAmber
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val WINDOW_RAIN_X = floatArrayOf(
    0.09f, 0.16f, 0.23f, 0.31f, 0.39f, 0.46f, 0.54f, 0.61f, 0.69f, 0.77f,
    0.85f, 0.91f, 0.13f, 0.27f, 0.43f, 0.57f, 0.73f, 0.88f, 0.19f, 0.35f,
    0.50f, 0.65f, 0.81f, 0.11f, 0.49f, 0.84f
)
private val WINDOW_RAIN_Y = floatArrayOf(
    0.13f, 0.28f, 0.44f, 0.19f, 0.36f, 0.52f, 0.15f, 0.39f, 0.22f, 0.48f,
    0.17f, 0.34f, 0.56f, 0.60f, 0.25f, 0.45f, 0.58f, 0.51f, 0.14f, 0.54f,
    0.31f, 0.16f, 0.42f, 0.41f, 0.62f, 0.24f
)
private val WINDOW_MUD_X = floatArrayOf(
    0.08f, 0.15f, 0.22f, 0.30f, 0.41f, 0.50f, 0.59f, 0.70f, 0.79f, 0.88f,
    0.92f, 0.12f, 0.36f, 0.64f, 0.84f, 0.26f, 0.48f, 0.74f
)
private val WINDOW_MUD_Y = floatArrayOf(
    0.58f, 0.22f, 0.62f, 0.49f, 0.60f, 0.35f, 0.59f, 0.46f, 0.63f, 0.24f,
    0.56f, 0.38f, 0.18f, 0.20f, 0.42f, 0.54f, 0.52f, 0.57f
)
private val WINDOW_MUD_RAD = floatArrayOf(
    24f, 16f, 20f, 15f, 22f, 14f, 19f, 17f, 23f, 18f,
    25f, 15f, 13f, 14f, 17f, 16f, 21f, 19f
)

@Composable
fun VehicleInteriorOverlay(
    telemetry: TelemetrySnapshot,
    musicState: MusicPlayerUiState,
    anchorsDropped: Boolean,
    onSteerChange: (Float) -> Unit,
    onThrottleChange: (Float) -> Unit,
    onToggleAnchors: () -> Unit,
    onToggleAirbags: () -> Unit,
    onAirbagPressureChanged: (Float) -> Unit,
    onToggleWipers: () -> Unit,
    onWashVehicle: () -> Unit,
    onRepairVehicle: () -> Unit = {},
    onCaptureStormSnap: () -> Unit = {},
    onSelectProbeType: (ProbeType) -> Unit,
    onDropProbe: () -> Unit,
    onOpenDriverCustom: () -> Unit,
    onOpenChaserPhone: () -> Unit,
    onExitInteriorCam: () -> Unit,
    onExitVehicleOnFoot: () -> Unit,
    onLoadMusicFile: (Context, Uri) -> Unit,
    onTogglePlayPauseMusic: () -> Unit,
    onToggleMusicLoop: () -> Unit
) {
    val spec = telemetry.vehicleSpec
    val report = telemetry.interceptReport
    val config = telemetry.activeConfig
    val context = LocalContext.current
    val ledColor = Color(spec.dashLedPalette.ledArgb)
    val dashPrimary = Color(spec.dashboardTheme.dashPrimaryArgb)
    val dashTrim = Color(spec.dashboardTheme.dashTrimArgb)
    val dashBezel = Color(spec.dashboardTheme.dashBezelArgb)

    val cabAnimTimeState = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(config.isPaused) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L && !config.isPaused) {
                    cabAnimTimeState.floatValue += (ns - lastNs) / 1_000_000_000f
                }
                lastNs = ns
            }
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onLoadMusicFile(context, uri)
        }
    }

    val leftPillarPath = remember { Path() }
    val rightPillarPath = remember { Path() }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Windshield A-Pillars, Roof Header, Hail Louvers & Animated Wipers
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val dashTopY = h * 0.68f

            // Subtle tinted windshield reflection bands (no per-frame Gradient shader)
            drawRect(color = Color(0x28040A12), size = Size(w, h * 0.14f))

            // Armored Hail Louvers bars if equipped
            if (spec.auxGear.contains(AuxGearPart.HAIL_CAGE_LOUVERS)) {
                for (bar in 1..3) {
                    val y = h * (0.14f + bar * 0.13f)
                    drawLine(
                        color = Color(0x881E293B),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 7f
                    )
                }
            }

            // Windshield Rain Stains & Mud Splatters (with Wiper Sweep Arc clearing!)
            val rainLevel = report.rainStainLevel.coerceIn(0f, 1f)
            val mudLevel = report.mudStainLevel.coerceIn(0f, 1f)
            val animT = cabAnimTimeState.floatValue
            val armLen = h * 0.34f
            val wipersActive = config.wipersEnabled && (config.isSupercellWeather || rainLevel > 0.05f || mudLevel > 0.05f)

            if (rainLevel > 0.03f) {
                // Wet storm condensation film near upper & edge windshield
                drawRect(
                    color = Color(0xFF94A3B8).copy(alpha = rainLevel * 0.14f),
                    topLeft = Offset.Zero,
                    size = Size(w, dashTopY)
                )
                val dropCount = (8 + (rainLevel * 18f).toInt()).coerceAtMost(WINDOW_RAIN_X.size)
                for (i in 0 until dropCount) {
                    val x = w * WINDOW_RAIN_X[i]
                    val trickleShift = if (config.isSupercellWeather) {
                        (animT * (0.045f + (i % 4) * 0.014f)) % 0.14f
                    } else 0f
                    val y = h * ((WINDOW_RAIN_Y[i] + trickleShift).coerceAtMost(0.64f))
                    val inLeftArc = hypot(x - w * 0.28f, y - dashTopY) <= armLen * 1.03f && y < dashTopY
                    val inRightArc = hypot(x - w * 0.66f, y - dashTopY) <= armLen * 1.03f && y < dashTopY
                    val wipedFactor = if (wipersActive && (inLeftArc || inRightArc)) 0.24f else 1.0f
                    val alpha = (0.28f + rainLevel * 0.56f) * wipedFactor
                    val streakH = (12f + rainLevel * 22f + (i % 3) * 6f) * wipedFactor
                    drawLine(
                        color = Color(0xFFBAE6FD).copy(alpha = alpha),
                        start = Offset(x, y),
                        end = Offset(x - 2f, (y + streakH).coerceAtMost(dashTopY)),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.85f),
                        radius = (2.4f + rainLevel * 2.2f) * (0.4f + 0.6f * wipedFactor),
                        center = Offset(x - 2f, (y + streakH).coerceAtMost(dashTopY))
                    )
                }
            }

            if (mudLevel > 0.03f) {
                // Dried/wet mud rim arc left by wipers when wipers push mud aside
                if (wipersActive) {
                    val smearCol = Color(0xFF5C3A1B).copy(alpha = (0.22f + mudLevel * 0.48f).coerceIn(0f, 0.72f))
                    for (wi in 0..1) {
                        val pivotX = if (wi == 0) w * 0.28f else w * 0.66f
                        drawArc(
                            color = smearCol,
                            startAngle = -158f,
                            sweepAngle = 128f,
                            useCenter = false,
                            topLeft = Offset(pivotX - armLen, dashTopY - armLen),
                            size = Size(armLen * 2f, armLen * 2f),
                            style = Stroke(width = 12f + mudLevel * 14f, cap = StrokeCap.Round)
                        )
                    }
                }
                val splatCount = (5 + (mudLevel * 13f).toInt()).coerceAtMost(WINDOW_MUD_X.size)
                for (i in 0 until splatCount) {
                    val mx = w * WINDOW_MUD_X[i]
                    val my = h * WINDOW_MUD_Y[i]
                    val inLeftArc = hypot(mx - w * 0.28f, my - dashTopY) <= armLen * 0.94f
                    val inRightArc = hypot(mx - w * 0.66f, my - dashTopY) <= armLen * 0.94f
                    val wipedFactor = if (wipersActive && (inLeftArc || inRightArc)) 0.20f else 1.0f
                    val baseR = WINDOW_MUD_RAD[i] * (0.55f + mudLevel * 0.68f)
                    val mudAlpha = ((0.40f + mudLevel * 0.50f) * wipedFactor).coerceIn(0f, 0.92f)
                    val primaryMud = (if (i % 2 == 0) Color(0xFF4A2E14) else Color(0xFF6B4423)).copy(alpha = mudAlpha)
                    val rimMud = Color(0xFF784E27).copy(alpha = mudAlpha * 0.75f)
                    drawCircle(color = rimMud, radius = baseR * 1.12f, center = Offset(mx, my))
                    drawCircle(color = primaryMud, radius = baseR * 0.78f, center = Offset(mx + 4f, my - 3f))
                    drawCircle(color = primaryMud, radius = baseR * 0.42f, center = Offset(mx - baseR * 0.65f, my + baseR * 0.4f))
                }
            }

            // Left & Right Cabin A-Pillars framing the windshield
            leftPillarPath.rewind()
            leftPillarPath.moveTo(0f, 0f)
            leftPillarPath.lineTo(w * 0.085f, 0f)
            leftPillarPath.lineTo(w * 0.032f, dashTopY)
            leftPillarPath.lineTo(0f, dashTopY)
            leftPillarPath.close()

            rightPillarPath.rewind()
            rightPillarPath.moveTo(w, 0f)
            rightPillarPath.lineTo(w * 0.915f, 0f)
            rightPillarPath.lineTo(w * 0.968f, dashTopY)
            rightPillarPath.lineTo(w, dashTopY)
            rightPillarPath.close()

            drawPath(leftPillarPath, color = dashBezel)
            drawPath(rightPillarPath, color = dashBezel)

            // Overhead Headliner Visor Bar
            drawRect(
                color = dashBezel.copy(alpha = 0.94f),
                topLeft = Offset.Zero,
                size = Size(w, h * 0.085f)
            )

            // Animated Rain Wipers sweeping the lower windshield (reads cabAnimTimeState only in Draw!)
            if (wipersActive) {
                val sweep = (sin(animT * 4.2f) * 0.5f + 0.5f)
                val wiperAngle = -0.35f - sweep * 1.15f
                for (wi in 0..1) {
                    val pivotX = if (wi == 0) w * 0.28f else w * 0.66f
                    val endX = pivotX + cos(wiperAngle) * armLen
                    val endY = dashTopY + sin(wiperAngle) * armLen
                    drawLine(
                        color = Color(0xFF0F172A),
                        start = Offset(pivotX, dashTopY + 6f),
                        end = Offset(endX, endY),
                        strokeWidth = 5.5f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // 2. Overhead Switch Console & Rearview Mirror Header
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = dashBezel.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, ledColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (report.isWindTunnelActive) {
                            "TUNNEL ${report.windTunnelMph}/1,080 MPH • LIMIT ${report.maxSafeWindMph} MPH • HP ${report.hp}/${report.maxHp}"
                        } else {
                            "${spec.chassis.title} • HP ${report.hp}/${report.maxHp} • LIMIT ${report.maxSafeWindMph} MPH (${report.installedPartCount}p, ${report.totalWeightLbs} lb)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (report.isWrecked) SevereCrimson else ledColor,
                        fontWeight = FontWeight.Bold
                    )

                    CabTopChip(
                        label = "Customized Driver View",
                        icon = Icons.Rounded.Tune,
                        tint = WarningAmber,
                        active = true,
                        onClick = onOpenDriverCustom,
                        testTag = "cab_customize_button"
                    )

                    CabTopChip(
                        label = if (report.hasAirbags) {
                            if (spec.isAirbagSlammed) "SLAMMED" else "BAG ${report.airbagPsi}PSI"
                        } else {
                            "Airbags Off"
                        },
                        icon = Icons.Rounded.Compress,
                        tint = if (spec.isAirbagSlammed) VortexTeal else DopplerCyan,
                        active = report.hasAirbags,
                        onClick = {
                            if (!report.hasAirbags) {
                                onToggleAirbags()
                                onAirbagPressureChanged(0f)
                            } else if (spec.isAirbagSlammed) {
                                onAirbagPressureChanged(110f)
                            } else {
                                onAirbagPressureChanged(0f)
                            }
                        },
                        testTag = "cab_airbag_cycle"
                    )

                    CabTopChip(
                        label = "Phone Radar",
                        icon = Icons.Rounded.PhoneAndroid,
                        tint = DopplerCyan,
                        active = true,
                        onClick = onOpenChaserPhone,
                        testTag = "cab_open_phone"
                    )

                    CabTopChip(
                        label = if (report.isLifted) "Lifted ($0)" else "Capture $157",
                        icon = Icons.Rounded.CameraAlt,
                        tint = if (report.isLifted) SevereCrimson else WarningAmber,
                        active = !report.isLifted,
                        onClick = onCaptureStormSnap,
                        testTag = "cab_snap_tornado"
                    )

                    CabTopChip(
                        label = if (config.wipersEnabled) "Wipers On" else "Wipers Off",
                        icon = Icons.Rounded.WaterDrop,
                        tint = if (config.wipersEnabled) DopplerCyan else WarningAmber,
                        active = config.wipersEnabled,
                        onClick = onToggleWipers,
                        testTag = "cab_wipers_toggle"
                    )

                    if (report.mudStainLevel > 0.08f || report.rainStainLevel > 0.08f) {
                        CabTopChip(
                            label = "Wash Rig",
                            icon = Icons.Rounded.LocalCarWash,
                            tint = VortexTeal,
                            active = true,
                            onClick = onWashVehicle,
                            testTag = "cab_wash_button"
                        )
                    }

                    if (report.hp < report.maxHp) {
                        CabTopChip(
                            label = if (report.isWrecked) "Repair Wreck" else "Repair HP",
                            icon = Icons.Rounded.Build,
                            tint = if (report.isWrecked) SevereCrimson else WarningAmber,
                            active = true,
                            onClick = onRepairVehicle,
                            testTag = "cab_repair_button"
                        )
                    }

                    CabTopChip(
                        label = "Exit Vehicle",
                        icon = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        tint = WarningAmber,
                        active = true,
                        onClick = onExitVehicleOnFoot,
                        testTag = "cab_exit_on_foot_button"
                    )

                    CabTopChip(
                        label = "Exterior Cam",
                        icon = Icons.Rounded.CloseFullscreen,
                        tint = MistWhite,
                        active = false,
                        onClick = onExitInteriorCam,
                        testTag = "cab_exit_button"
                    )
                }
            }

            // Probe Arsenal Quick Selector & Drop Bar right below overhead console
            Surface(
                shape = CircleShape,
                color = StormNight.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, Color(spec.selectedProbeType.tintArgb).copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProbeType.entries.forEach { pt ->
                        val sel = spec.selectedProbeType == pt
                        val col = Color(pt.tintArgb)
                        Surface(
                            shape = CircleShape,
                            color = if (sel) col.copy(alpha = 0.28f) else Color.Transparent,
                            border = BorderStroke(1.dp, if (sel) col else Color(0xFF334155)),
                            modifier = Modifier
                                .clickable { onSelectProbeType(pt) }
                                .testTag("cab_probe_${pt.name.lowercase()}")
                        ) {
                            Text(
                                text = pt.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sel) col else MistWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(spec.selectedProbeType.tintArgb),
                        modifier = Modifier
                            .clickable(onClick = onDropProbe)
                            .testTag("cab_drop_probe")
                    ) {
                        Text(
                            text = "Drop Probe (${report.activeProbeCount})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StormNight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 3. Customizable Vehicle Dashboard, Radar Equipment, Music Player, Chaser Phone & Steering Wheel
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = dashPrimary.copy(alpha = 0.96f),
            border = BorderStroke(2.dp, dashTrim),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Dash Row: Gauge Cluster | Mounted Doppler Radar Scope | In-Dash Stereo | Mounted Chaser Phone
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(114.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Cluster: Speedometer, Safe F-scale, Airbag & Mesonet Readout
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = dashBezel,
                        border = BorderStroke(1.dp, ledColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = "${report.driveSpeedMph}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ledColor
                                )
                                Text(
                                    text = "MPH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistWhite
                                )
                            }
                            Text(
                                text = "HP ${report.hp}/${report.maxHp} • SAFE ${report.maxSafeWindMph}MPH",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (report.isWrecked) SevereCrimson else MistWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (report.hasAirbags) "BAG ${report.airbagPsi} PSI" else "COIL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (spec.isAirbagSlammed) VortexTeal else WarningAmber
                                )
                                Text(
                                    text = if (report.anchorsDeployed) "SPIKED" else "${report.mesonetTempF}°F",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (report.anchorsDeployed) WarningAmber else DopplerCyan
                                )
                            }
                        }
                    }

                    // Center: Mounted PPI Doppler Radar Equipment
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF050B11),
                        border = BorderStroke(1.5.dp, DopplerCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight()
                            .clickable(onClick = onOpenChaserPhone)
                            .testTag("dash_radar_scope")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            EnhancedDopplerRadarCanvas(
                                radar = telemetry.radarSnapshot,
                                efLevel = telemetry.tornadoRating,
                                accent = ledColor,
                                sweepTimeProvider = { cabAnimTimeState.floatValue },
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = "${telemetry.radarSnapshot.mode.shortLabel} ${report.vortexDistanceMeters}m",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = DopplerCyan,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                            )
                            Text(
                                text = "${report.vortexBearingDeg}°",
                                fontSize = 9.sp,
                                color = WarningAmber,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                            )
                        }
                    }

                    // Center-Right: In-Dash Music Stereo (Load User Audio File!)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = dashBezel,
                        border = BorderStroke(1.dp, dashTrim),
                        modifier = Modifier
                            .weight(1.25f)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CAB AUDIO",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ledColor
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = DopplerCyan.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .clickable { audioPickerLauncher.launch(arrayOf("audio/*")) }
                                        .testTag("dash_load_music")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Rounded.LibraryMusic, contentDescription = "Load Music", tint = DopplerCyan, modifier = Modifier.size(11.dp))
                                        Text("Load", fontSize = 9.sp, color = DopplerCyan, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(
                                text = musicState.trackName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MistWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (musicState.isPlaying) VortexTeal.copy(alpha = 0.25f) else StormSurfaceHigh,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable(onClick = onTogglePlayPauseMusic)
                                        .testTag("dash_music_play_pause")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (musicState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play or Pause Music",
                                            tint = if (musicState.hasTrack) MistWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = if (musicState.isLooping) WarningAmber.copy(alpha = 0.22f) else StormSurfaceHigh,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clickable(onClick = onToggleMusicLoop)
                                        .testTag("dash_music_loop")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Repeat,
                                            contentDescription = "Loop Track",
                                            tint = if (musicState.isLooping) WarningAmber else MistWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Far Right: Docked Radar Chaser Phone Cradle (Tap to Open Full Phone!)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0A111A),
                        border = BorderStroke(1.5.dp, ledColor),
                        modifier = Modifier
                            .width(66.dp)
                            .fillMaxHeight()
                            .clickable(onClick = onOpenChaserPhone)
                            .testTag("cab_phone_cradle")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("5G RADAR", fontSize = 8.sp, color = ledColor, fontWeight = FontWeight.Bold)
                            EnhancedDopplerRadarCanvas(
                                radar = telemetry.radarSnapshot,
                                efLevel = telemetry.tornadoRating,
                                accent = WarningAmber,
                                sweepTimeProvider = { cabAnimTimeState.floatValue },
                                modifier = Modifier.size(48.dp)
                            )
                            Text("OPEN", fontSize = 8.sp, color = MistWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Bottom Driver Controls Row: Steer Paddles | Rotating Steering Wheel | Spikes | Gas / Reverse
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        CabHoldPedal(
                            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Steer Left",
                            accent = ledColor,
                            onHoldChanged = { onSteerChange(if (it) 1f else 0f) },
                            testTag = "cab_steer_left"
                        )
                        CabHoldPedal(
                            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Steer Right",
                            accent = ledColor,
                            onHoldChanged = { onSteerChange(if (it) -1f else 0f) },
                            testTag = "cab_steer_right"
                        )
                    }

                    // Animated Customizable Steering Wheel
                    SteeringWheelGauge(
                        style = spec.steeringWheelStyle,
                        steerNorm = report.steerAngleNorm,
                        accent = ledColor,
                        trim = dashTrim,
                        modifier = Modifier.size(64.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (spec.hasAnchorsWelded) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (anchorsDropped) WarningAmber.copy(alpha = 0.25f) else dashBezel,
                                border = BorderStroke(1.dp, if (anchorsDropped) WarningAmber else dashTrim),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable(onClick = onToggleAnchors)
                                    .testTag("cab_spikes_toggle")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Anchor,
                                        contentDescription = "Drop Hydraulic Spikes",
                                        tint = if (anchorsDropped) WarningAmber else MistWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        CabHoldPedal(
                            icon = Icons.Rounded.ArrowDownward,
                            contentDescription = "Reverse / Brake",
                            accent = SevereCrimson,
                            onHoldChanged = { onThrottleChange(if (it) -0.75f else 0f) },
                            testTag = "cab_reverse"
                        )
                        CabHoldPedal(
                            icon = Icons.Rounded.ArrowUpward,
                            contentDescription = "Gas / Drive",
                            accent = VortexTeal,
                            onHoldChanged = { onThrottleChange(if (it) 1f else 0f) },
                            testTag = "cab_gas"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DopplerRadarScopeCanvas(
    vortexRelX: Float,
    vortexRelZ: Float,
    efLevel: Float,
    sweepTime: Float = 0f,
    accent: Color,
    modifier: Modifier = Modifier,
    sweepTimeProvider: (() -> Float)? = null
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val maxR = (minOf(size.width, size.height) * 0.45f).coerceAtLeast(8f)

        val ringColor = accent.copy(alpha = 0.24f)
        drawCircle(color = ringColor, radius = maxR * 0.35f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
        drawCircle(color = ringColor, radius = maxR * 0.70f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
        drawCircle(color = ringColor, radius = maxR, center = Offset(cx, cy), style = Stroke(width = 1.2f))
        drawLine(accent.copy(alpha = 0.18f), Offset(cx - maxR, cy), Offset(cx + maxR, cy), 1f)
        drawLine(accent.copy(alpha = 0.18f), Offset(cx, cy - maxR), Offset(cx, cy + maxR), 1f)

        // Tornado Hook Echo & TVS Velocity Couplet at vehicle-relative offset
        val bx = cx + vortexRelX.coerceIn(-0.9f, 0.9f) * maxR
        val by = cy - vortexRelZ.coerceIn(-0.9f, 0.9f) * maxR
        val cellR = (maxR * (0.24f + efLevel * 0.025f)).coerceAtLeast(6f)

        // Precipitation green/yellow shield + crimson hook core
        drawCircle(Color(0x5522C55E), radius = cellR * 1.45f, center = Offset(bx - cellR * 0.2f, by - cellR * 0.25f))
        drawCircle(Color(0x88FACC15), radius = cellR * 0.95f, center = Offset(bx, by - cellR * 0.1f))
        drawCircle(Color(0xCCEF4444), radius = cellR * 0.55f, center = Offset(bx, by))
        drawCircle(Color(0xFFE879F9), radius = (cellR * 0.28f).coerceAtLeast(2.5f), center = Offset(bx, by))

        // Rotating Doppler sweep beam
        val activeSweepT = sweepTimeProvider?.invoke() ?: sweepTime
        val sweepAng = activeSweepT * 2.4f
        drawLine(
            color = accent.copy(alpha = 0.85f),
            start = Offset(cx, cy),
            end = Offset(cx + cos(sweepAng) * maxR, cy + sin(sweepAng) * maxR),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )

        // Center vehicle chevron
        drawCircle(MistWhite, radius = 3f, center = Offset(cx, cy))
    }
}

@Composable
private fun SteeringWheelGauge(
    style: SteeringWheelStyle,
    steerNorm: Float,
    accent: Color,
    trim: Color,
    modifier: Modifier = Modifier
) {
    val wheelDeg = -steerNorm * 115f
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.43f
        rotate(degrees = wheelDeg, pivot = Offset(cx, cy)) {
            when (style) {
                SteeringWheelStyle.SPORT_D_SHAPE -> {
                    drawCircle(Color(0xFF0F172A), radius = r, center = Offset(cx, cy), style = Stroke(width = 9f))
                    drawLine(accent, Offset(cx, cy - r), Offset(cx, cy - r + 8f), strokeWidth = 5f)
                    drawLine(trim, Offset(cx - r * 0.85f, cy), Offset(cx + r * 0.85f, cy), strokeWidth = 6f)
                    drawLine(trim, Offset(cx, cy), Offset(cx, cy + r * 0.85f), strokeWidth = 6f)
                }
                SteeringWheelStyle.CLASSIC_RUGGED -> {
                    drawCircle(Color(0xFF1F2937), radius = r, center = Offset(cx, cy), style = Stroke(width = 8f))
                    drawLine(trim, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 5f)
                    drawLine(trim, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 5f)
                }
                SteeringWheelStyle.YOKE_COMMAND -> {
                    val yoke = Path().apply {
                        moveTo(cx - r * 0.85f, cy - r * 0.45f)
                        lineTo(cx - r * 0.85f, cy + r * 0.55f)
                        lineTo(cx + r * 0.85f, cy + r * 0.55f)
                        lineTo(cx + r * 0.85f, cy - r * 0.45f)
                    }
                    drawPath(yoke, color = Color(0xFF0F172A), style = Stroke(width = 9f, cap = StrokeCap.Round))
                    drawLine(accent, Offset(cx - r * 0.85f, cy - r * 0.45f), Offset(cx - r * 0.85f, cy - r * 0.1f), 5f)
                    drawLine(accent, Offset(cx + r * 0.85f, cy - r * 0.45f), Offset(cx + r * 0.85f, cy - r * 0.1f), 5f)
                }
            }
            drawCircle(trim, radius = r * 0.28f, center = Offset(cx, cy))
            drawCircle(accent, radius = r * 0.12f, center = Offset(cx, cy))
        }
    }
}

@Composable
private fun CabTopChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = if (active) tint.copy(alpha = 0.22f) else StormSurfaceHigh,
        border = BorderStroke(1.dp, tint.copy(alpha = if (active) 0.85f else 0.45f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(14.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MistWhite, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CabHoldPedal(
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
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.8f)),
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
            Icon(imageVector = icon, contentDescription = contentDescription, tint = accent, modifier = Modifier.size(24.dp))
        }
    }
}
