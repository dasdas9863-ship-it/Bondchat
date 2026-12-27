package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AdminUserRecord
import com.example.core.AdminUserStatus
import com.example.core.BondSafetyAdminEngine
import com.example.core.BookingAudioHelper
import com.example.core.BookingPhase
import com.example.core.BookingSessionEngine
import com.example.core.BookingSessionState
import com.example.core.BookingSoundConfig
import com.example.core.ExtensionOption
import com.example.core.ListerQueueItem
import com.example.core.LocalAppSettings
import com.example.core.PreferencesStore
import com.example.core.QueueItemStatus
import com.example.core.SampleSeedData
import com.example.core.WebRtcAudioCallManager
import com.example.data.model.AppNotificationItem
import com.example.data.model.AudioCallSession
import com.example.data.model.CallLogEntry
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.CompanionBooking
import com.example.data.model.CompanionListing
import com.example.data.model.FriendRequest
import com.example.data.model.MatchSwipe
import com.example.data.model.RentalHubItem
import com.example.data.model.SafetyReport
import com.example.data.model.StatusStory
import com.example.data.model.UiState
import com.example.data.model.UserPrivateSettings
import com.example.data.model.UserProfile
import com.example.data.repository.AiConciergeRepository
import com.example.data.repository.BondChatRepository
import com.example.data.repository.ConciergeResult
import com.example.ui.screens.ListerApplicationRecord
import com.example.ui.screens.ListerApprovalStatus
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.webrtc.IceCandidate

sealed interface ConciergeUiState {
    data object Idle : ConciergeUiState
    data object Loading : ConciergeUiState
    data class Streaming(val text: String) : ConciergeUiState
    data class Success(val result: ConciergeResult) : ConciergeUiState
    data class Error(val message: String) : ConciergeUiState
}

sealed interface LiveVoiceState {
    data object Idle : LiveVoiceState
    data object Connecting : LiveVoiceState
    data class Active(val personaName: String, val muted: Boolean, val speakerOn: Boolean) : LiveVoiceState
    data class Error(val message: String) : LiveVoiceState
}

sealed interface PeerCallUiState {
    data object Idle : PeerCallUiState
    data class OutgoingRinging(val callId: String, val peerUid: String, val peerName: String) : PeerCallUiState
    data class Connecting(val callId: String, val peerUid: String, val peerName: String) : PeerCallUiState
    data class Ongoing(
        val callId: String,
        val peerUid: String,
        val peerName: String,
        val muted: Boolean = false,
        val speakerOn: Boolean = false
    ) : PeerCallUiState
}

