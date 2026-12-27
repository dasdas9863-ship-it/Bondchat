package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.LiveGenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LatLng
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.ToolConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.liveGenerationConfig
import com.google.firebase.ai.type.retrievalConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val AI_TAG = "AiConcierge"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class GroundedSource(
    val title: String,
    val uri: String,
    val sourceType: String // "MAPS" or "WEB"
)

data class ConciergeResult(
    val text: String,
    val sources: List<GroundedSource>,
    val searchWidgetHtml: String? = null
)

class AiConciergeRepository {

    private val cityCoordinates = mapOf(
        "Mumbai" to LatLng(19.0760, 72.8777),
        "Bengaluru" to LatLng(12.9716, 77.5946),
        "Delhi" to LatLng(28.6139, 77.2090),
        "Pune" to LatLng(18.5204, 73.8567),
        "Hyderabad" to LatLng(17.3850, 78.4867),
        "Jaipur" to LatLng(26.9124, 75.7873),
        "Chennai" to LatLng(13.0827, 80.2707),
        "Kolkata" to LatLng(22.5726, 88.3639)
    )

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are BondChat's warm, culturally fluent Indian dating, social & safe meetup concierge. " +
                        "Respond concisely, politely, and practically. Support English or Hindi naturally as requested."
                )
            }
        )

    private val primaryGeneralModel by lazy {
        createGeneralModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackGeneralModel by lazy {
        createGeneralModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun createSearchModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            tools = listOf(Tool.googleSearch())
        )

    private val primarySearchModel by lazy {
        createSearchModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackSearchModel by lazy {
        createSearchModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun createMapsModel(modelName: String, level: ThinkingLevel, city: String): GenerativeModel {
        val coords = cityCoordinates[city] ?: cityCoordinates.getValue("Mumbai")
        val toolConfig = ToolConfig(
            retrievalConfig = retrievalConfig {
                latLng = coords
                languageCode = "en-IN"
            }
        )
        return Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            tools = listOf(Tool.googleMaps()),
            toolConfig = toolConfig
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(AI_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTextReply(
        prompt: String,
        onChunk: (String) -> Unit
    ): Result<String> = try {
        val text = runWithFallback(primaryGeneralModel, fallbackGeneralModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (text.isBlank()) {
            Result.failure(IllegalStateException("Gemini returned an empty response."))
        } else {
            Result.success(text)
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(AI_TAG, "AI generation timed out after fallback", e)
        Result.failure(IllegalStateException("Generation timed out. Please try again."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(AI_TAG, "AI generation failed", e)
        Result.failure(e)
    }

    suspend fun findDateSpotsWithMaps(city: String, query: String): Result<ConciergeResult> = try {
        val primary = createMapsModel("gemini-4-hydrogen", ThinkingLevel.LOW, city)
        val fallback = createMapsModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, city)
        val prompt = "Suggest 4 safe, vibrant public cafes or date meetup places in $city for: $query. Include atmosphere and neighborhood."
        val response: GenerateContentResponse = runWithFallback(primary, fallback) { model ->
            model.generateContent(prompt)
        }
        val text = response.text.orEmpty()
        val grounding = response.candidates.firstOrNull()?.groundingMetadata
        val sources = grounding?.groundingChunks.orEmpty().mapNotNull { chunk ->
            val maps = chunk.maps
            val mapsTitle = maps?.title
            val mapsUri = maps?.uri
            if (!mapsTitle.isNullOrBlank() && !mapsUri.isNullOrBlank()) {
                GroundedSource(
                    title = mapsTitle,
                    uri = mapsUri,
                    sourceType = "MAPS"
                )
            } else null
        }.distinctBy { it.uri }

        if (text.isBlank()) {
            Result.failure(IllegalStateException("No Maps suggestions returned."))
        } else {
            Result.success(ConciergeResult(text = text, sources = sources))
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(AI_TAG, "Maps grounding timed out", e)
        Result.failure(IllegalStateException("Google Maps search timed out. Please retry."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(AI_TAG, "Maps grounding failed", e)
        Result.failure(e)
    }

    suspend fun exploreEventsWithSearch(city: String, query: String): Result<ConciergeResult> = try {
        val prompt = "Find upcoming weekend events, concerts, comedy shows, or cultural pop-ups in $city matching: $query. Keep it concise and structured."
        val response: GenerateContentResponse = runWithFallback(primarySearchModel, fallbackSearchModel) { model ->
            model.generateContent(prompt)
        }
        val text = response.text.orEmpty()
        val grounding = response.candidates.firstOrNull()?.groundingMetadata
        val widgetHtml = grounding?.searchEntryPoint?.renderedContent
        val sources = grounding?.groundingChunks.orEmpty().mapNotNull { chunk ->
            val web = chunk.web
            val webTitle = web?.title
            val webUri = web?.uri
            if (!webTitle.isNullOrBlank() && !webUri.isNullOrBlank()) {
                GroundedSource(
                    title = webTitle,
                    uri = webUri,
                    sourceType = "WEB"
                )
            } else null
        }.distinctBy { it.uri }

        if (text.isBlank()) {
            Result.failure(IllegalStateException("No Search results returned."))
        } else {
            Result.success(
                ConciergeResult(
                    text = text,
                    sources = sources,
                    searchWidgetHtml = widgetHtml
                )
            )
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(AI_TAG, "Search grounding timed out", e)
        Result.failure(IllegalStateException("Google Search timed out. Please retry."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(AI_TAG, "Search grounding failed", e)
        Result.failure(e)
    }

    @OptIn(PublicPreviewAPI::class)
    private fun createLiveModel(modelName: String, personaName: String, languageCode: String): LiveGenerativeModel {
        val langNote = if (languageCode == "hi") {
            "Speak naturally in conversational Hindi/Hinglish unless the user speaks English."
        } else {
            "Speak warmly in conversational English with friendly Indian cultural awareness."
        }
        return Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
            modelName = modelName,
            generationConfig = liveGenerationConfig {
                responseModality = ResponseModality.AUDIO
                speechConfig = SpeechConfig(voice = Voice("FENRIR"))
            },
            systemInstruction = content {
                text(
                    "You are $personaName, a warm, empathetic voice companion on BondChat. " +
                        "Have a supportive, engaging real-time voice conversation. $langNote Keep replies natural and concise."
                )
            }
        )
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun connectLiveVoiceSession(
        personaName: String,
        languageCode: String
    ): Result<LiveSession> = try {
        val session = try {
            createLiveModel("gemini-4-live", personaName, languageCode).connect()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || "403" in msg) throw e
            Log.w(AI_TAG, "gemini-4-live unavailable, falling back to gemini-3.1-flash-live-preview", e)
            createLiveModel("gemini-3.1-flash-live-preview", personaName, languageCode).connect()
        }
        Result.success(session)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(AI_TAG, "Failed to connect Gemini Live voice session", e)
        Result.failure(e)
    }
}
