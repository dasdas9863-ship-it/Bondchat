package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import kotlinx.coroutines.delay
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.core.ChatMediaManager
import com.example.core.FirestoreMediaProtocol
import java.io.File
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBgMid
import com.example.ui.theme.MidnightBgTopGlow
import com.example.ui.theme.MidnightCardGlass
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.RoseAccentLight
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletPrimaryDeep
import com.example.ui.theme.VioletVibrant
import com.example.ui.viewmodel.ConciergeUiState
import com.example.ui.viewmodel.LiveVoiceState
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlin.math.abs

@Composable
fun bondIsDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.25f

@Composable
fun bondTextPrimary(): Color = MaterialTheme.colorScheme.onSurface

@Composable
fun bondTextSecondary(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun bondSoftSurface(darkAlpha: Float = 0.08f, lightAlpha: Float = 0.78f): Color =
    if (bondIsDark()) Color.White.copy(alpha = darkAlpha) else MaterialTheme.colorScheme.surface.copy(alpha = lightAlpha)

@Composable
fun bondBorderColor(): Color =
    if (bondIsDark()) MidnightOutline else MaterialTheme.colorScheme.outline

@Composable
fun bondAccentText(): Color =
    if (bondIsDark()) Color.White else Color(0xFF09090B)

@Composable
fun bondOutlinedTextFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = bondTextPrimary(),
    unfocusedTextColor = bondTextPrimary(),
    disabledTextColor = bondTextSecondary().copy(alpha = 0.7f),
    focusedContainerColor = if (bondIsDark()) Color(0xFF141418) else Color.White,
    unfocusedContainerColor = if (bondIsDark()) Color(0xFF111114) else Color(0xFFFAFAFB),
    focusedBorderColor = if (bondIsDark()) Color.White else Color(0xFF09090B),
    unfocusedBorderColor = bondBorderColor(),
    focusedLabelColor = bondTextPrimary(),
    unfocusedLabelColor = bondTextSecondary(),
    focusedPlaceholderColor = bondTextSecondary().copy(alpha = 0.85f),
    unfocusedPlaceholderColor = bondTextSecondary().copy(alpha = 0.80f),
    focusedLeadingIconColor = bondTextPrimary(),
    unfocusedLeadingIconColor = bondTextSecondary(),
    focusedTrailingIconColor = bondTextPrimary(),
    unfocusedTrailingIconColor = bondTextSecondary(),
    cursorColor = if (bondIsDark()) Color.White else Color(0xFF09090B)
)

@Composable
fun BondMediaImage(
    mediaUrl: String,
    contentDescription: String?,
    contentScale: ContentScale = ContentScale.Crop,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isCustomProtocol = mediaUrl.startsWith(FirestoreMediaProtocol.SCHEME_PREFIX) || mediaUrl.startsWith("data:")
    var resolvedFile by remember(mediaUrl) { mutableStateOf<File?>(null) }

    LaunchedEffect(mediaUrl) {
        if (isCustomProtocol) {
            resolvedFile = ChatMediaManager.resolveMediaToLocalFile(context, mediaUrl)
        }
    }

    if (isCustomProtocol) {
        val file = resolvedFile
        if (file != null && file.exists()) {
            AsyncImage(
                model = file,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        } else {
            Box(
                modifier = modifier.background(bondSoftSurface()),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = bondAccentText(),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    } else {
        AsyncImage(
            model = mediaUrl,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun BondAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = bondIsDark()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) MidnightBg else Color.White)
    ) {
        if (isDark) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c1 = Offset(size.width * 0.5f, size.height * 0.08f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.045f), Color.Transparent),
                        center = c1,
                        radius = size.width * 0.90f
                    ),
                    center = c1,
                    radius = size.width * 0.90f
                )
            }
        }
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}

@Composable
fun BondGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    glowAlpha: Float = 0.08f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = bondIsDark()
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceColor = if (isDark) Color(0xFF141418) else Color.White
    val borderColor = if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7)
    Box(
        modifier = modifier
            .clip(shape)
            .background(surfaceColor)
            .border(1.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            content()
        }
    }
}

