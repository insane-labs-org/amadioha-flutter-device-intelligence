package io.amadioha.deviceintelligence

import android.content.Context

/**
 * Public entry point for the Amadioha Kotlin device-intelligence SDK.
 *
 * Usage:
 * ```kotlin
 * AmadiohaDeviceIntelligence.start(context)
 * val signals = AmadiohaDeviceIntelligence.collect(context)
 * // merge signals.asMap() into your /get-risk body under "device"
 * ```
 */
object AmadiohaDeviceIntelligence {
    /** SDK semver — also embedded on every [DeviceSignals] payload. */
    @JvmField
    val VERSION: String = DeviceCollector.SDK_VERSION

    /** Begin network monitoring so `connection_type` is available on collect. */
    @JvmStatic
    fun start(context: Context) {
        DeviceCollector.shared.startNetworkMonitoring(context.applicationContext)
    }

    /** Collect the native device-intelligence contract. */
    @JvmStatic
    fun collect(context: Context): DeviceSignals {
        return DeviceCollector.shared.collect(context.applicationContext)
    }
}
