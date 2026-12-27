package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.LocalAppSettings
import com.example.core.PreferencesStore
import com.example.core.SampleSeedData
import com.example.core.configureAppCheck
import com.example.core.warmUpAppCheckToken
import com.example.core.stringsFor
import com.example.data.model.ChatRoom
import com.example.data.model.CompanionBooking
import com.example.data.model.CompanionListing
import com.example.data.model.RentalHubItem
import com.example.data.model.StatusStory
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.AiConciergeRepository
import com.example.data.repository.BondChatRepository
import com.example.data.repository.signOutUser
import com.example.ui.components.BondAppOpeningSplash
import com.example.ui.screens.AccountRemovalFullScreen
import com.example.ui.screens.AccountVerificationFullScreen
import com.example.ui.screens.AddMoneyFullScreen
import com.example.ui.screens.AnalyticsEarningsFullScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EmailVerificationBanner
import com.example.ui.screens.AvailabilityFullScreen
import com.example.ui.screens.BecomeCompanionFullScreen
import com.example.ui.screens.BlindMatchVoiceFullScreen
import com.example.ui.screens.BlockedUsersScreen
import com.example.ui.screens.BondChatAiCoachFullScreen
import com.example.ui.screens.BondChatPlusScreen
import com.example.ui.screens.BondFloatingNavBar
import com.example.ui.screens.BondGlassCard
import com.example.ui.screens.BookingConfirmedFullScreen
import com.example.ui.screens.BreakTheIceFullScreen
import com.example.ui.screens.CallsHistoryFullScreen
import com.example.ui.screens.ChatBackupFullScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatInfoFullScreen
import com.example.ui.screens.ChatsTabScreen
import com.example.ui.screens.CloseFriendsFullScreen
import com.example.ui.screens.ConciergeGroundedSheet
import com.example.ui.screens.CouponsOffersFullScreen
import com.example.ui.screens.EditProfileFullScreen
import com.example.ui.screens.FloatingNavItem
import com.example.ui.screens.FriendRequestsScreen
import com.example.ui.screens.GlobalSearchFullScreen
import com.example.ui.screens.GroupInfoFullScreen
import com.example.ui.screens.HostListingsDashboardFullScreen
import com.example.ui.screens.IncomingCallFullScreen
import com.example.ui.screens.InterestsPreferencesFullScreen
import com.example.ui.screens.InviteEarnFullScreen
import com.example.ui.screens.LanguageRegionFullScreen
import com.example.ui.screens.LikesYouFullScreen
import com.example.ui.screens.LiveAudioRoomFullScreen
import com.example.ui.screens.LiveLocationFullScreen
import com.example.ui.screens.LiveVoiceCallPanel
import com.example.ui.screens.MatchZoneTabScreen
import com.example.ui.screens.MyFriendsScreen
import com.example.ui.screens.MyQrCodeScreen
import com.example.ui.screens.NewGroupFullScreen
import com.example.ui.screens.NotificationSettingsFullScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OfflineStatusFullScreen
import com.example.ui.screens.OnboardingFlowScreen
import com.example.ui.screens.OngoingPeerCallScreen
import com.example.ui.screens.PermissionsSetupFullScreen
import com.example.ui.screens.PostRentalListingFullScreen
import com.example.ui.screens.ProfileSettingsTabScreen
import com.example.ui.screens.ProfileSetupSheetContent
import com.example.ui.screens.PublicUserProfileFullScreen
import com.example.ui.screens.RentMarketplaceTabScreen
import com.example.ui.screens.RentalAgreementFullScreen
import com.example.ui.screens.RentalInquiriesFullScreen
import com.example.ui.screens.ReportAccountFullScreen
import com.example.ui.screens.SafetyHelpCenterScreen
import com.example.ui.screens.ScheduleVisitFullScreen
import com.example.ui.screens.SendGiftFullScreen
import com.example.ui.screens.StartVoiceRoomFullScreen
import com.example.ui.screens.StatusPrivacyFullScreen
import com.example.ui.screens.VerificationStatusTimelineFullScreen
import com.example.ui.screens.VoiceRoomEntry
import com.example.ui.screens.VoiceRoomsHubFullScreen
import com.example.ui.screens.WhatsNewFullScreen
import com.example.ui.screens.StatusViewersFullScreen
import com.example.ui.screens.StorageAndDataFullScreen
import com.example.ui.screens.SavedMatchesFullScreen
import com.example.ui.screens.ScanQrCodeFullScreen
import com.example.ui.screens.StatusTabScreen
import com.example.ui.screens.TransactionsFullScreen
import com.example.ui.screens.TrustedContactsFullScreen
import com.example.ui.screens.CancelBookingFullScreen
import com.example.ui.screens.FindFlatmateFullScreen
import com.example.ui.screens.FriendsAndNearbyFullScreen
import com.example.ui.screens.MatchBoostFullScreen
import com.example.ui.screens.NearbyMapExplorerFullScreen
import com.example.ui.screens.CallSettingsFullScreen
import com.example.ui.screens.ChatPrivacyFullScreen
import com.example.ui.screens.EventPartnersFullScreen
import com.example.core.BookingAudioHelper
import com.example.core.BookingSessionEngine
import com.example.ui.screens.BookingCancelledReleasedFullScreen
import com.example.ui.screens.BookingLogFullScreen
import com.example.ui.screens.BookingSoundsRingtonesFullScreen
import com.example.ui.screens.ConfirmMeetupOtpFullScreen
import com.example.ui.screens.ExtendSessionFullScreen
import com.example.ui.screens.IncomingBookingAlertFullScreen
import com.example.ui.screens.LiveSessionTimerFullScreen
import com.example.ui.screens.ModerationCenterFullScreen
import com.example.ui.screens.SellerListerPanelFullScreen
import com.example.ui.screens.SessionTimeUpAlarmFullScreen
import com.example.ui.screens.SlotLockBookingFullScreen
import com.example.ui.screens.AdminApprovalFullScreen
import com.example.ui.screens.AccessRestrictedFullScreen
import com.example.ui.screens.AgeGateFullScreen
import com.example.ui.screens.ApplyAsListerFullScreen
import com.example.ui.screens.EvidenceLockerFullScreen
import com.example.ui.screens.FindMatchSpotlightFullScreen
import com.example.ui.screens.ListerApplicationRecord
import com.example.ui.screens.ListerApprovalStatus
import com.example.ui.screens.ListerKycUploadFullScreen
import com.example.ui.screens.ListerQueueFullScreen
import com.example.ui.screens.LiveSafetyTraceFullScreen
import com.example.ui.screens.ManageUsersFullScreen
import com.example.ui.screens.MasterAdminDashboardFullScreen
import com.example.ui.screens.PrivacyDataSummaryFullScreen
import com.example.ui.screens.SafetyAgreementFullScreen
import com.example.ui.screens.SafetyPermissionsOnboardingFullScreen
import com.example.ui.screens.UserBookingPanelFullScreen
import com.example.ui.screens.MyBadgesFullScreen
import com.example.ui.screens.PayoutMethodsFullScreen
import com.example.ui.screens.ReferralRewardsFullScreen
import com.example.ui.screens.SafetyCheckInFullScreen
import com.example.ui.screens.ScheduledMessagesFullScreen
import com.example.ui.screens.SupportTicketFullScreen
import com.example.ui.screens.ThemeStudioFullScreen
import com.example.ui.screens.TwoFactorAuthFullScreen
import com.example.ui.screens.VerifyPhoneOtpScreen
import com.example.ui.screens.WalletPayoutsScreen
import com.example.ui.screens.WallpaperThemeFullScreen
import com.example.ui.screens.WithdrawEarningsFullScreen
import com.example.ui.theme.BondChatTheme
import com.example.ui.theme.EmeraldOnline
import com.example.ui.viewmodel.BondChatViewModel
import com.example.ui.viewmodel.PeerCallUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object BondRoutes {
    const val CHATS = "chats"
    const val MATCH = "match"
    const val STATUS = "status"
    const val RENT = "rent"
    const val PROFILE = "profile"
}

