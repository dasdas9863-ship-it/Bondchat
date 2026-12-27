package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.screens.BondAvatar
import com.example.ui.screens.bondBorderColor
import com.example.ui.screens.bondIsDark
import com.example.ui.screens.bondSoftSurface
import com.example.ui.screens.bondTextPrimary
import com.example.ui.screens.bondTextSecondary
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoseAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact dual interlocking speech-bubble monochrome BondChat emblem matching the user's HTML specs.
 */
@Composable
fun BondDualBubbleIcon(
    tint: Color = Color.White,
    strokeWidthDp: Dp = 4.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 96f
        val sy = size.height / 72f
        val stroke = Stroke(
            width = strokeWidthDp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Left bubble
        val left = Path().apply {
            moveTo(35f * sx, 16f * sy)
            cubicTo(21.2f * sx, 16f * sy, 10f * sx, 25.4f * sy, 10f * sx, 37f * sy)
            cubicTo(10f * sx, 42.3f * sy, 12.3f * sx, 47.1f * sy, 16.2f * sx, 50.8f * sy)
            lineTo(13.5f * sx, 58.5f * sy)
            lineTo(22.8f * sx, 54.9f * sy)
            cubicTo(26.5f * sx, 56.9f * sy, 30.6f * sx, 58f * sy, 35f * sx, 58f * sy)
            cubicTo(48.8f * sx, 58f * sy, 60f * sx, 48.6f * sy, 60f * sx, 37f * sy)
            cubicTo(60f * sx, 25.4f * sy, 48.8f * sx, 16f * sy, 35f * sx, 16f * sy)
            close()
        }
        // Right bubble
        val right = Path().apply {
            moveTo(61f * sx, 16f * sy)
            cubicTo(47.2f * sx, 16f * sy, 36f * sx, 25.4f * sy, 36f * sx, 37f * sy)
            cubicTo(36f * sx, 48.6f * sy, 47.2f * sx, 58f * sy, 61f * sx, 58f * sy)
            cubicTo(65.4f * sx, 58f * sy, 69.5f * sx, 56.9f * sy, 73.2f * sx, 54.9f * sy)
            lineTo(82.5f * sx, 58.5f * sy)
            lineTo(79.8f * sx, 50.8f * sy)
            cubicTo(83.7f * sx, 47.1f * sy, 86f * sx, 42.3f * sy, 86f * sx, 37f * sy)
            cubicTo(86f * sx, 25.4f * sy, 74.8f * sx, 16f * sy, 61f * sx, 16f * sy)
            close()
        }
        drawPath(left, color = tint, style = stroke)
        drawPath(right, color = tint, style = stroke)
    }
}

enum class SplashStyle(val label: String) {
    NAME_THEN_LOGO("Opening"),
    LIQUID_MORPH("Morph"),
    CARD_FAN("Cards")
}

/**
 * Monochrome Black & White App Opening Splash Screen with 3 selectable Reel-Style animations:
 * 1. Opening (Name FIRST -> Underline -> Logo SECOND w/ sheen & ripples -> People Strip -> Progress Bar)
 * 2. Liquid Morph (Circular iris wipe -> Spinning logo drop -> Kinetic text -> Badge pop)
 * 3. 3D Card Fan (Fanned Date/BondChat/Companion cards -> Reaction pills -> Typing dots)
 */
