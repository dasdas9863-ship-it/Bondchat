package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FriendRequest
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryDeep
import com.example.ui.theme.VioletVibrant

// =====================================================================
// 1. Friends & Nearby People Screen
// =====================================================================

private data class NearbySuggestion(
    val userId: String,
    val name: String,
    val age: Int,
    val distanceKm: String,
    val area: String,
    val mutuals: Int,
    val accentHex: String
)

@Composable
fun FriendsAndNearbyFullScreen(
    city: String,
    pendingRequests: List<FriendRequest>,
    nearbyProfiles: List<UserProfile>,
    onBack: () -> Unit,
    onAcceptRequest: (FriendRequest) -> Unit,
    onDeclineRequest: (FriendRequest) -> Unit,
    onAddFriend: (uid: String, name: String) -> Unit
) {
    BackHandler { onBack() }
    val requestedIds = remember { mutableStateListOf<String>() }

    val cards = remember(nearbyProfiles, city) {
        if (nearbyProfiles.isNotEmpty()) {
            nearbyProfiles.take(6).mapIndexed { i, p ->
                NearbySuggestion(
                    userId = p.userId,
                    name = p.displayName.substringBefore(" "),
                    age = p.age.coerceAtLeast(19),
                    distanceKm = "%.1f km".format(0.7 + i * 0.5),
                    area = p.city.ifBlank { city.ifBlank { "Nearby" } },
                    mutuals = (2 + i),
                    accentHex = listOf("#7C3AED", "#EC4899", "#0EA5E9", "#059669")[i % 4]
                )
            }
        } else {
            listOf(
                NearbySuggestion("demo_aisha", "Aisha", 23, "0.8 km", city.ifBlank { "Agartala" }, 4, "#EC4899"),
                NearbySuggestion("demo_riya", "Riya", 24, "1.2 km", city.ifBlank { "Agartala" }, 3, "#7C3AED"),
                NearbySuggestion("demo_kabir", "Kabir", 26, "1.9 km", city.ifBlank { "Agartala" }, 2, "#0EA5E9"),
                NearbySuggestion("demo_meera", "Meera", 22, "2.4 km", "Krishnanagar", 5, "#059669"),
                NearbySuggestion("demo_dev", "Dev", 25, "2.9 km", "Banamalipur", 3, "#D97706")
            )
        }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("nearby_friends_back")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Friends & Nearby", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Surface(color = bondSoftSurface(0.10f, 0.9f), shape = RoundedCornerShape(50), modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(city.ifBlank { "Nearby" }, style = MaterialTheme.typography.labelSmall, color = bondTextPrimary(), maxLines = 1)
                    }
                }
            }

            // Friend Requests
            if (pendingRequests.isNotEmpty()) {
                Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Friend Requests (${pendingRequests.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    pendingRequests.forEach { req ->
                        BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    BondAvatar(name = req.fromName, size = 48.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(req.fromName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                        Text("Wants to connect on BondChat", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { onAcceptRequest(req) },
                                        colors = ButtonDefaults.buttonColors(containerColor = VioletVibrant),
                                        shape = RoundedCornerShape(50),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("Accept", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Surface(
                                        color = bondSoftSurface(0.10f, 0.88f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onDeclineRequest(req) }
                                    ) {
                                        Text("Delete", color = bondTextSecondary(), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Nearest People Around You Card
            BondGlassCard(
                cornerRadius = 22.dp,
                glowAlpha = 0.25f,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Nearest People Around You", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Surface(color = EmeraldOnline.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                            Text("● Within 3 km", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(cards, key = { it.userId }) { person ->
                            val isRequested = person.userId in requestedIds
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(108.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(bondSoftSurface(0.08f, 0.9f))
                                    .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(color = Color.Black.copy(alpha = 0.5f), shape = RoundedCornerShape(50)) {
                                    Text(person.distanceKm, fontSize = 9.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                BondAvatar(name = person.name, colorHex = person.accentHex, size = 48.dp, online = true)
                                Text("${person.name}, ${person.age}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary(), maxLines = 1)
                                Button(
                                    onClick = {
                                        if (!isRequested) {
                                            requestedIds.add(person.userId)
                                            onAddFriend(person.userId, person.name)
                                        }
                                    },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isRequested) EmeraldOnline else VioletVibrant),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier.fillMaxWidth().height(34.dp)
                                ) {
                                    Text(if (isRequested) "Sent" else "Add +", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // More Friend Suggestions
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("More Friend Suggestions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                cards.forEach { person ->
                    val isRequested = person.userId in requestedIds
                    BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                BondAvatar(name = person.name, colorHex = person.accentHex, size = 44.dp)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(person.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Text("${person.area} • ${person.mutuals} mutual friends", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                                }
                            }
                            Surface(
                                color = if (isRequested) bondSoftSurface(0.12f, 0.9f) else VioletVibrant,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        if (!isRequested) {
                                            requestedIds.add(person.userId)
                                            onAddFriend(person.userId, person.name)
                                        }
                                    }
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (isRequested) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        if (isRequested) "Requested" else "Add Friend",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRequested) bondTextSecondary() else Color.White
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

// =====================================================================
// 2. Nearby Map Explorer Screen
// =====================================================================

private data class MapPinData(
    val id: String,
    val category: String,
    val label: String,
    val title: String,
    val subtitle: String,
    val rating: String,
    val xFraction: Float,
    val yFraction: Float,
    val icon: ImageVector
)

@Composable
fun NearbyMapExplorerFullScreen(
    onBack: () -> Unit,
    onViewPin: (title: String, category: String) -> Unit,
    onShareLiveLocation: (com.example.core.LiveLocationSnapshot) -> Unit = {}
) {
    BackHandler { onBack() }
    val context = androidx.compose.ui.platform.LocalContext.current
    val isDark = bondIsDark()
    var hasLocPermission by remember {
        mutableStateOf(com.example.core.LocationHelper.hasLocationPermission(context))
    }
    var liveSnapshot by remember { mutableStateOf<com.example.core.LiveLocationSnapshot?>(null) }
    var isLocating by remember { mutableStateOf(false) }

    val locLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants.values.any { it }
        hasLocPermission = granted
        if (granted) {
            isLocating = true
            com.example.core.LocationHelper.fetchCurrentLocation(context) { snap ->
                liveSnapshot = snap
                isLocating = false
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(hasLocPermission) {
        if (hasLocPermission && liveSnapshot == null) {
            isLocating = true
            com.example.core.LocationHelper.fetchCurrentLocation(context) { snap ->
                liveSnapshot = snap
                isLocating = false
            }
        }
    }

    var query by remember { mutableStateOf("") }
    val filters = listOf("All", "Singles", "Homes", "Bikes", "Venues")
    var selectedFilter by remember { mutableStateOf("All") }

    val pins = remember {
        listOf(
            MapPinData("p1", "Singles", "Aisha • 0.8 km", "Aisha Sharma, 23", "Single • Active now • 0.8 km away", "4.9", 0.36f, 0.34f, Icons.Default.Favorite),
            MapPinData("p2", "Homes", "₹12.5k", "Furnished 1BHK Flat", "₹12,500/mo • 1.2 km • Verified", "4.8", 0.56f, 0.45f, Icons.Default.Home),
            MapPinData("p3", "Bikes", "₹399", "Activa 6G Rental", "₹399/day • 0.9 km • Helmet incl.", "4.7", 0.30f, 0.56f, Icons.Default.TwoWheeler),
            MapPinData("p4", "Venues", "₹4.9k", "Skyline Rooftop Lounge", "₹4,900/event • 2.1 km • Live DJ", "4.9", 0.66f, 0.62f, Icons.Default.LocalBar)
        )
    }
    val visiblePins = pins.filter {
        (selectedFilter == "All" || it.category == selectedFilter) &&
            (query.isBlank() || it.title.contains(query, ignoreCase = true) || it.label.contains(query, ignoreCase = true))
    }
    var activePinId by remember { mutableStateOf("p2") }
    val selectedPin = visiblePins.firstOrNull { it.id == activePinId } ?: visiblePins.firstOrNull()

    Box(modifier = Modifier.fillMaxSize()) {
        // Stylized Interactive Vector City Map
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bg = if (isDark) Color(0xFF140B29) else Color(0xFFEEE9FA)
            drawRect(bg)

            val riverColor = if (isDark) Color(0xFF28184B) else Color(0xFFD6C8F8)
            val riverPath = Path().apply {
                moveTo(0f, size.height * 0.25f)
                cubicTo(size.width * 0.4f, size.height * 0.4f, size.width * 0.6f, size.height * 0.2f, size.width, size.height * 0.55f)
            }
            drawPath(riverPath, color = riverColor, style = Stroke(width = 48.dp.toPx()))

            val gridMajor = if (isDark) Color(0xFF3F3F46).copy(alpha = 0.55f) else Color(0xFF18181B).copy(alpha = 0.16f)
            val gridMinor = if (isDark) Color(0xFF27272A).copy(alpha = 0.45f) else Color(0xFF18181B).copy(alpha = 0.08f)
            for (i in 1..12) {
                val y = size.height * (i / 13f)
                drawLine(if (i % 3 == 0) gridMajor else gridMinor, Offset(0f, y), Offset(size.width, y + (i - 6) * 8f), strokeWidth = if (i % 3 == 0) 2.5f else 1f)
            }
            for (i in 1..8) {
                val x = size.width * (i / 9f)
                drawLine(if (i % 2 == 0) gridMajor else gridMinor, Offset(x, 0f), Offset(x - 45f, size.height), strokeWidth = if (i % 2 == 0) 2.5f else 1f)
            }
        }

        // Top Search & Filter Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color(0xD91F1336) else Color.White.copy(alpha = 0.94f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search nearby...", color = bondTextSecondary()) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = bondTextSecondary()) },
                    trailingIcon = { Icon(Icons.Default.Tune, contentDescription = null, tint = bondTextSecondary()) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = bondTextPrimary(),
                        unfocusedTextColor = bondTextPrimary(),
                        focusedContainerColor = if (isDark) Color(0xD91F1336) else Color.White.copy(alpha = 0.94f),
                        unfocusedContainerColor = if (isDark) Color(0xD91F1336) else Color.White.copy(alpha = 0.92f),
                        focusedBorderColor = VioletVibrant,
                        unfocusedBorderColor = bondBorderColor()
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { cat ->
                    val active = cat == selectedFilter
                    Surface(
                        color = if (active) VioletVibrant else if (isDark) Color(0xD91F1336) else Color.White.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, if (active) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                            .clickable { selectedFilter = cat }
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) Color.White else bondTextPrimary(),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // Live GPS Permission & Share Pill
            Surface(
                color = if (isDark) Color(0xE61F1336) else Color.White.copy(alpha = 0.94f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .border(
                        1.dp,
                        if (hasLocPermission) EmeraldOnline.copy(alpha = 0.65f) else VioletVibrant.copy(alpha = 0.6f),
                        RoundedCornerShape(50)
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        if (!hasLocPermission) {
                            locLauncher.launch(com.example.core.LocationHelper.LOCATION_PERMISSIONS)
                        } else {
                            val snap = liveSnapshot
                            if (snap != null) {
                                onShareLiveLocation(snap)
                            } else {
                                isLocating = true
                                com.example.core.LocationHelper.fetchCurrentLocation(context) { updated ->
                                    liveSnapshot = updated
                                    isLocating = false
                                }
                            }
                        }
                    }
                    .testTag("map_live_gps_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Live GPS",
                        tint = if (hasLocPermission) EmeraldOnline else VioletVibrant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when {
                            !hasLocPermission -> "Enable Live GPS Permission"
                            isLocating -> "Fetching live location..."
                            liveSnapshot != null -> "${liveSnapshot!!.addressLabel} • Tap to share"
                            else -> "Tap to refresh live GPS"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = bondTextPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Interactive Floating Pins
        Box(modifier = Modifier.fillMaxSize()) {
            visiblePins.forEach { pin ->
                val isSelected = pin.id == selectedPin?.id
                Surface(
                    color = if (isSelected) VioletPrimary else if (isDark) Color(0xE622153A) else Color.White,
                    shape = RoundedCornerShape(50),
                    shadowElevation = if (isSelected) 12.dp else 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (pin.xFraction * 320).dp, y = (pin.yFraction * 720).dp)
                        .border(1.5.dp, if (isSelected) Color.White else VioletVibrant.copy(alpha = 0.65f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable { activePinId = pin.id }
                        .testTag("map_pin_${pin.id}")
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(pin.icon, contentDescription = null, tint = if (isSelected) Color.White else VioletVibrant, modifier = Modifier.size(16.dp))
                        Text(pin.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else bondTextPrimary())
                    }
                }
            }
        }

        // Bottom Selected Listing Preview Card
        if (selectedPin != null) {
            BondGlassCard(
                cornerRadius = 22.dp,
                glowAlpha = 0.3f,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(selectedPin.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(selectedPin.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(selectedPin.subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(selectedPin.rating, style = MaterialTheme.typography.labelSmall, color = bondTextPrimary(), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Button(
                        onClick = { onViewPin(selectedPin.title, selectedPin.category) },
                        colors = ButtonDefaults.buttonColors(containerColor = VioletVibrant),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("map_view_listing_button")
                    ) {
                        Text("View", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// =====================================================================
// 3. Find a Flatmate Screen
// =====================================================================

private data class FlatmateProfile(
    val id: String,
    val name: String,
    val age: Int,
    val housingStatus: String,
    val rentSplitInr: Int,
    val roomType: String,
    val tags: List<String>,
    val accentHex: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FindFlatmateFullScreen(
    city: String,
    onBack: () -> Unit,
    onConnect: (name: String, rentSplitInr: Int) -> Unit
) {
    BackHandler { onBack() }
    val filters = listOf("All", "Private Room", "Shared 2BHK", "Budget < ₹7k")
    var selectedFilter by remember { mutableStateOf("All") }
    val connectedIds = remember { mutableStateListOf<String>() }

    val flatmates = remember(city) {
        val loc = city.ifBlank { "Krishnanagar" }
        listOf(
            FlatmateProfile("fm1", "Siddharth", 24, "Has a 2BHK • $loc", 6000, "Shared 2BHK", listOf("Non-smoker", "Quiet", "Tech Guy"), "#7C3AED"),
            FlatmateProfile("fm2", "Megha", 22, "Looking for Roommate • Banamalipur", 5500, "Private Room", listOf("Student", "Clean", "Foodie"), "#EC4899"),
            FlatmateProfile("fm3", "Arjun", 26, "Furnished 3BHK Split • City Center", 7500, "Private Room", listOf("Fitness", "Pet-friendly", "Remote"), "#0EA5E9"),
            FlatmateProfile("fm4", "Tanvi", 23, "Shared Studio • College Road", 4800, "Shared 2BHK", listOf("Early bird", "Creative", "Veg"), "#059669")
        )
    }

    val filtered = flatmates.filter { fm ->
        when (selectedFilter) {
            "Private Room" -> fm.roomType == "Private Room"
            "Shared 2BHK" -> fm.roomType == "Shared 2BHK"
            "Budget < ₹7k" -> fm.rentSplitInr < 7000
            else -> true
        }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("flatmate_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Column {
                        Text("Find a Flatmate", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                        Text("BondChat Living", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                    }
                }
                Surface(color = bondSoftSurface(0.09f, 0.9f), shape = RoundedCornerShape(50), modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(city.ifBlank { "Nearby" }, style = MaterialTheme.typography.labelSmall, color = bondTextPrimary())
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { f ->
                    val active = f == selectedFilter
                    Surface(
                        color = if (active) VioletVibrant else bondSoftSurface(0.08f, 0.9f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, if (active) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                            .clickable { selectedFilter = f }
                    ) {
                        Text(f, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else bondTextPrimary(), modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                filtered.forEach { fm ->
                    val connected = fm.id in connectedIds
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                BondAvatar(name = fm.name, colorHex = fm.accentHex, size = 64.dp, verified = false)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${fm.name}, ${fm.age}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    }
                                    Text(fm.housingStatus, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                                    Surface(color = bondSoftSurface(0.12f, 0.92f), shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            "₹${fm.rentSplitInr}/mo split",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = bondTextPrimary(),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                fm.tags.forEach { tag ->
                                    Surface(color = bondSoftSurface(0.10f, 0.88f), shape = RoundedCornerShape(50)) {
                                        Text(tag, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                                    }
                                }
                            }
                            BondGlowButton(
                                text = if (connected) "Connected ✓" else "Connect",
                                leadingIcon = if (connected) Icons.Default.Check else Icons.AutoMirrored.Filled.Send,
                                onClick = {
                                    if (!connected) {
                                        connectedIds.add(fm.id)
                                        onConnect(fm.name, fm.rentSplitInr)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("flatmate_connect_${fm.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}
