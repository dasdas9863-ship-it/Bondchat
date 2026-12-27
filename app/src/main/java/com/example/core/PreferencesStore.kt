package com.example.core

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bondchat_prefs")

data class LocalAppSettings(
    val darkTheme: Boolean = false,
    val languageCode: String = "en",
    val chatLockPin: String = "",
    val chatWallpaper: String = "Cosmic Purple",
    val accentColorKey: String = "VIOLET",
    val notificationsEnabled: Boolean = true,
    val notifPrivateMessages: Boolean = true,
    val notifLockScreenPreview: Boolean = true,
    val notifMatchAlerts: Boolean = true,
    val notifFriendRequests: Boolean = true,
    val notifBookingReminders: Boolean = true,
    val notifStatusReplies: Boolean = false,
    val quietHoursDnd: Boolean = false,
    val callRingtone: String = "Cosmic Chime",
    val pushNotifications: Boolean = true,
    val emailDigests: Boolean = true,
    val verificationSelfieDone: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val hideOnlineStatus: Boolean = false,
    val defaultDisappearing24h: Boolean = false,
    val readNotificationIds: Set<String> = emptySet(),
    val isPlusMember: Boolean = false,
    val plusPlanLabel: String = "6 Months",
    val walletBalanceAdjustmentInr: Int = 2450,
    val userUpiId: String = "bond@upi",
    val customWalletEntries: Set<String> = emptySet(),
    val closeFriendIds: Set<String> = emptySet(),
    val favoriteListingIds: Set<String> = emptySet(),
    val savedMatchIds: Set<String> = setOf("demo_ananya", "demo_meera", "demo_zoya"),
    val bankAccountLast4: String = "4821",
    val verifiedPhoneNumber: String = "",
    val backupE2eEnabled: Boolean = true,
    val backupFrequency: String = "Daily",
    val backupWifiOnly: Boolean = true,
    val backupIncludeVideos: Boolean = true,
    val lastBackupLabel: String = "Today, 3:00 AM",
    val backupSizeMb: Int = 248,
    val inviteFriendsJoinedCount: Int = 4,
    val referralBonusEarnedInr: Int = 400,
    val claimedReferralCodes: Set<String> = emptySet(),
    val hostAvailableDates: Set<String> = setOf(
        "2026-12-04", "2026-12-08", "2026-12-09", "2026-12-10", "2026-12-11",
        "2026-12-14", "2026-12-15", "2026-12-16", "2026-12-17", "2026-12-18",
        "2026-12-21", "2026-12-22", "2026-12-23", "2026-12-24", "2026-12-29"
    ),
    val hostBookedDates: Set<String> = setOf(
        "2026-12-05", "2026-12-06", "2026-12-12", "2026-12-13",
        "2026-12-19", "2026-12-20", "2026-12-26", "2026-12-27"
    ),
    val hostAvailableSlots: Set<String> = setOf("4:00 PM", "8:00 PM"),
    val hostBookedSlot: String = "6:00 PM",
    val regionName: String = "India",
    val currencyLabel: String = "₹ INR",
    val storageCacheMb: Int = 80,
    val mediaUploadQuality: String = "HD Quality",
    val autoDownloadMobile: Boolean = false,
    val autoDownloadWifi: Boolean = true,
    val lessDataForCalls: Boolean = true,
    val networkUsageMb: Int = 420,
    val statusPrivacyMode: String = "PUBLIC",
    val statusExcludedIds: Set<String> = emptySet(),
    val statusOnlyIds: Set<String> = emptySet(),
    val statusAllowReplies: Boolean = true,
    val statusScreenshotProtection: Boolean = true,
    val mutedStatusUserIds: Set<String> = emptySet(),
    val signedAgreementIds: Set<String> = emptySet(),
    val draftListingTitle: String = "",
    val draftListingCategory: String = "Home & Rooms",
    val draftListingPrice: String = "",
    val draftListingBilling: String = "Per Month",
    val draftListingLocation: String = "",
    val draftListingDesc: String = "",
    val appliedCouponCode: String = "",
    val trustedContactsEntries: Set<String> = setOf(
        "tc_1|Mom|+91 98765 ••••10|Family|true",
        "tc_2|Rahul Das|Friend • Live Alerts ON|Friend|true",
        "tc_3|Priya Debbarma|Sister • Live Alerts ON|Sister|true"
    ),
    val accountDeactivated: Boolean = false,
    val bookingSessionEntries: Set<String> = emptySet(),
    val bookingSoundNewAlert: String = "Bond Bell",
    val bookingSoundWarning5Min: String = "Soft Chime",
    val bookingSoundEndRingtone: String = "Midnight Chime",
    val bookingCustomRingtoneUri: String = "",
    val bookingCustomRingtoneName: String = "",
    val bookingAlarmVolume: Int = 90,
    val bookingOverrideSilent: Boolean = true,
    val waitlistSlotKeys: Set<String> = emptySet(),
    val sellerIsLive: Boolean = true,
    val listerApplicationRaw: String = "",
    val ageVerified18Plus: Boolean = false,
    val safetyAgreementAccepted: Boolean = false,
    val privacySummaryAccepted: Boolean = false,
    val safetyOnboardingCompleted: Boolean = false,
    val platformBookingsLive: Boolean = true,
    val adminUsersOverrideRaw: String = "",
    val adminQueueOverrideRaw: String = ""
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language_code")
        val CHAT_LOCK_PIN = stringPreferencesKey("chat_lock_pin")
        val CHAT_WALLPAPER = stringPreferencesKey("chat_wallpaper")
        val ACCENT_COLOR_KEY = stringPreferencesKey("accent_color_key")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val NOTIF_PRIVATE_MSGS = booleanPreferencesKey("notif_private_messages")
        val NOTIF_LOCK_PREVIEW = booleanPreferencesKey("notif_lock_preview")
        val NOTIF_MATCH_ALERTS = booleanPreferencesKey("notif_match_alerts")
        val NOTIF_FRIEND_REQS = booleanPreferencesKey("notif_friend_requests")
        val NOTIF_BOOKING_REMINDERS = booleanPreferencesKey("notif_booking_reminders")
        val NOTIF_STATUS_REPLIES = booleanPreferencesKey("notif_status_replies")
        val QUIET_HOURS_DND = booleanPreferencesKey("quiet_hours_dnd")
        val CALL_RINGTONE = stringPreferencesKey("call_ringtone")
        val PUSH_NOTIFS = booleanPreferencesKey("push_notifications")
        val EMAIL_DIGESTS = booleanPreferencesKey("email_digests")
        val VERIFICATION_SELFIE_DONE = booleanPreferencesKey("verification_selfie_done")
        val ONBOARDING_DONE = booleanPreferencesKey("has_completed_onboarding")
        val HIDE_ONLINE = booleanPreferencesKey("hide_online_status")
        val DISAPPEARING_24H = booleanPreferencesKey("default_disappearing_24h")
        val READ_NOTIFS = stringSetPreferencesKey("read_notification_ids")
        val IS_PLUS_MEMBER = booleanPreferencesKey("is_plus_member")
        val PLUS_PLAN = stringPreferencesKey("plus_plan_label")
        val WALLET_ADJ = intPreferencesKey("wallet_balance_adjustment_inr")
        val USER_UPI = stringPreferencesKey("user_upi_id")
        val WALLET_ENTRIES = stringSetPreferencesKey("custom_wallet_entries")
        val CLOSE_FRIENDS = stringSetPreferencesKey("close_friend_ids")
        val FAVORITE_LISTINGS = stringSetPreferencesKey("favorite_listing_ids")
        val SAVED_MATCHES = stringSetPreferencesKey("saved_match_ids")
        val BANK_LAST4 = stringPreferencesKey("bank_account_last4")
        val VERIFIED_PHONE = stringPreferencesKey("verified_phone_number")
        val BACKUP_E2E = booleanPreferencesKey("backup_e2e_enabled")
        val BACKUP_FREQ = stringPreferencesKey("backup_frequency")
        val BACKUP_WIFI_ONLY = booleanPreferencesKey("backup_wifi_only")
        val BACKUP_VIDEOS = booleanPreferencesKey("backup_include_videos")
        val LAST_BACKUP_LABEL = stringPreferencesKey("last_backup_label")
        val BACKUP_SIZE_MB = intPreferencesKey("backup_size_mb")
        val INVITE_JOINED_COUNT = intPreferencesKey("invite_friends_joined_count")
        val REFERRAL_EARNED_INR = intPreferencesKey("referral_bonus_earned_inr")
        val CLAIMED_REFERRALS = stringSetPreferencesKey("claimed_referral_codes")
        val HOST_AVAIL_DATES = stringSetPreferencesKey("host_available_dates")
        val HOST_BOOKED_DATES = stringSetPreferencesKey("host_booked_dates")
        val HOST_AVAIL_SLOTS = stringSetPreferencesKey("host_available_slots")
        val REGION_NAME = stringPreferencesKey("region_name")
        val CURRENCY_LABEL = stringPreferencesKey("currency_label")
        val STORAGE_CACHE_MB = intPreferencesKey("storage_cache_mb")
        val MEDIA_UPLOAD_QUALITY = stringPreferencesKey("media_upload_quality")
        val AUTO_DL_MOBILE = booleanPreferencesKey("auto_download_mobile")
        val AUTO_DL_WIFI = booleanPreferencesKey("auto_download_wifi")
        val LESS_DATA_CALLS = booleanPreferencesKey("less_data_for_calls")
        val NETWORK_USAGE_MB = intPreferencesKey("network_usage_mb")
        val STATUS_PRIVACY_MODE = stringPreferencesKey("status_privacy_mode")
        val STATUS_EXCLUDED_IDS = stringSetPreferencesKey("status_excluded_ids")
        val STATUS_ONLY_IDS = stringSetPreferencesKey("status_only_ids")
        val STATUS_ALLOW_REPLIES = booleanPreferencesKey("status_allow_replies")
        val STATUS_SCREENSHOT_PROT = booleanPreferencesKey("status_screenshot_protection")
        val MUTED_STATUS_IDS = stringSetPreferencesKey("muted_status_user_ids")
        val SIGNED_AGREEMENT_IDS = stringSetPreferencesKey("signed_agreement_ids")
        val DRAFT_LISTING_TITLE = stringPreferencesKey("draft_listing_title")
        val DRAFT_LISTING_CATEGORY = stringPreferencesKey("draft_listing_category")
        val DRAFT_LISTING_PRICE = stringPreferencesKey("draft_listing_price")
        val DRAFT_LISTING_BILLING = stringPreferencesKey("draft_listing_billing")
        val DRAFT_LISTING_LOCATION = stringPreferencesKey("draft_listing_location")
        val DRAFT_LISTING_DESC = stringPreferencesKey("draft_listing_desc")
        val APPLIED_COUPON = stringPreferencesKey("applied_coupon_code")
        val TRUSTED_CONTACTS = stringSetPreferencesKey("trusted_contacts_entries")
        val ACCOUNT_DEACTIVATED = booleanPreferencesKey("account_deactivated")
        val BOOKING_SESSIONS = stringSetPreferencesKey("booking_session_entries")
        val BOOKING_SOUND_NEW = stringPreferencesKey("booking_sound_new_alert")
        val BOOKING_SOUND_WARN5 = stringPreferencesKey("booking_sound_warn5")
        val BOOKING_SOUND_END = stringPreferencesKey("booking_sound_end_ringtone")
        val BOOKING_CUSTOM_URI = stringPreferencesKey("booking_custom_ringtone_uri")
        val BOOKING_CUSTOM_NAME = stringPreferencesKey("booking_custom_ringtone_name")
        val BOOKING_ALARM_VOL = intPreferencesKey("booking_alarm_volume")
        val BOOKING_OVERRIDE_SILENT = booleanPreferencesKey("booking_override_silent")
        val WAITLIST_SLOT_KEYS = stringSetPreferencesKey("waitlist_slot_keys")
        val SELLER_IS_LIVE = booleanPreferencesKey("seller_is_live")
        val LISTER_APPLICATION_RAW = stringPreferencesKey("lister_application_raw")
        val AGE_VERIFIED_18_PLUS = booleanPreferencesKey("age_verified_18_plus")
        val SAFETY_AGREEMENT_ACCEPTED = booleanPreferencesKey("safety_agreement_accepted")
        val PRIVACY_SUMMARY_ACCEPTED = booleanPreferencesKey("privacy_summary_accepted")
        val SAFETY_ONBOARDING_DONE = booleanPreferencesKey("safety_onboarding_completed")
        val PLATFORM_BOOKINGS_LIVE = booleanPreferencesKey("platform_bookings_live")
        val ADMIN_USERS_OVERRIDE = stringPreferencesKey("admin_users_override_raw")
        val ADMIN_QUEUE_OVERRIDE = stringPreferencesKey("admin_queue_override_raw")
    }

    val settingsFlow: Flow<LocalAppSettings> = context.dataStore.data.map { prefs ->
        LocalAppSettings(
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            chatLockPin = prefs[Keys.CHAT_LOCK_PIN] ?: "",
            chatWallpaper = prefs[Keys.CHAT_WALLPAPER] ?: "Cosmic Purple",
            accentColorKey = prefs[Keys.ACCENT_COLOR_KEY] ?: "VIOLET",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            notifPrivateMessages = prefs[Keys.NOTIF_PRIVATE_MSGS] ?: true,
            notifLockScreenPreview = prefs[Keys.NOTIF_LOCK_PREVIEW] ?: true,
            notifMatchAlerts = prefs[Keys.NOTIF_MATCH_ALERTS] ?: true,
            notifFriendRequests = prefs[Keys.NOTIF_FRIEND_REQS] ?: true,
            notifBookingReminders = prefs[Keys.NOTIF_BOOKING_REMINDERS] ?: true,
            notifStatusReplies = prefs[Keys.NOTIF_STATUS_REPLIES] ?: false,
            quietHoursDnd = prefs[Keys.QUIET_HOURS_DND] ?: false,
            callRingtone = prefs[Keys.CALL_RINGTONE] ?: "Cosmic Chime",
            pushNotifications = prefs[Keys.PUSH_NOTIFS] ?: true,
            emailDigests = prefs[Keys.EMAIL_DIGESTS] ?: true,
            verificationSelfieDone = prefs[Keys.VERIFICATION_SELFIE_DONE] ?: false,
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            hideOnlineStatus = prefs[Keys.HIDE_ONLINE] ?: false,
            defaultDisappearing24h = prefs[Keys.DISAPPEARING_24H] ?: false,
            readNotificationIds = prefs[Keys.READ_NOTIFS] ?: emptySet(),
            isPlusMember = prefs[Keys.IS_PLUS_MEMBER] ?: false,
            plusPlanLabel = prefs[Keys.PLUS_PLAN] ?: "6 Months",
            walletBalanceAdjustmentInr = prefs[Keys.WALLET_ADJ] ?: 2450,
            userUpiId = prefs[Keys.USER_UPI] ?: "bond@upi",
            customWalletEntries = prefs[Keys.WALLET_ENTRIES] ?: emptySet(),
            closeFriendIds = prefs[Keys.CLOSE_FRIENDS] ?: emptySet(),
            favoriteListingIds = prefs[Keys.FAVORITE_LISTINGS] ?: emptySet(),
            savedMatchIds = prefs[Keys.SAVED_MATCHES] ?: setOf("demo_ananya", "demo_meera", "demo_zoya"),
            bankAccountLast4 = prefs[Keys.BANK_LAST4] ?: "4821",
            verifiedPhoneNumber = prefs[Keys.VERIFIED_PHONE] ?: "",
            backupE2eEnabled = prefs[Keys.BACKUP_E2E] ?: true,
            backupFrequency = prefs[Keys.BACKUP_FREQ] ?: "Daily",
            backupWifiOnly = prefs[Keys.BACKUP_WIFI_ONLY] ?: true,
            backupIncludeVideos = prefs[Keys.BACKUP_VIDEOS] ?: true,
            lastBackupLabel = prefs[Keys.LAST_BACKUP_LABEL] ?: "Today, 3:00 AM",
            backupSizeMb = prefs[Keys.BACKUP_SIZE_MB] ?: 248,
            inviteFriendsJoinedCount = prefs[Keys.INVITE_JOINED_COUNT] ?: 4,
            referralBonusEarnedInr = prefs[Keys.REFERRAL_EARNED_INR] ?: 400,
            claimedReferralCodes = prefs[Keys.CLAIMED_REFERRALS] ?: emptySet(),
            hostAvailableDates = prefs[Keys.HOST_AVAIL_DATES] ?: setOf(
                "2026-12-04", "2026-12-08", "2026-12-09", "2026-12-10", "2026-12-11",
                "2026-12-14", "2026-12-15", "2026-12-16", "2026-12-17", "2026-12-18",
                "2026-12-21", "2026-12-22", "2026-12-23", "2026-12-24", "2026-12-29"
            ),
            hostBookedDates = prefs[Keys.HOST_BOOKED_DATES] ?: setOf(
                "2026-12-05", "2026-12-06", "2026-12-12", "2026-12-13",
                "2026-12-19", "2026-12-20", "2026-12-26", "2026-12-27"
            ),
            hostAvailableSlots = prefs[Keys.HOST_AVAIL_SLOTS] ?: setOf("4:00 PM", "8:00 PM"),
            regionName = prefs[Keys.REGION_NAME] ?: "India",
            currencyLabel = prefs[Keys.CURRENCY_LABEL] ?: "₹ INR",
            storageCacheMb = prefs[Keys.STORAGE_CACHE_MB] ?: 80,
            mediaUploadQuality = prefs[Keys.MEDIA_UPLOAD_QUALITY] ?: "HD Quality",
            autoDownloadMobile = prefs[Keys.AUTO_DL_MOBILE] ?: false,
            autoDownloadWifi = prefs[Keys.AUTO_DL_WIFI] ?: true,
            lessDataForCalls = prefs[Keys.LESS_DATA_CALLS] ?: true,
            networkUsageMb = prefs[Keys.NETWORK_USAGE_MB] ?: 420,
            statusPrivacyMode = prefs[Keys.STATUS_PRIVACY_MODE] ?: "PUBLIC",
            statusExcludedIds = prefs[Keys.STATUS_EXCLUDED_IDS] ?: emptySet(),
            statusOnlyIds = prefs[Keys.STATUS_ONLY_IDS] ?: emptySet(),
            statusAllowReplies = prefs[Keys.STATUS_ALLOW_REPLIES] ?: true,
            statusScreenshotProtection = prefs[Keys.STATUS_SCREENSHOT_PROT] ?: true,
            mutedStatusUserIds = prefs[Keys.MUTED_STATUS_IDS] ?: emptySet(),
            signedAgreementIds = prefs[Keys.SIGNED_AGREEMENT_IDS] ?: emptySet(),
            draftListingTitle = prefs[Keys.DRAFT_LISTING_TITLE] ?: "",
            draftListingCategory = prefs[Keys.DRAFT_LISTING_CATEGORY] ?: "Home & Rooms",
            draftListingPrice = prefs[Keys.DRAFT_LISTING_PRICE] ?: "",
            draftListingBilling = prefs[Keys.DRAFT_LISTING_BILLING] ?: "Per Month",
            draftListingLocation = prefs[Keys.DRAFT_LISTING_LOCATION] ?: "",
            draftListingDesc = prefs[Keys.DRAFT_LISTING_DESC] ?: "",
            appliedCouponCode = prefs[Keys.APPLIED_COUPON] ?: "",
            trustedContactsEntries = prefs[Keys.TRUSTED_CONTACTS] ?: setOf(
                "tc_1|Mom|+91 98765 ••••10|Family|true",
                "tc_2|Rahul Das|Friend • Live Alerts ON|Friend|true",
                "tc_3|Priya Debbarma|Sister • Live Alerts ON|Sister|true"
            ),
            accountDeactivated = prefs[Keys.ACCOUNT_DEACTIVATED] ?: false,
            bookingSessionEntries = prefs[Keys.BOOKING_SESSIONS] ?: emptySet(),
            bookingSoundNewAlert = prefs[Keys.BOOKING_SOUND_NEW] ?: "Bond Bell",
            bookingSoundWarning5Min = prefs[Keys.BOOKING_SOUND_WARN5] ?: "Soft Chime",
            bookingSoundEndRingtone = prefs[Keys.BOOKING_SOUND_END] ?: "Midnight Chime",
            bookingCustomRingtoneUri = prefs[Keys.BOOKING_CUSTOM_URI] ?: "",
            bookingCustomRingtoneName = prefs[Keys.BOOKING_CUSTOM_NAME] ?: "",
            bookingAlarmVolume = prefs[Keys.BOOKING_ALARM_VOL] ?: 90,
            bookingOverrideSilent = prefs[Keys.BOOKING_OVERRIDE_SILENT] ?: true,
            waitlistSlotKeys = prefs[Keys.WAITLIST_SLOT_KEYS] ?: emptySet(),
            sellerIsLive = prefs[Keys.SELLER_IS_LIVE] ?: true,
            listerApplicationRaw = prefs[Keys.LISTER_APPLICATION_RAW] ?: "",
            ageVerified18Plus = prefs[Keys.AGE_VERIFIED_18_PLUS] ?: false,
            safetyAgreementAccepted = prefs[Keys.SAFETY_AGREEMENT_ACCEPTED] ?: false,
            privacySummaryAccepted = prefs[Keys.PRIVACY_SUMMARY_ACCEPTED] ?: false,
            safetyOnboardingCompleted = prefs[Keys.SAFETY_ONBOARDING_DONE] ?: false,
            platformBookingsLive = prefs[Keys.PLATFORM_BOOKINGS_LIVE] ?: true,
            adminUsersOverrideRaw = prefs[Keys.ADMIN_USERS_OVERRIDE] ?: "",
            adminQueueOverrideRaw = prefs[Keys.ADMIN_QUEUE_OVERRIDE] ?: ""
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setChatLockPin(pin: String) {
        context.dataStore.edit { it[Keys.CHAT_LOCK_PIN] = pin }
    }

    suspend fun setChatWallpaper(wallpaper: String) {
        context.dataStore.edit { it[Keys.CHAT_WALLPAPER] = wallpaper }
    }

    suspend fun setAccentColorKey(accentKey: String) {
        context.dataStore.edit { it[Keys.ACCENT_COLOR_KEY] = accentKey }
    }

    suspend fun setThemeAndWallpaper(accentKey: String, wallpaper: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCENT_COLOR_KEY] = accentKey
            prefs[Keys.CHAT_WALLPAPER] = wallpaper
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun updateNotificationSetting(keyName: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (keyName) {
                "private" -> prefs[Keys.NOTIF_PRIVATE_MSGS] = enabled
                "lockPreview", "lock_preview" -> prefs[Keys.NOTIF_LOCK_PREVIEW] = enabled
                "match" -> prefs[Keys.NOTIF_MATCH_ALERTS] = enabled
                "friendReq", "requests" -> prefs[Keys.NOTIF_FRIEND_REQS] = enabled
                "booking", "bookings" -> prefs[Keys.NOTIF_BOOKING_REMINDERS] = enabled
                "status" -> prefs[Keys.NOTIF_STATUS_REPLIES] = enabled
                "dnd" -> prefs[Keys.QUIET_HOURS_DND] = enabled
                "push" -> prefs[Keys.PUSH_NOTIFS] = enabled
                "email" -> prefs[Keys.EMAIL_DIGESTS] = enabled
            }
        }
    }

    suspend fun setCallRingtone(ringtone: String) {
        context.dataStore.edit { it[Keys.CALL_RINGTONE] = ringtone }
    }

    suspend fun setVerificationSelfieDone(done: Boolean) {
        context.dataStore.edit { it[Keys.VERIFICATION_SELFIE_DONE] = done }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setHideOnlineStatus(hidden: Boolean) {
        context.dataStore.edit { it[Keys.HIDE_ONLINE] = hidden }
    }

    suspend fun setDefaultDisappearing24h(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DISAPPEARING_24H] = enabled }
    }

    suspend fun markNotificationsRead(ids: Set<String>) {
        if (ids.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTIFS] ?: emptySet()
            prefs[Keys.READ_NOTIFS] = (current + ids).take(200).toSet()
        }
    }

    suspend fun setPlusMembership(active: Boolean, planLabel: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_PLUS_MEMBER] = active
            prefs[Keys.PLUS_PLAN] = planLabel
        }
    }

    suspend fun adjustWalletBalance(deltaInr: Int, entryLine: String, upiId: String? = null) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WALLET_ADJ] ?: 2450
            prefs[Keys.WALLET_ADJ] = (current + deltaInr).coerceAtLeast(0)
            if (!upiId.isNullOrBlank()) {
                prefs[Keys.USER_UPI] = upiId
            }
            val list = (prefs[Keys.WALLET_ENTRIES] ?: emptySet()).toMutableSet()
            list += entryLine
            prefs[Keys.WALLET_ENTRIES] = list.take(50).toSet()
        }
    }

    suspend fun setUserUpiId(upi: String) {
        context.dataStore.edit { it[Keys.USER_UPI] = upi }
    }

    suspend fun toggleCloseFriend(uid: String) {
        context.dataStore.edit { prefs ->
            val set = (prefs[Keys.CLOSE_FRIENDS] ?: emptySet()).toMutableSet()
            if (uid in set) set.remove(uid) else set.add(uid)
            prefs[Keys.CLOSE_FRIENDS] = set
        }
    }

    suspend fun toggleFavoriteListing(listingId: String) {
        context.dataStore.edit { prefs ->
            val set = (prefs[Keys.FAVORITE_LISTINGS] ?: emptySet()).toMutableSet()
            if (listingId in set) set.remove(listingId) else set.add(listingId)
            prefs[Keys.FAVORITE_LISTINGS] = set
        }
    }

    suspend fun toggleSavedMatch(userId: String) {
        context.dataStore.edit { prefs ->
            val set = (prefs[Keys.SAVED_MATCHES] ?: setOf("demo_ananya", "demo_meera", "demo_zoya")).toMutableSet()
            if (userId in set) set.remove(userId) else set.add(userId)
            prefs[Keys.SAVED_MATCHES] = set
        }
    }

    suspend fun setBankAccountLast4(last4: String) {
        val clean = last4.filter(Char::isDigit).takeLast(4).ifBlank { "4821" }
        context.dataStore.edit { it[Keys.BANK_LAST4] = clean }
    }

    suspend fun setVerifiedPhoneNumber(phone: String) {
        context.dataStore.edit { it[Keys.VERIFIED_PHONE] = phone.trim().take(20) }
    }

    suspend fun setCloseFriendIds(ids: Set<String>) {
        context.dataStore.edit { it[Keys.CLOSE_FRIENDS] = ids }
    }

    suspend fun updateBackupSettings(
        e2eEnabled: Boolean? = null,
        frequency: String? = null,
        wifiOnly: Boolean? = null,
        includeVideos: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            e2eEnabled?.let { prefs[Keys.BACKUP_E2E] = it }
            frequency?.let { prefs[Keys.BACKUP_FREQ] = it }
            wifiOnly?.let { prefs[Keys.BACKUP_WIFI_ONLY] = it }
            includeVideos?.let { prefs[Keys.BACKUP_VIDEOS] = it }
        }
    }

    suspend fun recordBackupCompleted(label: String, sizeMb: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_BACKUP_LABEL] = label
            prefs[Keys.BACKUP_SIZE_MB] = sizeMb.coerceAtLeast(12)
        }
    }

    suspend fun claimReferralCode(code: String): Boolean {
        val clean = code.trim().uppercase()
        if (clean.length < 4) return false
        var added = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CLAIMED_REFERRALS] ?: emptySet()
            if (clean !in current) {
                prefs[Keys.CLAIMED_REFERRALS] = current + clean
                val count = prefs[Keys.INVITE_JOINED_COUNT] ?: 4
                val earned = prefs[Keys.REFERRAL_EARNED_INR] ?: 400
                prefs[Keys.INVITE_JOINED_COUNT] = count + 1
                prefs[Keys.REFERRAL_EARNED_INR] = earned + 100
                val bal = prefs[Keys.WALLET_ADJ] ?: 2450
                prefs[Keys.WALLET_ADJ] = bal + 100
                val entries = (prefs[Keys.WALLET_ENTRIES] ?: emptySet()).toMutableSet()
                entries += "${System.currentTimeMillis()}|Referral Bonus ($clean)|Today • Invite Reward|100|CREDIT|Credited"
                prefs[Keys.WALLET_ENTRIES] = entries.take(50).toSet()
                added = true
            }
        }
        return added
    }

    suspend fun saveAvailabilitySchedule(dates: Set<String>, slots: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HOST_AVAIL_DATES] = dates
            prefs[Keys.HOST_AVAIL_SLOTS] = slots
        }
    }

    suspend fun saveLanguageRegion(languageCode: String, regionName: String, currencyLabel: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = languageCode
            prefs[Keys.REGION_NAME] = regionName
            prefs[Keys.CURRENCY_LABEL] = currencyLabel
        }
    }

    suspend fun clearStorageCache() {
        context.dataStore.edit { it[Keys.STORAGE_CACHE_MB] = 0 }
    }

    suspend fun updateStorageSetting(
        mediaUploadQuality: String? = null,
        autoDownloadMobile: Boolean? = null,
        autoDownloadWifi: Boolean? = null,
        lessDataForCalls: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            mediaUploadQuality?.let { prefs[Keys.MEDIA_UPLOAD_QUALITY] = it }
            autoDownloadMobile?.let { prefs[Keys.AUTO_DL_MOBILE] = it }
            autoDownloadWifi?.let { prefs[Keys.AUTO_DL_WIFI] = it }
            lessDataForCalls?.let { prefs[Keys.LESS_DATA_CALLS] = it }
        }
    }

    suspend fun resetNetworkStats() {
        context.dataStore.edit { it[Keys.NETWORK_USAGE_MB] = 0 }
    }

    suspend fun saveStatusPrivacy(
        mode: String,
        excludedIds: Set<String>,
        onlyIds: Set<String>,
        allowReplies: Boolean,
        screenshotProtection: Boolean,
        mutedIds: Set<String>
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STATUS_PRIVACY_MODE] = mode
            prefs[Keys.STATUS_EXCLUDED_IDS] = excludedIds
            prefs[Keys.STATUS_ONLY_IDS] = onlyIds
            prefs[Keys.STATUS_ALLOW_REPLIES] = allowReplies
            prefs[Keys.STATUS_SCREENSHOT_PROT] = screenshotProtection
            prefs[Keys.MUTED_STATUS_IDS] = mutedIds
        }
    }

    suspend fun markAgreementSigned(agreementId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SIGNED_AGREEMENT_IDS] ?: emptySet()
            prefs[Keys.SIGNED_AGREEMENT_IDS] = current + agreementId
        }
    }

    suspend fun saveListingDraft(
        title: String,
        category: String,
        price: String,
        billing: String,
        location: String,
        desc: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRAFT_LISTING_TITLE] = title
            prefs[Keys.DRAFT_LISTING_CATEGORY] = category
            prefs[Keys.DRAFT_LISTING_PRICE] = price
            prefs[Keys.DRAFT_LISTING_BILLING] = billing
            prefs[Keys.DRAFT_LISTING_LOCATION] = location
            prefs[Keys.DRAFT_LISTING_DESC] = desc
        }
    }

    suspend fun clearListingDraft() {
        saveListingDraft("", "Home & Rooms", "", "Per Month", "", "")
    }

    suspend fun setAppliedCouponCode(code: String) {
        context.dataStore.edit { it[Keys.APPLIED_COUPON] = code.trim().uppercase() }
    }

    suspend fun saveTrustedContacts(entries: Set<String>) {
        context.dataStore.edit { it[Keys.TRUSTED_CONTACTS] = entries }
    }

    suspend fun setAccountDeactivated(deactivated: Boolean) {
        context.dataStore.edit { it[Keys.ACCOUNT_DEACTIVATED] = deactivated }
    }

    suspend fun saveBookingSession(state: BookingSessionState) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.BOOKING_SESSIONS] ?: emptySet())
                .filterNot { it.startsWith("${state.bookingId}|") }
                .toSet()
            prefs[Keys.BOOKING_SESSIONS] = current + state.serialize()
        }
    }

    suspend fun saveBookingSoundConfig(config: BookingSoundConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BOOKING_SOUND_NEW] = config.newBookingAlert
            prefs[Keys.BOOKING_SOUND_WARN5] = config.warningChime5Min
            prefs[Keys.BOOKING_SOUND_END] = config.endSessionRingtone
            prefs[Keys.BOOKING_CUSTOM_URI] = config.customRingtoneUri
            prefs[Keys.BOOKING_CUSTOM_NAME] = config.customRingtoneName
            prefs[Keys.BOOKING_ALARM_VOL] = config.alarmVolumePercent.coerceIn(10, 100)
            prefs[Keys.BOOKING_OVERRIDE_SILENT] = config.overrideSilentAndVibrate
        }
    }

    suspend fun toggleWaitlistSlotKey(slotKey: String): Boolean {
        var added = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WAITLIST_SLOT_KEYS] ?: emptySet()
            if (slotKey in current) {
                prefs[Keys.WAITLIST_SLOT_KEYS] = current - slotKey
                added = false
            } else {
                prefs[Keys.WAITLIST_SLOT_KEYS] = current + slotKey
                added = true
            }
        }
        return added
    }

    suspend fun setSellerIsLive(isLive: Boolean) {
        context.dataStore.edit { it[Keys.SELLER_IS_LIVE] = isLive }
    }

    suspend fun saveListerApplicationRaw(raw: String) {
        context.dataStore.edit { it[Keys.LISTER_APPLICATION_RAW] = raw }
    }

    suspend fun setAgeVerified18Plus(verified: Boolean) {
        context.dataStore.edit { it[Keys.AGE_VERIFIED_18_PLUS] = verified }
    }

    suspend fun setSafetyAgreementAccepted(accepted: Boolean) {
        context.dataStore.edit { it[Keys.SAFETY_AGREEMENT_ACCEPTED] = accepted }
    }

    suspend fun setPrivacySummaryAccepted(accepted: Boolean) {
        context.dataStore.edit { it[Keys.PRIVACY_SUMMARY_ACCEPTED] = accepted }
    }

    suspend fun setSafetyOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.SAFETY_ONBOARDING_DONE] = completed }
    }

    suspend fun setPlatformBookingsLive(isLive: Boolean) {
        context.dataStore.edit { it[Keys.PLATFORM_BOOKINGS_LIVE] = isLive }
    }

    suspend fun saveAdminUsersOverrideRaw(raw: String) {
        context.dataStore.edit { it[Keys.ADMIN_USERS_OVERRIDE] = raw }
    }

    suspend fun saveAdminQueueOverrideRaw(raw: String) {
        context.dataStore.edit { it[Keys.ADMIN_QUEUE_OVERRIDE] = raw }
    }
}
