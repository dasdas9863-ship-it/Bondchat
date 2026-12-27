package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.BondAvatar
import com.example.ui.screens.bondBorderColor
import com.example.ui.screens.bondIsDark
import com.example.ui.screens.bondSoftSurface
import com.example.ui.screens.bondTextPrimary
import com.example.ui.screens.bondTextSecondary
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.InkNavy
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseAccentLight
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Smooth sweeping shimmer brush for loading skeletons (matches Screenshot 7).
 */
@Composable
fun rememberBondShimmerBrush(): Brush {
    val isDark = bondIsDark()
    val base = if (isDark) Color(0xFF1F1F24) else Color(0xFFE4E4E7)
    val highlight = if (isDark) Color(0xFF32323A) else Color(0xFFF4F4F5)
    val transition = rememberInfiniteTransition(label = "bondShimmer")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerShift"
    )
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(shift, 0f),
        end = Offset(shift + 320f, 180f)
    )
}

@Composable
fun BondChatsShimmerSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberBondShimmerBrush()
    val isDark = bondIsDark()
    val topHeaderBg = if (isDark) Color(0xFF09090B) else Color(0xFF111114)
    val sheetBg = if (isDark) Color(0xFF141418) else Color.White

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(topHeaderBg)
    ) {
        // Stories shimmer row with dashed Add Story circle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier.size(62.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.55f),
                            style = Stroke(
                                width = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                        )
                    }
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Text("Add Story", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                Box(Modifier.width(34.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.16f)))
            }
            repeat(3) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(brush)
                    )
                    Box(Modifier.width(50.dp).height(8.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                    Box(Modifier.width(34.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(brush))
                }
            }
        }

        // Rounded-top monochrome sheet skeleton
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(sheetBg)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(bondBorderColor())
            )
            // 3 pill shimmer filter chips
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(50))
                            .background(brush)
                    )
                }
            }
            // Pill search skeleton with magnifying glass icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(bondSoftSurface(0.06f, 0.94f))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = bondTextSecondary().copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
                Box(Modifier.fillMaxWidth(0.42f).height(9.dp).clip(RoundedCornerShape(5.dp)).background(brush))
            }
            Text(
                "Latest Messages",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = bondTextPrimary()
            )
            repeat(6) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(brush))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Box(Modifier.fillMaxWidth(0.56f).height(11.dp).clip(RoundedCornerShape(6.dp)).background(brush))
                        Box(Modifier.fillMaxWidth(0.84f).height(9.dp).clip(RoundedCornerShape(5.dp)).background(brush))
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.width(38.dp).height(8.dp).clip(RoundedCornerShape(4.dp)).background(brush))
                        Icon(
                            Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = bondTextSecondary().copy(alpha = 0.35f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Staggered spring entrance animation for list cards, rows, and dashboard tiles.
 */
@Composable
fun BondStaggeredReveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(8) * 40L))
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(
            initialOffsetY = { it / 5 },
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        ),
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Animated rotating ring & pulsing LIVE badge for Stories/Status rows (matches Screenshot 10).
 */
