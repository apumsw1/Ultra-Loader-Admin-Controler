package com.ultraloader.admin.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.ultraloader.admin.BuildConfig

class SecureStorage(context: Context) {
    private val prefs: SharedPreferences

    init {
        prefs = try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "ultra_loader_secure_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            // Safe fallback to standard SharedPreferences if Keystore / Encryption fails
            context.getSharedPreferences("ultra_loader_secure_prefs_fallback", Context.MODE_PRIVATE)
        }
    }

    fun saveSession(token: String, role: String, rememberSession: Boolean) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_ROLE, role)
            .putBoolean(KEY_REMEMBER, rememberSession)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getRole(): String? = prefs.getString(KEY_ROLE, null)

    fun isRemembered(): Boolean = prefs.getBoolean(KEY_REMEMBER, false)

    fun saveBaseUrl(url: String) {
        prefs.edit().putString(KEY_BASE_URL, url).apply()
    }

    fun getBaseUrl(): String =
        prefs.getString(KEY_BASE_URL, BuildConfig.BASE_URL) ?: BuildConfig.BASE_URL

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_ROLE)
            .remove(KEY_REMEMBER)
            .apply()
    }

    companion object {
        private const val KEY_TOKEN = "ul_token"
        private const val KEY_ROLE = "ul_role"
        private const val KEY_REMEMBER = "ul_remember"
        private const val KEY_BASE_URL = "ul_base_url"
    }
}
