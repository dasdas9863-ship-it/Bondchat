package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalAppSettings
import com.example.core.SampleSeedData
import com.example.data.model.ChatRoom
import com.example.data.model.FriendRequest
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.delay

@Composable
fun InviteEarnFullScreen(
    displayName: String,
    joinedCount: Int,
    rewardsEarnedInr: Int,
    onBack: () -> Unit,
    onClaimCode: (String, String) -> Unit,
    onNotice: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val inviteCode = remember(displayName) {
        val clean = displayName.substringBefore(" ").uppercase().filter(Char::isLetterOrDigit).take(6)
        "${clean.ifBlank { "BOND" }}100"
    }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showRedeemDialog by remember { mutableStateOf(false) }
    var friendCodeInput by remember { mutableStateOf("") }

    fun launchShare(text: String, targetPackage: String? = null) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (targetPackage != null) setPackage(targetPackage)
        }
        runCatching {
            if (targetPackage != null) context.startActivity(intent)
            else context.startActivity(Intent.createChooser(intent, "Share BondChat Invite"))
        }.onFailure {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            runCatching { context.startActivity(Intent.createChooser(fallback, "Share Invite")) }
        }
    }

    val shareCopy = "Join me on BondChat! Use my invite code $inviteCode during setup and we both get ₹100 in wallet rewards 💜"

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
            // Top bar: < | Invite & Earn | ...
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
                        .testTag("invite_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Invite & Earn", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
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
                        Icon(Icons.Default.MoreHoriz, contentDescription = "More invite options", tint = bondTextPrimary())
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Apply Friend's Invite Code") },
                            onClick = { showMenu = false; showRedeemDialog = true }
                        )
                        DropdownMenuItem(
                            text = { Text("Referral Terms & Conditions") },
                            onClick = { showMenu = false; showTermsDialog = true }
                        )
                    }
                }
            }

            // Glowing Gift Box + Floating ₹ Coins Graphic
            Box(
                modifier = Modifier.size(152.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(VioletVibrant.copy(alpha = 0.36f), Color.Transparent),
                            center = center,
                            radius = size.minDimension * 0.52f
                        )
                    )
                    // Gift box base
                    val boxLeft = size.width * 0.25f
                    val boxTop = size.height * 0.44f
                    val boxW = size.width * 0.50f
                    val boxH = size.height * 0.38f
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)),
                        topLeft = Offset(boxLeft, boxTop),
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                    )
                    // Vertical gold ribbon
                    drawRect(
                        color = AmberGold,
                        topLeft = Offset(center.x - 8.dp.toPx(), boxTop),
                        size = Size(16.dp.toPx(), boxH)
                    )
                    // Tilted gift lid
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFF3F3F46), VioletPrimary)),
                        topLeft = Offset(boxLeft - 8.dp.toPx(), boxTop - 22.dp.toPx()),
                        size = Size(boxW + 16.dp.toPx(), 20.dp.toPx()),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    // Floating coin orbs
                    drawCircle(color = AmberGold, radius = 17.dp.toPx(), center = Offset(size.width * 0.77f, size.height * 0.26f))
                    drawCircle(color = AmberGold, radius = 16.dp.toPx(), center = Offset(size.width * 0.75f, size.height * 0.75f))
                    drawCircle(color = Color(0xFFFBBF24), radius = 15.dp.toPx(), center = Offset(center.x - 10.dp.toPx(), boxTop - 4.dp.toPx()))
                    drawCircle(color = VioletVibrant, radius = 13.dp.toPx(), center = Offset(center.x + 14.dp.toPx(), boxTop - 8.dp.toPx()))
                }
                Text(
                    text = "₹",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF451A03),
                    modifier = Modifier.padding(bottom = 14.dp, end = 16.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Earn ₹100 Per Friend",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = bondTextPrimary(),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "When your friend joins BondChat and completes setup, you both get ₹100!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
            }

            // Dashed Glowing Invite Code Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = VioletVibrant.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(22.dp))
                    .background(bondSoftSurface(0.05f, 0.88f))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = VioletVibrant.copy(alpha = 0.65f),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                        ),
                        cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx())
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "YOUR INVITE CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.1.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = inviteCode,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = bondTextPrimary()
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy invite code",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable {
                                        clipboard.setText(AnnotatedString(inviteCode))
                                        onNotice("Invite code $inviteCode copied!")
                                    }
                            )
                        }
                    }

                    Surface(
                        color = VioletPrimary,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .shadow(10.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                clipboard.setText(AnnotatedString(inviteCode))
                                onNotice("Invite code $inviteCode copied!")
                            }
                            .testTag("invite_copy_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(16.dp))
                            Text("Copy", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Rewards Earned Status Pill
            BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(EmeraldOnline))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Rewards Earned: ₹$rewardsEarnedInr • $joinedCount friends joined",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = bondTextPrimary()
                    )
                }
            }

            // Quick Share Section
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Quick Share", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        color = bondSoftSurface(0.05f, 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .border(1.dp, EmeraldOnline.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { launchShare(shareCopy, "com.whatsapp") }
                            .testTag("invite_whatsapp_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.ChatBubble, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("WhatsApp", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                        }
                    }
                    Surface(
                        color = bondSoftSurface(0.05f, 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .border(1.dp, RoseAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { launchShare(shareCopy, "com.instagram.android") }
                            .testTag("invite_instagram_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Instagram", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                        }
                    }
                }
            }

            BondGlowButton(
                text = "Share Invite Link",
                leadingIcon = Icons.Default.Share,
                onClick = { launchShare(shareCopy) },
                modifier = Modifier.fillMaxWidth().testTag("invite_share_link_button")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { showRedeemDialog = true }) {
                    Text("Have a code?", color = bondAccentText())
                }
                TextButton(onClick = { showTermsDialog = true }) {
                    Text("View Referral Terms & Conditions", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showRedeemDialog) {
        AlertDialog(
            onDismissRequest = { showRedeemDialog = false },
            title = { Text("Apply Friend's Invite Code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Enter a friend's referral code to unlock ₹100 instant wallet bonus.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = friendCodeInput,
                        onValueChange = { friendCodeInput = it.uppercase() },
                        label = { Text("Referral Code (e.g. ANANYA100)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRedeemDialog = false
                        onClaimCode(friendCodeInput, inviteCode)
                        friendCodeInput = ""
                    }
                ) { Text("Claim ₹100") }
            },
            dismissButton = {
                TextButton(onClick = { showRedeemDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Referral Terms & Conditions") },
            text = {
                Text(
                    "1. Share your personal code with friends joining BondChat.\n" +
                        "2. Both accounts receive ₹100 wallet credit once setup and Google Sign-In are completed.\n" +
                        "3. Rewards can be used toward Companion Bookings or withdrawn after minimum payout thresholds."
                )
            },
            confirmButton = { TextButton(onClick = { showTermsDialog = false }) { Text("Close") } }
        )
    }
}

private data class CloseFriendUi(
    val uid: String,
    val name: String,
    val subtitle: String,
    val colorHex: String,
    val online: Boolean,
    val verified: Boolean
)

@Composable
fun CloseFriendsFullScreen(
    currentUserId: String,
    mutualMatches: List<UserProfile>,
    friendRequests: List<FriendRequest>,
    chats: List<ChatRoom>,
    savedCloseFriendIds: Set<String>,
    onBack: () -> Unit,
    onSaveCloseFriends: (Set<String>) -> Unit
) {
    BackHandler { onBack() }

    val friends = remember(mutualMatches, friendRequests, chats, currentUserId) {
        val map = linkedMapOf<String, CloseFriendUi>()
        mutualMatches.filter { it.userId != currentUserId }.forEach { p ->
            map[p.userId] = CloseFriendUi(
                uid = p.userId,
                name = p.displayName,
                subtitle = "@" + p.displayName.lowercase().replace(" ", "_").take(14),
                colorHex = p.avatarColorHex,
                online = p.onlineStatus == "Online",
                verified = p.verified
            )
        }
        friendRequests.filter { it.status == "ACCEPTED" }.forEach { req ->
            val peerId = if (req.fromUserId == currentUserId) req.toUserId else req.fromUserId
            val peerName = if (req.fromUserId == currentUserId) req.toName else req.fromName
            if (peerId.isNotBlank() && peerId != currentUserId && peerId !in map) {
                map[peerId] = CloseFriendUi(
                    uid = peerId,
                    name = peerName.ifBlank { "Friend" },
                    subtitle = "@" + peerName.lowercase().replace(" ", "_").take(14),
                    colorHex = "#8B5CF6",
                    online = true,
                    verified = false
                )
            }
        }
        chats.forEach { room ->
            val peerId = room.memberUids.firstOrNull { it != currentUserId }
            if (!peerId.isNullOrBlank() && peerId !in map) {
                val peerName = room.participantNames[peerId] ?: "Friend"
                val seed = SampleSeedData.starterMatchProfiles.firstOrNull { it.userId == peerId }
                map[peerId] = CloseFriendUi(
                    uid = peerId,
                    name = peerName,
                    subtitle = "@" + peerName.lowercase().replace(" ", "_").take(14),
                    colorHex = seed?.avatarColorHex ?: "#7C3AED",
                    online = seed?.onlineStatus == "Online",
                    verified = seed?.verified == true
                )
            }
        }
        SampleSeedData.starterMatchProfiles.forEach { seed ->
            if (seed.userId != currentUserId && seed.userId !in map) {
                map[seed.userId] = CloseFriendUi(
                    uid = seed.userId,
                    name = seed.displayName,
                    subtitle = "@" + seed.displayName.lowercase().replace(" ", "_").take(14),
                    colorHex = seed.avatarColorHex,
                    online = seed.onlineStatus == "Online",
                    verified = seed.verified
                )
            }
        }
        map.values.toList()
    }

    var selectedIds by remember(savedCloseFriendIds) { mutableStateOf(savedCloseFriendIds) }
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(friends, searchQuery) {
        if (searchQuery.isBlank()) friends
        else friends.filter { it.name.contains(searchQuery, true) || it.subtitle.contains(searchQuery, true) }
    }

    BondAmbientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header: < | Close Friends | ★ N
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
                            .testTag("close_friends_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Text("Close Friends", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Surface(
                        color = VioletPrimary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.55f), RoundedCornerShape(50))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(14.dp))
                            Text("${selectedIds.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                // Info Banner
                BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldOnline.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "Only people on this list can see your Close Friends statuses & stories.",
                            style = MaterialTheme.typography.bodySmall,
                            color = bondTextSecondary(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search friends...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                        unfocusedContainerColor = bondSoftSurface(0.04f, 0.88f),
                        focusedBorderColor = VioletVibrant,
                        unfocusedBorderColor = bondBorderColor()
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.uid }) { friend ->
                        val isSelected = friend.uid in selectedIds
                        BondGlassCard(
                            cornerRadius = 22.dp,
                            onClick = {
                                selectedIds = if (isSelected) selectedIds - friend.uid else selectedIds + friend.uid
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BondAvatar(
                                    name = friend.name,
                                    colorHex = friend.colorHex,
                                    size = 50.dp,
                                    online = friend.online,
                                    verified = friend.verified
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = friend.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = friend.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            selectedIds = if (isSelected) selectedIds - friend.uid else selectedIds + friend.uid
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) EmeraldOnline else bondSoftSurface(0.06f, 0.88f))
                                            .border(
                                                1.dp,
                                                if (isSelected) EmeraldOnline else bondBorderColor(),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Default.Star else Icons.Outlined.StarBorder,
                                            contentDescription = if (isSelected) "Remove from Close Friends" else "Add to Close Friends",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF0A0314).copy(alpha = 0.96f))))
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                BondGlowButton(
                    text = "Save Close Friends (${selectedIds.size})",
                    onClick = {
                        onSaveCloseFriends(selectedIds)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_close_friends_button")
                )
            }
        }
    }
}

