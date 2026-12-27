package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.BondStrings
import com.example.core.SampleSeedData
import com.example.data.model.CompanionBooking
import com.example.data.model.CompanionListing
import com.example.data.model.RentalHubItem
import com.example.data.model.UiState
import com.example.ui.components.BondCardListShimmerSkeleton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RentMarketplaceTabScreen(
    strings: BondStrings,
    currentUserId: String,
    listingsState: UiState<List<CompanionListing>>,
    bookingsState: UiState<List<CompanionBooking>>,
    favoriteListingIds: Set<String> = emptySet(),
    externalEditingListing: CompanionListing? = null,
    onConsumeExternalEditing: () -> Unit = {},
    onBookCompanion: (CompanionListing, String, Int, String, String) -> Unit,
    onCreateListing: (CompanionListing) -> Unit,
    onUpdateListing: (CompanionListing) -> Unit = {},
    onCompleteBooking: (String) -> Unit,
    onRescheduleBooking: (String, String) -> Unit = { _, _ -> },
    onCancelBooking: (String) -> Unit = {},
    onReviewBooking: (String, Int, List<String>, String) -> Unit = { _, _, _, _ -> },
    onToggleFavorite: (String) -> Unit = {},
    onChatSeller: (String, String) -> Unit,
    onReportListing: (String, String) -> Unit,
    onOpenReportListing: ((CompanionListing) -> Unit)? = null,
    onOpenTerms: () -> Unit,
    onOpenHostDashboard: () -> Unit = {},
    onBookRentalVisit: (RentalHubItem, String) -> Unit = { _, _ -> },
    onCallOwner: (String, String) -> Unit = { _, _ -> },
    onOpenPostRentalListing: () -> Unit = {},
    onOpenRentalInquiries: () -> Unit = {},
    onOpenScheduleVisit: (RentalHubItem) -> Unit = {},
    onOpenRentalAgreement: (RentalHubItem) -> Unit = {},
    onOpenFindFlatmate: () -> Unit = {},
    onOpenNearbyMap: () -> Unit = {},
    onOpenUserBookingPanel: () -> Unit = {},
    onOpenSlotLockBooking: ((CompanionListing) -> Unit)? = null,
    onOpenCancelBooking: ((CompanionBooking) -> Unit)? = null
) {
    var selectedTab by remember { mutableStateOf("BROWSE") }
    var bookingSegment by remember { mutableStateOf("UPCOMING") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedHubCity by remember { mutableStateOf("Agartala") }
    var showCityMenu by remember { mutableStateOf(false) }
    var hubSearchQuery by remember { mutableStateOf("") }
    var activeHubCategory by remember { mutableStateOf<String?>(null) }
    var activePropertyDetail by remember { mutableStateOf<RentalHubItem?>(null) }
    var detailListing by remember { mutableStateOf<CompanionListing?>(null) }
    var bookingTarget by remember { mutableStateOf<CompanionListing?>(null) }
    var showCreateListing by remember(externalEditingListing) { mutableStateOf(externalEditingListing != null) }
    var editingTarget by remember(externalEditingListing) { mutableStateOf(externalEditingListing) }
    var reportTarget by remember { mutableStateOf<CompanionListing?>(null) }
    var showFilterScreen by remember { mutableStateOf(false) }
    var filterState by remember { mutableStateOf(DiscoveryFilterState()) }
    var rescheduleTarget by remember { mutableStateOf<CompanionBooking?>(null) }
    var reviewTarget by remember { mutableStateOf<CompanionBooking?>(null) }
    var viewBookingDetail by remember { mutableStateOf<CompanionBooking?>(null) }

    val categories = listOf(
        "All",
        "Home & Rooms",
        "Bikes & Cars",
        "Cameras & Gear",
        "Party Venues",
        "Girlfriend Experience",
        "Boyfriend Experience",
        "Emotional Companion",
        "Event Partner"
    )

    val allListingsData = (listingsState as? UiState.Success)?.data.orEmpty()
    val allPropertyItems = remember(allListingsData) {
        val postedHubItems = allListingsData.mapNotNull { it.toRentalHubItemOrNull() }
        (postedHubItems + SampleSeedData.starterRentHubItems).distinctBy { it.id }
    }

    if (showFilterScreen) {
        UnifiedFiltersFullScreen(
            mode = "RENT",
            allMatchProfiles = emptyList(),
            allListings = allListingsData,
            initialFilter = filterState,
            onBack = { showFilterScreen = false },
            onApply = { updated ->
                filterState = updated
                showFilterScreen = false
            }
        )
        return
    }

    val activeReview = reviewTarget
    if (activeReview != null) {
        RateExperienceFullScreen(
            booking = activeReview,
            onBack = { reviewTarget = null },
            onSubmit = { stars, compliments, text ->
                onReviewBooking(activeReview.id, stars, compliments, text)
                reviewTarget = null
            }
        )
        return
    }

    // Full-screen Book Companion Flow matching Image 3
    val activeBookingTarget = bookingTarget
    if (activeBookingTarget != null) {
        BookCompanionFullScreen(
            listing = activeBookingTarget,
            onBack = { bookingTarget = null },
            onOpenSafetyInfo = onOpenTerms,
            onConfirmBooking = { slot, hrs, method, ref ->
                onBookCompanion(activeBookingTarget, slot, hrs, method, ref)
                bookingTarget = null
                selectedTab = "BOOKINGS"
            }
        )
        return
    }

    // Full-screen Companion Detail Screen matching Image 4
    val activeDetailListing = detailListing
    if (activeDetailListing != null) {
        CompanionDetailFullScreen(
            listing = activeDetailListing,
            isFavorite = activeDetailListing.id in favoriteListingIds,
            onBack = { detailListing = null },
            onToggleFavorite = { onToggleFavorite(activeDetailListing.id) },
            onChat = {
                detailListing = null
                onChatSeller(activeDetailListing.sellerId, activeDetailListing.sellerName)
            },
            onBookNow = {
                detailListing = null
                if (onOpenSlotLockBooking != null) onOpenSlotLockBooking(activeDetailListing) else bookingTarget = activeDetailListing
            },
            onReport = {
                detailListing = null
                if (onOpenReportListing != null) {
                    onOpenReportListing(activeDetailListing)
                } else {
                    reportTarget = activeDetailListing
                }
            }
        )
        return
    }

    val openProperty = activePropertyDetail
    if (openProperty != null) {
        PropertyRentalDetailScreen(
            item = openProperty,
            isFavorite = openProperty.id in favoriteListingIds,
            onBack = { activePropertyDetail = null },
            onToggleFavorite = { onToggleFavorite(openProperty.id) },
            onChatOwner = { item ->
                activePropertyDetail = null
                onChatSeller(item.ownerUid, item.ownerName)
            },
            onCallOwner = { item ->
                onCallOwner(item.ownerUid, item.ownerName)
            },
            onBookVisit = { item, slot ->
                onBookRentalVisit(item, slot)
                activePropertyDetail = null
                selectedTab = "BOOKINGS"
            },
            onOpenScheduleVisit = { item ->
                onOpenScheduleVisit(item)
            },
            onOpenRentalAgreement = { item ->
                onOpenRentalAgreement(item)
            }
        )
        return
    }

    val openHubCat = activeHubCategory
    if (openHubCat != null) {
        val catItems = allPropertyItems.filter { it.category == openHubCat }
        HomeAndRoomsFullScreen(
            categoryTitle = openHubCat,
            items = catItems,
            favoriteIds = favoriteListingIds,
            onBack = { activeHubCategory = null },
            onToggleFavorite = onToggleFavorite,
            onOpenDetail = { item -> activePropertyDetail = item },
            onMessageOwner = { item ->
                activeHubCategory = null
                onChatSeller(item.ownerUid, item.ownerName)
            }
        )
        return
    }

    // Full-screen Become a Companion / Edit Listing Flow
    if (showCreateListing) {
        BecomeCompanionFullScreen(
            currentUserId = currentUserId,
            categories = categories.drop(1),
            initialListing = editingTarget,
            onBack = {
                showCreateListing = false
                editingTarget = null
                onConsumeExternalEditing()
            },
            onSubmit = { listing ->
                if (editingTarget != null) {
                    onUpdateListing(listing)
                } else {
                    onCreateListing(listing)
                }
                showCreateListing = false
                editingTarget = null
                onConsumeExternalEditing()
            }
        )
        return
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val headerBg = if (isDark) Color(0xFF09090B) else Color(0xFF0B0B0D)
    val sheetBg = if (isDark) Color(0xFF141418) else Color.White
    val activePillBg = if (isDark) Color.White else Color(0xFF0B0B0D)
    val activePillFg = if (isDark) Color(0xFF09090B) else Color.White
    val tileBg = if (isDark) Color(0xFF1F1F26) else Color(0xFFF3F4F6)
    val tileFg = if (isDark) Color(0xFFE4E4E7) else Color(0xFF18181B)
    val cardDivider = if (isDark) Color(0xFF27272A) else Color(0xFFE5E7EB)

    val quickCategoryTiles = listOf(
        Triple("All", "All", Icons.Default.Apps),
        Triple("Girlfriend Experience", "Companions", Icons.Default.Person),
        Triple("Home & Rooms", "Homes", Icons.Default.Home),
        Triple("Bikes & Cars", "Bikes", Icons.Default.DirectionsCar),
        Triple("Cameras & Gear", "Cameras", Icons.Default.CameraAlt),
        Triple("Party Venues", "Venues", Icons.Default.Celebration),
        Triple("FLATMATES", "Flatmates", Icons.Default.Groups),
        Triple("MAP", "Map", Icons.Default.Map),
        Triple("BOOKINGS", "Bookings", Icons.Default.EventNote)
    )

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
            // Black Top Header: Rent Hub + City | + Post | Seller | Filter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Rent Hub",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { showCityMenu = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedHubCity,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.8f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select city",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(expanded = showCityMenu, onDismissRequest = { showCityMenu = false }) {
                            listOf("Agartala", "All Cities", "Mumbai", "Bengaluru", "Delhi", "Pune", "Hyderabad").forEach { city ->
                                DropdownMenuItem(
                                    text = { Text(city) },
                                    onClick = {
                                        selectedHubCity = city
                                        filterState = if (city == "All Cities") filterState.copy(locationQuery = "") else filterState
                                        showCityMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenPostRentalListing() }
                            .testTag("rent_post_listing_pill")
                    ) {
                        Text(
                            text = "+ Post",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B0B0D),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                    Surface(
                        color = Color(0xFF1C1C22),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenHostDashboard)
                            .testTag("rent_host_dashboard_pill")
                    ) {
                        Text(
                            text = "Seller",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1C1C22))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable { showFilterScreen = true }
                            .testTag("rent_filter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Filter Rent Hub", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Sleek dark-translucent search bar inside black header
            OutlinedTextField(
                value = hubSearchQuery,
                onValueChange = { hubSearchQuery = it },
                placeholder = { Text("Search homes, companions, bikes...", color = Color.White.copy(alpha = 0.55f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.78f)) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF1B1B20),
                    unfocusedContainerColor = Color(0xFF18181D),
                    focusedBorderColor = Color.White.copy(alpha = 0.45f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                    cursorColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            )

            Spacer(Modifier.height(10.dp))

            // Rounded-top white sheet containing Categories section & listings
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

                Spacer(Modifier.height(12.dp))

                // Categories section header + Inquiries shortcut
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Categories",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = bondTextPrimary()
                    )
                    Text(
                        text = "Inquiries",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFEF4444),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenRentalInquiries)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Horizontal icon category tiles
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(quickCategoryTiles, key = { it.first }) { (key, label, icon) ->
                        val isSelected = when (key) {
                            "BOOKINGS" -> selectedTab == "BOOKINGS"
                            else -> selectedTab == "BROWSE" && selectedCategory == key
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clickable {
                                    when (key) {
                                        "FLATMATES" -> onOpenFindFlatmate()
                                        "MAP" -> onOpenNearbyMap()
                                        "BOOKINGS" -> selectedTab = if (selectedTab == "BOOKINGS") "BROWSE" else "BOOKINGS"
                                        "Home & Rooms", "Bikes & Cars", "Cameras & Gear", "Party Venues" -> {
                                            selectedTab = "BROWSE"
                                            activeHubCategory = key
                                        }
                                        else -> {
                                            selectedTab = "BROWSE"
                                            selectedCategory = key
                                        }
                                    }
                                }
                                .testTag("rent_cat_tile_${label.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) activePillBg else tileBg)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) activePillBg else cardDivider,
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) activePillFg else tileFg,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) bondTextPrimary() else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                if (selectedTab == "BROWSE") {
                    when (listingsState) {
                        UiState.Loading -> BondCardListShimmerSkeleton(rowCount = 5, modifier = Modifier.fillMaxSize())
                        is UiState.Error -> Text(listingsState.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(20.dp))
                        is UiState.Success -> {
                            val companionListings = listingsState.data.filter { listing ->
                                listing.category !in setOf("Home & Rooms", "Bikes & Cars", "Cameras & Gear", "Party Venues") &&
                                    (selectedCategory == "All" || listing.category == selectedCategory) &&
                                    (filterState.locationQuery.isBlank() || listing.city.contains(filterState.locationQuery, ignoreCase = true)) &&
                                    (hubSearchQuery.isBlank() || listing.title.contains(hubSearchQuery, true) || listing.sellerName.contains(hubSearchQuery, true) || listing.city.contains(hubSearchQuery, true)) &&
                                    listing.hourlyRateInr in filterState.minPriceInr..filterState.maxPriceInr &&
                                    (!filterState.verifiedOnly || listing.verified)
                            }
                            val trendingProperty = remember(allPropertyItems, selectedHubCity) {
                                allPropertyItems.firstOrNull { selectedHubCity == "All Cities" || it.city.equals(selectedHubCity, true) }
                                    ?: allPropertyItems.firstOrNull()
                            }
                            val showHubExplore = selectedCategory == "All" && hubSearchQuery.isBlank() && filterState.locationQuery.isBlank()

                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 158.dp),
                                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 165.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                if (showHubExplore) {
                                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                            RentHubExploreSection(
                                                selectedCity = selectedHubCity,
                                                companionCount = listingsState.data.size,
                                                trendingProperty = trendingProperty,
                                                onSelectCategory = { cat ->
                                                    when (cat) {
                                                        "Companion" -> selectedCategory = "Girlfriend Experience"
                                                        "Event Partner" -> selectedCategory = "Event Partner"
                                                        else -> activeHubCategory = cat
                                                    }
                                                },
                                                onSelectTrending = { prop -> activePropertyDetail = prop }
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 2.dp, vertical = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Featured Companions",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = bondTextPrimary()
                                                )
                                                Text(
                                                    text = "${companionListings.size} available",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                                items(companionListings, key = { it.id }) { listing ->
                                    CompanionGridCard(
                                        listing = listing,
                                        onCardClick = { detailListing = listing },
                                        onBookClick = {
                                            if (onOpenSlotLockBooking != null) onOpenSlotLockBooking(listing) else bookingTarget = listing
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    when (bookingsState) {
                        UiState.Loading -> BondCardListShimmerSkeleton(rowCount = 4, modifier = Modifier.fillMaxSize())
                        is UiState.Error -> Text(bookingsState.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(20.dp))
                        is UiState.Success -> {
                            val allBookings = bookingsState.data
                            val upcomingCount = allBookings.count { it.status == "CONFIRMED" || it.status == "PENDING" }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(VioletPrimary.copy(alpha = 0.16f))
                                    .border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenUserBookingPanel)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("rent_open_user_panel_banner")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Open User Panel (Start OTP, Live Timer & Logs) →",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = bondAccentText()
                                    )
                                }
                            }
                            val filteredBookings = allBookings.filter { b ->
                                when (bookingSegment) {
                                    "UPCOMING" -> b.status == "CONFIRMED" || b.status == "PENDING"
                                    "COMPLETED" -> b.status == "COMPLETED"
                                    else -> b.status == "CANCELLED"
                                }
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                // Segmented Control: Upcoming (N) | Completed | Cancelled
                                BondGlassCard(
                                    cornerRadius = 50.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 4.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                                        listOf(
                                            "UPCOMING" to "Upcoming ($upcomingCount)",
                                            "COMPLETED" to "Completed",
                                            "CANCELLED" to "Cancelled"
                                        ).forEach { (segKey, segLabel) ->
                                            val sel = bookingSegment == segKey
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .then(
                                                        if (sel) Modifier.background(activePillBg)
                                                        else Modifier
                                                    )
                                                    .clickable { bookingSegment = segKey },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = segLabel,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (sel) activePillFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                if (filteredBookings.isEmpty()) {
                                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = when (bookingSegment) {
                                                "UPCOMING" -> "No upcoming bookings yet. Tap any companion to reserve a safe meetup."
                                                "COMPLETED" -> "No completed sessions yet."
                                                else -> "No cancelled bookings."
                                            },
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 165.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(filteredBookings, key = { it.id }) { booking ->
                                            val isConfirmed = booking.status == "CONFIRMED"
                                            val isCompleted = booking.status == "COMPLETED"
                                            val isCancelled = booking.status == "CANCELLED"
                                            val badgeColor = when {
                                                isConfirmed -> EmeraldOnline
                                                isCompleted -> VioletVibrant
                                                isCancelled -> CoralDanger
                                                else -> AmberGold
                                            }
                                            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        BondAvatar(
                                                            name = booking.sellerName,
                                                            size = 48.dp,
                                                            online = isConfirmed
                                                        )
                                                        Spacer(Modifier.width(12.dp))
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = booking.sellerName,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                            Text(
                                                                text = booking.listingTitle,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                        Surface(
                                                            color = badgeColor.copy(alpha = 0.18f),
                                                            shape = RoundedCornerShape(50),
                                                            modifier = Modifier.border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                                                        ) {
                                                            Text(
                                                                text = booking.status.lowercase().replaceFirstChar { it.uppercase() },
                                                                color = badgeColor,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.SemiBold,
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(15.dp))
                                                            Spacer(Modifier.width(6.dp))
                                                            Text(
                                                                text = "${booking.dateLabel} (${booking.hours}h)",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = bondTextPrimary()
                                                            )
                                                        }
                                                        Text(
                                                            text = "₹${booking.totalInr}",
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = bondTextPrimary()
                                                        )
                                                    }

                                                    if (isCompleted && booking.reviewRating > 0) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(15.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                            Text(
                                                                text = "${booking.reviewRating}.0 • ${booking.reviewText.ifBlank { "Rated session" }}",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = AmberGold
                                                            )
                                                        }
                                                    }

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        if (isConfirmed || booking.status == "PENDING") {
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(48.dp)
                                                                    .clip(RoundedCornerShape(50))
                                                                    .background(activePillBg)
                                                                    .clickable { onChatSeller(booking.sellerId, booking.sellerName) },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text("Chat", color = activePillFg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(48.dp)
                                                                    .clip(RoundedCornerShape(50))
                                                                    .background(bondSoftSurface(0.08f, 0.88f))
                                                                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                                                    .clickable { rescheduleTarget = booking },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text("Reschedule", color = bondTextPrimary(), style = MaterialTheme.typography.labelLarge)
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(48.dp)
                                                                    .clip(RoundedCornerShape(50))
                                                                    .background(EmeraldOnline.copy(alpha = 0.16f))
                                                                    .border(1.dp, EmeraldOnline.copy(alpha = 0.4f), RoundedCornerShape(50))
                                                                    .clickable { viewBookingDetail = booking },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text("Details", color = EmeraldOnline, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                                            }
                                                        } else if (isCompleted) {
                                                            val allListings = (listingsState as? UiState.Success)?.data.orEmpty()
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(48.dp)
                                                                    .clip(RoundedCornerShape(50))
                                                                    .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                                                    .clickable {
                                                                        val target = allListings.firstOrNull { it.id == booking.listingId || it.sellerId == booking.sellerId }
                                                                        if (target != null) bookingTarget = target else onChatSeller(booking.sellerId, booking.sellerName)
                                                                    },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text("Book Again", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .height(48.dp)
                                                                    .clip(RoundedCornerShape(50))
                                                                    .background(bondSoftSurface(0.08f, 0.88f))
                                                                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                                                    .clickable { reviewTarget = booking },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = if (booking.reviewRating > 0) "Edit Review" else "Leave Review",
                                                                    color = bondTextPrimary(),
                                                                    style = MaterialTheme.typography.labelLarge
                                                                )
                                                            }
                                                        } else {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(48.dp)
                                                                    .clip(RoundedCornerShape(50))
                                                                    .background(bondSoftSurface(0.08f, 0.88f))
                                                                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                                                    .clickable { viewBookingDetail = booking },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text("View Receipt", color = bondTextPrimary(), style = MaterialTheme.typography.labelLarge)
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
        }

            // Floating "+ Become a Companion" Pill Button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 18.dp, bottom = 92.dp)
                    .height(48.dp)
                    .shadow(12.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(if (isDark) Color.White else Color(0xFF0B0B0D))
                    .clickable { showCreateListing = true }
                    .padding(horizontal = 18.dp)
                    .testTag("create_listing_fab"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = if (isDark) Color(0xFF09090B) else Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Become a Companion",
                        color = if (isDark) Color(0xFF09090B) else Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
    }

    // Filter screen renders via UnifiedFiltersFullScreen above

    if (reportTarget != null) {
        var reason by remember { mutableStateOf("Misleading listing or safety concern") }
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text("Report Listing") },
            text = {
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Details") })
            },
            confirmButton = {
                Button(onClick = {
                    onReportListing(reportTarget!!.id, reason)
                    reportTarget = null
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { reportTarget = null }) { Text("Cancel") } }
        )
    }

    if (rescheduleTarget != null) {
        val bk = rescheduleTarget!!
        var slotInput by remember { mutableStateOf("Tomorrow • 6:00 PM") }
        AlertDialog(
            onDismissRequest = { rescheduleTarget = null },
            title = { Text("Reschedule Session") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Current: ${bk.dateLabel}", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = slotInput,
                        onValueChange = { slotInput = it },
                        label = { Text("New Date & Time") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (slotInput.isNotBlank()) {
                        onRescheduleBooking(bk.id, slotInput.trim())
                        rescheduleTarget = null
                    }
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { rescheduleTarget = null }) { Text("Cancel") } }
        )
    }

    // Review flow renders via full-screen RateExperienceFullScreen above

    if (viewBookingDetail != null) {
        val bk = viewBookingDetail!!
        AlertDialog(
            onDismissRequest = { viewBookingDetail = null },
            title = { Text("Booking Details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${bk.sellerName} • ${bk.listingTitle}", style = MaterialTheme.typography.titleSmall)
                    Text("Slot: ${bk.dateLabel} (${bk.hours} hrs)", style = MaterialTheme.typography.bodySmall)
                    Text("Total: ₹${bk.totalInr} • Paid: ₹${bk.advancePaidInr} (${bk.paymentMethod})", style = MaterialTheme.typography.bodySmall)
                    Text("Ref: ${bk.paymentRef.ifBlank { "UPI" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Status: ${bk.status}", style = MaterialTheme.typography.labelMedium, color = EmeraldOnline)
                }
            },
            confirmButton = {
                if (bk.status == "CONFIRMED") {
                    Button(onClick = {
                        onCompleteBooking(bk.id)
                        viewBookingDetail = null
                    }) { Text("Mark Completed") }
                } else {
                    TextButton(onClick = { viewBookingDetail = null }) { Text("Close") }
                }
            },
            dismissButton = {
                if (bk.status == "CONFIRMED") {
                    TextButton(onClick = {
                        if (onOpenCancelBooking != null) {
                            onOpenCancelBooking(bk)
                        } else {
                            onCancelBooking(bk.id)
                        }
                        viewBookingDetail = null
                    }) { Text("Cancel Booking", color = CoralDanger) }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompanionDetailFullScreen(
    listing: CompanionListing,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onChat: () -> Unit,
    onBookNow: () -> Unit,
    onReport: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    BondAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 100.dp)
            ) {
                // Hero Image Banner with floating Back / Heart / Share icons
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_companion_banner),
                        contentDescription = listing.sellerName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        MidnightBg.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                    .clickable(onClick = onToggleFavorite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite companion",
                                    tint = if (isFavorite) RoseAccent else Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                    .clickable {
                                        runCatching {
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "Check out ${listing.sellerName} (${listing.category}) on BondChat • ₹${listing.hourlyRateInr}/hr in ${listing.city}"
                                                )
                                            }
                                            context.startActivity(Intent.createChooser(share, "Share Companion"))
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share companion", tint = bondTextPrimary())
                            }
                        }
                    }

                    Box(modifier = Modifier.align(Alignment.Center)) {
                        BondAvatar(name = listing.sellerName, size = 104.dp, verified = listing.verified, online = true)
                    }
                }

                // Bottom Sheet Content Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-24).dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(bondBorderColor())
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(listing.sellerName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            if (listing.verified) {
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = CyanVerified, modifier = Modifier.size(20.dp))
                            }
                        }
                        Surface(
                            color = EmeraldOnline.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "• Online",
                                color = EmeraldOnline,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "${listing.city}, India • Verified Public Meetup Host",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${listing.rating}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.width(4.dp))
                        Text("(${listing.reviewCount} reviews)", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = VioletPrimary.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                        ) {
                            Text(
                                text = listing.category,
                                color = bondAccentText(),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = "₹${listing.hourlyRateInr}/hr • ₹${listing.dailyRateInr}/day",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                    }

                    HorizontalDivider(color = bondBorderColor())

                    Text("About ${listing.sellerName.substringBefore(" ")}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = listing.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        color = EmeraldOnline.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.4f), RoundedCornerShape(50))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Available • ${listing.availability}",
                                color = EmeraldOnline,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Featured Review Glass Card
                    BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(5) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(
                                text = "Rahul S. • Verified Booking",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Super friendly, punctual, and great conversationalist for coffee & city events!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listing.services.forEach { svc ->
                            Surface(
                                color = bondSoftSurface(0.06f, 0.88f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                            ) {
                                Text(svc, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                            }
                        }
                    }

                    TextButton(
                        onClick = onReport,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Default.Report, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Report Listing", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Sticky Bottom Bar: Message | Book Now (solid Red CTA)
            val isDetailDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(if (isDetailDark) Color(0xFF141418) else Color.White)
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDetailDark) Color(0xFF222228) else Color(0xFFF3F4F6))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(18.dp))
                        .clickable(onClick = onChat),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Message", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .height(52.dp)
                        .shadow(10.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFFEF4444))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFEF4444))
                        .clickable(onClick = onBookNow),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Book Now", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookCompanionFullScreen(
    listing: CompanionListing,
    onBack: () -> Unit,
    onOpenSafetyInfo: () -> Unit,
    onConfirmBooking: (String, Int, String, String) -> Unit
) {
    BackHandler { onBack() }

    val upcomingDays = remember {
        val dowFmt = SimpleDateFormat("EEE", Locale.ENGLISH)
        val domFmt = SimpleDateFormat("d", Locale.ENGLISH)
        val labelFmt = SimpleDateFormat("EEE d MMM", Locale.ENGLISH)
        (0..4).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, offset) }
            Triple(dowFmt.format(cal.time), domFmt.format(cal.time), labelFmt.format(cal.time))
        }
    }

    var selectedDayIndex by remember { mutableIntStateOf(1) }
    val timeSlots = listOf("4:00 PM", "6:00 PM", "8:00 PM", "10:00 PM")
    var selectedTime by remember { mutableStateOf("6:00 PM") }
    var isFullDay by remember { mutableStateOf(false) }
    var hours by remember { mutableIntStateOf(2) }
    var paymentMethod by remember { mutableStateOf("UPI") }
    var upiId by remember { mutableStateOf("user@okaxis") }
    var showPaymentPicker by remember { mutableStateOf(false) }

    val effectiveHours = if (isFullDay) 8 else hours
    val subtotal = if (isFullDay) listing.dailyRateInr else listing.hourlyRateInr * hours
    val platformFee = 49
    val totalAmount = subtotal + platformFee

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
            // Top bar: < | Book Companion | (i)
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
                Text("Book Companion", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onOpenSafetyInfo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Safety Info", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                }
            }

            // Selected Companion Summary Card matching Image 3
            BondGlassCard(cornerRadius = 22.dp, glowAlpha = 0.3f, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BondAvatar(name = listing.sellerName, size = 56.dp, verified = listing.verified)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(listing.sellerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(listing.category, style = MaterialTheme.typography.bodySmall, color = bondAccentText())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${listing.rating} (${listing.reviewCount} reviews)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("₹${listing.hourlyRateInr}/hr", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(
                            color = EmeraldOnline.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(50))
                        ) {
                            Text(
                                "Selected",
                                color = EmeraldOnline,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // 5-Day Date Selector Strip matching Image 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                upcomingDays.forEachIndexed { idx, (dow, dom, _) ->
                    val selected = selectedDayIndex == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .then(
                                if (selected) Modifier.shadow(14.dp, RoundedCornerShape(18.dp), ambientColor = VioletVibrant)
                                else Modifier
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) Brush.verticalGradient(listOf(VioletVibrant, VioletPrimary))
                                else Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f)))
                            )
                            .border(1.dp, if (selected) Color.White.copy(alpha = 0.4f) else bondBorderColor(), RoundedCornerShape(18.dp))
                            .clickable { selectedDayIndex = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                dow,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                dom,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = bondTextPrimary()
                            )
                        }
                    }
                }
            }

            // Time Slot Pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(timeSlots) { slot ->
                    BondChoicePill(
                        label = slot,
                        selected = selectedTime == slot,
                        onClick = { selectedTime = slot }
                    )
                }
            }

            // Hourly / Full Day Segmented Switch
            BondGlassCard(cornerRadius = 50.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    listOf(false to "Hourly", true to "Full Day").forEach { (full, lbl) ->
                        val selected = isFullDay == full
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .then(
                                    if (selected) Modifier.background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                    else Modifier
                                )
                                .clickable { isFullDay = full },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Duration Stepper Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isFullDay) "Duration: Full Day (8 Hours)" else "Duration: $hours Hours",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (!isFullDay) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bondSoftSurface(0.08f, 0.88f))
                                .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                                .clickable { if (hours > 1) hours -= 1 },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease hours", tint = bondTextPrimary())
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(bondSoftSurface(0.08f, 0.88f))
                                .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                                .clickable { if (hours < 10) hours += 1 },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase hours", tint = bondTextPrimary())
                        }
                    }
                }
            }

            // Itemized Fee Breakdown + Payment Method Card
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            if (isFullDay) "Full Day Pass" else "$hours Hours × ₹${listing.hourlyRateInr}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("₹$subtotal", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Platform Fee", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$platformFee", style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("₹$totalAmount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        color = bondSoftSurface(0.06f, 0.88f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showPaymentPicker = !showPaymentPicker }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Payments, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = when (paymentMethod) {
                                            "UPI" -> "UPI / Wallet • Google Pay / PhonePe"
                                            "RAZORPAY_CARD" -> "Razorpay • Credit / Debit Card"
                                            else -> "NetBanking • Indian Banks"
                                        },
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (showPaymentPicker) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("UPI" to "UPI (GPay/PhonePe)", "RAZORPAY_CARD" to "Card", "RAZORPAY_NETBANKING" to "NetBanking").forEach { (k, lbl) ->
                                FilterChip(selected = paymentMethod == k, onClick = { paymentMethod = k }, label = { Text(lbl) })
                            }
                        }
                        OutlinedTextField(
                            value = upiId,
                            onValueChange = { upiId = it },
                            label = { Text(if (paymentMethod == "UPI") "UPI ID (e.g. user@okaxis)" else "Reference / Last 4") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Confirm & Pay CTA Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(18.dp, RoundedCornerShape(22.dp), ambientColor = VioletVibrant, spotColor = VioletPrimary)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary, VioletElectric)))
                    .clickable {
                        val dateStr = "${upcomingDays[selectedDayIndex].third} • $selectedTime"
                        onConfirmBooking(dateStr, effectiveHours, paymentMethod, upiId)
                    }
                    .testTag("confirm_upi_booking_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Confirm & Pay ₹$totalAmount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Secure 256-bit SSL encrypted payment",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BecomeCompanionFullScreen(
    currentUserId: String,
    categories: List<String>,
    initialListing: CompanionListing? = null,
    onBack: () -> Unit,
    onSubmit: (CompanionListing) -> Unit
) {
    BackHandler { onBack() }

    var title by remember(initialListing) { mutableStateOf(initialListing?.title.orEmpty()) }
    var category by remember(initialListing) { mutableStateOf(initialListing?.category ?: categories.firstOrNull() ?: "Event Partner") }
    var city by remember(initialListing) { mutableStateOf(initialListing?.city ?: "Mumbai") }
    var hourlyText by remember(initialListing) { mutableStateOf((initialListing?.hourlyRateInr ?: 799).toString()) }
    var dailyText by remember(initialListing) { mutableStateOf((initialListing?.dailyRateInr ?: 4500).toString()) }
    var selectedDays by remember(initialListing) {
        val parsed = initialListing?.availability?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.toSet()
        mutableStateOf(if (!parsed.isNullOrEmpty()) parsed else setOf("Fri", "Sat", "Sun"))
    }
    var desc by remember(initialListing) { mutableStateOf(initialListing?.description.orEmpty()) }
    var kycReady by remember(initialListing) { mutableStateOf(initialListing?.verified ?: true) }

    val completedSteps = (if (title.trim().length >= 3) 1 else 0) +
        (if ((hourlyText.toIntOrNull() ?: 0) >= 100 && selectedDays.isNotEmpty()) 1 else 0) +
        (if (desc.trim().length >= 10) 1 else 0)
    val currentStep = completedSteps.coerceIn(1, 3)
    val progressPct = when {
        completedSteps == 0 -> 33
        completedSteps == 1 -> 66
        completedSteps == 2 -> 66
        else -> 100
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
                    text = if (initialListing != null) "Edit Listing" else "Become a Companion",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Progress bar matching Image 5 ("Step 2 of 3 • 66%")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Step $currentStep of 3", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
                    Text("$progressPct%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondAccentText())
                }
                LinearProgressIndicator(
                    progress = { progressPct / 100f },
                    color = bondAccentText(),
                    trackColor = Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                )
            }

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Experience Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { cat ->
                            BondChoicePill(
                                label = cat,
                                selected = category == cat,
                                onClick = { category = cat }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Headline (e.g. Weekend Coffee & Museum Buddy)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = bondSoftSurface(0.05f, 0.88f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.03f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pricing (INR ₹)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = hourlyText,
                            onValueChange = { hourlyText = it.filter(Char::isDigit).take(5) },
                            label = { Text("Hourly Rate (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dailyText,
                            onValueChange = { dailyText = it.filter(Char::isDigit).take(6) },
                            label = { Text("Daily Rate (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Weekly Availability", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                            val isOn = day in selectedDays
                            BondChoicePill(
                                label = day,
                                selected = isOn,
                                onClick = {
                                    selectedDays = if (isOn && selectedDays.size > 1) selectedDays - day else selectedDays + day
                                }
                            )
                        }
                    }
                }
            }

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Introduction & Boundaries", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${desc.length}/300", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it.take(300) },
                        placeholder = { Text("Share your vibe, hobbies, and strictly platonic public meetup guidelines...") },
                        minLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        color = EmeraldOnline.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, EmeraldOnline.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .clickable { kycReady = !kycReady }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Identity Verification (KYC)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (kycReady) "18+ Government ID & Platonic Pledge Verified" else "Tap to confirm 18+ Platonic Pledge",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (kycReady) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Confirmed", tint = EmeraldOnline)
                            }
                        }
                    }
                }
            }

            BondGlowButton(
                text = if (initialListing != null) "Save Changes" else "Submit Listing",
                onClick = {
                    val safeTitle = title.trim().ifBlank { "$category in ${city.ifBlank { "Mumbai" }}" }
                    val safeDesc = desc.trim().ifBlank { "Strictly platonic public cafe, museum, or event companionship." }
                    val base = initialListing ?: CompanionListing(sellerId = currentUserId)
                    onSubmit(
                        base.copy(
                            sellerId = currentUserId,
                            title = safeTitle,
                            category = category,
                            city = city.ifBlank { "Mumbai" },
                            hourlyRateInr = (hourlyText.toIntOrNull() ?: 799).coerceIn(100, 50000),
                            dailyRateInr = (dailyText.toIntOrNull() ?: 4500).coerceIn(500, 250000),
                            description = safeDesc,
                            services = base.services.ifEmpty { listOf("Public Meetup", "Conversation", "Event Support") },
                            availability = selectedDays.joinToString(", "),
                            verified = kycReady
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun CompanionGridCard(
    listing: CompanionListing,
    onCardClick: () -> Unit,
    onBookClick: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val cardBg = if (isDark) Color(0xFF1C1C22) else Color.White
    val cardBorder = if (isDark) Color(0xFF2D2D36) else Color(0xFFE5E7EB)
    val paletteColors = remember(listing.category) {
        when (listing.category) {
            "Girlfriend Experience" -> listOf(Color(0xFF27272A), Color(0xFF09090B))
            "Boyfriend Experience" -> listOf(Color(0xFF1F1F24), Color(0xFF09090B))
            "Emotional Companion" -> listOf(Color(0xFF3F3F46), Color(0xFF141418))
            else -> listOf(Color(0xFF27272A), Color(0xFF111114))
        }
    }

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onCardClick)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(paletteColors))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_companion_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.3f,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.align(Alignment.Center)) {
                    BondAvatar(
                        name = listing.sellerName,
                        size = 64.dp,
                        online = true,
                        verified = listing.verified
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(11.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            "${listing.rating} (${listing.reviewCount})",
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = listing.sellerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (listing.verified) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.Verified, contentDescription = "Verified", tint = CyanVerified, modifier = Modifier.size(15.dp))
                }
            }

            Text(
                text = "Online • ${listing.city}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "₹${listing.hourlyRateInr}/hr",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = bondTextPrimary()
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onBookClick)
                        .testTag("book_companion_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFEF4444))
                            .padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Book Now",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
