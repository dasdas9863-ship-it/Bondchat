package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.SampleSeedData
import com.example.data.model.CallLogEntry
import com.example.data.model.UserProfile
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

// --- 1. CALLS HISTORY SCREEN ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallsHistoryFullScreen(
    currentUserId: String,
    callLogs: List<CallLogEntry>,
    friends: List<UserProfile> = SampleSeedData.starterMatchProfiles,
    onBack: () -> Unit,
    onStartAudioCall: (peerUid: String, peerName: String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var filterTab by remember { mutableStateOf("ALL") }
    var showDialerSheet by remember { mutableStateOf(false) }
    var pendingCallTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingCallTarget
        pendingCallTarget = null
        if (granted && target != null) {
            onStartAudioCall(target.first, target.second)
        }
    }

    fun triggerAudioCall(peerUid: String, peerName: String) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onStartAudioCall(peerUid, peerName)
        } else {
            pendingCallTarget = peerUid to peerName
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val starterCallSamples = remember(currentUserId) {
        listOf(
            CallLogEntry(
                id = "sample_call_1",
                callerId = "demo_ananya",
                callerName = "Ananya Sharma",
                receiverId = currentUserId,
                receiverName = "You",
                status = "COMPLETED",
                durationSec = 268,
                isCompanionCall = false
            ),
            CallLogEntry(
                id = "sample_call_2",
                callerId = "demo_meera",
                callerName = "Meera Nair",
                receiverId = currentUserId,
                receiverName = "You",
                status = "MISSED",
                durationSec = 0,
                isCompanionCall = false
            ),
            CallLogEntry(
                id = "sample_call_3",
                callerId = currentUserId,
                callerName = "You",
                receiverId = "demo_kabir",
                receiverName = "Kabir Verma",
                status = "COMPLETED",
                durationSec = 725,
                isCompanionCall = false
            ),
            CallLogEntry(
                id = "sample_call_4",
                callerId = "demo_sunita",
                callerName = "Sunita Deshmukh",
                receiverId = currentUserId,
                receiverName = "You",
                status = "COMPLETED",
                durationSec = 1122,
                isCompanionCall = true
            ),
            CallLogEntry(
                id = "sample_call_5",
                callerId = "demo_rohan",
                callerName = "Rohan Malhotra",
                receiverId = currentUserId,
                receiverName = "You",
                status = "MISSED",
                durationSec = 0,
                isCompanionCall = false
            )
        )
    }

    val mergedLogs = remember(callLogs, starterCallSamples) {
        (callLogs + starterCallSamples).distinctBy { it.id }
    }
    val missedCount = remember(mergedLogs) { mergedLogs.count { it.status == "MISSED" } }
    val visibleLogs = remember(mergedLogs, filterTab) {
        if (filterTab == "MISSED") mergedLogs.filter { it.status == "MISSED" } else mergedLogs
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    Column {
                        Text(
                            text = "BondChat",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Calls",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(14.dp, CircleShape, ambientColor = VioletVibrant, spotColor = VioletPrimary)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                        .clickable { showDialerSheet = true }
                        .testTag("calls_dialer_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Dialpad, contentDescription = "Call a friend", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }

            // Segmented All / Missed Pill Bar
            BondGlassCard(
                cornerRadius = 50.dp,
                glowAlpha = 0.16f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ALL" to "All", "MISSED" to "Missed ($missedCount)").forEach { (key, label) ->
                        val active = filterTab == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .then(
                                    if (active) Modifier.background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                    else Modifier
                                )
                                .clickable { filterTab = key }
                                .testTag("calls_filter_$key"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = label,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                                if (key == "MISSED" && missedCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(CoralDanger)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(visibleLogs, key = { it.id }) { log ->
                    val outgoing = log.callerId == currentUserId
                    val peerUid = if (outgoing) log.receiverId else log.callerId
                    val peerName = if (outgoing) log.receiverName else log.callerName
                    val isMissed = log.status == "MISSED"
                    val timeLabel = remember(log.createdAt, log.id) {
                        val ms = log.createdAt?.toDate()?.time
                        if (ms != null) {
                            SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()).format(Date(ms))
                        } else {
                            when (log.id) {
                                "sample_call_1" -> "Today, 2:15 PM"
                                "sample_call_2" -> "Today, 11:40 AM"
                                "sample_call_3" -> "Yesterday"
                                "sample_call_4" -> "16 Dec"
                                else -> "15 Dec"
                            }
                        }
                    }
                    val durationText = "%02d:%02d".format(log.durationSec / 60, log.durationSec % 60)

                    BondGlassCard(
                        cornerRadius = 20.dp,
                        onClick = { triggerAudioCall(peerUid, peerName) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BondAvatar(
                                name = peerName,
                                size = 50.dp,
                                verified = log.isCompanionCall
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = peerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = bondTextPrimary(),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (log.isCompanionCall) {
                                        Icon(Icons.Default.Verified, contentDescription = "Verified Companion", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = when {
                                            isMissed -> Icons.AutoMirrored.Filled.CallMissed
                                            outgoing -> Icons.AutoMirrored.Filled.CallMade
                                            else -> Icons.AutoMirrored.Filled.CallReceived
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            isMissed -> CoralDanger
                                            outgoing -> VioletVibrant
                                            else -> EmeraldOnline
                                        },
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = when {
                                            isMissed -> "Missed Audio Call"
                                            log.isCompanionCall -> "Companion Call • $durationText"
                                            else -> "Audio • $durationText"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isMissed) CoralDanger else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                                    .clickable { triggerAudioCall(peerUid, peerName) }
                                    .testTag("callback_${peerUid}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "Call $peerName", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialerSheet) {
        ModalBottomSheet(onDismissRequest = { showDialerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Start Encrypted Audio Call", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                friends.filter { it.userId != currentUserId }.forEach { friend ->
                    BondGlassCard(
                        cornerRadius = 18.dp,
                        onClick = {
                            showDialerSheet = false
                            triggerAudioCall(friend.userId, friend.displayName)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BondAvatar(name = friend.displayName, size = 44.dp, online = friend.onlineStatus == "Online")
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(friend.displayName, fontWeight = FontWeight.SemiBold)
                                Text(friend.city, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = bondAccentText())
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// --- 2. LIVE LOCATION SHARING SCREEN ---

@SuppressLint("MissingPermission")
@Composable
fun LiveLocationFullScreen(
    peerName: String,
    onBack: () -> Unit,
    onShareLocationMessage: (durationLabel: String, lat: Double, lng: Double) -> Unit,
    onStopSharing: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var selectedDuration by remember { mutableStateOf("1h") }
    var lat by remember { mutableDoubleStateOf(19.0607) }
    var lng by remember { mutableDoubleStateOf(72.8362) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            runCatching {
                val client = LocationServices.getFusedLocationProviderClient(context)
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            lat = loc.latitude
                            lng = loc.longitude
                        }
                    }
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "loc_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "loc_ring"
    )

    BondAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            // Styled Dark Purple Map Canvas with Streets, Glowing Route & Live Pins
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF190C33), Color(0xFF110724), Color(0xFF0A0416))
                    )
                )
                val step = 46.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(Color(0x18A855F7), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.2f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color(0x168B5CF6), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
                    y += step
                }
                // Diagonal avenue lines
                drawLine(Color(0x287C3AED), Offset(0f, size.height * 0.28f), Offset(size.width, size.height * 0.14f), strokeWidth = 6f)
                drawLine(Color(0x24EC4899), Offset(size.width * 0.1f, 0f), Offset(size.width * 0.82f, size.height * 0.72f), strokeWidth = 5f)

                val peerPoint = Offset(size.width * 0.28f, size.height * 0.30f)
                val myPoint = Offset(size.width * 0.74f, size.height * 0.48f)

                val routePath = Path().apply {
                    moveTo(peerPoint.x, peerPoint.y)
                    cubicTo(
                        size.width * 0.46f, size.height * 0.22f,
                        size.width * 0.56f, size.height * 0.56f,
                        myPoint.x, myPoint.y
                    )
                }
                drawPath(
                    path = routePath,
                    brush = Brush.linearGradient(listOf(CyanVerified, VioletVibrant, RoseAccent)),
                    style = Stroke(
                        width = 7f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                    )
                )

                // Peer pin
                drawCircle(CyanVerified.copy(alpha = 0.25f), radius = 34.dp.toPx(), center = peerPoint)
                drawCircle(Color.White, radius = 12.dp.toPx(), center = peerPoint)
                drawCircle(CyanVerified, radius = 8.dp.toPx(), center = peerPoint)

                // Live animated pulse around user's pin
                drawCircle(VioletVibrant.copy(alpha = 0.28f), radius = (38f * pulseScale).dp.toPx() / 3f, center = myPoint)
                drawCircle(Color.White, radius = 13.dp.toPx(), center = myPoint)
                drawCircle(VioletPrimary, radius = 9.dp.toPx(), center = myPoint)
            }

            // Top Floating Navigation Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC1E1238))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }

                Surface(
                    color = Color(0xCC1E1238),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmeraldOnline))
                        Text("Live Location • Active", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC1E1238))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable {
                            if (!hasLocationPermission) {
                                locPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Center GPS", tint = bondAccentText(), modifier = Modifier.size(20.dp))
                }
            }

            // Bottom Frosted Location Control Sheet
            BondGlassCard(
                cornerRadius = 28.dp,
                glowAlpha = 0.4f,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .scale(1f)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(VioletVibrant, VioletElectric))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sharing with $peerName",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = bondTextPrimary()
                            )
                            Text(
                                text = "1.8 km away • 6 mins • %.4f, %.4f".format(lat, lng),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!hasLocationPermission) {
                        Surface(
                            color = VioletPrimary.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { locPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
                        ) {
                            Text(
                                text = "Tap to enable device GPS for real-time coordinates",
                                style = MaterialTheme.typography.labelMedium,
                                color = bondTextPrimary(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Text("Extend Sharing Duration", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("15m", "1h", "8h").forEach { dur ->
                            val selected = selectedDuration == dur
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary))
                                        else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.08f)))
                                    )
                                    .border(1.dp, if (selected) VioletVibrant else bondBorderColor(), RoundedCornerShape(14.dp))
                                    .clickable { selectedDuration = dur },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(dur, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CoralDanger.copy(alpha = 0.18f))
                                .border(1.dp, CoralDanger.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                                .clickable(onClick = onStopSharing)
                                .testTag("stop_sharing_location_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Stop Sharing", color = CoralDanger, fontWeight = FontWeight.SemiBold)
                        }

                        BondGlowButton(
                            text = "Send Live Pin",
                            onClick = { onShareLocationMessage(selectedDuration, lat, lng) },
                            modifier = Modifier.weight(1.2f).height(50.dp).testTag("send_live_location_button")
                        )
                    }
                }
            }
        }
    }
}

// --- 3. SCAN QR CODE (CAMERAX + ZXING + GALLERY PICKER) ---

@Composable
fun ScanQrCodeFullScreen(
    onBack: () -> Unit,
    onOpenMyQr: () -> Unit,
    onQrScanned: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var torchOn by remember { mutableStateOf(false) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var handledCode by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            val bmp = BitmapFactory.decodeStream(stream) ?: return@use null
                            decodeQrFromBitmap(bmp)
                        }
                    }.getOrNull()
                }
                if (!decoded.isNullOrBlank()) {
                    handledCode = true
                    onQrScanned(decoded)
                } else {
                    scanError = "No valid BondChat QR code found in that image"
                }
            }
        }
    }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    BondAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val providerFuture = ProcessCameraProvider.getInstance(ctx)
                        providerFuture.addListener({
                            runCatching {
                                val provider = providerFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val reader = MultiFormatReader()
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also { imageAnalysis ->
                                        imageAnalysis.setAnalyzer(cameraExecutor) { proxy ->
                                            try {
                                                if (!handledCode && (proxy.format == ImageFormat.YUV_420_888 || proxy.planes.isNotEmpty())) {
                                                    val buffer = proxy.planes[0].buffer
                                                    val data = ByteArray(buffer.remaining())
                                                    buffer.get(data)
                                                    val source = PlanarYUVLuminanceSource(
                                                        data,
                                                        proxy.width,
                                                        proxy.height,
                                                        0,
                                                        0,
                                                        proxy.width,
                                                        proxy.height,
                                                        false
                                                    )
                                                    val bitmap = BinaryBitmap(HybridBinarizer(source))
                                                    val result = runCatching { reader.decode(bitmap) }.getOrNull()
                                                    if (result != null && result.text.isNotBlank()) {
                                                        handledCode = true
                                                        previewView.post { onQrScanned(result.text.trim()) }
                                                    }
                                                }
                                            } finally {
                                                proxy.close()
                                            }
                                        }
                                    }
                                provider.unbindAll()
                                val cam = provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    analysis
                                )
                                cameraRef = cam
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("Camera Permission Needed", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Allow camera access to scan a friend's QR code, or upload a QR screenshot from gallery.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    BondGlowButton(
                        text = "Enable Camera",
                        onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Glowing Viewfinder Frame
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(240.dp)
                    .border(2.5.dp, Brush.linearGradient(listOf(VioletVibrant, RoseAccent, CyanVerified)), RoundedCornerShape(28.dp))
            )

            // Top Header Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA190C33))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Scan QR Code", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (torchOn) VioletPrimary else Color(0xAA190C33))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable {
                            torchOn = !torchOn
                            cameraRef?.cameraControl?.enableTorch(torchOn)
                        }
                        .testTag("qr_torch_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (torchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                        contentDescription = "Toggle flashlight",
                        tint = Color.White
                    )
                }
            }

            // Bottom Actions Card
            BondGlassCard(
                cornerRadius = 26.dp,
                glowAlpha = 0.35f,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (scanError != null) {
                        Text(scanError!!, color = CoralDanger, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text(
                            "Align your friend's BondChat QR inside the frame",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
                                .clickable {
                                    galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                                .testTag("qr_upload_gallery_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text("Gallery", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                .clickable(onClick = onOpenMyQr)
                                .testTag("qr_switch_my_qr_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text("My QR Code", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                        }
                    }
                    TextButton(onClick = { showManualDialog = true }) {
                        Text("Enter BondChat ID manually", color = bondAccentText())
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Add Friend by Bond ID") },
            text = {
                OutlinedTextField(
                    value = manualCode,
                    onValueChange = { manualCode = it },
                    label = { Text("Bond ID or bondchat://add/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (manualCode.isNotBlank()) {
                            showManualDialog = false
                            onQrScanned(manualCode.trim())
                        }
                    }
                ) { Text("Connect") }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("Cancel") }
            }
        )
    }
}

private fun decodeQrFromBitmap(bmp: Bitmap): String? {
    val width = bmp.width
    val height = bmp.height
    val pixels = IntArray(width * height)
    bmp.getPixels(pixels, 0, width, 0, 0, width, height)
    val source = RGBLuminanceSource(width, height, pixels)
    val binary = BinaryBitmap(HybridBinarizer(source))
    return runCatching { MultiFormatReader().decode(binary).text }.getOrNull()
}
