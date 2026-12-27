package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.core.LocalAppSettings
import com.example.core.SampleSeedData
import com.example.data.model.StatusStory
import com.example.data.model.StatusViewerItem
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
fun StatusPrivacyFullScreen(
    settings: LocalAppSettings,
    onBack: () -> Unit,
    onOpenCloseFriends: () -> Unit,
    onSavePrivacy: (
        mode: String,
        excludedIds: Set<String>,
        onlyIds: Set<String>,
        allowReplies: Boolean,
        screenshotProtection: Boolean,
        mutedIds: Set<String>
    ) -> Unit
) {
    BackHandler { onBack() }

    val contacts = remember { SampleSeedData.starterMatchProfiles }
    var selectedMode by remember(settings.statusPrivacyMode) { mutableStateOf(settings.statusPrivacyMode) }
    var excludedIds by remember(settings.statusExcludedIds) { mutableStateOf(settings.statusExcludedIds) }
    var onlyIds by remember(settings.statusOnlyIds) { mutableStateOf(settings.statusOnlyIds) }
    var allowReplies by remember(settings.statusAllowReplies) { mutableStateOf(settings.statusAllowReplies) }
    var screenshotProt by remember(settings.statusScreenshotProtection) { mutableStateOf(settings.statusScreenshotProtection) }
    var mutedIds by remember(settings.mutedStatusUserIds) { mutableStateOf(settings.mutedStatusUserIds) }

    var pickerType by remember { mutableStateOf<String?>(null) } // "EXCEPT" or "ONLY"
    var showMutedDialog by remember { mutableStateOf(false) }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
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
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("status_privacy_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Status Privacy", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Spacer(Modifier.size(48.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "WHO CAN SEE MY STATUS UPDATES",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        PrivacyRadioRow(
                            title = "All Friends",
                            subtitle = null,
                            selected = selectedMode == "PUBLIC",
                            onClick = { selectedMode = "PUBLIC" }
                        )
                        HorizontalDivider(color = bondBorderColor(), modifier = Modifier.padding(horizontal = 16.dp))
                        PrivacyRadioRow(
                            title = "My Friends Except...",
                            subtitle = if (excludedIds.isNotEmpty()) "${excludedIds.size} excluded • Tap to edit" else "Exclude specific contacts",
                            selected = selectedMode == "EXCEPT",
                            onClick = {
                                selectedMode = "EXCEPT"
                                pickerType = "EXCEPT"
                            }
                        )
                        HorizontalDivider(color = bondBorderColor(), modifier = Modifier.padding(horizontal = 16.dp))
                        PrivacyRadioRow(
                            title = "Only Share With...",
                            subtitle = if (onlyIds.isNotEmpty()) "${onlyIds.size} selected • Tap to edit" else "Choose selected friends",
                            selected = selectedMode == "ONLY",
                            onClick = {
                                selectedMode = "ONLY"
                                pickerType = "ONLY"
                            }
                        )
                        HorizontalDivider(color = bondBorderColor(), modifier = Modifier.padding(horizontal = 16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (selectedMode == "CLOSE") bondSoftSurface(0.06f, 0.88f) else Color.Transparent)
                                .clickable { selectedMode = "CLOSE" }
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                                .testTag("privacy_close_friends_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadioCircle(selected = selectedMode == "CLOSE")
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldOnline.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Close Friends Only", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text(
                                    text = "${settings.closeFriendIds.size.coerceAtLeast(3)} selected • Manage list",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldOnline,
                                    modifier = Modifier.clickable(onClick = onOpenCloseFriends)
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Manage close friends",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable(onClick = onOpenCloseFriends)
                            )
                        }
                    }
                }

                // Toggles Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Color(0xFFC084FC), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Allow Status Replies", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = bondTextPrimary(), modifier = Modifier.weight(1f))
                            Switch(
                                checked = allowReplies,
                                onCheckedChange = { allowReplies = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldOnline,
                                    uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
                                    uncheckedBorderColor = Color.Transparent
                                )
                            )
                        }
                        HorizontalDivider(color = bondBorderColor())
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFFC084FC), modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Allow Screenshots Protection", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = bondTextPrimary(), modifier = Modifier.weight(1f))
                            Switch(
                                checked = screenshotProt,
                                onCheckedChange = { screenshotProt = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = VioletPrimary,
                                    uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
                                    uncheckedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }
                }

                // Muted Statuses Row
                BondGlassCard(
                    cornerRadius = 20.dp,
                    onClick = { showMutedDialog = true },
                    modifier = Modifier.fillMaxWidth().testTag("muted_statuses_row")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.VolumeOff, contentDescription = null, tint = Color(0xFFC084FC), modifier = Modifier.size(20.dp))
                            Text("Muted Statuses (${mutedIds.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            BondGlowButton(
                text = "Save Privacy",
                onClick = {
                    onSavePrivacy(selectedMode, excludedIds, onlyIds, allowReplies, screenshotProt, mutedIds)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().testTag("save_status_privacy_button")
            )
        }
    }

    if (pickerType != null) {
        val isExcept = pickerType == "EXCEPT"
        val currentSet = if (isExcept) excludedIds else onlyIds
        AlertDialog(
            onDismissRequest = { pickerType = null },
            title = { Text(if (isExcept) "Hide Status From..." else "Only Share Status With...") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    contacts.forEach { person ->
                        val checked = person.userId in currentSet
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val next = currentSet.toMutableSet().apply {
                                        if (checked) remove(person.userId) else add(person.userId)
                                    }
                                    if (isExcept) excludedIds = next else onlyIds = next
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    val next = currentSet.toMutableSet().apply {
                                        if (it) add(person.userId) else remove(person.userId)
                                    }
                                    if (isExcept) excludedIds = next else onlyIds = next
                                }
                            )
                            Text(person.displayName, color = bondTextPrimary(), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerType = null }) { Text("Done") }
            }
        )
    }

    if (showMutedDialog) {
        AlertDialog(
            onDismissRequest = { showMutedDialog = false },
            title = { Text("Muted Statuses") },
            text = {
                if (mutedIds.isEmpty()) {
                    Text("No friends are muted right now. You can mute any contact's status updates here.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        mutedIds.forEach { uid ->
                            val name = contacts.find { it.userId == uid }?.displayName ?: uid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(name, color = bondTextPrimary())
                                TextButton(onClick = { mutedIds = mutedIds - uid }) {
                                    Text("Unmute", color = bondAccentText())
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMutedDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun PrivacyRadioRow(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) bondSoftSurface(0.06f, 0.88f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioCircle(selected = selected)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RadioCircle(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                color = if (selected) VioletVibrant else Color.White.copy(alpha = 0.35f),
                shape = CircleShape
            )
            .background(if (selected) VioletPrimary.copy(alpha = 0.25f) else Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .shadow(6.dp, CircleShape, ambientColor = VioletVibrant)
                    .clip(CircleShape)
                    .background(VioletVibrant)
            )
        }
    }
}

@Composable
fun StatusViewersFullScreen(
    story: StatusStory,
    onBack: () -> Unit,
    onDeleteStory: (StatusStory) -> Unit = {},
    onOpenViewerChat: (StatusViewerItem) -> Unit = {}
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val viewers = remember { SampleSeedData.starterStatusViewers }
    val reactionsCount = remember(viewers) { viewers.count { it.reactionEmoji.isNotBlank() } }
    val storyColor = remember(story.backgroundHex) {
        runCatching { Color(story.backgroundHex.toColorInt()) }.getOrDefault(VioletPrimary)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Preview Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(Brush.verticalGradient(listOf(storyColor.copy(alpha = 0.85f), Color(0xFF140826))))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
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
                            .background(Color.Black.copy(alpha = 0.35f))
                            .clickable(onClick = onBack)
                            .testTag("status_viewers_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Text(
                        text = "My Status • ${story.content.take(18).ifBlank { "Update" }}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = bondTextPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                    )
                    Spacer(Modifier.size(48.dp))
                }

                // Centered story caption preview
                Text(
                    text = story.content.ifBlank { "24h Status Story" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = bondTextPrimary(),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                )

                // Stats pills
                Row(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = Color.Black.copy(alpha = 0.45f), shape = RoundedCornerShape(50)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = CyanVerified, modifier = Modifier.size(16.dp))
                            Text("${viewers.size} views", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        }
                    }
                    Surface(color = Color.Black.copy(alpha = 0.45f), shape = RoundedCornerShape(50)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = RoseAccent, modifier = Modifier.size(16.dp))
                            Text("$reactionsCount reactions", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        }
                    }
                }
            }

            // Frosted Viewers Sheet
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color(0xFF140B26))
                    .border(1.dp, bondBorderColor(), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Viewed by ${viewers.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(bondSoftSurface(0.08f, 0.88f))
                                .clickable { showDeleteConfirm = true }
                                .testTag("delete_status_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete status", tint = RoseAccent, modifier = Modifier.size(20.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(bondSoftSurface(0.08f, 0.88f))
                                .clickable {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "My BondChat status: ${story.content}")
                                    }
                                    runCatching { context.startActivity(Intent.createChooser(share, "Share Status")) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share status", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(viewers, key = { it.userId }) { viewer ->
                        BondGlassCard(
                            cornerRadius = 18.dp,
                            onClick = { onOpenViewerChat(viewer) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BondAvatar(
                                    name = viewer.displayName,
                                    colorHex = "#7C3AED",
                                    size = 46.dp,
                                    online = viewer.timeAgo == "Just now",
                                    verified = viewer.verified
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(viewer.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                        if (viewer.verified) {
                                            Icon(Icons.Default.Verified, contentDescription = null, tint = CyanVerified, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Text(viewer.timeAgo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (viewer.reactionEmoji.isNotBlank()) {
                                    Surface(
                                        color = bondSoftSurface(0.08f, 0.88f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                    ) {
                                        Text(
                                            text = viewer.reactionEmoji,
                                            fontSize = 16.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Status Update?") },
            text = { Text("This update will be removed from your friends' status feed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteStory(story)
                        onBack()
                    }
                ) { Text("Delete", color = RoseAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
