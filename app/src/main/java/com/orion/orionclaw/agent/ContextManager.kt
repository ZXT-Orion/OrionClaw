package com.orion.orionclaw.agent

import com.orion.orionclaw.ai.LLMProvider
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages conversation context size.
 * Trims old messages when the context gets too long to prevent token overflow.
 */
@Singleton
class ContextManager @Inject constructor() {

    companion object {
        // Rough char-to-token ratio (~4 chars per token)
        private const val MAX_CONTEXT_CHARS = 100_000  // ~25k tokens
        private const val TRIM_TARGET_CHARS = 60_000   // ~15k tokens after trim
    }

    /**
     * Trim message history if it exceeds the context limit.
     * Preserves: system prompt (first message), last N messages.
     */
    fun trimIfNeeded(messages: MutableList<LLMProvider.Message>) {
        val totalChars = messages.sumOf { (it.textContent()?.length ?: 0) + (it.toolCalls?.sumOf { tc -> tc.arguments.toString().length } ?: 0) }

        if (totalChars <= MAX_CONTEXT_CHARS) return

        // Keep system message + most recent messages
        val systemMsg = messages.firstOrNull { it.role == "system" }
        val nonSystemMessages = messages.filter { it.role != "system" }

        // Binary search for how many recent messages to keep
        var keepCount = nonSystemMessages.size
        var currentChars = totalChars

        while (currentChars > TRIM_TARGET_CHARS && keepCount > 4) {
            // Remove oldest non-system message
            val removed = nonSystemMessages[nonSystemMessages.size - keepCount]
            currentChars -= (removed.textContent()?.length ?: 0) + (removed.toolCalls?.sumOf { tc -> tc.arguments.toString().length } ?: 0)
            keepCount--
        }

        val keptMessages = nonSystemMessages.takeLast(keepCount)

        messages.clear()
        if (systemMsg != null) messages.add(systemMsg)

        // Add a summary placeholder for trimmed context
        if (keptMessages.size < nonSystemMessages.size) {
            val trimmedCount = nonSystemMessages.size - keptMessages.size
            messages.add(LLMProvider.Message.text(
                "user",
                "[System: $trimmedCount earlier messages were trimmed to save context. Continue from here.]"
            ))
        }

        messages.addAll(keptMessages)
    }
}
