package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ScreenshotMonitor
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// Pure testable helpers
enum class MessageTimerOption(val key: String, val label: String) {
    OFF("OFF", "Off"),
    HOURS_24("24H", "24h"),
    DAYS_7("7D", "7d"),
    DAYS_90("90D", "90d");

    companion object {
        fun fromKey(key: String): MessageTimerOption =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OFF
    }
}

object SafetyCheckInFormatter {
    fun formatHms(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }

    fun progressFraction(remainingSeconds: Int, totalSeconds: Int): Float {
        if (totalSeconds <= 0) return 0f
        return (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    }
}

enum class ReferralInviteStatus { PENDING, CLAIMABLE, CREDITED }

data class ReferralFriendRow(
    val id: String,
    val name: String,
    val subtitle: String,
    val rewardInr: Int,
    val status: ReferralInviteStatus
)

data class ReferralTotals(
    val totalEarnedInr: Int,
    val pendingInr: Int,
    val claimedCount: Int,
    val successfulInvites: Int
)

object ReferralRewardsCalculator {
    fun computeTotals(friends: List<ReferralFriendRow>): ReferralTotals {
        val earned = friends.filter { it.status == ReferralInviteStatus.CREDITED }.sumOf { it.rewardInr }
        val pending = friends.filter { it.status != ReferralInviteStatus.CREDITED }.sumOf { it.rewardInr }
        val claimedCount = friends.count { it.status == ReferralInviteStatus.CREDITED }
        val successful = friends.count { it.status == ReferralInviteStatus.CREDITED || it.status == ReferralInviteStatus.CLAIMABLE }
        return ReferralTotals(earned, pending, claimedCount, successful)
    }

    fun claimFriend(friends: List<ReferralFriendRow>, friendId: String): List<ReferralFriendRow> =
        friends.map {
            if (it.id == friendId && it.status == ReferralInviteStatus.CLAIMABLE) {
                it.copy(status = ReferralInviteStatus.CREDITED)
            } else {
                it
            }
        }
}

object BadgeProgressCalculator {
    fun fraction(current: Int, target: Int): Float {
        if (target <= 0) return 0f
        return (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }
}

@Composable
private fun BondSubScreenHeader(
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(bondSoftSurface(0.08f, 0.90f))
                .border(1.dp, bondBorderColor(), CircleShape)
                .clickable(onClick = onBack)
                .testTag("subscreen_back_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Back",
                tint = bondTextPrimary()
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = bondTextPrimary(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            textAlign = TextAlign.Center
        )
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            if (trailing != null) {
                trailing()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 1. Chat Privacy Screen
// ---------------------------------------------------------------------------
@Composable
fun ChatPrivacyFullScreen(
    hideOnlineStatus: Boolean,
    disappearing24h: Boolean,
    onToggleHideOnline: (Boolean) -> Unit,
    onToggleDisappearing24h: (Boolean) -> Unit,
    onOpenCloseFriends: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var screenshotAlerts by remember { mutableStateOf(true) }
    var blockScreenRecording by remember { mutableStateOf(true) }
    var hidePreviewInSwitcher by remember { mutableStateOf(true) }
    var readReceipts by remember { mutableStateOf(true) }
    var typingIndicator by remember { mutableStateOf(false) }
    var selectedTimer by remember(disappearing24h) {
        mutableStateOf(if (disappearing24h) MessageTimerOption.HOURS_24 else MessageTimerOption.OFF)
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BondSubScreenHeader(
                title = "Chat Privacy",
                onBack = onBack,
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(VioletPrimary.copy(alpha = 0.22f))
                            .border(1.dp, VioletVibrant.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                    }
                }
            )

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                    color = bondSoftSurface(0.08f, 0.90f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(VioletVibrant))
                        Text(
                            "BondChat Shield Active",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = bondTextSecondary()
                        )
                    }
                }
            }

            Text(
                "SCREEN PROTECTION",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = bondTextSecondary(),
                modifier = Modifier.padding(start = 6.dp)
            )
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    PrivacyToggleRow(
                        icon = Icons.Default.ScreenshotMonitor,
                        title = "Screenshot Alerts",
                        subtitle = "Notify when someone takes a screenshot",
                        checked = screenshotAlerts,
                        onCheckedChange = {
                            screenshotAlerts = it
                            onNotify(if (it) "Screenshot alerts enabled" else "Screenshot alerts disabled")
                        }
                    )
                    HorizontalDivider(color = bondBorderColor())
                    PrivacyToggleRow(
                        icon = Icons.Default.VideocamOff,
                        title = "Block Screen Recording",
                        subtitle = "Blacks out private chats during capture",
                        checked = blockScreenRecording,
                        onCheckedChange = {
                            blockScreenRecording = it
                            onNotify(if (it) "Screen recording block active" else "Screen recording allowed")
                        }
                    )
                    HorizontalDivider(color = bondBorderColor())
                    PrivacyToggleRow(
                        icon = Icons.Default.VisibilityOff,
                        title = "Hide Preview in App Switcher",
                        subtitle = "Blurs chat contents in recent apps preview",
                        checked = hidePreviewInSwitcher,
                        onCheckedChange = {
                            hidePreviewInSwitcher = it
                            onNotify(if (it) "App switcher privacy enabled" else "App switcher privacy disabled")
                        }
                    )
                }
            }

