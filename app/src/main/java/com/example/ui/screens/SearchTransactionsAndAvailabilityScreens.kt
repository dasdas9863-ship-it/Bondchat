package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.SampleSeedData
import com.example.data.model.ChatRoom
import com.example.data.model.CompanionBooking
import com.example.data.model.CompanionListing
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
fun TransactionsFullScreen(
    bookings: List<CompanionBooking>,
    customEntries: Set<String>,
    onBack: () -> Unit,
    customerName: String = "BondChat User",
    onNotify: (String) -> Unit = {}
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("All") }
    var activeReceiptTx by remember { mutableStateOf<WalletTransaction?>(null) }

    val allTransactions = remember(bookings, customEntries) {
        val list = mutableListOf<WalletTransaction>()
        customEntries.sortedDescending().forEach { line ->
            val parts = line.split("|")
            if (parts.size >= 6) {
                val txType = when {
                    parts[1].contains("Top-up", true) || parts[1].contains("Referral", true) -> "Top-ups"
                    parts[4] == "CREDIT" -> "Payouts"
                    else -> "Bookings"
                }
                list += WalletTransaction(
                    id = "tx_${parts[0]}",
                    title = parts[1],
                    subtitle = parts[2],
                    amountInr = parts[3].toIntOrNull() ?: 0,
                    isCredit = parts[4] == "CREDIT",
                    statusLabel = parts[5],
                    type = txType
                )
            }
        }
        bookings.forEach { b ->
            val isPayout = b.status == "COMPLETED"
            list += WalletTransaction(
                id = "bk_${b.id}",
                title = if (isPayout) "Payout Received • ${b.sellerName}" else "Companion Booking",
                subtitle = "${b.listingTitle.take(28)} • ${b.dateLabel}",
                amountInr = if (isPayout) b.totalInr else b.advancePaidInr,
                isCredit = isPayout,
                statusLabel = if (isPayout) "Credited" else "Invoice PDF",
                type = if (isPayout) "Payouts" else "Bookings"
            )
        }
        if (list.isEmpty()) {
            list += listOf(
                WalletTransaction("seed_bk1", "Companion Booking", "Event Partner (3 hrs) • Today, 2:30 PM", 999, false, "Invoice PDF", "Bookings"),
                WalletTransaction("seed_py1", "Payout Received", "Transferred to •••• 4521 • Yesterday", 2500, true, "Credited", "Payouts"),
                WalletTransaction("seed_tp1", "Wallet Top-up (UPI)", "GPay Instant • 14 Dec", 1000, true, "Credited", "Top-ups"),
                WalletTransaction("seed_au1", "Audio Session", "Emotional Support • 12 Dec", 399, true, "Credited", "Payouts"),
                WalletTransaction("seed_rf1", "Platform Fee Refund", "Instant Credit • 10 Dec", 49, true, "Credited", "Top-ups")
            )
        }
        list
    }

    val filteredTx = remember(allTransactions, selectedFilter) {
        if (selectedFilter == "All") allTransactions
        else allTransactions.filter { it.type == selectedFilter }
    }

    val spentTotal = remember(allTransactions) { allTransactions.filter { !it.isCredit }.sumOf { it.amountInr } }
    val earnedTotal = remember(allTransactions) { allTransactions.filter { it.isCredit }.sumOf { it.amountInr } }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar: < | Transactions | Export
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
                        .testTag("transactions_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Transactions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable {
                            val summary = buildString {
                                appendLine("BondChat Statement")
                                appendLine("Spent: ₹$spentTotal | Earned: ₹$earnedTotal")
                                filteredTx.forEach { tx ->
                                    val sign = if (tx.isCredit) "+" else "-"
                                    appendLine("• ${tx.title}: $sign ₹${tx.amountInr} (${tx.subtitle})")
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            runCatching { context.startActivity(Intent.createChooser(intent, "Export Transactions")) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = "Export statement", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            // Filter Pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(listOf("All", "Bookings", "Payouts", "Top-ups")) { tab ->
                    BondChoicePill(label = tab, selected = selectedFilter == tab, onClick = { selectedFilter = tab })
                }
            }

            // Dual Summary Glass Card
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Spent this month", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$spentTotal", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                    }
                    Box(modifier = Modifier.width(1.dp).height(44.dp).background(bondBorderColor()))
                    Column(
                        modifier = Modifier.weight(1f).padding(start = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Earned", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$earnedTotal", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = EmeraldOnline)
                    }
                }
            }

            Text(
                text = "December 2026",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTx, key = { it.id }) { tx ->
                    val icon = when (tx.type) {
                        "Payouts" -> Icons.Default.ArrowDownward
                        "Top-ups" -> Icons.Default.AddCircleOutline
                        else -> Icons.Default.DateRange
                    }
                    val iconTint = when {
                        tx.isCredit -> EmeraldOnline
                        else -> Color(0xFFD8B4FE)
                    }
                    BondGlassCard(
                        cornerRadius = 20.dp,
                        onClick = { activeReceiptTx = tx },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(iconTint.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(tx.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (tx.isCredit) "+ ₹${tx.amountInr}" else "- ₹${tx.amountInr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (tx.isCredit) EmeraldOnline else Color.White
                                )
                                Surface(
                                    color = if (tx.statusLabel.contains("Invoice")) VioletPrimary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (tx.statusLabel.contains("Invoice")) {
                                            Icon(Icons.Default.Description, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(11.dp))
                                        }
                                        Text(
                                            text = tx.statusLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (tx.statusLabel.contains("Invoice")) Color(0xFFE9D5FF) else MaterialTheme.colorScheme.onSurfaceVariant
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

    activeReceiptTx?.let { tx ->
        TaxInvoiceFullScreen(
            tx = tx,
            customerName = customerName,
            onBack = { activeReceiptTx = null },
            onNotify = onNotify
        )
    }
}

@Composable
fun GlobalSearchFullScreen(
    profiles: List<UserProfile>,
    chats: List<ChatRoom>,
    listings: List<CompanionListing>,
    onBack: () -> Unit,
    onAddFriend: (UserProfile) -> Unit,
    onOpenChatWithUser: (UserProfile) -> Unit,
    onOpenChatRoom: (String) -> Unit,
    onOpenBookingForListing: (CompanionListing) -> Unit
) {
    BackHandler { onBack() }
    var query by remember { mutableStateOf("") }
    var activeScope by remember { mutableStateOf("All") }

    val cleanQuery = query.trim()

    val matchingPeople = remember(profiles, cleanQuery) {
        val source = (profiles + SampleSeedData.starterMatchProfiles).distinctBy { it.userId }
        if (cleanQuery.isBlank()) source.take(4)
        else source.filter {
            it.displayName.contains(cleanQuery, true) ||
                it.city.contains(cleanQuery, true) ||
                it.bio.contains(cleanQuery, true)
        }
    }

    val matchingCompanions = remember(listings, cleanQuery) {
        val source = (listings + SampleSeedData.starterListings).distinctBy { it.id }
        if (cleanQuery.isBlank()) source.take(3)
        else source.filter {
            it.title.contains(cleanQuery, true) ||
                it.sellerName.contains(cleanQuery, true) ||
                it.city.contains(cleanQuery, true) ||
                it.category.contains(cleanQuery, true)
        }
    }

    val matchingDirectChats = remember(chats, cleanQuery) {
        val dmChats = chats.filter { !it.groupChat }
        if (cleanQuery.isBlank()) dmChats.take(4)
        else dmChats.filter { room ->
            room.lastMessage.contains(cleanQuery, true) ||
                room.participantNames.values.any { it.contains(cleanQuery, true) }
        }
    }

    val matchingGroups = remember(chats, cleanQuery) {
        val groups = chats.filter { it.groupChat }
        if (cleanQuery.isBlank()) groups.take(4)
        else groups.filter { room ->
            room.groupTitle.contains(cleanQuery, true) || room.lastMessage.contains(cleanQuery, true)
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
            // Search Input + Cancel
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search people, companions, chats...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = bondAccentText()) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable { query = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = bondTextPrimary(), modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = bondSoftSurface(0.08f, 0.88f),
                        unfocusedContainerColor = bondSoftSurface(0.05f, 0.88f),
                        focusedBorderColor = VioletVibrant,
                        unfocusedBorderColor = bondBorderColor()
                    ),
                    modifier = Modifier.weight(1f).testTag("global_search_input")
                )
                TextButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Text("Cancel", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold)
                }
            }

            // Scope Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "People", "Chats", "Companions", "Messages", "Groups")) { scope ->
                    BondChoicePill(label = scope, selected = activeScope == scope, onClick = { activeScope = scope })
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if ((activeScope == "All" || activeScope == "People") && matchingPeople.isNotEmpty()) {
                    item {
                        SearchGroupHeader(title = "People", onSeeAll = { activeScope = "People" })
                        Spacer(Modifier.height(8.dp))
                        BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                matchingPeople.take(if (activeScope == "People") 15 else 2).forEachIndexed { idx, person ->
                                    if (idx > 0) HorizontalDivider(color = bondBorderColor())
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChatWithUser(person) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BondAvatar(
                                            name = person.displayName,
                                            colorHex = person.avatarColorHex,
                                            size = 46.dp,
                                            online = person.onlineStatus == "Online",
                                            verified = person.verified
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Text(person.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                                if (person.verified) Icon(Icons.Default.Verified, contentDescription = null, tint = CyanVerified, modifier = Modifier.size(14.dp))
                                            }
                                            Text(
                                                text = "@${person.displayName.lowercase().replace(" ", "_")} • ${person.city}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            color = VioletPrimary.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .border(1.dp, VioletVibrant.copy(alpha = 0.6f), RoundedCornerShape(50))
                                                .clip(RoundedCornerShape(50))
                                                .clickable { onAddFriend(person) }
                                        ) {
                                            Text("Add", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if ((activeScope == "All" || activeScope == "Companions") && matchingCompanions.isNotEmpty()) {
                    item {
                        SearchGroupHeader(title = "Companions", onSeeAll = { activeScope = "Companions" })
                        Spacer(Modifier.height(8.dp))
                        BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                matchingCompanions.take(if (activeScope == "Companions") 15 else 2).forEachIndexed { idx, listing ->
                                    if (idx > 0) HorizontalDivider(color = bondBorderColor())
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenBookingForListing(listing) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BondAvatar(name = listing.sellerName, colorHex = "#A855F7", size = 46.dp, verified = listing.verified)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(listing.sellerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                            Text(
                                                text = "★ ${listing.rating} • ${listing.category} • ₹${listing.hourlyRateInr}/hr",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            color = VioletPrimary,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable { onOpenBookingForListing(listing) }
                                        ) {
                                            Text("Book", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if ((activeScope == "All" || activeScope == "Chats" || activeScope == "Messages") && matchingDirectChats.isNotEmpty()) {
                    item {
                        SearchGroupHeader(title = "Messages", onSeeAll = { activeScope = "Messages" })
                        Spacer(Modifier.height(8.dp))
                        BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                matchingDirectChats.take(if (activeScope == "All") 3 else 15).forEachIndexed { idx, room ->
                                    if (idx > 0) HorizontalDivider(color = bondBorderColor())
                                    val title = room.participantNames.values.firstOrNull().orEmpty().ifBlank { "Private Chat" }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChatRoom(room.id) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BondAvatar(name = title, colorHex = "#6366F1", size = 44.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                            val preview = room.lastMessage.ifBlank { "Tap to open conversation" }
                                            Text(
                                                text = highlightSearchMatch(preview, cleanQuery),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                if ((activeScope == "All" || activeScope == "Groups") && matchingGroups.isNotEmpty()) {
                    item {
                        SearchGroupHeader(title = "Groups", onSeeAll = { activeScope = "Groups" })
                        Spacer(Modifier.height(8.dp))
                        BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                matchingGroups.take(if (activeScope == "All") 3 else 15).forEachIndexed { idx, room ->
                                    if (idx > 0) HorizontalDivider(color = bondBorderColor())
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChatRoom(room.id) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(VioletPrimary.copy(alpha = 0.28f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Groups, contentDescription = null, tint = bondAccentText())
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(room.groupTitle.ifBlank { "Group Chat" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                            Text("${room.memberUids.size} members", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                if (matchingPeople.isEmpty() && matchingCompanions.isEmpty() && matchingDirectChats.isEmpty() && matchingGroups.isEmpty()) {
                    item {
                        BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("No matches found for \"$cleanQuery\"", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                Text("Try searching another name, city, or companion category.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchGroupHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
        Text(
            text = "See all",
            style = MaterialTheme.typography.labelLarge,
            color = bondAccentText(),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSeeAll)
                .padding(horizontal = 6.dp, vertical = 4.dp)
        )
    }
}

private fun highlightSearchMatch(text: String, query: String) = buildAnnotatedString {
    if (query.isBlank()) {
        append(text)
        return@buildAnnotatedString
    }
    val idx = text.indexOf(query, ignoreCase = true)
    if (idx < 0) {
        append(text)
    } else {
        append(text.substring(0, idx))
        withStyle(SpanStyle(color = Color(0xFFD8B4FE), fontWeight = FontWeight.Bold)) {
            append(text.substring(idx, idx + query.length))
        }
        append(text.substring(idx + query.length))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvailabilityFullScreen(
    initialAvailableDates: Set<String>,
    bookedDates: Set<String>,
    initialAvailableSlots: Set<String>,
    bookedSlot: String,
    onBack: () -> Unit,
    onSaveSchedule: (Set<String>, Set<String>) -> Unit
) {
    BackHandler { onBack() }
    val months = listOf("December 2026" to "2026-12", "January 2027" to "2027-01")
    var monthIdx by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableIntStateOf(16) }
    var availableDates by remember(initialAvailableDates) { mutableStateOf(initialAvailableDates) }
    var selectedSlots by remember(initialAvailableSlots) { mutableStateOf(initialAvailableSlots) }

    val (_, monthKey) = months[monthIdx]
    val daysInMonth = 31
    val leadingOffset = if (monthIdx == 0) 1 else 4 // Dec 2026 starts Tuesday, Jan 2027 starts Friday
    val slotOptions = listOf("12:00 PM", "2:00 PM", "4:00 PM", "6:00 PM", "8:00 PM", "10:00 PM")

    fun dateKey(day: Int) = "$monthKey-${day.toString().padStart(2, '0')}"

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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header: < | Availability | Save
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
                            .testTag("availability_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Text("Availability", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    TextButton(
                        onClick = {
                            onSaveSchedule(availableDates, selectedSlots)
                            onBack()
                        }
                    ) {
                        Text("Save", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondAccentText())
                    }
                }

                // Month Calendar Card
                BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(months[monthIdx].first, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .clickable { monthIdx = (monthIdx - 1).coerceAtLeast(0) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month", tint = bondTextPrimary())
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .clickable { monthIdx = (monthIdx + 1).coerceAtMost(months.lastIndex) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month", tint = bondTextPrimary())
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            listOf("MN", "TUE", "WED", "THU", "FRI", "SAT", "SUN").forEach { d ->
                                Text(d, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        val totalCells = leadingOffset + daysInMonth
                        val rows = (totalCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                for (c in 0..6) {
                                    val idx = r * 7 + c
                                    val day = idx - leadingOffset + 1
                                    if (day in 1..daysInMonth) {
                                        val key = dateKey(day)
                                        val isSelected = day == selectedDay
                                        val isBooked = key in bookedDates
                                        val isAvailable = key in availableDates
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (isSelected) Modifier
                                                        .shadow(10.dp, CircleShape, ambientColor = VioletVibrant)
                                                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                                                    else Modifier
                                                )
                                                .clickable {
                                                    selectedDay = day
                                                    if (!isBooked) {
                                                        availableDates = if (key in availableDates) availableDates - key else availableDates + key
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = day.toString(),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected || isAvailable || isBooked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (isBooked || isAvailable) {
                                                    Spacer(Modifier.height(2.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                when {
                                                                    isSelected -> Color.White
                                                                    isBooked -> EmeraldOnline
                                                                    else -> VioletVibrant
                                                                }
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Time Slots Card
                BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Time Slots • ${months[monthIdx].first.substringBefore(" ")} $selectedDay",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            slotOptions.forEach { slot ->
                                val isBooked = slot == bookedSlot
                                val isSelected = slot in selectedSlots
                                Surface(
                                    color = when {
                                        isBooked -> EmeraldOnline.copy(alpha = 0.16f)
                                        isSelected -> VioletPrimary.copy(alpha = 0.35f)
                                        else -> Color.White.copy(alpha = 0.06f)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .border(
                                            1.dp,
                                            when {
                                                isBooked -> EmeraldOnline
                                                isSelected -> VioletVibrant
                                                else -> bondBorderColor()
                                            },
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !isBooked) {
                                            selectedSlots = if (isSelected) selectedSlots - slot else selectedSlots + slot
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (isBooked) {
                                                Box(Modifier.size(7.dp).clip(CircleShape).background(EmeraldOnline))
                                            }
                                            Text(
                                                text = slot,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = bondTextPrimary()
                                            )
                                        }
                                        if (isBooked) {
                                            Text("Booked", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = bondBorderColor())

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            LegendDot("Available", VioletVibrant)
                            LegendDot("Booked", EmeraldOnline)
                            LegendDot("Selected", Color.White)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF0A0314).copy(alpha = 0.96f))))
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                BondGlowButton(
                    text = "Update Schedule",
                    onClick = {
                        onSaveSchedule(availableDates, selectedSlots)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("update_schedule_button")
                )
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
