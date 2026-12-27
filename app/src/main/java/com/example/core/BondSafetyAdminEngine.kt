package com.example.core

import java.util.Calendar

enum class AdminUserStatus(val label: String) {
    ACTIVE("Active"),
    WARNED("Warned"),
    BANNED("Banned");

    companion object {
        fun fromRaw(raw: String): AdminUserStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

data class AdminUserRecord(
    val id: String,
    val name: String,
    val email: String,
    val trustScore: Int,
    val verified: Boolean,
    val badgeText: String,
    val reportsCount: Int = 0,
    val status: AdminUserStatus = AdminUserStatus.ACTIVE
)

enum class QueueItemStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    NEEDS_PROOF("Needs Proof");

    companion object {
        fun fromRaw(raw: String): QueueItemStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

data class ListerQueueItem(
    val id: String,
    val name: String,
    val category: String,
    val rateLabel: String,
    val detailLine: String,
    val proofBadge: String,
    val city: String = "Agartala",
    val status: QueueItemStatus = QueueItemStatus.PENDING
)

data class SafetyCaseEvidence(
    val id: String,
    val title: String,
    val timestampLabel: String,
    val metaLabel: String,
    val kind: String // "SCREENSHOT", "AUDIO", "GPS"
)

data class SafetyCaseFile(
    val caseId: String = "INC-09",
    val reportedBy: String = "Priya Das (Verified)",
    val againstAccount: String = "Account #U-442",
    val reason: String = "Harassment & Threats",
    val severity: String = "HIGH • ZERO-TOLERANCE",
    val targetUserId: String = "u_442",
    val evidence: List<SafetyCaseEvidence> = listOf(
        SafetyCaseEvidence("ev_1", "Chat Screenshot (4 msgs)", "Today, 5:14 PM", "2.2 MB • Tamper-Locked", "SCREENSHOT"),
        SafetyCaseEvidence("ev_2", "Audio Clip (00:34)", "Today, 5:22 PM", "00:34 • Verified Voice", "AUDIO"),
        SafetyCaseEvidence("ev_3", "GPS Log (6:08 PM)", "Today, 6:08 PM", "Cafe Aura • Agartala", "GPS")
    )
)

object BondSafetyAdminEngine {

    /**
     * Pure calendar age check using java.util.Calendar so it runs identically on Android and JVM unit tests.
     */
    fun calculateAgeYears(
        day: Int,
        month: Int,
        year: Int,
        nowCal: Calendar = Calendar.getInstance()
    ): Int? {
        if (year !in 1900..nowCal.get(Calendar.YEAR) || month !in 1..12 || day !in 1..31) return null
        val dob = Calendar.getInstance().apply {
            isLenient = false
            clear()
            set(year, month - 1, day)
        }
        val valid = try {
            dob.time
            true
        } catch (_: Exception) {
            false
        }
        if (!valid) return null
        var age = nowCal.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        val currDayOfYear = nowCal.get(Calendar.DAY_OF_YEAR)
        val dobDayOfYear = dob.get(Calendar.DAY_OF_YEAR)
        if (currDayOfYear < dobDayOfYear) age -= 1
        return age
    }

    fun isAdult18Plus(
        day: Int,
        month: Int,
        year: Int,
        nowCal: Calendar = Calendar.getInstance()
    ): Boolean {
        val age = calculateAgeYears(day, month, year, nowCal) ?: return false
        return age >= 18
    }

    fun defaultManagedUsers(): List<AdminUserRecord> = listOf(
        AdminUserRecord("u_1", "Rohan Sharma", "rohan@bondchat.app", 98, true, "Verified", 0, AdminUserStatus.ACTIVE),
        AdminUserRecord("u_2", "Priya Das", "priya@bondchat.app", 94, true, "18+ Verified", 0, AdminUserStatus.ACTIVE),
        AdminUserRecord("u_3", "Dev Patel", "dev@bondchat.app", 42, false, "2 Reports", 2, AdminUserStatus.WARNED),
        AdminUserRecord("u_442", "Unknown Account #882", "flagged_882@bondchat.app", 12, false, "Fake ID Flagged", 5, AdminUserStatus.BANNED),
        AdminUserRecord("u_5", "Ananya Roy", "ananya@bondchat.app", 96, true, "Verified", 0, AdminUserStatus.ACTIVE),
        AdminUserRecord("u_6", "Kabir Sen", "kabir@bondchat.app", 89, true, "18+ Verified", 0, AdminUserStatus.ACTIVE)
    )

    fun defaultListerQueue(): List<ListerQueueItem> = listOf(
        ListerQueueItem("LST-204", "Suman Roy", "1BHK Home", "₹12,500/mo", "Agartala", "ID OCR 99% Match", "Agartala", QueueItemStatus.PENDING),
        ListerQueueItem("LST-205", "Meera Das", "Companion", "₹499/hr", "Verified Selfie", "KYC Verified", "Agartala", QueueItemStatus.PENDING),
        ListerQueueItem("LST-206", "Arjun Sen", "Bike Rent", "₹399/day", "Missing RC Copy", "Needs Proof", "Guwahati", QueueItemStatus.PENDING),
        ListerQueueItem("LST-198", "Nisha Sharma", "Companion", "₹599/hr", "Live & Active", "KYC Verified", "Mumbai", QueueItemStatus.APPROVED),
        ListerQueueItem("LST-191", "Vikram Paul", "Camera", "₹799/day", "Blurry ID Upload", "Rejected", "Kolkata", QueueItemStatus.REJECTED)
    )

    fun encodeStatusMap(map: Map<String, String>): String =
        map.entries.joinToString(";") { "${it.key}=${it.value}" }

    fun decodeStatusMap(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";")
            .mapNotNull { token ->
                val idx = token.indexOf("=")
                if (idx <= 0 || idx >= token.lastIndex) null
                else token.substring(0, idx) to token.substring(idx + 1)
            }
            .toMap()
    }

    fun applyUserStatusOverrides(
        base: List<AdminUserRecord>,
        rawOverrides: String
    ): List<AdminUserRecord> {
        val map = decodeStatusMap(rawOverrides)
        if (map.isEmpty()) return base
        return base.map { user ->
            val override = map[user.id] ?: return@map user
            val status = AdminUserStatus.fromRaw(override)
            user.copy(status = status)
        }
    }

    fun applyQueueStatusOverrides(
        base: List<ListerQueueItem>,
        rawOverrides: String
    ): List<ListerQueueItem> {
        val map = decodeStatusMap(rawOverrides)
        if (map.isEmpty()) return base
        return base.map { item ->
            val override = map[item.id] ?: return@map item
            val status = QueueItemStatus.fromRaw(override)
            val badge = when (status) {
                QueueItemStatus.APPROVED -> "KYC Verified"
                QueueItemStatus.REJECTED -> "Rejected"
                QueueItemStatus.NEEDS_PROOF -> "Needs Proof"
                QueueItemStatus.PENDING -> item.proofBadge
            }
            item.copy(status = status, proofBadge = badge)
        }
    }
}