            Text(
                "VISIBILITY & STATUS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = bondTextSecondary(),
                modifier = Modifier.padding(start = 6.dp)
            )
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    PrivacyToggleRow(
                        icon = Icons.Default.DoneAll,
                        title = "Read Receipts",
                        subtitle = "Show when you have read messages",
                        checked = readReceipts,
                        onCheckedChange = { readReceipts = it }
                    )
                    HorizontalDivider(color = bondBorderColor())
                    PrivacyToggleRow(
                        icon = Icons.Default.MoreHoriz,
                        title = "Typing Indicator",
                        subtitle = "Let others see when you are typing",
                        checked = typingIndicator,
                        onCheckedChange = { typingIndicator = it }
                    )
                    HorizontalDivider(color = bondBorderColor())
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onOpenCloseFriends)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
                            Column {
                                Text("Last Seen & Online", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                Text(
                                    if (hideOnlineStatus) "Hidden from everyone" else "Visible to close circle",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = bondTextSecondary()
                                )
                            }
                        }
                        Surface(
                            color = VioletPrimary.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                                .clickable {
                                    onToggleHideOnline(!hideOnlineStatus)
                                    onOpenCloseFriends()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Close Friends", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = bondAccentText())
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(horizontal = 6.dp)) {
                Text(
                    "DEFAULT MESSAGE TIMER",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = bondTextSecondary()
                )
                Text(
                    "Automatically delete new messages after the set time",
                    style = MaterialTheme.typography.bodySmall,
                    color = bondTextSecondary()
                )
            }

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(bondSoftSurface(0.06f, 0.85f))
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MessageTimerOption.entries.forEach { option ->
                            val selected = selectedTimer == option
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (selected) Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary))
                                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                    )
                                    .clickable {
                                        selectedTimer = option
                                        onToggleDisappearing24h(option != MessageTimerOption.OFF)
                                        onNotify("Default message timer set to ${option.label}")
                                    }
                                    .testTag("timer_${option.key.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else bondTextSecondary()
                                )
                            }
                        }
                    }
                    Text(
                        "Applies to all new individual BondChat conversations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = bondTextSecondary(),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PrivacyToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = VioletPrimary,
                uncheckedThumbColor = bondTextSecondary(),
                uncheckedTrackColor = bondSoftSurface(0.14f, 0.9f)
            )
        )
    }
}

