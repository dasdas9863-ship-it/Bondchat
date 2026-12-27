package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.BookingAudioHelper
import com.example.core.BookingSessionEngine
import com.example.core.BookingSessionState
import com.example.core.BookingSoundConfig
import com.example.core.ExtensionOption
import com.example.data.model.CompanionBooking
import com.example.ui.components.BondCelebrationBurst
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
fun ConfirmMeetupOtpFullScreen(
    booking: CompanionBooking,
    sessionState: BookingSessionState,
    currentUserId: String,
    onBack: () -> Unit,
    onVerifyOtp: (String, (String) -> Unit) -> Unit,
    onRegenerateOtp: () -> Unit,
    onSharePinToChat: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val isBuyer = booking.buyerId == currentUserId
    var modeTab by remember(isBuyer) { mutableStateOf(if (isBuyer) "USER" else "LISTER") }
    var otpInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }

    val bookingCode = remember(booking.id) { BookingSessionEngine.formatBookingCode(booking.id) }
    val attemptsLeft = (BookingSessionEngine.MAX_OTP_ATTEMPTS - sessionState.otpAttempts).coerceAtLeast(0)

    var celebrateOtp by remember { mutableStateOf(false) }
    LaunchedEffect(sessionState.otpVerified) {
        if (sessionState.otpVerified) celebrateOtp = true
    }

    BondAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("otp_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = bondAccentText()
                    )
                }
                Text(
                    text = "Confirm Meetup",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )
                Surface(
                    color = bondSoftSurface(0.10f, 0.90f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Text(
                        text = bookingCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = bondAccentText(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Dual mode toggle (User Share PIN / Lister Verify PIN)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(bondSoftSurface(0.08f, 0.90f))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                    .padding(4.dp)
            ) {
                listOf("USER" to "User (Show OTP)", "LISTER" to "Lister (Verify OTP)").forEach { (key, label) ->
                    val selected = modeTab == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) VioletPrimary else Color.Transparent)
                            .clickable {
                                modeTab = key
                                errorMessage = null
                            }
                            .testTag("otp_mode_${key.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else bondTextSecondary()
                        )
                    }
                }
            }

            // Both parties card
            BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((-8).dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AvatarCircle(
                                name = booking.buyerName.ifBlank { "User" },
                                sizeDp = 64,
                                backgroundColor = VioletPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = booking.buyerName.ifBlank { "User" }.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = bondTextSecondary()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(VioletVibrant, VioletElectric))
                                )
                                .border(2.dp, bondSoftSurface(0.95f, 1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Handshake,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AvatarCircle(
                                name = booking.sellerName.ifBlank { "Lister" },
                                sizeDp = 64,
                                backgroundColor = RoseAccent
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = booking.sellerName.ifBlank { "Lister" }.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = bondTextSecondary()
                            )
                        }
                    }

                    Text(
                        text = "Verify to Start Session Timer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = bondTextPrimary(),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (modeTab == "USER") {
                            "Share this 4-digit Start OTP with your host/lister once you meet in person."
                        } else {
                            "Enter the 4-digit Start OTP shown on the user's screen (or sent in chat) to lock the slot and begin."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = bondTextSecondary(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // OTP Card
            BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = if (modeTab == "USER") "Your 4-Digit Start OTP (Share)" else "Enter 4-Digit Start OTP",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = bondTextPrimary()
                    )

                    if (modeTab == "USER") {
                        // Display 4 glowing PIN boxes for User
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            sessionState.startPin.padStart(4, '0').take(4).forEach { digit ->
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = VioletVibrant)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(VioletPrimary.copy(alpha = 0.22f))
                                        .border(1.5.dp, VioletVibrant, RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = digit.toString(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = bondTextPrimary()
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                color = bondSoftSurface(0.10f, 0.90f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("BondChat Start OTP", sessionState.startPin))
                                        Toast.makeText(context, "OTP ${sessionState.startPin} copied", Toast.LENGTH_SHORT).show()
                                    }
                                    .testTag("otp_copy_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                                    Text("Copy PIN", style = MaterialTheme.typography.labelLarge, color = bondTextPrimary())
                                }
                            }
                            Surface(
                                color = VioletPrimary.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .border(1.dp, VioletVibrant.copy(alpha = 0.6f), RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSharePinToChat(sessionState.startPin) }
                                    .testTag("otp_send_chat_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                                    Text("Send to Chat", style = MaterialTheme.typography.labelLarge, color = bondAccentText())
                                }
                            }
                        }
                    } else {
                        // Interactive 4-digit PIN entry for Lister / Host
                        BasicTextField(
                            value = otpInput,
                            onValueChange = { raw ->
                                val filtered = raw.filter { it.isDigit() }.take(4)
                                otpInput = filtered
                                errorMessage = null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            decorationBox = {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(4) { idx ->
                                        val ch = otpInput.getOrNull(idx)?.toString() ?: ""
                                        val focused = otpInput.length == idx
                                        Box(
                                            modifier = Modifier
                                                .size(62.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (ch.isNotEmpty()) VioletPrimary.copy(alpha = 0.20f)
                                                    else bondSoftSurface(0.08f, 0.90f)
                                                )
                                                .border(
                                                    width = if (focused || ch.isNotEmpty()) 1.8.dp else 1.dp,
                                                    color = if (errorMessage != null) CoralDanger
                                                    else if (focused || ch.isNotEmpty()) VioletVibrant
                                                    else bondBorderColor(),
                                                    shape = RoundedCornerShape(16.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ch.ifEmpty { "•" },
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (ch.isEmpty()) bondTextSecondary().copy(alpha = 0.45f) else bondTextPrimary()
                                            )
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.testTag("otp_entry_field")
                        )

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CoralDanger,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        } else if (sessionState.otpAttempts > 0) {
                            Text(
                                text = "$attemptsLeft verification attempts remaining",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold
                            )
                        }

                        // Quick autofill helper hint for demo verification clarity
                        TextButton(
                            onClick = {
                                onRegenerateOtp()
                                otpInput = ""
                                errorMessage = null
                            },
                            modifier = Modifier.testTag("otp_regenerate_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Regenerate & Resend OTP to Chat")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(Modifier.weight(1f).height(1.dp).background(bondBorderColor()))
                        Text("  OR  ", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                        Box(Modifier.weight(1f).height(1.dp).background(bondBorderColor()))
                    }

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(bondSoftSurface(0.08f, 0.90f))
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                            .clickable { showQrDialog = true }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("otp_partner_qr_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
                        Text(
                            text = if (modeTab == "USER") "Show Meetup QR Code" else "Verify via Partner QR",
                            style = MaterialTheme.typography.labelLarge,
                            color = bondTextPrimary()
                        )
                    }
                }
            }

            // Summary bullet card
            BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                        Text(
                            text = "${booking.hours} Hours (₹${booking.totalInr}) • Slot locked until timer ends",
                            style = MaterialTheme.typography.bodySmall,
                            color = bondTextPrimary()
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                        Text(
                            text = "Alarm rings automatically when time is up",
                            style = MaterialTheme.typography.bodySmall,
                            color = bondTextSecondary()
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    val codeToVerify = if (modeTab == "USER") sessionState.startPin else otpInput
                    if (modeTab == "LISTER" && codeToVerify.length < 4) {
                        errorMessage = "Please enter all 4 digits of the Start OTP."
                    } else {
                        onVerifyOtp(codeToVerify) { err -> errorMessage = err }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("otp_confirm_start_timer_button")
            ) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (modeTab == "USER") "Both Met • Verify & Start Timer" else "Confirm Meetup & Start Timer",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
        BondCelebrationBurst(
            trigger = celebrateOtp,
            modifier = Modifier.fillMaxSize()
        )
        }
    }

    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("Meetup QR Verification • $bookingCode") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.QrCode2,
                            contentDescription = "Partner Meetup QR",
                            tint = Color(0xFF17112B),
                            modifier = Modifier.size(104.dp)
                        )
                    }
                    Text(
                        text = "Encoded OTP: ${sessionState.startPin}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = bondAccentText()
                    )
                    Text(
                        text = "Scan or confirm with your meetup partner to start the live session timer.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showQrDialog = false
                    otpInput = sessionState.startPin
                    onVerifyOtp(sessionState.startPin) { err -> errorMessage = err }
                }) {
                    Text("Verify & Start")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQrDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun LiveSessionTimerFullScreen(
    booking: CompanionBooking,
    sessionState: BookingSessionState,
    nowMs: Long,
    soundConfig: BookingSoundConfig,
    isPlusMember: Boolean,
    onBack: () -> Unit,
    onOpenExtend: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenSafety: () -> Unit,
    onOpenSounds: () -> Unit,
    onEndEarly: () -> Unit,
    onTriggerTestAlarm: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showEndEarlyConfirm by remember { mutableStateOf(false) }

    val remainingMs = sessionState.remainingMs(nowMs)
    val progress = sessionState.progressFraction(nowMs)
    val bookingCode = remember(booking.id) { BookingSessionEngine.formatBookingCode(booking.id) }
    val totalLabel = remember(sessionState.durationMinutes) {
        val h = sessionState.durationMinutes / 60
        val m = sessionState.durationMinutes % 60
        String.format("%d:%02d:00", h, m)
    }
    val ringTrackColor = bondBorderColor()

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onBack)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondAccentText())
                    Text("Back", color = bondAccentText(), style = MaterialTheme.typography.labelLarge)
                }
                Text(
                    text = "Live Session Timer",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )
                Surface(
                    color = EmeraldOnline.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(EmeraldOnline))
                        Text("Slot Locked", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Pairing pill
            BondGlassCard(cornerRadius = 50.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    AvatarCircle(name = booking.buyerName.ifBlank { "U" }, sizeDp = 34, backgroundColor = VioletPrimary)
                    Spacer(Modifier.width((-8).dp))
                    AvatarCircle(name = booking.sellerName.ifBlank { "H" }, sizeDp = 34, backgroundColor = RoseAccent)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${booking.buyerName.substringBefore(" ")} ⇄ ${booking.sellerName.substringBefore(" ")} • $bookingCode",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = bondTextPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isPlusMember) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Default.Verified, contentDescription = "Premium", tint = CyanVerified, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Countdown ring
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = ringTrackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(CyanVerified, VioletVibrant, VioletElectric, CyanVerified)
                        ),
                        startAngle = -90f,
                        sweepAngle = (360f * progress).coerceAtLeast(6f),
                        useCenter = false,
                        style = stroke
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = BookingSessionEngine.formatCountdown(remainingMs),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = bondTextPrimary()
                    )
                    Text(
                        text = "Remaining of $totalLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = bondTextSecondary()
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Started:", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            Text(
                                BookingSessionEngine.formatTimeOfDay(sessionState.startedAtMs),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = bondTextPrimary()
                            )
                        }
                        Box(Modifier.width(1.dp).height(26.dp).background(bondBorderColor()))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Alarm:", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                            Text(
                                BookingSessionEngine.formatTimeOfDay(sessionState.endsAtMs),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = bondTextPrimary()
                            )
                        }
                    }
                }
            }

            // Ringtone chip
            Surface(
                color = bondSoftSurface(0.08f, 0.90f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        BookingAudioHelper.playPreview(
                            context,
                            soundConfig.endSessionRingtone,
                            soundConfig.alarmVolumePercent,
                            soundConfig.customRingtoneUri,
                            false
                        )
                        onOpenSounds()
                    }
                    .testTag("timer_ringtone_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = "End Ringtone: ${soundConfig.endSessionRingtone}",
                        style = MaterialTheme.typography.labelMedium,
                        color = bondTextPrimary()
                    )
                    Icon(Icons.Default.VolumeUp, contentDescription = "Configure sound", tint = bondAccentText(), modifier = Modifier.size(16.dp))
                }
            }

            // Quick Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimerActionPill(
                    icon = Icons.Default.Add,
                    title = "+30 Min",
                    subtitle = "Extend",
                    containerColor = VioletPrimary,
                    contentColor = Color.White,
                    onClick = onOpenExtend,
                    modifier = Modifier.weight(1f).testTag("timer_extend_button")
                )
                TimerActionPill(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    title = "Chat",
                    subtitle = "Message",
                    containerColor = bondSoftSurface(0.09f, 0.92f),
                    contentColor = bondTextPrimary(),
                    onClick = onOpenChat,
                    modifier = Modifier.weight(1f).testTag("timer_chat_button")
                )
                TimerActionPill(
                    icon = Icons.Default.Security,
                    title = "SOS",
                    subtitle = "Safety",
                    containerColor = bondSoftSurface(0.09f, 0.92f),
                    contentColor = bondTextPrimary(),
                    onClick = onOpenSafety,
                    modifier = Modifier.weight(1f).testTag("timer_sos_button")
                )
            }

            // Preview Time's Up Alarm button
            TextButton(
                onClick = onTriggerTestAlarm,
                modifier = Modifier.testTag("timer_test_alarm_button")
            ) {
                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Test End-Session Alarm Screen", color = bondAccentText(), style = MaterialTheme.typography.labelMedium)
            }

            // End Session Early
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CoralDanger.copy(alpha = 0.14f))
                    .border(1.dp, CoralDanger.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable { showEndEarlyConfirm = true }
                    .testTag("timer_end_early_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(18.dp))
                    Text("End Session Early (Both Confirm)", color = CoralDanger, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showEndEarlyConfirm) {
        AlertDialog(
            onDismissRequest = { showEndEarlyConfirm = false },
            title = { Text("End Session Early?") },
            text = { Text("Both parties agree to conclude this session now. The alarm will stop and this slot will unlock immediately.") },
            confirmButton = {
                Button(
                    onClick = {
                        showEndEarlyConfirm = false
                        onEndEarly()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                ) { Text("End & Unlock Slot", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showEndEarlyConfirm = false }) { Text("Keep Running") }
            }
        )
    }
}

@Composable
private fun TimerActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .border(1.dp, bondBorderColor(), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = title, tint = contentColor, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = contentColor)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.8f))
    }
}

