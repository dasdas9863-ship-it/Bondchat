package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.WalletTransaction
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant

@Composable
fun TaxInvoiceFullScreen(
    tx: WalletTransaction,
    customerName: String,
    onBack: () -> Unit,
    onNotify: (String) -> Unit = {}
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var zoomed by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    val invoiceCode = remember(tx.id) {
        val num = (tx.id.hashCode().let { if (it < 0) -it else it } % 8999) + 1000
        "BC$num"
    }
    val platformFee = remember(tx.amountInr) { (tx.amountInr * 0.05f).toInt().coerceAtLeast(19) }
    val baseAmount = remember(tx.amountInr, platformFee) { (tx.amountInr - platformFee).coerceAtLeast(100) }

    fun shareInvoice() {
        val text = buildString {
            appendLine("BondChat • TAX INVOICE")
            appendLine("Invoice No: BC-2026-${invoiceCode.removePrefix("BC")}")
            appendLine("Booking ID: #$invoiceCode")
            appendLine("Customer: $customerName")
            appendLine("Item: ${tx.title} (${tx.subtitle})")
            appendLine("Base Amount: ₹$baseAmount")
            appendLine("Platform Fee: ₹$platformFee")
            appendLine("Total Paid: ₹${baseAmount + platformFee}")
            appendLine("Status: PAID • UPI")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Share Tax Invoice")) }
    }

    BondAmbientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top PDF Toolbar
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
                        .testTag("invoice_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Receipt_$invoiceCode.pdf",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = bondAccentText(), modifier = Modifier.size(16.dp))
                    }
                    Text("18 Dec 2026 • 240 KB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { shareInvoice() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share invoice", tint = bondTextPrimary(), modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            shareInvoice()
                            onNotify("Ready to print Receipt_$invoiceCode.pdf")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Print, contentDescription = "Print invoice", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Box {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showMoreMenu = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = "More options", tint = bondTextPrimary())
                    }
                    DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Copy Invoice Number") },
                            onClick = {
                                showMoreMenu = false
                                onNotify("Copied BC-2026-${invoiceCode.removePrefix("BC")}")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Reset Zoom") },
                            onClick = {
                                showMoreMenu = false
                                zoomed = false
                            }
                        )
                    }
                }
            }

            // White Paper Invoice Sheet
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = bondTextPrimary(),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .scale(if (zoomed) 1.04f else 1f)
                        .shadow(24.dp, RoundedCornerShape(22.dp), ambientColor = VioletVibrant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(VioletVibrant, VioletPrimary))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("B", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                }
                                Text("BondChat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E1B4B))
                            }
                            Text("TAX INVOICE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, color = Color(0xFF111827))
                        }
                        HorizontalDivider(color = Color(0xFFE5E7EB))

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            InvoiceMetaRow("Invoice Date:", "18 Dec 2026")
                            InvoiceMetaRow("Invoice No:", "BC-2026-${invoiceCode.removePrefix("BC")}")
                            InvoiceMetaRow("Booking ID:", "#$invoiceCode")
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            InvoiceMetaRow("Customer:", customerName)
                            InvoiceMetaRow("Service:", tx.title)
                        }

                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF3F4F6))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Description", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                            Text("Amount", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Service Booking #$invoiceCode", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                            Text(tx.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                            InvoiceAmountRow("Base Amount:", "₹$baseAmount")
                            InvoiceAmountRow("Platform Fee:", "₹$platformFee")
                        }
                        HorizontalDivider(color = Color(0xFFE5E7EB))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Paid:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFF111827))
                            Text("₹${baseAmount + platformFee}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color(0xFF111827))
                        }
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Surface(
                                color = EmeraldOnline.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, EmeraldOnline.copy(alpha = 0.45f), RoundedCornerShape(50))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(15.dp))
                                    Text("PAID • UPI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Frosted Toolbar
            BondGlassCard(cornerRadius = 50.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("1 / 1", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        Box(Modifier.width(1.dp).height(18.dp).background(bondBorderColor()))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { zoomed = !zoomed }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Toggle zoom", tint = Color.White, modifier = Modifier.size(18.dp))
                            Text(if (zoomed) "125%" else "100%", style = MaterialTheme.typography.labelLarge, color = bondTextPrimary())
                        }
                    }
                    Surface(
                        color = VioletPrimary,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .shadow(10.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                shareInvoice()
                                onNotify("Receipt_$invoiceCode.pdf saved & ready to share")
                            }
                            .testTag("download_invoice_pdf_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Download PDF", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceMetaRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF4B5563))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
    }
}

