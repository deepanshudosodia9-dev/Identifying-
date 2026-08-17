package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.BuildConfig

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("thing_identifier_settings", Context.MODE_PRIVATE)

    fun getCustomApiKey(): String {
        return prefs.getString(KEY_CUSTOM_API_KEY, "") ?: ""
    }

    fun setCustomApiKey(key: String) {
        prefs.edit().putString(KEY_CUSTOM_API_KEY, key.trim()).apply()
    }

    /**
     * Effective API Key resolves user custom key first, then fallback to BuildConfig.GEMINI_API_KEY.
     */
    fun getEffectiveApiKey(): String {
        val custom = getCustomApiKey()
        if (custom.isNotBlank()) return custom
        return try {
            val buildKey = BuildConfig.GEMINI_API_KEY
            if (buildKey.isNotBlank() && buildKey != "MY_GEMINI_API_KEY" && buildKey != "null") {
                buildKey
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun isMockModeEnabled(): Boolean {
        return prefs.getBoolean(KEY_MOCK_MODE, false)
    }

    fun setMockMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MOCK_MODE, enabled).apply()
    }

    fun hasCustomKey(): Boolean = getCustomApiKey().isNotBlank()

    fun hasBuildConfigKey(): Boolean {
        return try {
            val k = BuildConfig.GEMINI_API_KEY
            k.isNotBlank() && k != "MY_GEMINI_API_KEY" && k != "null"
        } catch (e: Exception) {
            false
        }
    }

    companion object {
        private const val KEY_CUSTOM_API_KEY = "custom_gemini_api_key"
        private const val KEY_MOCK_MODE = "mock_mode_active"
    }
}
