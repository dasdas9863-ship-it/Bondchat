package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.SampleSeedData
import com.example.data.model.AppNotificationItem
import com.example.data.model.FriendRequest
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.BondCardListShimmerSkeleton
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import kotlin.math.abs

@Composable
fun NotificationsScreen(
    notifications: List<AppNotificationItem>,
    onBack: () -> Unit,
    onMarkAllRead: (List<String>) -> Unit,
    onNotificationClick: (AppNotificationItem) -> Unit
) {
    BackHandler { onBack() }

    var selectedCategory by remember { mutableStateOf("ALL") }
    val filtered = remember(notifications, selectedCategory) {
        if (selectedCategory == "ALL") notifications
        else notifications.filter { it.category == selectedCategory }
    }
    val todayItems = filtered.filter { it.timeLabel == "Today" || it.timeLabel == "Recent" }
    val earlierItems = filtered.filter { it.timeLabel != "Today" && it.timeLabel != "Recent" }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bondSoftSurface(0.08f, 0.88f))
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onMarkAllRead(notifications.map { it.id }) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("mark_all_read_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Mark all read",
                        style = MaterialTheme.typography.labelLarge,
                        color = bondAccentText()
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    listOf(
                        "ALL" to "All",
                        "MATCHES" to "♥ Matches",
                        "REQUESTS" to "Requests",
                        "BOOKINGS" to "Bookings",
                        "CHATS" to "Chats"
                    )
                ) { (key, label) ->
                    BondChoicePill(
                        label = label,
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(40.dp))
                            Text("You're all caught up!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "New Match Zone likes, friend requests, bookings, and messages appear here in real time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (todayItems.isNotEmpty()) {
                        item {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        items(todayItems, key = { it.id }) { item ->
                            NotificationGlassRow(item = item, onClick = { onNotificationClick(item) })
                        }
                    }
                    if (earlierItems.isNotEmpty()) {
                        item {
                            Text(
                                text = "Earlier",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }
                        items(earlierItems, key = { it.id }) { item ->
                            NotificationGlassRow(item = item, onClick = { onNotificationClick(item) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationGlassRow(
    item: AppNotificationItem,
    onClick: () -> Unit
) {
    val badgeIcon = when (item.category) {
        "MATCHES" -> Icons.Default.Favorite
        "REQUESTS" -> Icons.Default.PersonAdd
        "BOOKINGS" -> Icons.Default.CalendarMonth
        else -> Icons.AutoMirrored.Filled.Chat
    }
    val badgeColor = when (item.category) {
        "MATCHES" -> RoseAccent
        "REQUESTS" -> CyanVerified
        "BOOKINGS" -> EmeraldOnline
        else -> VioletVibrant
    }

    BondGlassCard(
        cornerRadius = 20.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(50.dp)) {
                BondAvatar(name = item.avatarName, size = 48.dp)
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(badgeColor)
                        .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(badgeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (!item.isRead) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = item.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!item.isRead) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .shadow(8.dp, CircleShape, ambientColor = VioletVibrant)
                            .clip(CircleShape)
                            .background(VioletVibrant)
                    )
                }
            }
        }
    }
}

@Composable
fun MyQrCodeScreen(
    userId: String,
    displayName: String,
    photoUrl: String = "",
    onBack: () -> Unit,
    onOpenQrScanner: () -> Unit = {},
    onAddFriendByCode: (String) -> Unit,
    onCopyNotice: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val inviteCode = "bondchat://add/$userId"
    val connectTag = "BC-${userId.take(6).uppercase()}"
    val handle = "@${displayName.lowercase().replace(Regex("[^a-z0-9]"), ".").trim('.').ifBlank { "bond.user" }}"

    var showScanDialog by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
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
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                }
                Text("My QR Code", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Add me on BondChat! Connect ID: $userId ($inviteCode)")
                            }
                            runCatching { context.startActivity(Intent.createChooser(sendIntent, "Share BondChat QR")) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share QR", modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            // Overlapping glowing avatar + QR Glass Card matching screenshot 4
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                BondGlassCard(
                    cornerRadius = 28.dp,
                    glowAlpha = 0.4f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 42.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 56.dp, bottom = 24.dp, start = 20.dp, end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(handle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(Modifier.height(4.dp))

                        val qrBitmap = rememberQrBitmap(content = inviteCode, sizePx = 640)
                        Surface(
                            color = bondTextPrimary(),
                            shape = RoundedCornerShape(24.dp),
                            shadowElevation = 14.dp,
                            modifier = Modifier.size(220.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                if (qrBitmap != null) {
                                    Image(
                                        bitmap = qrBitmap.asImageBitmap(),
                                        contentDescription = "Scannable QR Code for $displayName",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize().padding(14.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .shadow(8.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .padding(3.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletElectric))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Scan to connect & add friend privately",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .shadow(16.dp, CircleShape, ambientColor = VioletVibrant)
                        .clip(CircleShape)
                        .border(3.dp, Brush.linearGradient(listOf(VioletVibrant, VioletElectric)), CircleShape)
                        .padding(3.dp)
                ) {
                    BondAvatar(name = displayName, photoUrl = photoUrl, size = 80.dp)
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BondGlowButton(
                    text = "Scan QR",
                    leadingIcon = Icons.Default.QrCodeScanner,
                    onClick = onOpenQrScanner,
                    modifier = Modifier.weight(1f).testTag("qr_scan_button")
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(20.dp))
                        .clickable {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Connect with me on BondChat! ID: $userId")
                            }
                            runCatching { context.startActivity(Intent.createChooser(sendIntent, "Share BondChat Link")) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Link, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share Link", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        clipboard.setText(AnnotatedString(userId))
                        onCopyNotice("Connect ID copied: $userId")
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Copy Connect ID: $connectTag",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "BondChat • Add Friends Instantly",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }

    if (showScanDialog) {
        AlertDialog(
            onDismissRequest = { showScanDialog = false },
            title = { Text("Connect by Bond ID") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Enter a friend's BondChat UID or tap a suggested ID to connect privately.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it },
                        label = { Text("Friend Bond ID or link") },
                        placeholder = { Text("demo_ananya or UID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (codeInput.isNotBlank()) {
                        onAddFriendByCode(codeInput)
                        showScanDialog = false
                        onBack()
                    }
                }) { Text("Connect") }
            },
            dismissButton = {
                TextButton(onClick = { showScanDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun FriendRequestsScreen(
    currentUserId: String,
    requestsState: UiState<List<FriendRequest>>,
    onBack: () -> Unit,
    onAcceptRequest: (FriendRequest) -> Unit,
    onDeclineRequest: (FriendRequest) -> Unit,
    onCancelRequest: (FriendRequest) -> Unit,
    onSendRequest: (UserProfile) -> Unit
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableStateOf("RECEIVED") }
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val allRequests = (requestsState as? UiState.Success)?.data.orEmpty()
    val received = allRequests.filter { it.toUserId == currentUserId && it.status == "PENDING" }
        .filter { query.isBlank() || it.fromName.contains(query, ignoreCase = true) }
    val sent = allRequests.filter { it.fromUserId == currentUserId && it.status == "PENDING" }
        .filter { query.isBlank() || it.toName.contains(query, ignoreCase = true) }

    val requestedIds = allRequests.map { if (it.fromUserId == currentUserId) it.toUserId else it.fromUserId }.toSet()
    val suggestions = SampleSeedData.starterMatchProfiles.filter {
        it.userId != currentUserId &&
            it.userId !in requestedIds &&
            (query.isBlank() || it.displayName.contains(query, ignoreCase = true))
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bondSoftSurface(0.08f, 0.88f))
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Friend Requests", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .shadow(10.dp, CircleShape, ambientColor = VioletVibrant)
                            .clip(CircleShape)
                            .background(VioletPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${received.size}", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                IconButton(onClick = { showSearch = !showSearch }) {
                    Icon(Icons.Default.Search, contentDescription = "Search requests")
                }
            }

            if (showSearch) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Filter requests or people...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                        unfocusedContainerColor = bondSoftSurface(0.04f, 0.88f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            // Segmented Received / Sent toggle matching screenshot 8
            BondGlassCard(
                cornerRadius = 50.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    listOf(
                        "RECEIVED" to "Received (${received.size})",
                        "SENT" to "Sent (${sent.size})"
                    ).forEach { (key, label) ->
                        val selected = activeTab == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .then(
                                    if (selected) Modifier.background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                    else Modifier
                                )
                                .clickable { activeTab = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            when (requestsState) {
                UiState.Loading -> BondCardListShimmerSkeleton(rowCount = 5, modifier = Modifier.fillMaxSize())
                is UiState.Error -> Text(requestsState.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(20.dp))
                is UiState.Success -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (activeTab == "RECEIVED") {
                            if (received.isEmpty()) {
                                item {
                                    BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            "No pending incoming requests. Send requests below or share your QR code!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(18.dp)
                                        )
                                    }
                                }
                            } else {
                                items(received, key = { it.id }) { req ->
                                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                BondAvatar(name = req.fromName, size = 50.dp)
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${req.fromName}, ${req.fromAge}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        "${req.mutualCount} mutual friends • ${req.fromCity}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text("Pending", style = MaterialTheme.typography.labelSmall, color = bondAccentText())
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                                        .clickable { onAcceptRequest(req) },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("Accept", color = Color.White, fontWeight = FontWeight.SemiBold)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(bondSoftSurface(0.08f, 0.88f))
                                                        .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                                                        .clickable { onDeclineRequest(req) },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("Decline", color = MaterialTheme.colorScheme.onSurface)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            if (sent.isEmpty()) {
                                item {
                                    BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            "No sent requests waiting right now.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(18.dp)
                                        )
                                    }
                                }
                            } else {
                                items(sent, key = { it.id }) { req ->
                                    BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            BondAvatar(name = req.toName.ifBlank { "Member" }, size = 48.dp)
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(req.toName.ifBlank { req.toUserId }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                                Text("Awaiting response", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            TextButton(onClick = { onCancelRequest(req) }) {
                                                Text("Cancel")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (suggestions.isNotEmpty()) {
                            item {
                                Text(
                                    text = "People You May Know",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(suggestions, key = { it.userId }) { person ->
                                        BondGlassCard(
                                            cornerRadius = 20.dp,
                                            modifier = Modifier.width(188.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    BondAvatar(
                                                        name = person.displayName,
                                                        colorHex = person.avatarColorHex,
                                                        size = 42.dp
                                                    )
                                                    Spacer(Modifier.width(10.dp))
                                                    Column {
                                                        Text(
                                                            "${person.displayName.substringBefore(" ")}, ${person.age}",
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            person.city,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                                        .clickable { onSendRequest(person) },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        "+ Add Friend",
                                                        color = Color.White,
                                                        fontSize = 13.sp,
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
            }
        }
    }
}
