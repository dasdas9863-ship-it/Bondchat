package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.SampleSeedData
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.UserProfile
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatInfoFullScreen(
    chat: ChatRoom,
    currentUserId: String,
    messages: List<ChatMessage>,
    blockedUserIds: List<String>,
    wallpaperName: String,
    onBack: () -> Unit,
    onStartAudioCall: (String, String) -> Unit,
    onOpenSearchMessages: () -> Unit,
    onToggleLock: () -> Unit,
    onSetDisappearing: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onClearChat: () -> Unit,
    onBlockUser: (String) -> Unit,
    onTogglePin: () -> Unit,
    onOpenWallpaperTheme: (() -> Unit)? = null
) {
    BackHandler { onBack() }

    val isGroup = chat.groupChat || chat.memberUids.size > 2
    val peerUid = chat.memberUids.firstOrNull { it != currentUserId } ?: currentUserId
    val displayTitle = if (isGroup) {
        chat.groupTitle.ifBlank { "Group Chat (${chat.memberUids.size})" }
    } else {
        chat.participantNames[peerUid] ?: "BondChat Friend"
    }
    val seedPeer = SampleSeedData.starterMatchProfiles.firstOrNull { it.userId == peerUid }
    val statusLine = if (isGroup) {
        "${chat.memberUids.size} members • Online"
    } else {
        "Online • ${seedPeer?.city ?: "Mumbai"}"
    }

    val isLocked = currentUserId in chat.lockedBy
    val isMuted = currentUserId in chat.mutedBy
    val isBlocked = peerUid in blockedUserIds
    val mediaItems = remember(messages) {
        messages.filter { currentUserId !in it.deletedFor && it.mediaType != "TEXT" }
    }

    var showMenu by remember { mutableStateOf(false) }
    var showWallpapers by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showAllMediaDialog by remember { mutableStateOf(false) }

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
            // Top bar: < Back | Chat Info | ...
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onBack)
                        .padding(end = 8.dp)
                        .testTag("chat_info_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    Text("Back", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                }

                Text(
                    text = if (isGroup) "Group Info" else "Chat Info",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )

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
                        Icon(Icons.Default.MoreHoriz, contentDescription = "Chat info options", tint = bondTextPrimary())
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (currentUserId in chat.pinnedBy) "Unpin Chat" else "Pin Chat") },
                            onClick = { showMenu = false; onTogglePin() }
                        )
                        DropdownMenuItem(
                            text = { Text("Search in Chat") },
                            onClick = { showMenu = false; onOpenSearchMessages() }
                        )
                    }
                }
            }

            // Centered Avatar + Name + Online Status
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isGroup) {
                    val memberNames = chat.memberUids
                        .filter { it != currentUserId }
                        .mapNotNull { chat.participantNames[it] }
                        .ifEmpty { listOf("Crew", "Friend") }
                    Box(modifier = Modifier.size(width = 132.dp, height = 96.dp), contentAlignment = Alignment.Center) {
                        Box(modifier = Modifier.offset(x = (-22).dp)) {
                            BondAvatar(name = memberNames.getOrElse(0) { "A" }, colorHex = "#7C3AED", size = 76.dp)
                        }
                        Box(modifier = Modifier.offset(x = 22.dp)) {
                            BondAvatar(name = memberNames.getOrElse(1) { "B" }, colorHex = "#EC4899", size = 76.dp, online = true)
                        }
                    }
                } else {
                    BondAvatar(
                        name = displayTitle,
                        colorHex = seedPeer?.avatarColorHex ?: "#7C3AED",
                        photoUrl = seedPeer?.photoUrl.orEmpty(),
                        size = 94.dp,
                        online = true,
                        verified = seedPeer?.verified == true
                    )
                }

                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )
                Text(
                    text = statusLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick Actions Row: Call | Media | Search
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ChatInfoActionCircle(
                    icon = Icons.Default.Call,
                    label = "Call",
                    onClick = { onStartAudioCall(peerUid, displayTitle) }
                )
                ChatInfoActionCircle(
                    icon = Icons.Default.PhotoLibrary,
                    label = "Media",
                    onClick = { showAllMediaDialog = true }
                )
                ChatInfoActionCircle(
                    icon = Icons.Default.Search,
                    label = "Search",
                    onClick = onOpenSearchMessages
                )
            }

            // Media, Links & Docs Card
            BondGlassCard(
                cornerRadius = 22.dp,
                onClick = { showAllMediaDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Media, Links & Docs",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = bondTextPrimary()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${mediaItems.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (mediaItems.isEmpty()) {
                            repeat(4) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(bondSoftSurface(0.06f, 0.88f))
                                        .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        when (idx) {
                                            0 -> Icons.Default.Image
                                            1 -> Icons.Default.Videocam
                                            2 -> Icons.Default.GraphicEq
                                            else -> Icons.Default.Description
                                        },
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.35f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        } else {
                            mediaItems.take(4).forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(VioletPrimary.copy(alpha = 0.22f))
                                        .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (item.mediaType == "IMAGE" && item.mediaUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = item.mediaUrl,
                                            contentDescription = "Shared photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            when (item.mediaType) {
                                                "VIDEO" -> Icons.Default.Videocam
                                                "AUDIO" -> Icons.Default.GraphicEq
                                                else -> Icons.Default.Description
                                            },
                                            contentDescription = item.mediaType,
                                            tint = bondAccentText(),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            if (mediaItems.size > 4) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.1f))
                                        .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+${mediaItems.size - 4}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Privacy & Settings Card
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Privacy & Settings",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = bondTextPrimary()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Chat Lock", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                            Text(
                                "(PIN / Biometric)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isLocked,
                            onCheckedChange = { onToggleLock() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = VioletVibrant
                            )
                        )
                    }

                    HorizontalDivider(color = bondBorderColor())

                    // Disappearing Messages segmented strip
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Disappearing Messages", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                        val timerOptions = listOf(0 to "Off", 86400 to "24h", 604800 to "7d", 7776000 to "90d")
                        Surface(
                            color = bondSoftSurface(0.06f, 0.88f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                timerOptions.forEach { (sec, lbl) ->
                                    val selected = chat.disappearingSeconds == sec
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .then(
                                                if (selected) {
                                                    Modifier.background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { onSetDisappearing(sec) }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = lbl,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = bondBorderColor())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mute Notifications", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                        Switch(
                            checked = isMuted,
                            onCheckedChange = { onToggleMute() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldOnline
                            )
                        )
                    }

                    HorizontalDivider(color = bondBorderColor())

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable {
                                if (onOpenWallpaperTheme != null) onOpenWallpaperTheme() else showWallpapers = !showWallpapers
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Wallpaper & Theme", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                            Text(wallpaperName, style = MaterialTheme.typography.bodySmall, color = bondAccentText())
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Choose wallpaper",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = showWallpapers) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Midnight Velvet", "Aurora Violet", "Rose Dusk", "Emerald Mist").forEach { wp ->
                                BondChoicePill(
                                    label = wp,
                                    selected = wallpaperName == wp,
                                    onClick = { onSelectWallpaper(wp) }
                                )
                            }
                        }
                    }
                }
            }

            // Red Danger Card: Clear Chat / Block User
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { showClearConfirm = true }
                            .padding(vertical = 12.dp)
                            .testTag("chat_info_clear_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Clear Chat", color = CoralDanger, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    if (!isGroup) {
                        HorizontalDivider(color = bondBorderColor())
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { onBlockUser(peerUid) }
                                .padding(vertical = 12.dp)
                                .testTag("chat_info_block_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Block, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = if (isBlocked) "Unblock ${displayTitle.substringBefore(" ")}" else "Block ${displayTitle.substringBefore(" ")}",
                                color = CoralDanger,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Chat History?") },
            text = { Text("Messages in this conversation will be cleared for your view on this account.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger),
                    onClick = {
                        showClearConfirm = false
                        onClearChat()
                    }
                ) { Text("Clear Chat") }
            },
            dismissButton = { TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showAllMediaDialog) {
        AlertDialog(
            onDismissRequest = { showAllMediaDialog = false },
            title = { Text("Shared Media (${mediaItems.size})") },
            text = {
                if (mediaItems.isEmpty()) {
                    Text("No photos, voice notes, or documents shared yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        mediaItems.forEach { item ->
                            BondGlassCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        when (item.mediaType) {
                                            "IMAGE" -> Icons.Default.Image
                                            "VIDEO" -> Icons.Default.Videocam
                                            "AUDIO" -> Icons.Default.GraphicEq
                                            else -> Icons.Default.Description
                                        },
                                        contentDescription = null,
                                        tint = bondAccentText()
                                    )
                                    Text(
                                        text = "[${item.mediaType}] ${item.text}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAllMediaDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ChatInfoActionCircle(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(bondSoftSurface(0.08f, 0.88f))
                .border(1.dp, bondBorderColor(), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = bondTextPrimary(), modifier = Modifier.size(22.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CreateGroupChatSheetContent(
    candidates: List<UserProfile>,
    onDismiss: () -> Unit,
    onCreateGroup: (String, List<UserProfile>) -> Unit
) {
    var groupTitle by remember { mutableStateOf("Weekend Crew") }
    var search by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    val filtered = remember(candidates, search) {
        candidates.filter { p ->
            search.isBlank() || p.displayName.contains(search, ignoreCase = true) || p.city.contains(search, ignoreCase = true)
        }
    }
    val chosenProfiles = remember(candidates, selectedIds) {
        candidates.filter { it.userId in selectedIds }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.GroupAdd, contentDescription = null, tint = bondAccentText())
                Text("New Group Chat", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "${selectedIds.size} selected",
                style = MaterialTheme.typography.labelMedium,
                color = bondAccentText()
            )
        }

        OutlinedTextField(
            value = groupTitle,
            onValueChange = { groupTitle = it.take(40) },
            label = { Text("Group Name") },
            placeholder = { Text("e.g. Weekend Crew") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                unfocusedContainerColor = bondSoftSurface(0.04f, 0.88f),
                focusedBorderColor = VioletVibrant,
                unfocusedBorderColor = bondBorderColor()
            ),
            modifier = Modifier.fillMaxWidth().testTag("group_title_input")
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search friends to add...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        filtered.forEach { person ->
            val checked = person.userId in selectedIds
            BondGlassCard(
                cornerRadius = 18.dp,
                onClick = {
                    selectedIds = if (checked) selectedIds - person.userId else selectedIds + person.userId
                },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BondAvatar(
                        name = person.displayName,
                        colorHex = person.avatarColorHex,
                        photoUrl = person.photoUrl,
                        size = 44.dp,
                        online = person.onlineStatus == "Online"
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(person.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${person.city} • ${person.relationshipStatus}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (checked) VioletVibrant else bondSoftSurface(0.08f, 0.88f))
                            .border(1.dp, if (checked) VioletVibrant else bondBorderColor(), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (checked) {
                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        BondGlowButton(
            text = "Create Group (${chosenProfiles.size + 1})",
            enabled = chosenProfiles.isNotEmpty(),
            onClick = { onCreateGroup(groupTitle.ifBlank { "Weekend Crew" }, chosenProfiles) },
            modifier = Modifier.fillMaxWidth().testTag("create_group_confirm_button")
        )
        TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Cancel")
        }
        Spacer(Modifier.height(10.dp))
    }
}
