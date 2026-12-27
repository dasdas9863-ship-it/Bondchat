package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AdminUserRecord
import com.example.core.AdminUserStatus
import com.example.core.ListerQueueItem
import com.example.core.QueueItemStatus
import com.example.core.SafetyCaseFile
import com.example.ui.components.BondStaggeredReveal
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoseAccent

private fun dialNumber(context: android.content.Context, number: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
    runCatching { context.startActivity(intent) }
}

private fun shareMapsText(context: android.content.Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "Share Live Safety Trace")) }
}

/**
 * 1. Master Admin Dashboard (matches Screenshot 6 identically — sleek black & white + surgical SOS pulse!).
 */
@Composable
fun MasterAdminDashboardFullScreen(
    totalUsersCount: Int,
    activeListersCount: Int,
    pendingQueueCount: Int,
    liveBookingsCount: Int,
    reportsCount: Int,
    platformBookingsLive: Boolean,
    onTogglePlatformLive: (Boolean) -> Unit,
    onOpenManageUsers: () -> Unit,
    onOpenListerQueue: () -> Unit,
    onOpenListingsAndSlots: () -> Unit,
    onOpenEvidenceLocker: () -> Unit,
    onOpenLiveSafetyTrace: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val inf = rememberInfiniteTransition(label = "sosPulse")
    val pulseScale by inf.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val isDark = bondIsDark()

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Text("BC", fontWeight = FontWeight.Black, fontSize = 20.sp, color = RoseAccent)
                    Text("Personal Admin", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = RoseAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .scale(pulseScale)
                            .minimumInteractiveComponentSize()
                            .border(1.dp, RoseAccent, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenLiveSafetyTrace)
                            .testTag("admin_sos_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(RoseAccent))
                            Text("2 SOS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = RoseAccent)
                        }
                    }
                    IconButton(onClick = onOpenEvidenceLocker, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = bondTextPrimary())
                    }
                }
            }

            // 2x2 KPI Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile("Total Users", "%,d".format(totalUsersCount), "+12%", EmeraldOnline, Modifier.weight(1f))
                AdminKpiTile("Active Listers", "$activeListersCount", "LIVE", RoseAccent, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile("Pending Approvals", "$pendingQueueCount", "QUEUE", AmberGold, Modifier.weight(1f))
                AdminKpiTile("Live Bookings", "$liveBookingsCount", if (platformBookingsLive) "ON" else "OFF", if (platformBookingsLive) EmeraldOnline else CoralDanger, Modifier.weight(1f))
            }

            // Active Safety Trace Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RoseAccent.copy(alpha = if (isDark) 0.14f else 0.08f))
                    .border(1.dp, RoseAccent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenLiveSafetyTrace)
                    .padding(14.dp)
                    .testTag("admin_track_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Active Safety Trace • Nisha", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("Cafe Aura, Agartala • Live GPS", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                    }
                    Surface(
                        color = RoseAccent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Track Now", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
            }

            Text(
                "CONTROL MODULES",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.SemiBold,
                color = bondTextSecondary(),
                modifier = Modifier.padding(top = 4.dp)
            )

            AdminModuleRow(Icons.Default.PersonOff, "Manage All Users & Bans", null, bondTextPrimary(), onOpenManageUsers, "admin_mod_users")
            AdminModuleRow(Icons.Default.Group, "Lister Approve / Reject Queue", "($pendingQueueCount)", AmberGold, onOpenListerQueue, "admin_mod_queue")
            AdminModuleRow(Icons.Default.Lock, "All Listings & Slot Locks", null, bondTextPrimary(), onOpenListingsAndSlots, "admin_mod_slots")
            AdminModuleRow(Icons.Default.Description, "Reports & Evidence Locker", "($reportsCount)", RoseAccent, onOpenEvidenceLocker, "admin_mod_evidence")

            // Platform Bookings Live toggle
            BondGlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Platform Bookings:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                        Text(
                            if (platformBookingsLive) "LIVE" else "PAUSED",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (platformBookingsLive) EmeraldOnline else CoralDanger
                        )
                    }
                    Switch(
                        checked = platformBookingsLive,
                        onCheckedChange = onTogglePlatformLive,
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldOnline, checkedThumbColor = Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminKpiTile(label: String, value: String, badge: String, badgeColor: Color, modifier: Modifier) {
    BondGlassCard(cornerRadius = 16.dp, modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = bondTextSecondary())
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                Surface(color = badgeColor.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                    Text(badge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = badgeColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
        }
    }
}

@Composable
private fun AdminModuleRow(
    icon: ImageVector,
    title: String,
    countBadge: String?,
    countColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    BondGlassCard(cornerRadius = 14.dp, onClick = onClick, modifier = Modifier.fillMaxWidth().testTag(tag)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(22.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!countBadge.isNullOrBlank()) {
                    Text(countBadge, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = countColor)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = bondTextSecondary())
            }
        }
    }
}

