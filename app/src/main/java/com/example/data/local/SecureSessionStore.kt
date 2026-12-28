package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.data.remote.SupabaseSession
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts and persists Supabase Auth session tokens using Android Keystore (AES-256-GCM).
 * Zero external dependencies; never writes plaintext JWTs or refresh tokens to disk.
 */
class SecureSessionStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(session: SupabaseSession) {
        try {
            val json = JSONObject().apply {
                put("access_token", session.accessToken)
                put("refresh_token", session.refreshToken)
                put("email", session.email)
                put("user_id", session.userId)
                put("expires_at_ms", session.expiresAtMs)
            }.toString()

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(json.toByteArray(StandardCharsets.UTF_8))

            prefs.edit()
                .putString(KEY_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                .putString(KEY_CIPHERTEXT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                .apply()
        } catch (_: Exception) {
            clearSession()
        }
    }

    fun loadSession(): SupabaseSession? {
        return try {
            val ivB64 = prefs.getString(KEY_IV, null) ?: return null
            val cipherB64 = prefs.getString(KEY_CIPHERTEXT, null) ?: return null
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val encrypted = Base64.decode(cipherB64, Base64.NO_WRAP)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            val plaintext = String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
            val obj = JSONObject(plaintext)

            val accessToken = obj.optString("access_token")
            val refreshToken = obj.optString("refresh_token")
            val email = obj.optString("email")
            if (accessToken.isBlank() && refreshToken.isBlank()) {
                return null
            }

            SupabaseSession(
                accessToken = accessToken,
                email = email,
                userId = obj.optString("user_id"),
                refreshToken = refreshToken,
                expiresAtMs = obj.optLong("expires_at_ms", 0L)
            )
        } catch (_: Exception) {
            clearSession()
            null
        }
    }

    fun clearSession() {
        prefs.edit().remove(KEY_IV).remove(KEY_CIPHERTEXT).apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    companion object {
        const val PREFS_NAME = "arogyasathi_secure_session"
        private const val KEY_ALIAS = "arogyasathi_supabase_session_key"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val KEY_IV = "iv"
        private const val KEY_CIPHERTEXT = "ciphertext"
    }
}