@Composable
fun BondAppOpeningSplash(
    initialStyle: SplashStyle = SplashStyle.LIQUID_MORPH,
    showStyleSwitcher: Boolean = false,
    autoFinishMs: Long = 2250L,
    onFinish: () -> Unit
) {
    val isDark = bondIsDark()
    var style by remember { mutableStateOf(initialStyle) }
    var replayKey by remember { mutableIntStateOf(0) }

    val bgBrush = remember(isDark) {
        if (isDark) {
            Brush.radialGradient(
                colors = listOf(Color(0xFF222228), Color(0xFF121216), Color(0xFF000000))
            )
        } else {
            Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF4F4F5), Color(0xFFE4E4E7))
            )
        }
    }
    val inkPrimary = if (isDark) Color.White else Color(0xFF09090B)
    val inkMuted = if (isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)
    val iconCardBrush = Brush.linearGradient(listOf(Color(0xFF2B2B34), Color(0xFF09090D)))

    val barProgress = remember(style, replayKey) { Animatable(0f) }

    LaunchedEffect(style, replayKey) {
        launch {
            barProgress.animateTo(1f, tween(durationMillis = (autoFinishMs - 220).coerceAtLeast(900).toInt(), easing = FastOutSlowInEasing))
        }
        if (!showStyleSwitcher) {
            delay(autoFinishMs)
            onFinish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onFinish() }
            .testTag("bond_opening_splash")
    ) {
        // Skip pill (top-right)
        Surface(
            color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .minimumInteractiveComponentSize()
                .border(1.dp, if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7), RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .clickable { onFinish() }
                .testTag("splash_skip_button")
        ) {
            Text(
                text = if (showStyleSwitcher) "Done" else "Skip",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = inkPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }

        // Active Scene
        when (style) {
            SplashStyle.NAME_THEN_LOGO -> NameThenLogoScene(
                replayKey = replayKey,
                inkPrimary = inkPrimary,
                inkMuted = inkMuted,
                iconCardBrush = iconCardBrush,
                isDark = isDark
            )
            SplashStyle.LIQUID_MORPH -> LiquidMorphScene(
                replayKey = replayKey,
                inkPrimary = inkPrimary,
                inkMuted = inkMuted,
                iconCardBrush = iconCardBrush,
                isDark = isDark
            )
            SplashStyle.CARD_FAN -> CardFanScene(
                replayKey = replayKey,
                inkPrimary = inkPrimary,
                inkMuted = inkMuted,
                isDark = isDark
            )
        }

        // Bottom Controls / Progress Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 38.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (showStyleSwitcher) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SplashStyle.entries.forEach { option ->
                        val active = option == style
                        Surface(
                            color = if (active) inkPrimary else (if (isDark) Color(0xFF18181B) else Color.White),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(
                                    1.dp,
                                    if (active) inkPrimary else (if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)),
                                    RoundedCornerShape(50)
                                )
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    style = option
                                    replayKey++
                                }
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) (if (isDark) Color(0xFF09090B) else Color.White) else inkMuted,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Thin monochrome progress bar (matches Opening HTML spec)
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(inkMuted.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(barProgress.value)
                        .clip(RoundedCornerShape(50))
                        .background(inkPrimary)
                )
            }
        }
    }
}

