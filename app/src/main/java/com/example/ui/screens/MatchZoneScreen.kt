package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.BondStrings
import com.example.core.SampleSeedData
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.BondMatchCardShimmerSkeleton
import com.example.ui.components.BondMatchParticleBurst
import com.example.ui.components.BondRadarSweepOverlay
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryDeep
import com.example.ui.theme.VioletVibrant
import com.example.ui.viewmodel.ConciergeUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MatchZoneTabScreen(
    strings: BondStrings,
    myProfile: UserProfile?,
    languageCode: String,
    candidatesState: UiState<List<UserProfile>>,
    mutualMatchesState: UiState<List<UserProfile>>,
    conciergeState: ConciergeUiState,
    likesYouCount: Int = 0,
    savedMatchIds: Set<String> = emptySet(),
    onSwipe: (UserProfile, String, (UserProfile) -> Unit) -> Unit,
    onOpenChatWithMatch: (UserProfile, String?) -> Unit,
    onGenerateAiDateInvite: (UserProfile) -> Unit,
    onOpenConcierge: () -> Unit,
    onSwitchToSingle: () -> Unit,
    onOpenLikesYou: () -> Unit = {},
    onOpenSavedMatches: () -> Unit = {},
    onToggleSaveMatch: (String) -> Unit = {},
    onOpenBlindMatch: () -> Unit = {},
    onOpenAiCoach: () -> Unit = {},
    onOpenMatchBoost: () -> Unit = {},
    onOpenNearbyMap: () -> Unit = {},
    onOpenSpotlight: () -> Unit = {},
    onLiveLocationUpdated: (com.example.core.LiveLocationSnapshot) -> Unit = {}
) {
    var showFilters by remember { mutableStateOf(false) }
    var filterState by remember { mutableStateOf(DiscoveryFilterState()) }
    var mutualMatchedUser by remember { mutableStateOf<UserProfile?>(null) }
    var dateTemplateTarget by remember { mutableStateOf<UserProfile?>(null) }
    val skippedHistory = remember { mutableStateListOf<UserProfile>() }
    val locallyDismissedIds = remember { mutableStateListOf<String>() }
    var burstAction by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var hasLocPerm by remember {
        mutableStateOf(com.example.core.LocationHelper.hasLocationPermission(context))
    }
    var liveLocLabel by remember { mutableStateOf<String?>(null) }
    val locPermLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants.values.any { it }
        hasLocPerm = granted
        if (granted) {
            liveLocLabel = "Locating..."
            com.example.core.LocationHelper.fetchCurrentLocation(context) { snap ->
                if (snap != null) {
                    liveLocLabel = snap.city.ifBlank { snap.addressLabel }
                    onLiveLocationUpdated(snap)
                } else {
                    liveLocLabel = null
                }
            }
        }
    }

    LaunchedEffect(burstAction) {
        if (burstAction != null) {
            delay(700L)
            burstAction = null
        }
    }

    val pulseInf = rememberInfiniteTransition(label = "matchPulse")
    val livePulseAlpha by pulseInf.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "livePulseAlpha"
    )
    val livePulseScale by pulseInf.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "livePulseScale"
    )

    val allCandidateProfiles = (candidatesState as? UiState.Success)?.data.orEmpty()

    if (showFilters) {
        UnifiedFiltersFullScreen(
            mode = "MATCH",
            allMatchProfiles = allCandidateProfiles,
            allListings = emptyList(),
            initialFilter = filterState,
            onBack = { showFilters = false },
            onApply = { updated ->
                filterState = updated
                showFilters = false
            }
        )
        return
    }

    // Full-screen "It's a Match!" celebration overlay
    val matched = mutualMatchedUser
    if (matched != null) {
        MatchCelebrationOverlay(
            myProfile = myProfile,
            matched = matched,
            onSendPrivateMessage = {
                mutualMatchedUser = null
                onOpenChatWithMatch(matched, "Hey ${matched.displayName.substringBefore(" ")}! We matched on BondChat 💜")
            },
            onKeepBrowsing = { mutualMatchedUser = null }
        )
        return
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 112.dp)
        ) {
            // Top Bar: Likes You pill | Match Zone | Saved + Filter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = RoseAccent.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(1.dp, RoseAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenLikesYou)
                        .testTag("match_likes_you_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Likes $likesYouCount",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (bondIsDark()) Color.White else Color(0xFF9D174D)
                        )
                    }
                }

                Text(
                    text = strings.matchTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bondSoftSurface())
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable(onClick = onOpenSavedMatches)
                            .testTag("match_saved_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = "Saved Matches", tint = bondAccentText(), modifier = Modifier.size(20.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RoseAccent.copy(alpha = 0.16f))
                            .border(1.dp, RoseAccent.copy(alpha = 0.55f), CircleShape)
                            .clickable(onClick = onOpenSpotlight)
                            .testTag("match_spotlight_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Find Match Spotlight", tint = RoseAccent, modifier = Modifier.size(20.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bondSoftSurface())
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable(onClick = onOpenConcierge),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Explore, contentDescription = strings.findSpotsMaps, tint = bondAccentText(), modifier = Modifier.size(20.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bondSoftSurface())
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable { showFilters = true }
                            .testTag("match_filter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Match Filters", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Live GPS Location Bar (Real Android Runtime Permission)
            Surface(
                color = bondSoftSurface(0.08f, 0.90f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .padding(horizontal = 18.dp, vertical = 2.dp)
                    .minimumInteractiveComponentSize()
                    .border(
                        1.dp,
                        if (hasLocPerm) EmeraldOnline.copy(alpha = 0.5f) else bondBorderColor(),
                        RoundedCornerShape(50)
                    )
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        if (!hasLocPerm) {
                            locPermLauncher.launch(com.example.core.LocationHelper.LOCATION_PERMISSIONS)
                        } else {
                            liveLocLabel = "Locating..."
                            com.example.core.LocationHelper.fetchCurrentLocation(context) { snap ->
                                if (snap != null) {
                                    liveLocLabel = snap.city.ifBlank { snap.addressLabel }
                                    onLiveLocationUpdated(snap)
                                } else {
                                    liveLocLabel = null
                                }
                            }
                        }
                    }
                    .testTag("match_live_gps_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .scale(livePulseScale)
                            .alpha(livePulseAlpha)
                            .clip(CircleShape)
                            .background(if (hasLocPerm) EmeraldOnline else Color.White)
                    )
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Live GPS Location",
                        tint = if (hasLocPerm) EmeraldOnline else bondTextPrimary(),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = when {
                            liveLocLabel != null -> "Live: $liveLocLabel"
                            hasLocPerm -> "Tap to update live GPS location"
                            else -> "Allow Live GPS for Nearby Matches"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = bondTextPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Quick Mode Pills: Blind Match Voice Dating + BondChat AI Coach
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = RoseAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .border(1.dp, RoseAccent.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenBlindMatch)
                        .testTag("match_open_blind_match")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .scale(livePulseScale)
                                .alpha(livePulseAlpha)
                                .clip(CircleShape)
                                .background(RoseAccent)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Blind Match Live", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (bondIsDark()) Color.White else Color(0xFF9D174D), maxLines = 1)
                    }
                }
                Surface(
                    color = VioletPrimary.copy(alpha = if (bondIsDark()) 0.24f else 0.14f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenAiCoach)
                        .testTag("match_open_ai_coach")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Match Coach", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (bondIsDark()) Color.White else VioletPrimaryDeep, maxLines = 1)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = AmberGold.copy(alpha = if (bondIsDark()) 0.16f else 0.22f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .border(1.dp, AmberGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            burstAction = "BOOST"
                            scope.launch {
                                delay(260L)
                                onOpenMatchBoost()
                            }
                        }
                        .testTag("match_open_boost")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = if (bondIsDark()) AmberGold else Color(0xFF92400E), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Boost 10×", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (bondIsDark()) AmberGold else Color(0xFF92400E))
                    }
                }
                Surface(
                    color = EmeraldOnline.copy(alpha = if (bondIsDark()) 0.16f else 0.18f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .border(1.dp, EmeraldOnline.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenNearbyMap)
                        .testTag("match_open_map")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                            BondRadarSweepOverlay(modifier = Modifier.fillMaxSize())
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(11.dp))
                        }
                        Spacer(Modifier.width(5.dp))
                        Text("Nearby Map", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (bondIsDark()) EmeraldOnline else Color(0xFF065F46))
                    }
                }
            }

            if (myProfile != null && myProfile.relationshipStatus != "Single") {
                BondGlassCard(
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Status is '${myProfile.relationshipStatus}'. Switch to Single to appear in Match Zone.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onSwitchToSingle) { Text("Set Single") }
                    }
                }
            }

            val mutuals = (mutualMatchesState as? UiState.Success)?.data.orEmpty()
            if (mutuals.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(mutuals, key = { it.userId }) { m ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onOpenChatWithMatch(m, null) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Brush.linearGradient(listOf(VioletVibrant, RoseAccent)), CircleShape)
                                    .padding(3.dp)
                            ) {
                                BondAvatar(name = m.displayName, colorHex = m.avatarColorHex, online = true, size = 48.dp)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(m.displayName.substringBefore(" "), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            when (candidatesState) {
                UiState.Loading -> BondMatchCardShimmerSkeleton()
                is UiState.Error -> Text(
                    candidatesState.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(20.dp)
                )
                is UiState.Success -> {
                    val activeDeck = candidatesState.data.filter { p ->
                        val matchesGender = when (filterState.showGender) {
                            "Women" -> p.gender == "Woman"
                            "Men" -> p.gender == "Man"
                            else -> true
                        }
                        val matchesCity = filterState.locationQuery.isBlank() ||
                            p.city.contains(filterState.locationQuery, ignoreCase = true)
                        val maxAgeCheck = if (filterState.maxAge >= 60) 99 else filterState.maxAge
                        val matchesAge = p.age in filterState.minAge..maxAgeCheck
                        val matchesVerified = !filterState.verifiedOnly || p.verified
                        val matchesOnline = !filterState.onlineNowOnly || p.onlineStatus == "Online"
                        p.userId !in locallyDismissedIds && matchesGender && matchesCity && matchesAge && matchesVerified && matchesOnline
                    }
                    val topCandidate = activeDeck.firstOrNull()
                    val nextCandidate = activeDeck.getOrNull(1)

                    if (topCandidate == null) {
                        MatchRadarEmptyState(
                            currentMaxDistanceKm = filterState.maxDistanceKm,
                            onExpandDistance = {
                                locallyDismissedIds.clear()
                                filterState = DiscoveryFilterState(
                                    maxDistanceKm = 50,
                                    minAge = 18,
                                    maxAge = 60,
                                    showGender = "All"
                                )
                            },
                            onRefresh = {
                                locallyDismissedIds.clear()
                                filterState = DiscoveryFilterState()
                            }
                        )
                    } else {
                        val offsetX = remember(topCandidate.userId) { Animatable(0f) }
                        val offsetY = remember(topCandidate.userId) { Animatable(0f) }
                        val dragProgress = (abs(offsetX.value) / 260f).coerceIn(0f, 1f)
                        val upProgress = (-offsetY.value / 240f).coerceIn(0f, 1f)
                        val likeAlpha = (offsetX.value / 170f).coerceIn(0f, 1f)
                        val nopeAlpha = (-offsetX.value / 170f).coerceIn(0f, 1f)
                        val superAlpha = if (abs(offsetX.value) < 120f) upProgress else 0f

                        fun triggerAnimatedSwipe(action: String) {
                            val target = topCandidate
                            scope.launch {
                                when (action) {
                                    "LIKE" -> {
                                        burstAction = "LIKE"
                                        launch { offsetY.animateTo(-70f, tween(260)) }
                                        offsetX.animateTo(1150f, tween(290))
                                    }
                                    "PASS" -> {
                                        burstAction = "PASS"
                                        launch { offsetY.animateTo(90f, tween(260)) }
                                        offsetX.animateTo(-1150f, tween(290))
                                    }
                                    else -> {
                                        burstAction = "SUPER_LIKE"
                                        offsetY.animateTo(-1250f, tween(320))
                                    }
                                }
                                if (action == "PASS") {
                                    skippedHistory.add(target)
                                }
                                locallyDismissedIds.add(target.userId)
                                onSwipe(target, action) { matchedUser -> mutualMatchedUser = matchedUser }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                        ) {
                            // Tinder-like Swipe Card Stack
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(445.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Next card peek underneath (scales up smoothly as top card moves)
                                if (nextCandidate != null) {
                                    val backScale = 0.92f + 0.08f * maxOf(dragProgress, upProgress)
                                    val backOffsetY = (14f * (1f - maxOf(dragProgress, upProgress))).dp
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .offset(y = backOffsetY)
                                            .scale(backScale)
                                            .alpha(0.75f + 0.25f * maxOf(dragProgress, upProgress))
                                            .clip(RoundedCornerShape(30.dp))
                                            .border(1.dp, GlassBorderDark, RoundedCornerShape(30.dp))
                                            .background(Color(0xFF141418))
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_match_banner),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (nextCandidate.photoUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = nextCandidate.photoUrl,
                                                contentDescription = nextCandidate.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        0.55f to Color.Transparent,
                                                        1.0f to Color(0xFF09090B).copy(alpha = 0.92f)
                                                    )
                                                )
                                        )
                                        Text(
                                            text = "${nextCandidate.displayName}, ${nextCandidate.age}",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(20.dp)
                                        )
                                    }
                                }

                                // Top Interactive Draggable Card
                                val profile = topCandidate
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .offset {
                                            IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt())
                                        }
                                        .graphicsLayer {
                                            rotationZ = (offsetX.value / 26f).coerceIn(-18f, 18f)
                                        }
                                        .pointerInput(profile.userId) {
                                            detectDragGestures(
                                                onDragEnd = {
                                                    scope.launch {
                                                        when {
                                                            offsetX.value > 210f -> triggerAnimatedSwipe("LIKE")
                                                            offsetX.value < -210f -> triggerAnimatedSwipe("PASS")
                                                            offsetY.value < -210f -> triggerAnimatedSwipe("SUPER_LIKE")
                                                            else -> {
                                                                launch { offsetX.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
                                                                offsetY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                                            }
                                                        }
                                                    }
                                                },
                                                onDragCancel = {
                                                    scope.launch {
                                                        launch { offsetX.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
                                                        offsetY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                                    }
                                                }
                                            ) { change, dragAmount ->
                                                change.consume()
                                                scope.launch {
                                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                                    offsetY.snapTo(offsetY.value + dragAmount.y * 0.65f)
                                                }
                                            }
                                        }
                                        .shadow(24.dp, RoundedCornerShape(30.dp), ambientColor = VioletVibrant.copy(alpha = 0.45f))
                                        .clip(RoundedCornerShape(30.dp))
                                        .border(
                                            width = if (likeAlpha > 0.25f || nopeAlpha > 0.25f || superAlpha > 0.25f) 2.5.dp else 1.dp,
                                            color = when {
                                                likeAlpha > 0.25f -> EmeraldOnline.copy(alpha = likeAlpha)
                                                nopeAlpha > 0.25f -> CoralDanger.copy(alpha = nopeAlpha)
                                                superAlpha > 0.25f -> AmberGold.copy(alpha = superAlpha)
                                                else -> GlassBorderDark
                                            },
                                            shape = RoundedCornerShape(30.dp)
                                        )
                                        .background(Color(0xFF141418))
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_match_banner),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (profile.photoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = profile.photoUrl,
                                            contentDescription = profile.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(bottom = 110.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(164.dp)
                                                    .shadow(28.dp, CircleShape, ambientColor = VioletVibrant)
                                                    .clip(CircleShape)
                                                    .border(3.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                            ) {
                                                BondAvatar(
                                                    name = profile.displayName,
                                                    colorHex = profile.avatarColorHex,
                                                    size = 164.dp,
                                                    online = profile.onlineStatus == "Online"
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    0.0f to Color.Black.copy(alpha = 0.14f),
                                                    0.45f to Color.Transparent,
                                                    0.68f to Color(0xFF141418).copy(alpha = 0.78f),
                                                    1.0f to Color(0xFF09090B).copy(alpha = 0.96f)
                                                )
                                            )
                                    )

                                    // Dynamic Tinder Stamps: LIKE / NOPE / SUPER LIKE
                                    if (likeAlpha > 0.08f) {
                                        Surface(
                                            color = EmeraldOnline.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(start = 24.dp, top = 74.dp)
                                                .graphicsLayer {
                                                    rotationZ = -16f
                                                    alpha = likeAlpha
                                                }
                                                .border(3.dp, EmeraldOnline, RoundedCornerShape(12.dp))
                                        ) {
                                            Text(
                                                text = "LIKE ♥",
                                                color = EmeraldOnline,
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 2.sp,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    if (nopeAlpha > 0.08f) {
                                        Surface(
                                            color = CoralDanger.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(end = 24.dp, top = 74.dp)
                                                .graphicsLayer {
                                                    rotationZ = 16f
                                                    alpha = nopeAlpha
                                                }
                                                .border(3.dp, CoralDanger, RoundedCornerShape(12.dp))
                                        ) {
                                            Text(
                                                text = "NOPE ✕",
                                                color = CoralDanger,
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 2.sp,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    if (superAlpha > 0.12f) {
                                        Surface(
                                            color = AmberGold.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 175.dp)
                                                .graphicsLayer { alpha = superAlpha }
                                                .border(3.dp, AmberGold, RoundedCornerShape(12.dp))
                                        ) {
                                            Text(
                                                text = "SUPER LIKE ★",
                                                color = AmberGold,
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 2.sp,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                    }

                                    // Save Heart button top-left + Distance badge top-right
                                    val isSaved = profile.userId in savedMatchIds
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(12.dp)
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.45f))
                                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                                            .clickable { onToggleSaveMatch(profile.userId) }
                                            .testTag("match_card_save_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Save match",
                                            tint = if (isSaved) VioletVibrant else Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Surface(
                                        color = Color.Black.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(16.dp)
                                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "2 km away • ${profile.city}",
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    // Bottom Details Overlay
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 18.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${profile.displayName}, ${profile.age}",
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            if (profile.verified) {
                                                Spacer(Modifier.width(8.dp))
                                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = CyanVerified, modifier = Modifier.size(22.dp))
                                            }
                                        }

                                        Surface(
                                            color = VioletPrimary.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.6f), RoundedCornerShape(50))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(EmeraldOnline)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = profile.relationshipStatus,
                                                    color = Color(0xFFE4E4E7),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        Text(
                                            text = profile.bio.ifBlank { "Looking for genuine conversations and coffee meetups." },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.88f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            profile.interests.take(4).forEach { tag ->
                                                Surface(
                                                    color = Color.White.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = interestIconFor(tag),
                                                            contentDescription = null,
                                                            tint = Color(0xFFE4E4E7),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(Modifier.width(5.dp))
                                                        Text(
                                                            text = tag,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = Color.White
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Floating FX Particle Burst & Radial Boost Flash Overlay
                                BondMatchParticleBurst(
                                    action = burstAction,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // 5 Circular Tinder Action Buttons: Rewind | Pass | Superlike | Like | Message
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MatchDockButton(
                                    icon = Icons.Default.Replay,
                                    label = "Rewind",
                                    tint = if (skippedHistory.isNotEmpty()) Color(0xFFE4E4E7) else Color.White.copy(alpha = 0.35f),
                                    sizeDp = 48,
                                    highlighted = false,
                                    onClick = {
                                        val last = skippedHistory.removeLastOrNull()
                                        if (last != null) {
                                            locallyDismissedIds.remove(last.userId)
                                        }
                                    },
                                    modifier = Modifier.testTag("match_rewind_button")
                                )
                                MatchDockButton(
                                    icon = Icons.Default.Close,
                                    label = "Pass",
                                    tint = CoralDanger,
                                    sizeDp = 56,
                                    highlighted = false,
                                    onClick = { triggerAnimatedSwipe("PASS") },
                                    modifier = Modifier.testTag("match_pass_button")
                                )
                                MatchDockButton(
                                    icon = Icons.Default.Star,
                                    label = "Superlike",
                                    tint = AmberGold,
                                    sizeDp = 54,
                                    highlighted = false,
                                    onClick = { triggerAnimatedSwipe("SUPER_LIKE") },
                                    modifier = Modifier.testTag("match_super_like_button")
                                )
                                MatchDockButton(
                                    icon = Icons.Default.Favorite,
                                    label = "Like",
                                    tint = Color.White,
                                    sizeDp = 64,
                                    highlighted = true,
                                    onClick = { triggerAnimatedSwipe("LIKE") },
                                    modifier = Modifier.testTag("match_like_button")
                                )
                                MatchDockButton(
                                    icon = Icons.AutoMirrored.Filled.Chat,
                                    label = "Message",
                                    tint = Color(0xFFE4E4E7),
                                    sizeDp = 52,
                                    highlighted = false,
                                    onClick = { dateTemplateTarget = topCandidate },
                                    modifier = Modifier.testTag("match_ask_date_button")
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Filters are rendered as UnifiedFiltersFullScreen above

    if (dateTemplateTarget != null) {
        val target = dateTemplateTarget!!
        val templates = if (languageCode == "hi") SampleSeedData.quickDateTemplatesHi else SampleSeedData.quickDateTemplatesEn
        ModalBottomSheet(onDismissRequest = { dateTemplateTarget = null }) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Ask ${target.displayName} for a Date ✨", style = MaterialTheme.typography.headlineSmall)
                Text("Tap a quick template to unlock chat & send immediately:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                templates.forEach { tpl ->
                    BondGlassCard(
                        cornerRadius = 16.dp,
                        onClick = {
                            dateTemplateTarget = null
                            onOpenChatWithMatch(target, tpl)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tpl, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                    }
                }

                Button(
                    onClick = { onGenerateAiDateInvite(target) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Craft Custom Gemini AI Date Invite")
                }

                when (conciergeState) {
                    ConciergeUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    is ConciergeUiState.Streaming -> Text(conciergeState.text, style = MaterialTheme.typography.bodySmall)
                    is ConciergeUiState.Success -> {
                        BondGlassCard(
                            cornerRadius = 16.dp,
                            onClick = {
                                val text = conciergeState.result.text.lines().firstOrNull { it.isNotBlank() } ?: conciergeState.result.text
                                dateTemplateTarget = null
                                onOpenChatWithMatch(target, text)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(conciergeState.result.text, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(6.dp))
                                Text("Tap to send in chat →", style = MaterialTheme.typography.labelMedium, color = bondAccentText())
                            }
                        }
                    }
                    is ConciergeUiState.Error -> Text(conciergeState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    ConciergeUiState.Idle -> {}
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun MatchDockButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    sizeDp: Int,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = modifier
                .size(sizeDp.dp)
                .then(
                    if (highlighted) {
                        Modifier
                            .shadow(18.dp, CircleShape, ambientColor = RoseAccent, spotColor = VioletVibrant)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VioletVibrant, RoseAccent)))
                    } else {
                        Modifier
                            .clip(CircleShape)
                            .background(bondSoftSurface(0.08f, 0.92f))
                            .border(1.dp, bondBorderColor(), CircleShape)
                    }
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size((sizeDp * 0.44f).dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MatchCelebrationOverlay(
    myProfile: UserProfile?,
    matched: UserProfile,
    onSendPrivateMessage: () -> Unit,
    onKeepBrowsing: () -> Unit
) {
    BackHandler { onKeepBrowsing() }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BondChatLogoMark(size = 24.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "BONDCHAT",
                    style = MaterialTheme.typography.labelLarge,
                    letterSpacing = 2.sp,
                    color = bondTextPrimary(),
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "It's a Match!",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = bondTextPrimary()
                )
                Text(
                    text = "You and ${matched.displayName} liked each other",
                    style = MaterialTheme.typography.bodyLarge,
                    color = bondTextSecondary(),
                    textAlign = TextAlign.Center
                )

                // Overlapping Twin Circular Portraits + Floating Heart Badge matching Image 9
                Box(
                    modifier = Modifier
                        .height(150.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = (-42).dp)
                            .size(120.dp)
                            .shadow(20.dp, CircleShape, ambientColor = VioletVibrant)
                            .clip(CircleShape)
                            .border(3.dp, VioletVibrant, CircleShape)
                            .padding(3.dp)
                    ) {
                        BondAvatar(
                            name = myProfile?.displayName ?: "You",
                            colorHex = myProfile?.avatarColorHex ?: "#7C3AED",
                            photoUrl = myProfile?.photoUrl.orEmpty(),
                            size = 114.dp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = 42.dp)
                            .size(120.dp)
                            .shadow(20.dp, CircleShape, ambientColor = RoseAccent)
                            .clip(CircleShape)
                            .border(3.dp, RoseAccent, CircleShape)
                            .padding(3.dp)
                    ) {
                        BondAvatar(
                            name = matched.displayName,
                            colorHex = matched.avatarColorHex,
                            photoUrl = matched.photoUrl,
                            size = 114.dp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(14.dp, CircleShape, ambientColor = RoseAccent)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VioletVibrant, RoseAccent)))
                            .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }

                Surface(
                    color = VioletPrimary.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                ) {
                    Text(
                        text = "• ${matched.displayName} is Single • Ready to chat",
                        color = if (bondIsDark()) Color(0xFFE4E4E7) else VioletPrimaryDeep,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BondGlowButton(
                    text = "Send Private Message",
                    leadingIcon = Icons.AutoMirrored.Filled.Chat,
                    onClick = onSendPrivateMessage,
                    modifier = Modifier.fillMaxWidth().testTag("match_send_private_message")
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(bondSoftSurface(0.08f, 0.9f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(20.dp))
                        .clickable(onClick = onKeepBrowsing),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Keep Browsing", color = bondTextPrimary(), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

private fun interestIconFor(tag: String): ImageVector {
    val lower = tag.lowercase()
    return when {
        "coffee" in lower || "cafe" in lower || "chai" in lower || "food" in lower -> Icons.Default.LocalCafe
        "music" in lower || "concert" in lower || "jazz" in lower -> Icons.Default.MusicNote
        "travel" in lower || "trip" in lower || "hike" in lower -> Icons.Default.Flight
        "photo" in lower || "art" in lower || "film" in lower -> Icons.Default.CameraAlt
        "book" in lower || "read" in lower -> Icons.Default.MenuBook
        else -> Icons.Default.AutoAwesome
    }
}

@Composable
private fun MatchRadarEmptyState(
    currentMaxDistanceKm: Int,
    onExpandDistance: () -> Unit,
    onRefresh: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "match_radar")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "radar_sweep"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "radar_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier.size(260.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxR = size.minDimension * 0.44f
                // Soft ambient radial glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(VioletVibrant.copy(alpha = 0.28f * pulse), Color.Transparent),
                        center = center,
                        radius = size.minDimension * 0.52f
                    )
                )
                // Crosshair axis lines
                drawLine(
                    color = Color.White.copy(alpha = 0.1f),
                    start = Offset(center.x, center.y - maxR),
                    end = Offset(center.x, center.y + maxR),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.1f),
                    start = Offset(center.x - maxR, center.y),
                    end = Offset(center.x + maxR, center.y),
                    strokeWidth = 1.dp.toPx()
                )
                // Concentric radar rings
                listOf(0.28f, 0.52f, 0.76f, 1f).forEach { factor ->
                    drawCircle(
                        color = VioletVibrant.copy(alpha = 0.38f - factor * 0.16f),
                        radius = maxR * factor,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }
                // Rotating radar sweep wedge
                rotate(degrees = sweepAngle, pivot = center) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            0.0f to Color.Transparent,
                            0.14f to VioletVibrant.copy(alpha = 0.38f),
                            0.18f to Color.Transparent
                        ),
                        startAngle = -55f,
                        sweepAngle = 55f,
                        useCenter = true,
                        topLeft = Offset(center.x - maxR, center.y - maxR),
                        size = Size(maxR * 2f, maxR * 2f)
                    )
                    drawLine(
                        color = Color(0xFFE9D5FF).copy(alpha = 0.75f),
                        start = center,
                        end = Offset(center.x + maxR * 0.71f, center.y - maxR * 0.71f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Orbiting compass node & 4-point sparkles
                val compassCenter = Offset(center.x + maxR * 0.52f, center.y + maxR * 0.45f)
                drawCircle(color = Color(0xFF2D1B4E), radius = 15.dp.toPx(), center = compassCenter)
                drawCircle(color = Color.White.copy(alpha = 0.35f), radius = 15.dp.toPx(), center = compassCenter, style = Stroke(1.2.dp.toPx()))
                drawCircle(color = RoseAccent, radius = 4.dp.toPx(), center = compassCenter)

                listOf(
                    Offset(center.x + maxR * 0.86f, center.y - maxR * 0.82f) to 10.dp.toPx(),
                    Offset(center.x - maxR * 0.55f, center.y - maxR * 0.52f) to 7.dp.toPx(),
                    Offset(center.x - maxR * 0.84f, center.y + maxR * 0.75f) to 8.dp.toPx()
                ).forEach { (pos, r) ->
                    val starPath = Path().apply {
                        moveTo(pos.x, pos.y - r)
                        lineTo(pos.x + r * 0.28f, pos.y - r * 0.28f)
                        lineTo(pos.x + r, pos.y)
                        lineTo(pos.x + r * 0.28f, pos.y + r * 0.28f)
                        lineTo(pos.x, pos.y + r)
                        lineTo(pos.x - r * 0.28f, pos.y + r * 0.28f)
                        lineTo(pos.x - r, pos.y)
                        lineTo(pos.x - r * 0.28f, pos.y - r * 0.28f)
                        close()
                    }
                    drawPath(starPath, color = Color(0xFFE9D5FF).copy(alpha = 0.82f))
                }
            }

            // Glowing Center Heart Orb
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(20.dp, CircleShape, ambientColor = VioletVibrant, spotColor = VioletVibrant)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFF0ABFC), VioletVibrant, VioletPrimary))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }

        Text(
            text = "You've seen everyone nearby",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = bondTextPrimary(),
            textAlign = TextAlign.Center
        )
        Text(
            text = "Try expanding your distance filter or check back later for new Single profiles (current: $currentMaxDistanceKm km).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        BondGlowButton(
            text = "Expand Distance (50 km)",
            onClick = onExpandDistance,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).testTag("match_expand_distance_button")
        )

        TextButton(onClick = onRefresh) {
            Text(
                text = "Refresh Match Zone",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = bondAccentText()
            )
        }
    }
}
