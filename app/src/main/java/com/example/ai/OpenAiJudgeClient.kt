package com.example.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed interface AiJudgeResult {
    data class Verdict(val isCorrect: Boolean, val reason: String) : AiJudgeResult
    data class Error(val message: String) : AiJudgeResult
}

class OpenAiJudgeClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Resolves an OpenAI-compatible chat completions URL from a user-supplied base URL.
     * Supports inputs like:
     * - https://api.openai.com/v1
     * - https://api.deepseek.com
     * - https://example.com/v1/chat/completions
     */
    private fun resolveEndpoint(rawBaseUrl: String): String? {
        val trimmed = rawBaseUrl.trim().trimEnd('/')
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            return null
        }
        return when {
            trimmed.endsWith("/chat/completions") -> trimmed
            trimmed.endsWith("/v1") -> "$trimmed/chat/completions"
            Regex("/v\\d+$").containsMatchIn(trimmed) -> "$trimmed/chat/completions"
            else -> "$trimmed/v1/chat/completions"
        }
    }

    suspend fun judgeAnswer(
        config: AiJudgeConfig,
        prompt: String,
        zhTranslation: String?,
        acceptedAnswers: List<String>,
        userAnswer: String
    ): AiJudgeResult = withContext(Dispatchers.IO) {
        val endpoint = resolveEndpoint(config.baseUrl)
            ?: return@withContext AiJudgeResult.Error("Base URL 格式不正确，请以 https:// 或 http:// 开头。")
        val apiKey = config.apiKey.trim()
        val model = config.model.trim()
        if (apiKey.isEmpty() || model.isEmpty()) {
            return@withContext AiJudgeResult.Error("请先在设置中填写 API Key 和模型名称。")
        }

        val systemPrompt = """
            你是语言学习应用的严格但宽容的判题助手。
            判断用户作答在语义与语法上是否与题目要求及参考答案等价。
            规则：
            1. 完全忽略标点符号、大小写与多余空格。
            2. 允许地道同义表达、常见缩写与完整形式互换（例如 I'm = I am, Hi = Hello）。
            3. 若语法明显错误、词义跑偏或答非所问，判为 false。
            4. 严格只返回 JSON：{"correct": true/false, "reason": "不超过24个字的简短中文说明"}
        """.trimIndent()

        val userPrompt = buildString {
            appendLine("题目：$prompt")
            if (!zhTranslation.isNullOrBlank()) {
                appendLine("中文句意：$zhTranslation")
            }
            appendLine("参考答案（最多3个）：${acceptedAnswers.joinToString(" / ")}")
            appendLine("用户作答：$userAnswer")
        }

        val payload = JSONObject().apply {
            put("model", model)
            put("temperature", 0)
            put("max_tokens", 120)
            put(
                "messages",
                JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", systemPrompt))
                    put(JSONObject().put("role", "user").put("content", userPrompt))
                }
            )
        }

        val request = Request.Builder()
            .url(endpoint)
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val hint = extractErrorMessage(rawBody)
                    return@withContext AiJudgeResult.Error(
                        "AI 判题请求失败（HTTP ${response.code}）${if (hint.isNotBlank()) "：$hint" else ""}"
                    )
                }
                val content = extractAssistantContent(rawBody)
                    ?: return@withContext AiJudgeResult.Error("AI 返回内容为空，请检查模型兼容性。")
                parseVerdict(content)
            }
        } catch (e: Exception) {
            AiJudgeResult.Error("AI 连接失败：${e.localizedMessage ?: "请检查网络或 Base URL"}")
        }
    }

    suspend fun testConnection(config: AiJudgeConfig): AiJudgeResult = withContext(Dispatchers.IO) {
        val endpoint = resolveEndpoint(config.baseUrl)
            ?: return@withContext AiJudgeResult.Error("Base URL 格式不正确，请以 https:// 或 http:// 开头。")
        val apiKey = config.apiKey.trim()
        val model = config.model.trim()
        if (apiKey.isEmpty() || model.isEmpty()) {
            return@withContext AiJudgeResult.Error("请填写 API Key 和 Model Name 后再测试。")
        }

        val payload = JSONObject().apply {
            put("model", model)
            put("temperature", 0)
            put("max_tokens", 16)
            put(
                "messages",
                JSONArray().apply {
                    put(JSONObject().put("role", "user").put("content", "Reply with OK"))
                }
            )
        }

        val request = Request.Builder()
            .url(endpoint)
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val hint = extractErrorMessage(rawBody)
                    return@withContext AiJudgeResult.Error(
                        "连接失败（HTTP ${response.code}）${if (hint.isNotBlank()) "：$hint" else ""}"
                    )
                }
                val content = extractAssistantContent(rawBody)
                if (content.isNullOrBlank()) {
                    AiJudgeResult.Error("接口已响应，但未返回文本内容。")
                } else {
                    AiJudgeResult.Verdict(isCorrect = true, reason = "连接成功，模型响应正常")
                }
            }
        } catch (e: Exception) {
            AiJudgeResult.Error("无法连接到接口：${e.localizedMessage ?: "请检查网络或地址"}")
        }
    }

    private fun extractAssistantContent(rawJson: String): String? = runCatching {
        val obj = JSONObject(rawJson)
        val choices = obj.optJSONArray("choices") ?: return null
        if (choices.length() == 0) return null
        choices.getJSONObject(0)
            .optJSONObject("message")
            ?.optString("content")
            ?.trim()
    }.getOrNull()

    private fun extractErrorMessage(rawBody: String): String = runCatching {
        val obj = JSONObject(rawBody)
        obj.optJSONObject("error")?.optString("message")?.take(90).orEmpty()
    }.getOrDefault("")

    private fun parseVerdict(content: String): AiJudgeResult {
        val cleaned = content
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val jsonSlice = Regex("\\{[\\s\\S]*\\}").find(cleaned)?.value ?: cleaned
        return runCatching {
            val obj = JSONObject(jsonSlice)
            val correct = obj.optBoolean("correct", false)
            val reason = obj.optString("reason").trim().ifBlank {
                if (correct) "AI 判定语义等价" else "AI 判定与参考答案含义不一致"
            }
            AiJudgeResult.Verdict(isCorrect = correct, reason = reason)
        }.getOrElse {
            val lower = cleaned.lowercase()
            when {
                lower.contains("\"correct\": true") || lower.contains("\"correct\":true") ->
                    AiJudgeResult.Verdict(true, "AI 判定语义正确")
                lower.contains("\"correct\": false") || lower.contains("\"correct\":false") ->
                    AiJudgeResult.Verdict(false, "AI 判定含义不一致")
                else -> AiJudgeResult.Error("AI 返回格式无法解析，请换用支持 JSON 的对话模型。")
            }
        }
    }
}
