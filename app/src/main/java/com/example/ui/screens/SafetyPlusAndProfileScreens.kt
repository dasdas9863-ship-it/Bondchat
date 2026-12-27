package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryDeep
import com.example.ui.theme.VioletVibrant

@Composable
fun SafetyHelpCenterScreen(
    onBack: () -> Unit,
    onTriggerSos: () -> Unit,
    onSubmitReport: (targetId: String, reason: String, details: String) -> Unit,
    onOpenLiveSupport: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var showSosDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var activeGuideTitle by remember { mutableStateOf<String?>(null) }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar: < | Safety & Help Center | ?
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
                        .testTag("safety_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Safety & Help Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable {
                            activeGuideTitle = "Quick Safety Overview"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Help Info", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                }
            }

            // Emergency SOS Red Glowing Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(18.dp, RoundedCornerShape(22.dp), ambientColor = CoralDanger.copy(alpha = 0.45f), spotColor = CoralDanger.copy(alpha = 0.35f))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(CoralDanger.copy(alpha = 0.24f), Color(0xFF3A1228))
                        )
                    )
                    .border(1.dp, CoralDanger.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CoralDanger.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Emergency SOS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                        Text(
                            text = "Share live location & alert trusted contacts instantly",
                            style = MaterialTheme.typography.bodySmall,
                            color = bondTextSecondary()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .shadow(10.dp, RoundedCornerShape(50), ambientColor = CoralDanger)
                            .clip(RoundedCornerShape(50))
                            .background(CoralDanger)
                            .clickable { showSosDialog = true }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("emergency_sos_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("SOS", color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // 5 Guide & Report Rows matching Image 2
            SafetyGuideRow(
                icon = Icons.Default.Shield,
                title = "Meetup Safety Guidelines",
                onClick = { activeGuideTitle = "Meetup Safety Guidelines" }
            )
            SafetyGuideRow(
                icon = Icons.Default.ReportProblem,
                title = "Report a User or Issue",
                onClick = { showReportDialog = true }
            )
            SafetyGuideRow(
                icon = Icons.Default.Lock,
                title = "Chat Privacy & Encryption FAQ",
                onClick = { activeGuideTitle = "Chat Privacy & Encryption FAQ" }
            )
            SafetyGuideRow(
                icon = Icons.Default.ConfirmationNumber,
                title = "Refund & Booking Protection",
                onClick = { activeGuideTitle = "Refund & Booking Protection" }
            )
            SafetyGuideRow(
                icon = Icons.Default.MenuBook,
                title = "Community Standards",
                onClick = { activeGuideTitle = "Community Standards" }
            )

            Spacer(Modifier.height(6.dp))

            // Live Chat Support (24/7) CTA
            BondGlowButton(
                text = "Live Chat Support (24/7)",
                leadingIcon = Icons.Default.SupportAgent,
                onClick = onOpenLiveSupport,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_chat_support_button")
            )
            Text(
                text = "Our safety team responds in under 2 minutes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showSosDialog) {
        AlertDialog(
            onDismissRequest = { showSosDialog = false },
            title = { Text("Trigger Emergency SOS?") },
            text = {
                Text(
                    "This opens your device share sheet with an urgent safety alert message so you can immediately notify a trusted contact, and logs an urgent SOS incident with BondChat Safety."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger),
                    onClick = {
                        showSosDialog = false
                        onTriggerSos()
                        runCatching {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "URGENT SOS from BondChat: I need immediate assistance. Please call me right away."
                                )
                            }
                            context.startActivity(Intent.createChooser(intent, "Alert Trusted Contact"))
                        }
                    }
                ) { Text("Send SOS Alert") }
            },
            dismissButton = {
                TextButton(onClick = { showSosDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showReportDialog) {
        var targetInput by remember { mutableStateOf("") }
        var reasonInput by remember { mutableStateOf("Harassment or suspicious behavior") }
        var detailsInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report a User or Issue") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it },
                        label = { Text("User Name or Bond ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reasonInput,
                        onValueChange = { reasonInput = it },
                        label = { Text("Reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = detailsInput,
                        onValueChange = { detailsInput = it },
                        label = { Text("Additional details") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReport(targetInput.ifBlank { "general_safety_issue" }, reasonInput, detailsInput)
                    showReportDialog = false
                }) { Text("Submit Report") }
            },
            dismissButton = { TextButton(onClick = { showReportDialog = false }) { Text("Cancel") } }
        )
    }

    if (activeGuideTitle != null) {
        val body = when (activeGuideTitle) {
            "Meetup Safety Guidelines" ->
                "1. Always meet in well-lit public venues (cafes, malls, galleries).\n" +
                    "2. Share your booking schedule and live check-in with a trusted friend.\n" +
                    "3. Keep all payments and chats inside BondChat for full booking protection.\n" +
                    "4. Companion experiences are strictly platonic and respectful."
            "Chat Privacy & Encryption FAQ" ->
                "• Every private chat supports 4-digit PIN lock, disappearing 24h timers, and Block/Report controls.\n" +
                    "• Your private settings, phone number, and blocked list live in owner-only encrypted Firestore rules.\n" +
                    "• Voice notes and images shared in chat stay scoped strictly to chat participants."
            "Refund & Booking Protection" ->
                "• Advance payments held via UPI/Razorpay are protected until session completion.\n" +
                    "• Full refunds apply if a companion cancels or fails to check in within 15 minutes.\n" +
                    "• Reschedule confirmed slots anytime up to 2 hours before start time."
            "Community Standards" ->
                "• 18+ verified community only.\n" +
                    "• Zero tolerance for harassment, extortion, impersonation, or unsafe conduct.\n" +
                    "• Violators are permanently removed by BondChat moderation."
            else ->
                "Need immediate help? Use SOS for urgent alerts, or tap Live Chat Support (24/7) to reach our safety specialists."
        }
        AlertDialog(
            onDismissRequest = { activeGuideTitle = null },
            title = { Text(activeGuideTitle!!) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = { TextButton(onClick = { activeGuideTitle = null }) { Text("Got it") } }
        )
    }
}

@Composable
private fun SafetyGuideRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    BondGlassCard(cornerRadius = 18.dp, onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(14.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

data class PremiumPlanOption(
    val label: String,
    val months: Int,
    val monthlyInr: Int,
    val badge: String
) {
    val cycleTotalInr: Int get() = monthlyInr * months
}

object PremiumPricing {
    val plusPlans = listOf(
        PremiumPlanOption("1 Month", 1, 199, "Standard"),
        PremiumPlanOption("6 Months", 6, 149, "POPULAR"),
        PremiumPlanOption("12 Months", 12, 99, "Save 50%")
    )

    val elitePlans = listOf(
        PremiumPlanOption("1 Month", 1, 399, "VIP Monthly"),
        PremiumPlanOption("6 Months", 6, 299, "BEST VIP"),
        PremiumPlanOption("12 Months", 12, 199, "Save 50%")
    )

    fun calculateDiscountInr(baseTotalInr: Int, couponCode: String): Int {
        val normalized = couponCode.trim().uppercase()
        if (baseTotalInr <= 0 || normalized.isBlank()) return 0
        return when (normalized) {
            "BOND50" -> (baseTotalInr * 50) / 100
            "FIRST30" -> (baseTotalInr * 30) / 100
            "WELCOME100" -> 100.coerceAtMost(baseTotalInr - 1)
            "VIP200" -> 200.coerceAtMost(baseTotalInr - 1)
            else -> 0
        }
    }

    fun finalPriceInr(baseTotalInr: Int, couponCode: String): Int =
        (baseTotalInr - calculateDiscountInr(baseTotalInr, couponCode)).coerceAtLeast(1)

    fun isKnownCoupon(code: String): Boolean =
        code.trim().uppercase() in setOf("BOND50", "FIRST30", "WELCOME100", "VIP200")
}

@Composable
fun BondChatPlusScreen(
    isPlusMember: Boolean,
    currentPlan: String,
    walletBalanceInr: Int = 0,
    appliedCouponCode: String = "",
    hideOnlineStatus: Boolean = false,
    onApplyCoupon: (String) -> Unit = {},
    onToggleHideOnline: (Boolean) -> Unit = {},
    onOpenAiCoach: () -> Unit = {},
    onOpenBlindMatch: () -> Unit = {},
    onBack: () -> Unit,
    onUpgrade: (String) -> Unit
) {
    BackHandler { onBack() }

    val isDark = bondIsDark()
    var selectedTier by remember(currentPlan) {
        mutableStateOf(if (currentPlan.contains("Elite", ignoreCase = true)) "ELITE" else "PLUS")
    }
    var selectedPlanIndex by remember(currentPlan) {
        mutableIntStateOf(
            when {
                currentPlan.contains("1 Month") -> 0
                currentPlan.contains("12 Months") -> 2
                else -> 1
            }
        )
    }
    var selectedPayment by remember { mutableStateOf("UPI Instant") }
    var couponInput by remember(appliedCouponCode) { mutableStateOf(appliedCouponCode) }
    var couponFeedback by remember { mutableStateOf<String?>(null) }
    var boostEnabled by remember { mutableStateOf(isPlusMember) }

    val plans = if (selectedTier == "ELITE") PremiumPricing.elitePlans else PremiumPricing.plusPlans
    val activePlan = plans[selectedPlanIndex]
    val planKey = if (selectedTier == "ELITE") "${activePlan.label} • Elite" else activePlan.label
    val activeCoupon = appliedCouponCode.ifBlank { if (PremiumPricing.isKnownCoupon(couponInput)) couponInput.trim().uppercase() else "" }
    val discountInr = PremiumPricing.calculateDiscountInr(activePlan.cycleTotalInr, activeCoupon)
    val finalTotalInr = PremiumPricing.finalPriceInr(activePlan.cycleTotalInr, activeCoupon)

    val benefitGroups = listOf(
        "Matching & Discovery" to listOf(
            Icons.Default.Verified to "Unlimited Likes, Rewinds & 5 Superlikes / day",
            Icons.Default.Bolt to "See Who Liked You + 3× Priority Match Boost",
            Icons.Default.GraphicEq to "Unlimited Blind Match Voice Dating Reveals"
        ),
        "Voice, Chat & AI" to listOf(
            Icons.Default.AutoAwesome to "Unlimited BondChat AI Coach Bio & Reply Rewrites",
            Icons.Default.GraphicEq to "HD Voice Notes + Extended 5-min Recordings",
            Icons.Default.Palette to "Exclusive Chat Wallpapers & Custom Accent Themes"
        ),
        "Privacy & Rent Hub" to listOf(
            Icons.Default.VisibilityOff to "Incognito Mode, Hide Online & Read Receipt Control",
            Icons.Default.Shield to "Encrypted Chat Lock Cloud Backup & Priority Support",
            Icons.Default.WorkspacePremium to "Exclusive Blue Tick Badge on Profile, Chats & Match Zone",
            Icons.Default.ConfirmationNumber to "Zero Platform Fee on Companion & Rent Hub Bookings"
        )
    )

    val comparisonRows = listOf(
        Triple("Likes & Rewinds", "Limited", "Unlimited"),
        Triple("See Who Liked You", "Blurred", "Full HD"),
        Triple("Blind Match Reveals", "1 / day", "Unlimited"),
        Triple("AI Match Coach", "3 / day", "Unlimited"),
        Triple("Incognito / Hide Online", "—", "Included"),
        Triple("Rent Hub Platform Fee", "5% fee", "0% fee"),
        Triple("Profile Boost & Crown", "—", if (selectedTier == "ELITE") "5× VIP" else "3× Boost")
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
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
                        .background(bondSoftSurface(0.08f, 0.9f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("plus_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = bondTextPrimary())
                }

                Surface(
                    color = AmberGold.copy(alpha = if (isDark) 0.16f else 0.22f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, AmberGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = if (isDark) AmberGold else Color(0xFF92400E),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPlusMember) "Premium Active" else "BondChat Premium",
                            color = if (isDark) AmberGold else Color(0xFF92400E),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (selectedTier == "ELITE") "BondChat Elite VIP" else "Unlock Everything",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = bondTextPrimary(),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Unlimited matches, AI coach, HD voice notes & 0% booking fees",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isDark) AmberGold.copy(alpha = 0.9f) else VioletPrimaryDeep,
                    textAlign = TextAlign.Center
                )
            }

            // Tier Switcher: Plus vs Elite
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(bondSoftSurface(0.08f, 0.88f))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("PLUS" to "Plus • Essential", "ELITE" to "Elite • VIP 5×").forEach { (key, label) ->
                    val active = selectedTier == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (active) {
                                    Brush.horizontalGradient(
                                        if (key == "ELITE") listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                                        else listOf(VioletVibrant, VioletPrimary)
                                    )
                                } else {
                                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { selectedTier = key }
                            .padding(vertical = 10.dp)
                            .testTag("plus_tier_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else bondTextSecondary()
                        )
                    }
                }
            }

            // Active Member Dashboard
            if (isPlusMember) {
                BondGlassCard(cornerRadius = 22.dp, glowAlpha = 0.3f, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Active Membership", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("$currentPlan • Renews in 28 days", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            }
                            Surface(color = EmeraldOnline.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                                Text("ACTIVE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldOnline, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                        HorizontalDivider(color = bondBorderColor())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Priority Profile Boost", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                Text(if (boostEnabled) "3× visibility active in Match Zone" else "Paused — turn on to appear first", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            }
                            Switch(
                                checked = boostEnabled,
                                onCheckedChange = { boostEnabled = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Incognito / Hide Online Status", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                Text("Browse matches & chats privately", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            }
                            Switch(
                                checked = hideOnlineStatus,
                                onCheckedChange = onToggleHideOnline,
                                colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = VioletPrimary.copy(alpha = if (isDark) 0.25f else 0.12f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onOpenAiCoach)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("AI Coach", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondAccentText())
                                }
                            }
                            Surface(
                                color = Color(0xFFEC4899).copy(alpha = if (isDark) 0.22f else 0.12f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onOpenBlindMatch)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color(0xFFEC4899), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Blind Match", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFFF9A8D4) else Color(0xFF9D174D))
                                }
                            }
                        }
                    }
                }
            }

            // 10 Categorized Benefits
            BondGlassCard(cornerRadius = 24.dp, glowAlpha = 0.35f, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "10 PREMIUM PERKS INCLUDED",
                        style = MaterialTheme.typography.labelMedium,
                        color = bondTextSecondary(),
                        letterSpacing = 1.2.sp
                    )
                    benefitGroups.forEachIndexed { gIdx, (groupTitle, items) ->
                        if (gIdx > 0) HorizontalDivider(color = bondBorderColor())
                        Text(
                            text = groupTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = bondAccentText()
                        )
                        items.forEach { (icon, benefit) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = benefit,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = bondTextPrimary()
                                )
                            }
                        }
                    }
                }
            }

            // Comparison Matrix
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Feature", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextSecondary(), modifier = Modifier.weight(1.4f))
                        Text("Free", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextSecondary(), modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                        Text(if (selectedTier == "ELITE") "Elite" else "Plus", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondAccentText(), modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    comparisonRows.forEach { (feature, freeVal, proVal) ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(feature, style = MaterialTheme.typography.bodySmall, color = bondTextPrimary(), modifier = Modifier.weight(1.4f))
                            Text(freeVal, style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                            Text(proVal, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldOnline, modifier = Modifier.weight(0.8f), textAlign = TextAlign.End)
                        }
                    }
                }
            }

            // 3 Selectable Plan Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                plans.forEachIndexed { idx, plan ->
                    val selected = selectedPlanIndex == idx
                    val isPopular = idx == 1
                    Box(modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (isPopular) 12.dp else 0.dp)
                                .then(
                                    if (selected) Modifier.shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = VioletVibrant)
                                    else Modifier
                                )
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    if (selected) {
                                        if (isDark) Brush.verticalGradient(listOf(Color(0xFF27272A), Color(0xFF141418)))
                                        else Brush.verticalGradient(listOf(Color(0xFFE4E4E7), Color(0xFFFAFAFB)))
                                    } else {
                                        Brush.verticalGradient(listOf(bondSoftSurface(0.08f, 0.92f), bondSoftSurface(0.04f, 0.85f)))
                                    }
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) VioletVibrant else bondBorderColor(),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .clickable { selectedPlanIndex = idx }
                                .padding(horizontal = 8.dp, vertical = 16.dp)
                                .testTag("plus_plan_$idx"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(plan.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("₹${plan.monthlyInr}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                                Text("/mo", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), modifier = Modifier.padding(bottom = 4.dp))
                            }
                            Text(
                                text = "₹${plan.cycleTotalInr} total",
                                style = MaterialTheme.typography.labelSmall,
                                color = bondTextSecondary()
                            )
                            if (idx == 2) {
                                Surface(color = VioletPrimary.copy(alpha = if (isDark) 0.35f else 0.16f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = plan.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color(0xFFE9D5FF) else VioletPrimaryDeep,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        if (isPopular) {
                            Surface(
                                color = if (selectedTier == "ELITE") Color(0xFFD97706) else VioletVibrant,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.align(Alignment.TopCenter)
                            ) {
                                Text(
                                    text = plan.badge,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Promo / Coupon Box
            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Have a promo code?", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = couponInput,
                            onValueChange = { couponInput = it.uppercase(); couponFeedback = null },
                            placeholder = { Text("Try BOND50 or WELCOME100") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("plus_coupon_input")
                        )
                        Button(
                            onClick = {
                                val clean = couponInput.trim().uppercase()
                                if (PremiumPricing.isKnownCoupon(clean)) {
                                    onApplyCoupon(clean)
                                    couponFeedback = "Applied $clean — saved ₹${PremiumPricing.calculateDiscountInr(activePlan.cycleTotalInr, clean)}!"
                                } else {
                                    couponFeedback = "Try BOND50, FIRST30, WELCOME100 or VIP200"
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                            modifier = Modifier.height(50.dp).testTag("plus_apply_coupon_button")
                        ) {
                            Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (!couponFeedback.isNullOrBlank()) {
                        Text(
                            text = couponFeedback!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (couponFeedback!!.startsWith("Applied")) EmeraldOnline else bondTextSecondary()
                        )
                    }
                }
            }

            // Payment Method Picker
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Payment Method", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI Instant", "Card", "Wallet (₹$walletBalanceInr)").forEach { method ->
                        val active = selectedPayment == method
                        Surface(
                            color = if (active) VioletPrimary.copy(alpha = if (isDark) 0.35f else 0.14f) else bondSoftSurface(0.06f, 0.9f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .border(1.dp, if (active) VioletVibrant else bondBorderColor(), RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedPayment = method }
                        ) {
                            Text(
                                text = method,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) (if (isDark) Color.White else VioletPrimaryDeep) else bondTextSecondary(),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            if (discountInr > 0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Promo discount ($activeCoupon)", style = MaterialTheme.typography.bodySmall, color = EmeraldOnline)
                    Text("-₹$discountInr", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = EmeraldOnline)
                }
            }

            BondGlowButton(
                text = if (isPlusMember && currentPlan == planKey) {
                    "Active Plan ($planKey)"
                } else {
                    "Upgrade to ${if (selectedTier == "ELITE") "Elite" else "Plus"} • ₹$finalTotalInr"
                },
                onClick = { onUpgrade(planKey) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upgrade_plus_button")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text("Cancel anytime • ", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                Icon(Icons.Default.Lock, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text("Secure $selectedPayment", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileFullScreen(
    initialProfile: UserProfile?,
    defaultName: String,
    onBack: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    BackHandler { onBack() }

    val coverPalette = listOf("#4C1D95", "#831843", "#1E3A8A", "#065F46", "#5B21B6")
    var displayName by remember(initialProfile) {
        mutableStateOf(initialProfile?.displayName?.ifBlank { defaultName } ?: defaultName)
    }
    var username by remember(initialProfile) {
        val fallbackHandle = "@${(initialProfile?.displayName ?: defaultName).lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }.take(16)}"
        mutableStateOf(initialProfile?.username?.ifBlank { fallbackHandle } ?: fallbackHandle)
    }
    var bio by remember(initialProfile) { mutableStateOf(initialProfile?.bio ?: "") }
    var relationshipStatus by remember(initialProfile) {
        mutableStateOf(initialProfile?.relationshipStatus ?: "Single")
    }
    var coverHex by remember(initialProfile) {
        mutableStateOf(initialProfile?.coverColorHex ?: "#4C1D95")
    }
    var photoUri by remember(initialProfile) {
        mutableStateOf(initialProfile?.photoUrl?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) })
    }
    var interests by remember(initialProfile) {
        mutableStateOf(initialProfile?.interests?.ifEmpty { listOf("Coffee", "Music", "Travel", "Photography") } ?: listOf("Coffee", "Music", "Travel", "Photography"))
    }
    var showAddInterestDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri
    }

    val coverColor = remember(coverHex) {
        try { Color(android.graphics.Color.parseColor(coverHex)) } catch (_: Exception) { Color(0xFF18181B) }
    }

    fun triggerSave() {
        val base = initialProfile ?: UserProfile()
        onSave(
            base.copy(
                displayName = displayName.trim().ifBlank { defaultName },
                username = username.trim(),
                bio = bio.trim(),
                relationshipStatus = relationshipStatus,
                coverColorHex = coverHex,
                photoUrl = photoUri?.toString().orEmpty(),
                interests = interests
            )
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = bondSoftSurface(0.05f, 0.88f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.03f),
        focusedBorderColor = VioletVibrant,
        unfocusedBorderColor = bondBorderColor()
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar: < | Edit Profile | Save
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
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
                        .testTag("edit_profile_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Edit Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = { triggerSave() }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Text("Save", color = bondAccentText(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            }

            // Cover Banner with glowing wave + overlapping circular avatar & camera badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(listOf(coverColor, VioletPrimary, Color(0xFF1F0C3A)))
                        )
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(24.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.72f)
                            cubicTo(
                                size.width * 0.35f, size.height * 0.38f,
                                size.width * 0.65f, size.height * 1.05f,
                                size.width, size.height * 0.55f
                            )
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(path = path, color = Color.White.copy(alpha = 0.14f))
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                            .clickable {
                                val nextIdx = (coverPalette.indexOf(coverHex) + 1) % coverPalette.size
                                coverHex = coverPalette[nextIdx]
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Cover", style = MaterialTheme.typography.labelMedium, color = bondTextPrimary())
                    }
                }

                // Centered Overlapping Avatar + Camera Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(96.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(16.dp, CircleShape, ambientColor = VioletVibrant)
                            .clip(CircleShape)
                            .background(Color(0xFF1A1030))
                            .border(3.dp, Brush.linearGradient(listOf(VioletVibrant, VioletElectric)), CircleShape)
                            .clickable {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri != null) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Default.Person, contentDescription = "Pick photo", tint = bondAccentText(), modifier = Modifier.size(44.dp))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                            .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Change avatar photo", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Glass Form Card: Display Name, Username, Bio
            BondGlassCard(
                cornerRadius = 22.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it.take(28) },
                        label = { Text("Username") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it.take(150) },
                        label = { Text("Bio") },
                        supportingText = { Text("${bio.length}/150", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Relationship Status Pills
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Relationship Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Single", "In Relationship", "Prefer not to say").forEach { status ->
                        val selected = relationshipStatus == status
                        BondChoicePill(
                            label = if (selected) "✓ $status" else status,
                            selected = selected,
                            onClick = { relationshipStatus = status }
                        )
                    }
                }
            }

            // Interests Chips with remove x + "+ Add" button
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Interests", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    interests.forEach { tag ->
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(bondSoftSurface(0.08f, 0.88f))
                                .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                .clickable { interests = interests - tag }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tag, style = MaterialTheme.typography.labelLarge, color = bondTextPrimary())
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Default.Close, contentDescription = "Remove $tag", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        }
                    }
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(VioletPrimary.copy(alpha = 0.25f))
                            .border(1.dp, VioletVibrant.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .clickable { showAddInterestDialog = true }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add", style = MaterialTheme.typography.labelLarge, color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Save Changes Full-Width Glow CTA
            BondGlowButton(
                text = "Save Changes",
                onClick = { triggerSave() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("edit_profile_save_button")
            )
        }
    }

    if (showAddInterestDialog) {
        var newTag by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddInterestDialog = false },
            title = { Text("Add Interest") },
            text = {
                OutlinedTextField(
                    value = newTag,
                    onValueChange = { newTag = it.take(24) },
                    label = { Text("Interest (e.g. Poetry, Cricket)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val trimmed = newTag.trim()
                    if (trimmed.isNotBlank() && trimmed !in interests) {
                        interests = interests + trimmed
                    }
                    showAddInterestDialog = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddInterestDialog = false }) { Text("Cancel") } }
        )
    }
}
