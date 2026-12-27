package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.delay

// =====================================================================
// 7. Voice Rooms Discovery Hub
// =====================================================================

data class VoiceRoomEntry(
    val id: String,
    val title: String,
    val hostName: String,
    val category: String,
    val listenerCount: Int,
    val isLive: Boolean,
    val scheduleLabel: String = "LIVE",
    val speakerInitials: List<String> = listOf("A", "R", "P", "K")
)

private val defaultVoiceRooms = listOf(
    VoiceRoomEntry("vr1", "Late Night Chai & Music", "Ananya Sharma", "Music", 284, true, "LIVE", listOf("A", "R", "P", "K")),
    VoiceRoomEntry("vr2", "Agartala Singles Meetup", "Rohan Das", "Dating", 142, true, "LIVE", listOf("R", "M", "S", "N")),
    VoiceRoomEntry("vr3", "Indie Acoustic Unplugged", "Priya Sen", "Music", 96, true, "LIVE", listOf("P", "D", "K", "T")),
    VoiceRoomEntry("vr4", "Weekend Cafe Recommendations", "Kabir Roy", "Local", 73, false, "Tonight 8:30 PM", listOf("K", "Z", "A")),
    VoiceRoomEntry("vr5", "Blind Speed Dating Round 2", "Meera Nair", "Dating", 215, false, "Tomorrow 9 PM", listOf("M", "V", "N"))
)

