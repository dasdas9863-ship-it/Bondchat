package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SafetyReport
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
private fun StudioHeader(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(bondSoftSurface(0.08f, 0.90f))
                .border(1.dp, bondBorderColor(), CircleShape)
                .clickable(onClick = onBack)
                .testTag("studio_back_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Back",
                tint = bondTextPrimary()
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = bondTextPrimary(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
            textAlign = TextAlign.Center
        )
        Box(modifier = Modifier.minimumInteractiveComponentSize(), contentAlignment = Alignment.CenterEnd) {
            if (trailing != null) trailing() else Spacer(Modifier.size(48.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Theme Studio Screen
// ---------------------------------------------------------------------------
@Composable
fun ThemeStudioFullScreen(
    isDarkTheme: Boolean,
    accentColorKey: String,
    onSaveTheme: (dark: Boolean, accentKey: String, bubbleRoundnessDp: Int) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var baseMode by remember(isDarkTheme) {
        mutableStateOf(if (isDarkTheme) "Midnight" else "Soft Twilight")
    }
    var selectedAccent by remember(accentColorKey) { mutableStateOf(accentColorKey.uppercase()) }
    var glassBlur by remember { mutableFloatStateOf(0.68f) }
    var bubbleRoundness by remember { mutableFloatStateOf(20f) }
    var glowEffects by remember { mutableStateOf(true) }

    val swatches = remember {
        listOf(
            "VIOLET" to ("Purple" to VioletPrimary),
            "INDIGO" to ("Indigo" to Color(0xFF4F46E5)),
            "ROSE" to ("Rose" to RoseAccent),
            "CYAN" to ("Emerald" to Color(0xFF10B981)),
            "AMBER" to ("Amber" to AmberGold)
        )
    }
    val previewAccent = swatches.firstOrNull { it.first == selectedAccent }?.second?.second ?: VioletPrimary
    val previewDarkBg = when (baseMode) {
        "Deep OLED" -> Color(0xFF050507)
        "Soft Twilight" -> Color(0xFFEEE8FF)
        else -> Color(0xFF09090B)
    }
    val previewIsDark = baseMode != "Soft Twilight"

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StudioHeader(
                title = "Theme Studio",
                onBack = onBack,
                trailing = {
                    TextButton(
                        onClick = {
                            onSaveTheme(previewIsDark, selectedAccent, bubbleRoundness.toInt())
                            onNotify("Theme saved: $baseMode • $selectedAccent")
                            onBack()
                        },
                        modifier = Modifier.testTag("theme_studio_save_button")
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold, color = bondAccentText())
                    }
                }
            )

            // Live Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (glowEffects) Modifier.shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = previewAccent)
                        else Modifier
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(previewDarkBg)
                    .border(1.dp, if (previewIsDark) Color.White.copy(alpha = 0.16f) else VioletPrimary.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "LIVE PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (previewIsDark) Color.White.copy(alpha = 0.72f) else Color(0xFF09090B)
                    )
                    // Incoming bubble
                    Surface(
                        color = if (previewIsDark) Color.White.copy(alpha = 0.10f) else Color.White,
                        shape = RoundedCornerShape(bubbleRoundness.dp),
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text(
                            "Hey! Loving the new BondChat look ✨",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (previewIsDark) Color.White else Color(0xFF17112B),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                    // Outgoing bubble
                    Surface(
                        color = previewAccent,
                        shape = RoundedCornerShape(bubbleRoundness.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            "Same! $baseMode mode looks so crisp 💜",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selectedAccent == "AMBER") Color(0xFF1F1600) else Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Text("Base Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    "Midnight" to Color(0xFF09090B),
                    "Deep OLED" to Color(0xFF050507),
                    "Soft Twilight" to Color(0xFFE4E4E7)
                ).forEach { (label, swatch) ->
                    val selected = baseMode == label
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(bondSoftSurface(0.08f, 0.90f))
                            .border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) previewAccent else bondBorderColor(),
                                RoundedCornerShape(18.dp)
                            )
                            .clickable { baseMode = label }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.dp, bondBorderColor(), CircleShape)
                            )
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = bondTextPrimary(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Text("Accent Color", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                swatches.forEach { (key, meta) ->
                    val (label, color) = meta
                    val selected = selectedAccent == key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.minimumInteractiveComponentSize().clickable { selectedAccent = key }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(if (selected) 3.dp else 1.dp, if (selected) bondTextPrimary() else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = label,
                                    tint = if (key == "AMBER") Color(0xFF1F1600) else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(label, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                    }
                }
            }

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Style Controls", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())

                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Glass Blur Intensity", style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary())
                            Text("${(glassBlur * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondAccentText())
                        }
                        Slider(
                            value = glassBlur,
                            onValueChange = { glassBlur = it },
                            colors = SliderDefaults.colors(thumbColor = previewAccent, activeTrackColor = previewAccent)
                        )
                    }

                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Chat Bubble Roundness", style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary())
                            Text("${bubbleRoundness.toInt()} dp", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondAccentText())
                        }
                        Slider(
                            value = bubbleRoundness,
                            onValueChange = { bubbleRoundness = it },
                            valueRange = 8f..26f,
                            colors = SliderDefaults.colors(thumbColor = previewAccent, activeTrackColor = previewAccent)
                        )
                    }

                    HorizontalDivider(color = bondBorderColor())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Glow Effects", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                            Text("Soft ambient aura on cards & buttons", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        }
                        Switch(
                            checked = glowEffects,
                            onCheckedChange = { glowEffects = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = previewAccent)
                        )
                    }
                }
            }

            BondGlowButton(
                text = "Apply & Save Theme",
                leadingIcon = Icons.Default.AutoAwesome,
                onClick = {
                    onSaveTheme(previewIsDark, selectedAccent, bubbleRoundness.toInt())
                    onNotify("Theme updated to $baseMode!")
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Call Settings Screen
// ---------------------------------------------------------------------------
@Composable
fun CallSettingsFullScreen(
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var audioQuality by remember { mutableStateOf("HD Spatial") }
    var aiNoiseCancel by remember { mutableStateOf(true) }
    var autoGain by remember { mutableStateOf(true) }
    var lessData by remember { mutableStateOf(false) }
    var wifiOnlyVideo by remember { mutableStateOf(false) }
    var audioOutput by remember { mutableStateOf("Speaker") }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StudioHeader(title = "Call Settings", onBack = onBack)

            Text("AUDIO QUALITY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextSecondary(), modifier = Modifier.padding(start = 6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(bondSoftSurface(0.08f, 0.90f))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Low Data", "Standard", "HD Spatial").forEach { tier ->
                    val selected = audioQuality == tier
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) VioletPrimary else Color.Transparent)
                            .clickable { audioQuality = tier },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tier,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else bondTextSecondary(),
                            maxLines = 1
                        )
                    }
                }
            }

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    CallSettingSwitchRow(
                        icon = Icons.Default.GraphicEq,
                        title = "AI Noise Cancellation",
                        subtitle = "Removes traffic & background hum",
                        checked = aiNoiseCancel,
                        onCheckedChange = { aiNoiseCancel = it }
                    )
                    HorizontalDivider(color = bondBorderColor())
                    CallSettingSwitchRow(
                        icon = Icons.Default.VolumeUp,
                        title = "Auto-Gain Control",
                        subtitle = "Balances soft and loud voices",
                        checked = autoGain,
                        onCheckedChange = { autoGain = it }
                    )
                }
            }

            Text("NETWORK & DATA", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextSecondary(), modifier = Modifier.padding(start = 6.dp))
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    CallSettingSwitchRow(
                        icon = Icons.Default.Call,
                        title = "Use Less Data for Calls",
                        subtitle = "Saves up to 40% mobile data on 4G/5G",
                        checked = lessData,
                        onCheckedChange = { lessData = it }
                    )
                    HorizontalDivider(color = bondBorderColor())
                    CallSettingSwitchRow(
                        icon = Icons.Default.Wifi,
                        title = "Wi-Fi Only for Video Calls",
                        subtitle = "Falls back to audio on cellular networks",
                        checked = wifiOnlyVideo,
                        onCheckedChange = { wifiOnlyVideo = it }
                    )
                }
            }

            Text("RINGTONES & DEVICES", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextSecondary(), modifier = Modifier.padding(start = 6.dp))
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNotify("Previewing ringtone: BondChat Pulse") },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
                            Column {
                                Text("Call Ringtone", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                                Text("BondChat Pulse", style = MaterialTheme.typography.bodySmall, color = bondAccentText())
                            }
                        }
                        Text("Preview", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondAccentText())
                    }
                    HorizontalDivider(color = bondBorderColor())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
                            Column {
                                Text("Default Audio Output", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                                Text(audioOutput, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            }
                        }
                        TextButton(onClick = {
                            audioOutput = when (audioOutput) {
                                "Speaker" -> "Earpiece"
                                "Earpiece" -> "Bluetooth"
                                else -> "Speaker"
                            }
                        }) {
                            Text("Switch", color = bondAccentText(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            BondGlowButton(
                text = "Test Microphone & Speaker",
                leadingIcon = Icons.Default.VolumeUp,
                onClick = { onNotify("Mic & speaker test OK • Latency 38ms ($audioQuality)") },
                modifier = Modifier.fillMaxWidth().testTag("test_mic_speaker_button")
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CallSettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VioletPrimary)
        )
    }
}

// ---------------------------------------------------------------------------
// 7. Scheduled Messages Screen
// ---------------------------------------------------------------------------
private data class ScheduledMsgItem(
    val id: String,
    val recipient: String,
    val timeLabel: String,
    val body: String
)

@Composable
fun ScheduledMessagesFullScreen(
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var items by remember {
        mutableStateOf(
            listOf(
                ScheduledMsgItem("s1", "Ananya Sharma", "Today • 7:30 PM", "Hey! Reaching the café in 15 mins ☕"),
                ScheduledMsgItem("s2", "Weekend Squad", "Tomorrow • 9:00 AM", "Good morning team! Poll closes at noon."),
                ScheduledMsgItem("s3", "Rohan Verma", "24 Dec • 12:00 AM", "Happy Birthday bro!! Wishing you the best year 🎉")
            )
        )
    }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ScheduledMsgItem?>(null) }
    var draftRecipient by remember { mutableStateOf("") }
    var draftTime by remember { mutableStateOf("Tomorrow • 10:00 AM") }
    var draftBody by remember { mutableStateOf("") }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StudioHeader(
                title = "Scheduled Messages",
                onBack = onBack,
                trailing = {
                    Button(
                        onClick = {
                            editingItem = null
                            draftRecipient = ""
                            draftTime = "Tomorrow • 10:00 AM"
                            draftBody = ""
                            showCreateDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(48.dp).testTag("schedule_message_add_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Schedule", fontWeight = FontWeight.Bold)
                    }
                }
            )

            // Upcoming count banner
            Surface(
                color = VioletPrimary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
                    Text(
                        "${items.size} upcoming messages queued for delivery",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = bondTextPrimary()
                    )
                }
            }

            if (items.isEmpty()) {
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(36.dp))
                        Text("No scheduled messages", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("Tap + Schedule to queue birthday wishes, reminders, or check-ins.", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary(), textAlign = TextAlign.Center)
                    }
                }
            } else {
                items.forEach { msg ->
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BondAvatar(name = msg.recipient, size = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(msg.recipient, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Surface(
                                        color = bondSoftSurface(0.10f, 0.90f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Text(
                                            msg.timeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = bondAccentText(),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary())
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        editingItem = msg
                                        draftRecipient = msg.recipient
                                        draftTime = msg.timeLabel
                                        draftBody = msg.body
                                        showCreateDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Edit", color = bondTextPrimary())
                                }
                                Button(
                                    onClick = {
                                        items = items.filterNot { it.id == msg.id }
                                        onNotify("Sent to ${msg.recipient} immediately!")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Send Now", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                color = bondSoftSurface(0.06f, 0.88f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
            ) {
                Text(
                    "Messages are queued securely and auto-sent even if your phone is offline at delivery time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = bondTextSecondary(),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (editingItem == null) "Schedule Message" else "Edit Scheduled Message", color = bondTextPrimary()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftRecipient,
                        onValueChange = { draftRecipient = it },
                        label = { Text("Recipient") },
                        singleLine = true,
                        colors = bondOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draftTime,
                        onValueChange = { draftTime = it },
                        label = { Text("Send Time") },
                        singleLine = true,
                        colors = bondOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draftBody,
                        onValueChange = { draftBody = it },
                        label = { Text("Message") },
                        minLines = 3,
                        colors = bondOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftRecipient.isNotBlank() && draftBody.isNotBlank()) {
                            val current = editingItem
                            items = if (current == null) {
                                listOf(
                                    ScheduledMsgItem(
                                        id = "s_${System.currentTimeMillis()}",
                                        recipient = draftRecipient.trim(),
                                        timeLabel = draftTime.trim().ifBlank { "Tomorrow • 10:00 AM" },
                                        body = draftBody.trim()
                                    )
                                ) + items
                            } else {
                                items.map {
                                    if (it.id == current.id) it.copy(recipient = draftRecipient.trim(), timeLabel = draftTime.trim(), body = draftBody.trim())
                                    else it
                                }
                            }
                            showCreateDialog = false
                            onNotify(if (current == null) "Message scheduled!" else "Schedule updated!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = bondTextSecondary())
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// 8. Event Partners Screen
// ---------------------------------------------------------------------------
private data class EventPartnerItem(
    val id: String,
    val name: String,
    val category: String,
    val area: String,
    val rateInr: Int,
    val rating: Double,
    val tags: List<String>
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventPartnersFullScreen(
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val filters = remember { listOf("All", "Wedding +1", "Concerts", "Corporate", "Dinner") }
    var selectedFilter by remember { mutableStateOf("All") }
    var bookedIds by remember { mutableStateOf(setOf<String>()) }

    val partners = remember {
        listOf(
            EventPartnerItem("e1", "Kavya Malhotra", "Wedding +1", "South Delhi • 3.2 km", 2499, 4.9, listOf("Formal Attire", "Sangeet Ready", "Fluent English")),
            EventPartnerItem("e2", "Arjun Khanna", "Concerts", "Bandra, Mumbai • 2.1 km", 1499, 4.8, listOf("Indie & EDM", "Photography", "Safe Driver")),
            EventPartnerItem("e3", "Sneha Iyer", "Corporate", "Indiranagar, BLR • 4.0 km", 2999, 4.9, listOf("Networking Pro", "Smart Formal", "Bilingual")),
            EventPartnerItem("e4", "Kabir Roy", "Dinner", "Park Street, KOL • 1.8 km", 1299, 4.7, listOf("Fine Dining", "Great Conversationalist", "Verified"))
        )
    }
    val visiblePartners = remember(selectedFilter) {
        if (selectedFilter == "All") partners else partners.filter { it.category == selectedFilter }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StudioHeader(title = "Event Partners", onBack = onBack)

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { f ->
                    val selected = selectedFilter == f
                    Surface(
                        color = if (selected) VioletPrimary else bondSoftSurface(0.08f, 0.90f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, if (selected) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedFilter = f }
                    ) {
                        Text(
                            text = f,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else bondTextPrimary(),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            visiblePartners.forEach { p ->
                val booked = bookedIds.contains(p.id)
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val isPremiumPartner = p.rating >= 4.9
                            BondAvatar(name = p.name, size = 54.dp, verified = isPremiumPartner)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    if (isPremiumPartner) {
                                        Icon(Icons.Default.Verified, contentDescription = "Premium Verified", tint = CyanVerified, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(13.dp))
                                    Text(p.area, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                    Text("${p.rating}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Text("• ${p.category}", style = MaterialTheme.typography.labelSmall, color = bondAccentText())
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("₹${p.rateInr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = bondAccentText())
                                Text("per event", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            p.tags.forEach { tag ->
                                Surface(
                                    color = bondSoftSurface(0.10f, 0.88f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                ) {
                                    Text(tag, style = MaterialTheme.typography.labelSmall, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                            }
                        }

                        Button(
                            onClick = {
                                bookedIds = bookedIds + p.id
                                onNotify("Booking request sent to ${p.name} for ${p.category}!")
                            },
                            enabled = !booked,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (booked) EmeraldOnline else VioletPrimary,
                                contentColor = Color.White,
                                disabledContainerColor = EmeraldOnline.copy(alpha = 0.85f),
                                disabledContentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(if (booked) "Request Sent ✓" else "Book Now", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// 9. Moderation Center Screen
// ---------------------------------------------------------------------------
@Composable
fun ModerationCenterFullScreen(
    isAdmin: Boolean,
    reports: List<SafetyReport>,
    onResolveReport: (reportId: String, status: String) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var autoModEnabled by remember { mutableStateOf(true) }
    var dismissedLocalIds by remember { mutableStateOf(setOf<String>()) }
    val pendingReports = reports.filter { it.status == "OPEN" && !dismissedLocalIds.contains(it.id) }
    val resolvedTodayCount = reports.count { it.status != "OPEN" } + dismissedLocalIds.size

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StudioHeader(
                title = "Moderation Center",
                onBack = onBack,
                trailing = {
                    Surface(
                        color = RoseAccent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, RoseAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                    ) {
                        Text(
                            if (isAdmin) "Admin" else "Review",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (bondIsDark()) Color(0xFFFBCFE8) else Color(0xFF9D174D),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            )

            // 2x2 KPI Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModKpiTile("Pending Reports", "${pendingReports.size}", CoralDanger, Modifier.weight(1f))
                    ModKpiTile("KYC Reviews", "6", AmberGold, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModKpiTile("Live Voice Rooms", "4", CyanVerified, Modifier.weight(1f))
                    ModKpiTile("Resolved Today", "$resolvedTodayCount", EmeraldOnline, Modifier.weight(1f))
                }
            }

            Text("Priority Review Queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())

            if (pendingReports.isEmpty()) {
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(34.dp))
                        Text("Queue is clear!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("No open safety reports require urgent review right now.", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary(), textAlign = TextAlign.Center)
                    }
                }
            } else {
                pendingReports.forEach { report ->
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(20.dp))
                                    Text(
                                        report.reason.replace("_", " ").replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary()
                                    )
                                }
                                Surface(color = CoralDanger.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        report.targetType,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CoralDanger,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                report.details.ifBlank { "Flagged by user safety report for moderator inspection." },
                                style = MaterialTheme.typography.bodySmall,
                                color = bondTextSecondary()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = {
                                        dismissedLocalIds = dismissedLocalIds + report.id
                                        if (isAdmin) onResolveReport(report.id, "DISMISSED")
                                        onNotify("Report dismissed")
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Dismiss", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = {
                                        dismissedLocalIds = dismissedLocalIds + report.id
                                        if (isAdmin) onResolveReport(report.id, "ACTION_TAKEN")
                                        onNotify("Warning issued & case resolved")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Warn / Action", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Auto-Mod Toggle
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Mod Protection", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("Automatically flags spam links, abusive language & fake KYC attempts.", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = autoModEnabled,
                        onCheckedChange = {
                            autoModEnabled = it
                            onNotify(if (it) "Auto-Mod protection enabled" else "Auto-Mod protection paused")
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldOnline)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ModKpiTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    BondGlassCard(cornerRadius = 20.dp, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(label, style = MaterialTheme.typography.labelMedium, color = bondTextSecondary())
        }
    }
}
