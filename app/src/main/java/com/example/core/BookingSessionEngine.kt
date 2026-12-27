package com.example.core

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.example.data.model.CompanionBooking
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class BookingPhase(val label: String) {
    PENDING_ACCEPT("PENDING"),
    ACCEPTED("CONFIRMED"),
    ACTIVE("LIVE • LOCKED"),
    TIME_UP("TIME'S UP"),
    COMPLETED("COMPLETED"),
    CANCELLED("CANCELLED"),
    DECLINED("DECLINED");

    companion object {
        fun fromString(raw: String): BookingPhase =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACCEPTED
    }
}

data class BookingSessionState(
    val bookingId: String,
    val startPin: String,
    val phase: BookingPhase = BookingPhase.PENDING_ACCEPT,
    val startedAtMs: Long = 0L,
    val endsAtMs: Long = 0L,
    val durationMinutes: Int = 120,
    val extendedMinutes: Int = 0,
    val waitlistCount: Int = 0,
    val refundInr: Int = 0,
    val slotUnlockedAtMs: Long = 0L,
    val otpAttempts: Int = 0,
    val otpVerified: Boolean = false,
    val warning5MinPlayed: Boolean = false,
    val alarmPlayed: Boolean = false,
    val isEarlyEnd: Boolean = false,
    val cancelledByName: String = ""
) {
    fun remainingMs(nowMs: Long): Long {
        if (phase != BookingPhase.ACTIVE) return 0L
        return (endsAtMs - nowMs).coerceAtLeast(0L)
    }

    fun progressFraction(nowMs: Long): Float {
        if (phase != BookingPhase.ACTIVE || endsAtMs <= startedAtMs) return 0f
        val total = (endsAtMs - startedAtMs).toFloat()
        val elapsed = (nowMs - startedAtMs).toFloat().coerceIn(0f, total)
        return (1f - (elapsed / total)).coerceIn(0f, 1f)
    }

    fun serialize(): String {
        val safeName = cancelledByName.replace("|", " ").replace("\n", " ").take(40)
        return listOf(
            bookingId,
            startPin,
            phase.name,
            startedAtMs,
            endsAtMs,
            durationMinutes,
            extendedMinutes,
            waitlistCount,
            refundInr,
            slotUnlockedAtMs,
            otpAttempts,
            otpVerified,
            warning5MinPlayed,
            alarmPlayed,
            isEarlyEnd,
            safeName
        ).joinToString("|")
    }

    companion object {
        fun deserialize(line: String): BookingSessionState? {
            val parts = line.split("|")
            if (parts.size < 11) return null
            val id = parts[0].trim()
            if (id.isBlank()) return null
            return BookingSessionState(
                bookingId = id,
                startPin = parts[1].filter { it.isDigit() }.take(4).padStart(4, '0'),
                phase = BookingPhase.fromString(parts[2]),
                startedAtMs = parts[3].toLongOrNull() ?: 0L,
                endsAtMs = parts[4].toLongOrNull() ?: 0L,
                durationMinutes = (parts[5].toIntOrNull() ?: 120).coerceIn(15, 72 * 60),
                extendedMinutes = (parts[6].toIntOrNull() ?: 0).coerceAtLeast(0),
                waitlistCount = (parts[7].toIntOrNull() ?: 0).coerceAtLeast(0),
                refundInr = (parts[8].toIntOrNull() ?: 0).coerceAtLeast(0),
                slotUnlockedAtMs = parts[9].toLongOrNull() ?: 0L,
                otpAttempts = (parts[10].toIntOrNull() ?: 0).coerceAtLeast(0),
                otpVerified = parts.getOrNull(11)?.toBooleanStrictOrNull() ?: false,
                warning5MinPlayed = parts.getOrNull(12)?.toBooleanStrictOrNull() ?: false,
                alarmPlayed = parts.getOrNull(13)?.toBooleanStrictOrNull() ?: false,
                isEarlyEnd = parts.getOrNull(14)?.toBooleanStrictOrNull() ?: false,
                cancelledByName = parts.getOrNull(15).orEmpty()
            )
        }
    }
}

data class BookingSoundConfig(
    val newBookingAlert: String = "Bond Bell",
    val warningChime5Min: String = "Soft Chime",
    val endSessionRingtone: String = "Midnight Chime",
    val customRingtoneUri: String = "",
    val customRingtoneName: String = "",
    val alarmVolumePercent: Int = 90,
    val overrideSilentAndVibrate: Boolean = true
)

