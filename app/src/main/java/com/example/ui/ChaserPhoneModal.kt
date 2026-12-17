package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.MusicPlayerUiState
import com.example.simulation.PhoneMessage
import com.example.simulation.StormCaptureEntry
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

private enum class ChaserPhoneApp(val label: String, val icon: ImageVector) {
    RADAR("Radar", Icons.Rounded.Radar),
    PHONE("Phone", Icons.Rounded.Phone),
    MESSAGES("Msgs", Icons.Rounded.Message),
    MUSIC("Music", Icons.Rounded.LibraryMusic),
    CAMERA("Cam", Icons.Rounded.CameraAlt),
    TOOLS("Tools", Icons.Rounded.NoteAlt)
}

@Composable
fun ChaserPhoneModal(
    telemetry: TelemetrySnapshot,
    musicState: MusicPlayerUiState,
    messages: List<PhoneMessage>,
    notesText: String,
    capturedPhotos: List<StormCaptureEntry>,
    onDismiss: () -> Unit,
    onDropProbe: () -> Unit,
    onSendPhoneMessage: (String) -> Unit,
    onUpdatePhoneNotes: (String) -> Unit,
    onCaptureStormSnap: () -> Unit,
    onLoadMusicFile: (Context, Uri) -> Unit,
    onTogglePlayPauseMusic: () -> Unit,
    onSeekMusic: (Int) -> Unit,
    onToggleMusicLoop: () -> Unit,
    onMusicVolumeChanged: (Float) -> Unit
) {
    var activeApp by remember { mutableStateOf(ChaserPhoneApp.RADAR) }
    var sweepTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    sweepTime += (ns - lastNs) / 1_000_000_000f
                }
                lastNs = ns
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // Smartphone Outer Bezel
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF070B10),
            border = BorderStroke(3.dp, Color(0xFF334155)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.84f)
                .testTag("chaser_phone_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Phone Top Notch & 5G Status Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = VortexTeal, modifier = Modifier.size(14.dp))
                        Text("5G CHASER NET", fontSize = 11.sp, color = MistWhite, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .width(68.dp)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("94%", fontSize = 11.sp, color = MistWhite)
                        Icon(Icons.Rounded.BatteryFull, contentDescription = null, tint = NightVisionGreen, modifier = Modifier.size(15.dp))
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("close_chaser_phone")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Phone", tint = MistWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Active App Screen Area
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StormNight,
                    border = BorderStroke(1.dp, Color(0xFF1E293B)),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (activeApp) {
                        ChaserPhoneApp.RADAR -> PhoneRadarAppScreen(
                            telemetry = telemetry,
                            sweepTime = sweepTime,
                            onDropProbe = onDropProbe
                        )
                        ChaserPhoneApp.PHONE -> PhoneDialerAppScreen()
                        ChaserPhoneApp.MESSAGES -> PhoneMessagesAppScreen(
                            messages = messages,
                            onSendMessage = onSendPhoneMessage
                        )
                        ChaserPhoneApp.MUSIC -> PhoneMusicAppScreen(
                            musicState = musicState,
                            onLoadMusicFile = onLoadMusicFile,
                            onTogglePlayPause = onTogglePlayPauseMusic,
                            onSeek = onSeekMusic,
                            onToggleLoop = onToggleMusicLoop,
                            onVolumeChanged = onMusicVolumeChanged
                        )
                        ChaserPhoneApp.CAMERA -> PhoneCameraAppScreen(
                            telemetry = telemetry,
                            capturedPhotos = capturedPhotos,
                            onCapture = onCaptureStormSnap
                        )
                        ChaserPhoneApp.TOOLS -> PhoneNotesCalcAppScreen(
                            notesText = notesText,
                            onUpdateNotes = onUpdatePhoneNotes
                        )
                    }
                }

                // Bottom Smartphone App Dock
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StormSlate,
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ChaserPhoneApp.entries.forEach { app ->
                            val selected = activeApp == app
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) DopplerCyan.copy(alpha = 0.22f) else Color.Transparent)
                                    .clickable { activeApp = app }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("phone_app_${app.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = app.icon,
                                    contentDescription = app.label,
                                    tint = if (selected) DopplerCyan else MistWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = app.label,
                                    fontSize = 10.sp,
                                    color = if (selected) DopplerCyan else MistWhite,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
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
private fun PhoneRadarAppScreen(
    telemetry: TelemetrySnapshot,
    sweepTime: Float,
    onDropProbe: () -> Unit
) {
    var velocityMode by remember { mutableStateOf(false) }
    val report = telemetry.interceptReport
    val radar = telemetry.radarSnapshot
    val displayRadar = remember(radar, velocityMode) {
        if (velocityMode) {
            radar.copy(mode = com.example.simulation.RadarMode.VELOCITY)
        } else {
            radar
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("NEXRAD LIVE RADAR", style = MaterialTheme.typography.titleSmall, color = DopplerCyan, fontWeight = FontWeight.Bold)
                Text(
                    "${telemetry.ratingLabel} • ${telemetry.windSpeedMph} mph • ${report.vortexDistanceMeters}m @ ${report.vortexBearingDeg}°",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningAmber
                )
            }
            Surface(
                shape = CircleShape,
                color = if (velocityMode) SevereCrimson.copy(alpha = 0.25f) else StormSurfaceHigh,
                border = BorderStroke(1.dp, if (velocityMode) SevereCrimson else DopplerCyan),
                modifier = Modifier
                    .clickable { velocityMode = !velocityMode }
                    .testTag("phone_radar_mode_toggle")
            ) {
                Text(
                    text = if (velocityMode) "SR-VEL" else displayRadar.mode.shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MistWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF040A0E),
            border = BorderStroke(1.5.dp, if (velocityMode) SevereCrimson else DopplerCyan),
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EnhancedDopplerRadarCanvas(
                    radar = displayRadar,
                    efLevel = telemetry.tornadoRating,
                    accent = if (velocityMode) SevereCrimson else DopplerCyan,
                    sweepTimeProvider = { sweepTime },
                    modifier = Modifier.size(196.dp)
                )
                Text(
                    text = if (velocityMode) "TVS COUPLET LOCKED" else displayRadar.threatAlertText,
                    fontSize = 10.sp,
                    color = if (velocityMode) SevereCrimson else VortexTeal,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = StormSurfaceHigh,
            border = BorderStroke(1.dp, Color(0xFF334155)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "MESONET: ${report.minPressureMb} mb • ${report.mesonetTempF}°F / DP ${report.mesonetDewpointF}°F • RH ${report.mesonetHumidity}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistWhite
                )
                Text(
                    text = "PROBES (${report.activeProbeCount}): ${report.probeTelemetryLine}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DopplerCyan
                )
            }
        }

        Button(
            onClick = onDropProbe,
            colors = ButtonDefaults.buttonColors(containerColor = VortexTeal, contentColor = StormNight),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("phone_drop_probe_button")
        ) {
            Text("Deploy ${report.selectedProbeType.shortTitle} Probe Now", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PhoneDialerAppScreen() {
    var dialed by remember { mutableStateOf("") }
    var activeCallTarget by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (activeCallTarget != null) {
            Spacer(Modifier.height(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CHASE DISPATCH CALL", style = MaterialTheme.typography.labelMedium, color = VortexTeal)
                Text(activeCallTarget ?: "", style = MaterialTheme.typography.headlineSmall, color = MistWhite, fontWeight = FontWeight.Bold)
                Text("Connected • Storm Spotter Line", style = MaterialTheme.typography.bodyMedium, color = DopplerCyan)
            }
            Surface(
                shape = CircleShape,
                color = SevereCrimson,
                modifier = Modifier
                    .size(60.dp)
                    .clickable { activeCallTarget = null }
                    .testTag("phone_end_call")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.CallEnd, contentDescription = "End Call", tint = MistWhite, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        } else {
            // Speed Dial Contacts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("NWS Warning", "Scout-01", "Bunker Ops", "911 Emergency").forEach { contact ->
                    Surface(
                        shape = CircleShape,
                        color = StormSurfaceHigh,
                        border = BorderStroke(1.dp, DopplerCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable { activeCallTarget = contact }
                    ) {
                        Text(contact, fontSize = 11.sp, color = MistWhite, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            // Dialed Number Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (dialed.isEmpty()) "Enter Number" else dialed,
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (dialed.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MistWhite,
                    maxLines = 1
                )
                IconButton(onClick = { if (dialed.isNotEmpty()) dialed = dialed.dropLast(1) }) {
                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Backspace", tint = MistWhite)
                }
            }

            // Keypad Grid
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("*", "0", "#")
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowKeys ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowKeys.forEach { key ->
                            Surface(
                                shape = CircleShape,
                                color = StormSurfaceHigh,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clickable { if (dialed.length < 14) dialed += key }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(key, style = MaterialTheme.typography.titleMedium, color = MistWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = NightVisionGreen,
                modifier = Modifier
                    .size(58.dp)
                    .clickable {
                        activeCallTarget = if (dialed.isBlank()) "NWS Norman Dispatch" else dialed
                    }
                    .testTag("phone_call_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Call, contentDescription = "Place Call", tint = StormNight, modifier = Modifier.size(26.dp))
                }
            }
        }
    }
}

@Composable
private fun PhoneMessagesAppScreen(
    messages: List<PhoneMessage>,
    onSendMessage: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("SPOTTER NETWORK CHAT", style = MaterialTheme.typography.titleSmall, color = DopplerCyan, fontWeight = FontWeight.Bold)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isSelf) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (msg.isSelf) DopplerCyan.copy(alpha = 0.25f) else StormSurfaceHigh,
                        border = BorderStroke(1.dp, if (msg.isSelf) DopplerCyan else Color(0xFF334155))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text("${msg.sender} • ${msg.timeLabel}", fontSize = 10.sp, color = WarningAmber)
                            Text(msg.text, style = MaterialTheme.typography.bodySmall, color = MistWhite)
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Report funnel / debris...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("phone_msg_input")
            )
            IconButton(
                onClick = {
                    onSendMessage(draft)
                    draft = ""
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("phone_msg_send")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send Report", tint = VortexTeal)
            }
        }
    }
}

@Composable
private fun PhoneMusicAppScreen(
    musicState: MusicPlayerUiState,
    onLoadMusicFile: (Context, Uri) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleLoop: () -> Unit,
    onVolumeChanged: (Float) -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onLoadMusicFile(context, uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("CAB AUDIO & FILE PLAYER", style = MaterialTheme.typography.titleSmall, color = DopplerCyan, fontWeight = FontWeight.Bold)

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StormSurfaceHigh,
            border = BorderStroke(1.dp, DopplerCyan.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = musicState.trackName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MistWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (musicState.hasTrack) {
                        "${formatMs(musicState.positionMs)} / ${formatMs(musicState.durationMs)}"
                    } else {
                        "Pick an audio file (.mp3, .wav, .m4a) from your device"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningAmber
                )
                if (musicState.errorMessage != null) {
                    Text(musicState.errorMessage, style = MaterialTheme.typography.labelSmall, color = SevereCrimson)
                }
            }
        }

        if (musicState.hasTrack && musicState.durationMs > 0) {
            Slider(
                value = musicState.positionMs.toFloat().coerceIn(0f, musicState.durationMs.toFloat()),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..musicState.durationMs.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(thumbColor = DopplerCyan, activeTrackColor = DopplerCyan)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = onTogglePlayPause,
                enabled = musicState.hasTrack,
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = VortexTeal, contentColor = StormNight),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(if (musicState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(if (musicState.isPlaying) "Pause" else "Play")
            }
            FilledTonalButton(
                onClick = onToggleLoop,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (musicState.isLooping) WarningAmber.copy(alpha = 0.25f) else StormSurfaceHigh,
                    contentColor = if (musicState.isLooping) WarningAmber else MistWhite
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Repeat, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(if (musicState.isLooping) "Loop On" else "Loop Off")
            }
        }

        Column {
            Text("Volume: ${(musicState.volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MistWhite)
            Slider(
                value = musicState.volume,
                onValueChange = onVolumeChanged,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(thumbColor = WarningAmber, activeTrackColor = WarningAmber)
            )
        }

        Button(
            onClick = { launcher.launch(arrayOf("audio/*")) },
            colors = ButtonDefaults.buttonColors(containerColor = DopplerCyan, contentColor = StormNight),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("phone_load_music_button")
        ) {
            Icon(Icons.Rounded.LibraryMusic, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Load Audio File", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PhoneCameraAppScreen(
    telemetry: TelemetrySnapshot,
    capturedPhotos: List<StormCaptureEntry>,
    onCapture: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("CHASER CAM GALLERY", style = MaterialTheme.typography.titleSmall, color = WarningAmber, fontWeight = FontWeight.Bold)
        val isLifted = telemetry.interceptReport.isLifted
        val isSandbox = telemetry.activeConfig.isSandboxMode
        Button(
            onClick = onCapture,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isLifted) SevereCrimson else WarningAmber,
                contentColor = if (isLifted) MistWhite else StormNight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("phone_capture_snap")
        ) {
            Icon(Icons.Rounded.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(
                text = when {
                    isSandbox -> "Snap ${telemetry.ratingLabel} Photo ($0 Sandbox)"
                    isLifted -> "Lifted Airborne ($0 • Land to Earn)"
                    else -> "Capture ${telemetry.ratingLabel} Tornado (+$157)"
                },
                fontWeight = FontWeight.Bold
            )
        }

        if (capturedPhotos.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No storm photos captured yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(capturedPhotos, key = { it.id }) { snap ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StormSurfaceHigh,
                        border = BorderStroke(
                            1.dp,
                            if (snap.earnedDollars > 0L) NightVisionGreen.copy(alpha = 0.7f) else WarningAmber.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${snap.title} • ${snap.opticsLabel}", style = MaterialTheme.typography.labelLarge, color = MistWhite)
                                Text(
                                    text = if (snap.earnedDollars > 0L) "+$${snap.earnedDollars}" else "$0",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (snap.earnedDollars > 0L) NightVisionGreen else SevereCrimson
                                )
                            }
                            Text(
                                "${snap.windMph} mph • ${snap.pressureMb} mb • ${snap.distanceMeters}m away",
                                style = MaterialTheme.typography.labelSmall,
                                color = DopplerCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneNotesCalcAppScreen(
    notesText: String,
    onUpdateNotes: (String) -> Unit
) {
    var calcDisplay by remember { mutableStateOf("0") }
    var calcFirst by remember { mutableStateOf<Double?>(null) }
    var calcOp by remember { mutableStateOf<String?>(null) }
    var freshEntry by remember { mutableStateOf(true) }

    fun pressDigit(d: String) {
        if (freshEntry || calcDisplay == "0") {
            calcDisplay = d
            freshEntry = false
        } else if (calcDisplay.length < 10) {
            calcDisplay += d
        }
    }

    fun pressOp(op: String) {
        calcFirst = calcDisplay.toDoubleOrNull()
        calcOp = op
        freshEntry = true
    }

    fun pressEquals() {
        val a = calcFirst ?: return
        val b = calcDisplay.toDoubleOrNull() ?: return
        val res = when (calcOp) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b != 0.0) a / b else 0.0
            else -> b
        }
        calcDisplay = if (res % 1.0 == 0.0) res.toLong().toString() else String.format("%.2f", res)
        calcFirst = null
        calcOp = null
        freshEntry = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("FIELD NOTES", style = MaterialTheme.typography.titleSmall, color = DopplerCyan, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = notesText,
            onValueChange = onUpdateNotes,
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
        )

        Text("CALCULATOR", style = MaterialTheme.typography.titleSmall, color = WarningAmber, fontWeight = FontWeight.Bold)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = StormSurfaceHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = calcDisplay,
                style = MaterialTheme.typography.headlineSmall,
                color = MistWhite,
                modifier = Modifier.padding(10.dp)
            )
        }
        val calcRows = listOf(
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", "=", "+")
        )
        calcRows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { k ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (k in listOf("+", "-", "*", "/", "=")) DopplerCyan.copy(alpha = 0.25f) else StormSurfaceHigh,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clickable {
                                when (k) {
                                    "C" -> {
                                        calcDisplay = "0"
                                        calcFirst = null
                                        calcOp = null
                                        freshEntry = true
                                    }
                                    "=" -> pressEquals()
                                    "+", "-", "*", "/" -> pressOp(k)
                                    else -> pressDigit(k)
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(k, color = MistWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val m = totalSec / 60
    val s = totalSec % 60
    return "%d:%02d".format(m, s)
}