@Composable
fun BondGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    val isDark = bondIsDark()
    val shape = RoundedCornerShape(50)
    val bgColor = when {
        !enabled && isDark -> Color(0xFF27272A)
        !enabled -> Color(0xFFE4E4E7)
        isDark -> Color.White
        else -> Color(0xFF09090B)
    }
    val fgColor = when {
        !enabled && isDark -> Color(0xFF71717A)
        !enabled -> Color(0xFFA1A1AA)
        isDark -> Color(0xFF09090B)
        else -> Color.White
    }
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = fgColor, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = fgColor
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(trailingIcon, contentDescription = null, tint = fgColor, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun BondChatLogoMark(modifier: Modifier = Modifier, size: Dp = 74.dp) {
    val isDark = bondIsDark()
    val strokeColor = if (isDark) Color.White else Color(0xFF09090B)
    val secondaryColor = if (isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val gradient = Brush.linearGradient(colors = listOf(strokeColor, secondaryColor))
        val bubble = Path().apply {
            moveTo(w * 0.22f, h * 0.72f)
            cubicTo(w * 0.10f, h * 0.60f, w * 0.10f, h * 0.34f, w * 0.26f, h * 0.24f)
            cubicTo(w * 0.36f, h * 0.18f, w * 0.44f, h * 0.18f, w * 0.48f, h * 0.20f)
            moveTo(w * 0.78f, h * 0.56f)
            cubicTo(w * 0.74f, h * 0.74f, w * 0.54f, h * 0.84f, w * 0.34f, h * 0.78f)
            lineTo(w * 0.16f, h * 0.86f)
            lineTo(w * 0.22f, h * 0.72f)
        }
        drawPath(path = bubble, brush = gradient, style = stroke)

        val heart = Path().apply {
            val cx = w * 0.66f
            val cy = h * 0.34f
            val s = w * 0.20f
            moveTo(cx, cy + s * 0.62f)
            cubicTo(cx - s * 1.15f, cy - s * 0.05f, cx - s * 0.75f, cy - s * 0.95f, cx, cy - s * 0.35f)
            cubicTo(cx + s * 0.75f, cy - s * 0.95f, cx + s * 1.15f, cy - s * 0.05f, cx, cy + s * 0.62f)
            close()
        }
        drawPath(
            path = heart,
            color = RoseAccent,
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

data class FloatingNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun BondFloatingNavBar(
    items: List<FloatingNavItem>,
    currentRoute: String,
    onSelect: (String) -> Unit,
    visible: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
            initialOffsetY = { it + 48 }
        ) + fadeIn(animationSpec = tween(180)),
        exit = slideOutVertically(
            animationSpec = tween(220),
            targetOffsetY = { it + 48 }
        ) + fadeOut(animationSpec = tween(150)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 12.dp, end = 12.dp, bottom = 4.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            val barShape = RoundedCornerShape(30.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = barShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.55f else 0.14f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.65f else 0.18f)
                    )
                    .clip(barShape)
                    .background(
                        if (isDark) Color(0xF0121216) else Color(0xF5FFFFFF)
                    )
                    .border(
                        1.dp,
                        if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7),
                        barShape
                    )
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    val itemShape = RoundedCornerShape(22.dp)
                    val activeBg = if (isDark) Color.White else Color(0xFF09090B)
                    val activeFg = if (isDark) Color(0xFF09090B) else Color.White
                    val inactiveFg = if (isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(itemShape)
                            .then(
                                if (selected) {
                                    Modifier.background(activeBg)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelect(item.route) }
                            .padding(vertical = 6.dp, horizontal = 2.dp)
                            .testTag("nav_${item.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = if (selected) activeFg else inactiveFg,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) activeFg else inactiveFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun BondAvatar(
    name: String,
    colorHex: String = "#7C3AED",
    photoUrl: String = "",
    size: Dp = 50.dp,
    online: Boolean = false,
    verified: Boolean = false
) {
    val bgColor = remember(colorHex) {
        try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (_: Exception) {
            VioletPrimary
        }
    }
    val initials = name.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifBlank { "B" }

    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(bgColor, bgColor.copy(alpha = 0.65f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (photoUrl.isNotBlank()) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "$name avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (online) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(EmeraldOnline)
            )
        } else if (verified) {
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Verified",
                tint = bondAccentText(),
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            )
        }
    }
}

@Composable
fun rememberQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
    val moduleDark = Color(0xFF1E0D3D).toArgb()
    val moduleWhite = Color.White.toArgb()
    return remember(content, sizePx) {
        runCatching {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
                EncodeHintType.MARGIN to 1
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val pixels = IntArray(sizePx * sizePx)
            for (y in 0 until sizePx) {
                val offset = y * sizePx
                for (x in 0 until sizePx) {
                    pixels[offset + x] = if (matrix.get(x, y)) moduleDark else moduleWhite
                }
            }
            bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            bmp
        }.getOrNull()
    }
}

@Composable
fun BondQrCodeCard(
    userId: String,
    displayName: String,
    onCopySuccess: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val inviteCode = "bondchat://add/$userId"

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$displayName's BondChat QR",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Friends scan or enter your Bond ID to connect privately",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            val qrBitmap = rememberQrBitmap(content = inviteCode, sizePx = 512)
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.size(180.dp)
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Scannable BondChat QR code for $displayName",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(12.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        clipboard.setText(AnnotatedString(userId))
                        onCopySuccess()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = userId,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Bond ID", tint = bondAccentText(), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun LiveVoiceCallPanel(
    personaName: String,
    state: LiveVoiceState,
    onStartVoice: (String) -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onEndCall: () -> Unit,
    onMinimizeToChat: () -> Unit = onEndCall
) {
    BackHandler { onEndCall() }
    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartVoice(personaName)
        }
    }

    var elapsedSeconds by remember(state is LiveVoiceState.Active) { mutableIntStateOf(0) }
    LaunchedEffect(state) {
        if (state is LiveVoiceState.Active) {
            while (true) {
                delay(1000L)
                elapsedSeconds += 1
            }
        } else {
            elapsedSeconds = 0
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val wavePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val formattedTime = remember(elapsedSeconds) {
        val m = elapsedSeconds / 60
        val s = elapsedSeconds % 60
        "%02d:%02d".format(m, s)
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
            // Top bar: Minimize / E2EE pill / More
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
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize call", tint = bondTextPrimary())
                }

                Surface(
                    color = bondSoftSurface(),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "End-to-End Encrypted",
                            style = MaterialTheme.typography.labelSmall,
                            color = bondTextPrimary()
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSpeaker),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "Audio options", tint = bondTextPrimary())
                }
            }

            // Concentric Pulsing Rings + Avatar + Caller Info + Equalizer Waveform
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(230.dp)) {
                    listOf(220.dp to 0.14f, 184.dp to 0.24f, 150.dp to 0.42f).forEach { (ringSize, alpha) ->
                        Box(
                            modifier = Modifier
                                .size(ringSize)
                                .scale(if (state is LiveVoiceState.Active) pulseScale else 1f)
                                .clip(CircleShape)
                                .border(2.dp, VioletVibrant.copy(alpha = alpha), CircleShape)
                        )
                    }
                    BondAvatar(
                        name = personaName,
                        size = 116.dp,
                        online = state is LiveVoiceState.Active
                    )
                }

                Text(
                    text = personaName,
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
                                    is LiveVoiceState.Active -> EmeraldOnline
                                    LiveVoiceState.Connecting -> RoseAccent
                                    is LiveVoiceState.Error -> CoralDanger
                                    LiveVoiceState.Idle -> VioletVibrant
                                }
                            )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (state) {
                            LiveVoiceState.Idle -> "Ready for Encrypted Audio Call"
                            LiveVoiceState.Connecting -> "Connecting encrypted stream..."
                            is LiveVoiceState.Active -> if (state.muted) "Muted • $formattedTime" else "Audio Call • $formattedTime"
                            is LiveVoiceState.Error -> state.message
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = bondTextSecondary()
                    )
                }

                // Live Audio Waveform Visualizer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val baseHeights = listOf(8, 14, 24, 18, 36, 44, 28, 48, 32, 20, 40, 46, 26, 36, 18, 22, 12, 8)
                    baseHeights.forEachIndexed { idx, base ->
                        val factor = if (state is LiveVoiceState.Active && !state.muted) {
                            0.45f + 0.55f * abs(kotlin.math.sin(wavePhase + idx * 0.55f)).toFloat()
                        } else {
                            0.35f
                        }
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height((base * factor).dp.coerceAtLeast(6.dp))
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFFD8B4FE), VioletPrimary))
                                )
                        )
                    }
                }

                if (state is LiveVoiceState.Idle || state is LiveVoiceState.Error) {
                    BondGlowButton(
                        text = if (state is LiveVoiceState.Error) "Retry Audio Call" else "Start Encrypted Audio Call",
                        leadingIcon = Icons.Default.Call,
                        onClick = {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) {
                                onStartVoice(personaName)
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.82f)
                            .testTag("start_voice_call_button")
                    )
                } else if (state is LiveVoiceState.Connecting) {
                    CircularProgressIndicator(color = bondAccentText())
                }
            }

            // Bottom Frosted Dock: Mute / Speaker / Chat / End Call
            BondGlassCard(
                cornerRadius = 32.dp,
                glowAlpha = 0.35f,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isMuted = (state as? LiveVoiceState.Active)?.muted == true
                    val isSpeaker = (state as? LiveVoiceState.Active)?.speakerOn == true

                    CallDockButton(
                        icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        label = "Mute",
                        active = isMuted,
                        containerColor = if (isMuted) RoseAccent else bondSoftSurface(0.12f, 0.9f),
                        iconTint = if (isMuted) Color.White else bondTextPrimary(),
                        onClick = onToggleMute
                    )
                    CallDockButton(
                        icon = Icons.Default.VolumeUp,
                        label = "Speaker",
                        active = isSpeaker,
                        containerColor = if (isSpeaker) VioletPrimary else bondSoftSurface(0.12f, 0.9f),
                        iconTint = if (isSpeaker) Color.White else bondTextPrimary(),
                        onClick = onToggleSpeaker
                    )
                    CallDockButton(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        label = "Chat",
                        active = false,
                        containerColor = bondSoftSurface(0.12f, 0.9f),
                        iconTint = bondTextPrimary(),
                        onClick = onMinimizeToChat
                    )
                    CallDockButton(
                        icon = Icons.Default.CallEnd,
                        label = "End Call",
                        active = true,
                        containerColor = CoralDanger,
                        iconTint = Color.White,
                        onClick = onEndCall,
                        modifier = Modifier.testTag("end_voice_call_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun CallDockButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White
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
                .border(1.dp, if (active) Color.Transparent else bondBorderColor(), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = bondTextSecondary()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConciergeGroundedSheet(
    defaultCity: String,
    state: ConciergeUiState,
    onFindDateSpots: (String, String) -> Unit,
    onExploreEvents: (String, String) -> Unit,
    onShareSpotToChat: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf("MAPS") } // "MAPS" or "SEARCH"
    var city by remember(defaultCity) { mutableStateOf(defaultCity.ifBlank { "Mumbai" }) }
    var query by remember { mutableStateOf("cozy rooftop cafes & live acoustic music") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("BondChat Date & Event Concierge", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == "MAPS",
                onClick = { mode = "MAPS" },
                label = { Text("Date Spots (Maps)") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            FilterChip(
                selected = mode == "SEARCH",
                onClick = { mode = "SEARCH" },
                label = { Text("Live Events (Search)") },
                leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Mumbai", "Bengaluru", "Delhi", "Pune", "Hyderabad").forEach { c ->
                FilterChip(selected = city == c, onClick = { city = c }, label = { Text(c) })
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(if (mode == "MAPS") "What kind of date spot?" else "What events to search?") },
            trailingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (mode == "MAPS") onFindDateSpots(city, query) else onExploreEvents(city, query)
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("concierge_search_button")
        ) {
            Text(if (mode == "MAPS") "Find Spots with Google Maps" else "Search Live Events")
        }

        when (state) {
            ConciergeUiState.Idle -> {
                Text(
                    text = "Discover real places in $city grounded by Google Maps, or weekend concerts & shows grounded by Google Search.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ConciergeUiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ConciergeUiState.Streaming -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(state.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                }
            }
            is ConciergeUiState.Success -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(state.result.text, style = MaterialTheme.typography.bodyMedium)

                        if (state.result.sources.isNotEmpty()) {
                            val hasMaps = state.result.sources.any { it.sourceType == "MAPS" }
                            Text(
                                text = if (hasMaps) "Google Maps" else "Google Search Sources",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                state.result.sources.forEach { src ->
                                    AssistChip(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.uri)))
                                            }
                                        },
                                        label = { Text(src.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        leadingIcon = {
                                            Icon(
                                                if (src.sourceType == "MAPS") Icons.Default.LocationOn else Icons.Default.OpenInNew,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        if (onShareSpotToChat != null) {
                            Button(
                                onClick = { onShareSpotToChat(state.result.text.take(360)) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseAccent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Share Plan in Chat")
                            }
                        }
                    }
                }
            }
            is ConciergeUiState.Error -> {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
