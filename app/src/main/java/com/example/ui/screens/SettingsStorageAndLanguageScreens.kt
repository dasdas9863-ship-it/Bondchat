package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalAppSettings
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import java.util.Locale

private data class LanguageOption(val code: String, val label: String)

@Composable
fun LanguageRegionFullScreen(
    settings: LocalAppSettings,
    onBack: () -> Unit,
    onSavePreferences: (languageCode: String, regionName: String, currencyLabel: String) -> Unit
) {
    BackHandler { onBack() }

    val options = remember {
        listOf(
            LanguageOption("en", "English (India)"),
            LanguageOption("hinglish", "Hinglish"),
            LanguageOption("hi", "हिन्दी (Hindi)"),
            LanguageOption("bn", "বাংলা (Bengali)"),
            LanguageOption("ta", "தமிழ் (Tamil)"),
            LanguageOption("te", "తెలుగు (Telugu)")
        )
    }
    val regions = remember { listOf("India" to "🇮🇳", "UAE" to "🇦🇪", "Singapore" to "🇸🇬", "UK" to "🇬🇧", "USA" to "🇺🇸") }
    val currencies = remember { listOf("₹ INR", "$ USD", "£ GBP", "AED د.إ", "S$ SGD") }

    var searchQuery by remember { mutableStateOf("") }
    var selectedLang by remember(settings.languageCode) { mutableStateOf(settings.languageCode) }
    var selectedRegion by remember(settings.regionName) { mutableStateOf(settings.regionName) }
    var selectedCurrency by remember(settings.currencyLabel) { mutableStateOf(settings.currencyLabel) }
    var showRegionDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    val filtered = remember(searchQuery, options) {
        if (searchQuery.isBlank()) options
        else options.filter { it.label.contains(searchQuery, ignoreCase = true) || it.code.contains(searchQuery, ignoreCase = true) }
    }
    val regionFlag = regions.find { it.first == selectedRegion }?.second ?: "🇮🇳"

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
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
                        .testTag("language_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Language & Region", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Box {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showMoreMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = "More Options", tint = bondTextPrimary())
                    }
                    DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Reset to India Defaults") },
                            onClick = {
                                showMoreMenu = false
                                selectedLang = "en"
                                selectedRegion = "India"
                                selectedCurrency = "₹ INR"
                            }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Search language field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search language...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletVibrant,
                        unfocusedBorderColor = bondBorderColor(),
                        focusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                        unfocusedContainerColor = bondSoftSurface(0.05f, 0.88f),
                        focusedTextColor = bondTextPrimary(),
                        unfocusedTextColor = bondTextPrimary()
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("language_search_input")
                )

                // Language Radio Glass Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        filtered.forEachIndexed { idx, opt ->
                            val isSelected = selectedLang == opt.code
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSelected) bondSoftSurface(0.06f, 0.88f) else Color.Transparent)
                                    .clickable { selectedLang = opt.code }
                                    .padding(horizontal = 20.dp, vertical = 18.dp)
                                    .testTag("language_option_${opt.code}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = bondTextPrimary()
                                )
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = 2.dp,
                                            color = if (isSelected) VioletVibrant else Color.White.copy(alpha = 0.35f),
                                            shape = CircleShape
                                        )
                                        .background(if (isSelected) VioletPrimary.copy(alpha = 0.25f) else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .shadow(6.dp, CircleShape, ambientColor = VioletVibrant)
                                                .clip(CircleShape)
                                                .background(VioletVibrant)
                                        )
                                    }
                                }
                            }
                            if (idx < filtered.lastIndex) {
                                HorizontalDivider(color = bondBorderColor(), modifier = Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }

                // Region & Currency Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showRegionDialog = true }
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                                .testTag("region_picker_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Region: $selectedRegion", style = MaterialTheme.typography.titleMedium, color = bondTextPrimary())
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(regionFlag, fontSize = 20.sp)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(color = bondBorderColor(), modifier = Modifier.padding(horizontal = 16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showCurrencyDialog = true }
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                                .testTag("currency_picker_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Currency: $selectedCurrency", style = MaterialTheme.typography.titleMedium, color = bondTextPrimary())
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            BondGlowButton(
                text = "Save Preferences",
                onClick = {
                    onSavePreferences(selectedLang, selectedRegion, selectedCurrency)
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_language_button")
            )
        }
    }

    if (showRegionDialog) {
        AlertDialog(
            onDismissRequest = { showRegionDialog = false },
            title = { Text("Select Region") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    regions.forEach { (name, flag) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selectedRegion == name) VioletPrimary.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable {
                                    selectedRegion = name
                                    showRegionDialog = false
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(name, color = bondTextPrimary(), fontWeight = FontWeight.Medium)
                            Text(flag, fontSize = 18.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRegionDialog = false }) { Text("Close") }
            }
        )
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Select Currency") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    currencies.forEach { cur ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selectedCurrency == cur) VioletPrimary.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable {
                                    selectedCurrency = cur
                                    showCurrencyDialog = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cur, color = bondTextPrimary(), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun StorageAndDataFullScreen(
    settings: LocalAppSettings,
    onBack: () -> Unit,
    onClearCache: () -> Unit,
    onUpdateQuality: (String) -> Unit,
    onToggleMobileAuto: (Boolean) -> Unit,
    onToggleWifiAuto: (Boolean) -> Unit,
    onToggleLessDataCalls: (Boolean) -> Unit,
    onResetNetworkStats: () -> Unit
) {
    BackHandler { onBack() }

    val videosMb = 680f
    val photosMb = 340f
    val voiceMb = 120f
    val cacheMb = settings.storageCacheMb.toFloat()
    val totalMb = videosMb + photosMb + voiceMb + cacheMb
    val totalGbText = String.format(Locale.US, "%.1f GB", totalMb / 1024f)

    var animateRing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateRing = true }
    val ringProgress by animateFloatAsState(
        targetValue = if (animateRing) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "storageRing"
    )

    var showQualityMenu by remember { mutableStateOf(false) }
    var editMode by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val colorVideos = Color(0xFF52525B)
    val colorPhotos = Color(0xFF22D3EE)
    val colorVoice = Color(0xFFEC4899)
    val colorCache = Color(0xFFA1A1AA)

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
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
                        .testTag("storage_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Storage & Data", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                TextButton(onClick = { editMode = !editMode }) {
                    Text(if (editMode) "Done" else "Edit", color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Storage Donut Card
                BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // Animated Glowing Donut Ring
                            Box(
                                modifier = Modifier.size(156.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val donutTrackColor = if (bondIsDark()) Color.White.copy(alpha = 0.08f) else Color(0xFF09090B).copy(alpha = 0.12f)
                                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                    val strokeWidth = 18.dp.toPx()
                                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                                    drawArc(
                                        color = donutTrackColor,
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                    val sum = (totalMb.coerceAtLeast(1f))
                                    val segments = listOf(
                                        videosMb to colorVideos,
                                        photosMb to colorPhotos,
                                        voiceMb to colorVoice,
                                        cacheMb to colorCache
                                    ).filter { it.first > 0f }

                                    var startAngle = -85f
                                    val gap = 14f
                                    val usableSweep = 360f - (segments.size * gap)
                                    segments.forEach { (value, color) ->
                                        val sweep = (value / sum) * usableSweep * ringProgress
                                        // Subtle outer glow pass
                                        drawArc(
                                            color = color.copy(alpha = 0.28f),
                                            startAngle = startAngle,
                                            sweepAngle = sweep.coerceAtLeast(4f),
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = color,
                                            startAngle = startAngle,
                                            sweepAngle = sweep.coerceAtLeast(4f),
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )
                                        startAngle += sweep + gap
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = totalGbText,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = bondTextPrimary()
                                    )
                                    Text(
                                        text = "Used of 15 GB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                StorageLegendRow(color = colorVideos, title = "Videos", sizeText = "${videosMb.toInt()} MB")
                                StorageLegendRow(color = colorPhotos, title = "Photos", sizeText = "${photosMb.toInt()} MB")
                                StorageLegendRow(color = colorVoice, title = "Voice Notes", sizeText = "${voiceMb.toInt()} MB")
                                StorageLegendRow(color = colorCache, title = "Cache", sizeText = "${cacheMb.toInt()} MB")
                            }
                        }

                        HorizontalDivider(color = bondBorderColor())

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (editMode) {
                                Text(
                                    text = "${settings.storageCacheMb} MB safe to remove",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Spacer(Modifier.width(1.dp))
                            }
                            Surface(
                                color = VioletPrimary.copy(alpha = if (settings.storageCacheMb > 0) 0.5f else 0.2f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .border(1.dp, VioletVibrant.copy(alpha = 0.65f), RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = settings.storageCacheMb > 0, onClick = onClearCache)
                                    .testTag("clear_cache_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (editMode) {
                                        Icon(Icons.Default.CleaningServices, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        text = if (settings.storageCacheMb > 0) "Clear Cache" else "Cache Clean ✓",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary()
                                    )
                                }
                            }
                        }
                    }
                }

                // Media Upload Quality & Switches Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showQualityMenu = true }
                                    .padding(vertical = 12.dp)
                                    .testTag("media_quality_row"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Hd, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Media Upload Quality", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(settings.mediaUploadQuality, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(settings.mediaUploadQuality, style = MaterialTheme.typography.labelLarge, color = bondAccentText(), fontWeight = FontWeight.Medium)
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            DropdownMenu(expanded = showQualityMenu, onDismissRequest = { showQualityMenu = false }) {
                                listOf("HD Quality", "Standard", "Data Saver").forEach { q ->
                                    DropdownMenuItem(
                                        text = { Text(q) },
                                        onClick = {
                                            showQualityMenu = false
                                            onUpdateQuality(q)
                                        }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = bondBorderColor())
                        StorageToggleRow(
                            icon = Icons.Default.SignalCellularAlt,
                            title = "Auto-download on Mobile Data",
                            checked = settings.autoDownloadMobile,
                            onCheckedChange = onToggleMobileAuto
                        )
                        HorizontalDivider(color = bondBorderColor())
                        StorageToggleRow(
                            icon = Icons.Default.Wifi,
                            title = "Auto-download on Wi-Fi",
                            checked = settings.autoDownloadWifi,
                            onCheckedChange = onToggleWifiAuto
                        )
                        HorizontalDivider(color = bondBorderColor())
                        StorageToggleRow(
                            icon = Icons.Default.Call,
                            title = "Use Less Data for Calls",
                            checked = settings.lessDataForCalls,
                            onCheckedChange = onToggleLessDataCalls
                        )
                    }
                }

                // Network Usage Card
                BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Network Usage", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Box(Modifier.size(5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
                            Text("${settings.networkUsageMb} MB", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "Reset Statistics",
                            style = MaterialTheme.typography.labelLarge,
                            color = bondAccentText(),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showResetConfirm = true }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("reset_network_stats_button")
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Network Statistics?") },
            text = { Text("This clears the recorded sent & received data counter back to 0 MB.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetNetworkStats()
                    }
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StorageLegendRow(color: Color, title: String, sizeText: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            Text(sizeText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StorageToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = bondTextPrimary(),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CyanVerified,
                checkedTrackColor = VioletPrimary,
                uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