/**
 * 2. Lister Approve / Reject Queue (matches Screenshot 1 identically).
 */
@Composable
fun ListerQueueFullScreen(
    queue: List<ListerQueueItem>,
    onBack: () -> Unit,
    onUpdateStatus: (String, QueueItemStatus) -> Unit,
    onInspect: (ListerQueueItem) -> Unit
) {
    BackHandler { onBack() }
    var tab by remember { mutableStateOf("PENDING") }
    val pendingCnt = queue.count { it.status == QueueItemStatus.PENDING || it.status == QueueItemStatus.NEEDS_PROOF }
    val approvedCnt = queue.count { it.status == QueueItemStatus.APPROVED }
    val rejectedCnt = queue.count { it.status == QueueItemStatus.REJECTED }
    val filtered = remember(queue, tab) {
        when (tab) {
            "APPROVED" -> queue.filter { it.status == QueueItemStatus.APPROVED }
            "REJECTED" -> queue.filter { it.status == QueueItemStatus.REJECTED }
            else -> queue.filter { it.status == QueueItemStatus.PENDING || it.status == QueueItemStatus.NEEDS_PROOF }
        }
    }
    val selectedBg = if (bondIsDark()) Color.White else Color(0xFF09090B)
    val selectedFg = if (bondIsDark()) Color(0xFF09090B) else Color.White

    BondAmbientBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Lister Queue", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("BondChat Admin", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                    }
                    Surface(
                        color = AmberGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, AmberGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                    ) {
                        Text("$pendingCnt Pending", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AmberGold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PENDING" to "Pending ($pendingCnt)", "APPROVED" to "Approved ($approvedCnt)", "REJECTED" to "Rejected ($rejectedCnt)").forEach { (key, label) ->
                        val active = tab == key
                        Surface(
                            color = if (active) selectedBg else if (bondIsDark()) Color(0xFF141418) else Color(0xFFF4F4F5),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(1.dp, if (active) selectedBg else bondBorderColor(), RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .clickable { tab = key }
                        ) {
                            Text(label, color = if (active) selectedFg else bondTextPrimary(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { item ->
                BondStaggeredReveal(index = filtered.indexOf(item).coerceAtLeast(0)) {
                    BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                    BondAvatar(name = item.name, size = 44.dp)
                                    Column {
                                        Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                        Text("${item.rateLabel} • ${item.detailLine}", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                                    }
                                }
                                Surface(color = if (bondIsDark()) Color(0xFF1E1E24) else Color(0xFFF4F4F5), shape = RoundedCornerShape(50)) {
                                    Text(item.category, style = MaterialTheme.typography.labelSmall, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                            }
                            val badgeColor = when (item.status) {
                                QueueItemStatus.APPROVED -> EmeraldOnline
                                QueueItemStatus.REJECTED -> CoralDanger
                                QueueItemStatus.NEEDS_PROOF -> AmberGold
                                QueueItemStatus.PENDING -> if (item.proofBadge.contains("Needs")) AmberGold else EmeraldOnline
                            }
                            Surface(
                                color = badgeColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, badgeColor.copy(alpha = 0.55f), RoundedCornerShape(50))
                            ) {
                                Text(item.proofBadge, color = badgeColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (item.status != QueueItemStatus.APPROVED) {
                                    Button(
                                        onClick = { onUpdateStatus(item.id, QueueItemStatus.APPROVED) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.weight(1f).height(42.dp)
                                    ) {
                                        Text("Approve", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (item.status != QueueItemStatus.REJECTED) {
                                    Surface(
                                        color = Color.Transparent,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .border(1.dp, CoralDanger, RoundedCornerShape(50))
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onUpdateStatus(item.id, QueueItemStatus.REJECTED) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Reject", color = CoralDanger, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Surface(
                                    color = if (bondIsDark()) Color(0xFF1E1E24) else Color(0xFFF4F4F5),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .height(42.dp)
                                        .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onInspect(item) }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                        Text("Inspect", color = bondTextPrimary(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

/**
 * 3. Manage Users & Bans (matches Screenshot 2 identically).
 */
@Composable
fun ManageUsersFullScreen(
    users: List<AdminUserRecord>,
    onBack: () -> Unit,
    onUpdateUserStatus: (String, AdminUserStatus) -> Unit
) {
    BackHandler { onBack() }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }
    var manageTarget by remember { mutableStateOf<AdminUserRecord?>(null) }

    val filtered = remember(users, query, filter) {
        users.filter { u ->
            val matchQuery = query.isBlank() ||
                u.name.contains(query, ignoreCase = true) ||
                u.email.contains(query, ignoreCase = true) ||
                u.id.contains(query, ignoreCase = true)
            val matchFilter = when (filter) {
                "VERIFIED" -> u.verified
                "WARNED" -> u.status == AdminUserStatus.WARNED
                "BANNED" -> u.status == AdminUserStatus.BANNED
                else -> true
            }
            matchQuery && matchFilter
        }
    }
    val selectedBg = if (bondIsDark()) Color.White else Color(0xFF09090B)
    val selectedFg = if (bondIsDark()) Color(0xFF09090B) else Color.White

    BondAmbientBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Manage Users", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Surface(color = if (bondIsDark()) Color(0xFF1E1E24) else Color(0xFFF4F4F5), shape = RoundedCornerShape(50)) {
                                Text("${users.size}", style = MaterialTheme.typography.labelSmall, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                        Text("BONDCHAT", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp, color = bondTextSecondary())
                    }
                    Icon(Icons.Default.Tune, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.padding(12.dp))
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search name, email, phone or ID...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = bondOutlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("manage_users_search")
                )
            }

            item {
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val warnedCnt = users.count { it.status == AdminUserStatus.WARNED }
                    val bannedCnt = users.count { it.status == AdminUserStatus.BANNED }
                    listOf("ALL" to "All", "VERIFIED" to "Verified", "WARNED" to "Warned ($warnedCnt)", "BANNED" to "Banned ($bannedCnt)").forEach { (key, label) ->
                        val active = filter == key
                        Surface(
                            color = if (active) selectedBg else if (bondIsDark()) Color(0xFF141418) else Color(0xFFF4F4F5),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { filter = key }
                        ) {
                            Text(label, color = if (active) selectedFg else bondTextPrimary(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { user ->
                BondStaggeredReveal(index = filtered.indexOf(user).coerceAtLeast(0)) {
                    BondGlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                BondAvatar(name = user.name, size = 46.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(user.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Text("Trust: ${user.trustScore}/100 • ${user.badgeText}", style = MaterialTheme.typography.bodySmall, color = if (user.status == AdminUserStatus.BANNED) CoralDanger else bondTextSecondary())
                                    Text(user.email, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                val (pillBg, pillFg) = when (user.status) {
                                    AdminUserStatus.ACTIVE -> EmeraldOnline.copy(alpha = 0.14f) to EmeraldOnline
                                    AdminUserStatus.WARNED -> AmberGold.copy(alpha = 0.16f) to AmberGold
                                    AdminUserStatus.BANNED -> CoralDanger to Color.White
                                }
                                Surface(color = pillBg, shape = RoundedCornerShape(50)) {
                                    Text("• ${user.status.label}", color = pillFg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                                Surface(
                                    color = Color.Transparent,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .border(1.dp, if (user.status == AdminUserStatus.WARNED) CoralDanger else bondBorderColor(), RoundedCornerShape(50))
                                        .clip(RoundedCornerShape(50))
                                        .clickable { manageTarget = user }
                                ) {
                                    Text(
                                        when (user.status) {
                                            AdminUserStatus.WARNED -> "Suspend"
                                            AdminUserStatus.BANNED -> "Review"
                                            AdminUserStatus.ACTIVE -> "Manage"
                                        },
                                        color = if (user.status == AdminUserStatus.WARNED) CoralDanger else bondTextPrimary(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    manageTarget?.let { u ->
        AlertDialog(
            onDismissRequest = { manageTarget = null },
            title = { Text("Manage ${u.name}") },
            text = { Text("Current status: ${u.status.label} • Trust ${u.trustScore}/100 • Reports: ${u.reportsCount}") },
            confirmButton = {
                TextButton(onClick = {
                    val next = if (u.status == AdminUserStatus.BANNED) AdminUserStatus.ACTIVE else AdminUserStatus.BANNED
                    onUpdateUserStatus(u.id, next)
                    manageTarget = null
                }) {
                    Text(if (u.status == AdminUserStatus.BANNED) "Restore Active" else "Ban Account", color = if (u.status == AdminUserStatus.BANNED) EmeraldOnline else CoralDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onUpdateUserStatus(u.id, AdminUserStatus.WARNED)
                    manageTarget = null
                }) { Text("Warn User") }
            }
        )
    }
}

/**
 * 4. Evidence Locker / Case File (matches Screenshot 5 identically!).
 */
@Composable
fun EvidenceLockerFullScreen(
    caseFile: SafetyCaseFile = SafetyCaseFile(),
    onBack: () -> Unit,
    onFreezeAndBan: (String) -> Unit,
    onDismissCase: () -> Unit,
    onOpenLiveTrace: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var playingAudio by remember { mutableStateOf(false) }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Evidence Locker", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text("BondChat Admin • Case File", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                }
                Surface(color = RoseAccent, shape = RoundedCornerShape(50)) {
                    Text("Case #${caseFile.caseId}", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }

            // Incident summary card with crimson left bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (bondIsDark()) Color(0xFF141418) else Color(0xFFFAFAFB))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
            ) {
                Box(modifier = Modifier.width(4.dp).height(152.dp).background(RoseAccent))
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(18.dp))
                        Text("Incident Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    }
                    Text("Reported by: ${caseFile.reportedBy}", style = MaterialTheme.typography.bodySmall, color = bondTextPrimary())
                    Text("Against: ${caseFile.againstAccount}", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                    Text("Reason: ${caseFile.reason}", style = MaterialTheme.typography.bodySmall, color = bondTextPrimary())
                    Surface(color = RoseAccent, shape = RoundedCornerShape(50)) {
                        Text(caseFile.severity, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
            }

            Text("Locked Evidence (${caseFile.evidence.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())

            caseFile.evidence.forEachIndexed { idx, ev ->
                BondStaggeredReveal(index = idx) {
                    BondGlassCard(
                        cornerRadius = 14.dp,
                        onClick = {
                            if (ev.kind == "AUDIO") playingAudio = !playingAudio
                            else if (ev.kind == "GPS") onOpenLiveTrace()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (bondIsDark()) Color(0xFF1E1E24) else Color(0xFFF4F4F5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    when (ev.kind) {
                                        "AUDIO" -> if (playingAudio) Icons.Default.Pause else Icons.Default.PlayArrow
                                        "GPS" -> Icons.Default.LocationOn
                                        else -> Icons.Default.Lock
                                    },
                                    contentDescription = null,
                                    tint = if (ev.kind == "AUDIO" && playingAudio) RoseAccent else bondTextPrimary()
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(ev.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("${ev.timestampLabel} • ${ev.metaLabel}", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            }
                            Icon(Icons.Default.Lock, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Surface(
                color = AmberGold.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, AmberGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                    Text("Evidence encrypted & tamper-proof for legal review.", style = MaterialTheme.typography.bodySmall, color = AmberGold)
                }
            }

            Button(
                onClick = { onFreezeAndBan(caseFile.targetUserId) },
                colors = ButtonDefaults.buttonColors(containerColor = RoseAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("evidence_ban_button")
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Freeze & Permanently Ban User", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Surface(
                color = AmberGold.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .border(1.dp, AmberGold, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { dialNumber(context, "112") }
                    .testTag("evidence_escalate_112")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Escalate to Cyber / 112", color = AmberGold, fontWeight = FontWeight.Bold)
                }
            }

            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onDismissCase)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Dismiss Case", color = bondTextSecondary(), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * 5. Live Safety Trace Map Screen (matches Screenshot 7 identically!).
 */
@Composable
fun LiveSafetyTraceFullScreen(
    partnerName: String = "Rohan Sharma",
    bookingCode: String = "#BC-9024",
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val inf = rememberInfiniteTransition(label = "gpsPinPulse")
    val ringScale by inf.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ringScale"
    )
    val ringAlpha by inf.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ringAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D10))
    ) {
        // Stylized Monochrome Dark Street Map + Glowing Emerald Safety Route Trail
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val roadColor = Color(0xFF1D242B)
            // Grid roads
            for (i in 1..7) {
                val x = w * (i / 8f)
                drawLine(roadColor, Offset(x, 0f), Offset(x, h * 0.68f), strokeWidth = 10f)
            }
            for (j in 1..6) {
                val y = h * (j * 0.11f)
                drawLine(roadColor, Offset(0f, y), Offset(w, y), strokeWidth = 8f)
            }
            // Diagonal avenue
            drawLine(roadColor, Offset(0f, h * 0.42f), Offset(w, h * 0.22f), strokeWidth = 14f)

            val route = Path().apply {
                moveTo(w * 0.24f, h * 0.50f)
                lineTo(w * 0.27f, h * 0.38f)
                lineTo(w * 0.54f, h * 0.37f)
                lineTo(w * 0.66f, h * 0.27f)
            }
            // Soft outer glow trail
            drawPath(route, color = EmeraldOnline.copy(alpha = 0.35f), style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // Core crisp emerald route
            drawPath(route, color = EmeraldOnline, style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Start point dot
            drawCircle(EmeraldOnline, radius = 16f, center = Offset(w * 0.24f, h * 0.50f))
            drawCircle(Color.White, radius = 7f, center = Offset(w * 0.24f, h * 0.50f))

            // Pulsing live GPS destination pin
            val pinCenter = Offset(w * 0.66f, h * 0.27f)
            drawCircle(RoseAccent.copy(alpha = ringAlpha), radius = 48f * ringScale, center = pinCenter)
            drawCircle(EmeraldOnline, radius = 24f, center = pinCenter)
            drawCircle(RoseAccent, radius = 14f, center = pinCenter)
        }

        // Top overlay header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = Color(0xE6141418),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Column {
                            Text("Live Safety Trace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("BondChat", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))
                        }
                    }
                    Surface(
                        color = RoseAccent.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, RoseAccent, RoundedCornerShape(50))
                    ) {
                        Text("• GPS LIVE", color = RoseAccent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(color = Color(0xE6141418), shape = RoundedCornerShape(12.dp), modifier = Modifier.border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                        Text("Battery 82%", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Surface(color = Color(0xE6141418), shape = RoundedCornerShape(12.dp), modifier = Modifier.border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Text("Speed: Stationary", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Bottom Safety Card
        Surface(
            color = Color(0xFF121216),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BondAvatar(name = partnerName, size = 46.dp)
                        Column {
                            Text(partnerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("(Booking $bookingCode)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))
                        }
                    }
                    Surface(color = Color(0xFF1E1E24), shape = RoundedCornerShape(50)) {
                        Text("✓ Verified Trip", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
                Text("Check-in due in 18 mins • Shared with Admin & Trusted Circle", style = MaterialTheme.typography.bodySmall, color = EmeraldOnline)

                Button(
                    onClick = { dialNumber(context, "112") },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("trace_call_112")
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Call Emergency 112", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Surface(
                    color = EmeraldOnline.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, EmeraldOnline, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { dialNumber(context, "181") }
                        .testTag("trace_call_181")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Women Helpline 181", color = EmeraldOnline, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(
                    onClick = {
                        shareMapsText(
                            context,
                            "BondChat Live Safety Trace ($bookingCode) — Check in with me! Location: https://maps.google.com/?q=23.8315,91.2868"
                        )
                    },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFFA1A1AA), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Live Location", color = Color(0xFFA1A1AA))
                }
            }
        }
    }
}