data class BookingTimeSlot(
    val id: String,
    val dateLabel: String,
    val label: String,
    val startHour24: Int,
    val endHour24: Int,
    val isPassed: Boolean,
    val isLocked: Boolean,
    val lockedDetail: String = ""
)

data class ExtensionOption(
    val minutes: Int,
    val label: String,
    val feeInr: Int,
    val newEndLabel: String,
    val hasConflict: Boolean,
    val conflictLabel: String = "",
    val isLocked: Boolean = false
)

object BookingSessionEngine {

    val DEFAULT_RINGTONES = listOf(
        "Midnight Chime",
        "Bond Pulse",
        "Classic Alarm Bell",
        "Soft Acoustic Guitar"
    )

    val BOOKING_ALERT_TONES = listOf(
        "Bond Bell",
        "Soft Chime",
        "Crystal Ping",
        "Midnight Chime"
    )

    const val MAX_OTP_ATTEMPTS = 5

    fun generateRandomStartPin(): String {
        val code = (1000..9999).random()
        return code.toString()
    }

    fun deterministicPinFromId(bookingId: String): String {
        val hash = abs(bookingId.hashCode())
        val code = 1000 + (hash % 9000)
        return code.toString()
    }

    fun embedPinInPaymentRef(baseRef: String, pin: String): String {
        val cleanPin = pin.filter { it.isDigit() }.take(4).padStart(4, '0')
        val stripped = baseRef.replace(Regex("_?PIN\\d{4}"), "").trim('_')
        val candidate = "${stripped}_PIN$cleanPin"
        return candidate.take(120)
    }

    fun extractPinFromBooking(booking: CompanionBooking): String {
        val match = Regex("PIN(\\d{4})").find(booking.paymentRef)
        if (match != null) return match.groupValues[1]
        return deterministicPinFromId(booking.id.ifBlank { booking.paymentRef.ifBlank { "1024" } })
    }

    fun verifyPin(expectedPin: String, enteredPin: String): Boolean {
        val exp = expectedPin.filter { it.isDigit() }
        val ent = enteredPin.filter { it.isDigit() }
        return exp.length == 4 && exp == ent
    }

    fun formatBookingCode(bookingId: String): String {
        val suffix = bookingId.filter { it.isLetterOrDigit() }.takeLast(4).uppercase(Locale.US)
        return "#BC-${suffix.ifBlank { "1024" }}"
    }

    fun formatCountdown(remainingMs: Long): String {
        val totalSec = (remainingMs.coerceAtLeast(0L) / 1000L)
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
    }

    fun formatTimeOfDay(epochMs: Long): String {
        if (epochMs <= 0L) return "--:--"
        return SimpleDateFormat("h:mm a", Locale.US).format(Date(epochMs))
    }

