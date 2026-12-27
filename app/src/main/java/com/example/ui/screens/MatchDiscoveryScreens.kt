package com.example.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CompanionListing
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Immutable
data class DiscoveryFilterState(
    val locationQuery: String = "",
    val maxDistanceKm: Int = 50,
    val minAge: Int = 18,
    val maxAge: Int = 45,
    val showGender: String = "All",
    val minPriceInr: Int = 300,
    val maxPriceInr: Int = 2000,
    val verifiedOnly: Boolean = false,
    val onlineNowOnly: Boolean = false
)

@Composable
fun LikesYouFullScreen(
    admirers: List<UserProfile>,
    isPlusMember: Boolean,
    onBack: () -> Unit,
    onOpenFilter: () -> Unit,
    onUnlockPlus: () -> Unit,
    onSelectAdmirer: (UserProfile) -> Unit
) {
    BackHandler { onBack() }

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top bar: < | Likes You [count] | Filter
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
                            .testTag("likes_you_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Likes You", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Surface(
                            color = VioletPrimary.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "${admirers.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = bondAccentText(),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bondSoftSurface(0.08f, 0.88f))
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable(onClick = onOpenFilter),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Filter admirers", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                    }
                }

                // Banner
                BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(18.dp))
                        Text(
                            text = "${admirers.size} people liked your profile in Match Zone",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = if (isPlusMember) 24.dp else 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(admirers, key = { _, p -> p.userId }) { index, person ->
                        val isUnlocked = isPlusMember || index < 2
                        BondGlassCard(
                            cornerRadius = 22.dp,
                            onClick = { if (isUnlocked) onSelectAdmirer(person) else onUnlockPlus() },
                            modifier = Modifier.fillMaxWidth().height(232.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(if (!isUnlocked) Modifier.blur(18.dp) else Modifier)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_match_banner),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        alpha = 0.55f,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (person.photoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = person.photoUrl,
                                            contentDescription = if (isUnlocked) person.displayName else "Blurred profile",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize().padding(bottom = 44.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            BondAvatar(
                                                name = person.displayName,
                                                colorHex = person.avatarColorHex,
                                                size = 76.dp,
                                                online = person.onlineStatus == "Online"
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color(0xFF140826).copy(alpha = 0.92f))
                                                )
                                            )
                                    )
                                }

                                if (!isUnlocked) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(bottom = 26.dp)
                                            .size(54.dp)
                                            .shadow(14.dp, CircleShape, ambientColor = VioletVibrant)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(VioletVibrant, RoseAccent))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = "Plus required", tint = Color.White, modifier = Modifier.size(24.dp))
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    if (isUnlocked) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${person.displayName.substringBefore(" ")}, ${person.age}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = bondTextPrimary(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (person.verified) {
                                                Spacer(Modifier.width(4.dp))
                                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = CyanVerified, modifier = Modifier.size(15.dp))
                                            }
                                        }
                                        Text(
                                            text = "${person.city} • Liked you",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = bondAccentText()
                                        )
                                    } else {
                                        Text(
                                            text = "Someone in ${person.city}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = bondTextPrimary()
                                        )
                                        Text(
                                            text = "Liked you • Upgrade to view",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AmberGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isPlusMember) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(56.dp)
                        .shadow(20.dp, RoundedCornerShape(22.dp), ambientColor = AmberGold)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(VioletVibrant, RoseAccent, AmberGold)))
                        .clickable(onClick = onUnlockPlus)
                        .testTag("likes_you_unlock_plus_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("Unlock All Likes • Plus", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SavedMatchesFullScreen(
    savedProfiles: List<UserProfile>,
    favoriteListings: List<CompanionListing>,
    onBack: () -> Unit,
    onToggleSaveMatch: (String) -> Unit,
    onToggleFavoriteListing: (String) -> Unit,
    onMessageMatch: (UserProfile) -> Unit,
    onMessageListing: (CompanionListing) -> Unit
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableStateOf("MATCHES") }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar: < | Saved Matches | Bookmark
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
                        .testTag("saved_matches_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }

                Text("Saved Matches", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(VioletPrimary.copy(alpha = 0.2f))
                        .border(1.dp, bondBorderColor(), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Bookmark, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
                }
            }

            // Segmented pill toggle: Matches (N) | Companions (M)
            BondGlassCard(cornerRadius = 50.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    listOf(
                        "MATCHES" to "Matches (${savedProfiles.size})",
                        "COMPANIONS" to "Companions (${favoriteListings.size})"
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
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (activeTab == "MATCHES") {
                if (savedProfiles.isEmpty()) {
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(34.dp))
                            Text("No saved matches yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Tap the heart icon on any Match Zone profile to save them here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(savedProfiles, key = { it.userId }) { person ->
                            SavedPortraitCard(
                                title = "${person.displayName.substringBefore(" ")}, ${person.age}",
                                subtitle = person.city,
                                colorHex = person.avatarColorHex,
                                photoUrl = person.photoUrl,
                                online = person.onlineStatus == "Online",
                                verified = person.verified,
                                onToggleRemove = { onToggleSaveMatch(person.userId) },
                                onMessageClick = { onMessageMatch(person) }
                            )
                        }
                    }
                }
            } else {
                if (favoriteListings.isEmpty()) {
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(34.dp))
                            Text("No saved companions yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Tap the heart icon on any companion detail page to bookmark them.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(favoriteListings, key = { it.id }) { listing ->
                            SavedPortraitCard(
                                title = listing.sellerName,
                                subtitle = "₹${listing.hourlyRateInr}/hr • ${listing.city}",
                                colorHex = "#8B5CF6",
                                photoUrl = "",
                                online = listing.active,
                                verified = listing.verified,
                                onToggleRemove = { onToggleFavoriteListing(listing.id) },
                                onMessageClick = { onMessageListing(listing) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedPortraitCard(
    title: String,
    subtitle: String,
    colorHex: String,
    photoUrl: String,
    online: Boolean,
    verified: Boolean,
    onToggleRemove: () -> Unit,
    onMessageClick: () -> Unit
) {
    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF3E186B), Color(0xFF1D1036))))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_match_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.45f,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.align(Alignment.Center)) {
                    BondAvatar(name = title, colorHex = colorHex, photoUrl = photoUrl, size = 70.dp, online = online)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.48f))
                        .clickable(onClick = onToggleRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = "Remove saved", tint = bondAccentText(), modifier = Modifier.size(18.dp))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (verified) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.Verified, contentDescription = "Verified", tint = CyanVerified, modifier = Modifier.size(14.dp))
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .shadow(8.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                    .clickable(onClick = onMessageClick),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Text("Message", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnifiedFiltersFullScreen(
    mode: String,
    allMatchProfiles: List<UserProfile>,
    allListings: List<CompanionListing>,
    initialFilter: DiscoveryFilterState,
    onBack: () -> Unit,
    onApply: (DiscoveryFilterState) -> Unit
) {
    BackHandler { onBack() }

    var cityQuery by remember(initialFilter) { mutableStateOf(initialFilter.locationQuery) }
    var maxDist by remember(initialFilter) { mutableFloatStateOf(initialFilter.maxDistanceKm.toFloat()) }
    var ageRange by remember(initialFilter) { mutableStateOf(initialFilter.minAge.toFloat()..initialFilter.maxAge.toFloat()) }
    var showGender by remember(initialFilter) { mutableStateOf(initialFilter.showGender) }
    var priceRange by remember(initialFilter) { mutableStateOf(initialFilter.minPriceInr.toFloat()..initialFilter.maxPriceInr.toFloat()) }
    var verifiedOnly by remember(initialFilter) { mutableStateOf(initialFilter.verifiedOnly) }
    var onlineOnly by remember(initialFilter) { mutableStateOf(initialFilter.onlineNowOnly) }

    val draft = DiscoveryFilterState(
        locationQuery = cityQuery.trim(),
        maxDistanceKm = maxDist.toInt(),
        minAge = ageRange.start.toInt(),
        maxAge = ageRange.endInclusive.toInt(),
        showGender = showGender,
        minPriceInr = priceRange.start.toInt(),
        maxPriceInr = priceRange.endInclusive.toInt(),
        verifiedOnly = verifiedOnly,
        onlineNowOnly = onlineOnly
    )

    val resultCount = remember(mode, allMatchProfiles, allListings, draft) {
        if (mode == "MATCH") {
            allMatchProfiles.count { p ->
                val matchesCity = draft.locationQuery.isBlank() || p.city.contains(draft.locationQuery, ignoreCase = true)
                val matchesAge = p.age in draft.minAge..(if (draft.maxAge >= 60) 99 else draft.maxAge)
                val matchesGender = when (draft.showGender) {
                    "Women" -> p.gender == "Woman"
                    "Men" -> p.gender == "Man"
                    else -> true
                }
                val matchesVerified = !draft.verifiedOnly || p.verified
                val matchesOnline = !draft.onlineNowOnly || p.onlineStatus == "Online"
                matchesCity && matchesAge && matchesGender && matchesVerified && matchesOnline
            }
        } else {
            allListings.count { l ->
                val matchesCity = draft.locationQuery.isBlank() || l.city.contains(draft.locationQuery, ignoreCase = true)
                val matchesPrice = l.hourlyRateInr in draft.minPriceInr..draft.maxPriceInr
                val matchesVerified = !draft.verifiedOnly || l.verified
                val matchesActive = !draft.onlineNowOnly || l.active
                matchesCity && matchesPrice && matchesVerified && matchesActive
            }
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
            // Top bar: < | Filters | Reset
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
                Text("Filters", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                TextButton(
                    onClick = {
                        cityQuery = ""
                        maxDist = 50f
                        ageRange = 18f..45f
                        showGender = "All"
                        priceRange = 300f..2000f
                        verifiedOnly = false
                        onlineOnly = false
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Reset", color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                }
            }

            // SEARCH LOCATION
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SEARCH LOCATION", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = cityQuery,
                        onValueChange = { cityQuery = it },
                        placeholder = { Text("Enter city (e.g. Mumbai, Bengaluru)...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = bondAccentText()) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                            unfocusedContainerColor = bondSoftSurface(0.04f, 0.88f),
                            focusedBorderColor = VioletVibrant,
                            unfocusedBorderColor = bondBorderColor()
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Current location: Mumbai, India", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // MAXIMUM DISTANCE + AGE RANGE
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("MAXIMUM DISTANCE", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${maxDist.toInt()} km", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondAccentText())
                    }
                    Slider(
                        value = maxDist,
                        onValueChange = { maxDist = it },
                        valueRange = 1f..50f,
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = VioletVibrant)
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("AGE RANGE", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${ageRange.start.toInt()} - ${if (ageRange.endInclusive.toInt() >= 60) "60+" else ageRange.endInclusive.toInt()}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bondAccentText()
                        )
                    }
                    RangeSlider(
                        value = ageRange,
                        onValueChange = { ageRange = it },
                        valueRange = 18f..60f,
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = VioletVibrant)
                    )
                }
            }

            // SHOW ME + PRICE RANGE (RENT)
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("SHOW ME", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Women", "Men", "Everyone").forEach { g ->
                            BondChoicePill(label = g, selected = showGender == g, onClick = { showGender = g })
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PRICE RANGE (RENT)", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹${priceRange.start.toInt()} - ₹${priceRange.endInclusive.toInt()}/hr", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondAccentText())
                    }
                    RangeSlider(
                        value = priceRange,
                        onValueChange = { priceRange = it },
                        valueRange = 300f..2000f,
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = VioletVibrant)
                    )
                }
            }

            // Toggles card
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Verified Profiles Only", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                        Switch(
                            checked = verifiedOnly,
                            onCheckedChange = { verifiedOnly = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VioletVibrant)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Online Now", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                        Switch(
                            checked = onlineOnly,
                            onCheckedChange = { onlineOnly = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldOnline)
                        )
                    }
                }
            }

            BondGlowButton(
                text = "Apply Filters ($resultCount Results)",
                onClick = { onApply(draft) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("unified_filters_apply_button")
            )
        }
    }
}
