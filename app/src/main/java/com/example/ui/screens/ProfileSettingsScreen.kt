package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.BondStrings
import com.example.core.LocalAppSettings
import com.example.data.model.CompanionBooking
import com.example.data.model.SafetyReport
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.CyanVerified
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletElectric
import com.example.ui.theme.VioletPrimary
import com.example.ui.theme.VioletVibrant
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsTabScreen(
    strings: BondStrings,
    currentUserId: String,
    defaultName: String,
    profileState: UiState<UserProfile?>,
    settings: LocalAppSettings,
    reportsState: UiState<List<SafetyReport>>,
    bookingsState: UiState<List<CompanionBooking>> = UiState.Success(emptyList()),
    isAdmin: Boolean,
    matchesCount: Int = 0,
    chatsCount: Int = 0,
    friendsCount: Int = 0,
    blockedCount: Int = 0,
    walletBalanceInr: Int = 0,
    pendingRequestsCount: Int = 0,
    likesYouCount: Int = 0,
    savedMatchesCount: Int = 0,
    hostedListingsCount: Int = 0,
    isPlusMember: Boolean = false,
    showTermsInitially: Boolean = false,
    onDismissTermsInitially: () -> Unit = {},
    onSaveProfile: (UserProfile, String) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSavePin: (String) -> Unit,
    onSetWallpaper: (String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleHideOnline: (Boolean) -> Unit = {},
    onToggleDisappearing24h: (Boolean) -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenMyQrScreen: () -> Unit = {},
    onOpenFriendRequests: () -> Unit = {},
    onOpenFriends: () -> Unit = {},
    onOpenBlockedUsers: () -> Unit = {},
    onOpenSafetyCenter: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenPlus: () -> Unit = {},
    onOpenEditProfile: () -> Unit = {},
    onOpenLikesYou: () -> Unit = {},
    onOpenSavedMatches: () -> Unit = {},
    onOpenHostDashboard: () -> Unit = {},
    onOpenPhoneVerify: () -> Unit = {},
    onOpenInterests: () -> Unit = {},
    verificationStatus: String = "NONE",
    onOpenCallsHistory: () -> Unit = {},
    onOpenWallpaperTheme: () -> Unit = {},
    onOpenVerification: () -> Unit = {},
    onOpenNotificationSettings: () -> Unit = {},
    onOpenInviteEarn: () -> Unit = {},
    onOpenCloseFriends: () -> Unit = {},
    onOpenChatBackup: () -> Unit = {},
    onOpenTransactions: () -> Unit = {},
    onOpenAvailability: () -> Unit = {},
    onOpenLanguageRegion: () -> Unit = {},
    onOpenStorageData: () -> Unit = {},
    onOpenStatusPrivacy: () -> Unit = {},
    onOpenRentalInquiries: () -> Unit = {},
    onOpenTrustedContacts: () -> Unit = {},
    onOpenCoupons: () -> Unit = {},
    onOpenAnalytics: () -> Unit = {},
    onOpenLiveAudioRoom: () -> Unit = {},
    onOpenAccountRemoval: () -> Unit = {},
    onOpenAiCoach: () -> Unit = {},
    onOpenBlindMatch: () -> Unit = {},
    onOpenVerificationTimeline: () -> Unit = {},
    onOpenPermissionsSetup: () -> Unit = {},
    onOpenOfflineCheck: () -> Unit = {},
    onOpenWhatsNew: () -> Unit = {},
    onOpenTwoFactor: () -> Unit = {},
    onOpenPayoutMethods: () -> Unit = {},
    onOpenMatchBoost: () -> Unit = {},
    onOpenFriendsNearby: () -> Unit = {},
    onOpenNearbyMap: () -> Unit = {},
    onOpenFindFlatmate: () -> Unit = {},
    onOpenSupportTicket: () -> Unit = {},
    onOpenChatPrivacy: () -> Unit = {},
    onOpenSafetyCheckIn: () -> Unit = {},
    onOpenReferralRewards: () -> Unit = {},
    onOpenMyBadges: () -> Unit = {},
    onOpenThemeStudio: () -> Unit = {},
    onOpenCallSettings: () -> Unit = {},
    onOpenScheduledMessages: () -> Unit = {},
    onOpenEventPartners: () -> Unit = {},
    onOpenModerationCenter: () -> Unit = {},
    onOpenUserBookingPanel: () -> Unit = {},
    onOpenSellerPanel: () -> Unit = {},
    onOpenApplyLister: () -> Unit = {},
    onOpenAdminApproval: () -> Unit = {},
    onOpenMasterAdmin: () -> Unit = {},
    onOpenLiveSafetyTrace: () -> Unit = {},
    onOpenSafetyGate: () -> Unit = {},
    onSettingsOpenChanged: (Boolean) -> Unit = {},
    onResolveReport: (String, String) -> Unit,
    onSignOut: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { defaultName } ?: defaultName

    var showSettingsPage by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember(showTermsInitially) { mutableStateOf(showTermsInitially) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showWalletSheet by remember { mutableStateOf(false) }
    var showSearchSettings by remember { mutableStateOf(false) }
    var settingsQuery by remember { mutableStateOf("") }
    var showOverflowMenu by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(showSettingsPage) {
        onSettingsOpenChanged(showSettingsPage)
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { onSettingsOpenChanged(false) }
    }
    if (showSettingsPage) {
        BackHandler { showSettingsPage = false }
    }

    BondAmbientBackground {
        if (showSettingsPage) {
            // Dedicated Settings & Privacy Screen matching Image 1
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 110.dp),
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
                            .background(bondSoftSurface())
                            .border(1.dp, bondBorderColor(), CircleShape)
                            .clickable { showSettingsPage = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back to Profile")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { showSearchSettings = !showSearchSettings }) {
                            Icon(Icons.Default.Search, contentDescription = "Search Settings")
                        }
                        Box {
                            IconButton(onClick = { showOverflowMenu = true }) {
                                Icon(Icons.Default.MoreHoriz, contentDescription = "More Settings Options")
                            }
                            DropdownMenu(expanded = showOverflowMenu, onDismissRequest = { showOverflowMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Terms & Safety Guidelines") },
                                    onClick = { showOverflowMenu = false; showTermsDialog = true }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (isAdmin) "Admin Moderation Queue" else "My Safety Reports") },
                                    onClick = { showOverflowMenu = false; showAdminDialog = true }
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(strings.settingsTitle, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Settings & Privacy",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = showSearchSettings) {
                    OutlinedTextField(
                        value = settingsQuery,
                        onValueChange = { settingsQuery = it },
                        placeholder = { Text("Filter settings...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                fun matches(label: String): Boolean =
                    settingsQuery.isBlank() || label.contains(settingsQuery, ignoreCase = true)

                // Card Group 1: Account & Profile / Chat Lock & PIN
                if (matches("Account Profile Chat Lock PIN")) {
                    BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            if (matches("Account & Profile")) {
                                MenuListRow(
                                    icon = Icons.Default.Person,
                                    tint = bondAccentText(),
                                    title = "Account & Profile",
                                    onClick = onOpenEditProfile
                                )
                            }
                            if (matches("Phone Verification")) {
                                HorizontalDivider(color = bondBorderColor())
                                MenuListRow(
                                    icon = Icons.Default.PhoneAndroid,
                                    tint = EmeraldOnline,
                                    title = "Verify Phone Number",
                                    trailingBadge = if (settings.verifiedPhoneNumber.isNotBlank()) "Verified" else "Verify",
                                    onClick = onOpenPhoneVerify
                                )
                            }
                            if (matches("Account Verification")) {
                                HorizontalDivider(color = bondBorderColor())
                                MenuListRow(
                                    icon = Icons.Default.VerifiedUser,
                                    tint = EmeraldOnline,
                                    title = "Account Verification",
                                    trailingBadge = when {
                                        profile?.verified == true || verificationStatus == "APPROVED" || verificationStatus == "VERIFIED" -> "Verified"
                                        verificationStatus == "PENDING_REVIEW" -> "Pending"
                                        else -> "Verify"
                                    },
                                    onClick = onOpenVerification
                                )
                            }
                            if (matches("Interests & Discovery")) {
                                HorizontalDivider(color = bondBorderColor())
                                MenuListRow(
                                    icon = Icons.Default.Interests,
                                    tint = bondAccentText(),
                                    title = "Interests & Match Preferences",
                                    onClick = onOpenInterests
                                )
                            }
                            if (matches("Chat Lock & PIN")) {
                                HorizontalDivider(color = bondBorderColor())
                                MenuListRow(
                                    icon = Icons.Default.Lock,
                                    tint = bondAccentText(),
                                    title = "Chat Lock & PIN",
                                    trailingBadge = if (settings.chatLockPin.isBlank()) "Off" else "Active",
                                    onClick = { showPinDialog = true }
                                )
                            }
                        }
                    }
                }

                // Card Group 2: Disappearing Messages / Hide Online Status / Notifications & Sounds / Theme & Language
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (matches("Disappearing Messages")) {
                            SettingSwitchRow(
                                icon = Icons.Default.HourglassBottom,
                                title = "Disappearing Messages",
                                subtitle = if (settings.defaultDisappearing24h) "24h auto-clear for new chats" else "Off by default",
                                checked = settings.defaultDisappearing24h,
                                onCheckedChange = onToggleDisappearing24h
                            )
                            HorizontalDivider(color = bondBorderColor())
                        }
                        if (matches("Hide Online Status")) {
                            SettingSwitchRow(
                                icon = Icons.Default.VisibilityOff,
                                title = "Hide Online Status",
                                subtitle = if (settings.hideOnlineStatus) "Last seen hidden" else "Visible to friends",
                                checked = settings.hideOnlineStatus,
                                onCheckedChange = onToggleHideOnline
                            )
                            HorizontalDivider(color = bondBorderColor())
                        }
                        if (matches("Notifications & Sounds")) {
                            MenuListRow(
                                icon = Icons.Default.Notifications,
                                tint = bondAccentText(),
                                title = "Notifications & Sounds",
                                trailingBadge = if (settings.notifPrivateMessages) "On" else "Muted",
                                onClick = onOpenNotificationSettings
                            )
                            HorizontalDivider(color = bondBorderColor())
                        }
                        if (matches("Dark Twilight Theme")) {
                            SettingSwitchRow(
                                icon = Icons.Default.DarkMode,
                                title = "Dark Twilight Theme",
                                subtitle = if (settings.darkTheme) "Dark Purple Velvet Active" else "Light Lavender Mode",
                                checked = settings.darkTheme,
                                onCheckedChange = onToggleDarkTheme
                            )
                            HorizontalDivider(color = bondBorderColor())
                        }
                        if (matches("Language & Region Hindi")) {
                            val langLabel = when (settings.languageCode) {
                                "hi" -> "हिन्दी"
                                "hinglish" -> "Hinglish"
                                "bn" -> "বাংলা"
                                "ta" -> "தமிழ்"
                                "te" -> "తెలుగు"
                                else -> "English (IN)"
                            }
                            MenuListRow(
                                icon = Icons.Default.Translate,
                                tint = bondAccentText(),
                                title = "Language & Region",
                                trailingBadge = "$langLabel • ${settings.regionName}",
                                onClick = onOpenLanguageRegion
                            )
                            HorizontalDivider(color = bondBorderColor())
                        }
                        if (matches("Storage & Data Cache")) {
                            MenuListRow(
                                icon = Icons.Default.Storage,
                                tint = Color(0xFF22D3EE),
                                title = "Storage & Data",
                                trailingBadge = "${(1140 + settings.storageCacheMb) / 1000f}".take(3) + " GB",
                                onClick = onOpenStorageData
                            )
                            HorizontalDivider(color = bondBorderColor())
                        }
                        if (matches("Status Privacy")) {
                            MenuListRow(
                                icon = Icons.Default.Lock,
                                tint = EmeraldOnline,
                                title = "Status Privacy",
                                trailingBadge = when (settings.statusPrivacyMode) {
                                    "EXCEPT" -> "Except..."
                                    "ONLY" -> "Selected"
                                    "CLOSE" -> "Close Friends"
                                    else -> "All Friends"
                                },
                                onClick = onOpenStatusPrivacy
                            )
                            HorizontalDivider(color = bondBorderColor())
                        }
                        if (matches("Chat Wallpaper")) {
                            MenuListRow(
                                icon = Icons.Default.Wallpaper,
                                tint = bondAccentText(),
                                title = "Wallpaper & Theme",
                                trailingBadge = settings.chatWallpaper,
                                onClick = onOpenWallpaperTheme
                            )
                        }
                    }
                }

                // Card Group 3: Wallet & Payouts (with ₹ pill) / Blocked Users / Safety & Help Center
                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        MenuListRow(
                            icon = Icons.Default.AccountBalanceWallet,
                            tint = bondAccentText(),
                            title = "Wallet & Payouts",
                            trailingBadge = "₹$walletBalanceInr",
                            onClick = onOpenWallet
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.ListAlt,
                            tint = bondAccentText(),
                            title = "Transactions & Invoices",
                            onClick = onOpenTransactions
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Storefront,
                            tint = bondAccentText(),
                            title = "Rental Inquiries",
                            trailingBadge = "3",
                            onClick = onOpenRentalInquiries
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Bookmark,
                            tint = EmeraldOnline,
                            title = "Chat Backup",
                            trailingBadge = settings.backupFrequency,
                            onClick = onOpenChatBackup
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.FavoriteBorder,
                            tint = EmeraldOnline,
                            title = "Close Friends List",
                            trailingBadge = if (settings.closeFriendIds.isNotEmpty()) "${settings.closeFriendIds.size}" else null,
                            onClick = onOpenCloseFriends
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.PersonAdd,
                            tint = AmberGold,
                            title = "Invite & Earn ₹100",
                            trailingBadge = "₹${settings.referralBonusEarnedInr}",
                            onClick = onOpenInviteEarn
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Block,
                            tint = bondAccentText(),
                            title = "Blocked Users",
                            trailingBadge = if (blockedCount > 0) "$blockedCount" else null,
                            onClick = onOpenBlockedUsers
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            tint = bondAccentText(),
                            title = "Safety & Help Center",
                            onClick = onOpenSafetyCenter
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.WorkspacePremium,
                            tint = AmberGold,
                            title = "BondChat Plus",
                            trailingBadge = if (isPlusMember) "Active" else "Upgrade",
                            onClick = onOpenPlus
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.ConfirmationNumber,
                            tint = AmberGold,
                            title = "Coupons & Offers",
                            trailingBadge = settings.appliedCouponCode.ifBlank { "3 New" },
                            onClick = onOpenCoupons
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            tint = bondAccentText(),
                            title = "Analytics & Earnings",
                            onClick = onOpenAnalytics
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Sensors,
                            tint = EmeraldOnline,
                            title = "Voice Rooms Hub",
                            trailingBadge = "LIVE",
                            onClick = onOpenLiveAudioRoom
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.VerifiedUser,
                            tint = bondAccentText(),
                            title = "BondChat AI Coach",
                            trailingBadge = "AI",
                            onClick = onOpenAiCoach
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Call,
                            tint = RoseAccent,
                            title = "Blind Match Voice Dating",
                            trailingBadge = "LIVE",
                            onClick = onOpenBlindMatch
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.HourglassBottom,
                            tint = AmberGold,
                            title = "Verification Status Timeline",
                            onClick = onOpenVerificationTimeline
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.PhoneAndroid,
                            tint = Color(0xFF38BDF8),
                            title = "App Permissions Setup",
                            onClick = onOpenPermissionsSetup
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Lock,
                            tint = bondAccentText(),
                            title = "Two-Factor Auth (2FA)",
                            trailingBadge = "Secure",
                            onClick = onOpenTwoFactor
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.AccountBalanceWallet,
                            tint = EmeraldOnline,
                            title = "Payout Methods & Banks",
                            onClick = onOpenPayoutMethods
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.AutoAwesome,
                            tint = AmberGold,
                            title = "Match Zone Boost",
                            trailingBadge = "10× Views",
                            onClick = onOpenMatchBoost
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.People,
                            tint = Color(0xFFEC4899),
                            title = "Friends & Nearby",
                            onClick = onOpenFriendsNearby
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.LocationOn,
                            tint = Color(0xFF38BDF8),
                            title = "Nearby Map Explorer",
                            trailingBadge = "MAP",
                            onClick = onOpenNearbyMap
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Home,
                            tint = bondTextPrimary(),
                            title = "Find a Flatmate",
                            trailingBadge = "NEW",
                            onClick = onOpenFindFlatmate
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            tint = CoralDanger,
                            title = "Support Ticket / Dispute",
                            onClick = onOpenSupportTicket
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Lock,
                            tint = bondAccentText(),
                            title = "Chat Privacy",
                            trailingBadge = "NEW",
                            onClick = onOpenChatPrivacy
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Shield,
                            tint = EmeraldOnline,
                            title = "Safety Check-In Timer",
                            trailingBadge = "LIVE",
                            onClick = onOpenSafetyCheckIn
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.WorkspacePremium,
                            tint = AmberGold,
                            title = "Referral Rewards",
                            trailingBadge = "₹200",
                            onClick = onOpenReferralRewards
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Verified,
                            tint = CyanVerified,
                            title = "My Badges & Level",
                            onClick = onOpenMyBadges
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Palette,
                            tint = RoseAccent,
                            title = "Theme Studio",
                            onClick = onOpenThemeStudio
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Call,
                            tint = EmeraldOnline,
                            title = "Call Settings",
                            onClick = onOpenCallSettings
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Schedule,
                            tint = bondAccentText(),
                            title = "Scheduled Messages",
                            onClick = onOpenScheduledMessages
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Groups,
                            tint = bondAccentText(),
                            title = "Event Partners",
                            trailingBadge = "NEW",
                            onClick = onOpenEventPartners
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Verified,
                            tint = EmeraldOnline,
                            title = "Apply as Verified Lister (KYC)",
                            trailingBadge = "3-STEP",
                            onClick = onOpenApplyLister
                        )
                        if (isAdmin) {
                            HorizontalDivider(color = bondBorderColor())
                            MenuListRow(
                                icon = Icons.Default.AdminPanelSettings,
                                tint = RoseAccent,
                                title = "Admin Lister Approval",
                                trailingBadge = "ADMIN",
                                onClick = onOpenAdminApproval
                            )
                            HorizontalDivider(color = bondBorderColor())
                            MenuListRow(
                                icon = Icons.Default.AdminPanelSettings,
                                tint = bondTextPrimary(),
                                title = "Personal Admin Panel",
                                trailingBadge = "OWNER",
                                onClick = onOpenMasterAdmin
                            )
                        }
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Shield,
                            tint = RoseAccent,
                            title = "Live Safety Trace & 112 SOS",
                            trailingBadge = "LIVE",
                            onClick = onOpenLiveSafetyTrace
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Verified,
                            tint = EmeraldOnline,
                            title = "18+ Gate, Agreement & Privacy",
                            trailingBadge = "4-STEP",
                            onClick = onOpenSafetyGate
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.AdminPanelSettings,
                            tint = RoseAccent,
                            title = if (isAdmin) "Moderation Center" else "Safety Review Queue",
                            trailingBadge = if (isAdmin) "ADMIN" else null,
                            onClick = onOpenModerationCenter
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Storage,
                            tint = bondAccentText(),
                            title = "Network & Offline Check",
                            onClick = onOpenOfflineCheck
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.WorkspacePremium,
                            tint = EmeraldOnline,
                            title = "What's New (v2.4.0)",
                            trailingBadge = "NEW",
                            onClick = onOpenWhatsNew
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Shield,
                            tint = CoralDanger,
                            title = "Trusted Contacts (SOS)",
                            trailingBadge = "${settings.trustedContactsEntries.size}/5",
                            onClick = onOpenTrustedContacts
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.AdminPanelSettings,
                            tint = bondAccentText(),
                            title = if (isAdmin) "Admin Moderation Queue" else "My Safety Reports",
                            onClick = { showAdminDialog = true }
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.DeleteOutline,
                            tint = CoralDanger,
                            title = "Deactivate or Delete Account",
                            onClick = onOpenAccountRemoval
                        )
                    }
                }

                // Red-tinted Log Out Glass Card Button matching Image 1
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CoralDanger.copy(alpha = 0.14f))
                        .border(1.dp, CoralDanger.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        .clickable(onClick = onSignOut)
                        .testTag("sign_out_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.signOut, color = CoralDanger, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            // Profile Screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 110.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val isGuestUser = remember { Firebase.auth.currentUser?.isAnonymous == true }
                if (isGuestUser) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(AmberGold.copy(alpha = 0.14f))
                            .border(1.dp, AmberGold.copy(alpha = 0.48f), RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = "Guest warning", tint = AmberGold, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Guest Account (Temporary)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AmberGold)
                                Text(
                                    "Your account may be deleted anytime if you sign out or reinstall.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = bondTextSecondary()
                                )
                            }
                            TextButton(onClick = onSignOut) {
                                Text("Switch", color = AmberGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF27272A), VioletPrimary, Color(0xFF09090B))
                                )
                            )
                            .border(1.dp, GlassBorderDark, RoundedCornerShape(26.dp))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(98.dp)
                            .shadow(18.dp, CircleShape, ambientColor = VioletVibrant, spotColor = VioletPrimary)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.background)
                            .border(3.dp, Brush.linearGradient(listOf(VioletVibrant, VioletElectric)), CircleShape)
                            .padding(3.dp)
                    ) {
                        BondAvatar(
                            name = displayName,
                            colorHex = profile?.avatarColorHex ?: "#7C3AED",
                            photoUrl = profile?.photoUrl.orEmpty(),
                            size = 92.dp,
                            online = !settings.hideOnlineStatus
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = bondTextPrimary())
                        if (isPlusMember) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = "Premium Verified Blue Tick",
                                tint = CyanVerified,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    val bioSubtitle = buildString {
                        val bioText = profile?.bio
                        if (!bioText.isNullOrBlank()) {
                            append(bioText)
                            append(" • ")
                        }
                        append(profile?.city ?: "Mumbai")
                    }
                    Text(
                        text = bioSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        color = VioletPrimary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, VioletVibrant.copy(alpha = 0.55f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = "• ${profile?.relationshipStatus ?: "Single"}",
                            color = bondAccentText(),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }

                BondGlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatColumn(value = "$matchesCount", label = "Matches", modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(34.dp).background(bondBorderColor()))
                        StatColumn(value = "$chatsCount", label = "Chats", modifier = Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(34.dp).background(bondBorderColor()))
                        StatColumn(value = "₹$walletBalanceInr", label = "Wallet", modifier = Modifier.weight(1f))
                    }
                }

                // 3 Quick Action Glass Tiles: Edit Profile / Settings / QR Code (wires directly to full screens)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileActionTile(
                        icon = Icons.Default.Edit,
                        label = "Edit Profile",
                        onClick = onOpenEditProfile,
                        modifier = Modifier.weight(1f).testTag("edit_profile_button")
                    )
                    ProfileActionTile(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        onClick = { showSettingsPage = true },
                        modifier = Modifier.weight(1f).testTag("open_settings_button")
                    )
                    ProfileActionTile(
                        icon = Icons.Default.QrCode2,
                        label = "QR Code",
                        onClick = onOpenMyQrScreen,
                        modifier = Modifier.weight(1f).testTag("profile_qr_button")
                    )
                }

                // BondChat Plus Banner Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF09090B), Color(0xFF1F1F24))
                            )
                        )
                        .border(1.dp, AmberGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenPlus)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = AmberGold, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isPlusMember) "BondChat Plus Active • Blue Tick ✓" else "Get BondChat Plus & Blue Tick ✓",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isPlusMember) "Blue Tick badge, unlimited likes & 0% fee active" else "Blue Tick badge unlocks only with Plus/Elite",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AmberGold)
                    }
                }

                // Clean Essential Items Only (All other options live inside Settings!)
                BondGlassCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        MenuListRow(
                            icon = Icons.Default.AccountBalanceWallet,
                            tint = bondAccentText(),
                            title = "Wallet & Payouts",
                            trailingBadge = "₹$walletBalanceInr",
                            onClick = onOpenWallet
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Schedule,
                            tint = EmeraldOnline,
                            title = "My Bookings (User Panel)",
                            trailingBadge = "OTP & Timer",
                            onClick = onOpenUserBookingPanel
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Storefront,
                            tint = bondAccentText(),
                            title = "Seller / Lister Panel",
                            trailingBadge = if (hostedListingsCount > 0) "$hostedListingsCount" else "Host",
                            onClick = onOpenSellerPanel
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Group,
                            tint = bondAccentText(),
                            title = "My Friends",
                            trailingBadge = "$friendsCount",
                            onClick = onOpenFriends
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Favorite,
                            tint = RoseAccent,
                            title = "Likes You",
                            trailingBadge = if (likesYouCount > 0) "$likesYouCount" else null,
                            onClick = onOpenLikesYou
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Bookmark,
                            tint = bondAccentText(),
                            title = "Saved Matches",
                            trailingBadge = if (savedMatchesCount > 0) "$savedMatchesCount" else null,
                            onClick = onOpenSavedMatches
                        )
                        HorizontalDivider(color = bondBorderColor())
                        MenuListRow(
                            icon = Icons.Default.Settings,
                            tint = EmeraldOnline,
                            title = "Settings & All Options",
                            trailingBadge = "More",
                            onClick = { showSettingsPage = true }
                        )
                    }
                }

                // Clean Sign Out action on Profile
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CoralDanger.copy(alpha = 0.14f))
                        .border(1.dp, CoralDanger.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                        .clickable(onClick = onSignOut)
                        .testTag("profile_sign_out_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CoralDanger, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.signOut, color = CoralDanger, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        ModalBottomSheet(onDismissRequest = { showEditProfile = false }) {
            ProfileSetupSheetContent(
                initialProfile = profile,
                defaultName = defaultName,
                onSave = { updated, phone ->
                    onSaveProfile(updated, phone)
                    showEditProfile = false
                },
                onDismiss = { showEditProfile = false }
            )
        }
    }

    if (showWalletSheet) {
        val myBookings = (bookingsState as? UiState.Success)?.data.orEmpty()
        ModalBottomSheet(onDismissRequest = { showWalletSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Wallet & Companion Payouts", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                BondGlassCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Total Companion Earnings & Advances", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("₹$walletBalanceInr", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = EmeraldOnline)
                        Text("${myBookings.size} total companion booking records", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("Instant UPI / Razorpay settlement is enabled for verified companion hosts.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showPinDialog) {
        var pinInput by remember { mutableStateOf(settings.chatLockPin) }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit Chat Lock PIN") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it.filter(Char::isDigit).take(4) },
                    label = { Text("4-digit PIN (leave blank to clear)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (pinInput.isEmpty() || pinInput.length == 4) {
                        onSavePin(pinInput)
                        showPinDialog = false
                    }
                }) { Text("Save PIN") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = {
                showTermsDialog = false
                onDismissTermsInitially()
            },
            title = { Text("BondChat Terms, Safety & Privacy") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Platonic & Safe Companionship Only", style = MaterialTheme.typography.titleSmall)
                    Text("Companion Rent bookings are strictly for emotional support, café meetups, and public social events. BondChat strictly prohibits illegal, non-consensual, or unsafe activities and offers zero physical guarantees.", style = MaterialTheme.typography.bodySmall)
                    Text("2. 18+ Verification & Respectful Conduct", style = MaterialTheme.typography.titleSmall)
                    Text("All members must be 18+. Meet only in well-lit public places, share live booking plans with trusted contacts, and use in-app Block/Report tools immediately for misconduct.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Privacy & Security", style = MaterialTheme.typography.titleSmall)
                    Text("Private contact PII and Chat Lock PINs are isolated in owner-only encrypted Firestore subcollections. Google Sign-In protects account identity.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    showTermsDialog = false
                    onDismissTermsInitially()
                }) { Text("Understood") }
            }
        )
    }

    if (showAdminDialog) {
        val reports = (reportsState as? UiState.Success)?.data.orEmpty()
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            title = { Text(if (isAdmin) "Admin Report Queue (${reports.size})" else "Submitted Reports (${reports.size})") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (reports.isEmpty()) {
                        Text("No open safety reports.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        reports.forEach { rep ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${rep.targetType}: ${rep.reason}", style = MaterialTheme.typography.titleSmall)
                                    Text("Status: ${rep.status}", style = MaterialTheme.typography.labelSmall, color = bondAccentText())
                                    if (isAdmin && rep.status == "OPEN") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TextButton(onClick = { onResolveReport(rep.id, "RESOLVED") }) { Text("Resolve") }
                                            TextButton(onClick = { onResolveReport(rep.id, "DISMISSED") }) { Text("Dismiss") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAdminDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun StatColumn(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = bondTextPrimary())
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BondGlassCard(cornerRadius = 18.dp, onClick = onClick, modifier = modifier.height(82.dp)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = bondTextPrimary(), modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = bondTextPrimary())
        }
    }
}

@Composable
private fun MenuListRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    trailingBadge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, color = bondTextPrimary())
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!trailingBadge.isNullOrBlank()) {
                Surface(
                    color = if (bondIsDark()) Color(0xFF27272A) else Color(0xFFF3F4F6),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.border(1.dp, bondBorderColor(), RoundedCornerShape(50))
                ) {
                    Text(
                        text = trailingBadge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = bondTextPrimary(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = bondTextPrimary())
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = bondAccentText(), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = bondTextPrimary())
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldOnline
            )
        )
    }
}