    fun formatDateChip(dayOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, dayOffset)
        return when (dayOffset) {
            0 -> "Today, ${SimpleDateFormat("MMM d", Locale.US).format(cal.time)}"
            1 -> "Tomorrow, ${SimpleDateFormat("MMM d", Locale.US).format(cal.time)}"
            else -> SimpleDateFormat("EEE, MMM d", Locale.US).format(cal.time)
        }
    }

    fun buildSlotsForDate(
        dayOffset: Int,
        sellerId: String,
        allBookings: List<CompanionBooking>,
        sessions: Map<String, BookingSessionState>,
        nowCalendar: Calendar = Calendar.getInstance()
    ): List<BookingTimeSlot> {
        val dateLabel = formatDateChip(dayOffset)
        val currentHour = nowCalendar.get(Calendar.HOUR_OF_DAY)
        val templates = listOf(
            Triple(10, 11, "10:00 AM – 11:00 AM"),
            Triple(12, 13, "12:00 PM – 1:00 PM"),
            Triple(16, 17, "4:00 PM – 5:00 PM"),
            Triple(17, 19, "5:30 PM – 7:30 PM"),
            Triple(20, 21, "8:00 PM – 9:00 PM"),
            Triple(21, 22, "9:30 PM – 10:30 PM")
        )
        val shortDateKey = dateLabel.substringAfter(", ").trim()
        val sellerBookings = allBookings.filter { booking ->
            booking.sellerId == sellerId &&
                booking.status !in setOf("CANCELLED", "COMPLETED") &&
                sessions[booking.id]?.phase !in setOf(BookingPhase.CANCELLED, BookingPhase.DECLINED, BookingPhase.COMPLETED)
        }
        return templates.mapIndexed { idx, (startH, endH, label) ->
            val passed = dayOffset == 0 && endH <= currentHour
            val matchingBooking = sellerBookings.firstOrNull { booking ->
                val sameDay = booking.dateLabel.contains(shortDateKey, ignoreCase = true) ||
                    (dayOffset == 0 && booking.dateLabel.contains("Today", ignoreCase = true)) ||
                    (dayOffset == 1 && booking.dateLabel.contains("Tomorrow", ignoreCase = true))
                val overlapText = booking.dateLabel.contains(label.substringBefore(" –").take(4), ignoreCase = true) ||
                    (sessions[booking.id]?.phase == BookingPhase.ACTIVE && dayOffset == 0 && startH <= currentHour + 1 && endH >= currentHour)
                sameDay && overlapText
            }
            val isLocked = matchingBooking != null
            val lockedDetail = if (matchingBooking != null) {
                val st = sessions[matchingBooking.id]
                if (st?.phase == BookingPhase.ACTIVE) {
                    "Current ongoing session • Ends ${formatTimeOfDay(st.endsAtMs)}"
                } else {
                    "Booked by ${matchingBooking.buyerName.ifBlank { "Member" }} • Locked"
                }
            } else ""
            BookingTimeSlot(
                id = "slot_${dayOffset}_$idx",
                dateLabel = "$dateLabel, $label",
                label = label,
                startHour24 = startH,
                endHour24 = endH,
                isPassed = passed,
                isLocked = isLocked,
                lockedDetail = lockedDetail
            )
        }
    }

    fun computeExtensionOptions(
        booking: CompanionBooking,
        session: BookingSessionState,
        allBookings: List<CompanionBooking>,
        sessions: Map<String, BookingSessionState>,
        hourlyRateInr: Int
    ): List<ExtensionOption> {
        val baseEndMs = if (session.endsAtMs > System.currentTimeMillis()) {
            session.endsAtMs
        } else {
            System.currentTimeMillis() + 30L * 60_000L
        }
        val upcomingSameSeller = allBookings.filter { other ->
            other.id != booking.id &&
                other.sellerId == booking.sellerId &&
                other.status == "CONFIRMED" &&
                sessions[other.id]?.phase in setOf(BookingPhase.ACCEPTED, BookingPhase.PENDING_ACCEPT)
        }
        val safeHourly = hourlyRateInr.coerceAtLeast(299)
        return listOf(30, 60, 120).map { extraMin ->
            val newEndMs = baseEndMs + extraMin * 60_000L
            val fee = when (extraMin) {
                30 -> (safeHourly / 2).coerceAtLeast(149)
                60 -> safeHourly
                else -> safeHourly * 2
            }
            val conflictBooking = upcomingSameSeller.firstOrNull { other ->
                val oSession = sessions[other.id]
                if (oSession != null && oSession.startedAtMs > 0L) {
                    newEndMs > oSession.startedAtMs
                } else {
                    extraMin >= 60 && other.dateLabel.contains("8:00", ignoreCase = true)
                }
            }
            val label = when (extraMin) {
                30 -> "+30 Minutes"
                60 -> "+1 Hour"
                else -> "+2 Hours"
            }
            ExtensionOption(
                minutes = extraMin,
                label = label,
                feeInr = fee,
                newEndLabel = "New end: ${formatTimeOfDay(newEndMs)}",
                hasConflict = conflictBooking != null,
                conflictLabel = conflictBooking?.let { "Overlaps ${it.buyerName.ifBlank { "another" }}'s booking" }.orEmpty(),
                isLocked = extraMin == 120 && conflictBooking != null
            )
        }
    }

    fun formatBookingLogCsv(
        bookings: List<CompanionBooking>,
        sessions: Map<String, BookingSessionState>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Booking ID,Listing,Buyer,Seller,Slot,Duration (hrs),Total (INR),Advance (INR),Status,Start PIN")
        bookings.forEach { b ->
            val st = sessions[b.id]
            val pin = st?.startPin ?: extractPinFromBooking(b)
            val status = st?.phase?.label ?: b.status
            fun esc(v: String) = "\"${v.replace("\"", "\"\"")}\""
            sb.appendLine(
                listOf(
                    esc(formatBookingCode(b.id)),
                    esc(b.listingTitle),
                    esc(b.buyerName),
                    esc(b.sellerName),
                    esc(b.dateLabel),
                    b.hours.toString(),
                    b.totalInr.toString(),
                    b.advancePaidInr.toString(),
                    esc(status),
                    esc(pin)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }
}

