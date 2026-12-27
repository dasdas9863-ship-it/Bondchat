package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Poll
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

// =====================================================================
// 1. BondChat AI Coach (Real Firebase AI Logic via onAskCoach callback)
// =====================================================================

private data class AiCoachMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val suggestions: List<String> = emptyList(),
    val timeLabel: String = "Just now"
)

@Composable
fun BondChatAiCoachFullScreen(
    onBack: () -> Unit,
    onAskCoach: (prompt: String, onChunk: (String) -> Unit, onComplete: (Result<String>) -> Unit) -> Unit,
    onCopyOrSendSuggestion: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var promptInput by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var streamingText by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf(
            AiCoachMessage(
                id = "init_user",
                fromUser = true,
                text = "Give me 3 charming first messages for a new match!",
                timeLabel = "Now"
            ),
            AiCoachMessage(
                id = "init_ai",
                fromUser = false,
                text = "Match profile ke hisab se ye 3 icebreakers try karo:",
                suggestions = listOf(
                    "☕ Chai ya Coffee date?",
                    "🗺️ Best café in your city batao?",
                    "🎵 Tumhari playlist kaafi cool hai!"
                ),
                timeLabel = "Now"
            )
        )
    }

    fun submitPrompt(raw: String) {
        val clean = raw.trim()
        if (clean.isBlank() || isGenerating) return
        promptInput = ""
        messages.add(
            AiCoachMessage(
                id = "u_${System.currentTimeMillis()}",
                fromUser = true,
                text = clean,
                timeLabel = "Now"
            )
        )
        isGenerating = true
        streamingText = ""
        onAskCoach(
            clean,
            { partial -> streamingText = partial },
            { result ->
                isGenerating = false
                streamingText = ""
                result.onSuccess { reply ->
                    val lines = reply.lines().map { it.trim() }.filter { it.isNotBlank() }
                    val bullets = lines.filter { it.startsWith("-") || it.startsWith("•") || it.matches(Regex("^\\d+[.)].*")) }
                        .map { it.replace(Regex("^(-|•|\\d+[.)])\\s*"), "") }
                        .take(3)
                    val intro = if (bullets.isNotEmpty()) {
                        lines.firstOrNull { !it.startsWith("-") && !it.startsWith("•") && !it.matches(Regex("^\\d+[.)].*")) }
                            ?: "Ye 3 replies try karo:"
                    } else {
                        reply.trim()
                    }
                    messages.add(
                        AiCoachMessage(
                            id = "a_${System.currentTimeMillis()}",
                            fromUser = false,
                            text = intro,
                            suggestions = bullets,
                            timeLabel = "Now"
                        )
                    )
                }.onFailure { err ->
                    onNotify(err.localizedMessage ?: "AI Coach is temporarily busy. Please retry.")
                }
            }
        )
    }

    LaunchedEffect(messages.size, streamingText) {
        val target = (messages.size + if (isGenerating) 1 else 0 - 1).coerceAtLeast(0)
        listState.animateScrollToItem(target)
    }

    val pulse by rememberInfiniteTransition(label = "ai_orb").animateFloat(
        initialValue = 0.85f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "ai_orb_pulse"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Glass Header Bar with Glowing AI Orb
            BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("ai_coach_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(16.dp, CircleShape, ambientColor = VioletVibrant, spotColor = RoseAccent)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFF4F4F5), Color(0xFF71717A), Color(0xFF09090B))
                                )
                            )
                            .border(1.5.dp, Color.White.copy(alpha = 0.55f * pulse), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("BondChat AI Coach", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFD8B4FE), modifier = Modifier.size(16.dp))
                        }
                        Text("Your dating & bio assistant", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onNotify("Powered by live AI — tap any suggestion to copy or send!") }) {
                        Icon(Icons.Default.Info, contentDescription = "About AI Coach", tint = bondTextPrimary())
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Conversation List
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    if (msg.fromUser) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 290.dp)
                                    .shadow(10.dp, RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp), ambientColor = VioletVibrant)
                                    .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                                    .background(Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)))
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(msg.timeLabel, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    } else {
                        BondGlassCard(
                            cornerRadius = 22.dp,
                            glowAlpha = 0.35f,
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(Brush.radialGradient(listOf(Color(0xFFE4E4E7), VioletVibrant))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    }
                                    Text("BondChat AI Coach • Assistant", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                }
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.92f))
                                msg.suggestions.forEach { idea ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(bondSoftSurface(0.08f, 0.88f))
                                            .border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                            .clickable {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                cm?.setPrimaryClip(ClipData.newPlainText("BondChat AI Idea", idea))
                                                onCopyOrSendSuggestion(idea)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(idea, style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary(), modifier = Modifier.weight(1f))
                                        Spacer(Modifier.width(8.dp))
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Use suggestion", tint = bondAccentText(), modifier = Modifier.size(18.dp))
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        if (msg.suggestions.isNotEmpty()) "Tap to copy or send directly" else "Live AI reply",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(msg.timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                if (isGenerating) {
                    item(key = "streaming") {
                        BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth(0.86f)) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = bondAccentText(), modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text(
                                    text = streamingText.ifBlank { "Crafting something thoughtful..." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = bondTextSecondary()
                                )
                            }
                        }
                    }
                }
            }

            // Quick Action Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chips = listOf(
                    "✨ Fix My Bio" to "Rewrite my dating bio to be witty, authentic, and attractive in 3 options.",
                    "☕ Date Ideas" to "Suggest 3 fun, safe first date ideas in India under ₹800.",
                    "💬 Reply Help" to "Give me 3 playful replies when someone says 'I love late night chai'."
                )
                items(chips) { (label, prompt) ->
                    Surface(
                        color = bondSoftSurface(0.08f, 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { submitPrompt(prompt) }
                            .testTag("ai_chip_${label.lowercase().replace(Regex("[^a-z]"), "_")}")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = bondTextPrimary(),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // Composer Bar
            BondGlassCard(cornerRadius = 28.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = bondAccentText(),
                        modifier = Modifier.padding(start = 8.dp).size(20.dp)
                    )
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        placeholder = { Text("Ask BondChat AI anything...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f).testTag("ai_coach_input")
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(12.dp, CircleShape, ambientColor = VioletVibrant)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary)))
                            .clickable { submitPrompt(promptInput) }
                            .testTag("ai_coach_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send prompt", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

// =====================================================================
// 2. Group Poll Card & Create Poll Dialog (For Chat Detail Screen)
// =====================================================================

data class ChatPollData(
    val question: String,
    val creatorName: String,
    val options: List<String>,
    val endsInLabel: String = "Ends in 4h"
)

fun encodePollMessage(poll: ChatPollData): String {
    val cleanQ = poll.question.replace("|", " ").trim()
    val cleanCreator = poll.creatorName.replace("|", " ").trim().ifBlank { "Member" }
    val opts = poll.options.map { it.replace("|", " ").trim() }.filter { it.isNotBlank() }.take(5)
    return (listOf(cleanCreator, poll.endsInLabel) + opts).joinToString("|").take(190)
}

fun parsePollMessage(text: String, mediaLabel: String, fallbackCreator: String): ChatPollData {
    val parts = mediaLabel.split("|").map { it.trim() }.filter { it.isNotBlank() }
    return if (parts.size >= 4) {
        ChatPollData(
            question = text.ifBlank { "Group Poll" },
            creatorName = parts[0],
            endsInLabel = parts[1],
            options = parts.drop(2)
        )
    } else {
        ChatPollData(
            question = text.ifBlank { "Saturday meetup kahan karein?" },
            creatorName = fallbackCreator.ifBlank { "Member" },
            endsInLabel = "Ends in 4h",
            options = listOf("Groundwork Café", "Skyline Rooftop", "City Park Walk")
        )
    }
}

@Composable
fun ChatPollCard(
    pollId: String,
    poll: ChatPollData,
    currentUserVoteIndex: Int?,
    onVote: (Int) -> Unit
) {
    var showVotersDialog by remember { mutableStateOf(false) }
    val baseCounts = remember(pollId, poll.options.size) {
        List(poll.options.size) { idx ->
            when (idx) {
                0 -> 4
                1 -> 2
                2 -> 1
                else -> 0
            }
        }
    }
    val counts = baseCounts.mapIndexed { idx, base -> base + if (currentUserVoteIndex == idx) 1 else 0 }
    val totalVotes = counts.sum().coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(min = 240.dp, max = 285.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = VioletPrimary.copy(alpha = 0.28f),
            shape = RoundedCornerShape(50),
            modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(50))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Default.Poll, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                Text(
                    text = "POLL • Created by ${poll.creatorName.substringBefore(" ")}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = bondAccentText()
                )
            }
        }

        Text(
            text = poll.question,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = bondTextPrimary()
        )

        val voterColors = listOf("#7C3AED", "#EC4899", "#0EA5E9", "#10B981", "#F59E0B")
        poll.options.forEachIndexed { idx, optionText ->
            val selected = currentUserVoteIndex == idx
            val count = counts[idx]
            val fraction = count.toFloat() / totalVotes.toFloat()
            val animatedFrac by animateFloatAsState(
                targetValue = fraction.coerceIn(0f, 1f),
                animationSpec = tween(420),
                label = "poll_bar_$idx"
            )
            val pct = (fraction * 100f).toInt()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bondSoftSurface(0.07f, 0.88f))
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) VioletVibrant else bondBorderColor(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onVote(idx) }
                    .testTag("poll_option_${pollId}_$idx")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedFrac.coerceAtLeast(0.04f))
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(listOf(VioletPrimary, VioletVibrant))
                            } else {
                                Brush.horizontalGradient(listOf(VioletPrimary.copy(alpha = 0.45f), VioletPrimary.copy(alpha = 0.25f)))
                            }
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(count.coerceAtMost(4)) { aIdx ->
                                Box(modifier = Modifier.offset(x = (-aIdx * 5).dp)) {
                                    BondAvatar(
                                        name = listOf("A", "R", "M", "K")[aIdx % 4],
                                        colorHex = voterColors[(idx + aIdx) % voterColors.size],
                                        size = 18.dp
                                    )
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Voted", tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("$pct%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text("$count votes", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${counts.sum()} votes • ${poll.endsInLabel}", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())
            Text(
                text = "View voters",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = bondAccentText(),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showVotersDialog = true }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }

    if (showVotersDialog) {
        AlertDialog(
            onDismissRequest = { showVotersDialog = false },
            title = { Text("Poll Voters") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    poll.options.forEachIndexed { idx, opt ->
                        val label = if (currentUserVoteIndex == idx) "You + ${baseCounts[idx]} others" else "${baseCounts[idx]} voters"
                        Text("• $opt — $label", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVotersDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun CreatePollDialog(
    onDismiss: () -> Unit,
    onCreatePoll: (question: String, options: List<String>) -> Unit
) {
    var question by remember { mutableStateOf("Saturday meetup kahan karein?") }
    val options = remember { mutableStateListOf("Groundwork Café", "Skyline Rooftop", "City Park Walk") }
    var allowMultiple by remember { mutableStateOf(true) }
    var anonymousVoting by remember { mutableStateOf(false) }
    val closeOptions = listOf("24 Hours", "4 Hours", "1 Hour", "7 Days")
    var closeIdx by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Create Poll", fontWeight = FontWeight.Bold)
                Surface(color = VioletPrimary.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                    Text(
                        "${question.length} / 100",
                        style = MaterialTheme.typography.labelSmall,
                        color = bondAccentText(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("QUESTION", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), letterSpacing = 1.sp)
                OutlinedTextField(
                    value = question,
                    onValueChange = { if (it.length <= 100) question = it },
                    placeholder = { Text("Ask your group something...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("create_poll_question_input")
                )

                Text("OPTIONS", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), letterSpacing = 1.sp)
                options.forEachIndexed { idx, value ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { options[idx] = it },
                            placeholder = { Text("Option ${idx + 1}") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        if (options.size > 2) {
                            IconButton(onClick = { options.removeAt(idx) }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove option", tint = bondTextSecondary())
                            }
                        }
                    }
                }
                if (options.size < 5) {
                    Surface(
                        color = VioletPrimary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, VioletVibrant.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { options.add("") }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add option", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondAccentText())
                        }
                    }
                }

                Text("POLL SETTINGS", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), letterSpacing = 1.sp)
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Allow multiple answers", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = allowMultiple,
                        onCheckedChange = { allowMultiple = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Anonymous voting", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = anonymousVoting,
                        onCheckedChange = { anonymousVoting = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { closeIdx = (closeIdx + 1) % closeOptions.size }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Poll closes in", style = MaterialTheme.typography.bodySmall)
                    Text(closeOptions[closeIdx], style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondAccentText())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val opts = options.map { it.trim() }.filter { it.isNotBlank() }
                    if (question.isNotBlank() && opts.size >= 2) {
                        onCreatePoll(question.trim(), opts)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                modifier = Modifier.testTag("create_poll_submit_button")
            ) {
                Text("Send Poll to Group", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// =====================================================================
// 3. Offline / No Connection Screen (Real ConnectivityManager check)
// =====================================================================

@Composable
fun OfflineStatusFullScreen(
    onBack: () -> Unit,
    onViewSavedChats: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(checkDeviceOnline(context)) }
    val pulse by rememberInfiniteTransition(label = "offline_pulse").animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "offline_ring"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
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
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(VioletVibrant.copy(alpha = 0.25f * pulse), Color.Transparent)
                            ),
                            radius = size.minDimension * 0.48f
                        )
                        drawCircle(
                            color = VioletVibrant.copy(alpha = 0.22f),
                            radius = size.minDimension * 0.34f * pulse,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .shadow(24.dp, CircleShape, ambientColor = VioletVibrant)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF3B1E6E), Color(0xFF1A0D33))))
                            .border(1.5.dp, bondBorderColor(), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isConnected) Icons.Default.VerifiedUser else Icons.Default.CloudOff,
                            contentDescription = "Connection status",
                            tint = if (isConnected) EmeraldOnline else Color(0xFFD8B4FE),
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }

                Surface(
                    color = if (isConnected) EmeraldOnline.copy(alpha = 0.2f) else CoralDanger.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(
                        1.dp,
                        if (isConnected) EmeraldOnline.copy(alpha = 0.6f) else CoralDanger.copy(alpha = 0.55f),
                        RoundedCornerShape(50)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isConnected) Icons.Default.CheckCircle else Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = if (isConnected) EmeraldOnline else CoralDanger,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isConnected) "Online & Connected" else "Offline",
                            style = MaterialTheme.typography.labelLarge,
                            color = bondTextPrimary(),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = if (isConnected) "Connection Looks Good!" else "You're Offline",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = bondTextPrimary()
                )
                Text(
                    text = if (isConnected) {
                        "Your device is connected to the internet. Chats, voice notes, and calls are ready to sync."
                    } else {
                        "Please check your internet connection to continue chatting, viewing matches, and receiving updates."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BondGlowButton(
                    text = "Retry Connection",
                    leadingIcon = Icons.Default.Refresh,
                    onClick = {
                        isConnected = checkDeviceOnline(context)
                        onNotify(if (isConnected) "Connected to BondChat servers ✓" else "Still offline — check Wi-Fi or mobile data")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("offline_retry_button")
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(20.dp))
                        .clickable(onClick = onViewSavedChats)
                        .testTag("offline_view_chats_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("View Saved Chats", color = bondTextPrimary(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun checkDeviceOnline(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val net = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(net) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

// =====================================================================
// 4. Permissions Setup Screen (Real ActivityResultContracts flows)
// =====================================================================

@Composable
fun PermissionsSetupFullScreen(
    onBack: () -> Unit,
    onEnterApp: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    fun hasPerm(perm: String): Boolean =
        ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

    var camGranted by remember { mutableStateOf(hasPerm(Manifest.permission.CAMERA)) }
    var micGranted by remember { mutableStateOf(hasPerm(Manifest.permission.RECORD_AUDIO)) }
    var locGranted by remember { mutableStateOf(hasPerm(Manifest.permission.ACCESS_FINE_LOCATION)) }
    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                hasPerm(Manifest.permission.POST_NOTIFICATIONS)
            } else true
        )
    }

    val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { camGranted = it }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { micGranted = it }
    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { locGranted = it }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { notifGranted = it }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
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
            }

            Box(
                modifier = Modifier
                    .size(104.dp)
                    .shadow(24.dp, CircleShape, ambientColor = VioletVibrant)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(VioletVibrant.copy(alpha = 0.35f), Color.Transparent))),
                contentAlignment = Alignment.Center
            ) {
                BondChatLogoMark(size = 76.dp)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("You're All Set!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                Text(
                    "Enable quick access so voice notes, calls, Match Zone & alerts work seamlessly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            PermissionToggleRow(
                icon = Icons.Default.CameraAlt,
                title = "Camera & Photos",
                subtitle = "For selfies, stories & photo sharing",
                checked = camGranted,
                onToggle = { if (!camGranted) camLauncher.launch(Manifest.permission.CAMERA) }
            )
            PermissionToggleRow(
                icon = Icons.Default.Mic,
                title = "Microphone",
                subtitle = "For voice notes & live audio rooms",
                checked = micGranted,
                onToggle = { if (!micGranted) micLauncher.launch(Manifest.permission.RECORD_AUDIO) }
            )
            PermissionToggleRow(
                icon = Icons.Default.LocationOn,
                title = "Location",
                subtitle = "For nearby matches & local rentals",
                checked = locGranted,
                onToggle = { if (!locGranted) locLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
            )
            PermissionToggleRow(
                icon = Icons.Default.Notifications,
                title = "Notifications",
                subtitle = "For instant chats, calls & matches",
                checked = notifGranted,
                onToggle = {
                    if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            )

            Spacer(Modifier.height(6.dp))
            BondGlowButton(
                text = "Enter BondChat",
                onClick = onEnterApp,
                modifier = Modifier.fillMaxWidth().testTag("permissions_enter_app_button")
            )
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
    BondGlassCard(cornerRadius = 20.dp, onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(VioletPrimary.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
            )
        }
    }
}

// =====================================================================
// 5. What's New Changelog Screen (VERSION 2.4.0)
// =====================================================================

@Composable
fun WhatsNewFullScreen(
    onBack: () -> Unit,
    onOpenVoiceRooms: () -> Unit,
    onOpenAiCoach: () -> Unit
) {
    BackHandler { onBack() }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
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
            }

            Surface(
                color = VioletPrimary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.65f), RoundedCornerShape(50))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(14.dp))
                    Text("VERSION 2.4.0", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary(), letterSpacing = 1.sp)
                }
            }

            Text(
                text = "What's New in\nBondChat",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = bondTextPrimary(),
                textAlign = TextAlign.Center
            )

            WhatsNewFeatureCard(
                icon = Icons.Default.GraphicEq,
                accent = RoseAccent,
                title = "Live Audio Rooms & Gifts",
                description = "Host or join live voice discussions, send virtual gifts, and meet people in Blind Match.",
                onClick = onOpenVoiceRooms
            )
            WhatsNewFeatureCard(
                icon = Icons.Default.Home,
                accent = Color(0xFF38BDF8),
                title = "Expanded Rent Hub",
                description = "Browse Homes, Cars, Bikes, and Cameras near you with verified hosts.",
                onClick = onBack
            )
            WhatsNewFeatureCard(
                icon = Icons.Default.Description,
                accent = EmeraldOnline,
                title = "Digital Lease E-Sign",
                description = "Sign property rental agreements securely inside the app with instant PDF receipts.",
                onClick = onBack
            )
            WhatsNewFeatureCard(
                icon = Icons.Default.AutoAwesome,
                accent = AmberGold,
                title = "BondChat AI Match Coach",
                description = "Get live AI-powered icebreakers, bio upgrades, and playful reply suggestions.",
                onClick = onOpenAiCoach
            )

            Spacer(Modifier.height(6.dp))
            BondGlowButton(
                text = "Awesome, Got It!",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().testTag("whats_new_got_it_button")
            )
        }
    }
}

