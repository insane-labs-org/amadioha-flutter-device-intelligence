package io.amadioha.deviceintelligence

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.telephony.TelephonyManager
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

/** Collects the Amadioha native device-intelligence contract on Android. */
class DeviceCollector private constructor() {
    companion object {
        const val SDK_VERSION = "0.1.0"

        @JvmField
        val shared: DeviceCollector = DeviceCollector()
    }

    private val started = AtomicBoolean(false)
    private val latestConnectionType = AtomicReference("unknown")
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    /** Start optional network monitoring for connection_type. Safe to call once at app launch. */
    fun startNetworkMonitoring(context: Context) {
        if (!started.compareAndSet(false, true)) return

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            latestConnectionType.set("unknown")
            return
        }

        // Seed from the active network immediately.
        latestConnectionType.set(resolveConnectionType(cm))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                latestConnectionType.set(resolveConnectionType(cm, network))
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                latestConnectionType.set(mapCapabilities(caps))
            }

            override fun onLost(network: Network) {
                latestConnectionType.set(resolveConnectionType(cm))
            }
        }
        networkCallback = callback

        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(request, callback)
        } catch (_: SecurityException) {
            // ACCESS_NETWORK_STATE missing — keep seeded / unknown value.
        }
    }

    /** Collect current device signals. Call [startNetworkMonitoring] earlier for better connection_type. */
    fun collect(context: Context): DeviceSignals {
        if (!started.get()) {
            startNetworkMonitoring(context)
        }

        return DeviceSignals(
            deviceId = DeviceIdStore.hashedDeviceId(context),
            deviceType = resolveDeviceType(context),
            os = "Android",
            osVersion = Build.VERSION.RELEASE ?: "0",
            model = resolveModel(),
            appVersion = resolveAppVersion(context),
            appBuild = resolveAppBuild(context),
            sdkVersion = SDK_VERSION,
            collectedAt = iso8601Now(),
            connectionType = latestConnectionType.get(),
            carrier = resolveCarrier(context),
        )
    }

    private fun resolveDeviceType(context: Context): String {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        wm?.defaultDisplay?.getMetrics(metrics)
        val widthDp = metrics.widthPixels / metrics.density
        val heightDp = metrics.heightPixels / metrics.density
        val smallest = minOf(widthDp, heightDp)
        return if (smallest >= 600f) "tablet" else "mobile"
    }

    private fun resolveModel(): String {
        val manufacturer = Build.MANUFACTURER?.trim().orEmpty()
        val model = Build.MODEL?.trim().orEmpty()
        return when {
            manufacturer.isEmpty() && model.isEmpty() -> "Unknown"
            manufacturer.isEmpty() -> model
            model.startsWith(manufacturer, ignoreCase = true) -> model
            else -> "$manufacturer $model"
        }
    }

    private fun resolveAppVersion(context: Context): String {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.versionName ?: "0"
        } catch (_: PackageManager.NameNotFoundException) {
            "0"
        }
    }

    private fun resolveAppBuild(context: Context): String {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode.toString()
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toString()
            }
        } catch (_: PackageManager.NameNotFoundException) {
            "0"
        }
    }

    @SuppressLint("MissingPermission")
    private fun resolveCarrier(context: Context): String? {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager ?: return null
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED

        return try {
            val name = when {
                hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> {
                    tm.simCarrierIdName?.toString() ?: tm.networkOperatorName
                }
                else -> tm.networkOperatorName
            }
            name?.takeIf { it.isNotBlank() }
        } catch (_: SecurityException) {
            null
        }
    }

    private fun resolveConnectionType(cm: ConnectivityManager, network: Network? = null): String {
        val active = network ?: cm.activeNetwork ?: return "unknown"
        val caps = cm.getNetworkCapabilities(active) ?: return "unknown"
        return mapCapabilities(caps)
    }

    private fun mapCapabilities(caps: NetworkCapabilities): String {
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "wired"
            else -> "unknown"
        }
    }

    private fun iso8601Now(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }
}
