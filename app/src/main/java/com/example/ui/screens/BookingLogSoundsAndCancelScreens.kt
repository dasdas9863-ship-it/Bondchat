package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.BookingAudioHelper
import com.example.core.BookingPhase
import com.example.core.BookingSessionEngine
import com.example.core.BookingSessionState
import com.example.core.BookingSoundConfig
import com.example.data.model.CompanionBooking
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
fun BookingCancelledReleasedFullScreen(
    booking: CompanionBooking,
    sessionState: BookingSessionState,
    onBackToPanel: () -> Unit,
    onViewCalendar: () -> Unit
) {
    BackHandler { onBackToPanel() }
    val bookingCode = remember(booking.id) { BookingSessionEngine.formatBookingCode(booking.id) }
    val refund = if (sessionState.refundInr > 0) sessionState.refundInr else booking.totalInr
    val waitlist = sessionState.waitlistCount.coerceAtLeast(2)

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBackToPanel, modifier = Modifier.testTag("cancelled_close_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = bondTextPrimary())
                }
                Text("Slot Released", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Spacer(Modifier.size(48.dp))
            }

            // Unlock circle
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(CircleShape)
                    .border(2.dp, EmeraldOnline.copy(alpha = 0.45f), CircleShape)
                    .background(
                        Brush.radialGradient(listOf(EmeraldOnline.copy(alpha = 0.25f), VioletPrimary.copy(alpha = 0.12f)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = "Slot Unlocked", tint = EmeraldOnline, modifier = Modifier.size(56.dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Booking Cancelled", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text(
                    "Session $bookingCode was cancelled by ${sessionState.cancelledByName.ifBlank { booking.buyerName }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = bondTextSecondary(),
                    textAlign = TextAlign.Center
                )
            }

            // Slot unlocked green banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(EmeraldOnline.copy(alpha = 0.14f))
                    .border(1.dp, EmeraldOnline.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(28.dp))
                    Column {
                        Text(
                            "${booking.dateLabel} Slot Now Unlocked",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                        Text(
                            "Other users can now book this time slot again.",
                            style = MaterialTheme.typography.bodySmall,
                            color = bondTextSecondary()
                        )
                    }
                }
            }

            // Refund, Timer, Waitlist summary card
            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = bondTextSecondary())
                            Column {
                                Text("Refund Status", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                                Text("₹$refund to Wallet (Instant)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            }
                        }
                        Surface(
                            color = EmeraldOnline.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(50))
                        ) {
                            Text("Success", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                    HorizontalDivider(color = bondBorderColor())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = bondTextSecondary())
                        Column {
                            Text("Timer Cancelled", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            Text("Alarm disabled", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                        }
                    }
                    HorizontalDivider(color = bondBorderColor())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = EmeraldOnline)
                        Column {
                            Text("Waitlist Alert", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            Text("$waitlist interested users notified", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = EmeraldOnline)
                        }
                    }
                }
            }

            Button(
                onClick = onBackToPanel,
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("cancelled_back_panel_button")
            ) {
                Text("Back to Booking Panel", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bondSoftSurface(0.08f, 0.90f))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(18.dp))
                    .clickable(onClick = onViewCalendar)
                    .testTag("cancelled_view_calendar_button"),
                contentAlignment = Alignment.Center
            ) {
                Text("View Updated Calendar", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun BookingLogFullScreen(
    bookings: List<CompanionBooking>,
    sessions: Map<String, BookingSessionState>,
    onBack: () -> Unit,
    onOpenCalendar: () -> Unit,
    onSelectBooking: (CompanionBooking) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All Logs") }

    val filtered = remember(bookings, sessions, query, filter) {
        bookings.filter { b ->
            val phase = sessions[b.id]?.phase ?: when (b.status.uppercase()) {
                "COMPLETED" -> BookingPhase.COMPLETED
                "CANCELLED" -> BookingPhase.CANCELLED
                else -> BookingPhase.ACCEPTED
            }
            val matchesFilter = when (filter) {
                "Active" -> phase in setOf(BookingPhase.ACTIVE, BookingPhase.PENDING_ACCEPT, BookingPhase.ACCEPTED, BookingPhase.TIME_UP)
                "Completed" -> phase == BookingPhase.COMPLETED
                "Cancelled" -> phase in setOf(BookingPhase.CANCELLED, BookingPhase.DECLINED)
                else -> true
            }
            val q = query.trim()
            val matchesQuery = q.isBlank() ||
                b.buyerName.contains(q, true) ||
                b.sellerName.contains(q, true) ||
                b.dateLabel.contains(q, true) ||
                b.listingTitle.contains(q, true) ||
                BookingSessionEngine.formatBookingCode(b.id).contains(q, true)
            matchesFilter && matchesQuery
        }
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("booking_log_back")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondAccentText())
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Booking Log", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text("BondChat", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                }
                IconButton(onClick = onOpenCalendar, modifier = Modifier.testTag("booking_log_calendar")) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = "Calendar", tint = bondAccentText())
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search by name or slot...", color = bondTextSecondary()) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = bondAccentText()) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = bondSoftSurface(0.08f, 0.90f),
                    unfocusedContainerColor = bondSoftSurface(0.06f, 0.90f),
                    focusedBorderColor = VioletVibrant,
                    unfocusedBorderColor = bondBorderColor(),
                    focusedTextColor = bondTextPrimary(),
                    unfocusedTextColor = bondTextPrimary()
                ),
                modifier = Modifier.fillMaxWidth().testTag("booking_log_search")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All Logs", "Active", "Completed", "Cancelled").forEach { chip ->
                    val selected = filter == chip
                    Surface(
                        color = if (selected) VioletPrimary else bondSoftSurface(0.08f, 0.90f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, if (selected) VioletElectric else bondBorderColor(), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { filter = chip }
                            .testTag("booking_log_filter_${chip.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            chip,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else bondTextPrimary(),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No bookings match this filter yet.", color = bondTextSecondary(), style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { b ->
                        val session = sessions[b.id]
                        val phase = session?.phase ?: when (b.status.uppercase()) {
                            "COMPLETED" -> BookingPhase.COMPLETED
                            "CANCELLED" -> BookingPhase.CANCELLED
                            else -> BookingPhase.ACCEPTED
                        }
                        val badgeColor = when (phase) {
                            BookingPhase.ACTIVE -> VioletElectric
                            BookingPhase.TIME_UP -> CoralDanger
                            BookingPhase.PENDING_ACCEPT, BookingPhase.ACCEPTED -> CyanVerified
                            BookingPhase.COMPLETED -> EmeraldOnline
                            BookingPhase.CANCELLED, BookingPhase.DECLINED -> CoralDanger
                        }
                        val badgeLabel = when (phase) {
                            BookingPhase.ACTIVE -> "LIVE • LOCKED"
                            BookingPhase.PENDING_ACCEPT -> "PENDING OTP"
                            BookingPhase.ACCEPTED -> "UPCOMING"
                            BookingPhase.TIME_UP -> "TIME'S UP"
                            BookingPhase.COMPLETED -> "COMPLETED"
                            BookingPhase.CANCELLED -> "CANCELLED"
                            BookingPhase.DECLINED -> "DECLINED"
                        }
                        BondGlassCard(
                            cornerRadius = 18.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectBooking(b) }
                                .testTag("booking_log_card_${b.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        BookingSessionEngine.formatBookingCode(b.id),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = bondTextSecondary()
                                    )
                                    Surface(
                                        color = badgeColor.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                                    ) {
                                        Text(
                                            badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        AvatarCircle(name = b.buyerName.ifBlank { "U" }, sizeDp = 42, backgroundColor = VioletPrimary)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                "${b.buyerName.ifBlank { "User" }} booked ${b.sellerName.substringBefore(" ")}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = bondTextPrimary(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "${b.dateLabel} (${b.hours}h) • OTP: ${session?.startPin ?: BookingSessionEngine.extractPinFromBooking(b)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = bondTextSecondary(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("₹${b.totalInr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondAccentText())
                                        Icon(
                                            when (phase) {
                                                BookingPhase.COMPLETED -> Icons.Default.CheckCircle
                                                BookingPhase.CANCELLED, BookingPhase.DECLINED -> Icons.Default.RemoveCircleOutline
                                                else -> Icons.Default.Timer
                                            },
                                            contentDescription = null,
                                            tint = badgeColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Export CSV button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bondSoftSurface(0.08f, 0.90f))
                    .border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable {
                        val csv = BookingSessionEngine.formatBookingLogCsv(filtered, sessions)
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, "BondChat_Booking_Log.csv")
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(share, "Export Booking Log (CSV)"))
                    }
                    .testTag("booking_log_export_csv"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.FileUpload, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                    Text("Export Booking Log (CSV)", color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun BookingSoundsRingtonesFullScreen(
    config: BookingSoundConfig,
    onBack: () -> Unit,
    onSaveConfig: (BookingSoundConfig) -> Unit
) {
    BackHandler {
        BookingAudioHelper.stopAll()
        onBack()
    }
    val context = LocalContext.current
    var draft by remember(config) { mutableStateOf(config) }
    var playingTone by remember { mutableStateOf<String?>(null) }
    var triggerPickerFor by remember { mutableStateOf<String?>(null) }

    val customRingtonePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            val label = uri.lastPathSegment?.substringAfterLast('/')?.take(28) ?: "Custom Tone"
            val customKey = "Custom: $label"
            draft = draft.copy(
                customRingtoneUri = uri.toString(),
                customRingtoneName = label,
                endSessionRingtone = customKey
            )
            onSaveConfig(draft)
            BookingAudioHelper.playPreview(context, customKey, draft.alarmVolumePercent, uri.toString(), false)
            playingTone = customKey
        }
    }

    val ringtoneChoices = remember(draft.customRingtoneName) {
        buildList {
            addAll(BookingSessionEngine.DEFAULT_RINGTONES)
            if (draft.customRingtoneName.isNotBlank()) add("Custom: ${draft.customRingtoneName}")
        }
    }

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
                IconButton(onClick = {
                    BookingAudioHelper.stopAll()
                    onBack()
                }, modifier = Modifier.testTag("sounds_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondAccentText())
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sounds & Ringtones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text("BondChat", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                }
                IconButton(onClick = {
                    BookingAudioHelper.playPreview(
                        context,
                        draft.endSessionRingtone,
                        draft.alarmVolumePercent,
                        draft.customRingtoneUri,
                        draft.overrideSilentAndVibrate
                    )
                }) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Preview sound", tint = bondAccentText())
                }
            }

            Text("Booking & Timer Triggers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextSecondary())

            SoundTriggerRow(
                icon = Icons.Default.Notifications,
                title = "New Booking Alert",
                value = draft.newBookingAlert,
                onClick = { triggerPickerFor = "NEW" }
            )
            SoundTriggerRow(
                icon = Icons.Default.Timer,
                title = "5-Min Warning Chime",
                value = draft.warningChime5Min,
                onClick = { triggerPickerFor = "WARN" }
            )
            SoundTriggerRow(
                icon = Icons.Default.NotificationsActive,
                title = "Session Time's Up Alarm",
                value = draft.endSessionRingtone,
                onClick = { triggerPickerFor = "END" }
            )

            Text("Select End-Session Ringtone", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextSecondary())

            ringtoneChoices.forEach { tone ->
                val selected = draft.endSessionRingtone == tone
                val isPlaying = playingTone == tone
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) VioletPrimary.copy(alpha = 0.18f) else bondSoftSurface(0.06f, 0.90f))
                        .border(if (selected) 1.6.dp else 1.dp, if (selected) VioletVibrant else bondBorderColor(), RoundedCornerShape(16.dp))
                        .clickable {
                            draft = draft.copy(endSessionRingtone = tone)
                            onSaveConfig(draft)
                            if (isPlaying) {
                                BookingAudioHelper.stopAll()
                                playingTone = null
                            } else {
                                BookingAudioHelper.playPreview(context, tone, draft.alarmVolumePercent, draft.customRingtoneUri, false)
                                playingTone = tone
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("ringtone_option_${tone.lowercase().replace(" ", "_")}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(bondSoftSurface(0.12f, 0.95f))
                                .border(1.dp, bondBorderColor(), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Preview",
                                tint = bondTextPrimary(),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(tone, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = bondTextPrimary())
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (selected) VioletPrimary else Color.Transparent)
                            .border(1.5.dp, if (selected) VioletElectric else bondBorderColor(), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Custom Ringtone picker
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bondSoftSurface(0.05f, 0.88f))
                    .border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable { customRingtonePicker.launch(arrayOf("audio/*")) }
                    .padding(horizontal = 16.dp)
                    .testTag("upload_custom_ringtone_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = bondAccentText())
                    Text("Upload Custom Ringtone (MP3)", color = bondTextPrimary(), fontWeight = FontWeight.Medium)
                }
                Icon(Icons.Default.Add, contentDescription = null, tint = bondTextSecondary())
            }

            // Volume & Silent Override
            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Alarm Volume", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                        Text("${draft.alarmVolumePercent}%", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
                    }
                    Slider(
                        value = draft.alarmVolumePercent.toFloat(),
                        onValueChange = { draft = draft.copy(alarmVolumePercent = it.toInt()) },
                        onValueChangeFinished = { onSaveConfig(draft) },
                        valueRange = 20f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = VioletVibrant,
                            activeTrackColor = VioletPrimary
                        )
                    )
                    HorizontalDivider(color = bondBorderColor())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Override Silent Mode & Vibrate", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                            Text("Plays alarm sound even if phone is on silent", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        }
                        Switch(
                            checked = draft.overrideSilentAndVibrate,
                            onCheckedChange = {
                                draft = draft.copy(overrideSilentAndVibrate = it)
                                onSaveConfig(draft)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = VioletPrimary)
                        )
                    }
                }
            }
        }
    }

    triggerPickerFor?.let { kind ->
        val options = if (kind == "END") ringtoneChoices else BookingSessionEngine.BOOKING_ALERT_TONES
        AlertDialog(
            onDismissRequest = { triggerPickerFor = null },
            title = {
                Text(
                    when (kind) {
                        "NEW" -> "New Booking Alert Tone"
                        "WARN" -> "5-Min Warning Chime"
                        else -> "Session Time's Up Alarm"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { tone ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    draft = when (kind) {
                                        "NEW" -> draft.copy(newBookingAlert = tone)
                                        "WARN" -> draft.copy(warningChime5Min = tone)
                                        else -> draft.copy(endSessionRingtone = tone)
                                    }
                                    onSaveConfig(draft)
                                    BookingAudioHelper.playPreview(context, tone, draft.alarmVolumePercent, draft.customRingtoneUri, false)
                                    triggerPickerFor = null
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tone, style = MaterialTheme.typography.bodyMedium)
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = bondAccentText())
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { triggerPickerFor = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SoundTriggerRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bondSoftSurface(0.07f, 0.90f))
            .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = bondTextPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                color = VioletPrimary.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50)
            ) {
                Text(value, style = MaterialTheme.typography.labelSmall, color = bondAccentText(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = bondTextSecondary())
        }
    }
}