@Composable
fun VoiceRoomsHubFullScreen(
    customRooms: List<VoiceRoomEntry> = emptyList(),
    onBack: () -> Unit,
    onOpenStartRoom: () -> Unit,
    onJoinRoom: (VoiceRoomEntry) -> Unit,
    onOpenBlindMatch: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val filters = listOf("Live Now", "Music", "Dating", "Local", "Upcoming")
    var selectedFilter by remember { mutableStateOf("Live Now") }
    val remindedIds = remember { mutableStateListOf<String>() }

    val allRooms = remember(customRooms) { (customRooms + defaultVoiceRooms).distinctBy { it.id } }
    val filteredRooms = allRooms.filter { room ->
        when (selectedFilter) {
            "Live Now" -> room.isLive
            "Upcoming" -> !room.isLive
            else -> room.category.equals(selectedFilter, ignoreCase = true)
        }
    }

    val pulse by rememberInfiniteTransition(label = "vr_live").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "vr_dot"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    Text("Voice Rooms", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                }
                Box(
                    modifier = Modifier
                        .shadow(14.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                        .clickable(onClick = onOpenStartRoom)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("start_voice_room_cta")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Start Room", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Blind Match Spotlight Banner
            BondGlassCard(
                cornerRadius = 22.dp,
                glowAlpha = 0.45f,
                onClick = onOpenBlindMatch,
                modifier = Modifier.fillMaxWidth().testTag("open_blind_match_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(RoseAccent.copy(alpha = 0.22f), VioletPrimary.copy(alpha = 0.28f))))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("BLIND MATCH • VOICE DATING", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFBCFE8))
                        Text("Talk first. Reveal photo on mutual like!", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Enter", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    val selected = filter == selectedFilter
                    Surface(
                        color = if (selected) VioletPrimary else Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, if (selected) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedFilter = filter }
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelLarge,
                            color = bondTextPrimary(),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // Room Cards
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 18.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredRooms, key = { it.id }) { room ->
                    val reminded = room.id in remindedIds
                    val avatarHexes = listOf("#7C3AED", "#EC4899", "#0EA5E9", "#10B981")
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (room.isLive) CoralDanger.copy(alpha = 0.2f) else VioletPrimary.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(
                                        1.dp,
                                        if (room.isLive) CoralDanger.copy(alpha = 0.55f) else VioletVibrant.copy(alpha = 0.5f),
                                        RoundedCornerShape(50)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (room.isLive) {
                                            Box(
                                                Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(CoralDanger.copy(alpha = pulse))
                                            )
                                        } else {
                                            Icon(Icons.Default.Schedule, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(12.dp))
                                        }
                                        Text(
                                            text = if (room.isLive) "LIVE • ${room.listenerCount}" else room.scheduleLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = bondTextPrimary()
                                        )
                                    }
                                }
                                Text(room.category, style = MaterialTheme.typography.labelMedium, color = bondAccentText())
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(room.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("Hosted by ${room.hostName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    room.speakerInitials.forEachIndexed { idx, init ->
                                        Box(modifier = Modifier.offset(x = (-idx * 8).dp)) {
                                            BondAvatar(name = init, colorHex = avatarHexes[idx % avatarHexes.size], size = 34.dp)
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (room.isLive) {
                                                Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary))
                                            } else if (reminded) {
                                                Brush.horizontalGradient(listOf(EmeraldOnline.copy(alpha = 0.55f), EmeraldOnline.copy(alpha = 0.35f)))
                                            } else {
                                                Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.1f)))
                                            }
                                        )
                                        .border(1.dp, if (room.isLive) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                                        .clickable {
                                            if (room.isLive) {
                                                onJoinRoom(room)
                                            } else {
                                                if (reminded) {
                                                    remindedIds.remove(room.id)
                                                    onNotify("Reminder removed for ${room.title}")
                                                } else {
                                                    remindedIds.add(room.id)
                                                    onNotify("Reminder set for ${room.title} ✓")
                                                }
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 9.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        if (!room.isLive) {
                                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(14.dp))
                                        }
                                        Text(
                                            text = if (room.isLive) "Join Room" else if (reminded) "Reminded" else "Remind Me",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = bondTextPrimary()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// 8. Send a Gift Full-Screen Modal (3x2 Grid + Wallet Balance + Note)
// =====================================================================

private data class VirtualGift(val emoji: String, val name: String, val priceInr: Int)

@Composable
fun SendGiftFullScreen(
    recipientName: String,
    walletBalanceInr: Int,
    onBack: () -> Unit,
    onAddMoney: () -> Unit,
    onSendGift: (giftName: String, amountInr: Int, note: String) -> Unit
) {
    BackHandler { onBack() }
    val gifts = remember {
        listOf(
            VirtualGift("🌹", "Rose", 19),
            VirtualGift("☕", "Chai Cup", 49),
            VirtualGift("❤️", "Heart", 99),
            VirtualGift("✨", "Sparkle", 149),
            VirtualGift("👑", "Crown", 299),
            VirtualGift("💎", "Diamond", 999)
        )
    }
    var selectedGift by remember { mutableStateOf(gifts[1]) }
    var note by remember { mutableStateOf("") }

    val pulse by rememberInfiniteTransition(label = "gift_wave").animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "gift_ring"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Speaker Preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close gifts", tint = bondTextPrimary())
                    }
                }
                Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = VioletVibrant.copy(alpha = 0.25f),
                            radius = size.minDimension * 0.48f * pulse,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = RoseAccent.copy(alpha = 0.3f),
                            radius = size.minDimension * 0.38f,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    BondAvatar(name = recipientName, colorHex = "#EC4899", size = 76.dp, online = true)
                }
                Text("Speaking live • $recipientName", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
            }

            // Bottom Glass Sheet Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF28124D), Color(0xFF130726))))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Send a Gift to ${recipientName.substringBefore(" ")}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = bondTextPrimary()
                    )
                    Surface(
                        color = bondSoftSurface(0.08f, 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onAddMoney)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                            Text("₹$walletBalanceInr • + Add", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        }
                    }
                }

                // 3x2 Gift Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    gifts.chunked(3).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { gift ->
                                val selected = gift == selectedGift
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (selected) Modifier.shadow(14.dp, RoundedCornerShape(18.dp), ambientColor = VioletVibrant)
                                            else Modifier
                                        )
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(
                                            if (selected) Brush.verticalGradient(listOf(VioletPrimary.copy(alpha = 0.55f), VioletPrimary.copy(alpha = 0.25f)))
                                            else Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.05f)))
                                        )
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) VioletVibrant else bondBorderColor(),
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clickable { selectedGift = gift }
                                        .padding(vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(gift.emoji, fontSize = 26.sp)
                                    Text(gift.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Text("₹${gift.priceInr}", style = MaterialTheme.typography.labelSmall, color = bondAccentText())
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("Add a sweet note (optional)...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                BondGlowButton(
                    text = "Send ${selectedGift.name} ${selectedGift.emoji} • ₹${selectedGift.priceInr}",
                    onClick = { onSendGift(selectedGift.name, selectedGift.priceInr, note.trim()) },
                    modifier = Modifier.fillMaxWidth().testTag("send_gift_confirm_button")
                )
            }
        }
    }
}

