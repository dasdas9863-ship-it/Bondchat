package com.example.core

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val DEBUG_TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Debug-only App Check provider installer.
 * Packaged exclusively in debug builds via `src/debug/` + `debugImplementation`.
 *
 * - When launched by an automated harness/emulator with `FIREBASE_APPCHECK_DEBUG_TOKEN`,
 *   persists the token synchronously and installs [DebugAppCheckProviderFactory].
 * - When installed directly on a user's physical phone without a debug token extra,
 *   uses the project's live Android reCAPTCHA Enterprise site key so sign-in does not
 *   fail with an unregistered random debug UUID.
 */
internal object AppCheckProviderInstaller {
    fun install(context: Context, intent: Intent?) {
        val appCheck = FirebaseAppCheck.getInstance()
        val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()
        if (!debugToken.isNullOrEmpty()) {
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = context.getSharedPreferences(
                "$DEBUG_STORE_PREFIX$persistenceKey",
                Context.MODE_PRIVATE
            )
            // Synchronous commit() ensures the secret is written before DebugAppCheckProviderFactory reads it.
            val saved = prefs.edit()
                .putString(DEBUG_SECRET_KEY, debugToken)
                .commit()
            Log.d(DEBUG_TAG, "App Check debug secret applied from launch intent (saved=$saved).")
            appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            appCheck.setTokenAutoRefreshEnabled(true)
            Log.d(DEBUG_TAG, "DebugAppCheckProviderFactory installed with token auto-refresh enabled.")
            return
        }

        val siteKey = resolveRecaptchaSiteKey(context)
        if (siteKey != null) {
            appCheck.installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey)
            )
            appCheck.setTokenAutoRefreshEnabled(true)
            Log.d(
                DEBUG_TAG,
                "No debug token extra supplied; installed RecaptchaAppCheckProviderFactory for standalone device."
            )
            return
        }

        Log.w(
            DEBUG_TAG,
            "No FIREBASE_APPCHECK_DEBUG_TOKEN extra and no valid recaptcha_site_key found. " +
                "Falling back to DebugAppCheckProviderFactory; register the SDK-printed debug UUID in " +
                "Firebase Console -> App Check -> Apps -> Manage debug tokens."
        )
        appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
        appCheck.setTokenAutoRefreshEnabled(true)
    }

    private fun resolveRecaptchaSiteKey(context: Context): String? {
        val resId = context.resources.getIdentifier(
            RECAPTCHA_SITE_KEY_RES,
            "string",
            context.packageName
        )
        if (resId == 0) return null
        val key = context.getString(resId).trim()
        return if (key.isNotEmpty() && !key.contains("pending", ignoreCase = true)) key else null
    }
}
