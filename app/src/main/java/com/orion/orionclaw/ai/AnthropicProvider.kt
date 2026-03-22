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
 * Anthropic Claude API provider implementation.
 * Supports the Messages API with tool use and multimodal (text + image).
 */
class AnthropicProvider(
    private val config: ProviderConfig,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
) : LLMProvider {

    private val gson = Gson()
    private val baseUrl get() = config.getBaseUrl() ?: "https://api.anthropic.com"

    override suspend fun chat(
        messages: List<LLMProvider.Message>,
        tools: List<LLMProvider.ToolDefinition>,
        maxTokens: Int
    ): LLMProvider.ChatResponse = withContext(Dispatchers.IO) {
        val apiKey = config.getApiKey() ?: throw IllegalStateException("API key not configured")

        val requestBody = buildRequestBody(messages, tools, maxTokens)
        val request = Request.Builder()
            .url("$baseUrl/v1/messages")
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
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

        // Extract system message
        val systemMsg = messages.firstOrNull { it.role == "system" }
        if (systemMsg != null) {
            json.addProperty("system", systemMsg.textContent() ?: "")
        }

        // Build messages array (exclude system)
        val messagesArray = JsonArray()
        for (msg in messages.filter { it.role != "system" }) {
            val msgObj = JsonObject()
            // Anthropic uses "user" for tool results
            msgObj.addProperty("role", if (msg.role == "tool") "user" else msg.role)

            if (msg.role == "tool") {
                // Tool result message
                val contentArray = JsonArray()
                val resultObj = JsonObject()
                resultObj.addProperty("type", "tool_result")
                resultObj.addProperty("tool_use_id", msg.toolCallId)

                // Tool result can contain text + images
                if (msg.contentBlocks != null) {
                    val innerContent = JsonArray()
                    for (block in msg.contentBlocks) {
                        innerContent.add(contentBlockToJson(block))
                    }
                    resultObj.add("content", innerContent)
                } else {
                    resultObj.addProperty("content", msg.content ?: "")
                }

                contentArray.add(resultObj)
                msgObj.add("content", contentArray)
            } else if (msg.toolCalls != null && msg.toolCalls.isNotEmpty()) {
                // Assistant message with tool calls
                val contentArray = JsonArray()
                val textContent = msg.textContent()
                if (textContent != null) {
                    val textObj = JsonObject()
                    textObj.addProperty("type", "text")
                    textObj.addProperty("text", textContent)
                    contentArray.add(textObj)
                }
                for (tc in msg.toolCalls) {
                    val toolUseObj = JsonObject()
                    toolUseObj.addProperty("type", "tool_use")
                    toolUseObj.addProperty("id", tc.id)
                    toolUseObj.addProperty("name", tc.name)
                    toolUseObj.add("input", tc.arguments)
                    contentArray.add(toolUseObj)
                }
                msgObj.add("content", contentArray)
            } else if (msg.contentBlocks != null) {
                // Multimodal message (text + images)
                val contentArray = JsonArray()
                for (block in msg.contentBlocks) {
                    contentArray.add(contentBlockToJson(block))
                }
                msgObj.add("content", contentArray)
            } else {
                msgObj.addProperty("content", msg.content ?: "")
            }

            messagesArray.add(msgObj)
        }
        json.add("messages", messagesArray)

        // Build tools array
        if (tools.isNotEmpty()) {
            val toolsArray = JsonArray()
            for (tool in tools) {
                val toolObj = JsonObject()
                toolObj.addProperty("name", tool.name)
                toolObj.addProperty("description", tool.description)
                toolObj.add("input_schema", tool.parameters)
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
                addProperty("type", "image")
                val source = JsonObject()
                source.addProperty("type", "base64")
                source.addProperty("media_type", block.mediaType)
                source.addProperty("data", block.base64)
                add("source", source)
            }
        }
    }

    private fun parseResponse(body: String): LLMProvider.ChatResponse {
        val json = JsonParser.parseString(body).asJsonObject
        val content = json.getAsJsonArray("content")

        var text: String? = null
        val toolCalls = mutableListOf<LLMProvider.ToolCall>()

        for (element in content) {
            val block = element.asJsonObject
            when (block.get("type").asString) {
                "text" -> text = block.get("text").asString
                "tool_use" -> {
                    toolCalls.add(
                        LLMProvider.ToolCall(
                            id = block.get("id").asString,
                            name = block.get("name").asString,
                            arguments = block.getAsJsonObject("input")
                        )
                    )
                }
            }
        }

        val usage = json.getAsJsonObject("usage")?.let {
            LLMProvider.Usage(
                inputTokens = it.get("input_tokens")?.asInt ?: 0,
                outputTokens = it.get("output_tokens")?.asInt ?: 0
            )
        }

        return LLMProvider.ChatResponse(text, toolCalls, usage)
    }
}
