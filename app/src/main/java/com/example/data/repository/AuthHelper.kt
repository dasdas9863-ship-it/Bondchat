package com.example.data.repository

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "Auth"

object AuthValidation {
    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$"
    )

    fun isValidEmail(email: String): Boolean {
        val clean = email.trim()
        return clean.isNotEmpty() && clean.length <= 254 && EMAIL_REGEX.matches(clean)
    }

    fun passwordStrengthLabel(password: String): String {
        if (password.isEmpty()) return ""
        var score = 0
        if (password.length >= 6) score++
        if (password.length >= 10) score++
        if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return when {
            password.length < 6 -> "Too short (min 6 chars)"
            score <= 2 -> "Weak"
            score <= 3 -> "Good"
            else -> "Strong"
        }
    }

    fun validateSignIn(email: String, password: String): String? {
        if (!isValidEmail(email)) return "Please enter a valid email address."
        if (password.isEmpty()) return "Please enter your password."
        return null
    }

    fun validateSignUp(
        displayName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? {
        val cleanName = displayName.trim()
        if (cleanName.length < 2) return "Please enter your full name (at least 2 characters)."
        if (!isValidEmail(email)) return "Please enter a valid email address."
        if (password.length < 6) return "Password must be at least 6 characters."
        if (confirmPassword != password) return "Passwords do not match. Please re-enter carefully."
        return null
    }

    fun validatePasswordReset(email: String): String? {
        if (!isValidEmail(email)) return "Enter the email address associated with your account."
        return null
    }
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

internal fun friendlyAuthError(error: Exception, fallback: String): String {
    val rawMessage = error.message.orEmpty()
    val rawLocalized = error.localizedMessage.orEmpty()
    val combined = "$rawMessage $rawLocalized"

    // Check App Check failures first — Firebase often wraps them as ERROR_INTERNAL_ERROR
    // or plain FirebaseException with "[ Firebase App Check token is invalid. ]".
    if (
        combined.contains("App Check", ignoreCase = true) ||
        combined.contains("appcheck", ignoreCase = true) ||
        combined.contains("attestation", ignoreCase = true) ||
        combined.contains("recaptcha", ignoreCase = true)
    ) {
        return "Security verification failed (App Check). Please check your internet connection, update the app, or verify App Check setup in Firebase Console."
    }

    if (error is FirebaseNetworkException) {
        return "Network error. Check your internet connection and try again."
    }

    if (error is FirebaseTooManyRequestsException) {
        return "Too many attempts. Please wait a moment and try again."
    }

    if (error is FirebaseAuthException) {
        return when (error.errorCode) {
            "ERROR_APP_CHECK_TOKEN_EXPIRED", "ERROR_INVALID_APP_CHECK_TOKEN" ->
                "Security verification expired. Please restart BondChat and try again."
            "ERROR_OPERATION_NOT_ALLOWED" ->
                "Email/Password sign-in isn't enabled in Firebase Console yet. Use Continue with Google, or enable Email/Password under Authentication → Sign-in method."
            "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
                "An account already exists with this email using a different sign-in method (such as Google or Apple). Sign in with that method instead."
            "ERROR_MISSING_EMAIL" ->
                "Please enter your email address."
            "ERROR_USER_TOKEN_EXPIRED", "ERROR_REQUIRES_RECENT_LOGIN" ->
                "Your session expired. Please sign in again to continue."
            "ERROR_NETWORK_REQUEST_FAILED" ->
                "Network error. Check your internet connection and try again."
            "ERROR_USER_DISABLED" ->
                "This account has been disabled."
            "ERROR_INVALID_EMAIL" ->
                "Please enter a valid email address."
            "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL", "ERROR_INVALID_LOGIN_CREDENTIALS" ->
                "Incorrect email or password. Please check and try again."
            "ERROR_USER_NOT_FOUND" ->
                "No account found with this email. Switch to Create Account."
            "ERROR_EMAIL_ALREADY_IN_USE" ->
                "An account already exists with this email. Please sign in instead."
            "ERROR_WEAK_PASSWORD" ->
                "Choose a stronger password (at least 6 characters)."
            "ERROR_TOO_MANY_REQUESTS" ->
                "Too many attempts. Please wait a moment and try again."
            "ERROR_INTERNAL_ERROR" ->
                "Authentication service returned an unexpected error. Please try again in a moment."
            else -> fallback
        }
    }

    if (combined.contains("network", ignoreCase = true) ||
        combined.contains("timeout", ignoreCase = true) ||
        combined.contains("unable to resolve host", ignoreCase = true)
    ) {
        return "Network error. Check your internet connection and try again."
    }

    return fallback
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type received.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(friendlyAuthError(e, "Google sign-in failed"))
        }
    }
}

