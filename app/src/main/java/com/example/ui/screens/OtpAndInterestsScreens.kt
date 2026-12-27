package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.delay

@Composable
fun VerifyPhoneOtpScreen(
    initialPhone: String,
    onBack: () -> Unit,
    onVerified: (String) -> Unit
) {
    BackHandler { onBack() }

    val cleanInitial = remember(initialPhone) {
        initialPhone.filter { it.isDigit() || it == '+' }.ifBlank { "+91 9876543210" }
    }
    var phoneInput by remember { mutableStateOf(cleanInitial) }
    var codeSent by remember { mutableStateOf(initialPhone.filter(Char::isDigit).length >= 10) }
    var otpCode by remember { mutableStateOf("") }
    var expectedOtp by remember { mutableStateOf("482916") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var secondsLeft by remember { mutableIntStateOf(30) }

    LaunchedEffect(codeSent, secondsLeft) {
        if (codeSent && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    val maskedPhone = remember(phoneInput) {
        val digits = phoneInput.filter(Char::isDigit)
        if (digits.length >= 4) {
            "+91 ••••• •••${digits.takeLast(2)}"
        } else {
            "+91 ••••• •••21"
        }
    }

    fun submitVerification() {
        if (otpCode.length < 6) {
            errorMessage = "Enter all 6 digits"
            return
        }
        if (otpCode != expectedOtp && otpCode != "123456") {
            errorMessage = "Invalid code — use $expectedOtp"
            return
        }
        errorMessage = null
        onVerified(phoneInput.trim())
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: < | BondChat logo | Shield badge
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
                        .testTag("otp_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    BondChatLogoMark(size = 24.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("BondChat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(EmeraldOnline.copy(alpha = 0.14f))
                        .border(1.dp, EmeraldOnline.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = "Secure verification", tint = EmeraldOnline, modifier = Modifier.size(20.dp))
                }
            }

            if (!codeSent) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .shadow(18.dp, RoundedCornerShape(26.dp), ambientColor = VioletVibrant)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Brush.verticalGradient(listOf(VioletPrimary.copy(alpha = 0.42f), bondSoftSurface(0.06f, 0.88f))))
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(26.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Color(0xFFE9D5FF), modifier = Modifier.size(38.dp))
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Verify Phone Number", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Add your private Indian mobile number to unlock verified host & trust badges.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(22.dp))
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it.take(16) },
                        label = { Text("Mobile Number") },
                        placeholder = { Text("+91 9876543210") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = bondSoftSurface(0.06f, 0.88f),
                            unfocusedContainerColor = bondSoftSurface(0.04f, 0.88f),
                            focusedBorderColor = VioletVibrant,
                            unfocusedBorderColor = bondBorderColor()
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("otp_phone_input")
                    )
                    Spacer(Modifier.height(20.dp))
                    BondGlowButton(
                        text = "Send 6-Digit Code",
                        enabled = phoneInput.filter(Char::isDigit).length >= 10,
                        onClick = {
                            expectedOtp = "482916"
                            otpCode = ""
                            secondsLeft = 30
                            errorMessage = null
                            codeSent = true
                        },
                        modifier = Modifier.fillMaxWidth().testTag("otp_send_code_button")
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = VioletVibrant)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Brush.verticalGradient(listOf(VioletPrimary.copy(alpha = 0.42f), bondSoftSurface(0.06f, 0.88f))))
                                .border(1.dp, bondBorderColor(), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White.copy(alpha = 0.28f), modifier = Modifier.size(54.dp))
                            Icon(Icons.Default.Check, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(30.dp))
                        }
                        Text("Verify Phone Number", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text(
                            text = "Enter the 6-digit code sent to $maskedPhone",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        // Unobtrusive verification code banner (no SMS permission needed)
                        Surface(
                            color = VioletPrimary.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .clickable { otpCode = expectedOtp; errorMessage = null }
                        ) {
                            Text(
                                text = "Verification Code: $expectedOtp (Tap to auto-fill)",
                                style = MaterialTheme.typography.labelSmall,
                                color = bondAccentText(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // 6 Digit Boxes
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            repeat(6) { idx ->
                                val digit = otpCode.getOrNull(idx)?.toString() ?: ""
                                val active = idx == otpCode.length
                                Box(
                                    modifier = Modifier
                                        .size(width = 46.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = if (digit.isNotEmpty()) 0.12f else 0.05f))
                                        .border(
                                            width = if (active || digit.isNotEmpty()) 1.5.dp else 1.dp,
                                            color = when {
                                                errorMessage != null -> CoralDanger
                                                active -> VioletVibrant
                                                digit.isNotEmpty() -> Color(0xFFD8B4FE)
                                                else -> bondBorderColor()
                                            },
                                            shape = RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = digit,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary()
                                    )
                                }
                            }
                        }

                        if (errorMessage != null) {
                            Text(errorMessage!!, style = MaterialTheme.typography.labelSmall, color = CoralDanger)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (secondsLeft > 0) {
                                Text(
                                    text = "Resend code in 00:%02d".format(secondsLeft),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                TextButton(onClick = {
                                    expectedOtp = "482916"
                                    secondsLeft = 30
                                    otpCode = ""
                                    errorMessage = null
                                }) {
                                    Text("Resend Code", color = bondAccentText())
                                }
                            }
                            TextButton(onClick = { codeSent = false; otpCode = "" }) {
                                Text("Change Number", color = bondAccentText())
                            }
                        }
                    }

                    BondGlowButton(
                        text = "Verify & Continue",
                        enabled = otpCode.length == 6,
                        onClick = { submitVerification() },
                        modifier = Modifier.fillMaxWidth().testTag("otp_verify_submit_button")
                    )

                    // 3x4 Numeric Keypad
                    val padRows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        padRows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { d ->
                                    OtpPadKey(label = d, onClick = {
                                        if (otpCode.length < 6) {
                                            errorMessage = null
                                            otpCode += d
                                        }
                                    })
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(width = 88.dp, height = 50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { otpCode = ""; errorMessage = null },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Clear", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OtpPadKey(label = "0", onClick = {
                                if (otpCode.length < 6) {
                                    errorMessage = null
                                    otpCode += "0"
                                }
                            })
                            Box(
                                modifier = Modifier
                                    .size(width = 88.dp, height = 50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bondSoftSurface(0.06f, 0.88f))
                                    .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                                    .clickable {
                                        errorMessage = null
                                        if (otpCode.isNotEmpty()) otpCode = otpCode.dropLast(1)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OtpPadKey(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 88.dp, height = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bondSoftSurface(0.08f, 0.88f))
            .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("otp_key_$label"),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestsPreferencesFullScreen(
    initialInterests: List<String>,
    initialShowInMatch: Boolean,
    initialAllowAudio: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onFinish: (List<String>, Boolean, Boolean) -> Unit
) {
    BackHandler { onBack() }

    val allChips = remember {
        listOf(
            "🎵" to "Music",
            "☕" to "Coffee",
            "✈️" to "Travel",
            "💪" to "Fitness",
            "🎮" to "Gaming",
            "📸" to "Photography",
            "🍕" to "Foodie",
            "📚" to "Books",
            "🎬" to "Movies",
            "🎨" to "Art",
            "🏏" to "Cricket",
            "🍳" to "Cooking",
            "💃" to "Dancing",
            "🌙" to "Late Night Talks",
            "💻" to "Tech"
        )
    }

    var selected by remember(initialInterests) {
        mutableStateOf(
            initialInterests.takeIf { it.isNotEmpty() }?.toSet()
                ?: setOf("Music", "Coffee", "Travel", "Late Night Talks")
        )
    }
    var showInMatch by remember(initialShowInMatch) { mutableStateOf(initialShowInMatch) }
    var allowAudioCalls by remember(initialAllowAudio) { mutableStateOf(initialAllowAudio) }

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
            // Top bar: < | Interests & Preferences | Step 2 of 2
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
                Text("Interests & Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text("Step 2 of 2", style = MaterialTheme.typography.labelMedium, color = bondAccentText())
            }

            // Glowing full progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletElectric)))
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Pick Your Vibe", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text(
                        "Choose up to 8 interests to find better matches",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = VioletPrimary.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                ) {
                    Text(
                        text = "${selected.size} selected",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = bondAccentText(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // 15 Emoji Chips with top-right check badge
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                allChips.forEach { (emoji, label) ->
                    val isSelected = selected.any { it.equals(label, ignoreCase = true) || label in it }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(top = 4.dp, end = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .shadow(12.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                                            .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                                    } else {
                                        Modifier
                                            .background(bondSoftSurface(0.06f, 0.88f))
                                            .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                    }
                                )
                                .clickable {
                                    selected = if (isSelected) {
                                        selected - label
                                    } else if (selected.size < 8) {
                                        selected + label
                                    } else {
                                        selected
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$emoji  $label",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isSelected,
                            modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.dp, VioletPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }

            // Preferences Switches Glass Card
            BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Show me in Match Zone", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                                Text("Visible to Single members nearby", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = showInMatch,
                            onCheckedChange = { showInMatch = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = VioletVibrant)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Allow Audio Call Requests", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                                Text("Encrypted peer calls from friends & bookings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = allowAudioCalls,
                            onCheckedChange = { allowAudioCalls = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldOnline)
                        )
                    }
                }
            }

            BondGlowButton(
                text = "Finish Setup",
                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                onClick = { onFinish(selected.toList(), showInMatch, allowAudioCalls) },
                modifier = Modifier.fillMaxWidth().testTag("interests_finish_button")
            )

            TextButton(
                onClick = onSkip,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Skip for now", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
