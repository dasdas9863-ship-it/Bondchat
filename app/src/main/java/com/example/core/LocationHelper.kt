package com.example.core

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class LiveLocationSnapshot(
    val latitude: Double,
    val longitude: Double,
    val city: String,
    val addressLabel: String,
    val mapsUrl: String = "https://maps.google.com/?q=$latitude,$longitude"
)

object LocationHelper {
    val LOCATION_PERMISSIONS: Array<String> = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    fun hasLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun formatLocationShareMessage(snapshot: LiveLocationSnapshot, contextLabel: String = "Live Location"): String =
        buildString {
            append("📍 $contextLabel\n")
            if (snapshot.addressLabel.isNotBlank()) {
                append(snapshot.addressLabel)
                append("\n")
            }
            append("Lat: ${"%.5f".format(Locale.US, snapshot.latitude)}, Lng: ${"%.5f".format(Locale.US, snapshot.longitude)}\n")
            append(snapshot.mapsUrl)
        }

    fun formatBookingChatDetails(
        bookingId: String,
        listingTitle: String,
        sellerName: String,
        buyerName: String,
        city: String,
        dateLabel: String,
        hours: Int,
        totalInr: Int,
        advancePaidInr: Int,
        paymentMethod: String,
        paymentRef: String,
        status: String
    ): String = buildString {
        append("🎉 BOOKING CONFIRMED\n")
        append("ID: #${bookingId.take(8).uppercase(Locale.US)}\n")
        append("Service: $listingTitle\n")
        append("With: $sellerName (Booked by $buyerName)\n")
        append("Date & Time: $dateLabel\n")
        append("Duration: $hours ${if (hours == 1) "hr" else "hrs"}\n")
        append("Location: ${city.ifBlank { "To be finalized in chat" }}\n")
        append("Total: ₹$totalInr • Advance Paid: ₹$advancePaidInr\n")
        append("Payment: $paymentMethod (Ref: $paymentRef)\n")
        append("Status: $status\n")
        append("Everything is ready — message or share live location right here!")
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(
        context: Context,
        onResult: (LiveLocationSnapshot?) -> Unit
    ) {
        if (!hasLocationPermission(context)) {
            onResult(null)
            return
        }
        val appContext = context.applicationContext
        val client = LocationServices.getFusedLocationProviderClient(appContext)
        val token = CancellationTokenSource()
        runCatching {
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, token.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        onResult(buildSnapshotFallback(appContext, loc.latitude, loc.longitude))
                    } else {
                        fallbackLastKnown(appContext, onResult)
                    }
                }
                .addOnFailureListener {
                    fallbackLastKnown(appContext, onResult)
                }
        }.onFailure {
            fallbackLastKnown(appContext, onResult)
        }
    }

    @SuppressLint("MissingPermission")
    private fun fallbackLastKnown(context: Context, onResult: (LiveLocationSnapshot?) -> Unit) {
        val client = LocationServices.getFusedLocationProviderClient(context)
        runCatching {
            client.lastLocation
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        onResult(buildSnapshotFallback(context, loc.latitude, loc.longitude))
                    } else {
                        onResult(readFromLocationManager(context))
                    }
                }
                .addOnFailureListener {
                    onResult(readFromLocationManager(context))
                }
        }.onFailure {
            onResult(readFromLocationManager(context))
        }
    }

    @SuppressLint("MissingPermission")
    private fun readFromLocationManager(context: Context): LiveLocationSnapshot? {
        return runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
            val providers = lm.getProviders(true)
            val best = providers.mapNotNull { provider ->
                runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            }.minByOrNull { it.accuracy } ?: return null
            buildSnapshotFallback(context, best.latitude, best.longitude)
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun buildSnapshotFallback(context: Context, lat: Double, lng: Double): LiveLocationSnapshot {
        val addr = runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            val list = geocoder.getFromLocation(lat, lng, 1)
            list?.firstOrNull()
        }.getOrNull()

        val city = addr?.locality?.takeIf { it.isNotBlank() }
            ?: addr?.subAdminArea?.takeIf { it.isNotBlank() }
            ?: addr?.adminArea?.takeIf { it.isNotBlank() }
            ?: ""

        val addressLabel = listOfNotNull(
            addr?.subLocality?.takeIf { it.isNotBlank() },
            addr?.locality?.takeIf { it.isNotBlank() },
            addr?.adminArea?.takeIf { it.isNotBlank() }
        ).distinct().joinToString(", ").ifBlank {
            "${"%.4f".format(Locale.US, lat)}, ${"%.4f".format(Locale.US, lng)}"
        }

        return LiveLocationSnapshot(
            latitude = lat,
            longitude = lng,
            city = city,
            addressLabel = addressLabel
        )
    }

    suspend fun resolveReadableAddress(context: Context, lat: Double, lng: Double): LiveLocationSnapshot =
        withContext(Dispatchers.IO) {
            buildSnapshotFallback(context.applicationContext, lat, lng)
        }
}