@Composable
fun ChatBackupFullScreen(
    settings: LocalAppSettings,
    userEmail: String,
    totalChatsCount: Int,
    onBack: () -> Unit,
    onUpdateSettings: (Boolean?, String?, Boolean?, Boolean?) -> Unit,
    onRunBackupNow: (Int, Int) -> Unit
) {
    BackHandler { onBack() }
    var isBackingUp by remember { mutableStateOf(false) }
    var showFreqMenu by remember { mutableStateOf(false) }
    var showOptionsMenu by remember { mutableStateOf(false) }

    LaunchedEffect(isBackingUp) {
        if (isBackingUp) {
            delay(950)
            onRunBackupNow(totalChatsCount, totalChatsCount * 4)
            isBackingUp = false
        }
    }

    BondAmbientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header: < | Chat Backup | ...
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
                            .testTag("chat_backup_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Text("Chat Backup", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Box {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(bondSoftSurface(0.08f, 0.88f))
                                .border(1.dp, bondBorderColor(), CircleShape)
                                .clickable { showOptionsMenu = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MoreHoriz, contentDescription = "Backup options", tint = bondTextPrimary())
                        }
                        DropdownMenu(expanded = showOptionsMenu, onDismissRequest = { showOptionsMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(if (settings.backupIncludeVideos) "Exclude Videos from Backup" else "Include Videos in Backup") },
                                onClick = {
                                    showOptionsMenu = false
                                    onUpdateSettings(null, null, null, !settings.backupIncludeVideos)
                                }
                            )
                        }
                    }
                }

                // Glowing Cloud + Lock Hero
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .shadow(22.dp, CircleShape, ambientColor = VioletVibrant, spotColor = VioletVibrant)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(VioletVibrant.copy(alpha = 0.38f), bondSoftSurface(0.06f, 0.88f))))
                            .border(1.dp, VioletVibrant.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color(0xFFE9D5FF), modifier = Modifier.size(44.dp))
                    }
                    Text("Encrypted Cloud Backup", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text(
                        text = "Back up your BondChat conversations, photos, and voice notes safely.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Summary Glass Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BackupInfoRow("Last Backup", settings.lastBackupLabel, EmeraldOnline)
                        HorizontalDivider(color = bondBorderColor())
                        BackupInfoRow("Total Size", "${settings.backupSizeMb} MB", Color.White)
                        HorizontalDivider(color = bondBorderColor())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Include Videos", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(
                                color = if (settings.backupIncludeVideos) VioletPrimary.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onUpdateSettings(null, null, null, !settings.backupIncludeVideos) }
                            ) {
                                Text(
                                    text = if (settings.backupIncludeVideos) "ON" else "OFF",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (settings.backupIncludeVideos) Color(0xFFE9D5FF) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Settings Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("End-to-End Encrypted Backup", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                Text(
                                    text = if (settings.backupE2eEnabled) "Protected" else "Standard cloud encryption",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (settings.backupE2eEnabled) EmeraldOnline else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.backupE2eEnabled,
                                onCheckedChange = { onUpdateSettings(it, null, null, null) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldOnline)
                            )
                        }

                        HorizontalDivider(color = bondBorderColor())

                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showFreqMenu = true }
                                    .padding(vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Auto Backup Frequency", style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary())
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(settings.backupFrequency, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = bondAccentText())
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = bondAccentText())
                                }
                            }
                            DropdownMenu(expanded = showFreqMenu, onDismissRequest = { showFreqMenu = false }) {
                                listOf("Daily", "Weekly", "Monthly", "Off").forEach { freq ->
                                    DropdownMenuItem(
                                        text = { Text(freq) },
                                        onClick = { showFreqMenu = false; onUpdateSettings(null, freq, null, null) }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = bondBorderColor())

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Backup over Wi-Fi only", style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary())
                            Switch(
                                checked = settings.backupWifiOnly,
                                onCheckedChange = { onUpdateSettings(null, null, it, null) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VioletVibrant)
                            )
                        }

                        HorizontalDivider(color = bondBorderColor())

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Google Drive Account", style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary(), modifier = Modifier.weight(1f))
                            Text(
                                text = userEmail.ifBlank { "Signed-in Google Account" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF0A0314).copy(alpha = 0.96f))))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isBackingUp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = bondAccentText(), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Encrypting & uploading chats...", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                    }
                } else {
                    BondGlowButton(
                        text = "Back Up Now",
                        leadingIcon = Icons.Default.Backup,
                        onClick = { isBackingUp = true },
                        modifier = Modifier.fillMaxWidth().testTag("backup_now_button")
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                    Text(
                        text = "Chats stay encrypted & synced across your devices",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BackupInfoRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
