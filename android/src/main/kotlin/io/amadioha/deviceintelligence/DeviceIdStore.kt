package io.amadioha.deviceintelligence

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.util.UUID

/**
 * Persists a stable install UUID in EncryptedSharedPreferences and returns a hashed device_id.
 */
internal object DeviceIdStore {
    private const val PREFS_NAME = "io.amadioha.device-intelligence"
    private const val KEY_INSTALL_UUID = "install_device_uuid"
    private const val SALT_PREFIX = "amadioha.device.v1"
    private const val TAG = "AmadiohaDeviceIdStore"

    fun hashedDeviceId(context: Context): String {
        val raw = loadOrCreateInstallUuid(context)
        return sha256Hex("$SALT_PREFIX:$raw")
    }

    private fun loadOrCreateInstallUuid(context: Context): String {
        val prefs = prefs(context)
        val existing = prefs.getString(KEY_INSTALL_UUID, null)
        if (!existing.isNullOrEmpty()) return existing
        val created = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_INSTALL_UUID, created).apply()
        return created
    }

    private fun prefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        } catch (e: Exception) {
            Log.w(TAG, "EncryptedSharedPreferences unavailable; falling back to private prefs", e)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
