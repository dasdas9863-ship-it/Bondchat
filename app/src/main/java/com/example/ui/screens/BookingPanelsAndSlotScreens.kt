package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.BookingPhase
import com.example.core.BookingSessionEngine
import com.example.core.BookingSessionState
import com.example.core.BookingSoundConfig
import com.example.core.BookingTimeSlot
import com.example.data.model.CompanionBooking
import com.example.data.model.CompanionListing
import com.example.ui.components.BondStaggeredReveal
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.delay

@Composable
fun UserBookingPanelFullScreen(
    currentUserId: String,
    userBookings: List<CompanionBooking>,
    sessions: Map<String, BookingSessionState>,
    nowMs: Long,
    walletBalanceInr: Int,
    waitlistCount: Int,
    onBack: () -> Unit,
    onOpenOtp: (CompanionBooking) -> Unit,
    onOpenLiveTimer: (CompanionBooking) -> Unit,
    onOpenExtend: (CompanionBooking) -> Unit,
    onCancelBooking: (CompanionBooking) -> Unit,
    onOpenChatWithSeller: (CompanionBooking) -> Unit,
    onOpenBookingLog: () -> Unit,
    onOpenSounds: () -> Unit,
    onOpenWallet: () -> Unit,
    onSwitchToSellerPanel: () -> Unit
) {
    BackHandler { onBack() }
    var filterTab by remember { mutableStateOf("ACTIVE") }

    val activeBookings = remember(userBookings, sessions) {
        userBookings.filter { b ->
            val p = sessions[b.id]?.phase ?: when (b.status.uppercase()) {
                "COMPLETED" -> BookingPhase.COMPLETED
                "CANCELLED" -> BookingPhase.CANCELLED
                else -> BookingPhase.ACCEPTED
            }
            p in setOf(BookingPhase.PENDING_ACCEPT, BookingPhase.ACCEPTED, BookingPhase.ACTIVE, BookingPhase.TIME_UP)
        }
    }
    val pastBookings = remember(userBookings, sessions) {
        userBookings.filter { b ->
            val p = sessions[b.id]?.phase ?: when (b.status.uppercase()) {
                "COMPLETED" -> BookingPhase.COMPLETED
                "CANCELLED" -> BookingPhase.CANCELLED
                else -> BookingPhase.ACCEPTED
            }
            p in setOf(BookingPhase.COMPLETED, BookingPhase.CANCELLED, BookingPhase.DECLINED)
        }
    }
    val shown = if (filterTab == "ACTIVE") activeBookings else pastBookings
    val liveSession = activeBookings.firstOrNull { sessions[it.id]?.phase == BookingPhase.ACTIVE }
    val totalSpent = userBookings.filter { it.status != "CANCELLED" }.sumOf { it.totalInr }

    BondAmbientBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("user_panel_back")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondAccentText())
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("User Booking Panel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("Track OTP, Timer & Bookings", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                    }
                    Surface(
                        color = VioletPrimary.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onSwitchToSellerPanel)
                            .testTag("switch_to_seller_panel_button")
                    ) {
                        Text("Seller", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondAccentText(), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
            }

            // KPI row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanelKpiCard(Icons.Default.CalendarMonth, "Active", "${activeBookings.size}", Modifier.weight(1f))
                    PanelKpiCard(Icons.Default.AccountBalanceWallet, "Wallet", "₹$walletBalanceInr", Modifier.weight(1f), onClick = onOpenWallet)
                    PanelKpiCard(Icons.Default.NotificationsActive, "Waitlist", "$waitlistCount", Modifier.weight(1f))
                }
            }

            // Live session banner
            val liveSessionState = liveSession?.let { sessions[it.id] }
            if (liveSession != null && liveSessionState != null) {
                item {
                    val s = liveSessionState
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(VioletPrimary, VioletElectric)))
                            .clickable { onOpenLiveTimer(liveSession) }
                            .padding(16.dp)
                            .testTag("user_panel_live_timer_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("LIVE SESSION • LOCKED", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), fontWeight = FontWeight.Bold)
                                Text(
                                    "${liveSession.sellerName} • ${BookingSessionEngine.formatCountdown(s.remainingMs(nowMs))}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Icon(Icons.Default.Timer, contentDescription = "Open timer", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }

            // Tabs Active vs History
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(bondSoftSurface(0.08f, 0.90f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                        .padding(4.dp)
                ) {
                    listOf("ACTIVE" to "Active (${activeBookings.size})", "PAST" to "History (${pastBookings.size})").forEach { (key, label) ->
                        val selected = filterTab == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) VioletPrimary else Color.Transparent)
                                .clickable { filterTab = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else bondTextSecondary())
                        }
                    }
                }
            }

            if (shown.isEmpty()) {
                item {
                    BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(34.dp))
                            Text(
                                if (filterTab == "ACTIVE") "No active bookings right now" else "No past bookings yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = bondTextPrimary()
                            )
                            Text("Total spent: ₹$totalSpent • Book any listing in Rent Hub to get your Start OTP & live timer.", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary(), textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(shown, key = { it.id }) { booking ->
                    val s = sessions[booking.id] ?: BookingSessionState(
                        bookingId = booking.id,
                        startPin = BookingSessionEngine.extractPinFromBooking(booking),
                        phase = when (booking.status.uppercase()) {
                            "COMPLETED" -> BookingPhase.COMPLETED
                            "CANCELLED" -> BookingPhase.CANCELLED
                            else -> BookingPhase.ACCEPTED
                        },
                        durationMinutes = booking.hours.coerceAtLeast(1) * 60
                    )
                    BookingPanelCard(
                        booking = booking,
                        sessionState = s,
                        isSellerView = false,
                        nowMs = nowMs,
                        onOpenOtp = { onOpenOtp(booking) },
                        onOpenLiveTimer = { onOpenLiveTimer(booking) },
                        onOpenExtend = { onOpenExtend(booking) },
                        onCancel = { onCancelBooking(booking) },
                        onChat = { onOpenChatWithSeller(booking) },
                        onReviewAlert = {}
                    )
                }
            }

            // Quick utility cards
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanelUtilityTile(Icons.Default.History, "Booking Log", "Export CSV", onOpenBookingLog, Modifier.weight(1f).testTag("user_panel_log_button"))
                    PanelUtilityTile(Icons.Default.VolumeUp, "Sounds & Alarm", "Ringtones", onOpenSounds, Modifier.weight(1f).testTag("user_panel_sounds_button"))
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SellerListerPanelFullScreen(
    sellerName: String,
    isLive: Boolean,
    hostedListings: List<CompanionListing>,
    sellerBookings: List<CompanionBooking>,
    sessions: Map<String, BookingSessionState>,
    soundConfig: BookingSoundConfig,
    nowMs: Long,
    onBack: () -> Unit,
    onToggleLive: (Boolean) -> Unit,
    onOpenIncomingAlert: (CompanionBooking) -> Unit,
    onOpenOtpVerifier: (CompanionBooking) -> Unit,
    onOpenLiveTimer: (CompanionBooking) -> Unit,
    onOpenExtend: (CompanionBooking) -> Unit,
    onCancelBooking: (CompanionBooking) -> Unit,
    onChatBuyer: (CompanionBooking) -> Unit,
    onCreateListing: () -> Unit,
    onToggleListingActive: (String, Boolean) -> Unit,
    onOpenBookingLog: () -> Unit,
    onOpenSounds: () -> Unit,
    onOpenApplyLister: () -> Unit = {},
    onOpenAdminApproval: () -> Unit = {},
    onSwitchToUserPanel: () -> Unit
) {
    BackHandler { onBack() }
    var section by remember { mutableStateOf("BOOKINGS") }

    val pendingIncoming = remember(sellerBookings, sessions) {
        sellerBookings.filter { b ->
            b.status == "CONFIRMED" && sessions[b.id]?.phase == BookingPhase.PENDING_ACCEPT
        }
    }
    val activeOrUpcoming = remember(sellerBookings, sessions) {
        sellerBookings.filter { b ->
            val p = sessions[b.id]?.phase ?: when (b.status.uppercase()) {
                "COMPLETED" -> BookingPhase.COMPLETED
                "CANCELLED" -> BookingPhase.CANCELLED
                else -> BookingPhase.ACCEPTED
            }
            p in setOf(BookingPhase.ACCEPTED, BookingPhase.ACTIVE, BookingPhase.TIME_UP, BookingPhase.PENDING_ACCEPT)
        }
    }
    val earnedTotal = remember(sellerBookings) {
        sellerBookings.filter { it.status != "CANCELLED" }.sumOf { it.totalInr }
    }
    val nextSlot = activeOrUpcoming.firstOrNull()?.dateLabel?.substringAfter(", ")?.take(10) ?: "Open"

    BondAmbientBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("seller_panel_back")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondAccentText())
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Seller / Lister Panel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("$sellerName • BondChat Host", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                    }
                    Surface(
                        color = if (isLive) EmeraldOnline.copy(alpha = 0.16f) else bondSoftSurface(0.10f, 0.90f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, if (isLive) EmeraldOnline else bondBorderColor(), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { onToggleLive(!isLive) }
                            .testTag("seller_live_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(if (isLive) EmeraldOnline else CoralDanger))
                            Text(if (isLive) "Live" else "Off", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (isLive) EmeraldOnline else bondTextSecondary())
                        }
                    }
                }
            }

            // KPI row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanelKpiCard(Icons.Default.CalendarMonth, "Bookings", "${activeOrUpcoming.size}", Modifier.weight(1f))
                    PanelKpiCard(Icons.Default.AccountBalanceWallet, "Earned", "₹$earnedTotal", Modifier.weight(1f))
                    PanelKpiCard(Icons.Default.Schedule, "Next", nextSlot, Modifier.weight(1f))
                }
            }

            // Incoming booking alert highlight
            if (pendingIncoming.isNotEmpty()) {
                item {
                    val alertBooking = pendingIncoming.first()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(VioletPrimary, RoseAccent)))
                            .clickable { onOpenIncomingAlert(alertBooking) }
                            .padding(16.dp)
                            .testTag("seller_incoming_alert_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                                Column {
                                    Text("INCOMING BOOKING (${pendingIncoming.size})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("${alertBooking.buyerName} • ${alertBooking.dateLabel}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Text("Review →", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Switcher: Bookings | My Listings | User View
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(bondSoftSurface(0.08f, 0.90f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                        .padding(4.dp)
                ) {
                    listOf("BOOKINGS" to "Bookings", "LISTINGS" to "My Listings (${hostedListings.size})").forEach { (key, label) ->
                        val selected = section == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) VioletPrimary else Color.Transparent)
                                .clickable { section = key }
                                .testTag("seller_tab_${key.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else bondTextSecondary())
                        }
                    }
                }
            }

            if (section == "BOOKINGS") {
                if (activeOrUpcoming.isEmpty()) {
                    item {
                        BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(34.dp))
                                Text("No active seller bookings yet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("Keep your status Live and publish listings so users can book you with instant OTP & timer protection.", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary(), textAlign = TextAlign.Center)
                                Text(
                                    "Switch to User Panel",
                                    color = bondAccentText(),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onSwitchToUserPanel).padding(6.dp)
                                )
                            }
                        }
                    }
                } else {
                    items(activeOrUpcoming, key = { it.id }) { booking ->
                        val s = sessions[booking.id] ?: BookingSessionState(
                            bookingId = booking.id,
                            startPin = BookingSessionEngine.extractPinFromBooking(booking),
                            phase = BookingPhase.ACCEPTED,
                            durationMinutes = booking.hours.coerceAtLeast(1) * 60
                        )
                        BondStaggeredReveal(index = activeOrUpcoming.indexOf(booking).coerceAtLeast(0)) {
                            BookingPanelCard(
                                booking = booking,
                                sessionState = s,
                                isSellerView = true,
                                nowMs = nowMs,
                                onOpenOtp = { onOpenOtpVerifier(booking) },
                                onOpenLiveTimer = { onOpenLiveTimer(booking) },
                                onOpenExtend = { onOpenExtend(booking) },
                                onCancel = { onCancelBooking(booking) },
                                onChat = { onChatBuyer(booking) },
                                onReviewAlert = { onOpenIncomingAlert(booking) }
                            )
                        }
                    }
                }
            } else {
                item {
                    Button(
                        onClick = onCreateListing,
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("seller_add_listing_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Add New Listing", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                items(hostedListings, key = { it.id }) { listing ->
                    BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(listing.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${listing.category} • ${listing.city} • ₹${listing.hourlyRateInr}/hr", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            }
                            Switch(
                                checked = listing.active,
                                onCheckedChange = { onToggleListingActive(listing.id, it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldOnline)
                            )
                        }
                    }
                }
            }

            // Verified Lister KYC & Admin Approval quick actions
            item {
                BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onOpenApplyLister,
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("seller_apply_kyc_button")
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Apply KYC", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Button(
                            onClick = onOpenAdminApproval,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("seller_admin_approval_button")
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Approval", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }

            // Sounds & Log cards
            item {
                BondGlassCard(
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenSounds)
                        .testTag("seller_sounds_row")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = bondAccentText())
                            Column {
                                Text("Booking Sound & Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("End Ringtone: ${soundConfig.endSessionRingtone}", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = bondTextSecondary())
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PanelUtilityTile(Icons.Default.History, "Booking Log", "All History & CSV", onOpenBookingLog, Modifier.weight(1f))
                    PanelUtilityTile(Icons.Default.PersonSwitchIconFallback, "User Panel", "My Bookings", onSwitchToUserPanel, Modifier.weight(1f))
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private val Icons.Filled.PersonSwitchIconFallback
    get() = Icons.Default.Timer

@Composable
private fun PanelKpiCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    BondGlassCard(
        cornerRadius = 16.dp,
        modifier = modifier.let { if (onClick != null) it.clickable(onClick = onClick) else it }
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
            }
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PanelUtilityTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BondGlassCard(
        cornerRadius = 16.dp,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
            }
        }
    }
}

@Composable
private fun BookingPanelCard(
    booking: CompanionBooking,
    sessionState: BookingSessionState,
    isSellerView: Boolean,
    nowMs: Long,
    onOpenOtp: () -> Unit,
    onOpenLiveTimer: () -> Unit,
    onOpenExtend: () -> Unit,
    onCancel: () -> Unit,
    onChat: () -> Unit,
    onReviewAlert: () -> Unit
) {
    val phase = sessionState.phase
    val chipColor = when (phase) {
        BookingPhase.PENDING_ACCEPT -> AmberGold
        BookingPhase.ACCEPTED -> CyanVerified
        BookingPhase.ACTIVE -> VioletElectric
        BookingPhase.TIME_UP -> CoralDanger
        BookingPhase.COMPLETED -> EmeraldOnline
        BookingPhase.CANCELLED, BookingPhase.DECLINED -> CoralDanger
    }

    BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    AvatarCircle(
                        name = if (isSellerView) booking.buyerName else booking.sellerName,
                        sizeDp = 44,
                        backgroundColor = if (isSellerView) VioletPrimary else RoseAccent
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            if (isSellerView) booking.buyerName.ifBlank { "Buyer" } else booking.sellerName.ifBlank { "Host" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                        Surface(
                            color = chipColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, chipColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "${phase.label} • ${booking.hours} HRS",
                                style = MaterialTheme.typography.labelSmall,
                                color = chipColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text("₹${booking.totalInr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondAccentText())
            }

            Text(
                "${BookingSessionEngine.formatBookingCode(booking.id)} • Slot: ${booking.dateLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = bondTextSecondary()
            )

            // User OTP badge (visible clearly so User shares with Lister)
            if (!isSellerView && phase in setOf(BookingPhase.PENDING_ACCEPT, BookingPhase.ACCEPTED)) {
                Surface(
                    color = VioletPrimary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Pin, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                            Text("Start OTP (Share with Lister):", style = MaterialTheme.typography.labelSmall, color = bondTextPrimary())
                        }
                        Text(sessionState.startPin, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = bondAccentText())
                    }
                }
            }

            if (phase == BookingPhase.ACTIVE) {
                Surface(
                    color = EmeraldOnline.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "⏱ Live Countdown: ${BookingSessionEngine.formatCountdown(sessionState.remainingMs(nowMs))} remaining",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldOnline,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Action Buttons row
            if (phase in setOf(BookingPhase.PENDING_ACCEPT, BookingPhase.ACCEPTED, BookingPhase.ACTIVE, BookingPhase.TIME_UP)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when {
                        isSellerView && phase == BookingPhase.PENDING_ACCEPT -> {
                            Button(
                                onClick = onReviewAlert,
                                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text("Review Request", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        phase == BookingPhase.ACTIVE -> {
                            Button(
                                onClick = onOpenLiveTimer,
                                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text("Live Timer", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                color = bondSoftSurface(0.10f, 0.90f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenExtend)
                            ) {
                                Text("+Extend", style = MaterialTheme.typography.labelMedium, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                            }
                        }
                        else -> {
                            Button(
                                onClick = onOpenOtp,
                                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text(
                                    if (isSellerView) "Verify OTP & Start" else "Meet & Start Timer",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    IconButton(onClick = onChat) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat", tint = bondAccentText())
                    }
                    Text(
                        "Cancel",
                        style = MaterialTheme.typography.labelMedium,
                        color = CoralDanger,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onCancel)
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SlotLockBookingFullScreen(
    listing: CompanionListing,
    allBookings: List<CompanionBooking>,
    sessions: Map<String, BookingSessionState>,
    waitlistKeys: Set<String>,
    onBack: () -> Unit,
    onToggleWaitlist: (String) -> Unit,
    onBookSlot: (BookingTimeSlot) -> Unit
) {
    BackHandler { onBack() }
    var selectedDayOffset by remember { mutableIntStateOf(0) }
    val slots = remember(selectedDayOffset, listing.sellerId, allBookings, sessions) {
        BookingSessionEngine.buildSlotsForDate(selectedDayOffset, listing.sellerId, allBookings, sessions)
    }
    var selectedSlotId by remember(slots) {
        mutableStateOf(slots.firstOrNull { !it.isPassed && !it.isLocked }?.id ?: "")
    }
    val selectedSlot = slots.firstOrNull { it.id == selectedSlotId }
    val lockedSlot = slots.firstOrNull { it.isLocked }
    val isCurrentlyBusy = lockedSlot != null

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("slot_lock_back")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondAccentText())
                }
                Text(
                    "Book ${listing.sellerName.substringBefore(" ")}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )
                Surface(
                    color = (if (isCurrentlyBusy) CoralDanger else EmeraldOnline).copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, if (isCurrentlyBusy) CoralDanger else EmeraldOnline, RoundedCornerShape(50))
                ) {
                    Text(
                        if (isCurrentlyBusy) "Busy" else "Available",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrentlyBusy) CoralDanger else EmeraldOnline,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Host Card
            BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        AvatarCircle(name = listing.sellerName, sizeDp = 46, backgroundColor = RoseAccent)
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(listing.sellerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                if (listing.verified) Icon(Icons.Default.Verified, contentDescription = "Plus", tint = CyanVerified, modifier = Modifier.size(16.dp))
                            }
                            Text("₹${listing.hourlyRateInr}/hr • ${listing.city}", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        }
                    }
                    Surface(
                        color = bondSoftSurface(0.09f, 0.90f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${listing.rating}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            if (lockedSlot != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CoralDanger.copy(alpha = 0.14f))
                        .border(1.dp, CoralDanger.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(20.dp))
                        Column {
                            Text("Slot Locked: ${lockedSlot.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = CoralDanger)
                            Text("No double bookings allowed until session ends or cancels.", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        }
                    }
                }
            }

            Text("Select Date", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (0..4).forEach { offset ->
                    val label = BookingSessionEngine.formatDateChip(offset)
                    val selected = selectedDayOffset == offset
                    Surface(
                        color = if (selected) VioletPrimary else bondSoftSurface(0.08f, 0.90f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, if (selected) VioletElectric else bondBorderColor(), RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedDayOffset = offset }
                            .testTag("slot_date_$offset")
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else bondTextPrimary(), modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                    }
                }
            }

            Text("Available Time Slots", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())

            slots.forEach { slot ->
                val isSelected = selectedSlot?.id == slot.id && !slot.isPassed && !slot.isLocked
                val bgColor = when {
                    slot.isLocked -> CoralDanger.copy(alpha = 0.14f)
                    isSelected -> VioletPrimary.copy(alpha = 0.20f)
                    else -> bondSoftSurface(0.06f, 0.90f)
                }
                val bColor = when {
                    slot.isLocked -> CoralDanger.copy(alpha = 0.55f)
                    isSelected -> VioletVibrant
                    else -> bondBorderColor()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .border(if (isSelected || slot.isLocked) 1.6.dp else 1.dp, bColor, RoundedCornerShape(16.dp))
                        .clickable(enabled = !slot.isPassed && !slot.isLocked) { selectedSlotId = slot.id }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("slot_item_${slot.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        if (slot.isLocked) Icon(Icons.Default.Lock, contentDescription = "Locked", tint = CoralDanger, modifier = Modifier.size(18.dp))
                        Column {
                            Text(
                                slot.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (slot.isPassed) bondTextSecondary().copy(alpha = 0.55f) else bondTextPrimary()
                            )
                            if (slot.isLocked) {
                                Text(slot.lockedDetail, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            }
                        }
                    }
                    Surface(
                        color = when {
                            slot.isLocked -> CoralDanger.copy(alpha = 0.22f)
                            slot.isPassed -> bondSoftSurface(0.10f, 0.90f)
                            else -> VioletPrimary.copy(alpha = 0.20f)
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = when {
                                slot.isLocked -> "BOOKED & LOCKED"
                                slot.isPassed -> "Passed"
                                else -> "Available"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                slot.isLocked -> CoralDanger
                                slot.isPassed -> bondTextSecondary()
                                else -> bondAccentText()
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (lockedSlot != null) {
                val waitlistKey = "${listing.sellerId}_${lockedSlot.dateLabel}"
                val inWaitlist = waitlistKey in waitlistKeys
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (inWaitlist) EmeraldOnline.copy(alpha = 0.14f) else CoralDanger.copy(alpha = 0.12f))
                        .border(1.dp, if (inWaitlist) EmeraldOnline else CoralDanger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .clickable { onToggleWaitlist(waitlistKey) }
                        .testTag("slot_waitlist_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = if (inWaitlist) EmeraldOnline else CoralDanger, modifier = Modifier.size(18.dp))
                        Text(
                            if (inWaitlist) "Waitlist Alert Active ✓" else "Notify Me If ${lockedSlot.label.substringBefore(" –")} Cancels",
                            color = if (inWaitlist) EmeraldOnline else bondTextPrimary(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Button(
                onClick = { selectedSlot?.let(onBookSlot) },
                enabled = selectedSlot != null,
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("slot_book_cta_button")
            ) {
                Text(
                    if (selectedSlot != null) {
                        "Book ${selectedSlot.label.substringBefore(" –")} Slot • ₹${listing.hourlyRateInr}"
                    } else {
                        "Select an Available Slot"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "Secure booking via BondChat • 4-Digit Meetup OTP & 100% refund on timely cancel",
                style = MaterialTheme.typography.labelSmall,
                color = bondTextSecondary(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun IncomingBookingAlertFullScreen(
    booking: CompanionBooking,
    soundConfig: BookingSoundConfig,
    isBuyerPlusVerified: Boolean,
    onAcceptAndLock: () -> Unit,
    onDecline: () -> Unit
) {
    BackHandler { onDecline() }
    var secondsLeft by remember(booking.id) { mutableIntStateOf(60) }
    LaunchedEffect(booking.id) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }
    val pulse = rememberInfiniteTransition(label = "incomingPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ringScale"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(40.dp).scale(ringScale).clip(CircleShape).background(VioletPrimary.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
                }
                Surface(
                    color = bondSoftSurface(0.10f, 0.90f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                ) {
                    Text("INCOMING BOOKING ALERT", style = MaterialTheme.typography.labelSmall, color = bondAccentText(), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .border(2.dp, VioletVibrant.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AvatarCircle(name = booking.buyerName.ifBlank { "Member" }, sizeDp = 98, backgroundColor = VioletPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(booking.buyerName.ifBlank { "Member" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    if (isBuyerPlusVerified) Icon(Icons.Default.Verified, contentDescription = "Premium", tint = CyanVerified, modifier = Modifier.size(18.dp))
                }
                Text(
                    "${booking.buyerName.substringBefore(" ")} Booked You!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary(),
                    textAlign = TextAlign.Center
                )
                Text("Respond before the temporary slot hold expires", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())

                BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AlertDetailRow(Icons.Default.CalendarMonth, "Date & Slot", booking.dateLabel, bondTextPrimary())
                        AlertDetailRow(Icons.Default.HourglassTop, "Duration", "${booking.hours} Hours", bondTextPrimary())
                        AlertDetailRow(Icons.Default.LocationOn, "Service", booking.listingTitle.ifBlank { "Companion Meetup" }, bondTextPrimary())
                        AlertDetailRow(Icons.Default.Shield, "Payout", "₹${booking.totalInr} (Escrow Paid)", EmeraldOnline)
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Auto-expires in 00:${secondsLeft.toString().padStart(2, '0')} • Slot held temporarily",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberGold
                )
                LinearProgressIndicator(
                    progress = { (secondsLeft / 60f).coerceIn(0f, 1f) },
                    color = AmberGold,
                    trackColor = bondBorderColor(),
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldOnline, VioletPrimary)))
                        .clickable(onClick = onAcceptAndLock)
                        .testTag("incoming_accept_lock_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("Accept & Lock Slot", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CoralDanger.copy(alpha = 0.16f))
                        .border(1.dp, CoralDanger.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .clickable(onClick = onDecline)
                        .testTag("incoming_decline_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Decline", color = CoralDanger, fontWeight = FontWeight.SemiBold)
                }
                Surface(
                    color = bondSoftSurface(0.08f, 0.90f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                        Text("Playing: ${soundConfig.newBookingAlert} Alert", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
        }
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
