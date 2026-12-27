package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.SampleSeedData
import com.example.data.model.ChatRoom
import com.example.data.model.CompanionBooking
import com.example.data.model.FriendRequest
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
fun BlockedUsersScreen(
    blockedUserIds: List<String>,
    onBack: () -> Unit,
    onUnblockUser: (String) -> Unit,
    onBlockUserById: (String) -> Unit
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    val resolvedUsers = remember(blockedUserIds, searchQuery) {
        blockedUserIds.map { uid ->
            val seed = SampleSeedData.starterMatchProfiles.firstOrNull { it.userId == uid }
            val displayName = seed?.displayName ?: "User_${uid.take(6)}"
            val colorHex = seed?.avatarColorHex ?: "#6D28D9"
            Triple(uid, displayName, colorHex)
        }.filter { (uid, name, _) ->
            searchQuery.isBlank() ||
                name.contains(searchQuery, ignoreCase = true) ||
                uid.contains(searchQuery, ignoreCase = true)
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
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Header: < | Blocked Users [count] | ...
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
                            .testTag("blocked_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Blocked Users",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                        Surface(
                            color = VioletPrimary.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.5f), RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "${blockedUserIds.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = bondAccentText(),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Box {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(bondSoftSurface(0.06f, 0.88f))
                                .clickable { showMenu = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MoreHoriz, contentDescription = "Blocked options", tint = bondTextPrimary())
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Block User by ID") },
                                onClick = {
                                    showMenu = false
                                    showBlockDialog = true
                                }
                            )
                            if (blockedUserIds.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Unblock First Account") },
                                    onClick = {
                                        showMenu = false
                                        onUnblockUser(blockedUserIds.first())
                                    }
                                )
                            }
                        }
                    }
                }

                // Shield Privacy Banner
                BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(VioletPrimary.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
                        }
                        Text(
                            text = "Blocked users cannot message, call, view your status, or find you in Match Zone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search blocked accounts...") },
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

                // Blocked List
                if (resolvedUsers.isEmpty()) {
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Block, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(36.dp))
                            Text(
                                text = if (blockedUserIds.isEmpty()) "No blocked accounts" else "No matching blocked accounts",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "You can block any user from chat settings or by their BondChat ID below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(resolvedUsers, key = { it.first }) { (uid, name, colorHex) ->
                            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BondAvatar(name = name, colorHex = colorHex, size = 48.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "ID: ${uid.take(16)} • Blocked",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .background(VioletPrimary.copy(alpha = 0.16f))
                                            .border(1.dp, VioletVibrant.copy(alpha = 0.65f), RoundedCornerShape(50))
                                            .clickable { onUnblockUser(uid) }
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Unblock",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = bondAccentText(),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Floating "+ Block a User by ID" Pill Button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.1f))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(22.dp))
                    .clickable { showBlockDialog = true }
                    .padding(horizontal = 22.dp)
                    .testTag("block_by_id_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Block a User by ID",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = bondTextPrimary()
                    )
                }
            }
        }
    }

    if (showBlockDialog) {
        var uidInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            title = { Text("Block User by BondChat ID") },
            text = {
                OutlinedTextField(
                    value = uidInput,
                    onValueChange = { uidInput = it },
                    label = { Text("Enter user ID or bondchat://add/ link") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (uidInput.isNotBlank()) {
                        onBlockUserById(uidInput)
                        showBlockDialog = false
                    }
                }) { Text("Block") }
            },
            dismissButton = { TextButton(onClick = { showBlockDialog = false }) { Text("Cancel") } }
        )
    }
}

private data class FriendItemUi(
    val uid: String,
    val name: String,
    val subtitle: String,
    val colorHex: String,
    val online: Boolean,
    val verified: Boolean
)

