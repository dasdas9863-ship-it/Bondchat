package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val bio: String = "",
    val gender: String = "Prefer not to say",
    val age: Int = 24,
    val city: String = "Mumbai",
    val relationshipStatus: String = "Single",
    val interests: List<String> = emptyList(),
    val avatarColorHex: String = "#7C3AED",
    val coverColorHex: String = "#4C1D95",
    val username: String = "",
    val photoUrl: String = "",
    val onlineStatus: String = "Online",
    val verified: Boolean = false,
    val showInMatchZone: Boolean = true,
    val allowAudioCalls: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPrivateSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val chatLockPin: String = "",
    val languageCode: String = "en",
    val blockedUserIds: List<String> = emptyList(),
    val verificationStatus: String = "UNVERIFIED",
    val verificationDocUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatRoom(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val groupChat: Boolean = false,
    val groupTitle: String = "",
    val groupPhotoUrl: String = "",
    val lastMessage: String = "",
    val lastMessageType: String = "TEXT",
    val lastSenderId: String = "",
    val pinnedBy: List<String> = emptyList(),
    val archivedBy: List<String> = emptyList(),
    val lockedBy: List<String> = emptyList(),
    val mutedBy: List<String> = emptyList(),
    val disappearingSeconds: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val memberUids: List<String> = emptyList(),
    val text: String = "",
    val mediaType: String = "TEXT",
    val mediaLabel: String = "",
    val mediaUrl: String = "",
    val mediaDurationMs: Int = 0,
    val replyToId: String = "",
    val replyToText: String = "",
    val forwarded: Boolean = false,
    val reactionEmoji: String = "",
    val starredBy: List<String> = emptyList(),
    val deletedFor: List<String> = emptyList(),
    val deletedForEveryone: Boolean = false,
    val edited: Boolean = false,
    val readBy: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StatusStory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val content: String = "",
    val mediaType: String = "TEXT",
    val mediaUrl: String = "",
    val mediaDurationMs: Int = 0,
    val backgroundHex: String = "#7C3AED",
    val privacy: String = "PUBLIC",
    val allowedViewerIds: List<String> = emptyList(),
    val viewedBy: List<String> = emptyList(),
    val viewOnce: Boolean = false,
    val replyCount: Int = 0,
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchSwipe(
    @DocumentId val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val action: String = "LIKE",
    val mutual: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CompanionListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val title: String = "",
    val category: String = "Event Partner",
    val city: String = "Mumbai",
    val hourlyRateInr: Int = 799,
    val dailyRateInr: Int = 4500,
    val description: String = "",
    val services: List<String> = emptyList(),
    val availability: String = "Weekends 4 PM - 9 PM",
    val verified: Boolean = false,
    val rating: Double = 4.8,
    val reviewCount: Int = 0,
    val viewCount: Int = 120,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CompanionBooking(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val listingTitle: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val dateLabel: String = "",
    val hours: Int = 2,
    val totalInr: Int = 1598,
    val advancePaidInr: Int = 499,
    val paymentMethod: String = "UPI",
    val paymentRef: String = "",
    val status: String = "CONFIRMED",
    val reviewRating: Int = 0,
    val reviewText: String = "",
    val reviewCompliments: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SafetyReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetId: String = "",
    val targetType: String = "USER",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendRequest(
    @DocumentId val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val fromName: String = "",
    val toName: String = "",
    val fromCity: String = "Mumbai",
    val fromAge: Int = 24,
    val mutualCount: Int = 0,
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AudioCallSession(
    @DocumentId val id: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val memberUids: List<String> = emptyList(),
    val offerSdp: String = "",
    val answerSdp: String = "",
    val status: String = "RINGING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IceCandidateRecord(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val memberUids: List<String> = emptyList(),
    val sdpMid: String = "",
    val sdpMLineIndex: Int = 0,
    val candidate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CallLogEntry(
    @DocumentId val id: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val memberUids: List<String> = emptyList(),
    val callType: String = "AUDIO",
    val status: String = "COMPLETED",
    val durationSec: Int = 0,
    val isCompanionCall: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class AppNotificationItem(
    val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val timestampSec: Long,
    val avatarName: String,
    val isRead: Boolean,
    val targetPeerUid: String = "",
    val targetPeerName: String = ""
)

data class WalletTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountInr: Int,
    val isCredit: Boolean,
    val statusLabel: String,
    val type: String
)

data class RentalHubItem(
    val id: String,
    val title: String,
    val category: String,
    val subCategory: String,
    val locality: String,
    val city: String,
    val distanceKm: Double,
    val priceInr: Int,
    val priceUnit: String,
    val depositInr: Int,
    val amenities: List<String>,
    val ownerUid: String,
    val ownerName: String,
    val ownerBadge: String,
    val ownerVerified: Boolean,
    val rating: Double,
    val photoResId: Int? = null,
    val ctaPrimary: String = "Schedule Visit",
    val description: String = "",
    val photoCount: Int = 6,
    val specs: List<String> = emptyList(),
    val reviewCount: Int = 124,
    val popular: Boolean = false,
    val capacityLabel: String = ""
)

data class RentalInquiryItem(
    val id: String,
    val senderUid: String,
    val senderName: String,
    val userSince: String,
    val rating: Double,
    val listingTitle: String,
    val category: String,
    val timeAgo: String,
    val message: String,
    val status: String,
    val photoResId: Int? = null,
    val verified: Boolean = true
)

data class StatusViewerItem(
    val userId: String,
    val displayName: String,
    val timeAgo: String,
    val reactionEmoji: String = "",
    val verified: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