private data class ReportTargetInfo(
    val id: String,
    val type: String,
    val name: String,
    val subtitle: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Step 1: Configure App Check with launch intent before Compose UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsStore = remember { PreferencesStore(context.applicationContext) }
    val rootSettings by prefsStore.settingsFlow.collectAsStateWithLifecycle(initialValue = LocalAppSettings())
    var showTourFromAuth by remember { mutableStateOf(false) }
    var showOpeningSplash by remember { mutableStateOf(true) }
    var splashPreviewMode by remember { mutableStateOf(false) }
    var splashReplayNonce by remember { mutableStateOf(0) }
    var appWentToBackground by remember { mutableStateOf(false) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_STOP -> {
                    appWentToBackground = true
                }
                androidx.lifecycle.Lifecycle.Event.ON_START -> {
                    if (appWentToBackground) {
                        appWentToBackground = false
                        splashPreviewMode = false
                        splashReplayNonce++
                        showOpeningSplash = true
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    LaunchedEffect(Unit) {
        warmUpAppCheckToken(forceRefresh = false) {}
    }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (showOpeningSplash) {
        BondChatTheme(darkTheme = rootSettings.darkTheme, accentColorKey = rootSettings.accentColorKey) {
            key(splashReplayNonce) {
                BondAppOpeningSplash(
                    initialStyle = com.example.ui.components.SplashStyle.LIQUID_MORPH,
                    showStyleSwitcher = splashPreviewMode,
                    onFinish = {
                        showOpeningSplash = false
                        splashPreviewMode = false
                    }
                )
            }
        }
    } else if (user == null) {
        BondChatTheme(darkTheme = rootSettings.darkTheme, accentColorKey = rootSettings.accentColorKey) {
            if (!rootSettings.hasCompletedOnboarding || showTourFromAuth) {
                OnboardingFlowScreen(
                    onFinish = {
                        showTourFromAuth = false
                        scope.launch { prefsStore.setOnboardingCompleted(true) }
                    }
                )
            } else {
                AuthScreen(
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                    onOpenTour = { showTourFromAuth = true },
                    onReplaySplash = {
                        splashPreviewMode = true
                        splashReplayNonce++
                        showOpeningSplash = true
                    }
                )
            }
        }
    } else {
        val uid = user.uid
        val displayName = user.displayName?.takeIf { it.isNotBlank() }
            ?: if (user.isAnonymous) "Guest User"
            else user.phoneNumber?.takeIf { it.isNotBlank() }
            ?: "BondChat User"
        val email = user.email.orEmpty()
        key(uid) {
            AuthenticatedBondChatApp(
                currentUserId = uid,
                currentUserName = displayName,
                currentUserEmail = email
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedBondChatApp(
    currentUserId: String,
    currentUserName: String,
    currentUserEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val prefsStore = remember { PreferencesStore(context.applicationContext) }

    val vm: BondChatViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                BondChatViewModel(
                    appContext = app.applicationContext,
                    repo = BondChatRepository(db),
                    aiRepo = AiConciergeRepository(),
                    prefs = PreferencesStore(app),
                    currentUserId = currentUserId,
                    currentUserName = currentUserName,
                    currentUserEmail = currentUserEmail
                )
            }
        }
    )

    val settings by vm.localSettings.collectAsStateWithLifecycle()
    val myProfileState by vm.myProfileState.collectAsStateWithLifecycle()
    val privateSettingsState by vm.privateSettingsState.collectAsStateWithLifecycle()
    val chatsState by vm.chatsState.collectAsStateWithLifecycle()
    val statusesState by vm.statusesState.collectAsStateWithLifecycle()
    val matchCandidatesState by vm.matchCandidatesState.collectAsStateWithLifecycle()
    val mutualMatchesState by vm.mutualMatchesState.collectAsStateWithLifecycle()
    val listingsState by vm.listingsState.collectAsStateWithLifecycle()
    val myHostedListingsState by vm.myHostedListingsState.collectAsStateWithLifecycle()
    val likesYouProfiles by vm.likesYouProfilesState.collectAsStateWithLifecycle()
    val bookingsState by vm.bookingsState.collectAsStateWithLifecycle()
    val reportsState by vm.reportsState.collectAsStateWithLifecycle()
    val friendRequestsState by vm.friendRequestsState.collectAsStateWithLifecycle()
    val notificationsState by vm.notificationsState.collectAsStateWithLifecycle()
    val selectedChatId by vm.selectedChatId.collectAsStateWithLifecycle()
    val activeMessagesState by vm.activeMessagesState.collectAsStateWithLifecycle()
    val actionNotice by vm.actionNotice.collectAsStateWithLifecycle()
    val conciergeState by vm.conciergeState.collectAsStateWithLifecycle()
    val liveVoiceState by vm.liveVoiceState.collectAsStateWithLifecycle()
    val peerCallState by vm.peerCallState.collectAsStateWithLifecycle()
    val incomingCallState by vm.incomingCallState.collectAsStateWithLifecycle()
    val callLogsState by vm.callLogsState.collectAsStateWithLifecycle()
    val bookingSessionsMap by vm.bookingSessionsMap.collectAsStateWithLifecycle()
    val bookingSoundConfig by vm.bookingSoundConfig.collectAsStateWithLifecycle()
    val sessionClockMs by vm.sessionClockMs.collectAsStateWithLifecycle()
    val activeAlarmBookingId by vm.activeAlarmBookingId.collectAsStateWithLifecycle()
    val listerApplication by vm.listerApplication.collectAsStateWithLifecycle()
    val managedUsers by vm.managedUsers.collectAsStateWithLifecycle()
    val listerQueue by vm.listerQueue.collectAsStateWithLifecycle()
    LaunchedEffect(bookingSessionsMap) {
        if (bookingSessionsMap.values.any { it.phase == com.example.core.BookingPhase.ACTIVE }) {
            vm.ensureSessionTickerRunning()
        }
    }

    val strings = remember(settings.languageCode) { stringsFor(settings.languageCode) }
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BondRoutes.CHATS

    var showOnboardingTour by remember { mutableStateOf(false) }
    var showOnboardingModal by remember { mutableStateOf(false) }
    var showInterestsStepScreen by remember { mutableStateOf(false) }
    var showPhoneVerifyScreen by remember { mutableStateOf(false) }
    var showConciergeSheet by remember { mutableStateOf(false) }
    var voicePersonaTarget by remember { mutableStateOf<String?>(null) }
    var isPeerCallMinimized by remember { mutableStateOf(false) }
    var openTermsOnProfile by remember { mutableStateOf(false) }
    var pendingOpenStatusCreateNonce by remember { mutableStateOf(0) }
    var pendingStatusViewerUserId by remember { mutableStateOf<String?>(null) }
    var showNotificationsScreen by remember { mutableStateOf(false) }
    var showFriendRequestsScreen by remember { mutableStateOf(false) }
    var showMyQrScreen by remember { mutableStateOf(false) }
    var showBlockedUsersScreen by remember { mutableStateOf(false) }
    var showSafetyCenterScreen by remember { mutableStateOf(false) }
    var showPlusScreen by remember { mutableStateOf(false) }
    var showEditProfileScreen by remember { mutableStateOf(false) }
    var showMyFriendsScreen by remember { mutableStateOf(false) }
    var showWalletScreen by remember { mutableStateOf(false) }
    var showWithdrawScreen by remember { mutableStateOf(false) }
    var showLikesYouScreen by remember { mutableStateOf(false) }
    var showSavedMatchesScreen by remember { mutableStateOf(false) }
    var showHostDashboardScreen by remember { mutableStateOf(false) }
    var showCreateListingFromHost by remember { mutableStateOf(false) }
    var showCallsHistoryScreen by remember { mutableStateOf(false) }
    var showNewGroupScreen by remember { mutableStateOf(false) }
    var showWallpaperThemeScreen by remember { mutableStateOf(false) }
    var showNotificationSettingsScreen by remember { mutableStateOf(false) }
    var showAccountVerificationScreen by remember { mutableStateOf(false) }
    var showScanQrScreen by remember { mutableStateOf(false) }
    var showAddMoneyScreen by remember { mutableStateOf(false) }
    var showInviteEarnScreen by remember { mutableStateOf(false) }
    var showCloseFriendsScreen by remember { mutableStateOf(false) }
    var showChatBackupScreen by remember { mutableStateOf(false) }
    var showAvailabilityScreen by remember { mutableStateOf(false) }
    var showTransactionsScreen by remember { mutableStateOf(false) }
    var showGlobalSearchScreen by remember { mutableStateOf(false) }
    var showLanguageRegionScreen by remember { mutableStateOf(false) }
    var showStorageDataScreen by remember { mutableStateOf(false) }
    var showStatusPrivacyScreen by remember { mutableStateOf(false) }
    var activeStatusViewersStory by remember { mutableStateOf<StatusStory?>(null) }
    var showRentalInquiriesScreen by remember { mutableStateOf(false) }
    var activeRentalAgreementItem by remember { mutableStateOf<RentalHubItem?>(null) }
    var activeScheduleVisitItem by remember { mutableStateOf<RentalHubItem?>(null) }
    var showPostRentalListingScreen by remember { mutableStateOf(false) }
    var showCouponsScreen by remember { mutableStateOf(false) }
    var showAnalyticsScreen by remember { mutableStateOf(false) }
    var showTrustedContactsScreen by remember { mutableStateOf(false) }
    var showAccountRemovalScreen by remember { mutableStateOf(false) }
    var showLiveAudioRoomScreen by remember { mutableStateOf(false) }
    var showVoiceRoomsHubScreen by remember { mutableStateOf(false) }
    var showStartVoiceRoomScreen by remember { mutableStateOf(false) }
    var activeVoiceRoom by remember { mutableStateOf<VoiceRoomEntry?>(null) }
    val customVoiceRooms = remember { androidx.compose.runtime.mutableStateListOf<VoiceRoomEntry>() }
    var giftSheetRecipient by remember { mutableStateOf<String?>(null) }
    var showAiCoachScreen by remember { mutableStateOf(false) }
    var showBlindMatchScreen by remember { mutableStateOf(false) }
    var showOfflineScreen by remember { mutableStateOf(false) }
    var showPermissionsSetupScreen by remember { mutableStateOf(false) }
    var showWhatsNewScreen by remember { mutableStateOf(false) }
    var showVerificationTimelineScreen by remember { mutableStateOf(false) }
    var showTwoFactorScreen by remember { mutableStateOf(false) }
    var showPayoutMethodsScreen by remember { mutableStateOf(false) }
    var showMatchBoostScreen by remember { mutableStateOf(false) }
    var showFriendsNearbyScreen by remember { mutableStateOf(false) }
    var showNearbyMapScreen by remember { mutableStateOf(false) }
    var showFindFlatmateScreen by remember { mutableStateOf(false) }
    var showSupportTicketScreen by remember { mutableStateOf(false) }
    var showChatPrivacyScreen by remember { mutableStateOf(false) }
    var showSafetyCheckInScreen by remember { mutableStateOf(false) }
    var showReferralRewardsScreen by remember { mutableStateOf(false) }
    var showMyBadgesScreen by remember { mutableStateOf(false) }
    var showThemeStudioScreen by remember { mutableStateOf(false) }
    var showCallSettingsScreen by remember { mutableStateOf(false) }
    var showScheduledMessagesScreen by remember { mutableStateOf(false) }
    var showEventPartnersScreen by remember { mutableStateOf(false) }
    var showModerationCenterScreen by remember { mutableStateOf(false) }
    var showUserBookingPanel by remember { mutableStateOf(false) }
    var showSellerPanel by remember { mutableStateOf(false) }
    var showBookingLogScreen by remember { mutableStateOf(false) }
    var showBookingSoundsScreen by remember { mutableStateOf(false) }
    var showApplyListerScreen by remember { mutableStateOf(false) }
    var showListerKycScreen by remember { mutableStateOf(false) }
    var showAdminApprovalScreen by remember { mutableStateOf(false) }
    var showFindMatchSpotlightScreen by remember { mutableStateOf(false) }
    var showMasterAdminScreen by remember { mutableStateOf(false) }
    var showListerQueueScreen by remember { mutableStateOf(false) }
    var showManageUsersScreen by remember { mutableStateOf(false) }
    var showEvidenceLockerScreen by remember { mutableStateOf(false) }
    var showLiveSafetyTraceScreen by remember { mutableStateOf(false) }
    var showSafetyGateReplay by remember { mutableStateOf(false) }
    var safetyStep by remember { mutableStateOf("AGE") } // AGE, RESTRICTED, AGREEMENT, PRIVACY, PERMISSIONS
    var listerDraft by remember { mutableStateOf<ListerApplicationRecord?>(null) }
    var slotLockTargetListing by remember { mutableStateOf<CompanionListing?>(null) }
    var incomingAlertTargetBooking by remember { mutableStateOf<CompanionBooking?>(null) }
    var otpMeetupTargetBooking by remember { mutableStateOf<CompanionBooking?>(null) }
    var liveTimerTargetBooking by remember { mutableStateOf<CompanionBooking?>(null) }
    var extendTargetBooking by remember { mutableStateOf<CompanionBooking?>(null) }
    var cancelledSummaryTarget by remember { mutableStateOf<CompanionBooking?>(null) }
    var cancelBookingTarget by remember { mutableStateOf<CompanionBooking?>(null) }
    var publicProfileTarget by remember { mutableStateOf<UserProfile?>(null) }
    var breakIceTarget by remember { mutableStateOf<UserProfile?>(null) }
    var liveLocationChat by remember { mutableStateOf<ChatRoom?>(null) }
    var confirmedBookingReceipt by remember { mutableStateOf<CompanionBooking?>(null) }
    var reportAccountTarget by remember { mutableStateOf<ReportTargetInfo?>(null) }
    var chatInfoChatId by remember { mutableStateOf<String?>(null) }
    var openChatSearchOnReturn by remember { mutableStateOf(false) }
    var pendingEditListing by remember { mutableStateOf<CompanionListing?>(null) }

    LaunchedEffect(peerCallState) {
        if (peerCallState is PeerCallUiState.Idle) {
            isPeerCallMinimized = false
        }
    }

    LaunchedEffect(myProfileState, settings.hasCompletedOnboarding) {
        val state = myProfileState
        if (state is UiState.Success && state.data == null) {
            if (!settings.hasCompletedOnboarding) {
                showOnboardingTour = true
            } else {
                showOnboardingModal = true
            }
        }
    }

    LaunchedEffect(actionNotice) {
        val msg = actionNotice
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearNotice()
        }
    }

    val myProfile = (myProfileState as? UiState.Success)?.data
    val effectiveDisplayName = myProfile?.displayName?.ifBlank { currentUserName } ?: currentUserName
    val blockedIds = (privateSettingsState as? UiState.Success)?.data?.blockedUserIds.orEmpty()
    val allChats = (chatsState as? UiState.Success)?.data.orEmpty()
    val allMutualMatches = (mutualMatchesState as? UiState.Success)?.data.orEmpty()
    val allFriendRequests = (friendRequestsState as? UiState.Success)?.data.orEmpty()
    val allBookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val allListings = (listingsState as? UiState.Success)?.data.orEmpty()
    val hostedListings = (myHostedListingsState as? UiState.Success)?.data.orEmpty()
    val allMatchCandidates = (matchCandidatesState as? UiState.Success)?.data.orEmpty()
    val savedMatchProfiles = remember(settings.savedMatchIds, allMatchCandidates, allMutualMatches) {
        (allMutualMatches + allMatchCandidates + SampleSeedData.starterMatchProfiles)
            .distinctBy { it.userId }
            .filter { it.userId in settings.savedMatchIds }
    }
    val favoriteListings = remember(settings.favoriteListingIds, allListings) {
        allListings.filter { it.id in settings.favoriteListingIds }
    }
    val groupCandidates = remember(allMutualMatches, allChats) {
        (allMutualMatches + SampleSeedData.starterMatchProfiles)
            .distinctBy { it.userId }
            .filter { it.userId != currentUserId }
    }
    val activeChat = allChats.firstOrNull { it.id == selectedChatId }
    val chatInfoRoom = allChats.firstOrNull { it.id == chatInfoChatId }
    val activeMessagesList = (activeMessagesState as? UiState.Success)?.data.orEmpty()
    val isTabletWidth = LocalConfiguration.current.screenWidthDp >= 600
    val matchesCount = allMutualMatches.size
    val chatsCount = allChats.size
    val friendsCount = remember(allChats, allMutualMatches, allFriendRequests) {
        val uids = mutableSetOf<String>()
        allMutualMatches.forEach { if (it.userId != currentUserId) uids += it.userId }
        allFriendRequests.filter { it.status == "ACCEPTED" }.forEach {
            val peer = if (it.fromUserId == currentUserId) it.toUserId else it.fromUserId
            if (peer != currentUserId) uids += peer
        }
        allChats.forEach { room ->
            room.memberUids.firstOrNull { it != currentUserId }?.let { uids += it }
        }
        SampleSeedData.starterMatchProfiles.forEach { if (it.userId != currentUserId) uids += it.userId }
        uids.size
    }
    val unreadNotificationCount = notificationsState.count { !it.isRead }
    val pendingRequestCount = allFriendRequests.count { it.toUserId == currentUserId && it.status == "PENDING" }
    val bookingEarningsInr = allBookings
        .filter { it.sellerId == currentUserId && (it.status == "CONFIRMED" || it.status == "COMPLETED") }
        .sumOf { it.totalInr }
    val walletBalanceInr = (settings.walletBalanceAdjustmentInr + bookingEarningsInr).coerceAtLeast(0)

    val privateSettingsData = (privateSettingsState as? UiState.Success)?.data

    BondChatTheme(darkTheme = settings.darkTheme, accentColorKey = settings.accentColorKey) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!settings.safetyOnboardingCompleted || showSafetyGateReplay) {
                when (safetyStep) {
                    "RESTRICTED" -> AccessRestrictedFullScreen(
                        onCloseApp = { (context as? android.app.Activity)?.finish() },
                        onRetryDob = { safetyStep = "AGE" }
                    )
                    "AGREEMENT" -> SafetyAgreementFullScreen(
                        onBack = { safetyStep = "AGE" },
                        onContinue = { safetyStep = "PRIVACY" }
                    )
                    "PRIVACY" -> PrivacyDataSummaryFullScreen(
                        onBack = { safetyStep = "AGREEMENT" },
                        onContinue = { safetyStep = "PERMISSIONS" }
                    )
                    "PERMISSIONS" -> SafetyPermissionsOnboardingFullScreen(
                        onBack = { safetyStep = "PRIVACY" },
                        onFinish = {
                            showSafetyGateReplay = false
                            safetyStep = "AGE"
                            vm.completeSafetyOnboarding()
                        }
                    )
                    else -> AgeGateFullScreen(
                        onVerifiedAdult = { safetyStep = "AGREEMENT" },
                        onUnderAgeExit = { safetyStep = "RESTRICTED" }
                    )
                }
            } else if (showOnboardingTour) {
                OnboardingFlowScreen(
                    onFinish = {
                        showOnboardingTour = false
                        showOnboardingModal = true
                        scope.launch { prefsStore.setOnboardingCompleted(true) }
                    }
                )
            } else if (incomingCallState != null && peerCallState is PeerCallUiState.Idle) {
                val incoming = incomingCallState!!
                IncomingCallFullScreen(
                    call = incoming,
                    onAccept = {
                        isPeerCallMinimized = false
                        vm.acceptIncomingCall(incoming)
                    },
                    onReject = { vm.rejectIncomingCall(incoming) },
                    onRemindMe = {
                        vm.rejectIncomingCall(incoming)
                        vm.showNotice("Reminder set to call ${incoming.callerName} back in 15 min")
                    },
                    onQuickMessage = {
                        vm.rejectIncomingCall(incoming)
                        vm.openChatWithUser(
                            peerUid = incoming.callerId,
                            peerName = incoming.callerName,
                            initialMessage = "Hey, I can't talk right now — I'll call you back soon!"
                        ) {}
                    }
                )
            } else if (peerCallState !is PeerCallUiState.Idle && !isPeerCallMinimized) {
                OngoingPeerCallScreen(
                    state = peerCallState,
                    onToggleMute = { vm.togglePeerCallMute() },
                    onToggleSpeaker = { vm.togglePeerCallSpeaker() },
                    onEndCall = { vm.endPeerAudioCall() },
                    onMinimizeToChat = { isPeerCallMinimized = true }
                )
            } else if (voicePersonaTarget != null) {
                LiveVoiceCallPanel(
                    personaName = voicePersonaTarget!!,
                    state = liveVoiceState,
                    onStartVoice = { persona -> vm.startLiveVoiceConversation(persona) },
                    onToggleMute = { vm.toggleLiveMute() },
                    onToggleSpeaker = { vm.toggleLiveSpeaker() },
                    onMinimizeToChat = { voicePersonaTarget = null },
                    onEndCall = {
                        vm.stopLiveVoiceConversation()
                        voicePersonaTarget = null
                    }
                )
            } else if (showNotificationsScreen) {
                NotificationsScreen(
                    notifications = notificationsState,
                    onBack = { showNotificationsScreen = false },
                    onMarkAllRead = { ids -> vm.markNotificationsRead(ids) },
                    onNotificationClick = { item ->
                        vm.markNotificationsRead(listOf(item.id))
                        showNotificationsScreen = false
                        when (item.category) {
                            "REQUESTS" -> showFriendRequestsScreen = true
                            "BOOKINGS" -> navController.navigate(BondRoutes.RENT)
                            else -> if (item.targetPeerUid.isNotBlank()) {
                                vm.openChatWithUser(item.targetPeerUid, item.targetPeerName) {}
                            }
                        }
                    }
                )
            } else if (showFriendRequestsScreen) {
                FriendRequestsScreen(
                    currentUserId = currentUserId,
                    requestsState = friendRequestsState,
                    onBack = { showFriendRequestsScreen = false },
                    onAcceptRequest = { req ->
                        showFriendRequestsScreen = false
                        vm.acceptFriendRequest(req)
                    },
                    onDeclineRequest = { req -> vm.declineFriendRequest(req) },
                    onCancelRequest = { req -> vm.cancelFriendRequest(req) },
                    onSendRequest = { profile -> vm.sendFriendRequest(profile) }
                )
            } else if (showMyQrScreen) {
                MyQrCodeScreen(
                    userId = currentUserId,
                    displayName = effectiveDisplayName,
                    photoUrl = myProfile?.photoUrl.orEmpty(),
                    onBack = { showMyQrScreen = false },
                    onOpenQrScanner = {
                        showMyQrScreen = false
                        showScanQrScreen = true
                    },
                    onAddFriendByCode = { code -> vm.addFriendByBondId(code) {} },
                    onCopyNotice = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            } else if (showScanQrScreen) {
                ScanQrCodeFullScreen(
                    onBack = { showScanQrScreen = false },
                    onOpenMyQr = {
                        showScanQrScreen = false
                        showMyQrScreen = true
                    },
                    onQrScanned = { code ->
                        showScanQrScreen = false
                        vm.addFriendByBondId(code) {}
                    }
                )
            } else if (showCallsHistoryScreen) {
                CallsHistoryFullScreen(
                    currentUserId = currentUserId,
                    callLogs = (callLogsState as? UiState.Success)?.data.orEmpty(),
                    friends = groupCandidates,
                    onBack = { showCallsHistoryScreen = false },
                    onStartAudioCall = { peerUid, peerName ->
                        showCallsHistoryScreen = false
                        isPeerCallMinimized = false
                        vm.startPeerAudioCall(peerUid, peerName)
                    }
                )
            } else if (showNewGroupScreen) {
                NewGroupFullScreen(
                    candidates = groupCandidates,
                    onBack = { showNewGroupScreen = false },
                    onCreateGroup = { title, selectedMembers, groupPhotoUrl ->
                        vm.createGroupChat(title, selectedMembers, groupPhotoUrl) {
                            showNewGroupScreen = false
                        }
                    }
                )
            } else if (showWallpaperThemeScreen) {
                WallpaperThemeFullScreen(
                    currentAccentKey = settings.accentColorKey,
                    currentWallpaper = settings.chatWallpaper,
                    onBack = { showWallpaperThemeScreen = false },
                    onApply = { accentKey, wallpaper ->
                        vm.setThemeAndWallpaper(accentKey, wallpaper)
                        showWallpaperThemeScreen = false
                    }
                )
            } else if (showNotificationSettingsScreen) {
                NotificationSettingsFullScreen(
                    settings = settings,
                    onBack = { showNotificationSettingsScreen = false },
                    onToggleSetting = { key, enabled -> vm.updateNotificationSetting(key, enabled) },
                    onSelectRingtone = { tone -> vm.setCallRingtone(tone) }
                )
            } else if (showAccountVerificationScreen) {
                AccountVerificationFullScreen(
                    currentUserId = currentUserId,
                    selfieDone = settings.verificationSelfieDone,
                    verificationStatus = privateSettingsData?.verificationStatus ?: "NONE",
                    isVerified = myProfile?.verified == true,
                    onBack = { showAccountVerificationScreen = false },
                    onCompleteSelfie = { vm.markVerificationSelfieDone() },
                    onSubmitGovernmentId = { url -> vm.submitIdVerification(url) }
                )
            } else if (showAddMoneyScreen) {
                AddMoneyFullScreen(
                    currentBalanceInr = walletBalanceInr,
                    defaultUpiId = settings.userUpiId,
                    onBack = { showAddMoneyScreen = false },
                    onProceedToPay = { amount, methodLabel ->
                        vm.topUpWallet(amount, methodLabel)
                        showAddMoneyScreen = false
                    }
                )
            } else if (showInviteEarnScreen) {
                InviteEarnFullScreen(
                    displayName = effectiveDisplayName,
                    joinedCount = settings.inviteFriendsJoinedCount,
                    rewardsEarnedInr = settings.referralBonusEarnedInr,
                    onBack = { showInviteEarnScreen = false },
                    onClaimCode = { code, ownCode -> vm.claimReferralCode(code, ownCode) },
                    onNotice = { msg -> vm.showNotice(msg) }
                )
            } else if (showCloseFriendsScreen) {
                CloseFriendsFullScreen(
                    currentUserId = currentUserId,
                    mutualMatches = allMutualMatches,
                    friendRequests = allFriendRequests,
                    chats = allChats,
                    savedCloseFriendIds = settings.closeFriendIds,
                    onBack = { showCloseFriendsScreen = false },
                    onSaveCloseFriends = { ids -> vm.saveCloseFriends(ids) }
                )
            } else if (showChatBackupScreen) {
                ChatBackupFullScreen(
                    settings = settings,
                    userEmail = currentUserEmail,
                    totalChatsCount = allChats.size,
                    onBack = { showChatBackupScreen = false },
                    onUpdateSettings = { e2e, freq, wifi, vids ->
                        vm.updateBackupSettings(e2e, freq, wifi, vids)
                    },
                    onRunBackupNow = { chatsCnt, msgsCnt ->
                        vm.runCloudBackupNow(chatsCnt, msgsCnt)
                    }
                )
            } else if (showAvailabilityScreen) {
                AvailabilityFullScreen(
                    initialAvailableDates = settings.hostAvailableDates,
                    bookedDates = settings.hostBookedDates,
                    initialAvailableSlots = settings.hostAvailableSlots,
                    bookedSlot = settings.hostBookedSlot,
                    onBack = { showAvailabilityScreen = false },
                    onSaveSchedule = { dates, slots ->
                        vm.saveAvailabilitySchedule(dates, slots)
                    }
                )
            } else if (showTransactionsScreen) {
                TransactionsFullScreen(
                    bookings = allBookings,
                    customEntries = settings.customWalletEntries,
                    onBack = { showTransactionsScreen = false },
                    customerName = effectiveDisplayName,
                    onNotify = { msg -> vm.showNotice(msg) }
                )
            } else if (showGlobalSearchScreen) {
                GlobalSearchFullScreen(
                    profiles = allMatchCandidates + allMutualMatches,
                    chats = allChats,
                    listings = allListings,
                    onBack = { showGlobalSearchScreen = false },
                    onAddFriend = { person -> vm.sendFriendRequest(person) },
                    onOpenChatWithUser = { person ->
                        showGlobalSearchScreen = false
                        vm.openChatWithUser(person.userId, person.displayName) {}
                    },
                    onOpenChatRoom = { roomId ->
                        showGlobalSearchScreen = false
                        vm.selectChat(roomId)
                    },
                    onOpenBookingForListing = { listing ->
                        showGlobalSearchScreen = false
                        navController.navigate(BondRoutes.RENT) {
                            popUpTo(BondRoutes.CHATS) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            } else if (showLanguageRegionScreen) {
                LanguageRegionFullScreen(
                    settings = settings,
                    onBack = { showLanguageRegionScreen = false },
                    onSavePreferences = { langCode, region, currency ->
                        vm.saveLanguageRegion(langCode, region, currency)
                    }
                )
            } else if (showStorageDataScreen) {
                StorageAndDataFullScreen(
                    settings = settings,
                    onBack = { showStorageDataScreen = false },
                    onClearCache = { vm.clearStorageCache() },
                    onUpdateQuality = { q -> vm.updateStorageSetting(mediaUploadQuality = q) },
                    onToggleMobileAuto = { v -> vm.updateStorageSetting(autoDownloadMobile = v) },
                    onToggleWifiAuto = { v -> vm.updateStorageSetting(autoDownloadWifi = v) },
                    onToggleLessDataCalls = { v -> vm.updateStorageSetting(lessDataForCalls = v) },
                    onResetNetworkStats = { vm.resetNetworkStats() }
                )
            } else if (showStatusPrivacyScreen) {
                StatusPrivacyFullScreen(
                    settings = settings,
                    onBack = { showStatusPrivacyScreen = false },
                    onOpenCloseFriends = {
                        showStatusPrivacyScreen = false
                        showCloseFriendsScreen = true
                    },
                    onSavePrivacy = { mode, excluded, only, replies, screenshot, muted ->
                        vm.saveStatusPrivacy(mode, excluded, only, replies, screenshot, muted)
                    }
                )
            } else if (activeStatusViewersStory != null) {
                val viewersStory = activeStatusViewersStory!!
                StatusViewersFullScreen(
                    story = viewersStory,
                    onBack = { activeStatusViewersStory = null },
                    onDeleteStory = {
                        vm.showNotice("Status update removed")
                    },
                    onOpenViewerChat = { viewer ->
                        activeStatusViewersStory = null
                        vm.openChatWithUser(viewer.userId, viewer.displayName) {}
                    }
                )
            } else if (showRentalInquiriesScreen) {
                RentalInquiriesFullScreen(
                    onBack = { showRentalInquiriesScreen = false },
                    onOpenChat = { peerUid, peerName, prefill ->
                        showRentalInquiriesScreen = false
                        vm.openChatWithUser(peerUid, peerName, prefill) {}
                    },
                    onScheduleVisitForTitle = { title ->
                        showRentalInquiriesScreen = false
                        val matched = SampleSeedData.starterRentHubItems.firstOrNull {
                            it.title.contains(title, ignoreCase = true)
                        } ?: SampleSeedData.starterRentHubItems.first()
                        activeScheduleVisitItem = matched
                    }
                )
            } else if (showCouponsScreen) {
                CouponsOffersFullScreen(
                    appliedCouponCode = settings.appliedCouponCode,
                    onBack = { showCouponsScreen = false },
                    onApplyCoupon = { code -> vm.applyCouponCode(code) }
                )
            } else if (showAnalyticsScreen) {
                AnalyticsEarningsFullScreen(
                    totalEarningsInr = bookingEarningsInr.coerceAtLeast(18450),
                    onBack = { showAnalyticsScreen = false },
                    onOpenTopListing = {
                        showAnalyticsScreen = false
                        showHostDashboardScreen = true
                    }
                )
            } else if (showTrustedContactsScreen) {
                TrustedContactsFullScreen(
                    contactEntries = settings.trustedContactsEntries,
                    onBack = { showTrustedContactsScreen = false },
                    onSaveEntries = { entries -> vm.saveTrustedContacts(entries) },
                    onSendTestAlert = { vm.showNotice("Test SOS alert sent to your safety circle") }
                )
            } else if (showAccountRemovalScreen) {
                AccountRemovalFullScreen(
                    isCurrentlyDeactivated = settings.accountDeactivated,
                    onBack = { showAccountRemovalScreen = false },
                    onToggleDeactivate = { deact -> vm.setAccountDeactivated(deact) },
                    onRequestPermanentDelete = { reason ->
                        showAccountRemovalScreen = false
                        vm.showNotice("Deletion request logged${if (reason.isNotBlank()) " ($reason)" else ""}. Signing out...")
                        vm.endPeerAudioCall()
                        vm.stopLiveVoiceConversation()
                        signOutUser(credentialManager, scope)
                    }
                )
            } else if (giftSheetRecipient != null) {
                val targetName = giftSheetRecipient!!
                SendGiftFullScreen(
                    recipientName = targetName,
                    walletBalanceInr = walletBalanceInr,
                    onBack = { giftSheetRecipient = null },
                    onAddMoney = {
                        giftSheetRecipient = null
                        showAddMoneyScreen = true
                    },
                    onSendGift = { giftName, amountInr, note ->
                        vm.sendAudioRoomGift(targetName, amountInr, giftName)
                        if (note.isNotBlank()) {
                            vm.showNotice("Note sent with $giftName: \"$note\"")
                        }
                        giftSheetRecipient = null
                    }
                )
            } else if (showStartVoiceRoomScreen) {
                StartVoiceRoomFullScreen(
                    hostName = effectiveDisplayName,
                    onBack = { showStartVoiceRoomScreen = false },
                    onLaunchRoom = { newRoom ->
                        customVoiceRooms.add(0, newRoom)
                        showStartVoiceRoomScreen = false
                        if (newRoom.isLive) {
                            activeVoiceRoom = newRoom
                            showLiveAudioRoomScreen = true
                        } else {
                            showVoiceRoomsHubScreen = true
                            vm.showNotice("Room '${newRoom.title}' scheduled ✓")
                        }
                    }
                )
            } else if (showVoiceRoomsHubScreen) {
                VoiceRoomsHubFullScreen(
                    customRooms = customVoiceRooms,
                    onBack = { showVoiceRoomsHubScreen = false },
                    onOpenStartRoom = {
                        showVoiceRoomsHubScreen = false
                        showStartVoiceRoomScreen = true
                    },
                    onJoinRoom = { room ->
                        activeVoiceRoom = room
                        showVoiceRoomsHubScreen = false
                        showLiveAudioRoomScreen = true
                    },
                    onOpenBlindMatch = {
                        showVoiceRoomsHubScreen = false
                        showBlindMatchScreen = true
                    },
                    onNotify = { msg -> vm.showNotice(msg) }
                )
            } else if (showBlindMatchScreen) {
                BlindMatchVoiceFullScreen(
                    onBack = { showBlindMatchScreen = false },
                    onMatchRevealed = { revealedName ->
                        showBlindMatchScreen = false
                        vm.openChatWithUser("demo_ananya", revealedName, "Hey $revealedName! We just unlocked from Blind Match 💜") {}
                    },
                    onNotify = { msg -> vm.showNotice(msg) }
                )
            } else if (showAiCoachScreen) {
                BondChatAiCoachFullScreen(
                    onBack = { showAiCoachScreen = false },
                    onAskCoach = { prompt, onChunk, onComplete ->
                        vm.askAiCoach(prompt, onChunk, onComplete)
                    },
                    onCopyOrSendSuggestion = { idea ->
                        val targetRoom = activeChat
                        if (targetRoom != null) {
                            vm.sendChatMessage(targetRoom, idea, "TEXT")
                            showAiCoachScreen = false
                            vm.showNotice("Sent to chat ✓")
                        } else {
                            vm.showNotice("Copied to clipboard — paste in any chat! ✓")
                        }
                    },
                    onNotify = { msg -> vm.showNotice(msg) }
                )
            } else if (showOfflineScreen) {
                OfflineStatusFullScreen(
                    onBack = { showOfflineScreen = false },
                    onViewSavedChats = {
                        showOfflineScreen = false
                        navController.navigate(BondRoutes.CHATS)
                    },
                    onNotify = { msg -> vm.showNotice(msg) }
                )
            } else if (showPermissionsSetupScreen) {
                PermissionsSetupFullScreen(
                    onBack = { showPermissionsSetupScreen = false },
                    onEnterApp = { showPermissionsSetupScreen = false }
                )
            } else if (showWhatsNewScreen) {
                WhatsNewFullScreen(
                    onBack = { showWhatsNewScreen = false },
                    onOpenVoiceRooms = {
                        showWhatsNewScreen = false
                        showVoiceRoomsHubScreen = true
                    },
                    onOpenAiCoach = {
                        showWhatsNewScreen = false
                        showAiCoachScreen = true
                    }
                )
            } else if (showVerificationTimelineScreen) {
                VerificationStatusTimelineFullScreen(
                    verificationStatus = privateSettingsData?.verificationStatus ?: "NONE",
                    selfieDone = settings.verificationSelfieDone,
                    onBack = { showVerificationTimelineScreen = false },
                    onNotify = { msg -> vm.showNotice(msg) }
                )
            } else if (showLiveAudioRoomScreen) {
                val room = activeVoiceRoom
                LiveAudioRoomFullScreen(
                    roomTitle = room?.title ?: "Late Night Chai & Music",
                    hostLabel = "Hosted by ${room?.hostName ?: "Ananya Sharma"}",
                    listenerCount = room?.listenerCount ?: 284,
                    onBack = { showLiveAudioRoomScreen = false },
                    onSendGift = { hostName, amt -> vm.sendAudioRoomGift(hostName, amt) },
                    onOpenGiftSheet = { hostName -> giftSheetRecipient = hostName },
                    onNotify = { msg -> vm.showNotice(msg) }
                )
            } else if (breakIceTarget != null) {
                val target = breakIceTarget!!
                BreakTheIceFullScreen(
                    matchProfile = target,
                    onBack = { breakIceTarget = null },
                    onSendMessage = { profile, msg ->
                        breakIceTarget = null
                        vm.openChatWithUser(profile.userId, profile.displayName, msg) {}
                    }
                )
            } else if (publicProfileTarget != null) {
                val profile = publicProfileTarget!!
                PublicUserProfileFullScreen(
                    profile = profile,
                    onBack = { publicProfileTarget = null },
                    onAddFriend = { person -> vm.sendFriendRequest(person) },
                    onMessage = { person ->
                        publicProfileTarget = null
                        vm.openChatWithUser(person.userId, person.displayName) {}
                    },
                    onCall = { person ->
                        publicProfileTarget = null
                        isPeerCallMinimized = false
                        vm.startPeerAudioCall(person.userId, person.displayName)
                    },
                    onBreakTheIce = { person ->
                        publicProfileTarget = null
                        breakIceTarget = person
                    }
                )
            } else if (activeRentalAgreementItem != null) {
                val agItem = activeRentalAgreementItem!!
                val agId = "AG-${(agItem.id.hashCode().let { if (it < 0) -it else it } % 8999) + 1000}"
                RentalAgreementFullScreen(
                    item = agItem,
                    tenantName = effectiveDisplayName,
                    alreadySigned = agId in settings.signedAgreementIds,
                    onBack = { activeRentalAgreementItem = null },
                    onSignAgreement = { signedId -> vm.signRentalAgreement(signedId) }
                )
            } else if (activeScheduleVisitItem != null) {
                val visitItem = activeScheduleVisitItem!!
                ScheduleVisitFullScreen(
                    item = visitItem,
                    onBack = { activeScheduleVisitItem = null },
                    onConfirmVisit = { item, slot ->
                        vm.bookRentalPropertyVisit(item, slot)
                    }
                )
            } else if (showPostRentalListingScreen) {
                PostRentalListingFullScreen(
                    settings = settings,
                    currentUserId = currentUserId,
                    currentUserName = effectiveDisplayName,
                    onBack = { showPostRentalListingScreen = false },
                    onSaveDraft = { title, cat, price, billing, loc, desc ->
                        vm.saveListingDraft(title, cat, price, billing, loc, desc)
                    },
                    onPublishListing = { listing ->
                        vm.publishListing(listing)
                        vm.clearListingDraft()
                    }
                )
            } else if (confirmedBookingReceipt != null) {
                val receipt = confirmedBookingReceipt!!
                BookingConfirmedFullScreen(
                    booking = receipt,
                    onBack = { confirmedBookingReceipt = null },
                    onMessageHost = {
                        confirmedBookingReceipt = null
                        vm.openChatWithUser(
                            receipt.sellerId,
                            receipt.sellerName,
                            "Hi ${receipt.sellerName}! Looking forward to our meetup (${receipt.dateLabel})."
                        ) {}
                    }
                )
            } else if (reportAccountTarget != null) {
                val rep = reportAccountTarget!!
                ReportAccountFullScreen(
                    targetName = rep.name,
                    targetSubtitle = rep.subtitle,
                    onBack = { reportAccountTarget = null },
                    onSubmitReport = { reason, details, alsoBlock ->
                        vm.submitReport(rep.id, rep.type, reason, details)
                        if (alsoBlock && rep.type == "USER") {
                            vm.blockUser(rep.id)
                        }
                        reportAccountTarget = null
                    }
                )
            } else if (liveLocationChat != null) {
                val locChat = liveLocationChat!!
                val locPeerName = locChat.participantNames.entries.firstOrNull { it.key != currentUserId }?.value
                    ?: locChat.groupTitle.ifBlank { "Friend" }
                LiveLocationFullScreen(
                    peerName = locPeerName,
                    onBack = { liveLocationChat = null },
                    onShareLocationMessage = { durationLabel, lat, lng ->
                        val mapsUrl = "https://maps.google.com/?q=$lat,$lng"
                        vm.sendChatMessage(
                            locChat,
                            "📍 Live Location shared ($durationLabel)\nLat: ${"%.5f".format(lat)}, Lng: ${"%.5f".format(lng)}\n$mapsUrl",
                            "LOCATION",
                            "Live Pin ($durationLabel)"
                        )
                        liveLocationChat = null
                    },
                    onStopSharing = {
                        vm.sendChatMessage(locChat, "Live location sharing ended.", "LOCATION", "Sharing Stopped")
                        liveLocationChat = null
                    }
                )
            } else if (showBlockedUsersScreen) {
                BlockedUsersScreen(
                    blockedUserIds = blockedIds,
                    onBack = { showBlockedUsersScreen = false },
                    onUnblockUser = { uid -> vm.blockUser(uid) },
                    onBlockUserById = { uid -> vm.blockUser(uid) }
                )
            } else if (showSafetyCenterScreen) {
                SafetyHelpCenterScreen(
                    onBack = { showSafetyCenterScreen = false },
                    onTriggerSos = {
                        vm.submitReport("emergency_sos", "SOS", "Emergency SOS Triggered", "User triggered Emergency SOS alert")
                    },
                    onSubmitReport = { targetId, reason, details ->
                        vm.submitReport(targetId, "USER", reason, details)
                    },
                    onOpenLiveSupport = {
                        showSafetyCenterScreen = false
                        vm.openChatWithUser("demo_sunita", "BondChat Safety Support", "Hi Support Team, I need safety assistance.") {}
                    }
                )
            } else if (showPlusScreen) {
                BondChatPlusScreen(
                    isPlusMember = settings.isPlusMember,
                    currentPlan = settings.plusPlanLabel,
                    walletBalanceInr = walletBalanceInr,
                    appliedCouponCode = settings.appliedCouponCode,
                    hideOnlineStatus = settings.hideOnlineStatus,
                    onApplyCoupon = { code -> vm.applyCouponCode(code) },
                    onToggleHideOnline = { hidden -> vm.setHideOnlineStatus(hidden) },
                    onOpenAiCoach = {
                        showPlusScreen = false
                        showAiCoachScreen = true
                    },
                    onOpenBlindMatch = {
                        showPlusScreen = false
                        showBlindMatchScreen = true
                    },
                    onBack = { showPlusScreen = false },
                    onUpgrade = { planLabel ->
                        vm.upgradeToPlus(planLabel)
                        showPlusScreen = false
                    }
                )
            } else if (showTwoFactorScreen) {
                TwoFactorAuthFullScreen(
                    onBack = { showTwoFactorScreen = false },
                    onSaved = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                )
            } else if (showPayoutMethodsScreen) {
                PayoutMethodsFullScreen(
                    onBack = { showPayoutMethodsScreen = false },
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            } else if (showMatchBoostScreen) {
                MatchBoostFullScreen(
                    displayName = effectiveDisplayName,
                    city = myProfile?.city ?: "Agartala",
                    walletBalanceInr = walletBalanceInr,
                    onBack = { showMatchBoostScreen = false },
                    onActivateBoost = { plan ->
                        showMatchBoostScreen = false
                        scope.launch { snackbarHostState.showSnackbar("${plan.title} activated! Your profile is now boosted.") }
                    }
                )
            } else if (showFriendsNearbyScreen) {
                val pendingReqList = allFriendRequests.filter { it.status == "PENDING" }
                val nearbyUsers = (matchCandidatesState as? UiState.Success)?.data ?: emptyList()
                FriendsAndNearbyFullScreen(
                    city = myProfile?.city ?: "Agartala",
                    pendingRequests = pendingReqList,
                    nearbyProfiles = nearbyUsers,
                    onBack = { showFriendsNearbyScreen = false },
                    onAcceptRequest = { req -> vm.acceptFriendRequest(req) },
                    onDeclineRequest = { req -> vm.declineFriendRequest(req) },
                    onAddFriend = { uid, name ->
                        vm.openChatWithUser(uid, name, "Hi $name! Saw you nearby on BondChat.") {}
                        showFriendsNearbyScreen = false
                    }
                )
            } else if (showNearbyMapScreen) {
                NearbyMapExplorerFullScreen(
                    onBack = { showNearbyMapScreen = false },
                    onViewPin = { title, category ->
                        showNearbyMapScreen = false
                        if (category == "Singles") {
                            navController.navigate(BondRoutes.MATCH)
                        } else {
                            navController.navigate(BondRoutes.RENT)
                        }
                        scope.launch { snackbarHostState.showSnackbar("Opened $title ($category)") }
                    },
                    onShareLiveLocation = { snap ->
                        if (snap.city.isNotBlank()) {
                            val base = myProfile ?: UserProfile(displayName = currentUserName)
                            vm.saveProfile(base.copy(city = snap.city))
                        }
                        val firstChat = allChats.firstOrNull()
                        if (firstChat != null) {
                            vm.sendChatMessage(
                                firstChat,
                                com.example.core.LocationHelper.formatLocationShareMessage(snap, "Live Map Location"),
                                "LOCATION",
                                snap.addressLabel.take(60)
                            )
                            scope.launch { snackbarHostState.showSnackbar("Live location shared in chat: ${snap.addressLabel}") }
                        } else {
                            scope.launch { snackbarHostState.showSnackbar("Live GPS updated: ${snap.addressLabel}") }
                        }
                    }
                )
            } else if (showFindFlatmateScreen) {
                FindFlatmateFullScreen(
                    city = myProfile?.city ?: "Agartala",
                    onBack = { showFindFlatmateScreen = false },
                    onConnect = { name, rentSplit ->
                        scope.launch { snackbarHostState.showSnackbar("Connection request sent to $name (₹$rentSplit/mo split)!") }
                    }
                )
            } else if (showSupportTicketScreen) {
                val allBookings = (bookingsState as? UiState.Success)?.data ?: emptyList()
                SupportTicketFullScreen(
                    bookings = allBookings,
                    onBack = { showSupportTicketScreen = false },
                    onSubmitTicket = { targetId, issueType, details ->
                        vm.submitReport(targetId, "BOOKING", issueType, details)
                        showSupportTicketScreen = false
                        scope.launch { snackbarHostState.showSnackbar("Support ticket submitted! Average resolution under 4 hours.") }
                    }
                )
            } else if (showChatPrivacyScreen) {
                ChatPrivacyFullScreen(
                    hideOnlineStatus = settings.hideOnlineStatus,
                    disappearing24h = settings.defaultDisappearing24h,
                    onToggleHideOnline = { vm.setHideOnlineStatus(it) },
                    onToggleDisappearing24h = { vm.setDefaultDisappearing24h(it) },
                    onOpenCloseFriends = {
                        showChatPrivacyScreen = false
                        showCloseFriendsScreen = true
                    },
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = { showChatPrivacyScreen = false }
                )
            } else if (showSafetyCheckInScreen) {
                SafetyCheckInFullScreen(
                    onTriggerSos = { details ->
                        vm.submitReport(currentUserId, "USER", "emergency_sos", details)
                    },
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = { showSafetyCheckInScreen = false }
                )
            } else if (showReferralRewardsScreen) {
                ReferralRewardsFullScreen(
                    referralCode = "BOND-${currentUserId.take(6).uppercase()}",
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = { showReferralRewardsScreen = false }
                )
            } else if (showMyBadgesScreen) {
                val profileName = (myProfileState as? UiState.Success)?.data?.displayName ?: currentUserName
                MyBadgesFullScreen(
                    displayName = profileName,
                    onBack = { showMyBadgesScreen = false }
                )
            } else if (showThemeStudioScreen) {
                ThemeStudioFullScreen(
                    isDarkTheme = settings.darkTheme,
                    accentColorKey = settings.accentColorKey,
                    onSaveTheme = { dark, accentKey, _ ->
                        vm.toggleDarkTheme(dark)
                        vm.setThemeAndWallpaper(accentKey, settings.chatWallpaper)
                    },
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = { showThemeStudioScreen = false }
                )
            } else if (showCallSettingsScreen) {
                CallSettingsFullScreen(
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = { showCallSettingsScreen = false }
                )
            } else if (showScheduledMessagesScreen) {
                ScheduledMessagesFullScreen(
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = { showScheduledMessagesScreen = false }
                )
            } else if (showEventPartnersScreen) {
                EventPartnersFullScreen(
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = { showEventPartnersScreen = false }
                )
            } else if (activeAlarmBookingId != null) {
                val alarmBooking = allBookings.firstOrNull { it.id == activeAlarmBookingId }
                if (alarmBooking != null) {
                    val rate = (listingsState as? UiState.Success)?.data
                        ?.firstOrNull { it.id == alarmBooking.listingId }?.hourlyRateInr
                        ?: (alarmBooking.totalInr / alarmBooking.hours.coerceAtLeast(1)).coerceAtLeast(299)
                    SessionTimeUpAlarmFullScreen(
                        booking = alarmBooking,
                        soundConfig = bookingSoundConfig,
                        extendFeeInr = (rate / 2).coerceAtLeast(149),
                        onStopAndComplete = { vm.stopAlarmAndCompleteSession(alarmBooking, earlyEnd = false) },
                        onExtend30Min = {
                            val opts = BookingSessionEngine.computeExtensionOptions(
                                alarmBooking,
                                vm.getOrCreateSessionState(alarmBooking),
                                allBookings,
                                bookingSessionsMap,
                                rate
                            )
                            opts.firstOrNull()?.let { opt ->
                                vm.extendActiveSession(alarmBooking, opt) {
                                    liveTimerTargetBooking = alarmBooking
                                }
                            }
                        }
                    )
                }
            } else if (cancelledSummaryTarget != null) {
                val cb = cancelledSummaryTarget!!
                BookingCancelledReleasedFullScreen(
                    booking = cb,
                    sessionState = vm.getOrCreateSessionState(cb),
                    onBackToPanel = {
                        cancelledSummaryTarget = null
                        showUserBookingPanel = true
                    },
                    onViewCalendar = {
                        cancelledSummaryTarget = null
                        showAvailabilityScreen = true
                    }
                )
            } else if (extendTargetBooking != null) {
                val eb = extendTargetBooking!!
                val session = vm.getOrCreateSessionState(eb)
                val hourlyRate = (listingsState as? UiState.Success)?.data
                    ?.firstOrNull { it.id == eb.listingId }?.hourlyRateInr
                    ?: (eb.totalInr / eb.hours.coerceAtLeast(1)).coerceAtLeast(299)
                val options = BookingSessionEngine.computeExtensionOptions(
                    eb, session, allBookings, bookingSessionsMap, hourlyRate
                )
                ExtendSessionFullScreen(
                    booking = eb,
                    sessionState = session,
                    options = options,
                    walletBalanceInr = walletBalanceInr,
                    onBack = { extendTargetBooking = null },
                    onAddMoney = {
                        extendTargetBooking = null
                        showAddMoneyScreen = true
                    },
                    onConfirmExtend = { opt ->
                        vm.extendActiveSession(eb, opt) {
                            extendTargetBooking = null
                            liveTimerTargetBooking = eb
                        }
                    }
                )
            } else if (liveTimerTargetBooking != null) {
                val tb = liveTimerTargetBooking!!
                LiveSessionTimerFullScreen(
                    booking = tb,
                    sessionState = vm.getOrCreateSessionState(tb),
                    nowMs = sessionClockMs,
                    soundConfig = bookingSoundConfig,
                    isPlusMember = settings.isPlusMember,
                    onBack = { liveTimerTargetBooking = null },
                    onOpenExtend = { extendTargetBooking = tb },
                    onOpenChat = {
                        val peerUid = if (tb.buyerId == currentUserId) tb.sellerId else tb.buyerId
                        val peerName = if (tb.buyerId == currentUserId) tb.sellerName else tb.buyerName
                        liveTimerTargetBooking = null
                        vm.openChatWithUser(peerUid, peerName, "Hi $peerName, checking in during our live session!") {}
                    },
                    onOpenSafety = {
                        liveTimerTargetBooking = null
                        showSafetyCheckInScreen = true
                    },
                    onOpenSounds = { showBookingSoundsScreen = true },
                    onEndEarly = {
                        vm.stopAlarmAndCompleteSession(tb, earlyEnd = true)
                        liveTimerTargetBooking = null
                        showUserBookingPanel = true
                    },
                    onTriggerTestAlarm = { vm.triggerTestAlarm(tb.id) }
                )
            } else if (otpMeetupTargetBooking != null) {
                val ob = otpMeetupTargetBooking!!
                ConfirmMeetupOtpFullScreen(
                    booking = ob,
                    sessionState = vm.getOrCreateSessionState(ob),
                    currentUserId = currentUserId,
                    onBack = { otpMeetupTargetBooking = null },
                    onVerifyOtp = { entered, onErr ->
                        vm.verifyMeetupOtpAndStartTimer(
                            booking = ob,
                            enteredPin = entered,
                            onVerified = {
                                otpMeetupTargetBooking = null
                                liveTimerTargetBooking = ob
                            },
                            onError = onErr
                        )
                    },
                    onRegenerateOtp = { vm.regenerateMeetupOtp(ob) },
                    onSharePinToChat = { pin ->
                        val peerUid = if (ob.buyerId == currentUserId) ob.sellerId else ob.buyerId
                        val peerName = if (ob.buyerId == currentUserId) ob.sellerName else ob.buyerName
                        vm.openChatWithUser(
                            peerUid,
                            peerName,
                            "🔐 My Meetup Start OTP for ${BookingSessionEngine.formatBookingCode(ob.id)} is: $pin"
                        ) {}
                        otpMeetupTargetBooking = null
                    }
                )
            } else if (incomingAlertTargetBooking != null) {
                val ib = incomingAlertTargetBooking!!
                IncomingBookingAlertFullScreen(
                    booking = ib,
                    soundConfig = bookingSoundConfig,
                    isBuyerPlusVerified = false,
                    onAcceptAndLock = {
                        vm.acceptIncomingBooking(ib) {
                            incomingAlertTargetBooking = null
                            otpMeetupTargetBooking = ib
                        }
                    },
                    onDecline = {
                        vm.declineIncomingBooking(ib) {
                            incomingAlertTargetBooking = null
                            cancelledSummaryTarget = ib
                        }
                    }
                )
            } else if (slotLockTargetListing != null) {
                val targetListing = slotLockTargetListing!!
                SlotLockBookingFullScreen(
                    listing = targetListing,
                    allBookings = allBookings,
                    sessions = bookingSessionsMap,
                    waitlistKeys = settings.waitlistSlotKeys,
                    onBack = { slotLockTargetListing = null },
                    onToggleWaitlist = { key -> vm.toggleSlotWaitlist(key) },
                    onBookSlot = { slot ->
                        vm.bookCompanion(
                            listing = targetListing,
                            dateLabel = slot.dateLabel,
                            hours = (slot.endHour24 - slot.startHour24).coerceIn(1, 12),
                            paymentMethod = "UPI",
                            upiId = settings.userUpiId
                        ) { booked ->
                            slotLockTargetListing = null
                            otpMeetupTargetBooking = booked
                        }
                    }
                )
            } else if (showBookingSoundsScreen) {
                BookingSoundsRingtonesFullScreen(
                    config = bookingSoundConfig,
                    onBack = { showBookingSoundsScreen = false },
                    onSaveConfig = { cfg -> vm.updateBookingSoundConfig(cfg) }
                )
            } else if (showBookingLogScreen) {
                BookingLogFullScreen(
                    bookings = allBookings,
                    sessions = bookingSessionsMap,
                    onBack = { showBookingLogScreen = false },
                    onOpenCalendar = {
                        showBookingLogScreen = false
                        showAvailabilityScreen = true
                    },
                    onSelectBooking = { b ->
                        val s = vm.getOrCreateSessionState(b)
                        showBookingLogScreen = false
                        when (s.phase) {
                            com.example.core.BookingPhase.ACTIVE -> liveTimerTargetBooking = b
                            com.example.core.BookingPhase.PENDING_ACCEPT -> incomingAlertTargetBooking = b
                            com.example.core.BookingPhase.CANCELLED, com.example.core.BookingPhase.DECLINED -> cancelledSummaryTarget = b
                            else -> otpMeetupTargetBooking = b
                        }
                    }
                )
            } else if (showUserBookingPanel) {
                val myBuyerBookings = remember(allBookings, currentUserId) {
                    allBookings.filter { it.buyerId == currentUserId || it.sellerId != currentUserId }
                }
                UserBookingPanelFullScreen(
                    currentUserId = currentUserId,
                    userBookings = myBuyerBookings,
                    sessions = bookingSessionsMap,
                    nowMs = sessionClockMs,
                    walletBalanceInr = walletBalanceInr,
                    waitlistCount = settings.waitlistSlotKeys.size,
                    onBack = { showUserBookingPanel = false },
                    onOpenOtp = { otpMeetupTargetBooking = it },
                    onOpenLiveTimer = { liveTimerTargetBooking = it },
                    onOpenExtend = { extendTargetBooking = it },
                    onCancelBooking = { b ->
                        vm.cancelBookingAndReleaseSlot(b) {
                            showUserBookingPanel = false
                            cancelledSummaryTarget = b
                        }
                    },
                    onOpenChatWithSeller = { b ->
                        showUserBookingPanel = false
                        vm.openChatWithUser(b.sellerId, b.sellerName, "Hi ${b.sellerName}, regarding booking ${BookingSessionEngine.formatBookingCode(b.id)}!") {}
                    },
                    onOpenBookingLog = { showBookingLogScreen = true },
                    onOpenSounds = { showBookingSoundsScreen = true },
                    onOpenWallet = {
                        showUserBookingPanel = false
                        showWalletScreen = true
                    },
                    onSwitchToSellerPanel = {
                        showUserBookingPanel = false
                        showSellerPanel = true
                    }
                )
            } else if (showSellerPanel) {
                val mySellerBookings = remember(allBookings, currentUserId) {
                    val own = allBookings.filter { it.sellerId == currentUserId }
                    own.ifEmpty { allBookings }
                }
                SellerListerPanelFullScreen(
                    sellerName = (myProfileState as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName,
                    isLive = settings.sellerIsLive,
                    hostedListings = hostedListings,
                    sellerBookings = mySellerBookings,
                    sessions = bookingSessionsMap,
                    soundConfig = bookingSoundConfig,
                    nowMs = sessionClockMs,
                    onBack = { showSellerPanel = false },
                    onToggleLive = { live -> vm.setSellerLiveStatus(live) },
                    onOpenIncomingAlert = { incomingAlertTargetBooking = it },
                    onOpenOtpVerifier = { otpMeetupTargetBooking = it },
                    onOpenLiveTimer = { liveTimerTargetBooking = it },
                    onOpenExtend = { extendTargetBooking = it },
                    onCancelBooking = { b ->
                        vm.cancelBookingAndReleaseSlot(b) {
                            showSellerPanel = false
                            cancelledSummaryTarget = b
                        }
                    },
                    onChatBuyer = { b ->
                        showSellerPanel = false
                        vm.openChatWithUser(b.buyerId, b.buyerName, "Hi ${b.buyerName}, update regarding booking ${BookingSessionEngine.formatBookingCode(b.id)}.") {}
                    },
                    onCreateListing = {
                        showSellerPanel = false
                        showCreateListingFromHost = true
                    },
                    onToggleListingActive = { listingId, active ->
                        vm.toggleHostListingActive(listingId, active)
                    },
                    onOpenBookingLog = { showBookingLogScreen = true },
                    onOpenSounds = { showBookingSoundsScreen = true },
                    onOpenApplyLister = {
                        showSellerPanel = false
                        listerDraft = listerApplication
                        showApplyListerScreen = true
                    },
                    onOpenAdminApproval = {
                        showSellerPanel = false
                        showAdminApprovalScreen = true
                    },
                    onSwitchToUserPanel = {
                        showSellerPanel = false
                        showUserBookingPanel = true
                    }
                )
            } else if (showApplyListerScreen) {
                ApplyAsListerFullScreen(
                    defaultName = effectiveDisplayName,
                    defaultCity = myProfile?.city?.ifBlank { "Agartala" } ?: "Agartala",
                    existingDraft = listerDraft ?: listerApplication,
                    onBack = { showApplyListerScreen = false },
                    onContinueToKyc = { draft ->
                        listerDraft = draft
                        vm.saveListerApplication(draft, notice = "")
                        showApplyListerScreen = false
                        showListerKycScreen = true
                    }
                )
            } else if (showListerKycScreen) {
                val activeDraft = listerDraft ?: listerApplication ?: ListerApplicationRecord(
                    applicantUid = currentUserId,
                    fullName = effectiveDisplayName,
                    city = myProfile?.city?.ifBlank { "Agartala" } ?: "Agartala"
                )
                ListerKycUploadFullScreen(
                    draft = activeDraft,
                    defaultUpi = settings.userUpiId.ifBlank { "${effectiveDisplayName.substringBefore(" ").lowercase()}@upi" },
                    onBack = {
                        showListerKycScreen = false
                        showApplyListerScreen = true
                    },
                    onSubmitApplication = { submitted ->
                        val pending = submitted.copy(status = ListerApprovalStatus.PENDING)
                        listerDraft = pending
                        vm.saveListerApplication(pending, notice = "KYC submitted for Admin Approval ✓")
                        showListerKycScreen = false
                        showAdminApprovalScreen = true
                    }
                )
            } else if (showAdminApprovalScreen) {
                val appRecord = listerApplication ?: listerDraft ?: ListerApplicationRecord(
                    id = "LST-204",
                    applicantUid = currentUserId,
                    fullName = effectiveDisplayName,
                    category = "1BHK Homes",
                    serviceTitle = "1BHK Home • Krishnanagar, ${myProfile?.city?.ifBlank { "Agartala" } ?: "Agartala"}",
                    city = myProfile?.city?.ifBlank { "Agartala" } ?: "Agartala",
                    rateInr = 12500,
                    rateUnit = "month",
                    aadhaarUploaded = true,
                    selfieVerified = true,
                    proofUploaded = true,
                    upiId = settings.userUpiId.ifBlank { "${effectiveDisplayName.substringBefore(" ").lowercase()}@upi" },
                    status = ListerApprovalStatus.PENDING
                )
                AdminApprovalFullScreen(
                    application = appRecord,
                    onBack = { showAdminApprovalScreen = false },
                    onReject = { rejected ->
                        vm.rejectListerApplication(rejected)
                        listerDraft = rejected.copy(status = ListerApprovalStatus.REJECTED)
                    },
                    onApproveAndActivate = { approved ->
                        vm.approveListerApplication(approved)
                        listerDraft = approved.copy(status = ListerApprovalStatus.APPROVED)
                    }
                )
            } else if (showFindMatchSpotlightScreen) {
                FindMatchSpotlightFullScreen(
                    city = myProfile?.city?.ifBlank { "Agartala" } ?: "Agartala",
                    onBack = { showFindMatchSpotlightScreen = false },
                    onNext = { showFindMatchSpotlightScreen = false },
                    onSkip = { showFindMatchSpotlightScreen = false }
                )
            } else if (showMasterAdminScreen) {
                if (!vm.isAdminUser) {
                    LaunchedEffect(Unit) {
                        showMasterAdminScreen = false
                        vm.showNotice("Personal Admin Panel is restricted to the owner account.")
                    }
                } else {
                    val pendingQueueCount = listerQueue.count {
                        it.status == com.example.core.QueueItemStatus.PENDING ||
                            it.status == com.example.core.QueueItemStatus.NEEDS_PROOF
                    }
                    val allReportsCount = (reportsState as? UiState.Success)?.data?.size ?: 0
                    MasterAdminDashboardFullScreen(
                        totalUsersCount = 14814 + managedUsers.size,
                        activeListersCount = 138 + listerQueue.count { it.status == com.example.core.QueueItemStatus.APPROVED },
                        pendingQueueCount = pendingQueueCount,
                        liveBookingsCount = allBookings.count { it.status != "CANCELLED" }.coerceAtLeast(1),
                        reportsCount = allReportsCount.coerceAtLeast(9),
                        platformBookingsLive = settings.platformBookingsLive,
                        onTogglePlatformLive = { live -> vm.setPlatformBookingsLive(live) },
                        onOpenManageUsers = {
                            showMasterAdminScreen = false
                            showManageUsersScreen = true
                        },
                        onOpenListerQueue = {
                            showMasterAdminScreen = false
                            showListerQueueScreen = true
                        },
                        onOpenListingsAndSlots = {
                            showMasterAdminScreen = false
                            showSellerPanel = true
                        },
                        onOpenEvidenceLocker = {
                            showMasterAdminScreen = false
                            showEvidenceLockerScreen = true
                        },
                        onOpenLiveSafetyTrace = {
                            showMasterAdminScreen = false
                            showLiveSafetyTraceScreen = true
                        },
                        onBack = { showMasterAdminScreen = false }
                    )
                }
            } else if (showListerQueueScreen) {
                ListerQueueFullScreen(
                    queue = listerQueue,
                    onBack = {
                        showListerQueueScreen = false
                        showMasterAdminScreen = true
                    },
                    onUpdateStatus = { id, status -> vm.updateListerQueueStatus(id, status) },
                    onInspect = { item ->
                        listerDraft = ListerApplicationRecord(
                            id = item.id,
                            applicantUid = currentUserId,
                            fullName = item.name,
                            category = item.category,
                            serviceTitle = "${item.category} • ${item.city}",
                            city = item.city,
                            rateInr = item.rateLabel.filter(Char::isDigit).toIntOrNull() ?: 499,
                            rateUnit = if (item.rateLabel.contains("mo")) "month" else "hour",
                            aadhaarUploaded = true,
                            selfieVerified = item.status != com.example.core.QueueItemStatus.NEEDS_PROOF,
                            proofUploaded = item.status != com.example.core.QueueItemStatus.NEEDS_PROOF,
                            upiId = "${item.name.substringBefore(" ").lowercase()}@upi",
                            status = when (item.status) {
                                com.example.core.QueueItemStatus.APPROVED -> ListerApprovalStatus.APPROVED
                                com.example.core.QueueItemStatus.REJECTED -> ListerApprovalStatus.REJECTED
                                else -> ListerApprovalStatus.PENDING
                            }
                        )
                        showListerQueueScreen = false
                        showAdminApprovalScreen = true
                    }
                )
            } else if (showManageUsersScreen) {
                ManageUsersFullScreen(
                    users = managedUsers,
                    onBack = {
                        showManageUsersScreen = false
                        showMasterAdminScreen = true
                    },
                    onUpdateUserStatus = { id, status -> vm.updateManagedUserStatus(id, status) }
                )
            } else if (showEvidenceLockerScreen) {
                EvidenceLockerFullScreen(
                    onBack = {
                        showEvidenceLockerScreen = false
                        showMasterAdminScreen = true
                    },
                    onFreezeAndBan = { uid ->
                        vm.freezeAndBanUserFromEvidence(uid)
                        showEvidenceLockerScreen = false
                        showManageUsersScreen = true
                    },
                    onDismissCase = {
                        vm.showNotice("Case dismissed and archived.")
                        showEvidenceLockerScreen = false
                        showMasterAdminScreen = true
                    },
                    onOpenLiveTrace = {
                        showEvidenceLockerScreen = false
                        showLiveSafetyTraceScreen = true
                    }
                )
            } else if (showLiveSafetyTraceScreen) {
                LiveSafetyTraceFullScreen(
                    partnerName = effectiveDisplayName,
                    onBack = {
                        showLiveSafetyTraceScreen = false
                        showMasterAdminScreen = true
                    }
                )
            } else if (showModerationCenterScreen) {
                val allReports = (reportsState as? UiState.Success)?.data ?: emptyList()
                ModerationCenterFullScreen(
                    isAdmin = vm.isAdminUser,
                    reports = allReports,
                    onResolveReport = { id, status -> vm.resolveReport(id, status) },
                    onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    onBack = { showModerationCenterScreen = false }
                )
            } else if (cancelBookingTarget != null) {
                val bookingToCancel = cancelBookingTarget!!
                CancelBookingFullScreen(
                    booking = bookingToCancel,
                    onKeepBooking = { cancelBookingTarget = null },
                    onConfirmCancel = { reason, refundInr ->
                        vm.cancelBookingAndReleaseSlot(bookingToCancel) {
                            cancelBookingTarget = null
                            cancelledSummaryTarget = bookingToCancel
                        }
                        scope.launch { snackbarHostState.showSnackbar("Booking cancelled ($reason). Est. refund ₹$refundInr queued.") }
                    }
                )
            } else if (showEditProfileScreen) {
                EditProfileFullScreen(
                    initialProfile = myProfile,
                    defaultName = currentUserName,
                    onBack = { showEditProfileScreen = false },
                    onSave = { updated ->
                        vm.saveProfile(updated) {
                            showEditProfileScreen = false
                        }
                    }
                )
            } else if (showMyFriendsScreen) {
                MyFriendsScreen(
                    currentUserId = currentUserId,
                    chats = allChats,
                    mutualMatches = allMutualMatches,
                    friendRequests = allFriendRequests,
                    closeFriendIds = settings.closeFriendIds,
                    onBack = { showMyFriendsScreen = false },
                    onOpenAddQr = {
                        showMyFriendsScreen = false
                        showMyQrScreen = true
                    },
                    onOpenChatWithFriend = { peerUid, peerName ->
                        showMyFriendsScreen = false
                        vm.openChatWithUser(peerUid, peerName) {}
                    },
                    onStartCallWithFriend = { peerUid, peerName ->
                        showMyFriendsScreen = false
                        isPeerCallMinimized = false
                        vm.startPeerAudioCall(peerUid, peerName)
                    },
                    onToggleCloseFriend = { uid -> vm.toggleCloseFriend(uid) },
                    onOpenCloseFriends = {
                        showMyFriendsScreen = false
                        showCloseFriendsScreen = true
                    }
                )
            } else if (showWithdrawScreen) {
                WithdrawEarningsFullScreen(
                    walletBalanceInr = walletBalanceInr,
                    defaultUpiId = settings.userUpiId,
                    bankLast4 = settings.bankAccountLast4,
                    onBack = { showWithdrawScreen = false },
                    onConfirmWithdraw = { amount, method, dest, bankLast4 ->
                        vm.withdrawWalletWithMethod(amount, method, dest, bankLast4)
                        showWithdrawScreen = false
                    }
                )
            } else if (showWalletScreen) {
                WalletPayoutsScreen(
                    displayName = effectiveDisplayName,
                    upiId = settings.userUpiId,
                    walletBalanceInr = walletBalanceInr,
                    bookings = allBookings,
                    customEntries = settings.customWalletEntries,
                    onBack = { showWalletScreen = false },
                    onAddMoney = { amt, upi -> vm.topUpWallet(amt, upi) },
                    onOpenWithdrawScreen = { showWithdrawScreen = true },
                    onOpenAddMoneyScreen = { showAddMoneyScreen = true },
                    onOpenTransactions = {
                        showWalletScreen = false
                        showTransactionsScreen = true
                    },
                    onCopyNotice = { msg -> vm.showNotice(msg) }
                )
            } else if (showCreateListingFromHost) {
                BecomeCompanionFullScreen(
                    currentUserId = currentUserId,
                    categories = listOf(
                        "Home & Rooms",
                        "Bikes & Cars",
                        "Cameras & Gear",
                        "Party Venues",
                        "Girlfriend Experience",
                        "Boyfriend Experience",
                        "Emotional Companion",
                        "Event Partner"
                    ),
                    onBack = {
                        showCreateListingFromHost = false
                        showHostDashboardScreen = true
                    },
                    onSubmit = { listing ->
                        vm.publishListing(listing)
                        showCreateListingFromHost = false
                        showHostDashboardScreen = true
                    }
                )
            } else if (showHostDashboardScreen) {
                HostListingsDashboardFullScreen(
                    hostedListings = hostedListings,
                    bookings = allBookings,
                    currentUserId = currentUserId,
                    onBack = { showHostDashboardScreen = false },
                    onCreateNew = {
                        showHostDashboardScreen = false
                        showCreateListingFromHost = true
                    },
                    onEditListing = { listing ->
                        pendingEditListing = listing
                        showHostDashboardScreen = false
                        navController.navigate(BondRoutes.RENT) {
                            popUpTo(BondRoutes.CHATS) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onToggleListingActive = { listingId, active ->
                        vm.toggleHostListingActive(listingId, active)
                    },
                    onUpdateAvailability = { listing, avail ->
                        vm.updateHostListing(listing.copy(availability = avail))
                    },
                    onOpenAvailabilityCalendar = {
                        showHostDashboardScreen = false
                        showAvailabilityScreen = true
                    },
                    onOpenRentalInquiries = {
                        showHostDashboardScreen = false
                        showRentalInquiriesScreen = true
                    },
                    onOpenAnalytics = {
                        showHostDashboardScreen = false
                        showAnalyticsScreen = true
                    }
                )
            } else if (showLikesYouScreen) {
                LikesYouFullScreen(
                    admirers = likesYouProfiles,
                    isPlusMember = settings.isPlusMember,
                    onBack = { showLikesYouScreen = false },
                    onOpenFilter = {
                        showLikesYouScreen = false
                        navController.navigate(BondRoutes.MATCH) {
                            popUpTo(BondRoutes.CHATS) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onUnlockPlus = {
                        showLikesYouScreen = false
                        showPlusScreen = true
                    },
                    onSelectAdmirer = { person ->
                        showLikesYouScreen = false
                        publicProfileTarget = person
                    }
                )
            } else if (showSavedMatchesScreen) {
                SavedMatchesFullScreen(
                    savedProfiles = savedMatchProfiles,
                    favoriteListings = favoriteListings,
                    onBack = { showSavedMatchesScreen = false },
                    onToggleSaveMatch = { uid -> vm.toggleSavedMatch(uid) },
                    onToggleFavoriteListing = { listingId -> vm.toggleFavoriteListing(listingId) },
                    onMessageMatch = { person ->
                        showSavedMatchesScreen = false
                        vm.openChatWithUser(person.userId, person.displayName) {}
                    },
                    onMessageListing = { listing ->
                        showSavedMatchesScreen = false
                        vm.openChatWithUser(
                            listing.sellerId,
                            listing.sellerName,
                            "Hi ${listing.sellerName}! Asking about your Companion Rent listing."
                        ) {}
                    }
                )
            } else if (showPhoneVerifyScreen) {
                VerifyPhoneOtpScreen(
                    initialPhone = settings.verifiedPhoneNumber.ifBlank {
                        (privateSettingsState as? UiState.Success)?.data?.phoneNumber.orEmpty()
                    },
                    onBack = { showPhoneVerifyScreen = false },
                    onVerified = { phone ->
                        vm.completePhoneVerification(phone)
                        showPhoneVerifyScreen = false
                    }
                )
            } else if (showInterestsStepScreen) {
                InterestsPreferencesFullScreen(
                    initialInterests = myProfile?.interests.orEmpty(),
                    initialShowInMatch = myProfile?.showInMatchZone ?: true,
                    initialAllowAudio = myProfile?.allowAudioCalls ?: true,
                    onBack = { showInterestsStepScreen = false },
                    onSkip = { showInterestsStepScreen = false },
                    onFinish = { interests, showInMatch, allowAudio ->
                        val base = myProfile ?: UserProfile(displayName = effectiveDisplayName)
                        vm.saveProfile(
                            base.copy(
                                interests = interests,
                                showInMatchZone = showInMatch,
                                allowAudioCalls = allowAudio
                            )
                        ) {
                            showInterestsStepScreen = false
                        }
                    }
                )
            } else if (chatInfoRoom != null) {
                if (chatInfoRoom.groupChat || chatInfoRoom.memberUids.size > 2) {
                    GroupInfoFullScreen(
                        chat = chatInfoRoom,
                        currentUserName = effectiveDisplayName,
                        onBack = { chatInfoChatId = null },
                        onToggleMute = { vm.toggleMuteChat(chatInfoRoom) },
                        onToggleLock = { vm.toggleLockChat(chatInfoRoom) },
                        onStartGroupCall = {
                            val title = chatInfoRoom.groupTitle.ifBlank { "Group Audio Call" }
                            activeVoiceRoom = VoiceRoomEntry(
                                id = "grp_call_${chatInfoRoom.id}",
                                title = title,
                                hostName = effectiveDisplayName,
                                category = "Group Call",
                                listenerCount = chatInfoRoom.memberUids.size.coerceAtLeast(2),
                                isLive = true,
                                speakerInitials = chatInfoRoom.participantNames.values.map { it.take(1) }.take(4)
                            )
                            chatInfoChatId = null
                            showLiveAudioRoomScreen = true
                        },
                        onLeaveGroup = {
                            vm.clearChatForMe(chatInfoRoom.id)
                            chatInfoChatId = null
                        },
                        onNotify = { msg -> vm.showNotice(msg) }
                    )
                } else {
                    ChatInfoFullScreen(
                        chat = chatInfoRoom,
                        currentUserId = currentUserId,
                        messages = activeMessagesList,
                        blockedUserIds = blockedIds,
                        wallpaperName = settings.chatWallpaper,
                        onBack = { chatInfoChatId = null },
                        onStartAudioCall = { peerUid, peerName ->
                            chatInfoChatId = null
                            isPeerCallMinimized = false
                            vm.startPeerAudioCall(peerUid, peerName)
                        },
                        onOpenSearchMessages = {
                            chatInfoChatId = null
                            openChatSearchOnReturn = true
                        },
                        onToggleLock = { vm.toggleLockChat(chatInfoRoom) },
                        onSetDisappearing = { sec -> vm.setDisappearingTimer(chatInfoRoom, sec) },
                        onToggleMute = { vm.toggleMuteChat(chatInfoRoom) },
                        onSelectWallpaper = { wp -> vm.setChatWallpaper(wp) },
                        onClearChat = {
                            vm.clearChatForMe(chatInfoRoom.id)
                            chatInfoChatId = null
                        },
                        onBlockUser = { peerId -> vm.blockUser(peerId) },
                        onTogglePin = { vm.togglePinChat(chatInfoRoom) },
                        onOpenWallpaperTheme = { showWallpaperThemeScreen = true }
                    )
                }
            } else if (activeChat != null) {
                ChatDetailScreen(
                    strings = strings,
                    chat = activeChat,
                    currentUserId = currentUserId,
                    messagesState = activeMessagesState,
                    wallpaperName = settings.chatWallpaper,
                    savedPin = settings.chatLockPin,
                    initialShowSearch = openChatSearchOnReturn,
                    onBack = {
                        openChatSearchOnReturn = false
                        vm.selectChat(null)
                    },
                    onSendMessage = { text, type, label, mediaUrl, durationMs, reply ->
                        vm.sendChatMessage(activeChat, text, type, label, mediaUrl, durationMs, reply)
                    },
                    onReactMessage = { msgId, emoji -> vm.reactToMessage(activeChat.id, msgId, emoji) },
                    onToggleStar = { msg -> vm.toggleStar(activeChat.id, msg) },
                    onDeleteForMe = { msg -> vm.deleteForMe(activeChat.id, msg) },
                    onDeleteForEveryone = { msgId -> vm.deleteForEveryone(activeChat.id, msgId) },
                    onTogglePin = { vm.togglePinChat(activeChat) },
                    onToggleLock = { vm.toggleLockChat(activeChat) },
                    onToggleMute = { vm.toggleMuteChat(activeChat) },
                    onSetDisappearing = { sec -> vm.setDisappearingTimer(activeChat, sec) },
                    onBlockPeer = { peerId -> vm.blockUser(peerId) },
                    onReportPeer = { peerId, reason -> vm.submitReport(peerId, "USER", reason, "") },
                    onMarkMessagesRead = { msgs -> vm.markMessagesAsRead(activeChat.id, msgs) },
                    onStartAudioCall = { peerUid, peerName ->
                        isPeerCallMinimized = false
                        vm.startPeerAudioCall(peerUid, peerName)
                    },
                    onStartGroupAudioCall = { groupTitle ->
                        activeVoiceRoom = VoiceRoomEntry(
                            id = "grp_call_${activeChat.id}",
                            title = groupTitle,
                            hostName = effectiveDisplayName,
                            category = "Group Call",
                            listenerCount = activeChat.memberUids.size.coerceAtLeast(2),
                            isLive = true,
                            speakerInitials = activeChat.participantNames.values.map { it.take(1) }.take(4)
                        )
                        showLiveAudioRoomScreen = true
                    },
                    onOpenConcierge = { showConciergeSheet = true },
                    onOpenChatInfo = {
                        openChatSearchOnReturn = false
                        chatInfoChatId = activeChat.id
                    },
                    onClearChat = { vm.clearChatForMe(activeChat.id) },
                    onOpenLiveLocation = { liveLocationChat = activeChat },
                    onEditMessage = { msgId, newText ->
                        vm.editMessage(activeChat.id, msgId, newText)
                    },
                    onOpenReportAccount = { peerUid, peerName ->
                        reportAccountTarget = ReportTargetInfo(
                            id = peerUid,
                            type = "USER",
                            name = peerName,
                            subtitle = "Chat conversation • ID ${peerUid.take(10)}"
                        )
                    }
                )
            } else {
                val navItems = listOf(
                    FloatingNavItem(BondRoutes.CHATS, strings.navChats, Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat),
                    FloatingNavItem(BondRoutes.MATCH, strings.navMatch, Icons.Default.Favorite, Icons.Outlined.FavoriteBorder),
                    FloatingNavItem(BondRoutes.STATUS, strings.navStatus, Icons.Default.AutoAwesome, Icons.Outlined.AutoAwesome),
                    FloatingNavItem(BondRoutes.RENT, strings.navRent, Icons.Default.Storefront, Icons.Outlined.Storefront),
                    FloatingNavItem(BondRoutes.PROFILE, strings.navProfile, Icons.Default.Person, Icons.Outlined.Person)
                )

                var isBottomBarVisible by remember { mutableStateOf(true) }
                var hideBottomBarForSubView by remember { mutableStateOf(false) }
                LaunchedEffect(currentRoute) {
                    isBottomBarVisible = true
                    hideBottomBarForSubView = false
                }
                val bottomBarScrollConnection = remember {
                    var scrollAccumulator = 0f
                    object : NestedScrollConnection {
                        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                            val dy = available.y
                            if (kotlin.math.abs(dy) > 0.5f) {
                                if ((dy < 0f && scrollAccumulator > 0f) || (dy > 0f && scrollAccumulator < 0f)) {
                                    scrollAccumulator = 0f
                                }
                                scrollAccumulator += dy
                                if (scrollAccumulator < -22f && isBottomBarVisible) {
                                    isBottomBarVisible = false
                                    scrollAccumulator = 0f
                                } else if (scrollAccumulator > 14f && !isBottomBarVisible) {
                                    isBottomBarVisible = true
                                    scrollAccumulator = 0f
                                }
                            }
                            return Offset.Zero
                        }

                        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                            val dy = consumed.y
                            if (dy < -12f && isBottomBarVisible) {
                                isBottomBarVisible = false
                            } else if (dy > 10f && !isBottomBarVisible) {
                                isBottomBarVisible = true
                            }
                            return Offset.Zero
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize().nestedScroll(bottomBarScrollConnection)) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (isTabletWidth) {
                            NavigationRail {
                                navItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(BondRoutes.CHATS) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) }
                                    )
                                }
                            }
                        }

                        val firebaseUser = Firebase.auth.currentUser
                        val needsEmailVerify = remember(firebaseUser?.uid, firebaseUser?.isEmailVerified) {
                            firebaseUser != null &&
                                firebaseUser.providerData.any { it.providerId == "password" } &&
                                !firebaseUser.isEmailVerified
                        }
                        var verifyBannerDismissed by remember(currentUserId) { mutableStateOf(false) }
                        var verifyBannerVerified by remember(currentUserId) { mutableStateOf(false) }

                        androidx.compose.foundation.layout.Column(
                            modifier = Modifier.weight(1f).fillMaxSize()
                        ) {
                            if (needsEmailVerify && !verifyBannerDismissed && !verifyBannerVerified && currentUserEmail.isNotBlank()) {
                                EmailVerificationBanner(
                                    email = currentUserEmail,
                                    onVerified = {
                                        verifyBannerVerified = true
                                        vm.showNotice("Email verified successfully.")
                                    },
                                    onDismiss = { verifyBannerDismissed = true }
                                )
                            }
                            NavHost(
                                navController = navController,
                                startDestination = BondRoutes.CHATS,
                                modifier = Modifier.weight(1f).fillMaxSize()
                            ) {
                            composable(BondRoutes.CHATS) {
                                ChatsTabScreen(
                                    strings = strings,
                                    currentUserId = currentUserId,
                                    currentUserName = effectiveDisplayName,
                                    chatsState = chatsState,
                                    blockedUserIds = blockedIds,
                                    unreadNotificationCount = unreadNotificationCount,
                                    pendingRequestCount = pendingRequestCount,
                                    availableGroupCandidates = groupCandidates,
                                    onOpenChat = { room ->
                                        openChatSearchOnReturn = false
                                        vm.selectChat(room.id)
                                    },
                                    onAddFriendByCode = { code -> vm.addFriendByBondId(code) {} },
                                    onCreateGroupChat = { title, selectedMembers ->
                                        vm.createGroupChat(title, selectedMembers) {}
                                    },
                                    onStartQuickChatWithSample = { peerUid, peerName ->
                                        vm.openChatWithUser(peerUid, peerName) {}
                                    },
                                    onOpenVoiceAi = { voicePersonaTarget = "BondChat AI Companion" },
                                    onOpenConcierge = { showConciergeSheet = true },
                                    onOpenNotifications = { showNotificationsScreen = true },
                                    onOpenFriendRequests = { showFriendRequestsScreen = true },
                                    onOpenMyQrScreen = { showMyQrScreen = true },
                                    onOpenCallsHistory = { showCallsHistoryScreen = true },
                                    onOpenNewGroup = { showNewGroupScreen = true },
                                    onOpenGlobalSearch = { showGlobalSearchScreen = true },
                                    onOpenLiveAudioRoom = { showVoiceRoomsHubScreen = true },
                                    onTogglePin = { vm.togglePinChat(it) },
                                    onToggleArchive = { vm.toggleArchiveChat(it) },
                                    onToggleLock = { vm.toggleLockChat(it) },
                                    statusesState = statusesState,
                                    onOpenMyStatus = {
                                        pendingStatusViewerUserId = null
                                        pendingOpenStatusCreateNonce++
                                        navController.navigate(BondRoutes.STATUS) {
                                            popUpTo(BondRoutes.CHATS) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenUserStatus = { userId ->
                                        pendingStatusViewerUserId = userId
                                        navController.navigate(BondRoutes.STATUS) {
                                            popUpTo(BondRoutes.CHATS) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                            composable(BondRoutes.MATCH) {
                                MatchZoneTabScreen(
                                    strings = strings,
                                    myProfile = myProfile,
                                    languageCode = settings.languageCode,
                                    candidatesState = matchCandidatesState,
                                    mutualMatchesState = mutualMatchesState,
                                    conciergeState = conciergeState,
                                    likesYouCount = likesYouProfiles.size,
                                    savedMatchIds = settings.savedMatchIds,
                                    onSwipe = { profile, action, onMutual -> vm.swipeProfile(profile, action, onMutual) },
                                    onOpenChatWithMatch = { profile, msg ->
                                        vm.openChatWithUser(
                                            peerUid = profile.userId,
                                            peerName = profile.displayName,
                                            initialMessage = msg,
                                            mediaType = if (msg != null) "DATE_INVITE" else "TEXT"
                                        ) {}
                                    },
                                    onGenerateAiDateInvite = { target ->
                                        vm.generateAiDateInvite(target.displayName, target.interests, settings.languageCode)
                                    },
                                    onOpenConcierge = { showConciergeSheet = true },
                                    onSwitchToSingle = {
                                        val base = myProfile ?: UserProfile(displayName = currentUserName)
                                        vm.saveProfile(base.copy(relationshipStatus = "Single"))
                                    },
                                    onOpenLikesYou = { showLikesYouScreen = true },
                                    onOpenSavedMatches = { showSavedMatchesScreen = true },
                                    onToggleSaveMatch = { uid -> vm.toggleSavedMatch(uid) },
                                    onOpenBlindMatch = { showBlindMatchScreen = true },
                                    onOpenAiCoach = { showAiCoachScreen = true },
                                    onOpenMatchBoost = { showMatchBoostScreen = true },
                                    onOpenNearbyMap = { showNearbyMapScreen = true },
                                    onOpenSpotlight = { showFindMatchSpotlightScreen = true },
                                    onLiveLocationUpdated = { snap ->
                                        if (snap.city.isNotBlank()) {
                                            val base = myProfile ?: UserProfile(displayName = currentUserName)
                                            vm.saveProfile(base.copy(city = snap.city))
                                        }
                                        scope.launch { snackbarHostState.showSnackbar("Live GPS updated: ${snap.addressLabel}") }
                                    }
                                )
                            }
                            composable(BondRoutes.STATUS) {
                                StatusTabScreen(
                                    strings = strings,
                                    currentUserId = currentUserId,
                                    statusesState = statusesState,
                                    onPostStatus = { content, type, bg, priv, viewOnce, mediaUrl, durationMs ->
                                        vm.postStatus(content, type, bg, priv, viewOnce, mediaUrl, durationMs)
                                    },
                                    onMarkViewed = { vm.markStatusViewed(it) },
                                    onReplyToStatus = { story, reply ->
                                        vm.openChatWithUser(
                                            peerUid = story.userId,
                                            peerName = story.authorName,
                                            initialMessage = "Replied to your status \"${story.content.take(40)}\": $reply"
                                        ) {}
                                    },
                                    onOpenCloseFriends = { showCloseFriendsScreen = true },
                                    onOpenStatusPrivacy = { showStatusPrivacyScreen = true },
                                    onOpenStatusViewers = { story -> activeStatusViewersStory = story },
                                    onOverlayOpenChanged = { open -> hideBottomBarForSubView = open },
                                    initialOpenCreateNonce = pendingOpenStatusCreateNonce,
                                    initialViewerUserId = pendingStatusViewerUserId,
                                    onConsumeInitialStatusAction = {
                                        pendingOpenStatusCreateNonce = 0
                                        pendingStatusViewerUserId = null
                                    }
                                )
                            }
                            composable(BondRoutes.RENT) {
                                RentMarketplaceTabScreen(
                                    strings = strings,
                                    currentUserId = currentUserId,
                                    listingsState = listingsState,
                                    bookingsState = bookingsState,
                                    favoriteListingIds = settings.favoriteListingIds,
                                    externalEditingListing = pendingEditListing,
                                    onConsumeExternalEditing = { pendingEditListing = null },
                                    onBookCompanion = { listing, slot, hrs, method, ref ->
                                        vm.bookCompanion(listing, slot, hrs, method, ref) { booking ->
                                            confirmedBookingReceipt = booking
                                        }
                                    },
                                    onCreateListing = { vm.publishListing(it.copy(verified = settings.isPlusMember)) },
                                    onUpdateListing = { vm.updateHostListing(it) },
                                    onCompleteBooking = { vm.completeBooking(it) },
                                    onRescheduleBooking = { id, newSlot -> vm.rescheduleBooking(id, newSlot) },
                                    onCancelBooking = { id -> vm.cancelBooking(id) },
                                    onReviewBooking = { id, stars, compliments, text ->
                                        vm.reviewBooking(id, stars, compliments, text)
                                    },
                                    onToggleFavorite = { listingId -> vm.toggleFavoriteListing(listingId) },
                                    onChatSeller = { sellerId, sellerName ->
                                        vm.openChatWithUser(sellerId, sellerName, "Hi $sellerName! Asking about your Rent Hub listing.") {}
                                    },
                                    onReportListing = { id, reason -> vm.submitReport(id, "LISTING", reason, "") },
                                    onOpenReportListing = { listing ->
                                        reportAccountTarget = ReportTargetInfo(
                                            id = listing.id,
                                            type = "LISTING",
                                            name = listing.sellerName,
                                            subtitle = "${listing.category} • ₹${listing.hourlyRateInr}/hr"
                                        )
                                    },
                                    onOpenTerms = {
                                        openTermsOnProfile = true
                                        navController.navigate(BondRoutes.PROFILE)
                                    },
                                    onOpenHostDashboard = { showSellerPanel = true },
                                    onBookRentalVisit = { item, slot ->
                                        vm.bookRentalPropertyVisit(item, slot)
                                    },
                                    onCallOwner = { ownerUid, ownerName ->
                                        isPeerCallMinimized = false
                                        vm.startPeerAudioCall(ownerUid, ownerName)
                                    },
                                    onOpenPostRentalListing = { showPostRentalListingScreen = true },
                                    onOpenRentalInquiries = { showRentalInquiriesScreen = true },
                                    onOpenScheduleVisit = { item -> activeScheduleVisitItem = item },
                                    onOpenRentalAgreement = { item -> activeRentalAgreementItem = item },
                                    onOpenFindFlatmate = { showFindFlatmateScreen = true },
                                    onOpenNearbyMap = { showNearbyMapScreen = true },
                                    onOpenUserBookingPanel = { showUserBookingPanel = true },
                                    onOpenSlotLockBooking = { listing -> slotLockTargetListing = listing },
                                    onOpenCancelBooking = { booking -> cancelBookingTarget = booking }
                                )
                            }
                            composable(BondRoutes.PROFILE) {
                                ProfileSettingsTabScreen(
                                    strings = strings,
                                    currentUserId = currentUserId,
                                    defaultName = currentUserName,
                                    profileState = myProfileState,
                                    settings = settings,
                                    reportsState = reportsState,
                                    bookingsState = bookingsState,
                                    isAdmin = vm.isAdminUser,
                                    matchesCount = matchesCount,
                                    chatsCount = chatsCount,
                                    friendsCount = friendsCount,
                                    blockedCount = blockedIds.size,
                                    walletBalanceInr = walletBalanceInr,
                                    pendingRequestsCount = pendingRequestCount,
                                    likesYouCount = likesYouProfiles.size,
                                    savedMatchesCount = savedMatchProfiles.size,
                                    hostedListingsCount = hostedListings.size,
                                    isPlusMember = settings.isPlusMember,
                                    showTermsInitially = openTermsOnProfile,
                                    onDismissTermsInitially = { openTermsOnProfile = false },
                                    onSaveProfile = { updated, phone -> vm.saveProfile(updated, phone) },
                                    onToggleDarkTheme = { vm.toggleDarkTheme(it) },
                                    onSetLanguage = { vm.setLanguage(it) },
                                    onSavePin = { vm.saveChatLockPin(it) },
                                    onSetWallpaper = { vm.setChatWallpaper(it) },
                                    onToggleNotifications = { vm.setNotificationsEnabled(it) },
                                    onToggleHideOnline = { vm.setHideOnlineStatus(it) },
                                    onToggleDisappearing24h = { vm.setDefaultDisappearing24h(it) },
                                    onOpenNotifications = { showNotificationsScreen = true },
                                    onOpenMyQrScreen = { showMyQrScreen = true },
                                    onOpenFriendRequests = { showFriendRequestsScreen = true },
                                    onOpenFriends = { showMyFriendsScreen = true },
                                    onOpenBlockedUsers = { showBlockedUsersScreen = true },
                                    onOpenSafetyCenter = { showSafetyCenterScreen = true },
                                    onOpenWallet = { showWalletScreen = true },
                                    onOpenPlus = { showPlusScreen = true },
                                    onOpenEditProfile = { showEditProfileScreen = true },
                                    onOpenLikesYou = { showLikesYouScreen = true },
                                    onOpenSavedMatches = { showSavedMatchesScreen = true },
                                    onOpenHostDashboard = { showHostDashboardScreen = true },
                                    onOpenPhoneVerify = { showPhoneVerifyScreen = true },
                                    onOpenInterests = { showInterestsStepScreen = true },
                                    verificationStatus = privateSettingsData?.verificationStatus ?: "NONE",
                                    onOpenCallsHistory = { showCallsHistoryScreen = true },
                                    onOpenWallpaperTheme = { showWallpaperThemeScreen = true },
                                    onOpenVerification = { showAccountVerificationScreen = true },
                                    onOpenNotificationSettings = { showNotificationSettingsScreen = true },
                                    onOpenInviteEarn = { showInviteEarnScreen = true },
                                    onOpenCloseFriends = { showCloseFriendsScreen = true },
                                    onOpenChatBackup = { showChatBackupScreen = true },
                                    onOpenTransactions = { showTransactionsScreen = true },
                                    onOpenAvailability = { showAvailabilityScreen = true },
                                    onOpenLanguageRegion = { showLanguageRegionScreen = true },
                                    onOpenStorageData = { showStorageDataScreen = true },
                                    onOpenStatusPrivacy = { showStatusPrivacyScreen = true },
                                    onOpenRentalInquiries = { showRentalInquiriesScreen = true },
                                    onOpenTrustedContacts = { showTrustedContactsScreen = true },
                                    onOpenCoupons = { showCouponsScreen = true },
                                    onOpenAnalytics = { showAnalyticsScreen = true },
                                    onOpenLiveAudioRoom = { showVoiceRoomsHubScreen = true },
                                    onOpenAccountRemoval = { showAccountRemovalScreen = true },
                                    onOpenAiCoach = { showAiCoachScreen = true },
                                    onOpenBlindMatch = { showBlindMatchScreen = true },
                                    onOpenVerificationTimeline = { showVerificationTimelineScreen = true },
                                    onOpenPermissionsSetup = { showPermissionsSetupScreen = true },
                                    onOpenOfflineCheck = { showOfflineScreen = true },
                                    onOpenWhatsNew = { showWhatsNewScreen = true },
                                    onOpenTwoFactor = { showTwoFactorScreen = true },
                                    onOpenPayoutMethods = { showPayoutMethodsScreen = true },
                                    onOpenMatchBoost = { showMatchBoostScreen = true },
                                    onOpenFriendsNearby = { showFriendsNearbyScreen = true },
                                    onOpenNearbyMap = { showNearbyMapScreen = true },
                                    onOpenFindFlatmate = { showFindFlatmateScreen = true },
                                    onOpenSupportTicket = { showSupportTicketScreen = true },
                                    onOpenChatPrivacy = { showChatPrivacyScreen = true },
                                    onOpenSafetyCheckIn = { showSafetyCheckInScreen = true },
                                    onOpenReferralRewards = { showReferralRewardsScreen = true },
                                    onOpenMyBadges = { showMyBadgesScreen = true },
                                    onOpenThemeStudio = { showThemeStudioScreen = true },
                                    onOpenCallSettings = { showCallSettingsScreen = true },
                                    onOpenScheduledMessages = { showScheduledMessagesScreen = true },
                                    onOpenEventPartners = { showEventPartnersScreen = true },
                                    onOpenModerationCenter = { showModerationCenterScreen = true },
                                    onOpenUserBookingPanel = { showUserBookingPanel = true },
                                    onOpenSellerPanel = { showSellerPanel = true },
                                    onOpenApplyLister = {
                                        listerDraft = listerApplication
                                        showApplyListerScreen = true
                                    },
                                    onOpenAdminApproval = { showAdminApprovalScreen = true },
                                    onOpenMasterAdmin = { showMasterAdminScreen = true },
                                    onOpenLiveSafetyTrace = { showLiveSafetyTraceScreen = true },
                                    onOpenSafetyGate = {
                                        safetyStep = "AGE"
                                        showSafetyGateReplay = true
                                    },
                                    onSettingsOpenChanged = { open -> hideBottomBarForSubView = open },
                                    onResolveReport = { id, status -> vm.resolveReport(id, status) },
                                    onSignOut = {
                                        vm.endPeerAudioCall()
                                        vm.stopLiveVoiceConversation()
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                            }
                            }
                        }
                    }

                    if (!isTabletWidth) {
                        BondFloatingNavBar(
                            items = navItems,
                            currentRoute = currentRoute,
                            visible = isBottomBarVisible && !hideBottomBarForSubView,
                            onSelect = { route ->
                                isBottomBarVisible = true
                                navController.navigate(route) {
                                    popUpTo(BondRoutes.CHATS) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }

            if (peerCallState !is PeerCallUiState.Idle && isPeerCallMinimized) {
                val activePeerName = when (val s = peerCallState) {
                    is PeerCallUiState.OutgoingRinging -> s.peerName
                    is PeerCallUiState.Connecting -> s.peerName
                    is PeerCallUiState.Ongoing -> s.peerName
                    PeerCallUiState.Idle -> ""
                }
                BondGlassCard(
                    cornerRadius = 50.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 8.dp, start = 20.dp, end = 20.dp)
                        .clickable { isPeerCallMinimized = false }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(EmeraldOnline),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Audio Call • $activePeerName (Tap to return)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 92.dp)
            )
        }

        if (showOnboardingModal) {
            ModalBottomSheet(onDismissRequest = { showOnboardingModal = false }) {
                ProfileSetupSheetContent(
                    initialProfile = myProfile,
                    defaultName = currentUserName,
                    onSave = { profile, phone ->
                        vm.saveProfile(profile, phone) {
                            showOnboardingModal = false
                            showInterestsStepScreen = true
                        }
                    },
                    onDismiss = { showOnboardingModal = false }
                )
            }
        }

        if (showConciergeSheet) {
            ModalBottomSheet(onDismissRequest = { showConciergeSheet = false }) {
                ConciergeGroundedSheet(
                    defaultCity = myProfile?.city ?: "Mumbai",
                    state = conciergeState,
                    onFindDateSpots = { city, query -> vm.findDateSpots(city, query) },
                    onExploreEvents = { city, query -> vm.exploreLiveEvents(city, query) },
                    onShareSpotToChat = activeChat?.let { room ->
                        { plan ->
                            vm.sendChatMessage(room, "Suggested meetup plan:\n$plan", "LOCATION")
                            showConciergeSheet = false
                        }
                    }
                )
            }
        }
    }
}