@Composable
private fun NameThenLogoScene(
    replayKey: Int,
    inkPrimary: Color,
    inkMuted: Color,
    iconCardBrush: Brush,
    isDark: Boolean
) {
    val letters = remember { "BondChat".toList() }
    val underlineWidth = remember(replayKey) { Animatable(0f) }
    val logoScale = remember(replayKey) { Animatable(0.25f) }
    val logoRot = remember(replayKey) { Animatable(-24f) }
    val logoAlpha = remember(replayKey) { Animatable(0f) }
    val sheenShift = remember(replayKey) { Animatable(-1.4f) }
    val ring1 = remember(replayKey) { Animatable(0f) }
    val ring2 = remember(replayKey) { Animatable(0f) }
    var showTag by remember(replayKey) { mutableStateOf(false) }
    var showPeople by remember(replayKey) { mutableStateOf(false) }

    LaunchedEffect(replayKey) {
        delay(340L)
        launch { underlineWidth.animateTo(92f, tween(420, easing = FastOutSlowInEasing)) }
        delay(220L)
        launch { logoAlpha.animateTo(1f, tween(260)) }
        launch { logoScale.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow)) }
        launch { logoRot.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow)) }
        launch {
            delay(180L)
            ring1.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
        }
        launch {
            delay(360L)
            ring2.animateTo(1f, tween(920, easing = FastOutSlowInEasing))
        }
        launch {
            delay(460L)
            sheenShift.animateTo(1.75f, tween(780, easing = FastOutSlowInEasing))
        }
        delay(420L)
        showTag = true
        delay(180L)
        showPeople = true
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // STEP 1: Kinetic Brand Name FIRST
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.Center) {
                    letters.forEachIndexed { idx, ch ->
                        val pop = remember(replayKey, idx) { Animatable(0f) }
                        LaunchedEffect(replayKey, idx) {
                            delay(80L + idx * 45L)
                            pop.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium))
                        }
                        Text(
                            text = ch.toString(),
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.8).sp,
                            color = inkPrimary,
                            modifier = Modifier.graphicsLayer {
                                alpha = pop.value.coerceIn(0f, 1f)
                                translationY = (1f - pop.value) * 32f
                                val sc = 0.72f + 0.28f * pop.value
                                scaleX = sc
                                scaleY = sc
                            }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(underlineWidth.value.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (isDark) Color.White.copy(alpha = 0.65f) else Color(0xFF09090B).copy(alpha = 0.45f))
                )
            }

            // STEP 2: Rounded-square dual-bubble logo SECOND w/ expanding rings & diagonal sheen
            Box(modifier = Modifier.size(118.dp), contentAlignment = Alignment.Center) {
                // Ripple Ring 1
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .graphicsLayer {
                            val s = 0.95f + ring1.value * 1.15f
                            scaleX = s
                            scaleY = s
                            alpha = (1f - ring1.value) * if (ring1.value > 0.01f) 0.55f else 0f
                        }
                        .border(1.8.dp, inkPrimary, RoundedCornerShape(30.dp))
                )
                // Ripple Ring 2
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .graphicsLayer {
                            val s = 0.95f + ring2.value * 1.45f
                            scaleX = s
                            scaleY = s
                            alpha = (1f - ring2.value) * if (ring2.value > 0.01f) 0.35f else 0f
                        }
                        .border(1.4.dp, inkPrimary, RoundedCornerShape(30.dp))
                )

                // Logo Card
                Box(
                    modifier = Modifier
                        .size(102.dp)
                        .graphicsLayer {
                            alpha = logoAlpha.value
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            rotationZ = logoRot.value
                        }
                        .shadow(22.dp, RoundedCornerShape(28.dp), ambientColor = Color.Black)
                        .clip(RoundedCornerShape(28.dp))
                        .background(iconCardBrush)
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    BondDualBubbleIcon(
                        tint = Color.White,
                        strokeWidthDp = 4.6.dp,
                        modifier = Modifier.size(width = 68.dp, height = 52.dp)
                    )
                    // Glossy sweeping sheen stripe
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val x = size.width * sheenShift.value
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.42f), Color.Transparent),
                                start = Offset(x, 0f),
                                end = Offset(x + size.width * 0.6f, size.height)
                            ),
                            topLeft = Offset(0f, 0f),
                            size = size
                        )
                    }
                }
            }

            // STEP 3: Tagline & overlapping verified members strip
            AnimatedVisibility(visible = showTag, enter = fadeIn(tween(380))) {
                Text(
                    text = "Private chats • Match • Companion",
                    style = MaterialTheme.typography.bodySmall,
                    letterSpacing = 0.4.sp,
                    color = inkMuted
                )
            }

            AnimatedVisibility(visible = showPeople, enter = fadeIn(tween(380))) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    val avatars = listOf("Ananya" to "#18181B", "Rohan" to "#3F3F46", "Nisha" to "#52525B", "Kabir" to "#27272A")
                    Row {
                        avatars.forEachIndexed { idx, (name, hex) ->
                            Box(
                                modifier = Modifier
                                    .offset(x = (-idx * 10).dp)
                                    .border(2.dp, if (isDark) Color(0xFF09090B) else Color.White, CircleShape)
                                    .clip(CircleShape)
                            ) {
                                BondAvatar(name = name, colorHex = hex, size = 32.dp)
                            }
                        }
                    }
                    Text(
                        text = "Verified members live",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = inkMuted,
                        modifier = Modifier.offset(x = (-22).dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidMorphScene(
    replayKey: Int,
    inkPrimary: Color,
    inkMuted: Color,
    iconCardBrush: Brush,
    isDark: Boolean
) {
    val wipe = remember(replayKey) { Animatable(0f) }
    val iconDrop = remember(replayKey) { Animatable(0f) }
    val wordAlpha = remember(replayKey) { Animatable(0f) }

    LaunchedEffect(replayKey) {
        launch { iconDrop.animateTo(1f, spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow)) }
        delay(260L)
        launch { wipe.animateTo(1f, tween(760, easing = FastOutSlowInEasing)) }
        delay(280L)
        launch { wordAlpha.animateTo(1f, tween(450)) }
    }

    val fgStart = if (isDark) Color.White else Color(0xFF09090B)
    val bgEnd = if (isDark) Color(0xFF09090B) else Color.White

    Box(modifier = Modifier.fillMaxSize().background(fgStart), contentAlignment = Alignment.Center) {
        // Expanding circular wipe revealing clean monochrome surface
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = size.maxDimension * 1.15f
            drawCircle(
                color = bgEnd,
                radius = maxR * wipe.value,
                center = Offset(size.width / 2f, size.height * 0.46f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .graphicsLayer {
                        translationY = (1f - iconDrop.value) * -120f
                        rotationZ = (1f - iconDrop.value) * -18f
                        val s = 0.55f + 0.45f * iconDrop.value
                        scaleX = s
                        scaleY = s
                    }
                    .shadow(20.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(iconCardBrush)
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                BondDualBubbleIcon(tint = Color.White, strokeWidthDp = 4.6.dp, modifier = Modifier.size(68.dp, 52.dp))
            }
            Text(
                text = "BondChat",
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.6).sp,
                color = inkPrimary,
                modifier = Modifier.alpha(wordAlpha.value)
            )
            Surface(
                color = if (isDark) Color(0xFF18181B) else Color(0xFFF4F4F5),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .alpha(wordAlpha.value)
                    .border(1.dp, if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7), RoundedCornerShape(50))
            ) {
                Text(
                    text = "Find Partner • Date • Rent Companion",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = inkMuted,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun CardFanScene(
    replayKey: Int,
    inkPrimary: Color,
    inkMuted: Color,
    isDark: Boolean
) {
    val fan = remember(replayKey) { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "typingBounce")
    val dot1 by inf.animateFloat(0f, -5f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "d1")
    val dot2 by inf.animateFloat(-5f, 0f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "d2")

    LaunchedEffect(replayKey) {
        fan.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(modifier = Modifier.size(width = 250.dp, height = 152.dp), contentAlignment = Alignment.Center) {
                // Left card
                FanSplashCard(
                    label = "Date Match",
                    icon = Icons.Default.Favorite,
                    accent = RoseAccent,
                    isDark = isDark,
                    modifier = Modifier.graphicsLayer {
                        translationX = -155f * fan.value
                        translationY = 18f * fan.value
                        rotationZ = -13f * fan.value
                        alpha = fan.value.coerceIn(0f, 1f)
                    }
                )
                // Right card
                FanSplashCard(
                    label = "Companion",
                    icon = Icons.Default.Handshake,
                    accent = EmeraldOnline,
                    isDark = isDark,
                    modifier = Modifier.graphicsLayer {
                        translationX = 155f * fan.value
                        translationY = 18f * fan.value
                        rotationZ = 13f * fan.value
                        alpha = fan.value.coerceIn(0f, 1f)
                    }
                )
                // Center hero card
                Box(
                    modifier = Modifier
                        .size(width = 108.dp, height = 138.dp)
                        .shadow(22.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF27272A), Color(0xFF09090B))))
                        .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BondDualBubbleIcon(tint = Color.White, strokeWidthDp = 4.2.dp, modifier = Modifier.size(58.dp, 44.dp))
                        Text("BondChat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Typing bubble dots
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
                    .background(if (isDark) Color(0xFF18181B) else Color.White)
                    .border(1.dp, if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7), RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.offset(y = dot1.dp).size(6.dp).clip(CircleShape).background(inkPrimary))
                Box(Modifier.offset(y = dot2.dp).size(6.dp).clip(CircleShape).background(inkPrimary))
                Box(Modifier.offset(y = dot1.dp).size(6.dp).clip(CircleShape).background(inkPrimary))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("BondChat", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = inkPrimary)
                Text("Private chats • Match • Companion", style = MaterialTheme.typography.bodySmall, color = inkMuted)
            }
        }
    }
}

@Composable
private fun FanSplashCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = 96.dp, height = 124.dp)
            .shadow(14.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(if (isDark) Color(0xFF18181B) else Color.White)
            .border(1.dp, if (isDark) Color(0xFF3F3F46) else Color(0xFFE4E4E7), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color(0xFF09090B))
        }
    }
}

