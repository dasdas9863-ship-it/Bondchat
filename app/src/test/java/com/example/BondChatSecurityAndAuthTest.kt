package com.example

import com.example.core.MediaUploadPolicy
import com.example.data.model.ChatMessage
import com.example.data.repository.AuthValidation
import com.example.data.repository.friendlyAuthError
import com.example.ui.screens.MESSAGE_EDIT_WINDOW_MS
import com.example.ui.screens.isMessageEditable
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuthException
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BondChatSecurityAndAuthTest {

    // ---- AuthValidation ----

    @Test
    fun emailValidation_acceptsValidAndRejectsInvalid() {
        assertTrue(AuthValidation.isValidEmail("user@example.com"))
        assertTrue(AuthValidation.isValidEmail("  first.last+tag@domain.co.in  "))
        assertFalse(AuthValidation.isValidEmail(""))
        assertFalse(AuthValidation.isValidEmail("not-an-email"))
        assertFalse(AuthValidation.isValidEmail("missing@tld"))
        assertFalse(AuthValidation.isValidEmail("@example.com"))
    }

    @Test
    fun signInValidation_requiresValidEmailAndPassword() {
        assertNull(AuthValidation.validateSignIn("alex@bondchat.app", "secret12"))
        assertNotNull(AuthValidation.validateSignIn("invalid", "secret12"))
        assertNotNull(AuthValidation.validateSignIn("alex@bondchat.app", ""))
    }

    @Test
    fun signUpValidation_enforcesNameEmailLengthAndConfirmMatch() {
        assertNull(AuthValidation.validateSignUp("Ananya", "ananya@example.com", "Strong#12", "Strong#12"))
        assertNotNull(AuthValidation.validateSignUp("A", "ananya@example.com", "Strong#12", "Strong#12"))
        assertNotNull(AuthValidation.validateSignUp("Ananya", "bad-email", "Strong#12", "Strong#12"))
        assertNotNull(AuthValidation.validateSignUp("Ananya", "ananya@example.com", "12345", "12345"))
        val mismatch = AuthValidation.validateSignUp("Ananya", "ananya@example.com", "Strong#12", "Different#12")
        assertNotNull(mismatch)
        assertTrue(mismatch!!.contains("do not match", ignoreCase = true))
    }

    @Test
    fun passwordStrength_scoresExpectedBuckets() {
        assertEquals("", AuthValidation.passwordStrengthLabel(""))
        assertTrue(AuthValidation.passwordStrengthLabel("abc").contains("Too short"))
        assertEquals("Weak", AuthValidation.passwordStrengthLabel("abcdef"))
        assertEquals("Good", AuthValidation.passwordStrengthLabel("Abcdef12"))
        assertEquals("Strong", AuthValidation.passwordStrengthLabel("StrongPass#2026"))
    }

    @Test
    fun resetPasswordValidation_checksEmailFormat() {
        assertNull(AuthValidation.validatePasswordReset("recover@example.com"))
        assertNotNull(AuthValidation.validatePasswordReset("bad"))
    }

    // ---- friendlyAuthError ----

    @Test
    fun friendlyAuthError_masksRawAppCheckInvalidToken() {
        val appCheckErr = FirebaseException(
            "An internal error has occurred. [ Firebase App Check token is invalid. ]"
        )
        val msg = friendlyAuthError(appCheckErr, "Fallback")
        assertFalse("Should not leak raw Firebase internal bracket", msg.contains("[ Firebase App Check"))
        assertTrue("Should give clear App Check guidance", msg.contains("App Check", ignoreCase = true))
    }

    @Test
    fun friendlyAuthError_masksAuthExceptionAppCheckInternalError() {
        val err = FirebaseAuthException(
            "ERROR_INTERNAL_ERROR",
            "An internal error has occurred. [ Firebase App Check token is invalid. ]"
        )
        val msg = friendlyAuthError(err, "Fallback")
        assertFalse(msg.contains("An internal error has occurred"))
        assertTrue(msg.contains("Security verification failed", ignoreCase = true))
    }

    @Test
    fun friendlyAuthError_mapsNetworkAndTooManyRequests() {
        val netMsg = friendlyAuthError(FirebaseNetworkException("timeout"), "Fallback")
        assertTrue(netMsg.contains("Network error", ignoreCase = true))

        val rateMsg = friendlyAuthError(FirebaseTooManyRequestsException("blocked"), "Fallback")
        assertTrue(rateMsg.contains("Too many attempts", ignoreCase = true))
    }

    @Test
    fun friendlyAuthError_mapsCommonAuthErrorCodes() {
        assertTrue(
            friendlyAuthError(FirebaseAuthException("ERROR_INVALID_LOGIN_CREDENTIALS", "raw"), "fb")
                .contains("Incorrect email or password", ignoreCase = true)
        )
        assertTrue(
            friendlyAuthError(FirebaseAuthException("ERROR_EMAIL_ALREADY_IN_USE", "raw"), "fb")
                .contains("already exists", ignoreCase = true)
        )
        assertTrue(
            friendlyAuthError(FirebaseAuthException("ERROR_USER_DISABLED", "raw"), "fb")
                .contains("disabled", ignoreCase = true)
        )
        assertTrue(
            friendlyAuthError(FirebaseAuthException("ERROR_OPERATION_NOT_ALLOWED", "raw"), "fb")
                .contains("Firebase Console", ignoreCase = true)
        )
        assertTrue(
            friendlyAuthError(FirebaseAuthException("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", "raw"), "fb")
                .contains("different sign-in method", ignoreCase = true)
        )
    }

    // ---- MediaUploadPolicy ----

    @Test
    fun mediaUploadPolicy_allowsSafeFormats() {
        assertNull(MediaUploadPolicy.validate("jpg", "image/jpeg", 512_000L, "IMAGE"))
        assertNull(MediaUploadPolicy.validate("png", "image/png", 1_000_000L, "IMAGE"))
        assertNull(MediaUploadPolicy.validate("mp4", "video/mp4", 5_000_000L, "VIDEO"))
        assertNull(MediaUploadPolicy.validate("m4a", "audio/mp4", 1_500_000L, "AUDIO"))
        assertNull(MediaUploadPolicy.validate("pdf", "application/pdf", 2_000_000L, "DOCUMENT"))
        assertNull(MediaUploadPolicy.validate("txt", "text/plain", 4_096L, "DOCUMENT"))
    }

    @Test
    fun mediaUploadPolicy_blocksExecutablesSvgAndOversizedFiles() {
        val blocked = listOf(
            "apk" to "application/vnd.android.package-archive",
            "exe" to "application/x-msdownload",
            "dex" to "application/octet-stream",
            "sh" to "text/x-shellscript",
            "js" to "application/javascript",
            "jar" to "application/java-archive",
            "so" to "application/octet-stream",
            "bin" to "application/octet-stream",
            "svg" to "image/svg+xml"
        )
        for ((ext, mime) in blocked) {
            assertFalse("Extension .$ext must be blocked", MediaUploadPolicy.isAllowedExtension(ext))
            assertNotNull("Validate must reject .$ext ($mime)", MediaUploadPolicy.validate(ext, mime, 1024L, "DOCUMENT"))
        }

        // Empty file rejected
        assertNotNull(MediaUploadPolicy.validate("jpg", "image/jpeg", 0L, "IMAGE"))

        // Oversized audio (> 10 MB) rejected
        assertNotNull(MediaUploadPolicy.validate("m4a", "audio/mp4", MediaUploadPolicy.MAX_AUDIO_BYTES + 1L, "AUDIO"))

        // Oversized image/video/doc (> 25 MB) rejected
        assertNotNull(MediaUploadPolicy.validate("mp4", "video/mp4", MediaUploadPolicy.MAX_STORAGE_BYTES + 1L, "VIDEO"))
    }

    // ---- isMessageEditable ----

    @Test
    fun isMessageEditable_enforcesSenderTypeDeletionAndWindow() {
        val nowMs = 1_750_000_000_000L
        val freshTs = Timestamp(Date(nowMs - 60_000L))
        val expiredTs = Timestamp(Date(nowMs - MESSAGE_EDIT_WINDOW_MS - 1_000L))

        val ownFresh = ChatMessage(
            id = "m1",
            senderId = "me",
            text = "Hello",
            mediaType = "TEXT",
            deletedForEveryone = false,
            createdAt = freshTs
        )
        assertTrue(isMessageEditable(ownFresh, "me", nowMs))

        val ownPending = ownFresh.copy(id = "m2", createdAt = null)
        assertTrue("Pending optimistic message with null timestamp should be editable", isMessageEditable(ownPending, "me", nowMs))

        val ownExpired = ownFresh.copy(id = "m3", createdAt = expiredTs)
        assertFalse("Messages older than 15 minutes must not be editable", isMessageEditable(ownExpired, "me", nowMs))

        val peerMsg = ownFresh.copy(id = "m4", senderId = "other")
        assertFalse("Peer messages must not be editable", isMessageEditable(peerMsg, "me", nowMs))

        val deletedMsg = ownFresh.copy(id = "m5", deletedForEveryone = true)
        assertFalse("Deleted messages must not be editable", isMessageEditable(deletedMsg, "me", nowMs))

        val imageMsg = ownFresh.copy(id = "m6", mediaType = "IMAGE")
        assertFalse("Non-text media messages must not be editable", isMessageEditable(imageMsg, "me", nowMs))
    }
}
