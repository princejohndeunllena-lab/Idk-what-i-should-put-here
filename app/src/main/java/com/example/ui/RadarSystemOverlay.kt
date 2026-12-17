package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.simulation.RadarMode
import com.example.simulation.RadarSnapshot
import com.example.simulation.RadarSystemTier
import com.example.simulation.TelemetrySnapshot
import com.example.ui.theme.DopplerCyan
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

@Composable
fun CompactRadarHudWidget(
    telemetry: TelemetrySnapshot,
    onOpenRadarConsole: () -> Unit,
    modifier: Modifier = Modifier
) {
    val radar = telemetry.radarSnapshot
    val report = telemetry.interceptReport
    val accent = when (radar.mode) {
        RadarMode.REFLECTIVITY -> DopplerCyan
        RadarMode.VELOCITY -> SevereCrimson
        RadarMode.DEBRIS_BALL -> Color(0xFFE879F9)
        RadarMode.STORM_TRACK -> VortexTeal
    }

    val sweepState = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(radar.tier) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    sweepState.floatValue += ((ns - lastNs) / 1_000_000_000f) * radar.tier.sweepRate
                }
                lastNs = ns
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xD9050B11),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.78f)),
        tonalElevation = 4.dp,
        modifier = modifier
            .clickable(onClick = onOpenRadarConsole)
            .testTag("hud_mini_radar")
    ) {
        Column(
            modifier = Modifier.padding(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(modifier = Modifier.size(76.dp)) {
                EnhancedDopplerRadarCanvas(
                    radar = radar,
                    efLevel = telemetry.tornadoRating,
                    accent = accent,
                    sweepTimeProvider = { sweepState.floatValue },
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = radar.mode.shortLabel,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(2.dp)
                )
            }
            Text(
                text = "TOR ${report.vortexDistanceMeters}m • ${report.vortexBearingDeg}°",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (report.vortexDistanceMeters <= 110) SevereCrimson else WarningAmber
            )
        }
    }
}

