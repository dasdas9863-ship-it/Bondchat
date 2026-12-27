package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.LocalAppSettings
import com.example.core.SampleSeedData
import com.example.data.model.CompanionListing
import com.example.data.model.RentalHubItem
import com.example.data.model.RentalInquiryItem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
fun RentalAgreementFullScreen(
    item: RentalHubItem,
    tenantName: String,
    alreadySigned: Boolean,
    onBack: () -> Unit,
    onSignAgreement: (agreementId: String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val agreementId = remember(item.id) { "AG-${(item.id.hashCode().let { if (it < 0) -it else it } % 8999) + 1000}" }
    var isSigned by remember(alreadySigned) { mutableStateOf(alreadySigned) }
    var signatureName by remember { mutableStateOf(if (alreadySigned) tenantName else "") }
    val drawnPoints = remember { mutableStateListOf<Offset?>() }
    var showSignDialog by remember { mutableStateOf(false) }
    var showFullTermsDialog by remember { mutableStateOf(false) }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        .testTag("agreement_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Rental Agreement", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "BondChat Lease Agreement #$agreementId\nProperty: ${item.title}\nOwner: ${item.ownerName}\nTenant: $tenantName\nRate: ₹${item.priceInr}${item.priceUnit}\nDeposit: ₹${item.depositInr}"
                                )
                            }
                            runCatching { context.startActivity(Intent.createChooser(share, "Share Agreement")) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Download, contentDescription = "Download or share agreement", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Status Pill
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        color = EmeraldOnline.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.55f), RoundedCornerShape(50))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isSigned) "Digitally Signed ✓ • #$agreementId" else "E-Sign Ready • #$agreementId",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldOnline
                            )
                        }
                    }
                }

                // Lease Card
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("BondChat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC084FC))
                            Text(
                                text = "RESIDENTIAL LEASE AGREEMENT",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = bondTextPrimary()
                            )
                        }
                        HorizontalDivider(color = bondBorderColor())
                        AgreementKeyValRow("Property", item.title)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Owner", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.ownerName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                Icon(Icons.Default.Verified, contentDescription = null, tint = CyanVerified, modifier = Modifier.size(15.dp))
                            }
                        }
                        AgreementKeyValRow("Tenant", tenantName)
                        AgreementKeyValRow("Lease Period", "11 Months (Renewable)")
                        AgreementKeyValRow("Monthly Rent", "₹${item.priceInr}${item.priceUnit}")
                        AgreementKeyValRow("Security Deposit", "₹${item.depositInr} (Refundable)")
                        AgreementKeyValRow("Notice Period", "30 Days")
                        HorizontalDivider(color = bondBorderColor())
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                            Text("No smoking indoors • Quiet hours 10 PM - 7 AM", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                            Text("Utility bills separate • Zero hidden brokerage", style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showFullTermsDialog = true }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("View full 8-page agreement details", style = MaterialTheme.typography.labelLarge, color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Dashed Signature Pad
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(bondSoftSurface(0.04f, 0.88f))
                        .clickable { showSignDialog = true }
                        .testTag("signature_pad_box"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            color = if (signatureName.isNotBlank() || drawnPoints.isNotEmpty()) EmeraldOnline else VioletVibrant.copy(alpha = 0.65f),
                            style = Stroke(
                                width = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx(), 18.dp.toPx())
                        )
                        if (drawnPoints.size > 1) {
                            val path = Path()
                            var started = false
                            drawnPoints.forEach { pt ->
                                if (pt == null) {
                                    started = false
                                } else {
                                    if (!started) {
                                        path.moveTo(pt.x, pt.y)
                                        started = true
                                    } else {
                                        path.lineTo(pt.x, pt.y)
                                    }
                                }
                            }
                            drawPath(path, color = Color(0xFFC084FC), style = Stroke(width = 5f, cap = StrokeCap.Round))
                        }
                    }
                    if (signatureName.isBlank() && drawnPoints.isEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Draw, contentDescription = null, tint = bondAccentText())
                            Text("Tap to add digital signature", style = MaterialTheme.typography.titleSmall, color = bondTextSecondary())
                        }
                    } else if (signatureName.isNotBlank()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(signatureName, fontSize = 26.sp, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, color = Color(0xFFE9D5FF))
                            Text("Tap to re-sign", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                        }
                    }
                }
            }

            BondGlowButton(
                text = if (isSigned) "Agreement Signed ✓" else "Agree & Sign Digitally",
                onClick = {
                    if (!isSigned) {
                        if (signatureName.isBlank() && drawnPoints.isEmpty()) {
                            showSignDialog = true
                        } else {
                            isSigned = true
                            onSignAgreement(agreementId)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("sign_agreement_button")
            )
            Text(
                text = "By signing digitally, you agree to BondChat's verified rental protection & lease terms.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showSignDialog) {
        var tempName by remember { mutableStateOf(signatureName.ifBlank { tenantName }) }
        AlertDialog(
            onDismissRequest = { showSignDialog = false },
            title = { Text("Add Digital Signature") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Type your full legal name or draw below:", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Typed Signature") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF140B26))
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = { drawnPoints.add(null) },
                                    onDrag = { change, _ ->
                                        drawnPoints.add(change.position)
                                    }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val path = Path()
                            var started = false
                            drawnPoints.forEach { pt ->
                                if (pt == null) {
                                    started = false
                                } else {
                                    if (!started) {
                                        path.moveTo(pt.x, pt.y)
                                        started = true
                                    } else {
                                        path.lineTo(pt.x, pt.y)
                                    }
                                }
                            }
                            drawPath(path, color = VioletVibrant, style = Stroke(width = 5f, cap = StrokeCap.Round))
                        }
                        if (drawnPoints.isEmpty()) {
                            Text(
                                "Draw signature here",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        signatureName = tempName.trim().ifBlank { tenantName }
                        showSignDialog = false
                    }
                ) { Text("Apply Signature") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        drawnPoints.clear()
                        showSignDialog = false
                    }
                ) { Text("Clear") }
            }
        )
    }

    if (showFullTermsDialog) {
        AlertDialog(
            onDismissRequest = { showFullTermsDialog = false },
            title = { Text("Full Lease Terms (#$agreementId)") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("1. Security Deposit: ₹${item.depositInr} refunded within 7 working days of handover upon standard inspection.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Rent Payment: Due by the 5th of each month via UPI/Bank through BondChat Wallet protection.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Maintenance: Structural repairs handled by Owner (${item.ownerName}). Minor consumables by Tenant.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Notice Period: Either party must provide 30 days written notice in-app before vacating.", style = MaterialTheme.typography.bodySmall)
                    Text("5. Verification: Both parties hold verified BondChat identities for secure handover.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = { showFullTermsDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AgreementKeyValRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary(), textAlign = TextAlign.End)
    }
}

@Composable
fun RentalInquiriesFullScreen(
    onBack: () -> Unit,
    onOpenChat: (peerUid: String, peerName: String, prefillText: String) -> Unit,
    onScheduleVisitForTitle: (listingTitle: String) -> Unit
) {
    BackHandler { onBack() }
    val allInquiries = remember { SampleSeedData.starterRentalInquiries }
    val filters = listOf("All", "Homes", "Vehicles", "Gear")
    var selectedFilter by remember { mutableStateOf("All") }
    var repliedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val visible = remember(selectedFilter, allInquiries) {
        if (selectedFilter == "All") allInquiries
        else allInquiries.filter { it.category.equals(selectedFilter, true) }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        .testTag("inquiries_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Rental Inquiries", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Surface(color = VioletPrimary, shape = RoundedCornerShape(50)) {
                        Text(
                            text = "${allInquiries.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bondSoftSurface(0.08f, 0.88f))
                        .border(1.dp, bondBorderColor(), CircleShape)
                        .clickable { selectedFilter = "All" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Tune, contentDescription = "Reset filter", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filters) { pill ->
                    BondChoicePill(label = pill, selected = selectedFilter == pill, onClick = { selectedFilter = pill })
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(visible, key = { it.id }) { inq ->
                    val answered = inq.id in repliedIds
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BondAvatar(name = inq.senderName, colorHex = "#6366F1", size = 46.dp, online = true, verified = inq.verified)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(inq.senderName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                        if (inq.verified) {
                                            Icon(Icons.Default.Verified, contentDescription = null, tint = CyanVerified, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(inq.userSince, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(13.dp))
                                        Text("${inq.rating}", style = MaterialTheme.typography.labelSmall, color = bondTextPrimary())
                                    }
                                }
                                Text(inq.timeAgo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Surface(
                                color = bondSoftSurface(0.05f, 0.88f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(VioletPrimary.copy(alpha = 0.25f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (inq.photoResId != null) {
                                            Image(painterResource(inq.photoResId), contentDescription = inq.listingTitle, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                        } else {
                                            Icon(
                                                imageVector = if (inq.category == "Vehicles") Icons.Default.DirectionsCar else Icons.Default.Home,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(inq.listingTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
                                        Text(
                                            text = if (answered) "Replied ✓" else if (inq.status == "PENDING") "Pending response" else "New inquiry",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (answered) EmeraldOnline else AmberGold
                                        )
                                    }
                                }
                            }

                            Text(inq.message, style = MaterialTheme.typography.bodyMedium, color = bondTextPrimary())

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = VioletPrimary.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .border(1.dp, VioletVibrant.copy(alpha = 0.6f), RoundedCornerShape(50))
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            repliedIds = repliedIds + inq.id
                                            onOpenChat(inq.senderUid, inq.senderName, "Yes, ${inq.listingTitle} is available!")
                                        }
                                ) {
                                    Text("Yes, available", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                }
                                Surface(
                                    color = bondSoftSurface(0.06f, 0.88f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onScheduleVisitForTitle(inq.listingTitle) }
                                ) {
                                    Text("Schedule visit", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary(), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                }
                                Surface(
                                    color = bondSoftSurface(0.06f, 0.88f),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            repliedIds = repliedIds + inq.id
                                            onOpenChat(inq.senderUid, inq.senderName, "Hi ${inq.senderName}, happy to help with ${inq.listingTitle}!")
                                        }
                                ) {
                                    Text("Quick Reply", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = bondAccentText(), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleVisitFullScreen(
    item: RentalHubItem,
    onBack: () -> Unit,
    onConfirmVisit: (item: RentalHubItem, slotSummary: String) -> Unit
) {
    BackHandler { onBack() }
    var visitMode by remember { mutableStateOf("In-Person Visit") }
    val dates = remember {
        listOf("Sat" to "19", "Sun" to "20", "Mon" to "21", "Tue" to "22", "Wed" to "23")
    }
    val times = remember { listOf("10:30 AM", "1:00 PM", "4:30 PM", "6:00 PM") }
    var selectedDate by remember { mutableStateOf(dates.first()) }
    var selectedTime by remember { mutableStateOf("4:30 PM") }
    var ownerNote by remember { mutableStateOf("") }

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
                        .testTag("schedule_visit_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Schedule Visit", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "More", tint = bondTextPrimary())
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Compact Property Summary
                BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(68.dp).clip(RoundedCornerShape(14.dp)).background(VioletPrimary.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.photoResId != null) {
                                Image(painterResource(item.photoResId), contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Default.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text("₹${item.priceInr}${item.priceUnit}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondAccentText())
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.ownerName, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
                                if (item.ownerVerified) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = CyanVerified, modifier = Modifier.size(14.dp))
                                }
                                Text("• ${item.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Segmented Visit Mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(bondSoftSurface(0.06f, 0.88f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                        .padding(4.dp)
                ) {
                    listOf("In-Person Visit", "Live Video Tour").forEach { mode ->
                        val active = visitMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) Brush.horizontalGradient(listOf(VioletVibrant, VioletPrimary)) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)))
                                .clickable { visitMode = mode }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (mode == "Live Video Tour") {
                                    Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                Text(mode, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Select Date
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(dates) { day ->
                            val active = selectedDate == day
                            Surface(
                                color = if (active) VioletPrimary.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .width(66.dp)
                                    .border(1.dp, if (active) VioletVibrant else bondBorderColor(), RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { selectedDate = day }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(day.first, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(day.second, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                                }
                            }
                        }
                    }
                }

                // Select Time
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Time", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(times) { slot ->
                            BondChoicePill(label = slot, selected = selectedTime == slot, onClick = { selectedTime = slot })
                        }
                    }
                }

                // Optional Message
                OutlinedTextField(
                    value = ownerNote,
                    onValueChange = { ownerNote = it },
                    placeholder = { Text("Add a message for owner... (optional)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    minLines = 3,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletVibrant,
                        unfocusedBorderColor = bondBorderColor(),
                        focusedContainerColor = bondSoftSurface(0.05f, 0.88f),
                        unfocusedContainerColor = bondSoftSurface(0.04f, 0.88f),
                        focusedTextColor = bondTextPrimary(),
                        unfocusedTextColor = bondTextPrimary()
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Emerald free badge
                Surface(
                    color = EmeraldOnline.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
                        Text("Free visit • No booking fee", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = EmeraldOnline)
                    }
                }
            }

            BondGlowButton(
                text = "Confirm Visit",
                onClick = {
                    val notePart = if (ownerNote.isBlank()) "" else " (${ownerNote.trim()})"
                    onConfirmVisit(item, "$visitMode • ${selectedDate.first} ${selectedDate.second}, $selectedTime$notePart")
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().testTag("confirm_visit_button")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostRentalListingFullScreen(
    settings: LocalAppSettings,
    currentUserId: String,
    currentUserName: String,
    onBack: () -> Unit,
    onSaveDraft: (title: String, category: String, price: String, billing: String, location: String, desc: String) -> Unit,
    onPublishListing: (CompanionListing) -> Unit
) {
    BackHandler { onBack() }

    val categories = remember { listOf("Home & Rooms", "Companion", "Bikes & Cars", "Cameras & Gear", "Party Venues") }
    val billingCycles = remember { listOf("Per Month", "Per Day", "Per Hour", "Per Event") }

    var selectedCategory by remember(settings.draftListingCategory) { mutableStateOf(settings.draftListingCategory.ifBlank { "Home & Rooms" }) }
    var title by remember(settings.draftListingTitle) { mutableStateOf(settings.draftListingTitle) }
    var price by remember(settings.draftListingPrice) { mutableStateOf(settings.draftListingPrice) }
    var billing by remember(settings.draftListingBilling) { mutableStateOf(settings.draftListingBilling.ifBlank { "Per Month" }) }
    var location by remember(settings.draftListingLocation) { mutableStateOf(settings.draftListingLocation) }
    var description by remember(settings.draftListingDesc) { mutableStateOf(settings.draftListingDesc) }
    var showBillingMenu by remember { mutableStateOf(false) }

    val pickedPhotos = remember { mutableStateListOf<Uri>() }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && pickedPhotos.size < 8) {
            pickedPhotos.add(uri)
        }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        .testTag("post_listing_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Post Rental Listing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                TextButton(
                    onClick = { onSaveDraft(title, selectedCategory, price, billing, location, description) },
                    modifier = Modifier.testTag("save_draft_button")
                ) {
                    Text("Draft", color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Category Card
                BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.forEach { cat ->
                                BondChoicePill(label = cat, selected = selectedCategory == cat, onClick = { selectedCategory = cat })
                            }
                        }
                    }
                }

                // Photos Card
                BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Photos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text("Add up to 8", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(VioletPrimary.copy(alpha = 0.22f))
                                        .border(1.dp, VioletVibrant.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                        .clickable {
                                            if (pickedPhotos.size < 8) {
                                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            }
                                        }
                                        .testTag("add_listing_photo_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Add photo", tint = Color.White, modifier = Modifier.size(24.dp))
                                        Text("Add", style = MaterialTheme.typography.labelSmall, color = bondTextPrimary())
                                    }
                                }
                            }
                            items(pickedPhotos.size) { idx ->
                                val uri = pickedPhotos[idx]
                                Box(modifier = Modifier.size(76.dp)) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Selected photo ${idx + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.7f))
                                            .clickable { pickedPhotos.removeAt(idx) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove photo", tint = bondTextPrimary(), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            if (pickedPhotos.size < 8) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(bondSoftSurface(0.04f, 0.88f))
                                            .border(1.dp, bondBorderColor(), RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("+${8 - pickedPhotos.size}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Listing Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("listing_title_input")
                )

                // Price + Billing Cycle
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter(Char::isDigit) },
                        label = { Text("Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).testTag("listing_price_input")
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = billing,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Billing Cycle") },
                            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { showBillingMenu = true }
                        )
                        DropdownMenu(expanded = showBillingMenu, onDismissRequest = { showBillingMenu = false }) {
                            billingCycles.forEach { cycle ->
                                DropdownMenuItem(
                                    text = { Text(cycle) },
                                    onClick = {
                                        billing = cycle
                                        showBillingMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Location
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = bondAccentText()) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("listing_location_input")
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("listing_desc_input")
                )
            }

            BondGlowButton(
                text = "Publish Listing",
                enabled = title.isNotBlank() && price.isNotBlank(),
                onClick = {
                    val parsedPrice = price.toIntOrNull()?.coerceIn(100, 50000) ?: 999
                    val safeDaily = (parsedPrice * 2).coerceIn(500, 250000)
                    val safeCat = if (selectedCategory in setOf("Home & Rooms", "Companion", "Bikes & Cars", "Cameras & Gear", "Party Venues")) selectedCategory else "Event Partner"
                    val newListing = CompanionListing(
                        sellerId = currentUserId,
                        sellerName = currentUserName,
                        title = title.trim(),
                        category = safeCat,
                        city = location.trim().ifBlank { "Agartala" },
                        hourlyRateInr = parsedPrice,
                        dailyRateInr = safeDaily,
                        description = description.trim().ifBlank { "Verified rental listed on BondChat." },
                        services = listOf(billing, "Verified Host"),
                        verified = true,
                        rating = 4.9,
                        active = true
                    )
                    onPublishListing(newListing)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().testTag("publish_listing_button")
            )
        }
    }
}
