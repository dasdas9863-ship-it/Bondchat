package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.BondSafetyAdminEngine
import com.example.ui.components.BondStaggeredReveal
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoseAccent

@Composable
private fun monoPrimaryBg(): Color = if (bondIsDark()) Color.White else Color(0xFF09090B)

@Composable
private fun monoPrimaryFg(): Color = if (bondIsDark()) Color(0xFF09090B) else Color.White

@Composable
private fun monoCardBorder(): Color = if (bondIsDark()) Color(0xFF27272A) else Color(0xFFE4E4E7)

/**
 * Step 1 of 4: 18+ Age Gate (matches Screenshot 8 identically in crisp black & white).
 */
@Composable
fun AgeGateFullScreen(
    onVerifiedAdult: () -> Unit,
    onUnderAgeExit: () -> Unit
) {
    var day by remember { mutableStateOf("14") }
    var month by remember { mutableStateOf("08") }
    var year by remember { mutableStateOf("2001") }
    var legalConfirmed by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(18.dp))
                Text("BondChat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            }

            Spacer(Modifier.height(48.dp))

            // Iconic 18+ black badge with crisp crimson ring
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .border(5.dp, RoseAccent, CircleShape)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF09090B)),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("18", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("+", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = RoseAccent)
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                "Are You 18 or Older?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = bondTextPrimary(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "BondChat is strictly for adults. Please confirm your date of birth to continue safely.",
                style = MaterialTheme.typography.bodyMedium,
                color = bondTextSecondary(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = day,
                    onValueChange = { day = it.filter(Char::isDigit).take(2); errorMsg = null },
                    label = { Text("DD") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = bondOutlinedTextFieldColors(),
                    modifier = Modifier.weight(1f).testTag("age_gate_day")
                )
                OutlinedTextField(
                    value = month,
                    onValueChange = { month = it.filter(Char::isDigit).take(2); errorMsg = null },
                    label = { Text("MM") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = bondOutlinedTextFieldColors(),
                    modifier = Modifier.weight(1f).testTag("age_gate_month")
                )
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it.filter(Char::isDigit).take(4); errorMsg = null },
                    label = { Text("YYYY") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = bondOutlinedTextFieldColors(),
                    modifier = Modifier.weight(1.3f).testTag("age_gate_year")
                )
            }

            if (errorMsg != null) {
                Spacer(Modifier.height(8.dp))
                Text(errorMsg.orEmpty(), color = CoralDanger, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { legalConfirmed = !legalConfirmed },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = legalConfirmed,
                    onCheckedChange = { legalConfirmed = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = monoPrimaryBg(),
                        checkmarkColor = monoPrimaryFg(),
                        uncheckedColor = bondTextSecondary()
                    )
                )
                Text(
                    "I legally confirm that I am 18 years or older.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = bondTextPrimary()
                )
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = {
                    val d = day.toIntOrNull()
                    val m = month.toIntOrNull()
                    val y = year.toIntOrNull()
                    if (!legalConfirmed) {
                        errorMsg = "Please check the confirmation box first."
                        return@Button
                    }
                    if (d == null || m == null || y == null) {
                        errorMsg = "Please enter a valid date of birth."
                        return@Button
                    }
                    val age = BondSafetyAdminEngine.calculateAgeYears(d, m, y)
                    if (age == null) {
                        errorMsg = "Please enter a real calendar date."
                    } else if (age < 18) {
                        onUnderAgeExit()
                    } else {
                        onVerifiedAdult()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = monoPrimaryBg(), contentColor = monoPrimaryFg()),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("age_gate_continue")
            ) {
                Text("Yes, I'm 18+ • Continue", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                color = if (bondIsDark()) Color(0xFF141418) else Color(0xFFF4F4F5),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .border(1.dp, monoCardBorder(), RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onUnderAgeExit)
                    .testTag("age_gate_exit")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("No, Exit App", fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "False age declarations result in permanent account ban.",
                style = MaterialTheme.typography.labelSmall,
                color = bondTextSecondary(),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Under-18 Access Restricted Screen (matches Screenshot 3).
 */
@Composable
fun AccessRestrictedFullScreen(
    onCloseApp: () -> Unit,
    onRetryDob: () -> Unit
) {
    BackHandler { onCloseApp() }
    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "BondChat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = bondTextPrimary()
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(CoralDanger.copy(alpha = 0.08f))
                        .border(3.dp, CoralDanger, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Block, contentDescription = "Access Restricted", tint = CoralDanger, modifier = Modifier.size(44.dp))
                }

                Text(
                    "Access Restricted",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = bondTextPrimary()
                )
                Text(
                    "BondChat is strictly restricted to adults aged 18 and older. Based on your date of birth, we cannot create your account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = bondTextSecondary(),
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = if (bondIsDark()) Color(0xFF141418) else Color(0xFFF4F4F5),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, monoCardBorder(), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(18.dp))
                        Text(
                            "Safety Notice: No personal data has been stored or shared.",
                            style = MaterialTheme.typography.bodySmall,
                            color = bondTextPrimary()
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onCloseApp,
                    colors = ButtonDefaults.buttonColors(containerColor = monoPrimaryBg(), contentColor = monoPrimaryFg()),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("restricted_close_app")
                ) {
                    Text("Close App", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onRetryDob) {
                    Text(
                        "Entered wrong birth date? Re-enter DOB",
                        color = bondTextSecondary(),
                        textDecoration = TextDecoration.Underline,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/**
 * Step 2 of 4: Safety Agreement (matches Screenshot 10).
 */
@Composable
fun SafetyAgreementFullScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    BackHandler { onBack() }
    val rules = remember {
        listOf(
            "I accept Terms of Service & Privacy Policy" to "By checking, you agree to our user agreements.",
            "No Harassment, Scams or Explicit Abuse" to "Violations trigger immediate permanent ban",
            "Real Identity & Honest Profile Only" to "Fake accounts are blocked automatically",
            "Respect Consent & Public Meetup Safety" to "Emergency location tracing available for women safety"
        )
    }
    val checked = remember { mutableStateListOf(true, true, true, true) }
    val allChecked = checked.all { it }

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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Safety Agreement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Surface(
                    color = if (bondIsDark()) Color(0xFF1C1C21) else Color(0xFFF4F4F5),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, monoCardBorder(), RoundedCornerShape(50))
                ) {
                    Text("Step 2 of 4", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
                Text("Before You Join", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                Text("Accept our zero-tolerance safety rules to protect everyone.", style = MaterialTheme.typography.bodyMedium, color = bondTextSecondary())
            }

            rules.forEachIndexed { idx, (title, subtitle) ->
                val isChecked = checked[idx]
                val dotColor by animateColorAsState(
                    targetValue = if (isChecked) EmeraldOnline else bondTextSecondary().copy(alpha = 0.25f),
                    animationSpec = tween(220),
                    label = "ruleCheck"
                )
                BondStaggeredReveal(index = idx) {
                    BondGlassCard(
                        cornerRadius = 16.dp,
                        onClick = { checked[idx] = !checked[idx] },
                        modifier = Modifier.fillMaxWidth().testTag("safety_rule_$idx")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier.size(26.dp).clip(CircleShape).background(dotColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isChecked) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onContinue,
                enabled = allChecked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = monoPrimaryBg(),
                    contentColor = monoPrimaryFg(),
                    disabledContainerColor = monoCardBorder()
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("safety_agreement_continue")
            ) {
                Text("I Agree & Continue", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }

            Text(
                "BondChat Community Safety Council",
                style = MaterialTheme.typography.labelSmall,
                color = bondTextSecondary(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Step 3 of 4: Privacy & Data Control Summary (matches Screenshot 4).
 */
@Composable
fun PrivacyDataSummaryFullScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    BackHandler { onBack() }
    var showPolicyDialog by remember { mutableStateOf(false) }

    val cards = listOf(
        Triple(Icons.Default.Lock, "Encrypted Chats", "Private messages stay end-to-end encrypted"),
        Triple(Icons.Default.LocationOn, "Safety Location Use", "GPS shared only during active bookings or SOS"),
        Triple(Icons.Default.Badge, "KYC Docs Protected", "ID proofs auto-redacted after Admin approval"),
        Triple(Icons.Default.DeleteOutline, "Delete Anytime", "Download or permanently erase your account data")
    )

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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Privacy & Data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text("Step 3 of 4", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
            }

            Surface(
                color = if (bondIsDark()) Color(0xFF1C1C21) else Color(0xFFF4F4F5),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text(
                    "BONDCHAT",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary(),
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
                Text("Your Data, Your Control", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                Text("Clear summary of how BondChat protects your information.", style = MaterialTheme.typography.bodyMedium, color = bondTextSecondary())
            }

            cards.forEachIndexed { idx, (icon, title, desc) ->
                BondStaggeredReveal(index = idx) {
                    BondGlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(26.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPolicyDialog = true }
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Read Full Privacy Policy",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    color = bondTextPrimary()
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = bondTextPrimary())
            }

            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = monoPrimaryBg(), contentColor = monoPrimaryFg()),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("privacy_summary_continue")
            ) {
                Text("Understand & Continue", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }

            Text(
                "By continuing, you agree to our terms of service.",
                style = MaterialTheme.typography.labelSmall,
                color = bondTextSecondary(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            title = { Text("BondChat Privacy Policy") },
            text = {
                Text(
                    "BondChat only uses location when you explicitly enable live sharing or SOS trace, never sells your phone number or chats, encrypts private messages in transit, auto-redacts KYC proofs after verification, and allows full account deletion anytime from Settings."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPolicyDialog = false }) { Text("Got It") }
            }
        )
    }
}

/**
 * Step 4 of 4: Safety & Feature Permissions (matches Screenshot 9 — strictly real Android runtime permissions, zero broad storage permissions!).
 */
@Composable
fun SafetyPermissionsOnboardingFullScreen(
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    fun checkPerm(perm: String): Boolean =
        ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

    var locGranted by remember { mutableStateOf(checkPerm(Manifest.permission.ACCESS_FINE_LOCATION)) }
    var camGranted by remember { mutableStateOf(checkPerm(Manifest.permission.CAMERA)) }
    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) checkPerm(Manifest.permission.POST_NOTIFICATIONS)
            else true
        )
    }
    var micGranted by remember { mutableStateOf(checkPerm(Manifest.permission.RECORD_AUDIO)) }

    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { locGranted = it }
    val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { camGranted = it }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { notifGranted = it }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { micGranted = it }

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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Permissions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text("Step 4 of 4", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
                Text("Enable Safety & Features", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                Text("You can change any permission anytime in Settings.", style = MaterialTheme.typography.bodyMedium, color = bondTextSecondary())
            }

            PermissionToggleRow(
                icon = Icons.Default.LocationOn,
                title = "Precise Location",
                subtitle = "For nearby matches & women safety tracking",
                checked = locGranted,
                onToggle = { locLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
            )
            PermissionToggleRow(
                icon = Icons.Default.CameraAlt,
                title = "Camera & Selfies",
                subtitle = "For KYC selfie, QR scan & chat photos",
                checked = camGranted,
                onToggle = { camLauncher.launch(Manifest.permission.CAMERA) }
            )
            PermissionToggleRow(
                icon = Icons.Default.Notifications,
                title = "Notifications & Alarm",
                subtitle = "For booking alerts & session end ringtone",
                checked = notifGranted,
                onToggle = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        notifGranted = true
                    }
                }
            )
            PermissionToggleRow(
                icon = Icons.Default.Mic,
                title = "Microphone",
                subtitle = "For voice notes, calls & SOS audio",
                checked = micGranted,
                onToggle = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = monoPrimaryBg(), contentColor = monoPrimaryFg()),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("permissions_allow_continue")
            ) {
                Text("Allow & Go to App", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }

            TextButton(
                onClick = onFinish,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Continue with Limited Access", color = bondTextSecondary(), fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun PermissionToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    BondGlassCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (bondIsDark()) Color(0xFF1E1E24) else Color(0xFFF4F4F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = EmeraldOnline,
                    checkedThumbColor = Color.White,
                    uncheckedTrackColor = if (bondIsDark()) Color(0xFF27272A) else Color(0xFF09090B),
                    uncheckedThumbColor = Color.White
                )
            )
        }
    }
}