// =====================================================================
// 9. Blind Match Voice Dating Screen
// =====================================================================

@Composable
fun BlindMatchVoiceFullScreen(
    onBack: () -> Unit,
    onMatchRevealed: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val prompts = remember {
        listOf(
            "What's your ideal rainy Sunday?",
            "Chai tapri or aesthetic coffee shop?",
            "One song you can listen to forever?",
            "What makes you laugh instantly?"
        )
    }
    var promptIndex by remember { mutableIntStateOf(0) }
    var matchIndex by remember { mutableIntStateOf(0) }
    var muted by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(138) } // 02:18

    val mysteryMatches = remember {
        listOf(
            Triple("Mystery Match, 22 • 3 km away", "Likes indie music & rainy drives", "Ananya"),
            Triple("Mystery Match, 24 • 5 km away", "Bookworm & sunset photographer", "Meera"),
            Triple("Mystery Match, 23 • 2 km away", "Foodie & late-night gamer", "Rohan")
        )
    }
    val active = mysteryMatches[matchIndex % mysteryMatches.size]

    LaunchedEffect(matchIndex) {
        secondsLeft = 138
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val wave by rememberInfiniteTransition(label = "blind_wave").animateFloat(
        initialValue = 0.86f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "blind_ring"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with Live pill & countdown timer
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

                Surface(
                    color = RoseAccent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, RoseAccent.copy(alpha = 0.6f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(RoseAccent))
                        Text("BLIND MATCH • Live", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    }
                }

                Surface(
                    color = bondSoftSurface(0.10f, 0.9f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Text(
                        text = "%02d:%02d".format(secondsLeft / 60, secondsLeft % 60),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = bondTextPrimary(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            // Concentric Waveform Orb + Blurred Mystery Silhouette
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension * 0.45f
                        drawCircle(
                            brush = Brush.radialGradient(listOf(VioletVibrant.copy(alpha = 0.35f), Color.Transparent)),
                            radius = r * wave
                        )
                        drawCircle(color = VioletVibrant.copy(alpha = 0.32f), radius = r * 0.96f * wave, style = Stroke(width = 2.dp.toPx()))
                        drawCircle(color = RoseAccent.copy(alpha = 0.35f), radius = r * 0.78f, style = Stroke(width = 2.dp.toPx()))
                        drawCircle(color = Color.White.copy(alpha = 0.25f), radius = r * 0.62f, style = Stroke(width = 1.5.dp.toPx()))
                    }
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .shadow(24.dp, CircleShape, ambientColor = RoseAccent)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF3E196B), Color(0xFF140826))))
                            .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Mystery match silhouette",
                            tint = Color(0xFFE9D5FF).copy(alpha = 0.75f),
                            modifier = Modifier.size(58.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(active.first, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(active.second, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD8B4FE))
                    Text("Mutual Like unlocks full profile & photo!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Icebreaker Prompt Card
                BondGlassCard(
                    cornerRadius = 20.dp,
                    onClick = { promptIndex = (promptIndex + 1) % prompts.size },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("CURRENT PROMPT", style = MaterialTheme.typography.labelSmall, color = bondAccentText(), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("\"${prompts[promptIndex]}\"", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary(), textAlign = TextAlign.Center)
                    }
                }
            }

            // Bottom Control Dock: Skip | Mute | Prompt Dice | Like to Reveal
            BondGlassCard(cornerRadius = 28.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BlindDockAction(Icons.Default.Close, "Skip", CoralDanger) {
                        matchIndex += 1
                        onNotify("Connecting next mystery voice...")
                    }
                    BlindDockAction(if (muted) Icons.Default.MicOff else Icons.Default.Mic, if (muted) "Muted" else "Mute", Color.White) {
                        muted = !muted
                    }
                    BlindDockAction(Icons.Default.Casino, "Prompt", Color(0xFFD8B4FE)) {
                        promptIndex = (promptIndex + 1) % prompts.size
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onMatchRevealed(active.third)
                            }
                            .testTag("blind_match_like_reveal")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(14.dp, CircleShape, ambientColor = RoseAccent)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(VioletVibrant, RoseAccent))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Like to Reveal", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Reveal", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun BlindDockAction(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
                .border(1.dp, bondBorderColor(), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// =====================================================================
// 10. Start a Voice Room Screen
// =====================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StartVoiceRoomFullScreen(
    hostName: String,
    onBack: () -> Unit,
    onLaunchRoom: (VoiceRoomEntry) -> Unit
) {
    BackHandler { onBack() }
    var roomTitle by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("Chai & Talk") }
    var privacy by remember { mutableStateOf("Public") }
    var goLiveNow by remember { mutableStateOf(true) }
    var allowRaiseHand by remember { mutableStateOf(true) }

    val topics = listOf(
        "Music" to Icons.Default.MusicNote,
        "Chai & Talk" to Icons.Default.LocalCafe,
        "Match Zone" to Icons.Default.FavoriteBorder,
        "Career" to Icons.Default.Work,
        "Gaming" to Icons.Default.SportsEsports,
        "Movies" to Icons.Default.Movie
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                Text("Start a Voice Room", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Room Title", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
                OutlinedTextField(
                    value = roomTitle,
                    onValueChange = { roomTitle = it },
                    placeholder = { Text("Late night chill & music...") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("start_room_title_input")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Choose Topic", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    topics.forEach { (label, icon) ->
                        val active = selectedTopic == label
                        Surface(
                            color = if (active) VioletPrimary else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(1.dp, if (active) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedTopic = label }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(label, style = MaterialTheme.typography.labelLarge, color = bondTextPrimary())
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Room Privacy", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(bondSoftSurface(0.07f, 0.88f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(18.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "Public" to Icons.Default.Public,
                        "Friends" to Icons.Default.Group,
                        "Invite Only" to Icons.Default.Lock
                    ).forEach { (label, icon) ->
                        val active = privacy == label
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) VioletPrimary else Color.Transparent)
                                .clickable { privacy = label },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary(), maxLines = 1)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Schedule", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BondGlassCard(
                        cornerRadius = 18.dp,
                        glowAlpha = if (goLiveNow) 0.45f else 0f,
                        onClick = { goLiveNow = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.GraphicEq, contentDescription = null, tint = if (goLiveNow) RoseAccent else Color.White)
                            Text("Go Live Now", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        }
                    }
                    BondGlassCard(
                        cornerRadius = 18.dp,
                        glowAlpha = if (!goLiveNow) 0.45f else 0f,
                        onClick = { goLiveNow = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = if (!goLiveNow) VioletVibrant else Color.White)
                            Text("Schedule", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        }
                    }
                }
            }

            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.PanTool, contentDescription = null, tint = AmberGold)
                        Text("Allow Listeners to Raise Hand", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                    }
                    Switch(
                        checked = allowRaiseHand,
                        onCheckedChange = { allowRaiseHand = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            BondGlowButton(
                text = if (goLiveNow) "Go Live Now" else "Schedule Room",
                leadingIcon = if (goLiveNow) Icons.Default.GraphicEq else Icons.Default.Schedule,
                onClick = {
                    val finalTitle = roomTitle.trim().ifBlank { "$selectedTopic Hangout" }
                    onLaunchRoom(
                        VoiceRoomEntry(
                            id = "vr_custom_${System.currentTimeMillis()}",
                            title = finalTitle,
                            hostName = hostName.ifBlank { "You" },
                            category = selectedTopic,
                            listenerCount = if (goLiveNow) 1 else 0,
                            isLive = goLiveNow,
                            scheduleLabel = if (goLiveNow) "LIVE" else "Scheduled • Tonight",
                            speakerInitials = listOf(hostName.take(1).ifBlank { "Y" })
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("launch_voice_room_button")
            )
        }
    }
}