@Composable
private fun InvoiceAmountRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF4B5563))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
    }
}

private data class CouponOffer(
    val code: String,
    val headline: String,
    val description: String,
    val validity: String,
    val badge: String? = null
)

@Composable
fun CouponsOffersFullScreen(
    appliedCouponCode: String,
    onBack: () -> Unit,
    onApplyCoupon: (String) -> Unit
) {
    BackHandler { onBack() }
    val coupons = remember {
        listOf(
            CouponOffer("WELCOME100", "₹100 OFF", "on your first Companion or Home booking", "Valid till 31 Dec", "NEW USER"),
            CouponOffer("FIRST50", "50% OFF", "platform fee on bike & car rentals", "Up to ₹150"),
            CouponOffer("PLUS20", "20% OFF", "BondChat Plus Annual Plan", "Limited time")
        )
    }
    var promoInput by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(searchQuery, coupons) {
        if (searchQuery.isBlank()) coupons
        else coupons.filter { it.code.contains(searchQuery, true) || it.description.contains(searchQuery, true) || it.headline.contains(searchQuery, true) }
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
                        .testTag("coupons_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                }
                Text("Coupons & Offers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { showSearch = !showSearch },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search coupons", tint = bondTextPrimary())
                }
            }

            AnimatedVisibility(visible = showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search offers...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Promo Code Input Card
            BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = promoInput,
                        onValueChange = { promoInput = it.uppercase() },
                        placeholder = { Text("Enter promo code...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        leadingIcon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = bondAccentText()) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VioletVibrant,
                            unfocusedBorderColor = bondBorderColor(),
                            focusedTextColor = bondTextPrimary(),
                            unfocusedTextColor = bondTextPrimary()
                        ),
                        modifier = Modifier.weight(1f).testTag("promo_code_input")
                    )
                    Surface(
                        color = VioletPrimary,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .shadow(10.dp, RoundedCornerShape(50), ambientColor = VioletVibrant)
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = promoInput.isNotBlank()) {
                                onApplyCoupon(promoInput)
                                promoInput = ""
                            }
                            .testTag("promo_apply_button")
                    ) {
                        Text(
                            text = "Apply",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = bondTextPrimary(),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                filtered.forEach { offer ->
                    val isApplied = appliedCouponCode.equals(offer.code, ignoreCase = true)
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Vertical dashed perforation divider
                            Canvas(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(vertical = 12.dp)
                            ) {
                                val x = size.width * 0.66f
                                drawLine(
                                    color = Color.White.copy(alpha = 0.22f),
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 3f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(0.65f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = VioletPrimary.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.7f), RoundedCornerShape(50))
                                    ) {
                                        Text(
                                            text = offer.code,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = bondTextPrimary(),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(offer.headline, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                                    Text(offer.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                        Text(offer.validity, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(0.35f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        color = if (isApplied) EmeraldOnline.copy(alpha = 0.25f) else VioletPrimary,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .border(
                                                1.dp,
                                                if (isApplied) EmeraldOnline else VioletVibrant,
                                                RoundedCornerShape(50)
                                            )
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onApplyCoupon(if (isApplied) "" else offer.code) }
                                    ) {
                                        Text(
                                            text = if (isApplied) "Applied ✓" else "Apply",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isApplied) EmeraldOnline else Color.White,
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                        )
                                    }
                                    offer.badge?.let { badge ->
                                        Surface(
                                            color = bondSoftSurface(0.08f, 0.88f),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                                        ) {
                                            Text(
                                                text = badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = bondTextSecondary(),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Best coupon applied automatically at checkout.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun AnalyticsEarningsFullScreen(
    totalEarningsInr: Int,
    onBack: () -> Unit,
    onOpenTopListing: () -> Unit = {}
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val timeframes = listOf("This Month", "This Week", "All Time")
    var selectedTimeframe by remember { mutableStateOf("This Month") }
    var showTimeMenu by remember { mutableStateOf(false) }

    val days = remember { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }
    val values = remember(selectedTimeframe) {
        when (selectedTimeframe) {
            "This Week" -> listOf(1400, 1900, 2600, 2100, 1750, 3200, 1800)
            "All Time" -> listOf(4100, 4800, 5200, 4600, 3900, 6100, 4200)
            else -> listOf(2200, 2900, 4100, 3400, 2500, 4200, 2550)
        }
    }
    var selectedBarIndex by remember { mutableIntStateOf(5) } // Sat highlighted
    val displayEarnings = remember(selectedTimeframe, totalEarningsInr) {
        val base = totalEarningsInr.coerceAtLeast(18450)
        when (selectedTimeframe) {
            "This Week" -> 4200
            "All Time" -> base * 3
            else -> base
        }
    }
    val maxVal = (values.maxOrNull() ?: 5000).toFloat()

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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bondSoftSurface(0.08f, 0.88f))
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("analytics_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = bondTextPrimary())
                    }
                    Column {
                        Text("BondChat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Analytics & Earnings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                    }
                }
                Box {
                    Surface(
                        color = bondSoftSurface(0.08f, 0.88f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { showTimeMenu = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedTimeframe, style = MaterialTheme.typography.labelMedium, color = Color.White)
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    DropdownMenu(expanded = showTimeMenu, onDismissRequest = { showTimeMenu = false }) {
                        timeframes.forEach { tf ->
                            DropdownMenuItem(
                                text = { Text(tf) },
                                onClick = {
                                    selectedTimeframe = tf
                                    showTimeMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // KPI Cards
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Total Earnings", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹$displayEarnings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                            Surface(color = EmeraldOnline.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(13.dp))
                                    Text("+24% vs last mo", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                                }
                            }
                        }
                    }
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Profile Views", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("1,240", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = bondTextPrimary())
                            Surface(color = EmeraldOnline.copy(alpha = 0.14f), shape = RoundedCornerShape(50)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(13.dp))
                                    Text("+18% vs last wk", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                                }
                            }
                        }
                    }
                }

                // Weekly Earnings Glowing Bar Chart
                BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Weekly Earnings (₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("Mon, Dec 11 – Sun, Dec 17", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                color = Color(0xFF2E1A47),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.7f), RoundedCornerShape(50))
                            ) {
                                Text(
                                    text = "${days[selectedBarIndex]} • ₹${values[selectedBarIndex]}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = bondTextPrimary(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().height(175.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            values.forEachIndexed { idx, value ->
                                val active = idx == selectedBarIndex
                                val frac = (value / maxVal).coerceIn(0.18f, 1f)
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable { selectedBarIndex = idx },
                                    verticalArrangement = Arrangement.Bottom,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.76f)
                                            .fillMaxHeight(frac * 0.85f)
                                            .then(
                                                if (active) Modifier.shadow(14.dp, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp), ambientColor = VioletVibrant)
                                                else Modifier
                                            )
                                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    if (active) listOf(Color(0xFFC084FC), VioletVibrant, VioletPrimary)
                                                    else listOf(VioletVibrant.copy(alpha = 0.65f), VioletPrimary.copy(alpha = 0.45f))
                                                )
                                            )
                                            .border(
                                                if (active) 1.5.dp else 0.5.dp,
                                                if (active) Color.White.copy(alpha = 0.7f) else bondBorderColor(),
                                                RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                                            )
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = days[idx],
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Top Performing Listing
                BondGlassCard(
                    cornerRadius = 22.dp,
                    onClick = onOpenTopListing,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                            Text("Top Performing Listing", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_room_1bhk_1797600624047),
                                contentDescription = "Furnished 1BHK Flat",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Furnished 1BHK Flat", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                                Text("₹12,500/mo", style = MaterialTheme.typography.bodyMedium, color = bondAccentText(), fontWeight = FontWeight.SemiBold)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnline, modifier = Modifier.size(14.dp))
                                    Text("86% inquiry reply rate", style = MaterialTheme.typography.labelSmall, color = EmeraldOnline)
                                }
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            BondGlowButton(
                text = "Download Earnings Report",
                leadingIcon = Icons.Default.Download,
                onClick = {
                    val report = buildString {
                        appendLine("BondChat Earnings Report ($selectedTimeframe)")
                        appendLine("Total Earnings: ₹$displayEarnings")
                        appendLine("Profile Views: 1,240")
                        days.forEachIndexed { i, d -> appendLine("• $d: ₹${values[i]}") }
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, report)
                    }
                    runCatching { context.startActivity(Intent.createChooser(intent, "Share Earnings Report")) }
                },
                modifier = Modifier.fillMaxWidth().testTag("download_earnings_report_button")
            )
        }
    }
}