/**
 * Non-overlapping 4-card fanned banner matching the Login / Sign Up HTML spec.
 */
@Composable
fun BondLoginPhotoFanBanner(modifier: Modifier = Modifier) {
    val isDark = bondIsDark()
    val isInspection = LocalInspectionMode.current
    val cards = remember {
        listOf(
            Triple("Ananya", R.drawable.img_fan_ananya_1798206038045, -7f),
            Triple("Meera", R.drawable.img_fan_meera_1798206038441, -1.5f),
            Triple("Rohan", R.drawable.img_fan_rohan_1798206039569, 1.5f),
            Triple("Kabir", R.drawable.img_fan_kabir_1798206040127, 7f)
        )
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(124.dp)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        cards.forEachIndexed { idx, (name, photoRes, tilt) ->
            val pop = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(80L + idx * 70L)
                pop.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))
            }
            val isCenter = idx == 1 || idx == 2
            val cardW = if (isCenter) 78.dp else 68.dp
            val cardH = if (isCenter) 108.dp else 94.dp
            val previewPainter = if (isInspection) painterResource(photoRes) else null
            Box(
                modifier = Modifier
                    .width(cardW)
                    .height(cardH)
                    .graphicsLayer {
                        alpha = pop.value.coerceIn(0f, 1f)
                        rotationZ = tilt
                        translationY = (1f - pop.value) * 28f
                        val s = 0.88f + 0.12f * pop.value
                        scaleX = s
                        scaleY = s
                    }
                    .shadow(12.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF18181B))
                    .border(2.dp, if (isDark) Color(0xFF27272A) else Color.White, RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = photoRes,
                    contentDescription = "$name portrait",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                            )
                        )
                )
                if (isCenter) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(EmeraldOnline)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }
                Text(
                    text = name,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                )
            }
        }
    }
}

