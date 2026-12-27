package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ChatMediaManager
import com.example.core.LocalAppSettings
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import com.example.ui.theme.accentColorForKey
import kotlinx.coroutines.launch

// --- 1. WALLPAPER & THEME SCREEN ---

@Composable
fun WallpaperThemeFullScreen(
    currentAccentKey: String,
    currentWallpaper: String,
    onBack: () -> Unit,
    onApply: (accentKey: String, wallpaper: String) -> Unit
) {
    BackHandler { onBack() }
    var selectedAccent by remember(currentAccentKey) { mutableStateOf(currentAccentKey) }
    var selectedWallpaper by remember(currentWallpaper) { mutableStateOf(currentWallpaper) }

    val accentOptions = listOf(
        "VIOLET" to VioletPrimary,
        "ROSE" to RoseAccent,
        "CYAN" to Color(0xFF06B6D4),
        "INDIGO" to Color(0xFF4F46E5),
        "AMBER" to AmberGold
    )
    val wallpapers = listOf("Cosmic Purple", "Midnight", "Neon Waves", "Grid", "Bokeh", "Obsidian")
    val previewAccentColor = accentColorForKey(selectedAccent)

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Wallpaper & Theme", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                TextButton(
                    onClick = {
                        selectedAccent = "VIOLET"
                        selectedWallpaper = "Cosmic Purple"
                    }
                ) {
                    Text("Reset", color = previewAccentColor)
                }
            }

            // Live Chat Preview Glass Card
            BondGlassCard(cornerRadius = 24.dp, glowAlpha = 0.3f, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                ) {
                    WallpaperPreviewCanvas(name = selectedWallpaper, modifier = Modifier.fillMaxSize())
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BondAvatar(name = "Maya", size = 32.dp, online = true)
                            Column {
                                Text("Maya", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("Online", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                            }
                        }
                        Surface(
                            color = Color(0xCC24183D),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Text(
                                "Looks awesome!  10:24 AM",
                                color = bondTextPrimary(),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            color = previewAccentColor,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                "New theme! ✓✓",
                                color = if (selectedAccent == "AMBER") Color(0xFF1F1600) else Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Text("ACCENT COLOR", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                accentOptions.forEach { (key, color) ->
                    val active = selectedAccent == key
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .then(if (active) Modifier.shadow(14.dp, CircleShape, ambientColor = color) else Modifier)
                            .clip(CircleShape)
                            .background(color)
                            .border(if (active) 3.dp else 1.dp, if (active) Color.White else bondBorderColor(), CircleShape)
                            .clickable { selectedAccent = key }
                            .testTag("accent_color_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (active) {
                            Icon(Icons.Default.Check, contentDescription = key, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            Text("CHAT WALLPAPERS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            wallpapers.chunked(3).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowItems.forEach { wp ->
                        val active = selectedWallpaper == wp
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedWallpaper = wp }
                                .testTag("wallpaper_tile_${wp.replace(" ", "_")}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(
                                        width = if (active) 2.5.dp else 1.dp,
                                        color = if (active) previewAccentColor else bondBorderColor(),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            ) {
                                WallpaperPreviewCanvas(name = wp, modifier = Modifier.fillMaxSize())
                                if (active) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(previewAccentColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            Text(
                                text = wp,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            BondGlowButton(
                text = "Apply Theme",
                onClick = {
                    onApply(selectedAccent, selectedWallpaper)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().testTag("apply_theme_button")
            )
        }
    }
}

@Composable
private fun WallpaperPreviewCanvas(name: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        when (name) {
            "Cosmic Purple" -> {
                drawRect(Brush.linearGradient(listOf(Color(0xFF2E1065), Color(0xFF4C1D95), Color(0xFF1E103C))))
                drawCircle(VioletVibrant.copy(alpha = 0.35f), radius = size.minDimension * 0.45f, center = Offset(size.width * 0.3f, size.height * 0.3f))
                drawCircle(RoseAccent.copy(alpha = 0.25f), radius = size.minDimension * 0.3f, center = Offset(size.width * 0.8f, size.height * 0.7f))
            }
            "Midnight" -> {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF090D1F), Color(0xFF111827))))
                listOf(0.2f to 0.25f, 0.7f to 0.2f, 0.5f to 0.6f, 0.85f to 0.75f).forEach { (rx, ry) ->
                    drawCircle(Color.White.copy(alpha = 0.65f), radius = 1.5.dp.toPx(), center = Offset(size.width * rx, size.height * ry))
                }
            }
            "Neon Waves" -> {
                drawRect(Color(0xFF13072B))
                val wave = Path().apply {
                    moveTo(0f, size.height * 0.55f)
                    cubicTo(size.width * 0.3f, size.height * 0.25f, size.width * 0.65f, size.height * 0.85f, size.width, size.height * 0.45f)
                }
                drawPath(wave, Brush.horizontalGradient(listOf(VioletVibrant, RoseAccent)), style = Stroke(width = 4.dp.toPx()))
            }
            "Grid" -> {
                drawRect(Color(0xFF140D26))
                val step = 16.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(Color(0x28A855F7), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color(0x28A855F7), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
            }
            "Bokeh" -> {
                drawRect(Color(0xFF1A0F2E))
                drawCircle(VioletVibrant.copy(alpha = 0.25f), radius = 24.dp.toPx(), center = Offset(size.width * 0.28f, size.height * 0.36f))
                drawCircle(RoseAccent.copy(alpha = 0.22f), radius = 18.dp.toPx(), center = Offset(size.width * 0.68f, size.height * 0.44f))
                drawCircle(CyanVerified.copy(alpha = 0.18f), radius = 20.dp.toPx(), center = Offset(size.width * 0.45f, size.height * 0.72f))
            }
            else -> {
                drawRect(Color(0xFF0A0A0F))
            }
        }
    }
}

// --- 2. NOTIFICATION SETTINGS SCREEN ---

@Composable
fun NotificationSettingsFullScreen(
    settings: LocalAppSettings,
    onBack: () -> Unit,
    onToggleSetting: (key: String, enabled: Boolean) -> Unit,
    onSelectRingtone: (String) -> Unit
) {
    BackHandler { onBack() }
    var showRingtoneDialog by remember { mutableStateOf(false) }
    val ringtones = listOf("Cosmic Chime", "Velvet Pulse", "Crystal Bell", "Soft Marimba", "Classic Ping")

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Notification Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            }

            Text("MESSAGES & SOCIAL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    NotifSwitchRow("Private Messages", "Instant alerts for 1:1 & group chats", settings.notifPrivateMessages) {
                        onToggleSetting("private", it)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    NotifSwitchRow("Lock Screen Preview", "Show sender name & message text", settings.notifLockScreenPreview) {
                        onToggleSetting("lock_preview", it)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    NotifSwitchRow("Match Zone Likes & Matches", "Get alerted on new mutual connections", settings.notifMatchAlerts) {
                        onToggleSetting("match", it)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    NotifSwitchRow("Friend Requests", "Incoming Bond ID & QR invites", settings.notifFriendRequests) {
                        onToggleSetting("requests", it)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    NotifSwitchRow("Companion Bookings & Reminders", "Meetup confirmation & 1h reminders", settings.notifBookingReminders) {
                        onToggleSetting("bookings", it)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    NotifSwitchRow("Status Replies & Reactions", "Story replies & heart reactions", settings.notifStatusReplies) {
                        onToggleSetting("status", it)
                    }
                }
            }

            Text("SOUNDS & QUIET HOURS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    NotifSwitchRow("Quiet Hours (DND)", "Mute alerts between 11 PM and 7 AM", settings.quietHoursDnd) {
                        onToggleSetting("dnd", it)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showRingtoneDialog = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = bondAccentText())
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Call Ringtone", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                            Text(settings.callRingtone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Text("DELIVERY CHANNELS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    NotifSwitchRow("Push Notifications", "Master toggle for all mobile alerts", settings.pushNotifications) {
                        onToggleSetting("push", it)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    NotifSwitchRow("Email Digests", "Weekly match highlights & receipts", settings.emailDigests) {
                        onToggleSetting("email", it)
                    }
                }
            }
        }
    }

    if (showRingtoneDialog) {
        AlertDialog(
            onDismissRequest = { showRingtoneDialog = false },
            title = { Text("Select Call Ringtone") },
            text = {
                Column {
                    ringtones.forEach { tone ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectRingtone(tone)
                                    showRingtoneDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (settings.callRingtone == tone) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = bondAccentText()
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(tone)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRingtoneDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun NotifSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

// --- 3. ACCOUNT VERIFICATION SCREEN ---

@Composable
fun AccountVerificationFullScreen(
    currentUserId: String,
    selfieDone: Boolean,
    verificationStatus: String,
    isVerified: Boolean,
    onBack: () -> Unit,
    onCompleteSelfie: () -> Unit,
    onSubmitGovernmentId: (downloadUrl: String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mediaManager = remember { ChatMediaManager(scope) }
    var isUploadingDoc by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    val idPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isUploadingDoc = true
                uploadError = null
                val res = mediaManager.uploadFile(
                    context = context,
                    sourceUri = uri,
                    mediaType = "IMAGE",
                    chatId = currentUserId,
                    folderOverride = "verificationDocs"
                )
                isUploadingDoc = false
                res.onSuccess { uploaded ->
                    onSubmitGovernmentId(uploaded.mediaUrl)
                }.onFailure { err ->
                    uploadError = err.localizedMessage ?: "Failed to upload ID document"
                }
            }
        }
    }

    val effectiveStep2Done = verificationStatus == "PENDING_REVIEW" || verificationStatus == "APPROVED" || verificationStatus == "VERIFIED" || isVerified
    val effectiveStep3Text = when {
        isVerified || verificationStatus == "APPROVED" || verificationStatus == "VERIFIED" -> "Verified"
        verificationStatus == "PENDING_REVIEW" -> "Under Review (< 2h)"
        else -> "Usually under 2 hours"
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Account Verification", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Spacer(Modifier.size(48.dp))
            }

            Box(
                modifier = Modifier
                    .size(104.dp)
                    .shadow(22.dp, CircleShape, ambientColor = CyanVerified, spotColor = VioletVibrant)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(VioletVibrant, CyanVerified.copy(alpha = 0.85f)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = "Verified Shield", tint = Color.White, modifier = Modifier.size(52.dp))
            }

            Text("Get the Verified Badge", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            Text(
                "Build trust & unlock priority Match Zone visibility",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Step 1
            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FaceRetouchingNatural, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Step 1: Live Selfie Check", fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("Fast facial biometrics scan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (selfieDone) {
                        Surface(color = EmeraldOnline.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                            Text("✓ Completed", color = EmeraldOnline, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    } else {
                        TextButton(onClick = onCompleteSelfie) { Text("Verify Now", color = bondAccentText()) }
                    }
                }
            }

            // Step 2
            BondGlassCard(cornerRadius = 20.dp, glowAlpha = 0.35f, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Step 2: Government ID Upload", fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("Aadhaar / PAN / Driving License", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (isUploadingDoc) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = bondAccentText())
                    } else if (effectiveStep2Done) {
                        Surface(color = EmeraldOnline.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                            Text("✓ Uploaded", color = EmeraldOnline, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    } else {
                        Surface(
                            color = VioletPrimary,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clickable {
                                    idPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                                .testTag("upload_gov_id_button")
                        ) {
                            Text("Upload", color = bondTextPrimary(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                        }
                    }
                }
            }

            // Step 3
            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Step 3: Review & Approval", fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("Secure review process", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(effectiveStep3Text, style = MaterialTheme.typography.labelSmall, color = if (effectiveStep2Done) CyanVerified else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (uploadError != null) {
                Text(uploadError!!, color = CoralDanger, style = MaterialTheme.typography.bodySmall)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Text(
                    "Your documents are encrypted & deleted after verification.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            BondGlowButton(
                text = when {
                    !selfieDone -> "Complete Live Selfie Check"
                    !effectiveStep2Done -> "Upload Government ID"
                    else -> "Done"
                },
                onClick = {
                    when {
                        !selfieDone -> onCompleteSelfie()
                        !effectiveStep2Done -> idPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        else -> onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("continue_verification_button")
            )
        }
    }
}

// --- 4. ADD MONEY WALLET SCREEN ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddMoneyFullScreen(
    currentBalanceInr: Int,
    defaultUpiId: String,
    onBack: () -> Unit,
    onProceedToPay: (amountInr: Int, paymentLabel: String) -> Unit
) {
    BackHandler { onBack() }
    var amountText by remember { mutableStateOf("1000") }
    var selectedMethod by remember { mutableStateOf("Google Pay (UPI)") }
    var upiInput by remember(defaultUpiId) { mutableStateOf(defaultUpiId) }
    val amountValue = amountText.toIntOrNull()?.coerceIn(100, 100000) ?: 0

    val methods = listOf(
        "Google Pay (UPI)" to Icons.Default.Payment,
        "PhonePe / Paytm" to Icons.Default.Payment,
        "Credit / Debit Card" to Icons.Default.CreditCard,
        "Net Banking" to Icons.Default.AccountBalance
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Add Money", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            }

            BondGlassCard(cornerRadius = 20.dp, glowAlpha = 0.25f, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Current Balance", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹$currentBalanceInr.00", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                }
            }

            BondGlassCard(cornerRadius = 24.dp, glowAlpha = 0.3f, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Enter Amount", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(6) },
                        prefix = { Text("₹ ", fontSize = 24.sp, fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_money_amount_input")
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(500, 1000, 2000, 5000).forEach { preset ->
                            val selected = amountText == preset.toString()
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) VioletPrimary else bondSoftSurface(0.08f, 0.88f))
                                    .border(1.dp, if (selected) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                                    .clickable { amountText = preset.toString() }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text("₹$preset", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Text("PAYMENT METHOD", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    methods.forEachIndexed { idx, (label, icon) ->
                        val active = selectedMethod == label
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMethod = label }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (active) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (active) VioletVibrant else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(12.dp))
                            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(label, color = bondTextPrimary(), fontWeight = FontWeight.Medium)
                        }
                        if (idx != methods.lastIndex) HorizontalDivider(color = bondBorderColor())
                    }
                }
            }

            if (selectedMethod.contains("UPI", ignoreCase = true) || selectedMethod.contains("PhonePe", ignoreCase = true)) {
                OutlinedTextField(
                    value = upiInput,
                    onValueChange = { upiInput = it },
                    label = { Text("UPI ID (e.g. name@okicici)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            BondGlowButton(
                text = if (amountValue > 0) "Proceed to Pay ₹$amountValue" else "Proceed to Pay",
                enabled = amountValue >= 100,
                onClick = {
                    onProceedToPay(amountValue, upiInput.ifBlank { selectedMethod })
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().testTag("proceed_add_money_button")
            )
        }
    }
}