// ---------------------------------------------------------------------------
// 2. Safety Check-In Screen
// ---------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SafetyCheckInFullScreen(
    onTriggerSos: (String) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var totalSeconds by remember { mutableIntStateOf(7200) }
    var remainingSeconds by remember { mutableIntStateOf(6138) } // 01:42:18
    var isActive by remember { mutableStateOf(true) }
    var sosTriggered by remember { mutableStateOf(false) }
    var sharedContacts by remember { mutableStateOf(listOf("Ananya", "Rohan", "Mom")) }

    LaunchedEffect(isActive) {
        while (isActive && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
    }

    val ringProgress by animateFloatAsState(
        targetValue = SafetyCheckInFormatter.progressFraction(remainingSeconds, totalSeconds),
        label = "checkin_ring"
    )
    val trackColor = bondSoftSurface(0.14f, 0.85f)

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BondSubScreenHeader(
                title = "Safety Check-In",
                onBack = onBack,
                trailing = {
                    Surface(
                        color = (if (isActive) EmeraldOnline else AmberGold).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, (if (isActive) EmeraldOnline else AmberGold).copy(alpha = 0.65f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = if (isActive) "Active" else "Safe",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) EmeraldOnline else AmberGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            )

            // Meetup Context Pill
            Surface(
                color = bondSoftSurface(0.08f, 0.90f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                    Text(
                        "Coffee Meetup • Bandra West, Mumbai",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = bondTextPrimary()
                    )
                }
            }

            // Glowing Countdown Timer Ring
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                if (sosTriggered) CoralDanger else VioletElectric,
                                if (sosTriggered) RoseAccent else EmeraldOnline,
                                if (sosTriggered) CoralDanger else VioletPrimary
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * ringProgress,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        if (sosTriggered) Icons.Default.WarningAmber else Icons.Default.Shield,
                        contentDescription = null,
                        tint = if (sosTriggered) CoralDanger else EmeraldOnline,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = SafetyCheckInFormatter.formatHms(remainingSeconds),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = bondTextPrimary()
                    )
                    Text(
                        text = if (sosTriggered) "SOS ALERT SENT" else "NEXT CHECK-IN DUE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = if (sosTriggered) CoralDanger else bondTextSecondary()
                    )
                }
            }

            // Shared Contacts Card
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.People, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                        Text(
                            "Live Location Shared With",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sharedContacts.forEach { person ->
                            Surface(
                                color = bondSoftSurface(0.10f, 0.88f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(50))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmeraldOnline))
                                    Text(person, style = MaterialTheme.typography.labelMedium, color = bondTextPrimary())
                                }
                            }
                        }
                    }
                }
            }

            // Primary Actions
            BondGlowButton(
                text = "I'm Safe • Check In Now",
                leadingIcon = Icons.Default.CheckCircle,
                onClick = {
                    isActive = false
                    sosTriggered = false
                    remainingSeconds = totalSeconds
                    onNotify("Safety check-in confirmed! Contacts notified you're safe.")
                },
                modifier = Modifier.fillMaxWidth().testTag("safety_im_safe_button")
            )

            Surface(
                color = bondSoftSurface(0.08f, 0.92f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        totalSeconds += 1800
                        remainingSeconds += 1800
                        isActive = true
                        onNotify("Timer extended by 30 minutes")
                    }
                    .testTag("safety_extend_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("30 Mins Extend", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                }
            }

            // Interactive Slide for Instant SOS
            SosSlideControl(
                triggered = sosTriggered,
                onTriggered = {
                    sosTriggered = true
                    onTriggerSos("Emergency SOS triggered from Safety Check-In timer.")
                    onNotify("Instant SOS alert dispatched to trusted contacts & safety team.")
                }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SosSlideControl(
    triggered: Boolean,
    onTriggered: () -> Unit
) {
    val thumbSizeDp = 50.dp
    val density = LocalDensity.current
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(50))
            .background(CoralDanger.copy(alpha = if (triggered) 0.35f else 0.16f))
            .border(1.5.dp, CoralDanger.copy(alpha = 0.72f), RoundedCornerShape(50))
            .padding(5.dp)
    ) {
        val maxOffsetPx = with(density) { (maxWidth - thumbSizeDp).toPx() }.coerceAtLeast(1f)
        Text(
            text = if (triggered) "SOS Alert Sent • Stay Safe" else "Slide for Instant SOS Alert",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (bondIsDark()) Color(0xFFFCA5A5) else Color(0xFF991B1B),
            modifier = Modifier.align(Alignment.Center)
        )
        Box(
            modifier = Modifier
                .offset { IntOffset((if (triggered) maxOffsetPx else dragOffsetPx).roundToInt(), 0) }
                .size(thumbSizeDp)
                .shadow(10.dp, CircleShape, ambientColor = CoralDanger)
                .clip(CircleShape)
                .background(CoralDanger)
                .pointerInput(triggered, maxOffsetPx) {
                    if (triggered) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffsetPx > maxOffsetPx * 0.72f) {
                                dragOffsetPx = maxOffsetPx
                                onTriggered()
                            } else {
                                dragOffsetPx = 0f
                            }
                        },
                        onDragCancel = { dragOffsetPx = 0f },
                        onHorizontalDrag = { _, delta ->
                            dragOffsetPx = (dragOffsetPx + delta).coerceIn(0f, maxOffsetPx)
                        }
                    )
                }
                .clickable {
                    if (!triggered) onTriggered()
                }
                .testTag("sos_slide_thumb"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (triggered) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Trigger SOS alert",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Referral Rewards Screen
// ---------------------------------------------------------------------------
@Composable
fun ReferralRewardsFullScreen(
    referralCode: String,
    onNotify: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var friends by remember {
        mutableStateOf(
            listOf(
                ReferralFriendRow("r1", "Priya Sharma", "Completed first chat", 200, ReferralInviteStatus.CREDITED),
                ReferralFriendRow("r2", "Kabir Sen", "Verified profile", 200, ReferralInviteStatus.CLAIMABLE),
                ReferralFriendRow("r3", "Riya Das", "Joined today", 200, ReferralInviteStatus.CREDITED),
                ReferralFriendRow("r4", "Arjun Mehta", "Invite sent", 200, ReferralInviteStatus.PENDING),
                ReferralFriendRow("r5", "Meera Nair", "Completed KYC", 200, ReferralInviteStatus.CLAIMABLE),
                ReferralFriendRow("r6", "Dev Roy", "Joined yesterday", 600, ReferralInviteStatus.CREDITED),
                ReferralFriendRow("r7", "Nisha Patel", "First booking", 200, ReferralInviteStatus.CREDITED)
            )
        )
    }
    val totals = remember(friends) { ReferralRewardsCalculator.computeTotals(friends) }
    val shareMessage = "Join me on BondChat! Use my referral code $referralCode to earn ₹200 bonus credits."

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BondSubScreenHeader(
                title = "Referral Rewards",
                onBack = onBack
            )

            // Total Earned Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(18.dp, RoundedCornerShape(26.dp), ambientColor = VioletVibrant)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF27272A), Color(0xFF18181B), Color(0xFF09090B))))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TOTAL EARNED", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.80f))
                            Text("₹${totals.totalEarnedInr}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("${totals.successfulInvites} successful invites", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                        }
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.padding(12.dp).size(30.dp))
                        }
                    }

                    // Referral Code Pill + Copy/Share
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.26f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("YOUR CODE", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                            Text(referralCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .clickable {
                                        clipboard.setText(AnnotatedString(referralCode))
                                        onNotify("Referral code copied!")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(VioletVibrant)
                                    .clickable {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareMessage)
                                        }
                                        runCatching { context.startActivity(Intent.createChooser(intent, "Share BondChat Invite")) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share invite", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Stats Strip
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RewardStatTile("Pending", "₹${totals.pendingInr}", AmberGold, Modifier.weight(1f))
                RewardStatTile("Claimed", "${totals.claimedCount}", EmeraldOnline, Modifier.weight(1f))
                RewardStatTile("Rank", "#14", CyanVerified, Modifier.weight(1f))
            }

            Text(
                "Invited Friends",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = bondTextPrimary()
            )

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    friends.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BondAvatar(name = row.name, size = 42.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                Text("${row.subtitle} • ₹${row.rewardInr}", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            }
                            when (row.status) {
                                ReferralInviteStatus.CLAIMABLE -> {
                                    Button(
                                        onClick = {
                                            friends = ReferralRewardsCalculator.claimFriend(friends, row.id)
                                            onNotify("₹${row.rewardInr} claimed to your BondChat Wallet!")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.height(48.dp).testTag("claim_reward_${row.id}")
                                    ) {
                                        Text("Claim", fontWeight = FontWeight.Bold)
                                    }
                                }
                                ReferralInviteStatus.CREDITED -> {
                                    Surface(
                                        color = EmeraldOnline.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            "Credited ✓",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldOnline,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                ReferralInviteStatus.PENDING -> {
                                    Surface(
                                        color = AmberGold.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            "Pending",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (bondIsDark()) AmberGold else Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (idx < friends.lastIndex) {
                            HorizontalDivider(color = bondBorderColor())
                        }
                    }
                }
            }

            Surface(
                color = bondSoftSurface(0.06f, 0.88f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, bondBorderColor(), RoundedCornerShape(18.dp))
            ) {
                Text(
                    "Earn ₹200 for every friend who signs up, verifies their profile, and sends their first message on BondChat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = bondTextSecondary(),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RewardStatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    BondGlassCard(cornerRadius = 18.dp, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
        }
    }
}

// ---------------------------------------------------------------------------
// 4. My Badges Screen
// ---------------------------------------------------------------------------
private data class EarnedBadgeUi(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

private data class LockedBadgeUi(
    val title: String,
    val subtitle: String,
    val current: Int,
    val target: Int,
    val icon: ImageVector
)

@Composable
fun MyBadgesFullScreen(
    displayName: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val earnedBadges = remember {
        listOf(
            EarnedBadgeUi("Verified Pro", "Identity & KYC checked", Icons.Default.Verified, CyanVerified),
            EarnedBadgeUi("30-Day Streak", "Active every day", Icons.Default.LocalFireDepartment, AmberGold),
            EarnedBadgeUi("Top Host", "4.9★ meetup host rating", Icons.Default.Star, RoseAccent),
            EarnedBadgeUi("Social Butterfly", "50+ friendly chats", Icons.Default.Groups, EmeraldOnline)
        )
    }
    val lockedBadges = remember {
        listOf(
            LockedBadgeUi("Super Connector", "Make 25 mutual friend connections", 18, 25, Icons.Default.People),
            LockedBadgeUi("Event Legend", "Host 5 verified group meetups", 3, 5, Icons.Default.EmojiEvents),
            LockedBadgeUi("Safety Champion", "Complete 10 safe check-ins", 6, 10, Icons.Default.Shield)
        )
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BondSubScreenHeader(title = "My Badges", onBack = onBack)

            // Level & Trust Score Hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(18.dp, RoundedCornerShape(26.dp), ambientColor = VioletVibrant)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF27272A), Color(0xFF09090B))))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Level 8 • BondChat Insider", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(displayName.ifBlank { "BondChat Member" }, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.82f))
                        }
                        Surface(color = Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(14.dp)) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("98/100", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = AmberGold)
                                Text("Trust Score", fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("XP to Level 9", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                            Text("2,450 / 3,000 XP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        LinearProgressIndicator(
                            progress = { 2450f / 3000f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = AmberGold,
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )
                    }
                }
            }

            Text("Earned Badges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                earnedBadges.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { badge ->
                            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.weight(1f)) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(badge.accent.copy(alpha = 0.18f))
                                            .border(1.5.dp, badge.accent.copy(alpha = 0.6f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(badge.icon, contentDescription = null, tint = badge.accent, modifier = Modifier.size(26.dp))
                                    }
                                    Text(badge.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary(), textAlign = TextAlign.Center)
                                    Text(badge.subtitle, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }

            Text("Locked Badges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    lockedBadges.forEachIndexed { idx, badge ->
                        val frac = BadgeProgressCalculator.fraction(badge.current, badge.target)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bondSoftSurface(0.10f, 0.88f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(badge.icon, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(badge.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                    Text("${badge.current}/${badge.target}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = bondAccentText())
                                }
                                Text(badge.subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                                LinearProgressIndicator(
                                    progress = { frac },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                    color = bondAccentText(),
                                    trackColor = bondSoftSurface(0.14f, 0.85f)
                                )
                            }
                        }
                        if (idx < lockedBadges.lastIndex) {
                            HorizontalDivider(color = bondBorderColor())
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
