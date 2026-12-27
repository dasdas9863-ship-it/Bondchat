package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanionBooking
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryDeep
import com.example.ui.theme.VioletVibrant

// Pure JVM Helpers for Unit Testing
data class BookingRefundBreakdown(
    val totalPaidInr: Int,
    val cancellationFeeInr: Int,
    val estimatedRefundInr: Int
)

object BookingRefundCalculator {
    fun calculate(totalPaidInr: Int, feePercent: Int = 5): BookingRefundBreakdown {
        val safeTotal = totalPaidInr.coerceAtLeast(0)
        if (safeTotal == 0) return BookingRefundBreakdown(0, 0, 0)
        val clampedPct = feePercent.coerceIn(0, 100)
        val rawFee = (safeTotal * clampedPct) / 100
        val fee = rawFee.coerceIn(0, safeTotal)
        return BookingRefundBreakdown(
            totalPaidInr = safeTotal,
            cancellationFeeInr = fee,
            estimatedRefundInr = (safeTotal - fee).coerceAtLeast(0)
        )
    }
}

data class BoostPlanOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceInr: Int,
    val badge: String?,
    val estViewsLabel: String
)

object BoostPlanCatalog {
    val plans = listOf(
        BoostPlanOption("30m", "30 Mins Boost", "1 Instant Boost", 99, null, "Est. 45–80 views"),
        BoostPlanOption("3h", "3 Hours Spotlight", "Best value • 4× reach", 199, "POPULAR", "Est. 180–260 views"),
        BoostPlanOption("24h", "24 Hours Prime", "Max reach + Likes preview", 399, "MAX", "Est. 600–950 views")
    )
}

// =====================================================================
// 1. Two-Factor Auth (2FA) Screen
// =====================================================================

