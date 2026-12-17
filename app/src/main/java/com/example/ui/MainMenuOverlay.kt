package com.example.ui

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cyclone
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.billing.PremiumBillingUiState
import com.example.simulation.InterceptReport
import com.example.simulation.StormConfig
import com.example.simulation.TelemetrySnapshot
import com.example.simulation.formatTornadoRating
import com.example.ui.theme.DopplerCyan
import com.example.ui.theme.Ef8PremiumColor
import com.example.ui.theme.MistWhite
import com.example.ui.theme.NightVisionGreen
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.StormNight
import com.example.ui.theme.StormSlate
import com.example.ui.theme.StormSurfaceHigh
import com.example.ui.theme.VortexTeal
import com.example.ui.theme.WarningAmber

@Composable
fun TornadoSandboxMainMenu(
    telemetry: TelemetrySnapshot,
    billingState: PremiumBillingUiState,
    onPlayClick: () -> Unit,
    onToggleSandboxMode: () -> Unit,
    onSettingsClick: () -> Unit,
    onMoreClick: () -> Unit,
    onPremiumClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xB8040811),
                        Color(0x45060C16),
                        Color(0xD8050912)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        // Top Status Ribbon: Research Bankroll & Live Storm Feed Tag
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 620.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = StormNight.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, VortexTeal.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cyclone,
                        contentDescription = null,
                        tint = VortexTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${telemetry.ratingLabel} • ${telemetry.windSpeedMph} MPH LIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MistWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = StormNight.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, NightVisionGreen.copy(alpha = 0.65f))
            ) {
                Text(
                    text = "Funds $${formatCommaDollars(telemetry.bankrollDollars)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NightVisionGreen,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Center Title Banner ("TORNADO SANDBOX") showcasing vehicles & tornado behind it
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(bottom = 140.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = WarningAmber.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.65f))
            ) {
                Text(
                    text = "STORM CHASER BUNKER & 3D INTERCEPT SIM",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarningAmber,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Text(
                text = "TORNADO\nSANDBOX",
                fontSize = 44.sp,
                lineHeight = 46.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                color = MistWhite,
                modifier = Modifier.testTag("main_menu_title")
            )
            Text(
                text = "Custom Interceptors • Live Doppler Radar • On-Foot Storm Chase",
                style = MaterialTheme.typography.bodyMedium,
                color = MistWhite.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }

        // Bottom Menu Card: Play, Settings, More & Premium Upgrade
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StormSlate.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, DopplerCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val sandboxOn = telemetry.activeConfig.isSandboxMode
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (sandboxOn) WarningAmber.copy(alpha = 0.16f) else NightVisionGreen.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        if (sandboxOn) WarningAmber.copy(alpha = 0.7f) else NightVisionGreen.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleSandboxMode)
                        .testTag("menu_sandbox_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (sandboxOn) "Sandbox Mode: ON" else "Sandbox Mode: OFF (Chase)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (sandboxOn) WarningAmber else NightVisionGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = if (sandboxOn) {
                                    "Free storm sandbox • Intercept earnings disabled ($0)"
                                } else {
                                    "Earn dollars whenever you intercept tornadoes"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MistWhite.copy(alpha = 0.85f)
                            )
                        }
                        Switch(
                            checked = sandboxOn,
                            onCheckedChange = { onToggleSandboxMode() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = StormNight,
                                checkedTrackColor = WarningAmber
                            )
                        )
                    }
                }

                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VortexTeal,
                        contentColor = StormNight
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("menu_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (sandboxOn) "PLAY SANDBOX" else "PLAY & EARN $",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onSettingsClick,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = StormSurfaceHigh,
                            contentColor = MistWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("menu_settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = DopplerCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Settings", fontWeight = FontWeight.Bold)
                    }

                    FilledTonalButton(
                        onClick = onMoreClick,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = StormSurfaceHigh,
                            contentColor = MistWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("menu_more_button")
                    ) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("More", fontWeight = FontWeight.Bold)
                    }
                }

                // Premium Mode Banner (₱699 Real-Money Unlock)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (billingState.isUnlocked) Ef8PremiumColor.copy(alpha = 0.20f) else StormNight.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Ef8PremiumColor.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onPremiumClick)
                        .testTag("menu_premium_button")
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
                            Icon(
                                imageVector = if (billingState.isUnlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = Ef8PremiumColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = if (billingState.isUnlocked) "PREMIUM SANDBOX UNLOCKED" else "PREMIUM SANDBOX MODE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Ef8PremiumColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (billingState.isUnlocked) {
                                        "F7.1 – F8.1 Hyper-Storms & Full Sandbox Controls Active"
                                    } else {
                                        "Unlock F7.1 – F8.1 Hyper-Storms (${billingState.formattedPrice} Real Money)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistWhite.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Ef8PremiumColor,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = if (billingState.isUnlocked) "ACTIVE" else billingState.formattedPrice,
                                style = MaterialTheme.typography.labelMedium,
                                color = StormNight,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsMenuSheet(
    config: StormConfig,
    purchaseSoundEnabled: Boolean,
    isPremiumUnlocked: Boolean,
    onDismiss: () -> Unit,
    onToggleSandboxMode: () -> Unit,
    onTogglePurchaseSound: () -> Unit,
    onToggleAutoRoam: () -> Unit,
    onToggleCyclicTornado: () -> Unit,
    onToggleScreenShake: () -> Unit,
    onToggleSupercellWeather: () -> Unit,
    onOpenPremiumUpgrade: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StormSlate,
        contentColor = MistWhite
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
                text = "Tornado Sandbox Settings",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )

            SettingsToggleRow(
                icon = Icons.Rounded.Warning,
                tint = WarningAmber,
                title = "Sandbox Mode (No Money Earned)",
                subtitle = "Turn ON to disable earning dollars when intercepting tornadoes",
                checked = config.isSandboxMode,
                onToggle = onToggleSandboxMode
            )
            SettingsToggleRow(
                icon = Icons.Rounded.VolumeUp,
                tint = NightVisionGreen,
                title = "Purchase Sound Effects",
                subtitle = "Play cash chime whenever you buy parts or upgrades",
                checked = purchaseSoundEnabled,
                onToggle = onTogglePurchaseSound
            )
            SettingsToggleRow(
                icon = Icons.Rounded.Explore,
                tint = DopplerCyan,
                title = "Storm Auto-Roam",
                subtitle = "Tornado moves across the terrain on its own in Sandbox",
                checked = config.isAutoRoam,
                onToggle = onToggleAutoRoam
            )
            SettingsToggleRow(
                icon = Icons.Rounded.Cyclone,
                tint = VortexTeal,
                title = "Cyclic Tornado Formation",
                subtitle = "Vortex periodically ropes out and forms a new funnel touchdown",
                checked = config.isCyclicTornado,
                onToggle = onToggleCyclicTornado
            )
            SettingsToggleRow(
                icon = Icons.Rounded.Vibration,
                tint = WarningAmber,
                title = "Vortex Impact Shake",
                subtitle = "Screen rumble & wind shake near core and impacts",
                checked = config.isScreenShakeEnabled,
                onToggle = onToggleScreenShake
            )
            SettingsToggleRow(
                icon = Icons.Rounded.AutoAwesome,
                tint = Ef8PremiumColor,
                title = "Supercell Rain & Lightning",
                subtitle = "Overcast storm squalls and cloud-to-ground lightning",
                checked = config.isSupercellWeather,
                onToggle = onToggleSupercellWeather
            )

            if (!isPremiumUnlocked) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenPremiumUpgrade()
                    },
                    border = BorderStroke(1.dp, Ef8PremiumColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Ef8PremiumColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unlock Premium Mode (₱699.00 PHP)", color = Ef8PremiumColor, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreMenuSheet(
    telemetry: TelemetrySnapshot,
    billingState: PremiumBillingUiState,
    onDismiss: () -> Unit,
    onOpenGarage: () -> Unit,
    onOpenRadar: () -> Unit,
    onOpenPremium: () -> Unit,
    onTriggerNewTornado: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StormSlate,
        contentColor = MistWhite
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
                text = "More • Field Ops & Info",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )

            MoreActionCard(
                icon = Icons.Rounded.Build,
                accent = WarningAmber,
                title = "Storm Bunker Garage",
                subtitle = "Start at $1,500 • Buy chassis, welds, armor, spikes & radar",
                onClick = {
                    onDismiss()
                    onOpenGarage()
                }
            )
            MoreActionCard(
                icon = Icons.Rounded.Radar,
                accent = DopplerCyan,
                title = "Live Storm Doppler Radar",
                subtitle = "Reflectivity, Velocity couplets, TDS debris ball & storm track",
                onClick = {
                    onDismiss()
                    onOpenRadar()
                }
            )
            MoreActionCard(
                icon = Icons.Rounded.Cyclone,
                accent = VortexTeal,
                title = "Spawn New Tornado Touchdown",
                subtitle = "Cycle a fresh funnel cloud descent in the supercell",
                onClick = {
                    onTriggerNewTornado()
                    onDismiss()
                }
            )
            MoreActionCard(
                icon = if (billingState.isUnlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.ShoppingBag,
                accent = Ef8PremiumColor,
                title = if (billingState.isUnlocked) "Premium Mode Active" else "Premium Mode (${billingState.formattedPrice} PHP)",
                subtitle = "Unlocks extreme F7.1 – F8.1 hyper-storms via real-money Google Play purchase",
                onClick = {
                    onDismiss()
                    onOpenPremium()
                }
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StormNight.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "How to Chase & Earn Dollars",
                        style = MaterialTheme.typography.titleSmall,
                        color = DopplerCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• With Sandbox Mode OFF, drive into a tornado or run Test Intercept to earn dollars every intercept pass (extra bonus with Hydraulic Spikes dropped!).\n" +
                            "• Turn Sandbox Mode ON anytime for free-play testing—no money is earned while Sandbox Mode is ON.\n" +
                            "• Tornadoes roam across the map on their own; tap Exit Rig to step out on foot in First Person.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistWhite.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumUnlockDialog(
    billingState: PremiumBillingUiState,
    onDismiss: () -> Unit,
    onPurchaseClick: (Activity?) -> Unit,
    onRestoreClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StormSlate,
        titleContentColor = Ef8PremiumColor,
        textContentColor = MistWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Ef8PremiumColor)
                Text("Premium Mode • ${billingState.formattedPrice}", fontWeight = FontWeight.Black)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Premium Mode can only be unlocked with ${billingState.formattedPrice} PHP (real money via Google Play Billing).",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StormNight,
                    border = BorderStroke(1.dp, Ef8PremiumColor.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Included in Premium Mode:", style = MaterialTheme.typography.labelLarge, color = Ef8PremiumColor)
                        Text("• Unlock F7.1 – F8.1 Hyper-Storm Intensity", style = MaterialTheme.typography.bodySmall)
                        Text("• Extreme Supercell Core Wind & Multi-Vortex Physics", style = MaterialTheme.typography.bodySmall)
                        Text("• Permanent Google Account Entitlement", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (billingState.statusMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SevereCrimson.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, SevereCrimson.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = billingState.statusMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPurchaseClick(activity) },
                enabled = !billingState.isPurchasing && !billingState.isUnlocked,
                colors = ButtonDefaults.buttonColors(containerColor = Ef8PremiumColor, contentColor = StormNight),
                modifier = Modifier.testTag("confirm_premium_purchase_699")
            ) {
                Text(
                    text = if (billingState.isUnlocked) "Unlocked" else "Buy ${billingState.formattedPrice} PHP",
                    fontWeight = FontWeight.Black
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onRestoreClick) {
                    Text("Restore", color = DopplerCyan)
                }
                TextButton(onClick = onDismiss) {
                    Text("Close", color = MistWhite)
                }
            }
        }
    )
}

