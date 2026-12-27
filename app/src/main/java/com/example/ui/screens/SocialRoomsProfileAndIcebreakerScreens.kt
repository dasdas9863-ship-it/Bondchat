package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChatRoom
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

private data class AudioSpeaker(val name: String, val colorHex: String, val speaking: Boolean, val muted: Boolean, val host: Boolean = false)

@Composable
fun LiveAudioRoomFullScreen(
    roomTitle: String = "Late Night Chai & Music",
    hostLabel: String = "Hosted by Ananya Sharma",
    listenerCount: Int = 284,
    onBack: () -> Unit,
    onSendGift: (hostName: String, amountInr: Int) -> Unit,
    onOpenGiftSheet: ((String) -> Unit)? = null,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val speakers = remember {
        listOf(
            AudioSpeaker("Ananya", "#EC4899", speaking = true, muted = false, host = true),
            AudioSpeaker("Rohan", "#6366F1", speaking = false, muted = true),
            AudioSpeaker("Priya", "#A855F7", speaking = true, muted = false),
            AudioSpeaker("Kabir", "#0EA5E9", speaking = false, muted = false),
            AudioSpeaker("Nisha", "#F59E0B", speaking = false, muted = false),
            AudioSpeaker("Aarav", "#10B981", speaking = false, muted = false)
        )
    }
    var micOn by remember { mutableStateOf(false) }
    var handRaised by remember { mutableStateOf(false) }
    var showChatSheet by remember { mutableStateOf(false) }
    var showGiftDialog by remember { mutableStateOf(false) }
    var showListenersDialog by remember { mutableStateOf(false) }
    val roomMessages = remember { mutableStateListOf("Priya: Love this indie acoustic vibe!", "Kabir: Chai weather in Agartala right now ☕") }

    val pulseTransition = rememberInfiniteTransition(label = "speaker_pulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "ring_scale"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar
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
                        .clickable(onClick = onBack)
                        .testTag("audio_room_minimize_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize room", tint = Color.White)
                }
                Surface(
                    color = bondSoftSurface(0.08f, 0.88f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(RoseAccent))
                        Text("LIVE • $listenerCount listening", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable { onNotify("Room link copied") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "More room options", tint = bondTextPrimary())
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(roomTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("$hostLabel •", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                    Text("Agartala", style = MaterialTheme.typography.bodySmall, color = bondAccentText())
                }
            }

            // 3x2 Speaker Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                speakers.chunked(3).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { sp ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (sp.speaking) VioletPrimary.copy(alpha = 0.25f) else bondSoftSurface(0.06f, 0.88f))
                                    .border(
                                        width = if (sp.speaking) 1.5.dp else 1.dp,
                                        color = if (sp.speaking) VioletVibrant else bondBorderColor(),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .padding(vertical = 14.dp, horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                                        if (sp.speaking) {
                                            Box(
                                                modifier = Modifier
                                                    .size(70.dp)
                                                    .scale(ringScale)
                                                    .clip(CircleShape)
                                                    .border(2.5.dp, Color(0xFFC084FC), CircleShape)
                                            )
                                        }
                                        BondAvatar(name = sp.name, colorHex = sp.colorHex, size = 58.dp)
                                        if (sp.host) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(AmberGold),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Mic, contentDescription = "Host", tint = Color(0xFF1F2937), modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(sp.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                        Icon(
                                            imageVector = if (sp.muted) Icons.Default.MicOff else Icons.Default.Mic,
                                            contentDescription = null,
                                            tint = if (sp.muted) Color.White.copy(alpha = 0.45f) else Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Listeners stack
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Listeners (278)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text(
                        text = "View all",
                        style = MaterialTheme.typography.labelLarge,
                        color = bondAccentText(),
                        modifier = Modifier.clickable { showListenersDialog = true }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val colors = listOf("#7C3AED", "#EC4899", "#0EA5E9", "#10B981", "#F59E0B", "#8B5CF6")
                    colors.forEachIndexed { idx, hex ->
                        Box(modifier = Modifier.offset(x = (-idx * 8).dp)) {
                            BondAvatar(name = listOf("S", "M", "K", "R", "A", "Z")[idx], colorHex = hex, size = 38.dp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = (-44).dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, bondBorderColor(), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+268", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    }
                }
            }

            // Bottom Floating Control Dock
            BondGlassCard(cornerRadius = 28.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = CoralDanger.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onBack).testTag("leave_audio_room_button")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Default.CallEnd, contentDescription = "Leave", tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Leave", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        }
                    }
                    AudioDockIcon(icon = Icons.Default.PanTool, label = if (handRaised) "Raised" else "Hand", active = handRaised) {
                        handRaised = !handRaised
                        onNotify(if (handRaised) "Hand raised to speak" else "Hand lowered")
                    }
                    AudioDockIcon(icon = Icons.Default.CardGiftcard, label = "Gift / ₹", active = false) {
                        if (onOpenGiftSheet != null) {
                            onOpenGiftSheet(hostLabel.removePrefix("Hosted by ").trim().ifBlank { "Ananya Sharma" })
                        } else {
                            showGiftDialog = true
                        }
                    }
                    AudioDockIcon(icon = Icons.AutoMirrored.Filled.Chat, label = "Chat", active = false) { showChatSheet = true }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(12.dp, CircleShape, ambientColor = VioletVibrant)
                            .clip(CircleShape)
                            .background(if (micOn) VioletPrimary else Color.White.copy(alpha = 0.14f))
                            .border(1.dp, if (micOn) Color.White.copy(alpha = 0.6f) else bondBorderColor(), CircleShape)
                            .clickable { micOn = !micOn }
                            .testTag("audio_room_mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(if (micOn) Icons.Default.Mic else Icons.Default.MicOff, contentDescription = "Toggle mic", tint = Color.White)
                    }
                }
            }
        }
    }

    if (showGiftDialog) {
        AlertDialog(
            onDismissRequest = { showGiftDialog = false },
            title = { Text("Send Gift to Ananya") },
            text = { Text("Support the host with a quick ₹50 chai gift from your BondChat Wallet.") },
            confirmButton = {
                TextButton(onClick = { showGiftDialog = false; onSendGift("Ananya Sharma", 50) }) { Text("Send ₹50") }
            },
            dismissButton = {
                TextButton(onClick = { showGiftDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showChatSheet) {
        var chatDraft by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChatSheet = false },
            title = { Text("Room Chat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    roomMessages.takeLast(5).forEach { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedTextField(value = chatDraft, onValueChange = { chatDraft = it }, placeholder = { Text("Say hi...") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (chatDraft.isNotBlank()) {
                            roomMessages.add("You: ${chatDraft.trim()}")
                            chatDraft = ""
                        }
                    }
                ) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { showChatSheet = false }) { Text("Close") }
            }
        )
    }

    if (showListenersDialog) {
        AlertDialog(
            onDismissRequest = { showListenersDialog = false },
            title = { Text("Listeners (278)") },
            text = { Text("Suman Roy, Meera Nair, Zoya Khan, Dev Sen, Pooja Nair, and 273 more are tuned in.") },
            confirmButton = { TextButton(onClick = { showListenersDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun AudioDockIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (active) VioletPrimary.copy(alpha = 0.45f) else bondSoftSurface(0.08f, 0.88f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (active) Color.White else Color.White.copy(alpha = 0.9f), modifier = Modifier.size(18.dp))
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicUserProfileFullScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onAddFriend: (UserProfile) -> Unit,
    onMessage: (UserProfile) -> Unit,
    onCall: (UserProfile) -> Unit,
    onBreakTheIce: (UserProfile) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var friendAdded by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    BondAmbientBackground {
        Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 94.dp),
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
                            .clickable(onClick = onBack)
                            .testTag("public_profile_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Text("Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Box {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(bondSoftSurface(0.08f, 0.88f))
                                .border(1.dp, bondBorderColor(), CircleShape)
                                .clickable { showMenu = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MoreHoriz, contentDescription = "More options", tint = bondTextPrimary())
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Break the Ice 👋") },
                                onClick = { showMenu = false; onBreakTheIce(profile) }
                            )
                            DropdownMenuItem(
                                text = { Text("Share Profile") },
                                onClick = {
                                    showMenu = false
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Connect with ${profile.displayName} on BondChat!")
                                    }
                                    runCatching { context.startActivity(Intent.createChooser(share, "Share Profile")) }
                                }
                            )
                        }
                    }
                }

                // Cover + Overlapping Avatar
                Box(modifier = Modifier.fillMaxWidth().height(178.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_match_banner),
                        contentDescription = "Profile cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(24.dp))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 12.dp)
                            .size(98.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0E051B))
                            .border(3.dp, VioletVibrant, CircleShape)
                            .padding(3.dp)
                    ) {
                        BondAvatar(name = profile.displayName, colorHex = profile.avatarColorHex, photoUrl = profile.photoUrl, size = 90.dp)
                        if (profile.verified) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-10).dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(CyanVerified),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Verified", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(EmeraldOnline)
                                .border(2.dp, Color(0xFF0E051B), CircleShape)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${profile.displayName}, ${profile.age}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        if (profile.verified) {
                            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = CyanVerified, modifier = Modifier.size(20.dp))
                        }
                    }
                    Text(
                        text = "${profile.bio.ifBlank { "Music, coffee dates & photography" }} • ${profile.city}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = VioletPrimary.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text(profile.relationshipStatus, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            }
                        }
                        Text("8 mutual friends", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // 3-Column Stats Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileStatCell("142", "Friends", Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(34.dp).background(bondBorderColor()))
                        ProfileStatCell("24", "Posts", Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(34.dp).background(bondBorderColor()))
                        ProfileStatCell("★ 4.9", "Rating", Modifier.weight(1f))
                    }
                }

                // Photos Strip
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Photos (6)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("See all", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val drawables = listOf(
                            R.drawable.img_room_1bhk_1797600624047,
                            R.drawable.img_match_banner,
                            R.drawable.img_room_pg_1797600623425,
                            R.drawable.img_companion_banner
                        )
                        drawables.forEachIndexed { idx, res ->
                            Box(modifier = Modifier.weight(1f).height(82.dp).clip(RoundedCornerShape(14.dp))) {
                                Image(painterResource(res), contentDescription = "Photo ${idx + 1}", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                if (idx == 3) {
                                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)), contentAlignment = Alignment.Center) {
                                        Text("+3", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    }
                                }
                            }
                        }
                    }
                }

                // Interests Chips
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Profile Activities/Interests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        profile.interests.ifEmpty { listOf("Music", "Photography", "Cafes") }.forEach { tag ->
                            Surface(
                                color = bondSoftSurface(0.08f, 0.88f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                            ) {
                                Text(tag, style = MaterialTheme.typography.labelLarge, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                            }
                        }
                    }
                }
            }

            // Bottom Action Dock
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF0A0314).copy(alpha = 0.96f))))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BondGlowButton(
                    text = if (friendAdded) "Friends ✓" else "Add Friend",
                    leadingIcon = Icons.Default.PersonAdd,
                    onClick = {
                        friendAdded = true
                        onAddFriend(profile)
                    },
                    modifier = Modifier.weight(1f).testTag("public_profile_add_friend_button")
                )
                Surface(
                    color = Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable { onMessage(profile) }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Message", tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Message", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    }
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable { onCall(profile) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Call, contentDescription = "Call", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCell(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun GroupInfoFullScreen(
    chat: ChatRoom,
    currentUserName: String,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleLock: () -> Unit,
    onStartGroupCall: () -> Unit,
    onLeaveGroup: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    var groupLocked by remember { mutableStateOf(chat.lockedBy.isNotEmpty()) }
    var muted by remember { mutableStateOf(chat.mutedBy.isNotEmpty()) }
    var disappearingLabel by remember { mutableStateOf(if (chat.disappearingSeconds > 0) "24h" else "7 days") }
    var showLeaveDialog by remember { mutableStateOf(false) }

    val memberNames = remember(chat) {
        val fromChat = chat.participantNames.values.toList()
        if (fromChat.size >= 4) fromChat else listOf("$currentUserName (You)", "Ananya Sharma", "Rahul Das", "Priya Debbarma")
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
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
                        .clickable(onClick = onBack)
                        .testTag("group_info_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Group Info", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable { onNotify("Group link copied") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "More options", tint = bondTextPrimary())
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Clustered Avatar Collage
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(VioletPrimary.copy(alpha = 0.2f))
                        .border(2.dp, VioletVibrant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.offset(x = (-16).dp, y = (-12).dp)) { BondAvatar(name = "R", colorHex = "#6366F1", size = 46.dp) }
                    Box(Modifier.offset(x = 20.dp, y = (-16).dp)) { BondAvatar(name = "A", colorHex = "#EC4899", size = 34.dp) }
                    Box(Modifier.offset(x = (-18).dp, y = 20.dp)) { BondAvatar(name = "P", colorHex = "#A855F7", size = 30.dp) }
                    Box(Modifier.offset(x = 18.dp, y = 18.dp)) { BondAvatar(name = "K", colorHex = "#0EA5E9", size = 38.dp) }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(chat.groupTitle.ifBlank { "Weekend Crew" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                    Text("Group • ${memberNames.size + 4} members", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Quick actions
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    GroupQuickAction(Icons.Default.Add, "Add") { onNotify("Invite link ready to add members") }
                    GroupQuickAction(Icons.Default.NotificationsOff, if (muted) "Unmute" else "Mute") {
                        muted = !muted
                        onToggleMute()
                    }
                    GroupQuickAction(Icons.Default.Call, "Call") { onStartGroupCall() }
                }

                // Settings Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Shared Media", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = bondSoftSurface(0.1f, 0.88f), shape = RoundedCornerShape(50)) {
                                    Text("28", style = MaterialTheme.typography.labelSmall, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(color = bondBorderColor())
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Group Chat Lock", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                            Switch(
                                checked = groupLocked,
                                onCheckedChange = {
                                    groupLocked = it
                                    onToggleLock()
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VioletPrimary)
                            )
                        }
                        HorizontalDivider(color = bondBorderColor())
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { disappearingLabel = if (disappearingLabel == "7 days") "24h" else "7 days" }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Disappearing Messages", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(disappearingLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Members List Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Members (${memberNames.size + 4})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "+ Add Member",
                                style = MaterialTheme.typography.labelLarge,
                                color = bondAccentText(),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onNotify("Share group QR to add members") }
                            )
                        }
                        memberNames.forEachIndexed { idx, name ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                BondAvatar(name = name, colorHex = listOf("#7C3AED", "#EC4899", "#0EA5E9", "#10B981")[idx % 4], size = 38.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary(), modifier = Modifier.weight(1f))
                                if (idx < 2) {
                                    Surface(
                                        color = VioletPrimary.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.65f), RoundedCornerShape(50))
                                    ) {
                                        Text("Admin", style = MaterialTheme.typography.labelSmall, color = bondAccentText(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                    }
                                }
                            }
                            if (idx < memberNames.lastIndex) HorizontalDivider(color = bondBorderColor())
                        }
                        Text("+ 4 more members", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CoralDanger.copy(alpha = 0.16f))
                    .border(1.dp, CoralDanger.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable { showLeaveDialog = true }
                    .testTag("leave_group_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(18.dp))
                    Text("Leave Group", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = CoralDanger)
                }
            }
        }
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text("Leave Group?") },
            text = { Text("You will stop receiving messages from ${chat.groupTitle.ifBlank { "this group" }}.") },
            confirmButton = {
                TextButton(onClick = { showLeaveDialog = false; onLeaveGroup(); onBack() }) { Text("Leave", color = CoralDanger) }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun GroupQuickAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(bondSoftSurface(0.08f, 0.88f))
                .border(1.dp, bondBorderColor(), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = bondTextSecondary())
    }
}

