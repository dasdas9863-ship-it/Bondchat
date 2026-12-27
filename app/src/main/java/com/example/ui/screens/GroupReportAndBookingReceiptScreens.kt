package com.example.ui.screens

import android.content.Intent
import android.provider.CalendarContract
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.ChatMediaManager
import com.example.data.model.CompanionBooking
import com.example.data.model.UserProfile
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.launch

// --- 1. BOOKING CONFIRMED RECEIPT SCREEN ---

@Composable
fun BookingConfirmedFullScreen(
    booking: CompanionBooking,
    onBack: () -> Unit,
    onMessageHost: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val bookingTag = remember(booking.id) {
        "#BC-${booking.id.takeLast(5).uppercase().ifBlank { "9824" }}"
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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
                    Icon(Icons.Default.Close, contentDescription = "Close receipt", tint = bondTextPrimary())
                }
                Text("Receipt", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                Spacer(Modifier.size(48.dp))
            }

            Box(
                modifier = Modifier
                    .size(94.dp)
                    .shadow(24.dp, CircleShape, ambientColor = EmeraldOnline)
                    .clip(CircleShape)
                    .background(EmeraldOnline.copy(alpha = 0.18f))
                    .border(2.5.dp, EmeraldOnline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(EmeraldOnline),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Confirmed", tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }

            Text("Booking Confirmed!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            Text(
                "Your companion meetup is locked in & protected",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Ticket Receipt Card
            Box(modifier = Modifier.fillMaxWidth()) {
                BondGlassCard(cornerRadius = 26.dp, glowAlpha = 0.35f, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BondAvatar(name = booking.sellerName, size = 54.dp, verified = false)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(booking.sellerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                }
                                Text(
                                    booking.listingTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        HorizontalDivider(color = bondBorderColor())

                        ReceiptRow("Booking ID", bookingTag)
                        ReceiptRow("Date & Time", booking.dateLabel)
                        ReceiptRow("Duration", "${booking.hours} Hours")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Payment Status", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Surface(color = EmeraldOnline.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                Text(
                                    "Paid via ${booking.paymentMethod}",
                                    color = EmeraldOnline,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = bondBorderColor())

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total Amount", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                                Text("Advance paid: ₹${booking.advancePaidInr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("₹${booking.totalInr}.00", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
                        .clickable {
                            val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                data = CalendarContract.Events.CONTENT_URI
                                putExtra(CalendarContract.Events.TITLE, "BondChat Meetup with ${booking.sellerName}")
                                putExtra(CalendarContract.Events.DESCRIPTION, "${booking.listingTitle} ($bookingTag) • ${booking.dateLabel}")
                            }
                            runCatching { context.startActivity(calIntent) }
                        }
                        .testTag("add_booking_calendar_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Calendar", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
                        .clickable {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "BondChat Booking Receipt $bookingTag\nHost: ${booking.sellerName}\n${booking.dateLabel} (${booking.hours} hrs)\nTotal: ₹${booking.totalInr} • Paid via ${booking.paymentMethod}"
                                )
                            }
                            runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share Booking Receipt")) }
                        }
                        .testTag("share_booking_receipt_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Receipt", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            BondGlowButton(
                text = "Message Host",
                leadingIcon = Icons.AutoMirrored.Filled.Chat,
                onClick = onMessageHost,
                modifier = Modifier.fillMaxWidth().testTag("receipt_message_host_button")
            )
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
    }
}

// --- 2. REPORT ACCOUNT SCREEN ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportAccountFullScreen(
    targetName: String,
    targetSubtitle: String,
    onBack: () -> Unit,
    onSubmitReport: (reason: String, details: String, alsoBlock: Boolean) -> Unit
) {
    BackHandler { onBack() }
    val reasons = listOf(
        "Fake Profile",
        "Harassment or Abuse",
        "Scam or Fake Payment",
        "Inappropriate Content",
        "Spam Messages",
        "Underage User"
    )
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var details by remember { mutableStateOf("") }
    var alsoBlock by remember { mutableStateOf(true) }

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
                Text("Report Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                TextButton(onClick = onBack) { Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }

            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BondAvatar(name = targetName, size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(targetName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text(targetSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = CoralDanger)
                }
            }

            Text("WHY ARE YOU REPORTING?", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                reasons.forEach { reason ->
                    val active = selectedReason == reason
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) CoralDanger.copy(alpha = 0.22f) else bondSoftSurface(0.07f, 0.88f))
                            .border(1.dp, if (active) CoralDanger else bondBorderColor(), RoundedCornerShape(50))
                            .clickable { selectedReason = reason }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(reason, color = bondTextPrimary(), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ADDITIONAL DETAILS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = details,
                    onValueChange = { if (it.length <= 500) details = it },
                    placeholder = { Text("Describe what happened (optional)...") },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("report_details_input")
                )
                Text(
                    "${details.length}/500",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.End)
                )
            }

            BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Also block this user", fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                        Text("Stop receiving messages or calls", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = alsoBlock, onCheckedChange = { alsoBlock = it })
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(16.dp, RoundedCornerShape(20.dp), ambientColor = CoralDanger)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(CoralDanger, RoseAccent, VioletPrimary)))
                    .clickable {
                        onSubmitReport(selectedReason, details.trim(), alsoBlock)
                        onBack()
                    }
                    .testTag("submit_report_full_button"),
                contentAlignment = Alignment.Center
            ) {
                Text("Submit Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// --- 3. NEW GROUP SCREEN ---

@Composable
fun NewGroupFullScreen(
    candidates: List<UserProfile>,
    onBack: () -> Unit,
    onCreateGroup: (title: String, selectedMembers: List<UserProfile>, groupPhotoUrl: String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mediaManager = remember { ChatMediaManager(scope) }

    var groupName by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var groupPhotoUrl by remember { mutableStateOf("") }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isUploadingPhoto = true
                val res = mediaManager.uploadFile(
                    context = context,
                    sourceUri = uri,
                    mediaType = "IMAGE",
                    chatId = "group_${System.currentTimeMillis()}",
                    folderOverride = "groupPhotos"
                )
                isUploadingPhoto = false
                res.onSuccess { groupPhotoUrl = it.mediaUrl }
            }
        }
    }

    val selectedMembers = remember(candidates, selectedIds) {
        candidates.filter { it.userId in selectedIds }
    }
    val filteredFriends = remember(candidates, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) candidates
        else candidates.filter { it.displayName.lowercase().contains(q) || it.city.lowercase().contains(q) }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("New Group", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text("${selectedIds.size} selected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onBack) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Group Photo + Name + Selected Chip Strip Card
            BondGlassCard(cornerRadius = 22.dp, glowAlpha = 0.25f, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clickable {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                                .testTag("new_group_photo_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = VioletVibrant,
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                    )
                                )
                            }
                            if (isUploadingPhoto) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = bondAccentText())
                            } else if (groupPhotoUrl.isNotBlank()) {
                                AsyncImage(
                                    model = groupPhotoUrl,
                                    contentDescription = "Group Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(58.dp).clip(CircleShape)
                                )
                            } else {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Pick group photo", tint = bondAccentText(), modifier = Modifier.size(24.dp))
                            }
                        }
                        OutlinedTextField(
                            value = groupName,
                            onValueChange = { groupName = it },
                            placeholder = { Text("Enter group name...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("new_group_name_input")
                        )
                    }

                    if (selectedMembers.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(selectedMembers, key = { it.userId }) { member ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(modifier = Modifier.size(52.dp)) {
                                        Box(modifier = Modifier.align(Alignment.BottomStart)) {
                                            BondAvatar(name = member.displayName, size = 46.dp)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .align(Alignment.TopEnd)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, bondBorderColor(), CircleShape)
                                                .clickable { selectedIds.remove(member.userId) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Remove ${member.displayName}", tint = bondTextPrimary(), modifier = Modifier.size(12.dp))
                                        }
                                    }
                                    Text(
                                        member.displayName.split(" ").first(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bondTextPrimary(),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search friends...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("new_group_search_input")
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredFriends, key = { it.userId }) { friend ->
                    val checked = friend.userId in selectedIds
                    val handle = "@${friend.displayName.lowercase().replace(" ", ".").take(16)}"
                    BondGlassCard(
                        cornerRadius = 18.dp,
                        onClick = {
                            if (checked) selectedIds.remove(friend.userId)
                            else selectedIds.add(friend.userId)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BondAvatar(name = friend.displayName, size = 46.dp, online = friend.onlineStatus == "Online")
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(friend.displayName, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                Text(handle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (checked) VioletPrimary else Color.Transparent)
                                    .border(1.5.dp, if (checked) VioletVibrant else bondBorderColor(), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (checked) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            BondGlowButton(
                text = if (selectedMembers.isEmpty()) "Select at least 1 friend" else "Create Group (${selectedMembers.size})",
                enabled = selectedMembers.isNotEmpty() && !isUploadingPhoto,
                onClick = {
                    onCreateGroup(groupName.trim().ifBlank { "Weekend Crew" }, selectedMembers, groupPhotoUrl)
                },
                modifier = Modifier.fillMaxWidth().testTag("create_group_confirm_button")
            )
        }
    }
}
