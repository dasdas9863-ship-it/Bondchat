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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CompanionListing
import com.example.data.model.RentalHubItem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

data class RentHubCategoryInfo(
    val title: String,
    val countLabel: String,
    val icon: ImageVector,
    val accent: Color
)

fun CompanionListing.toRentalHubItemOrNull(): RentalHubItem? {
    val hubCategories = setOf("Home & Rooms", "Bikes & Cars", "Cameras & Gear", "Party Venues")
    if (category !in hubCategories) return null
    val defaultPhoto = when (category) {
        "Home & Rooms", "Party Venues" -> R.drawable.img_room_1bhk_1797600624047
        else -> null
    }
    return RentalHubItem(
        id = id,
        title = title,
        category = category,
        subCategory = services.firstOrNull() ?: "Verified",
        locality = city,
        city = city,
        distanceKm = 1.5,
        priceInr = hourlyRateInr,
        priceUnit = if (category == "Home & Rooms") "/mo" else "/hr",
        depositInr = dailyRateInr,
        amenities = services.ifEmpty { listOf("Verified", "Instant Chat") },
        ownerUid = sellerId,
        ownerName = sellerName,
        ownerBadge = if (verified) "Owner Verified" else "Listed Host",
        ownerVerified = verified,
        rating = rating,
        photoResId = defaultPhoto,
        ctaPrimary = "Schedule Visit",
        description = description
    )
}

