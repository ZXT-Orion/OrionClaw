package com.orion.orionclaw.ai

import com.google.gson.JsonObject

/**
 * Unified LLM Provider interface.
 * All AI model providers implement this to enable multi-model support.
 */
interface LLMProvider {

    /**
     * A content block within a message — either text or an image.
     */
    sealed class ContentBlock {
        data class Text(val text: String) : ContentBlock()
        data class Image(
            val base64: String,
            val mediaType: String = "image/png"
        ) : ContentBlock()
    }

    data class Message(
        val role: String,        // "system", "user", "assistant", "tool"
        val content: String? = null,
        val contentBlocks: List<ContentBlock>? = null,
        val toolCallId: String? = null,
        val toolCalls: List<ToolCall>? = null
    ) {
        companion object {
            /** Convenience: create a text-only message */
            fun text(role: String, text: String) = Message(role = role, content = text)

            /** Convenience: create a message with mixed content (text + images) */
            fun multimodal(role: String, blocks: List<ContentBlock>) =
                Message(role = role, contentBlocks = blocks)

            /** Convenience: create a tool result message */
            fun toolResult(toolCallId: String, content: String) =
                Message(role = "tool", content = content, toolCallId = toolCallId)

            /** Convenience: create a tool result with image */
            fun toolResultWithImage(toolCallId: String, text: String, imageBase64: String) =
                Message(
                    role = "tool",
                    toolCallId = toolCallId,
                    contentBlocks = listOf(
                        ContentBlock.Text(text),
                        ContentBlock.Image(imageBase64)
                    )
                )
        }

        /** Get all text content (from either content or contentBlocks) */
        fun textContent(): String? {
            if (content != null) return content
            return contentBlocks
                ?.filterIsInstance<ContentBlock.Text>()
                ?.joinToString("\n") { it.text }
                ?.ifEmpty { null }
        }

        /** Check if this message contains images */
        fun hasImages(): Boolean =
            contentBlocks?.any { it is ContentBlock.Image } == true
    }

    data class ToolCall(
        val id: String,
        val name: String,
        val arguments: JsonObject
    )

    data class ToolDefinition(
        val name: String,
        val description: String,
        val parameters: JsonObject   // JSON Schema
    )

    data class ChatResponse(
        val text: String?,
        val toolCalls: List<ToolCall>,
        val usage: Usage?
    )

    data class Usage(
        val inputTokens: Int,
        val outputTokens: Int
    )

    suspend fun chat(
        messages: List<Message>,
        tools: List<ToolDefinition> = emptyList(),
        maxTokens: Int = 4096
    ): ChatResponse

    fun isConfigured(): Boolean
}