@Composable
fun BondAnimatedStoryRing(
    name: String,
    isLive: Boolean = false,
    ringColors: List<Color> = listOf(Color.White, Color(0xFF71717A), Color(0xFFD4D4D8)),
    sizeDp: Int = 62,
    onClick: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "storyRing")
    val angle by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "ringAngle"
    )
    val liveScale by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "liveScale"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size((sizeDp + 10).dp)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().rotate(angle)) {
            drawCircle(
                brush = Brush.sweepGradient(if (isLive) listOf(CoralDanger, RoseAccent, CoralDanger) else ringColors + ringColors.first()),
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        val avatarHex = remember(name) {
            val palette = listOf("#EC4899", "#F43F5E", "#3B82F6", "#10B981", "#F59E0B", "#8B5CF6")
            palette[kotlin.math.abs(name.hashCode()) % palette.size]
        }
        BondAvatar(
            name = name,
            colorHex = avatarHex,
            size = sizeDp.dp
        )
        if (isLive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 2.dp)
                    .scale(liveScale)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFEF4444))
                    .border(1.5.dp, Color(0xFF0B0B0D), RoundedCornerShape(50))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text("Live", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

/**
 * Floating orbital avatar collage with rotating dashed mystery rings and drifting interest pills.
 * Matches Screenshot 5 (Find a Match) & Screenshot 6 (Login collage)!
 */
@Composable
fun BondOrbitalBubbleStage(
    centerLogo: Boolean = false,
    showInterestPills: Boolean = true,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "orbitalStage")
    val bob by inf.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val rot by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "dashRot"
    )
    val heartPulse by inf.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(820, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heartPulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp),
        contentAlignment = Alignment.Center
    ) {
        // Dashed orbital rings
        Canvas(modifier = Modifier.size(250.dp).rotate(rot)) {
            drawCircle(
                color = RoseAccent.copy(alpha = 0.30f),
                radius = size.minDimension * 0.46f,
                style = Stroke(width = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
            )
            drawCircle(
                color = EmeraldOnline.copy(alpha = 0.22f),
                radius = size.minDimension * 0.30f,
                style = Stroke(width = 1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f)))
            )
        }

        // Orbital avatars
        OrbitalAvatarNode("Ananya", "#F4256A", 54.dp, Offset(-62f, -58f + bob))
        OrbitalAvatarNode("Rohan", "#0F1035", 52.dp, Offset(66f, -46f - bob))
        OrbitalAvatarNode("Kabir", "#0E9F6E", 50.dp, Offset(-88f, 34f - bob * 0.6f))
        OrbitalAvatarNode("Nisha", "#F5B400", 56.dp, Offset(54f, 68f + bob * 0.8f))

        // Mystery dashed '?' bubbles
        MysteryBubbleNode(Offset(96f, 22f + bob * 0.4f), rot)
        MysteryBubbleNode(Offset(-34f, 84f - bob * 0.5f), -rot)

        // Pulsing heart
        Box(
            modifier = Modifier
                .offset(x = 0.dp, y = (-94).dp)
                .scale(heartPulse)
                .size(28.dp)
                .clip(CircleShape)
                .background(RoseAccent.copy(alpha = 0.24f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(16.dp))
        }

        if (showInterestPills) {
            FloatingTagPill("Music", Offset(-112f, -20f + bob * 0.5f))
            FloatingTagPill("Cafes", Offset(112f, -22f - bob * 0.5f))
            FloatingTagPill("Agartala", Offset(110f, 74f + bob * 0.4f))
        }

        // Center focal node
        if (centerLogo) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shape = CircleShape,
                shadowElevation = 14.dp,
                modifier = Modifier.size(92.dp).border(1.5.dp, bondBorderColor(), CircleShape)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Bond", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = RoseAccent)
                    Text("Chat", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = bondTextPrimary())
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .shadow(16.dp, CircleShape, ambientColor = RoseAccent)
                    .clip(CircleShape)
                    .border(2.5.dp, RoseAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                BondAvatar(name = "Meera", colorHex = "#F4256A", size = 68.dp)
            }
        }
    }
}

@Composable
private fun OrbitalAvatarNode(name: String, hex: String, size: Dp, offsetDp: Offset) {
    Box(
        modifier = Modifier
            .offset(x = offsetDp.x.dp, y = offsetDp.y.dp)
            .size(size)
            .clip(CircleShape)
            .border(2.dp, RoseAccentLight.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        BondAvatar(name = name, colorHex = hex, size = size - 4.dp)
    }
}

@Composable
private fun MysteryBubbleNode(offsetDp: Offset, rotation: Float) {
    Box(
        modifier = Modifier
            .offset(x = offsetDp.x.dp, y = offsetDp.y.dp)
            .size(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().rotate(rotation)) {
            drawCircle(
                color = RoseAccent.copy(alpha = 0.72f),
                style = Stroke(width = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
            )
        }
        Text("?", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = bondTextPrimary())
    }
}

@Composable
private fun FloatingTagPill(label: String, offsetDp: Offset) {
    Surface(
        color = bondSoftSurface(0.14f, 0.94f),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .offset(x = offsetDp.x.dp, y = offsetDp.y.dp)
            .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = bondTextPrimary(),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Animated 3-step stepper bar used across Apply as Lister → KYC Upload → Admin Approval!
 */
@Composable
fun BondAnimatedStepperBar(
    currentStep: Int,
    labels: List<String> = listOf("1. Applied", "2. KYC Checked", "3. Approve"),
    modifier: Modifier = Modifier
) {
    val activeColor = if (bondIsDark()) RoseAccent else EmeraldOnline
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { idx, label ->
            val stepNum = idx + 1
            val done = stepNum < currentStep
            val active = stepNum == currentStep
            val circleScale by animateFloatAsState(
                targetValue = if (active || done) 1.08f else 0.95f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "stepScale_$idx"
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .scale(circleScale)
                        .clip(CircleShape)
                        .background(if (done || active) activeColor else Color.Transparent)
                        .border(2.dp, if (done || active) activeColor else bondBorderColor(), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    } else if (active) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (done) "$label ✓" else label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active || done) FontWeight.Bold else FontWeight.Normal,
                    color = if (done || active) (if (bondIsDark()) RoseAccentLight else EmeraldOnline) else bondTextSecondary()
                )
            }
            if (idx < labels.lastIndex) {
                val fill by animateFloatAsState(
                    targetValue = if (stepNum < currentStep) 1f else 0f,
                    animationSpec = tween(450),
                    label = "lineFill_$idx"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 18.dp, start = 6.dp, end = 6.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(bondBorderColor())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .height(3.dp)
                            .background(activeColor)
                    )
                }
            }
        }
    }
}

/**
 * Interactive 3-photo fanned collage stack matching Screenshot 9 (Group Chat).
 * Tapping smoothly fans cards outward/inward with spring physics!
 */
