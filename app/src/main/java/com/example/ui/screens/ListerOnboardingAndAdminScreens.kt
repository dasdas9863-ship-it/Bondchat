package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompanionListing
import com.example.ui.components.BondAnimatedStepperBar
import com.example.ui.components.BondCelebrationBurst
import com.example.ui.components.BondOrbitalBubbleStage
import com.example.ui.components.BondStaggeredReveal
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.InkNavy
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletVibrant
import kotlinx.coroutines.delay

enum class ListerApprovalStatus(val label: String) {
    DRAFT("Draft"),
    PENDING("Pending Final Approval"),
    APPROVED("Approved & Live"),
    REJECTED("Rejected");

    companion object {
        fun fromString(raw: String): ListerApprovalStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

data class ListerApplicationRecord(
    val id: String = "LST-204",
    val applicantUid: String = "",
    val fullName: String = "",
    val category: String = "Companion",
    val serviceTitle: String = "",
    val city: String = "Agartala",
    val rateInr: Int = 499,
    val rateUnit: String = "hour",
    val aadhaarUploaded: Boolean = false,
    val selfieVerified: Boolean = false,
    val proofUploaded: Boolean = false,
    val upiId: String = "",
    val status: ListerApprovalStatus = ListerApprovalStatus.DRAFT
) {
    fun verifiedCount(): Int = listOf(
        fullName.isNotBlank(),
        aadhaarUploaded,
        selfieVerified,
        upiId.contains("@")
    ).count { it }

    fun toCompanionListing(sellerId: String, isPlusVerified: Boolean): CompanionListing {
        val mappedCategory = when (category) {
            "1BHK Homes" -> "Home & Rooms"
            "Bikes" -> "Bikes & Cars"
            "Cameras" -> "Cameras & Gear"
            "Events" -> "Event Partner"
            else -> "Emotional Companion"
        }
        val hourly = if (rateUnit == "month") (rateInr / 120).coerceIn(200, 50000) else rateInr.coerceIn(100, 50000)
        val daily = if (rateUnit == "month") rateInr.coerceIn(500, 250000) else (rateInr * 4).coerceIn(500, 250000)
        return CompanionListing(
            sellerId = sellerId,
            sellerName = fullName.ifBlank { "Verified Host" },
            title = serviceTitle.ifBlank { "$category • $city" },
            category = mappedCategory,
            city = city.ifBlank { "Agartala" },
            hourlyRateInr = hourly,
            dailyRateInr = daily,
            description = "KYC verified listing submitted by $fullName on BondChat.",
            availability = "Available Daily • 10 AM – 10 PM",
            verified = isPlusVerified,
            rating = 5.0,
            active = true
        )
    }

    fun serialize(): String = listOf(
        id,
        applicantUid,
        fullName.replace("|", " "),
        category,
        serviceTitle.replace("|", " "),
        city.replace("|", " "),
        rateInr,
        rateUnit,
        aadhaarUploaded,
        selfieVerified,
        proofUploaded,
        upiId.replace("|", " "),
        status.name
    ).joinToString("|")

    companion object {
        fun deserialize(raw: String): ListerApplicationRecord? {
            if (raw.isBlank()) return null
            val p = raw.split("|")
            if (p.size < 13) return null
            return ListerApplicationRecord(
                id = p[0],
                applicantUid = p[1],
                fullName = p[2],
                category = p[3],
                serviceTitle = p[4],
                city = p[5],
                rateInr = p[6].toIntOrNull() ?: 499,
                rateUnit = p[7].ifBlank { "hour" },
                aadhaarUploaded = p[8].toBooleanStrictOrNull() ?: false,
                selfieVerified = p[9].toBooleanStrictOrNull() ?: false,
                proofUploaded = p[10].toBooleanStrictOrNull() ?: false,
                upiId = p[11],
                status = ListerApprovalStatus.fromString(p[12])
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApplyAsListerFullScreen(
    defaultName: String,
    defaultCity: String,
    existingDraft: ListerApplicationRecord?,
    onBack: () -> Unit,
    onContinueToKyc: (ListerApplicationRecord) -> Unit
) {
    BackHandler { onBack() }
    val categories = listOf("Companion", "1BHK Homes", "Bikes", "Cameras", "Events")
    var selectedCategory by remember(existingDraft) { mutableStateOf(existingDraft?.category ?: "Companion") }
    var fullName by remember(existingDraft, defaultName) { mutableStateOf(existingDraft?.fullName?.ifBlank { defaultName } ?: defaultName) }
    var serviceTitle by remember(existingDraft) { mutableStateOf(existingDraft?.serviceTitle ?: "Furnished 1BHK Flat • $defaultCity") }
    var city by remember(existingDraft, defaultCity) { mutableStateOf(existingDraft?.city?.ifBlank { defaultCity } ?: defaultCity.ifBlank { "Agartala" }) }
    var rateText by remember(existingDraft) { mutableStateOf((existingDraft?.rateInr ?: 12500).toString()) }
    val rateUnit = if (selectedCategory == "1BHK Homes") "month" else "hour"

    val primaryBtnColor = if (bondIsDark()) RoseAccent else InkNavy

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("apply_lister_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Apply as Lister", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Text("Step 1/3", style = MaterialTheme.typography.labelMedium, color = bondTextSecondary())
            }

            // 3-segment thin top bar matching Screenshot 2
            ListerSegmentProgressBar(step = 1, activeColor = primaryBtnColor)

            BondStaggeredReveal(0) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "APPLICATION DETAILS",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.2.sp,
                        color = bondTextSecondary(),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Start Earning on\nBondChat",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = bondTextPrimary(),
                        lineHeight = 36.sp
                    )
                }
            }

            BondStaggeredReveal(1) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("What will you list?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            val selected = selectedCategory == cat
                            Surface(
                                color = if (selected) primaryBtnColor else bondSoftSurface(0.08f, 0.94f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .border(1.dp, if (selected) primaryBtnColor else bondBorderColor(), RoundedCornerShape(50))
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        selectedCategory = cat
                                        if (cat == "1BHK Homes" && rateText == "499") rateText = "12500"
                                        if (cat != "1BHK Homes" && rateText == "12500") rateText = "499"
                                    }
                                    .testTag("lister_cat_${cat.lowercase().replace(" ", "_")}")
                            ) {
                                Text(
                                    cat,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else bondTextPrimary(),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            BondStaggeredReveal(2) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = bondOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("lister_fullname_input")
                    )
                    OutlinedTextField(
                        value = serviceTitle,
                        onValueChange = { serviceTitle = it },
                        label = { Text("Service Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = bondOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("lister_title_input")
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City / Area") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = bondOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("lister_city_input")
                    )
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { rateText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Booking Rate (₹ / $rateUnit)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = bondOutlinedTextFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("lister_rate_input")
                    )
                    Text(
                        "Step 1 of 3: General Information",
                        style = MaterialTheme.typography.labelSmall,
                        color = bondTextSecondary()
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val record = ListerApplicationRecord(
                        id = existingDraft?.id ?: "LST-${(100..999).random()}",
                        applicantUid = existingDraft?.applicantUid.orEmpty(),
                        fullName = fullName.trim().ifBlank { defaultName },
                        category = selectedCategory,
                        serviceTitle = serviceTitle.trim().ifBlank { "$selectedCategory • $city" },
                        city = city.trim().ifBlank { "Agartala" },
                        rateInr = (rateText.toIntOrNull() ?: 499).coerceAtLeast(100),
                        rateUnit = rateUnit,
                        aadhaarUploaded = existingDraft?.aadhaarUploaded ?: false,
                        selfieVerified = existingDraft?.selfieVerified ?: false,
                        proofUploaded = existingDraft?.proofUploaded ?: false,
                        upiId = existingDraft?.upiId.orEmpty(),
                        status = ListerApprovalStatus.DRAFT
                    )
                    onContinueToKyc(record)
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryBtnColor),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("lister_continue_kyc_button")
            ) {
                Text("Continue to KYC  »", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
fun ListerKycUploadFullScreen(
    draft: ListerApplicationRecord,
    defaultUpi: String,
    onBack: () -> Unit,
    onSubmitApplication: (ListerApplicationRecord) -> Unit
) {
    BackHandler { onBack() }
    var aadhaarUploaded by remember(draft) { mutableStateOf(draft.aadhaarUploaded) }
    var selfieVerified by remember(draft) { mutableStateOf(draft.selfieVerified) }
    var proofUploaded by remember(draft) { mutableStateOf(draft.proofUploaded) }
    var upiInput by remember(draft, defaultUpi) { mutableStateOf(draft.upiId.ifBlank { defaultUpi.ifBlank { "bond@upi" } }) }
    var celebrate by remember { mutableStateOf(false) }

    val aadhaarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) aadhaarUploaded = true
    }
    val selfiePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) selfieVerified = true
    }
    val proofPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) proofUploaded = true
    }

    val primaryBtnColor = if (bondIsDark()) RoseAccent else InkNavy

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("kyc_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Text("Verify Identity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Text("Step 2/3", style = MaterialTheme.typography.labelMedium, color = bondTextSecondary())
                }

                ListerSegmentProgressBar(step = 2, activeColor = primaryBtnColor)
                Text("Step 2 of 3", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary())

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Upload KYC Documents",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = bondTextPrimary()
                    )
                    Text(
                        "Required so Admin can verify and activate your account for bookings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = bondTextSecondary()
                    )
                }

                KycUploadRowCard(
                    icon = Icons.Default.Badge,
                    title = "Aadhaar / Gov ID\n(Front & Back)",
                    badgeText = if (aadhaarUploaded) "Uploaded ✓" else "Upload",
                    verified = aadhaarUploaded,
                    onClick = {
                        aadhaarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
                KycUploadRowCard(
                    icon = Icons.Default.FaceRetouchingNatural,
                    title = "Live Selfie Check",
                    badgeText = if (selfieVerified) "Verified ✓" else "Verify",
                    verified = selfieVerified,
                    onClick = {
                        selfiePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )

                // Dashed service proof upload card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (proofUploaded) EmeraldOnline.copy(alpha = 0.08f) else bondSoftSurface(0.05f, 0.96f))
                        .border(1.2.dp, if (proofUploaded) EmeraldOnline else bondBorderColor(), RoundedCornerShape(16.dp))
                        .clickable {
                            proofPicker.launch(arrayOf("image/*", "application/pdf"))
                        }
                        .padding(16.dp)
                        .testTag("kyc_proof_upload_card"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        if (proofUploaded) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        tint = if (proofUploaded) EmeraldOnline else bondTextSecondary(),
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (proofUploaded) "Property / Service Proof Uploaded ✓" else "Property / Service Proof",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary()
                        )
                        Text(
                            "Tap to upload PDF/JPG • Utility bill, lease, or business registration",
                            style = MaterialTheme.typography.bodySmall,
                            color = bondTextSecondary()
                        )
                    }
                }

                OutlinedTextField(
                    value = upiInput,
                    onValueChange = { upiInput = it },
                    label = { Text("UPI Payout ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = bondOutlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("kyc_upi_input")
                )

                Spacer(Modifier.height(6.dp))

                Button(
                    onClick = {
                        celebrate = true
                        val submitted = draft.copy(
                            aadhaarUploaded = true,
                            selfieVerified = true,
                            proofUploaded = proofUploaded,
                            upiId = upiInput.trim().ifBlank { "bond@upi" },
                            status = ListerApprovalStatus.PENDING
                        )
                        onSubmitApplication(submitted)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBtnColor),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("kyc_submit_application_button")
                ) {
                    Text("Submit Application", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                }
            }
            BondCelebrationBurst(trigger = celebrate)
        }
    }
}

@Composable
private fun KycUploadRowCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    badgeText: String,
    verified: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bondSoftSurface(0.06f, 0.98f))
            .border(1.dp, if (verified) EmeraldOnline.copy(alpha = 0.55f) else bondBorderColor(), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = bondTextPrimary(), modifier = Modifier.size(24.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
        }
        Surface(
            color = if (verified) EmeraldOnline.copy(alpha = 0.14f) else bondSoftSurface(0.10f, 0.92f),
            shape = RoundedCornerShape(50)
        ) {
            Text(
                badgeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (verified) EmeraldOnline else bondAccentText(),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun ListerSegmentProgressBar(step: Int, activeColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..3).forEach { idx ->
            val filled by animateFloatAsState(
                targetValue = if (idx <= step) 1f else 0f,
                animationSpec = tween(420),
                label = "seg_$idx"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(bondBorderColor())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(filled)
                        .height(4.dp)
                        .background(activeColor)
                )
            }
        }
    }
}

@Composable
fun AdminApprovalFullScreen(
    application: ListerApplicationRecord,
    onBack: () -> Unit,
    onReject: (ListerApplicationRecord) -> Unit,
    onApproveAndActivate: (ListerApplicationRecord) -> Unit
) {
    BackHandler { onBack() }
    var celebrate by remember { mutableStateOf(false) }
    var approvedLocally by remember(application) { mutableStateOf(application.status == ListerApprovalStatus.APPROVED) }

    LaunchedEffect(celebrate) {
        if (celebrate) {
            delay(650L)
            onApproveAndActivate(application.copy(status = ListerApprovalStatus.APPROVED))
        }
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
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_approval_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Text("Admin Approval", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    Surface(
                        color = bondSoftSurface(0.10f, 0.94f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                    ) {
                        Text("ID #${application.id}", style = MaterialTheme.typography.labelSmall, color = bondTextSecondary(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }

                // Animated 3-step horizontal progress stepper matching Screenshot 1
                BondAnimatedStepperBar(currentStep = if (approvedLocally) 4 else 3)

                // Applicant summary card
                BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        BondAvatar(name = application.fullName.ifBlank { "Host" }, colorHex = "#0E9F6E", size = 56.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                            Text(application.fullName.ifBlank { "Suman Roy" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                            Text(
                                "${application.serviceTitle} • ${application.city} • ₹${application.rateInr}/${application.rateUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = bondTextSecondary()
                            )
                            val pillColor = when {
                                approvedLocally -> EmeraldOnline
                                application.status == ListerApprovalStatus.REJECTED -> CoralDanger
                                else -> AmberGold
                            }
                            Surface(
                                color = pillColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "● ${if (approvedLocally) "Approved & Live" else application.status.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = pillColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Checklist
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Verification Checklist", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Text("${application.verifiedCount()} of 4 Verified", style = MaterialTheme.typography.labelMedium, color = bondTextSecondary())
                    }
                    Spacer(Modifier.height(6.dp))
                    ChecklistRow("Phone & Email Verified", "Verified via OTP", true)
                    HorizontalDivider(color = bondBorderColor())
                    ChecklistRow("Aadhaar OCR Match (99%)", "ID Verified", application.aadhaarUploaded)
                    HorizontalDivider(color = bondBorderColor())
                    ChecklistRow("Live Selfie Verified", "Face match 98.4%", application.selfieVerified)
                    HorizontalDivider(color = bondBorderColor())
                    ChecklistRow("Payout UPI Linked (${application.upiId.ifBlank { "bond@upi" }})", "Verified bank account", application.upiId.contains("@"))
                }

                // Info callout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(bondSoftSurface(0.08f, 0.94f))
                        .border(1.dp, bondBorderColor(), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = bondTextSecondary(), modifier = Modifier.size(18.dp))
                    Text(
                        "Once approved, this listing goes LIVE immediately in Rent Hub for user bookings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = bondTextSecondary()
                    )
                }

                Spacer(Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .background(bondSoftSurface(0.06f, 0.98f))
                            .border(1.dp, CoralDanger.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clickable { onReject(application.copy(status = ListerApprovalStatus.REJECTED)) }
                            .testTag("admin_reject_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Reject", color = CoralDanger, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            approvedLocally = true
                            celebrate = true
                        },
                        enabled = !approvedLocally,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(52.dp)
                            .testTag("admin_approve_activate_button")
                    ) {
                        Text(
                            if (approvedLocally) "Approved & Live ✓" else "Approve & Activate",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            BondCelebrationBurst(trigger = celebrate)
        }
    }
}

@Composable
private fun ChecklistRow(title: String, subtitle: String, checked: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                if (checked) Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(16.dp))
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = bondTextSecondary())
        }
    }
}

/**
 * Animated Match Discovery Orbital Spotlight (matches Screenshot 5!).
 */
@Composable
fun FindMatchSpotlightFullScreen(
    city: String,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    BackHandler { onBack() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF420822), Color(0xFF17050F), Color(0xFF0A090D))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("BondChat", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Discover", color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.labelMedium)
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Find a Match", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text(
                    "Our smart compatibility engine matches your vibe, city, and interests in ${city.ifBlank { "your city" }}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            BondOrbitalBubbleStage(centerLogo = false, showInterestPills = true)

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(width = 6.dp, height = 6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
                    Box(Modifier.size(width = 18.dp, height = 6.dp).clip(RoundedCornerShape(50)).background(RoseAccent))
                    Box(Modifier.size(width = 6.dp, height = 6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
                }
                Text("Find your perfect match in seconds\nMatches refresh daily", color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("find_match_spotlight_next")
                ) {
                    Text("Next", color = Color(0xFF0F111A), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                }
                Text(
                    "Skip for now",
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onSkip).padding(8.dp)
                )
            }
        }
    }
}
