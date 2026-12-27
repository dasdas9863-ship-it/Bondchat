package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.core.BondStrings
import com.example.core.ChatMediaManager
import com.example.core.formatDurationMmSs
import com.example.data.model.StatusStory
import com.example.data.model.UiState
import com.example.ui.components.BondCardListShimmerSkeleton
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

private data class UserStatusGroup(
    val userId: String,
    val authorName: String,
    val stories: List<StatusStory>,
    val hasUnviewed: Boolean
)

@Composable
private fun SegmentedStoryRing(
    segmentCount: Int,
    unviewed: Boolean,
    sizeDp: Int = 56,
    content: @Composable () -> Unit
) {
    val activeBrushColor1 = VioletVibrant
    val activeBrushColor2 = RoseAccent
    val seenColor = Color.Gray.copy(alpha = 0.50f)
    Box(
        modifier = Modifier.size(sizeDp.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.6.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = androidx.compose.ui.geometry.Size(size.width - strokePx, size.height - strokePx)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            val count = segmentCount.coerceIn(1, 8)
            val gap = if (count == 1) 0f else 10f
            val sweep = (360f - gap * count) / count
            for (i in 0 until count) {
                val startAngle = -90f + i * (sweep + gap)
                if (unviewed) {
                    drawArc(
                        brush = Brush.linearGradient(listOf(activeBrushColor1, activeBrushColor2)),
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                } else {
                    drawArc(
                        color = seenColor,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
        }
        Box(modifier = Modifier.padding(4.dp)) {
            content()
        }
    }
}

private fun relativeStatusTime(epochSeconds: Long?): String {
    if (epochSeconds == null || epochSeconds <= 0L) return "Just now"
    val diffSec = ((System.currentTimeMillis() / 1000L) - epochSeconds).coerceAtLeast(0L)
    return when {
        diffSec < 60L -> "Just now"
        diffSec < 3600L -> "${diffSec / 60L}m ago"
        diffSec < 86400L -> "${diffSec / 3600L}h ago"
        else -> "Yesterday"
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StatusTabScreen(
    strings: BondStrings,
    currentUserId: String,
    statusesState: UiState<List<StatusStory>>,
    onPostStatus: (content: String, mediaType: String, bgHex: String, privacy: String, viewOnce: Boolean, mediaUrl: String, mediaDurationMs: Int) -> Unit,
    onMarkViewed: (StatusStory) -> Unit,
    onReplyToStatus: (StatusStory, String) -> Unit,
    onOpenCloseFriends: () -> Unit = {},
    onOpenStatusPrivacy: () -> Unit = {},
    onOpenStatusViewers: (StatusStory) -> Unit = {},
    onOverlayOpenChanged: (Boolean) -> Unit = {},
    initialOpenCreateNonce: Int = 0,
    initialViewerUserId: String? = null,
    onConsumeInitialStatusAction: () -> Unit = {}
) {
    val isDark = bondIsDark()
    var showCreateSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showViewedSection by remember { mutableStateOf(false) }
    var viewerGroups by remember { mutableStateOf<List<UserStatusGroup>>(emptyList()) }
    var viewerGroupIndex by remember { mutableIntStateOf(-1) }
    var viewerInnerIndex by remember { mutableIntStateOf(0) }
    var hiddenViewOnceIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var viewersSheetStory by remember { mutableStateOf<StatusStory?>(null) }
    val isOverlayOpen = showCreateSheet || viewerGroupIndex >= 0
    LaunchedEffect(initialOpenCreateNonce) {
        if (initialOpenCreateNonce > 0) {
            showCreateSheet = true
            onConsumeInitialStatusAction()
        }
    }
    LaunchedEffect(isOverlayOpen) {
        onOverlayOpenChanged(isOverlayOpen)
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { onOverlayOpenChanged(false) }
    }

    if (showCreateSheet) {
        CreateStatusFullScreen(
            onClose = { showCreateSheet = false },
            onOpenCloseFriends = {
                showCreateSheet = false
                onOpenCloseFriends()
            },
            onPostStatus = { content, type, bgHex, priv, viewOnce, mediaUrl, durationMs ->
                onPostStatus(content, type, bgHex, priv, viewOnce, mediaUrl, durationMs)
                showCreateSheet = false
            }
        )
        return
    }

    fun launchViewer(groups: List<UserStatusGroup>, groupIdx: Int) {
        if (groups.isEmpty()) return
        val safeIdx = groupIdx.coerceIn(0, groups.lastIndex)
        val group = groups[safeIdx]
        val firstUnread = group.stories.indexOfFirst { currentUserId !in it.viewedBy }.coerceAtLeast(0)
        viewerGroups = groups
        viewerGroupIndex = safeIdx
        viewerInnerIndex = firstUnread
        group.stories.getOrNull(firstUnread)?.let { onMarkViewed(it) }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.statusTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = bondTextPrimary()
                    )
                    Text(
                        text = "BondChat",
                        style = MaterialTheme.typography.labelMedium,
                        color = bondTextSecondary(),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bondSoftSurface(0.08f, 0.9f))
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenStatusPrivacy)
                            .testTag("status_privacy_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Status privacy", tint = bondAccentText(), modifier = Modifier.size(19.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bondSoftSurface(0.08f, 0.9f))
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                            .clickable { showCreateSheet = true }
                            .testTag("post_status_fab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Post 24h Status", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search status updates or contacts...", color = bondTextSecondary()) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = bondTextSecondary()) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = bondTextSecondary())
                        }
                    } else {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(20.dp))
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = bondTextPrimary(),
                    unfocusedTextColor = bondTextPrimary(),
                    focusedContainerColor = bondSoftSurface(0.09f, 0.92f),
                    unfocusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                    focusedBorderColor = VioletVibrant,
                    unfocusedBorderColor = bondBorderColor()
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("status_search_input")
            )

            when (statusesState) {
                UiState.Loading -> BondCardListShimmerSkeleton(rowCount = 5)
                is UiState.Error -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(statusesState.message, color = MaterialTheme.colorScheme.error)
                }
                is UiState.Success -> {
                    val nowSec = System.currentTimeMillis() / 1000L
                    val q = searchQuery.trim().lowercase()
                    val stories = statusesState.data.filter { story ->
                        val notHidden = story.id !in hiddenViewOnceIds
                        val exp = story.expiresAt?.seconds
                        val notExpired = exp == null || exp > nowSec
                        val matchesQuery = q.isBlank() ||
                            story.authorName.lowercase().contains(q) ||
                            story.content.lowercase().contains(q)
                        notHidden && notExpired && matchesQuery
                    }

                    val allGroups = remember(stories, currentUserId) {
                        stories.groupBy { it.userId }.map { (uid, list) ->
                            val sortedStories = list.sortedBy { it.createdAt?.seconds ?: 0L }
                            UserStatusGroup(
                                userId = uid,
                                authorName = sortedStories.firstOrNull()?.authorName ?: "Friend",
                                stories = sortedStories,
                                hasUnviewed = sortedStories.any { currentUserId !in it.viewedBy }
                            )
                        }.sortedWith(
                            compareByDescending<UserStatusGroup> { it.userId == currentUserId }
                                .thenByDescending { it.hasUnviewed }
                                .thenByDescending { it.stories.maxOfOrNull { s -> s.createdAt?.seconds ?: 0L } ?: 0L }
                        )
                    }

                    val myGroup = allGroups.firstOrNull { it.userId == currentUserId }
                    val othersGroups = allGroups.filter { it.userId != currentUserId }
                    val recentGroups = othersGroups.filter { it.hasUnviewed }
                    val viewedGroups = othersGroups.filter { !it.hasUnviewed }
                    val orderedForViewer = listOfNotNull(myGroup) + recentGroups + viewedGroups

                    LaunchedEffect(initialViewerUserId, orderedForViewer) {
                        val targetUid = initialViewerUserId
                        if (!targetUid.isNullOrBlank()) {
                            val idx = orderedForViewer.indexOfFirst { it.userId == targetUid }
                            if (idx >= 0) {
                                launchViewer(orderedForViewer, idx)
                                onConsumeInitialStatusAction()
                            }
                        }
                    }

                    // Live Now Weekend Stories Hero Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(VioletVibrant, VioletPrimary, Color(0xFF09090B))
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
                            .clickable {
                                val targetIdx = orderedForViewer.indexOfFirst { it.userId != currentUserId }.coerceAtLeast(0)
                                launchViewer(orderedForViewer, targetIdx)
                            }
                            .padding(18.dp)
                            .testTag("status_live_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "● LIVE NOW",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "Weekend Stories",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${stories.size} active stories • Tap to watch all & skip",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Watch stories", tint = Color.White)
                            }
                        }
                    }

                    // My Status Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (myGroup != null) {
                                    launchViewer(orderedForViewer, 0)
                                } else {
                                    showCreateSheet = true
                                }
                            }
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .testTag("status_my_status_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(60.dp)) {
                            SegmentedStoryRing(
                                segmentCount = myGroup?.stories?.size ?: 1,
                                unviewed = myGroup != null,
                                sizeDp = 60
                            ) {
                                BondAvatar(
                                    name = myGroup?.authorName ?: "You",
                                    colorHex = myGroup?.stories?.firstOrNull()?.backgroundHex ?: "#7C3AED",
                                    size = 50.dp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(VioletVibrant)
                                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                                    .clickable { showCreateSheet = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add status", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "My Status",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = bondTextPrimary()
                            )
                            Text(
                                text = if (myGroup != null) {
                                    "${myGroup.stories.size} update(s) • ${relativeStatusTime(myGroup.stories.lastOrNull()?.createdAt?.seconds)}"
                                } else {
                                    "Tap to add status update (text, photo or video)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = bondTextSecondary()
                            )
                        }
                        if (myGroup != null) {
                            IconButton(onClick = { showCreateSheet = true }) {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Add new status", tint = bondAccentText())
                            }
                        }
                    }

                    // Horizontal Quick Peek Story Rings (Tap to jump into WhatsApp viewer)
                    if (recentGroups.isNotEmpty() || viewedGroups.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            itemsIndexed(othersGroups, key = { _, g -> "ring_${g.userId}" }) { _, group ->
                                val viewerIdx = orderedForViewer.indexOfFirst { it.userId == group.userId }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(66.dp)
                                        .clickable { launchViewer(orderedForViewer, viewerIdx) }
                                ) {
                                    SegmentedStoryRing(
                                        segmentCount = group.stories.size,
                                        unviewed = group.hasUnviewed,
                                        sizeDp = 62
                                    ) {
                                        BondAvatar(
                                            name = group.authorName,
                                            colorHex = group.stories.first().backgroundHex,
                                            size = 52.dp
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = group.authorName.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bondTextPrimary(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Recent Updates (Unviewed)
                    Text(
                        text = "Recent Updates (${recentGroups.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = bondTextSecondary(),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )

                    if (recentGroups.isEmpty()) {
                        BondGlassCard(
                            cornerRadius = 18.dp,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, tint = bondAccentText())
                                Text(
                                    text = "You're all caught up! Post a status or check viewed updates below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = bondTextSecondary()
                                )
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            recentGroups.forEachIndexed { idx, group ->
                                val latest = group.stories.last()
                                val viewerIdx = orderedForViewer.indexOfFirst { it.userId == group.userId }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { launchViewer(orderedForViewer, viewerIdx) }
                                        .padding(horizontal = 20.dp, vertical = 10.dp)
                                        .testTag("status_recent_${group.userId}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SegmentedStoryRing(
                                        segmentCount = group.stories.size,
                                        unviewed = true,
                                        sizeDp = 56
                                    ) {
                                        BondAvatar(
                                            name = group.authorName,
                                            colorHex = latest.backgroundHex,
                                            size = 46.dp
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = group.authorName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = bondTextPrimary()
                                        )
                                        Text(
                                            text = "${relativeStatusTime(latest.createdAt?.seconds)} • ${group.stories.size} ${if (group.stories.size == 1) "story" else "stories"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = bondTextSecondary()
                                        )
                                    }
                                    if (latest.mediaType == "IMAGE" && latest.mediaUrl.isNotBlank()) {
                                        BondMediaImage(
                                            mediaUrl = latest.mediaUrl,
                                            contentDescription = latest.content,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(1.dp, bondBorderColor(), RoundedCornerShape(10.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        val pillBg = remember(latest.backgroundHex) {
                                            try { Color(android.graphics.Color.parseColor(latest.backgroundHex)) } catch (_: Exception) { VioletPrimary }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(pillBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when (latest.mediaType) {
                                                    "VIDEO" -> Icons.Default.PlayArrow
                                                    "AUDIO" -> Icons.Default.GraphicEq
                                                    else -> Icons.Default.TextFields
                                                },
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                if (idx < recentGroups.lastIndex) {
                                    HorizontalDivider(
                                        color = bondBorderColor().copy(alpha = if (isDark) 0.45f else 0.7f),
                                        modifier = Modifier.padding(start = 90.dp, end = 20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Collapsible Viewed Updates
                    if (viewedGroups.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showViewedSection = !showViewedSection }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                                .testTag("status_viewed_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Viewed Updates (${viewedGroups.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = bondTextSecondary()
                            )
                            Icon(
                                imageVector = if (showViewedSection) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Toggle viewed updates",
                                tint = bondTextSecondary()
                            )
                        }
                        if (showViewedSection) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                viewedGroups.forEach { group ->
                                    val latest = group.stories.last()
                                    val viewerIdx = orderedForViewer.indexOfFirst { it.userId == group.userId }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { launchViewer(orderedForViewer, viewerIdx) }
                                            .padding(horizontal = 20.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SegmentedStoryRing(
                                            segmentCount = group.stories.size,
                                            unviewed = false,
                                            sizeDp = 54
                                        ) {
                                            BondAvatar(
                                                name = group.authorName,
                                                colorHex = latest.backgroundHex,
                                                size = 44.dp
                                            )
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = group.authorName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = bondTextPrimary().copy(alpha = 0.85f)
                                            )
                                            Text(
                                                text = "Viewed • ${relativeStatusTime(latest.createdAt?.seconds)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = bondTextSecondary()
                                            )
                                        }
                                        Text(
                                            text = "Replay",
                                            style = MaterialTheme.typography.labelSmall,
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
        }
    }

    // Fullscreen WhatsApp-Style Multi-User Status Viewer
    if (viewerGroupIndex in viewerGroups.indices) {
        val openGroup = viewerGroups[viewerGroupIndex]
        if (openGroup.stories.isNotEmpty()) {
            val currentIdx = viewerInnerIndex.coerceIn(0, openGroup.stories.lastIndex)
            val story = openGroup.stories[currentIdx]
            var replyText by remember(story.id) { mutableStateOf("") }
            var isPaused by remember { mutableStateOf(false) }
            var progress by remember(story.id) { mutableFloatStateOf(0f) }
            var dragAccumulator by remember { mutableFloatStateOf(0f) }

            val hasNextUser = viewerGroupIndex < viewerGroups.lastIndex
            val hasPrevUser = viewerGroupIndex > 0

            fun closeViewer() {
                if (story.viewOnce && story.userId != currentUserId) {
                    hiddenViewOnceIds = hiddenViewOnceIds + story.id
                }
                viewerGroupIndex = -1
            }

            fun skipToNextUser() {
                if (story.viewOnce && story.userId != currentUserId) {
                    hiddenViewOnceIds = hiddenViewOnceIds + story.id
                }
                if (viewerGroupIndex < viewerGroups.lastIndex) {
                    viewerGroupIndex += 1
                    viewerInnerIndex = 0
                } else {
                    viewerGroupIndex = -1
                }
            }

            fun skipToPrevUser() {
                if (viewerGroupIndex > 0) {
                    viewerGroupIndex -= 1
                    viewerInnerIndex = 0
                } else {
                    viewerInnerIndex = 0
                    progress = 0f
                }
            }

            fun advanceStory() {
                if (story.viewOnce && story.userId != currentUserId) {
                    hiddenViewOnceIds = hiddenViewOnceIds + story.id
                }
                if (currentIdx < openGroup.stories.lastIndex) {
                    viewerInnerIndex = currentIdx + 1
                } else {
                    skipToNextUser()
                }
            }

            fun previousStory() {
                if (currentIdx > 0) {
                    viewerInnerIndex = currentIdx - 1
                } else {
                    skipToPrevUser()
                }
            }

            LaunchedEffect(story.id) {
                onMarkViewed(story)
                progress = 0f
            }

            LaunchedEffect(story.id, isPaused) {
                if (isPaused) return@LaunchedEffect
                if (story.mediaType != "VIDEO" || story.mediaUrl.isBlank()) {
                    val stepMs = 50L
                    val totalMs = 5500f
                    while (progress < 1f && !isPaused) {
                        delay(stepMs)
                        progress = (progress + stepMs / totalMs).coerceAtMost(1f)
                    }
                    if (progress >= 1f && !isPaused) {
                        advanceStory()
                    }
                }
            }

            val bg = remember(story.backgroundHex) {
                try { Color(android.graphics.Color.parseColor(story.backgroundHex)) } catch (_: Exception) { VioletPrimary }
            }

            Dialog(
                onDismissRequest = { closeViewer() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(bg, Color(0xFF0B0714))))
                        .pointerInput(viewerGroupIndex, viewerGroups.size) {
                            detectHorizontalDragGestures(
                                onDragStart = { dragAccumulator = 0f },
                                onDragEnd = {
                                    when {
                                        dragAccumulator < -90f -> skipToNextUser()
                                        dragAccumulator > 90f -> skipToPrevUser()
                                    }
                                    dragAccumulator = 0f
                                },
                                onHorizontalDrag = { _, dragAmount ->
                                    dragAccumulator += dragAmount
                                }
                            )
                        }
                ) {
                    if (story.mediaType == "VIDEO" && story.mediaUrl.isNotBlank()) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.parse(story.mediaUrl))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = false
                                        start()
                                    }
                                    setOnCompletionListener {
                                        advanceStory()
                                    }
                                }
                            },
                            update = { view ->
                                if (view.tag != story.mediaUrl) {
                                    view.tag = story.mediaUrl
                                    view.setVideoURI(Uri.parse(story.mediaUrl))
                                    view.start()
                                }
                                if (isPaused && view.isPlaying) view.pause()
                                else if (!isPaused && !view.isPlaying) view.start()
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
                    } else if (story.mediaUrl.isNotBlank()) {
                        BondMediaImage(
                            mediaUrl = story.mediaUrl,
                            contentDescription = story.content,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.30f)))
                    }

                    // Tap Left (35%) / Right (65%) & Long-Press Pause Overlay
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 104.dp, bottom = 128.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.35f)
                                .fillMaxHeight()
                                .pointerInput(story.id) {
                                    detectTapGestures(
                                        onTap = { previousStory() },
                                        onPress = {
                                            isPaused = true
                                            tryAwaitRelease()
                                            isPaused = false
                                        }
                                    )
                                }
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.65f)
                                .fillMaxHeight()
                                .pointerInput(story.id) {
                                    detectTapGestures(
                                        onTap = { advanceStory() },
                                        onPress = {
                                            isPaused = true
                                            tryAwaitRelease()
                                            isPaused = false
                                        }
                                    )
                                }
                        )
                    }

                    // Top Progress & Header Bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            openGroup.stories.forEachIndexed { idx, _ ->
                                val barFraction = when {
                                    idx < currentIdx -> 1f
                                    idx == currentIdx -> if (story.mediaType == "VIDEO" && story.mediaUrl.isNotBlank()) 0.5f else progress
                                    else -> 0f
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.5.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.30f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(barFraction.coerceIn(0f, 1f))
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                BondAvatar(name = story.authorName, colorHex = story.backgroundHex, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = story.authorName,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${relativeStatusTime(story.createdAt?.seconds)} • ${currentIdx + 1}/${openGroup.stories.size} • ${story.viewedBy.size} views",
                                        color = Color.White.copy(alpha = 0.80f),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { isPaused = !isPaused }) {
                                    Icon(
                                        if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                        contentDescription = if (isPaused) "Resume status" else "Pause status",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = {
                                    closeViewer()
                                    onOpenStatusViewers(story)
                                }) {
                                    Icon(Icons.Default.Visibility, contentDescription = "Viewers list", tint = Color.White)
                                }
                                IconButton(onClick = { closeViewer() }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close story", tint = Color.White)
                                }
                            }
                        }
                    }

                    // Center Story Copy
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (story.viewOnce) {
                            Surface(color = Color.Black.copy(alpha = 0.45f), shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("View Once Story", color = AmberGold, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        if (story.content.isNotBlank()) {
                            Text(
                                text = story.content,
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (isPaused) {
                            Surface(color = Color.Black.copy(alpha = 0.4f), shape = RoundedCornerShape(50)) {
                                Text("PAUSED", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                            }
                        }
                    }

                    // Bottom Skip Controls + Quick Reactions + Reply Bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Quick Skip to Previous / Next User Status Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = if (hasPrevUser) 0.45f else 0.2f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = hasPrevUser || currentIdx > 0) { previousStory() }
                                    .testTag("story_prev_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous status", tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Prev", color = Color.White, style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("❤️", "🔥", "😂", "👏").forEach { emoji ->
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.42f))
                                            .clickable { onReplyToStatus(story, emoji) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 18.sp)
                                    }
                                }
                            }

                            Surface(
                                color = VioletVibrant.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { skipToNextUser() }
                                    .testTag("story_skip_next_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (hasNextUser) "Next" else "Done", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(2.dp))
                                    Icon(Icons.Default.SkipNext, contentDescription = "Skip to next status", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                placeholder = { Text("Reply privately to ${story.authorName.substringBefore(" ")}...", color = Color.White.copy(alpha = 0.72f)) },
                                singleLine = true,
                                shape = RoundedCornerShape(50),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color.Black.copy(alpha = 0.50f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.38f),
                                    focusedBorderColor = VioletVibrant,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.32f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            FloatingActionButton(
                                onClick = {
                                    if (replyText.isNotBlank()) {
                                        onReplyToStatus(story, replyText)
                                        viewerGroupIndex = -1
                                    }
                                },
                                containerColor = EmeraldOnline,
                                contentColor = Color.White,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send status reply")
                            }
                        }
                    }
                }
            }
        }
    }

    // Viewers List Sheet
    val inspectStory = viewersSheetStory
    if (inspectStory != null) {
        ModalBottomSheet(onDismissRequest = { viewersSheetStory = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = bondAccentText())
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Viewed by ${inspectStory.viewedBy.size}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (inspectStory.viewedBy.isEmpty()) {
                    Text(
                        "No views yet. Your contacts will appear here after watching.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    inspectStory.viewedBy.forEach { viewerId ->
                        val label = when {
                            viewerId == currentUserId -> "You"
                            viewerId.startsWith("demo_") -> viewerId.removePrefix("demo_").replaceFirstChar { it.uppercase() }
                            else -> "Contact (${viewerId.take(8)}...)"
                        }
                        BondGlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BondAvatar(name = label, size = 38.dp, online = true)
                                Spacer(Modifier.width(12.dp))
                                Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CreateStatusFullScreen(
    onClose: () -> Unit,
    onOpenCloseFriends: () -> Unit = {},
    onPostStatus: (content: String, mediaType: String, bgHex: String, privacy: String, viewOnce: Boolean, mediaUrl: String, mediaDurationMs: Int) -> Unit
) {
    BackHandler { onClose() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mediaManager = remember { ChatMediaManager(scope) }

    val palette = listOf("#7C3AED", "#DB2777", "#059669", "#0EA5E9", "#D97706")
    var content by remember { mutableStateOf("") }
    var mediaType by remember { mutableStateOf("TEXT") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedVideoDurationMs by remember { mutableIntStateOf(0) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var bgHex by remember { mutableStateOf("#7C3AED") }
    var privacy by remember { mutableStateOf("CONTACTS") }
    var viewOnce by remember { mutableStateOf(false) }
    var showEmojiTray by remember { mutableStateOf(false) }
    var showPrivacyMenu by remember { mutableStateOf(false) }
    var bigCenterText by remember { mutableStateOf(true) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            validationError = null
            selectedVideoUri = null
            selectedVideoDurationMs = 0
            selectedImageUri = uri
            mediaType = "IMAGE"
        }
    }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            val durMs = mediaManager.extractVideoDurationMs(context, uri)
            if (durMs > 45_000) {
                validationError = "Video status must be 45 seconds or shorter (selected: ${formatDurationMmSs(durMs)})."
            } else {
                validationError = null
                selectedImageUri = null
                selectedVideoUri = uri
                selectedVideoDurationMs = durMs
                mediaType = "VIDEO"
            }
        }
    }

    val bgColor = remember(bgHex) {
        try { Color(android.graphics.Color.parseColor(bgHex)) } catch (_: Exception) { VioletPrimary }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgColor, Color(0xFF190C30), Color(0xFF0A0514))))
    ) {
        when {
            selectedVideoUri != null -> {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(selectedVideoUri)
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                start()
                            }
                        }
                    },
                    update = { view ->
                        if (view.tag != selectedVideoUri) {
                            view.tag = selectedVideoUri
                            view.setVideoURI(selectedVideoUri)
                            view.start()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent, Color.Black.copy(alpha = 0.72f))
                            )
                        )
                )
            }
            selectedImageUri != null -> {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Selected status photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent, Color.Black.copy(alpha = 0.7f))
                            )
                        )
                )
            }
            else -> {
                Image(
                    painter = painterResource(id = R.drawable.img_companion_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.22f,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close status editor", tint = bondTextPrimary())
            }

            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
            ) {
                Text(
                    text = if (selectedVideoUri != null && selectedVideoDurationMs > 0) {
                        "Video Status • ${formatDurationMmSs(selectedVideoDurationMs)}"
                    } else {
                        "Create Status (24h)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = bondTextPrimary(),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            Spacer(Modifier.size(48.dp))
        }

        // Right Floating Tool Rail
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 74.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusEditorToolButton(
                icon = Icons.Default.TextFields,
                label = "Text size",
                active = bigCenterText,
                onClick = { bigCenterText = !bigCenterText }
            )
            StatusEditorToolButton(
                icon = Icons.Default.EmojiEmotions,
                label = "Stickers",
                active = showEmojiTray,
                onClick = { showEmojiTray = !showEmojiTray }
            )
            StatusEditorToolButton(
                icon = Icons.Default.MusicNote,
                label = "Audio mode",
                active = mediaType == "AUDIO",
                onClick = {
                    selectedImageUri = null
                    selectedVideoUri = null
                    mediaType = if (mediaType == "AUDIO") "TEXT" else "AUDIO"
                }
            )
            StatusEditorToolButton(
                icon = Icons.Default.Palette,
                label = "Cycle color",
                active = false,
                onClick = {
                    val next = (palette.indexOf(bgHex) + 1) % palette.size
                    bgHex = palette[next]
                }
            )
            StatusEditorToolButton(
                icon = Icons.Default.VisibilityOff,
                label = "View Once",
                active = viewOnce,
                onClick = { viewOnce = !viewOnce }
            )
        }

        // Center Live Text / Audio / Error Preview
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (validationError != null) {
                Surface(color = CoralDanger.copy(alpha = 0.88f), shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = validationError!!,
                        color = bondTextPrimary(),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
            if (mediaType == "AUDIO") {
                Surface(color = Color.Black.copy(alpha = 0.45f), shape = RoundedCornerShape(50)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Audio Story Mode", color = bondTextPrimary(), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            if (viewOnce) {
                Surface(color = AmberGold.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                    Text(
                        text = "View Once Active",
                        color = AmberGold,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
            if (content.isNotBlank()) {
                Text(
                    text = content,
                    color = bondTextPrimary(),
                    style = if (bigCenterText) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            } else if (selectedImageUri == null && selectedVideoUri == null) {
                Text(
                    text = "Add a caption, photo, or video (≤45s) to share a 24h status ✨",
                    color = bondTextSecondary(),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bottom Controls Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showEmojiTray) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("✨", "❤️", "☕", "🔥", "🎶", "📸", "💜").forEach { emoji ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { content = (content + " $emoji").trim() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 22.sp)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it.take(300) },
                placeholder = { Text("Add a caption...", color = bondTextSecondary()) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = bondTextPrimary(),
                    unfocusedTextColor = bondTextPrimary(),
                    focusedContainerColor = Color.Black.copy(alpha = 0.55f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.45f),
                    focusedBorderColor = VioletVibrant,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                ),
                trailingIcon = {
                    IconButton(onClick = { showEmojiTray = !showEmojiTray }) {
                        Icon(Icons.Default.EmojiEmotions, contentDescription = "Toggle emojis", tint = Color.White)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_content_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Privacy selector pill
                Box {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                            .clickable { showPrivacyMenu = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when (privacy) {
                                "PUBLIC" -> "All Friends"
                                "CONTACTS" -> "My Contacts"
                                else -> "Close Friends"
                            },
                            color = bondTextPrimary(),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(Modifier.width(3.dp))
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = showPrivacyMenu, onDismissRequest = { showPrivacyMenu = false }) {
                        listOf("CONTACTS" to "My Contacts", "PUBLIC" to "All Friends", "SELECTED" to "Close Friends").forEach { (key, lbl) ->
                            DropdownMenuItem(
                                text = { Text(lbl) },
                                onClick = { privacy = key; showPrivacyMenu = false }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Manage Close Friends List ★", color = bondAccentText()) },
                            onClick = { showPrivacyMenu = false; onOpenCloseFriends() }
                        )
                    }
                }

                // Photo & Video Pickers
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.5.dp, if (selectedImageUri != null) VioletVibrant else Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .clickable {
                                imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .testTag("pick_status_image_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedImageUri != null) {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = "Selected photo thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick photo status", tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.5.dp, if (selectedVideoUri != null) RoseAccent else Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .clickable {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            }
                            .testTag("pick_status_video_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Videocam,
                            contentDescription = "Pick video status (max 45s)",
                            tint = if (selectedVideoUri != null) RoseAccent else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Post Status CTA
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .shadow(16.dp, RoundedCornerShape(50), ambientColor = VioletVibrant, spotColor = VioletPrimary)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary, VioletElectric)))
                        .clickable(enabled = !isUploading) {
                            val hasMedia = selectedImageUri != null || selectedVideoUri != null
                            val finalCaption = content.trim().ifBlank {
                                when {
                                    selectedVideoUri != null -> "Shared a video story 🎬"
                                    selectedImageUri != null -> "Shared a photo story 📸"
                                    else -> ""
                                }
                            }
                            if (finalCaption.isNotBlank() || hasMedia) {
                                val videoUri = selectedVideoUri
                                val imageUri = selectedImageUri
                                val videoDurHint = selectedVideoDurationMs
                                scope.launch {
                                    isUploading = true
                                    validationError = null
                                    val statusBucketId = "status_${System.currentTimeMillis()}"
                                    val uploadResult: Result<Pair<String, Int>> = when {
                                        videoUri != null -> {
                                            val uploaded = mediaManager.uploadFile(
                                                context = context,
                                                sourceUri = videoUri,
                                                mediaType = "VIDEO",
                                                chatId = statusBucketId,
                                                durationHintMs = videoDurHint,
                                                folderOverride = "statusMedia"
                                            )
                                            uploaded.map { it.mediaUrl to it.durationMs.coerceAtLeast(videoDurHint) }
                                        }
                                        imageUri != null -> {
                                            val uploaded = mediaManager.uploadFile(
                                                context = context,
                                                sourceUri = imageUri,
                                                mediaType = "IMAGE",
                                                chatId = statusBucketId,
                                                folderOverride = "statusMedia"
                                            )
                                            uploaded.map { it.mediaUrl to 0 }
                                        }
                                        else -> Result.success("" to 0)
                                    }
                                    isUploading = false
                                    uploadResult.onSuccess { (savedUrl, finalDur) ->
                                        onPostStatus(finalCaption, mediaType, bgHex, privacy, viewOnce, savedUrl, finalDur)
                                    }.onFailure { err ->
                                        validationError = err.localizedMessage ?: "Status media upload failed. Please try again."
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 16.dp)
                        .testTag("publish_status_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Post", color = bondTextPrimary(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(3.dp))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusEditorToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) VioletPrimary else Color.Black.copy(alpha = 0.45f))
            .border(1.dp, if (active) VioletVibrant else Color.White.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}
