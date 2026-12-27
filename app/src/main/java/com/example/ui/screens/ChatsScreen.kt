package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.BondStrings
import com.example.core.ChatMediaManager
import com.example.core.SampleSeedData
import com.example.core.formatDurationMmSs
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.StatusStory
import com.example.data.model.UiState
import com.example.ui.components.BondAnimatedStoryRing
import com.example.ui.components.BondChatsShimmerSkeleton
import com.example.ui.components.BondMessageBubbleShimmerSkeleton
import com.example.ui.components.BondStaggeredReveal
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsTabScreen(
    strings: BondStrings,
    currentUserId: String,
    currentUserName: String,
    chatsState: UiState<List<ChatRoom>>,
    blockedUserIds: List<String>,
    unreadNotificationCount: Int = 0,
    pendingRequestCount: Int = 0,
    availableGroupCandidates: List<com.example.data.model.UserProfile> = SampleSeedData.starterMatchProfiles,
    onOpenChat: (ChatRoom) -> Unit,
    onAddFriendByCode: (String) -> Unit,
    onCreateGroupChat: (String, List<com.example.data.model.UserProfile>) -> Unit = { _, _ -> },
    onStartQuickChatWithSample: (String, String) -> Unit,
    onOpenVoiceAi: () -> Unit,
    onOpenConcierge: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenFriendRequests: () -> Unit = {},
    onOpenMyQrScreen: () -> Unit = {},
    onOpenCallsHistory: () -> Unit = {},
    onOpenNewGroup: (() -> Unit)? = null,
    onOpenGlobalSearch: () -> Unit = {},
    onOpenLiveAudioRoom: () -> Unit = {},
    onTogglePin: (ChatRoom) -> Unit,
    onToggleArchive: (ChatRoom) -> Unit,
    onToggleLock: (ChatRoom) -> Unit,
    statusesState: UiState<List<StatusStory>> = UiState.Success(emptyList()),
    onOpenMyStatus: () -> Unit = {},
    onOpenUserStatus: ((String) -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var showInlineSearch by remember { mutableStateOf(false) }
    var filterTab by remember { mutableStateOf("ALL") }
    var revealedRowId by remember { mutableStateOf<String?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showNewGroupSheet by remember { mutableStateOf(false) }
    var friendCodeInput by remember { mutableStateOf("") }
    var initialShimmer by remember { mutableStateOf(true) }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val headerBg = if (isDark) Color(0xFF09090B) else Color(0xFF0B0B0D)
    val sheetBg = if (isDark) Color(0xFF141418) else Color.White
    val activePillBg = if (isDark) Color.White else Color(0xFF0B0B0D)
    val activePillFg = if (isDark) Color(0xFF09090B) else Color.White
    val inactivePillBg = if (isDark) Color(0xFF222228) else Color(0xFFF3F4F6)
    val inactivePillFg = if (isDark) Color(0xFFE4E4E7) else Color(0xFF18181B)
    val rowDividerColor = if (isDark) Color(0xFF27272A) else Color(0xFFF1F5F9)

    LaunchedEffect(Unit) {
        delay(550L)
        initialShimmer = false
    }

    if (chatsState == UiState.Loading || initialShimmer) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(headerBg)
                .statusBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.chatsTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                BondChatsShimmerSkeleton(modifier = Modifier.fillMaxSize())
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(headerBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top black header: Search (left) | centered "Home" title | User Avatar (right)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1B1B20))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        .clickable { showInlineSearch = !showInlineSearch }
                        .testTag("home_search_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (showInlineSearch) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Search chats",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Text(
                    text = "Home",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .minimumInteractiveComponentSize()
                        .clickable { onOpenMyQrScreen() }
                        .testTag("open_qr_dialog_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BondAvatar(
                            name = currentUserName.ifBlank { "You" },
                            colorHex = "#3F3F46",
                            size = 38.dp
                        )
                    }
                    if (unreadNotificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                                .border(1.5.dp, headerBg, CircleShape)
                        )
                    }
                }
            }

            // Colorful gradient story rings row on obsidian header
            val storyPalettes = listOf(
                listOf(Color(0xFFEC4899), Color(0xFFA855F7), Color(0xFFEC4899)),
                listOf(Color(0xFFEF4444), Color(0xFFF43F5E), Color(0xFFEF4444)),
                listOf(Color(0xFF3B82F6), Color(0xFF2563EB), Color(0xFF60A5FA)),
                listOf(Color(0xFF10B981), Color(0xFF059669), Color(0xFF34D399)),
                listOf(Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFFF59E0B))
            )
            val nowSec = System.currentTimeMillis() / 1000L
            val activeStories = (statusesState as? UiState.Success)?.data.orEmpty().filter { story ->
                val exp = story.expiresAt?.seconds
                exp == null || exp > nowSec
            }
            val storiesByUser = remember(activeStories) { activeStories.groupBy { it.userId } }
            val myStories = storiesByUser[currentUserId].orEmpty()

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clickable {
                                if (myStories.isNotEmpty() && onOpenUserStatus != null) {
                                    onOpenUserStatus(currentUserId)
                                } else {
                                    onOpenMyStatus()
                                }
                            }
                            .testTag("home_my_status_button")
                    ) {
                        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1C1C22))
                                    .border(
                                        width = if (myStories.isNotEmpty()) 2.dp else 1.dp,
                                        color = if (myStories.isNotEmpty()) EmeraldOnline else Color.White.copy(alpha = 0.28f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add or view my status",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-1).dp, y = (-1).dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (myStories.isNotEmpty()) EmeraldOnline else Color(0xFF27272A))
                                    .border(1.5.dp, headerBg, CircleShape)
                                    .clickable { onOpenMyStatus() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Post new status",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        Text(
                            text = if (myStories.isNotEmpty()) "My status (${myStories.size})" else "My status",
                            color = Color.White.copy(alpha = 0.90f),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
                val otherStoryUsers = storiesByUser.entries
                    .filter { it.key != currentUserId }
                    .map { (uid, list) ->
                        val author = list.firstOrNull()?.authorName?.ifBlank { "Friend" } ?: "Friend"
                        val hasUnviewed = list.any { currentUserId !in it.viewedBy }
                        Triple(uid, author, hasUnviewed)
                    }
                items(otherStoryUsers, key = { "live_story_${it.first}" }) { (uid, author, hasUnviewed) ->
                    val ringColors = if (hasUnviewed) {
                        storyPalettes[kotlin.math.abs(uid.hashCode()) % storyPalettes.size]
                    } else {
                        listOf(Color(0xFF52525B), Color(0xFF71717A))
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BondAnimatedStoryRing(
                            name = author.substringBefore(" "),
                            isLive = false,
                            ringColors = ringColors,
                            sizeDp = 56,
                            onClick = {
                                if (onOpenUserStatus != null) {
                                    onOpenUserStatus(uid)
                                } else {
                                    onStartQuickChatWithSample(uid, author)
                                }
                            }
                        )
                        Text(
                            text = author.substringBefore(" "),
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                val extraProfiles = availableGroupCandidates
                    .filter { p -> p.userId != currentUserId && p.userId !in storiesByUser.keys }
                    .take((6 - otherStoryUsers.size).coerceAtLeast(0))
                items(extraProfiles.withIndex().toList(), key = { "ring_${it.value.userId}" }) { (idx, person) ->
                    val isLiveBadge = person.onlineStatus.equals("Live", ignoreCase = true)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BondAnimatedStoryRing(
                            name = person.displayName.substringBefore(" "),
                            isLive = isLiveBadge,
                            ringColors = storyPalettes[idx % storyPalettes.size],
                            sizeDp = 56,
                            onClick = {
                                if (isLiveBadge) {
                                    onOpenLiveAudioRoom()
                                } else {
                                    onStartQuickChatWithSample(person.userId, person.displayName)
                                }
                            }
                        )
                        Text(
                            text = person.displayName.substringBefore(" "),
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Rounded-top white sheet matching reference screenshot
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(sheetBg)
                    .padding(top = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (isDark) Color(0xFF3F3F46) else Color(0xFFD4D4D8))
                )
                Spacer(Modifier.height(14.dp))

                // 4 primary pill tabs: All | Private | Groups | Requests
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        "ALL" to "All",
                        "PRIVATE" to "Private",
                        "GROUPS" to "Groups",
                        "REQUESTS" to if (pendingRequestCount > 0) "Requests ($pendingRequestCount)" else "Requests"
                    )
                    tabs.forEach { (key, label) ->
                        val isSelected = filterTab == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(40.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) activePillBg else inactivePillBg)
                                .clickable {
                                    if (key == "REQUESTS") {
                                        onOpenFriendRequests()
                                    } else {
                                        filterTab = key
                                    }
                                }
                                .testTag("home_tab_${key.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) activePillFg else inactivePillFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showInlineSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchChatsHint, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        trailingIcon = {
                            TextButton(onClick = onOpenGlobalSearch) {
                                Text("All", fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = if (isDark) Color(0xFF1F1F26) else Color(0xFFF3F4F6),
                            unfocusedContainerColor = if (isDark) Color(0xFF1F1F26) else Color(0xFFF3F4F6),
                            focusedBorderColor = activePillBg,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))

                when (chatsState) {
                    UiState.Loading -> {
                        BondChatsShimmerSkeleton(modifier = Modifier.fillMaxSize())
                    }
                    is UiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(chatsState.message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is UiState.Success -> {
                        val filtered = chatsState.data.filter { room ->
                            val isGroup = room.groupChat || room.memberUids.size > 2
                            val peerUid = room.memberUids.firstOrNull { it != currentUserId } ?: currentUserId
                            if (!isGroup && peerUid in blockedUserIds) return@filter false
                            val title = if (isGroup) {
                                room.groupTitle.ifBlank { "Group (${room.memberUids.size})" }
                            } else {
                                room.participantNames[peerUid] ?: "BondChat Friend"
                            }
                            val matchesQuery = searchQuery.isBlank() ||
                                title.contains(searchQuery, ignoreCase = true) ||
                                room.lastMessage.contains(searchQuery, ignoreCase = true)
                            val isArchived = currentUserId in room.archivedBy
                            val matchesTab = when (filterTab) {
                                "PRIVATE" -> !isGroup && !isArchived
                                "GROUPS" -> isGroup && !isArchived
                                else -> !isArchived
                            }
                            matchesQuery && matchesTab
                        }.sortedByDescending { currentUserId in it.pinnedBy }

                        if (filtered.isEmpty()) {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 110.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Surface(
                                        color = if (isDark) Color(0xFF1C1C22) else Color(0xFFF9FAFB),
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, rowDividerColor, RoundedCornerShape(20.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                "Start a Private Conversation",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = bondTextPrimary()
                                            )
                                            Text(
                                                "Connect via QR Bond ID or tap anyone below to start chatting.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Button(
                                                onClick = { onOpenMyQrScreen() },
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) {
                                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text("Add Friend by QR / Bond ID", fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                                item {
                                    Text(
                                        "Suggested Friends",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                items(SampleSeedData.starterMatchProfiles) { person ->
                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onStartQuickChatWithSample(person.userId, person.displayName) }
                                                .padding(vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            BondAvatar(
                                                name = person.displayName,
                                                colorHex = person.avatarColorHex,
                                                size = 50.dp,
                                                online = person.onlineStatus == "Online",
                                                verified = person.verified
                                            )
                                            Spacer(Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "${person.displayName}, ${person.age}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = bondTextPrimary()
                                                )
                                                Text(
                                                    "${person.city} • ${person.bio}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Surface(
                                                color = activePillBg,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    "Chat",
                                                    color = activePillFg,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                        HorizontalDivider(color = rowDividerColor)
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(top = 4.dp, bottom = 115.dp)
                            ) {
                                items(filtered, key = { it.id }) { room ->
                                    BondStaggeredReveal(index = filtered.indexOf(room).coerceAtLeast(0)) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            ChatRoomRow(
                                                room = room,
                                                currentUserId = currentUserId,
                                                isDark = isDark,
                                                actionsRevealed = revealedRowId == room.id,
                                                onRevealToggle = {
                                                    revealedRowId = if (revealedRowId == room.id) null else room.id
                                                },
                                                onClick = {
                                                    if (revealedRowId == room.id) {
                                                        revealedRowId = null
                                                    } else {
                                                        onOpenChat(room)
                                                    }
                                                },
                                                onTogglePin = {
                                                    revealedRowId = null
                                                    onTogglePin(room)
                                                },
                                                onToggleArchive = {
                                                    revealedRowId = null
                                                    onToggleArchive(room)
                                                },
                                                onToggleLock = {
                                                    revealedRowId = null
                                                    onToggleLock(room)
                                                }
                                            )
                                            HorizontalDivider(
                                                color = rowDividerColor,
                                                thickness = 1.dp,
                                                modifier = Modifier.padding(start = 84.dp, end = 20.dp)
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

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("QR Friend Connect") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BondQrCodeCard(
                        userId = currentUserId,
                        displayName = currentUserName,
                        onCopySuccess = {}
                    )
                    OutlinedTextField(
                        value = friendCodeInput,
                        onValueChange = { friendCodeInput = it },
                        label = { Text("Paste Friend Bond ID or QR Link") },
                        placeholder = { Text("demo_ananya or user UID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (friendCodeInput.isNotBlank()) {
                            onAddFriendByCode(friendCodeInput)
                            friendCodeInput = ""
                            showQrDialog = false
                        }
                    }
                ) { Text("Connect & Chat") }
            },
            dismissButton = {
                TextButton(onClick = { showQrDialog = false }) { Text("Close") }
            }
        )
    }

    if (showNewGroupSheet) {
        ModalBottomSheet(onDismissRequest = { showNewGroupSheet = false }) {
            CreateGroupChatSheetContent(
                candidates = availableGroupCandidates,
                onDismiss = { showNewGroupSheet = false },
                onCreateGroup = { title, members ->
                    showNewGroupSheet = false
                    onCreateGroupChat(title, members)
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRoomRow(
    room: ChatRoom,
    currentUserId: String,
    isDark: Boolean,
    actionsRevealed: Boolean,
    onRevealToggle: () -> Unit,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleLock: () -> Unit
) {
    val isGroup = room.groupChat || room.memberUids.size > 2
    val peerUid = room.memberUids.firstOrNull { it != currentUserId } ?: currentUserId
    val peerName = if (isGroup) {
        room.groupTitle.ifBlank { "Group Chat" }
    } else {
        room.participantNames[peerUid] ?: "BondChat Friend"
    }
    val displayTitle = peerName
    val isLocked = currentUserId in room.lockedBy
    val isPinned = currentUserId in room.pinnedBy
    val isMuted = currentUserId in room.mutedBy
    val hasNewFromPeer = room.lastSenderId.isNotBlank() && room.lastSenderId != currentUserId
    var showMenu by remember { mutableStateOf(false) }

    val timeStr = remember(room.updatedAt) {
        room.updatedAt?.toDate()?.let { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(it) } ?: "Now"
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) Color(0xFF141418) else Color.White)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { onRevealToggle() }
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isGroup) {
                val others = room.memberUids.filter { it != currentUserId }.mapNotNull { room.participantNames[it] }
                Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.align(Alignment.TopEnd)) {
                        BondAvatar(
                            name = others.getOrElse(1) { "G" },
                            colorHex = "#EC4899",
                            size = 32.dp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .border(2.dp, if (isDark) Color(0xFF141418) else Color.White, CircleShape)
                            .clip(CircleShape)
                    ) {
                        BondAvatar(
                            name = others.getOrElse(0) { peerName },
                            colorHex = "#3B82F6",
                            size = 34.dp
                        )
                    }
                }
            } else {
                val palette = listOf("#EC4899", "#3B82F6", "#10B981", "#F59E0B", "#6366F1")
                val hex = palette[kotlin.math.abs(peerName.hashCode()) % palette.size]
                BondAvatar(name = peerName, colorHex = hex, size = 52.dp, online = false)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF0B0B0D),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isPinned) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = if (isDark) Color.White else Color(0xFF0B0B0D),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (isLocked) {
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Default.Lock, contentDescription = "Locked", tint = AmberGold, modifier = Modifier.size(13.dp))
                    }
                    if (isMuted) {
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Default.NotificationsOff, contentDescription = "Muted", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isLocked && room.lastMessageType == "AUDIO") {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                    } else if (!isLocked && room.lastMessageType == "IMAGE") {
                        Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = if (isLocked) "Locked conversation" else room.lastMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDark) Color(0xFFA1A1AA) else Color(0xFF6B7280),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            if (actionsRevealed) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onTogglePin)
                            .testTag("chat_row_quick_pin"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0B0B0D)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.Notifications else Icons.Default.NotificationsOff,
                                contentDescription = "Pin or mute chat",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleArchive)
                            .testTag("chat_row_quick_archive"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Archive chat",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) Color(0xFF71717A) else Color(0xFF9CA3AF)
                    )
                    if (hasNewFromPeer) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "1",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (room.disappearingSeconds > 0) {
                        Icon(Icons.Default.Timer, contentDescription = "Disappearing", tint = EmeraldOnline, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }

        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
                text = { Text(if (isPinned) "Unpin Chat" else "Pin Chat") },
                onClick = { showMenu = false; onTogglePin() }
            )
            DropdownMenuItem(
                text = { Text(if (isLocked) "Unlock Chat" else "Lock Chat with PIN") },
                onClick = { showMenu = false; onToggleLock() }
            )
            DropdownMenuItem(
                text = { Text("Archive / Unarchive") },
                onClick = { showMenu = false; onToggleArchive() }
            )
        }
    }
}

internal const val MESSAGE_EDIT_WINDOW_MS: Long = 15L * 60L * 1000L

internal fun isMessageEditable(
    msg: ChatMessage,
    currentUserId: String,
    nowMs: Long = System.currentTimeMillis()
): Boolean {
    if (msg.senderId != currentUserId || msg.deletedForEveryone || msg.mediaType != "TEXT") return false
    val createdMs = msg.createdAt?.toDate()?.time ?: return true
    return (nowMs - createdMs) in 0L..MESSAGE_EDIT_WINDOW_MS
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun ChatDetailScreen(
    strings: BondStrings,
    chat: ChatRoom,
    currentUserId: String,
    messagesState: UiState<List<ChatMessage>>,
    wallpaperName: String,
    savedPin: String,
    initialShowSearch: Boolean = false,
    onBack: () -> Unit,
    onSendMessage: (String, String, String?, String?, Int, ChatMessage?) -> Unit,
    onReactMessage: (String, String) -> Unit,
    onToggleStar: (ChatMessage) -> Unit,
    onDeleteForMe: (ChatMessage) -> Unit,
    onDeleteForEveryone: (String) -> Unit,
    onTogglePin: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleMute: () -> Unit,
    onSetDisappearing: (Int) -> Unit,
    onBlockPeer: (String) -> Unit,
    onReportPeer: (String, String) -> Unit,
    onMarkMessagesRead: (List<ChatMessage>) -> Unit = {},
    onStartAudioCall: (String, String) -> Unit,
    onStartGroupAudioCall: (String) -> Unit = {},
    onOpenConcierge: () -> Unit,
    onOpenChatInfo: () -> Unit = {},
    onClearChat: () -> Unit = {},
    onOpenLiveLocation: () -> Unit = {},
    onOpenReportAccount: ((String, String) -> Unit)? = null,
    onEditMessage: (String, String) -> Unit = { _, _ -> }
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mediaManager = remember { ChatMediaManager(scope) }
    val playbackState by mediaManager.playbackState.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { mediaManager.releaseAll() }
    }

    val isGroup = chat.groupChat || chat.memberUids.size > 2
    val peerUid = chat.memberUids.firstOrNull { it != currentUserId } ?: currentUserId
    val peerName = if (isGroup) {
        "${chat.groupTitle.ifBlank { "Group" }} (${chat.memberUids.size})"
    } else {
        chat.participantNames[peerUid] ?: "BondChat Friend"
    }
    val groupSubtitle = remember(chat.memberUids, chat.participantNames, chat.disappearingSeconds) {
        val names = chat.memberUids.filter { it != currentUserId }.mapNotNull { chat.participantNames[it]?.substringBefore(" ") }
        val preview = names.take(2).joinToString(", ")
        val more = (chat.memberUids.size - 2).coerceAtLeast(1)
        if (chat.disappearingSeconds > 0) "$preview + $more online • Auto-clear" else "$preview + $more online"
    }
    val isChatLocked = currentUserId in chat.lockedBy && savedPin.isNotBlank()
    var unlockedLocally by remember(chat.id) { mutableStateOf(!isChatLocked) }
    var pinAttempt by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    var inputText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var editingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var selectedMsgForMenu by remember { mutableStateOf<ChatMessage?>(null) }
    var showTopMenu by remember { mutableStateOf(false) }
    var showSearchBar by remember(chat.id, initialShowSearch) { mutableStateOf(initialShowSearch) }
    var msgSearch by remember { mutableStateOf("") }
    var showGallerySheet by remember { mutableStateOf(false) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("Harassment or spam") }

    // Media upload & voice note recording states
    var isUploadingMedia by remember { mutableStateOf(false) }
    var uploadLabel by remember { mutableStateOf("Uploading media...") }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var mediaErrorMsg by remember { mutableStateOf<String?>(null) }

    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    val waveAmplitudes = remember { mutableStateListOf<Float>() }
    var previewMediaMsg by remember { mutableStateOf<ChatMessage?>(null) }
    var showCreatePollDialog by remember { mutableStateOf(false) }
    val pollVotes = remember { androidx.compose.runtime.mutableStateMapOf<String, Int>() }

    // Modular sendMessage()
    fun sendMessage(
        text: String,
        mediaType: String = "TEXT",
        mediaLabel: String? = null,
        mediaUrl: String? = null,
        mediaDurationMs: Int = 0
    ) {
        onSendMessage(text, mediaType, mediaLabel, mediaUrl, mediaDurationMs, replyTarget)
        replyTarget = null
    }

    // Modular uploadFile()
    fun uploadFile(
        uri: Uri,
        mediaType: String,
        durationHintMs: Int = 0,
        mimeTypeOverride: String? = null,
        extOverride: String? = null
    ) {
        scope.launch {
            isUploadingMedia = true
            uploadProgress = 0.1f
            uploadLabel = when (mediaType) {
                "IMAGE" -> "Uploading photo..."
                "VIDEO" -> "Uploading video..."
                "AUDIO" -> "Sending voice note..."
                else -> "Uploading file..."
            }
            val result = mediaManager.uploadFile(
                context = context,
                sourceUri = uri,
                mediaType = mediaType,
                chatId = chat.id,
                memberUids = chat.memberUids,
                durationHintMs = durationHintMs,
                mimeTypeOverride = mimeTypeOverride,
                extOverride = extOverride,
                onProgress = { uploadProgress = it }
            )
            isUploadingMedia = false
            result.onSuccess { uploaded ->
                val caption = when (mediaType) {
                    "IMAGE" -> "Photo 📸"
                    "VIDEO" -> "Video (${formatDurationMmSs(uploaded.durationMs)}) 🎬"
                    "AUDIO" -> "Voice note (${formatDurationMmSs(uploaded.durationMs)}) 🎙️"
                    else -> uploaded.mediaLabel
                }
                sendMessage(
                    text = caption,
                    mediaType = mediaType,
                    mediaLabel = uploaded.mediaLabel,
                    mediaUrl = uploaded.mediaUrl,
                    mediaDurationMs = uploaded.durationMs
                )
            }.onFailure { err ->
                mediaErrorMsg = err.localizedMessage ?: "Upload failed"
            }
        }
    }

    // Modular startRecording()
    fun startRecordingInternal() {
        mediaErrorMsg = null
        waveAmplitudes.clear()
        recordingSeconds = 0
        val started = mediaManager.startRecording(context) { err ->
            mediaErrorMsg = err
        }
        if (started) {
            isRecording = true
        }
    }

    // Modular stopRecording()
    fun stopRecording(sendImmediately: Boolean) {
        isRecording = false
        if (!sendImmediately) {
            mediaManager.cancelRecording()
            return
        }
        var stopErr: String? = null
        val recorded = mediaManager.stopRecording { err -> stopErr = err }
        if (recorded != null) {
            uploadFile(
                uri = recorded.uri,
                mediaType = "AUDIO",
                durationHintMs = recorded.durationMs,
                mimeTypeOverride = recorded.mimeType,
                extOverride = recorded.extension
            )
        } else {
            mediaErrorMsg = stopErr ?: "Recording was too short. Please try again."
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            var tickMs = 0
            while (isRecording) {
                val amp = mediaManager.readAmplitudeNormalized()
                waveAmplitudes.add(amp)
                if (waveAmplitudes.size > 24) {
                    waveAmplitudes.removeAt(0)
                }
                delay(100L)
                tickMs += 100
                recordingSeconds = tickMs / 1000
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecordingInternal()
        } else {
            mediaErrorMsg = "Microphone permission is needed to record voice notes."
        }
    }

    val callMicPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (isGroup) {
                onStartGroupAudioCall(chat.groupTitle.ifBlank { peerName })
            } else {
                onStartAudioCall(peerUid, peerName)
            }
        } else {
            mediaErrorMsg = "Microphone permission is needed to start a voice call."
        }
    }

    fun startRecording() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startRecordingInternal()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uploadFile(uri, "IMAGE")
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uploadFile(uri, "VIDEO")
        }
    }

    val wallpaperOverlay = when (wallpaperName) {
        "Cosmic Purple" -> Brush.verticalGradient(listOf(Color(0xFF28104E), Color(0xFF130829), Color(0xFF0A0514)))
        "Aurora Violet" -> Brush.verticalGradient(listOf(Color(0xFF210E44), Color(0xFF0E061B)))
        "Neon Waves" -> Brush.verticalGradient(listOf(Color(0xFF2D1257), Color(0xFF150A2B)))
        "Midnight" -> Brush.verticalGradient(listOf(Color(0xFF0D1426), Color(0xFF060912)))
        "Grid" -> Brush.verticalGradient(listOf(Color(0xFF1A102E), Color(0xFF0D0817)))
        "Bokeh" -> Brush.verticalGradient(listOf(Color(0xFF24133F), Color(0xFF120822)))
        "Obsidian" -> Brush.verticalGradient(listOf(Color(0xFF0A0A0F), Color(0xFF050508)))
        "Rose Dusk" -> Brush.verticalGradient(listOf(Color(0xFF2D0D26), Color(0xFF100617)))
        "Emerald Mist" -> Brush.verticalGradient(listOf(Color(0xFF0B2321), Color(0xFF080F17)))
        else -> null
    }

    if (!unlockedLocally) {
        var showForgotHint by remember { mutableStateOf(false) }
        BondAmbientBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar: < Chats | BondChat | Cancel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                        Text("Chats")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BondChatLogoMark(size = 22.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("BondChat", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = onBack) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Shield Lock Hero + PIN Dots
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .shadow(18.dp, RoundedCornerShape(26.dp), ambientColor = VioletVibrant)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Brush.verticalGradient(listOf(VioletPrimary.copy(alpha = 0.35f), Color.White.copy(alpha = 0.06f))))
                            .border(1.dp, GlassBorderDark, RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White.copy(alpha = 0.25f), modifier = Modifier.size(62.dp))
                        Icon(Icons.Default.Lock, contentDescription = "Locked Private Chat", tint = bondAccentText(), modifier = Modifier.size(34.dp))
                    }

                    Text(
                        text = "Locked Private Chat",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Enter 4-digit PIN to unlock $peerName's chat",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        repeat(4) { idx ->
                            val filled = idx < pinAttempt.length
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .then(
                                        if (filled) Modifier.shadow(10.dp, CircleShape, ambientColor = VioletVibrant)
                                        else Modifier
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            pinError -> CoralDanger
                                            filled -> VioletVibrant
                                            else -> Color.White.copy(alpha = 0.1f)
                                        }
                                    )
                                    .border(1.dp, if (filled) Color.White.copy(alpha = 0.6f) else GlassBorderDark, CircleShape)
                            )
                        }
                    }

                    if (pinError) {
                        Text("Incorrect PIN — try again", color = CoralDanger, style = MaterialTheme.typography.labelMedium)
                    }
                    if (showForgotHint) {
                        Text(
                            "Reset or clear your Chat Lock PIN under Profile → Settings → Chat Lock & PIN.",
                            style = MaterialTheme.typography.labelSmall,
                            color = bondAccentText(),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // 4-Row Circular Frosted Numeric Keypad matching screenshot 6
                val rows = listOf(
                    listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                    listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                    listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ")
                )

                fun appendDigit(d: String) {
                    if (pinAttempt.length < 4) {
                        pinError = false
                        val next = pinAttempt + d
                        pinAttempt = next
                        if (next.length == 4) {
                            if (next == savedPin) {
                                unlockedLocally = true
                            } else {
                                pinError = true
                                pinAttempt = ""
                            }
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            row.forEach { (digit, sub) ->
                                PinPadKey(
                                    digit = digit,
                                    letters = sub,
                                    onClick = { appendDigit(digit) }
                                )
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .clickable { showForgotHint = !showForgotHint },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = "PIN Hint", tint = bondAccentText(), modifier = Modifier.size(30.dp))
                        }
                        PinPadKey(digit = "0", letters = "", onClick = { appendDigit("0") })
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .clickable {
                                    pinError = false
                                    if (pinAttempt.isNotEmpty()) pinAttempt = pinAttempt.dropLast(1)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", tint = bondTextPrimary(), modifier = Modifier.size(24.dp))
                        }
                    }
                }

                // Footer: Forgot Chat PIN? + Disappearing pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = { showForgotHint = !showForgotHint }) {
                        Text("Forgot Chat PIN?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (chat.disappearingSeconds > 0) {
                        Surface(
                            color = bondSoftSurface(),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Disappearing Messages: 24h", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
        return
    }

    BondAmbientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (wallpaperOverlay != null) Modifier.background(wallpaperOverlay) else Modifier)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Floating Glass Top Bar + Lock Shield Card matching screenshot 5
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BondGlassCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onOpenChatInfo)
                                        .padding(vertical = 2.dp, horizontal = 4.dp)
                                        .testTag("chat_header_info_trigger"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isGroup) {
                                        val others = chat.memberUids.filter { it != currentUserId }.mapNotNull { chat.participantNames[it] }
                                        Box(modifier = Modifier.size(42.dp)) {
                                            Box(modifier = Modifier.align(Alignment.TopStart)) {
                                                BondAvatar(name = others.getOrElse(0) { peerName }, colorHex = "#7C3AED", size = 30.dp)
                                            }
                                            Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                                                BondAvatar(name = others.getOrElse(1) { "G" }, colorHex = "#EC4899", size = 28.dp, online = true)
                                            }
                                        }
                                    } else {
                                        BondAvatar(name = peerName, size = 42.dp, online = true)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(peerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = if (isGroup) groupSubtitle else if (chat.disappearingSeconds > 0) "Online • 24h auto-clear" else "Online",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isGroup) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldOnline,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                if (isGroup) {
                                                    onStartGroupAudioCall(chat.groupTitle.ifBlank { peerName })
                                                } else {
                                                    onStartAudioCall(peerUid, peerName)
                                                }
                                            } else {
                                                callMicPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                        .testTag("chat_audio_call_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(VioletPrimary.copy(alpha = 0.25f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = "Audio Call", tint = bondAccentText(), modifier = Modifier.size(19.dp))
                                    }
                                }
                                Box {
                                    IconButton(onClick = { showTopMenu = true }) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "Chat Options")
                                    }
                                    DropdownMenu(expanded = showTopMenu, onDismissRequest = { showTopMenu = false }) {
                                        DropdownMenuItem(text = { Text(if (isGroup) "Group Info" else "Chat Info") }, onClick = { showTopMenu = false; onOpenChatInfo() })
                                        DropdownMenuItem(text = { Text("Search Messages") }, onClick = { showTopMenu = false; showSearchBar = !showSearchBar })
                                        DropdownMenuItem(text = { Text("Media Gallery") }, onClick = { showTopMenu = false; showGallerySheet = true })
                                        DropdownMenuItem(text = { Text("Share Live Location") }, onClick = { showTopMenu = false; onOpenLiveLocation() })
                                        DropdownMenuItem(text = { Text("Plan Date Spots (Maps)") }, onClick = { showTopMenu = false; onOpenConcierge() })
                                        DropdownMenuItem(text = { Text("Pin / Unpin Chat") }, onClick = { showTopMenu = false; onTogglePin() })
                                        DropdownMenuItem(text = { Text("Mute Notifications") }, onClick = { showTopMenu = false; onToggleMute() })
                                        DropdownMenuItem(
                                            text = { Text(if (chat.disappearingSeconds == 0) "Disappearing: 24h" else "Disappearing: Off") },
                                            onClick = {
                                                showTopMenu = false
                                                onSetDisappearing(if (chat.disappearingSeconds == 0) 86400 else 0)
                                            }
                                        )
                                        DropdownMenuItem(text = { Text("Clear Chat") }, onClick = { showTopMenu = false; onClearChat() })
                                        if (!isGroup) {
                                            DropdownMenuItem(text = { Text("Block / Unblock User") }, onClick = { showTopMenu = false; onBlockPeer(peerUid) })
                                            DropdownMenuItem(
                                                text = { Text("Report User") },
                                                onClick = {
                                                    showTopMenu = false
                                                    if (onOpenReportAccount != null) {
                                                        onOpenReportAccount(peerUid, peerName)
                                                    } else {
                                                        showReportDialog = true
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            AnimatedVisibility(visible = showSearchBar) {
                                OutlinedTextField(
                                    value = msgSearch,
                                    onValueChange = { msgSearch = it },
                                    placeholder = { Text("Search messages...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Glowing Lock-Shield Quick Card matching top-right of screenshot 5
                    BondGlassCard(
                        cornerRadius = 22.dp,
                        glowAlpha = 0.45f,
                        onClick = onToggleLock,
                        modifier = Modifier.size(58.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Toggle Chat Lock",
                                tint = if (currentUserId in chat.lockedBy) AmberGold else VioletVibrant,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // Messages Area
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (messagesState) {
                        UiState.Loading -> BondMessageBubbleShimmerSkeleton(modifier = Modifier.align(Alignment.TopCenter))
                        is UiState.Error -> Text(messagesState.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
                        is UiState.Success -> {
                            val visibleMsgs = messagesState.data.filter { msg ->
                                currentUserId !in msg.deletedFor &&
                                    (msgSearch.isBlank() || msg.text.contains(msgSearch, ignoreCase = true))
                            }
                            LaunchedEffect(messagesState.data, unlockedLocally) {
                                if (unlockedLocally) {
                                    onMarkMessagesRead(messagesState.data)
                                }
                            }
                            if (visibleMsgs.isEmpty()) {
                                BondGlassCard(
                                    cornerRadius = 20.dp,
                                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                                ) {
                                    Text(
                                        text = "🔒 Messages are private to you & $peerName.\nSay hello or share a voice note!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    item {
                                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Surface(
                                                color = bondSoftSurface(),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = "TODAY",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }

                                    items(visibleMsgs, key = { it.id }) { msg ->
                                        val isMine = msg.senderId == currentUserId
                                        val isStarred = currentUserId in msg.starredBy
                                        val msgTime = msg.createdAt?.toDate()?.let {
                                            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(it)
                                        } ?: "Sending"

                                        val msgSenderName = msg.senderName.ifBlank { chat.participantNames[msg.senderId] ?: "Member" }
                                        val senderColors = listOf(Color(0xFFC084FC), Color(0xFFF472B6), Color(0xFF38BDF8), Color(0xFF34D399), AmberGold)
                                        val senderColor = senderColors[kotlin.math.abs(msgSenderName.hashCode()) % senderColors.size]

                                        val isEditable = isMessageEditable(msg, currentUserId)

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            if (isGroup && !isMine) {
                                                BondAvatar(
                                                    name = msgSenderName,
                                                    colorHex = "#7C3AED",
                                                    size = 30.dp
                                                )
                                                Spacer(Modifier.width(8.dp))
                                            }
                                            if (isMine && isEditable) {
                                                IconButton(
                                                    onClick = {
                                                        replyTarget = null
                                                        editingMessage = msg
                                                        inputText = msg.text
                                                    },
                                                    modifier = Modifier.testTag("edit_message_button_${msg.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = "Edit message",
                                                        tint = bondTextSecondary().copy(alpha = 0.72f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            val bubbleShape = RoundedCornerShape(
                                                topStart = 20.dp,
                                                topEnd = 20.dp,
                                                bottomStart = if (isMine) 20.dp else 6.dp,
                                                bottomEnd = if (isMine) 6.dp else 20.dp
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .widthIn(max = 270.dp)
                                                    .then(
                                                        if (isMine) {
                                                            Modifier
                                                                .shadow(10.dp, bubbleShape, ambientColor = VioletVibrant.copy(alpha = 0.45f))
                                                                .clip(bubbleShape)
                                                                .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                                        } else {
                                                            Modifier
                                                                .clip(bubbleShape)
                                                                .background(bondSoftSurface(0.08f, 0.96f))
                                                                .border(1.dp, bondBorderColor(), bubbleShape)
                                                        }
                                                    )
                                                    .combinedClickable(
                                                        onClick = { selectedMsgForMenu = msg },
                                                        onLongClick = { selectedMsgForMenu = msg }
                                                    )
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                                    if (isGroup && !isMine) {
                                                        Text(
                                                            text = msgSenderName,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = senderColor,
                                                            modifier = Modifier.padding(bottom = 3.dp)
                                                        )
                                                    }
                                                    if (msg.replyToText.isNotBlank()) {
                                                        Surface(
                                                            color = if (isMine) Color.Black.copy(alpha = 0.24f) else bondSoftSurface(0.14f, 0.90f),
                                                            shape = RoundedCornerShape(10.dp),
                                                            modifier = Modifier.padding(bottom = 6.dp)
                                                        ) {
                                                            Text(
                                                                text = "↩ ${msg.replyToText}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = if (isMine) Color.White.copy(alpha = 0.92f) else bondTextPrimary(),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.padding(6.dp)
                                                            )
                                                        }
                                                    }

                                                    when {
                                                        msg.mediaType == "AUDIO" -> {
                                                            val isThisPlaying = playbackState.activeMessageId == msg.id && playbackState.isPlaying
                                                            val isThisActive = playbackState.activeMessageId == msg.id
                                                            val totalMs = if (isThisActive && playbackState.durationMs > 0) {
                                                                playbackState.durationMs
                                                            } else if (msg.mediaDurationMs > 0) {
                                                                msg.mediaDurationMs
                                                            } else 18_000
                                                            val progress = if (isThisActive) playbackState.progress else 0f
                                                            val waveHeights = listOf(10, 18, 26, 16, 24, 28, 14, 20, 16, 22, 12, 16, 24, 14)

                                                            val audioFg = if (isMine) Color.White else bondTextPrimary()
                                                            val audioFgMuted = if (isMine) Color.White.copy(alpha = 0.4f) else VioletPrimary.copy(alpha = 0.30f)
                                                            val audioBtnBg = if (isMine) Color.White.copy(alpha = 0.18f) else VioletPrimary.copy(alpha = 0.14f)
                                                            val audioAccent = if (isMine) Color.White else VioletPrimary

                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                                modifier = Modifier.padding(vertical = 2.dp)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(48.dp)
                                                                        .clip(CircleShape)
                                                                        .background(audioBtnBg)
                                                                        .clickable {
                                                                            mediaManager.toggleVoiceNotePlayback(
                                                                                context = context,
                                                                                messageId = msg.id,
                                                                                mediaUrl = msg.mediaUrl,
                                                                                durationHintMs = totalMs,
                                                                                onError = { err -> mediaErrorMsg = err }
                                                                            )
                                                                        },
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    if (isThisActive && playbackState.isPreparing) {
                                                                        CircularProgressIndicator(
                                                                            color = audioAccent,
                                                                            strokeWidth = 2.dp,
                                                                            modifier = Modifier.size(20.dp)
                                                                        )
                                                                    } else {
                                                                        Icon(
                                                                            imageVector = if (isThisPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                                            contentDescription = if (isThisPlaying) "Pause voice note" else "Play voice note",
                                                                            tint = audioFg,
                                                                            modifier = Modifier.size(22.dp)
                                                                        )
                                                                    }
                                                                }
                                                                Column(modifier = Modifier.weight(1f)) {
                                                                    Row(
                                                                        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                        modifier = Modifier.height(28.dp)
                                                                    ) {
                                                                        waveHeights.forEachIndexed { idx, h ->
                                                                            val filled = (idx.toFloat() / waveHeights.size) <= progress
                                                                            Box(
                                                                                Modifier
                                                                                    .width(3.dp)
                                                                                    .height(h.dp)
                                                                                    .clip(CircleShape)
                                                                                    .background(
                                                                                        if (filled) audioAccent else audioFgMuted
                                                                                    )
                                                                            )
                                                                        }
                                                                    }
                                                                    if (isThisActive) {
                                                                        Slider(
                                                                            value = progress,
                                                                            onValueChange = { mediaManager.seekPlayback(it) },
                                                                            colors = SliderDefaults.colors(
                                                                                thumbColor = audioAccent,
                                                                                activeTrackColor = audioAccent,
                                                                                inactiveTrackColor = audioFgMuted
                                                                            ),
                                                                            modifier = Modifier.height(18.dp)
                                                                        )
                                                                    }
                                                                }
                                                                Text(
                                                                    text = if (isThisActive) {
                                                                        formatDurationMmSs(playbackState.positionMs)
                                                                    } else {
                                                                        formatDurationMmSs(totalMs)
                                                                    },
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = audioFg
                                                                )
                                                            }
                                                        }

                                                        msg.mediaType == "IMAGE" -> {
                                                            val imageSource = msg.mediaUrl.ifBlank { msg.mediaLabel }
                                                            if (imageSource.isNotBlank()) {
                                                                BondMediaImage(
                                                                    mediaUrl = imageSource,
                                                                    contentDescription = "Shared photo",
                                                                    contentScale = ContentScale.Crop,
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .height(180.dp)
                                                                        .clip(RoundedCornerShape(14.dp))
                                                                        .clickable { previewMediaMsg = msg }
                                                                )
                                                                Spacer(Modifier.height(6.dp))
                                                            }
                                                            Text(
                                                                text = msg.text,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }

                                                        msg.mediaType == "VIDEO" -> {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(150.dp)
                                                                    .clip(RoundedCornerShape(14.dp))
                                                                    .background(
                                                                        Brush.linearGradient(
                                                                            listOf(Color(0xFF1F113B), Color(0xFF3E196B))
                                                                        )
                                                                    )
                                                                    .clickable { previewMediaMsg = msg },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(52.dp)
                                                                        .clip(CircleShape)
                                                                        .background(Color.Black.copy(alpha = 0.55f)),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Icon(
                                                                        Icons.Default.PlayArrow,
                                                                        contentDescription = "Play video",
                                                                        tint = Color.White,
                                                                        modifier = Modifier.size(30.dp)
                                                                    )
                                                                }
                                                                Surface(
                                                                    color = Color.Black.copy(alpha = 0.55f),
                                                                    shape = RoundedCornerShape(50),
                                                                    modifier = Modifier
                                                                        .align(Alignment.BottomStart)
                                                                        .padding(8.dp)
                                                                ) {
                                                                    Row(
                                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                                        verticalAlignment = Alignment.CenterVertically
                                                                    ) {
                                                                        Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                                        Spacer(Modifier.width(4.dp))
                                                                        Text(
                                                                            text = if (msg.mediaDurationMs > 0) formatDurationMmSs(msg.mediaDurationMs) else "Video",
                                                                            color = Color.White,
                                                                            style = MaterialTheme.typography.labelSmall
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                            Spacer(Modifier.height(6.dp))
                                                            Text(
                                                                text = msg.text,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }

                                                        msg.mediaType == "LOCATION" -> {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                                modifier = Modifier.padding(bottom = 4.dp)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(34.dp)
                                                                        .clip(CircleShape)
                                                                        .background(if (isMine) Color.White.copy(alpha = 0.16f) else VioletPrimary.copy(alpha = 0.10f)),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Icon(Icons.Default.LocationOn, contentDescription = "Shared location", tint = Color(0xFF0EA5E9), modifier = Modifier.size(18.dp))
                                                                }
                                                                Text(
                                                                    text = msg.mediaLabel.ifBlank { "Live Location Pin" },
                                                                    style = MaterialTheme.typography.labelLarge,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (isMine) Color.White else bondTextPrimary()
                                                                )
                                                            }
                                                            Text(
                                                                text = msg.text,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }

                                                        msg.mediaType == "POLL" -> {
                                                            val pollData = parsePollMessage(
                                                                text = msg.text,
                                                                mediaLabel = msg.mediaLabel,
                                                                fallbackCreator = msgSenderName
                                                            )
                                                            ChatPollCard(
                                                                pollId = msg.id,
                                                                poll = pollData,
                                                                currentUserVoteIndex = pollVotes[msg.id],
                                                                onVote = { idx -> pollVotes[msg.id] = idx }
                                                            )
                                                        }

                                                        else -> {
                                                            if (msg.mediaType != "TEXT") {
                                                                Text(
                                                                    text = "[${msg.mediaType}]",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = if (isMine) Color.White.copy(alpha = 0.8f) else RoseAccent
                                                                )
                                                            }
                                                            Text(
                                                                text = msg.text,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                    }

                                                    Spacer(Modifier.height(4.dp))
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.End
                                                    ) {
                                                        if (isStarred) {
                                                            Icon(Icons.Default.Star, contentDescription = "Starred", tint = AmberGold, modifier = Modifier.size(12.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                        }
                                                        if (msg.reactionEmoji.isNotBlank()) {
                                                            Text(msg.reactionEmoji, style = MaterialTheme.typography.labelMedium)
                                                            Spacer(Modifier.width(6.dp))
                                                        }
                                                        Text(
                                                            text = if (msg.edited && !msg.deletedForEveryone) "$msgTime • Edited" else msgTime,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isMine) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        if (isMine) {
                                                            Spacer(Modifier.width(4.dp))
                                                            val isReadByPeer = msg.readBy.any { it != currentUserId } || msg.readBy.size >= 2
                                                            Icon(
                                                                Icons.Default.DoneAll,
                                                                contentDescription = if (isReadByPeer) "Read" else "Delivered",
                                                                tint = if (isReadByPeer) Color(0xFF67E8F9) else Color.White.copy(alpha = 0.55f),
                                                                modifier = Modifier.size(14.dp)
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
                }

                // Upload / Error Banner
                AnimatedVisibility(visible = isUploadingMedia || mediaErrorMsg != null) {
                    BondGlassCard(
                        cornerRadius = 16.dp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (isUploadingMedia) {
                                Text(uploadLabel, style = MaterialTheme.typography.labelMedium, color = bondAccentText())
                                LinearProgressIndicator(
                                    progress = { uploadProgress },
                                    color = bondAccentText(),
                                    trackColor = bondSoftSurface(0.12f, 0.35f),
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                                )
                            } else if (mediaErrorMsg != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(mediaErrorMsg!!, style = MaterialTheme.typography.labelSmall, color = CoralDanger, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { mediaErrorMsg = null }) {
                                        Icon(Icons.Default.Close, contentDescription = "Dismiss media error", tint = CoralDanger)
                                    }
                                }
                            }
                        }
                    }
                }

                // Editing Banner
                AnimatedVisibility(visible = editingMessage != null) {
                    BondGlassCard(
                        cornerRadius = 16.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .testTag("editing_message_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Editing message",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = bondAccentText()
                                )
                                Text(
                                    text = editingMessage?.text.orEmpty(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = bondTextSecondary()
                                )
                            }
                            IconButton(
                                onClick = {
                                    editingMessage = null
                                    inputText = ""
                                },
                                modifier = Modifier.testTag("cancel_edit_message_button")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel editing", tint = bondTextPrimary())
                            }
                        }
                    }
                }

                // Reply Banner
                AnimatedVisibility(visible = replyTarget != null && editingMessage == null) {
                    BondGlassCard(
                        cornerRadius = 16.dp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, tint = bondAccentText())
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = replyTarget?.text.orEmpty(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = bondTextPrimary(),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { replyTarget = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel reply", tint = bondTextPrimary())
                            }
                        }
                    }
                }

                // Floating Frosted Bottom Composer Bar (switches cleanly to WhatsApp Voice Recording Bar)
                BondGlassCard(
                    cornerRadius = 28.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (isRecording) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(CoralDanger.copy(alpha = 0.16f))
                                    .clickable { stopRecording(sendImmediately = false) }
                                    .testTag("cancel_voice_recording_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Cancel recording", tint = CoralDanger)
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(CoralDanger)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "%d:%02d".format(recordingSeconds / 60, recordingSeconds % 60),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = bondTextPrimary()
                            )
                            Spacer(Modifier.width(10.dp))
                            Row(
                                modifier = Modifier.weight(1f).height(28.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val bars = if (waveAmplitudes.isEmpty()) listOf(0.25f, 0.5f, 0.35f, 0.7f, 0.4f) else waveAmplitudes.takeLast(18)
                                bars.forEach { level ->
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height((6 + level * 20).dp)
                                            .clip(CircleShape)
                                            .background(Brush.verticalGradient(listOf(RoseAccent, VioletVibrant)))
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .shadow(10.dp, CircleShape, ambientColor = EmeraldOnline)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                                    .clickable { stopRecording(sendImmediately = true) }
                                    .testTag("stop_send_voice_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = "Stop and send voice note", tint = Color.White)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showAttachSheet = true }, modifier = Modifier.testTag("chat_attach_button")) {
                                Icon(Icons.Default.AttachFile, contentDescription = "Attach media", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                placeholder = { Text("Message...") },
                                shape = RoundedCornerShape(22.dp),
                                maxLines = 4,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = bondSoftSurface(0.05f, 0.65f),
                                    unfocusedContainerColor = bondSoftSurface(0.04f, 0.50f),
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = {
                                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        }) {
                                            Icon(Icons.Default.Image, contentDescription = "Pick photo", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("chat_message_input")
                            )
                            Spacer(Modifier.width(8.dp))
                            if (inputText.isNotBlank()) {
                                val activeEdit = editingMessage
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .shadow(10.dp, CircleShape, ambientColor = VioletVibrant, spotColor = VioletPrimary)
                                        .clip(CircleShape)
                                        .background(if (activeEdit != null) EmeraldOnline else VioletPrimary)
                                        .clickable {
                                            val trimmed = inputText.trim()
                                            if (activeEdit != null) {
                                                if (trimmed.isNotEmpty()) {
                                                    onEditMessage(activeEdit.id, trimmed)
                                                }
                                                editingMessage = null
                                            } else {
                                                sendMessage(trimmed, "TEXT")
                                            }
                                            inputText = ""
                                        }
                                        .testTag(if (activeEdit != null) "chat_save_edit_button" else "chat_send_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (activeEdit != null) Icons.Default.Check else Icons.AutoMirrored.Filled.Send,
                                        contentDescription = if (activeEdit != null) "Save edited message" else "Send message",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .shadow(10.dp, CircleShape, ambientColor = VioletVibrant, spotColor = VioletPrimary)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onTap = { startRecording() },
                                                onLongPress = { startRecording() }
                                            )
                                        }
                                        .testTag("chat_mic_record_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Mic, contentDescription = "Record voice note", tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Message Actions Sheet
    selectedMsgForMenu?.let { msg ->
        ModalBottomSheet(onDismissRequest = { selectedMsgForMenu = null }) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("React to message", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    listOf("❤️", "😂", "🔥", "👍", "✨").forEach { emoji ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp).clickable {
                                onReactMessage(msg.id, emoji)
                                selectedMsgForMenu = null
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
                if (isMessageEditable(msg, currentUserId)) {
                    Button(
                        onClick = {
                            replyTarget = null
                            editingMessage = msg
                            inputText = msg.text
                            selectedMsgForMenu = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("sheet_edit_message_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Message")
                    }
                }
                Button(
                    onClick = { replyTarget = msg; selectedMsgForMenu = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Reply")
                }
                Button(
                    onClick = { onToggleStar(msg); selectedMsgForMenu = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Star, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Star / Unstar")
                }
                Button(
                    onClick = { onDeleteForMe(msg); selectedMsgForMenu = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete for Me")
                }
                if (msg.senderId == currentUserId && !msg.deletedForEveryone) {
                    TextButton(
                        onClick = { onDeleteForEveryone(msg.id); selectedMsgForMenu = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete for Everyone", color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Attachments Sheet
    if (showAttachSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachSheet = false }) {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AttachOption(Icons.Default.Image, "Photo", VioletPrimary) {
                    showAttachSheet = false
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                AttachOption(Icons.Default.Videocam, "Video Clip", RoseAccent) {
                    showAttachSheet = false
                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                }
                AttachOption(Icons.Default.GraphicEq, "Voice Note", EmeraldOnline) {
                    showAttachSheet = false
                    startRecording()
                }
                AttachOption(Icons.Default.AttachFile, "Document", AmberGold) {
                    showAttachSheet = false
                    sendMessage("Shared meetup_itinerary.pdf 📄", "DOCUMENT", "meetup_itinerary.pdf")
                }
                AttachOption(Icons.Default.LocationOn, "Live Location", Color(0xFF06B6D4)) {
                    showAttachSheet = false
                    onOpenLiveLocation()
                }
                AttachOption(Icons.Default.GraphicEq, "Poll", VioletVibrant) {
                    showAttachSheet = false
                    showCreatePollDialog = true
                }
            }
        }
    }

    if (showCreatePollDialog) {
        CreatePollDialog(
            onDismiss = { showCreatePollDialog = false },
            onCreatePoll = { question, options ->
                val creator = chat.participantNames[currentUserId] ?: "You"
                val encoded = encodePollMessage(
                    ChatPollData(
                        question = question,
                        creatorName = creator,
                        options = options
                    )
                )
                sendMessage(text = question, mediaType = "POLL", mediaLabel = encoded)
                showCreatePollDialog = false
            }
        )
    }

    // Media Gallery Sheet
    if (showGallerySheet) {
        val mediaMsgs = (messagesState as? UiState.Success)?.data?.filter { it.mediaType != "TEXT" }.orEmpty()
        ModalBottomSheet(onDismissRequest = { showGallerySheet = false }) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Shared Media Gallery", style = MaterialTheme.typography.titleLarge)
                if (mediaMsgs.isEmpty()) {
                    Text("No photos, voice notes, or documents shared yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    mediaMsgs.forEach { item ->
                        BondGlassCard(
                            cornerRadius = 16.dp,
                            onClick = {
                                if (item.mediaType == "IMAGE" || item.mediaType == "VIDEO") {
                                    previewMediaMsg = item
                                    showGallerySheet = false
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (item.mediaType == "IMAGE" && item.mediaUrl.isNotBlank()) {
                                    BondMediaImage(
                                        mediaUrl = item.mediaUrl,
                                        contentDescription = "Shared photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                }
                                Text("[${item.mediaType}] ${item.text}", modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Fullscreen Image / Video Viewer Dialog
    val preview = previewMediaMsg
    if (preview != null) {
        val mediaSource = preview.mediaUrl.ifBlank { preview.mediaLabel }
        Dialog(
            onDismissRequest = { previewMediaMsg = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                if (preview.mediaType == "IMAGE") {
                    BondMediaImage(
                        mediaUrl = mediaSource,
                        contentDescription = "Full image",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (preview.mediaType == "VIDEO" && mediaSource.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setVideoURI(Uri.parse(mediaSource))
                                start()
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { previewMediaMsg = null },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close viewer", tint = Color.White)
                }
            }
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report $peerName") },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text("Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onReportPeer(peerUid, reportReason)
                    showReportDialog = false
                }) { Text("Submit Report") }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AttachOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun PinPadKey(
    digit: String,
    letters: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(bondSoftSurface(0.08f, 0.9f))
            .border(1.dp, bondBorderColor(), CircleShape)
            .clickable(onClick = onClick)
            .testTag("pin_key_$digit"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = digit,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = bondTextPrimary()
            )
            if (letters.isNotBlank()) {
                Text(
                    text = letters,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                    color = bondTextSecondary()
                )
            }
        }
    }
}