object BookingAudioHelper {
    private const val TAG = "BookingAudioHelper"
    private var activeMediaPlayer: MediaPlayer? = null
    private var activeToneGenerator: ToneGenerator? = null

    fun playPreview(
        context: Context,
        toneName: String,
        volumePercent: Int = 90,
        customUri: String = "",
        vibrate: Boolean = false
    ) {
        stopAll()
        val safeVol = volumePercent.coerceIn(10, 100)
        try {
            if (customUri.isNotBlank() && toneName.startsWith("Custom:")) {
                val uri = Uri.parse(customUri)
                val attrs = android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                activeMediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(attrs)
                    setDataSource(context, uri)
                    val vol = safeVol / 100f
                    setVolume(vol, vol)
                    isLooping = false
                    prepare()
                    start()
                }
            } else {
                val toneType = when (toneName) {
                    "Midnight Chime" -> ToneGenerator.TONE_PROP_BEEP2
                    "Bond Pulse" -> ToneGenerator.TONE_SUP_PIP
                    "Classic Alarm Bell" -> ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
                    "Soft Acoustic Guitar" -> ToneGenerator.TONE_PROP_ACK
                    "Bond Bell" -> ToneGenerator.TONE_PROP_BEEP
                    "Soft Chime" -> ToneGenerator.TONE_PROP_ACK
                    "Crystal Ping" -> ToneGenerator.TONE_SUP_CONFIRM
                    else -> ToneGenerator.TONE_PROP_BEEP2
                }
                val tg = ToneGenerator(AudioManager.STREAM_ALARM, safeVol)
                activeToneGenerator = tg
                tg.startTone(toneType, 700)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Tone preview fallback via RingtoneManager", e)
            try {
                val notifUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                if (notifUri != null) {
                    RingtoneManager.getRingtone(context, notifUri)?.play()
                }
            } catch (_: Exception) {
            }
        }
        if (vibrate) {
            triggerVibration(context, patternMs = longArrayOf(0, 160, 100, 160))
        }
    }

    fun playSessionAlarm(
        context: Context,
        config: BookingSoundConfig
    ) {
        stopAll()
        val safeVol = config.alarmVolumePercent.coerceIn(20, 100)
        try {
            val attrs = android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            if (config.customRingtoneUri.isNotBlank() && config.endSessionRingtone.startsWith("Custom:")) {
                val uri = Uri.parse(config.customRingtoneUri)
                activeMediaPlayer = MediaPlayer().apply {
                    setAudioAttributes(attrs)
                    setDataSource(context, uri)
                    val vol = safeVol / 100f
                    setVolume(vol, vol)
                    isLooping = true
                    prepare()
                    start()
                }
            } else {
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                if (alarmUri != null) {
                    activeMediaPlayer = MediaPlayer().apply {
                        setAudioAttributes(attrs)
                        setDataSource(context, alarmUri)
                        val vol = safeVol / 100f
                        setVolume(vol, vol)
                        isLooping = true
                        prepare()
                        start()
                    }
                } else {
                    val tg = ToneGenerator(AudioManager.STREAM_ALARM, safeVol)
                    activeToneGenerator = tg
                    tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1500)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Alarm MediaPlayer fallback to ToneGenerator", e)
            try {
                val tg = ToneGenerator(AudioManager.STREAM_ALARM, safeVol)
                activeToneGenerator = tg
                tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1500)
            } catch (_: Exception) {
            }
        }
        if (config.overrideSilentAndVibrate) {
            triggerVibration(context, patternMs = longArrayOf(0, 400, 250, 400, 250, 400))
        }
    }

    fun triggerVibration(context: Context, patternMs: LongArray) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(patternMs, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(patternMs, -1)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Vibration skipped", e)
        }
    }

    fun stopAll() {
        try {
            activeMediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            activeMediaPlayer = null
        }
        try {
            activeToneGenerator?.let {
                it.stopTone()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            activeToneGenerator = null
        }
    }
}