@Composable
fun SessionTimeUpAlarmFullScreen(
    booking: CompanionBooking,
    soundConfig: BookingSoundConfig,
    extendFeeInr: Int,
    onStopAndComplete: () -> Unit,
    onExtend30Min: () -> Unit
) {
    BackHandler { onStopAndComplete() }
    val context = LocalContext.current
    LaunchedEffect(booking.id) {
        BookingAudioHelper.playSessionAlarm(context, soundConfig)
    }

    val pulse = rememberInfiniteTransition(label = "alarmPulse")
    val bellScale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(550, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bellScale"
    )
    val bookingCode = remember(booking.id) { BookingSessionEngine.formatBookingCode(booking.id) }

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
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = bondSoftSurface(0.10f, 0.90f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Text(
                        "SESSION ALARM",
                        style = MaterialTheme.typography.labelSmall,
                        color = bondAccentText(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Text("BondChat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .scale(bellScale)
                            .clip(CircleShape)
                            .border(2.dp, VioletVibrant.copy(alpha = 0.35f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(VioletElectric.copy(alpha = 0.45f), VioletPrimary.copy(alpha = 0.12f)))
                            )
                            .border(2.dp, VioletVibrant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "Alarm ringing",
                            tint = Color.White,
                            modifier = Modifier.size(62.dp).scale(bellScale)
                        )
                    }
                }

                Text(
                    text = "00:00:00",
                    fontSize = 46.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = bondAccentText()
                )
                Text(
                    text = "Time's Up!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )
                Text(
                    text = "${booking.hours}-Hour Session with ${booking.sellerName.substringBefore(" ")} has ended • $bookingCode",
                    style = MaterialTheme.typography.bodyMedium,
                    color = bondTextSecondary(),
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = bondSoftSurface(0.10f, 0.90f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                        Text(
                            "Ringing: ${soundConfig.endSessionRingtone}${if (soundConfig.overrideSilentAndVibrate) " • Vibrating" else ""}",
                            style = MaterialTheme.typography.labelMedium,
                            color = bondTextPrimary()
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = bondSoftSurface(0.08f, 0.90f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(14.dp))
                        Text("Slot auto-unlocks once session ends", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldOnline, VioletPrimary)))
                        .clickable(onClick = onStopAndComplete)
                        .testTag("alarm_stop_complete_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("Stop Alarm & Complete Session", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(bondSoftSurface(0.09f, 0.92f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(18.dp))
                        .clickable(onClick = onExtend30Min)
                        .testTag("alarm_extend_30_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                        Text("Extend +30 Mins • ₹$extendFeeInr", color = bondTextPrimary(), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun ExtendSessionFullScreen(
    booking: CompanionBooking,
    sessionState: BookingSessionState,
    options: List<ExtensionOption>,
    walletBalanceInr: Int,
    onBack: () -> Unit,
    onAddMoney: () -> Unit,
    onConfirmExtend: (ExtensionOption) -> Unit
) {
    BackHandler { onBack() }
    val defaultOption = remember(options) {
        options.firstOrNull { !it.isLocked && !it.hasConflict } ?: options.firstOrNull()
    }
    var selectedMinutes by remember(defaultOption) { mutableStateOf(defaultOption?.minutes ?: 30) }
    val selectedOption = options.firstOrNull { it.minutes == selectedMinutes } ?: options.firstOrNull()
    val bookingCode = remember(booking.id) { BookingSessionEngine.formatBookingCode(booking.id) }
    val currentEndLabel = BookingSessionEngine.formatTimeOfDay(
        if (sessionState.endsAtMs > 0L) sessionState.endsAtMs else System.currentTimeMillis() + 30L * 60_000L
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
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("extend_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondAccentText())
                }
                Text("Extend Session", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Surface(
                    color = bondSoftSurface(0.10f, 0.90f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Text(bookingCode, style = MaterialTheme.typography.labelSmall, color = bondAccentText(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            // Active session summary
            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${booking.buyerName.substringBefore(" ")} ⇄ ${booking.sellerName.substringBefore(" ")} • Ends at $currentEndLabel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = bondTextPrimary()
                    )
                    Surface(
                        color = EmeraldOnline.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Immediate window is free (no conflict)",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldOnline,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Text("Choose Extra Time", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())

            options.forEach { option ->
                val isSelected = selectedOption?.minutes == option.minutes
                val borderColor = when {
                    option.isLocked -> bondBorderColor()
                    isSelected -> VioletVibrant
                    else -> bondBorderColor()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isSelected) VioletPrimary.copy(alpha = 0.16f)
                            else bondSoftSurface(0.06f, 0.90f)
                        )
                        .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
                        .clickable(enabled = !option.isLocked) { selectedMinutes = option.minutes }
                        .padding(16.dp)
                        .testTag("extend_option_${option.minutes}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, if (isSelected) VioletVibrant else bondTextSecondary(), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(Modifier.size(11.dp).clip(CircleShape).background(VioletVibrant))
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${option.label} • ₹${option.feeInr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (option.isLocked) bondTextSecondary() else bondTextPrimary()
                                )
                                if (option.hasConflict) {
                                    Surface(
                                        color = AmberGold.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = option.conflictLabel.ifBlank { "Slot Locked" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AmberGold
                                            )
                                        }
                                    }
                                } else {
                                    Text(option.newEndLabel, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                                }
                            }
                        }
                        if (option.isLocked) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = bondTextSecondary())
                        }
                    }
                }
            }

            // Wallet fee card
            BondGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Extension Fee:", style = MaterialTheme.typography.titleSmall, color = bondTextSecondary())
                        Text(
                            "₹${selectedOption?.feeInr ?: 0}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onAddMoney),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(18.dp))
                            Text(
                                "Pay via Wallet (₹$walletBalanceInr available)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if ((selectedOption?.feeInr ?: 0) > walletBalanceInr) CoralDanger else bondTextPrimary()
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Add money", tint = bondTextSecondary())
                    }
                }
            }

            Button(
                onClick = { selectedOption?.let(onConfirmExtend) },
                enabled = selectedOption != null && !selectedOption.isLocked,
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("extend_confirm_button")
            ) {
                Text(
                    text = "Extend & Keep Slot Locked • ₹${selectedOption?.feeInr ?: 0}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
internal fun AvatarCircle(
    name: String,
    sizeDp: Int,
    backgroundColor: Color
) {
    val hex = remember(backgroundColor) {
        val r = (backgroundColor.red * 255).toInt().coerceIn(0, 255)
        val g = (backgroundColor.green * 255).toInt().coerceIn(0, 255)
        val b = (backgroundColor.blue * 255).toInt().coerceIn(0, 255)
        String.format("#%02X%02X%02X", r, g, b)
    }
    BondAvatar(
        name = name,
        colorHex = hex,
        size = sizeDp.dp
    )
}
