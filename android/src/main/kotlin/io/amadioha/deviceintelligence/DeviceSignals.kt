package io.amadioha.deviceintelligence

import org.json.JSONObject

/**
 * Native device-intelligence contract shared across Amadioha SDKs.
 * Partners attach this payload (or its map form) to `/get-risk`.
 * IP geo / ASN / VPN enrichment is performed server-side — not by this SDK.
 */
data class DeviceSignals(
    /** Stable install-backed ID (hashed). Persists across sessions. */
    val deviceId: String,
    /** `mobile` | `tablet` | `web` | `pos` */
    val deviceType: String,
    /** e.g. `Android` */
    val os: String,
    /** e.g. `14` */
    val osVersion: String,
    /** Marketing or raw model, e.g. `Pixel 8` / `sdk_gphone64_arm64` */
    val model: String,
    /** versionName from PackageManager */
    val appVersion: String,
    /** versionCode / longVersionCode */
    val appBuild: String,
    /** SDK release constant */
    val sdkVersion: String,
    /** ISO-8601 UTC collect time */
    val collectedAt: String,
    /** `wifi` | `cellular` | `wired` | `unknown` | null */
    val connectionType: String? = null,
    /** Carrier name when available */
    val carrier: String? = null,
) {
    /** Snake_case map for easy merge into risk request bodies. */
    fun asMap(): Map<String, Any> {
        val map = linkedMapOf<String, Any>(
            "device_id" to deviceId,
            "device_type" to deviceType,
            "os" to os,
            "os_version" to osVersion,
            "model" to model,
            "app_version" to appVersion,
            "app_build" to appBuild,
            "sdk_version" to sdkVersion,
            "collected_at" to collectedAt,
        )
        connectionType?.let { map["connection_type"] = it }
        carrier?.let { map["carrier"] = it }
        return map
    }

    /** Snake_case JSON string. */
    fun toJson(pretty: Boolean = false): String {
        val obj = JSONObject(asMap())
        return if (pretty) obj.toString(2) else obj.toString()
    }
}
