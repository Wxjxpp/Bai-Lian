package com.example.ai

import android.content.Context

data class AiJudgeConfig(
    val enabled: Boolean = false,
    val baseUrl: String = DEFAULT_BASE_URL,
    val apiKey: String = "",
    val model: String = DEFAULT_MODEL
) {
    val isConfigured: Boolean
        get() = enabled &&
            baseUrl.trim().isNotEmpty() &&
            apiKey.trim().isNotEmpty() &&
            model.trim().isNotEmpty()

    companion object {
        const val DEFAULT_BASE_URL = "https://api.openai.com/v1"
        const val DEFAULT_MODEL = "gpt-4o-mini"
    }
}

class AiJudgeSettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AiJudgeConfig = AiJudgeConfig(
        enabled = prefs.getBoolean(KEY_ENABLED, false),
        baseUrl = prefs.getString(KEY_BASE_URL, AiJudgeConfig.DEFAULT_BASE_URL)
            .orEmpty()
            .ifBlank { AiJudgeConfig.DEFAULT_BASE_URL },
        apiKey = prefs.getString(KEY_API_KEY, "").orEmpty(),
        model = prefs.getString(KEY_MODEL, AiJudgeConfig.DEFAULT_MODEL)
            .orEmpty()
            .ifBlank { AiJudgeConfig.DEFAULT_MODEL }
    )

    fun save(config: AiJudgeConfig) {
        prefs.edit()
            .putBoolean(KEY_ENABLED, config.enabled)
            .putString(KEY_BASE_URL, config.baseUrl.trim())
            .putString(KEY_API_KEY, config.apiKey.trim())
            .putString(KEY_MODEL, config.model.trim())
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "bailian_ai_judge_prefs"
        const val KEY_ENABLED = "enabled"
        const val KEY_BASE_URL = "base_url"
        const val KEY_API_KEY = "api_key"
        const val KEY_MODEL = "model"
    }
}