private data class IcebreakerPrompt(val text: String, val subtitle: String, val popular: Boolean = false)

@Composable
fun BreakTheIceFullScreen(
    matchProfile: UserProfile,
    onBack: () -> Unit,
    onSendMessage: (UserProfile, String) -> Unit
) {
    BackHandler { onBack() }
    val prompts = remember(matchProfile.city) {
        listOf(
            IcebreakerPrompt("Chai ya Coffee date? ☕", "Classic first question", popular = true),
            IcebreakerPrompt("Best café in ${matchProfile.city.ifBlank { "Agartala" }} batao! ☕📍", "Discover local favorites"),
            IcebreakerPrompt("Weekend plan kya hai? ✨", "Casual and easy")
        )
    }
    var selectedPrompt by remember { mutableStateOf(prompts.first().text) }
    var draftMessage by remember { mutableStateOf("") }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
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
                        .clickable(onClick = onBack)
                        .testTag("icebreaker_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("BondChat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Break the Ice", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                }
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "More", tint = bondTextPrimary())
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(6.dp))
                Box(modifier = Modifier.size(128.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .shadow(22.dp, CircleShape, ambientColor = VioletVibrant)
                            .clip(CircleShape)
                            .border(2.5.dp, Brush.linearGradient(listOf(VioletVibrant, RoseAccent)), CircleShape)
                            .padding(4.dp)
                    ) {
                        BondAvatar(name = matchProfile.displayName, colorHex = matchProfile.avatarColorHex, photoUrl = matchProfile.photoUrl, size = 112.dp)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = 4.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(RoseAccent, VioletVibrant)))
                            .border(2.dp, Color(0xFF140826), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("👋 Say hi to ${matchProfile.displayName.substringBefore(" ")}!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                    Text("Pick a fun icebreaker or write your own", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    prompts.forEach { prompt ->
                        val active = selectedPrompt == prompt.text && draftMessage.isBlank()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (active) Modifier.shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = VioletVibrant)
                                    else Modifier
                                )
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (active) VioletPrimary.copy(alpha = 0.25f) else bondSoftSurface(0.06f, 0.88f))
                                .border(if (active) 1.5.dp else 1.dp, if (active) VioletVibrant else bondBorderColor(), RoundedCornerShape(22.dp))
                                .clickable {
                                    selectedPrompt = prompt.text
                                    draftMessage = ""
                                }
                                .padding(18.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(prompt.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Text(prompt.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (prompt.popular) {
                                        Spacer(Modifier.height(2.dp))
                                        Surface(color = bondSoftSurface(0.12f, 0.90f), shape = RoundedCornerShape(50)) {
                                            Text("Most popular", style = MaterialTheme.typography.labelSmall, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                                        }
                                    }
                                }
                                RemovalRadioCircle(selected = active, activeColor = VioletVibrant)
                            }
                        }
                    }
                }
            }

            // Bottom Message Composer Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(bondSoftSurface(0.07f, 0.88f))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                    .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.EmojiEmotions, contentDescription = null, tint = Color.White.copy(alpha = 0.65f))
                OutlinedTextField(
                    value = draftMessage,
                    onValueChange = { draftMessage = it },
                    placeholder = { Text("Write a private message...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = bondTextPrimary(),
                        unfocusedTextColor = bondTextPrimary()
                    ),
                    modifier = Modifier.weight(1f).testTag("icebreaker_message_input")
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .shadow(10.dp, CircleShape, ambientColor = VioletVibrant)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                        .clickable {
                            val toSend = draftMessage.trim().ifBlank { selectedPrompt }
                            onSendMessage(matchProfile, toSend)
                            onBack()
                        }
                        .testTag("icebreaker_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send icebreaker", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
