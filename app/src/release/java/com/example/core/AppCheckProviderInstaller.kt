package com.example.core

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val RELEASE_TAG = "AppCheckInit"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Release-only App Check provider installer.
 * Contains zero references to DebugAppCheckProviderFactory or debug tokens.
 */
internal object AppCheckProviderInstaller {
    fun install(context: Context, @Suppress("UNUSED_PARAMETER") intent: Intent?) {
        val resId = context.resources.getIdentifier(
            RECAPTCHA_SITE_KEY_RES,
            "string",
            context.packageName
        )
        if (resId == 0) {
            Log.e(RELEASE_TAG, "recaptcha_site_key string resource not found; App Check not installed.")
            return
        }
        val siteKey = context.getString(resId).trim()
        if (siteKey.isEmpty() || siteKey.contains("pending", ignoreCase = true)) {
            Log.e(RELEASE_TAG, "recaptcha_site_key is blank or placeholder; configure a valid Android reCAPTCHA Enterprise key.")
            return
        }
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            RecaptchaAppCheckProviderFactory.getInstance(siteKey)
        )
        FirebaseAppCheck.getInstance().setTokenAutoRefreshEnabled(true)
        Log.d(RELEASE_TAG, "RecaptchaAppCheckProviderFactory installed with token auto-refresh enabled.")
    }
}
