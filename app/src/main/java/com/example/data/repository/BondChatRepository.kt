package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AudioCallSession
import com.example.data.model.CallLogEntry
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.CompanionBooking
import com.example.data.model.CompanionListing
import com.example.data.model.FriendRequest
import com.example.data.model.IceCandidateRecord
import com.example.data.model.MatchSwipe
import com.example.data.model.SafetyReport
import com.example.data.model.StatusStory
import com.example.data.model.UserPrivateSettings
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import java.util.Date
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BondChatRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.handleStreamErrors(uid: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- USER PROFILE & PRIVATE SETTINGS ---
    fun observeMyProfile(uid: String): Flow<UserProfile?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.GET, path)
        )
    }

    fun observePrivateSettings(uid: String): Flow<UserPrivateSettings?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid/private/settings"
        emitAll(
            db.collection("users").document(uid).collection("private").document("settings")
                .snapshots()
                .map { it.toObject(UserPrivateSettings::class.java, ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun getUserById(userId: String): Result<UserProfile?> = try {
        requireUserId()
        require(userId.isNotBlank()) { "User ID cannot be blank" }
        val doc = db.collection("users").document(userId).get().await()
        Result.success(doc.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "users/$userId")
        Result.failure(e)
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> = try {
        val uid = requireUserId()
        val cleanName = profile.displayName.trim().take(60).ifBlank { "BondChat User" }
        val docRef = db.collection("users").document(uid)
        val existingDoc = docRef.get().await()
        val safeInterests = profile.interests.map { it.trim() }.filter { it.isNotBlank() }.take(10)
        if (!existingDoc.exists()) {
            val createMap = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "bio" to profile.bio.trim().take(240),
                "gender" to profile.gender,
                "age" to profile.age.coerceIn(18, 99),
                "city" to profile.city.trim().take(60).ifBlank { "Mumbai" },
                "relationshipStatus" to profile.relationshipStatus,
                "interests" to safeInterests,
                "avatarColorHex" to profile.avatarColorHex.ifBlank { "#7C3AED" },
                "coverColorHex" to profile.coverColorHex.ifBlank { "#4C1D95" },
                "username" to profile.username.trim().take(40),
                "photoUrl" to profile.photoUrl.take(500),
                "onlineStatus" to profile.onlineStatus,
                "verified" to false,
                "showInMatchZone" to profile.showInMatchZone,
                "allowAudioCalls" to profile.allowAudioCalls,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(createMap).await()
        } else {
            val updateMap = mapOf(
                "displayName" to cleanName,
                "bio" to profile.bio.trim().take(240),
                "gender" to profile.gender,
                "age" to profile.age.coerceIn(18, 99),
                "city" to profile.city.trim().take(60).ifBlank { "Mumbai" },
                "relationshipStatus" to profile.relationshipStatus,
                "interests" to safeInterests,
                "avatarColorHex" to profile.avatarColorHex.ifBlank { "#7C3AED" },
                "coverColorHex" to profile.coverColorHex.ifBlank { "#4C1D95" },
                "username" to profile.username.trim().take(40),
                "photoUrl" to profile.photoUrl.take(500),
                "onlineStatus" to profile.onlineStatus,
                "showInMatchZone" to profile.showInMatchZone,
                "allowAudioCalls" to profile.allowAudioCalls,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updateMap).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}")
        Result.failure(e)
    }

    suspend fun updatePrivateSettings(
        phoneNumber: String? = null,
        email: String? = null,
        chatLockPin: String? = null,
        languageCode: String? = null,
        blockedUserIds: List<String>? = null,
        verificationStatus: String? = null,
        verificationDocUrl: String? = null
    ): Result<Unit> = try {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("private").document("settings")
        val existingDoc = docRef.get().await()
        val safeLang = languageCode?.let { if (it == "hi") "hi" else "en" }
        if (!existingDoc.exists()) {
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "languageCode" to (safeLang ?: "en"),
                "blockedUserIds" to (blockedUserIds ?: emptyList<String>()),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (phoneNumber != null) payload["phoneNumber"] = phoneNumber.take(25)
            if (email != null) payload["email"] = email.take(120)
            if (chatLockPin != null) payload["chatLockPin"] = chatLockPin.take(12)
            if (verificationStatus != null) payload["verificationStatus"] = verificationStatus
            if (verificationDocUrl != null) payload["verificationDocUrl"] = verificationDocUrl.take(2000)
            docRef.set(payload).await()
        } else {
            val payload = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (phoneNumber != null) payload["phoneNumber"] = phoneNumber.take(25)
            if (email != null) payload["email"] = email.take(120)
            if (chatLockPin != null) payload["chatLockPin"] = chatLockPin.take(12)
            if (safeLang != null) payload["languageCode"] = safeLang
            if (blockedUserIds != null) payload["blockedUserIds"] = blockedUserIds.take(50)
            if (verificationStatus != null) payload["verificationStatus"] = verificationStatus
            if (verificationDocUrl != null) payload["verificationDocUrl"] = verificationDocUrl.take(2000)
            docRef.update(payload).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/private/settings")
        Result.failure(e)
    }

    // --- CHATS & MESSAGES ---
    fun observeChats(uid: String): Flow<List<ChatRoom>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "chats"
        emitAll(
            db.collection("chats")
                .whereArrayContains("memberUids", uid)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChatRoom::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMessages(chatId: String, uid: String): Flow<List<ChatMessage>> = flow {
        if (uid.isBlank() || chatId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "chats/$chatId/messages"
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .limit(200)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChatMessage::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun deterministicChatId(uidA: String, uidB: String): String {
        val sorted = listOf(uidA.trim(), uidB.trim()).sorted()
        return "${sorted[0]}_${sorted[1]}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
    }

    suspend fun createOrOpenChat(
        peerUid: String,
        peerName: String,
        myName: String,
        initialMessage: String? = null,
        mediaType: String = "TEXT",
        disappearingSeconds: Int = 0
    ): Result<String> = try {
        val uid = requireUserId()
        require(peerUid.isNotBlank()) { "Peer UID cannot be blank" }
        val chatId = deterministicChatId(uid, peerUid)
        val chatRef = db.collection("chats").document(chatId)
        val memberUids = if (peerUid == uid) listOf(uid) else listOf(uid, peerUid).distinct()
        val snap = chatRef.get().await()
        if (!snap.exists()) {
            val roomPayload = mapOf(
                "memberUids" to memberUids,
                "participantNames" to mapOf(uid to myName.take(60), peerUid to peerName.take(60)),
                "groupChat" to false,
                "groupTitle" to "",
                "lastMessage" to (initialMessage ?: "Say hello! 🔒").take(500),
                "lastMessageType" to mediaType,
                "lastSenderId" to uid,
                "pinnedBy" to emptyList<String>(),
                "archivedBy" to emptyList<String>(),
                "lockedBy" to emptyList<String>(),
                "mutedBy" to emptyList<String>(),
                "disappearingSeconds" to disappearingSeconds.coerceIn(0, 604800),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            chatRef.set(roomPayload).await()
        }
        if (!initialMessage.isNullOrBlank()) {
            sendMessage(
                chatId = chatId,
                memberUids = memberUids,
                text = initialMessage,
                mediaType = mediaType,
                senderName = myName
            )
        }
        Result.success(chatId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "chats")
        Result.failure(e)
    }

    suspend fun createGroupChat(
        title: String,
        selectedMembers: List<UserProfile>,
        myName: String,
        groupPhotoUrl: String = ""
    ): Result<String> = try {
        val uid = requireUserId()
        val members = (listOf(uid) + selectedMembers.map { it.userId }).distinct().take(20)
        require(members.size >= 2) { "Select at least 1 friend for a group chat" }
        val cleanTitle = title.trim().take(80).ifBlank { "Weekend Crew" }
        val namesMap = buildMap {
            put(uid, myName.trim().take(60).ifBlank { "You" })
            selectedMembers.forEach { put(it.userId, it.displayName.trim().take(60)) }
        }
        val chatRef = db.collection("chats").document()
        val welcome = "$myName created group \"$cleanTitle\" 🎉"
        val roomPayload = mutableMapOf<String, Any>(
            "memberUids" to members,
            "participantNames" to namesMap,
            "groupChat" to true,
            "groupTitle" to cleanTitle,
            "lastMessage" to welcome.take(500),
            "lastMessageType" to "TEXT",
            "lastSenderId" to uid,
            "pinnedBy" to emptyList<String>(),
            "archivedBy" to emptyList<String>(),
            "lockedBy" to emptyList<String>(),
            "mutedBy" to emptyList<String>(),
            "disappearingSeconds" to 0,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (groupPhotoUrl.isNotBlank()) roomPayload["groupPhotoUrl"] = groupPhotoUrl.take(2000)
        chatRef.set(roomPayload).await()
        sendMessage(
            chatId = chatRef.id,
            memberUids = members,
            text = welcome,
            mediaType = "TEXT",
            senderName = myName
        )
        Result.success(chatRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "chats")
        Result.failure(e)
    }

    suspend fun sendMessage(
        chatId: String,
        memberUids: List<String>,
        text: String,
        mediaType: String = "TEXT",
        mediaLabel: String? = null,
        mediaUrl: String? = null,
        mediaDurationMs: Int = 0,
        replyToId: String? = null,
        replyToText: String? = null,
        forwarded: Boolean = false,
        senderName: String = ""
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanText = text.trim().take(2000)
        require(cleanText.isNotEmpty()) { "Message cannot be empty" }
        val safeMembers = (memberUids.filter { it.isNotBlank() } + uid).distinct().take(20)
        val msgRef = db.collection("chats").document(chatId).collection("messages").document()
        val payload = mutableMapOf<String, Any>(
            "senderId" to uid,
            "memberUids" to safeMembers,
            "text" to cleanText,
            "mediaType" to mediaType,
            "mediaDurationMs" to mediaDurationMs.coerceIn(0, 3600000),
            "forwarded" to forwarded,
            "starredBy" to emptyList<String>(),
            "deletedFor" to emptyList<String>(),
            "deletedForEveryone" to false,
            "readBy" to listOf(uid),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (senderName.isNotBlank()) payload["senderName"] = senderName.trim().take(60)
        if (!mediaLabel.isNullOrBlank()) payload["mediaLabel"] = mediaLabel.take(200)
        if (!mediaUrl.isNullOrBlank()) payload["mediaUrl"] = mediaUrl.take(2000)
        if (!replyToId.isNullOrBlank()) payload["replyToId"] = replyToId.take(128)
        if (!replyToText.isNullOrBlank()) payload["replyToText"] = replyToText.take(300)
        msgRef.set(payload).await()

        db.collection("chats").document(chatId).update(
            mapOf(
                "lastMessage" to cleanText.take(500),
                "lastMessageType" to mediaType,
                "lastSenderId" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "chats/$chatId/messages")
        Result.failure(e)
    }

    suspend fun reactToMessage(chatId: String, messageId: String, emoji: String): Result<Unit> = try {
        requireUserId()
        db.collection("chats").document(chatId).collection("messages").document(messageId)
            .update(
                mapOf(
                    "reactionEmoji" to emoji.take(16),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/$messageId")
        Result.failure(e)
    }

    suspend fun toggleStarMessage(chatId: String, message: ChatMessage): Result<Unit> = try {
        val uid = requireUserId()
        val updated = if (uid in message.starredBy) message.starredBy - uid else (message.starredBy + uid).distinct().take(20)
        db.collection("chats").document(chatId).collection("messages").document(message.id)
            .update(mapOf("starredBy" to updated, "updatedAt" to FieldValue.serverTimestamp())).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/${message.id}")
        Result.failure(e)
    }

    suspend fun deleteMessageForMe(chatId: String, message: ChatMessage): Result<Unit> = try {
        val uid = requireUserId()
        val updated = (message.deletedFor + uid).distinct().take(20)
        db.collection("chats").document(chatId).collection("messages").document(message.id)
            .update(mapOf("deletedFor" to updated, "updatedAt" to FieldValue.serverTimestamp())).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/${message.id}")
        Result.failure(e)
    }

    suspend fun clearChatForMe(chatId: String): Result<Unit> = try {
        val uid = requireUserId()
        val snaps = db.collection("chats").document(chatId).collection("messages")
            .whereArrayContains("memberUids", uid)
            .get()
            .await()
        val docs = snaps.documents.filter { doc ->
            val current = (doc.get("deletedFor") as? List<*>)?.filterIsInstance<String>().orEmpty()
            uid !in current
        }
        docs.chunked(300).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { doc ->
                val current = (doc.get("deletedFor") as? List<*>)?.filterIsInstance<String>().orEmpty()
                batch.update(
                    doc.reference,
                    mapOf(
                        "deletedFor" to (current + uid).distinct().take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
        }
        db.collection("chats").document(chatId).update(
            mapOf(
                "lastMessage" to "Chat cleared",
                "lastMessageType" to "TEXT",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages")
        Result.failure(e)
    }

    suspend fun editMessage(chatId: String, messageId: String, newText: String): Result<Unit> = try {
        requireUserId()
        val cleanText = newText.trim().take(2000)
        require(cleanText.isNotEmpty()) { "Edited message cannot be empty" }
        db.collection("chats").document(chatId).collection("messages").document(messageId)
            .update(
                mapOf(
                    "text" to cleanText,
                    "edited" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/$messageId")
        Result.failure(e)
    }

    suspend fun deleteMessageForEveryone(chatId: String, messageId: String): Result<Unit> = try {
        requireUserId()
        db.collection("chats").document(chatId).collection("messages").document(messageId)
            .update(
                mapOf(
                    "text" to "This message was deleted",
                    "deletedForEveryone" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/$messageId")
        Result.failure(e)
    }

    suspend fun updateChatMeta(
        chat: ChatRoom,
        togglePin: Boolean = false,
        toggleArchive: Boolean = false,
        toggleLock: Boolean = false,
        toggleMute: Boolean = false,
        disappearingSeconds: Int? = null
    ): Result<Unit> = try {
        val uid = requireUserId()
        val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        if (togglePin) {
            updates["pinnedBy"] = if (uid in chat.pinnedBy) chat.pinnedBy - uid else (chat.pinnedBy + uid).distinct().take(20)
        }
        if (toggleArchive) {
            updates["archivedBy"] = if (uid in chat.archivedBy) chat.archivedBy - uid else (chat.archivedBy + uid).distinct().take(20)
        }
        if (toggleLock) {
            updates["lockedBy"] = if (uid in chat.lockedBy) chat.lockedBy - uid else (chat.lockedBy + uid).distinct().take(20)
        }
        if (toggleMute) {
            updates["mutedBy"] = if (uid in chat.mutedBy) chat.mutedBy - uid else (chat.mutedBy + uid).distinct().take(20)
        }
        if (disappearingSeconds != null) {
            updates["disappearingSeconds"] = disappearingSeconds.coerceIn(0, 604800)
        }
        db.collection("chats").document(chat.id).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "chats/${chat.id}")
        Result.failure(e)
    }

    suspend fun markMessagesRead(chatId: String, messages: List<ChatMessage>): Result<Unit> = try {
        val uid = requireUserId()
        val unread = messages.filter {
            it.id.isNotBlank() && it.senderId != uid && uid !in it.readBy
        }
        if (unread.isNotEmpty()) {
            val batch = db.batch()
            unread.take(25).forEach { msg ->
                val ref = db.collection("chats").document(chatId).collection("messages").document(msg.id)
                val updatedReadBy = (msg.readBy + uid).distinct().take(20)
                batch.update(ref, mapOf("readBy" to updatedReadBy, "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages")
        Result.failure(e)
    }

    // --- 24-HOUR STATUS STORIES ---
    fun observeStatuses(uid: String): Flow<List<StatusStory>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val publicFlow = db.collection("statuses")
            .whereEqualTo("privacy", "PUBLIC")
            .snapshots()
            .map { it.toObjects(StatusStory::class.java, ServerTimestampBehavior.ESTIMATE) }
        val mineFlow = db.collection("statuses")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { it.toObjects(StatusStory::class.java, ServerTimestampBehavior.ESTIMATE) }
        val allowedFlow = db.collection("statuses")
            .whereArrayContains("allowedViewerIds", uid)
            .snapshots()
            .map { it.toObjects(StatusStory::class.java, ServerTimestampBehavior.ESTIMATE) }
        emitAll(
            combine(publicFlow, mineFlow, allowedFlow) { pub, mine, allowed ->
                val nowMs = System.currentTimeMillis()
                (pub + mine + allowed)
                    .distinctBy { it.id }
                    .filter { story ->
                        val exp = story.expiresAt?.toDate()?.time
                        if (exp != null) {
                            exp > nowMs
                        } else {
                            val created = story.createdAt?.toDate()?.time
                            created == null || (nowMs - created) < 24L * 3600L * 1000L
                        }
                    }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.handleStreamErrors(uid, OperationType.LIST, "statuses")
        )
    }

    suspend fun postStatus(
        authorName: String,
        content: String,
        mediaType: String,
        backgroundHex: String,
        privacy: String,
        viewOnce: Boolean,
        mediaUrl: String = "",
        mediaDurationMs: Int = 0,
        allowedViewerIds: List<String> = emptyList()
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanContent = content.trim().take(500)
        require(cleanContent.isNotEmpty()) { "Status content cannot be empty" }
        val docRef = db.collection("statuses").document()
        val expiresAt = Timestamp(Date(System.currentTimeMillis() + 24L * 3600L * 1000L))
        val payload = mutableMapOf<String, Any>(
            "userId" to uid,
            "authorName" to authorName.trim().take(60).ifBlank { "BondChat User" },
            "content" to cleanContent,
            "mediaType" to mediaType,
            "mediaDurationMs" to mediaDurationMs.coerceIn(0, 45000),
            "backgroundHex" to backgroundHex,
            "privacy" to privacy,
            "allowedViewerIds" to allowedViewerIds.distinct().take(50),
            "viewedBy" to emptyList<String>(),
            "viewOnce" to viewOnce,
            "replyCount" to 0,
            "expiresAt" to expiresAt,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (mediaUrl.isNotBlank()) payload["mediaUrl"] = mediaUrl.take(2000)
        docRef.set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "statuses")
        Result.failure(e)
    }

    suspend fun markStatusViewed(story: StatusStory): Result<Unit> = try {
        val uid = requireUserId()
        if (story.id.startsWith("demo_")) return Result.success(Unit)
        if (uid !in story.viewedBy) {
            val updated = (story.viewedBy + uid).distinct().take(100)
            db.collection("statuses").document(story.id)
                .update(mapOf("viewedBy" to updated, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "statuses/${story.id}")
        Result.failure(e)
    }

    // --- MATCH ZONE ---
    fun observeSingleProfiles(uid: String): Flow<List<UserProfile>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("users")
                .whereEqualTo("relationshipStatus", "Single")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                        .filter { it.userId != uid }
                }
                .handleStreamErrors(uid, OperationType.LIST, "users")
        )
    }

    fun observeMyMatches(uid: String): Flow<List<MatchSwipe>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val sentFlow = db.collection("matches")
            .whereEqualTo("fromUserId", uid)
            .snapshots()
            .map { it.toObjects(MatchSwipe::class.java, ServerTimestampBehavior.ESTIMATE) }
        val receivedFlow = db.collection("matches")
            .whereEqualTo("toUserId", uid)
            .snapshots()
            .map { it.toObjects(MatchSwipe::class.java, ServerTimestampBehavior.ESTIMATE) }
        emitAll(
            combine(sentFlow, receivedFlow) { sent, received ->
                (sent + received).distinctBy { it.id }
            }.handleStreamErrors(uid, OperationType.LIST, "matches")
        )
    }

    suspend fun recordSwipe(targetUserId: String, action: String): Result<Boolean> = try {
        val uid = requireUserId()
        val matchId = "${uid}_${targetUserId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val reverseId = "${targetUserId}_${uid}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        var isMutual = false
        if (action == "LIKE" || action == "SUPER_LIKE") {
            if (targetUserId.startsWith("demo_")) {
                isMutual = (action == "SUPER_LIKE" || targetUserId == "demo_ananya" || targetUserId == "demo_kabir")
            } else {
                val reverseSnap = db.collection("matches").document(reverseId).get().await()
                val reverseAction = reverseSnap.getString("action")
                if (reverseSnap.exists() && (reverseAction == "LIKE" || reverseAction == "SUPER_LIKE")) {
                    isMutual = true
                    db.collection("matches").document(reverseId).update(
                        mapOf("mutual" to true, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
        }
        val matchRef = db.collection("matches").document(matchId)
        val existingMatch = matchRef.get().await()
        if (!existingMatch.exists()) {
            matchRef.set(
                mapOf(
                    "fromUserId" to uid,
                    "toUserId" to targetUserId,
                    "action" to action,
                    "mutual" to isMutual,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            matchRef.update(
                mapOf(
                    "action" to action,
                    "mutual" to isMutual,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(isMutual)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "matches")
        Result.failure(e)
    }

    // --- COMPANION RENT MARKETPLACE ---
    fun observeListings(uid: String): Flow<List<CompanionListing>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("listings")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CompanionListing::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.rating }
                }
                .handleStreamErrors(uid, OperationType.LIST, "listings")
        )
    }

    fun observeMyListings(uid: String): Flow<List<CompanionListing>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("listings")
                .whereEqualTo("sellerId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CompanionListing::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .handleStreamErrors(uid, OperationType.LIST, "listings")
        )
    }

    fun observeMyBookings(uid: String): Flow<List<CompanionBooking>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val asBuyer = db.collection("bookings")
            .whereEqualTo("buyerId", uid)
            .snapshots()
            .map { it.toObjects(CompanionBooking::class.java, ServerTimestampBehavior.ESTIMATE) }
        val asSeller = db.collection("bookings")
            .whereEqualTo("sellerId", uid)
            .snapshots()
            .map { it.toObjects(CompanionBooking::class.java, ServerTimestampBehavior.ESTIMATE) }
        emitAll(
            combine(asBuyer, asSeller) { b, s ->
                (b + s).distinctBy { it.id }.sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.handleStreamErrors(uid, OperationType.LIST, "bookings")
        )
    }

    suspend fun createListing(listing: CompanionListing): Result<Unit> = try {
        val uid = requireUserId()
        val docRef = db.collection("listings").document()
        val safeTitle = listing.title.trim().take(100).let { if (it.length < 3) "Friendly Companion Meetup" else it }
        val safeCity = listing.city.trim().take(60).ifBlank { "Mumbai" }
        docRef.set(
            mapOf(
                "sellerId" to uid,
                "sellerName" to listing.sellerName.trim().take(60).ifBlank { "Verified Companion" },
                "title" to safeTitle,
                "category" to listing.category,
                "city" to safeCity,
                "hourlyRateInr" to listing.hourlyRateInr.coerceIn(100, 50000),
                "dailyRateInr" to listing.dailyRateInr.coerceIn(500, 250000),
                "description" to listing.description.trim().take(800),
                "services" to listing.services.take(8),
                "availability" to listing.availability.trim().take(120),
                "verified" to listing.verified,
                "rating" to 5.0,
                "reviewCount" to 0,
                "viewCount" to listing.viewCount.coerceIn(0, 1000000),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "listings")
        Result.failure(e)
    }

    suspend fun updateListing(listing: CompanionListing): Result<Unit> = try {
        requireUserId()
        require(listing.id.isNotBlank()) { "Listing ID required" }
        val safeTitle = listing.title.trim().take(100).let { if (it.length < 3) "Friendly Companion Meetup" else it }
        val safeCity = listing.city.trim().take(60).ifBlank { "Mumbai" }
        db.collection("listings").document(listing.id)
            .update(
                mapOf(
                    "title" to safeTitle,
                    "category" to listing.category,
                    "city" to safeCity,
                    "hourlyRateInr" to listing.hourlyRateInr.coerceIn(100, 50000),
                    "dailyRateInr" to listing.dailyRateInr.coerceIn(500, 250000),
                    "description" to listing.description.trim().take(800),
                    "services" to listing.services.take(8),
                    "availability" to listing.availability.trim().take(120),
                    "active" to listing.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "listings/${listing.id}")
        Result.failure(e)
    }

    suspend fun toggleListingActive(listingId: String, active: Boolean): Result<Unit> = try {
        requireUserId()
        db.collection("listings").document(listingId)
            .update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "listings/$listingId")
        Result.failure(e)
    }

    suspend fun createBooking(
        listing: CompanionListing,
        buyerName: String,
        dateLabel: String,
        hours: Int,
        paymentMethod: String,
        paymentRef: String
    ): Result<CompanionBooking> = try {
        val uid = requireUserId()
        val safeHours = hours.coerceIn(1, 72)
        val totalInr = (listing.hourlyRateInr * safeHours).coerceIn(100, 500000)
        val advanceInr = (totalInr * 0.30).toInt().coerceAtLeast(199)
        val docRef = db.collection("bookings").document()
        val safeDate = dateLabel.trim().take(60).ifBlank { "This Weekend, 6 PM" }
        val safeBuyerName = buyerName.trim().take(60).ifBlank { "Member" }
        docRef.set(
            mapOf(
                "listingId" to listing.id,
                "listingTitle" to listing.title.take(100),
                "sellerId" to listing.sellerId,
                "sellerName" to listing.sellerName.take(60),
                "buyerId" to uid,
                "buyerName" to safeBuyerName,
                "dateLabel" to safeDate,
                "hours" to safeHours,
                "totalInr" to totalInr,
                "advancePaidInr" to advanceInr,
                "paymentMethod" to paymentMethod,
                "paymentRef" to paymentRef.take(120),
                "status" to "CONFIRMED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(
            CompanionBooking(
                id = docRef.id,
                listingId = listing.id,
                listingTitle = listing.title.take(100),
                sellerId = listing.sellerId,
                sellerName = listing.sellerName.take(60),
                buyerId = uid,
                buyerName = safeBuyerName,
                dateLabel = safeDate,
                hours = safeHours,
                totalInr = totalInr,
                advancePaidInr = advanceInr,
                paymentMethod = paymentMethod,
                paymentRef = paymentRef.take(120),
                status = "CONFIRMED"
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "bookings")
        Result.failure(e)
    }

    suspend fun updateBookingStatus(bookingId: String, newStatus: String): Result<Unit> = try {
        requireUserId()
        db.collection("bookings").document(bookingId)
            .update(mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "bookings/$bookingId")
        Result.failure(e)
    }

    suspend fun rescheduleBooking(bookingId: String, newDateLabel: String): Result<Unit> = try {
        requireUserId()
        val safeDate = newDateLabel.trim().take(60).ifBlank { "This Weekend, 7 PM" }
        db.collection("bookings").document(bookingId)
            .update(mapOf("dateLabel" to safeDate, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "bookings/$bookingId")
        Result.failure(e)
    }

    suspend fun submitBookingReview(
        bookingId: String,
        rating: Int,
        compliments: List<String> = emptyList(),
        reviewText: String
    ): Result<Unit> = try {
        requireUserId()
        val safeCompliments = compliments.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(8)
        db.collection("bookings").document(bookingId)
            .update(
                mapOf(
                    "reviewRating" to rating.coerceIn(1, 5),
                    "reviewCompliments" to safeCompliments,
                    "reviewText" to reviewText.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "bookings/$bookingId")
        Result.failure(e)
    }

    // --- SAFETY REPORTS & ADMIN PANEL ---
    fun observeReports(uid: String, isAdmin: Boolean): Flow<List<SafetyReport>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val query = if (isAdmin) {
            db.collection("reports")
        } else {
            db.collection("reports").whereEqualTo("reporterId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(SafetyReport::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(uid, OperationType.LIST, "reports")
        )
    }

    suspend fun submitReport(targetId: String, targetType: String, reason: String, details: String): Result<Unit> = try {
        val uid = requireUserId()
        val safeTarget = targetId.trim().take(128).ifBlank { "general" }
        val safeReason = reason.trim().take(120).let { if (it.length < 2) "Safety concern" else it }
        db.collection("reports").document().set(
            mapOf(
                "reporterId" to uid,
                "targetId" to safeTarget,
                "targetType" to targetType,
                "reason" to safeReason,
                "details" to details.trim().take(500),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "reports")
        Result.failure(e)
    }

    suspend fun updateReportStatus(reportId: String, status: String): Result<Unit> = try {
        requireUserId()
        db.collection("reports").document(reportId)
            .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
        Result.failure(e)
    }

    // --- FRIEND REQUESTS ---
    fun observeFriendRequests(uid: String): Flow<List<FriendRequest>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val received = db.collection("friend_requests")
            .whereEqualTo("toUserId", uid)
            .snapshots()
            .map { it.toObjects(FriendRequest::class.java, ServerTimestampBehavior.ESTIMATE) }
        val sent = db.collection("friend_requests")
            .whereEqualTo("fromUserId", uid)
            .snapshots()
            .map { it.toObjects(FriendRequest::class.java, ServerTimestampBehavior.ESTIMATE) }
        emitAll(
            combine(received, sent) { inc, out ->
                (inc + out).distinctBy { it.id }
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }.handleStreamErrors(uid, OperationType.LIST, "friend_requests")
        )
    }

    suspend fun sendFriendRequest(
        toUserId: String,
        toName: String,
        fromName: String,
        fromCity: String,
        fromAge: Int
    ): Result<Unit> = try {
        val uid = requireUserId()
        require(toUserId.isNotBlank() && toUserId != uid) { "Invalid recipient ID" }
        val reqId = "${uid}_${toUserId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val ref = db.collection("friend_requests").document(reqId)
        val snap = ref.get().await()
        if (!snap.exists()) {
            ref.set(
                mapOf(
                    "fromUserId" to uid,
                    "toUserId" to toUserId,
                    "fromName" to fromName.trim().take(60).ifBlank { "BondChat Member" },
                    "toName" to toName.trim().take(60).ifBlank { "Member" },
                    "fromCity" to fromCity.trim().take(60).ifBlank { "Mumbai" },
                    "fromAge" to fromAge.coerceIn(18, 99),
                    "mutualCount" to 3,
                    "status" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.update(
                mapOf(
                    "status" to "PENDING",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "friend_requests")
        Result.failure(e)
    }

    suspend fun respondFriendRequest(requestId: String, status: String): Result<Unit> = try {
        requireUserId()
        db.collection("friend_requests").document(requestId)
            .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "friend_requests/$requestId")
        Result.failure(e)
    }

    suspend fun cancelFriendRequest(requestId: String): Result<Unit> = try {
        requireUserId()
        db.collection("friend_requests").document(requestId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "friend_requests/$requestId")
        Result.failure(e)
    }

    // --- 1:1 AUDIO CALL SIGNALING (WEBRTC + FIRESTORE) ---
    fun observeIncomingCalls(uid: String): Flow<List<AudioCallSession>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("calls")
                .whereEqualTo("receiverId", uid)
                .snapshots()
                .map { snap ->
                    val cutoffSec = System.currentTimeMillis() / 1000L - 600L
                    snap.toObjects(AudioCallSession::class.java, ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "RINGING" && (it.createdAt?.seconds ?: Long.MAX_VALUE) >= cutoffSec }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(uid, OperationType.LIST, "calls")
        )
    }

    fun observeCall(callId: String, uid: String): Flow<AudioCallSession?> = flow {
        if (callId.isBlank() || uid.isBlank()) {
            emit(null)
            return@flow
        }
        emitAll(
            db.collection("calls").document(callId)
                .snapshots()
                .map { it.toObject(AudioCallSession::class.java, ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.GET, "calls/$callId")
        )
    }

    fun observeIceCandidates(callId: String, subcollection: String, uid: String): Flow<List<IceCandidateRecord>> = flow {
        if (callId.isBlank() || uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("calls").document(callId).collection(subcollection)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { it.toObjects(IceCandidateRecord::class.java, ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.LIST, "calls/$callId/$subcollection")
        )
    }

    suspend fun createCall(
        receiverId: String,
        receiverName: String,
        callerName: String,
        offerSdp: String
    ): Result<String> = try {
        val uid = requireUserId()
        require(receiverId.isNotBlank() && receiverId != uid) { "Invalid call recipient" }
        val docRef = db.collection("calls").document()
        val memberUids = listOf(uid, receiverId).distinct()
        val payload = mapOf(
            "callerId" to uid,
            "callerName" to callerName.trim().take(60).ifBlank { "BondChat User" },
            "receiverId" to receiverId.take(128),
            "receiverName" to receiverName.trim().take(60),
            "memberUids" to memberUids,
            "offerSdp" to offerSdp.take(20000),
            "status" to "RINGING",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        Result.success(docRef.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "calls")
        Result.failure(e)
    }

    suspend fun answerCall(callId: String, answerSdp: String): Result<Unit> = try {
        requireUserId()
        db.collection("calls").document(callId)
            .update(
                mapOf(
                    "answerSdp" to answerSdp.take(20000),
                    "status" to "ONGOING",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "calls/$callId")
        Result.failure(e)
    }

    suspend fun updateCallStatus(callId: String, status: String): Result<Unit> = try {
        requireUserId()
        db.collection("calls").document(callId)
            .update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "calls/$callId")
        Result.failure(e)
    }

    suspend fun addIceCandidate(
        callId: String,
        subcollection: String,
        memberUids: List<String>,
        sdpMid: String,
        sdpMLineIndex: Int,
        candidate: String
    ): Result<Unit> = try {
        val uid = requireUserId()
        val safeMembers = if (uid in memberUids) memberUids.take(2) else listOf(uid)
        db.collection("calls").document(callId).collection(subcollection).document()
            .set(
                mapOf(
                    "senderId" to uid,
                    "memberUids" to safeMembers,
                    "sdpMid" to sdpMid.take(64),
                    "sdpMLineIndex" to sdpMLineIndex.coerceIn(0, 20),
                    "candidate" to candidate.take(2000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "calls/$callId/$subcollection")
        Result.failure(e)
    }

    // --- CALL HISTORY LOGS ---
    fun observeCallLogs(uid: String): Flow<List<CallLogEntry>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("call_logs")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CallLogEntry::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamErrors(uid, OperationType.LIST, "call_logs")
        )
    }

    suspend fun logCallRecord(
        callerId: String,
        callerName: String,
        receiverId: String,
        receiverName: String,
        callType: String = "AUDIO",
        status: String = "COMPLETED",
        durationSec: Int = 0,
        isCompanionCall: Boolean = false
    ): Result<Unit> = try {
        val uid = requireUserId()
        val safeMembers = listOf(callerId.ifBlank { uid }, receiverId.ifBlank { uid }).distinct()
        val docRef = db.collection("call_logs").document()
        docRef.set(
            mapOf(
                "callerId" to callerId.ifBlank { uid }.take(128),
                "callerName" to callerName.trim().take(60).ifBlank { "BondChat User" },
                "receiverId" to receiverId.ifBlank { uid }.take(128),
                "receiverName" to receiverName.trim().take(60),
                "memberUids" to safeMembers,
                "callType" to callType,
                "status" to status,
                "durationSec" to durationSec.coerceIn(0, 86400),
                "isCompanionCall" to isCompanionCall,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "call_logs")
        Result.failure(e)
    }
}