@Composable
fun RentHubExploreSection(
    selectedCity: String,
    companionCount: Int,
    trendingProperty: RentalHubItem?,
    onSelectCategory: (String) -> Unit,
    onSelectTrending: (RentalHubItem) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val cardBg = if (isDark) Color(0xFF1C1C22) else Color.White
    val cardBorder = if (isDark) Color(0xFF2D2D36) else Color(0xFFE5E7EB)
    val categories = remember(companionCount) {
        listOf(
            RentHubCategoryInfo("Home & Rooms", "124 listings", Icons.Default.Home, if (isDark) Color.White else Color(0xFF0B0B0D)),
            RentHubCategoryInfo("Companion", "${companionCount.coerceAtLeast(38)} profiles", Icons.Default.Person, Color(0xFFEF4444)),
            RentHubCategoryInfo("Bikes & Cars", "62 vehicles", Icons.Default.DirectionsCar, Color(0xFF3B82F6)),
            RentHubCategoryInfo("Event Partner", "29 partners", Icons.Default.Favorite, Color(0xFFEC4899)),
            RentHubCategoryInfo("Cameras & Gear", "18 items", Icons.Default.CameraAlt, Color(0xFF10B981)),
            RentHubCategoryInfo("Party Venues", "12 halls", Icons.Default.Celebration, Color(0xFFF59E0B))
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Explore Categories",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = bondTextPrimary()
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            categories.chunked(2).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { cat ->
                        Surface(
                            color = cardBg,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectCategory(cat.title) }
                                .testTag("renthub_cat_${cat.title.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(cat.accent.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(cat.icon, contentDescription = null, tint = cat.accent, modifier = Modifier.size(20.dp))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        cat.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        cat.countLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        trendingProperty?.let { item ->
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Trending Nearby", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text(
                    text = selectedCity,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFEF4444)
                )
            }

            Surface(
                color = cardBg,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectTrending(item) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF18181B)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.photoResId != null) {
                            Image(
                                painter = painterResource(id = item.photoResId),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Default.Home, contentDescription = null, tint = Color.White)
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text(
                            text = "${item.locality} • ₹${item.priceInr}${item.priceUnit}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(13.dp))
                            Text(item.ownerBadge, style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFEF4444))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text("Book", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeAndRoomsFullScreen(
    categoryTitle: String,
    items: List<RentalHubItem>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenDetail: (RentalHubItem) -> Unit,
    onMessageOwner: (RentalHubItem) -> Unit
) {
    BackHandler { onBack() }
    val subFilters = remember(categoryTitle, items) {
        when (categoryTitle) {
            "Home & Rooms" -> listOf("All", "1BHK / 2BHK", "PG / Hostel", "Private Room", "Studio")
            "Party Venues" -> listOf("All", "Rooftops", "Private Cafés", "Terraces", "Halls")
            "Bikes & Cars" -> listOf("All", "Scooters", "Bikes", "Cars", "Electric EV")
            else -> (listOf("All") + items.map { it.subCategory }).distinct()
        }
    }
    var selectedSubFilter by remember { mutableStateOf("All") }
    var verifiedOnly by remember { mutableStateOf(false) }

    val filteredItems = remember(items, selectedSubFilter, verifiedOnly) {
        items.filter { item ->
            val subMatch = selectedSubFilter == "All" || item.subCategory.equals(selectedSubFilter, true)
            val verMatch = !verifiedOnly || item.ownerVerified
            subMatch && verMatch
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
            // Top bar: < | Category Title | Filter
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
                        .testTag("category_list_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(categoryTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text("BondChat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (verifiedOnly) VioletPrimary.copy(alpha = 0.35f) else bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, if (verifiedOnly) VioletVibrant else bondBorderColor(), CircleShape)
                        .clickable { verifiedOnly = !verifiedOnly },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Tune, contentDescription = "Toggle Verified Only", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(subFilters) { pill ->
                    BondChoicePill(label = pill, selected = selectedSubFilter == pill, onClick = { selectedSubFilter = pill })
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    val isFav = item.id in favoriteIds
                    val isVenue = categoryTitle == "Party Venues"
                    val isVehicle = categoryTitle == "Bikes & Cars"
                    BondGlassCard(
                        cornerRadius = 24.dp,
                        onClick = { onOpenDetail(item) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(174.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(VioletPrimary.copy(alpha = 0.25f))
                            ) {
                                if (item.photoResId != null) {
                                    Image(
                                        painter = painterResource(id = item.photoResId),
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                if (isVehicle && item.subCategory == "Electric EV")
                                                    Brush.linearGradient(listOf(Color(0xFF27272A), Color(0xFF09090B)))
                                                else
                                                    Brush.linearGradient(listOf(Color(0xFF3F3F46), VioletPrimary))
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                item.subCategory == "Electric EV" -> Icons.Default.ElectricBolt
                                                isVenue -> Icons.Default.Celebration
                                                isVehicle -> Icons.Default.DirectionsCar
                                                else -> Icons.Default.CameraAlt
                                            },
                                            contentDescription = item.title,
                                            tint = Color.White.copy(alpha = 0.9f),
                                            modifier = Modifier.size(58.dp)
                                        )
                                    }
                                }
                                // Top-left Badge (Popular for Venues, Verified for Vehicles/Homes)
                                Surface(
                                    color = if (isVenue && item.popular) VioletPrimary else Color.White.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (isVenue && item.popular) {
                                            Text("Popular", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                        } else {
                                            Text(item.ownerBadge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF1F2937))
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                                // Top-right: Rating pill for Vehicles, Bookmark/Favorite circle otherwise
                                if (isVehicle) {
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                            Text("${item.rating} (${item.reviewCount})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable { onToggleFavorite(item.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.9f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isVenue) {
                                                    if (isFav) Icons.Default.Bookmark else Icons.Default.BookmarkBorder
                                                } else {
                                                    if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder
                                                },
                                                contentDescription = "Save listing",
                                                tint = if (isFav) {
                                                    if (isVenue) VioletPrimary else RoseAccent
                                                } else VioletPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                if (isVenue && item.capacityLabel.isNotBlank()) {
                                    Text(item.capacityLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(15.dp))
                                        Text("${item.rating} (${item.reviewCount} reviews)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                        Text(item.locality, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                val chipList = if (isVehicle && item.specs.isNotEmpty()) item.specs else item.amenities.take(3)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(chipList) { chip ->
                                        Surface(
                                            color = bondSoftSurface(0.06f, 0.88f),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(10.dp))
                                        ) {
                                            Text(
                                                text = chip,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.92f),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text("₹${item.priceInr}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                                    Text(item.priceUnit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 2.dp))
                                }

                                val ctaLabel = when {
                                    isVenue -> "Book Venue"
                                    isVehicle -> "Rent Now"
                                    else -> item.ctaPrimary
                                }
                                Surface(
                                    color = VioletPrimary,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .shadow(10.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            if (ctaLabel == "Message") onMessageOwner(item) else onOpenDetail(item)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (ctaLabel == "Message") Icons.AutoMirrored.Filled.Chat else Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(ctaLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyRentalDetailScreen(
    item: RentalHubItem,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onChatOwner: (RentalHubItem) -> Unit,
    onCallOwner: (RentalHubItem) -> Unit,
    onBookVisit: (RentalHubItem, String) -> Unit,
    onOpenScheduleVisit: (RentalHubItem) -> Unit = {},
    onOpenRentalAgreement: (RentalHubItem) -> Unit = {}
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showVisitDialog by remember { mutableStateOf(false) }
    var selectedVisitSlot by remember { mutableStateOf("Tomorrow, 5:00 PM") }

    BondAmbientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 96.dp)
            ) {
                // Full-bleed Photo Header
                Box(modifier = Modifier.fillMaxWidth().height(310.dp)) {
                    if (item.photoResId != null) {
                        Image(
                            painter = painterResource(id = item.photoResId),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(Color(0xFF27272A), VioletPrimary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = item.title, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(72.dp))
                        }
                    }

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
                                .background(Color.Black.copy(alpha = 0.48f))
                                .clickable(onClick = onBack)
                                .testTag("property_detail_back_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.48f))
                                    .clickable(onClick = onToggleFavorite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite property",
                                    tint = if (isFavorite) RoseAccent else Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.48f))
                                    .clickable {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "Check out ${item.title} in ${item.locality} for ₹${item.priceInr}${item.priceUnit} on BondChat!")
                                        }
                                        runCatching { context.startActivity(Intent.createChooser(share, "Share Listing")) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share listing", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
                    ) {
                        Text(
                            text = "1/${item.photoCount}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                // Rounded Dark Sheet Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        color = EmeraldOnline.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.55f), RoundedCornerShape(50))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(EmeraldOnline))
                            Text("Available Now", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = EmeraldOnline)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                            Text(
                                text = "${item.locality} • ${item.distanceKm} km away",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "₹${item.priceInr}${if (item.priceUnit == "/mo") "/month" else item.priceUnit}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = bondAccentText()
                        )
                        Text(
                            text = "Deposit: ₹${item.depositInr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (item.description.isNotBlank()) {
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = bondTextSecondary()
                        )
                    }

                    // Amenities Grid
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Amenities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item.amenities.forEach { amenity ->
                                val amIcon = when {
                                    amenity.contains("WiFi", true) -> Icons.Default.Wifi
                                    amenity.contains("AC", true) -> Icons.Default.AcUnit
                                    amenity.contains("Kitchen", true) || amenity.contains("Food", true) -> Icons.Default.Kitchen
                                    amenity.contains("Park", true) -> Icons.Default.LocalParking
                                    else -> Icons.Default.Weekend
                                }
                                BondGlassCard(cornerRadius = 16.dp) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(amIcon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                                        Text(amenity, style = MaterialTheme.typography.labelLarge, color = bondTextPrimary())
                                    }
                                }
                            }
                        }
                    }

                    // Owner Card
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BondAvatar(
                                name = item.ownerName,
                                colorHex = "#6366F1",
                                size = 50.dp,
                                online = true,
                                verified = item.ownerVerified
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(item.ownerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    if (item.ownerVerified) {
                                        Icon(Icons.Default.Verified, contentDescription = "Verified Owner", tint = CyanVerified, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text("Verified Owner • Replies fast", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(15.dp))
                                    Text("${item.rating}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(bondSoftSurface(0.08f, 0.88f))
                                    .border(1.dp, bondBorderColor(), CircleShape)
                                    .clickable { onCallOwner(item) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "Call owner", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    // Digital Rental Agreement row
                    BondGlassCard(
                        cornerRadius = 18.dp,
                        onClick = { onOpenRentalAgreement(item) },
                        modifier = Modifier.fillMaxWidth().testTag("open_rental_agreement_row")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Rental Agreement • E-Sign Ready", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Text("Review lease terms & sign digitally", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text("View >", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondAccentText())
                        }
                    }
                }
            }

            // Sticky Bottom CTA Bar
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF0A0314).copy(alpha = 0.96f))))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onChatOwner(item) },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(0.95f).height(54.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Chat Owner", fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                }

                BondGlowButton(
                    text = "Book Visit",
                    onClick = { onOpenScheduleVisit(item) },
                    modifier = Modifier.weight(1.1f).testTag("property_book_visit_button")
                )
            }
        }
    }

    if (showVisitDialog) {
        val slots = listOf("Today, 5:00 PM", "Tomorrow, 11:00 AM", "Tomorrow, 5:00 PM", "This Weekend, 4:00 PM")
        AlertDialog(
            onDismissRequest = { showVisitDialog = false },
            title = { Text("Schedule Property Visit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose a convenient time to visit ${item.title} with ${item.ownerName}:", style = MaterialTheme.typography.bodySmall)
                    slots.forEach { slot ->
                        Surface(
                            color = if (selectedVisitSlot == slot) VioletPrimary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (selectedVisitSlot == slot) VioletVibrant else bondBorderColor(),
                                    RoundedCornerShape(12.dp)
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedVisitSlot = slot }
                        ) {
                            Text(
                                text = slot,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = bondTextPrimary(),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showVisitDialog = false
                        onBookVisit(item, selectedVisitSlot)
                    }
                ) { Text("Confirm Visit") }
            },
            dismissButton = {
                TextButton(onClick = { showVisitDialog = false }) { Text("Cancel") }
            }
        )
    }
}