@Composable
private fun WhatsNewFeatureCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    BondGlassCard(cornerRadius = 22.dp, onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(14.dp, RoundedCornerShape(16.dp), ambientColor = accent)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.2f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// =====================================================================
// 6. Verification Status Timeline Screen ("Review in Progress")
// =====================================================================

@Composable
fun VerificationStatusTimelineFullScreen(
    verificationStatus: String,
    selfieDone: Boolean,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }
    var notifyWhenVerified by remember { mutableStateOf(true) }
    val isVerified = verificationStatus == "VERIFIED" || verificationStatus == "APPROVED"
    val isPending = verificationStatus == "PENDING_REVIEW" || (!isVerified && selfieDone)

    val glow by rememberInfiniteTransition(label = "verify_orb").animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "verify_pulse"
    )

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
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
            }

            Box(
                modifier = Modifier
                    .size(124.dp)
                    .shadow(26.dp, CircleShape, ambientColor = if (isVerified) EmeraldOnline else VioletVibrant)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                (if (isVerified) EmeraldOnline else VioletVibrant).copy(alpha = 0.35f * glow),
                                Color(0xFF1A0D33)
                            )
                        )
                    )
                    .border(1.5.dp, bondBorderColor(), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(84.dp)
                )
                Icon(
                    imageVector = if (isVerified) Icons.Default.CheckCircle else Icons.Default.HourglassTop,
                    contentDescription = "Verification status",
                    tint = if (isVerified) EmeraldOnline else Color(0xFFE9D5FF),
                    modifier = Modifier.size(44.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isVerified) "You're Verified!" else "Review in Progress",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = bondTextPrimary()
                )
                Text(
                    text = if (isVerified) {
                        "Your verified badge is live across chats, Match Zone, and Rent Hub."
                    } else {
                        "Our safety team is verifying your details. This typically takes under 2 hours."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    TimelineStepRow(
                        title = "Live Selfie Check",
                        status = if (selfieDone || isVerified || isPending) "Completed" else "Pending",
                        done = selfieDone || isVerified || isPending,
                        active = !selfieDone && !isVerified && !isPending
                    )
                    TimelineStepRow(
                        title = "Government ID Uploaded",
                        status = if (verificationStatus == "PENDING_REVIEW" || isVerified) "Completed" else "Pending upload",
                        done = verificationStatus == "PENDING_REVIEW" || isVerified,
                        active = selfieDone && verificationStatus != "PENDING_REVIEW" && !isVerified
                    )
                    TimelineStepRow(
                        title = "Admin Review",
                        status = when {
                            isVerified -> "Approved • Badge Active"
                            verificationStatus == "PENDING_REVIEW" -> "In Progress (Est. ~45 min)"
                            else -> "Waiting for ID"
                        },
                        done = isVerified,
                        active = verificationStatus == "PENDING_REVIEW"
                    )
                }
            }

            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = bondAccentText())
                        Text("Notify me when verified", style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                    }
                    Switch(
                        checked = notifyWhenVerified,
                        onCheckedChange = {
                            notifyWhenVerified = it
                            onNotify(if (it) "You'll be notified once verified ✓" else "Verification alerts muted")
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = VioletVibrant, checkedThumbColor = Color.White)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            BondGlowButton(
                text = "Back to Profile",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().testTag("verification_timeline_back_button")
            )
        }
    }
}

@Composable
private fun TimelineStepRow(
    title: String,
    status: String,
    done: Boolean,
    active: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    when {
                        done -> EmeraldOnline.copy(alpha = 0.22f)
                        active -> VioletVibrant.copy(alpha = 0.3f)
                        else -> Color.White.copy(alpha = 0.08f)
                    }
                )
                .border(
                    width = if (active) 2.dp else 1.dp,
                    color = when {
                        done -> EmeraldOnline
                        active -> VioletVibrant
                        else -> bondBorderColor()
                    },
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(Icons.Default.Check, contentDescription = "Done", tint = EmeraldOnline, modifier = Modifier.size(18.dp))
            } else if (active) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(VioletVibrant))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    done -> EmeraldOnline
                    active -> Color(0xFFD8B4FE)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