@Composable
fun TwoFactorAuthFullScreen(
    onBack: () -> Unit,
    onSaved: (String) -> Unit
) {
    BackHandler { onBack() }
    val isDark = bondIsDark()
    val clipboard = LocalClipboardManager.current
    var authenticatorEnabled by remember { mutableStateOf(true) }
    var smsEnabled by remember { mutableStateOf(true) }
    var biometricEnabled by remember { mutableStateOf(true) }
    var showBackupCodes by remember { mutableStateOf(false) }

    val backupCodes = remember {
        listOf("BC94-82K1", "QM73-44LP", "VZ21-90RX", "TR56-18MN", "HD88-32WC", "KF47-65JY", "PL12-77SN", "XG63-29VA")
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("twofa_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Two-Factor Auth (2FA)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                IconButton(onClick = { onSaved("2FA adds a second verification step to protect your BondChat account.") }) {
                    Icon(Icons.Default.Info, contentDescription = "2FA Info", tint = bondTextSecondary())
                }
            }

            // Glowing Shield Graphic
            Box(modifier = Modifier.size(132.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(VioletVibrant.copy(alpha = 0.40f), Color.Transparent)
                        )
                    )
                    drawCircle(
                        color = VioletVibrant.copy(alpha = 0.40f),
                        radius = size.minDimension * 0.42f,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = VioletElectric.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.49f,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Extra Layer of Protection", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary(), textAlign = TextAlign.Center)
                Text(
                    "Protect your private chats, wallet & bookings even if someone knows your login.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = bondTextSecondary(),
                    textAlign = TextAlign.Center
                )
            }

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TwoFactorToggleRow(
                        icon = Icons.Default.Key,
                        title = "Authenticator App",
                        badge = "Recommended",
                        subtitle = "Google Authenticator, Duo, etc.",
                        checked = authenticatorEnabled,
                        onCheckedChange = { authenticatorEnabled = it }
                    )
                    HorizontalDivider(color = bondBorderColor())
                    TwoFactorToggleRow(
                        icon = Icons.Default.Sms,
                        title = "SMS Verification",
                        badge = null,
                        subtitle = "Code sent to your linked phone",
                        checked = smsEnabled,
                        onCheckedChange = { smsEnabled = it }
                    )
                    HorizontalDivider(color = bondBorderColor())
                    TwoFactorToggleRow(
                        icon = Icons.Default.Fingerprint,
                        title = "Biometric App Lock",
                        badge = null,
                        subtitle = "Unlock with fingerprint or screen lock",
                        checked = biometricEnabled,
                        onCheckedChange = { biometricEnabled = it }
                    )
                }
            }

            BondGlassCard(
                cornerRadius = 20.dp,
                modifier = Modifier.fillMaxWidth().clickable { showBackupCodes = true }.testTag("twofa_backup_codes_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = bondAccentText())
                        Column {
                            Text("Recovery Backup Codes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text("8 codes available • View & Save", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("View", style = MaterialTheme.typography.labelLarge, color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = bondAccentText())
                    }
                }
            }

            BondGlowButton(
                text = "Save Security Settings",
                onClick = {
                    val count = listOf(authenticatorEnabled, smsEnabled, biometricEnabled).count { it }
                    onSaved("2FA security updated ($count active layers enabled).")
                },
                modifier = Modifier.fillMaxWidth().testTag("twofa_save_button")
            )
            Text(
                "Learn more about 2FA security on BondChat",
                style = MaterialTheme.typography.labelMedium,
                color = bondAccentText(),
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }

    if (showBackupCodes) {
        AlertDialog(
            onDismissRequest = { showBackupCodes = false },
            title = { Text("Recovery Backup Codes") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Save these one-time codes safely in case you lose access to your device.", style = MaterialTheme.typography.bodySmall)
                    backupCodes.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { code ->
                                Surface(
                                    color = if (isDark) Color(0xFF1F1F24) else Color(0xFFF4F4F5),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = code,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) Color.White else VioletPrimaryDeep,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    clipboard.setText(AnnotatedString(backupCodes.joinToString("\n")))
                    onSaved("8 backup codes copied to clipboard.")
                    showBackupCodes = false
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupCodes = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun TwoFactorToggleRow(
    icon: ImageVector,
    title: String,
    badge: String?,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val isDark = bondIsDark()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VioletPrimary.copy(alpha = if (isDark) 0.25f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    if (badge != null) {
                        Surface(color = VioletPrimary.copy(alpha = if (isDark) 0.35f else 0.15f), shape = RoundedCornerShape(50)) {
                            Text(
                                badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDark) Color(0xFFE9D5FF) else VioletPrimaryDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
        )
    }
}

// =====================================================================
// 2. Payout Methods Screen
// =====================================================================

private data class LinkedBank(val id: String, val bankName: String, val last4: String, val verified: Boolean)

@Composable
fun PayoutMethodsFullScreen(
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val isDark = bondIsDark()
    var primaryUpi by remember { mutableStateOf("bonduser@upi") }
    var primaryTarget by remember { mutableStateOf("UPI") }
    var autoWithdrawWeekly by remember { mutableStateOf(true) }
    var showAddUpiDialog by remember { mutableStateOf(false) }
    var showAddBankDialog by remember { mutableStateOf(false) }
    var inputUpi by remember { mutableStateOf("") }
    var inputBankName by remember { mutableStateOf("") }
    var inputBankLast4 by remember { mutableStateOf("") }

    val banks = remember {
        mutableStateListOf(
            LinkedBank("hdfc", "HDFC Bank", "4821", true),
            LinkedBank("sbi", "State Bank of India", "9034", true)
        )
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("payout_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Payout Methods", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Icon(Icons.Default.Verified, contentDescription = null, tint = bondAccentText(), modifier = Modifier.padding(end = 12.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("BondChat", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                Text("Primary Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Surface(
                    color = if (isDark) Color(0xFF27272A) else Color(0xFFF4F4F5),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, VioletVibrant, RoundedCornerShape(18.dp))
                        .clickable { primaryTarget = "UPI" }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(VioletPrimary.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = bondAccentText())
                            }
                            Column {
                                Text("Google Pay / PhonePe • Instant", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(primaryUpi, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Surface(color = VioletPrimary.copy(alpha = if (isDark) 0.45f else 0.18f), shape = RoundedCornerShape(50)) {
                                        Text("Primary", style = MaterialTheme.typography.labelSmall, color = if (isDark) Color.White else VioletPrimaryDeep, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }
                        if (primaryTarget == "UPI") {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = bondAccentText())
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Linked Bank Accounts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                banks.forEach { bank ->
                    val isPrimary = primaryTarget == bank.id
                    BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF2563EB).copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text("${bank.bankName} •••• ${bank.last4}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                    Text("Savings Account", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                                }
                            }
                            if (isPrimary) {
                                Surface(color = EmeraldOnline.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                                    Text("Primary", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldOnline, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            } else {
                                TextButton(onClick = {
                                    primaryTarget = bank.id
                                    onNotify("${bank.bankName} set as primary payout method.")
                                }) {
                                    Text("Set Primary", color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Withdraw Weekly", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("Every Monday to primary payout method", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                    }
                    Switch(
                        checked = autoWithdrawWeekly,
                        onCheckedChange = {
                            autoWithdrawWeekly = it
                            onNotify(if (it) "Weekly auto-withdrawal enabled." else "Weekly auto-withdrawal paused.")
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
                    )
                }
            }

            OutlinedButton(
                onClick = { showAddBankDialog = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("payout_add_bank_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = bondAccentText())
                Spacer(Modifier.width(8.dp))
                Text("Add Bank Account", color = bondAccentText(), fontWeight = FontWeight.Bold)
            }

            BondGlowButton(
                text = "Add New UPI ID",
                leadingIcon = Icons.Default.Add,
                onClick = { showAddUpiDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("payout_add_upi_button")
            )

            Text(
                "• Secure SSL Encryption • Instant Payouts",
                style = MaterialTheme.typography.labelSmall,
                color = bondTextSecondary(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            )
        }
    }

    if (showAddUpiDialog) {
        AlertDialog(
            onDismissRequest = { showAddUpiDialog = false },
            title = { Text("Add New UPI ID") },
            text = {
                OutlinedTextField(
                    value = inputUpi,
                    onValueChange = { inputUpi = it },
                    label = { Text("UPI ID (e.g. name@okaxis)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val clean = inputUpi.trim()
                    if (clean.contains("@")) {
                        primaryUpi = clean
                        primaryTarget = "UPI"
                        inputUpi = ""
                        showAddUpiDialog = false
                        onNotify("Updated primary UPI to $clean")
                    }
                }) { Text("Save UPI") }
            },
            dismissButton = { TextButton(onClick = { showAddUpiDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddBankDialog) {
        AlertDialog(
            onDismissRequest = { showAddBankDialog = false },
            title = { Text("Link Bank Account") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = inputBankName,
                        onValueChange = { inputBankName = it },
                        label = { Text("Bank Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = inputBankLast4,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) inputBankLast4 = it },
                        label = { Text("Last 4 digits of account") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (inputBankName.isNotBlank() && inputBankLast4.length == 4) {
                        banks.add(LinkedBank("bank_${banks.size + 1}", inputBankName.trim(), inputBankLast4, false))
                        inputBankName = ""
                        inputBankLast4 = ""
                        showAddBankDialog = false
                        onNotify("Bank account linked successfully.")
                    }
                }) { Text("Link Account") }
            },
            dismissButton = { TextButton(onClick = { showAddBankDialog = false }) { Text("Cancel") } }
        )
    }
}

// =====================================================================
// 3. Match Zone Boost Screen
// =====================================================================

@Composable
fun MatchBoostFullScreen(
    displayName: String,
    city: String,
    walletBalanceInr: Int,
    onBack: () -> Unit,
    onActivateBoost: (BoostPlanOption) -> Unit
) {
    BackHandler { onBack() }
    val isDark = bondIsDark()
    var selectedPlanIdx by remember { mutableIntStateOf(1) }
    val activePlan = BoostPlanCatalog.plans[selectedPlanIdx]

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
                        .testTag("boost_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = bondTextPrimary())
                }
                Surface(
                    color = VioletPrimary.copy(alpha = if (isDark) 0.25f else 0.14f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.5f), RoundedCornerShape(50))
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Match Zone Boost", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    }
                }
                Text("BondChat", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
            }

            // Glowing Avatar Spotlight
            Box(modifier = Modifier.size(144.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(brush = Brush.radialGradient(listOf(VioletVibrant.copy(alpha = 0.45f), Color.Transparent)))
                    drawCircle(color = VioletVibrant.copy(alpha = 0.35f), radius = size.minDimension * 0.42f, style = Stroke(2.dp.toPx()))
                }
                BondAvatar(name = displayName.ifBlank { "You" }, colorHex = "#7C3AED", size = 96.dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VioletElectric, AmberGold))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Surface(
                    color = VioletPrimary,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Text(displayName.ifBlank { "You" }, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Get Up to 10× More Views", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary(), textAlign = TextAlign.Center)
                Text("Be the top profile in ${city.ifBlank { "your city" }} for your chosen duration", style = MaterialTheme.typography.bodyMedium, color = bondTextSecondary(), textAlign = TextAlign.Center)
            }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BoostPlanCatalog.plans.forEachIndexed { idx, plan ->
                    val selected = idx == selectedPlanIdx
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selected) {
                                    if (isDark) Brush.horizontalGradient(listOf(Color(0xFF27272A), Color(0xFF141418)))
                                    else Brush.horizontalGradient(listOf(Color(0xFFF4F4F5), Color(0xFFFAFAFB)))
                                } else {
                                    Brush.horizontalGradient(listOf(bondSoftSurface(0.08f, 0.92f), bondSoftSurface(0.05f, 0.88f)))
                                }
                            )
                            .border(if (selected) 2.dp else 1.dp, if (selected) VioletVibrant else bondBorderColor(), RoundedCornerShape(20.dp))
                            .clickable { selectedPlanIdx = idx }
                            .padding(16.dp)
                            .testTag("boost_plan_${plan.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (plan.badge != null) {
                                    Surface(color = if (plan.badge == "POPULAR") VioletVibrant else AmberGold, shape = RoundedCornerShape(50)) {
                                        Text(plan.badge, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                                Text("${plan.title} • ₹${plan.priceInr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            }
                            Icon(
                                imageVector = when {
                                    selected -> Icons.Default.CheckCircle
                                    idx == 2 -> Icons.Default.WorkspacePremium
                                    else -> Icons.Default.Bolt
                                },
                                contentDescription = null,
                                tint = if (selected) VioletVibrant else bondTextSecondary(),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }

            BondGlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(activePlan.estViewsLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text("Instant activation", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline, fontWeight = FontWeight.SemiBold)
                    Text("Live timer", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                }
            }

            BondGlowButton(
                text = "Activate Boost • ₹${activePlan.priceInr}",
                leadingIcon = Icons.Default.Bolt,
                onClick = { onActivateBoost(activePlan) },
                modifier = Modifier.fillMaxWidth().testTag("boost_activate_button")
            )
            Text(
                "Pay via Wallet (₹$walletBalanceInr available) or UPI",
                style = MaterialTheme.typography.labelSmall,
                color = bondTextSecondary(),
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}

// =====================================================================
// 4. Cancel Booking & Refund Breakdown Screen
// =====================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CancelBookingFullScreen(
    booking: CompanionBooking,
    onKeepBooking: () -> Unit,
    onConfirmCancel: (reason: String, refundInr: Int) -> Unit
) {
    BackHandler { onKeepBooking() }
    val reasons = listOf("Change of plans", "Schedule conflict", "Booked by mistake", "Other")
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    val breakdown = remember(booking.totalInr) { BookingRefundCalculator.calculate(booking.totalInr, feePercent = 5) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onKeepBooking) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Cancel Booking", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Spacer(Modifier.size(48.dp))
            }

            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BondAvatar(name = booking.listingTitle.ifBlank { "Booking" }, size = 54.dp, verified = true)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(booking.listingTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("${booking.dateLabel} • ${booking.hours} hr(s)", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        Text("Booking #${booking.id.take(8).uppercase()}", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                        Surface(color = VioletPrimary.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                            Text("Confirmed Booking", style = MaterialTheme.typography.labelSmall, color = bondAccentText(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                        }
                    }
                }
            }

            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("REFUND BREAKDOWN", style = MaterialTheme.typography.labelMedium, color = bondTextSecondary(), letterSpacing = 1.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Paid", style = MaterialTheme.typography.bodyMedium, color = bondTextSecondary())
                        Text("₹${breakdown.totalPaidInr}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cancellation Fee (5%)", style = MaterialTheme.typography.bodyMedium, color = bondTextSecondary())
                        Text("- ₹${breakdown.cancellationFeeInr}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = CoralDanger)
                    }
                    HorizontalDivider(color = bondBorderColor())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Estimated Refund", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmeraldOnline)
                        Text("₹${breakdown.estimatedRefundInr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = EmeraldOnline)
                    }
                    Surface(color = bondSoftSurface(0.08f, 0.9f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(16.dp))
                            Text("Credited to your Wallet / UPI within 1–2 hours", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Reason for cancelling", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reasons.forEach { reason ->
                        val active = reason == selectedReason
                        Surface(
                            color = if (active) VioletVibrant else bondSoftSurface(0.08f, 0.9f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, if (active) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                                .clickable { selectedReason = reason }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (active) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(reason, style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else bondTextPrimary(), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            BondGlowButton(
                text = "Keep Booking",
                onClick = onKeepBooking,
                modifier = Modifier.fillMaxWidth().testTag("cancel_keep_booking_button")
            )
            OutlinedButton(
                onClick = { onConfirmCancel(selectedReason, breakdown.estimatedRefundInr) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralDanger),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .border(1.dp, CoralDanger.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .testTag("cancel_confirm_button")
            ) {
                Text("Confirm Cancellation", fontWeight = FontWeight.Bold, color = CoralDanger)
            }
        }
    }
}

// =====================================================================
// 5. Support Ticket / Raise a Dispute Screen
// =====================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportTicketFullScreen(
    bookings: List<CompanionBooking>,
    onBack: () -> Unit,
    onSubmitTicket: (targetId: String, issueType: String, details: String) -> Unit
) {
    BackHandler { onBack() }
    val issueTypes = listOf("Refund Request", "No-Show", "Payment Failed", "Item Damage", "Other")
    var selectedBookingIdx by remember { mutableIntStateOf(0) }
    var showBookingMenu by remember { mutableStateOf(false) }
    var selectedIssue by remember { mutableStateOf(issueTypes.first()) }
    var description by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }

    val evidencePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) attachedUri = uri
    }

    val bookingLabel = bookings.getOrNull(selectedBookingIdx)?.let {
        "Booking #${it.id.take(6).uppercase()} • ${it.listingTitle} • ₹${it.totalInr}"
    } ?: "General Account / App Issue"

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("ticket_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Support Ticket", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text("Raise a Dispute", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                }
                Spacer(Modifier.size(48.dp))
            }

            BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Booking", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Box {
                        Surface(
                            color = bondSoftSurface(0.09f, 0.92f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                                .clickable { showBookingMenu = true }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(bookingLabel, style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary(), modifier = Modifier.weight(1f))
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(18.dp))
                            }
                        }
                        DropdownMenu(expanded = showBookingMenu, onDismissRequest = { showBookingMenu = false }) {
                            if (bookings.isEmpty()) {
                                DropdownMenuItem(text = { Text("General Account / App Issue") }, onClick = { showBookingMenu = false })
                            } else {
                                bookings.forEachIndexed { idx, b ->
                                    DropdownMenuItem(
                                        text = { Text("#${b.id.take(6).uppercase()} • ${b.listingTitle} • ₹${b.totalInr}") },
                                        onClick = { selectedBookingIdx = idx; showBookingMenu = false }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Issue Type", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    issueTypes.forEach { issue ->
                        val active = issue == selectedIssue
                        Surface(
                            color = if (active) VioletVibrant else bondSoftSurface(0.08f, 0.9f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, if (active) VioletVibrant else bondBorderColor(), RoundedCornerShape(50))
                                .clickable { selectedIssue = issue }
                        ) {
                            Text(
                                issue,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else bondTextPrimary(),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Describe Your Issue", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("Write details so our team can resolve quickly...", color = bondTextSecondary()) },
                    minLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = bondTextPrimary(),
                        unfocusedTextColor = bondTextPrimary(),
                        focusedContainerColor = bondSoftSurface(0.09f, 0.92f),
                        unfocusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                        focusedBorderColor = VioletVibrant,
                        unfocusedBorderColor = bondBorderColor()
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("ticket_description_input")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Attach Evidence", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Surface(
                    color = bondSoftSurface(0.07f, 0.9f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp))
                        .clickable {
                            evidencePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(VioletPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Pick evidence", tint = bondAccentText())
                        }
                        Column {
                            Text(
                                text = if (attachedUri != null) "Screenshot attached ✓" else "Add screenshots or receipts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (attachedUri != null) EmeraldOnline else bondTextPrimary()
                            )
                            Text("Selected privately via Android Photo Picker", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                        }
                    }
                }
            }

            Surface(
                color = EmeraldOnline.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, EmeraldOnline.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(18.dp))
                    Text("Average resolution time: Under 4 hours", style = MaterialTheme.typography.labelMedium, color = EmeraldOnline, fontWeight = FontWeight.SemiBold)
                }
            }

            BondGlowButton(
                text = "Submit Ticket",
                onClick = {
                    val targetId = bookings.getOrNull(selectedBookingIdx)?.id ?: "general_support"
                    val body = description.trim().ifBlank { "$selectedIssue reported via Support Ticket screen." }
                    onSubmitTicket(targetId, selectedIssue, body)
                },
                modifier = Modifier.fillMaxWidth().testTag("ticket_submit_button")
            )
        }
    }
}
