package com.orion.orionclaw.agent

import com.orion.orionclaw.ai.LLMProvider
import com.orion.orionclaw.ai.LLMProviderFactory
import com.orion.orionclaw.security.KillSwitch
import com.orion.orionclaw.tools.DeviceTool
import com.orion.orionclaw.tools.ToolDispatcher
import com.orion.orionclaw.tools.ToolRegistry
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Core Agent execution loop.
 * user message → AI thinking → Tool calls → results → AI → reply
 *
 * Supports multimodal: screenshot tool results include images
 * that are sent to the LLM for visual analysis.
 */
@Singleton
class AgentLoop @Inject constructor(
    private val providerFactory: LLMProviderFactory,
    private val toolRegistry: ToolRegistry,
    private val toolDispatcher: ToolDispatcher,
    private val contextManager: ContextManager,
    private val systemPromptBuilder: SystemPromptBuilder
) {
    companion object {
        private const val MAX_ITERATIONS = 30
        private const val IMAGE_DATA_PREFIX = "data:image/"
    }

    sealed class Event {
        data class AssistantText(val text: String) : Event()
        data class ToolUse(val name: String, val args: String) : Event()
        data class ToolResult(val name: String, val result: String, val isError: Boolean) : Event()
        data class Error(val message: String) : Event()
        data object Done : Event()
    }

    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 64)
    val events: SharedFlow<Event> = _events

    private val messages = mutableListOf<LLMProvider.Message>()

    suspend fun run(userMessage: String) {
        KillSwitch.resetAbort()

        val provider = providerFactory.create()
        if (!provider.isConfigured()) {
            _events.emit(Event.Error("AI provider not configured. Please set up API key in Settings."))
            _events.emit(Event.Done)
            return
        }

        // Build system prompt if first message
        if (messages.isEmpty()) {
            messages.add(LLMProvider.Message.text("system", systemPromptBuilder.build()))
        }

        // Add user message
        messages.add(LLMProvider.Message.text("user", userMessage))

        val toolDefs = toolRegistry.toToolDefinitions()

        for (iteration in 1..MAX_ITERATIONS) {
            if (KillSwitch.shouldAbort.value) {
                _events.emit(Event.Error("Aborted: Kill Switch activated"))
                break
            }

            // Call LLM
            val response = try {
                provider.chat(messages, toolDefs)
            } catch (e: Exception) {
                _events.emit(Event.Error("AI error: ${e.message}"))
                break
            }

            // Emit assistant text
            if (response.text != null) {
                _events.emit(Event.AssistantText(response.text))
            }

            // No tool calls → done
            if (response.toolCalls.isEmpty()) {
                messages.add(LLMProvider.Message(
                    role = "assistant",
                    content = response.text
                ))
                break
            }

            // Add assistant message with tool calls
            messages.add(LLMProvider.Message(
                role = "assistant",
                content = response.text,
                toolCalls = response.toolCalls
            ))

            // Execute each tool call
            for (toolCall in response.toolCalls) {
                if (KillSwitch.shouldAbort.value) break

                _events.emit(Event.ToolUse(toolCall.name, toolCall.arguments.toString()))

                // Check if this specific action needs permission
                val deviceTool = toolRegistry.get("device") as? DeviceTool
                val needsPermission = if (deviceTool != null && toolCall.name == "device") {
                    deviceTool.actionRequiresPermission(toolCall.arguments)
                } else {
                    toolRegistry.get(toolCall.name)?.requiresDevicePermission ?: false
                }

                val result = if (needsPermission) {
                    toolDispatcher.dispatch(toolCall.name, toolCall.arguments)
                } else {
                    try {
                        toolRegistry.get(toolCall.name)?.execute(toolCall.arguments)
                            ?: com.orion.orionclaw.tools.ToolResult("Unknown tool: ${toolCall.name}", isError = true)
                    } catch (e: Exception) {
                        com.orion.orionclaw.tools.ToolResult("Error: ${e.message}", isError = true)
                    }
                }

                // Emit result (truncate for display, not for LLM)
                val displayResult = if (result.content.startsWith(IMAGE_DATA_PREFIX)) {
                    "[Screenshot captured]"
                } else {
                    result.content.take(500)
                }
                _events.emit(Event.ToolResult(toolCall.name, displayResult, result.isError))

                // Add tool result to messages — handle multimodal (images)
                val toolMessage = if (result.content.startsWith(IMAGE_DATA_PREFIX)) {
                    // Screenshot result: send as image to LLM
                    val base64Data = result.content.substringAfter("base64,")
                    val mediaType = result.content.substringAfter("data:").substringBefore(";")
                    LLMProvider.Message(
                        role = "tool",
                        toolCallId = toolCall.id,
                        contentBlocks = listOf(
                            LLMProvider.ContentBlock.Text("Screenshot captured successfully."),
                            LLMProvider.ContentBlock.Image(base64Data, mediaType)
                        )
                    )
                } else {
                    LLMProvider.Message.toolResult(toolCall.id, result.content)
                }
                messages.add(toolMessage)
            }

            // Context trimming
            contextManager.trimIfNeeded(messages)
        }

        _events.emit(Event.Done)
    }

    fun reset() {
        messages.clear()
    }
}
