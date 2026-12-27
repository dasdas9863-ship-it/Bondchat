package com.example.core

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck

private const val TAG = "AppCheckInit"

@Volatile
private var appCheckConfigured = false

/**
 * Configures Firebase App Check exactly once before Compose UI, ViewModels, or Firebase calls run.
 * Delegates to build-variant specific `AppCheckProviderInstaller` (`src/debug` vs `src/release`)
 * so debug tokens and `DebugAppCheckProviderFactory` are never packaged into release APKs.
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    if (appCheckConfigured) {
        return
    }
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        AppCheckProviderInstaller.install(context, intent)
        appCheckConfigured = true
        Log.d(TAG, "Firebase App Check initialization completed.")
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check (${e.javaClass.simpleName}): ${e.message}", e)
    }
}

/**
 * Pre-warms or verifies an App Check token asynchronously without blocking the UI thread
 * or logging any sensitive token contents.
 */
fun warmUpAppCheckToken(forceRefresh: Boolean = false, onResult: (Boolean) -> Unit = {}) {
    try {
        FirebaseAppCheck.getInstance().getAppCheckToken(forceRefresh)
            .addOnSuccessListener {
                Log.d(TAG, "App Check token verified (forceRefresh=$forceRefresh).")
                onResult(true)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "App Check token acquisition failed (${e.javaClass.simpleName}): ${e.message}")
                onResult(false)
            }
    } catch (e: Exception) {
        Log.w(TAG, "App Check token check unavailable (${e.javaClass.simpleName}): ${e.message}")
        onResult(false)
    }
}
