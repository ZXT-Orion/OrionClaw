package com.orion.orionclaw.tools

import com.google.gson.JsonObject

/**
 * Base interface for all OrionClaw tools.
 * Tools are atomic capabilities that AI can directly invoke.
 */
interface Tool {
    val name: String
    val description: String
    val parameters: JsonObject   // JSON Schema format
    val requiresDevicePermission: Boolean

    /**
     * Execute this tool with the given arguments.
     * @return result string to send back to the LLM
     */
    suspend fun execute(args: JsonObject): ToolResult
}

data class ToolResult(
    val content: String,
    val isError: Boolean = false
)