@Composable
fun FirstPersonOnFootHud(
    telemetry: TelemetrySnapshot,
    onMoveChange: (forward: Float, strafe: Float) -> Unit,
    onDropProbe: () -> Unit,
    onCaptureStormSnap: () -> Unit = {},
    onOpenChaserPhone: () -> Unit,
    onEnterVehicle: (useInteriorCam: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val report = telemetry.interceptReport
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Top First-Person Handheld Sensor Strip
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StormNight.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, if (report.personBuffeted) SevereCrimson else DopplerCyan)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (report.personBuffeted) {
                                "EXTREME WIND! RETURN TO RIG!"
                            } else {
                                "ON FOOT (1ST PERSON) • Drag sky/terrain to look"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (report.personBuffeted) SevereCrimson else DopplerCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Wind ${report.personWindMph} mph • Vortex ${report.vortexDistanceMeters}m • Rig ${report.distanceToVehicleMeters}m away",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = NightVisionGreen.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, NightVisionGreen.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "$${formatCommaDollars(telemetry.bankrollDollars)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NightVisionGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (report.personBuffeted) {
                Surface(
                    shape = CircleShape,
                    color = SevereCrimson.copy(alpha = 0.88f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = MistWhite, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Dangerous inflow! Get back inside your armored vehicle!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Bottom On-Foot Movement D-Pad + Actions ("Get Back In Vehicle", "Driver Cab", "Drop Probe")
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StormNight.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, DopplerCyan.copy(alpha = 0.5f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: First-Person Walk Pad (Forward / Back / Strafe L / Strafe R)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FootHoldButton(
                        icon = Icons.Rounded.ArrowUpward,
                        contentDescription = "Walk Forward",
                        accent = VortexTeal,
                        onHoldChanged = { pressed -> onMoveChange(if (pressed) 1f else 0f, 0f) },
                        testTag = "foot_walk_forward"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FootHoldButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Strafe Left",
                            accent = DopplerCyan,
                            onHoldChanged = { pressed -> onMoveChange(0f, if (pressed) -1f else 0f) },
                            testTag = "foot_strafe_left"
                        )
                        FootHoldButton(
                            icon = Icons.Rounded.ArrowDownward,
                            contentDescription = "Walk Backward",
                            accent = WarningAmber,
                            onHoldChanged = { pressed -> onMoveChange(if (pressed) -0.8f else 0f, 0f) },
                            testTag = "foot_walk_back"
                        )
                        FootHoldButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Strafe Right",
                            accent = DopplerCyan,
                            onHoldChanged = { pressed -> onMoveChange(0f, if (pressed) 1f else 0f) },
                            testTag = "foot_strafe_right"
                        )
                    }
                }

                // Right: Enter Vehicle + Enter Driver Cab + Toss Probe + Phone Radar
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = onDropProbe,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = StormSurfaceHigh,
                                contentColor = Color(report.selectedProbeType.tintArgb)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("foot_drop_probe")
                        ) {
                            Icon(Icons.Rounded.Radar, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Drop Probe", style = MaterialTheme.typography.labelMedium)
                        }
                        FilledTonalButton(
                            onClick = onCaptureStormSnap,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = StormSurfaceHigh,
                                contentColor = WarningAmber
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("foot_snap_tornado")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Picture Tornado", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Capture $157", style = MaterialTheme.typography.labelMedium)
                        }
                        FilledTonalButton(
                            onClick = onOpenChaserPhone,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = StormSurfaceHigh,
                                contentColor = DopplerCyan
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("foot_open_phone")
                        ) {
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Radar", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { onEnterVehicle(true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DopplerCyan,
                                contentColor = StormNight
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("foot_enter_cab")
                        ) {
                            Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Enter Cab", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onEnterVehicle(false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VortexTeal,
                                contentColor = StormNight
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("foot_enter_drive")
                        ) {
                            Text("Drive Rig", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FootHoldButton(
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
            Icon(imageVector = icon, contentDescription = contentDescription, tint = accent, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StormSurfaceHigh,
        border = BorderStroke(1.dp, if (checked) tint.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MistWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(checkedThumbColor = StormNight, checkedTrackColor = tint)
            )
        }
    }
}

@Composable
private fun MoreActionCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StormSurfaceHigh,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MistWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
