package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Base64
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class RecordedAudioResult(
    val file: File,
    val uri: Uri,
    val durationMs: Int,
    val mimeType: String = "audio/mp4",
    val extension: String = "m4a"
)

data class UploadedMediaResult(
    val mediaUrl: String,
    val mediaLabel: String,
    val durationMs: Int
)

data class VoicePlaybackState(
    val activeMessageId: String? = null,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0
) {
    val progress: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

private data class RecorderProfile(
    val outputFormat: Int,
    val audioEncoder: Int,
    val sampleRate: Int,
    val bitRate: Int,
    val extension: String,
    val mimeType: String
)

data class FirestoreMediaRef(
    val chatId: String,
    val mediaId: String
)

object FirestoreMediaProtocol {
    const val SCHEME_PREFIX = "firestore_media://"

    fun buildUri(chatId: String, mediaId: String): String {
        val safeChat = chatId.trim()
            .takeIf { it.isNotEmpty() }
            ?.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            ?: "general"
        val safeMedia = mediaId.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return "$SCHEME_PREFIX$safeChat/$safeMedia"
    }

    fun parseUri(url: String): FirestoreMediaRef? {
        if (!url.startsWith(SCHEME_PREFIX)) return null
        val path = url.removePrefix(SCHEME_PREFIX).trim('/')
        val parts = path.split("/")
        if (parts.size != 2 || parts[0].isBlank() || parts[1].isBlank()) return null
        return FirestoreMediaRef(chatId = parts[0], mediaId = parts[1])
    }
}

object MediaUploadPolicy {
    const val MAX_STORAGE_BYTES: Long = 25L * 1024L * 1024L
    const val MAX_AUDIO_BYTES: Long = 10L * 1024L * 1024L
    const val MAX_FIRESTORE_RAW_BYTES: Int = 660_000

    val ALLOWED_EXTENSIONS: Set<String> = setOf(
        "jpg", "jpeg", "png", "webp", "gif",
        "mp4", "3gp", "webm",
        "m4a", "mp3", "wav", "ogg",
        "pdf", "txt", "doc", "docx"
    )

    val BLOCKED_EXTENSIONS: Set<String> = setOf(
        "apk", "exe", "dex", "sh", "js", "mjs", "jar", "so",
        "bin", "bat", "cmd", "msi", "php", "py", "rb", "html", "htm", "svg"
    )

    private val ALLOWED_MIME_EXACT: Set<String> = setOf(
        "application/pdf",
        "text/plain",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    )

    fun isAllowedExtension(extension: String): Boolean {
        val clean = extension.trim().lowercase().removePrefix(".")
        if (clean.isEmpty() || clean in BLOCKED_EXTENSIONS) return false
        return clean in ALLOWED_EXTENSIONS
    }

    fun isAllowedMimeType(mimeType: String): Boolean {
        val clean = mimeType.trim().lowercase().substringBefore(";").trim()
        if (clean.isEmpty()) return false
        if (clean in ALLOWED_MIME_EXACT) return true
        return (clean.startsWith("image/") && clean != "image/svg+xml") ||
            clean.startsWith("video/") ||
            clean.startsWith("audio/")
    }

    fun validate(
        extension: String,
        mimeType: String,
        sizeBytes: Long,
        mediaType: String
    ): String? {
        val cleanExt = extension.trim().lowercase().removePrefix(".")
        if (!isAllowedExtension(cleanExt)) {
            return "File type '.$cleanExt' is blocked for security reasons."
        }
        if (!isAllowedMimeType(mimeType)) {
            return "Unsupported media format ($mimeType)."
        }
        if (sizeBytes <= 0L) {
            return "Selected media file is empty."
        }
        val cap = if (mediaType.equals("AUDIO", ignoreCase = true)) MAX_AUDIO_BYTES else MAX_STORAGE_BYTES
        if (sizeBytes > cap) {
            val mb = cap / (1024L * 1024L)
            return "File exceeds the maximum allowed size of ${mb} MB."
        }
        return null
    }
}

/**
 * Modular WhatsApp-style media recorder, uploader (Firebase Storage with automatic Firestore
 * cross-device media fallback when Storage bucket returns Object not found), and async MediaPlayer.
 */
class ChatMediaManager(private val scope: CoroutineScope) {
    companion object {
        private const val TAG = "ChatMediaManager"
        private const val MAX_FIRESTORE_RAW_BYTES = 660_000
        private val RECORDER_PROFILES = listOf(
            RecorderProfile(
                outputFormat = MediaRecorder.OutputFormat.MPEG_4,
                audioEncoder = MediaRecorder.AudioEncoder.AAC,
                sampleRate = 16_000,
                bitRate = 32_000,
                extension = "m4a",
                mimeType = "audio/mp4"
            ),
            RecorderProfile(
                outputFormat = MediaRecorder.OutputFormat.MPEG_4,
                audioEncoder = MediaRecorder.AudioEncoder.AAC,
                sampleRate = 44_100,
                bitRate = 48_000,
                extension = "m4a",
                mimeType = "audio/mp4"
            ),
            RecorderProfile(
                outputFormat = MediaRecorder.OutputFormat.THREE_GPP,
                audioEncoder = MediaRecorder.AudioEncoder.AMR_NB,
                sampleRate = 8_000,
                bitRate = 12_200,
                extension = "3gp",
                mimeType = "audio/3gpp"
            )
        )

        /**
         * Resolves a `firestore_media://chatId/mediaId` or `data:` URI into a cached local file
         * so both voice notes and images work seamlessly across devices even without a Storage bucket.
         */
        suspend fun resolveMediaToLocalFile(context: Context, mediaUrl: String): File? = withContext(Dispatchers.IO) {
            val cacheRoot = File(context.cacheDir, "bond_media_cache").apply { mkdirs() }
            val ref = FirestoreMediaProtocol.parseUri(mediaUrl)
            if (ref != null) {
                val existing = cacheRoot.listFiles()?.firstOrNull { it.nameWithoutExtension == ref.mediaId && it.length() > 0L }
                if (existing != null) return@withContext existing

                return@withContext try {
                    val dbId = context.applicationContext.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(dbId)
                    val snap = db.collection("chats")
                        .document(ref.chatId)
                        .collection("media")
                        .document(ref.mediaId)
                        .get()
                        .await()
                    val b64 = snap.getString("dataBase64").orEmpty()
                    val ext = snap.getString("extension").orEmpty().ifBlank { "m4a" }
                        .replace(Regex("[^a-zA-Z0-9]"), "").ifBlank { "m4a" }
                    if (b64.isBlank()) return@withContext null
                    val bytes = Base64.decode(b64, Base64.NO_WRAP)
                    if (bytes.isEmpty()) return@withContext null
                    val outFile = File(cacheRoot, "${ref.mediaId}.$ext")
                    FileOutputStream(outFile).use { it.write(bytes) }
                    outFile
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to resolve firestore_media $mediaUrl", e)
                    null
                }
            }

            if (mediaUrl.startsWith("data:") && mediaUrl.contains(";base64,")) {
                return@withContext try {
                    val header = mediaUrl.substringBefore(";base64,")
                    val b64 = mediaUrl.substringAfter(";base64,")
                    val ext = when {
                        header.contains("3gpp") -> "3gp"
                        header.contains("mpeg") -> "mp3"
                        header.contains("jpeg") -> "jpg"
                        header.contains("png") -> "png"
                        else -> "m4a"
                    }
                    val hash = mediaUrl.hashCode().toUInt().toString(16)
                    val outFile = File(cacheRoot, "data_$hash.$ext")
                    if (!outFile.exists() || outFile.length() == 0L) {
                        val bytes = Base64.decode(b64, Base64.NO_WRAP)
                        FileOutputStream(outFile).use { it.write(bytes) }
                    }
                    outFile
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to decode data URI", e)
                    null
                }
            }

            null
        }
    }

    private var recorder: MediaRecorder? = null
    private var activeRecordFile: File? = null
    private var activeMimeType: String = "audio/mp4"
    private var activeExtension: String = "m4a"
    private var recordStartMs: Long = 0L

    private var player: MediaPlayer? = null
    private var playbackJob: Job? = null
    private var resolveJob: Job? = null

    private val _playbackState = MutableStateFlow(VoicePlaybackState())
    val playbackState: StateFlow<VoicePlaybackState> = _playbackState.asStateFlow()

    fun startRecording(context: Context, onError: (String) -> Unit): Boolean {
        cancelRecording()
        stopPlayback()
        val cacheDir = File(context.cacheDir, "voice_drafts").apply { mkdirs() }
        var lastError: Exception? = null

        for (profile in RECORDER_PROFILES) {
            val outFile = File(cacheDir, "voice_${System.currentTimeMillis()}.${profile.extension}")
            val mediaRecorder = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    MediaRecorder(context)
                } else {
                    @Suppress("DEPRECATION")
                    MediaRecorder()
                }
            } catch (e: Exception) {
                lastError = e
                continue
            }
            try {
                mediaRecorder.apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(profile.outputFormat)
                    setAudioEncoder(profile.audioEncoder)
                    setAudioSamplingRate(profile.sampleRate)
                    setAudioEncodingBitRate(profile.bitRate)
                    setOutputFile(outFile.absolutePath)
                    prepare()
                    start()
                }
                recorder = mediaRecorder
                activeRecordFile = outFile
                activeMimeType = profile.mimeType
                activeExtension = profile.extension
                recordStartMs = System.currentTimeMillis()
                Log.d(TAG, "Recording started with ${profile.mimeType} @ ${profile.sampleRate}Hz")
                return true
            } catch (e: Exception) {
                lastError = e
                Log.w(TAG, "Profile ${profile.mimeType}@${profile.sampleRate} failed: ${e.message}")
                runCatching { mediaRecorder.reset() }
                runCatching { mediaRecorder.release() }
                runCatching { outFile.delete() }
            }
        }

        Log.e(TAG, "All MediaRecorder profiles failed", lastError)
        cleanupRecorder()
        onError(lastError?.localizedMessage?.let { "Microphone error: $it" } ?: "Microphone unavailable on this device")
        return false
    }

    fun readAmplitudeNormalized(): Float {
        return try {
            val amp = recorder?.maxAmplitude ?: 0
            (amp.toFloat() / 16_000f).coerceIn(0.08f, 1f)
        } catch (_: Exception) {
            0.14f
        }
    }

    fun stopRecording(onError: (String) -> Unit = {}): RecordedAudioResult? {
        val outFile = activeRecordFile
        val mime = activeMimeType
        val ext = activeExtension
        val elapsedMs = System.currentTimeMillis() - recordStartMs
        if (recorder == null || outFile == null) {
            cleanupRecorder()
            onError("No active recording found. Tap mic to record.")
            return null
        }
        if (elapsedMs < 250L) {
            cleanupRecorder()
            runCatching { outFile.delete() }
            onError("Hold or speak slightly longer to send a voice note.")
            return null
        }
        return try {
            recorder?.apply {
                stop()
                reset()
                release()
            }
            recorder = null
            activeRecordFile = null
            if (outFile.exists() && outFile.length() > 0L) {
                val measured = extractDurationMs(outFile.absolutePath)
                val finalDuration = if (measured > 0) measured else elapsedMs.toInt().coerceAtLeast(1000)
                RecordedAudioResult(
                    file = outFile,
                    uri = Uri.fromFile(outFile),
                    durationMs = finalDuration,
                    mimeType = mime,
                    extension = ext
                )
            } else {
                onError("Recorded audio file was empty. Please try again.")
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "stopRecording failed: ${e.message}")
            cleanupRecorder()
            runCatching { outFile.delete() }
            onError("Could not finalize voice note. Please try again.")
            null
        }
    }

    fun cancelRecording() {
        val outFile = activeRecordFile
        cleanupRecorder()
        runCatching { outFile?.delete() }
    }

    private fun cleanupRecorder() {
        try {
            recorder?.reset()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        activeRecordFile = null
    }

    /**
     * Stages media into bytes, tries Firebase Storage first (`putBytes` + `snap.metadata.reference.downloadUrl`),
     * and if Storage returns Object not found (-13010) or is unprovisioned, seamlessly persists the media
     * in Firestore `chats/{chatId}/media/{mediaId}` so both sender and receiver(s) receive and play/view it.
     */
    suspend fun uploadFile(
        context: Context,
        sourceUri: Uri,
        mediaType: String,
        chatId: String = "general",
        memberUids: List<String> = emptyList(),
        folderOverride: String? = null,
        durationHintMs: Int = 0,
        mimeTypeOverride: String? = null,
        extOverride: String? = null,
        onProgress: (Float) -> Unit = {}
    ): Result<UploadedMediaResult> = withContext(Dispatchers.IO) {
        var stagedTempFile: File? = null
        try {
            withContext(Dispatchers.Main) { onProgress(0.08f) }

            val ext = (extOverride ?: when (mediaType) {
                "IMAGE" -> "jpg"
                "VIDEO" -> "mp4"
                "AUDIO" -> if (sourceUri.lastPathSegment?.endsWith(".3gp", ignoreCase = true) == true) "3gp" else "m4a"
                "DOCUMENT" -> resolveDisplayName(context, sourceUri)
                    ?.substringAfterLast('.', missingDelimiterValue = "")
                    ?.lowercase()
                    ?.takeIf { it.isNotBlank() }
                    ?: "pdf"
                else -> "unsupported"
            }).trim().lowercase().removePrefix(".")

            val mimeType = (mimeTypeOverride ?: when (mediaType) {
                "IMAGE" -> context.contentResolver.getType(sourceUri) ?: "image/jpeg"
                "VIDEO" -> context.contentResolver.getType(sourceUri) ?: "video/mp4"
                "AUDIO" -> if (ext == "3gp") "audio/3gpp" else "audio/mp4"
                "DOCUMENT" -> context.contentResolver.getType(sourceUri) ?: when (ext) {
                    "pdf" -> "application/pdf"
                    "txt" -> "text/plain"
                    "doc" -> "application/msword"
                    "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    else -> "application/octet-stream"
                }
                else -> context.contentResolver.getType(sourceUri) ?: "application/octet-stream"
            }).trim().lowercase()

            if (!MediaUploadPolicy.isAllowedExtension(ext) || !MediaUploadPolicy.isAllowedMimeType(mimeType)) {
                return@withContext Result.failure(
                    IllegalArgumentException("File type '.$ext' ($mimeType) is not allowed for security reasons.")
                )
            }

            val originalName = resolveDisplayName(context, sourceUri)
                ?: "${mediaType.lowercase()}_${System.currentTimeMillis()}.$ext"
            val sanitizedName = "${System.currentTimeMillis()}_${originalName.replace(Regex("[^a-zA-Z0-9._-]"), "_")}"

            val sourcePath = sourceUri.path
            val uploadSourceFile: File = if (sourceUri.scheme == "file" && !sourcePath.isNullOrBlank()) {
                File(sourcePath)
            } else {
                val tempDir = File(context.cacheDir, "upload_staging").apply { mkdirs() }
                val tempFile = File(tempDir, sanitizedName)
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var totalRead = 0L
                        var read: Int
                        val maxBytes = if (mediaType == "AUDIO") MediaUploadPolicy.MAX_AUDIO_BYTES else MediaUploadPolicy.MAX_STORAGE_BYTES
                        while (input.read(buffer).also { read = it } != -1) {
                            totalRead += read
                            if (totalRead > maxBytes) {
                                return@withContext Result.failure(
                                    IllegalArgumentException("File exceeds the maximum allowed size of ${maxBytes / (1024 * 1024)} MB.")
                                )
                            }
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected file"))
                stagedTempFile = tempFile
                tempFile
            }

            val policyError = MediaUploadPolicy.validate(
                extension = ext,
                mimeType = mimeType,
                sizeBytes = if (uploadSourceFile.exists()) uploadSourceFile.length() else 0L,
                mediaType = mediaType
            )
            if (policyError != null) {
                return@withContext Result.failure(IllegalArgumentException(policyError))
            }

            val measuredDuration = when {
                durationHintMs > 0 -> durationHintMs
                mediaType == "AUDIO" || mediaType == "VIDEO" -> extractDurationMs(uploadSourceFile.absolutePath)
                else -> 0
            }

            val safeFolder = folderOverride?.replace(Regex("[^a-zA-Z0-9_/-]"), "_") ?: when (mediaType) {
                "AUDIO" -> "voiceNotes"
                else -> "chatMedia"
            }
            val safeChatId = chatId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "general" }
            val storagePath = "$safeFolder/$safeChatId/$sanitizedName"
            val fileBytes = uploadSourceFile.readBytes()

            // 1) Try Firebase Storage first with putBytes + snapshot downloadUrl
            var storageError: Exception? = null
            var downloadUrl = ""
            try {
                val storageRef = Firebase.storage.reference.child(storagePath)
                val metadata = storageMetadata { contentType = mimeType }
                val task = storageRef.putBytes(fileBytes, metadata)
                task.addOnProgressListener { snap ->
                    val total = snap.totalByteCount
                    if (total > 0L) {
                        val pct = (0.14f + 0.68f * (snap.bytesTransferred.toFloat() / total.toFloat())).coerceIn(0.14f, 0.82f)
                        scope.launch(Dispatchers.Main) { onProgress(pct) }
                    }
                }
                val snap = task.await()
                val ref = snap.metadata?.reference ?: storageRef
                downloadUrl = ref.downloadUrl.await().toString()
            } catch (e: Exception) {
                storageError = e
                Log.w(TAG, "Firebase Storage unavailable for $storagePath (${e.message}), using Firestore media sync fallback")
            }

            if (downloadUrl.isNotBlank()) {
                withContext(Dispatchers.Main) { onProgress(1f) }
                return@withContext Result.success(
                    UploadedMediaResult(
                        mediaUrl = downloadUrl,
                        mediaLabel = originalName.take(160),
                        durationMs = measuredDuration
                    )
                )
            }

            // 2) Durable cross-device Firestore fallback (`chats/{chatId}/media/{mediaId}`)
            val uid = Firebase.auth.currentUser?.uid
                ?: return@withContext Result.failure(
                    IllegalStateException("Sign in required before sending voice notes or media.")
                )
            val safeMembers = (memberUids.filter { it.isNotBlank() } + uid).distinct().take(20)
            val fallbackBytes = when (mediaType) {
                "IMAGE" -> compressImageForFirestore(uploadSourceFile, MAX_FIRESTORE_RAW_BYTES) ?: fileBytes
                else -> fileBytes
            }
            val fallbackExt = if (mediaType == "IMAGE" && fallbackBytes !== fileBytes) "jpg" else ext
            val fallbackMime = if (mediaType == "IMAGE" && fallbackBytes !== fileBytes) "image/jpeg" else mimeType

            if (fallbackBytes.size > MAX_FIRESTORE_RAW_BYTES) {
                val label = if (mediaType == "AUDIO") "Voice note is too long for direct sync (keep under ~2 min)." else "File is too large without Firebase Storage enabled."
                return@withContext Result.failure(IllegalStateException(label))
            }

            withContext(Dispatchers.Main) { onProgress(0.84f) }
            val mediaId = "m_${System.currentTimeMillis()}_${(1000..9999).random()}"
            val encodedBase64 = Base64.encodeToString(fallbackBytes, Base64.NO_WRAP)

            // Cache immediately on sender device for instant playback/display
            val cacheRoot = File(context.cacheDir, "bond_media_cache").apply { mkdirs() }
            runCatching {
                FileOutputStream(File(cacheRoot, "$mediaId.$fallbackExt")).use { it.write(fallbackBytes) }
            }

            val dbId = context.applicationContext.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(dbId)
            val payload = hashMapOf<String, Any>(
                "senderId" to uid,
                "memberUids" to safeMembers,
                "mimeType" to fallbackMime.take(80),
                "extension" to fallbackExt.take(10),
                "dataBase64" to encodedBase64,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("chats")
                .document(safeChatId)
                .collection("media")
                .document(mediaId)
                .set(payload)
                .await()

            val protocolUrl = FirestoreMediaProtocol.buildUri(safeChatId, mediaId)
            withContext(Dispatchers.Main) { onProgress(1f) }
            Log.d(TAG, "Synced $mediaType via Firestore media fallback: $protocolUrl (bytes=${fallbackBytes.size}, storageErr=${storageError?.message})")

            Result.success(
                UploadedMediaResult(
                    mediaUrl = protocolUrl,
                    mediaLabel = originalName.take(160),
                    durationMs = measuredDuration
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Voice/media upload failed completely", e)
            Result.failure(
                IllegalStateException(
                    "Voice/media send failed: ${e.localizedMessage ?: "Please check your connection and try again."}"
                )
            )
        } finally {
            runCatching { stagedTempFile?.delete() }
        }
    }

    private fun compressImageForFirestore(file: File, maxBytes: Int): ByteArray? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val maxDim = 960
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
            var quality = 80
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            while (out.size() > maxBytes && quality > 30) {
                out.reset()
                quality -= 12
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            }
            bitmap.recycle()
            out.toByteArray()
        }.getOrNull()
    }

    fun toggleVoiceNotePlayback(
        context: Context,
        messageId: String,
        mediaUrl: String,
        durationHintMs: Int,
        onError: (String) -> Unit = {}
    ) {
        val current = _playbackState.value
        if (current.activeMessageId == messageId && player != null) {
            if (current.isPlaying) {
                pausePlayback()
            } else if (!current.isPreparing) {
                resumePlayback()
            }
            return
        }

        stopPlayback()
        if (mediaUrl.isBlank()) {
            if (messageId.startsWith("demo_")) {
                val total = if (durationHintMs > 0) durationHintMs else 18_000
                _playbackState.value = VoicePlaybackState(
                    activeMessageId = messageId,
                    isPlaying = true,
                    isPreparing = false,
                    positionMs = 0,
                    durationMs = total
                )
                playbackJob = scope.launch {
                    var pos = 0
                    while (pos < total) {
                        delay(120L)
                        pos += 120
                        _playbackState.value = _playbackState.value.copy(positionMs = pos.coerceAtMost(total))
                    }
                    _playbackState.value = VoicePlaybackState()
                }
            } else {
                onError("Voice note source is missing. Please re-record and send again.")
            }
            return
        }

        val fallbackDuration = durationHintMs.coerceAtLeast(1000)
        _playbackState.value = VoicePlaybackState(
            activeMessageId = messageId,
            isPlaying = false,
            isPreparing = true,
            positionMs = 0,
            durationMs = fallbackDuration
        )

        if (mediaUrl.startsWith(FirestoreMediaProtocol.SCHEME_PREFIX) || mediaUrl.startsWith("data:")) {
            resolveJob = scope.launch {
                val localFile = resolveMediaToLocalFile(context, mediaUrl)
                if (localFile == null || !localFile.exists() || localFile.length() == 0L) {
                    stopPlayback()
                    onError("Could not download voice note. Please check connection and retry.")
                    return@launch
                }
                startMediaPlayer(
                    context = context,
                    messageId = messageId,
                    dataSourceUrl = Uri.fromFile(localFile).toString(),
                    fallbackDuration = fallbackDuration,
                    onError = onError
                )
            }
            return
        }

        startMediaPlayer(
            context = context,
            messageId = messageId,
            dataSourceUrl = mediaUrl,
            fallbackDuration = fallbackDuration,
            onError = onError
        )
    }

    private fun startMediaPlayer(
        context: Context,
        messageId: String,
        dataSourceUrl: String,
        fallbackDuration: Int,
        onError: (String) -> Unit
    ) {
        try {
            val am = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (am != null && am.mode != AudioManager.MODE_IN_COMMUNICATION) {
                runCatching { am.mode = AudioManager.MODE_NORMAL }
            }

            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                if (dataSourceUrl.startsWith("http://") || dataSourceUrl.startsWith("https://")) {
                    setDataSource(dataSourceUrl)
                } else {
                    setDataSource(context, Uri.parse(dataSourceUrl))
                }
                setOnPreparedListener { readyMp ->
                    val total = readyMp.duration.takeIf { it > 0 } ?: fallbackDuration
                    runCatching { readyMp.start() }.onFailure { err ->
                        Log.e(TAG, "MediaPlayer start failed", err)
                        onError("Playback error: ${err.localizedMessage ?: "Unable to start audio"}")
                        stopPlayback()
                        return@setOnPreparedListener
                    }
                    _playbackState.value = VoicePlaybackState(
                        activeMessageId = messageId,
                        isPlaying = true,
                        isPreparing = false,
                        positionMs = 0,
                        durationMs = total
                    )
                    startPositionPolling()
                }
                setOnCompletionListener {
                    stopPlayback()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra url=$dataSourceUrl")
                    onError("Unable to play voice note (error $what/$extra)")
                    stopPlayback()
                    true
                }
            }
            player = mp
            mp.prepareAsync()
        } catch (e: Exception) {
            Log.e(TAG, "startMediaPlayer failed", e)
            stopPlayback()
            onError("Voice playback failed: ${e.localizedMessage ?: "Invalid audio source"}")
        }
    }

    fun seekPlayback(fraction: Float) {
        val mp = player ?: return
        if (_playbackState.value.isPreparing) return
        val total = _playbackState.value.durationMs
        if (total > 0) {
            val target = (total * fraction.coerceIn(0f, 1f)).toInt()
            runCatching { mp.seekTo(target) }
            _playbackState.value = _playbackState.value.copy(positionMs = target)
        }
    }

    private fun pausePlayback() {
        runCatching { player?.pause() }
        playbackJob?.cancel()
        _playbackState.value = _playbackState.value.copy(isPlaying = false)
    }

    private fun resumePlayback() {
        val mp = player
        if (mp != null) {
            runCatching { mp.start() }
            _playbackState.value = _playbackState.value.copy(isPlaying = true)
            startPositionPolling()
        }
    }

    private fun startPositionPolling() {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            while (_playbackState.value.isPlaying && player != null) {
                val pos = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0)
                _playbackState.value = _playbackState.value.copy(positionMs = pos)
                delay(100L)
            }
        }
    }

    fun stopPlayback() {
        resolveJob?.cancel()
        resolveJob = null
        playbackJob?.cancel()
        playbackJob = null
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        _playbackState.value = VoicePlaybackState()
    }

    fun releaseAll() {
        cancelRecording()
        stopPlayback()
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        if (uri.scheme == "file") return uri.lastPathSegment
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
    }

    fun extractVideoDurationMs(context: Context, uri: Uri): Int {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toIntOrNull() ?: 0
        } catch (_: Exception) {
            0
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun extractDurationMs(path: String): Int {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(path)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toIntOrNull() ?: 0
        } catch (_: Exception) {
            0
        } finally {
            runCatching { retriever.release() }
        }
    }
}

fun formatDurationMmSs(durationMs: Int): String {
    val totalSec = (durationMs / 1000).coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return "$mins:%02d".format(secs)
}
