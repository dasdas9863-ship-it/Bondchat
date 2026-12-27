package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AudioCallSession
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import com.example.ui.viewmodel.PeerCallUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs

@Composable
fun IncomingCallFullScreen(
    call: AudioCallSession,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onRemindMe: () -> Unit = {},
    onQuickMessage: () -> Unit = {}
) {
    BackHandler { onReject() }
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onAccept()
    }

    // Ringtone pulse while incoming call screen is visible
    DisposableEffect(call.id) {
        val tg = runCatching { ToneGenerator(AudioManager.STREAM_RING, 65) }.getOrNull()
        onDispose {
            runCatching { tg?.stopTone() }
            runCatching { tg?.release() }
        }
    }

    LaunchedEffect(call.id) {
        val tg = runCatching { ToneGenerator(AudioManager.STREAM_RING, 60) }.getOrNull()
        try {
            while (isActive) {
                runCatching { tg?.startTone(ToneGenerator.TONE_SUP_RINGTONE, 900) }
                delay(2400L)
            }
        } finally {
            runCatching { tg?.stopTone() }
            runCatching { tg?.release() }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "incoming_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "incoming_scale"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = VioletPrimary.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(50))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("BondChat Audio • Encrypted", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(250.dp)) {
                    Canvas(modifier = Modifier.size(240.dp).scale(pulseScale)) {
                        drawCircle(
                            color = VioletVibrant.copy(alpha = 0.28f),
                            radius = size.minDimension / 2f,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                            )
                        )
                    }
                    listOf(212.dp to 0.18f, 178.dp to 0.30f, 146.dp to 0.50f).forEach { (ringSize, alpha) ->
                        Box(
                            modifier = Modifier
                                .size(ringSize)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(VioletVibrant.copy(alpha = alpha * 0.16f))
                                .border(1.8.dp, VioletVibrant.copy(alpha = alpha), CircleShape)
                        )
                    }
                    BondAvatar(name = call.callerName, size = 116.dp, online = true)
                }

                Text(
                    text = call.callerName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )
                Text(
                    text = "Incoming Audio Call...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = bondAccentText()
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = bondSoftSurface(0.08f, 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(48.dp)
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                            .clickable(onClick = onRemindMe)
                            .testTag("incoming_call_remind_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Alarm, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("Remind Me", style = MaterialTheme.typography.labelLarge, color = bondTextPrimary())
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        color = bondSoftSurface(0.08f, 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(48.dp)
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                            .clickable(onClick = onQuickMessage)
                            .testTag("incoming_call_message_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("Message", style = MaterialTheme.typography.labelLarge, color = bondTextPrimary())
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .shadow(14.dp, CircleShape, ambientColor = CoralDanger)
                                .clip(CircleShape)
                                .background(CoralDanger)
                                .clickable(onClick = onReject)
                                .testTag("incoming_call_reject_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CallEnd, contentDescription = "Decline call", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Text("Decline", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .shadow(14.dp, CircleShape, ambientColor = EmeraldOnline)
                                .clip(CircleShape)
                                .background(EmeraldOnline)
                                .clickable {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onAccept()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                                .testTag("incoming_call_accept_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Accept call", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Text("Accept", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }
        }
    }
}

@Composable
fun OngoingPeerCallScreen(
    state: PeerCallUiState,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onEndCall: () -> Unit,
    onMinimizeToChat: () -> Unit
) {
    BackHandler { onMinimizeToChat() }
    val peerName = when (state) {
        is PeerCallUiState.OutgoingRinging -> state.peerName
        is PeerCallUiState.Connecting -> state.peerName
        is PeerCallUiState.Ongoing -> state.peerName
        PeerCallUiState.Idle -> ""
    }

    var elapsedSeconds by remember(state is PeerCallUiState.Ongoing) { mutableIntStateOf(0) }
    LaunchedEffect(state) {
        if (state is PeerCallUiState.Ongoing) {
            while (true) {
                delay(1000L)
                elapsedSeconds += 1
            }
        } else {
            elapsedSeconds = 0
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "peer_call_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "peer_pulse_scale"
    )
    val wavePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Restart),
        label = "peer_wave_phase"
    )

    val formattedTime = remember(elapsedSeconds) {
        "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60)
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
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
                        .clickable(onClick = onMinimizeToChat),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize call", tint = Color.White)
                }

                Surface(
                    color = bondSoftSurface(0.08f, 0.88f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("WebRTC Encrypted Audio", style = MaterialTheme.typography.labelSmall, color = bondTextPrimary())
                    }
                }

                Spacer(Modifier.size(48.dp))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(230.dp)) {
                    listOf(220.dp to 0.14f, 184.dp to 0.24f, 150.dp to 0.42f).forEach { (ringSize, alpha) ->
                        Box(
                            modifier = Modifier
                                .size(ringSize)
                                .scale(if (state is PeerCallUiState.Ongoing) pulseScale else 1f)
                                .clip(CircleShape)
                                .border(2.dp, VioletVibrant.copy(alpha = alpha), CircleShape)
                        )
                    }
                    BondAvatar(name = peerName, size = 116.dp, online = state is PeerCallUiState.Ongoing)
                }

                Text(
                    text = peerName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = bondTextPrimary()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                when (state) {
                                    is PeerCallUiState.Ongoing -> EmeraldOnline
                                    is PeerCallUiState.OutgoingRinging, is PeerCallUiState.Connecting -> RoseAccent
                                    PeerCallUiState.Idle -> VioletVibrant
                                }
                            )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (state) {
                            is PeerCallUiState.OutgoingRinging -> "Ringing..."
                            is PeerCallUiState.Connecting -> "Connecting audio..."
                            is PeerCallUiState.Ongoing -> if (state.muted) "Muted • $formattedTime" else "Ongoing • $formattedTime"
                            PeerCallUiState.Idle -> ""
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = bondTextSecondary()
                    )
                }

                if (state is PeerCallUiState.Connecting) {
                    CircularProgressIndicator(color = bondAccentText())
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val baseHeights = listOf(8, 14, 24, 18, 36, 44, 28, 48, 32, 20, 40, 46, 26, 36, 18, 22, 12, 8)
                        val muted = (state as? PeerCallUiState.Ongoing)?.muted == true
                        baseHeights.forEachIndexed { idx, base ->
                            val factor = if (state is PeerCallUiState.Ongoing && !muted) {
                                0.45f + 0.55f * abs(kotlin.math.sin(wavePhase + idx * 0.55f)).toFloat()
                            } else {
                                0.30f
                            }
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height((base * factor).dp.coerceAtLeast(6.dp))
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(Color(0xFFD8B4FE), VioletPrimary)))
                            )
                        }
                    }
                }
            }

            BondGlassCard(
                cornerRadius = 32.dp,
                glowAlpha = 0.35f,
                modifier = Modifier.fillMaxWidth()
            ) {
                val isMuted = (state as? PeerCallUiState.Ongoing)?.muted == true
                val isSpeaker = (state as? PeerCallUiState.Ongoing)?.speakerOn == true

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PeerCallButton(
                        icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        label = if (isMuted) "Unmute" else "Mute",
                        active = isMuted,
                        containerColor = if (isMuted) RoseAccent else Color.White.copy(alpha = 0.12f),
                        onClick = onToggleMute
                    )
                    PeerCallButton(
                        icon = Icons.Default.VolumeUp,
                        label = "Speaker",
                        active = isSpeaker,
                        containerColor = if (isSpeaker) VioletPrimary else Color.White.copy(alpha = 0.12f),
                        onClick = onToggleSpeaker
                    )
                    PeerCallButton(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        label = "Chat",
                        active = false,
                        containerColor = Color.White.copy(alpha = 0.12f),
                        onClick = onMinimizeToChat
                    )
                    PeerCallButton(
                        icon = Icons.Default.CallEnd,
                        label = "End Call",
                        active = true,
                        containerColor = CoralDanger,
                        onClick = onEndCall,
                        modifier = Modifier.testTag("end_peer_call_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun PeerCallButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = modifier
                .size(56.dp)
                .then(
                    if (active) Modifier.shadow(12.dp, CircleShape, ambientColor = containerColor)
                    else Modifier
                )
                .clip(CircleShape)
                .background(containerColor)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = bondTextSecondary()
        )
    }
}