@Composable
fun BondFannedPhotoCollage(
    labels: List<String> = listOf("Cafe Crew", "Selfie", "Sunset"),
    fireCount: Int = 6,
    heartCount: Int = 9,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val spread by animateDpAsState(
        targetValue = if (expanded) 72.dp else 46.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fanSpread"
    )
    val tilt by animateFloatAsState(
        targetValue = if (expanded) 14f else 8f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fanTilt"
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clickable { expanded = !expanded },
            contentAlignment = Alignment.Center
        ) {
            CollageMiniCard(labels.getOrElse(0) { "A" }, Color(0xFF33101F), Modifier.offset(x = -spread).graphicsLayer { rotationZ = -tilt })
            CollageMiniCard(labels.getOrElse(2) { "C" }, Color(0xFF0C2B22), Modifier.offset(x = spread).graphicsLayer { rotationZ = tilt })
            CollageMiniCard(labels.getOrElse(1) { "B" }, InkNavy, Modifier.shadow(10.dp, RoundedCornerShape(14.dp)))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReactionCountPill("🔥", fireCount)
            ReactionCountPill("❤️", heartCount)
        }
    }
}

@Composable
private fun CollageMiniCard(label: String, tint: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 96.dp, height = 90.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(tint, RoseAccent.copy(alpha = 0.65f))))
            .border(1.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(8.dp)
        )
    }
}

@Composable
private fun ReactionCountPill(emoji: String, count: Int) {
    Surface(
        color = bondSoftSurface(0.10f, 0.92f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
    ) {
        Text(
            text = "$emoji ${count.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.labelSmall,
            color = bondTextPrimary(),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Custom Canvas confetti / radial sparkle burst for approvals, OTP verified, and bookings!
 */
@Composable
fun BondCelebrationBurst(
    trigger: Boolean,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = if (trigger) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "burst"
    )
    if (progress <= 0.01f || progress >= 0.99f) return
    val colors = remember { listOf(RoseAccent, EmeraldOnline, AmberGold, Color(0xFF38BDF8), Color.White) }
    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.42f)
        val maxR = size.minDimension * 0.46f * progress
        val alpha = (1f - progress).coerceIn(0f, 1f)
        for (i in 0 until 20) {
            val angle = (i * (360f / 20f)) * (PI / 180.0)
            val dist = maxR * (0.65f + (i % 3) * 0.22f)
            val x = center.x + (cos(angle) * dist).toFloat()
            val y = center.y + (sin(angle) * dist).toFloat()
            drawCircle(
                color = colors[i % colors.size].copy(alpha = alpha),
                radius = (4.5f + (i % 3) * 2f).dp.toPx() * (1f - progress * 0.4f),
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Monochrome shimmer skeleton for feed/status/bookings/requests list screens.
 */
@Composable
fun BondCardListShimmerSkeleton(
    rowCount: Int = 5,
    modifier: Modifier = Modifier
) {
    val brush = rememberBondShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(rowCount) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(bondSoftSurface(0.06f, 0.94f))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(brush))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth(0.55f).height(11.dp).clip(RoundedCornerShape(6.dp)).background(brush))
                    Box(Modifier.fillMaxWidth(0.85f).height(9.dp).clip(RoundedCornerShape(5.dp)).background(brush))
                }
                Box(Modifier.width(56.dp).height(26.dp).clip(RoundedCornerShape(50)).background(brush))
            }
        }
    }
}

/**
 * Monochrome shimmer skeleton for the Match Zone swipe card deck.
 */
@Composable
fun BondMatchCardShimmerSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberBondShimmerBrush()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(445.dp)
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(bondSoftSurface(0.06f, 0.92f))
            .border(1.dp, bondBorderColor(), RoundedCornerShape(30.dp))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(18.dp)
                .width(120.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(50))
                .background(brush)
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.fillMaxWidth(0.58f).height(24.dp).clip(RoundedCornerShape(8.dp)).background(brush))
            Box(Modifier.fillMaxWidth(0.32f).height(20.dp).clip(RoundedCornerShape(50)).background(brush))
            Box(Modifier.fillMaxWidth(0.82f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(brush))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    Box(Modifier.width(68.dp).height(26.dp).clip(RoundedCornerShape(50)).background(brush))
                }
            }
        }
    }
}

/**
 * Monochrome shimmer skeleton for Chat Detail message bubbles.
 */
@Composable
fun BondMessageBubbleShimmerSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberBondShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val widths = listOf(0.68f, 0.52f, 0.74f, 0.45f, 0.62f, 0.58f)
        widths.forEachIndexed { idx, w ->
            val fromMe = idx % 2 == 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (fromMe) Arrangement.End else Arrangement.Start
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(w)
                        .height(if (idx == 2) 66.dp else 44.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (fromMe) 18.dp else 6.dp,
                                bottomEnd = if (fromMe) 6.dp else 18.dp
                            )
                        )
                        .background(brush)
                )
            }
        }
    }
}