fun onAppleSignInClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Apple Sign-In without an Activity context")
        return
    }
    val provider = OAuthProvider.newBuilder("apple.com").apply {
        scopes = listOf("email", "name")
    }.build()

    val auth = Firebase.auth
    val pending = auth.pendingAuthResult
    val task = pending ?: auth.startActivityForSignInWithProvider(activity, provider)
    task.addOnSuccessListener {
        onAuthSuccess()
    }.addOnFailureListener { e ->
        val msg = e.localizedMessage.orEmpty()
        if (msg.contains("canceled", ignoreCase = true) || msg.contains("cancelled", ignoreCase = true)) {
            Log.w(AUTH_TAG, "Apple Sign-In cancelled: $msg")
            onAuthCancelled()
        } else {
            Log.e(AUTH_TAG, "Apple Sign-In failed", e)
            onAuthError(friendlyAuthError(e, "Apple sign-in failed. Verify Apple OAuth callback setup in Firebase Console."))
        }
    }
}

fun signInWithEmail(
    email: String,
    password: String,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    val validationError = AuthValidation.validateSignIn(cleanEmail, password)
    if (validationError != null) {
        onAuthError(validationError)
        return
    }
    scope.launch {
        try {
            Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Email sign-in failed", e)
            onAuthError(friendlyAuthError(e, "Email sign-in failed. Verify Email/Password is enabled in Firebase Console."))
        }
    }
}

fun createAccountWithEmail(
    displayName: String,
    email: String,
    password: String,
    scope: CoroutineScope,
    onAuthSuccess: (verificationSent: Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    confirmPassword: String = password
) {
    val cleanName = displayName.trim()
    val cleanEmail = email.trim()
    val validationError = AuthValidation.validateSignUp(cleanName, cleanEmail, password, confirmPassword)
    if (validationError != null) {
        onAuthError(validationError)
        return
    }
    scope.launch {
        try {
            val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = result.user
            if (user != null) {
                try {
                    val profile = UserProfileChangeRequest.Builder()
                        .setDisplayName(cleanName)
                        .build()
                    user.updateProfile(profile).await()
                } catch (_: Exception) {
                    // Non-fatal; user profile can also be updated inside the app
                }
                val verificationSent = try {
                    user.sendEmailVerification().await()
                    true
                } catch (_: Exception) {
                    false
                }
                onAuthSuccess(verificationSent)
            } else {
                onAuthError("Account could not be initialized. Please try again.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Email sign-up failed", e)
            onAuthError(friendlyAuthError(e, "Could not create account. Verify Email/Password is enabled in Firebase Console."))
        }
    }
}

fun sendPasswordReset(
    email: String,
    scope: CoroutineScope,
    onSent: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    val validationError = AuthValidation.validatePasswordReset(cleanEmail)
    if (validationError != null) {
        onError(validationError)
        return
    }
    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            onSent()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Password reset failed", e)
            onError(friendlyAuthError(e, "Unable to send password reset email right now."))
        }
    }
}

fun resendEmailVerification(
    scope: CoroutineScope,
    onSent: () -> Unit,
    onError: (String) -> Unit
) {
    val user = Firebase.auth.currentUser ?: run {
        onError("Please sign in first to verify your email address.")
        return
    }
    scope.launch {
        try {
            user.sendEmailVerification().await()
            onSent()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Verification email resend failed", e)
            onError(friendlyAuthError(e, "Unable to resend verification email right now."))
        }
    }
}

fun reloadAndCheckEmailVerified(
    scope: CoroutineScope,
    onResult: (Boolean) -> Unit,
    onError: (String) -> Unit
) {
    val user = Firebase.auth.currentUser ?: run {
        onError("Your session ended. Please sign in again.")
        return
    }
    scope.launch {
        try {
            user.reload().await()
            val verified = Firebase.auth.currentUser?.isEmailVerified == true
            onResult(verified)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "User reload failed", e)
            onError(friendlyAuthError(e, "Unable to refresh verification status right now."))
        }
    }
}

fun refreshSessionToken(
    scope: CoroutineScope,
    onResult: (Boolean) -> Unit = {}
) {
    val user = Firebase.auth.currentUser ?: run {
        onResult(false)
        return
    }
    scope.launch {
        try {
            user.getIdToken(true).await()
            onResult(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(AUTH_TAG, "Session token refresh failed: ${e.javaClass.simpleName}")
            onResult(false)
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
