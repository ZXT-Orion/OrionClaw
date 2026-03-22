package com.orion.orionclaw.ai

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * OpenAI-compatible API provider.
 * Works with OpenAI, Gemini (via OpenAI compat endpoint), local Ollama, etc.
 * Supports multimodal (text + image) via content array format.
 */
class OpenAICompatProvider(
    private val config: ProviderConfig,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
) : LLMProvider {

    private val gson = Gson()

    private val baseUrl: String
        get() = config.getBaseUrl() ?: when (config.getProviderType()) {
            ProviderType.OPENAI -> "https://api.openai.com/v1"
            ProviderType.GOOGLE -> "https://generativelanguage.googleapis.com/v1beta/openai"
            else -> "http://localhost:11434/v1" // Ollama default
        }

    override suspend fun chat(
        messages: List<LLMProvider.Message>,
        tools: List<LLMProvider.ToolDefinition>,
        maxTokens: Int
    ): LLMProvider.ChatResponse = withContext(Dispatchers.IO) {
        val apiKey = config.getApiKey() ?: throw IllegalStateException("API key not configured")

        val requestBody = buildRequestBody(messages, tools, maxTokens)
        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()

        val response = httpClient.newCall(request).execute()
        val body = response.body?.string() ?: throw RuntimeException("Empty response body")

        if (!response.isSuccessful) {
            throw RuntimeException("API error ${response.code}: $body")
        }

        parseResponse(body)
    }

    override fun isConfigured(): Boolean = config.isConfigured()

    private fun buildRequestBody(
        messages: List<LLMProvider.Message>,
        tools: List<LLMProvider.ToolDefinition>,
        maxTokens: Int
    ): String {
        val json = JsonObject()
        json.addProperty("model", config.getModel())
        json.addProperty("max_tokens", maxTokens)

        val messagesArray = JsonArray()
        for (msg in messages) {
            val msgObj = JsonObject()
            msgObj.addProperty("role", if (msg.role == "tool") "tool" else msg.role)

            if (msg.role == "tool") {
                // Tool result — can include images for multimodal models
                if (msg.contentBlocks != null && msg.hasImages()) {
                    val contentArray = JsonArray()
                    for (block in msg.contentBlocks) {
                        contentArray.add(contentBlockToJson(block))
                    }
                    msgObj.add("content", contentArray)
                } else {
                    msgObj.addProperty("content", msg.textContent() ?: "")
                }
                msgObj.addProperty("tool_call_id", msg.toolCallId)
            } else if (msg.toolCalls != null && msg.toolCalls.isNotEmpty()) {
                // Assistant message with tool calls
                val textContent = msg.textContent()
                if (textContent != null) {
                    msgObj.addProperty("content", textContent)
                }
                val tcArray = JsonArray()
                for (tc in msg.toolCalls) {
                    val tcObj = JsonObject()
                    tcObj.addProperty("id", tc.id)
                    tcObj.addProperty("type", "function")
                    val fnObj = JsonObject()
                    fnObj.addProperty("name", tc.name)
                    fnObj.addProperty("arguments", gson.toJson(tc.arguments))
                    tcObj.add("function", fnObj)
                    tcArray.add(tcObj)
                }
                msgObj.add("tool_calls", tcArray)
            } else if (msg.contentBlocks != null && msg.hasImages()) {
                // Multimodal message with images
                val contentArray = JsonArray()
                for (block in msg.contentBlocks) {
                    contentArray.add(contentBlockToJson(block))
                }
                msgObj.add("content", contentArray)
            } else {
                msgObj.addProperty("content", msg.textContent() ?: "")
            }

            messagesArray.add(msgObj)
        }
        json.add("messages", messagesArray)

        if (tools.isNotEmpty()) {
            val toolsArray = JsonArray()
            for (tool in tools) {
                val toolObj = JsonObject()
                toolObj.addProperty("type", "function")
                val fnObj = JsonObject()
                fnObj.addProperty("name", tool.name)
                fnObj.addProperty("description", tool.description)
                fnObj.add("parameters", tool.parameters)
                toolObj.add("function", fnObj)
                toolsArray.add(toolObj)
            }
            json.add("tools", toolsArray)
        }

        return gson.toJson(json)
    }

    private fun contentBlockToJson(block: LLMProvider.ContentBlock): JsonObject {
        return when (block) {
            is LLMProvider.ContentBlock.Text -> JsonObject().apply {
                addProperty("type", "text")
                addProperty("text", block.text)
            }
            is LLMProvider.ContentBlock.Image -> JsonObject().apply {
                addProperty("type", "image_url")
                val urlObj = JsonObject()
                urlObj.addProperty("url", "data:${block.mediaType};base64,${block.base64}")
                add("image_url", urlObj)
            }
        }
    }

    private fun parseResponse(body: String): LLMProvider.ChatResponse {
        val json = JsonParser.parseString(body).asJsonObject
        val choices = json.getAsJsonArray("choices")
        val message = choices[0].asJsonObject.getAsJsonObject("message")

        val text = message.get("content")?.let { if (it.isJsonNull) null else it.asString }

        val toolCalls = mutableListOf<LLMProvider.ToolCall>()
        message.getAsJsonArray("tool_calls")?.forEach { element ->
            val tc = element.asJsonObject
            val fn = tc.getAsJsonObject("function")
            toolCalls.add(
                LLMProvider.ToolCall(
                    id = tc.get("id").asString,
                    name = fn.get("name").asString,
                    arguments = JsonParser.parseString(fn.get("arguments").asString).asJsonObject
                )
            )
        }

        val usage = json.getAsJsonObject("usage")?.let {
            LLMProvider.Usage(
                inputTokens = it.get("prompt_tokens")?.asInt ?: 0,
                outputTokens = it.get("completion_tokens")?.asInt ?: 0
            )
        }

        return LLMProvider.ChatResponse(text, toolCalls, usage)
    }
}
