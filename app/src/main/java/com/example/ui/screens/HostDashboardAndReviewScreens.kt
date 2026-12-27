package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanionBooking
import com.example.data.model.CompanionListing
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
fun WithdrawEarningsFullScreen(
    walletBalanceInr: Int,
    defaultUpiId: String,
    bankLast4: String,
    onBack: () -> Unit,
    onConfirmWithdraw: (Int, String, String, String?) -> Unit
) {
    BackHandler { onBack() }

    val initialAmount = walletBalanceInr.coerceAtMost(1000).coerceAtLeast(if (walletBalanceInr > 0) 100 else 0)
    var amountText by remember(walletBalanceInr) { mutableStateOf(initialAmount.toString()) }
    var method by remember { mutableStateOf("UPI") }
    var upiInput by remember(defaultUpiId) { mutableStateOf(defaultUpiId.ifBlank { "bond@upi" }) }
    var bankLast4Input by remember(bankLast4) { mutableStateOf(bankLast4.ifBlank { "4821" }) }
    var showEditDest by remember { mutableStateOf(false) }
    var showFeeInfo by remember { mutableStateOf(false) }

    val numericAmount = (amountText.toIntOrNull() ?: 0).coerceIn(0, walletBalanceInr)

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
            // Top bar: < | Withdraw Earnings | (i)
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
                        .testTag("withdraw_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Withdraw Earnings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable { showFeeInfo = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Withdrawal Info", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                }
            }

            // Gradient Balance Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = VioletVibrant)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF27272A), Color(0xFF18181B), Color(0xFF09090B))))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Withdrawable Balance", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                    Text("₹$walletBalanceInr.00", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "All earnings up to date",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Enter Amount Glass Card + Quick Chips
            BondGlassCard(cornerRadius = 24.dp, glowAlpha = 0.35f, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Enter Amount", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit).take(6) },
                        prefix = { Text("₹ ", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = bondTextPrimary()) },
                        textStyle = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, color = bondTextPrimary()),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = bondSoftSurface(0.05f, 0.88f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
                            focusedBorderColor = VioletVibrant,
                            unfocusedBorderColor = bondBorderColor()
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            500 to "₹500",
                            1000 to "₹1,000",
                            2000 to "₹2,000",
                            walletBalanceInr to "All"
                        )
                        presets.forEach { (valInr, lbl) ->
                            val isSelected = numericAmount == valInr && valInr > 0
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .shadow(10.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                                                .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                        } else {
                                            Modifier
                                                .background(bondSoftSurface(0.08f, 0.88f))
                                                .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                        }
                                    )
                                    .clickable(enabled = walletBalanceInr > 0) {
                                        amountText = valInr.coerceAtMost(walletBalanceInr).toString()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = bondTextPrimary()
                                )
                            }
                        }
                    }
                }
            }

            // Transfer To Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Transfer To", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                TextButton(onClick = { showEditDest = !showEditDest }) {
                    Text(if (showEditDest) "Done" else "Edit Details", color = bondAccentText())
                }
            }

            // Option 1: UPI ID
            val upiSelected = method == "UPI"
            BondGlassCard(
                cornerRadius = 20.dp,
                onClick = { method = "UPI" },
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (upiSelected) Modifier.border(1.5.dp, VioletVibrant, RoundedCornerShape(20.dp)) else Modifier)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (upiSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (upiSelected) VioletVibrant else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("UPI ID • $upiInput", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Surface(
                            color = EmeraldOnline.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Instant",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldOnline,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text("UPI", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = bondAccentText())
                }
            }

            // Option 2: Bank Account
            val bankSelected = method == "BANK"
            BondGlassCard(
                cornerRadius = 20.dp,
                onClick = { method = "BANK" },
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (bankSelected) Modifier.border(1.5.dp, VioletVibrant, RoundedCornerShape(20.dp)) else Modifier)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (bankSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (bankSelected) VioletVibrant else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Bank Account •••• $bankLast4Input", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("1-2 business days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color.White.copy(alpha = 0.72f))
                }
            }

            if (showEditDest) {
                if (method == "UPI") {
                    OutlinedTextField(
                        value = upiInput,
                        onValueChange = { upiInput = it },
                        label = { Text("UPI ID (e.g. name@okicici)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = bankLast4Input,
                        onValueChange = { bankLast4Input = it.filter(Char::isDigit).take(4) },
                        label = { Text("Linked Bank Account Last 4 Digits") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Zero withdrawal fee • Secure payout",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            BondGlowButton(
                text = "Withdraw ₹$numericAmount Now",
                enabled = numericAmount > 0,
                onClick = {
                    val dest = if (method == "UPI") upiInput.ifBlank { "bond@upi" } else "•••• ${bankLast4Input.ifBlank { "4821" }}"
                    onConfirmWithdraw(
                        numericAmount,
                        method,
                        dest,
                        if (method == "BANK") bankLast4Input.ifBlank { "4821" } else null
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("withdraw_confirm_now_button")
            )
        }
    }

    if (showFeeInfo) {
        AlertDialog(
            onDismissRequest = { showFeeInfo = false },
            title = { Text("Zero-Fee Payouts") },
            text = { Text("UPI withdrawals settle instantly 24/7 with zero platform payout fees. Bank transfers take 1–2 business days via IMPS/NEFT.") },
            confirmButton = { TextButton(onClick = { showFeeInfo = false }) { Text("Got it") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HostListingsDashboardFullScreen(
    hostedListings: List<CompanionListing>,
    bookings: List<CompanionBooking>,
    currentUserId: String,
    onBack: () -> Unit,
    onCreateNew: () -> Unit,
    onEditListing: (CompanionListing) -> Unit,
    onToggleListingActive: (String, Boolean) -> Unit,
    onUpdateAvailability: (CompanionListing, String) -> Unit,
    onOpenAvailabilityCalendar: () -> Unit = {},
    onOpenRentalInquiries: () -> Unit = {},
    onOpenAnalytics: () -> Unit = {}
) {
    BackHandler { onBack() }

    var availabilityTarget by remember { mutableStateOf<CompanionListing?>(null) }

    val sellerBookings = remember(bookings, currentUserId) {
        bookings.filter { it.sellerId == currentUserId && it.status != "CANCELLED" }
    }
    val totalEarnings = remember(sellerBookings) {
        sellerBookings.sumOf { it.totalInr }
    }
    val avgRating = remember(hostedListings) {
        if (hostedListings.isEmpty()) "4.9"
        else "%.1f".format(hostedListings.map { it.rating }.average())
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
                // Top bar: < | My Listings / Host Dashboard | + New
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .clickable(onClick = onBack)
                                .testTag("host_dashboard_back_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("My Listings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text("Host Dashboard", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .shadow(12.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                            .clickable(onClick = onCreateNew)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("host_dashboard_new_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 3-Column KPI Card: Earnings | Bookings | Rating ★
                BondGlassCard(cornerRadius = 22.dp, glowAlpha = 0.3f, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HostKpiCol(value = "₹$totalEarnings", label = "Earnings", modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(36.dp).background(bondBorderColor()))
                        HostKpiCol(value = "${sellerBookings.size}", label = "Bookings", modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(36.dp).background(bondBorderColor()))
                        HostKpiCol(value = "$avgRating ★", label = "Rating", modifier = Modifier.weight(1f))
                    }
                }

                BondGlassCard(
                    cornerRadius = 18.dp,
                    onClick = onOpenAvailabilityCalendar,
                    modifier = Modifier.fillMaxWidth().testTag("host_open_availability_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
                            Column {
                                Text("Availability & Time Slots", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("Set open dates & evening slots", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("Edit >", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondAccentText())
                    }
                }

                BondGlassCard(
                    cornerRadius = 18.dp,
                    onClick = onOpenRentalInquiries,
                    modifier = Modifier.fillMaxWidth().testTag("host_open_inquiries_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(20.dp))
                            Column {
                                Text("Rental Inquiries", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("3 new messages from renters", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("View >", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = EmeraldOnline)
                    }
                }

                BondGlassCard(
                    cornerRadius = 18.dp,
                    onClick = onOpenAnalytics,
                    modifier = Modifier.fillMaxWidth().testTag("host_open_analytics_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
                            Column {
                                Text("Analytics & Earnings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("Track weekly views, payouts & top listing", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("Stats >", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondAccentText())
                    }
                }

                Text(
                    text = "Your Listings (${hostedListings.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )

                if (hostedListings.isEmpty()) {
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(40.dp))
                            Text("No companion listings yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Publish your first platonic companion listing to start receiving Indian UPI bookings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 86.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(hostedListings, key = { it.id }) { listing ->
                            val listBookingCount = sellerBookings.count { it.listingId == listing.id }
                            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = listing.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = bondTextPrimary(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    color = VioletPrimary.copy(alpha = 0.3f),
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        listing.category,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = bondAccentText(),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                                Surface(
                                                    color = (if (listing.active) EmeraldOnline else AmberGold).copy(alpha = 0.18f),
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = if (listing.active) "Active" else "Paused",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (listing.active) EmeraldOnline else AmberGold,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Switch(
                                            checked = listing.active,
                                            onCheckedChange = { onToggleListingActive(listing.id, it) },
                                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldOnline)
                                        )
                                    }

                                    Text(
                                        text = "₹${listing.hourlyRateInr}/hr • ₹${listing.dailyRateInr}/day • ${listing.city}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = bondTextPrimary()
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Visibility, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("${listing.viewCount} views", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("$listBookingCount bookings", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }

                                    HorizontalDivider(color = bondBorderColor())

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(bondSoftSurface(0.08f, 0.88f))
                                                .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                                                .clickable { onEditListing(listing) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.Edit, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(16.dp))
                                                Text("Edit", color = bondTextPrimary(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(VioletPrimary.copy(alpha = 0.2f))
                                                .border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                                .clickable { availabilityTarget = listing },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                                                Text("Availability", color = bondAccentText(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            BondGlowButton(
                text = "+ Create New Listing",
                onClick = onCreateNew,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .testTag("host_create_listing_cta")
            )
        }
    }

    val editSlot = availabilityTarget
    if (editSlot != null) {
        var days by remember(editSlot) { mutableStateOf(editSlot.availability) }
        AlertDialog(
            onDismissRequest = { availabilityTarget = null },
            title = { Text("Update Availability") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Weekends 4 PM - 9 PM", "Fri - Sun • Evenings", "All Week • Flexible", "Daily • 10 AM - 8 PM").forEach { preset ->
                            BondChoicePill(label = preset, selected = days == preset, onClick = { days = preset })
                        }
                    }
                    OutlinedTextField(
                        value = days,
                        onValueChange = { days = it },
                        label = { Text("Custom Availability") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateAvailability(editSlot, days.trim().ifBlank { "Flexible" })
                    availabilityTarget = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { availabilityTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun HostKpiCol(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RateExperienceFullScreen(
    booking: CompanionBooking,
    onBack: () -> Unit,
    onSubmit: (Int, List<String>, String) -> Unit
) {
    BackHandler { onBack() }

    var stars by remember(booking.id) { mutableIntStateOf(if (booking.reviewRating > 0) booking.reviewRating else 5) }
    var selectedCompliments by remember(booking.id) {
        mutableStateOf(
            booking.reviewCompliments.takeIf { it.isNotEmpty() }?.toSet()
                ?: setOf("Great Listener", "Friendly")
        )
    }
    var feedback by remember(booking.id) { mutableStateOf(booking.reviewText) }

    val ratingLabel = when (stars) {
        5 -> "Amazing! (5.0)"
        4 -> "Great! (4.0)"
        3 -> "Good (3.0)"
        2 -> "Fair (2.0)"
        else -> "Needs Work (1.0)"
    }
    val compliments = listOf("Great Listener", "Punctual", "Friendly", "Respectful", "Fun to Talk")

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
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
                Text("Rate Experience", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Spacer(Modifier.size(48.dp))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BondAvatar(name = booking.sellerName, size = 90.dp, verified = false)
                Text(booking.sellerName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text(
                    text = "${booking.listingTitle} • ${booking.dateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Glowing 5-Star Picker
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { s ->
                        val active = s <= stars
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(if (active) AmberGold.copy(alpha = 0.16f) else bondSoftSurface(0.05f, 0.88f))
                                .clickable { stars = s }
                                .testTag("rate_star_$s"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "$s stars",
                                tint = if (active) AmberGold else Color.White.copy(alpha = 0.25f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                Text(
                    text = ratingLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = bondAccentText()
                )
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "WHAT DID YOU LIKE?",
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    compliments.forEach { tag ->
                        val selected = tag in selectedCompliments
                        BondChoicePill(
                            label = tag,
                            selected = selected,
                            onClick = {
                                selectedCompliments = if (selected) selectedCompliments - tag else selectedCompliments + tag
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = feedback,
                onValueChange = { feedback = it.take(300) },
                placeholder = { Text("Share your feedback (optional)...") },
                minLines = 3,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                    unfocusedContainerColor = bondSoftSurface(0.04f, 0.88f),
                    focusedBorderColor = VioletVibrant,
                    unfocusedBorderColor = bondBorderColor()
                ),
                modifier = Modifier.fillMaxWidth().testTag("rate_feedback_input")
            )

            BondGlowButton(
                text = "Submit Review",
                onClick = { onSubmit(stars, selectedCompliments.toList(), feedback.trim()) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("rate_submit_button")
            )
        }
    }
}
