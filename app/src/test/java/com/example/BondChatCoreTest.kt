package com.example

import com.example.core.FirestoreMediaProtocol
import com.example.core.formatDurationMmSs
import com.example.ui.screens.ChatPollData
import com.example.ui.screens.PremiumPricing
import com.example.ui.screens.encodePollMessage
import com.example.ui.screens.parsePollMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BondChatCoreTest {

    @Test
    fun firestoreMediaProtocol_buildAndParseRoundTrip() {
        val uri = FirestoreMediaProtocol.buildUri("chat_123", "voice_456")
        assertEquals("firestore_media://chat_123/voice_456", uri)

        val parsed = FirestoreMediaProtocol.parseUri(uri)
        assertNotNull(parsed)
        assertEquals("chat_123", parsed?.chatId)
        assertEquals("voice_456", parsed?.mediaId)
    }

    @Test
    fun firestoreMediaProtocol_sanitizesSpecialCharactersAndBlankChatId() {
        val sanitized = FirestoreMediaProtocol.buildUri("a/b:c d", "m.1?2")
        assertEquals("firestore_media://a_b_c_d/m_1_2", sanitized)

        val blankChat = FirestoreMediaProtocol.buildUri("   ", "m1")
        assertEquals("firestore_media://general/m1", blankChat)
    }

    @Test
    fun firestoreMediaProtocol_rejectsInvalidUris() {
        assertNull(FirestoreMediaProtocol.parseUri("https://example.com/audio.m4a"))
        assertNull(FirestoreMediaProtocol.parseUri("firestore_media://only_one_part"))
        assertNull(FirestoreMediaProtocol.parseUri("firestore_media://chat/extra/segment"))
        assertNull(FirestoreMediaProtocol.parseUri("firestore_media:///missing_chat"))
        assertNull(FirestoreMediaProtocol.parseUri(""))
    }

    @Test
    fun formatDurationMmSs_handlesStandardAndBoundaryValues() {
        assertEquals("0:00", formatDurationMmSs(0))
        assertEquals("0:09", formatDurationMmSs(9_000))
        assertEquals("1:05", formatDurationMmSs(65_000))
        assertEquals("10:00", formatDurationMmSs(600_000))
        assertEquals("0:00", formatDurationMmSs(-5_000))
    }

    @Test
    fun pollMessage_encodeAndParseRoundTrip() {
        val poll = ChatPollData(
            question = "Saturday meetup spot?",
            creatorName = "Ananya|Host",
            options = listOf("Cafe", "Rooftop|View", "Park"),
            endsInLabel = "Ends in 2h"
        )
        val encoded = encodePollMessage(poll)
        assertTrue(encoded.length <= 190)

        val decoded = parsePollMessage(poll.question, encoded, "Fallback")
        assertEquals("Saturday meetup spot?", decoded.question)
        assertEquals("Ananya Host", decoded.creatorName)
        assertEquals("Ends in 2h", decoded.endsInLabel)
        assertEquals(listOf("Cafe", "Rooftop View", "Park"), decoded.options)
    }

    @Test
    fun pollMessage_capsEncodedLengthAt190Characters() {
        val longPoll = ChatPollData(
            question = "Long poll",
            creatorName = "Creator With A Very Long Display Name",
            options = List(6) { idx -> "Option $idx " + "x".repeat(50) },
            endsInLabel = "Ends in 24h"
        )
        val encoded = encodePollMessage(longPoll)
        assertTrue("Encoded length ${encoded.length} exceeded 190", encoded.length <= 190)
    }

    @Test
    fun premiumPricing_couponsAndDiscountsCalculateAccurately() {
        assertTrue(PremiumPricing.isKnownCoupon("BOND50"))
        assertTrue(PremiumPricing.isKnownCoupon(" first30 "))
        assertTrue(PremiumPricing.isKnownCoupon("welcome100"))
        assertTrue(PremiumPricing.isKnownCoupon("VIP200"))
        assertFalse(PremiumPricing.isKnownCoupon("INVALID"))
        assertFalse(PremiumPricing.isKnownCoupon(""))

        assertEquals(500, PremiumPricing.calculateDiscountInr(1000, "BOND50"))
        assertEquals(500, PremiumPricing.finalPriceInr(1000, "BOND50"))

        assertEquals(300, PremiumPricing.calculateDiscountInr(1000, " first30 "))
        assertEquals(700, PremiumPricing.finalPriceInr(1000, "FIRST30"))

        assertEquals(100, PremiumPricing.calculateDiscountInr(1000, "WELCOME100"))
        assertEquals(900, PremiumPricing.finalPriceInr(1000, "WELCOME100"))

        assertEquals(200, PremiumPricing.calculateDiscountInr(1000, "VIP200"))
        assertEquals(800, PremiumPricing.finalPriceInr(1000, "VIP200"))

        // Flat discounts never drop price below ₹1
        assertEquals(49, PremiumPricing.calculateDiscountInr(50, "VIP200"))
        assertEquals(1, PremiumPricing.finalPriceInr(50, "VIP200"))

        // Unknown/blank coupons apply zero discount
        assertEquals(0, PremiumPricing.calculateDiscountInr(1000, "NOPE"))
        assertEquals(1000, PremiumPricing.finalPriceInr(1000, ""))

        // Verify plan cycle totals
        assertEquals(199, PremiumPricing.plusPlans[0].cycleTotalInr)
        assertEquals(894, PremiumPricing.plusPlans[1].cycleTotalInr)
        assertEquals(1188, PremiumPricing.plusPlans[2].cycleTotalInr)
        assertEquals(399, PremiumPricing.elitePlans[0].cycleTotalInr)
        assertEquals(1794, PremiumPricing.elitePlans[1].cycleTotalInr)
        assertEquals(2388, PremiumPricing.elitePlans[2].cycleTotalInr)
    }

    @Test
    fun bookingRefundCalculator_computesFeeAndRefundSafely() {
        val standard = com.example.ui.screens.BookingRefundCalculator.calculate(1047, feePercent = 5)
        assertEquals(1047, standard.totalPaidInr)
        assertEquals(52, standard.cancellationFeeInr)
        assertEquals(995, standard.estimatedRefundInr)

        val zero = com.example.ui.screens.BookingRefundCalculator.calculate(0, feePercent = 5)
        assertEquals(0, zero.cancellationFeeInr)
        assertEquals(0, zero.estimatedRefundInr)

        val negative = com.example.ui.screens.BookingRefundCalculator.calculate(-200, feePercent = 10)
        assertEquals(0, negative.totalPaidInr)
        assertEquals(0, negative.estimatedRefundInr)

        assertEquals(3, com.example.ui.screens.BoostPlanCatalog.plans.size)
        assertEquals(199, com.example.ui.screens.BoostPlanCatalog.plans[1].priceInr)
    }

    @Test
    fun safetyCheckInFormatter_formatsCountdownAndClampsProgress() {
        assertEquals("01:42:18", com.example.ui.screens.SafetyCheckInFormatter.formatHms(6138))
        assertEquals("00:00:00", com.example.ui.screens.SafetyCheckInFormatter.formatHms(0))
        assertEquals("00:00:00", com.example.ui.screens.SafetyCheckInFormatter.formatHms(-15))
        assertEquals(0.5f, com.example.ui.screens.SafetyCheckInFormatter.progressFraction(30, 60), 0.001f)
        assertEquals(1f, com.example.ui.screens.SafetyCheckInFormatter.progressFraction(120, 60), 0.001f)
        assertEquals(0f, com.example.ui.screens.SafetyCheckInFormatter.progressFraction(10, 0), 0.001f)
    }

    @Test
    fun referralRewardsCalculator_computesTotalsAndClaimsCorrectly() {
        val sample = listOf(
            com.example.ui.screens.ReferralFriendRow("1", "A", "ok", 200, com.example.ui.screens.ReferralInviteStatus.CREDITED),
            com.example.ui.screens.ReferralFriendRow("2", "B", "kyc", 200, com.example.ui.screens.ReferralInviteStatus.CLAIMABLE),
            com.example.ui.screens.ReferralFriendRow("3", "C", "sent", 200, com.example.ui.screens.ReferralInviteStatus.PENDING)
        )
        val before = com.example.ui.screens.ReferralRewardsCalculator.computeTotals(sample)
        assertEquals(200, before.totalEarnedInr)
        assertEquals(400, before.pendingInr)
        assertEquals(1, before.claimedCount)
        assertEquals(2, before.successfulInvites)

        val afterClaim = com.example.ui.screens.ReferralRewardsCalculator.claimFriend(sample, "2")
        val after = com.example.ui.screens.ReferralRewardsCalculator.computeTotals(afterClaim)
        assertEquals(400, after.totalEarnedInr)
        assertEquals(200, after.pendingInr)
        assertEquals(2, after.claimedCount)
    }

    @Test
    fun messageTimerAndBadgeProgress_handleEdgeCases() {
        assertEquals(
            com.example.ui.screens.MessageTimerOption.HOURS_24,
            com.example.ui.screens.MessageTimerOption.fromKey("24h")
        )
        assertEquals(
            com.example.ui.screens.MessageTimerOption.OFF,
            com.example.ui.screens.MessageTimerOption.fromKey("unknown")
        )
        assertEquals(0.72f, com.example.ui.screens.BadgeProgressCalculator.fraction(18, 25), 0.001f)
        assertEquals(0f, com.example.ui.screens.BadgeProgressCalculator.fraction(5, 0), 0.001f)
        assertEquals(1f, com.example.ui.screens.BadgeProgressCalculator.fraction(30, 25), 0.001f)
    }

    @Test
    fun locationHelper_formatsBookingSummaryAndLiveLocationMessage() {
        val bookingText = com.example.core.LocationHelper.formatBookingChatDetails(
            bookingId = "booking_123456789",
            listingTitle = "Weekend Coffee Partner",
            sellerName = "Ananya",
            buyerName = "Rohan",
            city = "Mumbai",
            dateLabel = "Sat, 6 PM",
            hours = 2,
            totalInr = 1598,
            advancePaidInr = 499,
            paymentMethod = "UPI",
            paymentRef = "UPI_123456",
            status = "CONFIRMED"
        )
        assertTrue(bookingText.contains("BOOKING CONFIRMED"))
        assertTrue(bookingText.contains("Weekend Coffee Partner"))
        assertTrue(bookingText.contains("Sat, 6 PM"))
        assertTrue(bookingText.contains("Mumbai"))
        assertTrue(bookingText.contains("₹1598"))
        assertTrue(bookingText.contains("CONFIRMED"))

        val snap = com.example.core.LiveLocationSnapshot(
            latitude = 19.0607,
            longitude = 72.8362,
            city = "Mumbai",
            addressLabel = "Bandra West, Mumbai"
        )
        val locMsg = com.example.core.LocationHelper.formatLocationShareMessage(snap, "Meetup Pin")
        assertTrue(locMsg.contains("Meetup Pin"))
        assertTrue(locMsg.contains("Bandra West, Mumbai"))
        assertTrue(locMsg.contains("https://maps.google.com/?q=19.0607,72.8362"))
    }

    @Test
    fun bookingSessionEngine_otpSlotLockAndCsvWorkProperly() {
        val pin = "4829"
        val refWithPin = com.example.core.BookingSessionEngine.embedPinInPaymentRef("UPI_123456_bond", pin)
        assertTrue(refWithPin.contains("PIN4829"))

        val booking = com.example.data.model.CompanionBooking(
            id = "booking_9024",
            listingTitle = "Weekend Coffee Partner",
            sellerId = "seller_1",
            sellerName = "Nisha",
            buyerId = "buyer_1",
            buyerName = "Rohan",
            dateLabel = "Today, 5:30 PM – 7:30 PM",
            hours = 2,
            totalInr = 998,
            advancePaidInr = 299,
            paymentRef = refWithPin
        )
        assertEquals("4829", com.example.core.BookingSessionEngine.extractPinFromBooking(booking))
        assertTrue(com.example.core.BookingSessionEngine.verifyPin("4829", "4829"))
        assertFalse(com.example.core.BookingSessionEngine.verifyPin("4829", "9999"))
        assertEquals("01:28:45", com.example.core.BookingSessionEngine.formatCountdown((1 * 3600 + 28 * 60 + 45) * 1000L))

        val original = com.example.core.BookingSessionState(
            bookingId = booking.id,
            startPin = "4829",
            phase = com.example.core.BookingPhase.ACTIVE,
            startedAtMs = 1000L,
            endsAtMs = 7201000L,
            durationMinutes = 120,
            extendedMinutes = 30,
            waitlistCount = 3,
            refundInr = 998,
            otpVerified = true,
            cancelledByName = "Rohan"
        )
        val restored = com.example.core.BookingSessionState.deserialize(original.serialize())
        assertNotNull(restored)
        assertEquals(original.bookingId, restored?.bookingId)
        assertEquals(original.startPin, restored?.startPin)
        assertEquals(com.example.core.BookingPhase.ACTIVE, restored?.phase)
        assertEquals(30, restored?.extendedMinutes)
        assertEquals(true, restored?.otpVerified)

        val csv = com.example.core.BookingSessionEngine.formatBookingLogCsv(listOf(booking), mapOf(booking.id to original))
        assertTrue(csv.contains("Booking ID"))
        assertTrue(csv.contains("Nisha"))
        assertTrue(csv.contains("Rohan"))
        assertTrue(csv.contains("4829"))
    }

    @Test
    fun listerApplicationRecord_serializeVerifiedAndToListingWork() {
        val original = com.example.ui.screens.ListerApplicationRecord(
            id = "LST-204",
            applicantUid = "uid_suman",
            fullName = "Suman Roy",
            category = "1BHK Homes",
            serviceTitle = "1BHK Home • Krishnanagar, Agartala",
            city = "Agartala",
            rateInr = 12500,
            rateUnit = "month",
            aadhaarUploaded = true,
            selfieVerified = true,
            proofUploaded = true,
            upiId = "suman@upi",
            status = com.example.ui.screens.ListerApprovalStatus.PENDING
        )
        assertEquals(4, original.verifiedCount())

        val restored = com.example.ui.screens.ListerApplicationRecord.deserialize(original.serialize())
        assertNotNull(restored)
        assertEquals("LST-204", restored?.id)
        assertEquals("Suman Roy", restored?.fullName)
        assertEquals("1BHK Homes", restored?.category)
        assertEquals(12500, restored?.rateInr)
        assertEquals(true, restored?.aadhaarUploaded)
        assertEquals(true, restored?.selfieVerified)
        assertEquals("suman@upi", restored?.upiId)
        assertEquals(com.example.ui.screens.ListerApprovalStatus.PENDING, restored?.status)

        val listing = original.copy(status = com.example.ui.screens.ListerApprovalStatus.APPROVED)
            .toCompanionListing(sellerId = "uid_suman", isPlusVerified = true)
        assertEquals("uid_suman", listing.sellerId)
        assertEquals("Suman Roy", listing.sellerName)
        assertEquals(200, listing.hourlyRateInr)
        assertEquals(12500, listing.dailyRateInr)
        assertEquals(true, listing.verified)
        assertEquals(true, listing.active)
    }

    @Test
    fun bondSafetyAdminEngine_ageGateUsersAndQueueWorkProperly() {
        val now = java.util.Calendar.getInstance().apply {
            clear()
            set(2026, java.util.Calendar.DECEMBER, 23)
        }
        assertEquals(25, com.example.core.BondSafetyAdminEngine.calculateAgeYears(14, 8, 2001, now))
        assertTrue(com.example.core.BondSafetyAdminEngine.isAdult18Plus(14, 8, 2001, now))
        assertFalse(com.example.core.BondSafetyAdminEngine.isAdult18Plus(14, 8, 2012, now))
        assertEquals(null, com.example.core.BondSafetyAdminEngine.calculateAgeYears(32, 2, 2000, now))

        val rawUsers = com.example.core.BondSafetyAdminEngine.encodeStatusMap(
            mapOf("u_3" to "BANNED", "u_442" to "ACTIVE")
        )
        val users = com.example.core.BondSafetyAdminEngine.applyUserStatusOverrides(
            com.example.core.BondSafetyAdminEngine.defaultManagedUsers(),
            rawUsers
        )
        assertEquals(com.example.core.AdminUserStatus.BANNED, users.first { it.id == "u_3" }.status)
        assertEquals(com.example.core.AdminUserStatus.ACTIVE, users.first { it.id == "u_442" }.status)

        val rawQueue = com.example.core.BondSafetyAdminEngine.encodeStatusMap(
            mapOf("LST-204" to "APPROVED", "LST-206" to "REJECTED")
        )
        val queue = com.example.core.BondSafetyAdminEngine.applyQueueStatusOverrides(
            com.example.core.BondSafetyAdminEngine.defaultListerQueue(),
            rawQueue
        )
        assertEquals(com.example.core.QueueItemStatus.APPROVED, queue.first { it.id == "LST-204" }.status)
        assertEquals(com.example.core.QueueItemStatus.REJECTED, queue.first { it.id == "LST-206" }.status)
    }
}
