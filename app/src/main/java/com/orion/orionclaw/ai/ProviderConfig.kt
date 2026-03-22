package com.orion.orionclaw.ai

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class ProviderType {
    ANTHROPIC,
    OPENAI,
    GOOGLE,
    CUSTOM
}

/**
 * Manages AI provider configuration with encrypted API key storage.
 */
@Singleton
class ProviderConfig @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val securePrefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "ai_provider_config",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun getProviderType(): ProviderType {
        val name = securePrefs.getString("provider", ProviderType.ANTHROPIC.name)
        return try { ProviderType.valueOf(name!!) } catch (_: Exception) { ProviderType.ANTHROPIC }
    }

    fun setProviderType(type: ProviderType) {
        securePrefs.edit().putString("provider", type.name).apply()
    }

    fun getApiKey(): String? = securePrefs.getString("api_key", null)

    fun setApiKey(key: String) {
        securePrefs.edit().putString("api_key", key).apply()
    }

    fun getModel(): String {
        return securePrefs.getString("model", getDefaultModel()) ?: getDefaultModel()
    }

    fun setModel(model: String) {
        securePrefs.edit().putString("model", model).apply()
    }

    fun getBaseUrl(): String? = securePrefs.getString("base_url", null)

    fun setBaseUrl(url: String?) {
        securePrefs.edit().putString("base_url", url).apply()
    }

    fun getMaxTokens(): Int = securePrefs.getInt("max_tokens", 8192)

    fun setMaxTokens(tokens: Int) {
        securePrefs.edit().putInt("max_tokens", tokens).apply()
    }

    fun isConfigured(): Boolean {
        return !getApiKey().isNullOrBlank()
    }

    private fun getDefaultModel(): String = when (getProviderType()) {
        ProviderType.ANTHROPIC -> "claude-sonnet-4-20250514"
        ProviderType.OPENAI -> "gpt-4o"
        ProviderType.GOOGLE -> "gemini-2.0-flash"
        ProviderType.CUSTOM -> "default"
    }
}
