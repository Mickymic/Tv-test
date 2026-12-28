package com.silo.tv

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Keeps Silo session tokens encrypted with an Android Keystore AES-GCM key. */
class SiloConfigStore(context: Context) {
    private val prefs = context.getSharedPreferences("silo_connection", Context.MODE_PRIVATE)
    private val alias = "silo_tv_config_key"

    fun saveSession(baseUrl: String, accessToken: String, refreshToken: String, profileId: String) {
        prefs.edit().putString("base_url", baseUrl.trim().trimEnd('/'))
            .putString("access_token", encrypt(accessToken))
            .putString("refresh_token", encrypt(refreshToken))
            .putString("profile_id", profileId.trim()).apply()
    }
    fun baseUrl() = prefs.getString("base_url", "https://235-silo.nimrod.to") ?: "https://235-silo.nimrod.to"
    fun accessToken(): String = prefs.getString("access_token", null)?.let(::decrypt).orEmpty()
    fun refreshToken(): String = prefs.getString("refresh_token", null)?.let(::decrypt).orEmpty()
    fun profileId() = prefs.getString("profile_id", "").orEmpty()

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }
    private fun encrypt(value: String): String {
        if (value.isEmpty()) return ""
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        return Base64.encodeToString(cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
    }
    private fun decrypt(value: String): String {
        if (value.isEmpty()) return ""
        return try {
            val bytes = Base64.decode(value, Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
            String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8)
        } catch (_: Exception) { "" }
    }
}