/**
 * Spring-animated sliding monochrome tab switcher for Login / Create Account.
 */
@Composable
fun BondSlidingAuthTabBar(
    selectedIndex: Int,
    tabs: List<String> = listOf("Sign In", "Create Account"),
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = bondIsDark()
    val containerBg = if (isDark) Color(0xFF141418) else Color(0xFFF4F4F5)
    val pillBg = if (isDark) Color.White else Color(0xFF09090B)
    val activeInk = if (isDark) Color(0xFF09090B) else Color.White
    val inactiveInk = if (isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerBg)
            .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
            .padding(4.dp)
    ) {
        val segmentW = maxWidth / tabs.size
        val thumbOffset by animateDpAsState(
            targetValue = segmentW * selectedIndex,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
            label = "authTabOffset"
        )
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentW)
                .fillMaxHeight()
                .clip(RoundedCornerShape(10.dp))
                .background(pillBg)
        )
        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(idx) }
                        .testTag("auth_tab_${label.lowercase().replace(" ", "_")}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) activeInk else inactiveInk
                    )
                }
            }
        }
    }
}

/**
 * Animated password eye toggle matching the Opening HTML spec:
 * blinking eyelid, pulsing pupil, and animated diagonal slash stroke draw/undraw!
 */
@Composable
fun BondAnimatedPasswordEye(
    showing: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slashProgress by animateFloatAsState(
        targetValue = if (showing) 0f else 1f,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "eyeSlash"
    )
    val lidScaleY by animateFloatAsState(
        targetValue = if (showing) 1.05f else 0.85f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "eyeLid"
    )
    val tint = if (showing) bondTextPrimary() else bondTextSecondary()

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .testTag("password_eye_toggle"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val w = size.width
            val h = size.height
            val cy = h / 2f
            val eyeHalf = h * 0.34f * lidScaleY
            val strokeW = 2.dp.toPx()

            val lidPath = Path().apply {
                moveTo(w * 0.08f, cy)
                quadraticTo(w * 0.5f, cy - eyeHalf * 2f, w * 0.92f, cy)
                quadraticTo(w * 0.5f, cy + eyeHalf * 2f, w * 0.08f, cy)
            }
            drawPath(lidPath, color = tint, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            drawCircle(
                color = tint.copy(alpha = if (showing) 1f else 0.45f),
                radius = w * (if (showing) 0.14f else 0.09f),
                center = Offset(w / 2f, cy)
            )
            if (slashProgress > 0.02f) {
                drawLine(
                    color = tint,
                    start = Offset(w * 0.18f, h * 0.18f),
                    end = Offset(
                        w * (0.18f + 0.64f * slashProgress),
                        h * (0.18f + 0.64f * slashProgress)
                    ),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Floating FX particle burst for Match Zone Like / Superlike / Pass actions.
 */
@Composable
fun BondMatchParticleBurst(
    action: String?,
    modifier: Modifier = Modifier
) {
    if (action == null) return
    val progress = remember(action) { Animatable(0f) }
    LaunchedEffect(action) {
        progress.animateTo(1f, tween(durationMillis = 680, easing = FastOutSlowInEasing))
    }
    val particleColor = when (action) {
        "LIKE" -> RoseAccent
        "SUPER_LIKE" -> AmberGold
        "BOOST" -> AmberGold
        else -> CoralDanger
    }
    val badgeIcon = when (action) {
        "LIKE" -> Icons.Default.Favorite
        "SUPER_LIKE", "BOOST" -> Icons.Default.Star
        else -> Icons.Default.Close
    }
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (action == "BOOST") {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.maxDimension * 0.65f * progress.value
                val alpha = (1f - progress.value).coerceIn(0f, 1f) * 0.48f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AmberGold.copy(alpha = alpha), Color.Transparent),
                        radius = radius.coerceAtLeast(1f)
                    ),
                    radius = radius.coerceAtLeast(1f)
                )
            }
        }
        val count = 12
        for (i in 0 until count) {
            val angle = (i * (360f / count)) * (PI / 180.0)
            val dist = (40f + (i % 3) * 26f) * progress.value
            val dx = (cos(angle) * dist).toFloat()
            val dy = (sin(angle) * dist - 22f * progress.value).toFloat()
            val alpha = (1f - progress.value).coerceIn(0f, 1f)
            Icon(
                imageVector = badgeIcon,
                contentDescription = null,
                tint = particleColor.copy(alpha = alpha),
                modifier = Modifier
                    .offset(x = dx.dp, y = dy.dp)
                    .size((18 + (i % 3) * 6).dp)
                    .scale(0.65f + 0.75f * progress.value)
            )
        }
    }
}

/**
 * Monochrome-framed emerald sweeping radar for Nearby Map previews (matches Match Zone HTML spec).
 */
@Composable
fun BondRadarSweepOverlay(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "radarSweep")
    val angle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "sweepAngle"
    )
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension * 0.46f
        drawCircle(EmeraldOnline.copy(alpha = 0.25f), radius = maxR, center = c, style = Stroke(1.2.dp.toPx()))
        drawCircle(EmeraldOnline.copy(alpha = 0.22f), radius = maxR * 0.66f, center = c, style = Stroke(1.dp.toPx()))
        drawCircle(EmeraldOnline.copy(alpha = 0.20f), radius = maxR * 0.34f, center = c, style = Stroke(1.dp.toPx()))
        drawArc(
            brush = Brush.sweepGradient(
                0f to Color.Transparent,
                0.78f to Color.Transparent,
                1f to EmeraldOnline.copy(alpha = 0.45f),
                center = c
            ),
            startAngle = angle,
            sweepAngle = 70f,
            useCenter = true,
            topLeft = Offset(c.x - maxR, c.y - maxR),
            size = Size(maxR * 2, maxR * 2)
        )
    }
}