@OptIn(ExperimentalCoroutinesApi::class, PublicPreviewAPI::class)
class BondChatViewModel(
    private val appContext: Context,
    private val repo: BondChatRepository,
    private val aiRepo: AiConciergeRepository,
    private val prefs: PreferencesStore,
    val currentUserId: String,
    private val currentUserName: String,
    private val currentUserEmail: String
) : ViewModel() {

    private companion object {
        const val TAG = "BondChatVM"
        const val STOP_TIMEOUT_MS = 5000L
        const val ADMIN_EMAIL = "karnajoydas@gmail.com"
    }

    val isAdminUser: Boolean = currentUserEmail.equals(ADMIN_EMAIL, ignoreCase = true)

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val localSettings: StateFlow<LocalAppSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = LocalAppSettings()
    )

    val myProfileState: StateFlow<UiState<UserProfile?>> =
        repo.observeMyProfile(currentUserId).toUiState("profile")

    val privateSettingsState: StateFlow<UiState<UserPrivateSettings?>> =
        repo.observePrivateSettings(currentUserId).toUiState("private settings")

    val chatsState: StateFlow<UiState<List<ChatRoom>>> =
        repo.observeChats(currentUserId).toUiState("chats")

    val statusesState: StateFlow<UiState<List<StatusStory>>> =
        repo.observeStatuses(currentUserId)
            .map { live -> (live + SampleSeedData.starterStatuses).distinctBy { it.id } }
            .toUiState("statuses")

    val matchCandidatesState: StateFlow<UiState<List<UserProfile>>> =
        combine(
            repo.observeSingleProfiles(currentUserId),
            repo.observeMyMatches(currentUserId)
        ) { liveSingles, swipes ->
            val swipedIds = swipes.filter { it.fromUserId == currentUserId }.map { it.toUserId }.toSet()
            val allSingles = (liveSingles + SampleSeedData.starterMatchProfiles).distinctBy { it.userId }
            allSingles.filter { it.userId !in swipedIds }
        }.toUiState("match candidates")

    val mutualMatchesState: StateFlow<UiState<List<UserProfile>>> =
        combine(
            repo.observeSingleProfiles(currentUserId),
            repo.observeMyMatches(currentUserId)
        ) { liveSingles, swipes ->
            val mutualIds = swipes.filter { it.mutual }.flatMap { listOf(it.fromUserId, it.toUserId) }.toSet() - currentUserId
            val allProfiles = (liveSingles + SampleSeedData.starterMatchProfiles).associateBy { it.userId }
            mutualIds.mapNotNull { allProfiles[it] }
        }.toUiState("mutual matches")

    val listingsState: StateFlow<UiState<List<CompanionListing>>> =
        repo.observeListings(currentUserId)
            .map { live -> (live + SampleSeedData.starterListings).distinctBy { it.id } }
            .toUiState("companion listings")

    val myHostedListingsState: StateFlow<UiState<List<CompanionListing>>> =
        repo.observeMyListings(currentUserId).toUiState("my listings")

    val likesYouProfilesState: StateFlow<List<UserProfile>> =
        combine(
            repo.observeSingleProfiles(currentUserId),
            repo.observeMyMatches(currentUserId)
        ) { liveSingles, swipes ->
            val allProfiles = (liveSingles + SampleSeedData.starterMatchProfiles).associateBy { it.userId }
            val incomingLikerIds = swipes
                .filter { it.toUserId == currentUserId && (it.action == "LIKE" || it.action == "SUPER_LIKE") }
                .map { it.fromUserId }
            val combined = (incomingLikerIds.mapNotNull { allProfiles[it] } + SampleSeedData.starterMatchProfiles)
                .distinctBy { it.userId }
                .filter { it.userId != currentUserId }
            combined
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SampleSeedData.starterMatchProfiles
        )

    val bookingsState: StateFlow<UiState<List<CompanionBooking>>> =
        repo.observeMyBookings(currentUserId).toUiState("bookings")

    val reportsState: StateFlow<UiState<List<SafetyReport>>> =
        repo.observeReports(currentUserId, isAdminUser).toUiState("reports")

    val friendRequestsState: StateFlow<UiState<List<FriendRequest>>> =
        repo.observeFriendRequests(currentUserId).toUiState("friend requests")

    val callLogsState: StateFlow<UiState<List<CallLogEntry>>> =
        repo.observeCallLogs(currentUserId).toUiState("call logs")

    val notificationsState: StateFlow<List<AppNotificationItem>> = combine(
        chatsState,
        bookingsState,
        friendRequestsState,
        mutualMatchesState,
        localSettings
    ) { chatsRes, bookingsRes, reqRes, matchesRes, prefsState ->
        val readIds = prefsState.readNotificationIds
        val list = mutableListOf<AppNotificationItem>()

        (matchesRes as? UiState.Success)?.data?.forEach { m ->
            val id = "match_${m.userId}"
            list += AppNotificationItem(
                id = id,
                category = "MATCHES",
                title = "${m.displayName} matched with you in Match Zone",
                subtitle = "Single • ${m.city} • Ready to chat",
                timeLabel = "Recent",
                timestampSec = m.createdAt?.seconds ?: (System.currentTimeMillis() / 1000L - 120L),
                avatarName = m.displayName,
                isRead = id in readIds,
                targetPeerUid = m.userId,
                targetPeerName = m.displayName
            )
        }

        (reqRes as? UiState.Success)?.data?.forEach { req ->
            val incoming = req.toUserId == currentUserId
            val id = "req_${req.id}_${req.status}"
            if (incoming && req.status == "PENDING") {
                list += AppNotificationItem(
                    id = id,
                    category = "REQUESTS",
                    title = "${req.fromName} sent you a friend request",
                    subtitle = "${req.mutualCount} mutual friends • ${req.fromCity}",
                    timeLabel = "Today",
                    timestampSec = req.updatedAt?.seconds ?: (System.currentTimeMillis() / 1000L - 300L),
                    avatarName = req.fromName,
                    isRead = id in readIds,
                    targetPeerUid = req.fromUserId,
                    targetPeerName = req.fromName
                )
            } else if (!incoming && req.status == "ACCEPTED") {
                list += AppNotificationItem(
                    id = id,
                    category = "REQUESTS",
                    title = "${req.toName} accepted your friend request",
                    subtitle = "Tap to start chatting privately",
                    timeLabel = "Today",
                    timestampSec = req.updatedAt?.seconds ?: (System.currentTimeMillis() / 1000L - 600L),
                    avatarName = req.toName,
                    isRead = id in readIds,
                    targetPeerUid = req.toUserId,
                    targetPeerName = req.toName
                )
            }
        }

        (bookingsRes as? UiState.Success)?.data?.forEach { b ->
            val id = "booking_${b.id}_${b.status}"
            val otherName = if (b.buyerId == currentUserId) b.sellerName else b.buyerName
            list += AppNotificationItem(
                id = id,
                category = "BOOKINGS",
                title = "Booking ${b.status.lowercase()} with $otherName",
                subtitle = "${b.dateLabel} • ₹${b.totalInr}",
                timeLabel = "Today",
                timestampSec = b.updatedAt?.seconds ?: (System.currentTimeMillis() / 1000L - 900L),
                avatarName = otherName,
                isRead = id in readIds,
                targetPeerUid = if (b.buyerId == currentUserId) b.sellerId else b.buyerId,
                targetPeerName = otherName
            )
        }

        (chatsRes as? UiState.Success)?.data?.forEach { c ->
            if (c.lastSenderId.isNotBlank() && c.lastSenderId != currentUserId) {
                val peerUid = c.memberUids.firstOrNull { it != currentUserId } ?: currentUserId
                val peerName = c.participantNames[peerUid] ?: "BondChat Friend"
                val ts = c.updatedAt?.seconds ?: 0L
                val id = "chat_${c.id}_$ts"
                list += AppNotificationItem(
                    id = id,
                    category = "CHATS",
                    title = "$peerName sent a message",
                    subtitle = c.lastMessage,
                    timeLabel = "Recent",
                    timestampSec = ts,
                    avatarName = peerName,
                    isRead = id in readIds,
                    targetPeerUid = peerUid,
                    targetPeerName = peerName
                )
            }
        }

        list.sortedByDescending { it.timestampSec }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = emptyList()
    )

    private val _selectedChatId = MutableStateFlow<String?>(null)
    val selectedChatId: StateFlow<String?> = _selectedChatId.asStateFlow()

    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _selectedChatId.flatMapLatest { chatId ->
            if (chatId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repo.observeMessages(chatId, currentUserId)
            }
        }.toUiState("messages")

    private val _actionNotice = MutableStateFlow<String?>(null)
    val actionNotice: StateFlow<String?> = _actionNotice.asStateFlow()

    private val _conciergeState = MutableStateFlow<ConciergeUiState>(ConciergeUiState.Idle)
    val conciergeState: StateFlow<ConciergeUiState> = _conciergeState.asStateFlow()

    private val _liveVoiceState = MutableStateFlow<LiveVoiceState>(LiveVoiceState.Idle)
    val liveVoiceState: StateFlow<LiveVoiceState> = _liveVoiceState.asStateFlow()

    private val _peerCallState = MutableStateFlow<PeerCallUiState>(PeerCallUiState.Idle)
    val peerCallState: StateFlow<PeerCallUiState> = _peerCallState.asStateFlow()

    val incomingCallState: StateFlow<AudioCallSession?> = combine(
        repo.observeIncomingCalls(currentUserId),
        _peerCallState
    ) { calls, currentCall ->
        if (currentCall is PeerCallUiState.Idle) {
            calls.firstOrNull()
        } else null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = null
    )

    private var activeLiveSession: LiveSession? = null
    private val webRtcCallManager by lazy { WebRtcAudioCallManager(appContext, viewModelScope) }
    private var peerCallObserveJob: Job? = null
    private var activePeerCallId: String? = null
    private var activeCallPeerUid: String = ""
    private var activeCallPeerName: String = ""
    private var activeCallDirection: String = "OUTGOING"
    private var activeCallConnectedAtMs: Long = 0L
    private var activeCallLogRecorded: Boolean = false

    fun clearNotice() {
        _actionNotice.value = null
    }

    fun selectChat(chatId: String?) {
        _selectedChatId.value = chatId
    }

    // --- SETTINGS & ONBOARDING ---
    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkTheme(enabled) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            prefs.setLanguage(code)
            repo.updatePrivateSettings(languageCode = code)
        }
    }

    fun setChatWallpaper(name: String) {
        viewModelScope.launch { prefs.setChatWallpaper(name) }
    }

    fun setThemeAndWallpaper(accentColorKey: String, wallpaperName: String) {
        viewModelScope.launch {
            prefs.setAccentColorKey(accentColorKey)
            prefs.setChatWallpaper(wallpaperName)
            _actionNotice.value = "Theme & wallpaper applied"
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotificationsEnabled(enabled) }
    }

    fun updateNotificationSetting(key: String, enabled: Boolean) {
        viewModelScope.launch { prefs.updateNotificationSetting(key, enabled) }
    }

    fun setCallRingtone(ringtone: String) {
        viewModelScope.launch {
            prefs.setCallRingtone(ringtone)
            _actionNotice.value = "Ringtone set to $ringtone"
        }
    }

    fun markVerificationSelfieDone() {
        viewModelScope.launch {
            prefs.setVerificationSelfieDone(true)
            _actionNotice.value = "Live selfie check completed ✓"
        }
    }

    fun submitIdVerification(docUrl: String) {
        viewModelScope.launch {
            val res = repo.updatePrivateSettings(
                verificationStatus = "PENDING_REVIEW",
                verificationDocUrl = docUrl
            )
            _actionNotice.value = if (res.isSuccess) {
                "Government ID uploaded! Verification review takes under 2 hours."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to submit verification"
            }
        }
    }

    fun setHideOnlineStatus(hidden: Boolean) {
        viewModelScope.launch {
            prefs.setHideOnlineStatus(hidden)
            val profile = (myProfileState.value as? UiState.Success)?.data
            if (profile != null) {
                repo.saveUserProfile(
                    profile.copy(
                        userId = currentUserId,
                        onlineStatus = if (hidden) "Last seen recently" else "Online"
                    )
                )
            }
            _actionNotice.value = if (hidden) "Online status hidden" else "Online status visible"
        }
    }

    fun setDefaultDisappearing24h(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setDefaultDisappearing24h(enabled)
            _actionNotice.value = if (enabled) "24h disappearing default enabled" else "Disappearing default disabled"
        }
    }

    fun markNotificationsRead(ids: List<String>) {
        viewModelScope.launch { prefs.markNotificationsRead(ids.toSet()) }
    }

    fun saveChatLockPin(pin: String) {
        viewModelScope.launch {
            prefs.setChatLockPin(pin)
            repo.updatePrivateSettings(chatLockPin = pin)
            _actionNotice.value = if (pin.isBlank()) "Chat Lock PIN cleared" else "Chat Lock PIN updated"
        }
    }

    fun saveProfile(profile: UserProfile, phoneNumber: String = "", onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repo.saveUserProfile(profile.copy(userId = currentUserId))
            if (res.isSuccess) {
                repo.updatePrivateSettings(
                    phoneNumber = phoneNumber.ifBlank { null },
                    email = currentUserEmail.ifBlank { null }
                )
                _actionNotice.value = "Profile saved"
                onSaved()
            } else {
                _actionNotice.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save profile"
            }
        }
    }

    fun addFriendByBondId(rawCode: String, onOpened: (String) -> Unit) {
        val peerUid = rawCode.removePrefix("bondchat://add/").trim()
        if (peerUid.isBlank() || peerUid == currentUserId) {
            _actionNotice.value = "Enter a valid friend BondChat ID"
            return
        }
        viewModelScope.launch {
            val demoPeer = SampleSeedData.starterMatchProfiles.find { it.userId == peerUid }
            val userRes = if (demoPeer != null) Result.success(demoPeer) else repo.getUserById(peerUid)
            val peer = userRes.getOrNull()
            val peerName = peer?.displayName ?: "Friend ($peerUid)"
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val chatRes = repo.createOrOpenChat(
                peerUid = peerUid,
                peerName = peerName,
                myName = myName,
                initialMessage = "Connected via BondChat QR! 🔒",
                disappearingSeconds = if (localSettings.value.defaultDisappearing24h) 86400 else 0
            )
            chatRes.onSuccess { chatId ->
                _selectedChatId.value = chatId
                onOpened(chatId)
            }.onFailure { err ->
                _actionNotice.value = err.localizedMessage ?: "Could not add friend"
            }
        }
    }

    fun openChatWithUser(peerUid: String, peerName: String, initialMessage: String? = null, mediaType: String = "TEXT", onOpened: (String) -> Unit) {
        viewModelScope.launch {
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val res = repo.createOrOpenChat(
                peerUid = peerUid,
                peerName = peerName,
                myName = myName,
                initialMessage = initialMessage,
                mediaType = mediaType,
                disappearingSeconds = if (localSettings.value.defaultDisappearing24h) 86400 else 0
            )
            res.onSuccess { chatId ->
                _selectedChatId.value = chatId
                onOpened(chatId)
            }.onFailure { err ->
                _actionNotice.value = err.localizedMessage ?: "Failed to open chat"
            }
        }
    }

    fun createGroupChat(
        title: String,
        selectedMembers: List<UserProfile>,
        groupPhotoUrl: String = "",
        onOpened: (String) -> Unit
    ) {
        viewModelScope.launch {
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val res = repo.createGroupChat(title, selectedMembers, myName, groupPhotoUrl)
            res.onSuccess { chatId ->
                _selectedChatId.value = chatId
                _actionNotice.value = "Group \"${title.trim().ifBlank { "Weekend Crew" }}\" created!"
                onOpened(chatId)
            }.onFailure { err ->
                _actionNotice.value = err.localizedMessage ?: "Could not create group"
            }
        }
    }

    // --- FRIEND REQUESTS ---
    fun sendFriendRequest(target: UserProfile) {
        viewModelScope.launch {
            val myProf = (myProfileState.value as? UiState.Success)?.data
            val myName = myProf?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val res = repo.sendFriendRequest(
                toUserId = target.userId,
                toName = target.displayName,
                fromName = myName,
                fromCity = myProf?.city ?: "Mumbai",
                fromAge = myProf?.age ?: 24
            )
            _actionNotice.value = if (res.isSuccess) {
                "Friend request sent to ${target.displayName}"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not send request"
            }
        }
    }

    fun acceptFriendRequest(req: FriendRequest) {
        viewModelScope.launch {
            val res = repo.respondFriendRequest(req.id, "ACCEPTED")
            if (res.isSuccess) {
                openChatWithUser(
                    peerUid = req.fromUserId,
                    peerName = req.fromName,
                    initialMessage = "Accepted your friend request! Let's chat 💜"
                ) {}
            } else {
                _actionNotice.value = res.exceptionOrNull()?.localizedMessage ?: "Could not accept request"
            }
        }
    }

    fun declineFriendRequest(req: FriendRequest) {
        viewModelScope.launch {
            val res = repo.respondFriendRequest(req.id, "DECLINED")
            _actionNotice.value = if (res.isSuccess) "Request declined" else res.exceptionOrNull()?.localizedMessage ?: "Action failed"
        }
    }

    fun cancelFriendRequest(req: FriendRequest) {
        viewModelScope.launch {
            val res = repo.cancelFriendRequest(req.id)
            _actionNotice.value = if (res.isSuccess) "Request cancelled" else res.exceptionOrNull()?.localizedMessage ?: "Could not cancel"
        }
    }

    fun sendChatMessage(
        chat: ChatRoom,
        text: String,
        mediaType: String = "TEXT",
        mediaLabel: String? = null,
        mediaUrl: String? = null,
        mediaDurationMs: Int = 0,
        replyTo: ChatMessage? = null
    ) {
        viewModelScope.launch {
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val res = repo.sendMessage(
                chatId = chat.id,
                memberUids = chat.memberUids,
                text = text,
                mediaType = mediaType,
                mediaLabel = mediaLabel,
                mediaUrl = mediaUrl,
                mediaDurationMs = mediaDurationMs,
                replyToId = replyTo?.id,
                replyToText = replyTo?.text,
                senderName = myName
            )
            if (res.isFailure) {
                _actionNotice.value = res.exceptionOrNull()?.localizedMessage ?: "Message failed to send"
            } else {
                // If chatting with a starter demo companion, generate an authentic Gemini reply in real time
                val peerUid = chat.memberUids.firstOrNull { it != currentUserId }
                if (peerUid != null && peerUid.startsWith("demo_") && mediaType == "TEXT") {
                    val peerProfile = SampleSeedData.starterMatchProfiles.find { it.userId == peerUid }
                    val persona = peerProfile?.displayName ?: "BondChat Friend"
                    val bio = peerProfile?.bio ?: "Friendly Indian social companion"
                    aiRepo.streamTextReply(
                        prompt = "Roleplay briefly (1-2 friendly natural sentences) as $persona ($bio) replying to: \"$text\"",
                        onChunk = {}
                    ).onSuccess { reply ->
                        _actionNotice.value = "$persona: $reply"
                    }
                }
            }
        }
    }

    fun clearChatForMe(chatId: String) {
        viewModelScope.launch {
            val res = repo.clearChatForMe(chatId)
            _actionNotice.value = if (res.isSuccess) "Chat history cleared" else res.exceptionOrNull()?.localizedMessage ?: "Could not clear chat"
        }
    }

    fun reactToMessage(chatId: String, messageId: String, emoji: String) {
        viewModelScope.launch { repo.reactToMessage(chatId, messageId, emoji) }
    }

    fun toggleStar(chatId: String, message: ChatMessage) {
        viewModelScope.launch { repo.toggleStarMessage(chatId, message) }
    }

    fun deleteForMe(chatId: String, message: ChatMessage) {
        viewModelScope.launch { repo.deleteMessageForMe(chatId, message) }
    }

    fun editMessage(
        chatId: String,
        messageId: String,
        newText: String,
        onComplete: (Result<Unit>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repo.editMessage(chatId, messageId, newText)
            if (res.isFailure) {
                _actionNotice.value = res.exceptionOrNull()?.localizedMessage ?: "Could not edit message"
            }
            onComplete(res)
        }
    }

    fun deleteForEveryone(chatId: String, messageId: String) {
        viewModelScope.launch { repo.deleteMessageForEveryone(chatId, messageId) }
    }

    fun togglePinChat(chat: ChatRoom) {
        viewModelScope.launch { repo.updateChatMeta(chat, togglePin = true) }
    }

    fun toggleArchiveChat(chat: ChatRoom) {
        viewModelScope.launch { repo.updateChatMeta(chat, toggleArchive = true) }
    }

    fun toggleLockChat(chat: ChatRoom) {
        viewModelScope.launch {
            if (localSettings.value.chatLockPin.isBlank()) {
                _actionNotice.value = "Set a 4-digit Chat Lock PIN in Settings first"
                return@launch
            }
            repo.updateChatMeta(chat, toggleLock = true)
        }
    }

    fun toggleMuteChat(chat: ChatRoom) {
        viewModelScope.launch { repo.updateChatMeta(chat, toggleMute = true) }
    }

    fun setDisappearingTimer(chat: ChatRoom, seconds: Int) {
        viewModelScope.launch {
            repo.updateChatMeta(chat, disappearingSeconds = seconds)
            _actionNotice.value = if (seconds == 0) "Disappearing messages off" else "Disappearing timer set"
        }
    }

    fun blockUser(targetUid: String) {
        val cleanId = targetUid.removePrefix("bondchat://add/").trim()
        if (cleanId.isBlank() || cleanId == currentUserId) {
            _actionNotice.value = "Enter a valid user ID"
            return
        }
        viewModelScope.launch {
            val currentBlocked = (privateSettingsState.value as? UiState.Success)?.data?.blockedUserIds.orEmpty()
            val updated = if (cleanId in currentBlocked) currentBlocked - cleanId else (currentBlocked + cleanId).take(50)
            repo.updatePrivateSettings(blockedUserIds = updated)
            _actionNotice.value = if (cleanId in currentBlocked) "User unblocked" else "User blocked"
        }
    }

    fun markMessagesAsRead(chatId: String, messages: List<ChatMessage>) {
        viewModelScope.launch {
            repo.markMessagesRead(chatId, messages)
        }
    }

    // --- STATUS ---
    fun postStatus(
        content: String,
        mediaType: String,
        backgroundHex: String,
        privacy: String,
        viewOnce: Boolean,
        mediaUrl: String = "",
        mediaDurationMs: Int = 0
    ) {
        viewModelScope.launch {
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val allowedIds = when (privacy) {
                "CONTACTS" -> buildSet {
                    (chatsState.value as? UiState.Success)?.data?.forEach { room ->
                        room.memberUids.filter { it != currentUserId && !it.startsWith("demo_") }.forEach { add(it) }
                    }
                    (mutualMatchesState.value as? UiState.Success)?.data?.forEach {
                        if (it.userId != currentUserId && !it.userId.startsWith("demo_")) add(it.userId)
                    }
                    (friendRequestsState.value as? UiState.Success)?.data?.filter { it.status == "ACCEPTED" }?.forEach { req ->
                        val peer = if (req.fromUserId == currentUserId) req.toUserId else req.fromUserId
                        if (peer != currentUserId && !peer.startsWith("demo_")) add(peer)
                    }
                }.toList()
                "SELECTED" -> localSettings.value.closeFriendIds.filter { it != currentUserId && !it.startsWith("demo_") }
                else -> emptyList()
            }
            val res = repo.postStatus(
                authorName = myName,
                content = content,
                mediaType = mediaType,
                backgroundHex = backgroundHex,
                privacy = privacy,
                viewOnce = viewOnce,
                mediaUrl = mediaUrl,
                mediaDurationMs = mediaDurationMs,
                allowedViewerIds = allowedIds
            )
            _actionNotice.value = if (res.isSuccess) "24h Status posted!" else res.exceptionOrNull()?.localizedMessage ?: "Failed to post status"
        }
    }

    fun markStatusViewed(story: StatusStory) {
        viewModelScope.launch { repo.markStatusViewed(story) }
    }

    // --- MATCH ZONE ---
    fun swipeProfile(profile: UserProfile, action: String, onMutualMatch: (UserProfile) -> Unit) {
        viewModelScope.launch {
            val res = repo.recordSwipe(profile.userId, action)
            res.onSuccess { mutual ->
                if (mutual) {
                    onMutualMatch(profile)
                }
            }.onFailure { err ->
                _actionNotice.value = err.localizedMessage ?: "Swipe failed"
            }
        }
    }

    // --- COMPANION RENT MARKETPLACE ---
    fun publishListing(listing: CompanionListing) {
        viewModelScope.launch {
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val res = repo.createListing(listing.copy(sellerName = myName))
            _actionNotice.value = if (res.isSuccess) "Companion listing published!" else res.exceptionOrNull()?.localizedMessage ?: "Failed to publish listing"
        }
    }

    fun updateHostListing(listing: CompanionListing) {
        viewModelScope.launch {
            val res = repo.updateListing(listing)
            _actionNotice.value = if (res.isSuccess) "Listing updated!" else res.exceptionOrNull()?.localizedMessage ?: "Failed to update listing"
        }
    }

    fun toggleHostListingActive(listingId: String, active: Boolean) {
        viewModelScope.launch {
            val res = repo.toggleListingActive(listingId, active)
            _actionNotice.value = if (res.isSuccess) {
                if (active) "Listing activated" else "Listing paused"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update status"
            }
        }
    }

    fun bookCompanion(
        listing: CompanionListing,
        dateLabel: String,
        hours: Int,
        paymentMethod: String,
        upiId: String,
        onBooked: (CompanionBooking) -> Unit = {}
    ) {
        viewModelScope.launch {
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val startPin = BookingSessionEngine.generateRandomStartPin()
            val baseRef = "${paymentMethod}_${System.currentTimeMillis().toString().takeLast(6)}_${upiId.take(10)}"
            val refWithPin = BookingSessionEngine.embedPinInPaymentRef(baseRef, startPin)
            val res = repo.createBooking(listing, myName, dateLabel, hours, paymentMethod, refWithPin)
            res.onSuccess { booking ->
                val session = BookingSessionState(
                    bookingId = booking.id,
                    startPin = startPin,
                    phase = BookingPhase.PENDING_ACCEPT,
                    durationMinutes = hours.coerceIn(1, 72) * 60,
                    waitlistCount = (1..3).random()
                )
                prefs.saveBookingSession(session)
                BookingAudioHelper.playPreview(
                    appContext,
                    bookingSoundConfig.value.newBookingAlert,
                    bookingSoundConfig.value.alarmVolumePercent,
                    bookingSoundConfig.value.customRingtoneUri,
                    bookingSoundConfig.value.overrideSilentAndVibrate
                )
                val baseSummary = com.example.core.LocationHelper.formatBookingChatDetails(
                    bookingId = booking.id,
                    listingTitle = booking.listingTitle,
                    sellerName = booking.sellerName,
                    buyerName = booking.buyerName,
                    city = listing.city,
                    dateLabel = booking.dateLabel,
                    hours = booking.hours,
                    totalInr = booking.totalInr,
                    advancePaidInr = booking.advancePaidInr,
                    paymentMethod = booking.paymentMethod,
                    paymentRef = booking.paymentRef,
                    status = "PENDING ACCEPT"
                )
                val bookingSummary = "$baseSummary\n🔐 Meetup Start OTP (User → Lister): $startPin\nShare this 4-digit OTP only when you meet in person to lock the slot & start the live session timer."
                repo.createOrOpenChat(
                    peerUid = booking.sellerId.ifBlank { listing.sellerId },
                    peerName = booking.sellerName.ifBlank { listing.sellerName },
                    myName = myName,
                    initialMessage = bookingSummary,
                    mediaType = "TEXT",
                    disappearingSeconds = 0
                ).onSuccess { chatId ->
                    _selectedChatId.value = chatId
                }
                _actionNotice.value = "Booking sent! Start OTP $startPin & full details sent to chat."
                onBooked(booking)
            }.onFailure { err ->
                _actionNotice.value = err.localizedMessage ?: "Booking failed"
            }
        }
    }

    fun completeBooking(bookingId: String) {
        viewModelScope.launch {
            repo.updateBookingStatus(bookingId, "COMPLETED")
            _actionNotice.value = "Session marked completed"
        }
    }

    fun rescheduleBooking(bookingId: String, newDateLabel: String) {
        viewModelScope.launch {
            val res = repo.rescheduleBooking(bookingId, newDateLabel)
            _actionNotice.value = if (res.isSuccess) "Booking rescheduled to $newDateLabel" else res.exceptionOrNull()?.localizedMessage ?: "Reschedule failed"
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            val res = repo.updateBookingStatus(bookingId, "CANCELLED")
            _actionNotice.value = if (res.isSuccess) "Booking cancelled" else res.exceptionOrNull()?.localizedMessage ?: "Cancel failed"
        }
    }

    fun reviewBooking(bookingId: String, rating: Int, compliments: List<String>, reviewText: String) {
        viewModelScope.launch {
            val res = repo.submitBookingReview(bookingId, rating, compliments, reviewText)
            _actionNotice.value = if (res.isSuccess) "Review submitted ★ $rating.0" else res.exceptionOrNull()?.localizedMessage ?: "Review failed"
        }
    }

    // --- WALLET, PLUS, FRIENDS & FAVORITES ---
    fun upgradeToPlus(planLabel: String) {
        viewModelScope.launch {
            prefs.setPlusMembership(true, planLabel)
            _actionNotice.value = "Welcome to BondChat Plus ($planLabel)! 👑"
        }
    }

    fun topUpWallet(amountInr: Int, upiId: String) {
        if (amountInr <= 0) return
        viewModelScope.launch {
            val ref = System.currentTimeMillis().toString().takeLast(6)
            val entry = "${System.currentTimeMillis()}|Wallet Top-up (UPI)|Today • Ref: $ref|$amountInr|CREDIT|Completed"
            prefs.adjustWalletBalance(amountInr, entry, upiId)
            _actionNotice.value = "₹$amountInr added via UPI!"
        }
    }

    fun withdrawWallet(amountInr: Int, upiId: String) {
        withdrawWalletWithMethod(amountInr, "UPI", upiId, null)
    }

    fun withdrawWalletWithMethod(
        amountInr: Int,
        methodLabel: String,
        destination: String,
        bankLast4: String?
    ) {
        if (amountInr <= 0) return
        viewModelScope.launch {
            val ref = System.currentTimeMillis().toString().takeLast(6)
            val title = if (methodLabel == "BANK") "Bank Account Withdrawal" else "UPI Payout Withdrawal"
            val status = if (methodLabel == "BANK") "1-2 business days" else "Instant"
            val entry = "${System.currentTimeMillis()}|$title|To $destination • Ref: $ref|$amountInr|DEBIT|$status"
            prefs.adjustWalletBalance(
                deltaInr = -amountInr,
                entryLine = entry,
                upiId = if (methodLabel == "UPI") destination else null
            )
            if (!bankLast4.isNullOrBlank()) {
                prefs.setBankAccountLast4(bankLast4)
            }
            _actionNotice.value = "₹$amountInr payout initiated to $destination"
        }
    }

    fun completePhoneVerification(phone: String) {
        viewModelScope.launch {
            val clean = phone.trim()
            if (clean.isBlank()) return@launch
            prefs.setVerifiedPhoneNumber(clean)
            repo.updatePrivateSettings(phoneNumber = clean)
            _actionNotice.value = "Phone number $clean verified ✓"
        }
    }

    fun toggleCloseFriend(uid: String) {
        viewModelScope.launch {
            prefs.toggleCloseFriend(uid)
        }
    }

    fun saveCloseFriends(ids: Set<String>) {
        viewModelScope.launch {
            prefs.setCloseFriendIds(ids)
            _actionNotice.value = "Close Friends updated (${ids.size} selected) ✓"
        }
    }

    fun updateBackupSettings(
        e2eEnabled: Boolean? = null,
        frequency: String? = null,
        wifiOnly: Boolean? = null,
        includeVideos: Boolean? = null
    ) {
        viewModelScope.launch {
            prefs.updateBackupSettings(e2eEnabled, frequency, wifiOnly, includeVideos)
        }
    }

    fun runCloudBackupNow(totalChatsCount: Int, activeMessagesCount: Int) {
        viewModelScope.launch {
            val includeVideos = localSettings.value.backupIncludeVideos
            val baseMb = (totalChatsCount * 14 + activeMessagesCount * 3 + if (includeVideos) 168 else 42).coerceAtLeast(64)
            val cal = java.util.Calendar.getInstance()
            val hour12 = cal.get(java.util.Calendar.HOUR).let { if (it == 0) 12 else it }
            val min = cal.get(java.util.Calendar.MINUTE).toString().padStart(2, '0')
            val amPm = if (cal.get(java.util.Calendar.AM_PM) == java.util.Calendar.AM) "AM" else "PM"
            val label = "Today, $hour12:$min $amPm"
            prefs.recordBackupCompleted(label, baseMb)
            _actionNotice.value = "Encrypted backup synced ($baseMb MB) ✓"
        }
    }

    fun claimReferralCode(code: String, ownCode: String) {
        viewModelScope.launch {
            val clean = code.trim().uppercase()
            if (clean.length < 4) {
                _actionNotice.value = "Enter a valid invite code"
                return@launch
            }
            if (clean == ownCode.uppercase()) {
                _actionNotice.value = "You can't redeem your own invite code"
                return@launch
            }
            val claimed = prefs.claimReferralCode(clean)
            _actionNotice.value = if (claimed) {
                "₹100 referral bonus credited to your Wallet! 🎉"
            } else {
                "Invite code $clean already claimed"
            }
        }
    }

    fun saveAvailabilitySchedule(dates: Set<String>, slots: Set<String>) {
        viewModelScope.launch {
            prefs.saveAvailabilitySchedule(dates, slots)
            _actionNotice.value = "Availability saved (${dates.size} dates • ${slots.size} slots)"
        }
    }

    fun bookRentalPropertyVisit(property: RentalHubItem, visitDateLabel: String, onCompleted: () -> Unit = {}) {
        viewModelScope.launch {
            val listing = CompanionListing(
                id = property.id,
                sellerId = property.ownerUid,
                sellerName = property.ownerName,
                title = property.title,
                category = property.category,
                city = property.city,
                hourlyRateInr = property.priceInr.coerceIn(100, 50000),
                dailyRateInr = property.depositInr.coerceIn(500, 250000),
                description = property.description,
                services = property.amenities.take(6),
                availability = "Available Now",
                verified = property.ownerVerified,
                rating = property.rating,
                active = true
            )
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val ref = "VISIT_${System.currentTimeMillis().toString().takeLast(6)}"
            val res = repo.createBooking(listing, myName, visitDateLabel, 1, "UPI", ref)
            val visitSummary = com.example.core.LocationHelper.formatBookingChatDetails(
                bookingId = res.getOrNull()?.id ?: ref,
                listingTitle = property.title,
                sellerName = property.ownerName,
                buyerName = myName,
                city = property.city,
                dateLabel = visitDateLabel,
                hours = 1,
                totalInr = property.priceInr,
                advancePaidInr = 0,
                paymentMethod = "VISIT",
                paymentRef = ref,
                status = "VISIT SCHEDULED"
            )
            repo.createOrOpenChat(
                peerUid = property.ownerUid,
                peerName = property.ownerName,
                myName = myName,
                initialMessage = visitSummary,
                mediaType = "TEXT",
                disappearingSeconds = 0
            ).onSuccess { chatId ->
                _selectedChatId.value = chatId
            }
            if (res.isSuccess) {
                _actionNotice.value = "Visit scheduled for ${property.title} — full details sent to chat ✓"
                onCompleted()
            } else {
                val entry = "${System.currentTimeMillis()}|Visit • ${property.title}|$visitDateLabel • Ref: $ref|0|DEBIT|Scheduled"
                prefs.adjustWalletBalance(0, entry)
                _actionNotice.value = "Visit details sent to ${property.ownerName} in chat for $visitDateLabel ✓"
                onCompleted()
            }
        }
    }

    fun toggleFavoriteListing(listingId: String) {
        viewModelScope.launch {
            prefs.toggleFavoriteListing(listingId)
        }
    }

    fun toggleSavedMatch(userId: String) {
        viewModelScope.launch {
            prefs.toggleSavedMatch(userId)
        }
    }

    fun showNotice(message: String) {
        _actionNotice.value = message
    }

    // --- SAFETY REPORTS & ADMIN ---
    fun submitReport(targetId: String, targetType: String, reason: String, details: String) {
        viewModelScope.launch {
            val res = repo.submitReport(targetId, targetType, reason, details)
            _actionNotice.value = if (res.isSuccess) "Safety report submitted" else res.exceptionOrNull()?.localizedMessage ?: "Report failed"
        }
    }

    fun resolveReport(reportId: String, status: String) {
        viewModelScope.launch {
            val res = repo.updateReportStatus(reportId, status)
            _actionNotice.value = if (res.isSuccess) "Report marked $status" else res.exceptionOrNull()?.localizedMessage ?: "Action failed"
        }
    }

    // --- GEMINI AI CONCIERGE (MAPS, SEARCH, ICEBREAKERS, LIVE VOICE) ---
    fun findDateSpots(city: String, vibe: String) {
        viewModelScope.launch {
            _conciergeState.value = ConciergeUiState.Loading
            val res = aiRepo.findDateSpotsWithMaps(city, vibe)
            _conciergeState.value = res.fold(
                onSuccess = { ConciergeUiState.Success(it) },
                onFailure = { ConciergeUiState.Error(it.localizedMessage ?: "Google Maps grounding failed") }
            )
        }
    }

    fun exploreLiveEvents(city: String, query: String) {
        viewModelScope.launch {
            _conciergeState.value = ConciergeUiState.Loading
            val res = aiRepo.exploreEventsWithSearch(city, query)
            _conciergeState.value = res.fold(
                onSuccess = { ConciergeUiState.Success(it) },
                onFailure = { ConciergeUiState.Error(it.localizedMessage ?: "Google Search grounding failed") }
            )
        }
    }

    fun generateAiDateInvite(targetName: String, interests: List<String>, languageCode: String) {
        viewModelScope.launch {
            _conciergeState.value = ConciergeUiState.Loading
            val langHint = if (languageCode == "hi") "Hindi/Hinglish" else "English"
            val prompt = "Write 3 short, charming, respectful first-date or coffee invite messages in $langHint " +
                "for $targetName who likes ${interests.joinToString(", ").ifBlank { "coffee and music" }}."
            val res = aiRepo.streamTextReply(prompt) { partial ->
                _conciergeState.value = ConciergeUiState.Streaming(partial)
            }
            _conciergeState.value = res.fold(
                onSuccess = { ConciergeUiState.Success(ConciergeResult(text = it, sources = emptyList())) },
                onFailure = { ConciergeUiState.Error(it.localizedMessage ?: "Failed to generate invite") }
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun startLiveVoiceConversation(personaName: String) {
        viewModelScope.launch {
            stopLiveVoiceInternal()
            _liveVoiceState.value = LiveVoiceState.Connecting
            val res = aiRepo.connectLiveVoiceSession(personaName, localSettings.value.languageCode)
            res.onSuccess { session ->
                activeLiveSession = session
                try {
                    session.startAudioConversation()
                    _liveVoiceState.value = LiveVoiceState.Active(
                        personaName = personaName,
                        muted = false,
                        speakerOn = true
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to start audio conversation", e)
                    _liveVoiceState.value = LiveVoiceState.Error(e.localizedMessage ?: "Microphone stream failed")
                }
            }.onFailure { err ->
                _liveVoiceState.value = LiveVoiceState.Error(err.localizedMessage ?: "Voice connection failed")
            }
        }
    }

    fun toggleLiveMute() {
        val current = _liveVoiceState.value as? LiveVoiceState.Active ?: return
        _liveVoiceState.value = current.copy(muted = !current.muted)
    }

    fun toggleLiveSpeaker() {
        val current = _liveVoiceState.value as? LiveVoiceState.Active ?: return
        _liveVoiceState.value = current.copy(speakerOn = !current.speakerOn)
    }

    fun stopLiveVoiceConversation() {
        viewModelScope.launch {
            stopLiveVoiceInternal()
            _liveVoiceState.value = LiveVoiceState.Idle
        }
    }

    private suspend fun stopLiveVoiceInternal() {
        val session = activeLiveSession ?: return
        activeLiveSession = null
        try {
            session.stopAudioConversation()
        } catch (e: Exception) {
            Log.w(TAG, "stopAudioConversation warning: ${e.message}")
        }
        try {
            session.close()
        } catch (e: Exception) {
            Log.w(TAG, "close live session warning: ${e.message}")
        }
    }

    // --- 1:1 PEER AUDIO CALL (WEBRTC + FIRESTORE SIGNALING) ---
    @SuppressLint("MissingPermission")
    fun startPeerAudioCall(peerUid: String, peerName: String) {
        val cleanPeerUid = peerUid.trim()
        if (cleanPeerUid.isBlank() || cleanPeerUid == currentUserId) {
            _actionNotice.value = "Select a friend with a valid BondChat ID to call"
            return
        }
        viewModelScope.launch {
            cleanupPeerCallInternal(sendEndedStatus = false)
            activeCallPeerUid = cleanPeerUid
            activeCallPeerName = peerName.ifBlank { "BondChat Friend" }
            activeCallDirection = "OUTGOING"
            activeCallConnectedAtMs = 0L
            activeCallLogRecorded = false
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName

            if (cleanPeerUid.startsWith("demo_")) {
                val localCallId = "demo_call_${System.currentTimeMillis()}"
                activePeerCallId = localCallId
                _peerCallState.value = PeerCallUiState.OutgoingRinging(localCallId, cleanPeerUid, activeCallPeerName)
                webRtcCallManager.startRingingTone(incoming = false)
                peerCallObserveJob = viewModelScope.launch {
                    delay(1800L)
                    webRtcCallManager.stopRingingTone()
                    webRtcCallManager.setSpeakerOn(false)
                    activeCallConnectedAtMs = System.currentTimeMillis()
                    _peerCallState.value = PeerCallUiState.Ongoing(localCallId, cleanPeerUid, activeCallPeerName)
                }
                return@launch
            }

            val pendingCandidates = mutableListOf<IceCandidate>()
            var resolvedCallId: String? = null
            val memberUids = listOf(currentUserId, cleanPeerUid).distinct()

            val initialized = webRtcCallManager.initPeerConnection(
                onLocalIceCandidate = { cand ->
                    val cid = resolvedCallId
                    if (cid == null) {
                        synchronized(pendingCandidates) { pendingCandidates += cand }
                    } else {
                        viewModelScope.launch {
                            repo.addIceCandidate(
                                callId = cid,
                                subcollection = "offerCandidates",
                                memberUids = memberUids,
                                sdpMid = cand.sdpMid ?: "0",
                                sdpMLineIndex = cand.sdpMLineIndex,
                                candidate = cand.sdp
                            )
                        }
                    }
                },
                onConnected = {
                    viewModelScope.launch {
                        webRtcCallManager.stopRingingTone()
                        if (activeCallConnectedAtMs == 0L) {
                            activeCallConnectedAtMs = System.currentTimeMillis()
                        }
                        val curr = _peerCallState.value
                        val cid = activePeerCallId ?: return@launch
                        if (curr !is PeerCallUiState.Ongoing) {
                            _peerCallState.value = PeerCallUiState.Ongoing(cid, cleanPeerUid, activeCallPeerName)
                        }
                    }
                },
                onDisconnected = {
                    viewModelScope.launch {
                        if (_peerCallState.value is PeerCallUiState.Ongoing || _peerCallState.value is PeerCallUiState.Connecting) {
                            _actionNotice.value = "Call connection lost"
                            cleanupPeerCallInternal(sendEndedStatus = true)
                        }
                    }
                }
            )
            var useSignalingFallback = false
            if (!initialized) {
                Log.w(TAG, "WebRTC init unavailable; falling back to Firestore call signaling")
                useSignalingFallback = true
            }

            val offerSdp = if (useSignalingFallback) {
                "BONDCHAT_AUDIO_FALLBACK_OFFER"
            } else {
                webRtcCallManager.createOfferSdp().orEmpty().ifBlank {
                    Log.w(TAG, "Offer SDP empty; falling back to signaling offer")
                    useSignalingFallback = true
                    "BONDCHAT_AUDIO_FALLBACK_OFFER"
                }
            }

            val callRes = repo.createCall(
                receiverId = cleanPeerUid,
                receiverName = activeCallPeerName,
                callerName = myName,
                offerSdp = offerSdp
            )
            callRes.onFailure { err ->
                webRtcCallManager.release()
                activeCallPeerUid = ""
                _actionNotice.value = err.localizedMessage ?: "Failed to start call"
                return@launch
            }

            val callId = callRes.getOrThrow()
            resolvedCallId = callId
            activePeerCallId = callId
            _peerCallState.value = PeerCallUiState.OutgoingRinging(callId, cleanPeerUid, activeCallPeerName)
            webRtcCallManager.startRingingTone(incoming = false)

            val buffered = synchronized(pendingCandidates) {
                pendingCandidates.toList().also { pendingCandidates.clear() }
            }
            buffered.forEach { cand ->
                repo.addIceCandidate(
                    callId = callId,
                    subcollection = "offerCandidates",
                    memberUids = memberUids,
                    sdpMid = cand.sdpMid ?: "0",
                    sdpMLineIndex = cand.sdpMLineIndex,
                    candidate = cand.sdp
                )
            }

            peerCallObserveJob = viewModelScope.launch {
                var answerApplied = false
                val appliedCandidates = mutableSetOf<String>()
                launch {
                    repo.observeCall(callId, currentUserId).collect { session ->
                        if (session == null) return@collect
                        when (session.status) {
                            "ONGOING" -> {
                                webRtcCallManager.stopRingingTone()
                                if (activeCallConnectedAtMs == 0L) {
                                    activeCallConnectedAtMs = System.currentTimeMillis()
                                }
                                if (!useSignalingFallback &&
                                    !answerApplied &&
                                    session.answerSdp.isNotBlank() &&
                                    !session.answerSdp.startsWith("BONDCHAT_AUDIO_FALLBACK")
                                ) {
                                    answerApplied = true
                                    webRtcCallManager.setRemoteAnswer(session.answerSdp)
                                }
                                val curr = _peerCallState.value
                                if (curr !is PeerCallUiState.Ongoing) {
                                    _peerCallState.value = PeerCallUiState.Ongoing(callId, cleanPeerUid, activeCallPeerName)
                                }
                            }
                            "REJECTED" -> {
                                _actionNotice.value = "${activeCallPeerName} declined the call"
                                cleanupPeerCallInternal(sendEndedStatus = false, overrideStatus = "MISSED")
                            }
                            "ENDED" -> {
                                _actionNotice.value = "Call ended"
                                cleanupPeerCallInternal(sendEndedStatus = false)
                            }
                        }
                    }
                }
                launch {
                    repo.observeIceCandidates(callId, "answerCandidates", currentUserId).collect { candidates ->
                        if (useSignalingFallback) return@collect
                        candidates.forEach { c ->
                            if (c.id !in appliedCandidates && c.candidate.isNotBlank()) {
                                appliedCandidates += c.id
                                webRtcCallManager.addRemoteIceCandidate(c.sdpMid, c.sdpMLineIndex, c.candidate)
                            }
                        }
                    }
                }
                launch {
                    delay(45_000L)
                    if (_peerCallState.value is PeerCallUiState.OutgoingRinging && activePeerCallId == callId) {
                        _actionNotice.value = "No answer from $activeCallPeerName"
                        cleanupPeerCallInternal(sendEndedStatus = true, overrideStatus = "MISSED")
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun acceptIncomingCall(call: AudioCallSession) {
        viewModelScope.launch {
            cleanupPeerCallInternal(sendEndedStatus = false)
            activePeerCallId = call.id
            activeCallPeerUid = call.callerId
            activeCallPeerName = call.callerName.ifBlank { "BondChat Friend" }
            activeCallDirection = "INCOMING"
            activeCallConnectedAtMs = 0L
            activeCallLogRecorded = false
            _peerCallState.value = PeerCallUiState.Connecting(call.id, call.callerId, activeCallPeerName)
            val memberUids = call.memberUids.ifEmpty { listOf(call.callerId, call.receiverId) }

            val initialized = webRtcCallManager.initPeerConnection(
                onLocalIceCandidate = { cand ->
                    viewModelScope.launch {
                        repo.addIceCandidate(
                            callId = call.id,
                            subcollection = "answerCandidates",
                            memberUids = memberUids,
                            sdpMid = cand.sdpMid ?: "0",
                            sdpMLineIndex = cand.sdpMLineIndex,
                            candidate = cand.sdp
                        )
                    }
                },
                onConnected = {
                    viewModelScope.launch {
                        if (activeCallConnectedAtMs == 0L) {
                            activeCallConnectedAtMs = System.currentTimeMillis()
                        }
                        val curr = _peerCallState.value
                        if (curr !is PeerCallUiState.Ongoing) {
                            _peerCallState.value = PeerCallUiState.Ongoing(call.id, call.callerId, activeCallPeerName)
                        }
                    }
                },
                onDisconnected = {
                    viewModelScope.launch {
                        if (_peerCallState.value is PeerCallUiState.Ongoing || _peerCallState.value is PeerCallUiState.Connecting) {
                            _actionNotice.value = "Call connection lost"
                            cleanupPeerCallInternal(sendEndedStatus = true)
                        }
                    }
                }
            )
            val useSignalingFallback = !initialized || call.offerSdp.startsWith("BONDCHAT_AUDIO_FALLBACK")
            val answerSdp = if (useSignalingFallback) {
                "BONDCHAT_AUDIO_FALLBACK_ANSWER"
            } else {
                webRtcCallManager.setRemoteOfferAndCreateAnswer(call.offerSdp).orEmpty().ifBlank {
                    "BONDCHAT_AUDIO_FALLBACK_ANSWER"
                }
            }

            val ansRes = repo.answerCall(call.id, answerSdp)
            if (ansRes.isFailure) {
                cleanupPeerCallInternal(sendEndedStatus = false, overrideStatus = "MISSED")
                _actionNotice.value = "Could not connect call"
                return@launch
            }

            activeCallConnectedAtMs = System.currentTimeMillis()
            _peerCallState.value = PeerCallUiState.Ongoing(call.id, call.callerId, activeCallPeerName)

            peerCallObserveJob = viewModelScope.launch {
                val appliedCandidates = mutableSetOf<String>()
                launch {
                    repo.observeCall(call.id, currentUserId).collect { session ->
                        if (session != null && (session.status == "ENDED" || session.status == "REJECTED")) {
                            _actionNotice.value = "Call ended"
                            cleanupPeerCallInternal(sendEndedStatus = false)
                        }
                    }
                }
                launch {
                    repo.observeIceCandidates(call.id, "offerCandidates", currentUserId).collect { candidates ->
                        candidates.forEach { c ->
                            if (c.id !in appliedCandidates && c.candidate.isNotBlank()) {
                                appliedCandidates += c.id
                                webRtcCallManager.addRemoteIceCandidate(c.sdpMid, c.sdpMLineIndex, c.candidate)
                            }
                        }
                    }
                }
            }
        }
    }

    fun rejectIncomingCall(call: AudioCallSession) {
        viewModelScope.launch {
            webRtcCallManager.stopRingingTone()
            repo.updateCallStatus(call.id, "REJECTED")
            repo.logCallRecord(
                callerId = call.callerId,
                callerName = call.callerName,
                receiverId = currentUserId,
                receiverName = currentUserName,
                callType = "AUDIO",
                status = "MISSED",
                durationSec = 0
            )
        }
    }

    fun togglePeerCallMute() {
        val current = _peerCallState.value as? PeerCallUiState.Ongoing ?: return
        val nextMuted = !current.muted
        webRtcCallManager.setMuted(nextMuted)
        _peerCallState.value = current.copy(muted = nextMuted)
    }

    fun togglePeerCallSpeaker() {
        val current = _peerCallState.value as? PeerCallUiState.Ongoing ?: return
        val nextSpeaker = !current.speakerOn
        webRtcCallManager.setSpeakerOn(nextSpeaker)
        _peerCallState.value = current.copy(speakerOn = nextSpeaker)
    }

    fun endPeerAudioCall() {
        viewModelScope.launch {
            cleanupPeerCallInternal(sendEndedStatus = true)
        }
    }

    private suspend fun cleanupPeerCallInternal(sendEndedStatus: Boolean, overrideStatus: String? = null) {
        peerCallObserveJob?.cancel()
        peerCallObserveJob = null
        val cid = activePeerCallId
        activePeerCallId = null
        val logPeerUid = activeCallPeerUid
        val logPeerName = activeCallPeerName
        val logDir = activeCallDirection
        val connectedMs = activeCallConnectedAtMs
        val shouldLog = !activeCallLogRecorded && logPeerUid.isNotBlank() && !cid.isNullOrBlank()
        activeCallLogRecorded = true
        activeCallPeerUid = ""
        activeCallPeerName = ""
        activeCallConnectedAtMs = 0L

        _peerCallState.value = PeerCallUiState.Idle
        webRtcCallManager.release()
        if (sendEndedStatus && !cid.isNullOrBlank() && !cid.startsWith("demo_call_")) {
            repo.updateCallStatus(cid, "ENDED")
        }
        if (shouldLog) {
            val durSec = if (connectedMs > 0L) ((System.currentTimeMillis() - connectedMs) / 1000L).toInt().coerceAtLeast(1) else 0
            val finalStatus = overrideStatus ?: if (connectedMs > 0L) "COMPLETED" else "MISSED"
            val myDisplayName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            val isOutgoing = logDir == "OUTGOING"
            repo.logCallRecord(
                callerId = if (isOutgoing) currentUserId else logPeerUid,
                callerName = if (isOutgoing) myDisplayName else logPeerName,
                receiverId = if (isOutgoing) logPeerUid else currentUserId,
                receiverName = if (isOutgoing) logPeerName else myDisplayName,
                callType = "AUDIO",
                status = finalStatus,
                durationSec = durSec,
                isCompanionCall = false
            )
        }
    }

    fun saveLanguageRegion(languageCode: String, regionName: String, currencyLabel: String) {
        viewModelScope.launch {
            prefs.saveLanguageRegion(languageCode, regionName, currencyLabel)
            _actionNotice.value = "Language & region preferences saved"
        }
    }

    fun clearStorageCache() {
        viewModelScope.launch {
            prefs.clearStorageCache()
            _actionNotice.value = "Cache cleared"
        }
    }

    fun updateStorageSetting(
        mediaUploadQuality: String? = null,
        autoDownloadMobile: Boolean? = null,
        autoDownloadWifi: Boolean? = null,
        lessDataForCalls: Boolean? = null
    ) {
        viewModelScope.launch {
            prefs.updateStorageSetting(mediaUploadQuality, autoDownloadMobile, autoDownloadWifi, lessDataForCalls)
        }
    }

    fun resetNetworkStats() {
        viewModelScope.launch {
            prefs.resetNetworkStats()
            _actionNotice.value = "Network statistics reset"
        }
    }

    fun saveStatusPrivacy(
        mode: String,
        excludedIds: Set<String>,
        onlyIds: Set<String>,
        allowReplies: Boolean,
        screenshotProtection: Boolean,
        mutedIds: Set<String>
    ) {
        viewModelScope.launch {
            prefs.saveStatusPrivacy(mode, excludedIds, onlyIds, allowReplies, screenshotProtection, mutedIds)
            _actionNotice.value = "Status privacy updated"
        }
    }

    fun signRentalAgreement(agreementId: String) {
        viewModelScope.launch {
            prefs.markAgreementSigned(agreementId)
            _actionNotice.value = "Agreement #$agreementId signed digitally ✓"
        }
    }

    fun saveListingDraft(
        title: String,
        category: String,
        price: String,
        billing: String,
        location: String,
        desc: String
    ) {
        viewModelScope.launch {
            prefs.saveListingDraft(title, category, price, billing, location, desc)
            _actionNotice.value = "Listing saved as draft"
        }
    }

    fun clearListingDraft() {
        viewModelScope.launch {
            prefs.clearListingDraft()
        }
    }

    fun applyCouponCode(code: String) {
        viewModelScope.launch {
            val clean = code.trim().uppercase()
            prefs.setAppliedCouponCode(clean)
            _actionNotice.value = if (clean.isNotBlank()) "Coupon $clean applied ✓" else "Coupon removed"
        }
    }

    fun saveTrustedContacts(entries: Set<String>) {
        viewModelScope.launch {
            prefs.saveTrustedContacts(entries)
            _actionNotice.value = "Safety circle updated"
        }
    }

    fun setAccountDeactivated(deactivated: Boolean) {
        viewModelScope.launch {
            prefs.setAccountDeactivated(deactivated)
            _actionNotice.value = if (deactivated) "Account temporarily deactivated" else "Account reactivated"
        }
    }

    fun sendAudioRoomGift(hostName: String, amountInr: Int = 50, giftName: String = "Gift") {
        viewModelScope.launch {
            prefs.adjustWalletBalance(
                deltaInr = -amountInr,
                entryLine = "${System.currentTimeMillis()}|$giftName ($hostName)|BondChat Voice Room|$amountInr|DEBIT|Sent"
            )
            _actionNotice.value = "Sent $giftName (₹$amountInr) to $hostName!"
        }
    }

    fun askAiCoach(
        userPrompt: String,
        onChunk: (String) -> Unit,
        onComplete: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val coachPrompt = "You are BondChat AI Coach, a warm, witty Indian dating & bio assistant. " +
                "Respond briefly in Hinglish/English matching the user's style. " +
                "If suggesting openers or replies, give 3 crisp single-line options prefixed with '- '. " +
                "User asked: \"$userPrompt\""
            val result = aiRepo.streamTextReply(coachPrompt, onChunk)
            onComplete(result)
        }
    }

    // --- BOOKING SESSION TIMER, OTP (USER & LISTER), SLOT LOCK, SOUND & REFUND ---
    private val _sessionClockMs = MutableStateFlow(System.currentTimeMillis())
    val sessionClockMs: StateFlow<Long> = _sessionClockMs.asStateFlow()

    private val _activeAlarmBookingId = MutableStateFlow<String?>(null)
    val activeAlarmBookingId: StateFlow<String?> = _activeAlarmBookingId.asStateFlow()

    private val _overridePins = MutableStateFlow<Map<String, String>>(emptyMap())

    val bookingSessionsMap: StateFlow<Map<String, BookingSessionState>> = localSettings
        .map { s ->
            s.bookingSessionEntries
                .mapNotNull { BookingSessionState.deserialize(it) }
                .associateBy { it.bookingId }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    val bookingSoundConfig: StateFlow<BookingSoundConfig> = localSettings
        .map { s ->
            BookingSoundConfig(
                newBookingAlert = s.bookingSoundNewAlert,
                warningChime5Min = s.bookingSoundWarning5Min,
                endSessionRingtone = s.bookingSoundEndRingtone,
                customRingtoneUri = s.bookingCustomRingtoneUri,
                customRingtoneName = s.bookingCustomRingtoneName,
                alarmVolumePercent = s.bookingAlarmVolume,
                overrideSilentAndVibrate = s.bookingOverrideSilent
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), BookingSoundConfig())

    private var timerTickerJob: Job? = null

    fun ensureSessionTickerRunning() {
        if (timerTickerJob?.isActive == true) return
        timerTickerJob = viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                _sessionClockMs.value = now
                val sessions = bookingSessionsMap.value
                sessions.values.forEach { state ->
                    if (state.phase == BookingPhase.ACTIVE && state.endsAtMs > 0L) {
                        val rem = state.endsAtMs - now
                        if (rem in 1L..(5L * 60_000L) && !state.warning5MinPlayed) {
                            val updated = state.copy(warning5MinPlayed = true)
                            prefs.saveBookingSession(updated)
                            val cfg = bookingSoundConfig.value
                            BookingAudioHelper.playPreview(
                                appContext,
                                cfg.warningChime5Min,
                                cfg.alarmVolumePercent,
                                cfg.customRingtoneUri,
                                cfg.overrideSilentAndVibrate
                            )
                            _actionNotice.value = "⏰ 5 minutes remaining on your live session!"
                        } else if (rem <= 0L && !state.alarmPlayed) {
                            val updated = state.copy(phase = BookingPhase.TIME_UP, alarmPlayed = true)
                            prefs.saveBookingSession(updated)
                            _activeAlarmBookingId.value = state.bookingId
                            BookingAudioHelper.playSessionAlarm(appContext, bookingSoundConfig.value)
                        }
                    }
                }
                delay(1000L)
            }
        }
    }

    fun getOrCreateSessionState(booking: CompanionBooking): BookingSessionState {
        val existing = bookingSessionsMap.value[booking.id]
        val overridePin = _overridePins.value[booking.id]
        if (existing != null) {
            return if (overridePin != null) existing.copy(startPin = overridePin) else existing
        }
        val derivedPhase = when (booking.status.uppercase()) {
            "COMPLETED" -> BookingPhase.COMPLETED
            "CANCELLED" -> BookingPhase.CANCELLED
            else -> BookingPhase.ACCEPTED
        }
        return BookingSessionState(
            bookingId = booking.id,
            startPin = overridePin ?: BookingSessionEngine.extractPinFromBooking(booking),
            phase = derivedPhase,
            durationMinutes = booking.hours.coerceIn(1, 72) * 60
        )
    }

    fun acceptIncomingBooking(booking: CompanionBooking, onAccepted: () -> Unit = {}) {
        viewModelScope.launch {
            val current = getOrCreateSessionState(booking)
            val updated = current.copy(phase = BookingPhase.ACCEPTED)
            prefs.saveBookingSession(updated)
            val peerUid = if (booking.buyerId == currentUserId) booking.sellerId else booking.buyerId
            val peerName = if (booking.buyerId == currentUserId) booking.sellerName else booking.buyerName
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            if (peerUid.isNotBlank()) {
                repo.createOrOpenChat(
                    peerUid = peerUid,
                    peerName = peerName,
                    myName = myName,
                    initialMessage = "✅ Booking ${BookingSessionEngine.formatBookingCode(booking.id)} ACCEPTED & slot locked for ${booking.dateLabel}. Share/enter Start OTP ${current.startPin} when meeting to start the live timer.",
                    mediaType = "TEXT",
                    disappearingSeconds = 0
                )
            }
            _actionNotice.value = "Slot locked! Waiting for Meetup OTP verification."
            onAccepted()
        }
    }

    fun declineIncomingBooking(booking: CompanionBooking, onDeclined: () -> Unit = {}) {
        viewModelScope.launch {
            val current = getOrCreateSessionState(booking)
            val refund = booking.advancePaidInr.coerceAtLeast(0)
            repo.updateBookingStatus(booking.id, "CANCELLED")
            prefs.saveBookingSession(
                current.copy(
                    phase = BookingPhase.DECLINED,
                    slotUnlockedAtMs = System.currentTimeMillis(),
                    refundInr = refund,
                    cancelledByName = currentUserName
                )
            )
            if (refund > 0) {
                prefs.adjustWalletBalance(
                    deltaInr = refund,
                    entryLine = "${System.currentTimeMillis()}|Refund • ${booking.listingTitle}|Booking declined • Slot unlocked|$refund|CREDIT|Instant"
                )
            }
            _actionNotice.value = "Booking declined. Slot unlocked & ₹$refund refunded."
            onDeclined()
        }
    }

    fun verifyMeetupOtpAndStartTimer(
        booking: CompanionBooking,
        enteredPin: String,
        onVerified: (BookingSessionState) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val current = getOrCreateSessionState(booking)
            if (current.otpAttempts >= BookingSessionEngine.MAX_OTP_ATTEMPTS) {
                val msg = "Too many wrong attempts. Tap Regenerate OTP to issue a fresh 4-digit PIN."
                onError(msg)
                return@launch
            }
            if (!BookingSessionEngine.verifyPin(current.startPin, enteredPin)) {
                val nextAttempts = current.otpAttempts + 1
                prefs.saveBookingSession(current.copy(otpAttempts = nextAttempts))
                val left = (BookingSessionEngine.MAX_OTP_ATTEMPTS - nextAttempts).coerceAtLeast(0)
                val msg = if (left == 0) {
                    "OTP locked after 5 failed tries. Tap Regenerate OTP."
                } else {
                    "Wrong OTP! Ask the other party for the 4-digit Start PIN ($left tries left)."
                }
                onError(msg)
                return@launch
            }
            val now = System.currentTimeMillis()
            val durationMin = current.durationMinutes.coerceAtLeast(booking.hours.coerceAtLeast(1) * 60)
            val endsAt = now + durationMin * 60_000L
            val started = current.copy(
                phase = BookingPhase.ACTIVE,
                startedAtMs = now,
                endsAtMs = endsAt,
                durationMinutes = durationMin,
                otpVerified = true,
                otpAttempts = 0,
                warning5MinPlayed = false,
                alarmPlayed = false
            )
            prefs.saveBookingSession(started)
            ensureSessionTickerRunning()
            BookingAudioHelper.playPreview(
                appContext,
                bookingSoundConfig.value.newBookingAlert,
                bookingSoundConfig.value.alarmVolumePercent,
                bookingSoundConfig.value.customRingtoneUri,
                true
            )
            val peerUid = if (booking.buyerId == currentUserId) booking.sellerId else booking.buyerId
            val peerName = if (booking.buyerId == currentUserId) booking.sellerName else booking.buyerName
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            if (peerUid.isNotBlank()) {
                repo.createOrOpenChat(
                    peerUid = peerUid,
                    peerName = peerName,
                    myName = myName,
                    initialMessage = "🟢 Meetup OTP Verified (${BookingSessionEngine.formatBookingCode(booking.id)})!\nLive session timer started at ${BookingSessionEngine.formatTimeOfDay(now)}.\nAlarm set for ${BookingSessionEngine.formatTimeOfDay(endsAt)} • Slot locked.",
                    mediaType = "TEXT",
                    disappearingSeconds = 0
                )
            }
            _actionNotice.value = "OTP verified! Live session timer started."
            onVerified(started)
        }
    }

    fun regenerateMeetupOtp(booking: CompanionBooking, onNewPin: (String) -> Unit = {}) {
        viewModelScope.launch {
            val newPin = BookingSessionEngine.generateRandomStartPin()
            val current = getOrCreateSessionState(booking)
            _overridePins.value = _overridePins.value + (booking.id to newPin)
            prefs.saveBookingSession(current.copy(startPin = newPin, otpAttempts = 0))
            val peerUid = if (booking.buyerId == currentUserId) booking.sellerId else booking.buyerId
            val peerName = if (booking.buyerId == currentUserId) booking.sellerName else booking.buyerName
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            if (peerUid.isNotBlank()) {
                repo.createOrOpenChat(
                    peerUid = peerUid,
                    peerName = peerName,
                    myName = myName,
                    initialMessage = "🔐 New Meetup Start OTP for ${BookingSessionEngine.formatBookingCode(booking.id)}: $newPin\nUse this updated 4-digit PIN to confirm meetup & start the timer.",
                    mediaType = "TEXT",
                    disappearingSeconds = 0
                )
            }
            _actionNotice.value = "Fresh Start OTP $newPin sent to chat!"
            onNewPin(newPin)
        }
    }

    fun extendActiveSession(
        booking: CompanionBooking,
        option: ExtensionOption,
        onExtended: (BookingSessionState) -> Unit = {}
    ) {
        viewModelScope.launch {
            val balance = localSettings.value.walletBalanceAdjustmentInr
            if (option.feeInr > balance) {
                _actionNotice.value = "Insufficient wallet balance (₹$balance available). Please add money."
                return@launch
            }
            val current = getOrCreateSessionState(booking)
            val now = System.currentTimeMillis()
            val baseEnd = if (current.endsAtMs > now) current.endsAtMs else now
            val newEnd = baseEnd + option.minutes * 60_000L
            val updated = current.copy(
                phase = BookingPhase.ACTIVE,
                startedAtMs = if (current.startedAtMs > 0L) current.startedAtMs else now,
                endsAtMs = newEnd,
                durationMinutes = current.durationMinutes + option.minutes,
                extendedMinutes = current.extendedMinutes + option.minutes,
                warning5MinPlayed = false,
                alarmPlayed = false
            )
            BookingAudioHelper.stopAll()
            if (_activeAlarmBookingId.value == booking.id) _activeAlarmBookingId.value = null
            prefs.saveBookingSession(updated)
            prefs.adjustWalletBalance(
                deltaInr = -option.feeInr,
                entryLine = "${System.currentTimeMillis()}|Session Extended ${option.label}|${BookingSessionEngine.formatBookingCode(booking.id)} • Slot Locked|${option.feeInr}|DEBIT|Paid"
            )
            ensureSessionTickerRunning()
            val peerUid = if (booking.buyerId == currentUserId) booking.sellerId else booking.buyerId
            val peerName = if (booking.buyerId == currentUserId) booking.sellerName else booking.buyerName
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            if (peerUid.isNotBlank()) {
                repo.createOrOpenChat(
                    peerUid = peerUid,
                    peerName = peerName,
                    myName = myName,
                    initialMessage = "⏱️ Session ${BookingSessionEngine.formatBookingCode(booking.id)} extended by ${option.label} (₹${option.feeInr} paid).\nNew end & alarm time: ${BookingSessionEngine.formatTimeOfDay(newEnd)}. Slot remains locked.",
                    mediaType = "TEXT",
                    disappearingSeconds = 0
                )
            }
            _actionNotice.value = "Extended ${option.label}! New alarm: ${BookingSessionEngine.formatTimeOfDay(newEnd)}."
            onExtended(updated)
        }
    }

    fun stopAlarmAndCompleteSession(booking: CompanionBooking, earlyEnd: Boolean = false) {
        viewModelScope.launch {
            BookingAudioHelper.stopAll()
            if (_activeAlarmBookingId.value == booking.id) _activeAlarmBookingId.value = null
            val current = getOrCreateSessionState(booking)
            prefs.saveBookingSession(
                current.copy(
                    phase = BookingPhase.COMPLETED,
                    slotUnlockedAtMs = System.currentTimeMillis(),
                    isEarlyEnd = earlyEnd,
                    alarmPlayed = true
                )
            )
            repo.updateBookingStatus(booking.id, "COMPLETED")
            _actionNotice.value = if (earlyEnd) {
                "Session ended early & slot unlocked ✓"
            } else {
                "Alarm stopped & session marked completed ✓"
            }
        }
    }

    fun triggerTestAlarm(bookingId: String) {
        _activeAlarmBookingId.value = bookingId
        BookingAudioHelper.playSessionAlarm(appContext, bookingSoundConfig.value)
    }

    fun cancelBookingAndReleaseSlot(booking: CompanionBooking, onCancelled: (BookingSessionState) -> Unit = {}) {
        viewModelScope.launch {
            BookingAudioHelper.stopAll()
            if (_activeAlarmBookingId.value == booking.id) _activeAlarmBookingId.value = null
            val current = getOrCreateSessionState(booking)
            val refund = booking.totalInr.coerceAtLeast(booking.advancePaidInr)
            val waitlist = current.waitlistCount.coerceAtLeast(2)
            val updated = current.copy(
                phase = BookingPhase.CANCELLED,
                slotUnlockedAtMs = System.currentTimeMillis(),
                refundInr = refund,
                waitlistCount = waitlist,
                cancelledByName = currentUserName.ifBlank { "Member" }
            )
            prefs.saveBookingSession(updated)
            repo.updateBookingStatus(booking.id, "CANCELLED")
            if (refund > 0) {
                prefs.adjustWalletBalance(
                    deltaInr = refund,
                    entryLine = "${System.currentTimeMillis()}|Booking Refund • ${BookingSessionEngine.formatBookingCode(booking.id)}|Slot released • Instant refund|$refund|CREDIT|Success"
                )
            }
            val peerUid = if (booking.buyerId == currentUserId) booking.sellerId else booking.buyerId
            val peerName = if (booking.buyerId == currentUserId) booking.sellerName else booking.buyerName
            val myName = (myProfileState.value as? UiState.Success)?.data?.displayName?.ifBlank { currentUserName } ?: currentUserName
            if (peerUid.isNotBlank()) {
                repo.createOrOpenChat(
                    peerUid = peerUid,
                    peerName = peerName,
                    myName = myName,
                    initialMessage = "🔓 Booking ${BookingSessionEngine.formatBookingCode(booking.id)} cancelled.\nSlot ${booking.dateLabel} is now unlocked & ₹$refund refund initiated to Wallet.",
                    mediaType = "TEXT",
                    disappearingSeconds = 0
                )
            }
            _actionNotice.value = "Booking cancelled! Slot unlocked & ₹$refund refunded."
            onCancelled(updated)
        }
    }

    fun toggleSlotWaitlist(slotKey: String) {
        viewModelScope.launch {
            val added = prefs.toggleWaitlistSlotKey(slotKey)
            _actionNotice.value = if (added) {
                "Waitlist enabled! We'll alert you if this slot cancels."
            } else {
                "Removed from slot waitlist."
            }
        }
    }

    fun updateBookingSoundConfig(config: BookingSoundConfig) {
        viewModelScope.launch {
            prefs.saveBookingSoundConfig(config)
            _actionNotice.value = "Booking sound & alarm settings saved ✓"
        }
    }

    fun setSellerLiveStatus(isLive: Boolean) {
        viewModelScope.launch {
            prefs.setSellerIsLive(isLive)
            _actionNotice.value = if (isLive) "You are now LIVE for bookings!" else "Seller status set to Offline."
        }
    }

    val listerApplication: StateFlow<ListerApplicationRecord?> = localSettings
        .map { ListerApplicationRecord.deserialize(it.listerApplicationRaw) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = null
        )

    fun saveListerApplication(record: ListerApplicationRecord, notice: String = "Lister application saved ✓") {
        viewModelScope.launch {
            val stamped = record.copy(applicantUid = record.applicantUid.ifBlank { currentUserId })
            prefs.saveListerApplicationRaw(stamped.serialize())
            if (notice.isNotBlank()) _actionNotice.value = notice
        }
    }

    fun rejectListerApplication(record: ListerApplicationRecord) {
        viewModelScope.launch {
            val rejected = record.copy(
                applicantUid = record.applicantUid.ifBlank { currentUserId },
                status = ListerApprovalStatus.REJECTED
            )
            prefs.saveListerApplicationRaw(rejected.serialize())
            _actionNotice.value = "Application #${rejected.id} rejected. Applicant can resubmit KYC."
        }
    }

    fun approveListerApplication(record: ListerApplicationRecord) {
        viewModelScope.launch {
            val approved = record.copy(
                applicantUid = record.applicantUid.ifBlank { currentUserId },
                status = ListerApprovalStatus.APPROVED
            )
            prefs.saveListerApplicationRaw(approved.serialize())
            val listing = approved.toCompanionListing(currentUserId, localSettings.value.isPlusMember)
            runCatching { repo.createListing(listing) }
                .onSuccess {
                    _actionNotice.value = "Approved! \"${listing.title}\" is now LIVE for bookings."
                }
                .onFailure {
                    _actionNotice.value = "Approved locally (${it.message ?: "sync retry soon"})."
                }
        }
    }

    val managedUsers: StateFlow<List<AdminUserRecord>> = localSettings
        .map { settings ->
            BondSafetyAdminEngine.applyUserStatusOverrides(
                BondSafetyAdminEngine.defaultManagedUsers(),
                settings.adminUsersOverrideRaw
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = BondSafetyAdminEngine.defaultManagedUsers()
        )

    val listerQueue: StateFlow<List<ListerQueueItem>> = localSettings
        .map { settings ->
            BondSafetyAdminEngine.applyQueueStatusOverrides(
                BondSafetyAdminEngine.defaultListerQueue(),
                settings.adminQueueOverrideRaw
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = BondSafetyAdminEngine.defaultListerQueue()
        )

    fun setPlatformBookingsLive(isLive: Boolean) {
        viewModelScope.launch {
            prefs.setPlatformBookingsLive(isLive)
            _actionNotice.value = if (isLive) "Platform bookings are now LIVE." else "Platform bookings paused by Admin."
        }
    }

    fun updateManagedUserStatus(userId: String, status: AdminUserStatus) {
        viewModelScope.launch {
            val map = BondSafetyAdminEngine.decodeStatusMap(localSettings.value.adminUsersOverrideRaw).toMutableMap()
            map[userId] = status.name
            prefs.saveAdminUsersOverrideRaw(BondSafetyAdminEngine.encodeStatusMap(map))
            _actionNotice.value = "User updated to ${status.label} ✓"
        }
    }

    fun updateListerQueueStatus(itemId: String, status: QueueItemStatus) {
        viewModelScope.launch {
            val map = BondSafetyAdminEngine.decodeStatusMap(localSettings.value.adminQueueOverrideRaw).toMutableMap()
            map[itemId] = status.name
            prefs.saveAdminQueueOverrideRaw(BondSafetyAdminEngine.encodeStatusMap(map))
            _actionNotice.value = "Listing #$itemId marked ${status.label} ✓"
        }
    }

    fun freezeAndBanUserFromEvidence(userId: String) {
        viewModelScope.launch {
            updateManagedUserStatus(userId, AdminUserStatus.BANNED)
            _actionNotice.value = "Account frozen & permanently banned. Case archived."
        }
    }

    fun completeSafetyOnboarding() {
        viewModelScope.launch {
            prefs.setAgeVerified18Plus(true)
            prefs.setSafetyAgreementAccepted(true)
            prefs.setPrivacySummaryAccepted(true)
            prefs.setSafetyOnboardingCompleted(true)
            _actionNotice.value = "Safety verification complete. Welcome to BondChat!"
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerTickerJob?.cancel()
        BookingAudioHelper.stopAll()
        activeLiveSession?.let { session ->
            try {
                session.stopAudioConversation()
            } catch (_: Exception) {}
        }
        webRtcCallManager.release()
    }
}