@Composable
fun MyFriendsScreen(
    currentUserId: String,
    chats: List<ChatRoom>,
    mutualMatches: List<UserProfile>,
    friendRequests: List<FriendRequest>,
    closeFriendIds: Set<String>,
    onBack: () -> Unit,
    onOpenAddQr: () -> Unit,
    onOpenChatWithFriend: (String, String) -> Unit,
    onStartCallWithFriend: (String, String) -> Unit,
    onToggleCloseFriend: (String) -> Unit,
    onOpenCloseFriends: () -> Unit = {}
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var pendingCallTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingCallTarget
        pendingCallTarget = null
        if (granted && target != null) {
            onStartCallWithFriend(target.first, target.second)
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("ALL") }

    val friendsList = remember(currentUserId, chats, mutualMatches, friendRequests) {
        val map = linkedMapOf<String, FriendItemUi>()
        mutualMatches.forEach { prof ->
            if (prof.userId != currentUserId) {
                map[prof.userId] = FriendItemUi(
                    uid = prof.userId,
                    name = prof.displayName,
                    subtitle = if (prof.onlineStatus == "Online") "Active now • ${prof.city}" else "${prof.onlineStatus} • ${prof.city}",
                    colorHex = prof.avatarColorHex,
                    online = prof.onlineStatus == "Online",
                    verified = prof.verified
                )
            }
        }
        friendRequests.filter { it.status == "ACCEPTED" }.forEach { req ->
            val peerId = if (req.fromUserId == currentUserId) req.toUserId else req.fromUserId
            val peerName = if (req.fromUserId == currentUserId) req.toName else req.fromName
            if (peerId.isNotBlank() && peerId != currentUserId && peerId !in map) {
                map[peerId] = FriendItemUi(
                    uid = peerId,
                    name = peerName.ifBlank { "Friend" },
                    subtitle = "Connected friend • ${req.fromCity}",
                    colorHex = "#8B5CF6",
                    online = true,
                    verified = false
                )
            }
        }
        chats.forEach { room ->
            val peerId = room.memberUids.firstOrNull { it != currentUserId }
            if (!peerId.isNullOrBlank() && peerId !in map) {
                val peerName = room.participantNames[peerId] ?: "BondChat Friend"
                val seed = SampleSeedData.starterMatchProfiles.firstOrNull { it.userId == peerId }
                map[peerId] = FriendItemUi(
                    uid = peerId,
                    name = peerName,
                    subtitle = if (seed?.onlineStatus == "Online") "Active now" else "Last seen recently",
                    colorHex = seed?.avatarColorHex ?: "#7C3AED",
                    online = seed?.onlineStatus != "Last seen recently",
                    verified = seed?.verified == true
                )
            }
        }
        // Always include starter community friends if list is small so friends list is immediately usable
        SampleSeedData.starterMatchProfiles.forEach { seed ->
            if (seed.userId != currentUserId && seed.userId !in map) {
                map[seed.userId] = FriendItemUi(
                    uid = seed.userId,
                    name = seed.displayName,
                    subtitle = if (seed.onlineStatus == "Online") "Active now • ${seed.city}" else "${seed.onlineStatus} • ${seed.city}",
                    colorHex = seed.avatarColorHex,
                    online = seed.onlineStatus == "Online",
                    verified = seed.verified
                )
            }
        }
        map.values.toList()
    }

    val onlineCount = remember(friendsList) { friendsList.count { it.online } }
    val filteredFriends = remember(friendsList, searchQuery, activeFilter, closeFriendIds) {
        friendsList.filter { friend ->
            val matchesQuery = searchQuery.isBlank() || friend.name.contains(searchQuery, ignoreCase = true)
            val matchesTab = when (activeFilter) {
                "ONLINE" -> friend.online
                "CLOSE" -> friend.uid in closeFriendIds
                else -> true
            }
            matchesQuery && matchesTab
        }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header: < | My Friends (N) | glowing +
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
                        .testTag("friends_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }

                Text(
                    text = "My Friends (${friendsList.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(14.dp, CircleShape, ambientColor = VioletVibrant, spotColor = VioletPrimary)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                        .clickable(onClick = onOpenAddQr)
                        .testTag("friends_add_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add friend via QR", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            // Search Bar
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

            // Filter Pills: All | Online (N) • | Close Friends
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    BondChoicePill(
                        label = "All",
                        selected = activeFilter == "ALL",
                        onClick = { activeFilter = "ALL" }
                    )
                }
                item {
                    BondChoicePill(
                        label = "Online ($onlineCount) •",
                        selected = activeFilter == "ONLINE",
                        onClick = { activeFilter = "ONLINE" }
                    )
                }
                item {
                    BondChoicePill(
                        label = "Close Friends",
                        selected = activeFilter == "CLOSE",
                        onClick = { activeFilter = "CLOSE" }
                    )
                }
                item {
                    BondChoicePill(
                        label = "Edit List ★",
                        selected = false,
                        onClick = onOpenCloseFriends
                    )
                }
            }

            if (filteredFriends.isEmpty()) {
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No friends in this filter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (activeFilter == "CLOSE") "Tap the star on any friend card to add them to Close Friends." else "Add friends via QR Code or Match Zone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredFriends, key = { it.uid }) { friend ->
                        val isClose = friend.uid in closeFriendIds
                        BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BondAvatar(
                                    name = friend.name,
                                    colorHex = friend.colorHex,
                                    size = 52.dp,
                                    online = friend.online,
                                    verified = friend.verified
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = friend.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = friend.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (friend.online) EmeraldOnline else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                // Close Friend Star Toggle (48.dp touch target)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onToggleCloseFriend(friend.uid) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isClose) Icons.Default.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "Toggle Close Friend",
                                        tint = if (isClose) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                // Purple Chat Circle Button (48.dp touch target)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .padding(2.dp)
                                        .shadow(10.dp, CircleShape, ambientColor = VioletVibrant)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                                        .clickable { onOpenChatWithFriend(friend.uid, friend.name) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = "Chat with ${friend.name}",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                // Dark Frosted Call Circle Button (48.dp touch target)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(bondSoftSurface(0.09f, 0.88f))
                                        .border(1.dp, bondBorderColor(), CircleShape)
                                        .clickable {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                onStartCallWithFriend(friend.uid, friend.name)
                                            } else {
                                                pendingCallTarget = friend.uid to friend.name
                                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Call,
                                        contentDescription = "Call ${friend.name}",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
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

@Composable
fun WalletPayoutsScreen(
    displayName: String,
    upiId: String,
    walletBalanceInr: Int,
    bookings: List<CompanionBooking>,
    customEntries: Set<String>,
    onBack: () -> Unit,
    onAddMoney: (Int, String) -> Unit,
    onOpenWithdrawScreen: () -> Unit = {},
    onOpenAddMoneyScreen: (() -> Unit)? = null,
    onOpenTransactions: () -> Unit = {},
    onCopyNotice: (String) -> Unit
) {
    BackHandler { onBack() }
    val clipboard = LocalClipboardManager.current

    var showAddMoneyDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    val transactions = remember(bookings, customEntries) {
        val list = mutableListOf<WalletTransaction>()
        // Custom top-ups / withdrawals persisted in DataStore
        customEntries.sortedDescending().forEach { line ->
            val parts = line.split("|")
            if (parts.size >= 6) {
                list += WalletTransaction(
                    id = "tx_${parts[0]}",
                    title = parts[1],
                    subtitle = parts[2],
                    amountInr = parts[3].toIntOrNull() ?: 0,
                    isCredit = parts[4] == "CREDIT",
                    statusLabel = parts[5],
                    type = parts[4]
                )
            }
        }
        // Booking transactions from Firestore
        bookings.forEach { b ->
            val isSeller = b.status == "COMPLETED"
            list += WalletTransaction(
                id = "bk_${b.id}",
                title = if (isSeller) "Payout Received • ${b.sellerName}" else "Companion Booking",
                subtitle = "${b.dateLabel} • ${b.paymentMethod}",
                amountInr = if (isSeller) b.totalInr else b.advancePaidInr,
                isCredit = isSeller,
                statusLabel = if (b.status == "COMPLETED") "Settled" else "Escrow",
                type = if (isSeller) "PAYOUT" else "BOOKING"
            )
        }
        if (list.isEmpty()) {
            list += listOf(
                WalletTransaction("seed_1", "Companion Booking", "Today, 2:30 PM • UPI", 499, false, "Completed", "BOOKING"),
                WalletTransaction("seed_2", "Payout Received", "Yesterday • Auto Settlement", 1800, true, "Settled", "PAYOUT"),
                WalletTransaction("seed_3", "Wallet Top-up (UPI)", "12 Dec • GPay", 1000, true, "Completed", "TOPUP"),
                WalletTransaction("seed_4", "Platform Fee Refund", "10 Dec • Instant Credit", 49, true, "Refunded", "REFUND")
            )
        }
        list
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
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
                        .testTag("wallet_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Wallet & Payouts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Box {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bondSoftSurface(0.06f, 0.88f))
                            .clickable { showMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = "Wallet options", tint = bondTextPrimary())
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Add Money via UPI") },
                            onClick = {
                                showMenu = false
                                if (onOpenAddMoneyScreen != null) onOpenAddMoneyScreen() else showAddMoneyDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Withdraw to Bank / UPI") },
                            onClick = { showMenu = false; onOpenWithdrawScreen() }
                        )
                        DropdownMenuItem(
                            text = { Text("All Transactions & Invoices") },
                            onClick = { showMenu = false; onOpenTransactions() }
                        )
                    }
                }
            }

            // Gradient Balance Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(22.dp, RoundedCornerShape(26.dp), ambientColor = VioletVibrant, spotColor = VioletPrimary)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF27272A), Color(0xFF18181B), Color(0xFF09090B))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Available Balance",
                            style = MaterialTheme.typography.bodyMedium,
                            color = bondTextSecondary()
                        )
                        Icon(
                            Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = "₹$walletBalanceInr",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = bondTextPrimary()
                    )

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                clipboard.setText(AnnotatedString(upiId))
                                onCopyNotice("Copied UPI ID: $upiId")
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UPI ID: $upiId",
                            style = MaterialTheme.typography.labelMedium,
                            color = bondTextPrimary()
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy UPI ID", tint = bondTextPrimary(), modifier = Modifier.size(14.dp))
                    }

                    Spacer(Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White)
                                .clickable {
                                    if (onOpenAddMoneyScreen != null) onOpenAddMoneyScreen() else showAddMoneyDialog = true
                                }
                                .testTag("wallet_add_money_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+ Add Money",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF09090B)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.16f))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                                .clickable(onClick = onOpenWithdrawScreen)
                                .testTag("wallet_withdraw_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Withdraw",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = bondTextPrimary()
                            )
                        }
                    }
                }
            }

            // Pending & Last Payout Summary Card
            BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pending: ₹600",
                        style = MaterialTheme.typography.labelLarge,
                        color = bondAccentText(),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "Account: ${displayName.substringBefore(" ")} (Verified)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onOpenTransactions) {
                    Text("See All", color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(transactions, key = { it.id }) { tx ->
                    val icon = when {
                        tx.type == "REFUND" -> Icons.Default.Refresh
                        tx.isCredit -> Icons.Default.ArrowDownward
                        else -> Icons.Default.ArrowUpward
                    }
                    val accent = if (tx.isCredit) EmeraldOnline else CoralDanger
                    BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(tx.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (tx.isCredit) "+" else "-"}₹${tx.amountInr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tx.isCredit) EmeraldOnline else Color.White
                                )
                                Text(
                                    text = tx.statusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMoneyDialog) {
        var amountText by remember { mutableStateOf("500") }
        var inputUpi by remember { mutableStateOf(upiId) }
        AlertDialog(
            onDismissRequest = { showAddMoneyDialog = false },
            title = { Text("Add Money via UPI") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = inputUpi,
                        onValueChange = { inputUpi = it },
                        label = { Text("UPI ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    if (amt > 0) {
                        onAddMoney(amt, inputUpi.ifBlank { upiId })
                        showAddMoneyDialog = false
                    }
                }) { Text("Add ₹${amountText.ifBlank { "0" }}") }
            },
            dismissButton = { TextButton(onClick = { showAddMoneyDialog = false }) { Text("Cancel") } }
        )
    }
}