@Composable
fun RadarConsoleModal(
    telemetry: TelemetrySnapshot,
    shopAlertMessage: String?,
    onDismiss: () -> Unit,
    onSelectMode: (RadarMode) -> Unit,
    onCycleRange: () -> Unit,
    onDropProbe: () -> Unit,
    onUpgradeRadarTier: (RadarSystemTier) -> Unit
) {
    val radar = telemetry.radarSnapshot
    val report = telemetry.interceptReport
    val accent = when (radar.mode) {
        RadarMode.REFLECTIVITY -> DopplerCyan
        RadarMode.VELOCITY -> SevereCrimson
        RadarMode.DEBRIS_BALL -> Color(0xFFE879F9)
        RadarMode.STORM_TRACK -> VortexTeal
    }
    val rangeMeters = when (radar.rangeIndex) {
        0 -> 450
        2 -> 1350
        else -> 800
    }

    val sweepState = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(radar.tier) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    sweepState.floatValue += ((ns - lastNs) / 1_000_000_000f) * radar.tier.sweepRate
                }
                lastNs = ns
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StormNight,
            border = BorderStroke(1.8.dp, accent.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .testTag("radar_console_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Radar, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Text(
                                text = "STORM DOPPLER RADAR",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MistWhite
                            )
                        }
                        Text(
                            text = "${radar.tier.title} • Funds: $${formatCommaDollars(telemetry.bankrollDollars)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarningAmber
                        )
                    }

                    FilledTonalButton(
                        onClick = onCycleRange,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = StormSurfaceHigh,
                            contentColor = DopplerCyan
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("radar_range_button")
                    ) {
                        Icon(Icons.Rounded.ZoomIn, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${rangeMeters}m", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_radar_console")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Radar", tint = MistWhite)
                    }
                }

                // Live Alert Strip
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (report.vortexDistanceMeters <= 110) SevereCrimson.copy(alpha = 0.22f) else StormSlate,
                    border = BorderStroke(
                        1.dp,
                        if (report.vortexDistanceMeters <= 110) SevereCrimson else accent.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = radar.threatAlertText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (report.vortexDistanceMeters <= 110) SevereCrimson else accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${telemetry.ratingLabel} • ${telemetry.windSpeedMph} MPH",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (shopAlertMessage != null) {
                    Text(
                        text = shopAlertMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = SevereCrimson,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Mode Switcher Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RadarMode.entries.forEach { mode ->
                        val unlocked = when (mode) {
                            RadarMode.REFLECTIVITY -> true
                            RadarMode.VELOCITY -> radar.tier.unlocksVelocity
                            RadarMode.DEBRIS_BALL, RadarMode.STORM_TRACK -> radar.tier.unlocksDebrisAndProbes
                        }
                        val selected = radar.mode == mode
                        Surface(
                            shape = CircleShape,
                            color = if (selected) accent.copy(alpha = 0.24f) else StormSurfaceHigh,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    selected -> accent
                                    !unlocked -> Color(0xFF475569)
                                    else -> Color(0xFF334155)
                                }
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectMode(mode) }
                                .testTag("radar_mode_${mode.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(12.dp))
                                }
                                Text(
                                    text = mode.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MistWhite else if (unlocked) Color(0xFFCBD5E1) else WarningAmber,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // Large Interactive Radar Scope
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF040A0F),
                    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(242.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EnhancedDopplerRadarCanvas(
                            radar = radar,
                            efLevel = telemetry.tornadoRating,
                            accent = accent,
                            sweepTimeProvider = { sweepState.floatValue },
                            modifier = Modifier.size(226.dp)
                        )
                        Text(
                            text = "N ↑",
                            fontSize = 10.sp,
                            color = DopplerCyan.copy(alpha = 0.75f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
                        )
                        Text(
                            text = "${radar.mode.fullLabel.uppercase()} • ${rangeMeters}m",
                            fontSize = 9.sp,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        )
                        Text(
                            text = "TDS ${(radar.tdsIntensity * 100).toInt()}%",
                            fontSize = 9.sp,
                            color = Color(0xFFE879F9),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                        )
                    }
                }

                // Telemetry Summary & Upgrade Action
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StormSlate,
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "CORE: ${report.vortexDistanceMeters}m @ ${report.vortexBearingDeg}° • ${report.minPressureMb} mb • ${report.mesonetTempF}°F / DP ${report.mesonetDewpointF}°F",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite
                        )
                        Text(
                            text = "PROBES (${report.activeProbeCount}): ${report.probeTelemetryLine}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DopplerCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDropProbe,
                        colors = ButtonDefaults.buttonColors(containerColor = VortexTeal, contentColor = StormNight),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("radar_drop_probe_button")
                    ) {
                        Icon(Icons.Rounded.Sensors, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Drop ${report.selectedProbeType.shortTitle}", fontWeight = FontWeight.Bold)
                    }

                    if (radar.tier != RadarSystemTier.DOW_PHASED_ARRAY) {
                        val nextTier = if (radar.tier == RadarSystemTier.BASIC_SCANNER) {
                            RadarSystemTier.MOBILE_DOPPLER
                        } else {
                            RadarSystemTier.DOW_PHASED_ARRAY
                        }
                        val isSandbox = telemetry.activeConfig.isSandboxMode
                        val upgradeDelta = nextTier.dollarCost - radar.tier.dollarCost
                        val tierTag = if (nextTier == RadarSystemTier.MOBILE_DOPPLER) "Doppler" else "DOW"
                        FilledTonalButton(
                            onClick = { onUpgradeRadarTier(nextTier) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = WarningAmber.copy(alpha = 0.22f),
                                contentColor = WarningAmber
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("radar_upgrade_tier_button")
                        ) {
                            Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isSandbox) "$tierTag FREE" else "$tierTag $${formatCommaDollars(upgradeDelta.toLong())}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EnhancedDopplerRadarCanvas(
    radar: RadarSnapshot,
    efLevel: Float,
    accent: Color,
    sweepTimeProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val trailPath = remember { Path() }
    val chevPath = remember { Path() }

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val maxR = (minOf(size.width, size.height) * 0.45f).coerceAtLeast(8f)

        // Concentric range rings & crosshairs
        val ringColor = accent.copy(alpha = 0.24f)
        drawCircle(color = ringColor, radius = maxR * 0.34f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
        drawCircle(color = ringColor, radius = maxR * 0.68f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
        drawCircle(color = accent.copy(alpha = 0.40f), radius = maxR, center = Offset(cx, cy), style = Stroke(width = 1.4f))
        drawLine(accent.copy(alpha = 0.18f), Offset(cx - maxR, cy), Offset(cx + maxR, cy), 1f)
        drawLine(accent.copy(alpha = 0.18f), Offset(cx, cy - maxR), Offset(cx, cy + maxR), 1f)

        // Storm track breadcrumb history (when unlocked)
        if (radar.trailPoints.size >= 2) {
            trailPath.rewind()
            radar.trailPoints.forEachIndexed { idx, (tx, tz) ->
                val px = cx + tx.coerceIn(-0.94f, 0.94f) * maxR
                val py = cy - tz.coerceIn(-0.94f, 0.94f) * maxR
                if (idx == 0) trailPath.moveTo(px, py) else trailPath.lineTo(px, py)
            }
            drawPath(
                path = trailPath,
                color = WarningAmber.copy(alpha = 0.72f),
                style = Stroke(
                    width = 2.2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
            )
        }

        val bx = cx + radar.vortexRelX.coerceIn(-0.9f, 0.9f) * maxR
        val by = cy - radar.vortexRelZ.coerceIn(-0.9f, 0.9f) * maxR
        val cellR = (maxR * (0.22f + efLevel * 0.022f)).coerceAtLeast(6f)

        when (radar.mode) {
            RadarMode.REFLECTIVITY -> {
                // Kidney-bean supercell reflectivity + hook echo
                drawCircle(Color(0x5522C55E), radius = cellR * 1.55f, center = Offset(bx - cellR * 0.22f, by - cellR * 0.30f))
                drawCircle(Color(0x88FACC15), radius = cellR * 1.0f, center = Offset(bx - cellR * 0.08f, by - cellR * 0.15f))
                drawCircle(Color(0xCCEF4444), radius = cellR * 0.58f, center = Offset(bx, by))
                drawCircle(Color(0xFFE879F9), radius = (cellR * 0.28f).coerceAtLeast(3f), center = Offset(bx, by))
            }
            RadarMode.VELOCITY -> {
                // Red/Green Gate-to-Gate TVS Inbound/Outbound velocity couplet
                drawCircle(Color(0x381E293B), radius = cellR * 1.45f, center = Offset(bx, by))
                drawCircle(
                    color = Color(0xCC22C55E),
                    radius = cellR * 0.52f,
                    center = Offset(bx - cellR * 0.38f, by)
                )
                drawCircle(
                    color = Color(0xCCEF4444),
                    radius = cellR * 0.52f,
                    center = Offset(bx + cellR * 0.38f, by)
                )
                drawCircle(
                    color = WarningAmber,
                    radius = cellR * 0.65f,
                    center = Offset(bx, by),
                    style = Stroke(width = 1.6f)
                )
            }
            RadarMode.DEBRIS_BALL -> {
                // High-correlation Tornadic Debris Signature (TDS) violet/magenta core
                drawCircle(Color(0x4038BDF8), radius = cellR * 1.45f, center = Offset(bx - cellR * 0.2f, by - cellR * 0.2f))
                drawCircle(
                    color = Color(0xCCA855F7).copy(alpha = 0.45f + radar.tdsIntensity * 0.45f),
                    radius = cellR * (0.65f + radar.tdsIntensity * 0.35f),
                    center = Offset(bx, by)
                )
                drawCircle(Color(0xFFF472B6), radius = (cellR * 0.36f).coerceAtLeast(3f), center = Offset(bx, by))
            }
            RadarMode.STORM_TRACK -> {
                drawCircle(Color(0x552DD4BF), radius = cellR * 1.15f, center = Offset(bx, by))
                drawCircle(Color(0xCCEF4444), radius = (cellR * 0.42f).coerceAtLeast(3f), center = Offset(bx, by))
            }
        }

        // Motion forecast vector arrow when Doppler/DOW active
        if (radar.tier.unlocksVelocity && (kotlin.math.abs(radar.motionDx) > 0.02f || kotlin.math.abs(radar.motionDz) > 0.02f)) {
            val tipX = bx + radar.motionDx * maxR * 0.85f
            val tipY = by - radar.motionDz * maxR * 0.85f
            drawLine(MistWhite.copy(alpha = 0.85f), Offset(bx, by), Offset(tipX, tipY), strokeWidth = 2f, cap = StrokeCap.Round)
        }

        // Twin sister vortex signature
        val tx = radar.twinRelX
        val tz = radar.twinRelZ
        if (tx != null && tz != null) {
            val sbx = cx + tx.coerceIn(-0.9f, 0.9f) * maxR
            val sby = cy - tz.coerceIn(-0.9f, 0.9f) * maxR
            drawCircle(Color(0x8838BDF8), radius = (cellR * 0.45f).coerceAtLeast(4f), center = Offset(sbx, sby))
            drawCircle(Color(0xFFEF4444), radius = 3.2f, center = Offset(sbx, sby))
        }

        // Deployed probe blips (unlocked on DOW Phased-Array)
        for (i in 0 until radar.probeBlips.size) {
            val blip = radar.probeBlips[i]
            val px = cx + blip.relX * maxR
            val py = cy - blip.relZ * maxR
            val col = Color(blip.tintArgb)
            drawCircle(col, radius = if (blip.inCore) 4.2f else 3.0f, center = Offset(px, py))
            if (blip.inCore) {
                drawCircle(MistWhite, radius = 6.2f, center = Offset(px, py), style = Stroke(width = 1.2f))
            }
        }

        // Rotating Doppler sweep beam
        val sweepAng = sweepTimeProvider() * 2.4f
        drawLine(
            color = accent.copy(alpha = 0.88f),
            start = Offset(cx, cy),
            end = Offset(cx + cos(sweepAng) * maxR, cy + sin(sweepAng) * maxR),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )

        // Center interceptor forward chevron
        chevPath.rewind()
        chevPath.moveTo(cx, cy - 5.5f)
        chevPath.lineTo(cx + 4.2f, cy + 4.0f)
        chevPath.lineTo(cx, cy + 1.8f)
        chevPath.lineTo(cx - 4.2f, cy + 4.0f)
        chevPath.close()
        drawPath(chevPath, color = MistWhite)
    }
}

fun formatCommaDollars(amount: Long): String {
    val s = kotlin.math.abs(amount).toString()
    val sb = StringBuilder()
    var count = 0
    for (i in s.length - 1 downTo 0) {
        sb.append(s[i])
        count++
        if (count % 3 == 0 && i != 0) sb.append(',')
    }
    if (amount < 0) sb.append('-')
    return sb.reverse().toString()
}
