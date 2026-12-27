package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

private data class TrustedContactUi(
    val id: String,
    val name: String,
    val subtitle: String,
    val relation: String,
    val alertsOn: Boolean
)

@Composable
fun TrustedContactsFullScreen(
    contactEntries: Set<String>,
    onBack: () -> Unit,
    onSaveEntries: (Set<String>) -> Unit,
    onSendTestAlert: () -> Unit
) {
    BackHandler { onBack() }

    val contacts = remember(contactEntries) {
        contactEntries.mapNotNull { line ->
            val p = line.split("|")
            if (p.size >= 5) TrustedContactUi(p[0], p[1], p[2], p[3], p[4].toBooleanStrictOrNull() ?: true) else null
        }.sortedBy { it.id }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<TrustedContactUi?>(null) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showTestAlertDialog by remember { mutableStateOf(false) }

    fun persist(list: List<TrustedContactUi>) {
        onSaveEntries(list.map { "${it.id}|${it.name}|${it.subtitle}|${it.relation}|${it.alertsOn}" }.toSet())
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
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
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("trusted_contacts_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Trusted Contacts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { showInfoDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Info, contentDescription = "Safety info", tint = bondAccentText())
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Emergency Safety Circle Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = CoralDanger.copy(alpha = 0.35f))
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF450A1F), Color(0xFF280A2D))))
                        .border(1.dp, CoralDanger.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CoralDanger.copy(alpha = 0.18f))
                                .border(1.dp, CoralDanger.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Emergency Safety Circle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text(
                                "Up to 5 contacts get your live location instantly when SOS is tapped.",
                                style = MaterialTheme.typography.bodySmall,
                                color = bondTextSecondary()
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Your Circle (${contacts.size}/5)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }

                contacts.forEachIndexed { idx, person ->
                    val initials = person.name.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")
                    BondGlassCard(
                        cornerRadius = 20.dp,
                        onClick = { editingContact = person },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(bondSoftSurface(0.12f, 0.88f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initials.ifBlank { "?" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(person.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text(person.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (idx == 0 && person.alertsOn) {
                                Surface(
                                    color = EmeraldOnline.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(50))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(Modifier.size(7.dp).clip(CircleShape).background(EmeraldOnline))
                                        Text("Active", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldOnline)
                                    }
                                }
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = if (person.alertsOn) "Alerts active" else "Alerts paused",
                                    tint = if (person.alertsOn) EmeraldOnline else Color.White.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Tap any contact to edit permissions or set SOS alert preferences.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                )
            }

            BondGlowButton(
                text = "Add Trusted Contact",
                leadingIcon = Icons.Default.AddCircleOutline,
                enabled = contacts.size < 5,
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("add_trusted_contact_button")
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CoralDanger.copy(alpha = 0.14f))
                    .border(1.dp, CoralDanger.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .clickable { showTestAlertDialog = true }
                    .testTag("send_test_sos_alert_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Sensors, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(18.dp))
                    Text("Send Test Alert", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = CoralDanger)
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("+91 ") }
        var relation by remember { mutableStateOf("Friend") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Trusted Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true)
                    OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Relationship") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        val added = TrustedContactUi(
                            id = "tc_${System.currentTimeMillis()}",
                            name = name.trim(),
                            subtitle = "$relation • Live Alerts ON",
                            relation = relation.trim().ifBlank { "Friend" },
                            alertsOn = true
                        )
                        persist(contacts + added)
                        showAddDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    editingContact?.let { target ->
        var alertsEnabled by remember(target.id) { mutableStateOf(target.alertsOn) }
        AlertDialog(
            onDismissRequest = { editingContact = null },
            title = { Text(target.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(target.subtitle, style = MaterialTheme.typography.bodySmall)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Receive Live SOS Alerts")
                        Switch(checked = alertsEnabled, onCheckedChange = { alertsEnabled = it })
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        persist(contacts.map { if (it.id == target.id) it.copy(alertsOn = alertsEnabled) else it })
                        editingContact = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        persist(contacts.filterNot { it.id == target.id })
                        editingContact = null
                    }
                ) { Text("Remove", color = CoralDanger) }
            }
        )
    }

    if (showTestAlertDialog) {
        AlertDialog(
            onDismissRequest = { showTestAlertDialog = false },
            title = { Text("Send Test Safety Alert?") },
            text = { Text("This notifies your ${contacts.count { it.alertsOn }} active circle contacts with a test ping confirming SOS alerts are working.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showTestAlertDialog = false
                        onSendTestAlert()
                    }
                ) { Text("Send Test", color = CoralDanger) }
            },
            dismissButton = {
                TextButton(onClick = { showTestAlertDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("How Emergency Circle Works") },
            text = { Text("Whenever you trigger SOS during a meetup or ride, BondChat shares your live location link and timestamp with up to 5 trusted contacts instantly.") },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) { Text("Got it") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountRemovalFullScreen(
    isCurrentlyDeactivated: Boolean,
    onBack: () -> Unit,
    onToggleDeactivate: (Boolean) -> Unit,
    onRequestPermanentDelete: (reason: String) -> Unit
) {
    BackHandler { onBack() }
    var selectedMode by remember { mutableStateOf("DEACTIVATE") } // DEACTIVATE or DELETE
    val reasons = remember { listOf("Taking a break", "Privacy concerns", "Found a match", "Too many notifications") }
    var selectedReason by remember { mutableStateOf("") }
    var showConfirmDelete by remember { mutableStateOf(false) }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("account_removal_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Account Removal", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())

                // Warning Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CoralDanger.copy(alpha = 0.14f))
                        .border(1.dp, CoralDanger.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(22.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("We're sorry to see you go", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text(
                                "You can temporarily hide your profile instead of permanently deleting your chats and matches.",
                                style = MaterialTheme.typography.bodySmall,
                                color = bondTextSecondary()
                            )
                        }
                    }
                }

                // Temporarily Deactivate Card
                val deactSelected = selectedMode == "DEACTIVATE"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (deactSelected) VioletPrimary.copy(alpha = 0.25f) else bondSoftSurface(0.05f, 0.88f))
                        .border(if (deactSelected) 1.5.dp else 1.dp, if (deactSelected) VioletVibrant else bondBorderColor(), RoundedCornerShape(22.dp))
                        .clickable { selectedMode = "DEACTIVATE" }
                        .padding(18.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Temporarily Deactivate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text("Hide profile, keep all chats & bookings safe", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                            Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = if (isCurrentlyDeactivated) "Currently Hidden" else "Recommended",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bondTextPrimary(),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        RemovalRadioCircle(selected = deactSelected, activeColor = VioletVibrant)
                    }
                }

                // Permanently Delete Card
                val delSelected = selectedMode == "DELETE"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (delSelected) CoralDanger.copy(alpha = 0.18f) else bondSoftSurface(0.04f, 0.88f))
                        .border(if (delSelected) 1.5.dp else 1.dp, CoralDanger.copy(alpha = if (delSelected) 0.9f else 0.4f), RoundedCornerShape(22.dp))
                        .clickable { selectedMode = "DELETE" }
                        .padding(18.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Permanently Delete", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text("Erase all data, matches & listings forever", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        }
                        RemovalRadioCircle(selected = delSelected, activeColor = CoralDanger)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Reason (optional)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        reasons.forEach { reason ->
                            BondChoicePill(
                                label = reason,
                                selected = selectedReason == reason,
                                onClick = { selectedReason = if (selectedReason == reason) "" else reason }
                            )
                        }
                    }
                }
            }

            BondGlowButton(
                text = "Keep My Account",
                onClick = {
                    if (isCurrentlyDeactivated) onToggleDeactivate(false)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().testTag("keep_account_button")
            )

            Text(
                text = if (selectedMode == "DEACTIVATE") "Deactivate Temporarily" else "Continue to Delete",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = CoralDanger,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        if (selectedMode == "DEACTIVATE") {
                            onToggleDeactivate(true)
                            onBack()
                        } else {
                            showConfirmDelete = true
                        }
                    }
                    .padding(vertical = 10.dp)
                    .testTag("continue_remove_account_button")
            )
        }
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("Confirm Permanent Deletion?") },
            text = { Text("This action cannot be undone. All your messages, matches, and listings will be scheduled for removal.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDelete = false
                        onRequestPermanentDelete(selectedReason)
                    }
                ) { Text("Delete Forever", color = CoralDanger) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
internal fun RemovalRadioCircle(selected: Boolean, activeColor: Color) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .border(2.dp, if (selected) activeColor else Color.White.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(Modifier.size(11.dp).clip(CircleShape).background(activeColor))
        }
    }
}
